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

    @Test
    fun coreSeedBundle_hasUniqueIdsSequentialQuizOrderingAndSafeReferenceUrls() {
        val bundle = CoreSeedAssembler.buildCoreBundle()

        val quizIds = bundle.quizQuestions.map { it.id }
        assertEquals("Duplicate quiz IDs detected", quizIds.size, quizIds.toSet().size)

        val scenarioIds = bundle.decisionScenarios.map { it.id }
        assertEquals("Duplicate decision scenario IDs detected", scenarioIds.size, scenarioIds.toSet().size)

        for (lesson in bundle.lessons) {
            val idQuizzes = bundle.quizQuestions
                .filter { it.lessonId == lesson.id && it.languageCode == "id" }
                .sortedBy { it.orderIndex }
            val enQuizzes = bundle.quizQuestions
                .filter { it.lessonId == lesson.id && it.languageCode == "en" }
                .sortedBy { it.orderIndex }

            assertEquals("Quiz count parity mismatch for ${lesson.id}", idQuizzes.size, enQuizzes.size)
            assertEquals((1..idQuizzes.size).toList(), idQuizzes.map { it.orderIndex })
            assertEquals((1..enQuizzes.size).toList(), enQuizzes.map { it.orderIndex })

            val idScenario = bundle.decisionScenarios.first { it.lessonId == lesson.id && it.languageCode == "id" }
            val enScenario = bundle.decisionScenarios.first { it.lessonId == lesson.id && it.languageCode == "en" }
            assertEquals("Decision option count parity mismatch for ${lesson.id}", idScenario.options.size, enScenario.options.size)
            assertEquals(idScenario.options.size, idScenario.options.map { it.id }.toSet().size)
            assertEquals(enScenario.options.size, enScenario.options.map { it.id }.toSet().size)
        }

        val allReferences = bundle.lessonLocalizations.flatMap { it.references }
        assertTrue(allReferences.isNotEmpty())
        allReferences.forEach { ref ->
            val url = ref.url
            if (url != null) {
                assertTrue("Reference URL must use HTTPS: $url", url.startsWith("https://"))
            }
        }
    }
}
