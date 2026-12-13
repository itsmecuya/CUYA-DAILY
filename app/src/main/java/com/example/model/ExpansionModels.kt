package com.example.model

import kotlinx.serialization.Serializable

@Serializable
enum class CalibrationOutcomeStatus {
    PENDING,
    OCCURRED,
    DID_NOT_OCCUR,
    PARTIAL,
    AMBIGUOUS_SKIPPED,
}

@Serializable
data class VaultNoteRecord(
    val id: String,
    val title: String,
    val body: String,
    val domainId: String = "thinking_decision_making",
    val tags: List<String> = emptyList(),
    val linkedTopicIds: List<String> = emptyList(),
    val linkedCaseId: String? = null,
    val createdAtEpochMs: Long = 0L,
    val updatedAtEpochMs: Long = 0L,
)

@Serializable
data class DecisionCalibrationEntry(
    val id: String,
    val domainId: String = "thinking_decision_making",
    val title: String,
    val predictionStatement: String,
    val confidencePercent: Int = 70,
    val reasoning: String = "",
    val assumptions: String = "",
    val expectedOutcome: String = "",
    val linkedScenarioId: String? = null,
    val linkedTopicId: String? = null,
    val outcomeStatus: CalibrationOutcomeStatus = CalibrationOutcomeStatus.PENDING,
    val actualOutcomeNote: String = "",
    val createdAtEpochMs: Long = 0L,
    val resolvedAtEpochMs: Long? = null,
)

@Serializable
data class GroupLearningSession(
    val id: String,
    val title: String,
    val domainId: String = "life_personal_development",
    val topicId: String? = null,
    val promptQuestion: String,
    val participants: List<String> = emptyList(),
    val notesByParticipant: Map<String, String> = emptyMap(),
    val explicitShareConsentGranted: Boolean = false,
    val createdAtEpochMs: Long = 0L,
)

@Serializable
data class CreatorPackDraft(
    val id: String,
    val domainId: String = "digital_intelligence",
    val titleId: String,
    val titleEn: String,
    val summaryId: String,
    val summaryEn: String,
    val takeawaysId: List<String> = emptyList(),
    val takeawaysEn: List<String> = emptyList(),
    val sourceTitle: String = "",
    val sourceUrl: String = "",
    val license: String = "CC BY 4.0",
    val createdAtEpochMs: Long = 0L,
    val updatedAtEpochMs: Long = 0L,
)

@Serializable
data class IntelligenceBenchmarkSnapshot(
    val id: String,
    val recordedAtEpochMs: Long = 0L,
    val completedTopicsCount: Int = 0,
    val retainedOrMasteredCount: Int = 0,
    val competenceSkillCount: Int = 0,
    val evaluatedExperimentsCount: Int = 0,
    val calibrationBrierScore: Double? = null,
    val resolvedCalibrationsCount: Int = 0,
    val actionFollowThroughPercent: Int = 0,
)

@Serializable
data class StoredSimulationStepRecord(
    val nodeId: String,
    val chosenOptionId: String,
    val consequenceSummary: String,
    val timestampEpochMs: Long = 0L,
)

@Serializable
data class StoredSimulationRecord(
    val simulationId: String,
    val domainTypeKey: String,
    val currentNodeId: String? = null,
    val variables: Map<String, Double> = emptyMap(),
    val constraintViolations: List<String> = emptyList(),
    val steps: List<StoredSimulationStepRecord> = emptyList(),
    val isCompleted: Boolean = false,
    val reflectionNote: String = "",
    val updatedAtEpochMs: Long = 0L,
)

@Serializable
data class StoredProjectMilestoneRecord(
    val milestoneId: String,
    val title: String,
    val targetSkillIds: List<String> = emptyList(),
)

@Serializable
data class StoredProjectTaskRecord(
    val taskId: String,
    val milestoneId: String,
    val title: String,
    val dependsOnTaskIds: List<String> = emptyList(),
    val dueAtEpochMs: Long? = null,
    val statusKey: String = "TODO",
    val obstacleNote: String = "",
    val outcomeNote: String = "",
    val externalChannelKey: String = "NONE",
    val requiresExplicitUserConfirmation: Boolean = true,
)

@Serializable
data class StoredProjectRecord(
    val projectId: String,
    val goalTitle: String,
    val domainId: String,
    val linkedTopicIds: List<String> = emptyList(),
    val deadlineEpochMs: Long? = null,
    val milestones: List<StoredProjectMilestoneRecord> = emptyList(),
    val tasks: List<StoredProjectTaskRecord> = emptyList(),
    val reflectionNote: String = "",
    val createdAtEpochMs: Long = 0L,
    val updatedAtEpochMs: Long = 0L,
)

@Serializable
data class StoredDomainEventRecord(
    val eventId: String,
    val categoryKey: String,
    val eventType: String,
    val sourceModule: String,
    val summary: String = "",
    val relatedEntityIds: List<String> = emptyList(),
    val timestampEpochMs: Long = 0L,
)
