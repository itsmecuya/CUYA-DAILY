package com.example.ui.screens

import com.example.domain.InsightDataSufficiency
import com.example.domain.computeNextLoopTopics
import com.example.domain.computePersonalInsights
import com.example.domain.computeStreakSummary
import com.example.domain.pickDecisionLabSpotlight
import com.example.domain.pickRecommendedLessons
import com.example.i18n.experienceStringsForLanguage
import com.example.model.AppLanguage
import com.example.model.CategorySummary
import com.example.model.GrowthActionRecord
import com.example.model.GrowthPillar
import com.example.model.LessonStage
import com.example.model.LessonSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HomePersonalizationTest {

    private val categories = listOf(
        CategorySummary("digital", 1, "shield", "#0284C7", "Digital", "Digital focus", 2, 0),
        CategorySummary("money", 2, "wallet", "#B45309", "Money", "Money focus", 1, 0),
        CategorySummary("thinking", 3, "brain", "#005B96", "Thinking", "Thinking focus", 1, 0),
    )

    private val baseLessons = listOf(
        LessonSummary("d1", "digital", "Digital", "Algorithms", "Intro", 4, false, false, null, 3, false),
        LessonSummary("d2", "digital", "Digital", "Attention", "Intro", 4, false, false, null, 3, false),
        LessonSummary("m1", "money", "Money", "Compounding", "Intro", 5, false, false, null, 3, false),
        LessonSummary("t1", "thinking", "Thinking", "Bias Check", "Intro", 4, false, false, null, 3, false),
    )

    @Test
    fun emptyLessonsProducesNullPrimaryAndNullNextStep() {
        val exp = experienceStringsForLanguage(AppLanguage.ID)
        val recs = pickRecommendedLessons(emptyList(), emptyList(), AppLanguage.ID, limit = 3)
        val next = resolveHomeNextStep(recs.firstOrNull(), recs.getOrNull(1), emptyList(), emptyList(), exp)
        assertTrue(recs.isEmpty())
        assertNull(next)
    }

    @Test
    fun newUserGetsClearSingleFocusAndNonConflictingCrossAreaNextStep() {
        val exp = experienceStringsForLanguage(AppLanguage.EN)
        val recs = pickRecommendedLessons(baseLessons, listOf("money"), AppLanguage.EN, limit = 3)
        val primary = recs.first()
        val loopTopics = computeNextLoopTopics(primary.lesson.id, primary.lesson.categoryId, baseLessons, limit = 2)
        val next = resolveHomeNextStep(primary, recs.getOrNull(1), loopTopics, listOf("money"), exp)
        val spotlight = pickDecisionLabSpotlight(baseLessons, excludeLessonId = primary.lesson.id)

        assertEquals("m1", primary.lesson.id)
        assertEquals(LessonStage.LEARN, primary.targetStage)
        assertTrue(next != null)
        assertNotEquals(primary.lesson.id, next?.lesson?.id)
        assertNotEquals(primary.lesson.categoryId, next?.lesson?.categoryId)
        assertNotEquals(primary.lesson.id, spotlight?.id)
    }

    @Test
    fun activeUserPrioritizesInProgressAndExcludesCompletedFromUnfinished() {
        val exp = experienceStringsForLanguage(AppLanguage.ID)
        val activeLessons = listOf(
            baseLessons[0].copy(isCompleted = true, bestQuizScore = 3, isDecisionLabCompleted = true),
            baseLessons[1].copy(isCompleted = false, bestQuizScore = 2, isDecisionLabCompleted = false),
            baseLessons[2],
            baseLessons[3],
        )

        val recs = pickRecommendedLessons(activeLessons, listOf("money"), AppLanguage.ID, limit = 3)
        val primary = recs.first()
        val loopTopics = computeNextLoopTopics(primary.lesson.id, primary.lesson.categoryId, activeLessons, limit = 2)
        val next = resolveHomeNextStep(primary, recs.getOrNull(1), loopTopics, listOf("money"), exp)

        assertEquals("d2", primary.lesson.id)
        assertTrue(primary.isInProgress)
        assertEquals(LessonStage.DECISION_LAB, primary.targetStage)
        assertTrue(next != null)
        assertFalse(next!!.lesson.isCompleted)
        assertEquals("m1", next.lesson.id)
        assertTrue(next.reason.contains("Lintas bidang", ignoreCase = true))
    }

    @Test
    fun allCompletedUserNeverReceivesUnfinishedClaim() {
        val exp = experienceStringsForLanguage(AppLanguage.EN)
        val completed = baseLessons.map { it.copy(isCompleted = true, bestQuizScore = 3, isDecisionLabCompleted = true) }

        val recs = pickRecommendedLessons(completed, emptyList(), AppLanguage.EN, limit = 3)
        val primary = recs.first()
        val loopTopics = computeNextLoopTopics(primary.lesson.id, primary.lesson.categoryId, completed, limit = 2)
        val next = resolveHomeNextStep(primary, recs.getOrNull(1), loopTopics, emptyList(), exp)

        assertFalse(primary.isInProgress)
        assertTrue(primary.reason.contains("review", ignoreCase = true))
        assertTrue(next != null)
        assertNotEquals(primary.lesson.id, next!!.lesson.id)
    }

    @Test
    fun insightSufficiencyAndNonDuplicationAcrossStates() {
        val nowMs = 1_760_000_000_000L
        val dayMs = 86_400_000L

        // 1. INSUFFICIENT (new user with zero activity)
        val emptyInsights = computePersonalInsights(
            categories = categories,
            lessons = baseLessons,
            growthLogs = emptyList(),
            streakSummary = computeStreakSummary(emptyList(), AppLanguage.ID, nowMs),
            reflectionsCount = 0,
            language = AppLanguage.ID,
            activityTimestampsEpochMs = emptyList(),
            nowEpochMs = nowMs,
        )
        val emptySelected = selectHomePersonalInsight(emptyInsights, primaryLessonId = "d1")
        assertEquals(InsightDataSufficiency.INSUFFICIENT, emptySelected?.dataSufficiency)

        // 2. LOW sufficiency (1 started lesson, <3 days and <5 events) + excludes primary lesson duplicate
        val startedLessons = listOf(
            baseLessons[0],
            baseLessons[1].copy(bestQuizScore = 2, isCompleted = false),
            baseLessons[2],
            baseLessons[3],
        )
        val primaryRec = pickRecommendedLessons(startedLessons, emptyList(), AppLanguage.ID, limit = 1).first()
        val lowInsights = computePersonalInsights(
            categories = categories,
            lessons = startedLessons,
            growthLogs = emptyList(),
            streakSummary = computeStreakSummary(listOf(nowMs), AppLanguage.ID, nowMs),
            reflectionsCount = 0,
            language = AppLanguage.ID,
            activityTimestampsEpochMs = listOf(nowMs),
            nowEpochMs = nowMs,
        )
        val lowSelected = selectHomePersonalInsight(lowInsights, primaryLessonId = primaryRec.lesson.id)
        assertTrue(lowSelected != null)
        assertNotEquals(primaryRec.lesson.id, lowSelected?.targetLessonId)
        assertEquals(InsightDataSufficiency.LOW, lowSelected?.dataSufficiency)

        // 3. GOOD sufficiency (>= 3 active days or >= 5 events)
        val activeTimestamps = listOf(nowMs, nowMs - dayMs, nowMs - 2 * dayMs)
        val richLessons = startedLessons.mapIndexed { idx, lesson ->
            if (idx == 0) lesson.copy(isCompleted = true, bestQuizScore = 3, isDecisionLabCompleted = true) else lesson
        }
        val goodInsights = computePersonalInsights(
            categories = categories,
            lessons = richLessons,
            growthLogs = listOf(
                GrowthActionRecord("exp1", GrowthPillar.DO, "d1", nowMs),
                GrowthActionRecord("th1", GrowthPillar.THINK, "d1", nowMs - dayMs),
            ),
            streakSummary = computeStreakSummary(activeTimestamps, AppLanguage.ID, nowMs),
            reflectionsCount = 1,
            language = AppLanguage.ID,
            activityTimestampsEpochMs = activeTimestamps,
            nowEpochMs = nowMs,
        )
        val goodSelected = selectHomePersonalInsight(goodInsights, primaryLessonId = "d2")
        assertTrue(goodSelected != null)
        assertEquals(InsightDataSufficiency.GOOD, goodSelected?.dataSufficiency)
        assertNotEquals("d2", goodSelected?.targetLessonId)
    }

    @Test
    fun selectHomePersonalInsight_excludesPrimaryNextStepAndReviewSpotlight() {
        val insights = listOf(
            com.example.domain.PersonalInsight(
                id = "retention_due",
                title = "Review due",
                detail = "Detail",
                reason = "Reason",
                targetLessonId = "d2",
            ),
            com.example.domain.PersonalInsight(
                id = "finish_started",
                title = "Finish",
                detail = "Detail",
                reason = "Reason",
                targetLessonId = "m1",
            ),
            com.example.domain.PersonalInsight(
                id = "healthy_rhythm",
                title = "Rhythm",
                detail = "Detail",
                reason = "Reason",
                targetLessonId = null,
            ),
        )

        val picked = selectHomePersonalInsight(
            insights = insights,
            primaryLessonId = "d1",
            additionalExcludeIds = setOf("d2", "m1"),
        )
        assertEquals("healthy_rhythm", picked?.id)

        val fallback = selectHomePersonalInsight(
            insights = insights.take(2),
            primaryLessonId = "d1",
            additionalExcludeIds = setOf("d2", "m1"),
        )
        assertEquals("retention_due", fallback?.id)
    }
}
