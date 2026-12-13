package com.example.connectivity

import com.example.identity.AccountIdentityMode
import com.example.identity.AccountSessionState
import com.example.identity.ConsentLedger
import com.example.identity.ConsentScope
import com.example.identity.ProviderAuthStatus
import com.example.integrations.OwnerIntegrationConfig
import com.example.intelligence.AiProviderDescriptor
import com.example.intelligence.AiRouterDiagnosticEntry
import com.example.intelligence.EXTERNAL_PROVIDER_ID
import com.example.intelligence.GEMINI_PROVIDER_ID
import com.example.intelligence.IntelligenceProviderCatalog
import com.example.intelligence.ProviderAvailabilityState
import com.example.model.AppLanguage
import com.example.model.UserPreferences
import com.example.sync.CloudSyncOperationReport
import com.example.sync.CloudSyncStatus
import com.example.updates.AdaptiveUpdateStatus
import com.example.updates.PublisherSigningHelper
import com.example.updates.UpdateCycleReport
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IntegrationReadinessTest {

    private val unprovisionedAudit = OwnerIntegrationConfig.audit(
        googleWebClientId = "",
        cdnManifestUrl = "",
        trustedPubKeyId = "",
        trustedPubKeyB64 = "",
        hasProductionUploadSigning = false,
    )

    @Test
    fun defaultUnprovisionedState_neverClaimsConnectedAndCoversAll8Services() {
        val snapshot = IntegrationReadinessEvaluator.evaluate(
            language = AppLanguage.EN,
            buildAudit = unprovisionedAudit,
            preferences = UserPreferences(),
            consentLedger = ConsentLedger(),
            accountSession = AccountSessionState(),
            providerDescriptors = IntelligenceProviderCatalog.defaults(),
            aiRouterDiagnostics = emptyList(),
            cloudSyncReport = null,
            remoteUpdateReport = null,
        )

        assertEquals(8, snapshot.items.size)
        assertTrue(snapshot.items.none { it.status == IntegrationDashboardStatus.CONNECTED })
        assertEquals(IntegrationDashboardStatus.NOT_CONFIGURED, snapshot.itemFor(IntegrationServiceId.GOOGLE_IDENTITY)?.status)
        assertEquals(IntegrationDashboardStatus.NOT_CONFIGURED, snapshot.itemFor(IntegrationServiceId.GOOGLE_DRIVE)?.status)
        assertEquals(IntegrationDashboardStatus.DISABLED, snapshot.itemFor(IntegrationServiceId.GEMINI_AI)?.status)
        assertEquals(IntegrationDashboardStatus.DISABLED, snapshot.itemFor(IntegrationServiceId.OTHER_AI_PROVIDERS)?.status)
        assertEquals(IntegrationDashboardStatus.DISABLED, snapshot.itemFor(IntegrationServiceId.CLOUD_SYNC)?.status)
        assertEquals(IntegrationDashboardStatus.NOT_CONFIGURED, snapshot.itemFor(IntegrationServiceId.DYNAMIC_CONTENT_CDN)?.status)
        assertEquals(IntegrationDashboardStatus.NOT_CONFIGURED, snapshot.itemFor(IntegrationServiceId.TRUSTED_PUBLISHER_KEY)?.status)
        assertEquals(IntegrationDashboardStatus.NOT_CONFIGURED, snapshot.itemFor(IntegrationServiceId.PRODUCTION_SIGNING)?.status)
    }

    @Test
    fun configuredButUnverifiedOrUnconsentedServices_surfacePermissionRequiredOrReadyNotConnected() {
        val pubB64 = PublisherSigningHelper.exportPublicKeyBase64(PublisherSigningHelper.generateEcdsaP256KeyPair())
        val configuredAudit = OwnerIntegrationConfig.audit(
            googleWebClientId = "9876543210-ownerapp.apps.googleusercontent.com",
            cdnManifestUrl = "https://updates.cuyadaily.id/manifest.json",
            trustedPubKeyId = "cuya_pub_2026_01",
            trustedPubKeyB64 = pubB64,
            hasProductionUploadSigning = true,
        )
        val descriptors = listOf(
            IntelligenceProviderCatalog.LOCAL_RULE_BASED,
            IntelligenceProviderCatalog.GEMINI_OFFICIAL_SLOT.copy(availabilityState = ProviderAvailabilityState.READY),
            IntelligenceProviderCatalog.EXTERNAL_PROVIDER_SLOT.copy(availabilityState = ProviderAvailabilityState.READY),
        )
        val snapshot = IntegrationReadinessEvaluator.evaluate(
            language = AppLanguage.ID,
            buildAudit = configuredAudit,
            preferences = UserPreferences(
                aiCompanionEnabled = true,
                externalAiEndpointUrl = "https://api.cuyadaily.id/v1/chat/completions",
            ),
            consentLedger = ConsentLedger(), // All opt-in consents OFF
            accountSession = AccountSessionState(),
            providerDescriptors = descriptors,
            aiRouterDiagnostics = emptyList(),
            cloudSyncReport = null,
            remoteUpdateReport = null,
        )

        assertEquals(IntegrationDashboardStatus.PERMISSION_REQUIRED, snapshot.itemFor(IntegrationServiceId.GOOGLE_IDENTITY)?.status)
        assertEquals(IntegrationDashboardStatus.PERMISSION_REQUIRED, snapshot.itemFor(IntegrationServiceId.GEMINI_AI)?.status)
        assertEquals(IntegrationDashboardStatus.PERMISSION_REQUIRED, snapshot.itemFor(IntegrationServiceId.OTHER_AI_PROVIDERS)?.status)
        assertEquals(IntegrationDashboardStatus.PERMISSION_REQUIRED, snapshot.itemFor(IntegrationServiceId.DYNAMIC_CONTENT_CDN)?.status)
        assertEquals(IntegrationDashboardStatus.READY_FOR_CONFIGURATION, snapshot.itemFor(IntegrationServiceId.TRUSTED_PUBLISHER_KEY)?.status)
        assertEquals(IntegrationDashboardStatus.READY_FOR_CONFIGURATION, snapshot.itemFor(IntegrationServiceId.PRODUCTION_SIGNING)?.status)
        assertTrue(snapshot.items.none { it.status == IntegrationDashboardStatus.CONNECTED })
    }

    @Test
    fun verifiedCallsAndSessions_transitionHonestlyToConnectedWhileErrorsSurfaceCleanly() {
        val now = 1_760_000_000_000L
        val pubB64 = PublisherSigningHelper.exportPublicKeyBase64(PublisherSigningHelper.generateEcdsaP256KeyPair())
        val auditOk = OwnerIntegrationConfig.audit(
            googleWebClientId = "9876543210-ownerapp.apps.googleusercontent.com",
            cdnManifestUrl = "https://updates.cuyadaily.id/manifest.json",
            trustedPubKeyId = "cuya_pub_2026_01",
            trustedPubKeyB64 = pubB64,
            hasProductionUploadSigning = true,
        )
        val ledger = ConsentLedger()
            .grant(ConsentScope.GOOGLE_IDENTITY_PROFILE, "Identity", now)
            .grant(ConsentScope.EXTERNAL_AI_PROVIDER, "AI", now)
            .grant(ConsentScope.MULTI_DEVICE_SYNC, "Sync", now)
            .grant(ConsentScope.REMOTE_CONTENT_UPDATES, "CDN", now)

        val descriptors = listOf(
            IntelligenceProviderCatalog.LOCAL_RULE_BASED,
            IntelligenceProviderCatalog.GEMINI_OFFICIAL_SLOT.copy(availabilityState = ProviderAvailabilityState.READY),
            IntelligenceProviderCatalog.EXTERNAL_PROVIDER_SLOT.copy(availabilityState = ProviderAvailabilityState.READY),
        )

        val connectedSnapshot = IntegrationReadinessEvaluator.evaluate(
            language = AppLanguage.EN,
            buildAudit = auditOk,
            preferences = UserPreferences(
                aiCompanionEnabled = true,
                externalAiEndpointUrl = "https://api.cuyadaily.id/v1/chat/completions",
                externalAiModelId = "gpt-4o-mini",
            ),
            consentLedger = ledger,
            accountSession = AccountSessionState(
                mode = AccountIdentityMode.GOOGLE_OAUTH_USER_CONTROLLED,
                authStatus = ProviderAuthStatus.CONNECTED_USER_AUTHORIZED,
                subjectIdHash = "abc12345",
                displayAlias = "Cuya Owner",
                expiresAtEpochMs = now + 60_000L,
            ),
            providerDescriptors = descriptors,
            aiRouterDiagnostics = listOf(
                AiRouterDiagnosticEntry(
                    timestampEpochMs = now,
                    requestId = "r1",
                    requestedProviderId = GEMINI_PROVIDER_ID,
                    resolvedProviderId = GEMINI_PROVIDER_ID,
                    fallbackTriggered = false,
                    reasonCode = "PROVIDER_SUCCESS",
                    latencyMs = 120L,
                    estimatedPromptTokens = 50,
                ),
                AiRouterDiagnosticEntry(
                    timestampEpochMs = now,
                    requestId = "r2",
                    requestedProviderId = EXTERNAL_PROVIDER_ID,
                    resolvedProviderId = "cuya_local_rules",
                    fallbackTriggered = true,
                    reasonCode = "External provider returned HTTP 401.",
                    latencyMs = 80L,
                    estimatedPromptTokens = 40,
                ),
            ),
            cloudSyncReport = CloudSyncOperationReport(
                status = CloudSyncStatus.SYNCED,
                message = "Synced cleanly",
            ),
            remoteUpdateReport = UpdateCycleReport(
                status = AdaptiveUpdateStatus.UP_TO_DATE,
                message = "Manifest verified",
                verifiedSignatureKeyId = "cuya_pub_2026_01",
                manifestVersion = 2,
            ),
            isDriveAppDataProvisionedInBuild = true,
            isCloudSyncBackendProvisioned = true,
            nowEpochMs = now,
        )

        assertEquals(IntegrationDashboardStatus.CONNECTED, connectedSnapshot.itemFor(IntegrationServiceId.GOOGLE_IDENTITY)?.status)
        assertEquals(IntegrationDashboardStatus.CONNECTED, connectedSnapshot.itemFor(IntegrationServiceId.GOOGLE_DRIVE)?.status)
        assertEquals(IntegrationDashboardStatus.CONNECTED, connectedSnapshot.itemFor(IntegrationServiceId.GEMINI_AI)?.status)
        assertEquals(IntegrationDashboardStatus.ERROR, connectedSnapshot.itemFor(IntegrationServiceId.OTHER_AI_PROVIDERS)?.status)
        assertEquals(IntegrationDashboardStatus.CONNECTED, connectedSnapshot.itemFor(IntegrationServiceId.CLOUD_SYNC)?.status)
        assertEquals(IntegrationDashboardStatus.CONNECTED, connectedSnapshot.itemFor(IntegrationServiceId.DYNAMIC_CONTENT_CDN)?.status)
        assertEquals(IntegrationDashboardStatus.CONNECTED, connectedSnapshot.itemFor(IntegrationServiceId.TRUSTED_PUBLISHER_KEY)?.status)
        assertEquals(IntegrationDashboardStatus.READY_FOR_CONFIGURATION, connectedSnapshot.itemFor(IntegrationServiceId.PRODUCTION_SIGNING)?.status)
    }

    @Test
    fun placeholderBuildConfig_surfacesErrorStatusHonestly() {
        val placeholderAudit = OwnerIntegrationConfig.audit(
            googleWebClientId = "YOUR_CLIENT_ID.apps.googleusercontent.com",
            cdnManifestUrl = "https://your-cdn.cuya.id/manifest.json",
            trustedPubKeyId = "placeholder_key",
            trustedPubKeyB64 = "AAAA",
            hasProductionUploadSigning = false,
        )
        val snapshot = IntegrationReadinessEvaluator.evaluate(
            language = AppLanguage.EN,
            buildAudit = placeholderAudit,
            preferences = UserPreferences(),
            consentLedger = ConsentLedger(),
            accountSession = AccountSessionState(),
            providerDescriptors = IntelligenceProviderCatalog.defaults(),
            aiRouterDiagnostics = emptyList(),
            cloudSyncReport = null,
            remoteUpdateReport = null,
        )

        assertEquals(IntegrationDashboardStatus.ERROR, snapshot.itemFor(IntegrationServiceId.GOOGLE_IDENTITY)?.status)
        assertEquals(IntegrationDashboardStatus.ERROR, snapshot.itemFor(IntegrationServiceId.DYNAMIC_CONTENT_CDN)?.status)
        assertEquals(IntegrationDashboardStatus.ERROR, snapshot.itemFor(IntegrationServiceId.TRUSTED_PUBLISHER_KEY)?.status)
    }

    @Test
    fun unsupportedDeviceAndRp0StrictPolicy_surfaceDedicatedHonestStatusesAndFullDisclosures() {
        val now = 1_760_000_000_000L
        val pubB64 = PublisherSigningHelper.exportPublicKeyBase64(PublisherSigningHelper.generateEcdsaP256KeyPair())
        val auditOk = OwnerIntegrationConfig.audit(
            googleWebClientId = "9876543210-ownerapp.apps.googleusercontent.com",
            cdnManifestUrl = "https://updates.cuyadaily.id/manifest.json",
            trustedPubKeyId = "cuya_pub_2026_01",
            trustedPubKeyB64 = pubB64,
            hasProductionUploadSigning = true,
        )
        val ledger = ConsentLedger()
            .grant(ConsentScope.GOOGLE_IDENTITY_PROFILE, "Identity", now)
            .grant(ConsentScope.EXTERNAL_AI_PROVIDER, "AI", now)
            .grant(ConsentScope.MULTI_DEVICE_SYNC, "Sync", now)
            .grant(ConsentScope.REMOTE_CONTENT_UPDATES, "CDN", now)

        val descriptors = listOf(
            IntelligenceProviderCatalog.LOCAL_RULE_BASED,
            IntelligenceProviderCatalog.GEMINI_OFFICIAL_SLOT.copy(availabilityState = ProviderAvailabilityState.READY),
            IntelligenceProviderCatalog.EXTERNAL_PROVIDER_SLOT.copy(availabilityState = ProviderAvailabilityState.READY),
        )

        val snapshot = IntegrationReadinessEvaluator.evaluate(
            language = AppLanguage.ID,
            buildAudit = auditOk,
            preferences = UserPreferences(
                aiCompanionEnabled = true,
                externalAiEndpointUrl = "https://api.cuyadaily.id/v1/chat/completions",
            ),
            consentLedger = ledger,
            accountSession = AccountSessionState(
                mode = AccountIdentityMode.GOOGLE_OAUTH_USER_CONTROLLED,
                authStatus = ProviderAuthStatus.CONNECTED_USER_AUTHORIZED,
                subjectIdHash = "abc12345",
                displayAlias = "Cuya Owner",
                expiresAtEpochMs = now + 60_000L,
            ),
            providerDescriptors = descriptors,
            aiRouterDiagnostics = listOf(
                AiRouterDiagnosticEntry(
                    timestampEpochMs = now,
                    requestId = "r_402",
                    requestedProviderId = EXTERNAL_PROVIDER_ID,
                    resolvedProviderId = "cuya_local_rules",
                    fallbackTriggered = true,
                    reasonCode = "HTTP 402 billing required",
                    latencyMs = 45L,
                    estimatedPromptTokens = 30,
                ),
            ),
            cloudSyncReport = null,
            remoteUpdateReport = null,
            isDriveAppDataProvisionedInBuild = true,
            isCloudSyncBackendProvisioned = false,
            deviceSupportsCredentialManager = false,
            rp0StrictMode = true,
            nowEpochMs = now,
        )

        assertEquals(IntegrationDashboardStatus.UNSUPPORTED, snapshot.itemFor(IntegrationServiceId.GOOGLE_IDENTITY)?.status)
        assertEquals(IntegrationDashboardStatus.BLOCKED_BY_COST_OR_POLICY, snapshot.itemFor(IntegrationServiceId.GEMINI_AI)?.status)
        assertEquals(IntegrationDashboardStatus.BLOCKED_BY_COST_OR_POLICY, snapshot.itemFor(IntegrationServiceId.OTHER_AI_PROVIDERS)?.status)
        assertEquals(IntegrationDashboardStatus.BLOCKED_BY_COST_OR_POLICY, snapshot.itemFor(IntegrationServiceId.CLOUD_SYNC)?.status)

        snapshot.items.forEach { item ->
            assertTrue("${item.id} missing dataAccessed", item.dataAccessed.isNotBlank())
            assertTrue("${item.id} missing offlineBehavior", item.offlineBehavior.isNotBlank())
            assertTrue("${item.id} missing costNote", item.costNote.isNotBlank())
            assertTrue("${item.id} missing revokeMethod", item.revokeMethod.isNotBlank())
        }
        val signingItem = snapshot.itemFor(IntegrationServiceId.PRODUCTION_SIGNING)!!
        assertTrue(signingItem.costNote.contains("Rp0"))
        assertTrue(signingItem.costNote.contains("GitHub", ignoreCase = true))
        assertEquals(8, IntegrationDashboardStatus.entries.size)

        val runtimeUnsupported = IntegrationReadinessEvaluator.evaluate(
            language = AppLanguage.EN,
            buildAudit = auditOk,
            preferences = UserPreferences(),
            consentLedger = ledger,
            accountSession = AccountSessionState(
                mode = AccountIdentityMode.LOCAL_ONLY_NO_ACCOUNT,
                authStatus = ProviderAuthStatus.UNSUPPORTED_ON_DEVICE,
            ),
            providerDescriptors = descriptors,
            aiRouterDiagnostics = emptyList(),
            cloudSyncReport = null,
            remoteUpdateReport = null,
            deviceSupportsCredentialManager = true,
            nowEpochMs = now,
        )
        assertEquals(
            IntegrationDashboardStatus.UNSUPPORTED,
            runtimeUnsupported.itemFor(IntegrationServiceId.GOOGLE_IDENTITY)?.status,
        )
    }

    @Test
    fun driveBackupUiStates_mapAll12StatusesAccuratelyIntoGoogleDriveDashboardItem() {
        val now = 1_760_000_000_000L
        val auditOk = OwnerIntegrationConfig.audit(
            googleWebClientId = "9876543210-ownerapp.apps.googleusercontent.com",
            cdnManifestUrl = "",
            trustedPubKeyId = "",
            trustedPubKeyB64 = "",
            hasProductionUploadSigning = false,
        )
        fun evalStatus(status: com.example.sync.DriveBackupStatus): IntegrationDashboardStatus {
            val snap = IntegrationReadinessEvaluator.evaluate(
                language = AppLanguage.EN,
                buildAudit = auditOk,
                preferences = UserPreferences(),
                consentLedger = ConsentLedger(),
                accountSession = AccountSessionState(),
                providerDescriptors = IntelligenceProviderCatalog.defaults(),
                aiRouterDiagnostics = emptyList(),
                cloudSyncReport = null,
                remoteUpdateReport = null,
                isDriveAppDataProvisionedInBuild = true,
                driveBackupState = com.example.sync.DriveBackupUiState(status = status, statusMessage = status.name),
                nowEpochMs = now,
            )
            return snap.itemFor(IntegrationServiceId.GOOGLE_DRIVE)!!.status
        }

        assertEquals(12, com.example.sync.DriveBackupStatus.entries.size)
        assertEquals(IntegrationDashboardStatus.NOT_CONFIGURED, evalStatus(com.example.sync.DriveBackupStatus.NOT_CONFIGURED))
        assertEquals(IntegrationDashboardStatus.ERROR, evalStatus(com.example.sync.DriveBackupStatus.CONFIGURATION_REQUIRED))
        assertEquals(IntegrationDashboardStatus.READY_FOR_CONFIGURATION, evalStatus(com.example.sync.DriveBackupStatus.READY_FOR_AUTHORIZATION))
        assertEquals(IntegrationDashboardStatus.PERMISSION_REQUIRED, evalStatus(com.example.sync.DriveBackupStatus.AUTHORIZATION_REQUIRED))
        assertEquals(IntegrationDashboardStatus.CONNECTED, evalStatus(com.example.sync.DriveBackupStatus.CONNECTED))
        assertEquals(IntegrationDashboardStatus.CONNECTED, evalStatus(com.example.sync.DriveBackupStatus.BACKUP_AVAILABLE))
        assertEquals(IntegrationDashboardStatus.CONNECTED, evalStatus(com.example.sync.DriveBackupStatus.BACKUP_IN_PROGRESS))
        assertEquals(IntegrationDashboardStatus.PERMISSION_REQUIRED, evalStatus(com.example.sync.DriveBackupStatus.RESTORE_REQUIRES_CONFIRMATION))
        assertEquals(IntegrationDashboardStatus.PERMISSION_REQUIRED, evalStatus(com.example.sync.DriveBackupStatus.CONSENT_REVOKED))
        assertEquals(IntegrationDashboardStatus.DISABLED, evalStatus(com.example.sync.DriveBackupStatus.OFFLINE))
        assertEquals(IntegrationDashboardStatus.UNSUPPORTED, evalStatus(com.example.sync.DriveBackupStatus.UNSUPPORTED))
        assertEquals(IntegrationDashboardStatus.ERROR, evalStatus(com.example.sync.DriveBackupStatus.ERROR))
    }
}

