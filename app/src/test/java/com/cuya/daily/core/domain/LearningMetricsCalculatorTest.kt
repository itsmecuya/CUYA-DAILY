package com.cuya.daily.core.domain

import com.cuya.daily.core.model.AchievementId
import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.model.DailyInsightModel
import com.cuya.daily.core.model.LessonSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.TimeZone

class LearningMetricsCalculatorTest {

    private val utc = TimeZone.getTimeZone("UTC")
    private val oneDayMs = 24L * 60L * 60L * 1000L

    @Test
    fun computeStreakSummary_withNoActivity_returnsHonestZeroStreakAndSevenEmptyDays() {
        val now = 100L * oneDayMs + (12L * 3600_000L)
        val summary = LearningMetricsCalculator.computeStreakSummary(
            activityTimestampsEpochMs = emptyList(),
            language = AppLanguage.INDONESIAN,
            nowEpochMs = now,
            timeZone = utc
        )

        assertEquals(0, summary.currentStreakDays)
        assertEquals(0, summary.longestStreakDays)
        assertEquals(0, summary.activeDaysCount)
        assertFalse(summary.isActiveToday)
        assertEquals(7, summary.weeklyDays.size)
        assertTrue(summary.weeklyDays.last().isToday)
        assertTrue(summary.weeklyDays.all { it.activityCount == 0 })
    }

    @Test
    fun computeStreakSummary_tracksConsecutiveDaysAndPreservesYesterdayStreakBeforeTodayActivity() {
        val todayNoon = 200L * oneDayMs + (12L * 3600_000L)
        val yesterdayNoon = todayNoon - oneDayMs
        val twoDaysAgoNoon = todayNoon - (2L * oneDayMs)
        val oldRunStart = todayNoon - (10L * oneDayMs)

        // Streak active yesterday + 2 days ago (2 consecutive days), nothing yet today
        val summaryBeforeToday = LearningMetricsCalculator.computeStreakSummary(
            activityTimestampsEpochMs = listOf(oldRunStart, twoDaysAgoNoon, yesterdayNoon, yesterdayNoon + 1000L),
            language = AppLanguage.ENGLISH,
            nowEpochMs = todayNoon,
            timeZone = utc
        )

        assertEquals(2, summaryBeforeToday.currentStreakDays)
        assertEquals(2, summaryBeforeToday.longestStreakDays)
        assertEquals(3, summaryBeforeToday.activeDaysCount)
        assertFalse(summaryBeforeToday.isActiveToday)
        assertEquals(0, summaryBeforeToday.todayActivityCount)

        // Now complete an activity today -> streak increments to 3
        val summaryActiveToday = LearningMetricsCalculator.computeStreakSummary(
            activityTimestampsEpochMs = listOf(oldRunStart, twoDaysAgoNoon, yesterdayNoon, todayNoon),
            language = AppLanguage.ENGLISH,
            nowEpochMs = todayNoon,
            timeZone = utc
        )
        assertEquals(3, summaryActiveToday.currentStreakDays)
        assertEquals(3, summaryActiveToday.longestStreakDays)
        assertTrue(summaryActiveToday.isActiveToday)
        assertEquals(1, summaryActiveToday.todayActivityCount)
    }

    @Test
    fun computeAchievements_andRank_reflectRealLessonProgressOnly() {
        val sampleLessons = listOf(
            LessonSummary(
                id = "di_01",
                categoryId = "digital_intelligence",
                categoryTitle = "Digital Intelligence",
                title = "SIFT",
                summaryIntro = "Verify",
                estimatedMinutes = 4,
                isCompleted = true,
                isBookmarked = false,
                bestQuizScore = 4,
                totalQuizQuestions = 4,
                isDecisionLabCompleted = true
            ),
            LessonSummary(
                id = "td_01",
                categoryId = "thinking_decision_making",
                categoryTitle = "Thinking",
                title = "Trees",
                summaryIntro = "Decide",
                estimatedMinutes = 5,
                isCompleted = false,
                isBookmarked = false,
                bestQuizScore = null,
                totalQuizQuestions = 3,
                isDecisionLabCompleted = true
            ),
            LessonSummary(
                id = "lp_01",
                categoryId = "life_personal_development",
                categoryTitle = "Life",
                title = "Habits",
                summaryIntro = "Focus",
                estimatedMinutes = 5,
                isCompleted = false,
                isBookmarked = false,
                bestQuizScore = 2,
                totalQuizQuestions = 3,
                isDecisionLabCompleted = true
            )
        )

        val streak = LearningMetricsCalculator.computeStreakSummary(
            activityTimestampsEpochMs = listOf(100L * oneDayMs, 101L * oneDayMs, 102L * oneDayMs),
            language = AppLanguage.INDONESIAN,
            nowEpochMs = 102L * oneDayMs + 3600_000L,
            timeZone = utc
        )
        val badges = LearningMetricsCalculator.computeAchievements(sampleLessons, streak)
        val unlockedIds = badges.filter { it.isUnlocked }.map { it.id }.toSet()

        assertTrue(AchievementId.FIRST_SPARK in unlockedIds)
        assertTrue(AchievementId.QUIZ_SHARPSHOOTER in unlockedIds)
        assertTrue(AchievementId.DECISION_EXPLORER in unlockedIds)
        assertTrue(AchievementId.STREAK_RHYTHM in unlockedIds)
        assertTrue(AchievementId.CROSS_PILLAR in unlockedIds)
        assertFalse(AchievementId.CORE_MASTER in unlockedIds)

        assertEquals(1, LearningMetricsCalculator.computeRank(0, 12).level)
        assertEquals(2, LearningMetricsCalculator.computeRank(1, 12).level)
        assertEquals(3, LearningMetricsCalculator.computeRank(5, 12).level)
        assertEquals(4, LearningMetricsCalculator.computeRank(9, 12).level)
        assertEquals(5, LearningMetricsCalculator.computeRank(12, 12).level)
    }

    @Test
    fun pickMissionLesson_prefersUnfinishedInProgressLessonBeforeFreshLessons() {
        val fresh = LessonSummary(
            id = "a",
            categoryId = "digital_intelligence",
            categoryTitle = "DI",
            title = "A",
            summaryIntro = "A",
            estimatedMinutes = 4,
            isCompleted = false,
            isBookmarked = false,
            bestQuizScore = null,
            totalQuizQuestions = 3,
            isDecisionLabCompleted = false
        )
        val started = fresh.copy(id = "b", bestQuizScore = 2)

        val picked = LearningMetricsCalculator.pickMissionLesson(listOf(fresh, started))
        assertEquals("b", picked?.first?.id)
        assertTrue(picked?.second == true)
    }

    @Test
    fun pickDailyInsight_rotatesDeterministicallyAcrossDays() {
        val insights = listOf(
            DailyInsightModel("l1", "c1", "Cat1", "Title1", "One"),
            DailyInsightModel("l2", "c2", "Cat2", "Title2", "Two")
        )
        val day0 = LearningMetricsCalculator.pickDailyInsight(insights, 0L, utc)
        val day1 = LearningMetricsCalculator.pickDailyInsight(insights, oneDayMs, utc)
        assertEquals("l1", day0?.lessonId)
        assertEquals("l2", day1?.lessonId)
    }
}
