package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import com.example.connectivity.ConnectivityState
import com.example.connectivity.ConnectivityStatus
import com.example.connectivity.IntegrationDashboardStatus
import com.example.connectivity.IntegrationReadinessEvaluator
import com.example.connectivity.IntegrationReadinessSnapshot
import com.example.connectivity.IntegrationServiceId
import com.example.connectivity.ServiceDiagnosticResult
import com.example.i18n.cloudSyncStatusLabel
import com.example.identity.AccountIdentityMode
import com.example.identity.AccountSessionState
import com.example.identity.ProviderAuthStatus
import com.example.integrations.CalendarEventWindow
import com.example.integrations.ConfigFieldStatus
import com.example.integrations.CuyaBackupEnvelope
import com.example.integrations.OwnerBuildIntegrationAudit
import com.example.integrations.OwnerIntegrationConfig
import com.example.integrations.buildProgressCsvReport
import com.example.integrations.computeCalendarEventWindow
import com.example.integrations.decodeAndValidateBackup
import com.example.integrations.encodeCuyaBackup
import com.example.integrations.launchCalendarSchedule
import com.example.integrations.launchGmailDraft
import com.example.integrations.launchMapsDiscovery
import com.example.integrations.readBoundedBackupUtf8
import com.example.intelligence.AiProviderDescriptor
import com.example.intelligence.AiRouterDiagnosticEntry
import com.example.intelligence.IntelligenceProviderCatalog
import com.example.model.AppLanguage
import com.example.sync.CloudSyncOperationReport
import com.example.sync.DriveBackupFileMetadata
import com.example.sync.DriveBackupUiState
import com.example.ui.CuyaUiState
import com.example.ui.StorageCacheSummary
import com.example.ui.theme.LocalCuyaColors
import com.example.updates.UpdateCycleReport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private tailrec fun Context.findActivityContextOrSelf(): Context = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext?.findActivityContextOrSelf() ?: this
    else -> this
}

@Composable
fun ConnectedServicesCard(
    state: CuyaUiState,
    connectivity: ConnectivityState,
    lastDiagnostic: ServiceDiagnosticResult?,
    isDiagnosticRunning: Boolean,
    onRunDiagnostic: () -> Unit,
    onRestoreBackup: (CuyaBackupEnvelope) -> Unit,
    onShowNotice: (String) -> Unit,
    modifier: Modifier = Modifier,
    accountSession: AccountSessionState = AccountSessionState(),
    cloudSyncReport: CloudSyncOperationReport? = null,
    driveBackupState: DriveBackupUiState = DriveBackupUiState(),
    storageSummary: StorageCacheSummary = StorageCacheSummary(),
    providerDescriptors: List<AiProviderDescriptor> = IntelligenceProviderCatalog.defaults(),
    aiRouterDiagnostics: List<AiRouterDiagnosticEntry> = emptyList(),
    remoteUpdateReport: UpdateCycleReport? = null,
    buildAudit: OwnerBuildIntegrationAudit = OwnerIntegrationConfig.auditFromBuildConfig(),
    deviceSupportsCredentialManager: Boolean = true,
    onSignInWithGoogle: (Context?) -> Unit = {},
    onDisconnectGoogle: () -> Unit = {},
    onTriggerCloudSync: () -> Unit = {},
    onAuthorizeDrive: (Context?) -> Unit = {},
    onRefreshDriveBackups: () -> Unit = {},
    onBackupToDriveNow: () -> Unit = {},
    onPrepareDriveRestore: (DriveBackupFileMetadata?) -> Unit = {},
    onConfirmDriveRestore: () -> Unit = {},
    onDismissDriveRestore: () -> Unit = {},
    onDeleteDriveBackup: (String) -> Unit = {},
    onDisconnectDrive: () -> Unit = {},
    onClearOpenKnowledgeCache: () -> Unit = {},
    onOpenAiGovernance: () -> Unit = {},
    onOpenContentUpdates: () -> Unit = {},
) {
    val context = LocalContext.current
    val appContext = remember(context) { context.applicationContext }
    val ioScope = rememberCoroutineScope()
    val extra = LocalCuyaColors.current
    val isId = state.preferences.language == AppLanguage.ID

    var pendingRestore by remember { mutableStateOf<CuyaBackupEnvelope?>(null) }
    var pendingCalendarWindow by remember { mutableStateOf<CalendarEventWindow?>(null) }
    var showDiagnostics by rememberSaveable { mutableStateOf(false) }
    var showIntegrationMatrix by rememberSaveable { mutableStateOf(true) }

    val readinessSnapshot = remember(
        state.preferences,
        state.consentLedger,
        accountSession,
        providerDescriptors,
        aiRouterDiagnostics,
        cloudSyncReport,
        driveBackupState,
        remoteUpdateReport,
        buildAudit,
        deviceSupportsCredentialManager,
    ) {
        val driveProvisioned = buildAudit.googleWebClientId.status == ConfigFieldStatus.VALID
        IntegrationReadinessEvaluator.evaluate(
            language = state.preferences.language,
            buildAudit = buildAudit,
            preferences = state.preferences,
            consentLedger = state.consentLedger,
            accountSession = accountSession,
            providerDescriptors = providerDescriptors,
            aiRouterDiagnostics = aiRouterDiagnostics,
            cloudSyncReport = cloudSyncReport,
            remoteUpdateReport = remoteUpdateReport,
            isDriveAppDataProvisionedInBuild = driveProvisioned,
            isCloudSyncBackendProvisioned = driveProvisioned,
            deviceSupportsCredentialManager = deviceSupportsCredentialManager,
            driveBackupState = driveBackupState,
        )
    }

    val saveBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val prefsSnapshot = state.preferences
        val activitySnapshot = state.activity
        ioScope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    val payload = encodeCuyaBackup(prefsSnapshot, activitySnapshot)
                    appContext.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use {
                        it.write(payload)
                    } ?: error("Unable to open destination")
                }.isSuccess
            }
            onShowNotice(
                when {
                    ok && isId -> "Cadangan JSON berhasil disimpan ke lokasi pilihan"
                    ok -> "JSON backup saved to your chosen location"
                    isId -> "Gagal menyimpan cadangan"
                    else -> "Failed to save backup"
                },
            )
        }
    }

    val openBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        ioScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val raw = appContext.contentResolver.openInputStream(uri)?.use { stream ->
                        readBoundedBackupUtf8(stream).getOrThrow()
                    } ?: error("Unable to open backup file")
                    decodeAndValidateBackup(raw).getOrThrow()
                }
            }
            result.onSuccess { envelope ->
                pendingRestore = envelope
            }.onFailure { err ->
                onShowNotice(
                    if (isId) "Cadangan tidak valid: ${err.message.orEmpty()}"
                    else "Invalid backup: ${err.message.orEmpty()}",
                )
            }
        }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val lessonsSnapshot = state.lessons
        val langSnapshot = state.preferences.language
        ioScope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    val csv = buildProgressCsvReport(lessonsSnapshot, langSnapshot)
                    appContext.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use {
                        it.write(csv)
                    } ?: error("Unable to open CSV destination")
                }.isSuccess
            }
            onShowNotice(
                when {
                    ok && isId -> "File CSV tersimpan (belum diunggah ke Google Sheets)"
                    ok -> "CSV file saved (not uploaded to Google Sheets)"
                    isId -> "Gagal mengekspor laporan CSV"
                    else -> "Failed to export CSV report"
                },
            )
        }
    }

    val statusLabel = when (connectivity.status) {
        ConnectivityStatus.CONNECTED -> if (isId) "Terhubung" else "Connected"
        ConnectivityStatus.LIMITED -> if (isId) "Terbatas" else "Limited"
        ConnectivityStatus.CHECKING -> if (isId) "Memeriksa" else "Checking"
        ConnectivityStatus.OFFLINE -> if (isId) "Offline" else "Offline"
    }
    val statusColor = when (connectivity.status) {
        ConnectivityStatus.CONNECTED -> extra.success
        ConnectivityStatus.LIMITED -> MaterialTheme.colorScheme.tertiary
        ConnectivityStatus.CHECKING -> MaterialTheme.colorScheme.primary
        ConnectivityStatus.OFFLINE -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isId) "Layanan Terhubung" else "Connected Services",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (isId) {
                            "Cadangan & integrasi Google opsional tanpa izin luas (Rp0)."
                        } else {
                            "Optional backups & Google integrations with zero broad scopes (Rp0)."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TextButton(
                    onClick = { showDiagnostics = !showDiagnostics },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("toggle_diagnostics_button"),
                ) {
                    Text(
                        text = when {
                            showDiagnostics && isId -> "Tutup Info"
                            showDiagnostics -> "Hide Info"
                            isId -> "Diagnostik"
                            else -> "Diagnostics"
                        },
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            // Organized technical diagnostics (hidden from ordinary view until expanded)
            if (showDiagnostics) {
                val d = connectivity.diagnostics
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = extra.surfaceTinted,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = if (isId) "Diagnostik Teknis • Status: $statusLabel" else "Technical Diagnostics • Status: $statusLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = buildString {
                                append("Transport: ${d.transport.name} • Internet: ${d.hasInternetCapability} • Validated: ${d.isValidated} • CaptivePortal: ${d.isCaptivePortal} • Metered: ${d.isMetered} • SDK ${d.sdkInt}")
                                if (!d.lastError.isNullOrBlank()) append(" • Err: ${d.lastError}")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (lastDiagnostic != null) {
                            Text(
                                text = "API: ${lastDiagnostic.category.name} • ${lastDiagnostic.detail} • ${lastDiagnostic.durationMs}ms",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = if (lastDiagnostic.isReachable) extra.success else MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        OutlinedButton(
                            onClick = onRunDiagnostic,
                            enabled = !isDiagnosticRunning,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("run_diagnostic_button"),
                        ) {
                            Text(
                                text = when {
                                    isDiagnosticRunning && isId -> "Memeriksa Koneksi HTTPS..."
                                    isDiagnosticRunning -> "Running HTTPS Diagnostic..."
                                    isId -> "Jalankan Diagnosis"
                                    else -> "Run Diagnostic"
                                },
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }
            }

            // 1. Local / Google Drive Backup & Restore via SAF (Zero-Cost, Zero-OAuth)
            ServiceActionRow(
                icon = Icons.Outlined.Backup,
                title = if (isId) "Cadangan & Pulihkan (Lokal / Drive)" else "Backup & Restore (Local / Drive)",
                badge = if (isId) "SAF • Rp0" else "SAF • Rp0",
                subtitle = if (isId) {
                    "Simpan atau pulihkan file JSON berversi lewat penyimpanan perangkat atau aplikasi Google Drive."
                } else {
                    "Save or restore a versioned JSON backup via device storage or the Google Drive app."
                },
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { saveBackupLauncher.launch("cuya-daily-backup.json") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("backup_save_saf_button"),
                    ) {
                        Icon(Icons.Outlined.Backup, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isId) "Simpan" else "Backup", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { openBackupLauncher.launch(arrayOf("application/json", "*/*")) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("backup_restore_saf_button"),
                    ) {
                        Icon(Icons.Outlined.Restore, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isId) "Pulihkan" else "Restore", maxLines = 1)
                    }
                }
            }

            // 2. Google Calendar (Intent, Zero-Cost)
            ServiceActionRow(
                icon = Icons.Outlined.CalendarMonth,
                title = "Google Calendar",
                badge = if (isId) "Intent • Rp0" else "Intent • Rp0",
                subtitle = if (isId) {
                    "Jadwalkan sesi belajar ${state.preferences.dailyGoalMinutes} menit di aplikasi Kalender tanpa izin baca kalender."
                } else {
                    "Schedule a ${state.preferences.dailyGoalMinutes}-min growth session without calendar read permissions."
                },
            ) {
                OutlinedButton(
                    onClick = {
                        pendingCalendarWindow = computeCalendarEventWindow(state.preferences.dailyGoalMinutes)
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("calendar_schedule_button"),
                ) {
                    Text(if (isId) "Jadwalkan di Kalender" else "Schedule in Calendar")
                }
            }

            // 3. Google Sheets (CSV Export via SAF, Zero-Cost)
            ServiceActionRow(
                icon = Icons.Outlined.TableChart,
                title = "Google Sheets (CSV)",
                badge = if (isId) "CSV • Rp0" else "CSV • Rp0",
                subtitle = if (isId) {
                    "Ekspor progres pelajaran, kuis, dan Decision Lab ke format CSV yang siap dibuka di Google Sheets."
                } else {
                    "Export lesson, quiz, and Decision Lab progress as CSV ready for Google Sheets."
                },
            ) {
                OutlinedButton(
                    onClick = { exportCsvLauncher.launch("cuya-daily-progress.csv") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("sheets_export_csv_button"),
                ) {
                    Text(if (isId) "Ekspor Laporan CSV" else "Export CSV Report")
                }
            }

            // 4. Gmail (Email Composer Intent, Zero-Cost)
            ServiceActionRow(
                icon = Icons.Outlined.Email,
                title = "Gmail",
                badge = if (isId) "Draft • Rp0" else "Draft • Rp0",
                subtitle = if (isId) {
                    "Buka draf email ringkasan progres mingguan. Tidak pernah membaca kotak masuk atau mengirim otomatis."
                } else {
                    "Open a draft email with your progress summary. Never reads inbox or auto-sends."
                },
            ) {
                OutlinedButton(
                    onClick = {
                        val subject = if (isId) "Ringkasan Belajar CUYA DAILY" else "CUYA DAILY Growth Summary"
                        val body = if (isId) {
                            "Progres CUYA DAILY:\n- Topik selesai: ${state.completedLessonCount}/${state.lessons.size}\n- Tersimpan: ${state.bookmarkCount}\n- Refleksi: ${state.savedReflections.size}\n\nDiscover. Think. Do. Grow."
                        } else {
                            "CUYA DAILY Progress:\n- Completed lessons: ${state.completedLessonCount}/${state.lessons.size}\n- Bookmarks: ${state.bookmarkCount}\n- Reflections: ${state.savedReflections.size}\n\nDiscover. Think. Do. Grow."
                        }
                        val ok = launchGmailDraft(context, subject, body)
                        onShowNotice(
                            when {
                                ok && isId -> "Layar draf email dibuka — belum terkirim"
                                ok -> "Email draft opened — not sent yet"
                                isId -> "Tidak ada aplikasi email tersedia"
                                else -> "No email app available"
                            },
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("gmail_draft_button"),
                ) {
                    Text(if (isId) "Buat Draf Ringkasan" else "Compose Summary Draft")
                }
            }

            // 5. Google Maps (geo: URI Discovery, Zero-Cost)
            ServiceActionRow(
                icon = Icons.Outlined.Map,
                title = "Google Maps",
                badge = if (isId) "URI • Rp0" else "URI • Rp0",
                subtitle = if (isId) {
                    "Temukan tempat belajar nyata (perpustakaan atau museum sains) tanpa SDK berbayar atau izin lokasi."
                } else {
                    "Discover real-world learning spots (library or science museum) without paid SDKs or location permission."
                },
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            val ok = launchMapsDiscovery(
                                context,
                                if (isId) "perpustakaan umum" else "public library",
                            )
                            if (!ok) onShowNotice(if (isId) "Google Maps tidak tersedia" else "Maps app unavailable")
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("maps_library_button"),
                    ) {
                        Text(if (isId) "Perpustakaan" else "Library", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            val ok = launchMapsDiscovery(
                                context,
                                if (isId) "museum sains" else "science museum",
                            )
                            if (!ok) onShowNotice(if (isId) "Google Maps tidak tersedia" else "Maps app unavailable")
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("maps_museum_button"),
                    ) {
                        Text(if (isId) "Museum" else "Museum", maxLines = 1)
                    }
                }
            }

            // 6. Google Identity & Optional Cloud Sync (Credential Manager + Rp0 Fallback)
            val isSignedIn = accountSession.mode == AccountIdentityMode.GOOGLE_OAUTH_USER_CONTROLLED &&
                accountSession.authStatus == ProviderAuthStatus.CONNECTED_USER_AUTHORIZED
            val isUnsupported = accountSession.authStatus == ProviderAuthStatus.UNSUPPORTED_ON_DEVICE ||
                (!deviceSupportsCredentialManager && accountSession.configurationStatus.isConfigured)
            val identityBadge = when {
                isSignedIn -> if (isId) "Keystore • Aktif" else "Keystore • Active"
                isUnsupported -> if (isId) "Tidak Didukung" else "Unsupported"
                !accountSession.configurationStatus.isConfigured -> if (isId) "Perlu Setup Pemilik" else "Owner Setup Required"
                else -> "Rp0 • Opt-in"
            }
            val identitySubtitle = buildString {
                if (isSignedIn) {
                    append(accountSession.displayAlias.ifBlank { if (isId) "Akun Google terhubung" else "Google account connected" })
                    accountSession.emailHint?.let { append(" ($it)") }
                    append(" • ")
                    append(if (isId) "Progres lokal tetap sumber kebenaran." else "Local progress remains primary source of truth.")
                } else {
                    append(accountSession.configurationStatus.statusReason)
                    append(" ")
                    append(if (isId) "Cadangan SAF & fitur inti 100% tetap berjalan." else "SAF Drive backup & all core features stay 100% functional.")
                }
                if (cloudSyncReport != null) {
                    val syncStatusText = cloudSyncStatusLabel(cloudSyncReport.status, state.preferences.language)
                    append("\n${if (isId) "Sinkronisasi" else "Sync"}: $syncStatusText — ${cloudSyncReport.message}")
                }
            }
            ServiceActionRow(
                icon = if (isSignedIn) Icons.Outlined.CloudQueue else Icons.Outlined.CloudOff,
                title = if (isId) "Identitas Google & Sinkronisasi Opsional" else "Google Identity & Optional Cloud Sync",
                badge = identityBadge,
                subtitle = identitySubtitle,
            ) {
                if (!isSignedIn) {
                    OutlinedButton(
                        onClick = { onSignInWithGoogle(context.findActivityContextOrSelf()) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("google_signin_button"),
                    ) {
                        Text(if (isId) "Masuk dengan Google (Opsional)" else "Sign in with Google (Optional)")
                    }
                } else {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onTriggerCloudSync,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("cloud_sync_now_button"),
                        ) {
                            Text(if (isId) "Sinkronkan" else "Sync Now", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onDisconnectGoogle,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("google_disconnect_button"),
                        ) {
                            Text(if (isId) "Putuskan" else "Disconnect", maxLines = 1)
                        }
                    }
                }
            }

            // 6B. Google Drive Automatic Backup & Restore (appDataFolder • drive.appdata scope ONLY)
            GoogleDriveBackupSection(
                state = state,
                connectivity = connectivity,
                accountSession = accountSession,
                driveState = driveBackupState,
                activityContextResolver = { ctx -> ctx.findActivityContextOrSelf() },
                onAuthorizeDrive = onAuthorizeDrive,
                onRefreshDriveBackups = onRefreshDriveBackups,
                onBackupToDriveNow = onBackupToDriveNow,
                onPrepareDriveRestore = onPrepareDriveRestore,
                onConfirmDriveRestore = onConfirmDriveRestore,
                onDismissDriveRestore = onDismissDriveRestore,
                onDeleteDriveBackup = onDeleteDriveBackup,
                onDisconnectDrive = onDisconnectDrive,
            )

            // 7. Owner & External Integration Readiness Dashboard (8 Services • 8 Honest Statuses)
            IntegrationReadinessDashboardBlock(
                snapshot = readinessSnapshot,
                language = state.preferences.language,
                expanded = showIntegrationMatrix,
                onToggleExpanded = { showIntegrationMatrix = !showIntegrationMatrix },
                onOpenAiGovernance = onOpenAiGovernance,
                onOpenContentUpdates = onOpenContentUpdates,
            )

            // 8. Local Cache & Storage Control (3 GB RAM Budget Guard)
            val knowledgeKb = (storageSummary.openKnowledgeBytes / 1024L).coerceAtLeast(0L)
            val packsKb = (storageSummary.adaptivePacksBytes / 1024L).coerceAtLeast(0L)
            ServiceActionRow(
                icon = Icons.Outlined.DeleteOutline,
                title = if (isId) "Kontrol Cache & Penyimpanan Lokal" else "Local Cache & Storage Control",
                badge = "${knowledgeKb + packsKb} KB",
                subtitle = if (isId) {
                    "Cache Penjelajah Terbuka: $knowledgeKb KB • Paket Konten Adaptif: $packsKb KB. Membersihkan cache tidak menghapus progres atau vault Anda."
                } else {
                    "Open Knowledge Cache: $knowledgeKb KB • Adaptive Content Packs: $packsKb KB. Clearing cache never touches progress or vault notes."
                },
            ) {
                OutlinedButton(
                    onClick = onClearOpenKnowledgeCache,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("clear_open_knowledge_cache_button"),
                ) {
                    Text(if (isId) "Bersihkan Cache Penjelajah Terbuka" else "Clear Open Knowledge Cache")
                }
            }
        }
    }

    val restoreTarget = pendingRestore
    val hasShaDigest = !restoreTarget?.contentSha256Hex.isNullOrBlank()
    ConfirmDialog(
        open = restoreTarget != null,
        title = if (isId) "Pulihkan Cadangan Lokal?" else "Restore Local Backup?",
        body = if (isId) {
            "File valid (skema v${restoreTarget?.schemaVersion ?: 1}, ${if (hasShaDigest) "SHA-256 terverifikasi" else "ekspor v1 lama"}) dengan ${restoreTarget?.activity?.bookmarks?.size ?: 0} bookmark dan ${restoreTarget?.activity?.progress?.size ?: 0} catatan progres. Data lokal saat ini akan diganti."
        } else {
            "Valid backup (schema v${restoreTarget?.schemaVersion ?: 1}, ${if (hasShaDigest) "SHA-256 verified" else "legacy v1 export"}) with ${restoreTarget?.activity?.bookmarks?.size ?: 0} bookmarks and ${restoreTarget?.activity?.progress?.size ?: 0} progress entries. Current local data will be replaced."
        },
        confirmLabel = if (isId) "Pulihkan" else "Restore",
        cancelLabel = if (isId) "Batal" else "Cancel",
        destructive = false,
        onCancel = { pendingRestore = null },
        onConfirm = {
            if (restoreTarget != null) {
                onRestoreBackup(restoreTarget)
                onShowNotice(if (isId) "Cadangan berhasil dipulihkan" else "Backup restored successfully")
            }
            pendingRestore = null
        },
    )

    val calWindow = pendingCalendarWindow
    val calTitle = if (isId) "CUYA DAILY • Sesi Belajar" else "CUYA DAILY • Growth Session"
    val calDescription = if (isId) {
        "Discover. Think. Do. Grow. — Luangkan ${state.preferences.dailyGoalMinutes} menit hari ini."
    } else {
        "Discover. Think. Do. Grow. — Take ${state.preferences.dailyGoalMinutes} minutes today."
    }
    val calPreviewTime = remember(calWindow, isId) {
        if (calWindow == null) "" else {
            val locale = if (isId) Locale.forLanguageTag("id-ID") else Locale.US
            val dateFmt = SimpleDateFormat("EEE, d MMM yyyy • HH:mm", locale)
            val endFmt = SimpleDateFormat("HH:mm", locale)
            "${dateFmt.format(Date(calWindow.startEpochMs))}–${endFmt.format(Date(calWindow.endEpochMs))}"
        }
    }
    ConfirmDialog(
        open = calWindow != null,
        title = if (isId) "Konfirmasi Jadwal Kalender" else "Review Calendar Event",
        body = if (isId) {
            "Judul: $calTitle\nWaktu: $calPreviewTime\nCatatan: $calDescription\n\nAplikasi Kalender akan dibuka agar Anda dapat meninjau & menyimpan acara secara manual."
        } else {
            "Title: $calTitle\nTime: $calPreviewTime\nNotes: $calDescription\n\nYour Calendar app will open so you can review and save the event yourself."
        },
        confirmLabel = if (isId) "Buka Kalender" else "Open Calendar",
        cancelLabel = if (isId) "Batal" else "Cancel",
        destructive = false,
        onCancel = { pendingCalendarWindow = null },
        onConfirm = {
            if (calWindow != null) {
                val ok = launchCalendarSchedule(
                    context = context,
                    title = calTitle,
                    description = calDescription,
                    durationMinutes = calWindow.durationMinutes,
                    window = calWindow,
                )
                onShowNotice(
                    when {
                        ok && isId -> "Aplikasi Kalender dibuka — simpan acara untuk mengonfirmasi"
                        ok -> "Calendar app opened — save the event to confirm"
                        isId -> "Tidak ada aplikasi Kalender tersedia"
                        else -> "No Calendar app available"
                    },
                )
            }
            pendingCalendarWindow = null
        },
    )
}

@Composable
private fun ServiceActionRow(
    icon: ImageVector,
    title: String,
    badge: String,
    subtitle: String,
    action: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = LocalCuyaColors.current.surfaceTinted,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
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
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            action()
        }
    }
}

@Composable
private fun IntegrationReadinessDashboardBlock(
    snapshot: IntegrationReadinessSnapshot,
    language: AppLanguage,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onOpenAiGovernance: () -> Unit,
    onOpenContentUpdates: () -> Unit,
) {
    val extra = LocalCuyaColors.current
    val isId = language == AppLanguage.ID
    val connectedCount = snapshot.items.count { it.status == IntegrationDashboardStatus.CONNECTED }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = extra.surfaceTinted,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("integration_readiness_dashboard"),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable(onClick = onToggleExpanded)
                    .testTag("toggle_integration_dashboard_button"),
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
                            imageVector = Icons.Outlined.VerifiedUser,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Column {
                        Text(
                            text = if (isId) "Dasbor Kesiapan Integrasi (${snapshot.items.size} Layanan)" else "Integration Readiness Dashboard (${snapshot.items.size} Services)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (isId) "$connectedCount aktif terverifikasi • Semua opsional" else "$connectedCount verified connected • All optional",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) {
                        if (isId) "Ciutkan dasbor integrasi" else "Collapse integration dashboard"
                    } else {
                        if (isId) "Bentangkan dasbor integrasi" else "Expand integration dashboard"
                    },
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Text(
                text = snapshot.optionalNote,
                style = MaterialTheme.typography.bodySmall,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    snapshot.items.forEach { item ->
                        val (bgColor, fgColor) = when (item.status) {
                            IntegrationDashboardStatus.CONNECTED -> extra.success.copy(alpha = 0.14f) to extra.success
                            IntegrationDashboardStatus.READY_FOR_CONFIGURATION -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
                            IntegrationDashboardStatus.PERMISSION_REQUIRED -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
                            IntegrationDashboardStatus.ERROR -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.error
                            IntegrationDashboardStatus.NOT_CONFIGURED -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
                            IntegrationDashboardStatus.DISABLED -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f) to MaterialTheme.colorScheme.onSurfaceVariant
                            IntegrationDashboardStatus.UNSUPPORTED -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f) to MaterialTheme.colorScheme.onSurfaceVariant
                            IntegrationDashboardStatus.BLOCKED_BY_COST_OR_POLICY -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.72f) to MaterialTheme.colorScheme.onErrorContainer
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("integration_status_${item.id.name.lowercase()}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f).padding(end = 6.dp),
                                    )
                                    Surface(shape = CircleShape, color = bgColor) {
                                        Text(
                                            text = item.status.localizedLabel(language),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = fgColor,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = item.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = if (isId) "Panduan: ${item.setupInstruction}" else "Setup: ${item.setupInstruction}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                if (item.dataAccessed.isNotBlank()) {
                                    Text(
                                        text = if (isId) "Akses data: ${item.dataAccessed}" else "Data accessed: ${item.dataAccessed}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (item.offlineBehavior.isNotBlank()) {
                                    Text(
                                        text = if (isId) "Saat offline: ${item.offlineBehavior}" else "Offline behavior: ${item.offlineBehavior}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (item.costNote.isNotBlank()) {
                                    Text(
                                        text = if (isId) "Biaya: ${item.costNote}" else "Cost: ${item.costNote}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.secondary,
                                    )
                                }
                                if (item.revokeMethod.isNotBlank()) {
                                    Text(
                                        text = if (isId) "Putuskan: ${item.revokeMethod}" else "Disconnect: ${item.revokeMethod}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = onOpenAiGovernance,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("dashboard_open_ai_vault_button"),
                        ) {
                            Text(if (isId) "Setup AI (#19)" else "AI Vault (#19)", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onOpenContentUpdates,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("dashboard_open_cdn_updates_button"),
                        ) {
                            Text(if (isId) "Setup CDN (#31)" else "CDN Sync (#31)", maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

