package com.cuya.daily.core.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class ConceptSection(
    val heading: String,
    val body: String,
    val practicalExample: String? = null
)

@Immutable
@Serializable
data class LearningReference(
    val title: String,
    val source: String,
    val license: String,
    val url: String? = null
)

@Immutable
@Serializable
data class DecisionOption(
    val id: String,
    val label: String,
    val rationaleAnalysis: String,
    val likelyConsequences: String,
    val alternativePerspective: String,
    val cognitiveBiases: List<String>
)

@Immutable
data class CategorySummary(
    val id: String,
    val sortOrder: Int,
    val iconKey: String,
    val accentHex: String,
    val title: String,
    val subtitle: String,
    val totalLessons: Int,
    val completedLessons: Int
)

@Immutable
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
    val isDecisionLabCompleted: Boolean = false
)

@Immutable
data class QuizQuestionModel(
    val id: String,
    val orderIndex: Int,
    val questionText: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val explanationText: String
)

@Immutable
data class DecisionScenarioModel(
    val id: String,
    val title: String,
    val contextPrompt: String,
    val reflectionQuestion: String,
    val options: List<DecisionOption>
)

@Immutable
data class LessonDetailModel(
    val id: String,
    val categoryId: String,
    val language: AppLanguage,
    val title: String,
    val summaryIntro: String,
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
    val reflectionNote: String?
)

@Immutable
data class LearningHistoryItem(
    val id: Long,
    val lessonId: String,
    val lessonTitle: String,
    val activityType: LearningActivityType,
    val summaryLabel: String,
    val scoreValue: Int?,
    val createdAtEpochMs: Long
)
