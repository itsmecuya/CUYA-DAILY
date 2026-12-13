package com.example.sync

import android.content.Context
import android.content.Intent
import android.content.IntentSender
import com.example.identity.AccountIdentityMode
import com.example.identity.AccountSessionState
import com.example.identity.ConsentLedger
import com.example.identity.ConsentScope
import com.example.identity.DriveAuthorizationOutcome
import com.example.identity.DriveTokenHealth
import com.example.identity.GoogleDriveAuthorizationCoordinator
import com.example.integrations.CUYA_BACKUP_SCHEMA_VERSION
import com.example.integrations.CuyaBackupEnvelope
import com.example.integrations.sanitizeBackupEnvelope
import com.example.knowledge.sha256Hex
import com.example.model.StoredActivityData
import com.example.model.UserPreferences
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicBoolean

sealed interface DriveBackupActionOutcome {
    data class AuthorizationResolutionRequired(
        val intentSender: IntentSender,
        val accountKeyHash: String,
    ) : DriveBackupActionOutcome

    data class AuthorizedAndRefreshed(
        val backups: List<DriveBackupFileMetadata>,
    ) : DriveBackupActionOutcome

    data class BackupUploaded(
        val report: DriveBackupUploadReport,
    ) : DriveBackupActionOutcome

    data class RestorePrepared(
        val pendingRestore: PendingDriveRestoreBackup,
    ) : DriveBackupActionOutcome

    data class RestoreConfirmed(
        val appliedEnvelope: CuyaBackupEnvelope,
    ) : DriveBackupActionOutcome

    data class BackupDeleted(
        val deletedFileId: String,
    ) : DriveBackupActionOutcome

    data object Disconnected : DriveBackupActionOutcome
    data object DuplicateIgnored : DriveBackupActionOutcome
    data class NeedsAttention(
        val status: DriveBackupStatus,
        val message: String,
    ) : DriveBackupActionOutcome
}

class DriveBackupCoordinator(
    private val authCoordinator: GoogleDriveAuthorizationCoordinator,
    private val driveAdapter: GoogleDriveAppDataContractAdapter,
    private val isPlayServicesSupported: () -> Boolean = { true },
    private val clockEpochMs: () -> Long = { System.currentTimeMillis() },
) {
    private val _state = MutableStateFlow(DriveBackupUiState())
    val state: StateFlow<DriveBackupUiState> = _state.asStateFlow()

    private val busyGuard = AtomicBoolean(false)
    private var trackedSubjectHash: String? = null

    fun computeAccountKeyHash(subjectIdHash: String): String =
        sha256Hex("cuya_sync_acct:${subjectIdHash.trim()}".toByteArray(Charsets.UTF_8)).take(32)

    fun isOperationInFlight(): Boolean = busyGuard.get() || authCoordinator.isAuthorizationInFlight()

    suspend fun refreshStatus(
        session: AccountSessionState,
        consentLedger: ConsentLedger,
        isOnline: Boolean,
    ): DriveBackupUiState {
        val currentSubject = session.subjectIdHash?.takeIf {
            session.mode == AccountIdentityMode.GOOGLE_OAUTH_USER_CONTROLLED && it.isNotBlank()
        }
        var tokenHealth = authCoordinator.inspectTokenHealth(session)
        val subjectChanged = currentSubject != trackedSubjectHash
        if (subjectChanged || tokenHealth == DriveTokenHealth.ACCOUNT_MISMATCH) {
            if (!trackedSubjectHash.isNullOrBlank() || tokenHealth == DriveTokenHealth.ACCOUNT_MISMATCH) {
                authCoordinator.revokeDriveAuthorizationOnly()
                tokenHealth = authCoordinator.inspectTokenHealth(session)
            }
            trackedSubjectHash = currentSubject
            _state.update {
                it.copy(
                    availableBackups = emptyList(),
                    latestBackup = null,
                    lastSuccessfulBackupAtEpochMs = 0L,
                    lastBackupSizeBytes = 0L,
                    lastIntegrityVerified = false,
                    pendingRestore = null,
                    requiresReauthorization = false,
                )
            }
        }

        if (busyGuard.get()) {
            return _state.value
        }

        val consentRecord = consentLedger.records[ConsentScope.GOOGLE_DRIVE_APPDATA]
        val hasConsent = consentLedger.hasActiveConsent(ConsentScope.GOOGLE_DRIVE_APPDATA)
        val explicitlyRevokedInLedger = consentRecord != null && !consentRecord.granted && consentRecord.updatedAtEpochMs > 0L

        val next = _state.value.let { prev ->
            when {
                !authCoordinator.isOAuthConfiguredInBuild && authCoordinator.isInvalidOAuthConfigInBuild -> prev.copy(
                    status = DriveBackupStatus.CONFIGURATION_REQUIRED,
                    statusMessage = "Google OAuth Web Client ID in build is a placeholder or malformed.",
                    requiresReauthorization = false,
                )
                !authCoordinator.isOAuthConfiguredInBuild -> prev.copy(
                    status = DriveBackupStatus.NOT_CONFIGURED,
                    statusMessage = "Owner OAuth configuration required before Google Drive appDataFolder backup.",
                    requiresReauthorization = false,
                )
                !isPlayServicesSupported() -> prev.copy(
                    status = DriveBackupStatus.UNSUPPORTED,
                    statusMessage = "Google Play Services is unsupported on this device; SAF local Drive backup stays available.",
                    requiresReauthorization = false,
                )
                prev.pendingRestore != null &&
                    !currentSubject.isNullOrBlank() &&
                    hasConsent &&
                    tokenHealth == DriveTokenHealth.AUTHORIZED_ACTIVE -> prev.copy(
                    status = DriveBackupStatus.RESTORE_REQUIRES_CONFIRMATION,
                    statusMessage = "Downloaded Drive backup verified and waiting for user confirmation before restore.",
                )
                explicitlyRevokedInLedger || tokenHealth == DriveTokenHealth.REVOKED -> prev.copy(
                    status = DriveBackupStatus.CONSENT_REVOKED,
                    statusMessage = "Google Drive backup authorization was revoked. Re-grant consent to reconnect.",
                    pendingRestore = null,
                    requiresReauthorization = true,
                )
                currentSubject.isNullOrBlank() -> prev.copy(
                    status = DriveBackupStatus.AUTHORIZATION_REQUIRED,
                    statusMessage = "Sign in with Google Identity, then separately authorize drive.appdata backup.",
                    pendingRestore = null,
                    requiresReauthorization = false,
                )
                tokenHealth == DriveTokenHealth.ACCOUNT_MISMATCH || tokenHealth == DriveTokenHealth.EXPIRED_NEEDS_REFRESH -> prev.copy(
                    status = DriveBackupStatus.AUTHORIZATION_REQUIRED,
                    statusMessage = "Google Drive access token expired or belongs to a previous account; re-authorization required.",
                    pendingRestore = null,
                    requiresReauthorization = true,
                )
                !isOnline && tokenHealth != DriveTokenHealth.AUTHORIZED_ACTIVE -> prev.copy(
                    status = DriveBackupStatus.OFFLINE,
                    statusMessage = "Offline — Google Drive appDataFolder requires internet access; local backups stay active.",
                )
                tokenHealth == DriveTokenHealth.NOT_AUTHORIZED -> prev.copy(
                    status = if (hasConsent) DriveBackupStatus.AUTHORIZATION_REQUIRED else DriveBackupStatus.READY_FOR_AUTHORIZATION,
                    statusMessage = if (hasConsent) {
                        "Consent granted; tap Authorize Google Drive to grant drive.appdata permission."
                    } else {
                        "Ready to authorize isolated Google Drive appDataFolder backup."
                    },
                    requiresReauthorization = hasConsent,
                )
                !isOnline -> prev.copy(
                    status = DriveBackupStatus.OFFLINE,
                    statusMessage = "Device is offline; Drive backup actions pause until validated connectivity returns.",
                )
                prev.availableBackups.isNotEmpty() || prev.latestBackup != null -> prev.copy(
                    status = DriveBackupStatus.BACKUP_AVAILABLE,
                    statusMessage = "Google Drive appDataFolder connected and backup verified.",
                    requiresReauthorization = false,
                )
                else -> prev.copy(
                    status = DriveBackupStatus.CONNECTED,
                    statusMessage = "Google Drive appDataFolder authorized (drive.appdata scope only).",
                    requiresReauthorization = false,
                )
            }
        }
        _state.value = next
        return next
    }

    suspend fun authorizeDrive(
        activityContext: Context?,
        session: AccountSessionState,
        consentLedger: ConsentLedger,
        isOnline: Boolean,
        allowConsentGrantOnSuccess: Boolean = false,
    ): DriveBackupActionOutcome {
        if (!busyGuard.compareAndSet(false, true)) {
            return DriveBackupActionOutcome.DuplicateIgnored
        }
        var handedOffToResolution = false
        try {
            _state.update {
                it.copy(
                    status = DriveBackupStatus.BACKUP_IN_PROGRESS,
                    isBusy = true,
                    statusMessage = "Requesting Google Drive appDataFolder authorization...",
                )
            }
            when (
                val authOutcome = authCoordinator.beginAuthorization(
                    activityContext = activityContext,
                    session = session,
                    consentLedger = consentLedger,
                    isOnline = isOnline,
                    allowConsentGrantOnSuccess = allowConsentGrantOnSuccess,
                )
            ) {
                is DriveAuthorizationOutcome.ResolutionRequired -> {
                    handedOffToResolution = true
                    _state.update {
                        it.copy(
                            status = DriveBackupStatus.AUTHORIZATION_REQUIRED,
                            isBusy = true,
                            statusMessage = "Awaiting Google Drive consent confirmation...",
                        )
                    }
                    return DriveBackupActionOutcome.AuthorizationResolutionRequired(
                        intentSender = authOutcome.intentSender,
                        accountKeyHash = computeAccountKeyHash(authOutcome.pendingSubjectIdHash),
                    )
                }
                is DriveAuthorizationOutcome.Authorized -> {
                    return loadBackupsAfterAuth(session)
                }
                DriveAuthorizationOutcome.DuplicateRequestIgnored -> {
                    _state.update { it.copy(isBusy = false) }
                    return DriveBackupActionOutcome.DuplicateIgnored
                }
                is DriveAuthorizationOutcome.ConfigurationRequired -> {
                    val st = if (authOutcome.isInvalidConfig) {
                        DriveBackupStatus.CONFIGURATION_REQUIRED
                    } else {
                        DriveBackupStatus.NOT_CONFIGURED
                    }
                    _state.update { it.copy(status = st, isBusy = false, statusMessage = authOutcome.reason) }
                    return DriveBackupActionOutcome.NeedsAttention(st, authOutcome.reason)
                }
                is DriveAuthorizationOutcome.SignInRequired -> {
                    _state.update {
                        it.copy(
                            status = DriveBackupStatus.AUTHORIZATION_REQUIRED,
                            isBusy = false,
                            statusMessage = authOutcome.reason,
                            requiresReauthorization = false,
                        )
                    }
                    return DriveBackupActionOutcome.NeedsAttention(DriveBackupStatus.AUTHORIZATION_REQUIRED, authOutcome.reason)
                }
                is DriveAuthorizationOutcome.ConsentRequired -> {
                    _state.update {
                        it.copy(
                            status = DriveBackupStatus.READY_FOR_AUTHORIZATION,
                            isBusy = false,
                            statusMessage = authOutcome.reason,
                        )
                    }
                    return DriveBackupActionOutcome.NeedsAttention(DriveBackupStatus.READY_FOR_AUTHORIZATION, authOutcome.reason)
                }
                is DriveAuthorizationOutcome.Offline -> {
                    _state.update {
                        it.copy(
                            status = DriveBackupStatus.OFFLINE,
                            isBusy = false,
                            statusMessage = authOutcome.reason,
                        )
                    }
                    return DriveBackupActionOutcome.NeedsAttention(DriveBackupStatus.OFFLINE, authOutcome.reason)
                }
                is DriveAuthorizationOutcome.UnsupportedOnDevice -> {
                    _state.update {
                        it.copy(
                            status = DriveBackupStatus.UNSUPPORTED,
                            isBusy = false,
                            statusMessage = authOutcome.reason,
                        )
                    }
                    return DriveBackupActionOutcome.NeedsAttention(DriveBackupStatus.UNSUPPORTED, authOutcome.reason)
                }
                DriveAuthorizationOutcome.CancelledByUser -> {
                    val fallback = if (consentLedger.hasActiveConsent(ConsentScope.GOOGLE_DRIVE_APPDATA)) {
                        DriveBackupStatus.AUTHORIZATION_REQUIRED
                    } else {
                        DriveBackupStatus.READY_FOR_AUTHORIZATION
                    }
                    val msg = "Google Drive authorization cancelled; local-only data stays active."
                    _state.update { it.copy(status = fallback, isBusy = false, statusMessage = msg) }
                    return DriveBackupActionOutcome.NeedsAttention(fallback, msg)
                }
                is DriveAuthorizationOutcome.Failed -> {
                    val st = if (authOutcome.isRevokedOrAuthError) DriveBackupStatus.CONSENT_REVOKED else DriveBackupStatus.ERROR
                    _state.update {
                        it.copy(
                            status = st,
                            isBusy = false,
                            statusMessage = authOutcome.reason,
                            requiresReauthorization = authOutcome.isRevokedOrAuthError,
                        )
                    }
                    return DriveBackupActionOutcome.NeedsAttention(st, authOutcome.reason)
                }
            }
        } catch (cancel: CancellationException) {
            throw cancel
        } finally {
            if (!handedOffToResolution) {
                busyGuard.set(false)
            }
        }
    }

    suspend fun completeAuthorizationResolution(
        activityContext: Context?,
        session: AccountSessionState,
        consentLedger: ConsentLedger,
        resultCode: Int,
        data: Intent?,
    ): DriveBackupActionOutcome {
        try {
            return when (
                val outcome = authCoordinator.completeResolution(
                    activityContext = activityContext,
                    session = session,
                    resultCode = resultCode,
                    data = data,
                )
            ) {
                is DriveAuthorizationOutcome.Authorized -> loadBackupsAfterAuth(session)
                DriveAuthorizationOutcome.CancelledByUser -> {
                    val st = if (consentLedger.hasActiveConsent(ConsentScope.GOOGLE_DRIVE_APPDATA)) {
                        DriveBackupStatus.AUTHORIZATION_REQUIRED
                    } else {
                        DriveBackupStatus.READY_FOR_AUTHORIZATION
                    }
                    val msg = "Google Drive consent prompt dismissed; local data untouched."
                    _state.update { it.copy(status = st, isBusy = false, statusMessage = msg) }
                    DriveBackupActionOutcome.NeedsAttention(st, msg)
                }
                is DriveAuthorizationOutcome.Offline -> {
                    _state.update { it.copy(status = DriveBackupStatus.OFFLINE, isBusy = false, statusMessage = outcome.reason) }
                    DriveBackupActionOutcome.NeedsAttention(DriveBackupStatus.OFFLINE, outcome.reason)
                }
                is DriveAuthorizationOutcome.UnsupportedOnDevice -> {
                    _state.update { it.copy(status = DriveBackupStatus.UNSUPPORTED, isBusy = false, statusMessage = outcome.reason) }
                    DriveBackupActionOutcome.NeedsAttention(DriveBackupStatus.UNSUPPORTED, outcome.reason)
                }
                is DriveAuthorizationOutcome.SignInRequired -> {
                    _state.update { it.copy(status = DriveBackupStatus.AUTHORIZATION_REQUIRED, isBusy = false, statusMessage = outcome.reason) }
                    DriveBackupActionOutcome.NeedsAttention(DriveBackupStatus.AUTHORIZATION_REQUIRED, outcome.reason)
                }
                is DriveAuthorizationOutcome.Failed -> {
                    _state.update { it.copy(status = DriveBackupStatus.ERROR, isBusy = false, statusMessage = outcome.reason) }
                    DriveBackupActionOutcome.NeedsAttention(DriveBackupStatus.ERROR, outcome.reason)
                }
                else -> {
                    _state.update { it.copy(status = DriveBackupStatus.ERROR, isBusy = false, statusMessage = "Drive authorization did not complete.") }
                    DriveBackupActionOutcome.NeedsAttention(DriveBackupStatus.ERROR, "Drive authorization did not complete.")
                }
            }
        } finally {
            busyGuard.set(false)
        }
    }

    private suspend fun loadBackupsAfterAuth(session: AccountSessionState): DriveBackupActionOutcome {
        val subject = session.subjectIdHash.orEmpty()
        if (subject.isNotBlank()) {
            trackedSubjectHash = subject
        }
        val token = authCoordinator.readUsableAccessToken(session)
        if (subject.isBlank() || token.isNullOrBlank()) {
            val msg = "Authorized Drive token was not readable from Keystore Vault."
            _state.update { it.copy(status = DriveBackupStatus.AUTHORIZATION_REQUIRED, isBusy = false, statusMessage = msg) }
            return DriveBackupActionOutcome.NeedsAttention(DriveBackupStatus.AUTHORIZATION_REQUIRED, msg)
        }
        val listRes = driveAdapter.listAppDataBackups(computeAccountKeyHash(subject), token)
        return listRes.fold(
            onSuccess = { files ->
                val latest = files.firstOrNull()
                val st = if (files.isNotEmpty()) DriveBackupStatus.BACKUP_AVAILABLE else DriveBackupStatus.CONNECTED
                _state.update {
                    it.copy(
                        status = st,
                        isBusy = false,
                        statusMessage = if (files.isNotEmpty()) {
                            "Authorized Google Drive appDataFolder (${files.size} backup found)."
                        } else {
                            "Google Drive appDataFolder connected; ready for first backup."
                        },
                        availableBackups = files,
                        latestBackup = latest,
                        lastBackupSizeBytes = latest?.sizeBytes ?: 0L,
                        requiresReauthorization = false,
                    )
                }
                DriveBackupActionOutcome.AuthorizedAndRefreshed(files)
            },
            onFailure = { err ->
                handleDriveFailure(err)
            },
        )
    }

    suspend fun refreshBackupList(
        session: AccountSessionState,
        consentLedger: ConsentLedger,
        isOnline: Boolean,
    ): DriveBackupActionOutcome {
        if (!busyGuard.compareAndSet(false, true)) {
            return DriveBackupActionOutcome.DuplicateIgnored
        }
        try {
            val gate = verifyOperationPreconditions(session, consentLedger, isOnline)
            if (gate != null) return gate
            val (subject, token) = resolveSubjectAndToken(session) ?: return missingAuthOutcome()

            _state.update {
                it.copy(
                    status = DriveBackupStatus.BACKUP_IN_PROGRESS,
                    isBusy = true,
                    statusMessage = "Checking appDataFolder backups...",
                )
            }
            val listRes = driveAdapter.listAppDataBackups(computeAccountKeyHash(subject), token)
            return listRes.fold(
                onSuccess = { files ->
                    val latest = files.firstOrNull()
                    val st = if (files.isNotEmpty()) DriveBackupStatus.BACKUP_AVAILABLE else DriveBackupStatus.CONNECTED
                    _state.update {
                        it.copy(
                            status = st,
                            isBusy = false,
                            statusMessage = if (files.isNotEmpty()) {
                                "Found ${files.size} encrypted appDataFolder backup(s)."
                            } else {
                                "No backup uploaded in appDataFolder yet."
                            },
                            availableBackups = files,
                            latestBackup = latest,
                            lastBackupSizeBytes = latest?.sizeBytes ?: it.lastBackupSizeBytes,
                            requiresReauthorization = false,
                        )
                    }
                    DriveBackupActionOutcome.AuthorizedAndRefreshed(files)
                },
                onFailure = { err -> handleDriveFailure(err) },
            )
        } finally {
            busyGuard.set(false)
        }
    }

    suspend fun backupNow(
        session: AccountSessionState,
        consentLedger: ConsentLedger,
        isOnline: Boolean,
        preferences: UserPreferences,
        activity: StoredActivityData,
    ): DriveBackupActionOutcome {
        if (!busyGuard.compareAndSet(false, true)) {
            return DriveBackupActionOutcome.DuplicateIgnored
        }
        try {
            val gate = verifyOperationPreconditions(session, consentLedger, isOnline)
            if (gate != null) return gate
            val (subject, token) = resolveSubjectAndToken(session) ?: return missingAuthOutcome()

            _state.update {
                it.copy(
                    status = DriveBackupStatus.BACKUP_IN_PROGRESS,
                    isBusy = true,
                    statusMessage = "Uploading verified backup to Google Drive appDataFolder...",
                )
            }

            val now = clockEpochMs()
            val accountKey = computeAccountKeyHash(subject)
            val envelope = CuyaBackupEnvelope(
                schemaVersion = CUYA_BACKUP_SCHEMA_VERSION,
                exportedAtEpochMs = now,
                preferences = preferences,
                activity = activity,
            )
            val uploadRes = driveAdapter.uploadBackupEnvelope(
                accountKeyHash = accountKey,
                envelope = envelope,
                authToken = token,
                nowEpochMs = now,
            )
            return uploadRes.fold(
                onSuccess = { report ->
                    val mergedList = (listOf(report.fileMetadata) + _state.value.availableBackups.filterNot {
                        it.id == report.fileMetadata.id || it.name == report.fileMetadata.name
                    })
                    _state.update {
                        it.copy(
                            status = DriveBackupStatus.BACKUP_AVAILABLE,
                            isBusy = false,
                            statusMessage = "Backup uploaded to Google Drive appDataFolder (SHA-256 verified).",
                            availableBackups = mergedList,
                            latestBackup = report.fileMetadata,
                            lastSuccessfulBackupAtEpochMs = report.uploadedAtEpochMs,
                            lastBackupSizeBytes = report.fileMetadata.sizeBytes,
                            lastIntegrityVerified = true,
                            pendingRestore = null,
                            requiresReauthorization = false,
                        )
                    }
                    DriveBackupActionOutcome.BackupUploaded(report)
                },
                onFailure = { err -> handleDriveFailure(err) },
            )
        } finally {
            busyGuard.set(false)
        }
    }

    suspend fun prepareRestoreFromCloud(
        session: AccountSessionState,
        consentLedger: ConsentLedger,
        isOnline: Boolean,
        targetFile: DriveBackupFileMetadata? = null,
    ): DriveBackupActionOutcome {
        if (!busyGuard.compareAndSet(false, true)) {
            return DriveBackupActionOutcome.DuplicateIgnored
        }
        try {
            val gate = verifyOperationPreconditions(session, consentLedger, isOnline)
            if (gate != null) return gate
            val (subject, token) = resolveSubjectAndToken(session) ?: return missingAuthOutcome()

            _state.update {
                it.copy(
                    status = DriveBackupStatus.BACKUP_IN_PROGRESS,
                    isBusy = true,
                    statusMessage = "Downloading & verifying Google Drive backup...",
                )
            }
            val accountKey = computeAccountKeyHash(subject)
            val fileToDownload = targetFile ?: run {
                val listed = driveAdapter.listAppDataBackups(accountKey, token)
                listed.fold(
                    onSuccess = { files ->
                        _state.update {
                            it.copy(
                                availableBackups = files,
                                latestBackup = files.firstOrNull(),
                            )
                        }
                        files.firstOrNull()
                    },
                    onFailure = { err ->
                        return handleDriveFailure(err)
                    },
                )
            }

            if (fileToDownload == null) {
                val msg = "No backup file exists in Google Drive appDataFolder for this account yet."
                _state.update {
                    it.copy(
                        status = DriveBackupStatus.CONNECTED,
                        isBusy = false,
                        statusMessage = msg,
                        pendingRestore = null,
                    )
                }
                return DriveBackupActionOutcome.NeedsAttention(DriveBackupStatus.CONNECTED, msg)
            }

            val downloadRes = driveAdapter.downloadAndVerifyBackup(
                fileMetadata = fileToDownload,
                expectedAccountKeyHash = accountKey,
                authToken = token,
            )
            return downloadRes.fold(
                onSuccess = { pending ->
                    _state.update {
                        it.copy(
                            status = DriveBackupStatus.RESTORE_REQUIRES_CONFIRMATION,
                            isBusy = false,
                            statusMessage = "Backup downloaded & verified; explicit confirmation required before replacing local data.",
                            pendingRestore = pending,
                            requiresReauthorization = false,
                        )
                    }
                    DriveBackupActionOutcome.RestorePrepared(pending)
                },
                onFailure = { err -> handleDriveFailure(err) },
            )
        } finally {
            busyGuard.set(false)
        }
    }

    suspend fun confirmRestorePendingBackup(
        session: AccountSessionState,
        applyRestore: suspend (CuyaBackupEnvelope) -> Unit,
    ): DriveBackupActionOutcome {
        val pending = _state.value.pendingRestore ?: return DriveBackupActionOutcome.NeedsAttention(
            status = _state.value.status,
            message = "No downloaded Google Drive backup is pending confirmation.",
        )
        val subject = session.subjectIdHash?.takeIf {
            session.mode == AccountIdentityMode.GOOGLE_OAUTH_USER_CONTROLLED && it.isNotBlank()
        } ?: return missingAuthOutcome()

        val expectedPrefix = computeAccountKeyHash(subject).take(16)
        val ownerPrefix = pending.fileMetadata.accountKeyPrefix
        if (!ownerPrefix.isNullOrBlank() && ownerPrefix != expectedPrefix) {
            _state.update {
                it.copy(
                    status = DriveBackupStatus.AUTHORIZATION_REQUIRED,
                    pendingRestore = null,
                    statusMessage = "Rejected pending restore after Google account switch; local data preserved.",
                )
            }
            return DriveBackupActionOutcome.NeedsAttention(
                DriveBackupStatus.AUTHORIZATION_REQUIRED,
                "Rejected pending restore belonging to a different Google account.",
            )
        }

        val sanitized = sanitizeBackupEnvelope(pending.verifiedEnvelope)
        applyRestore(sanitized)
        _state.update {
            it.copy(
                status = DriveBackupStatus.BACKUP_AVAILABLE,
                isBusy = false,
                statusMessage = "Restored verified Google Drive backup cleanly.",
                pendingRestore = null,
                lastBackupSizeBytes = pending.rawByteSize.toLong(),
                lastIntegrityVerified = pending.isIntegrityVerified,
            )
        }
        return DriveBackupActionOutcome.RestoreConfirmed(sanitized)
    }

    fun dismissPendingRestore() {
        _state.update { prev ->
            val nextStatus = when {
                prev.availableBackups.isNotEmpty() || prev.latestBackup != null -> DriveBackupStatus.BACKUP_AVAILABLE
                prev.status == DriveBackupStatus.RESTORE_REQUIRES_CONFIRMATION -> DriveBackupStatus.CONNECTED
                else -> prev.status
            }
            prev.copy(
                status = nextStatus,
                pendingRestore = null,
                statusMessage = "Cloud restore cancelled; local data remained untouched.",
            )
        }
    }

    suspend fun deleteCloudBackup(
        fileId: String,
        session: AccountSessionState,
        consentLedger: ConsentLedger,
        isOnline: Boolean,
    ): DriveBackupActionOutcome {
        if (!busyGuard.compareAndSet(false, true)) {
            return DriveBackupActionOutcome.DuplicateIgnored
        }
        try {
            val gate = verifyOperationPreconditions(session, consentLedger, isOnline)
            if (gate != null) return gate
            val (subject, token) = resolveSubjectAndToken(session) ?: return missingAuthOutcome()

            _state.update {
                it.copy(
                    status = DriveBackupStatus.BACKUP_IN_PROGRESS,
                    isBusy = true,
                    statusMessage = "Deleting backup from Google Drive appDataFolder...",
                )
            }
            val delRes = driveAdapter.deleteAppDataBackup(
                fileId = fileId,
                accountKeyHash = computeAccountKeyHash(subject),
                authToken = token,
            )
            return delRes.fold(
                onSuccess = {
                    val remaining = _state.value.availableBackups.filterNot { it.id == fileId }
                    val nextStatus = if (remaining.isEmpty()) DriveBackupStatus.CONNECTED else DriveBackupStatus.BACKUP_AVAILABLE
                    _state.update { prev ->
                        prev.copy(
                            status = nextStatus,
                            isBusy = false,
                            statusMessage = "Cloud backup deleted from appDataFolder; local data preserved.",
                            availableBackups = remaining,
                            latestBackup = remaining.firstOrNull(),
                            lastBackupSizeBytes = remaining.firstOrNull()?.sizeBytes ?: 0L,
                            pendingRestore = prev.pendingRestore?.takeUnless { it.fileMetadata.id == fileId },
                        )
                    }
                    DriveBackupActionOutcome.BackupDeleted(fileId)
                },
                onFailure = { err -> handleDriveFailure(err) },
            )
        } finally {
            busyGuard.set(false)
        }
    }

    suspend fun disconnectDriveOnly(markConsentRevoked: Boolean = true): DriveBackupActionOutcome {
        authCoordinator.revokeDriveAuthorizationOnly()
        busyGuard.set(false)
        _state.update {
            it.copy(
                status = if (markConsentRevoked) DriveBackupStatus.CONSENT_REVOKED else DriveBackupStatus.AUTHORIZATION_REQUIRED,
                isBusy = false,
                statusMessage = "Google Drive backup disconnected & token revoked from Keystore; local data preserved.",
                availableBackups = emptyList(),
                latestBackup = null,
                pendingRestore = null,
                lastBackupSizeBytes = 0L,
                lastIntegrityVerified = false,
                requiresReauthorization = true,
            )
        }
        return DriveBackupActionOutcome.Disconnected
    }

    private fun verifyOperationPreconditions(
        session: AccountSessionState,
        consentLedger: ConsentLedger,
        isOnline: Boolean,
    ): DriveBackupActionOutcome.NeedsAttention? {
        if (!authCoordinator.isOAuthConfiguredInBuild) {
            val st = if (authCoordinator.isInvalidOAuthConfigInBuild) {
                DriveBackupStatus.CONFIGURATION_REQUIRED
            } else {
                DriveBackupStatus.NOT_CONFIGURED
            }
            val msg = "Google OAuth Web Client ID must be configured in the build before Drive backup."
            _state.update { it.copy(status = st, isBusy = false, statusMessage = msg) }
            return DriveBackupActionOutcome.NeedsAttention(st, msg)
        }
        if (!isPlayServicesSupported()) {
            val msg = "Google Play Services is unsupported on this device."
            _state.update { it.copy(status = DriveBackupStatus.UNSUPPORTED, isBusy = false, statusMessage = msg) }
            return DriveBackupActionOutcome.NeedsAttention(DriveBackupStatus.UNSUPPORTED, msg)
        }
        if (session.mode != AccountIdentityMode.GOOGLE_OAUTH_USER_CONTROLLED || session.subjectIdHash.isNullOrBlank()) {
            val msg = "Sign in with Google Identity before using Drive appDataFolder backup."
            _state.update { it.copy(status = DriveBackupStatus.AUTHORIZATION_REQUIRED, isBusy = false, statusMessage = msg) }
            return DriveBackupActionOutcome.NeedsAttention(DriveBackupStatus.AUTHORIZATION_REQUIRED, msg)
        }
        val consentRec = consentLedger.records[ConsentScope.GOOGLE_DRIVE_APPDATA]
        if (!consentLedger.hasActiveConsent(ConsentScope.GOOGLE_DRIVE_APPDATA)) {
            val st = if (consentRec != null && consentRec.updatedAtEpochMs > 0L) {
                DriveBackupStatus.CONSENT_REVOKED
            } else {
                DriveBackupStatus.READY_FOR_AUTHORIZATION
            }
            val msg = "Grant Google Drive appDataFolder backup consent before accessing Drive."
            _state.update { it.copy(status = st, isBusy = false, statusMessage = msg) }
            return DriveBackupActionOutcome.NeedsAttention(st, msg)
        }
        if (!isOnline) {
            val msg = "Device is offline. Local data & backups remain safe."
            _state.update { it.copy(status = DriveBackupStatus.OFFLINE, isBusy = false, statusMessage = msg) }
            return DriveBackupActionOutcome.NeedsAttention(DriveBackupStatus.OFFLINE, msg)
        }
        return null
    }

    private suspend fun resolveSubjectAndToken(session: AccountSessionState): Pair<String, String>? {
        val subject = session.subjectIdHash?.takeIf { it.isNotBlank() } ?: return null
        val token = authCoordinator.readUsableAccessToken(session)?.takeIf { it.isNotBlank() } ?: return null
        return subject to token
    }

    private fun missingAuthOutcome(): DriveBackupActionOutcome.NeedsAttention {
        val msg = "Authorize Google Drive (drive.appdata) access before running cloud backup or restore."
        _state.update {
            it.copy(
                status = DriveBackupStatus.AUTHORIZATION_REQUIRED,
                isBusy = false,
                statusMessage = msg,
                requiresReauthorization = true,
            )
        }
        return DriveBackupActionOutcome.NeedsAttention(DriveBackupStatus.AUTHORIZATION_REQUIRED, msg)
    }

    private suspend fun handleDriveFailure(err: Throwable): DriveBackupActionOutcome.NeedsAttention {
        if (err is CancellationException) throw err
        val driveEx = err as? DriveOperationException
        return when (driveEx?.category) {
            DriveErrorCategory.AUTH_REVOKED_OR_EXPIRED -> {
                authCoordinator.revokeDriveAuthorizationOnly()
                val msg = driveEx.message ?: "Google Drive authorization expired or revoked."
                _state.update {
                    it.copy(
                        status = DriveBackupStatus.CONSENT_REVOKED,
                        isBusy = false,
                        statusMessage = msg,
                        pendingRestore = null,
                        requiresReauthorization = true,
                    )
                }
                DriveBackupActionOutcome.NeedsAttention(DriveBackupStatus.CONSENT_REVOKED, msg)
            }
            else -> {
                val msg = err.message ?: "Google Drive operation failed safely; local data preserved."
                _state.update {
                    it.copy(
                        status = DriveBackupStatus.ERROR,
                        isBusy = false,
                        statusMessage = msg,
                        pendingRestore = null,
                    )
                }
                DriveBackupActionOutcome.NeedsAttention(DriveBackupStatus.ERROR, msg)
            }
        }
    }
}
