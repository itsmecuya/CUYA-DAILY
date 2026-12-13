package com.example.ui.screens.expansion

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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.connectivity.ConnectivityState
import com.example.core.architecture.ExpansionModuleRegistry
import com.example.core.contracts.FeatureConfigEntry
import com.example.core.contracts.isValidSafeHttpsUrl
import com.example.identity.AccountIdentityMode
import com.example.identity.AccountPrivacyCoordinator
import com.example.identity.ConsentScope
import com.example.identity.GoogleOAuthBoundarySpec
import com.example.intelligence.IntelligenceProviderCatalog
import com.example.model.AppLanguage
import com.example.model.PrefLimits
import com.example.runtime.LocalPerformanceMonitor
import com.example.runtime.ResourceBudgetPolicy
import com.example.ui.CuyaUiState
import com.example.updates.InstalledPackRecord
import com.example.updates.UpdateCycleReport
import kotlin.math.roundToInt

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
) {
    val lang = state.preferences.language
    val isId = lang == AppLanguage.ID
    val syncDescriptor = remember(connectivity.isOnline, state.consentLedger) {
        AccountPrivacyCoordinator.evaluateSyncReadiness(
            isOnline = connectivity.isOnline,
            consentLedger = state.consentLedger,
            remoteBackendConfigured = false,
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
            "Transparansi Tata Kelola: login Google tidak membuka kuota Gemini API; saat ini hanya mesin deterministik lokal yang aktif (Rp0)."
        } else {
            "Governance Honesty: Google consumer login never grants Gemini API quota; currently only the Rp0 local deterministic engine is active."
        },
    )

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

    LabCard(tinted = true) {
        Text(if (isId) "Status Penyedia AI & Batas OAuth" else "AI Providers & OAuth Boundary Status", style = MaterialTheme.typography.titleSmall)
        Text(
            "OAuth Build Configured=${oauthBoundarySpec.isOAuthClientConfiguredInBuild} • Sync=${syncDescriptor.readinessState.name} • Migration=${migrationPlan.status.name}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
        )
        IntelligenceProviderCatalog.defaults().forEach { provider ->
            Text(
                "• ${provider.displayName}: ${provider.availabilityState.name} (${provider.pricingDisclosure})",
                style = MaterialTheme.typography.bodySmall,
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
    var endpointDraft by rememberSaveable(state.preferences.updateEndpointUrl) {
        mutableStateOf(state.preferences.updateEndpointUrl)
    }
    val hasConsent = state.consentLedger.hasActiveConsent(ConsentScope.REMOTE_CONTENT_UPDATES)
    val diagnostics = state.remoteCatalogDiagnostics

    EpistemicNoticeBanner(
        text = if (isId) {
            "Status Kunci Publik Penerbit (TrustedKeyRing): BELUM DIKONFIGURASI. Sinkronisasi jarak jauh akan fail-closed untuk manifes bertanda tangan sampai kunci publik ECDSA P-256 pemilik diprovisikan."
        } else {
            "Publisher Public Key Ring (TrustedKeyRing): NOT CONFIGURED. Signed manifest sync fails closed until the owner's ECDSA P-256 public key is provisioned."
        },
        isWarning = true,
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
