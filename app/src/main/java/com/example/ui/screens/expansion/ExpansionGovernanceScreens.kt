package com.example.ui.screens.expansion

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.connectivity.ConnectivityState
import com.example.core.architecture.ExpansionModuleRegistry
import com.example.core.contracts.FeatureConfigEntry
import com.example.core.contracts.isValidSafeHttpsUrl
import com.example.identity.AccountIdentityMode
import com.example.identity.AccountPrivacyCoordinator
import com.example.identity.AccountSessionState
import com.example.identity.ConsentScope
import com.example.identity.GoogleOAuthBoundarySpec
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
import com.example.ui.CuyaUiState
import com.example.updates.InstalledPackRecord
import com.example.updates.PublisherProvisioning
import com.example.updates.UpdateCycleReport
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
    aiRouterDiagnostics: List<AiRouterDiagnosticEntry> = emptyList(),
    onSignInGoogle: (Context?) -> Unit = {},
    onDisconnectGoogle: () -> Unit = {},
    onTriggerCloudSync: () -> Unit = {},
    onSelectAiProvider: (String) -> Unit = {},
    onConfigureExternalAi: (String, String) -> Unit = { _, _ -> },
    onSaveProviderToken: (String, String) -> Unit = { _, _ -> },
    onRevokeProviderToken: (String) -> Unit = {},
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
        Text(
            text = "Mode=${accountSession.mode.name} • Auth=${accountSession.authStatus.name} • OAuthBuild=${oauthBoundarySpec.isOAuthClientConfiguredInBuild}",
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
        OutlinedButton(
            onClick = onTriggerCloudSync,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("governance_cloud_sync_button"),
        ) {
            Text(
                if (isId) "Sinkronkan Sekarang (${syncDescriptor.readinessState.name})" else "Sync Cloud Now (${syncDescriptor.readinessState.name})",
            )
        }
        if (cloudSyncReport != null) {
            Text(
                text = "Sync ${cloudSyncReport.status.name}: ${cloudSyncReport.message} (pending=${cloudSyncReport.pendingMutationsCount})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Text(
            text = "Migration=${migrationPlan.status.name} • Keystore=${com.example.identity.CUYA_KEYSTORE_ALIAS}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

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
            val modelText = if (models.isEmpty()) "-" else models.joinToString(", ") { "${it.modelId} (${it.costTier.name})" }
            Text(
                text = "• ${provider.displayName}: ${provider.availabilityState.name} • ${provider.pricingDisclosure} • Models: $modelText",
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
                Text(
                    text = "• ${entry.requestedProviderId} -> ${entry.resolvedProviderId} | fallback=${entry.fallbackTriggered} (${entry.reasonCode}) | ${entry.latencyMs}ms | ~${entry.estimatedPromptTokens} tok",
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
            ToggleSwitchRow(
                title = scope.name,
                subtitle = if (granted) (if (isId) "Disetujui pengguna" else "Granted by user") else (if (isId) "Nonaktif (default aman)" else "Revoked / Inactive"),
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
    val perfSummary = remember { perfMonitor.summary() }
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
            "Network=${if (connectivity.isOnline) "Online" else "Offline"} • Metered=${connectivity.isMetered}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
        )
    }

    LabCard {
        Text(if (isId) "Registri Modul Ekspansi (${registry.allModules().size})" else "Expansion Module Registry (${registry.allModules().size})", style = MaterialTheme.typography.titleSmall)
        registry.allModules().forEach { mod ->
            val enabled = mod.moduleId !in state.preferences.disabledModuleIds
            ToggleSwitchRow(
                title = if (isId) mod.titleId else mod.titleEn,
                subtitle = "${mod.ownerLayer.name} • offline=${mod.offlineFallbackAvailable}",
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
) {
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

    LabCard {
        Text(if (isId) "Pembaruan Paket Konten HTTPS & Rollback" else "Signed HTTPS Content Updates & Rollback", style = MaterialTheme.typography.titleMedium)
        Text(
            text = if (isId) {
                "Hanya JSON deklaratif HTTPS + verifikasi SHA-256 & ECDSA P-256. Paket valid otomatis digabung ke Katalog Belajar & Pustaka Kasus secara aman tanpa menimpa konten bawaan."
            } else {
                "Declarative HTTPS JSON only + SHA-256 & ECDSA P-256 verification. Validated bundles dynamically merge into Learn & Case Library without overwriting built-in lessons."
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
                        onSyncUpdates()
                    }
                },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("sync_updates_button"),
            ) {
                Text(if (isUpdateSyncing) "..." else (if (isId) "Periksa Pembaruan" else "Check Updates"))
            }
        }
        Text(
            "Network=${if (connectivity.isOnline) "Online" else "Offline"} • Metered=${connectivity.isMetered} • Configs=${activeConfigs.size}",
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
                Text("Status: ${remoteUpdateReport.status.name}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Text(remoteUpdateReport.message, style = MaterialTheme.typography.bodySmall)
                Text("Cache: ${remoteUpdateReport.bytesUsedAfterCycle} bytes", style = MaterialTheme.typography.labelSmall)
            }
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
                Text("SHA-256: ${pack.activeSha256Hex.take(20)}… • ${pack.sizeBytes} B", style = MaterialTheme.typography.labelSmall)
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
