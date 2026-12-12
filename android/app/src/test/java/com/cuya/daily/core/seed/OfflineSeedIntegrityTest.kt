package com.cuya.daily.core.seed

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineSeedIntegrityTest {

    @Test
    fun coreSeedBundle_passesAllStructuralAndBilingualIntegrityChecks() {
        val bundle = CoreSeedAssembler.buildCoreBundle()
        val violations = SeedIntegrityValidator.validate(bundle)
        assertTrue("Expected zero violations but found: $violations", violations.isEmpty())
    }

    @Test
    fun coreSeedBundle_containsExpectedRealCountsAcrossAllSixCategories() {
        val bundle = CoreSeedAssembler.buildCoreBundle()
        assertEquals(6, bundle.categories.size)
        assertEquals(12, bundle.categoryLocalizations.size)
        assertEquals(12, bundle.lessons.size)
        assertEquals(24, bundle.lessonLocalizations.size)
        assertEquals(74, bundle.quizQuestions.size) // 37 per language across 12 lessons (di_01 has 4; others have 3)
        assertEquals(24, bundle.decisionScenarios.size)
    }

    @Test
    fun coreSeedBundle_sharesIdenticalLessonIdsBetweenIndonesianAndEnglish() {
        val bundle = CoreSeedAssembler.buildCoreBundle()
        val idLessons = bundle.lessonLocalizations.filter { it.languageCode == "id" }.map { it.lessonId }.toSet()
        val enLessons = bundle.lessonLocalizations.filter { it.languageCode == "en" }.map { it.lessonId }.toSet()
        assertEquals(idLessons, enLessons)
        assertEquals(bundle.lessons.map { it.id }.toSet(), idLessons)
    }
}
