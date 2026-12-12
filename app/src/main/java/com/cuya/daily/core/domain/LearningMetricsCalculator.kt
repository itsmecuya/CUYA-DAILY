package com.cuya.daily.core.domain

import com.cuya.daily.core.model.AchievementId
import com.cuya.daily.core.model.AchievementMilestone
import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.model.DailyInsightModel
import com.cuya.daily.core.model.LearnerRank
import com.cuya.daily.core.model.LearningStreakSummary
import com.cuya.daily.core.model.LessonSummary
import com.cuya.daily.core.model.WeeklyActivityDay
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * Pure Kotlin metrics engine computing honest local streaks, weekly activity consistency,
 * achievement progress, learner stage, and daily insights from real Room data.
 * Compatible with Android API 23+ (uses java.util.Calendar without desugaring dependency).
 */
object LearningMetricsCalculator {

    private const val ONE_DAY_MS = 24L * 60L * 60L * 1000L

    fun computeStreakSummary(
        activityTimestampsEpochMs: List<Long>,
        language: AppLanguage,
        nowEpochMs: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): LearningStreakSummary {
        val todayKey = dayKey(nowEpochMs, timeZone)
        val countsByDay = HashMap<Long, Int>()
        for (ts in activityTimestampsEpochMs) {
            if (ts <= 0L) continue
            val key = dayKey(ts, timeZone)
            countsByDay[key] = (countsByDay[key] ?: 0) + 1
        }

        val todayCount = countsByDay[todayKey] ?: 0
        val isActiveToday = todayCount > 0

        // Current streak counts consecutive active days ending today, or ending yesterday
        // if the user hasn't completed an activity yet today.
        var anchorDay = if (isActiveToday) todayKey else todayKey - 1L
        var currentStreak = 0
        while ((countsByDay[anchorDay] ?: 0) > 0) {
            currentStreak += 1
            anchorDay -= 1L
        }

        // Longest streak across all recorded distinct active days
        val sortedDays = countsByDay.keys.sorted()
        var longestStreak = 0
        var run = 0
        var previousDay: Long? = null
        for (day in sortedDays) {
            if (previousDay == null || day == previousDay + 1L) {
                run += 1
            } else {
                run = 1
            }
            if (run > longestStreak) longestStreak = run
            previousDay = day
        }

        val locale = when (language) {
            AppLanguage.INDONESIAN -> Locale.forLanguageTag("id-ID")
            AppLanguage.ENGLISH -> Locale.ENGLISH
        }
        val cal = Calendar.getInstance(timeZone, locale)
        val weeklyDays = (6 downTo 0).map { daysAgo ->
            val targetKey = todayKey - daysAgo
            val sampleMillis = midnightEpochForDayKey(targetKey, timeZone)
            cal.timeInMillis = sampleMillis
            val shortDay = dayShortName(cal.get(Calendar.DAY_OF_WEEK), language)
            val dayNumber = cal.get(Calendar.DAY_OF_MONTH).toString()
            WeeklyActivityDay(
                dayShortLabel = shortDay,
                dayOfMonthLabel = dayNumber,
                activityCount = countsByDay[targetKey] ?: 0,
                isToday = daysAgo == 0
            )
        }

        return LearningStreakSummary(
            currentStreakDays = currentStreak,
            longestStreakDays = maxOf(longestStreak, currentStreak),
            activeDaysCount = countsByDay.size,
            isActiveToday = isActiveToday,
            todayActivityCount = todayCount,
            weeklyDays = weeklyDays
        )
    }

    fun computeAchievements(
        lessons: List<LessonSummary>,
        streakSummary: LearningStreakSummary
    ): List<AchievementMilestone> {
        val totalLessons = lessons.size.coerceAtLeast(1)
        val completedCount = lessons.count { it.isCompleted }
        val perfectQuizCount = lessons.count {
            it.totalQuizQuestions > 0 && it.bestQuizScore == it.totalQuizQuestions
        }
        val decisionLabCount = lessons.count { it.isDecisionLabCompleted }
        val touchedCategories = lessons
            .filter { it.isCompleted || it.bestQuizScore != null || it.isDecisionLabCompleted }
            .map { it.categoryId }
            .distinct()
            .size
        val bestStreak = maxOf(streakSummary.currentStreakDays, streakSummary.longestStreakDays)

        return listOf(
            AchievementMilestone(
                id = AchievementId.FIRST_SPARK,
                currentProgress = minOf(completedCount, 1),
                targetProgress = 1,
                isUnlocked = completedCount >= 1
            ),
            AchievementMilestone(
                id = AchievementId.QUIZ_SHARPSHOOTER,
                currentProgress = minOf(perfectQuizCount, 1),
                targetProgress = 1,
                isUnlocked = perfectQuizCount >= 1
            ),
            AchievementMilestone(
                id = AchievementId.DECISION_EXPLORER,
                currentProgress = minOf(decisionLabCount, 3),
                targetProgress = 3,
                isUnlocked = decisionLabCount >= 3
            ),
            AchievementMilestone(
                id = AchievementId.STREAK_RHYTHM,
                currentProgress = minOf(bestStreak, 3),
                targetProgress = 3,
                isUnlocked = bestStreak >= 3
            ),
            AchievementMilestone(
                id = AchievementId.CROSS_PILLAR,
                currentProgress = minOf(touchedCategories, 3),
                targetProgress = 3,
                isUnlocked = touchedCategories >= 3
            ),
            AchievementMilestone(
                id = AchievementId.CORE_MASTER,
                currentProgress = minOf(completedCount, totalLessons),
                targetProgress = totalLessons,
                isUnlocked = lessons.isNotEmpty() && completedCount >= lessons.size
            )
        )
    }

    fun computeRank(completedCount: Int, totalCount: Int): LearnerRank {
        val safeCompleted = completedCount.coerceAtLeast(0)
        val safeTotal = totalCount.coerceAtLeast(1)
        return when {
            safeCompleted == 0 -> LearnerRank(level = 1, completedCount = 0, nextTargetCount = 1)
            safeCompleted < 4 -> LearnerRank(level = 2, completedCount = safeCompleted, nextTargetCount = 4)
            safeCompleted < 8 -> LearnerRank(level = 3, completedCount = safeCompleted, nextTargetCount = 8)
            safeCompleted < safeTotal -> LearnerRank(level = 4, completedCount = safeCompleted, nextTargetCount = safeTotal)
            else -> LearnerRank(level = 5, completedCount = safeCompleted, nextTargetCount = safeTotal)
        }
    }

    /**
     * Picks an unfinished lesson where user already made partial progress (quiz or decision lab),
     * or falls back to the first uncompleted lesson, or finally the first lesson overall.
     */
    fun pickMissionLesson(lessons: List<LessonSummary>): Pair<LessonSummary, Boolean>? {
        if (lessons.isEmpty()) return null
        val inProgress = lessons.firstOrNull {
            !it.isCompleted && (it.bestQuizScore != null || it.isDecisionLabCompleted)
        }
        if (inProgress != null) return inProgress to true
        val nextUnfinished = lessons.firstOrNull { !it.isCompleted }
        if (nextUnfinished != null) return nextUnfinished to false
        return lessons.first() to false
    }

    fun computeHeatmapDays(
        activityTimestampsEpochMs: List<Long>,
        daysCount: Int = 28,
        nowEpochMs: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): List<com.cuya.daily.core.model.HeatmapDayCell> {
        val safeDays = daysCount.coerceIn(7, 42)
        val todayKey = dayKey(nowEpochMs, timeZone)
        val countsByDay = HashMap<Long, Int>()
        for (ts in activityTimestampsEpochMs) {
            if (ts <= 0L) continue
            val key = dayKey(ts, timeZone)
            countsByDay[key] = (countsByDay[key] ?: 0) + 1
        }
        return ((safeDays - 1) downTo 0).map { daysAgo ->
            val targetKey = todayKey - daysAgo
            com.cuya.daily.core.model.HeatmapDayCell(
                dayOffsetFromToday = daysAgo,
                activityCount = countsByDay[targetKey] ?: 0,
                isToday = daysAgo == 0
            )
        }
    }

    fun mergeActivityTimestamps(
        historyTimestamps: List<Long>,
        growthRecords: List<com.cuya.daily.core.model.GrowthActionRecord>
    ): List<Long> = buildList(historyTimestamps.size + growthRecords.size) {
        addAll(historyTimestamps)
        growthRecords.forEach { add(it.timestampEpochMs) }
    }

    fun pickDailyVisualDiscovery(
        language: AppLanguage,
        nowEpochMs: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): com.cuya.daily.core.model.VisualDiscoveryHighlight {
        val list = GrowthExperienceCatalog.visualDiscoveries(language)
        val idx = (dayKey(nowEpochMs, timeZone).coerceAtLeast(0L) % list.size).toInt()
        return list[idx]
    }

    fun pickPrimaryGrowthMission(
        missions: List<com.cuya.daily.core.model.DailyGrowthMission>,
        nowEpochMs: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): com.cuya.daily.core.model.DailyGrowthMission? {
        if (missions.isEmpty()) return null
        val unfinished = missions.filter { !it.isCompleted }
        val pool = unfinished.ifEmpty { missions }
        val dayIdx = dayKey(nowEpochMs, timeZone).coerceAtLeast(0L)
        return pool[(dayIdx % pool.size).toInt()]
    }

    fun pickDailyInsight(
        insights: List<DailyInsightModel>,
        nowEpochMs: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): DailyInsightModel? {
        if (insights.isEmpty()) return null
        val dayIndex = dayKey(nowEpochMs, timeZone).coerceAtLeast(0L)
        return insights[(dayIndex % insights.size).toInt()]
    }

    fun currentHourOfDay(
        nowEpochMs: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Int {
        val cal = Calendar.getInstance(timeZone)
        cal.timeInMillis = nowEpochMs
        return cal.get(Calendar.HOUR_OF_DAY)
    }

    fun dayKey(epochMs: Long, timeZone: TimeZone = TimeZone.getDefault()): Long {
        val offset = timeZone.getOffset(epochMs)
        return Math.floorDiv(epochMs + offset, ONE_DAY_MS)
    }

    private fun midnightEpochForDayKey(dayKey: Long, timeZone: TimeZone): Long {
        val roughUtc = dayKey * ONE_DAY_MS + (ONE_DAY_MS / 2L)
        val offset = timeZone.getOffset(roughUtc)
        return roughUtc - offset
    }

    private fun dayShortName(dayOfWeek: Int, language: AppLanguage): String = when (language) {
        AppLanguage.INDONESIAN -> when (dayOfWeek) {
            Calendar.MONDAY -> "Sen"
            Calendar.TUESDAY -> "Sel"
            Calendar.WEDNESDAY -> "Rab"
            Calendar.THURSDAY -> "Kam"
            Calendar.FRIDAY -> "Jum"
            Calendar.SATURDAY -> "Sab"
            else -> "Min"
        }
        AppLanguage.ENGLISH -> when (dayOfWeek) {
            Calendar.MONDAY -> "Mon"
            Calendar.TUESDAY -> "Tue"
            Calendar.WEDNESDAY -> "Wed"
            Calendar.THURSDAY -> "Thu"
            Calendar.FRIDAY -> "Fri"
            Calendar.SATURDAY -> "Sat"
            else -> "Sun"
        }
    }
}
