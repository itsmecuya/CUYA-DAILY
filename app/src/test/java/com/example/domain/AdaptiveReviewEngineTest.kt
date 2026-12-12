package com.example.domain

import com.example.model.AppLanguage
import com.example.model.CategoryMeta
import com.example.model.GrowthActionRecord
import com.example.model.GrowthCatalogBundle
import com.example.model.GrowthPillar
import com.example.model.LessonRecord
import com.example.model.LessonSummary
import com.example.model.MasteryStage
import com.example.model.ReviewConfidence
import com.example.model.ReviewHistoryRecord
import com.example.model.ReviewOutcome
import com.example.model.StoredActivityData
import com.example.model.TopicReviewState
import com.example.model.UserProgressRecord
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.Calendar
import java.util.TimeZone

class AdaptiveReviewEngineTest {

    private val testTz = TimeZone.getTimeZone("Asia/Jakarta")
    private val json = Json { ignoreUnknownKeys = true }

    private fun calMs(year: Int, monthZeroBased: Int, day: Int, hour: Int = 9, minute: Int = 0, tz: TimeZone = testTz): Long {
        return Calendar.getInstance(tz).apply {
            set(year, monthZeroBased, day, hour, minute, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun sampleLesson(
        id: String,
        catId: String = "digital_intelligence",
        isCompleted: Boolean = false,
        bestQuizScore: Int? = null,
        totalQuizQuestions: Int = 4,
        isDecisionLabCompleted: Boolean = false,
    ) = LessonSummary(
        id = id,
        categoryId = catId,
        categoryTitle = catId,
        title = "Topic $id",
        summaryIntro = "Summary $id",
        estimatedMinutes = 4,
        isCompleted = isCompleted,
        isBookmarked = false,
        bestQuizScore = bestQuizScore,
        totalQuizQuestions = totalQuizQuestions,
        isDecisionLabCompleted = isDecisionLabCompleted,
    )

    @Test
    fun intervalRules_assignExactTransparentIntervalsForIncorrectUnsureSteadyConfident() {
        val now = calMs(2026, Calendar.DECEMBER, 10, 10, 0)

        // 1. Failed misconception check (<60%) -> 1 day, resets streak
        val missScore = computeReviewScorePercent(recallConfirmed = true, misconceptionPassed = false, scenarioPassed = true)
        assertEquals(55, missScore)
        val missed = computeNextReviewSchedule("di_01", null, missScore, ReviewConfidence.CONFIDENT, now, testTz)
        assertEquals(1, missed.intervalDays)
        assertEquals(ReviewOutcome.NEEDS_REINFORCEMENT, missed.lastOutcome)
        assertEquals(0, missed.consecutiveSuccessCount)
        assertEquals(1, missed.weakReviewCount)
        assertEquals(1, localDayKey(missed.nextReviewDueAtEpochMs, testTz) - localDayKey(now, testTz))

        // 2. Passed (>=60%) but UNSURE -> 2 days
        val hesitantScore = computeReviewScorePercent(recallConfirmed = false, misconceptionPassed = true, scenarioPassed = true)
        assertEquals(65, hesitantScore)
        val unsure = computeNextReviewSchedule("di_01", null, hesitantScore, ReviewConfidence.UNSURE, now, testTz)
        assertEquals(2, unsure.intervalDays)
        assertEquals(ReviewOutcome.RECALLED_HESITANT, unsure.lastOutcome)
        assertEquals(1, unsure.consecutiveSuccessCount)

        // 3. Passed + STEADY -> 3 days initial
        val steady = computeNextReviewSchedule("di_01", null, 100, ReviewConfidence.STEADY, now, testTz)
        assertEquals(3, steady.intervalDays)
        assertEquals(ReviewOutcome.RECALLED_STRONG, steady.lastOutcome)

        // 4. Passed (>=80%) + CONFIDENT -> 4 days initial, grows on repeat up to 30d cap
        val pass1 = computeNextReviewSchedule("di_01", null, 100, ReviewConfidence.CONFIDENT, now, testTz)
        assertEquals(4, pass1.intervalDays)
        assertEquals(ReviewOutcome.RECALLED_STRONG, pass1.lastOutcome)
        assertEquals(4, localDayKey(pass1.nextReviewDueAtEpochMs, testTz) - localDayKey(now, testTz))

        val pass2 = computeNextReviewSchedule("di_01", pass1, 100, ReviewConfidence.CONFIDENT, addLocalCalendarDays(now, 4, testTz), testTz)
        assertTrue(pass2.intervalDays > pass1.intervalDays)
        assertEquals(2, pass2.consecutiveSuccessCount)

        val pass3 = computeNextReviewSchedule("di_01", pass2, 100, ReviewConfidence.CONFIDENT, addLocalCalendarDays(now, 11, testTz), testTz)
        val pass4 = computeNextReviewSchedule("di_01", pass3, 100, ReviewConfidence.CONFIDENT, addLocalCalendarDays(now, 23, testTz), testTz)
        val pass5 = computeNextReviewSchedule("di_01", pass4, 100, ReviewConfidence.CONFIDENT, addLocalCalendarDays(now, 50, testTz), testTz)
        assertTrue(pass5.intervalDays <= MAX_REVIEW_INTERVAL_DAYS)

        // Lapse after long streak drops interval cleanly back to 1d
        val lapsed = computeNextReviewSchedule("di_01", pass4, 35, ReviewConfidence.UNSURE, now, testTz)
        assertEquals(1, lapsed.intervalDays)
        assertEquals(0, lapsed.consecutiveSuccessCount)
        assertEquals(ReviewOutcome.NEEDS_REINFORCEMENT, lapsed.lastOutcome)
    }

    @Test
    fun dueDetection_respectsTimezoneMidnightAndDstTransitions() {
        val nyTz = TimeZone.getTimeZone("America/New_York")
        // Spring-forward DST happens 2024-03-10
        val beforeDst = calMs(2024, Calendar.MARCH, 9, 10, 0, nyTz)
        val scheduled = computeNextReviewSchedule("td_01", null, 100, ReviewConfidence.UNSURE, beforeDst, nyTz)
        assertEquals(2, scheduled.intervalDays)

        val dayAfter = calMs(2024, Calendar.MARCH, 10, 23, 30, nyTz) // only 1 day elapsed
        val onDueMorning = calMs(2024, Calendar.MARCH, 11, 0, 5, nyTz) // 2 local calendar days later

        val lesson = sampleLesson("td_01", isCompleted = true, bestQuizScore = 4)
        val prog = UserProgressRecord(isCompleted = true, bestQuizScore = 4, updatedAtEpochMs = beforeDst)

        val notDueYet = evaluateTopicReviewStatus(lesson, prog, scheduled, emptyList(), emptyList(), dayAfter, nyTz)
        assertFalse(notDueYet.isDueForReview)
        assertEquals(TopicReviewStatus.SCHEDULED_UPCOMING, notDueYet.status)
        assertEquals(1, notDueYet.daysUntilDue)

        val dueOnMorning = evaluateTopicReviewStatus(lesson, prog, scheduled, emptyList(), emptyList(), onDueMorning, nyTz)
        assertTrue(dueOnMorning.isDueForReview)
        assertEquals(TopicReviewStatus.DUE_NOW, dueOnMorning.status)
        assertEquals(0, dueOnMorning.overdueDays)

        // WIB midnight boundary
        val wibStudied = calMs(2026, Calendar.DECEMBER, 10, 22, 0, testTz)
        val wibScheduled = computeNextReviewSchedule("di_01", null, 80, ReviewConfidence.UNSURE, wibStudied, testTz) // +2 days -> Dec 12
        val wibDec11Late = calMs(2026, Calendar.DECEMBER, 11, 23, 59, testTz)
        val wibDec12Early = calMs(2026, Calendar.DECEMBER, 12, 0, 1, testTz)

        assertFalse(evaluateTopicReviewStatus(lesson, prog, wibScheduled, emptyList(), emptyList(), wibDec11Late, testTz).isDueForReview)
        assertTrue(evaluateTopicReviewStatus(lesson, prog, wibScheduled, emptyList(), emptyList(), wibDec12Early, testTz).isDueForReview)
    }

    @Test
    fun zeroActivity_producesHonestEmptyMetricsAndZeroFakeSchedules() {
        val lessons = listOf(sampleLesson("di_01"), sampleLesson("td_01"))
        val summary = computeRetentionAnalytics(
            lessons = lessons,
            activity = StoredActivityData(),
            growthLogs = emptyList(),
            focusCategoryIds = listOf("digital_intelligence"),
            nowEpochMs = calMs(2026, Calendar.DECEMBER, 12, 10, 0),
            timeZone = testTz,
        )

        assertEquals(0, summary.eligibleForReviewCount)
        assertEquals(0, summary.dueReviewsCount)
        assertEquals(0, summary.reviewedTopicsCount)
        assertEquals(0, summary.masteredCount)
        assertNull(summary.reviewSuccessRatePercent)
        assertEquals(RetentionTrendDirection.INSUFFICIENT_DATA, summary.trendDirection)
        assertTrue(summary.prioritizedQueue.isEmpty())
        assertEquals(HomeReviewSpotlightState.NoEvidenceYet, selectHomeReviewSpotlight(summary, emptySet()))
    }

    @Test
    fun legacyDataStoreJson_deserializesSafelyWithoutFabricatedHistoryOrFakeOverdue() {
        val legacyJson = """
            {
              "progress": {
                "di_01": {
                  "isCompleted": true,
                  "bestQuizScore": 4,
                  "selectedDecisionOptionId": "opt_b",
                  "updatedAtEpochMs": 0
                }
              },
              "bookmarks": {"di_01": 1700000000000},
              "history": []
            }
        """.trimIndent()

        val decoded = json.decodeFromString<StoredActivityData>(legacyJson)
        assertTrue(decoded.reviewStates.isEmpty())
        assertTrue(decoded.reviewHistory.isEmpty())
        assertEquals(true, decoded.progress["di_01"]?.isCompleted)

        val lessons = listOf(sampleLesson("di_01", isCompleted = true, bestQuizScore = 4, isDecisionLabCompleted = true))
        val analytics = computeRetentionAnalytics(
            lessons = lessons,
            activity = decoded,
            growthLogs = emptyList(),
            focusCategoryIds = emptyList(),
            nowEpochMs = calMs(2026, Calendar.DECEMBER, 12, 10, 0),
            timeZone = testTz,
        )

        val item = analytics.assessments.first()
        assertEquals(0, item.reviewCount) // never fabricated past review sessions!
        assertEquals(0, item.overdueDays) // never fake -19000 overdue days when timestamp == 0!
        assertEquals(TopicReviewStatus.DUE_BASELINE, item.status)
        assertEquals(MasteryStage.LEARNING, item.masteryStage)
    }

    @Test
    fun completionIsSeparatedFromRetentionAndMultiSessionMastery() {
        val now = calMs(2026, Calendar.DECEMBER, 12, 10, 0)
        val lesson = sampleLesson("me_01", isCompleted = true, bestQuizScore = 4, isDecisionLabCompleted = true)
        val prog = UserProgressRecord(isCompleted = true, bestQuizScore = 4, selectedDecisionOptionId = "a", reflectionNote = "Applied budget buffer", updatedAtEpochMs = now)

        // 1. Freshly completed once -> LEARNING (NOT MASTERED, and NOT immediately due!)
        val statusAfterCompletion = evaluateTopicReviewStatus(lesson, prog, null, emptyList(), emptyList(), now, testTz)
        assertEquals(MasteryStage.LEARNING, statusAfterCompletion.masteryStage)
        assertFalse(statusAfterCompletion.isDueForReview)

        // 2. One passing review -> RETAINED (still NOT MASTERED!)
        val review1 = computeNextReviewSchedule("me_01", null, 100, ReviewConfidence.CONFIDENT, now, testTz)
        assertEquals(MasteryStage.RETAINED, assessTopicMastery(lesson, prog, review1, hasGrowthAction = false))

        // 3. Second consecutive strong review (>=80%, >=4d interval, full completion + reflection/applied) -> MASTERED!
        val review2 = computeNextReviewSchedule("me_01", review1, 80, ReviewConfidence.CONFIDENT, addLocalCalendarDays(now, 4, testTz), testTz)
        assertEquals(MasteryStage.MASTERED, assessTopicMastery(lesson, prog, review2, hasGrowthAction = false))
    }

    @Test
    fun prioritizationAndHomeSpotlight_enforcePriorityAndZeroDuplication() {
        val now = calMs(2026, Calendar.DECEMBER, 15, 10, 0)
        val fiveDaysAgo = addLocalCalendarDays(now, -5, testTz)

        val lessons = listOf(
            sampleLesson("l_due_strong", "digital_intelligence", isCompleted = true, bestQuizScore = 4),
            sampleLesson("l_due_weak", "thinking_decision_making", isCompleted = true, bestQuizScore = 2),
            sampleLesson("l_unfinished", "money_entrepreneurship", isCompleted = false, bestQuizScore = 3),
            sampleLesson("l_upcoming", "science_technology", isCompleted = true, bestQuizScore = 4),
            sampleLesson("l_untouched", "world_civics_environment"),
        )

        val activity = StoredActivityData(
            progress = mapOf(
                "l_due_strong" to UserProgressRecord(isCompleted = true, bestQuizScore = 4, updatedAtEpochMs = fiveDaysAgo),
                "l_due_weak" to UserProgressRecord(isCompleted = true, bestQuizScore = 2, updatedAtEpochMs = fiveDaysAgo),
                "l_unfinished" to UserProgressRecord(isCompleted = false, bestQuizScore = 3, updatedAtEpochMs = now),
                "l_upcoming" to UserProgressRecord(isCompleted = true, bestQuizScore = 4, updatedAtEpochMs = now),
            ),
            reviewStates = mapOf(
                "l_due_strong" to TopicReviewState("l_due_strong", intervalDays = 3, nextReviewDueAtEpochMs = addLocalCalendarDays(now, -1, testTz), reviewCount = 1, consecutiveSuccessCount = 1, totalSuccessCount = 1, lastScorePercent = 85, lastOutcome = ReviewOutcome.RECALLED_STRONG),
                "l_due_weak" to TopicReviewState("l_due_weak", intervalDays = 1, nextReviewDueAtEpochMs = addLocalCalendarDays(now, -2, testTz), reviewCount = 1, consecutiveSuccessCount = 0, totalSuccessCount = 0, weakReviewCount = 1, lastScorePercent = 45, lastOutcome = ReviewOutcome.NEEDS_REINFORCEMENT),
                "l_upcoming" to TopicReviewState("l_upcoming", intervalDays = 4, nextReviewDueAtEpochMs = addLocalCalendarDays(now, 3, testTz), reviewCount = 1, consecutiveSuccessCount = 1, totalSuccessCount = 1, lastScorePercent = 100, lastOutcome = ReviewOutcome.RECALLED_STRONG),
            ),
        )

        val analytics = computeRetentionAnalytics(
            lessons = lessons,
            activity = activity,
            growthLogs = emptyList(),
            focusCategoryIds = listOf("money_entrepreneurship"),
            nowEpochMs = now,
            timeZone = testTz,
        )

        // Untouched topic excluded; due_weak ranks first ahead of due_strong, then unfinished, then upcoming
        assertEquals(listOf("l_due_weak", "l_due_strong", "l_unfinished", "l_upcoming"), analytics.prioritizedQueue.map { it.lesson.id })
        assertEquals(2, analytics.dueReviewsCount)
        assertEquals(1, analytics.inProgressCount)
        assertEquals(3, analytics.reviewedTopicsCount)

        // When Home primary card shows l_due_weak, spotlight skips l_due_weak and picks l_due_strong (zero duplicate cards)
        val spotlight = selectHomeReviewSpotlight(analytics, excludeLessonIds = setOf("l_due_weak"))
        assertTrue(spotlight is HomeReviewSpotlightState.DueReady)
        assertEquals("l_due_strong", (spotlight as HomeReviewSpotlightState.DueReady).topItem.lesson.id)

        // When ALL due items are already shown on Primary + NextStep, never duplicate as another clickable due card
        val covered = selectHomeReviewSpotlight(analytics, excludeLessonIds = setOf("l_due_weak", "l_due_strong"))
        assertTrue(covered is HomeReviewSpotlightState.CoveredByCurrentFocus)
    }

    @Test
    fun analytics_computesSuccessRateAndOverTimeTrendAccurately() {
        val now = calMs(2026, Calendar.DECEMBER, 15, 10, 0)
        val lessons = listOf(sampleLesson("di_01", isCompleted = true, bestQuizScore = 4))
        val history = listOf(
            ReviewHistoryRecord(1L, "di_01", addLocalCalendarDays(now, -12, testTz), scorePercent = 55, confidence = ReviewConfidence.UNSURE, outcome = ReviewOutcome.NEEDS_REINFORCEMENT, assignedIntervalDays = 1, nextDueAtEpochMs = now),
            ReviewHistoryRecord(2L, "di_01", addLocalCalendarDays(now, -10, testTz), scorePercent = 65, confidence = ReviewConfidence.UNSURE, outcome = ReviewOutcome.RECALLED_HESITANT, assignedIntervalDays = 2, nextDueAtEpochMs = now),
            ReviewHistoryRecord(3L, "di_01", addLocalCalendarDays(now, -5, testTz), scorePercent = 80, confidence = ReviewConfidence.STEADY, outcome = ReviewOutcome.RECALLED_STRONG, assignedIntervalDays = 3, nextDueAtEpochMs = now),
            ReviewHistoryRecord(4L, "di_01", addLocalCalendarDays(now, -1, testTz), scorePercent = 100, confidence = ReviewConfidence.CONFIDENT, outcome = ReviewOutcome.RECALLED_STRONG, assignedIntervalDays = 7, nextDueAtEpochMs = now),
        )
        val act = StoredActivityData(
            progress = mapOf("di_01" to UserProgressRecord(isCompleted = true, bestQuizScore = 4, updatedAtEpochMs = now)),
            reviewStates = mapOf("di_01" to TopicReviewState("di_01", intervalDays = 7, nextReviewDueAtEpochMs = addLocalCalendarDays(now, 6, testTz), reviewCount = 4, consecutiveSuccessCount = 3, totalSuccessCount = 3, weakReviewCount = 1, lastScorePercent = 100, lastOutcome = ReviewOutcome.RECALLED_STRONG)),
            reviewHistory = history,
        )

        val summary = computeRetentionAnalytics(lessons, act, emptyList(), emptyList(), now, testTz)
        assertEquals(4, summary.totalReviewAttempts)
        assertEquals(3, summary.passedReviewAttempts)
        assertEquals(75, summary.reviewSuccessRatePercent) // 3/4 = 75%
        assertEquals(60, summary.priorAverageScorePercent) // avg(55, 65) = 60
        assertEquals(90, summary.recentAverageScorePercent) // avg(80, 100) = 90
        assertEquals(30, summary.trendDeltaPercent)
        assertEquals(RetentionTrendDirection.IMPROVING, summary.trendDirection)
    }

    @Test
    fun all18CatalogTopics_generateValidNonTrivialBilingualReviewSessions() {
        fun locateAsset(relative: String): File {
            val direct = File("src/main/assets/lessons/$relative")
            if (direct.exists()) return direct
            return File("app/src/main/assets/lessons/$relative")
        }

        val lessonsFile = locateAsset("lessons.json")
        val growthFile = locateAsset("growth_catalog.json")
        val categoriesFile = locateAsset("categories.json")
        assertTrue("lessons.json must exist at ${lessonsFile.absolutePath}", lessonsFile.exists())

        val lessons = json.decodeFromString<List<LessonRecord>>(lessonsFile.readText())
        val growth = json.decodeFromString<GrowthCatalogBundle>(growthFile.readText())
        val categories = json.decodeFromString<List<CategoryMeta>>(categoriesFile.readText()).associateBy { it.id }

        assertEquals(18, lessons.size)

        val seenCorrectIndices = mutableSetOf<Int>()
        for (lang in AppLanguage.entries) {
            lessons.forEach { lesson ->
                val catTitle = categories[lesson.categoryId]?.localizations?.get(lang.code)?.title ?: lesson.categoryId
                val spec = buildReviewSessionSpec(
                    lesson = lesson,
                    categoryTitle = catTitle,
                    growthCatalog = growth,
                    language = lang,
                    priorReviewCount = 0,
                    userReflectionNote = "Personal note for ${lesson.id}",
                )
                assertNotNull("Spec must exist for ${lesson.id} [$lang]", spec)
                spec!!
                assertTrue(spec.retrievalPrompt.isNotBlank())
                assertTrue(spec.objectiveCue.isNotBlank())
                assertTrue(spec.keyTakeaways.isNotEmpty())
                assertEquals(3, spec.misconceptionCheck.options.size)
                assertTrue(spec.misconceptionCheck.correctIndex in 0..2)
                assertEquals(3, spec.misconceptionCheck.options.map { it.text.trim() }.toSet().size)
                assertTrue(spec.misconceptionCheck.rationale.isNotBlank())
                assertTrue(spec.scenarioTransfer.prompt.isNotBlank())
                assertTrue(spec.scenarioTransfer.idealInsight.isNotBlank())
                seenCorrectIndices.add(spec.misconceptionCheck.correctIndex)
            }
        }
        // Misconception answer rotation prevents stuck answer at index 0
        assertEquals(setOf(0, 1, 2), seenCorrectIndices)
    }
}
