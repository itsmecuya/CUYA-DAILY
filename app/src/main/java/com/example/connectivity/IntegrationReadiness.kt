package com.example.connectivity

import com.example.core.contracts.isValidSafeHttpsUrl
import com.example.identity.AccountIdentityMode
import com.example.identity.AccountSessionState
import com.example.identity.ConsentLedger
import com.example.identity.ConsentScope
import com.example.identity.ProviderAuthStatus
import com.example.integrations.ConfigFieldStatus
import com.example.integrations.OwnerBuildIntegrationAudit
import com.example.integrations.OwnerIntegrationConfig
import com.example.intelligence.AiProviderDescriptor
import com.example.intelligence.AiRouterDiagnosticEntry
import com.example.intelligence.EXTERNAL_PROVIDER_ID
import com.example.intelligence.GEMINI_PROVIDER_ID
import com.example.intelligence.ProviderAvailabilityState
import com.example.model.AppLanguage
import com.example.model.UserPreferences
import com.example.sync.CloudSyncOperationReport
import com.example.sync.CloudSyncStatus
import com.example.updates.AdaptiveUpdateStatus
import com.example.updates.UpdateCycleReport

enum class IntegrationServiceId {
    GOOGLE_IDENTITY,
    GOOGLE_DRIVE,
    GEMINI_AI,
    OTHER_AI_PROVIDERS,
    CLOUD_SYNC,
    DYNAMIC_CONTENT_CDN,
    TRUSTED_PUBLISHER_KEY,
    PRODUCTION_SIGNING,
}

enum class IntegrationDashboardStatus(
    val labelEn: String,
    val labelId: String,
) {
    NOT_CONFIGURED("Not configured", "Belum dikonfigurasi"),
    READY_FOR_CONFIGURATION("Ready for configuration", "Siap dikonfigurasi"),
    CONNECTED("Connected", "Terhubung"),
    PERMISSION_REQUIRED("Permission required", "Izin diperlukan"),
    ERROR("Error", "Error"),
    DISABLED("Disabled", "Dinonaktifkan"),
    ;

    fun localizedLabel(language: AppLanguage): String =
        if (language == AppLanguage.ID) labelId else labelEn
}

data class IntegrationServiceStatusItem(
    val id: IntegrationServiceId,
    val title: String,
    val status: IntegrationDashboardStatus,
    val summary: String,
    val setupInstruction: String,
    val isOptional: Boolean = true,
)

data class IntegrationReadinessSnapshot(
    val items: List<IntegrationServiceStatusItem>,
    val optionalNote: String,
) {
    fun itemFor(id: IntegrationServiceId): IntegrationServiceStatusItem? = items.find { it.id == id }
}

/**
 * Pure deterministic evaluator for all 8 external / owner integration points surfaced in
 * Settings -> Connected Services. Never marks any integration as [IntegrationDashboardStatus.CONNECTED]
 * unless a real session, verified inference call, verified manifest check, or synced backend report succeeded.
 */
object IntegrationReadinessEvaluator {

    fun evaluate(
        language: AppLanguage,
        buildAudit: OwnerBuildIntegrationAudit,
        preferences: UserPreferences,
        consentLedger: ConsentLedger,
        accountSession: AccountSessionState,
        providerDescriptors: List<AiProviderDescriptor>,
        aiRouterDiagnostics: List<AiRouterDiagnosticEntry>,
        cloudSyncReport: CloudSyncOperationReport?,
        remoteUpdateReport: UpdateCycleReport?,
        isDriveAppDataProvisionedInBuild: Boolean = false,
        isCloudSyncBackendProvisioned: Boolean = false,
        nowEpochMs: Long = System.currentTimeMillis(),
    ): IntegrationReadinessSnapshot {
        val isId = language == AppLanguage.ID
        val geminiDesc = providerDescriptors.find { it.providerId == GEMINI_PROVIDER_ID }
        val externalDesc = providerDescriptors.find { it.providerId == EXTERNAL_PROVIDER_ID }
        val lastGeminiDiag = aiRouterDiagnostics.lastOrNull { it.requestedProviderId == GEMINI_PROVIDER_ID }
        val lastExternalDiag = aiRouterDiagnostics.lastOrNull { it.requestedProviderId == EXTERNAL_PROVIDER_ID }

        val items = listOf(
            evaluateGoogleIdentity(isId, buildAudit, consentLedger, accountSession, nowEpochMs),
            evaluateGoogleDrive(isId, buildAudit, consentLedger, cloudSyncReport, isDriveAppDataProvisionedInBuild),
            evaluateGemini(isId, preferences, consentLedger, geminiDesc, lastGeminiDiag),
            evaluateOtherAiProviders(isId, preferences, consentLedger, externalDesc, lastExternalDiag),
            evaluateCloudSync(isId, consentLedger, accountSession, cloudSyncReport, isCloudSyncBackendProvisioned, nowEpochMs),
            evaluateDynamicContentCdn(isId, buildAudit, preferences, consentLedger, remoteUpdateReport),
            evaluateTrustedPublisherKey(isId, buildAudit, remoteUpdateReport),
            evaluateProductionSigning(isId, buildAudit),
        )

        return IntegrationReadinessSnapshot(
            items = items,
            optionalNote = if (isId) {
                "Seluruh layanan eksternal bersifat opsional. Fitur inti belajar, Decision Lab, retensi, dan cadangan SAF tetap 100% berfungsi offline di Rp0."
            } else {
                "All external services are optional. Core learning, Decision Lab, retention, and SAF backup remain 100% functional offline at Rp0."
            },
        )
    }

    private fun evaluateGoogleIdentity(
        isId: Boolean,
        buildAudit: OwnerBuildIntegrationAudit,
        consentLedger: ConsentLedger,
        session: AccountSessionState,
        nowEpochMs: Long,
    ): IntegrationServiceStatusItem {
        val hasConsent = consentLedger.hasActiveConsent(ConsentScope.GOOGLE_IDENTITY_PROFILE)
        val (status, summary) = when {
            buildAudit.googleWebClientId.status == ConfigFieldStatus.INVALID_OR_PLACEHOLDER -> {
                IntegrationDashboardStatus.ERROR to buildAudit.googleWebClientId.reason
            }
            session.authStatus == ProviderAuthStatus.REVOKED_OR_EXPIRED -> {
                IntegrationDashboardStatus.ERROR to if (isId) {
                    "Kredensial Google kedaluwarsa atau dicabut; masuk ulang jika masih ingin terhubung."
                } else {
                    "Google credential expired or revoked; sign in again if you want to reconnect."
                }
            }
            session.isSessionActiveAt(nowEpochMs) -> {
                IntegrationDashboardStatus.CONNECTED to if (isId) {
                    "Terhubung sebagai ${session.displayAlias.ifBlank { "Akun Google" }} via Credential Manager (identitas profil saja; tidak membuka kuota Gemini)."
                } else {
                    "Connected as ${session.displayAlias.ifBlank { "Google Account" }} via Credential Manager (profile only; never unlocks Gemini API quota)."
                }
            }
            buildAudit.googleWebClientId.status == ConfigFieldStatus.UNCONFIGURED -> {
                IntegrationDashboardStatus.NOT_CONFIGURED to if (isId) {
                    "CUYA_GOOGLE_WEB_CLIENT_ID belum diisi di build. Mode Lokal-Saja aktif penuh di Rp0."
                } else {
                    "CUYA_GOOGLE_WEB_CLIENT_ID is empty in build. Local-Only mode stays fully active at Rp0."
                }
            }
            !hasConsent -> {
                IntegrationDashboardStatus.PERMISSION_REQUIRED to if (isId) {
                    "OAuth Web Client ID tersedia, tetapi izin GOOGLE_IDENTITY_PROFILE masih nonaktif."
                } else {
                    "OAuth Web Client ID is provisioned, but GOOGLE_IDENTITY_PROFILE consent is off."
                }
            }
            else -> {
                IntegrationDashboardStatus.READY_FOR_CONFIGURATION to if (isId) {
                    "OAuth Web Client ID siap (${buildAudit.googleWebClientId.sanitizedPreview}). Ketuk Masuk dengan Google untuk memverifikasi."
                } else {
                    "OAuth Web Client ID ready (${buildAudit.googleWebClientId.sanitizedPreview}). Tap Sign in with Google to verify."
                }
            }
        }
        return IntegrationServiceStatusItem(
            id = IntegrationServiceId.GOOGLE_IDENTITY,
            title = if (isId) "Google Identity (Masuk Tanpa Kata Sandi)" else "Google Identity (Passwordless Sign-In)",
            status = status,
            summary = summary,
            setupInstruction = if (isId) {
                "Isi CUYA_GOOGLE_WEB_CLIENT_ID di owner-integration.properties (OAuth Web Client ID dari GCP, beserta SHA-1/SHA-256 klien Android)."
            } else {
                "Set CUYA_GOOGLE_WEB_CLIENT_ID in owner-integration.properties (GCP OAuth Web Client ID plus Android OAuth SHA-1/SHA-256 fingerprints)."
            },
        )
    }

    private fun evaluateGoogleDrive(
        isId: Boolean,
        buildAudit: OwnerBuildIntegrationAudit,
        consentLedger: ConsentLedger,
        cloudSyncReport: CloudSyncOperationReport?,
        isDriveAppDataProvisionedInBuild: Boolean,
    ): IntegrationServiceStatusItem {
        val hasSyncConsent = consentLedger.hasActiveConsent(ConsentScope.MULTI_DEVICE_SYNC)
        val hasIdentityConsent = consentLedger.hasActiveConsent(ConsentScope.GOOGLE_IDENTITY_PROFILE)
        val (status, summary) = when {
            buildAudit.googleWebClientId.status == ConfigFieldStatus.INVALID_OR_PLACEHOLDER -> {
                IntegrationDashboardStatus.ERROR to if (isId) {
                    "Konfigurasi OAuth Google tidak valid; perbaiki CUYA_GOOGLE_WEB_CLIENT_ID terlebih dahulu."
                } else {
                    "Invalid Google OAuth config; fix CUYA_GOOGLE_WEB_CLIENT_ID first."
                }
            }
            isDriveAppDataProvisionedInBuild && cloudSyncReport?.status == CloudSyncStatus.ERROR -> {
                IntegrationDashboardStatus.ERROR to cloudSyncReport.message
            }
            isDriveAppDataProvisionedInBuild && cloudSyncReport?.status == CloudSyncStatus.SYNCED -> {
                IntegrationDashboardStatus.CONNECTED to if (isId) {
                    "Google Drive appDataFolder tersinkronisasi untuk akun terisolasi."
                } else {
                    "Google Drive appDataFolder synced for isolated account."
                }
            }
            !isDriveAppDataProvisionedInBuild -> {
                IntegrationDashboardStatus.NOT_CONFIGURED to if (isId) {
                    "API Drive appDataFolder otomatis belum diaktifkan/diuji live. Gunakan Cadangan JSON via pemilih file Drive/SAF di Rp0."
                } else {
                    "Automatic Drive appDataFolder API is not enabled or live-tested yet. Use SAF JSON Backup via the Drive file picker at Rp0."
                }
            }
            !hasIdentityConsent || !hasSyncConsent -> {
                IntegrationDashboardStatus.PERMISSION_REQUIRED to if (isId) {
                    "Izin GOOGLE_IDENTITY_PROFILE dan MULTI_DEVICE_SYNC diperlukan sebelum akses drive.appdata."
                } else {
                    "GOOGLE_IDENTITY_PROFILE and MULTI_DEVICE_SYNC consents are required for drive.appdata."
                }
            }
            else -> {
                IntegrationDashboardStatus.READY_FOR_CONFIGURATION to if (isId) {
                    "Adapter Drive appDataFolder siap diotorisasi saat pengguna memilih Sinkronkan."
                } else {
                    "Drive appDataFolder adapter ready for authorization when user runs Sync."
                }
            }
        }
        return IntegrationServiceStatusItem(
            id = IntegrationServiceId.GOOGLE_DRIVE,
            title = if (isId) "Google Drive (API appDataFolder Otomatis)" else "Google Drive (Automatic appDataFolder API)",
            status = status,
            summary = summary,
            setupInstruction = if (isId) {
                "Memerlukan Google Cloud Drive API aktif, OAuth scope drive.appdata via AuthorizationClient, dan persetujuan pengguna. Cadangan manual SAF tidak butuh setup ini."
            } else {
                "Requires enabled Drive API in GCP, OAuth drive.appdata access token flow, and user consent. Manual SAF Backup works today without this."
            },
        )
    }

    private fun evaluateGemini(
        isId: Boolean,
        preferences: UserPreferences,
        consentLedger: ConsentLedger,
        geminiDesc: AiProviderDescriptor?,
        lastGeminiDiag: AiRouterDiagnosticEntry?,
    ): IntegrationServiceStatusItem {
        val hasVaultCredential = geminiDesc?.availabilityState == ProviderAvailabilityState.READY
        val hasConsent = consentLedger.hasActiveConsent(ConsentScope.EXTERNAL_AI_PROVIDER)
        val lastCallFailed = isRealProviderFailure(lastGeminiDiag, GEMINI_PROVIDER_ID)
        val lastCallSucceeded = lastGeminiDiag != null &&
            !lastGeminiDiag.fallbackTriggered &&
            lastGeminiDiag.resolvedProviderId == GEMINI_PROVIDER_ID &&
            lastGeminiDiag.reasonCode == "PROVIDER_SUCCESS"

        val (status, summary) = when {
            lastCallFailed -> {
                IntegrationDashboardStatus.ERROR to if (isId) {
                    "Permintaan Gemini terakhir fallback ke mesin lokal: ${lastGeminiDiag?.reasonCode.orEmpty()}"
                } else {
                    "Last Gemini call fell back to local rules: ${lastGeminiDiag?.reasonCode.orEmpty()}"
                }
            }
            !preferences.aiCompanionEnabled && !hasVaultCredential -> {
                IntegrationDashboardStatus.DISABLED to if (isId) {
                    "Pendamping AI eksternal dimatikan; mesin aturan deterministik Rp0 aktif."
                } else {
                    "External AI companion is disabled; Rp0 deterministic local rules active."
                }
            }
            hasVaultCredential && !hasConsent -> {
                IntegrationDashboardStatus.PERMISSION_REQUIRED to if (isId) {
                    "Kunci Gemini tersimpan aman di Keystore Vault, tetapi izin EXTERNAL_AI_PROVIDER masih mati."
                } else {
                    "Gemini key is sealed in Keystore Vault, but EXTERNAL_AI_PROVIDER consent is still off."
                }
            }
            hasVaultCredential && hasConsent && lastCallSucceeded -> {
                IntegrationDashboardStatus.CONNECTED to if (isId) {
                    "Koneksi resmi Gemini API terverifikasi pada sesi ini (model ${geminiDesc?.availableModels?.firstOrNull() ?: "gemini-2.5-flash"})."
                } else {
                    "Official Gemini API call verified in this session (${geminiDesc?.availableModels?.firstOrNull() ?: "gemini-2.5-flash"})."
                }
            }
            hasVaultCredential && hasConsent -> {
                IntegrationDashboardStatus.READY_FOR_CONFIGURATION to if (isId) {
                    "Kunci Gemini tersimpan & izin aktif; belum diuji ke endpoint live. Uji di Studio #19 untuk memverifikasi."
                } else {
                    "Gemini key stored & consented; awaiting first live call verification in Studio #19."
                }
            }
            preferences.preferredAiProviderId == GEMINI_PROVIDER_ID && !hasConsent -> {
                IntegrationDashboardStatus.PERMISSION_REQUIRED to if (isId) {
                    "Gemini dipilih sebagai penyedia pilihan, tetapi belum ada izin EXTERNAL_AI_PROVIDER dan kunci Keystore."
                } else {
                    "Gemini is selected, but EXTERNAL_AI_PROVIDER consent and Keystore credential are still required."
                }
            }
            else -> {
                IntegrationDashboardStatus.NOT_CONFIGURED to if (isId) {
                    "Belum ada kunci Gemini Developer API di Keystore Vault. Login Google saja tidak memberi kuota Gemini."
                } else {
                    "No Gemini Developer API key in Keystore Vault. Google Sign-In never grants Gemini API access."
                }
            }
        }
        return IntegrationServiceStatusItem(
            id = IntegrationServiceId.GEMINI_AI,
            title = if (isId) "Gemini API (Opsional • BYO Key / Proxy)" else "Gemini API (Optional • BYO Key / Proxy)",
            status = status,
            summary = summary,
            setupInstruction = if (isId) {
                "Masukkan kunci resmi Google AI Studio di Studio #19 -> Keystore Vault dan aktifkan izin AI Eksternal (atau gunakan backend proxy bertoken server)."
            } else {
                "Enter an official Google AI Studio key inside Studio #19 -> Keystore Vault and grant External AI consent (or wire a server-mediated token backend)."
            },
        )
    }

    private fun evaluateOtherAiProviders(
        isId: Boolean,
        preferences: UserPreferences,
        consentLedger: ConsentLedger,
        externalDesc: AiProviderDescriptor?,
        lastExternalDiag: AiRouterDiagnosticEntry?,
    ): IntegrationServiceStatusItem {
        val rawEndpoint = preferences.externalAiEndpointUrl.trim()
        val endpointInvalid = rawEndpoint.isNotEmpty() &&
            (OwnerIntegrationConfig.isPlaceholderValue(rawEndpoint) || !isValidSafeHttpsUrl(rawEndpoint))
        val hasTokenInVault = externalDesc?.availabilityState == ProviderAvailabilityState.READY
        val hasConsent = consentLedger.hasActiveConsent(ConsentScope.EXTERNAL_AI_PROVIDER)
        val lastCallFailed = isRealProviderFailure(lastExternalDiag, EXTERNAL_PROVIDER_ID)
        val lastCallSucceeded = lastExternalDiag != null &&
            !lastExternalDiag.fallbackTriggered &&
            lastExternalDiag.resolvedProviderId == EXTERNAL_PROVIDER_ID &&
            lastExternalDiag.reasonCode == "PROVIDER_SUCCESS"

        val (status, summary) = when {
            endpointInvalid -> {
                IntegrationDashboardStatus.ERROR to if (isId) {
                    "URL endpoint AI eksternal tidak valid atau memakai placeholder; wajib HTTPS publik."
                } else {
                    "External AI endpoint URL is malformed or placeholder; public HTTPS is required."
                }
            }
            lastCallFailed -> {
                IntegrationDashboardStatus.ERROR to if (isId) {
                    "Permintaan penyedia AI eksternal terakhir gagal (${lastExternalDiag?.reasonCode.orEmpty()}); fallback lokal aktif."
                } else {
                    "Last external AI call failed (${lastExternalDiag?.reasonCode.orEmpty()}); local fallback active."
                }
            }
            !preferences.aiCompanionEnabled && rawEndpoint.isEmpty() && !hasTokenInVault -> {
                IntegrationDashboardStatus.DISABLED to if (isId) {
                    "Pendamping AI eksternal dimatikan; aplikasi berjalan sepenuhnya dengan aturan lokal."
                } else {
                    "External AI companion is disabled; running purely on local deterministic rules."
                }
            }
            hasTokenInVault && rawEndpoint.isNotEmpty() && !hasConsent -> {
                IntegrationDashboardStatus.PERMISSION_REQUIRED to if (isId) {
                    "Endpoint & token tersimpan di Keystore Vault, tetapi izin EXTERNAL_AI_PROVIDER belum diaktifkan."
                } else {
                    "Endpoint & Keystore token stored, but EXTERNAL_AI_PROVIDER consent is still off."
                }
            }
            hasTokenInVault && rawEndpoint.isNotEmpty() && hasConsent && lastCallSucceeded -> {
                IntegrationDashboardStatus.CONNECTED to if (isId) {
                    "Penyedia AI kompatibel-OpenAI terverifikasi aktif untuk model ${preferences.externalAiModelId.ifBlank { "default" }}."
                } else {
                    "OpenAI-compatible AI provider verified for model ${preferences.externalAiModelId.ifBlank { "default" }}."
                }
            }
            rawEndpoint.isNotEmpty() && !hasConsent -> {
                IntegrationDashboardStatus.PERMISSION_REQUIRED to if (isId) {
                    "Endpoint HTTPS terisi, namun izin EXTERNAL_AI_PROVIDER diperlukan sebelum aktivasi."
                } else {
                    "HTTPS endpoint entered; EXTERNAL_AI_PROVIDER consent is required before activation."
                }
            }
            rawEndpoint.isNotEmpty() || hasTokenInVault -> {
                IntegrationDashboardStatus.READY_FOR_CONFIGURATION to if (isId) {
                    if (hasTokenInVault && rawEndpoint.isNotEmpty()) {
                        "Endpoint & token siap; jalankan uji di Studio #19 untuk memverifikasi respons JSON."
                    } else {
                        "Lengkapi URL endpoint HTTPS dan bearer token di Studio #19 untuk siap diuji."
                    }
                } else {
                    if (hasTokenInVault && rawEndpoint.isNotEmpty()) {
                        "Endpoint & token ready; run a test request in Studio #19 to verify live JSON output."
                    } else {
                        "Provide both a public HTTPS endpoint URL and Keystore bearer token in Studio #19."
                    }
                }
            }
            else -> {
                IntegrationDashboardStatus.NOT_CONFIGURED to if (isId) {
                    "Slot penyedia OpenAI-compatible kosong. Langganan chat konsumen tidak otomatis membuka API."
                } else {
                    "OpenAI-compatible provider slot unconfigured. Consumer chat subscriptions do not grant API access."
                }
            }
        }
        return IntegrationServiceStatusItem(
            id = IntegrationServiceId.OTHER_AI_PROVIDERS,
            title = if (isId) "Penyedia AI Lain (OpenAI-Compatible)" else "Other AI Providers (OpenAI-Compatible)",
            status = status,
            summary = summary,
            setupInstruction = if (isId) {
                "Atur endpoint HTTPS resmi (mis. OpenAI/proxy) + ID model + bearer token di Studio #19 -> Keystore Vault."
            } else {
                "Set an official public HTTPS completions endpoint + model ID + bearer token in Studio #19 -> Keystore Vault."
            },
        )
    }

    private fun evaluateCloudSync(
        isId: Boolean,
        consentLedger: ConsentLedger,
        accountSession: AccountSessionState,
        cloudSyncReport: CloudSyncOperationReport?,
        isCloudSyncBackendProvisioned: Boolean,
        nowEpochMs: Long,
    ): IntegrationServiceStatusItem {
        val hasSyncConsent = consentLedger.hasActiveConsent(ConsentScope.MULTI_DEVICE_SYNC)
        val signedIn = accountSession.isSessionActiveAt(nowEpochMs)
        val (status, summary) = when {
            cloudSyncReport?.status == CloudSyncStatus.ERROR -> {
                IntegrationDashboardStatus.ERROR to cloudSyncReport.message
            }
            cloudSyncReport?.status == CloudSyncStatus.SYNCED -> {
                IntegrationDashboardStatus.CONNECTED to cloudSyncReport.message
            }
            accountSession.mode == AccountIdentityMode.LOCAL_ONLY_NO_ACCOUNT &&
                !isCloudSyncBackendProvisioned &&
                !hasSyncConsent -> {
                IntegrationDashboardStatus.DISABLED to if (isId) {
                    "Mode Lokal-Saja aktif; sinkronisasi cloud dimatikan (cadangan SAF manual siap di Rp0)."
                } else {
                    "Local-Only mode active; cloud sync is disabled (manual SAF backup ready at Rp0)."
                }
            }
            !hasSyncConsent -> {
                IntegrationDashboardStatus.PERMISSION_REQUIRED to if (isId) {
                    "Aktifkan persetujuan MULTI_DEVICE_SYNC jika ingin menyinkronkan progres lintas perangkat."
                } else {
                    "Enable MULTI_DEVICE_SYNC consent before multi-device cloud synchronization."
                }
            }
            !isCloudSyncBackendProvisioned -> {
                IntegrationDashboardStatus.NOT_CONFIGURED to if (isId) {
                    "SyncEngineCoordinator memakai LocalSafNullSyncAdapter; adapter backend cloud pemilik belum diprovisikan."
                } else {
                    "SyncEngineCoordinator uses LocalSafNullSyncAdapter; owner cloud sync backend is not provisioned yet."
                }
            }
            !signedIn -> {
                IntegrationDashboardStatus.PERMISSION_REQUIRED to if (isId) {
                    "Masuk dengan Google Identity terlebih dahulu untuk mengisolasi snapshot akun."
                } else {
                    "Sign in with Google Identity first to establish an isolated account key."
                }
            }
            else -> {
                IntegrationDashboardStatus.READY_FOR_CONFIGURATION to if (isId) {
                    "Backend sync tersedia; ketuk Sinkronkan untuk memverifikasi putaran snapshot."
                } else {
                    "Sync backend provisioned; tap Sync Now to verify snapshot round-trip."
                }
            }
        }
        return IntegrationServiceStatusItem(
            id = IntegrationServiceId.CLOUD_SYNC,
            title = if (isId) "Sinkronisasi Cloud Lintas Perangkat" else "Multi-Device Cloud Sync",
            status = status,
            summary = summary,
            setupInstruction = if (isId) {
                "Butuh Google Identity aktif, izin MULTI_DEVICE_SYNC, dan adapter cloud aktif (Drive appDataFolder atau backend terisolasi)."
            } else {
                "Requires active Google Identity, MULTI_DEVICE_SYNC consent, and a provisioned cloud adapter (Drive appDataFolder or isolated backend)."
            },
        )
    }

    private fun evaluateDynamicContentCdn(
        isId: Boolean,
        buildAudit: OwnerBuildIntegrationAudit,
        preferences: UserPreferences,
        consentLedger: ConsentLedger,
        remoteUpdateReport: UpdateCycleReport?,
    ): IntegrationServiceStatusItem {
        val userUrl = preferences.updateEndpointUrl.trim()
        val hasUserUrl = userUrl.isNotEmpty()
        val userUrlInvalid = hasUserUrl &&
            (OwnerIntegrationConfig.isPlaceholderValue(userUrl) || !isValidSafeHttpsUrl(userUrl))
        val effectiveConfigured = when {
            userUrlInvalid -> false
            hasUserUrl -> true
            buildAudit.cdnManifestUrl.status == ConfigFieldStatus.VALID -> true
            else -> false
        }
        val buildInvalid = !hasUserUrl && buildAudit.cdnManifestUrl.status == ConfigFieldStatus.INVALID_OR_PLACEHOLDER
        val hasConsent = consentLedger.hasActiveConsent(ConsentScope.REMOTE_CONTENT_UPDATES)
        val verifiedLive = remoteUpdateReport?.status in setOf(
            AdaptiveUpdateStatus.UP_TO_DATE,
            AdaptiveUpdateStatus.APPLIED,
        )

        val (status, summary) = when {
            userUrlInvalid -> {
                IntegrationDashboardStatus.ERROR to if (isId) {
                    "URL manifest di pengaturan tidak valid atau placeholder; wajib HTTPS publik."
                } else {
                    "Custom manifest URL in preferences is invalid or placeholder; public HTTPS required."
                }
            }
            buildInvalid -> {
                IntegrationDashboardStatus.ERROR to buildAudit.cdnManifestUrl.reason
            }
            remoteUpdateReport?.status == AdaptiveUpdateStatus.ERROR -> {
                IntegrationDashboardStatus.ERROR to remoteUpdateReport.message
            }
            !effectiveConfigured -> {
                IntegrationDashboardStatus.NOT_CONFIGURED to if (isId) {
                    "CUYA_CDN_MANIFEST_URL belum diatur. Konten lokal tetap lengkap tanpa CDN."
                } else {
                    "CUYA_CDN_MANIFEST_URL is not configured yet. Offline catalog remains complete."
                }
            }
            !hasConsent -> {
                IntegrationDashboardStatus.PERMISSION_REQUIRED to if (isId) {
                    "URL CDN HTTPS siap, tetapi izin REMOTE_CONTENT_UPDATES masih nonaktif."
                } else {
                    "HTTPS CDN URL configured, but REMOTE_CONTENT_UPDATES consent is off."
                }
            }
            verifiedLive -> {
                IntegrationDashboardStatus.CONNECTED to if (isId) {
                    "Manifest CDN terverifikasi (${remoteUpdateReport?.status?.name ?: "OK"}, v${remoteUpdateReport?.manifestVersion ?: 1})."
                } else {
                    "CDN manifest verified (${remoteUpdateReport?.status?.name ?: "OK"}, v${remoteUpdateReport?.manifestVersion ?: 1})."
                }
            }
            else -> {
                IntegrationDashboardStatus.READY_FOR_CONFIGURATION to if (isId) {
                    "Endpoint manifest HTTPS & izin aktif; jalankan sinkronisasi di Studio #31 untuk memverifikasi koneksi CDN."
                } else {
                    "HTTPS manifest URL & consent ready; run a sync check in Studio #31 to verify live CDN fetch."
                }
            }
        }
        return IntegrationServiceStatusItem(
            id = IntegrationServiceId.DYNAMIC_CONTENT_CDN,
            title = if (isId) "CDN Konten Dinamis (Studio #31)" else "Dynamic Content CDN (Studio #31)",
            status = status,
            summary = summary,
            setupInstruction = if (isId) {
                "Host manifest.json bertanda tangan ECDSA di HTTPS statis Rp0 (GitHub Pages / Releases / Cloudflare Pages) lalu isi CUYA_CDN_MANIFEST_URL."
            } else {
                "Host ECDSA-signed manifest.json on Rp0 static HTTPS (GitHub Pages / Releases / Cloudflare Pages) and set CUYA_CDN_MANIFEST_URL."
            },
        )
    }

    private fun evaluateTrustedPublisherKey(
        isId: Boolean,
        buildAudit: OwnerBuildIntegrationAudit,
        remoteUpdateReport: UpdateCycleReport?,
    ): IntegrationServiceStatusItem {
        val verifiedSigKeyId = remoteUpdateReport?.verifiedSignatureKeyId
        val (status, summary) = when (buildAudit.trustedPublisherKey.status) {
            ConfigFieldStatus.INVALID_OR_PLACEHOLDER -> {
                IntegrationDashboardStatus.ERROR to buildAudit.trustedPublisherKey.reason
            }
            ConfigFieldStatus.UNCONFIGURED -> {
                IntegrationDashboardStatus.NOT_CONFIGURED to if (isId) {
                    "Kunci publik ECDSA P-256 penerbit belum diprovisikan di build; paket bertanda tangan ditolak fail-closed."
                } else {
                    "Publisher ECDSA P-256 public key is not provisioned in build; updates fail closed."
                }
            }
            ConfigFieldStatus.VALID -> {
                if (!verifiedSigKeyId.isNullOrBlank()) {
                    IntegrationDashboardStatus.CONNECTED to if (isId) {
                        "Tanda tangan manifest terverifikasi nyata dengan kunci publik `$verifiedSigKeyId`."
                    } else {
                        "Live manifest signature verified against trusted public key `$verifiedSigKeyId`."
                    }
                } else {
                    IntegrationDashboardStatus.READY_FOR_CONFIGURATION to if (isId) {
                        "Kunci publik X.509 ECDSA P-256 valid terpasang (`${buildAudit.trustedPublisherKey.sanitizedPreview}`); siap memverifikasi manifest CDN."
                    } else {
                        "Valid X.509 ECDSA P-256 public key embedded (`${buildAudit.trustedPublisherKey.sanitizedPreview}`); ready to verify CDN manifests."
                    }
                }
            }
        }
        return IntegrationServiceStatusItem(
            id = IntegrationServiceId.TRUSTED_PUBLISHER_KEY,
            title = if (isId) "Trusted Publisher Key (ECDSA P-256)" else "Trusted Publisher Key (ECDSA P-256)",
            status = status,
            summary = summary,
            setupInstruction = if (isId) {
                "Isi HANYA kunci publik (CUYA_TRUSTED_PUB_KEY_ID & CUYA_TRUSTED_PUB_KEY_B64 X.509 SPKI). Simpan private key terpisah di mesin penandatangan offline."
            } else {
                "Set ONLY the public key (CUYA_TRUSTED_PUB_KEY_ID & X.509 SPKI CUYA_TRUSTED_PUB_KEY_B64). Keep the private key offline."
            },
        )
    }

    private fun evaluateProductionSigning(
        isId: Boolean,
        buildAudit: OwnerBuildIntegrationAudit,
    ): IntegrationServiceStatusItem {
        val (status, summary) = if (buildAudit.hasProductionUploadSigning) {
            IntegrationDashboardStatus.READY_FOR_CONFIGURATION to if (isId) {
                "Keystore uploadRelease aktif saat build Gradle; selesaikan pendaftaran Play App Signing di Google Play Console."
            } else {
                "uploadRelease keystore configured for Gradle release builds; complete Play App Signing verification in Google Play Console."
            }
        } else {
            IntegrationDashboardStatus.NOT_CONFIGURED to if (isId) {
                "Build memakai fallback debugConfig untuk pengujian sandbox; keystore upload produksi belum diprovisikan."
            } else {
                "Build currently uses debugConfig fallback for sandbox testing; production upload keystore is not provisioned."
            }
        }
        return IntegrationServiceStatusItem(
            id = IntegrationServiceId.PRODUCTION_SIGNING,
            title = if (isId) "Penandatanganan Rilis Produksi (AAB)" else "Production Release Signing (AAB)",
            status = status,
            summary = summary,
            setupInstruction = if (isId) {
                "Buat upload-keystore.jks di luar repo, isi CUYA_UPLOAD_* di env/owner-integration.properties lokal, lalu bangun `./gradlew :app:bundleRelease`."
            } else {
                "Generate upload-keystore.jks outside the repo, supply CUYA_UPLOAD_* via local env/owner-integration.properties, then run `./gradlew :app:bundleRelease`."
            },
        )
    }

    private fun isRealProviderFailure(
        diag: AiRouterDiagnosticEntry?,
        expectedProviderId: String,
    ): Boolean {
        if (diag == null || !diag.fallbackTriggered || diag.requestedProviderId != expectedProviderId) {
            return false
        }
        val code = diag.reasonCode
        val benignSkip = code == "External AI consent not granted." ||
            code.startsWith("Provider not ready") ||
            code.contains("offline", ignoreCase = true)
        return !benignSkip
    }
}
