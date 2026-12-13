package com.example.ui.screens.expansion

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.connectivity.ConnectivityState
import com.example.core.architecture.ExpansionModuleRegistry
import com.example.core.contracts.FeatureConfigEntry
import com.example.core.contracts.isValidSafeHttpsUrl
import com.example.i18n.cloudSyncStatusLabel
import com.example.i18n.providerAvailabilityLabel
import com.example.identity.AccountIdentityMode
import com.example.identity.AccountMigrationStatus
import com.example.identity.AccountPrivacyCoordinator
import com.example.identity.AccountSessionState
import com.example.identity.ConsentScope
import com.example.identity.GoogleOAuthBoundarySpec
import com.example.identity.ProviderAuthStatus
import com.example.identity.SyncReadinessState
import com.example.intelligence.AiProviderDescriptor
import com.example.intelligence.AiRouterDiagnosticEntry
import com.example.intelligence.EXTERNAL_PROVIDER_ID
import com.example.intelligence.GEMINI_PROVIDER_ID
import com.example.intelligence.IntelligenceProviderCatalog
import com.example.intelligence.ModelCapabilityRegistry
import com.example.model.AppLanguage
import com.example.model.PrefLimits
import com.example.runtime.LocalPerformanceMonitor
import com.example.runtime.ResourceBudgetPolicy
import com.example.sync.CloudSyncOperationReport
import com.example.sync.DriveBackupFileMetadata
import com.example.sync.DriveBackupUiState
import com.example.ui.CuyaUiState
import com.example.ui.StorageCacheSummary
import com.example.ui.components.GoogleDriveBackupSection
import com.example.updates.AdaptiveManifestPreview
import com.example.updates.AppDistributionSpecs
import com.example.updates.AppReleaseCheckStatus
import com.example.updates.AppReleaseDiscoveryReport
import com.example.updates.InstalledPackRecord
import com.example.updates.PublisherProvisioning
import com.example.updates.UpdateCycleReport
import com.example.updates.launchTrustedOfficialReleasePage
import com.example.visuals.formatCompactBytes
import kotlin.math.roundToInt

private tailrec fun Context.findActivityOrSelf(): Context = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext?.findActivityOrSelf() ?: this
    else -> this
}

@Composable
fun AccessibilityInclusiveLab(
    state: CuyaUiState,
    onSetCalmMode: (Boolean) -> Unit,
    onSetHighContrast: (Boolean) -> Unit,
    onSetGuidedFocus: (Boolean) -> Unit,
    onSetFontScale: (Float) -> Unit,
) {
    val lang = state.preferences.language
    val isId = lang == AppLanguage.ID
    val prefs = state.preferences

    LabCard {
        Text(if (isId) "Kontrol Aksesibilitas & Kenyamanan Baca" else "Accessibility & Comfortable Reading Controls", style = MaterialTheme.typography.titleMedium)
        ToggleSwitchRow(
            title = if (isId) "Mode Tenang (Calm Mode)" else "Calm Visual Mode",
            subtitle = if (isId) "Palet lebih lembut untuk mengurangi stimulasi visual berlebih." else "Softens surface saturation for low-strain reading.",
            checked = prefs.accessibleCalmMode,
            onCheckedChange = onSetCalmMode,
            tag = "switch_calm_mode",
        )
        ToggleSwitchRow(
            title = if (isId) "Peningkat Kontras Tinggi" else "High Contrast Boost",
            subtitle = if (isId) "Mempertegas kontras teks, batas kartu, dan warna aksi utama." else "Boosts foreground/background and border contrast.",
            checked = prefs.highContrastBoost,
            onCheckedChange = onSetHighContrast,
            tag = "switch_high_contrast",
        )
        ToggleSwitchRow(
            title = if (isId) "Panduan Fokus Baca" else "Guided Reading Focus",
            subtitle = if (isId) "Menyorot garis baca terstruktur dan meminimalkan elemen pengganggu." else "Highlights structured paragraphs while trimming visual clutter.",
            checked = prefs.readingGuidedFocus,
            onCheckedChange = onSetGuidedFocus,
            tag = "switch_guided_focus",
        )
        Text("${state.strings.settingsReaderFontSection}: ${(prefs.readerFontScale * 100).roundToInt()}%", style = MaterialTheme.typography.labelLarge)
        Slider(
            value = prefs.readerFontScale,
            onValueChange = onSetFontScale,
            valueRange = PrefLimits.MIN_FONT_SCALE..PrefLimits.MAX_FONT_SCALE,
            steps = 10,
        )
    }
}

@Composable
fun TrustAndAiGovernanceLab(
    state: CuyaUiState,
    oauthBoundarySpec: GoogleOAuthBoundarySpec,
    connectivity: ConnectivityState,
    onSetConsentScope: (ConsentScope, Boolean) -> Unit,
    accountSession: AccountSessionState = AccountSessionState(),
    providerDescriptors: List<AiProviderDescriptor> = IntelligenceProviderCatalog.defaults(),
    cloudSyncReport: CloudSyncOperationReport? = null,
    driveBackupState: DriveBackupUiState = DriveBackupUiState(),
    aiRouterDiagnostics: List<AiRouterDiagnosticEntry> = emptyList(),
    onSignInGoogle: (Context?) -> Unit = {},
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
    onSelectAiProvider: (String) -> Unit = {},
    onConfigureExternalAi: (String, String) -> Unit = { _, _ -> },
    onSaveProviderToken: (String, String) -> Unit = { _, _ -> },
    onRevokeProviderToken: (String) -> Unit = {},
    onTestAiProviderConnection: (String) -> Unit = {},
) {
    val context = LocalContext.current
    val lang = state.preferences.language
    val isId = lang == AppLanguage.ID
    val activeProviderId = state.preferences.preferredAiProviderId
    var tokenDraft by rememberSaveable(activeProviderId) { mutableStateOf("") }
    var endpointDraft by rememberSaveable(state.preferences.externalAiEndpointUrl) {
        mutableStateOf(state.preferences.externalAiEndpointUrl)
    }
    var modelDraft by rememberSaveable(state.preferences.externalAiModelId) {
        mutableStateOf(state.preferences.externalAiModelId)
    }

    val syncDescriptor = remember(connectivity.isOnline, state.consentLedger, oauthBoundarySpec.isOAuthClientConfiguredInBuild) {
        AccountPrivacyCoordinator.evaluateSyncReadiness(
            isOnline = connectivity.isOnline,
            consentLedger = state.consentLedger,
            remoteBackendConfigured = oauthBoundarySpec.isOAuthClientConfiguredInBuild,
            localRevisionEpochMs = System.currentTimeMillis(),
        )
    }
    val migrationPlan = remember(state.consentLedger) {
        AccountPrivacyCoordinator.buildMigrationPlan(
            fromMode = AccountIdentityMode.LOCAL_ONLY_NO_ACCOUNT,
            toMode = AccountIdentityMode.GOOGLE_OAUTH_USER_CONTROLLED,
            consentLedger = state.consentLedger,
        )
    }

    EpistemicNoticeBanner(
        text = if (isId) {
            "Transparansi Tata Kelola: login Google tidak membuka kuota Gemini API; mesin deterministik lokal (Rp0) selalu menjadi fallback aman dan fitur inti 100% offline."
        } else {
            "Governance Honesty: Google consumer login never grants Gemini API quota; the Rp0 local deterministic engine always stays the safe fallback and all core features work offline."
        },
    )

    LabCard {
        Text(if (isId) "Sesi Identitas Google & Sinkronisasi Cloud" else "Google Identity Session & Cloud Sync", style = MaterialTheme.typography.titleMedium)
        val modeLabel = when (accountSession.mode) {
            AccountIdentityMode.LOCAL_ONLY_NO_ACCOUNT -> if (isId) "Khusus Lokal (Tanpa Akun)" else "Local Only (No Account)"
            AccountIdentityMode.GOOGLE_OAUTH_USER_CONTROLLED -> if (isId) "Google Sign-In Opsional" else "Optional Google Sign-In"
        }
        val authLabel = when (accountSession.authStatus) {
            ProviderAuthStatus.DISCONNECTED -> if (isId) "Terputus (Lokal Aktif)" else "Disconnected (Local Active)"
            ProviderAuthStatus.OAUTH_CLIENT_NOT_CONFIGURED_IN_BUILD -> if (isId) "Menunggu Setup Pemilik" else "Owner Setup Pending"
            ProviderAuthStatus.SEPARATE_PROVIDER_AUTH_REQUIRED -> if (isId) "Butuh Otorisasi Terpisah" else "Separate Auth Required"
            ProviderAuthStatus.CONNECTED_USER_AUTHORIZED -> if (isId) "Terhubung" else "Connected"
            ProviderAuthStatus.REVOKED_OR_EXPIRED -> if (isId) "Dicabut / Kedaluwarsa" else "Revoked / Expired"
            ProviderAuthStatus.UNSUPPORTED_ON_DEVICE -> if (isId) "Tidak Didukung di Perangkat" else "Unsupported on Device"
        }
        val oauthBuildLabel = if (oauthBoundarySpec.isOAuthClientConfiguredInBuild) {
            if (isId) "Terkonfigurasi" else "Configured"
        } else {
            if (isId) "Belum Diprovisikan" else "Not Provisioned"
        }
        Text(
            text = if (isId) {
                "Mode: $modeLabel • Status: $authLabel • Klien OAuth: $oauthBuildLabel"
            } else {
                "Mode: $modeLabel • Auth: $authLabel • OAuth Client: $oauthBuildLabel"
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
        )
        if (accountSession.displayAlias.isNotBlank() || !accountSession.emailHint.isNullOrBlank()) {
            Text(
                text = listOfNotNull(
                    accountSession.displayAlias.takeIf { it.isNotBlank() },
                    accountSession.emailHint,
                ).joinToString(" • "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Text(
            text = accountSession.configurationStatus.statusReason.ifBlank { accountSession.lastAuthMessage },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { onSignInGoogle(context.findActivityOrSelf()) },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("governance_google_signin_button"),
            ) {
                Text(if (isId) "Masuk Google" else "Sign In Google", maxLines = 1)
            }
            OutlinedButton(
                onClick = onDisconnectGoogle,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("governance_google_disconnect_button"),
            ) {
                Text(if (isId) "Putuskan Akun" else "Disconnect", maxLines = 1)
            }
        }
        val syncReadyLabel = when (syncDescriptor.readinessState) {
            SyncReadinessState.OFFLINE_LOCAL_ONLY -> if (isId) "Offline (Lokal Saja)" else "Offline (Local Only)"
            SyncReadinessState.MISSING_USER_CONSENT -> if (isId) "Butuh Izin" else "Consent Required"
            SyncReadinessState.SYNC_BACKEND_NOT_CONFIGURED -> if (isId) "Backend Belum Ada" else "Backend Unconfigured"
            SyncReadinessState.READY_FOR_SYNC -> if (isId) "Siap Sinkronisasi" else "Ready to Sync"
        }
        OutlinedButton(
            onClick = onTriggerCloudSync,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("governance_cloud_sync_button"),
        ) {
            Text(
                if (isId) "Sinkronkan Sekarang ($syncReadyLabel)" else "Sync Cloud Now ($syncReadyLabel)",
            )
        }
        if (cloudSyncReport != null) {
            val statusText = cloudSyncStatusLabel(cloudSyncReport.status, lang)
            Text(
                text = if (isId) {
                    "Sinkronisasi ($statusText): ${cloudSyncReport.message} (antrean=${cloudSyncReport.pendingMutationsCount})"
                } else {
                    "Sync ($statusText): ${cloudSyncReport.message} (pending=${cloudSyncReport.pendingMutationsCount})"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        val migrationConsentNeeded = migrationPlan.status == AccountMigrationStatus.BLOCKED_MISSING_CONSENT
        Text(
            text = if (isId) {
                "Rencana Migrasi: ${if (migrationConsentNeeded) "Menunggu Izin Eksplisit" else "Siap"} • Penyimpanan Kunci: Keystore Perangkat"
            } else {
                "Migration Plan: ${if (migrationConsentNeeded) "Requires Explicit Consent" else "Ready"} • Key Vault: Device Keystore"
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    GoogleDriveBackupSection(
        state = state,
        connectivity = connectivity,
        accountSession = accountSession,
        driveState = driveBackupState,
        activityContextResolver = { ctx -> ctx.findActivityOrSelf() },
        onAuthorizeDrive = onAuthorizeDrive,
        onRefreshDriveBackups = onRefreshDriveBackups,
        onBackupToDriveNow = onBackupToDriveNow,
        onPrepareDriveRestore = onPrepareDriveRestore,
        onConfirmDriveRestore = onConfirmDriveRestore,
        onDismissDriveRestore = onDismissDriveRestore,
        onDeleteDriveBackup = onDeleteDriveBackup,
        onDisconnectDrive = onDisconnectDrive,
    )

    LabCard(tinted = true) {
        Text(if (isId) "Pemilihan Penyedia AI & Registri Model" else "AI Provider Selection & Model Registry", style = MaterialTheme.typography.titleMedium)
        LabPillRow(
            items = listOf(
                "cuya_local_rules" to (if (isId) "Lokal Rp0" else "Local Rp0"),
                GEMINI_PROVIDER_ID to "Gemini API",
                EXTERNAL_PROVIDER_ID to (if (isId) "HTTPS Kustom" else "Custom HTTPS"),
            ),
            selectedKey = activeProviderId,
            onSelect = onSelectAiProvider,
        )
        providerDescriptors.forEach { provider ->
            val models = ModelCapabilityRegistry.modelsForProvider(provider.providerId)
            val modelText = if (models.isEmpty()) "-" else models.joinToString(", ") {
                "${it.modelId} (${providerCostTierLabel(it.costTier, lang)})"
            }
            Text(
                text = "• ${provider.displayName}: ${providerAvailabilityLabel(provider.availabilityState, lang)} • ${provider.pricingDisclosure} • Model: $modelText",
                style = MaterialTheme.typography.bodySmall,
            )
        }

        if (activeProviderId == GEMINI_PROVIDER_ID || activeProviderId == EXTERNAL_PROVIDER_ID) {
            OutlinedTextField(
                value = tokenDraft,
                onValueChange = { tokenDraft = it },
                label = { Text(if (isId) "Token / API Key Resmi (Disegel Keystore)" else "Official Token / API Key (Keystore Sealed)") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("ai_provider_token_input"),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        onSaveProviderToken(activeProviderId, tokenDraft)
                        tokenDraft = ""
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("ai_save_token_button"),
                ) {
                    Text(if (isId) "Segel ke Vault" else "Seal in Vault", maxLines = 1)
                }
                OutlinedButton(
                    onClick = { onRevokeProviderToken(activeProviderId) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("ai_revoke_token_button"),
                ) {
                    Text(if (isId) "Cabut Token" else "Revoke Token", maxLines = 1)
                }
            }
            OutlinedButton(
                onClick = { onTestAiProviderConnection(activeProviderId) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("ai_test_connection_button"),
            ) {
                Text(if (isId) "Uji Koneksi Langsung" else "Test Live Connection")
            }
        }

        if (activeProviderId == EXTERNAL_PROVIDER_ID) {
            OutlinedTextField(
                value = endpointDraft,
                onValueChange = { endpointDraft = it },
                label = { Text(if (isId) "Endpoint HTTPS OpenAI-Compatible" else "HTTPS OpenAI-Compatible Endpoint") },
                placeholder = { Text("https://api.example.com/v1/chat/completions") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("external_ai_endpoint_input"),
            )
            OutlinedTextField(
                value = modelDraft,
                onValueChange = { modelDraft = it },
                label = { Text(if (isId) "ID Model (mis. gpt-4o-mini)" else "Model ID (e.g. gpt-4o-mini)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("external_ai_model_input"),
            )
            OutlinedButton(
                onClick = { onConfigureExternalAi(endpointDraft, modelDraft) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("external_ai_save_button"),
            ) {
                Text(if (isId) "Simpan Endpoint Eksternal" else "Save External Endpoint")
            }
        }
    }

    LabCard {
        Text(if (isId) "Apa Konteks yang Keluar dari Perangkat?" else "What Context Leaves Device?", style = MaterialTheme.typography.titleSmall)
        val extAiAllowed = state.consentLedger.hasActiveConsent(ConsentScope.EXTERNAL_AI_PROVIDER)
        val notesAllowed = state.consentLedger.hasActiveConsent(ConsentScope.PERSONAL_NOTES_IN_AI_CONTEXT)
        Text(
            text = if (isId) {
                "AI Eksternal=${if (extAiAllowed) "Diizinkan (Opt-in)" else "Nonaktif"} • Ringkasan Catatan Pribadi=${if (notesAllowed && extAiAllowed) "Diizinkan" else "Diblokir/Redaksi"}. Token OAuth, kunci AES Keystore, & jurnal pribadi tidak pernah dikirim tanpa persetujuan eksplisit."
            } else {
                "External AI=${if (extAiAllowed) "Opted-In" else "Disabled"} • Personal Notes Summary=${if (notesAllowed && extAiAllowed) "Allowed" else "Redacted/Blocked"}. OAuth secrets, Keystore keys, & private notes never leave the device without explicit consent."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (aiRouterDiagnostics.isNotEmpty()) {
            Text(if (isId) "Diagnostik Router AI Terbaru" else "Recent AI Router Diagnostics", style = MaterialTheme.typography.labelLarge)
            aiRouterDiagnostics.takeLast(5).reversed().forEach { entry ->
                val routeNote = if (entry.fallbackTriggered) {
                    if (isId) "Fallback Lokal (${entry.reasonCode})" else "Local Fallback (${entry.reasonCode})"
                } else {
                    if (isId) "Rute Langsung" else "Direct Route"
                }
                Text(
                    text = "• ${entry.requestedProviderId} → ${entry.resolvedProviderId} • $routeNote • ${entry.latencyMs}ms • ~${entry.estimatedPromptTokens} token",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
    }

    LabCard {
        Text(if (isId) "Buku Besar Persetujuan (ConsentLedger)" else "Granular Consent Ledger", style = MaterialTheme.typography.titleMedium)
        ConsentScope.entries.forEach { scope ->
            val granted = state.consentLedger.hasActiveConsent(scope)
            val stateHint = if (granted) (if (isId) "Aktif" else "Active") else (if (isId) "Nonaktif (aman)" else "Off (safe default)")
            ToggleSwitchRow(
                title = consentScopeTitle(scope, lang),
                subtitle = "$stateHint • ${consentScopeDescription(scope, lang)}",
                checked = granted,
                onCheckedChange = { onSetConsentScope(scope, it) },
                tag = "consent_${scope.name.lowercase()}",
            )
        }
    }
}

@Composable
fun ModularEcosystemLab(
    state: CuyaUiState,
    registry: ExpansionModuleRegistry,
    perfMonitor: LocalPerformanceMonitor,
    connectivity: ConnectivityState,
    onToggleModuleEnabled: (String) -> Unit,
) {
    val lang = state.preferences.language
    val isId = lang == AppLanguage.ID
    val perfSummary = perfMonitor.summary()
    val budget = remember { ResourceBudgetPolicy(lowRamDevice = true) }

    LabCard(tinted = true) {
        Text(if (isId) "Anggaran RAM 3 GB & Performa Lokal" else "3 GB RAM Budget & Local Performance", style = MaterialTheme.typography.titleMedium)
        Text(
            if (isId) {
                "Sampel: ${perfSummary.sampleCount} • Rata-rata: ${perfSummary.averageDurationMs}ms • Maks: ${perfSummary.maxDurationMs}ms • Cache Max: ${budget.maxRecommendedCacheBytes / (1024 * 1024)} MB"
            } else {
                "Samples: ${perfSummary.sampleCount} • Avg: ${perfSummary.averageDurationMs}ms • Max: ${perfSummary.maxDurationMs}ms • Cache Cap: ${budget.maxRecommendedCacheBytes / (1024 * 1024)} MB"
            },
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            text = if (isId) {
                "Jaringan: ${if (connectivity.isOnline) "Online" else "Offline"} • Terukur: ${if (connectivity.isMetered) "Ya" else "Tidak"}"
            } else {
                "Network: ${if (connectivity.isOnline) "Online" else "Offline"} • Metered: ${if (connectivity.isMetered) "Yes" else "No"}"
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
        )
    }

    LabCard {
        Text(if (isId) "Registri Modul Ekspansi (${registry.allModules().size})" else "Expansion Module Registry (${registry.allModules().size})", style = MaterialTheme.typography.titleSmall)
        registry.allModules().forEach { mod ->
            val enabled = mod.moduleId !in state.preferences.disabledModuleIds
            val offlineText = if (mod.offlineFallbackAvailable) {
                if (isId) "Tersedia Offline" else "Offline Ready"
            } else {
                if (isId) "Butuh Jaringan" else "Network Dependent"
            }
            ToggleSwitchRow(
                title = if (isId) mod.titleId else mod.titleEn,
                subtitle = "${layerDisplayName(mod.ownerLayer, lang)} • $offlineText",
                checked = enabled,
                onCheckedChange = { onToggleModuleEnabled(mod.moduleId) },
                tag = "mod_toggle_${mod.moduleId}",
            )
        }
    }
}

@Composable
fun RemoteUpdatesControlCard(
    state: CuyaUiState,
    connectivity: ConnectivityState,
    remoteUpdateReport: UpdateCycleReport?,
    isUpdateSyncing: Boolean,
    installedPacks: Map<String, InstalledPackRecord>,
    activeConfigs: List<FeatureConfigEntry>,
    onSetEndpointUrl: (String) -> Unit,
    onSetAllowMetered: (Boolean) -> Unit,
    onSetFrequencyMode: (String) -> Unit,
    onSetRemoteUpdateConsent: (Boolean) -> Unit,
    onSyncUpdates: () -> Unit,
    onRollbackPack: (String) -> Unit,
    onRemovePack: (String) -> Unit = {},
    manifestPreview: AdaptiveManifestPreview? = null,
    storageSummary: StorageCacheSummary = StorageCacheSummary(),
    onInspectUpdates: () -> Unit = onSyncUpdates,
    onConfirmManifestDownload: (Set<String>?) -> Unit = { onSyncUpdates() },
    onDismissManifestPreview: () -> Unit = {},
    onPauseUpdateDownload: () -> Unit = {},
    onCancelUpdateDownload: () -> Unit = {},
    onClearOpenKnowledgeCache: () -> Unit = {},
    onClearAdaptivePackStorage: () -> Unit = {},
    appReleaseReport: AppReleaseDiscoveryReport? = null,
    isAppReleaseChecking: Boolean = false,
    onCheckAppRelease: () -> Unit = {},
    onAcknowledgeAppUpgrade: () -> Unit = {},
    onShowNotice: (String) -> Unit = {},
) {
    val context = LocalContext.current
    val lang = state.preferences.language
    val isId = lang == AppLanguage.ID
    val provisionedManifestUrl = remember { PublisherProvisioning.defaultManifestUrl() }
    var endpointDraft by rememberSaveable(state.preferences.updateEndpointUrl, provisionedManifestUrl) {
        mutableStateOf(state.preferences.updateEndpointUrl.ifBlank { provisionedManifestUrl })
    }
    val hasConsent = state.consentLedger.hasActiveConsent(ConsentScope.REMOTE_CONTENT_UPDATES)
    val diagnostics = state.remoteCatalogDiagnostics
    val hasPublisherKeyRing = remember { PublisherProvisioning.isPublisherKeyRingConfigured() }

    EpistemicNoticeBanner(
        text = if (hasPublisherKeyRing) {
            if (isId) {
                "Status Kunci Publik Penerbit (TrustedKeyRing): TERKONFIGURASI (${BuildConfig.TRUSTED_PUB_KEY_ID}) • URL CDN Default: ${provisionedManifestUrl.ifBlank { "Manual" }}"
            } else {
                "Publisher Public Key Ring (TrustedKeyRing): PROVISIONED (${BuildConfig.TRUSTED_PUB_KEY_ID}) • Default CDN URL: ${provisionedManifestUrl.ifBlank { "Manual" }}"
            }
        } else {
            if (isId) {
                "Status Kunci Publik Penerbit (TrustedKeyRing): BELUM DIKONFIGURASI. Sinkronisasi jarak jauh akan fail-closed untuk manifes bertanda tangan sampai kunci publik ECDSA P-256 pemilik diprovisikan."
            } else {
                "Publisher Public Key Ring (TrustedKeyRing): NOT CONFIGURED. Signed manifest sync fails closed until the owner's ECDSA P-256 public key is provisioned."
            }
        },
        isWarning = !hasPublisherKeyRing,
    )

    EpistemicNoticeBanner(
        text = if (isId) {
            "Paket Konten JSON vs Rilis APK: Sinkronisasi ini hanya mengunduh paket konten deklaratif JSON (topik, studi kasus, config kompatibel) secara aman. Perubahan kode/UI native aplikasi tetap memerlukan rilis APK resmi."
        } else {
            "JSON Content Packs vs APK Release: This sync only downloads verified declarative JSON content packs (lessons, case studies, compatible flags). Native app code or UI updates always require a signed APK release."
        },
        isWarning = false,
    )

    LabCard {
        val signingModeLabel = if (BuildConfig.HAS_PRODUCTION_UPLOAD_SIGNING) {
            if (isId) "Rilis Independen (uploadRelease)" else "Independent Release (uploadRelease)"
        } else {
            if (isId) "Sandbox Uji (debugConfig)" else "Sandbox Test (debugConfig)"
        }
        val releaseConfigured = remember { PublisherProvisioning.defaultAppReleaseManifestUrl().isNotEmpty() }

        Text(
            text = if (isId) "Rilis APK Independen (GitHub & Situs Resmi)" else "Independent APK Release (GitHub & Official Website)",
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = if (isId) {
                "Versi terpasang: v${BuildConfig.VERSION_NAME} (code ${BuildConfig.VERSION_CODE}) • Min Android 7.0 (API 24) • Penandatanganan: $signingModeLabel"
            } else {
                "Installed version: v${BuildConfig.VERSION_NAME} (code ${BuildConfig.VERSION_CODE}) • Min Android 7.0 (API 24) • Signing: $signingModeLabel"
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (appReleaseReport?.upgradeDetected != null) {
            val up = appReleaseReport.upgradeDetected
            LabCard(tinted = true) {
                Text(
                    text = if (isId) {
                        "Pembaruan APK terdeteksi: code ${up.previousVersionCode} -> v${up.newVersionName} (${up.newVersionCode})"
                    } else {
                        "APK upgrade detected: code ${up.previousVersionCode} -> v${up.newVersionName} (${up.newVersionCode})"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                OutlinedButton(
                    onClick = onAcknowledgeAppUpgrade,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("acknowledge_app_upgrade_button"),
                ) {
                    Text(if (isId) "Tandai Sudah Dibaca" else "Dismiss Upgrade Notice")
                }
            }
        }
        Text(
            text = if (isId) {
                "CUYA DAILY didistribusikan hanya lewat GitHub Releases & situs resmi (Rp0). Aplikasi tidak pernah mengunduh diam-diam, memasang APK otomatis, atau melewati konfirmasi instalasi Android."
            } else {
                "CUYA DAILY is distributed strictly via GitHub Releases & the official website (Rp0). The app never silently installs APKs or bypasses Android install confirmation."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(
            enabled = !isAppReleaseChecking,
            onClick = onCheckAppRelease,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("check_app_release_button"),
        ) {
            Text(
                when {
                    isAppReleaseChecking -> if (isId) "Memeriksa Manifes Rilis..." else "Checking Release Manifest..."
                    releaseConfigured -> if (isId) "Cek Versi Rilis Resmi (Opsional)" else "Check Official Release (Optional)"
                    else -> if (isId) "Lihat Status Versi Lokal" else "Inspect Local Release Status"
                },
            )
        }
        var pendingReleaseBrowserConfirmUrl by remember { mutableStateOf<String?>(null) }
        if (appReleaseReport != null) {
            LabCard(tinted = true) {
                val manifest = appReleaseReport.availableManifest
                Text(
                    text = if (isId) {
                        "Status Rilis APK: ${appReleaseReport.status.name}"
                    } else {
                        "APK Release Status: ${appReleaseReport.status.name}"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = if (appReleaseReport.status == AppReleaseCheckStatus.UPDATE_AVAILABLE) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                )
                Text(appReleaseReport.message, style = MaterialTheme.typography.bodySmall)
                if (manifest != null) {
                    val sizeText = if (manifest.apkSizeBytes > 0L) {
                        " • ${formatCompactBytes(manifest.apkSizeBytes)}"
                    } else {
                        ""
                    }
                    Text(
                        text = "v${manifest.versionName} (${manifest.versionCode}) • ${manifest.releaseDate} • ${manifest.releaseChannel}$sizeText",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "SHA-256: ${manifest.apkSha256.lowercase()}",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (!appReleaseReport.verifiedKeyId.isNullOrBlank()) {
                        Text(
                            text = if (isId) {
                                "Terverifikasi ECDSA P-256 (${appReleaseReport.verifiedKeyId}) • Cocokkan SHA-256 sebelum instalasi manual."
                            } else {
                                "ECDSA P-256 verified (${appReleaseReport.verifiedKeyId}) • Verify APK SHA-256 before manual install."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (appReleaseReport.status == AppReleaseCheckStatus.UPDATE_AVAILABLE) {
                        val targetOfficialUrl = manifest.officialDownloadPageUrl.ifBlank {
                            manifest.releaseNotesUrl.ifBlank { AppDistributionSpecs.OFFICIAL_WEBSITE_DOWNLOAD_URL }
                        }
                        Button(
                            onClick = { pendingReleaseBrowserConfirmUrl = targetOfficialUrl },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("open_discovered_release_download_button"),
                        ) {
                            Text(
                                if (isId) {
                                    "Buka Halaman Unduhan Resmi v${manifest.versionName}"
                                } else {
                                    "Open Official Release Page v${manifest.versionName}"
                                },
                            )
                        }
                    }
                }
            }
        }
        val releaseDialogUrl = pendingReleaseBrowserConfirmUrl
        val releaseDialogManifest = appReleaseReport?.availableManifest
        if (releaseDialogUrl != null && releaseDialogManifest != null) {
            AlertDialog(
                onDismissRequest = { pendingReleaseBrowserConfirmUrl = null },
                modifier = Modifier.testTag("confirm_release_browser_dialog"),
                title = {
                    Text(
                        if (isId) {
                            "Unduh & Verifikasi Manual di Browser"
                        } else {
                            "Manual Download & Checksum Verification"
                        },
                    )
                },
                text = {
                    Text(
                        if (isId) {
                            "CUYA DAILY tidak mengunduh atau memasang APK secara otomatis. Browser perangkat akan membuka halaman resmi:\n$releaseDialogUrl\n\nCocokkan SHA-256 berkas APK setelah diunduh:\n${releaseDialogManifest.apkSha256.lowercase()}"
                        } else {
                            "CUYA DAILY never downloads or installs APKs inside the app. Your device browser will open the official page:\n$releaseDialogUrl\n\nVerify this APK SHA-256 checksum before tapping install in Android:\n${releaseDialogManifest.apkSha256.lowercase()}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            pendingReleaseBrowserConfirmUrl = null
                            val ok = launchTrustedOfficialReleasePage(context, releaseDialogUrl)
                            if (!ok) {
                                onShowNotice(if (isId) "Tidak dapat membuka browser" else "Unable to open browser")
                            }
                        },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("confirm_open_release_page_button"),
                    ) {
                        Text(if (isId) "Buka Browser" else "Open Browser")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { pendingReleaseBrowserConfirmUrl = null },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("cancel_open_release_page_button"),
                    ) {
                        Text(if (isId) "Batal" else "Cancel")
                    }
                },
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    val ok = launchTrustedOfficialReleasePage(context, AppDistributionSpecs.OFFICIAL_WEBSITE_DOWNLOAD_URL)
                    if (!ok) onShowNotice(if (isId) "Tidak dapat membuka browser" else "Unable to open browser")
                },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("open_official_website_release_button"),
            ) {
                Text(if (isId) "Situs Resmi" else "Official Website", maxLines = 1)
            }
            OutlinedButton(
                onClick = {
                    val ok = launchTrustedOfficialReleasePage(context, AppDistributionSpecs.OFFICIAL_GITHUB_RELEASES_URL)
                    if (!ok) onShowNotice(if (isId) "Tidak dapat membuka browser" else "Unable to open browser")
                },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("open_github_releases_button"),
            ) {
                Text("GitHub Releases", maxLines = 1)
            }
        }
    }

    LabCard {
        Text(if (isId) "Pembaruan Paket Konten HTTPS & Rollback" else "Signed HTTPS Content Updates & Rollback", style = MaterialTheme.typography.titleMedium)
        Text(
            text = if (isId) {
                "Pratinjau manifes & total ukuran sebelum mengunduh, cegah duplikasi paket terpasang, serta dukung Jeda/Batal unduhan kapan saja."
            } else {
                "Preview manifest packs and exact byte sizes before download, skip duplicate installed packs, and pause or cancel safely anytime."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        ToggleSwitchRow(
            title = if (isId) "Izinkan Sinkronisasi Paket Konten" else "Grant Remote Content Update Consent",
            subtitle = if (isId) "Wajib sebelum memeriksa manifes HTTPS statis." else "Required before querying static HTTPS manifests.",
            checked = hasConsent,
            onCheckedChange = onSetRemoteUpdateConsent,
            tag = "consent_remote_updates_switch",
        )
        ToggleSwitchRow(
            title = if (isId) "Izinkan di Jaringan Terukur (Seluler)" else "Allow Updates on Metered Network",
            subtitle = if (isId) "Default mati agar hemat kuota seluler." else "Default off to preserve mobile data.",
            checked = state.preferences.allowMeteredUpdates,
            onCheckedChange = onSetAllowMetered,
            tag = "allow_metered_updates_switch",
        )
        LabPillRow(
            items = listOf(
                "MANUAL_ONLY" to (if (isId) "Manual" else "Manual Only"),
                "WIFI_UNMETERED_DAILY" to "Wi-Fi Unmetered",
                "ANY_NETWORK_DAILY" to (if (isId) "Jaringan Apa Saja" else "Any Network"),
            ),
            selectedKey = state.preferences.updateFrequencyMode,
            onSelect = onSetFrequencyMode,
        )
        OutlinedTextField(
            value = endpointDraft,
            onValueChange = { endpointDraft = it },
            label = { Text(if (isId) "URL Manifes Statis HTTPS (opsional)" else "Static HTTPS Manifest URL (optional)") },
            placeholder = { Text("https://example.org/cuya/manifest.json") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("update_endpoint_input"),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { onSetEndpointUrl(endpointDraft) },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            ) {
                Text(if (isId) "Simpan URL" else "Save URL")
            }
            Button(
                enabled = !isUpdateSyncing,
                onClick = {
                    val trimmed = endpointDraft.trim()
                    onSetEndpointUrl(trimmed)
                    if (trimmed.isEmpty() || isValidSafeHttpsUrl(trimmed)) {
                        onInspectUpdates()
                    }
                },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("sync_updates_button"),
            ) {
                Text(if (isUpdateSyncing) "..." else (if (isId) "Pratinjau & Cek" else "Preview Updates"))
            }
        }
        if (isUpdateSyncing) {
            LabCard(tinted = true) {
                Text(
                    text = if (isId) "Sedang Memproses Manifes / Unduhan..." else "Processing Manifest / Pack Download...",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onPauseUpdateDownload,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("pause_update_download_button"),
                    ) {
                        Text(if (isId) "Jeda Unduhan" else "Pause")
                    }
                    OutlinedButton(
                        onClick = onCancelUpdateDownload,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("cancel_update_download_button"),
                    ) {
                        Text(if (isId) "Batal & Hapus" else "Cancel")
                    }
                }
            }
        }
        if (manifestPreview != null) {
            val actionableIds = remember(manifestPreview) {
                manifestPreview.pendingPacks
                    .filter { it.isCompatibleWithApp && !it.isDuplicateOrCurrent }
                    .map { it.descriptor.packId }
                    .toSet()
            }
            var selectedPackIds by rememberSaveable(manifestPreview.manifestVersion, actionableIds) {
                mutableStateOf(actionableIds)
            }
            val selectedRemainingBytes = remember(manifestPreview, selectedPackIds) {
                manifestPreview.pendingPacks
                    .filter { it.descriptor.packId in selectedPackIds }
                    .sumOf { (it.descriptor.sizeBytes - it.partialDownloadedBytes).coerceAtLeast(0L) }
            }
            LabCard(tinted = true) {
                Text(
                    text = if (isId) {
                        "Pratinjau Manifes v${manifestPreview.manifestVersion ?: 0} • Unduhan Terpilih: ${formatCompactBytes(selectedRemainingBytes)}"
                    } else {
                        "Manifest v${manifestPreview.manifestVersion ?: 0} Preview • Selected Download: ${formatCompactBytes(selectedRemainingBytes)}"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(manifestPreview.message, style = MaterialTheme.typography.bodySmall)
                if (manifestPreview.meteredWarning) {
                    Text(
                        text = if (isId) {
                            "Peringatan: Anda berada di jaringan terukur/seluler. Anda tetap dapat mengonfirmasi unduhan manual atau beralih ke Wi-Fi."
                        } else {
                            "Warning: Metered/cellular network detected. You can still confirm manual download or switch to Wi-Fi."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                manifestPreview.pendingPacks.forEach { previewItem ->
                    val canSelect = previewItem.isCompatibleWithApp && !previewItem.isDuplicateOrCurrent
                    val statusTag = when {
                        !previewItem.isCompatibleWithApp -> if (isId) "Butuh APK lebih baru" else "Requires newer APK"
                        previewItem.isDuplicateOrCurrent -> if (isId) "Sudah terpasang (Dilewati)" else "Already installed (Skipped)"
                        previewItem.partialDownloadedBytes > 0L -> if (isId) {
                            "Lanjut .part (${formatCompactBytes(previewItem.partialDownloadedBytes)}/${formatCompactBytes(previewItem.descriptor.sizeBytes)})"
                        } else {
                            "Resume .part (${formatCompactBytes(previewItem.partialDownloadedBytes)}/${formatCompactBytes(previewItem.descriptor.sizeBytes)})"
                        }
                        else -> if (isId) {
                            "Siap diunduh (${formatCompactBytes(previewItem.descriptor.sizeBytes)})"
                        } else {
                            "Ready (${formatCompactBytes(previewItem.descriptor.sizeBytes)})"
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (canSelect) {
                            Checkbox(
                                checked = previewItem.descriptor.packId in selectedPackIds,
                                onCheckedChange = { checked ->
                                    selectedPackIds = if (checked) {
                                        selectedPackIds + previewItem.descriptor.packId
                                    } else {
                                        selectedPackIds - previewItem.descriptor.packId
                                    }
                                },
                                modifier = Modifier.testTag("preview_pack_checkbox_${previewItem.descriptor.packId}"),
                            )
                        }
                        Text(
                            text = "${previewItem.descriptor.title} (v${previewItem.descriptor.version}) — $statusTag",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (previewItem.isDuplicateOrCurrent) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onDismissManifestPreview,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("dismiss_manifest_preview_button"),
                    ) {
                        Text(if (isId) "Tutup" else "Dismiss")
                    }
                    if (manifestPreview.hasActionableDownloads) {
                        Button(
                            enabled = selectedPackIds.isNotEmpty(),
                            onClick = { onConfirmManifestDownload(selectedPackIds) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("confirm_manifest_download_button"),
                        ) {
                            Text(
                                if (isId) "Unduh (${selectedPackIds.size})" else "Download (${selectedPackIds.size})",
                            )
                        }
                    }
                }
            }
        }
        Text(
            text = if (isId) {
                "Jaringan: ${if (connectivity.isOnline) "Online" else "Offline"} • Terukur: ${if (connectivity.isMetered) "Ya" else "Tidak"} • Config Jarak Jauh: ${activeConfigs.size}"
            } else {
                "Network: ${if (connectivity.isOnline) "Online" else "Offline"} • Metered: ${if (connectivity.isMetered) "Yes" else "No"} • Remote Configs: ${activeConfigs.size}"
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
        )
        Text(
            if (isId) {
                "Katalog Aktif: ${diagnostics.activePacks.size} paket • +${diagnostics.totalRemoteLessons} topik • +${diagnostics.totalRemoteCaseStudies} studi kasus (rev ${state.catalogRevision})"
            } else {
                "Runtime Catalog: ${diagnostics.activePacks.size} pack(s) • +${diagnostics.totalRemoteLessons} lessons • +${diagnostics.totalRemoteCaseStudies} case studies (rev ${state.catalogRevision})"
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        LabCard(tinted = true) {
            Text(
                text = if (isId) "Rincian Penyimpanan Lokal" else "Local Storage Breakdown",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = if (isId) {
                    "Pengetahuan Terbuka: ${formatCompactBytes(storageSummary.openKnowledgeBytes)} • Paket Konten Adaptif: ${formatCompactBytes(storageSummary.adaptivePacksBytes)}"
                } else {
                    "Open Knowledge Cache: ${formatCompactBytes(storageSummary.openKnowledgeBytes)} • Adaptive Content Packs: ${formatCompactBytes(storageSummary.adaptivePacksBytes)}"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onClearOpenKnowledgeCache,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("clear_open_knowledge_cache_button"),
                ) {
                    Text(if (isId) "Bersihkan Web Cache" else "Clear Web Cache", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onClearAdaptivePackStorage,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("clear_adaptive_pack_cache_button"),
                ) {
                    Text(if (isId) "Bersihkan Paket" else "Clear Packs", maxLines = 1)
                }
            }
        }
        if (diagnostics.rejectedMessages.isNotEmpty()) {
            Text(
                text = (if (isId) "Catatan penolakan aman: " else "Safely rejected items: ") +
                    diagnostics.rejectedMessages.take(2).joinToString("; "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.tertiary,
            )
        }
        if (remoteUpdateReport != null) {
            LabCard(tinted = true) {
                Text(
                    text = "${if (isId) "Status" else "Status"}: ${updateStatusLabel(remoteUpdateReport.status, lang)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(remoteUpdateReport.message, style = MaterialTheme.typography.bodySmall)
                Text("Cache: ${formatCompactBytes(remoteUpdateReport.bytesUsedAfterCycle)}", style = MaterialTheme.typography.labelSmall)
            }
        }
        if (installedPacks.isEmpty()) {
            StudioEmptyStateCard(
                title = if (isId) "Belum Ada Paket Konten Tambahan" else "No Extra Content Packs Installed",
                subtitle = if (isId) {
                    "Katalog bawaan sudah 100% tersedia offline. Gunakan Pratinjau & Cek di atas saat terhubung internet bila ingin mengunduh paket JSON tambahan."
                } else {
                    "Built-in curriculum is 100% offline-ready. Use Preview Updates above while online to inspect optional JSON content packs."
                },
            )
        }
        installedPacks.values.forEach { pack ->
            LabCard(tinted = true) {
                Text("${pack.title} (${pack.packId} v${pack.activeVersion})", style = MaterialTheme.typography.labelLarge)
                val provSummary = listOfNotNull(
                    pack.sourceName.takeIf { it.isNotBlank() },
                    pack.license.takeIf { it.isNotBlank() },
                    pack.language.takeIf { it.isNotBlank() }?.uppercase(),
                ).joinToString(" • ")
                if (provSummary.isNotBlank()) {
                    Text(provSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
                Text("SHA-256: ${pack.activeSha256Hex.take(20)}… • ${formatCompactBytes(pack.sizeBytes)}", style = MaterialTheme.typography.labelSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (pack.previousVersion != null) {
                        OutlinedButton(
                            onClick = { onRollbackPack(pack.packId) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("rollback_pack_${pack.packId}"),
                        ) {
                            Text(if (isId) "Rollback v${pack.previousVersion}" else "Rollback v${pack.previousVersion}")
                        }
                    }
                    OutlinedButton(
                        onClick = { onRemovePack(pack.packId) },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("remove_pack_${pack.packId}"),
                    ) {
                        Text(if (isId) "Hapus Paket" else "Remove Pack")
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.labelLarge)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange, modifier = Modifier.testTag(tag))
    }
}
