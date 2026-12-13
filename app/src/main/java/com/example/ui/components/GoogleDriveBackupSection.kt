package com.example.ui.components

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.connectivity.ConnectivityState
import com.example.i18n.driveBackupStatusLabel
import com.example.identity.AccountIdentityMode
import com.example.identity.AccountSessionState
import com.example.identity.ConsentScope
import com.example.identity.ProviderAuthStatus
import com.example.model.AppLanguage
import com.example.sync.DriveBackupFileMetadata
import com.example.sync.DriveBackupStatus
import com.example.sync.DriveBackupUiState
import com.example.ui.CuyaUiState
import com.example.ui.theme.LocalCuyaColors
import com.example.visuals.formatCompactBytes
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GoogleDriveBackupSection(
    state: CuyaUiState,
    connectivity: ConnectivityState,
    accountSession: AccountSessionState,
    driveState: DriveBackupUiState,
    activityContextResolver: (Context) -> Context?,
    onAuthorizeDrive: (Context?) -> Unit,
    onRefreshDriveBackups: () -> Unit,
    onBackupToDriveNow: () -> Unit,
    onPrepareDriveRestore: (DriveBackupFileMetadata?) -> Unit,
    onConfirmDriveRestore: () -> Unit,
    onDismissDriveRestore: () -> Unit,
    onDeleteDriveBackup: (String) -> Unit,
    onDisconnectDrive: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val extra = LocalCuyaColors.current
    val lang = state.preferences.language
    val isId = lang == AppLanguage.ID

    var confirmDeleteFileId by rememberSaveable { mutableStateOf<String?>(null) }

    val isSignedIn = accountSession.mode == AccountIdentityMode.GOOGLE_OAUTH_USER_CONTROLLED &&
        accountSession.authStatus == ProviderAuthStatus.CONNECTED_USER_AUTHORIZED &&
        !accountSession.subjectIdHash.isNullOrBlank()
    val hasDriveConsent = state.consentLedger.hasActiveConsent(ConsentScope.GOOGLE_DRIVE_APPDATA)
    val isAuthorized = driveState.status in setOf(
        DriveBackupStatus.CONNECTED,
        DriveBackupStatus.BACKUP_AVAILABLE,
        DriveBackupStatus.BACKUP_IN_PROGRESS,
        DriveBackupStatus.RESTORE_REQUIRES_CONFIRMATION,
    ) || (hasDriveConsent && isSignedIn && !driveState.requiresReauthorization && driveState.latestBackup != null)

    val (badgeBg, badgeFg) = when (driveState.status) {
        DriveBackupStatus.CONNECTED,
        DriveBackupStatus.BACKUP_AVAILABLE,
        -> extra.success.copy(alpha = 0.14f) to extra.success
        DriveBackupStatus.BACKUP_IN_PROGRESS,
        DriveBackupStatus.READY_FOR_AUTHORIZATION,
        -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        DriveBackupStatus.AUTHORIZATION_REQUIRED,
        DriveBackupStatus.RESTORE_REQUIRES_CONFIRMATION,
        DriveBackupStatus.CONSENT_REVOKED,
        -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        DriveBackupStatus.CONFIGURATION_REQUIRED,
        DriveBackupStatus.ERROR,
        -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.error
        DriveBackupStatus.NOT_CONFIGURED,
        DriveBackupStatus.OFFLINE,
        DriveBackupStatus.UNSUPPORTED,
        -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }

    val formattedTime = remember(driveState.lastSuccessfulBackupAtEpochMs, driveState.latestBackup?.modifiedTimeIso, isId) {
        when {
            driveState.lastSuccessfulBackupAtEpochMs > 0L -> {
                val locale = if (isId) Locale.forLanguageTag("id-ID") else Locale.US
                SimpleDateFormat("d MMM yyyy • HH:mm", locale).format(Date(driveState.lastSuccessfulBackupAtEpochMs))
            }
            !driveState.latestBackup?.modifiedTimeIso.isNullOrBlank() -> driveState.latestBackup!!.modifiedTimeIso
            else -> if (isId) "Belum ada cadangan cloud" else "No cloud backup yet"
        }
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = extra.surfaceTinted,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("google_drive_appdata_section"),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isAuthorized) Icons.Outlined.CloudDone else Icons.Outlined.CloudOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Text(
                        text = if (isId) "Cadangan Google Drive (appDataFolder)" else "Google Drive Backup (appDataFolder)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Surface(shape = CircleShape, color = badgeBg) {
                    Text(
                        text = driveBackupStatusLabel(driveState.status, lang),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = badgeFg,
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                            .testTag("drive_backup_status_badge"),
                    )
                }
            }

            Text(
                text = driveState.statusMessage.ifBlank {
                    if (isId) {
                        "Izin terpisah (hanya scope drive.appdata). Tidak pernah membaca atau mengakses file Drive pribadi lainnya."
                    } else {
                        "Separate opt-in authorization (drive.appdata scope only). Never reads or accesses any other Drive files."
                    }
                },
                style = MaterialTheme.typography.bodySmall,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (driveState.isBusy) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("drive_backup_progress"),
                )
            }

            val latest = driveState.latestBackup
            val shaLabel = when {
                latest?.contentSha256Hex != null ->
                    if (isId) "SHA-256 terverifikasi (${latest.contentSha256Hex!!.take(12)}…)" else "SHA-256 verified (${latest.contentSha256Hex!!.take(12)}…)"
                driveState.lastIntegrityVerified ->
                    if (isId) "Integritas SHA-256 terverifikasi" else "SHA-256 integrity verified"
                else -> if (isId) "Belum diverifikasi" else "Not verified yet"
            }
            val sizeLabel = if (driveState.lastBackupSizeBytes > 0L) {
                formatCompactBytes(driveState.lastBackupSizeBytes)
            } else if ((latest?.sizeBytes ?: 0L) > 0L) {
                formatCompactBytes(latest!!.sizeBytes)
            } else {
                "-"
            }
            Text(
                text = if (isId) {
                    "Cadangan terakhir: $formattedTime • Ukuran: $sizeLabel • Integritas: $shaLabel"
                } else {
                    "Last backup: $formattedTime • Size: $sizeLabel • Integrity: $shaLabel"
                },
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.primary,
            )

            Text(
                text = if (isId) {
                    "Diunggah ke appDataFolder: preferensi tampilan, progres topik, kuis, bookmark, refleksi, simulasi, eksperimen, Knowledge Vault, & kalibrasi. Tetap Lokal-Saja: token Keystore, API key AI, cache web Open Knowledge, & paket CDN."
                } else {
                    "Uploaded to appDataFolder: preferences, lesson progress, quizzes, bookmarks, reflections, simulations, experiments, Vault notes & calibration. Local-Only: Keystore tokens, AI API keys, Open Knowledge web cache & CDN packs."
                },
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            val showAuthorizeAction = !isAuthorized ||
                driveState.status in setOf(
                    DriveBackupStatus.NOT_CONFIGURED,
                    DriveBackupStatus.CONFIGURATION_REQUIRED,
                    DriveBackupStatus.READY_FOR_AUTHORIZATION,
                    DriveBackupStatus.AUTHORIZATION_REQUIRED,
                    DriveBackupStatus.CONSENT_REVOKED,
                )

            if (showAuthorizeAction) {
                Button(
                    onClick = { onAuthorizeDrive(activityContextResolver(context)) },
                    enabled = !driveState.isBusy &&
                        driveState.status != DriveBackupStatus.NOT_CONFIGURED &&
                        driveState.status != DriveBackupStatus.CONFIGURATION_REQUIRED &&
                        driveState.status != DriveBackupStatus.UNSUPPORTED &&
                        connectivity.isOnline,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("drive_authorize_button"),
                ) {
                    Text(
                        text = when {
                            !isSignedIn && isId -> "Masuk Google Dahulu Sebelum Otorisasi Drive"
                            !isSignedIn -> "Sign in with Google Before Authorizing Drive"
                            isId -> "Otorisasi Cadangan Google Drive (drive.appdata)"
                            else -> "Authorize Google Drive Backup (drive.appdata)"
                        },
                    )
                }
            }

            if (isAuthorized || latest != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = onBackupToDriveNow,
                        enabled = !driveState.isBusy && connectivity.isOnline && isSignedIn,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("drive_backup_now_button"),
                    ) {
                        Icon(Icons.Outlined.Backup, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isId) "Cadangkan" else "Backup Now", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onPrepareDriveRestore(latest) },
                        enabled = !driveState.isBusy && connectivity.isOnline && isSignedIn,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("drive_restore_cloud_button"),
                    ) {
                        Icon(Icons.Outlined.Restore, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isId) "Pulihkan" else "Restore", maxLines = 1)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onRefreshDriveBackups,
                        enabled = !driveState.isBusy && connectivity.isOnline && isSignedIn,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("drive_refresh_list_button"),
                    ) {
                        Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isId) "Cek Cloud" else "Refresh", maxLines = 1)
                    }
                    if (latest != null) {
                        OutlinedButton(
                            onClick = { confirmDeleteFileId = latest.id },
                            enabled = !driveState.isBusy && connectivity.isOnline && isSignedIn,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("drive_delete_backup_button"),
                        ) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isId) "Hapus Cloud" else "Delete Cloud", maxLines = 1)
                        }
                    }
                }
                OutlinedButton(
                    onClick = onDisconnectDrive,
                    enabled = !driveState.isBusy,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("drive_disconnect_button"),
                ) {
                    Text(if (isId) "Putuskan Google Drive & Cabut Token" else "Disconnect Google Drive & Revoke Token")
                }
            }

            Text(
                text = if (isId) {
                    "Cabut akses eksternal kapan saja: Akun Google -> Keamanan -> Aplikasi & layanan pihak ketiga, atau Google Drive -> Setelan -> Kelola Aplikasi -> CUYA DAILY."
                } else {
                    "Revoke externally anytime: Google Account -> Security -> Third-party apps & services, or Google Drive -> Settings -> Manage Apps -> CUYA DAILY."
                },
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
    }

    val pending = driveState.pendingRestore
    if (pending != null) {
        val env = pending.verifiedEnvelope
        val completedTopics = env.activity.progress.values.count { it.isCompleted }
        val vaultCount = env.activity.vaultNotes.size
        val bookmarksCount = env.activity.bookmarks.size
        val shaSummary = env.contentSha256Hex?.take(16)?.let { "$it…" } ?: "legacy"
        val exportedDate = if (env.exportedAtEpochMs > 0L) {
            val locale = if (isId) Locale.forLanguageTag("id-ID") else Locale.US
            SimpleDateFormat("d MMM yyyy • HH:mm", locale).format(Date(env.exportedAtEpochMs))
        } else {
            pending.fileMetadata.modifiedTimeIso.ifBlank { "-" }
        }
        ConfirmDialog(
            open = true,
            title = if (isId) "Pulihkan Cadangan Google Drive?" else "Restore Google Drive Backup?",
            body = if (isId) {
                "File: ${pending.fileMetadata.name}\nTanggal: $exportedDate\nUkuran: ${formatCompactBytes(pending.rawByteSize.toLong())}\nIntegritas: SHA-256 terverifikasi ($shaSummary, skema v${env.schemaVersion})\nIsi: $completedTopics topik selesai, $bookmarksCount bookmark, $vaultCount catatan Vault.\n\nData lokal saat ini akan diganti jika Anda mengonfirmasi."
            } else {
                "File: ${pending.fileMetadata.name}\nTimestamp: $exportedDate\nSize: ${formatCompactBytes(pending.rawByteSize.toLong())}\nIntegrity: SHA-256 verified ($shaSummary, schema v${env.schemaVersion})\nContents: $completedTopics completed lessons, $bookmarksCount bookmarks, $vaultCount Vault notes.\n\nYour current local data will be replaced if you confirm."
            },
            confirmLabel = if (isId) "Konfirmasi Pulihkan" else "Confirm Restore",
            cancelLabel = if (isId) "Batal" else "Cancel",
            destructive = true,
            onCancel = onDismissDriveRestore,
            onConfirm = onConfirmDriveRestore,
        )
    }

    val deleteTargetId = confirmDeleteFileId
    ConfirmDialog(
        open = deleteTargetId != null,
        title = if (isId) "Hapus Cadangan di Google Drive?" else "Delete Google Drive Backup?",
        body = if (isId) {
            "File cadangan di appDataFolder akan dihapus dari Google Drive Anda. Data belajar lokal di perangkat ini TIDAK akan dihapus."
        } else {
            "The backup file in your Google Drive appDataFolder will be deleted. Local learning data on this device will NOT be affected."
        },
        confirmLabel = if (isId) "Hapus dari Drive" else "Delete from Drive",
        cancelLabel = if (isId) "Batal" else "Cancel",
        destructive = true,
        onCancel = { confirmDeleteFileId = null },
        onConfirm = {
            if (deleteTargetId != null) {
                onDeleteDriveBackup(deleteTargetId)
            }
            confirmDeleteFileId = null
        },
    )
}
