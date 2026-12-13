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
enum class ProviderCostTier {
    RP0_OFFLINE_FREE,
    FREE_TIER_WITH_QUOTA_RISK,
    USER_OR_OWNER_BILLING_RISK,
}

@Serializable
data class ModelCapabilitySpec(
    val modelId: String,
    val displayName: String,
    val providerId: String,
    val contextWindowTokens: Int,
    val maxOutputTokens: Int,
    val supportsStructuredJson: Boolean,
    val costTier: ProviderCostTier,
    val latencyClass: String,
)

object ModelCapabilityRegistry {
    val models: List<ModelCapabilitySpec> = listOf(
        ModelCapabilitySpec(
            modelId = "deterministic-rules-v1",
            displayName = "CUYA Deterministic Rules Engine v1",
            providerId = "cuya_local_rules",
            contextWindowTokens = 4096,
            maxOutputTokens = 1024,
            supportsStructuredJson = true,
            costTier = ProviderCostTier.RP0_OFFLINE_FREE,
            latencyClass = "INSTANT_LOCAL",
        ),
        ModelCapabilitySpec(
            modelId = "gemini-2.5-flash",
            displayName = "Gemini 2.5 Flash (Official API)",
            providerId = "gemini_official",
            contextWindowTokens = 8192,
            maxOutputTokens = 1024,
            supportsStructuredJson = true,
            costTier = ProviderCostTier.FREE_TIER_WITH_QUOTA_RISK,
            latencyClass = "CLOUD_FAST",
        ),
        ModelCapabilitySpec(
            modelId = "gemini-2.5-flash-lite",
            displayName = "Gemini 2.5 Flash-Lite (Official API)",
            providerId = "gemini_official",
            contextWindowTokens = 8192,
            maxOutputTokens = 768,
            supportsStructuredJson = true,
            costTier = ProviderCostTier.FREE_TIER_WITH_QUOTA_RISK,
            latencyClass = "CLOUD_LOW_LATENCY",
        ),
        ModelCapabilitySpec(
            modelId = "gpt-4o-mini",
            displayName = "OpenAI-Compatible Standard Slot",
            providerId = "external_official_provider",
            contextWindowTokens = 8192,
            maxOutputTokens = 768,
            supportsStructuredJson = true,
            costTier = ProviderCostTier.USER_OR_OWNER_BILLING_RISK,
            latencyClass = "CLOUD_STANDARD",
        ),
    )

    fun modelsForProvider(providerId: String): List<ModelCapabilitySpec> =
        models.filter { it.providerId == providerId }

    fun findModel(providerId: String, modelId: String?): ModelCapabilitySpec? {
        val clean = modelId?.trim().orEmpty()
        if (clean.isNotEmpty()) {
            models.find { it.providerId == providerId && it.modelId == clean }?.let { return it }
        }
        return models.firstOrNull { it.providerId == providerId }
    }
}

@Serializable
data class ContextMinimizationReport(
    val includedFields: List<String> = emptyList(),
    val excludedFields: List<String> = emptyList(),
    val approvedNotesIncluded: Boolean = false,
    val estimatedPromptTokens: Int = 0,
    val tokenBudgetLimit: Int = 2048,
    val truncated: Boolean = false,
)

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
    val allowPersonalNotesSummary: Boolean = false,
    val requestedModelId: String? = null,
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
    val minimizationReport: ContextMinimizationReport? = null,
    val modelIdUsed: String = "",
    val fallbackReason: String? = null,
    val latencyMs: Long = 0L,
) : VersionedContract {
    override fun validate(): ContractValidationResult {
        val issues = mutableListOf<String>()
        if (requestId.isBlank()) issues += "requestId must not be blank"
        if (headline.isBlank()) issues += "headline must not be blank"
        if (answerText.isBlank()) issues += "answerText must not be blank"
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
    suspend fun evaluateAvailability(nowEpochMs: Long = System.currentTimeMillis()): ProviderAvailabilityState =
        descriptor.availabilityState

    suspend fun currentDescriptor(nowEpochMs: Long = System.currentTimeMillis()): AiProviderDescriptor =
        descriptor.copy(availabilityState = evaluateAvailability(nowEpochMs))

    suspend fun reason(request: ReasoningRequest): Result<ReasoningResponse>
}
