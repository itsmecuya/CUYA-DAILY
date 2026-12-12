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
}
