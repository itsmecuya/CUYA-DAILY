package com.example.model

import kotlinx.serialization.Serializable

@Serializable
enum class AppLanguage(val code: String) {
    ID("id"),
    EN("en"),
}

@Serializable
enum class ThemeMode {
    LIGHT,
    DARK,
    SYSTEM,
}

@Serializable
enum class GrowthPillar {
    DISCOVER,
    THINK,
    DECIDE,
    DO,
    GROW,
}

enum class MissionTargetAction {
    OPEN_DISCOVERY,
    OPEN_THINK_CHALLENGE,
    OPEN_DECISION_LAB,
    OPEN_MICRO_EXPERIMENT,
    OPEN_REFLECTION,
}

enum class LessonStage {
    LEARN,
    QUIZ,
    DECISION_LAB,
    REFLECT,
}

enum class ChallengeFocus {
    ALL,
    THINK,
    DECIDE,
    DO,
}

enum class AchievementId {
    FIRST_SPARK,
    QUIZ_SHARPSHOOTER,
    DECISION_EXPLORER,
    STREAK_RHYTHM,
    CROSS_PILLAR,
    CORE_MASTER,
}

@Serializable
enum class LearningActivityType {
    LESSON_STARTED,
    LESSON_COMPLETED,
    QUIZ_COMPLETED,
    DECISION_LAB_COMPLETED,
    REFLECTION_SAVED,
    REVIEW_COMPLETED,
}

@Serializable
enum class ReviewConfidence {
    UNSURE,
    STEADY,
    CONFIDENT,
}

@Serializable
enum class ReviewOutcome {
    NEEDS_REINFORCEMENT,
    RECALLED_HESITANT,
    RECALLED_STRONG,
}

enum class MasteryStage {
    NOT_STARTED,
    LEARNING,
    RETAINED,
    MASTERED,
}

object PrefLimits {
    const val MIN_FONT_SCALE = 0.85f
    const val MAX_FONT_SCALE = 1.4f
    const val DEFAULT_DAILY_GOAL_MINUTES = 5
    val SUPPORTED_DAILY_GOALS = listOf(5, 10, 15)
}

@Serializable
data class LocalizedCategoryText(
    val title: String,
    val subtitle: String,
)

@Serializable
data class CategoryMeta(
    val id: String,
    val sortOrder: Int,
    val iconKey: String,
    val accentHex: String,
    val localizations: Map<String, LocalizedCategoryText>,
)

data class CategorySummary(
    val id: String,
    val sortOrder: Int,
    val iconKey: String,
    val accentHex: String,
    val title: String,
    val subtitle: String,
    val totalLessons: Int,
    val completedLessons: Int,
)

@Serializable
data class ConceptSection(
    val heading: String,
    val body: String,
    val practicalExample: String? = null,
)

@Serializable
data class LearningReference(
    val title: String,
    val source: String,
    val license: String,
    val url: String? = null,
)

@Serializable
data class DecisionOption(
    val id: String,
    val label: String,
    val rationaleAnalysis: String,
    val likelyConsequences: String,
    val alternativePerspective: String,
    val cognitiveBiases: List<String> = emptyList(),
)

@Serializable
data class LessonLocalization(
    val title: String,
    val summaryIntro: String,
    val learningObjective: String = "",
    val whyItMatters: String = "",
    val commonMisconception: String = "",
    val conceptSections: List<ConceptSection> = emptyList(),
    val keyTakeaways: List<String> = emptyList(),
    val references: List<LearningReference> = emptyList(),
    val reflectionPrompt: String = "",
)

@Serializable
data class QuizQuestionModel(
    val id: String,
    val orderIndex: Int = 0,
    val questionText: String,
    val options: List<String> = emptyList(),
    val correctOptionIndex: Int = 0,
    val explanationText: String = "",
)

@Serializable
data class DecisionScenarioModel(
    val id: String,
    val title: String,
    val contextPrompt: String,
    val reflectionQuestion: String,
    val options: List<DecisionOption> = emptyList(),
)

@Serializable
data class LessonRecord(
    val id: String,
    val categoryId: String,
    val orderIndex: Int = 0,
    val estimatedMinutes: Int = 5,
    val localizations: Map<String, LessonLocalization>,
    val quizQuestions: Map<String, List<QuizQuestionModel>> = emptyMap(),
    val decisionScenario: Map<String, DecisionScenarioModel> = emptyMap(),
)

@Serializable
data class RemoteContentProvenance(
    val packId: String,
    val packVersion: Int,
    val sourceName: String = "",
    val license: String = "",
    val attribution: String = "",
    val updatedDate: String = "",
)

data class LessonSummary(
    val id: String,
    val categoryId: String,
    val categoryTitle: String,
    val title: String,
    val summaryIntro: String,
    val estimatedMinutes: Int,
    val isCompleted: Boolean,
    val isBookmarked: Boolean,
    val bestQuizScore: Int?,
    val totalQuizQuestions: Int,
    val isDecisionLabCompleted: Boolean,
    val isRemoteContent: Boolean = false,
    val sourcePackLabel: String? = null,
)

data class LessonDetailModel(
    val id: String,
    val categoryId: String,
    val categoryTitle: String,
    val language: AppLanguage,
    val title: String,
    val summaryIntro: String,
    val learningObjective: String = "",
    val whyItMatters: String = "",
    val commonMisconception: String = "",
    val estimatedMinutes: Int,
    val conceptSections: List<ConceptSection>,
    val keyTakeaways: List<String>,
    val references: List<LearningReference>,
    val reflectionPrompt: String,
    val quizQuestions: List<QuizQuestionModel>,
    val decisionScenario: DecisionScenarioModel?,
    val isCompleted: Boolean,
    val isBookmarked: Boolean,
    val bestQuizScore: Int?,
    val selectedDecisionOptionId: String?,
    val decisionDrivers: List<String>,
    val decisionReasoningNote: String,
    val reflectionNote: String?,
    val remoteProvenance: RemoteContentProvenance? = null,
)

data class ReflectionEntry(
    val lessonId: String,
    val lessonTitle: String,
    val categoryId: String,
    val categoryTitle: String,
    val note: String,
    val updatedAtEpochMs: Long,
)

@Serializable
data class LearningHistoryItem(
    val id: Long,
    val lessonId: String,
    val lessonTitle: String,
    val activityType: LearningActivityType,
    val summaryLabel: String,
    val scoreValue: Int? = null,
    val createdAtEpochMs: Long,
)

data class DailyInsightModel(
    val lessonId: String,
    val categoryId: String,
    val categoryTitle: String,
    val lessonTitle: String,
    val insightText: String,
    val practicalTip: String? = null,
)

data class WeeklyActivityDay(
    val dayShortLabel: String,
    val dayOfMonthLabel: String,
    val activityCount: Int,
    val isToday: Boolean,
)

data class LearningStreakSummary(
    val currentStreakDays: Int,
    val longestStreakDays: Int,
    val activeDaysCount: Int,
    val isActiveToday: Boolean,
    val todayActivityCount: Int,
    val weeklyDays: List<WeeklyActivityDay>,
)

data class AchievementMilestone(
    val id: AchievementId,
    val currentProgress: Int,
    val targetProgress: Int,
    val isUnlocked: Boolean,
)

data class LearnerRank(
    val level: Int,
    val completedCount: Int,
    val nextTargetCount: Int,
)

data class DailyGrowthMission(
    val id: String,
    val pillar: GrowthPillar,
    val linkedLessonId: String,
    val categoryId: String,
    val categoryTitle: String,
    val title: String,
    val purpose: String,
    val estimatedMinutes: Int,
    val ctaLabel: String,
    val targetAction: MissionTargetAction,
    val isCompleted: Boolean,
)

@Serializable
data class VisualDiscoveryHighlight(
    val id: String,
    val lessonId: String,
    val categoryId: String,
    val categoryTitle: String,
    val badgeLabel: String,
    val headline: String,
    val coreInsight: String,
    val visualCueTitle: String,
    val visualCueMetric: String,
    val interactiveRevealPrompt: String,
    val practicalTakeaway: String,
)

@Serializable
data class TopicComparisonSpec(
    val title: String,
    val instinctTitle: String,
    val instinctPoint: String,
    val intentionalTitle: String,
    val intentionalPoint: String,
)

@Serializable
data class MicroExperimentSpec(
    val id: String,
    val lessonId: String,
    val categoryId: String,
    val title: String,
    val context: String,
    val actionSteps: List<String> = emptyList(),
    val estimatedMinutes: Int = 3,
    val reflectionPrompt: String = "",
)

@Serializable
data class ThinkExerciseSpec(
    val id: String,
    val lessonId: String,
    val categoryId: String,
    val kind: String,
    val title: String,
    val context: String,
    val prompt: String,
    val promptsOrOptions: List<String> = emptyList(),
    val idealInsight: String,
    val estimatedMinutes: Int = 2,
)

@Serializable
data class GrowthCatalogBundle(
    val comparisons: Map<String, Map<String, TopicComparisonSpec>> = emptyMap(),
    val microExperiments: Map<String, List<MicroExperimentSpec>> = emptyMap(),
    val thinkExercises: Map<String, List<ThinkExerciseSpec>> = emptyMap(),
    val visualDiscoveries: Map<String, List<VisualDiscoveryHighlight>> = emptyMap(),
)

@Serializable
data class GrowthActionRecord(
    val actionId: String,
    val pillar: GrowthPillar,
    val lessonId: String,
    val timestampEpochMs: Long,
    val note: String = "",
)

data class HeatmapDayCell(
    val dayOffsetFromToday: Int,
    val activityCount: Int,
    val isToday: Boolean,
)

@Serializable
data class UserProgressRecord(
    val isCompleted: Boolean = false,
    val bestQuizScore: Int? = null,
    val selectedDecisionOptionId: String? = null,
    val decisionDrivers: List<String> = emptyList(),
    val decisionReasoningNote: String = "",
    val reflectionNote: String? = null,
    val updatedAtEpochMs: Long = 0L,
)

@Serializable
data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.ID,
    val readerFontScale: Float = 1.0f,
    val onboardingCompleted: Boolean = false,
    val onlineExplorerEnabled: Boolean = false,
    val aiCompanionEnabled: Boolean = false,
    val learnerName: String = "",
    val dailyGoalMinutes: Int = PrefLimits.DEFAULT_DAILY_GOAL_MINUTES,
    val focusCategoryIds: List<String> = emptyList(),
    val growthActionLogs: List<GrowthActionRecord> = emptyList(),
    val consentGrants: Map<String, Boolean> = emptyMap(),
    val consentUpdatedAtMs: Map<String, Long> = emptyMap(),
    val updateEndpointUrl: String = "",
    val allowMeteredUpdates: Boolean = false,
    val updateFrequencyMode: String = "WIFI_UNMETERED_DAILY",
    val accessibleCalmMode: Boolean = false,
    val highContrastBoost: Boolean = false,
    val readingGuidedFocus: Boolean = false,
    val disabledModuleIds: Set<String> = emptySet(),
    val accountIdentityModeKey: String = "LOCAL_ONLY_NO_ACCOUNT",
    val accountDisplayAlias: String = "",
    val preferredAiProviderId: String = "cuya_local_rules",
    val externalAiEndpointUrl: String = "",
    val externalAiModelId: String = "",
    val lastCloudSyncEpochMs: Long = 0L,
    val lastSeenAppVersionCode: Int = 0,
)

@Serializable
data class TopicReviewState(
    val lessonId: String,
    val intervalDays: Int = 0,
    val nextReviewDueAtEpochMs: Long = 0L,
    val lastReviewedAtEpochMs: Long = 0L,
    val reviewCount: Int = 0,
    val consecutiveSuccessCount: Int = 0,
    val totalSuccessCount: Int = 0,
    val weakReviewCount: Int = 0,
    val lastScorePercent: Int = 0,
    val lastConfidence: ReviewConfidence? = null,
    val lastOutcome: ReviewOutcome? = null,
)

@Serializable
data class ReviewHistoryRecord(
    val id: Long,
    val lessonId: String,
    val timestampEpochMs: Long,
    val scorePercent: Int,
    val recallConfirmed: Boolean = true,
    val misconceptionPassed: Boolean = false,
    val scenarioPassed: Boolean = false,
    val conceptRecallNoteLength: Int = 0,
    val confidence: ReviewConfidence,
    val outcome: ReviewOutcome,
    val assignedIntervalDays: Int,
    val nextDueAtEpochMs: Long,
)

@Serializable
enum class RiskToleranceLevel {
    CAUTIOUS,
    BALANCED,
    EXPLORATORY,
}

@Serializable
enum class ExperimentLifecycleStatus {
    PLANNED,
    STARTED,
    COMPLETED,
    EVALUATED,
    ABANDONED,
}

@Serializable
enum class ExperimentCategory {
    DIGITAL_WELLBEING,
    LEARNING_TECHNIQUES,
    COMMUNICATION,
    FINANCIAL_AWARENESS,
    PRODUCTIVITY,
    CRITICAL_THINKING,
    ENVIRONMENTAL_HABITS,
    PROBLEM_SOLVING,
}

@Serializable
enum class ExperimentEvaluationOutcome {
    HELPFUL_KEEP,
    NEEDS_ADJUSTMENT,
    NOT_SUITED,
}

@Serializable
enum class ActionHistoryEventType {
    DECISION_SIMULATED,
    DECISION_REFLECTED,
    EXPERIMENT_PLANNED,
    EXPERIMENT_STARTED,
    EXPERIMENT_COMPLETED,
    EXPERIMENT_EVALUATED,
    EXPERIMENT_ABANDONED,
}

@Serializable
data class DecisionSimulationRecord(
    val scenarioId: String,
    val domainId: String = "",
    val relatedTopicIds: List<String> = emptyList(),
    val identifiedProblem: String = "",
    val selectedPriorities: List<String> = emptyList(),
    val riskTolerance: RiskToleranceLevel = RiskToleranceLevel.BALANCED,
    val selectedOptionId: String? = null,
    val reasoningNote: String = "",
    val reflectionNote: String = "",
    val unresolvedTradeOffsAck: Boolean = false,
    val updatedAtEpochMs: Long = 0L,
)

@Serializable
data class ActionExperimentRecord(
    val experimentId: String,
    val domainId: String = "",
    val relatedLessonIds: List<String> = emptyList(),
    val category: ExperimentCategory = ExperimentCategory.PROBLEM_SOLVING,
    val status: ExperimentLifecycleStatus = ExperimentLifecycleStatus.PLANNED,
    val plannedAtEpochMs: Long? = null,
    val startedAtEpochMs: Long? = null,
    val completedAtEpochMs: Long? = null,
    val evaluatedAtEpochMs: Long? = null,
    val abandonedAtEpochMs: Long? = null,
    val actualOutcomeNote: String = "",
    val evaluationOutcome: ExperimentEvaluationOutcome? = null,
    val obstacleNote: String = "",
    val reflectionNote: String = "",
    val abandonedReason: String = "",
    val updatedAtEpochMs: Long = 0L,
)

@Serializable
data class ActionHistoryEvent(
    val id: Long,
    val domainId: String,
    val topicIds: List<String> = emptyList(),
    val entityId: String,
    val eventType: ActionHistoryEventType,
    val title: String,
    val summary: String = "",
    val statusTag: String = "",
    val timestampEpochMs: Long,
)

@Serializable
data class StoredActivityData(
    val progress: Map<String, UserProgressRecord> = emptyMap(),
    val bookmarks: Map<String, Long> = emptyMap(),
    val history: List<LearningHistoryItem> = emptyList(),
    val reviewStates: Map<String, TopicReviewState> = emptyMap(),
    val reviewHistory: List<ReviewHistoryRecord> = emptyList(),
    val decisionSimulations: Map<String, DecisionSimulationRecord> = emptyMap(),
    val actionExperiments: Map<String, ActionExperimentRecord> = emptyMap(),
    val actionHistory: List<ActionHistoryEvent> = emptyList(),
    val skillSelfRatings: Map<String, Int> = emptyMap(),
    val storedProjects: Map<String, StoredProjectRecord> = emptyMap(),
    val storedSimulations: Map<String, StoredSimulationRecord> = emptyMap(),
    val vaultNotes: List<VaultNoteRecord> = emptyList(),
    val calibrationEntries: List<DecisionCalibrationEntry> = emptyList(),
    val groupSessions: List<GroupLearningSession> = emptyList(),
    val creatorDrafts: List<CreatorPackDraft> = emptyList(),
    val benchmarkSnapshots: List<IntelligenceBenchmarkSnapshot> = emptyList(),
    val domainEvents: List<StoredDomainEventRecord> = emptyList(),
)

data class TimelineEntry(
    val key: String,
    val title: String,
    val subtitle: String,
    val categoryId: String,
    val lessonId: String,
    val timestampEpochMs: Long,
    val isGrowthAction: Boolean,
    val pillar: GrowthPillar? = null,
)
