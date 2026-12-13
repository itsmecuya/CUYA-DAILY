package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SettingsBrightness
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.rounded.Check
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.connectivity.ConnectivityState
import com.example.connectivity.ServiceDiagnosticResult
import com.example.expansion.ExpansionLabId
import com.example.i18n.fmt1
import com.example.i18n.providerAvailabilityLabel
import com.example.identity.AccountSessionState
import com.example.identity.ConsentScope
import com.example.integrations.CuyaBackupEnvelope
import com.example.intelligence.AiProviderDescriptor
import com.example.intelligence.AiRouterDiagnosticEntry
import com.example.intelligence.IntelligenceProviderCatalog
import com.example.model.AppLanguage
import com.example.model.PrefLimits
import com.example.model.ThemeMode
import com.example.sync.CloudSyncOperationReport
import com.example.sync.DriveBackupFileMetadata
import com.example.sync.DriveBackupUiState
import com.example.ui.CuyaUiState
import com.example.ui.StorageCacheSummary
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.ConnectedServicesCard
import com.example.ui.components.DeveloperProfileCompactCard
import com.example.ui.theme.LocalCuyaColors
import com.example.updates.UpdateCycleReport
import com.example.visuals.DeveloperIdentitySpec
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    state: CuyaUiState,
    connectivity: ConnectivityState,
    lastDiagnostic: ServiceDiagnosticResult?,
    isDiagnosticRunning: Boolean,
    onRunDiagnostic: () -> Unit,
    onBack: () -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetReaderFontScale: (Float) -> Unit,
    onSetLearnerName: (String) -> Unit,
    onSetDailyGoal: (Int) -> Unit,
    onSetOnlineExplorer: (Boolean) -> Unit,
    onSetAiCompanion: (Boolean) -> Unit,
    onRestoreBackup: (CuyaBackupEnvelope) -> Unit,
    onResetPreferences: () -> Unit,
    onClearAllData: () -> Unit,
    onShowNotice: (String) -> Unit,
    onOpenExpansionHub: () -> Unit = {},
    onOpenExpansionLab: (ExpansionLabId) -> Unit = {},
    accountSession: AccountSessionState = AccountSessionState(),
    cloudSyncReport: CloudSyncOperationReport? = null,
    driveBackupState: DriveBackupUiState = DriveBackupUiState(),
    storageSummary: StorageCacheSummary = StorageCacheSummary(),
    providerDescriptors: List<AiProviderDescriptor> = IntelligenceProviderCatalog.defaults(),
    aiRouterDiagnostics: List<AiRouterDiagnosticEntry> = emptyList(),
    remoteUpdateReport: UpdateCycleReport? = null,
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
    onSetConsentScope: (ConsentScope, Boolean) -> Unit = { _, _ -> },
    onOpenDeveloperProfile: () -> Unit = {},
) {
    BackHandler { onBack() }

    val strings = state.strings
    val exp = state.exp
    val prefs = state.preferences
    val extra = LocalCuyaColors.current
    val context = LocalContext.current
    val isId = prefs.language == AppLanguage.ID

    var nameDraft by rememberSaveable(prefs.learnerName) { mutableStateOf(prefs.learnerName) }
    var confirmClear by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.backCd)
                }
            }
            Spacer(Modifier.width(12.dp))
            Text(strings.settingsTitle, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
        }

        // Personalization
        SettingsCard {
            Text(exp.profileGrowthIdentityHeader, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(exp.profileLearnerNameLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = { if (it.length <= 28) nameDraft = it },
                    placeholder = { Text(exp.profileLearnerNamePlaceholder) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = {
                        onSetLearnerName(nameDraft)
                        onShowNotice("${exp.profileLearnerNameSave}: ${nameDraft.trim().ifEmpty { exp.profileDefaultLearnerName }}")
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(exp.profileLearnerNameSave)
                }
            }
            Text(exp.profileDailyGoalTitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PrefLimits.SUPPORTED_DAILY_GOALS.forEach { mins ->
                    val active = prefs.dailyGoalMinutes == mins
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) MaterialTheme.colorScheme.primaryContainer else extra.surfaceTinted,
                        border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).clickable { onSetDailyGoal(mins) },
                    ) {
                        Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                            Text(
                                fmt1(exp.profileDailyGoalOptionFormat, mins),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }

        // Theme
        SettingsCard {
            Text(strings.settingsAppearanceSection, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    Triple(ThemeMode.LIGHT, strings.themeLight, Icons.Outlined.LightMode),
                    Triple(ThemeMode.DARK, strings.themeDark, Icons.Outlined.DarkMode),
                    Triple(ThemeMode.SYSTEM, strings.themeSystem, Icons.Outlined.SettingsBrightness),
                ).forEach { (mode, label, icon) ->
                    val active = prefs.themeMode == mode
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) MaterialTheme.colorScheme.primaryContainer else extra.surfaceTinted,
                        border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).clickable { onSetThemeMode(mode) },
                    ) {
                        Column(modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(icon, contentDescription = null, tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.height(4.dp))
                            Text(label, style = MaterialTheme.typography.labelSmall, color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface, maxLines = 1)
                        }
                    }
                }
            }
        }

        // Language
        SettingsCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Outlined.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Text(strings.settingsLanguageSection, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(AppLanguage.ID to strings.languageIndonesian, AppLanguage.EN to strings.languageEnglish).forEach { (lang, label) ->
                    val active = prefs.language == lang
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) MaterialTheme.colorScheme.primaryContainer else extra.surfaceTinted,
                        border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).clickable { onSetLanguage(lang) },
                    ) {
                        Box(modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp), contentAlignment = Alignment.Center) {
                            Text(label, style = MaterialTheme.typography.labelMedium, color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }

        // Reader Font Scale
        SettingsCard {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Outlined.TextFields, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text(strings.settingsReaderFontSection, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                }
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                    Text(
                        fmt1(strings.settingsFontScaleValueFormat, (prefs.readerFontScale * 100).roundToInt()),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
            Slider(
                value = prefs.readerFontScale,
                onValueChange = { onSetReaderFontScale(it) },
                valueRange = PrefLimits.MIN_FONT_SCALE..PrefLimits.MAX_FONT_SCALE,
                steps = 10,
            )
            Surface(shape = RoundedCornerShape(14.dp), color = extra.surfaceTinted, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = strings.settingsFontPreviewSample,
                    fontSize = (15f * prefs.readerFontScale).sp,
                    lineHeight = (22f * prefs.readerFontScale).sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(14.dp),
                )
            }
        }

        // Hybrid Connectivity & Google Ecosystem Services (Zero-Cost)
        ConnectedServicesCard(
            state = state,
            connectivity = connectivity,
            lastDiagnostic = lastDiagnostic,
            isDiagnosticRunning = isDiagnosticRunning,
            onRunDiagnostic = onRunDiagnostic,
            onRestoreBackup = onRestoreBackup,
            onShowNotice = onShowNotice,
            accountSession = accountSession,
            cloudSyncReport = cloudSyncReport,
            driveBackupState = driveBackupState,
            storageSummary = storageSummary,
            providerDescriptors = providerDescriptors,
            aiRouterDiagnostics = aiRouterDiagnostics,
            remoteUpdateReport = remoteUpdateReport,
            deviceSupportsCredentialManager = deviceSupportsCredentialManager,
            onSignInWithGoogle = onSignInWithGoogle,
            onDisconnectGoogle = onDisconnectGoogle,
            onTriggerCloudSync = onTriggerCloudSync,
            onAuthorizeDrive = onAuthorizeDrive,
            onRefreshDriveBackups = onRefreshDriveBackups,
            onBackupToDriveNow = onBackupToDriveNow,
            onPrepareDriveRestore = onPrepareDriveRestore,
            onConfirmDriveRestore = onConfirmDriveRestore,
            onDismissDriveRestore = onDismissDriveRestore,
            onDeleteDriveBackup = onDeleteDriveBackup,
            onDisconnectDrive = onDisconnectDrive,
            onClearOpenKnowledgeCache = onClearOpenKnowledgeCache,
            onOpenAiGovernance = { onOpenExpansionLab(ExpansionLabId.TRUST_AI_GOVERNANCE) },
            onOpenContentUpdates = { onOpenExpansionLab(ExpansionLabId.DATA_OWNERSHIP_ARCHIVE) },
        )

        // AI Intelligence & Context Privacy Summary
        SettingsCard {
            val activeDesc = providerDescriptors.find { it.providerId == prefs.preferredAiProviderId }
                ?: providerDescriptors.firstOrNull()
            Text(
                text = if (isId) "Kecerdasan AI & Privasi Konteks" else "AI Intelligence & Context Privacy",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            val availText = providerAvailabilityLabel(
                state = activeDesc?.availabilityState ?: com.example.intelligence.ProviderAvailabilityState.READY,
                language = prefs.language,
            )
            Text(
                text = if (isId) {
                    "Penyedia aktif: ${activeDesc?.displayName ?: prefs.preferredAiProviderId} ($availText). Mesin lokal Rp0 selalu menjadi fallback otomatis."
                } else {
                    "Active provider: ${activeDesc?.displayName ?: prefs.preferredAiProviderId} ($availText). Rp0 local rules remain the automatic fallback."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ToggleRow(
                title = if (isId) "Izinkan AI Eksternal (Opt-In)" else "Allow External AI Providers (Opt-In)",
                subtitle = if (isId) "Harus aktif bersama token resmi di Keystore Vault sebelum konteks keluar perangkat." else "Must be enabled alongside an official Keystore-sealed token before context leaves device.",
                checked = state.consentLedger.hasActiveConsent(ConsentScope.EXTERNAL_AI_PROVIDER),
                onCheckedChange = { onSetConsentScope(ConsentScope.EXTERNAL_AI_PROVIDER, it) },
            )
            ToggleRow(
                title = if (isId) "Sertakan Ringkasan Catatan di Konteks AI" else "Include Redacted Notes Summary in AI",
                subtitle = if (isId) "Default mati. Tidak pernah mengirim token rahasia atau catatan mentah tanpa persetujuan ganda." else "Default off. Never sends OAuth secrets or raw notes without dual explicit consent.",
                checked = state.consentLedger.hasActiveConsent(ConsentScope.PERSONAL_NOTES_IN_AI_CONTEXT),
                onCheckedChange = { onSetConsentScope(ConsentScope.PERSONAL_NOTES_IN_AI_CONTEXT, it) },
            )
            OutlinedButton(
                onClick = { onOpenExpansionLab(ExpansionLabId.TRUST_AI_GOVERNANCE) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("open_ai_governance_button"),
            ) {
                Text(if (isId) "Kelola Penyedia AI & Keystore Vault (#19)" else "Manage AI Providers & Keystore Vault (#19)")
            }
        }

        // Wave 1 Governance, Signed Content Updates & Accessibility Controls
        SettingsCard {
            Text(
                text = if (isId) "Studio Ekspansi, Pembaruan & Tata Kelola" else "Expansion Studios, Updates & Governance",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = if (isId) {
                    "Kelola sinkronisasi paket HTTPS bertanda tangan ECDSA, mode tenang/kontras tinggi, buku besar persetujuan, & modul opsional."
                } else {
                    "Manage ECDSA-signed HTTPS content updates, calm/high-contrast reading modes, consent ledger, and modular runtime toggles."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onOpenExpansionLab(ExpansionLabId.DATA_OWNERSHIP_ARCHIVE) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) {
                    Text(if (isId) "Update & Arsip" else "Updates & Archive", maxLines = 1)
                }
                OutlinedButton(
                    onClick = { onOpenExpansionLab(ExpansionLabId.ACCESSIBILITY_INCLUSIVE_LEARNING) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) {
                    Text(if (isId) "Aksesibilitas" else "Accessibility", maxLines = 1)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onOpenExpansionLab(ExpansionLabId.TRUST_AI_GOVERNANCE) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) {
                    Text(if (isId) "Izin & Kepercayaan" else "Trust & Consent", maxLines = 1)
                }
                OutlinedButton(
                    onClick = { onOpenExpansionLab(ExpansionLabId.MODULAR_ECOSYSTEM) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) {
                    Text(if (isId) "Modul Runtime" else "Modules", maxLines = 1)
                }
            }
            Button(
                onClick = onOpenExpansionHub,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Text(if (isId) "Buka Hub 38 Studio Ekspansi" else "Open 38-Studio Expansion Hub")
            }
        }

        // Privacy & Future Stage Controls
        SettingsCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Outlined.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                Text(strings.settingsPrivacySection, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            }
            ToggleRow(
                title = strings.settingsOnlineExplorerTitle,
                subtitle = strings.settingsOnlineExplorerSubtitle,
                checked = prefs.onlineExplorerEnabled,
                onCheckedChange = onSetOnlineExplorer,
            )
            ToggleRow(
                title = strings.settingsAiCompanionTitle,
                subtitle = strings.settingsAiCompanionSubtitle,
                checked = prefs.aiCompanionEnabled,
                onCheckedChange = onSetAiCompanion,
            )
            OutlinedButton(
                onClick = {
                    val exportText = buildString {
                        appendLine("{")
                        appendLine("  \"app\": \"CUYA DAILY\",")
                        appendLine("  \"version\": \"${DeveloperIdentitySpec.APP_VERSION_DISPLAY}\",")
                        appendLine("  \"language\": \"${prefs.language.code}\",")
                        appendLine("  \"theme\": \"${prefs.themeMode.name}\",")
                        appendLine("  \"dailyGoalMinutes\": ${prefs.dailyGoalMinutes},")
                        appendLine("  \"completedLessons\": ${state.completedLessonCount},")
                        appendLine("  \"bookmarksCount\": ${state.bookmarkCount},")
                        appendLine("  \"reflectionsCount\": ${state.savedReflections.size},")
                        appendLine("  \"growthActionLogsCount\": ${prefs.growthActionLogs.size}")
                        appendLine("}")
                    }
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "CUYA DAILY — Local Data Summary")
                        putExtra(Intent.EXTRA_TEXT, exportText)
                    }
                    val shared = runCatching {
                        context.startActivity(
                            Intent.createChooser(
                                shareIntent,
                                if (isId) "Ekspor Ringkasan Data Lokal" else "Export Local Data Summary",
                            )
                        )
                    }.isSuccess
                    onShowNotice(
                        when {
                            shared && isId -> "Ringkasan data lokal siap dibagikan/disimpan"
                            shared -> "Local data summary ready to save or share"
                            isId -> "Tidak ada aplikasi tujuan untuk berbagi ringkasan ini"
                            else -> "No app available to share this summary"
                        },
                    )
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("export_local_data_button"),
            ) {
                Icon(Icons.Outlined.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (isId) "Ekspor Ringkasan Data Lokal" else "Export Local Data Summary")
            }
            OutlinedButton(
                onClick = {
                    onResetPreferences()
                    nameDraft = ""
                    onShowNotice(strings.settingsPreferencesResetNotice)
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.settingsResetPreferences)
            }
            Button(
                onClick = { confirmClear = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.error,
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.settingsDeletePrivateData)
            }
        }

        // App Info
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = extra.surfaceTinted,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(17.dp))
                        Text(exp.settingsAppInfoSection, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                        Text(exp.settingsAppVersionLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                    }
                }
                Text("${strings.appName} — ${strings.tagline}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                Text(strings.learningPrinciple, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                Text("${exp.supportingTagline} ${exp.platformIdentityMotto}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(strings.developerCredit, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        DeveloperProfileCompactCard(
            isIndonesian = isId,
            onOpenDeveloperProfile = onOpenDeveloperProfile,
        )

        Spacer(Modifier.height(12.dp))
    }

    ConfirmDialog(
        open = confirmClear,
        title = strings.settingsDeleteDialogTitle,
        body = strings.settingsDeleteDialogBody,
        confirmLabel = strings.settingsDeleteDialogConfirm,
        cancelLabel = strings.settingsDeleteDialogCancel,
        destructive = true,
        onCancel = { confirmClear = false },
        onConfirm = {
            onClearAllData()
            confirmClear = false
            onShowNotice(strings.privateDataClearedNotice)
        },
    )
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            content()
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = LocalCuyaColors.current.surfaceTinted,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.width(10.dp))
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}
