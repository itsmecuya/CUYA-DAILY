package com.cuya.daily.core.model

import androidx.compose.runtime.Immutable

@Immutable
data class DailyInsightModel(
    val lessonId: String,
    val categoryId: String,
    val categoryTitle: String,
    val lessonTitle: String,
    val insightText: String,
    val practicalTip: String? = null
)

@Immutable
data class WeeklyActivityDay(
    val dayShortLabel: String,
    val dayOfMonthLabel: String,
    val activityCount: Int,
    val isToday: Boolean
)

@Immutable
data class LearningStreakSummary(
    val currentStreakDays: Int = 0,
    val longestStreakDays: Int = 0,
    val activeDaysCount: Int = 0,
    val isActiveToday: Boolean = false,
    val todayActivityCount: Int = 0,
    val weeklyDays: List<WeeklyActivityDay> = emptyList()
)

enum class AchievementId {
    FIRST_SPARK,
    QUIZ_SHARPSHOOTER,
    DECISION_EXPLORER,
    STREAK_RHYTHM,
    CROSS_PILLAR,
    CORE_MASTER
}

@Immutable
data class AchievementMilestone(
    val id: AchievementId,
    val currentProgress: Int,
    val targetProgress: Int,
    val isUnlocked: Boolean
)

@Immutable
data class LearnerRank(
    val level: Int,
    val completedCount: Int,
    val nextTargetCount: Int
)
