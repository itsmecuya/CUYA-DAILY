package com.example.core.contracts

import com.example.model.LearningReference
import kotlinx.serialization.Serializable

const val EVIDENCE_SCHEMA_VERSION = 1

@Serializable
enum class EpistemicStatus {
    FACT,
    INTERPRETATION,
    ASSUMPTION,
    AI_SYNTHESIS,
    PRACTICAL_GUIDANCE,
}

@Serializable
enum class EvidenceType {
    PRIMARY_STUDY,
    INSTITUTIONAL_GUIDE,
    OPEN_TEXTBOOK,
    REFERENCE_ENCYCLOPEDIA,
    CURATED_SYNTHESIS,
    USER_OBSERVATION,
    LOCAL_METRIC,
    UNVERIFIED_CLAIM,
}

@Serializable
enum class EvidenceQualityTier {
    HIGH,
    MODERATE,
    LIMITED,
    UNVERIFIED,
}

@Serializable
enum class VerificationState {
    VERIFIED,
    METADATA_ONLY_PAYWALLED,
    PENDING_CHECK,
    UNVERIFIED,
    RETRACTED_OR_DISPUTED,
}

/**
 * Shared provenance and trust object reusable across lessons, Open Knowledge,
 * AI reasoning responses, simulations, and future fact-checking modules.
 */
@Serializable
data class EvidenceRecord(
    override val schemaVersion: Int = EVIDENCE_SCHEMA_VERSION,
    val id: String,
    val title: String,
    val sourceName: String,
    val publisher: String = "",
    val author: String = "",
    val url: String? = null,
    val publishedDateIso: String = "",
    val retrievedAtEpochMs: Long? = null,
    val lastVerifiedAtEpochMs: Long? = null,
    val evidenceType: EvidenceType,
    val epistemicStatus: EpistemicStatus,
    val qualityTier: EvidenceQualityTier = EvidenceQualityTier.MODERATE,
    val verificationState: VerificationState = VerificationState.PENDING_CHECK,
    val license: String,
    val attribution: String = "",
    val limitations: String = "",
) : VersionedContract {
    override fun validate(): ContractValidationResult = ProvenanceValidator.validate(this)
}

object ProvenanceValidator {
    fun validate(record: EvidenceRecord): ContractValidationResult {
        val issues = mutableListOf<String>()
        if (!ContractSchemaRegistry.isSchemaSupported(record.schemaVersion, 1, EVIDENCE_SCHEMA_VERSION)) {
            issues += "Unsupported EvidenceRecord schemaVersion=${record.schemaVersion}"
        }
        if (record.id.isBlank()) issues += "Evidence id must not be blank"
        if (record.title.isBlank()) issues += "Evidence title must not be blank"
        if (record.sourceName.isBlank()) issues += "Evidence sourceName must not be blank"
        if (record.license.isBlank()) issues += "Evidence license must not be blank"
        val cleanUrl = record.url?.trim()
        if (!cleanUrl.isNullOrEmpty() && !cleanUrl.startsWith("https://", ignoreCase = true)) {
            issues += "Evidence url must use https:// when provided (got $cleanUrl)"
        }
        if (record.retrievedAtEpochMs != null && record.retrievedAtEpochMs < 0L) {
            issues += "retrievedAtEpochMs must be non-negative"
        }
        if (record.lastVerifiedAtEpochMs != null && record.lastVerifiedAtEpochMs < 0L) {
            issues += "lastVerifiedAtEpochMs must be non-negative"
        }
        if (record.epistemicStatus == EpistemicStatus.AI_SYNTHESIS &&
            record.verificationState == VerificationState.VERIFIED &&
            record.limitations.isBlank()
        ) {
            issues += "AI_SYNTHESIS verified records must declare limitations explicitly"
        }
        if (record.verificationState == VerificationState.METADATA_ONLY_PAYWALLED &&
            !record.license.contains("paywall", ignoreCase = true) &&
            record.limitations.isBlank()
        ) {
            issues += "Paywalled evidence must disclose access limitation in license or limitations"
        }
        if (record.verificationState == VerificationState.VERIFIED &&
            record.evidenceType == EvidenceType.UNVERIFIED_CLAIM
        ) {
            issues += "UNVERIFIED_CLAIM cannot be marked VERIFIED"
        }
        return ContractValidationResult(isValid = issues.isEmpty(), issues = issues)
    }
}

fun LearningReference.toEvidenceRecord(
    id: String,
    lastVerifiedAtEpochMs: Long? = null,
): EvidenceRecord {
    val isPaywalled = license.contains("paywall", ignoreCase = true)
    return EvidenceRecord(
        id = id,
        title = title,
        sourceName = source,
        publisher = source,
        url = url,
        lastVerifiedAtEpochMs = lastVerifiedAtEpochMs,
        evidenceType = when {
            isPaywalled -> EvidenceType.PRIMARY_STUDY
            source.contains("OpenStax", ignoreCase = true) -> EvidenceType.OPEN_TEXTBOOK
            source.contains("Wikipedia", ignoreCase = true) -> EvidenceType.REFERENCE_ENCYCLOPEDIA
            else -> EvidenceType.INSTITUTIONAL_GUIDE
        },
        epistemicStatus = EpistemicStatus.FACT,
        qualityTier = if (isPaywalled) EvidenceQualityTier.MODERATE else EvidenceQualityTier.HIGH,
        verificationState = if (isPaywalled) {
            VerificationState.METADATA_ONLY_PAYWALLED
        } else {
            VerificationState.VERIFIED
        },
        license = license,
        attribution = "$title — $source",
        limitations = if (isPaywalled) {
            "DOI metadata verified; full text may require institutional subscription."
        } else {
            ""
        },
    )
}
