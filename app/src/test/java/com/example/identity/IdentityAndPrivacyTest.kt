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

    @Test
    fun keystoreTokenVault_encryptsAesGcmRoundTripsAndRejectsTamperedCiphertext() = runBlocking {
        val backingMap = LinkedHashMap<String, String>()
        val store = object : KeyValueVaultStore {
            override fun putString(key: String, value: String) { backingMap[key] = value }
            override fun getString(key: String): String? = backingMap[key]
            override fun remove(key: String) { backingMap.remove(key) }
            override fun allKeys(): Set<String> = backingMap.keys.toSet()
            override fun clear() { backingMap.clear() }
        }
        val keyGen = javax.crypto.KeyGenerator.getInstance("AES").apply { init(256) }
        val secretKey = keyGen.generateKey()
        val cipherEngine = object : VaultCipherEngine {
            override fun encrypt(plaintextUtf8: ByteArray): EncryptedPayload {
                val cipher = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding")
                cipher.init(javax.crypto.Cipher.ENCRYPT_MODE, secretKey)
                return EncryptedPayload(iv = cipher.iv, ciphertext = cipher.doFinal(plaintextUtf8))
            }

            override fun decrypt(iv: ByteArray, ciphertext: ByteArray): ByteArray {
                val cipher = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding")
                cipher.init(
                    javax.crypto.Cipher.DECRYPT_MODE,
                    secretKey,
                    javax.crypto.spec.GCMParameterSpec(128, iv),
                )
                return cipher.doFinal(ciphertext)
            }
        }

        val vault = AndroidKeystoreTokenVault(storage = store, cipherEngine = cipherEngine)
        val now = 1_760_000_000_000L
        val rawSecret = "AIzaSy-Simulated-User-Token-998877"
        vault.saveToken(
            providerId = "gemini_official",
            secretToken = rawSecret,
            metadata = StoredTokenMetadata(
                providerId = "gemini_official",
                authMethodLabel = "OFFICIAL_USER_API_KEY",
                scopes = listOf("explicit-user-ai-authorization"),
                issuedAtEpochMs = now,
                expiresAtEpochMs = now + 300_000L,
            ),
        ).getOrThrow()

        val rawStored = backingMap["sec_gemini_official"]!!
        assertFalse(rawStored.contains(rawSecret))
        assertEquals(rawSecret, vault.readSecretToken("gemini_official", now + 10_000L))
        assertNull(vault.readSecretToken("gemini_official", now + 400_000L))

        // Corrupt AES-GCM payload deterministically and confirm decryption fails closed without crashing
        val marker = "\"cipherBase64\":\""
        val cipherStart = rawStored.indexOf(marker) + marker.length
        val origChar = rawStored[cipherStart]
        val flippedChar = if (origChar == 'X') 'Y' else 'X'
        backingMap["sec_gemini_official"] = rawStored.replaceRange(cipherStart, cipherStart + 1, flippedChar.toString())
        assertNull(vault.readSecretToken("gemini_official", now + 10_000L))

        vault.revoke("gemini_official", now + 20_000L).getOrThrow()
        assertNull(vault.getMetadata("gemini_official")?.takeIf { !it.revoked })
        vault.clearAll().getOrThrow()
        assertTrue(backingMap.isEmpty())
    }

    @Test
    fun googleIdentityCoordinator_enforcesBuildConfigConsentMaskingExpiryAndDisconnect() = runBlocking {
        var now = 1_760_000_000_000L
        val vault = InMemoryTokenVault()
        val unconfiguredCoord = GoogleIdentityCoordinator(
            webClientId = "",
            tokenVault = vault,
            gateway = object : GoogleCredentialGateway {
                override suspend fun signInWithGoogle(
                    activityContext: android.content.Context?,
                    webClientId: String,
                    useSignInButtonFlow: Boolean,
                ): Result<GoogleIdTokenSummary> = Result.failure(AssertionError("Should not invoke gateway when unconfigured"))

                override suspend fun clearCredentialState(): Result<Unit> = Result.success(Unit)
            },
            clockEpochMs = { now },
        )
        assertFalse(unconfiguredCoord.isConfiguredInBuild)
        assertTrue(
            unconfiguredCoord.signIn(null, ConsentLedger()) is IdentitySignInOutcome.OwnerConfigurationRequired,
        )

        var gatewayBehaviour: () -> Result<GoogleIdTokenSummary> = {
            Result.success(
                GoogleIdTokenSummary(
                    idToken = "header.payload.sig",
                    subjectId = "sub_google_12345",
                    displayName = "Surya Pratama",
                    email = "alexandra@example.com",
                    expiresAtEpochMs = now + 120_000L,
                ),
            )
        }
        val configuredCoord = GoogleIdentityCoordinator(
            webClientId = "1234567890-abcdefg.apps.googleusercontent.com",
            tokenVault = vault,
            gateway = object : GoogleCredentialGateway {
                override suspend fun signInWithGoogle(
                    activityContext: android.content.Context?,
                    webClientId: String,
                    useSignInButtonFlow: Boolean,
                ): Result<GoogleIdTokenSummary> = gatewayBehaviour()

                override suspend fun clearCredentialState(): Result<Unit> = Result.success(Unit)
            },
            clockEpochMs = { now },
        )

        // Missing consent blocks sign-in cleanly
        assertTrue(configuredCoord.signIn(null, ConsentLedger()) is IdentitySignInOutcome.ConsentRequired)

        val grantedLedger = ConsentLedger().grant(
            scope = ConsentScope.GOOGLE_IDENTITY_PROFILE,
            purposeSummary = "User Google Identity opt-in",
            nowEpochMs = now,
        )

        // Successful sign-in seals token in vault and masks email
        val authed = configuredCoord.signIn(null, grantedLedger) as IdentitySignInOutcome.Authenticated
        assertEquals(AccountIdentityMode.GOOGLE_OAUTH_USER_CONTROLLED, authed.session.mode)
        assertEquals(ProviderAuthStatus.CONNECTED_USER_AUTHORIZED, authed.session.authStatus)
        assertEquals("al***@example.com", authed.session.emailHint)
        assertEquals("Surya Pratama", authed.session.displayAlias)
        assertEquals("header.payload.sig", vault.readSecretToken(GOOGLE_OAUTH_VAULT_PROVIDER_ID, now + 1000L))

        // Placeholder or malformed Web Client IDs must fail closed
        val placeholderCoord = GoogleIdentityCoordinator(
            webClientId = "YOUR_WEB_CLIENT_ID.apps.googleusercontent.com",
            tokenVault = vault,
            gateway = configuredCoordGatewayNoOp(),
            clockEpochMs = { now },
        )
        assertFalse(placeholderCoord.isConfiguredInBuild)
        assertTrue(placeholderCoord.isInvalidConfigInBuild)
        assertTrue(placeholderCoord.signIn(null, grantedLedger) is IdentitySignInOutcome.OwnerConfigurationRequired)

        // Session inspection preserves deterministic subjectIdHash even if alias changes
        val activeInspect = configuredCoord.inspectCurrentSession(
            savedMode = AccountIdentityMode.GOOGLE_OAUTH_USER_CONTROLLED,
            savedDisplayAlias = "Renamed Local Alias",
            consentLedger = grantedLedger,
        )
        assertEquals(ProviderAuthStatus.CONNECTED_USER_AUTHORIZED, activeInspect.authStatus)
        assertEquals(authed.session.subjectIdHash, activeInspect.subjectIdHash)
        assertTrue(activeInspect.isSessionActiveAt(now + 1000L))

        // Switching Google account replaces subjectIdHash and preserves safe isolation
        gatewayBehaviour = {
            Result.success(
                GoogleIdTokenSummary(
                    idToken = "header.payload.sig2",
                    subjectId = "sub_google_99999",
                    displayName = "Budi Santoso",
                    email = "budi@example.com",
                    expiresAtEpochMs = now + 180_000L,
                ),
            )
        }
        val switched = configuredCoord.signIn(null, grantedLedger) as IdentitySignInOutcome.Authenticated
        assertTrue(switched.session.subjectIdHash != authed.session.subjectIdHash)
        assertTrue(switched.session.lastAuthMessage.contains("Switched", ignoreCase = true))

        now += 240_000L
        val expiredInspect = configuredCoord.inspectCurrentSession(
            savedMode = AccountIdentityMode.GOOGLE_OAUTH_USER_CONTROLLED,
            savedDisplayAlias = "Budi Santoso",
            consentLedger = grantedLedger,
        )
        assertEquals(ProviderAuthStatus.REVOKED_OR_EXPIRED, expiredInspect.authStatus)

        // User cancellation keeps local state safe
        gatewayBehaviour = { Result.failure(androidx.credentials.exceptions.GetCredentialCancellationException("cancelled")) }
        assertTrue(configuredCoord.signIn(null, grantedLedger) is IdentitySignInOutcome.CancelledByUser)

        // Disconnect clears vault tokens (SIWG + Drive AppData) and returns to LOCAL_ONLY_NO_ACCOUNT
        vault.saveToken(
            providerId = DRIVE_APPDATA_VAULT_PROVIDER_ID,
            secretToken = "drive-scope-access-token",
            metadata = StoredTokenMetadata(
                providerId = DRIVE_APPDATA_VAULT_PROVIDER_ID,
                authMethodLabel = "OAUTH2",
                scopes = listOf("https://www.googleapis.com/auth/drive.appdata"),
                issuedAtEpochMs = now,
                expiresAtEpochMs = null,
            ),
        ).getOrThrow()
        val downgraded = configuredCoord.disconnectAndDowngrade()
        assertEquals(AccountIdentityMode.LOCAL_ONLY_NO_ACCOUNT, downgraded.mode)
        assertNull(vault.readSecretToken(GOOGLE_OAUTH_VAULT_PROVIDER_ID, now))
        assertNull(vault.readSecretToken(DRIVE_APPDATA_VAULT_PROVIDER_ID, now))

        // Unsupported Credential Manager exception degrades cleanly without crashing
        gatewayBehaviour = {
            Result.failure(androidx.credentials.exceptions.GetCredentialUnsupportedException("unsupported"))
        }
        val unsupportedOutcome = configuredCoord.signIn(null, grantedLedger)
        assertTrue(unsupportedOutcome is IdentitySignInOutcome.Failed)
        assertTrue((unsupportedOutcome as IdentitySignInOutcome.Failed).reason.contains("support", ignoreCase = true))
    }

    @Test
    fun googleIdTokenClaimValidator_verifiesIssuerAudienceNonceAndExpiryFailClosed() {
        val now = 1_760_000_000_000L
        val expSec = (now + 300_000L) / 1000L
        val clientId = "1234567890-owner.apps.googleusercontent.com"
        val nonce = "nonce-secure-abc123"

        fun makeJwt(payloadJson: String): String {
            val header = java.util.Base64.getUrlEncoder().withoutPadding()
                .encodeToString("""{"alg":"RS256","typ":"JWT"}""".toByteArray(Charsets.UTF_8))
            val payload = java.util.Base64.getUrlEncoder().withoutPadding()
                .encodeToString(payloadJson.toByteArray(Charsets.UTF_8))
            return "$header.$payload.fakesig"
        }

        val validJwt = makeJwt(
            """{"iss":"https://accounts.google.com","aud":"$clientId","sub":"sub_1","name":"Test User","nonce":"$nonce","exp":$expSec}""",
        )
        val ok = validateGoogleIdTokenClaims(
            idToken = validJwt,
            expectedNonce = nonce,
            expectedWebClientId = clientId,
            nowEpochMs = now,
        )
        assertTrue(ok.isSuccess)
        assertEquals("sub_1", ok.getOrThrow().subject)

        // Wrong nonce must fail
        assertTrue(
            validateGoogleIdTokenClaims(validJwt, expectedNonce = "wrong-nonce", expectedWebClientId = clientId, nowEpochMs = now).isFailure,
        )
        // Wrong audience must fail
        assertTrue(
            validateGoogleIdTokenClaims(validJwt, expectedNonce = nonce, expectedWebClientId = "other-client.apps.googleusercontent.com", nowEpochMs = now).isFailure,
        )
        // Untrusted issuer must fail
        val badIssuerJwt = makeJwt(
            """{"iss":"https://evil.example.com","aud":"$clientId","sub":"sub_1","nonce":"$nonce","exp":$expSec}""",
        )
        assertTrue(
            validateGoogleIdTokenClaims(badIssuerJwt, expectedNonce = nonce, expectedWebClientId = clientId, nowEpochMs = now).isFailure,
        )
        // Expired token must fail
        val expiredJwt = makeJwt(
            """{"iss":"https://accounts.google.com","aud":"$clientId","sub":"sub_1","nonce":"$nonce","exp":${(now - 120_000L) / 1000L}}""",
        )
        assertTrue(
            validateGoogleIdTokenClaims(expiredJwt, expectedNonce = nonce, expectedWebClientId = clientId, nowEpochMs = now).isFailure,
        )
    }

    private fun configuredCoordGatewayNoOp(): GoogleCredentialGateway = object : GoogleCredentialGateway {
        override suspend fun signInWithGoogle(
            activityContext: android.content.Context?,
            webClientId: String,
            useSignInButtonFlow: Boolean,
        ): Result<GoogleIdTokenSummary> = Result.failure(AssertionError("Should not invoke gateway when invalid"))

        override suspend fun clearCredentialState(): Result<Unit> = Result.success(Unit)
    }
}
