package com.example.intelligence

import com.example.core.contracts.CUYA_CONTRACTS_SCHEMA_VERSION
import com.example.core.contracts.ContractValidationResult
import com.example.core.contracts.EpistemicStatus
import com.example.core.contracts.EvidenceRecord
import com.example.core.contracts.UserApprovedProfileContext
import com.example.core.contracts.VersionedContract
import com.example.model.AppLanguage
import kotlinx.serialization.Serializable

@Serializable
enum class IntelligenceProviderKind {
    LOCAL_RULE_BASED,
    ON_DEVICE_MODEL,
    GEMINI_API,
    EXTERNAL_OFFICIAL_PROVIDER,
}

@Serializable
enum class ProviderAuthMethod {
    NONE_REQUIRED,
    OFFICIAL_USER_API_KEY,
    OFFICIAL_OAUTH_GRANT,
    SERVER_MEDIATED_TOKEN,
}

@Serializable
enum class ProviderAvailabilityState {
    READY,
    REQUIRES_SEPARATE_AUTHORIZATION,
    CONSENT_REQUIRED,
    NETWORK_REQUIRED,
    NOT_CONFIGURED,
    UNSUPPORTED_IN_BUILD,
}

@Serializable
data class AiProviderDescriptor(
    override val schemaVersion: Int = CUYA_CONTRACTS_SCHEMA_VERSION,
    val providerId: String,
    val displayName: String,
    val kind: IntelligenceProviderKind,
    val authMethod: ProviderAuthMethod,
    val requiresSeparateProviderAuth: Boolean,
    val requiresUserConsent: Boolean,
    val requiredScopes: List<String> = emptyList(),
    val availableModels: List<String> = emptyList(),
    val quotaNote: String,
    val usageLimits: String,
    val pricingDisclosure: String,
    val dataRetentionPolicy: String,
    val revocationMethod: String,
    val availabilityState: ProviderAvailabilityState,
    val supportsOffline: Boolean,
) : VersionedContract {
    override fun validate(): ContractValidationResult {
        val issues = mutableListOf<String>()
        if (providerId.isBlank()) issues += "providerId must not be blank"
        if (displayName.isBlank()) issues += "displayName must not be blank"
        if (quotaNote.isBlank()) issues += "quotaNote must not be blank"
        if (pricingDisclosure.isBlank()) issues += "pricingDisclosure must not be blank"
        if (revocationMethod.isBlank()) issues += "revocationMethod must not be blank"
        if (kind != IntelligenceProviderKind.LOCAL_RULE_BASED &&
            kind != IntelligenceProviderKind.ON_DEVICE_MODEL &&
            !requiresSeparateProviderAuth
        ) {
            issues += "Cloud AI providers must declare requiresSeparateProviderAuth = true"
        }
        return ContractValidationResult(isValid = issues.isEmpty(), issues = issues)
    }
}

@Serializable
enum class IntelligenceTaskKind {
    CROSS_DOMAIN_SYNTHESIS,
    DECISION_TRADEOFF_ASSIST,
    EVIDENCE_CHECK,
    MENTOR_REFLECTION_PROMPT,
    RESEARCH_QUESTION_FRAME,
    SKILL_NEXT_STEP,
}

@Serializable
enum class UncertaintyLevel {
    HIGH_CONFIDENCE_LOCAL_FACT,
    MODERATE_HEURISTIC,
    HIGH_UNCERTAINTY_EXPLORATORY,
}

data class ReasoningRequest(
    val requestId: String,
    val taskKind: IntelligenceTaskKind,
    val query: String,
    val language: AppLanguage,
    val profileContext: UserApprovedProfileContext = UserApprovedProfileContext(),
    val knowledgeContext: List<EvidenceRecord> = emptyList(),
    val allowExternalAi: Boolean = false,
    val explicitUserConsentGranted: Boolean = false,
    val preferredProviderId: String? = null,
)

@Serializable
data class ReasoningResponse(
    override val schemaVersion: Int = CUYA_CONTRACTS_SCHEMA_VERSION,
    val requestId: String,
    val providerId: String,
    val providerKind: IntelligenceProviderKind,
    val isGenerativeAi: Boolean,
    val headline: String,
    val answerText: String,
    val epistemicStatus: EpistemicStatus,
    val uncertainty: UncertaintyLevel,
    val uncertaintyReason: String,
    val evidenceUsed: List<EvidenceRecord> = emptyList(),
    val recommendedNextAction: String? = null,
    val limitations: String,
    val fallbackTriggered: Boolean = false,
) : VersionedContract {
    override fun validate(): ContractValidationResult {
        val issues = mutableListOf<String>()
        if (requestId.isBlank()) issues += "requestId must not be blank"
        if (providerKind == IntelligenceProviderKind.LOCAL_RULE_BASED && isGenerativeAi) {
            issues += "Rule-based provider output must set isGenerativeAi = false"
        }
        if (isGenerativeAi && epistemicStatus != EpistemicStatus.AI_SYNTHESIS) {
            issues += "Generative AI responses must carry EpistemicStatus.AI_SYNTHESIS"
        }
        if (limitations.isBlank()) issues += "ReasoningResponse must disclose limitations"
        return ContractValidationResult(isValid = issues.isEmpty(), issues = issues)
    }
}

interface CuyaIntelligenceProvider {
    val descriptor: AiProviderDescriptor
    fun supports(taskKind: IntelligenceTaskKind): Boolean
    suspend fun reason(request: ReasoningRequest): Result<ReasoningResponse>
}
