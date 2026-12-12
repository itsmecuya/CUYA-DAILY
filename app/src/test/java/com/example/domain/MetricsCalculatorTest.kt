package com.example.domain

import com.example.model.AchievementId
import com.example.model.AppLanguage
import com.example.model.CategorySummary
import com.example.model.GrowthActionRecord
import com.example.model.GrowthPillar
import com.example.model.LessonSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MetricsCalculatorTest {

    private val dayMs = 24L * 60L * 60L * 1000L
    private val baseNow = 1_760_000_000_000L // Deterministic timestamp

    private fun sampleCategories(): List<CategorySummary> = listOf(
        CategorySummary("digital_intelligence", 1, "cpu", "#0284C7", "Digital Intelligence", "", 2, 1),
        CategorySummary("thinking_decision_making", 2, "brain", "#005B96", "Thinking & Decision", "", 2, 0),
    )

    private fun sampleLessons(): List<LessonSummary> = listOf(
        LessonSummary("l1", "digital_intelligence", "Digital Intelligence", "AI Basics", "", 4, isCompleted = true, isBookmarked = true, bestQuizScore = 3, totalQuizQuestions = 3, isDecisionLabCompleted = true),
        LessonSummary("l2", "digital_intelligence", "Digital Intelligence", "Data Literacy", "", 5, isCompleted = false, isBookmarked = false, bestQuizScore = null, totalQuizQuestions = 3, isDecisionLabCompleted = false),
        LessonSummary("l3", "thinking_decision_making", "Thinking & Decision", "Bias Check", "", 4, isCompleted = false, isBookmarked = false, bestQuizScore = null, totalQuizQuestions = 3, isDecisionLabCompleted = false),
        LessonSummary("l4", "thinking_decision_making", "Thinking & Decision", "First Principles", "", 6, isCompleted = false, isBookmarked = false, bestQuizScore = null, totalQuizQuestions = 3, isDecisionLabCompleted = false),
    )

    @Test
    fun streakSummary_handlesEmptyActivity() {
        val summary = computeStreakSummary(emptyList(), AppLanguage.EN, baseNow)
        assertEquals(0, summary.currentStreakDays)
        assertEquals(0, summary.longestStreakDays)
        assertEquals(0, summary.activeDaysCount)
        assertFalse(summary.isActiveToday)
        assertEquals(7, summary.weeklyDays.size)
    }

    @Test
    fun streakSummary_countsConsecutiveDays() {
        val timestamps = listOf(baseNow, baseNow - dayMs, baseNow - 2 * dayMs)
        val summary = computeStreakSummary(timestamps, AppLanguage.ID, baseNow)
        assertEquals(3, summary.currentStreakDays)
        assertEquals(3, summary.longestStreakDays)
        assertEquals(3, summary.activeDaysCount)
        assertTrue(summary.isActiveToday)
    }

    @Test
    fun achievements_reflectRealProgressOnly() {
        val streak = computeStreakSummary(listOf(baseNow), AppLanguage.EN, baseNow)
        val achievements = computeAchievements(sampleLessons(), streak)
        val firstSpark = achievements.first { it.id == AchievementId.FIRST_SPARK }
        val perfectQuiz = achievements.first { it.id == AchievementId.QUIZ_SHARPSHOOTER }
        val coreMaster = achievements.first { it.id == AchievementId.CORE_MASTER }
        assertTrue(firstSpark.isUnlocked)
        assertTrue(perfectQuiz.isUnlocked)
        assertFalse(coreMaster.isUnlocked)
    }

    @Test
    fun rank_progressesFairlyWithCompletedLessons() {
        assertEquals(1, computeRank(0, 12).level)
        assertEquals(2, computeRank(1, 12).level)
        assertEquals(3, computeRank(5, 12).level)
        assertEquals(4, computeRank(9, 12).level)
        assertEquals(5, computeRank(12, 12).level)
    }

    @Test
    fun mindMapNodes_reflectOnlyActualExploration() {
        val nodes = computeMindMapNodes(sampleCategories(), sampleLessons())
        assertEquals(2, nodes.size)
        assertTrue(nodes[0].isExplored)
        assertEquals(0.5f, nodes[0].masteryRatio, 0.001f)
        assertFalse(nodes[1].isExplored)
        assertEquals(0f, nodes[1].masteryRatio, 0.001f)
    }

    @Test
    fun personalInsights_neverFabricateActivityWhenEmpty() {
        val streak = computeStreakSummary(emptyList(), AppLanguage.EN, baseNow)
        val emptyLessons = sampleLessons().map {
            it.copy(isCompleted = false, isBookmarked = false, bestQuizScore = null, isDecisionLabCompleted = false)
        }
        val insights = computePersonalInsights(sampleCategories(), emptyLessons, emptyList(), streak, 0, AppLanguage.EN)
        assertEquals(1, insights.size)
        assertEquals("start_exploring", insights.first().id)
    }

    @Test
    fun personalInsights_explainStrongestAndNextArea() {
        val streak = computeStreakSummary(listOf(baseNow), AppLanguage.EN, baseNow)
        val insights = computePersonalInsights(sampleCategories(), sampleLessons(), emptyList(), streak, 1, AppLanguage.EN)
        assertEquals(3, insights.size)
        assertTrue(insights.any { it.id == "strongest_area" })
        assertTrue(insights.any { it.id == "next_area" })
        assertTrue(insights.any { it.id == "healthy_rhythm" })
        assertTrue(insights.all { it.reason.isNotBlank() })
    }

    @Test
    fun sevenDayAdventure_mapsToRealLessonsAndLogs() {
        val logs = listOf(GrowthActionRecord("exp1", GrowthPillar.DO, "l4", baseNow, "Done"))
        val steps = computeSevenDayAdventure(sampleLessons(), logs, AppLanguage.ID)
        assertEquals(4, steps.size)
        assertTrue(steps[0].isCompleted) // l1 DISCOVER completed
        assertTrue(steps[3].isCompleted) // l4 DO logged
        assertFalse(steps[1].isCompleted) // l2 THINK not done yet
    }

    @Test
    fun streakSummary_doesNotInflateWithDuplicateSameDayEvents() {
        val sameDay = listOf(baseNow, baseNow + 1000L, baseNow + 5000L)
        val summary = computeStreakSummary(sameDay, AppLanguage.EN, baseNow)
        assertEquals(1, summary.currentStreakDays)
        assertEquals(1, summary.activeDaysCount)
        assertEquals(3, summary.todayActivityCount)
    }

    @Test
    fun heatmapDays_clampsInvalidRangesAndIgnoresNonPositiveTimestamps() {
        val cells = computeHeatmapDays(listOf(0L, -100L, baseNow), daysCount = 3, nowEpochMs = baseNow)
        assertEquals(7, cells.size) // clamped to minimum 7
        assertEquals(1, cells.last().activityCount)
    }

    @Test
    fun sevenDayAdventure_handlesEmptyLessonsSafely() {
        assertTrue(computeSevenDayAdventure(emptyList(), emptyList(), AppLanguage.EN).isEmpty())
    }

    @Test
    fun sevenDayAdventure_doesNotMarkDoCompleteFromLessonCompletionAlone() {
        val lessonsWithCompletedFourth = sampleLessons().map { lesson ->
            if (lesson.id == "l4") lesson.copy(isCompleted = true) else lesson
        }
        val steps = computeSevenDayAdventure(lessonsWithCompletedFourth, emptyList(), AppLanguage.EN)
        assertEquals(4, steps.size)
        assertEquals(GrowthPillar.DO, steps[3].pillar)
        assertFalse("DO step must require an actual DO log rather than lesson.isCompleted", steps[3].isCompleted)
    }

    @Test
    fun rank_handlesZeroTotalLessonsSafely() {
        assertEquals(1, computeRank(0, 0).level)
    }
}
