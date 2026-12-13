package com.example.skills

import com.example.core.contracts.CUYA_CONTRACTS_SCHEMA_VERSION
import com.example.core.contracts.ContractValidationResult
import com.example.core.contracts.VersionedContract
import com.example.model.AppLanguage
import kotlinx.serialization.Serializable

@Serializable
enum class SkillProgressionTier {
    NOT_EXPOSED,
    EXPOSURE,
    PARTICIPATION,
    PRACTICE,
    DEMONSTRATED_COMPETENCE,
    MASTERY,
}

@Serializable
enum class SkillEvidenceKind {
    CONTENT_OPENED,
    QUIZ_COMPLETED,
    PRACTICAL_SIMULATION,
    EXPERIMENT_EVALUATED,
    SPACED_REVIEW_STRONG,
    PROJECT_MILESTONE_VERIFIED,
    SELF_ASSESSMENT,
}

@Serializable
data class SkillDefinition(
    override val schemaVersion: Int = CUYA_CONTRACTS_SCHEMA_VERSION,
    val skillId: String,
    val domainId: String,
    val titleId: String,
    val titleEn: String,
    val learningObjectives: List<String>,
    val assessmentCriteria: List<String>,
    val linkedTopicIds: List<String> = emptyList(),
) : VersionedContract {
    override fun validate(): ContractValidationResult {
        val issues = mutableListOf<String>()
        if (skillId.isBlank()) issues += "skillId must not be blank"
        if (domainId.isBlank()) issues += "domainId must not be blank"
        if (learningObjectives.isEmpty()) issues += "learningObjectives required"
        if (assessmentCriteria.isEmpty()) issues += "assessmentCriteria required"
        return ContractValidationResult(isValid = issues.isEmpty(), issues = issues)
    }
}

@Serializable
data class SkillEvidenceItem(
    val evidenceId: String,
    val skillId: String,
    val kind: SkillEvidenceKind,
    val scorePercent: Int? = null,
    val linkedEntityId: String = "",
    val recordedAtEpochMs: Long,
)

data class SkillAssessmentResult(
    val skillId: String,
    val tier: SkillProgressionTier,
    val evidenceCount: Int,
    val verifiedPracticeCount: Int,
    val strongReviewCount: Int,
    val selfAssessmentPercent: Int?,
    val reviewIntervalHintDays: Int?,
    val rationale: String,
)

/**
 * Evaluates skill progression strictly from verifiable activity evidence.
 * Guarantees reading/opening screens or self-rating alone never inflates mastery.
 */
object SkillAssessmentEvaluator {
    fun evaluate(
        definition: SkillDefinition,
        evidenceItems: List<SkillEvidenceItem>,
        selfAssessmentPercent: Int? = null,
    ): SkillAssessmentResult {
        val relevant = evidenceItems.filter { it.skillId == definition.skillId }
        val hasExposure = relevant.any { it.kind == SkillEvidenceKind.CONTENT_OPENED }
        val hasParticipation = relevant.any { it.kind == SkillEvidenceKind.QUIZ_COMPLETED }
        val practiceItems = relevant.filter {
            it.kind == SkillEvidenceKind.PRACTICAL_SIMULATION ||
                it.kind == SkillEvidenceKind.EXPERIMENT_EVALUATED
        }
        val strongReviews = relevant.count {
            it.kind == SkillEvidenceKind.SPACED_REVIEW_STRONG && (it.scorePercent ?: 0) >= 80
        }
        val verifiedMilestones = relevant.count { it.kind == SkillEvidenceKind.PROJECT_MILESTONE_VERIFIED }
        val highQuiz = relevant.any {
            it.kind == SkillEvidenceKind.QUIZ_COMPLETED && (it.scorePercent ?: 0) >= 80
        }

        val tier = when {
            relevant.isEmpty() && selfAssessmentPercent == null -> SkillProgressionTier.NOT_EXPOSED
            strongReviews >= 2 && practiceItems.isNotEmpty() -> SkillProgressionTier.MASTERY
            verifiedMilestones >= 1 && practiceItems.isNotEmpty() && highQuiz -> SkillProgressionTier.MASTERY
            practiceItems.isNotEmpty() && (highQuiz || strongReviews >= 1 || verifiedMilestones >= 1) ->
                SkillProgressionTier.DEMONSTRATED_COMPETENCE
            practiceItems.isNotEmpty() -> SkillProgressionTier.PRACTICE
            hasParticipation -> SkillProgressionTier.PARTICIPATION
            hasExposure || selfAssessmentPercent != null -> SkillProgressionTier.EXPOSURE
            else -> SkillProgressionTier.NOT_EXPOSED
        }

        val reviewHintDays = when (tier) {
            SkillProgressionTier.NOT_EXPOSED -> null
            SkillProgressionTier.EXPOSURE -> 1
            SkillProgressionTier.PARTICIPATION -> 2
            SkillProgressionTier.PRACTICE -> 4
            SkillProgressionTier.DEMONSTRATED_COMPETENCE -> 7
            SkillProgressionTier.MASTERY -> 14
        }

        val rationale = when (tier) {
            SkillProgressionTier.NOT_EXPOSED -> "No recorded skill evidence yet."
            SkillProgressionTier.EXPOSURE -> "Exposure or self-rating only; practice or quiz evidence required to advance."
            SkillProgressionTier.PARTICIPATION -> "Participated in knowledge check; practical application needed next."
            SkillProgressionTier.PRACTICE -> "Applied in simulation or experiment; verification/review strengthens competence."
            SkillProgressionTier.DEMONSTRATED_COMPETENCE -> "Demonstrated through real application and strong assessment."
            SkillProgressionTier.MASTERY -> "Sustained mastery backed by repeated strong recall and real-world application."
        }

        return SkillAssessmentResult(
            skillId = definition.skillId,
            tier = tier,
            evidenceCount = relevant.size,
            verifiedPracticeCount = practiceItems.size,
            strongReviewCount = strongReviews,
            selfAssessmentPercent = selfAssessmentPercent?.coerceIn(0, 100),
            reviewIntervalHintDays = reviewHintDays,
            rationale = rationale,
        )
    }
}

fun SkillProgressionTier.localizedLabel(language: AppLanguage): String = if (language == AppLanguage.ID) {
    when (this) {
        SkillProgressionTier.NOT_EXPOSED -> "Belum Terpapar"
        SkillProgressionTier.EXPOSURE -> "Paparan Awal"
        SkillProgressionTier.PARTICIPATION -> "Partisipasi Aktif"
        SkillProgressionTier.PRACTICE -> "Latihan Nyata"
        SkillProgressionTier.DEMONSTRATED_COMPETENCE -> "Kompetensi Terbukti"
        SkillProgressionTier.MASTERY -> "Penguasaan Berkelanjutan"
    }
} else {
    when (this) {
        SkillProgressionTier.NOT_EXPOSED -> "Not Exposed"
        SkillProgressionTier.EXPOSURE -> "Initial Exposure"
        SkillProgressionTier.PARTICIPATION -> "Active Participation"
        SkillProgressionTier.PRACTICE -> "Practical Trial"
        SkillProgressionTier.DEMONSTRATED_COMPETENCE -> "Demonstrated Competence"
        SkillProgressionTier.MASTERY -> "Sustained Mastery"
    }
}

fun SkillAssessmentResult.localizedRationale(language: AppLanguage): String = if (language == AppLanguage.ID) {
    when (tier) {
        SkillProgressionTier.NOT_EXPOSED -> "Belum ada bukti keterampilan yang tercatat."
        SkillProgressionTier.EXPOSURE -> "Baru paparan awal atau nilai mandiri; butuh latihan atau kuis untuk naik tingkat."
        SkillProgressionTier.PARTICIPATION -> "Sudah mengikuti cek nalar; langkah berikut adalah praktik atau simulasi nyata."
        SkillProgressionTier.PRACTICE -> "Sudah diterapkan dalam simulasi/eksperimen; ulasan terjadwal memperkuat kompetensi."
        SkillProgressionTier.DEMONSTRATED_COMPETENCE -> "Terbukti melalui penerapan nyata dan hasil evaluasi yang kuat."
        SkillProgressionTier.MASTERY -> "Penguasaan konsisten yang didukung ingatan kuat dan penerapan berulang."
    }
} else {
    rationale
}
