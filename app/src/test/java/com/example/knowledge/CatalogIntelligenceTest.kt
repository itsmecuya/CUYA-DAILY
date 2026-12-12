package com.example.knowledge

import com.example.domain.buildPersonalKnowledgeGraph
import com.example.domain.computeAchievements
import com.example.domain.computeCrossDomainRecommendations
import com.example.domain.computeNextLoopTopics
import com.example.domain.computePillarProgressStats
import com.example.domain.computeRetentionAnalytics
import com.example.domain.computeStreakSummary
import com.example.domain.pickDecisionLabSpotlight
import com.example.domain.pickRecommendedLessons
import com.example.model.AchievementId
import com.example.model.AppLanguage
import com.example.model.CategoryMeta
import com.example.model.CategorySummary
import com.example.model.GrowthActionRecord
import com.example.model.GrowthCatalogBundle
import com.example.model.GrowthPillar
import com.example.model.LessonRecord
import com.example.model.LessonStage
import com.example.model.LessonSummary
import com.example.model.ReviewConfidence
import com.example.model.ReviewHistoryRecord
import com.example.model.ReviewOutcome
import com.example.model.StoredActivityData
import com.example.model.TopicReviewState
import com.example.model.UserProgressRecord
import java.io.File
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogIntelligenceTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private fun assetFile(fileName: String): File {
        val candidates = listOf(
            File("src/main/assets/lessons/$fileName"),
            File("app/src/main/assets/lessons/$fileName"),
        )
        return candidates.firstOrNull { it.exists() }
            ?: error("Could not locate asset file $fileName from ${File(".").absolutePath}")
    }

    private fun loadCategories(): List<CategoryMeta> =
        json.decodeFromString(assetFile("categories.json").readText())

    private fun loadLessons(): List<LessonRecord> =
        json.decodeFromString(assetFile("lessons.json").readText())

    private fun loadGrowthCatalog(): GrowthCatalogBundle =
        json.decodeFromString(assetFile("growth_catalog.json").readText())

    @Test
    fun categoriesAndLessons_haveBalancedSixAreaCoverageAndUniqueIds() {
        val categories = loadCategories()
        val lessons = loadLessons()

        assertEquals(6, categories.size)
        assertEquals(21, lessons.size)
        assertEquals(21, lessons.map { it.id }.toSet().size)

        val categoryIds = categories.map { it.id }.toSet()
        categories.forEach { cat ->
            assertTrue("Category ${cat.id} missing id localization", cat.localizations["id"]?.title?.isNotBlank() == true)
            assertTrue("Category ${cat.id} missing en localization", cat.localizations["en"]?.title?.isNotBlank() == true)
            val count = lessons.count { it.categoryId == cat.id }
            assertTrue("Category ${cat.id} should have >=3 core lessons (was $count)", count >= 3)
        }
        assertTrue(lessons.all { it.categoryId in categoryIds })
    }

    @Test
    fun allLessons_meetBilingualQualityStandardAndReferenceIntegrity() {
        val lessons = loadLessons()
        val allQuestionIds = mutableSetOf<String>()
        val allScenarioIds = mutableSetOf<String>()
        val allOptionIds = mutableSetOf<String>()

        lessons.forEach { lesson ->
            val idLoc = lesson.localizations["id"]
            val enLoc = lesson.localizations["en"]
            assertNotNull("Missing id localization for ${lesson.id}", idLoc)
            assertNotNull("Missing en localization for ${lesson.id}", enLoc)

            listOf("id" to idLoc!!, "en" to enLoc!!).forEach { (lang, loc) ->
                assertTrue("${lesson.id} [$lang] blank title", loc.title.isNotBlank())
                assertTrue("${lesson.id} [$lang] blank summaryIntro", loc.summaryIntro.isNotBlank())
                assertTrue("${lesson.id} [$lang] blank learningObjective", loc.learningObjective.isNotBlank())
                assertTrue("${lesson.id} [$lang] blank whyItMatters", loc.whyItMatters.isNotBlank())
                assertTrue("${lesson.id} [$lang] blank commonMisconception", loc.commonMisconception.isNotBlank())
                assertTrue("${lesson.id} [$lang] needs >=3 conceptSections", loc.conceptSections.size >= 3)
                assertTrue(
                    "${lesson.id} [$lang] needs >=1 practicalExample",
                    loc.conceptSections.any { !it.practicalExample.isNullOrBlank() },
                )
                assertTrue("${lesson.id} [$lang] needs >=3 keyTakeaways", loc.keyTakeaways.size >= 3)
                assertTrue("${lesson.id} [$lang] needs >=1 verified reference", loc.references.isNotEmpty())
                loc.references.forEach { ref ->
                    assertTrue("${lesson.id} [$lang] blank ref title", ref.title.isNotBlank())
                    assertTrue("${lesson.id} [$lang] blank ref source", ref.source.isNotBlank())
                    assertTrue("${lesson.id} [$lang] blank ref license", ref.license.isNotBlank())
                    assertTrue(
                        "${lesson.id} [$lang] invalid ref url ${ref.url}",
                        ref.url?.startsWith("https://") == true,
                    )
                }
                assertTrue("${lesson.id} [$lang] blank reflectionPrompt", loc.reflectionPrompt.isNotBlank())
            }

            val idQuiz = lesson.quizQuestions["id"].orEmpty()
            val enQuiz = lesson.quizQuestions["en"].orEmpty()
            assertTrue("${lesson.id} id quiz needs >=3 questions", idQuiz.size >= 3)
            assertEquals("${lesson.id} quiz count mismatch id/en", idQuiz.size, enQuiz.size)
            (idQuiz + enQuiz).forEach { q ->
                assertTrue("Duplicate quiz id ${q.id}", allQuestionIds.add(q.id))
                assertTrue("Question ${q.id} blank text", q.questionText.isNotBlank())
                assertTrue("Question ${q.id} needs >=3 options", q.options.size >= 3)
                assertTrue("Question ${q.id} invalid correct index", q.correctOptionIndex in q.options.indices)
                assertTrue("Question ${q.id} blank explanation", q.explanationText.isNotBlank())
            }

            val idDecision = lesson.decisionScenario["id"]
            val enDecision = lesson.decisionScenario["en"]
            assertNotNull("${lesson.id} missing id decisionScenario", idDecision)
            assertNotNull("${lesson.id} missing en decisionScenario", enDecision)
            assertTrue("Duplicate scenario id ${idDecision!!.id}", allScenarioIds.add(idDecision.id))
            assertTrue("Duplicate scenario id ${enDecision!!.id}", allScenarioIds.add(enDecision.id))
            assertEquals(3, idDecision.options.size)
            assertEquals(idDecision.options.map { it.id }, enDecision.options.map { it.id })
            idDecision.options.forEach { opt ->
                assertTrue("Duplicate option id ${opt.id} in id", allOptionIds.add("id:${opt.id}"))
                assertTrue("${opt.id} blank rationale", opt.rationaleAnalysis.isNotBlank())
                assertTrue("${opt.id} blank consequences", opt.likelyConsequences.isNotBlank())
                assertTrue("${opt.id} blank alternative", opt.alternativePerspective.isNotBlank())
                assertTrue("${opt.id} empty biases", opt.cognitiveBiases.isNotEmpty())
            }
            enDecision.options.forEach { opt ->
                assertTrue("Duplicate option id ${opt.id} in en", allOptionIds.add("en:${opt.id}"))
                assertTrue("${opt.id} blank rationale", opt.rationaleAnalysis.isNotBlank())
                assertTrue("${opt.id} blank consequences", opt.likelyConsequences.isNotBlank())
                assertTrue("${opt.id} blank alternative", opt.alternativePerspective.isNotBlank())
                assertTrue("${opt.id} empty biases", opt.cognitiveBiases.isNotEmpty())
            }
        }
    }

    @Test
    fun growthCatalog_hasComplete18TopicParityAndCleanTranslations() {
        val lessons = loadLessons()
        val lessonIds = lessons.map { it.id }.toSet()
        val lessonCategoryMap = lessons.associate { it.id to it.categoryId }
        val catalog = loadGrowthCatalog()
        val allowedKinds = setOf("VERIFY_CLAIMS", "TWO_PERSPECTIVES", "LOGIC_TRAP", "FEYNMAN_EXPLAIN")

        listOf("id", "en").forEach { lang ->
            val comparisons = catalog.comparisons[lang].orEmpty()
            assertEquals("Comparison parity mismatch [$lang]", lessonIds, comparisons.keys)
            comparisons.forEach { (id, spec) ->
                assertTrue("$id [$lang] blank comparison", spec.title.isNotBlank() && spec.intentionalPoint.isNotBlank())
            }

            val experiments = catalog.microExperiments[lang].orEmpty()
            assertEquals("MicroExperiment count mismatch [$lang]", 21, experiments.size)
            assertEquals("MicroExperiment lesson coverage [$lang]", lessonIds, experiments.map { it.lessonId }.toSet())
            assertEquals("Duplicate experiment ids [$lang]", 21, experiments.map { it.id }.toSet().size)
            experiments.forEach { exp ->
                assertEquals(lessonCategoryMap[exp.lessonId], exp.categoryId)
                assertTrue("${exp.id} [$lang] missing steps", exp.actionSteps.size >= 3)
                assertTrue("${exp.id} [$lang] blank reflectionPrompt", exp.reflectionPrompt.isNotBlank())
            }

            val thinks = catalog.thinkExercises[lang].orEmpty()
            assertEquals("ThinkExercise count mismatch [$lang]", 21, thinks.size)
            assertEquals("ThinkExercise lesson coverage [$lang]", lessonIds, thinks.map { it.lessonId }.toSet())
            assertEquals("Duplicate think ids [$lang]", 21, thinks.map { it.id }.toSet().size)
            thinks.forEach { think ->
                assertEquals(lessonCategoryMap[think.lessonId], think.categoryId)
                assertTrue("${think.id} invalid kind ${think.kind}", think.kind in allowedKinds)
                assertTrue("${think.id} [$lang] blank idealInsight", think.idealInsight.isNotBlank())
                if (think.kind == "FEYNMAN_EXPLAIN") {
                    assertTrue("${think.id} Feynman should have empty options", think.promptsOrOptions.isEmpty())
                } else {
                    assertTrue("${think.id} needs >=3 options", think.promptsOrOptions.size >= 3)
                }
            }

            val discoveries = catalog.visualDiscoveries[lang].orEmpty()
            assertEquals("VisualDiscovery count mismatch [$lang]", 21, discoveries.size)
            assertEquals("VisualDiscovery lesson coverage [$lang]", lessonIds, discoveries.map { it.lessonId }.toSet())
            assertEquals("Duplicate discovery ids [$lang]", 21, discoveries.map { it.id }.toSet().size)
            discoveries.forEach { disc ->
                assertEquals(lessonCategoryMap[disc.lessonId], disc.categoryId)
                assertTrue("${disc.id} [$lang] blank takeaway", disc.practicalTakeaway.isNotBlank())
            }
        }

        // Cross-language ID parity
        assertEquals(
            catalog.microExperiments["id"]!!.map { it.id },
            catalog.microExperiments["en"]!!.map { it.id },
        )
        assertEquals(
            catalog.thinkExercises["id"]!!.map { it.id }.toSet(),
            catalog.thinkExercises["en"]!!.map { it.id }.toSet(),
        )
        assertEquals(
            catalog.visualDiscoveries["id"]!!.map { it.id }.toSet(),
            catalog.visualDiscoveries["en"]!!.map { it.id }.toSet(),
        )

        // Specific regression guards for fixed bilingual leaks & wc_02 alignment
        val enLateral = catalog.visualDiscoveries["en"]!!.first { it.id == "disc_lateral_reading" }
        assertFalse(enLateral.visualCueMetric.contains("Sumber"))

        val idConfounders = catalog.visualDiscoveries["id"]!!.first { it.id == "disc_confounders" }
        assertFalse(idConfounders.visualCueMetric.contains("Sample"))

        val wc02ComparisonEn = catalog.comparisons["en"]!!["wc_02"]!!
        assertTrue(
            wc02ComparisonEn.intentionalTitle.contains("Policy", ignoreCase = true) ||
                wc02ComparisonEn.title.contains("Incentives", ignoreCase = true),
        )
    }

    @Test
    fun domainEngines_scaleCleanlyTo18Lessons() {
        val categories = loadCategories()
        val lessons = loadLessons()
        val catTitles = categories.associate { it.id to it.localizations["en"]!!.title }
        val summaries = lessons.map { record ->
            val loc = record.localizations["en"]!!
            LessonSummary(
                id = record.id,
                categoryId = record.categoryId,
                categoryTitle = catTitles[record.categoryId].orEmpty(),
                title = loc.title,
                summaryIntro = loc.summaryIntro,
                estimatedMinutes = record.estimatedMinutes,
                isCompleted = false,
                isBookmarked = false,
                bestQuizScore = null,
                totalQuizQuestions = record.quizQuestions["en"]?.size ?: 0,
                isDecisionLabCompleted = false,
            )
        }

        // 1. Focus recommendations prioritize focus areas and never include completed topics prematurely
        val recs = pickRecommendedLessons(
            lessons = summaries,
            focusCategoryIds = listOf("science_technology"),
            language = AppLanguage.EN,
            limit = 3,
        )
        assertEquals(3, recs.size)
        assertTrue(recs.all { it.lesson.categoryId == "science_technology" })
        assertEquals(LessonStage.LEARN, recs.first().targetStage)

        // 2. Next loop topics stay cross-disciplinary
        val nextLoop = computeNextLoopTopics("di_01", "digital_intelligence", summaries, limit = 2)
        assertEquals(2, nextLoop.size)
        assertTrue(nextLoop.all { it.categoryId != "digital_intelligence" })

        // 3. Decision Lab spotlight picks an uncompleted topic distinct from excluded ID
        val spotlight = pickDecisionLabSpotlight(summaries, excludeLessonId = "di_01")
        assertNotNull(spotlight)
        assertFalse(spotlight!!.id == "di_01")

        // 4. Pillar progress & Core Master target scale to 21 lessons
        val catalog = loadGrowthCatalog()
        val stats = computePillarProgressStats(
            lessons = summaries.mapIndexed { idx, s -> if (idx < 9) s.copy(isCompleted = true, bestQuizScore = 3, isDecisionLabCompleted = true) else s },
            growthLogs = listOf(
                GrowthActionRecord("exp_di_01", GrowthPillar.DO, "di_01", 1_760_000_000_000L, "Tested"),
                GrowthActionRecord("think_verify_claims", GrowthPillar.THINK, "di_01", 1_760_000_000_000L, ""),
            ),
            totalExperiments = catalog.microExperiments["en"]!!.size,
            totalThinkExercises = catalog.thinkExercises["en"]!!.size,
            reflectionsCount = 9,
        )
        val discoverStat = stats.first { it.pillar == GrowthPillar.DISCOVER }
        assertEquals(43, discoverStat.percent)
        assertEquals("9/21", discoverStat.label)

        val streak = computeStreakSummary(emptyList(), AppLanguage.EN, 1_760_000_000_000L)
        val partialAchievements = computeAchievements(summaries.mapIndexed { idx, s -> if (idx == 0) s.copy(isCompleted = true) else s }, streak)
        val coreMasterPartial = partialAchievements.first { it.id == AchievementId.CORE_MASTER }
        assertEquals(21, coreMasterPartial.targetProgress)
        assertFalse(coreMasterPartial.isUnlocked)

        val allDoneAchievements = computeAchievements(summaries.map { it.copy(isCompleted = true) }, streak)
        assertTrue(allDoneAchievements.first { it.id == AchievementId.CORE_MASTER }.isUnlocked)
    }

    @Test
    fun auditIntegrity_preservesAll18IdsVerifiesReferencesAndBalancesQuizzes() {
        val lessons = loadLessons()
        val catalog = loadGrowthCatalog()

        val expectedIds = setOf(
            "di_01", "di_02", "di_03", "di_04",
            "td_01", "td_02", "td_03",
            "lp_01", "lp_02", "lp_03", "lp_04",
            "me_01", "me_02", "me_03", "me_04",
            "st_01", "st_02", "st_03",
            "wc_01", "wc_02", "wc_03",
        )
        assertEquals(expectedIds, lessons.map { it.id }.toSet())

        val retiredBrokenUrls = listOf(
            "oecd.org/finance/",
            "13-2-public-goods",
            "11-1-the-process-of-communication",
            "unep.org/explore-topics/",
            "psychology-2e/pages/12-introduction",
            "8-1-technology-today",
            "entrepreneurship/pages/5-1",
            "entrepreneurship/pages/9-1",
        )
        val paywalledDoiTokens = listOf(
            "10.1126/science",
            "10.1146/annurev-psych",
            "10.1016/0272-4944",
        )

        val indexCounts = mutableMapOf(0 to 0, 1 to 0, 2 to 0, 3 to 0)
        lessons.forEach { lesson ->
            listOf("id", "en").forEach { lang ->
                val refs = lesson.localizations[lang]!!.references
                refs.forEach { ref ->
                    val url = ref.url.orEmpty()
                    assertTrue("${lesson.id} [$lang] invalid URL $url", url.startsWith("https://"))
                    retiredBrokenUrls.forEach { bad ->
                        assertFalse("${lesson.id} [$lang] still uses retired URL $bad", url.contains(bad))
                    }
                    if (paywalledDoiTokens.any { token -> url.contains(token) }) {
                        assertTrue(
                            "${lesson.id} [$lang] paywalled DOI must disclose access limit in license",
                            ref.license.contains("paywalled", ignoreCase = true),
                        )
                    }
                }
            }

            val idQuiz = lesson.quizQuestions["id"]!!
            val enQuiz = lesson.quizQuestions["en"]!!
            assertEquals(idQuiz.size, enQuiz.size)
            idQuiz.zip(enQuiz).forEach { (idQ, enQ) ->
                assertEquals(4, idQ.options.size)
                assertEquals(4, enQ.options.size)
                assertEquals(4, idQ.options.map { it.trim() }.toSet().size)
                assertEquals(4, enQ.options.map { it.trim() }.toSet().size)
                assertEquals(
                    "ID/EN correctOptionIndex mismatch for ${idQ.id} vs ${enQ.id}",
                    idQ.correctOptionIndex,
                    enQ.correctOptionIndex,
                )
                indexCounts[idQ.correctOptionIndex] = (indexCounts[idQ.correctOptionIndex] ?: 0) + 1
            }
        }

        assertEquals(64, indexCounts.values.sum())
        (0..3).forEach { idx ->
            val count = indexCounts[idx] ?: 0
            assertTrue("Correct option index $idx distribution too skewed: $count", count >= 14)
        }

        // Regression guards for audited bilingual & cross-catalog fixes
        val wc03IdJson = json.encodeToString(lessons.first { it.id == "wc_03" }.quizQuestions["id"])
        assertFalse("English leak 'biodegradable' still present in wc_03 ID quiz", wc03IdJson.contains("biodegradable", ignoreCase = true))

        val me02IdText = json.encodeToString(lessons.first { it.id == "me_02" }.localizations["id"])
        assertFalse("Typo 'Penulis produk' still present in me_02 ID", me02IdText.contains("Penulis produk", ignoreCase = true))

        val td01IdText = json.encodeToString(lessons.first { it.id == "td_01" }.localizations["id"])
        assertTrue("td_01 ID should align with growth_catalog decision tree", td01IdText.contains("pohon keputusan", ignoreCase = true))

        val idRecovery = catalog.visualDiscoveries["id"]!!.first { it.id == "disc_deep_recovery" }
        assertFalse("Mixed jargon 'Ultradian' should not appear in disc_deep_recovery", idRecovery.visualCueTitle.contains("Ultradian", ignoreCase = true))
    }

    @Test
    fun stage4_catalogGraphAndDenseHistoryAnalyticsScaleFast() {
        val startMs = System.currentTimeMillis()
        val categories = loadCategories()
        val lessons = loadLessons()
        val catalog = loadGrowthCatalog()
        val catSummaries = categories.map { meta ->
            val loc = meta.localizations["en"]!!
            CategorySummary(
                id = meta.id,
                sortOrder = meta.sortOrder,
                iconKey = meta.iconKey,
                accentHex = meta.accentHex,
                title = loc.title,
                subtitle = loc.subtitle,
                totalLessons = lessons.count { it.categoryId == meta.id },
                completedLessons = 1,
            )
        }
        val catTitles = catSummaries.associate { it.id to it.title }
        val summaries = lessons.mapIndexed { idx, record ->
            val loc = record.localizations["en"]!!
            LessonSummary(
                id = record.id,
                categoryId = record.categoryId,
                categoryTitle = catTitles[record.categoryId].orEmpty(),
                title = loc.title,
                summaryIntro = loc.summaryIntro,
                estimatedMinutes = record.estimatedMinutes,
                isCompleted = idx < 12,
                isBookmarked = idx % 3 == 0,
                bestQuizScore = if (idx < 12) 3 else null,
                totalQuizQuestions = record.quizQuestions["en"]?.size ?: 0,
                isDecisionLabCompleted = idx < 10,
            )
        }
        val baseNow = 1_760_000_000_000L
        val denseReviewHistory = (0 until 200).map { i ->
            val lessonId = lessons[i % lessons.size].id
            ReviewHistoryRecord(
                id = (i + 1).toLong(),
                lessonId = lessonId,
                timestampEpochMs = baseNow - (200 - i) * 3_600_000L,
                scorePercent = if (i % 5 == 0) 50 else 90,
                confidence = ReviewConfidence.STEADY,
                outcome = if (i % 5 == 0) ReviewOutcome.NEEDS_REINFORCEMENT else ReviewOutcome.RECALLED_STRONG,
                assignedIntervalDays = 3,
                nextDueAtEpochMs = baseNow + 86_400_000L,
            )
        }
        val reviewStates = lessons.take(12).associate { lesson ->
            lesson.id to TopicReviewState(
                lessonId = lesson.id,
                intervalDays = 3,
                nextReviewDueAtEpochMs = baseNow - 86_400_000L,
                lastReviewedAtEpochMs = baseNow - 4 * 86_400_000L,
                reviewCount = 2,
                consecutiveSuccessCount = 1,
                totalSuccessCount = 2,
                lastScorePercent = 85,
                lastConfidence = ReviewConfidence.CONFIDENT,
                lastOutcome = ReviewOutcome.RECALLED_STRONG,
            )
        }
        val progress = lessons.take(12).associate { lesson ->
            lesson.id to UserProgressRecord(
                isCompleted = true,
                bestQuizScore = 3,
                updatedAtEpochMs = baseNow - 5 * 86_400_000L,
            )
        }
        val activity = StoredActivityData(
            progress = progress,
            reviewStates = reviewStates,
            reviewHistory = denseReviewHistory,
        )
        val analytics = computeRetentionAnalytics(
            lessons = summaries,
            activity = activity,
            growthLogs = emptyList(),
            focusCategoryIds = listOf("digital_intelligence", "money_entrepreneurship"),
            nowEpochMs = baseNow,
        )
        val graph = buildPersonalKnowledgeGraph(
            categories = catSummaries,
            lessons = summaries,
            activity = activity,
            growthLogs = emptyList(),
            focusCategoryIds = listOf("digital_intelligence", "money_entrepreneurship"),
            language = AppLanguage.EN,
            retentionAnalytics = analytics,
            nowEpochMs = baseNow,
        )
        val recs = computeCrossDomainRecommendations(
            graph = graph,
            retentionAnalytics = analytics,
            focusCategoryIds = listOf("digital_intelligence", "money_entrepreneurship"),
            language = AppLanguage.EN,
            limit = 4,
        )
        val elapsedMs = System.currentTimeMillis() - startMs

        assertEquals(21, graph.nodes.size)
        assertEquals(35, graph.connections.size)
        assertTrue(catalog.microExperiments["en"]!!.size == 21)
        assertTrue(recs.isNotEmpty())
        assertTrue("Dense catalog + graph + 200-entry analytics took too long: ${elapsedMs}ms", elapsedMs < 2000L)
    }
}
