package com.example.sync

import com.example.core.contracts.CUYA_CONTRACTS_SCHEMA_VERSION
import com.example.core.contracts.isValidSafeHttpsUrl
import com.example.core.contracts.verifyPublicHttpsHost
import com.example.identity.AccountIdentityMode
import com.example.identity.AccountSessionState
import com.example.identity.ConsentLedger
import com.example.identity.ConsentScope
import com.example.identity.DRIVE_APPDATA_VAULT_PROVIDER_ID
import com.example.identity.SecureTokenVault
import com.example.integrations.CuyaBackupEnvelope
import com.example.integrations.sanitizeBackupEnvelope
import com.example.knowledge.sha256Hex
import com.example.model.StoredActivityData
import com.example.model.UserPreferences
import com.example.runtime.ConflictResolutionEngine
import com.example.runtime.ConflictResolutionStrategy
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.URL
import java.security.MessageDigest

const val DRIVE_APPDATA_SCOPE = "https://www.googleapis.com/auth/drive.appdata"
private const val MAX_SYNC_PAYLOAD_BYTES = 2 * 1024 * 1024
private const val MAX_PENDING_MUTATIONS = 20
private val DRIVE_FILE_ID_REGEX = Regex("^[a-zA-Z0-9_-]{8,128}$")

private val syncJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

@Serializable
enum class CloudSyncStatus {
    DISABLED_LOCAL_ONLY,
    MISSING_CONSENT,
    OWNER_ACTION_REQUIRED,
    OFFLINE_QUEUED,
    SYNCED,
    ERROR,
}

@Serializable
data class CloudSyncSnapshot(
    val schemaVersion: Int = CUYA_CONTRACTS_SCHEMA_VERSION,
    val accountKeyHash: String,
    val revisionEpochMs: Long,
    val deviceLabel: String = "android",
    val preferences: UserPreferences,
    val activity: StoredActivityData,
    val contentSha256Hex: String? = null,
)

fun computeSyncSnapshotChecksum(snapshot: CloudSyncSnapshot): String {
    val canonical = syncJson.encodeToString(snapshot.copy(contentSha256Hex = null))
    return sha256Hex(canonical.toByteArray(Charsets.UTF_8))
}

@Serializable
data class PendingSyncMutation(
    val mutationId: String,
    val accountKeyHash: String,
    val queuedAtEpochMs: Long,
    val summaryLabel: String,
)

data class CloudSyncOperationReport(
    val status: CloudSyncStatus,
    val message: String,
    val accountKeyHash: String? = null,
    val mergedRevisionEpochMs: Long = 0L,
    val pendingMutationsCount: Int = 0,
    val mergedActivity: StoredActivityData? = null,
    val isRp0Guaranteed: Boolean = true,
)

interface CloudSyncAdapter {
    val adapterId: String
    val isConfiguredInBuild: Boolean
    suspend fun pullLatestSnapshot(accountKeyHash: String, authToken: String?): Result<CloudSyncSnapshot?>
    suspend fun pushSnapshot(snapshot: CloudSyncSnapshot, authToken: String?): Result<CloudSyncSnapshot>
}

/**
 * Default Rp0 unconfigured sync adapter: honestly explains that automatic cloud sync
 * is waiting on owner OAuth/backend provisioning while SAF Drive backup works immediately.
 */
class LocalSafNullSyncAdapter : CloudSyncAdapter {
    override val adapterId: String = "local_saf_unconfigured"
    override val isConfiguredInBuild: Boolean = false

    override suspend fun pullLatestSnapshot(accountKeyHash: String, authToken: String?): Result<CloudSyncSnapshot?> =
        Result.failure(IllegalStateException("OWNER_ACTION_REQUIRED: Remote cloud sync adapter is not provisioned."))

    override suspend fun pushSnapshot(snapshot: CloudSyncSnapshot, authToken: String?): Result<CloudSyncSnapshot> =
        Result.failure(IllegalStateException("OWNER_ACTION_REQUIRED: Remote cloud sync adapter is not provisioned."))
}

/**
 * Official Google Drive `appDataFolder` REST API adapter contract (HTTPS-only, bounded payload, Rp0 personal quota).
 * Remains explicitly gated (`isConfiguredInBuild = false`) unless the build provisions both Google OAuth
 * and an explicit `drive.appdata` OAuth access token flow (distinct from Credential Manager's OIDC ID token).
 * Not yet live-tested against Google Drive servers.
 */
class GoogleDriveAppDataContractAdapter(
    private val isDriveAppDataProvisionedInBuild: Boolean = false,
    private val hostAddressResolver: (String) -> List<InetAddress> = {
        InetAddress.getAllByName(it).toList()
    },
) : CloudSyncAdapter {
    override val adapterId: String = "google_drive_appdata"
    override val isConfiguredInBuild: Boolean = isDriveAppDataProvisionedInBuild

    private fun checkHttpSuccessOrAuthError(code: Int, contextLabel: String) {
        if (code == 401 || code == 403) {
            throw SecurityException("Google Drive authorization expired or revoked (HTTP $code). Re-authorize drive.appdata access.")
        }
        require(code in 200..299) { "$contextLabel returned HTTP $code" }
    }

    private fun findSnapshotFileId(accountKeyHash: String, token: String): String? {
        val listUrl = "https://www.googleapis.com/drive/v3/files?spaces=appDataFolder&q=name%3D%27cuya_snapshot_${accountKeyHash.take(16)}.json%27&fields=files(id,name,modifiedTime)"
        verifyPublicHttpsHost(listUrl, hostAddressResolver)
        val conn = (URL(listUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 12_000
            instanceFollowRedirects = false
            setRequestProperty("Authorization", "Bearer $token")
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "CUYA-DAILY-Android/1.8 (drive-appdata)")
        }
        return try {
            checkHttpSuccessOrAuthError(conn.responseCode, "Drive appData list")
            val raw = readBoundedUtf8(conn.inputStream, MAX_SYNC_PAYLOAD_BYTES)
            val id = Regex("\"id\"\\s*:\\s*\"([a-zA-Z0-9_-]+)\"").find(raw)?.groupValues?.getOrNull(1)
            id?.takeIf { DRIVE_FILE_ID_REGEX.matches(it) }
        } finally {
            conn.disconnect()
        }
    }

    override suspend fun pullLatestSnapshot(accountKeyHash: String, authToken: String?): Result<CloudSyncSnapshot?> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(isConfiguredInBuild) {
                    "OWNER_ACTION_REQUIRED: Google Drive appDataFolder sync is not enabled in this build."
                }
                val token = authToken?.trim().orEmpty()
                require(token.isNotEmpty()) {
                    "Google OAuth access token with drive.appdata scope is required."
                }
                val fileId = findSnapshotFileId(accountKeyHash, token)
                if (fileId.isNullOrBlank()) return@runCatching null
                require(DRIVE_FILE_ID_REGEX.matches(fileId)) {
                    "Rejected malformed Drive file identifier."
                }

                val downloadUrl = "https://www.googleapis.com/drive/v3/files/$fileId?alt=media"
                verifyPublicHttpsHost(downloadUrl, hostAddressResolver)
                val dlConn = (URL(downloadUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 10_000
                    readTimeout = 15_000
                    instanceFollowRedirects = false
                    setRequestProperty("Authorization", "Bearer $token")
                    setRequestProperty("User-Agent", "CUYA-DAILY-Android/1.8 (drive-appdata)")
                }
                try {
                    checkHttpSuccessOrAuthError(dlConn.responseCode, "Drive appData read")
                    val payload = readBoundedUtf8(dlConn.inputStream, MAX_SYNC_PAYLOAD_BYTES)
                    syncJson.decodeFromString<CloudSyncSnapshot>(payload)
                } finally {
                    dlConn.disconnect()
                }
            }
        }

    override suspend fun pushSnapshot(snapshot: CloudSyncSnapshot, authToken: String?): Result<CloudSyncSnapshot> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(isConfiguredInBuild) {
                    "OWNER_ACTION_REQUIRED: Google Drive appDataFolder sync is not enabled in this build."
                }
                val token = authToken?.trim().orEmpty()
                require(token.isNotEmpty()) {
                    "Google OAuth access token with drive.appdata scope is required."
                }
                val signedSnapshot = snapshot.copy(
                    contentSha256Hex = snapshot.contentSha256Hex ?: computeSyncSnapshotChecksum(snapshot),
                )
                val bodyBytes = syncJson.encodeToString(signedSnapshot).toByteArray(Charsets.UTF_8)
                require(bodyBytes.size <= MAX_SYNC_PAYLOAD_BYTES) {
                    "Snapshot exceeds 2 MB sync safety limit."
                }
                val existingFileId = findSnapshotFileId(signedSnapshot.accountKeyHash, token)
                val boundary = "cuya_sync_${signedSnapshot.revisionEpochMs}"
                val metaJson = if (existingFileId.isNullOrBlank()) {
                    """{"name":"cuya_snapshot_${signedSnapshot.accountKeyHash.take(16)}.json","parents":["appDataFolder"]}"""
                } else {
                    """{"name":"cuya_snapshot_${signedSnapshot.accountKeyHash.take(16)}.json"}"""
                }
                val multipart = buildString {
                    append("--$boundary\r\n")
                    append("Content-Type: application/json; charset=UTF-8\r\n\r\n")
                    append(metaJson)
                    append("\r\n--$boundary\r\n")
                    append("Content-Type: application/json; charset=UTF-8\r\n\r\n")
                    append(bodyBytes.toString(Charsets.UTF_8))
                    append("\r\n--$boundary--")
                }.toByteArray(Charsets.UTF_8)

                val uploadUrl = if (existingFileId.isNullOrBlank()) {
                    "https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart"
                } else {
                    "https://www.googleapis.com/upload/drive/v3/files/$existingFileId?uploadType=multipart"
                }
                verifyPublicHttpsHost(uploadUrl, hostAddressResolver)
                val conn = (URL(uploadUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = if (existingFileId.isNullOrBlank()) "POST" else "PATCH"
                    doOutput = true
                    connectTimeout = 10_000
                    readTimeout = 15_000
                    instanceFollowRedirects = false
                    setRequestProperty("Authorization", "Bearer $token")
                    setRequestProperty("Content-Type", "multipart/related; boundary=$boundary")
                    setRequestProperty("User-Agent", "CUYA-DAILY-Android/1.8 (drive-appdata)")
                }
                try {
                    conn.outputStream.use { it.write(multipart) }
                    checkHttpSuccessOrAuthError(conn.responseCode, "Drive appData upload")
                    signedSnapshot
                } finally {
                    conn.disconnect()
                }
            }
        }

    private fun readBoundedUtf8(stream: InputStream, maxBytes: Int): String {
        val out = ByteArrayOutputStream()
        val buf = ByteArray(4096)
        var total = 0
        stream.use { input ->
            while (true) {
                val read = input.read(buf, 0, minOf(buf.size, (maxBytes + 1) - total))
                if (read <= 0) break
                total += read
                require(total <= maxBytes) { "Cloud sync payload exceeded $maxBytes bytes." }
                out.write(buf, 0, read)
            }
        }
        return out.toString(Charsets.UTF_8.name())
    }
}

/**
 * Coordinates optional multi-device synchronization with strict account isolation,
 * offline mutation queueing, schema validation, and deterministic conflict merge.
 */
class SyncEngineCoordinator(
    private val adapter: CloudSyncAdapter = LocalSafNullSyncAdapter(),
    private val tokenVault: SecureTokenVault? = null,
    private val clockEpochMs: () -> Long = { System.currentTimeMillis() },
) {
    private val syncMutex = Mutex()
    private val pendingMutations = ArrayList<PendingSyncMutation>()

    fun computeAccountKeyHash(subjectIdHash: String): String =
        sha256Hex("cuya_sync_acct:${subjectIdHash.trim()}".toByteArray(Charsets.UTF_8)).take(32)

    fun pendingQueueSnapshot(): List<PendingSyncMutation> = synchronized(pendingMutations) {
        pendingMutations.toList()
    }

    fun queueLocalMutation(
        accountSubjectHash: String?,
        summaryLabel: String,
        nowEpochMs: Long = clockEpochMs(),
    ) {
        val acct = accountSubjectHash?.trim()?.takeIf { it.isNotEmpty() } ?: return
        val keyHash = computeAccountKeyHash(acct)
        synchronized(pendingMutations) {
            if (pendingMutations.size >= MAX_PENDING_MUTATIONS) {
                pendingMutations.removeAt(0)
            }
            pendingMutations += PendingSyncMutation(
                mutationId = "mut_$nowEpochMs",
                accountKeyHash = keyHash,
                queuedAtEpochMs = nowEpochMs,
                summaryLabel = summaryLabel.trim().take(80),
            )
        }
    }

    fun clearPendingMutationsForSubject(accountSubjectHash: String?) {
        val acct = accountSubjectHash?.trim()?.takeIf { it.isNotEmpty() } ?: return
        val keyHash = computeAccountKeyHash(acct)
        synchronized(pendingMutations) {
            pendingMutations.removeAll { it.accountKeyHash == keyHash }
        }
    }

    fun clearAllPendingMutations() {
        synchronized(pendingMutations) {
            pendingMutations.clear()
        }
    }

    suspend fun syncNow(
        session: AccountSessionState,
        consentLedger: ConsentLedger,
        isOnline: Boolean,
        localPreferences: UserPreferences,
        localActivity: StoredActivityData,
        authScopeTokenProviderId: String = DRIVE_APPDATA_VAULT_PROVIDER_ID,
    ): CloudSyncOperationReport = syncMutex.withLock {
        val now = clockEpochMs()
        if (session.mode != AccountIdentityMode.GOOGLE_OAUTH_USER_CONTROLLED || session.subjectIdHash.isNullOrBlank()) {
            return@withLock CloudSyncOperationReport(
                status = CloudSyncStatus.DISABLED_LOCAL_ONLY,
                message = "Local-only mode active; no cloud sync triggered.",
                pendingMutationsCount = pendingQueueSnapshot().size,
            )
        }
        if (!consentLedger.hasActiveConsent(ConsentScope.MULTI_DEVICE_SYNC)) {
            return@withLock CloudSyncOperationReport(
                status = CloudSyncStatus.MISSING_CONSENT,
                message = "Grant MULTI_DEVICE_SYNC consent before synchronizing.",
                pendingMutationsCount = pendingQueueSnapshot().size,
            )
        }

        val accountKey = computeAccountKeyHash(session.subjectIdHash)
        if (!isOnline) {
            queueLocalMutation(session.subjectIdHash, "offline_sync_request", now)
            return@withLock CloudSyncOperationReport(
                status = CloudSyncStatus.OFFLINE_QUEUED,
                message = "Device offline; local changes stay safe and sync request is queued.",
                accountKeyHash = accountKey,
                pendingMutationsCount = pendingQueueSnapshot().count { it.accountKeyHash == accountKey },
            )
        }

        if (!adapter.isConfiguredInBuild) {
            return@withLock CloudSyncOperationReport(
                status = CloudSyncStatus.OWNER_ACTION_REQUIRED,
                message = "OWNER_ACTION_REQUIRED: Cloud sync backend/Drive scope is not provisioned yet. Use SAF JSON Backup at Rp0.",
                accountKeyHash = accountKey,
                pendingMutationsCount = pendingQueueSnapshot().count { it.accountKeyHash == accountKey },
            )
        }

        val token = tokenVault?.readSecretToken(authScopeTokenProviderId, now)
        val pullResult = try {
            adapter.pullLatestSnapshot(accountKey, token)
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (t: Throwable) {
            Result.failure(t)
        }

        if (pullResult.isFailure) {
            return@withLock CloudSyncOperationReport(
                status = CloudSyncStatus.ERROR,
                message = "Cloud pull failed safely: ${pullResult.exceptionOrNull()?.message ?: "Unknown error"}",
                accountKeyHash = accountKey,
                pendingMutationsCount = pendingQueueSnapshot().count { it.accountKeyHash == accountKey },
            )
        }

        val remote = pullResult.getOrNull()
        val mergedActivity = if (remote != null) {
            if (remote.accountKeyHash != accountKey) {
                return@withLock CloudSyncOperationReport(
                    status = CloudSyncStatus.ERROR,
                    message = "Account isolation rejected snapshot belonging to a different account key.",
                    accountKeyHash = accountKey,
                )
            }
            if (remote.schemaVersion != CUYA_CONTRACTS_SCHEMA_VERSION) {
                return@withLock CloudSyncOperationReport(
                    status = CloudSyncStatus.ERROR,
                    message = "Unsupported remote sync schemaVersion=${remote.schemaVersion}.",
                    accountKeyHash = accountKey,
                )
            }
            val expectedRemoteSha = remote.contentSha256Hex?.trim()?.lowercase()
            if (!expectedRemoteSha.isNullOrEmpty()) {
                val actualRemoteSha = computeSyncSnapshotChecksum(remote)
                val integrityOk = expectedRemoteSha.length == 64 && MessageDigest.isEqual(
                    actualRemoteSha.toByteArray(Charsets.UTF_8),
                    expectedRemoteSha.toByteArray(Charsets.UTF_8),
                )
                if (!integrityOk) {
                    return@withLock CloudSyncOperationReport(
                        status = CloudSyncStatus.ERROR,
                        message = "Remote snapshot integrity verification failed (SHA-256 mismatch).",
                        accountKeyHash = accountKey,
                    )
                }
            }
            val safeRemote = sanitizeBackupEnvelope(
                CuyaBackupEnvelope(
                    schemaVersion = remote.schemaVersion,
                    preferences = remote.preferences,
                    activity = remote.activity,
                ),
            )
            ConflictResolutionEngine.mergeStoredActivity(
                local = localActivity,
                remote = safeRemote.activity,
                strategy = ConflictResolutionStrategy.MERGE_PROTECT_COMPLETION,
            )
        } else {
            localActivity
        }

        val unsignedOutgoing = CloudSyncSnapshot(
            schemaVersion = CUYA_CONTRACTS_SCHEMA_VERSION,
            accountKeyHash = accountKey,
            revisionEpochMs = now,
            preferences = localPreferences.copy(lastCloudSyncEpochMs = now),
            activity = mergedActivity,
        )
        val outgoing = unsignedOutgoing.copy(
            contentSha256Hex = computeSyncSnapshotChecksum(unsignedOutgoing),
        )

        val pushResult = try {
            adapter.pushSnapshot(outgoing, token)
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (t: Throwable) {
            Result.failure(t)
        }

        if (pushResult.isFailure) {
            return@withLock CloudSyncOperationReport(
                status = CloudSyncStatus.ERROR,
                message = "Cloud push failed safely: ${pushResult.exceptionOrNull()?.message ?: "Unknown error"}",
                accountKeyHash = accountKey,
                mergedActivity = mergedActivity,
            )
        }

        synchronized(pendingMutations) {
            pendingMutations.removeAll { it.accountKeyHash == accountKey }
        }

        CloudSyncOperationReport(
            status = CloudSyncStatus.SYNCED,
            message = "Synchronized safely for isolated account ${accountKey.take(10)}…",
            accountKeyHash = accountKey,
            mergedRevisionEpochMs = now,
            pendingMutationsCount = pendingQueueSnapshot().size,
            mergedActivity = mergedActivity,
        )
    }
}
