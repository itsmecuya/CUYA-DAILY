package com.example.intelligence

import com.example.core.contracts.EpistemicStatus
import com.example.core.contracts.EvidenceRecord
import com.example.core.contracts.EvidenceType
import com.example.core.contracts.UserApprovedProfileContext
import com.example.core.contracts.VerificationState
import com.example.model.AppLanguage
import com.example.model.StoredActivityData
import com.example.model.UserPreferences
import com.example.model.UserProgressRecord
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IntelligenceCoreTest {

    @Test
    fun providerCatalog_enforcesHonestAuthBoundariesAndValidatesAllDescriptors() {
        val defaults = IntelligenceProviderCatalog.defaults()
        assertEquals(4, defaults.size)
        defaults.forEach { descriptor ->
            val check = descriptor.validate()
            assertTrue("${descriptor.providerId} failed: ${check.issues}", check.isValid)
        }

        val gemini = IntelligenceProviderCatalog.GEMINI_OFFICIAL_SLOT
        assertTrue(gemini.requiresSeparateProviderAuth)
        assertTrue(gemini.requiresUserConsent)
        assertEquals(ProviderAvailabilityState.REQUIRES_SEPARATE_AUTHORIZATION, gemini.availabilityState)
        assertFalse(gemini.supportsOffline)
    }

    @Test
    fun contextAssembler_redactsPrivateNotesWhenApprovalIsFalse() {
        val prefs = UserPreferences(
            language = AppLanguage.EN,
            learnerName = "  Surya  ",
            dailyGoalMinutes = 10,
            focusCategoryIds = listOf("digital_intelligence"),
        )
        val activity = StoredActivityData(
            progress = mapOf("di_01" to UserProgressRecord(isCompleted = true)),
        )

        val unapproved = IntelligenceContextAssembler.assembleProfileContext(
            preferences = prefs,
            activity = activity,
            includeApprovedNotesSummary = false,
            redactedNoteSummary = "Secret journal entry",
        )
        assertFalse(unapproved.approvedPersonalNotesIncluded)
        assertEquals("", unapproved.redactedSummaryNote)
        assertTrue(unapproved.validate().isValid)
    }

    @Test
    fun router_fallsBackToLocalDeterministicEngineWithoutFakingGenerativeAi() = runBlocking {
        val router = IntelligenceRouter(providers = emptyList())
        val validEvidence = EvidenceRecord(
            id = "ev_sift",
            title = "SIFT Method",
            sourceName = "Open Education Guide",
            url = "https://example.org/sift",
            evidenceType = EvidenceType.INSTITUTIONAL_GUIDE,
            epistemicStatus = EpistemicStatus.FACT,
            verificationState = VerificationState.VERIFIED,
            license = "CC BY 4.0",
        )
        val request = ReasoningRequest(
            requestId = "req_1",
            taskKind = IntelligenceTaskKind.EVIDENCE_CHECK,
            query = "Viral health claim",
            language = AppLanguage.EN,
            profileContext = UserApprovedProfileContext(languageCode = "en"),
            knowledgeContext = listOf(validEvidence),
            allowExternalAi = true,
            explicitUserConsentGranted = false,
            preferredProviderId = "gemini_official",
        )

        val response = router.dispatch(request, isOnline = false).getOrThrow()
        assertTrue(response.validate().isValid)
        assertFalse(response.isGenerativeAi)
        assertEquals(EpistemicStatus.PRACTICAL_GUIDANCE, response.epistemicStatus)
        assertEquals("cuya_local_rules", response.providerId)
        assertTrue(response.fallbackTriggered)
        assertEquals(1, response.evidenceUsed.size)
    }

    @Test
    fun geminiAndExternalProviders_parseValidJsonFallbackOn429OrMalformedAndProtectNotes() = runBlocking {
        val vault = com.example.identity.InMemoryTokenVault()
        var now = 1_760_000_000_000L
        vault.saveToken(
            providerId = GEMINI_PROVIDER_ID,
            secretToken = "secret-gemini-api-key-1234",
            metadata = com.example.identity.StoredTokenMetadata(
                providerId = GEMINI_PROVIDER_ID,
                authMethodLabel = ProviderAuthMethod.OFFICIAL_USER_API_KEY.name,
                scopes = listOf("explicit-user-ai-authorization"),
                issuedAtEpochMs = now,
                expiresAtEpochMs = null,
            ),
        ).getOrThrow()
        vault.saveToken(
            providerId = EXTERNAL_PROVIDER_ID,
            secretToken = "secret-ext-key-5678",
            metadata = com.example.identity.StoredTokenMetadata(
                providerId = EXTERNAL_PROVIDER_ID,
                authMethodLabel = ProviderAuthMethod.OFFICIAL_USER_API_KEY.name,
                scopes = listOf("explicit-user-ai-authorization"),
                issuedAtEpochMs = now,
                expiresAtEpochMs = null,
            ),
        ).getOrThrow()

        var geminiTransportMode = "SUCCESS"
        val capturedPrompts = mutableListOf<String>()
        val geminiTransport = object : AiHttpTransport {
            override suspend fun postJson(
                url: String,
                headers: Map<String, String>,
                jsonBody: String,
            ): Result<AiHttpResult> {
                capturedPrompts += jsonBody
                return when (geminiTransportMode) {
                    "SUCCESS" -> Result.success(
                        AiHttpResult(
                            statusCode = 200,
                            body = """
                                {
                                  "candidates": [
                                    {
                                      "content": {
                                        "parts": [
                                          {
                                            "text": "{\"headline\":\"Verified Framing\",\"answerText\":\"Compare incentives and base rates before deciding.\",\"recommendedNextAction\":\"Write 2 falsifiable predictions.\",\"uncertaintyReason\":\"Generative summary\",\"limitations\":\"Educational only.\"}"
                                          }
                                        ]
                                      }
                                    }
                                  ]
                                }
                            """.trimIndent(),
                        ),
                    )
                    "RATE_LIMIT" -> Result.success(AiHttpResult(statusCode = 429, body = "{}", retryAfterSeconds = 45))
                    else -> Result.success(AiHttpResult(statusCode = 200, body = "{not-valid-candidate-json"))
                }
            }
        }

        val externalTransport = object : AiHttpTransport {
            override suspend fun postJson(
                url: String,
                headers: Map<String, String>,
                jsonBody: String,
            ): Result<AiHttpResult> = Result.success(
                AiHttpResult(
                    statusCode = 200,
                    body = """
                        {
                          "choices": [
                            {
                              "message": {
                                "content": "{\"headline\":\"External Brief\",\"answerText\":\"Test assumptions with a reversible step.\",\"recommendedNextAction\":\"Run 48-hour trial.\",\"uncertaintyReason\":\"Probabilistic model output\",\"limitations\":\"Not advice.\"}"
                              }
                            }
                          ]
                        }
                    """.trimIndent(),
                ),
            )
        }

        var externalEndpoint = "https://api.example.org/v1/chat/completions"
        val resolver = VaultBackedProviderCredentialResolver(
            tokenVault = vault,
            externalEndpointSupplier = { externalEndpoint },
            externalModelSupplier = { DEFAULT_EXTERNAL_MODEL },
        )
        val gemini = GeminiOfficialApiProvider(resolver, geminiTransport, clockEpochMs = { now })
        val external = ExternalOpenAiCompatibleProvider(resolver, externalTransport, clockEpochMs = { now })
        val router = IntelligenceRouter(providers = listOf(gemini, external), clockEpochMs = { now })

        // 1. Even if caller sets approvedPersonalNotesIncluded = true, router strips note when allowPersonalNotesSummary = false
        val reqGemini = ReasoningRequest(
            requestId = "req_g1",
            taskKind = IntelligenceTaskKind.DECISION_TRADEOFF_ASSIST,
            query = "Should I switch roles?",
            language = AppLanguage.EN,
            profileContext = UserApprovedProfileContext(
                languageCode = "en",
                approvedPersonalNotesIncluded = true,
                redactedSummaryNote = "SUPER_PRIVATE_NOTE_TEXT",
            ),
            allowExternalAi = true,
            explicitUserConsentGranted = true,
            preferredProviderId = GEMINI_PROVIDER_ID,
            allowPersonalNotesSummary = false,
        )
        val gOk = router.dispatch(reqGemini, isOnline = true).getOrThrow()
        assertTrue(gOk.isGenerativeAi)
        assertEquals(EpistemicStatus.AI_SYNTHESIS, gOk.epistemicStatus)
        assertEquals("Verified Framing", gOk.headline)
        assertEquals(DEFAULT_GEMINI_MODEL, gOk.modelIdUsed)
        assertFalse(gOk.minimizationReport?.approvedNotesIncluded ?: true)
        assertFalse(capturedPrompts.last().contains("SUPER_PRIVATE_NOTE_TEXT"))

        // 2. HTTP 429 triggers cooldown and clean automatic fallback to local rules
        geminiTransportMode = "RATE_LIMIT"
        val g429Fallback = router.dispatch(reqGemini.copy(requestId = "req_g429"), isOnline = true).getOrThrow()
        assertTrue(g429Fallback.fallbackTriggered)
        assertEquals("cuya_local_rules", g429Fallback.providerId)
        assertFalse(g429Fallback.isGenerativeAi)
        assertTrue(g429Fallback.fallbackReason.orEmpty().contains("429"))

        // Cooldown prevents hitting Gemini again immediately during cooldown window
        geminiTransportMode = "SUCCESS"
        val duringCooldown = router.dispatch(reqGemini.copy(requestId = "req_cooldown"), isOnline = true).getOrThrow()
        assertTrue(duringCooldown.fallbackTriggered)
        assertTrue(duringCooldown.fallbackReason.orEmpty().contains("cooldown", ignoreCase = true))

        // Advance clock past cooldown; malformed payload falls back safely
        now += 60_000L
        geminiTransportMode = "MALFORMED"
        val malformedFallback = router.dispatch(reqGemini.copy(requestId = "req_badjson"), isOnline = true).getOrThrow()
        assertTrue(malformedFallback.fallbackTriggered)
        assertEquals("cuya_local_rules", malformedFallback.providerId)

        // 3. External OpenAI-compatible provider works when endpoint is public HTTPS, and reports NOT_CONFIGURED when cleared
        assertEquals(ProviderAvailabilityState.READY, external.evaluateAvailability(now))
        val extRes = router.dispatch(
            reqGemini.copy(requestId = "req_ext", preferredProviderId = EXTERNAL_PROVIDER_ID),
            isOnline = true,
        ).getOrThrow()
        assertEquals(EXTERNAL_PROVIDER_ID, extRes.providerId)
        assertEquals("External Brief", extRes.headline)

        externalEndpoint = ""
        assertEquals(ProviderAvailabilityState.NOT_CONFIGURED, external.evaluateAvailability(now))

        // 4. Diagnostics record call metadata without exposing secrets or private note content
        val diag = router.recentDiagnostics()
        assertTrue(diag.size >= 4)
        val serializedDiag = diag.joinToString(" ") { "${it.requestId}:${it.reasonCode}" }
        assertFalse(serializedDiag.contains("secret-gemini-api-key-1234"))
        assertFalse(serializedDiag.contains("SUPER_PRIVATE_NOTE_TEXT"))
        assertEquals(2, ModelCapabilityRegistry.modelsForProvider(GEMINI_PROVIDER_ID).size)
    }

    @Test
    fun geminiAndExternalProviders_map401And403SafelyWithoutLeakingKeys() = runBlocking {
        val vault = com.example.identity.InMemoryTokenVault()
        val now = 1_760_000_000_000L
        val sensitiveKey = "AIzaSy-DO-NOT-LEAK-IN-ERROR-REASON"
        vault.saveToken(
            providerId = GEMINI_PROVIDER_ID,
            secretToken = sensitiveKey,
            metadata = com.example.identity.StoredTokenMetadata(
                providerId = GEMINI_PROVIDER_ID,
                authMethodLabel = ProviderAuthMethod.OFFICIAL_USER_API_KEY.name,
                scopes = listOf("explicit-user-ai-authorization"),
                issuedAtEpochMs = now,
                expiresAtEpochMs = null,
            ),
        ).getOrThrow()

        val resolver = VaultBackedProviderCredentialResolver(
            tokenVault = vault,
            externalEndpointSupplier = { "https://api.example.org/v1/chat/completions" },
            externalModelSupplier = { DEFAULT_EXTERNAL_MODEL },
        )
        val unauthorizedTransport = object : AiHttpTransport {
            override suspend fun postJson(url: String, headers: Map<String, String>, jsonBody: String): Result<AiHttpResult> =
                Result.success(AiHttpResult(statusCode = 401, body = """{"error":{"message":"Invalid key $sensitiveKey"}}"""))
        }
        val router = IntelligenceRouter(
            providers = listOf(GeminiOfficialApiProvider(resolver, unauthorizedTransport, clockEpochMs = { now })),
            clockEpochMs = { now },
        )
        val req = ReasoningRequest(
            requestId = "req_401",
            taskKind = IntelligenceTaskKind.EVIDENCE_CHECK,
            query = "Test 401 safety",
            language = AppLanguage.EN,
            profileContext = UserApprovedProfileContext(languageCode = "en"),
            allowExternalAi = true,
            explicitUserConsentGranted = true,
            preferredProviderId = GEMINI_PROVIDER_ID,
        )
        val response = router.dispatch(req, isOnline = true).getOrThrow()
        assertTrue(response.fallbackTriggered)
        assertEquals("cuya_local_rules", response.providerId)
        val diagReason = router.recentDiagnostics().last().reasonCode
        assertTrue(diagReason.contains("401"))
        assertFalse(diagReason.contains(sensitiveKey))
        assertFalse(response.fallbackReason.orEmpty().contains(sensitiveKey))
    }
}
