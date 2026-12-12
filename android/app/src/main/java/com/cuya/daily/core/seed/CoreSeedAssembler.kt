package com.cuya.daily.core.seed

import com.cuya.daily.core.model.LearningCategoryId
import com.cuya.daily.core.seed.packs.DigitalAndThinkingSeed
import com.cuya.daily.core.seed.packs.LifeAndMoneySeed
import com.cuya.daily.core.seed.packs.ScienceAndWorldSeed

object CoreSeedAssembler {
    fun buildCoreBundle(): SeedBundle {
        val slices = listOf(
            DigitalAndThinkingSeed.build(),
            LifeAndMoneySeed.build(),
            ScienceAndWorldSeed.build()
        )
        return SeedBundle(
            packId = CoreCategoriesCatalog.CORE_PACK_ID,
            contentVersion = CoreCategoriesCatalog.CORE_CONTENT_VERSION,
            categories = CoreCategoriesCatalog.categories,
            categoryLocalizations = CoreCategoriesCatalog.categoryLocalizations,
            lessons = slices.flatMap { it.lessons },
            lessonLocalizations = slices.flatMap { it.lessonLocalizations },
            quizQuestions = slices.flatMap { it.quizQuestions },
            decisionScenarios = slices.flatMap { it.decisionScenarios }
        )
    }
}

object SeedIntegrityValidator {

    private val requiredLanguages = listOf("id", "en")

    fun validate(bundle: SeedBundle): List<String> {
        val violations = mutableListOf<String>()

        val categoryIds = bundle.categories.map { it.id }.toSet()
        for (expected in LearningCategoryId.entries) {
            if (expected.slug !in categoryIds) {
                violations += "Missing category: ${expected.slug}"
            }
        }
        for (catId in categoryIds) {
            for (lang in requiredLanguages) {
                val hasLoc = bundle.categoryLocalizations.any {
                    it.categoryId == catId && it.languageCode == lang && it.title.isNotBlank()
                }
                if (!hasLoc) violations += "Missing category localization ($catId, $lang)"
            }
        }

        val lessonIds = bundle.lessons.map { it.id }
        if (lessonIds.size != lessonIds.toSet().size) {
            violations += "Duplicate lesson IDs detected in bundle"
        }

        for (lesson in bundle.lessons) {
            if (lesson.categoryId !in categoryIds) {
                violations += "Lesson ${lesson.id} references unknown category ${lesson.categoryId}"
            }
            if (lesson.estimatedMinutes !in 2..10) {
                violations += "Lesson ${lesson.id} estimatedMinutes=${lesson.estimatedMinutes} out of 3-5 min target"
            }

            for (lang in requiredLanguages) {
                val loc = bundle.lessonLocalizations.firstOrNull {
                    it.lessonId == lesson.id && it.languageCode == lang
                }
                if (loc == null) {
                    violations += "Missing lesson localization (${lesson.id}, $lang)"
                } else {
                    if (loc.title.isBlank() || loc.summaryIntro.isBlank()) {
                        violations += "Blank title/summary in (${lesson.id}, $lang)"
                    }
                    if (loc.conceptSections.isEmpty()) {
                        violations += "No conceptSections in (${lesson.id}, $lang)"
                    }
                    if (loc.keyTakeaways.isEmpty()) {
                        violations += "No keyTakeaways in (${lesson.id}, $lang)"
                    }
                    if (loc.references.isEmpty() || loc.references.any { it.license.isBlank() || it.source.isBlank() }) {
                        violations += "Missing/incomplete references in (${lesson.id}, $lang)"
                    }
                    if (loc.reflectionPrompt.isBlank()) {
                        violations += "Blank reflectionPrompt in (${lesson.id}, $lang)"
                    }
                }

                val quizzes = bundle.quizQuestions.filter {
                    it.lessonId == lesson.id && it.languageCode == lang
                }
                if (quizzes.size !in 3..5) {
                    violations += "Quiz count for (${lesson.id}, $lang) is ${quizzes.size}, expected 3..5"
                }
                for (q in quizzes) {
                    if (q.options.size < 3 || q.correctOptionIndex !in q.options.indices) {
                        violations += "Invalid quiz options/correctIndex in ${q.id}"
                    }
                    if (q.explanationText.isBlank()) {
                        violations += "Blank explanationText in ${q.id}"
                    }
                }

                val scenarios = bundle.decisionScenarios.filter {
                    it.lessonId == lesson.id && it.languageCode == lang
                }
                if (scenarios.size != 1) {
                    violations += "Expected 1 DecisionScenario for (${lesson.id}, $lang), found ${scenarios.size}"
                } else {
                    val s = scenarios.first()
                    if (s.options.size < 2) {
                        violations += "DecisionScenario ${s.id} has fewer than 2 options"
                    }
                    for (opt in s.options) {
                        if (opt.rationaleAnalysis.isBlank() ||
                            opt.likelyConsequences.isBlank() ||
                            opt.alternativePerspective.isBlank() ||
                            opt.cognitiveBiases.isEmpty()
                        ) {
                            violations += "Incomplete DecisionOption ${opt.id} in ${s.id}"
                        }
                    }
                }
            }
        }
        return violations
    }
}
