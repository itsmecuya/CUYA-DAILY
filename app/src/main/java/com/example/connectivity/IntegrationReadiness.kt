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
import com.example.sync.DriveBackupStatus
import com.example.sync.DriveBackupUiState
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
    CONNECTED("Connected & verified", "Terhubung & terverifikasi"),
    PERMISSION_REQUIRED("Authorization required", "Butuh otorisasi"),
    ERROR("Connection error", "Error koneksi"),
    DISABLED("Disabled by user", "Dinonaktifkan"),
    UNSUPPORTED("Unsupported", "Tidak didukung"),
    BLOCKED_BY_COST_OR_POLICY("Blocked by cost/policy", "Diblokir kebijakan/biaya"),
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
    val dataAccessed: String = "",
    val offlineBehavior: String = "",
    val costNote: String = "",
    val revokeMethod: String = "",
)

data class IntegrationReadinessSnapshot(
    val items: List<IntegrationServiceStatusItem>,
    val optionalNote: String,
) {
    fun itemFor(id: IntegrationServiceId): IntegrationServiceStatusItem? = items.find { it.id == id }
}

/**
 * Pure deterministic evaluator for all 8 external / owner integration points surfaced in
 * Settings -> Connected Services. Enforces strict status separation across all 8 dashboard states
 * and never marks any integration as [IntegrationDashboardStatus.CONNECTED] unless a verified
 * live session, inference response, manifest check, or synced report succeeded.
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
        deviceSupportsCredentialManager: Boolean = true,
        rp0StrictMode: Boolean = false,
        nowEpochMs: Long = System.currentTimeMillis(),
        driveBackupState: DriveBackupUiState? = null,
    ): IntegrationReadinessSnapshot {
        val isId = language == AppLanguage.ID
        val geminiDesc = providerDescriptors.find { it.providerId == GEMINI_PROVIDER_ID }
        val externalDesc = providerDescriptors.find { it.providerId == EXTERNAL_PROVIDER_ID }
        val lastGeminiDiag = aiRouterDiagnostics.lastOrNull { it.requestedProviderId == GEMINI_PROVIDER_ID }
        val lastExternalDiag = aiRouterDiagnostics.lastOrNull { it.requestedProviderId == EXTERNAL_PROVIDER_ID }

        val items = listOf(
            evaluateGoogleIdentity(isId, buildAudit, consentLedger, accountSession, deviceSupportsCredentialManager, nowEpochMs),
            evaluateGoogleDrive(isId, buildAudit, consentLedger, cloudSyncReport, driveBackupState, isDriveAppDataProvisionedInBuild, deviceSupportsCredentialManager),
            evaluateGemini(isId, preferences, consentLedger, geminiDesc, lastGeminiDiag, rp0StrictMode),
            evaluateOtherAiProviders(isId, preferences, consentLedger, externalDesc, lastExternalDiag, rp0StrictMode),
            evaluateCloudSync(isId, consentLedger, accountSession, cloudSyncReport, isCloudSyncBackendProvisioned, rp0StrictMode, nowEpochMs),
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
        deviceSupportsCredentialManager: Boolean,
        nowEpochMs: Long,
    ): IntegrationServiceStatusItem {
        val hasConsent = consentLedger.hasActiveConsent(ConsentScope.GOOGLE_IDENTITY_PROFILE)
        val (status, summary) = when {
            buildAudit.googleWebClientId.status == ConfigFieldStatus.INVALID_OR_PLACEHOLDER -> {
                IntegrationDashboardStatus.ERROR to buildAudit.googleWebClientId.reason
            }
            session.authStatus == ProviderAuthStatus.UNSUPPORTED_ON_DEVICE ||
                (!deviceSupportsCredentialManager && buildAudit.googleWebClientId.status == ConfigFieldStatus.VALID) -> {
                IntegrationDashboardStatus.UNSUPPORTED to if (isId) {
                    "Perangkat/Play Services ini tidak mendukung Credential Manager."
                } else {
                    "Credential Manager is unsupported on this device or Play Services build."
                }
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
                    "OAuth Web Client ID tersedia, tetapi otorisasi/izin GOOGLE_IDENTITY_PROFILE masih nonaktif."
                } else {
                    "OAuth Web Client ID is provisioned, but GOOGLE_IDENTITY_PROFILE authorization/consent is off."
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
            dataAccessed = if (isId) "Alias profil dasar, email tersamar, ID token OIDC (openid, profile, email)" else "Display alias, masked email, OIDC ID token (openid, profile, email)",
            offlineBehavior = if (isId) "Opsional; sesi lokal tetap penuh offline tanpa akun" else "Optional; full offline mode stays intact without an account",
            costNote = if (isId) "Rp0 — gratis tanpa billing" else "Rp0 — zero-cost free identity",
            revokeMethod = if (isId) "Ketuk Putuskan di Pengaturan atau Studio #19 (cabut Keystore & CredentialState)" else "Tap Disconnect in Settings or Studio #19 (revokes Keystore & CredentialState)",
        )
    }

    private fun evaluateGoogleDrive(
        isId: Boolean,
        buildAudit: OwnerBuildIntegrationAudit,
        consentLedger: ConsentLedger,
        cloudSyncReport: CloudSyncOperationReport?,
        driveBackupState: DriveBackupUiState?,
        isDriveAppDataProvisionedInBuild: Boolean,
        deviceSupportsCredentialManager: Boolean,
    ): IntegrationServiceStatusItem {
        val hasSyncConsent = consentLedger.hasActiveConsent(ConsentScope.MULTI_DEVICE_SYNC)
        val hasDriveConsent = consentLedger.hasActiveConsent(ConsentScope.GOOGLE_DRIVE_APPDATA)
        val hasIdentityConsent = consentLedger.hasActiveConsent(ConsentScope.GOOGLE_IDENTITY_PROFILE)
        val (status, summary) = when {
            buildAudit.googleWebClientId.status == ConfigFieldStatus.INVALID_OR_PLACEHOLDER -> {
                IntegrationDashboardStatus.ERROR to if (isId) {
                    "Konfigurasi OAuth Google tidak valid; perbaiki CUYA_GOOGLE_WEB_CLIENT_ID terlebih dahulu."
                } else {
                    "Invalid Google OAuth config; fix CUYA_GOOGLE_WEB_CLIENT_ID first."
                }
            }
            !deviceSupportsCredentialManager && isDriveAppDataProvisionedInBuild -> {
                IntegrationDashboardStatus.UNSUPPORTED to if (isId) {
                    "OAuth Play Services tidak tersedia di perangkat ini; gunakan cadangan SAF lokal."
                } else {
                    "Google Play Services OAuth unavailable on this device; use local SAF backup."
                }
            }
            driveBackupState != null -> when (driveBackupState.status) {
                DriveBackupStatus.NOT_CONFIGURED -> IntegrationDashboardStatus.NOT_CONFIGURED to if (isId) {
                    "OAuth Web Client ID belum terpasang di build. Cadangan SAF JSON via file picker tetap aktif di Rp0."
                } else {
                    "OAuth Web Client ID not configured in build. Manual SAF JSON backup remains active at Rp0."
                }
                DriveBackupStatus.CONFIGURATION_REQUIRED -> IntegrationDashboardStatus.ERROR to driveBackupState.statusMessage
                DriveBackupStatus.UNSUPPORTED -> IntegrationDashboardStatus.UNSUPPORTED to driveBackupState.statusMessage
                DriveBackupStatus.READY_FOR_AUTHORIZATION -> IntegrationDashboardStatus.READY_FOR_CONFIGURATION to if (isId) {
                    "Klien OAuth siap; otorisasi terpisah scope drive.appdata diperlukan sebelum cadangan cloud otomatis."
                } else {
                    "OAuth client ready; separate drive.appdata authorization required before automatic cloud backup."
                }
                DriveBackupStatus.AUTHORIZATION_REQUIRED -> IntegrationDashboardStatus.PERMISSION_REQUIRED to driveBackupState.statusMessage
                DriveBackupStatus.CONSENT_REVOKED -> IntegrationDashboardStatus.PERMISSION_REQUIRED to driveBackupState.statusMessage
                DriveBackupStatus.OFFLINE -> IntegrationDashboardStatus.DISABLED to driveBackupState.statusMessage
                DriveBackupStatus.CONNECTED,
                DriveBackupStatus.BACKUP_AVAILABLE,
                DriveBackupStatus.BACKUP_IN_PROGRESS,
                -> IntegrationDashboardStatus.CONNECTED to driveBackupState.statusMessage
                DriveBackupStatus.RESTORE_REQUIRES_CONFIRMATION -> IntegrationDashboardStatus.PERMISSION_REQUIRED to driveBackupState.statusMessage
                DriveBackupStatus.ERROR -> IntegrationDashboardStatus.ERROR to driveBackupState.statusMessage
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
                    "API Drive appDataFolder otomatis belum diaktifkan/diuji live. Cadangan JSON via pemilih file Drive/SAF aktif sekarang di Rp0."
                } else {
                    "Automatic Drive appDataFolder API is not enabled or live-tested yet. SAF JSON Backup via Drive file picker works today at Rp0."
                }
            }
            !hasIdentityConsent || (!hasSyncConsent && !hasDriveConsent) -> {
                IntegrationDashboardStatus.PERMISSION_REQUIRED to if (isId) {
                    "Otorisasi GOOGLE_IDENTITY_PROFILE, GOOGLE_DRIVE_APPDATA / MULTI_DEVICE_SYNC, dan scope drive.appdata diperlukan sebelum sinkronisasi."
                } else {
                    "GOOGLE_IDENTITY_PROFILE, GOOGLE_DRIVE_APPDATA / MULTI_DEVICE_SYNC consent, and drive.appdata scope required before sync."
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
                "Memerlukan Google Cloud Drive API aktif, OAuth scope drive.appdata via AuthorizationClient, dan verifikasi OAuth Google. Cadangan manual SAF tidak butuh setup ini."
            } else {
                "Requires enabled Drive API in GCP, OAuth drive.appdata access token flow, and Google OAuth verification. Manual SAF Backup works today without this."
            },
            dataAccessed = if (isId) "Snapshot belajar JSON privat terisolasi di folder appDataFolder pengguna (tanpa membaca file Drive lain)" else "Private learning JSON snapshot in user appDataFolder only (zero access to other Drive files)",
            offlineBehavior = if (isId) "Permintaan sync diantrekan offline; ekspor SAF bekerja offline" else "Offline sync requests queue safely; manual SAF export works offline",
            costNote = if (isId) "Kuota Drive API gratis GCP (Rp0 dengan batas RPM); SAF 100% Rp0" else "GCP Drive API courtesy free tier (Rp0 within quota); SAF is 100% Rp0",
            revokeMethod = if (isId) "Putuskan akun di Pengaturan + hapus izin aplikasi di Kelola Aplikasi Google Drive" else "Disconnect account in Settings + revoke app access in Google Drive Manage Apps",
        )
    }

    private fun evaluateGemini(
        isId: Boolean,
        preferences: UserPreferences,
        consentLedger: ConsentLedger,
        geminiDesc: AiProviderDescriptor?,
        lastGeminiDiag: AiRouterDiagnosticEntry?,
        rp0StrictMode: Boolean,
    ): IntegrationServiceStatusItem {
        val hasVaultCredential = geminiDesc?.availabilityState == ProviderAvailabilityState.READY
        val hasConsent = consentLedger.hasActiveConsent(ConsentScope.EXTERNAL_AI_PROVIDER)
        val lastCallFailed = isRealProviderFailure(lastGeminiDiag, GEMINI_PROVIDER_ID)
        val costOrBillingFailure = isCostOrBillingBlock(lastGeminiDiag)
        val lastCallSucceeded = lastGeminiDiag != null &&
            !lastGeminiDiag.fallbackTriggered &&
            lastGeminiDiag.resolvedProviderId == GEMINI_PROVIDER_ID &&
            lastGeminiDiag.reasonCode == "PROVIDER_SUCCESS"

        val (status, summary) = when {
            rp0StrictMode -> {
                IntegrationDashboardStatus.BLOCKED_BY_COST_OR_POLICY to if (isId) {
                    "Kebijakan ketat Rp0 aktif; permintaan Gemini eksternal diblokir dan dialihkan ke mesin lokal."
                } else {
                    "Strict Rp0 policy active; external Gemini requests are blocked and routed to local rules."
                }
            }
            costOrBillingFailure -> {
                IntegrationDashboardStatus.BLOCKED_BY_COST_OR_POLICY to if (isId) {
                    "Diblokir oleh batas kuota/billing API (${lastGeminiDiag?.reasonCode.orEmpty()}); fallback lokal Rp0 aktif."
                } else {
                    "Blocked by API quota/billing policy (${lastGeminiDiag?.reasonCode.orEmpty()}); Rp0 local fallback active."
                }
            }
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
                    "Kunci Gemini tersimpan & izin aktif; ketuk Uji Koneksi di Studio #19 untuk memverifikasi endpoint live."
                } else {
                    "Gemini key stored & consented; tap Test Live Connection in Studio #19 to verify endpoint."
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
                "Masukkan kunci resmi Google AI Studio di Studio #19 -> Keystore Vault, aktifkan izin AI Eksternal, lalu ketuk Uji Koneksi."
            } else {
                "Enter an official Google AI Studio key in Studio #19 -> Keystore Vault, grant External AI consent, and tap Test Connection."
            },
            dataAccessed = if (isId) "Hanya pertanyaan topik, fokus domain & referensi tervalidasi (catatan Vault diredaksi kecuali izin ganda aktif)" else "Topic query, focus domains & verified references only (Vault notes redacted unless dual-consented)",
            offlineBehavior = if (isId) "Otomatis fallback ke mesin deterministik lokal cuya_local_rules (Rp0)" else "Automatically falls back to offline deterministic cuya_local_rules (Rp0)",
            costNote = if (isId) "Free tier terbatas untuk BYO Key pribadi; biaya token berlaku bila kunci melebihi free tier / proxy berbayar" else "Free tier limits apply to user BYO Key; metered charges apply if billing enabled / owner proxy used",
            revokeMethod = if (isId) "Ketuk Cabut Token di Studio #19 atau matikan izin EXTERNAL_AI_PROVIDER" else "Tap Revoke Token in Studio #19 or turn off EXTERNAL_AI_PROVIDER consent",
        )
    }

    private fun evaluateOtherAiProviders(
        isId: Boolean,
        preferences: UserPreferences,
        consentLedger: ConsentLedger,
        externalDesc: AiProviderDescriptor?,
        lastExternalDiag: AiRouterDiagnosticEntry?,
        rp0StrictMode: Boolean,
    ): IntegrationServiceStatusItem {
        val rawEndpoint = preferences.externalAiEndpointUrl.trim()
        val endpointInvalid = rawEndpoint.isNotEmpty() &&
            (OwnerIntegrationConfig.isPlaceholderValue(rawEndpoint) || !isValidSafeHttpsUrl(rawEndpoint))
        val hasTokenInVault = externalDesc?.availabilityState == ProviderAvailabilityState.READY
        val hasConsent = consentLedger.hasActiveConsent(ConsentScope.EXTERNAL_AI_PROVIDER)
        val lastCallFailed = isRealProviderFailure(lastExternalDiag, EXTERNAL_PROVIDER_ID)
        val costOrBillingFailure = isCostOrBillingBlock(lastExternalDiag)
        val lastCallSucceeded = lastExternalDiag != null &&
            !lastExternalDiag.fallbackTriggered &&
            lastExternalDiag.resolvedProviderId == EXTERNAL_PROVIDER_ID &&
            lastExternalDiag.reasonCode == "PROVIDER_SUCCESS"

        val (status, summary) = when {
            rp0StrictMode -> {
                IntegrationDashboardStatus.BLOCKED_BY_COST_OR_POLICY to if (isId) {
                    "Diblokir kebijakan Rp0: penyedia eksternal berbayar dinonaktifkan; fallback lokal aktif."
                } else {
                    "Blocked by Rp0 policy: paid/external AI providers restricted; local fallback active."
                }
            }
            costOrBillingFailure -> {
                IntegrationDashboardStatus.BLOCKED_BY_COST_OR_POLICY to if (isId) {
                    "Diblokir kebijakan/kuota penyedia eksternal (${lastExternalDiag?.reasonCode.orEmpty()})."
                } else {
                    "Blocked by external provider quota/billing policy (${lastExternalDiag?.reasonCode.orEmpty()})."
                }
            }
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
                        "Endpoint & token siap; jalankan Uji Koneksi di Studio #19 untuk memverifikasi respons JSON."
                    } else {
                        "Lengkapi URL endpoint HTTPS dan bearer token di Studio #19 untuk siap diuji."
                    }
                } else {
                    if (hasTokenInVault && rawEndpoint.isNotEmpty()) {
                        "Endpoint & token ready; run Test Live Connection in Studio #19 to verify live JSON output."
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
            dataAccessed = if (isId) "Prompt ringkas non-PII sesuai ContextMinimizationReport (token Keystore tidak dikirim ke luar)" else "Minimized non-PII prompt per ContextMinimizationReport (local secrets never exported)",
            offlineBehavior = if (isId) "Fallback deterministik offline cuya_local_rules (Rp0)" else "Deterministic offline fallback to cuya_local_rules (Rp0)",
            costNote = if (isId) "Berbayar sesuai pemakaian pada akun API penyedia eksternal Anda (bukan Rp0)" else "Pay-as-you-go metered billing on your external API provider account (not Rp0)",
            revokeMethod = if (isId) "Ketuk Cabut Token + kosongkan endpoint di Studio #19" else "Tap Revoke Token + clear endpoint URL in Studio #19",
        )
    }

    private fun evaluateCloudSync(
        isId: Boolean,
        consentLedger: ConsentLedger,
        accountSession: AccountSessionState,
        cloudSyncReport: CloudSyncOperationReport?,
        isCloudSyncBackendProvisioned: Boolean,
        rp0StrictMode: Boolean,
        nowEpochMs: Long,
    ): IntegrationServiceStatusItem {
        val hasSyncConsent = consentLedger.hasActiveConsent(ConsentScope.MULTI_DEVICE_SYNC)
        val signedIn = accountSession.isSessionActiveAt(nowEpochMs)
        val (status, summary) = when {
            rp0StrictMode && !isCloudSyncBackendProvisioned -> {
                IntegrationDashboardStatus.BLOCKED_BY_COST_OR_POLICY to if (isId) {
                    "Mode ketat Rp0 menahan backend cloud berbayar; sinkronisasi memakai SAF lokal gratis."
                } else {
                    "Strict Rp0 policy withholds paid cloud backends; using free SAF backups."
                }
            }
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
            dataAccessed = if (isId) "Preferensi non-rahasia, progres pelajaran, skor, & refleksi (token vault selalu dikecualikan)" else "Non-secret preferences, lesson progress, scores & reflections (vault tokens excluded)",
            offlineBehavior = if (isId) "Antrean lokal aman (maks. 20 mutasi) sampai online & terverifikasi" else "Safe offline queue (max 20 mutations) until online & authorized",
            costNote = if (isId) "Rp0 untuk SAF / Drive appDataFolder; tergantung kuota jika memakai backend kustom" else "Rp0 for SAF / Drive appDataFolder; quota-dependent if using custom backend",
            revokeMethod = if (isId) "Matikan MULTI_DEVICE_SYNC atau Putuskan akun Google" else "Revoke MULTI_DEVICE_SYNC consent or Disconnect Google account",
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
                    "Endpoint manifest HTTPS & izin aktif; jalankan pratinjau di Studio #31 untuk memverifikasi koneksi CDN."
                } else {
                    "HTTPS manifest URL & consent ready; run a preview check in Studio #31 to verify live CDN fetch."
                }
            }
        }
        return IntegrationServiceStatusItem(
            id = IntegrationServiceId.DYNAMIC_CONTENT_CDN,
            title = if (isId) "CDN Konten Dinamis (Studio #31)" else "Dynamic Content CDN (Studio #31)",
            status = status,
            summary = summary,
            setupInstruction = if (isId) {
                "Host manifest.json bertanda tangan ECDSA di HTTPS statis Rp0 (GitHub Pages / Cloudflare Pages) lalu isi CUYA_CDN_MANIFEST_URL."
            } else {
                "Host ECDSA-signed manifest.json on Rp0 static HTTPS (GitHub Pages / Cloudflare Pages) and set CUYA_CDN_MANIFEST_URL."
            },
            dataAccessed = if (isId) "Hanya mengunduh JSON statis publik bertanda tangan ECDSA (zero telemetry/PII)" else "Fetches signed public JSON manifests & content packs only (zero telemetry/PII)",
            offlineBehavior = if (isId) "21 topik, 64 kuis, & paket JSON terpasang tetap 100% tersedia offline" else "All 21 lessons, 64 quizzes & installed JSON packs stay 100% available offline",
            costNote = if (isId) "Rp0 via GitHub Pages / Cloudflare Pages (perhatikan batas kuota bulanan)" else "Rp0 on GitHub Pages / Cloudflare Pages static free tier (within bandwidth caps)",
            revokeMethod = if (isId) "Matikan REMOTE_CONTENT_UPDATES atau hapus paket di Studio #31" else "Turn off REMOTE_CONTENT_UPDATES or clear/remove packs in Studio #31",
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
            dataAccessed = if (isId) "Verifikasi kriptografis lokal SHA256withECDSA pada manifes paket (tanpa data pengguna)" else "Local cryptographic SHA256withECDSA verification of manifest JSON (zero user data)",
            offlineBehavior = if (isId) "Penegakan fail-closed penuh secara lokal pada build" else "Local fail-closed cryptographic verification on device",
            costNote = if (isId) "Rp0 — kriptografi JCA bawaan Android" else "Rp0 — built-in Android JCA cryptography",
            revokeMethod = if (isId) "Rotasi keyId lewat `rotatedKeyIds` manifes atau perbarui kunci publik pada rilis APK" else "Retire via `rotatedKeyIds` in manifest or update public keyring in APK release",
        )
    }

    private fun evaluateProductionSigning(
        isId: Boolean,
        buildAudit: OwnerBuildIntegrationAudit,
    ): IntegrationServiceStatusItem {
        val (status, summary) = if (buildAudit.hasProductionUploadSigning) {
            IntegrationDashboardStatus.READY_FOR_CONFIGURATION to if (isId) {
                "Keystore rilis independen (uploadRelease) aktif saat build Gradle; siap merakit APK bertanda tangan untuk GitHub Releases & situs resmi CUYA."
            } else {
                "Independent release keystore (uploadRelease) active for Gradle release builds; ready to package signed APKs for GitHub Releases & the official CUYA website."
            }
        } else {
            IntegrationDashboardStatus.NOT_CONFIGURED to if (isId) {
                "Build memakai fallback debugConfig untuk pengujian sandbox; keystore rilis independen pemilik belum diprovisikan."
            } else {
                "Build currently uses debugConfig fallback for sandbox testing; owner independent release keystore is not provisioned."
            }
        }
        return IntegrationServiceStatusItem(
            id = IntegrationServiceId.PRODUCTION_SIGNING,
            title = if (isId) "Penandatanganan APK Rilis Independen" else "Independent APK Release Signing",
            status = status,
            summary = summary,
            setupInstruction = if (isId) {
                "Buat keystore rilis di luar repo Git, isi CUYA_UPLOAD_* di env/owner-integration.properties lokal, bangun `./gradlew :app:assembleRelease -PCUYA_REQUIRE_RELEASE_SIGNING=true`, lalu verifikasi dengan `apksigner verify` & `sha256sum`."
            } else {
                "Generate a release keystore outside the Git repo, supply CUYA_UPLOAD_* via local env/owner-integration.properties, run `./gradlew :app:assembleRelease -PCUYA_REQUIRE_RELEASE_SIGNING=true`, and verify with `apksigner verify` & `sha256sum`."
            },
            dataAccessed = if (isId) "Hanya memeriksa flag BuildConfig kompilasi (kunci keystore privat tidak pernah masuk APK)" else "Reads compile-time BuildConfig flag only (private keystore stays off-APK)",
            offlineBehavior = if (isId) "Verifikasi status kompilasi 100% offline" else "Build signature verification works 100% offline",
            costNote = if (isId) "Rp0 — distribusi independen melalui GitHub Releases & situs resmi (tanpa biaya Play Store)" else "Rp0 — independent distribution via GitHub Releases & official website (no Play Store fee)",
            revokeMethod = if (isId) "Pertahankan kunci yang sama untuk upgrade APK; bila terkompromi, umumkan rotasi/pencabutan resmi di GitHub Security & Releases" else "Keep the same key for APK upgrades; if compromised, publish an official notice via GitHub Security & Releases",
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

    private fun isCostOrBillingBlock(diag: AiRouterDiagnosticEntry?): Boolean {
        if (diag == null || !diag.fallbackTriggered) return false
        val code = diag.reasonCode
        return code.contains("HTTP 402", ignoreCase = true) ||
            code.contains("billing", ignoreCase = true)
    }
}
