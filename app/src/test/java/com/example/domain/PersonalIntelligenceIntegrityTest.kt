package com.example.domain

import com.example.model.AppLanguage
import com.example.model.CategorySummary
import com.example.model.GrowthActionRecord
import com.example.model.GrowthPillar
import com.example.model.LessonSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PersonalIntelligenceIntegrityTest {

    private val sampleCategories = listOf(
        CategorySummary(
            id = "digital",
            sortOrder = 1,
            iconKey = "cpu",
            accentHex = "#0284C7",
            title = "Digital Intelligence",
            subtitle = "Understand digital systems",
            totalLessons = 2,
            completedLessons = 0,
        ),
        CategorySummary(
            id = "money",
            sortOrder = 2,
            iconKey = "wallet",
            accentHex = "#0D9488",
            title = "Money & Entrepreneurship",
            subtitle = "Smart value decisions",
            totalLessons = 2,
            completedLessons = 0,
        ),
    )

    private val emptyLessons = listOf(
        LessonSummary(
            id = "l1",
            categoryId = "digital",
            categoryTitle = "Digital Intelligence",
            title = "Algorithms",
            summaryIntro = "Intro",
            estimatedMinutes = 4,
            isCompleted = false,
            isBookmarked = false,
            bestQuizScore = null,
            totalQuizQuestions = 3,
            isDecisionLabCompleted = false,
        ),
        LessonSummary(
            id = "l2",
            categoryId = "money",
            categoryTitle = "Money & Entrepreneurship",
            title = "Compounding",
            summaryIntro = "Intro",
            estimatedMinutes = 4,
            isCompleted = false,
            isBookmarked = false,
            bestQuizScore = null,
            totalQuizQuestions = 3,
            isDecisionLabCompleted = false,
        ),
    )

    @Test
    fun zeroActivityProducesHonestEmptyInsightWithoutFabrication() {
        val streak = computeStreakSummary(emptyList(), AppLanguage.ID)
        val insightsId = computePersonalInsights(
            categories = sampleCategories,
            lessons = emptyLessons,
            growthLogs = emptyList(),
            streakSummary = streak,
            reflectionsCount = 0,
            language = AppLanguage.ID,
        )
        val insightsEn = computePersonalInsights(
            categories = sampleCategories,
            lessons = emptyLessons,
            growthLogs = emptyList(),
            streakSummary = streak,
            reflectionsCount = 0,
            language = AppLanguage.EN,
        )

        assertEquals(1, insightsId.size)
        assertEquals("start_exploring", insightsId.first().id)
        assertTrue(insightsId.first().reason.contains("0"))
        assertFalse(Regex("\\bAI\\b", RegexOption.IGNORE_CASE).containsMatchIn(insightsId.first().detail))

        assertEquals(1, insightsEn.size)
        assertEquals("start_exploring", insightsEn.first().id)
        assertTrue(insightsEn.first().reason.contains("0"))
    }

    @Test
    fun realActivityProducesStrongestNextAndRhythmInsights() {
        val activeLessons = emptyLessons.map {
            if (it.id == "l1") it.copy(isCompleted = true, bestQuizScore = 3, isDecisionLabCompleted = true)
            else it
        }
        val logs = listOf(
            GrowthActionRecord(
                actionId = "exp_1",
                pillar = GrowthPillar.DO,
                lessonId = "l1",
                timestampEpochMs = System.currentTimeMillis(),
            )
        )
        val streak = computeStreakSummary(listOf(System.currentTimeMillis()), AppLanguage.EN)

        val insights = computePersonalInsights(
            categories = sampleCategories,
            lessons = activeLessons,
            growthLogs = logs,
            streakSummary = streak,
            reflectionsCount = 1,
            language = AppLanguage.EN,
        )

        assertEquals(3, insights.size)
        assertEquals("strongest_area", insights[0].id)
        assertTrue(insights[0].title.contains("Digital Intelligence"))
        assertEquals("next_area", insights[1].id)
        assertTrue(insights[1].title.contains("Money & Entrepreneurship"))
        assertEquals("healthy_rhythm", insights[2].id)
        assertTrue(insights[2].reason.contains("1 saved reflection"))
        assertTrue(insights.all { it.timeframeLabel.isNotBlank() && !it.actionLabel.isNullOrBlank() })
    }

    @Test
    fun unfinishedStartedTopicProducesDirectFinishAction() {
        val startedLessons = emptyLessons.map {
            if (it.id == "l1") it.copy(isCompleted = false, bestQuizScore = 2) else it
        }
        val streak = computeStreakSummary(emptyList(), AppLanguage.ID)
        val insights = computePersonalInsights(
            categories = sampleCategories,
            lessons = startedLessons,
            growthLogs = emptyList(),
            streakSummary = streak,
            reflectionsCount = 0,
            language = AppLanguage.ID,
        )

        val finishInsight = insights.firstOrNull { it.id == "finish_started" }
        assertTrue(finishInsight != null)
        assertEquals("l1", finishInsight?.targetLessonId)
        assertEquals(InsightDataSufficiency.GOOD, finishInsight?.dataSufficiency)
        assertTrue(finishInsight?.actionLabel?.isNotBlank() == true)
    }

    @Test
    fun periodComparisonDeduplicatesSameDayAndIgnoresInvalidTimestamps() {
        val now = 1_700_000_000_000L
        val oneDayMs = 86_400_000L
        val timestamps = listOf(
            -10L,
            0L,
            now,
            now - 1_000L, // same day as now -> deduplicated
            now - 2 * oneDayMs,
            now - 8 * oneDayMs, // previous 7d window
        )

        val result = computePeriodComparison(timestamps, nowEpochMs = now)
        assertEquals(2, result.recentActiveDays)
        assertEquals(1, result.previousActiveDays)
        assertEquals(1, result.deltaDays)
    }

    @Test
    fun sevenDayAdventureReflectsOnlyActualCompletion() {
        val stepsEmpty = computeSevenDayAdventure(emptyLessons, emptyList(), AppLanguage.ID)
        assertTrue(stepsEmpty.all { !it.isCompleted })

        val oneCompleted = emptyLessons.map {
            if (it.id == "l1") it.copy(isCompleted = true) else it
        }
        val stepsAfter = computeSevenDayAdventure(oneCompleted, emptyList(), AppLanguage.ID)
        assertTrue(stepsAfter.any { it.isCompleted })
        assertTrue(stepsAfter.any { !it.isCompleted })
    }

    @Test
    fun pillarProgressStats_handlesZeroDenominatorsAndDeduplicatesLogs() {
        val emptyStats = computePillarProgressStats(
            lessons = emptyList(),
            growthLogs = emptyList(),
            totalExperiments = 0,
            totalThinkExercises = 0,
            reflectionsCount = 0,
        )
        assertEquals(5, emptyStats.size)
        assertTrue(emptyStats.all { it.percent == 0 })

        val duplicatedLogs = listOf(
            GrowthActionRecord("do_1", GrowthPillar.DO, "l1", 1000L),
            GrowthActionRecord("do_1", GrowthPillar.DO, "l1", 2000L),
            GrowthActionRecord("th_1", GrowthPillar.THINK, "l1", 1000L),
            GrowthActionRecord("th_1", GrowthPillar.THINK, "l1", 3000L),
        )
        val stats = computePillarProgressStats(
            lessons = emptyLessons.map { if (it.id == "l1") it.copy(isCompleted = true, bestQuizScore = 3) else it },
            growthLogs = duplicatedLogs,
            totalExperiments = 2,
            totalThinkExercises = 2,
            reflectionsCount = 1,
        )
        val doStat = stats.first { it.pillar == GrowthPillar.DO }
        val thinkStat = stats.first { it.pillar == GrowthPillar.THINK }
        val growStat = stats.first { it.pillar == GrowthPillar.GROW }

        assertEquals(1, doStat.completed)
        assertEquals(50, doStat.percent)
        assertEquals(2, thinkStat.completed) // 1 unique THINK log + 1 quiz-attempted lesson
        assertEquals(50, thinkStat.percent)
        assertEquals("1/2", growStat.label) // apples-to-apples reflections/lessons
        assertEquals(50, growStat.percent)
    }

    @Test
    fun pillarProgressStats_clampsExtremeValuesToZeroThroughHundred() {
        val stats = computePillarProgressStats(
            lessons = emptyLessons,
            growthLogs = emptyList(),
            totalExperiments = 1,
            totalThinkExercises = 1,
            reflectionsCount = 999,
        )
        val growStat = stats.first { it.pillar == GrowthPillar.GROW }
        assertEquals(100, growStat.percent)
        assertTrue(stats.all { it.percent in 0..100 })
    }

    @Test
    fun localDayKey_isConsecutiveAcrossDstAndWibMidnight() {
        val nyTz = java.util.TimeZone.getTimeZone("America/New_York")
        // 2024-03-09, 2024-03-10 (spring-forward 23h), 2024-03-11
        val cal = java.util.Calendar.getInstance(nyTz).apply {
            set(2024, java.util.Calendar.MARCH, 9, 12, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val d1 = localDayKey(cal.timeInMillis, nyTz)
        cal.add(java.util.Calendar.DAY_OF_MONTH, 1)
        val d2 = localDayKey(cal.timeInMillis, nyTz)
        cal.add(java.util.Calendar.DAY_OF_MONTH, 1)
        val d3 = localDayKey(cal.timeInMillis, nyTz)

        assertEquals(1, d2 - d1)
        assertEquals(1, d3 - d2)

        val wibTz = java.util.TimeZone.getTimeZone("Asia/Jakarta")
        val wibBefore = java.util.Calendar.getInstance(wibTz).apply {
            set(2026, java.util.Calendar.DECEMBER, 12, 23, 59, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val wibAfter = java.util.Calendar.getInstance(wibTz).apply {
            set(2026, java.util.Calendar.DECEMBER, 13, 0, 1, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        assertEquals(1, localDayKey(wibAfter.timeInMillis, wibTz) - localDayKey(wibBefore.timeInMillis, wibTz))
    }

    @Test
    fun nextLoopTopics_prioritizesUncompletedCrossDisciplinaryAndExcludesCurrent() {
        val lessons = listOf(
            emptyLessons[0].copy(id = "d1", categoryId = "digital", isCompleted = false),
            emptyLessons[0].copy(id = "d2", categoryId = "digital", isCompleted = false),
            emptyLessons[1].copy(id = "m1", categoryId = "money", isCompleted = false),
            emptyLessons[1].copy(id = "s1", categoryId = "science", isCompleted = true),
            emptyLessons[1].copy(id = "h1", categoryId = "health", isCompleted = false),
        )

        val picked = computeNextLoopTopics(
            currentLessonId = "d1",
            currentCategoryId = "digital",
            allLessons = lessons,
            limit = 2,
        )

        assertEquals(2, picked.size)
        assertFalse(picked.any { it.id == "d1" })
        assertEquals(listOf("m1", "h1"), picked.map { it.id })
    }

    @Test
    fun nextLoopTopics_fallsBackToSameCategoryThenCompletedWhenNeeded() {
        val lessons = listOf(
            emptyLessons[0].copy(id = "d1", categoryId = "digital", isCompleted = true),
            emptyLessons[0].copy(id = "d2", categoryId = "digital", isCompleted = false),
            emptyLessons[1].copy(id = "m1", categoryId = "money", isCompleted = true),
        )

        val picked = computeNextLoopTopics(
            currentLessonId = "d1",
            currentCategoryId = "digital",
            allLessons = lessons,
            limit = 2,
        )

        assertEquals(listOf("d2", "m1"), picked.map { it.id })
    }

    @Test
    fun nextLoopTopics_handlesEmptySingleAndZeroLimitSafely() {
        assertTrue(computeNextLoopTopics("d1", "digital", emptyList(), limit = 2).isEmpty())
        assertTrue(computeNextLoopTopics("l1", "digital", listOf(emptyLessons[0]), limit = 2).isEmpty())
        assertTrue(computeNextLoopTopics("l1", "digital", emptyLessons, limit = 0).isEmpty())
    }

    @Test
    fun pickRecommendedLessons_prioritizesInProgressThenFocusAndExplainsWhy() {
        val lessons = listOf(
            emptyLessons[0].copy(id = "done", categoryId = "money", isCompleted = true),
            emptyLessons[0].copy(id = "new_other", categoryId = "science", isCompleted = false),
            emptyLessons[1].copy(id = "focus_new", categoryId = "money", isCompleted = false),
            emptyLessons[0].copy(id = "started", categoryId = "digital", isCompleted = false, bestQuizScore = 2, isDecisionLabCompleted = false),
        )

        val picked = pickRecommendedLessons(
            lessons = lessons,
            focusCategoryIds = listOf("money"),
            language = AppLanguage.ID,
            limit = 2,
        )

        assertEquals(listOf("started", "focus_new"), picked.map { it.lesson.id })
        assertEquals(com.example.model.LessonStage.DECISION_LAB, picked[0].targetStage)
        assertTrue(picked[0].isInProgress)
        assertTrue(picked[0].reason.contains("dimulai", ignoreCase = true))
        assertTrue(picked[1].reason.contains("fokus", ignoreCase = true))
        assertFalse(picked.any { it.lesson.id == "done" })
    }

    @Test
    fun pickRecommendedLessons_allCompletedFallsBackToHonestReviewReason() {
        val doneLessons = emptyLessons.map { it.copy(isCompleted = true) }
        val picked = pickRecommendedLessons(doneLessons, emptyList(), AppLanguage.EN, limit = 1)
        assertEquals(1, picked.size)
        assertFalse(picked.first().isInProgress)
        assertTrue(picked.first().reason.contains("review", ignoreCase = true))
    }

    @Test
    fun pickDecisionLabSpotlight_excludesMainContinueLessonWhenAlternativeExists() {
        val lessons = listOf(
            emptyLessons[0].copy(id = "l1", isDecisionLabCompleted = false),
            emptyLessons[1].copy(id = "l2", isDecisionLabCompleted = false),
        )
        val spotlight = pickDecisionLabSpotlight(lessons, excludeLessonId = "l1")
        assertEquals("l2", spotlight?.id)
    }

    @Test
    fun pickRecommendedLessons_treatsStartedLessonIdsAsInProgressEvenBeforeQuiz() {
        val lessons = listOf(
            emptyLessons[0].copy(id = "digital_1", categoryId = "digital", isCompleted = false),
            emptyLessons[1].copy(id = "money_focus", categoryId = "money", isCompleted = false),
        )
        val picked = pickRecommendedLessons(
            lessons = lessons,
            focusCategoryIds = listOf("money"),
            language = AppLanguage.EN,
            limit = 2,
            startedLessonIds = setOf("digital_1"),
        )

        assertEquals(listOf("digital_1", "money_focus"), picked.map { it.lesson.id })
        assertTrue(picked[0].isInProgress)
        assertTrue(picked[0].reason.contains("started", ignoreCase = true))
        assertEquals(com.example.model.LessonStage.QUIZ, picked[0].targetStage)
    }

    @Test
    fun computePersonalInsights_recognizesPracticalActivityWithoutZeroActivityNotice() {
        val nowMs = 1_760_000_000_000L
        val streak = computeStreakSummary(listOf(nowMs), AppLanguage.EN, nowEpochMs = nowMs)
        val insights = computePersonalInsights(
            categories = sampleCategories,
            lessons = emptyLessons,
            growthLogs = emptyList(),
            streakSummary = streak,
            reflectionsCount = 0,
            language = AppLanguage.EN,
            activityTimestampsEpochMs = listOf(nowMs),
            nowEpochMs = nowMs,
            startedLessonIds = setOf("l1"),
            practicalActivityCount = 2,
        )

        assertFalse(insights.any { it.id == "start_exploring" })
        val finishInsight = insights.firstOrNull { it.id == "finish_started" }
        assertEquals("l1", finishInsight?.targetLessonId)
        val nextArea = insights.firstOrNull { it.id == "next_area" }
        assertEquals("money", nextArea?.targetCategoryId)
    }
}
