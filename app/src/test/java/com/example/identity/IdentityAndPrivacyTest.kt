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

        val expSec1 = (now + 120_000L) / 1000L
        val expSec2 = (now + 180_000L) / 1000L
        val testClientId = "1234567890-abcdefg.apps.googleusercontent.com"
        fun makeTestJwt(sub: String, expSec: Long, aud: String = testClientId): String {
            val header = java.util.Base64.getUrlEncoder().withoutPadding()
                .encodeToString("""{"alg":"RS256","kid":"k1","typ":"JWT"}""".toByteArray(Charsets.UTF_8))
            val payload = java.util.Base64.getUrlEncoder().withoutPadding()
                .encodeToString("""{"iss":"https://accounts.google.com","aud":"$aud","sub":"$sub","exp":$expSec}""".toByteArray(Charsets.UTF_8))
            return "$header.$payload.sig_stub"
        }

        val tokenOne = makeTestJwt("sub_google_12345", expSec1)
        val tokenTwo = makeTestJwt("sub_google_99999", expSec2)
        var gatewayBehaviour: () -> Result<GoogleIdTokenSummary> = {
            Result.success(
                GoogleIdTokenSummary(
                    idToken = tokenOne,
                    subjectId = "sub_google_12345",
                    displayName = "Surya Pratama",
                    email = "alexandra@example.com",
                    expiresAtEpochMs = now + 120_000L,
                ),
            )
        }
        val configuredCoord = GoogleIdentityCoordinator(
            webClientId = testClientId,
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
        assertEquals(tokenOne, vault.readSecretToken(GOOGLE_OAUTH_VAULT_PROVIDER_ID, now + 1000L))

        // Audience mismatch returned by gateway must still fail closed inside coordinator
        gatewayBehaviour = {
            Result.success(
                GoogleIdTokenSummary(
                    idToken = makeTestJwt("sub_bad_aud", expSec1, aud = "other-app.apps.googleusercontent.com"),
                    subjectId = "sub_bad_aud",
                    displayName = "Other App",
                    email = "other@example.com",
                    expiresAtEpochMs = now + 120_000L,
                ),
            )
        }
        assertTrue(configuredCoord.signIn(null, grantedLedger) is IdentitySignInOutcome.Failed)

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
                    idToken = tokenTwo,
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

        // Interrupted credential flow maps cleanly to Failed with retry guidance
        gatewayBehaviour = { Result.failure(androidx.credentials.exceptions.GetCredentialInterruptedException("interrupted")) }
        val interrupted = configuredCoord.signIn(null, grantedLedger)
        assertTrue(interrupted is IdentitySignInOutcome.Failed)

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

        // Unsupported Credential Manager exception maps cleanly to UnsupportedOnDevice
        gatewayBehaviour = {
            Result.failure(androidx.credentials.exceptions.GetCredentialUnsupportedException("unsupported"))
        }
        val unsupportedOutcome = configuredCoord.signIn(null, grantedLedger)
        assertTrue(unsupportedOutcome is IdentitySignInOutcome.UnsupportedOnDevice)
        assertTrue((unsupportedOutcome as IdentitySignInOutcome.UnsupportedOnDevice).reason.contains("support", ignoreCase = true))
    }

    @Test
    fun googleIdTokenClaimValidator_verifiesIssuerAudienceNonceAndExpiryFailClosed() {
        val now = 1_760_000_000_000L
        val expSec = (now + 300_000L) / 1000L
        val iatSec = now / 1000L
        val clientId = "1234567890-owner.apps.googleusercontent.com"
        val nonce = "nonce-secure-abc123"

        fun makeJwt(payloadJson: String): String {
            val header = java.util.Base64.getUrlEncoder().withoutPadding()
                .encodeToString("""{"alg":"RS256","kid":"kid1","typ":"JWT"}""".toByteArray(Charsets.UTF_8))
            val payload = java.util.Base64.getUrlEncoder().withoutPadding()
                .encodeToString(payloadJson.toByteArray(Charsets.UTF_8))
            return "$header.$payload.fakesig"
        }

        val validJwt = makeJwt(
            """{"iss":"https://accounts.google.com","aud":"$clientId","sub":"sub_1","name":"Test User","nonce":"$nonce","iat":$iatSec,"exp":$expSec}""",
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
        // Missing issuer, missing audience, or missing expiry MUST fail closed (no bypass)
        assertTrue(
            validateGoogleIdTokenClaims(
                makeJwt("""{"aud":"$clientId","sub":"sub_1","nonce":"$nonce","exp":$expSec}"""),
                expectedNonce = nonce,
                expectedWebClientId = clientId,
                nowEpochMs = now,
            ).isFailure,
        )
        assertTrue(
            validateGoogleIdTokenClaims(
                makeJwt("""{"iss":"https://accounts.google.com","sub":"sub_1","nonce":"$nonce","exp":$expSec}"""),
                expectedNonce = nonce,
                expectedWebClientId = clientId,
                nowEpochMs = now,
            ).isFailure,
        )
        assertTrue(
            validateGoogleIdTokenClaims(
                makeJwt("""{"iss":"https://accounts.google.com","aud":"$clientId","sub":"sub_1","nonce":"$nonce"}"""),
                expectedNonce = nonce,
                expectedWebClientId = clientId,
                nowEpochMs = now,
            ).isFailure,
        )
        // Multi-audience requires azp; fails without azp and succeeds with azp
        val multiAudNoAzp = makeJwt(
            """{"iss":"https://accounts.google.com","aud":["$clientId","other.apps.googleusercontent.com"],"sub":"sub_1","nonce":"$nonce","exp":$expSec}""",
        )
        assertTrue(
            validateGoogleIdTokenClaims(multiAudNoAzp, expectedNonce = nonce, expectedWebClientId = clientId, nowEpochMs = now).isFailure,
        )
        val multiAudWithAzp = makeJwt(
            """{"iss":"https://accounts.google.com","aud":["$clientId","other.apps.googleusercontent.com"],"azp":"android-client.apps.googleusercontent.com","sub":"sub_1","nonce":"$nonce","exp":$expSec}""",
        )
        assertTrue(
            validateGoogleIdTokenClaims(multiAudWithAzp, expectedNonce = nonce, expectedWebClientId = clientId, nowEpochMs = now).isSuccess,
        )
        // Expired token or future nbf must fail
        val expiredJwt = makeJwt(
            """{"iss":"https://accounts.google.com","aud":"$clientId","sub":"sub_1","nonce":"$nonce","exp":${(now - 120_000L) / 1000L}}""",
        )
        assertTrue(
            validateGoogleIdTokenClaims(expiredJwt, expectedNonce = nonce, expectedWebClientId = clientId, nowEpochMs = now).isFailure,
        )
        val futureNbfJwt = makeJwt(
            """{"iss":"https://accounts.google.com","aud":"$clientId","sub":"sub_1","nonce":"$nonce","nbf":${(now + 120_000L) / 1000L},"exp":$expSec}""",
        )
        assertTrue(
            validateGoogleIdTokenClaims(futureNbfJwt, expectedNonce = nonce, expectedWebClientId = clientId, nowEpochMs = now).isFailure,
        )
    }

    @Test
    fun googleIdTokenVerifier_verifiesRealRs256SignatureJwksRotationAndRejectsForgeries() = runBlocking {
        var now = 1_760_000_000_000L
        val expSec = (now + 300_000L) / 1000L
        val clientId = "1234567890-owner.apps.googleusercontent.com"
        val nonce = "nonce-real-crypto-987"

        val keyGen = java.security.KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }
        val keyPair1 = keyGen.generateKeyPair()
        val keyPair2 = keyGen.generateKeyPair()

        fun rsaJwkEntry(kid: String, pub: java.security.interfaces.RSAPublicKey): String {
            fun BigIntUnsignedUrl(v: java.math.BigInteger): String {
                val raw = v.toByteArray()
                val unsigned = if (raw.size > 1 && raw[0] == 0.toByte()) raw.copyOfRange(1, raw.size) else raw
                return encodeBase64UrlNoPad(unsigned)
            }
            return """{"kty":"RSA","alg":"RS256","use":"sig","kid":"$kid","n":"${BigIntUnsignedUrl(pub.modulus)}","e":"${BigIntUnsignedUrl(pub.publicExponent)}"}"""
        }

        fun signJwt(
            headerJson: String,
            payloadJson: String,
            privateKey: java.security.PrivateKey,
        ): String {
            val hB64 = encodeBase64UrlNoPad(headerJson.toByteArray(Charsets.UTF_8))
            val pB64 = encodeBase64UrlNoPad(payloadJson.toByteArray(Charsets.UTF_8))
            val signingInput = "$hB64.$pB64".toByteArray(Charsets.US_ASCII)
            val sig = java.security.Signature.getInstance("SHA256withRSA").apply {
                initSign(privateKey)
                update(signingInput)
            }.sign()
            return "$hB64.$pB64.${encodeBase64UrlNoPad(sig)}"
        }

        val pub1 = keyPair1.public as java.security.interfaces.RSAPublicKey
        val pub2 = keyPair2.public as java.security.interfaces.RSAPublicKey

        var fetchCount = 0
        val jwkProvider = HttpsGoogleJwkProvider(
            clockEpochMs = { now },
            jwksFetcher = {
                fetchCount++
                val body = if (fetchCount == 1) {
                    """{"keys":[${rsaJwkEntry("kid-1", pub1)}]}"""
                } else {
                    """{"keys":[${rsaJwkEntry("kid-1", pub1)},${rsaJwkEntry("kid-2", pub2)}]}"""
                }
                HttpsGoogleJwkProvider.JwksFetchResponse(body = body, cacheMaxAgeSeconds = 3600L)
            },
        )

        val validPayload = """{"iss":"https://accounts.google.com","aud":"$clientId","azp":"android-client.apps.googleusercontent.com","sub":"sub_rsa_1","name":"Verified User","email":"verified@example.com","email_verified":true,"nonce":"$nonce","exp":$expSec}"""
        val signedJwt1 = signJwt("""{"alg":"RS256","kid":"kid-1","typ":"JWT"}""", validPayload, keyPair1.private)

        val verified1 = verifyGoogleIdToken(
            idToken = signedJwt1,
            expectedNonce = nonce,
            expectedWebClientId = clientId,
            jwkProvider = jwkProvider,
            nowEpochMs = now,
        )
        assertTrue(verified1.isSuccess)
        assertEquals("sub_rsa_1", verified1.getOrThrow().subject)
        assertEquals(true, verified1.getOrThrow().emailVerified)
        assertEquals(1, fetchCount)

        // Cached JWKS should be reused without an extra fetch
        assertTrue(
            verifyGoogleIdToken(signedJwt1, nonce, clientId, jwkProvider, now).isSuccess,
        )
        assertEquals(1, fetchCount)

        // Tampering payload must fail RSA signature verification even with valid kid
        val parts1 = signedJwt1.split('.')
        val tamperedPayloadB64 = encodeBase64UrlNoPad(
            validPayload.replace("sub_rsa_1", "sub_attacker").toByteArray(Charsets.UTF_8),
        )
        val tamperedJwt = "${parts1[0]}.$tamperedPayloadB64.${parts1[2]}"
        assertTrue(verifyGoogleIdToken(tamperedJwt, nonce, clientId, jwkProvider, now).isFailure)

        // Algorithm confusion ("alg":"none") must fail closed
        val noneAlgJwt = signJwt("""{"alg":"none","kid":"kid-1","typ":"JWT"}""", validPayload, keyPair1.private)
        assertTrue(verifyGoogleIdToken(noneAlgJwt, nonce, clientId, jwkProvider, now).isFailure)

        // Key rotation beyond cooldown triggers one refresh and verifies kid-2
        now += 15_000L
        val signedJwt2 = signJwt("""{"alg":"RS256","kid":"kid-2","typ":"JWT"}""", validPayload, keyPair2.private)
        val verified2 = verifyGoogleIdToken(signedJwt2, nonce, clientId, jwkProvider, now)
        assertTrue(verified2.isSuccess)
        assertEquals(2, fetchCount)

        // Wrong signing key for kid-2 (signed by keyPair1 while claiming kid-2) must fail
        val forgedKidJwt = signJwt("""{"alg":"RS256","kid":"kid-2","typ":"JWT"}""", validPayload, keyPair1.private)
        assertTrue(verifyGoogleIdToken(forgedKidJwt, nonce, clientId, jwkProvider, now).isFailure)

        // Unknown kid after cooldown fails closed
        now += 15_000L
        val unknownKidJwt = signJwt("""{"alg":"RS256","kid":"kid-unknown","typ":"JWT"}""", validPayload, keyPair1.private)
        assertTrue(verifyGoogleIdToken(unknownKidJwt, nonce, clientId, jwkProvider, now).isFailure)

        // Non-public loopback JWKS URL fails closed via pre-socket SSRF check
        val ssrfResult = runCatching {
            fetchPublicHttpsJwks("https://127.0.0.1/oauth2/v3/certs", 1000) {
                listOf(java.net.InetAddress.getByName("127.0.0.1"))
            }
        }
        assertTrue(ssrfResult.isFailure)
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
