package com.cuya.daily.core.domain

import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.model.GrowthActionRecord
import com.cuya.daily.core.model.GrowthPillar
import com.cuya.daily.core.model.LessonSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.TimeZone

class GrowthPlatformDomainTest {

    private val allLessonIds = listOf(
        "di_01", "di_02",
        "td_01", "td_02",
        "lp_01", "lp_02",
        "me_01", "me_02",
        "st_01", "st_02",
        "wc_01", "wc_02"
    )

    @Test
    fun growthCatalog_hasCompleteBilingualCoverageAcrossAllTwelveTopics() {
        val idExperiments = GrowthExperienceCatalog.microExperiments(AppLanguage.INDONESIAN)
        val enExperiments = GrowthExperienceCatalog.microExperiments(AppLanguage.ENGLISH)
        assertEquals(12, idExperiments.size)
        assertEquals(12, enExperiments.size)
        assertEquals(allLessonIds.toSet(), idExperiments.map { it.lessonId }.toSet())
        assertEquals(allLessonIds.toSet(), enExperiments.map { it.lessonId }.toSet())

        val idThink = GrowthExperienceCatalog.thinkExercises(AppLanguage.INDONESIAN)
        val enThink = GrowthExperienceCatalog.thinkExercises(AppLanguage.ENGLISH)
        assertEquals(6, idThink.size)
        assertEquals(6, enThink.size)

        val idVisuals = GrowthExperienceCatalog.visualDiscoveries(AppLanguage.INDONESIAN)
        val enVisuals = GrowthExperienceCatalog.visualDiscoveries(AppLanguage.ENGLISH)
        assertEquals(6, idVisuals.size)
        assertEquals(6, enVisuals.size)

        allLessonIds.forEach { id ->
            val cmpId = GrowthExperienceCatalog.comparisonForLesson(id, AppLanguage.INDONESIAN)
            val cmpEn = GrowthExperienceCatalog.comparisonForLesson(id, AppLanguage.ENGLISH)
            assertNotNull("Missing ID comparison for $id", cmpId)
            assertNotNull("Missing EN comparison for $id", cmpEn)
            assertTrue(cmpId!!.title.isNotBlank() && cmpEn!!.title.isNotBlank())
        }
    }

    @Test
    fun buildDailyMissions_coversAllFivePillarsWithoutDuplication() {
        val sampleLessons = allLessonIds.map { id ->
            LessonSummary(
                id = id,
                categoryId = "digital_intelligence",
                categoryTitle = "Kecerdasan Digital",
                title = "Topik $id",
                summaryIntro = "Intro $id",
                estimatedMinutes = 4,
                isCompleted = false,
                isBookmarked = false,
                bestQuizScore = null,
                totalQuizQuestions = 4,
                isDecisionLabCompleted = false
            )
        }
        val missions = GrowthExperienceCatalog.buildDailyMissions(
            lessons = sampleLessons,
            completedActionIds = emptySet(),
            language = AppLanguage.ENGLISH,
            dayIndex = 2L
        )
        assertEquals(GrowthPillar.entries.toSet(), missions.map { it.pillar }.toSet())
        assertTrue(GrowthExperienceCatalog.buildDailyMissions(emptyList(), emptySet(), AppLanguage.ENGLISH, 1L).isEmpty())
    }

    @Test
    fun growthActionRecord_roundTripsPipeSafely() {
        val original = GrowthActionRecord(
            actionId = "exp_di_01",
            pillar = GrowthPillar.DO,
            lessonId = "di_01",
            timestampEpochMs = 1_765_500_000_000L,
            note = "Checked source | avoided forwarding\nfast"
        )
        val parsed = GrowthActionRecord.parseOrNull(original.serialize())
        assertNotNull(parsed)
        assertEquals("exp_di_01", parsed!!.actionId)
        assertEquals(GrowthPillar.DO, parsed.pillar)
        assertEquals("di_01", parsed.lessonId)
        assertEquals(1_765_500_000_000L, parsed.timestampEpochMs)
        assertTrue(!parsed.note.contains("|"))
        assertNull(GrowthActionRecord.parseOrNull("broken"))
    }

    @Test
    fun computeHeatmapDays_returnsRequestedWindowWithAccurateTodayCount() {
        val utc = TimeZone.getTimeZone("UTC")
        val nowMs = 1_765_540_000_000L
        val oneDayMs = 86_400_000L
        val timestamps = listOf(nowMs - 1_000L, nowMs - 2_000L, nowMs - (3 * oneDayMs))
        val cells = LearningMetricsCalculator.computeHeatmapDays(
            activityTimestampsEpochMs = timestamps,
            daysCount = 28,
            nowEpochMs = nowMs,
            timeZone = utc
        )
        assertEquals(28, cells.size)
        val todayCell = cells.last()
        assertTrue(todayCell.isToday)
        assertEquals(2, todayCell.activityCount)
        assertEquals(1, cells[28 - 4].activityCount)
    }
}
