package com.example.core

import com.example.core.architecture.CuyaModuleLayer
import com.example.core.architecture.DependencyViolationReason
import com.example.core.architecture.ExpansionModuleDescriptor
import com.example.core.architecture.ExpansionModuleRegistry
import com.example.core.architecture.ModuleDependencyPolicy
import com.example.core.contracts.CompatibleConfigValueType
import com.example.core.contracts.ContractSchemaRegistry
import com.example.core.contracts.DomainEventCategory
import com.example.core.contracts.DomainEventEnvelope
import com.example.core.contracts.EpistemicStatus
import com.example.core.contracts.EvidenceQualityTier
import com.example.core.contracts.EvidenceRecord
import com.example.core.contracts.EvidenceType
import com.example.core.contracts.FeatureConfigEntry
import com.example.core.contracts.PersistenceClass
import com.example.core.contracts.ProvenanceValidator
import com.example.core.contracts.UserApprovedProfileContext
import com.example.core.contracts.VerificationState
import com.example.core.contracts.toEvidenceRecord
import com.example.model.LearningReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreFoundationsTest {

    @Test
    fun foundation1_dependencyPolicyIsAcyclicAndRejectsForbiddenEdges() {
        assertTrue(ModuleDependencyPolicy.validateEdges(emptyList()).isEmpty())
        assertTrue(ModuleDependencyPolicy.isAllowed(CuyaModuleLayer.INTELLIGENCE, CuyaModuleLayer.CORE_CONTRACTS))
        assertFalse(ModuleDependencyPolicy.isAllowed(CuyaModuleLayer.CORE_CONTRACTS, CuyaModuleLayer.UI_PRESENTATION))
        assertFalse(ModuleDependencyPolicy.isAllowed(CuyaModuleLayer.DOMAIN, CuyaModuleLayer.UI_PRESENTATION))

        val violations = ModuleDependencyPolicy.validateEdges(
            listOf(
                CuyaModuleLayer.CORE_CONTRACTS to CuyaModuleLayer.CORE_CONTRACTS,
                CuyaModuleLayer.DOMAIN to CuyaModuleLayer.INTEGRATIONS,
            ),
        )
        assertEquals(2, violations.size)
        assertEquals(DependencyViolationReason.SELF_DEPENDENCY, violations[0].reason)
        assertEquals(DependencyViolationReason.FORBIDDEN_DIRECTION, violations[1].reason)
    }

    @Test
    fun foundation1_expansionModuleRegistryChecksCompatibilityConsentAndOfflineFallback() {
        val registry = ExpansionModuleRegistry()
        val ok = registry.register(
            ExpansionModuleDescriptor(
                moduleId = "research_lab",
                titleId = "Lab Riset",
                titleEn = "Research Lab",
                ownerLayer = CuyaModuleLayer.OPTIONAL_EXPANSION,
                minAppVersionCode = 1,
                requiresNetwork = true,
                requiresExplicitConsent = true,
                offlineFallbackAvailable = false,
            ),
        )
        assertTrue(ok.isSuccess)

        val noConsent = registry.evaluateAvailability(
            moduleId = "research_lab",
            appVersionCode = 1,
            enabledModuleIds = setOf("research_lab"),
            isOnline = true,
            grantedConsentModules = emptySet(),
        )!!
        assertFalse(noConsent.isAvailableNow)

        val available = registry.evaluateAvailability(
            moduleId = "research_lab",
            appVersionCode = 1,
            enabledModuleIds = setOf("research_lab"),
            isOnline = true,
            grantedConsentModules = setOf("research_lab"),
        )!!
        assertTrue(available.isAvailableNow)

        val badLayer = registry.register(
            ExpansionModuleDescriptor(
                moduleId = "bad_mod",
                titleId = "Bad",
                titleEn = "Bad",
                ownerLayer = CuyaModuleLayer.DOMAIN,
                dependencies = setOf(CuyaModuleLayer.UI_PRESENTATION),
            ),
        )
        assertTrue(badLayer.isFailure)
    }

    @Test
    fun foundation3_domainContractsValidateSchemasRedactionAndConfigBounds() {
        assertTrue(ContractSchemaRegistry.isSchemaSupported(1))
        assertFalse(ContractSchemaRegistry.isSchemaSupported(99))

        val unsafeContext = UserApprovedProfileContext(
            languageCode = "fr",
            approvedPersonalNotesIncluded = false,
            redactedSummaryNote = "private note leaked",
            dailyGoalMinutes = 0,
        )
        assertFalse(unsafeContext.validate().isValid)

        val sanitized = unsafeContext.sanitized()
        assertEquals("id", sanitized.languageCode)
        assertEquals("", sanitized.redactedSummaryNote)
        assertTrue(sanitized.validate().isValid)

        val badEvent = DomainEventEnvelope(
            eventId = "",
            category = DomainEventCategory.LEARNING,
            eventType = "TEST",
            sourceModule = "core",
            persistenceClass = PersistenceClass.TRANSIENT_SESSION_STATE,
            timestampEpochMs = -5L,
        )
        assertFalse(badEvent.validate().isValid)

        val config = FeatureConfigEntry(
            key = "enable_world_bridge",
            valueType = CompatibleConfigValueType.BOOLEAN,
            rawValue = "true",
            minAppVersionCode = 1,
            maxAppVersionCode = 3,
        )
        assertTrue(config.validate().isValid)
        assertTrue(config.isCompatibleWithApp(2))
        assertFalse(config.isCompatibleWithApp(4))
    }

    @Test
    fun foundation4_evidenceProvenanceRejectsFabricatedAndHttpSourcesAndBridgesReferences() {
        val httpEvidence = EvidenceRecord(
            id = "ev_1",
            title = "Claim",
            sourceName = "Unknown Blog",
            url = "http://insecure.example.com",
            evidenceType = EvidenceType.UNVERIFIED_CLAIM,
            epistemicStatus = EpistemicStatus.ASSUMPTION,
            verificationState = VerificationState.VERIFIED,
            license = "Unknown",
        )
        val validation = ProvenanceValidator.validate(httpEvidence)
        assertFalse(validation.isValid)
        assertTrue(validation.issues.any { it.contains("https://") })
        assertTrue(validation.issues.any { it.contains("UNVERIFIED_CLAIM") })

        val paywalledRef = LearningReference(
            title = "Judgment under Uncertainty",
            source = "Science (AAAS)",
            license = "Academic Reference (DOI verified; full text paywalled)",
            url = "https://doi.org/10.1126/science.185.4157.1124",
        )
        val bridged = paywalledRef.toEvidenceRecord("ref_td02_1", lastVerifiedAtEpochMs = 1_760_000_000_000L)
        assertEquals(VerificationState.METADATA_ONLY_PAYWALLED, bridged.verificationState)
        assertEquals(EvidenceQualityTier.MODERATE, bridged.qualityTier)
        assertTrue(bridged.validate().isValid)
    }
}
