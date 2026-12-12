package com.example.identity

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IdentityAndPrivacyTest {

    @Test
    fun googleOAuthBoundary_preventsAssumingUniversalAiAccessOrPasswordPrompts() {
        val safeDefault = GoogleOAuthBoundarySpec()
        assertTrue(safeDefault.validateSafety().isValid)
        assertEquals(ProviderAuthStatus.OAUTH_CLIENT_NOT_CONFIGURED_IN_BUILD, safeDefault.evaluateProviderStatus("google_drive"))
        assertEquals(ProviderAuthStatus.SEPARATE_PROVIDER_AUTH_REQUIRED, safeDefault.evaluateProviderStatus("gemini_official"))
        assertEquals(ProviderAuthStatus.CONNECTED_USER_AUTHORIZED, safeDefault.evaluateProviderStatus("cuya_local_rules"))

        val unsafe = GoogleOAuthBoundarySpec(
            grantsGeminiDeveloperApiAccess = true,
            grantsConsumerAiSubscriptionAccess = true,
            requestsPasswordCredential = true,
        )
        assertFalse(unsafe.validateSafety().isValid)
        assertEquals(3, unsafe.validateSafety().issues.size)
    }

    @Test
    fun consentLedger_supportsGrantAndRevocationAndMigrationGating() {
        val initial = ConsentLedger()
        assertFalse(initial.hasActiveConsent(ConsentScope.GOOGLE_IDENTITY_PROFILE))

        val blocked = AccountPrivacyCoordinator.buildMigrationPlan(
            fromMode = AccountIdentityMode.LOCAL_ONLY_NO_ACCOUNT,
            toMode = AccountIdentityMode.GOOGLE_OAUTH_USER_CONTROLLED,
            consentLedger = initial,
        )
        assertEquals(AccountMigrationStatus.BLOCKED_MISSING_CONSENT, blocked.status)

        val granted = initial.grant(
            scope = ConsentScope.GOOGLE_IDENTITY_PROFILE,
            purposeSummary = "User-approved Google identity sign-in",
            nowEpochMs = 1_760_000_000_000L,
        )
        assertTrue(granted.hasActiveConsent(ConsentScope.GOOGLE_IDENTITY_PROFILE))
        assertTrue(granted.validate().isValid)

        val ready = AccountPrivacyCoordinator.buildMigrationPlan(
            fromMode = AccountIdentityMode.LOCAL_ONLY_NO_ACCOUNT,
            toMode = AccountIdentityMode.GOOGLE_OAUTH_USER_CONTROLLED,
            consentLedger = granted,
        )
        assertEquals(AccountMigrationStatus.READY_WITHOUT_DATA_LOSS, ready.status)
        assertTrue(ready.preservesLocalProgress)

        val revoked = granted.revoke(ConsentScope.GOOGLE_IDENTITY_PROFILE, nowEpochMs = 1_760_000_010_000L)
        assertFalse(revoked.hasActiveConsent(ConsentScope.GOOGLE_IDENTITY_PROFILE))
    }

    @Test
    fun tokenVault_enforcesExpiryAndRevocationWithoutExposingExpiredTokens() = runBlocking {
        val vault = InMemoryTokenVault()
        val now = 1_760_000_000_000L
        vault.saveToken(
            providerId = "google_oauth",
            secretToken = "ephemeral-token-value",
            metadata = StoredTokenMetadata(
                providerId = "google_oauth",
                authMethodLabel = "OAuth2",
                scopes = listOf("openid", "email"),
                issuedAtEpochMs = now,
                expiresAtEpochMs = now + 60_000L,
            ),
        ).getOrThrow()

        assertEquals("ephemeral-token-value", vault.readSecretToken("google_oauth", now + 1_000L))
        assertNull(vault.readSecretToken("google_oauth", now + 120_000L))

        vault.revoke("google_oauth", now + 2_000L).getOrThrow()
        assertNull(vault.readSecretToken("google_oauth", now + 3_000L))
        assertTrue(vault.getMetadata("google_oauth")!!.revoked)
    }

    @Test
    fun syncReadiness_staysHonestWhenBackendNotConfigured() {
        val ledger = ConsentLedger().grant(
            scope = ConsentScope.MULTI_DEVICE_SYNC,
            purposeSummary = "User sync opt-in",
            nowEpochMs = 1000L,
        )
        val sync = AccountPrivacyCoordinator.evaluateSyncReadiness(
            isOnline = true,
            consentLedger = ledger,
            remoteBackendConfigured = false,
            localRevisionEpochMs = 5000L,
        )
        assertEquals(SyncReadinessState.SYNC_BACKEND_NOT_CONFIGURED, sync.readinessState)
    }
}
