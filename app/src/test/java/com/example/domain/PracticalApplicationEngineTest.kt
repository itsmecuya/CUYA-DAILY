package com.example.domain

import com.example.i18n.evaluationOutcomeLabel
import com.example.i18n.experimentCategoryLabel
import com.example.i18n.experimentStatusLabel
import com.example.i18n.experienceStringsForLanguage
import com.example.i18n.practicalPriorityLabel
import com.example.i18n.riskToleranceLabel
import com.example.model.ActionExperimentRecord
import com.example.model.ActionHistoryEvent
import com.example.model.ActionHistoryEventType
import com.example.model.AppLanguage
import com.example.model.CategoryMeta
import com.example.model.CategorySummary
import com.example.model.DecisionSimulationRecord
import com.example.model.ExperimentCategory
import com.example.model.ExperimentEvaluationOutcome
import com.example.model.ExperimentLifecycleStatus
import com.example.model.GrowthPillar
import com.example.model.LessonRecord
import com.example.model.LessonSummary
import com.example.model.RiskToleranceLevel
import com.example.model.StoredActivityData
import java.io.File
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PracticalApplicationEngineTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private fun locateAsset(fileName: String): File {
        val candidates = listOf(
            File("src/main/assets/lessons/$fileName"),
            File("app/src/main/assets/lessons/$fileName"),
        )
        return candidates.firstOrNull { it.exists() }
            ?: error("Could not locate asset file $fileName from ${File(".").absolutePath}")
    }

    private fun loadRealCatalog(language: AppLanguage): Pair<List<CategorySummary>, List<LessonSummary>> {
        val langKey = language.code
        val categoriesMeta = json.decodeFromString<List<CategoryMeta>>(locateAsset("categories.json").readText())
        val lessonsMeta = json.decodeFromString<List<LessonRecord>>(locateAsset("lessons.json").readText())
        val categoryTitles = categoriesMeta.associate { it.id to (it.localizations[langKey]?.title ?: it.id) }

        val summaries = lessonsMeta.map { record ->
            val loc = record.localizations[langKey] ?: error("Missing $langKey localization for ${record.id}")
            LessonSummary(
                id = record.id,
                categoryId = record.categoryId,
                categoryTitle = categoryTitles[record.categoryId].orEmpty(),
                title = loc.title,
                summaryIntro = loc.summaryIntro,
                estimatedMinutes = record.estimatedMinutes,
                isCompleted = false,
                isBookmarked = false,
                bestQuizScore = null,
                totalQuizQuestions = record.quizQuestions[langKey]?.size ?: 0,
                isDecisionLabCompleted = false,
            )
        }
        val categorySummaries = categoriesMeta.sortedBy { it.sortOrder }.map { meta ->
            val loc = meta.localizations[langKey]!!
            CategorySummary(
                id = meta.id,
                sortOrder = meta.sortOrder,
                iconKey = meta.iconKey,
                accentHex = meta.accentHex,
                title = loc.title,
                subtitle = loc.subtitle,
                totalLessons = summaries.count { it.categoryId == meta.id },
                completedLessons = 0,
            )
        }
        return categorySummaries to summaries
    }

    private fun sampleExperimentSpec(): PracticalExperimentSpec =
        CURATED_PRACTICAL_EXPERIMENT_SPECS.first().localize(AppLanguage.EN)

    @Test
    fun curatedCatalog_validatesAll18ScenariosAnd18ExperimentsAcross6DomainsAnd8Categories() {
        val (categories, lessons) = loadRealCatalog(AppLanguage.EN)
        val validTopicIds = lessons.map { it.id }.toSet()
        val domainIds = categories.map { it.id }.toSet()

        val result = validatePracticalCatalog(
            scenarios = CURATED_PRACTICAL_SCENARIO_SPECS,
            experiments = CURATED_PRACTICAL_EXPERIMENT_SPECS,
            validTopicIds = validTopicIds,
        )

        assertTrue("Expected zero validation issues, got: ${result.issues}", result.issues.isEmpty())
        assertEquals(21, result.validScenarios.size)
        assertEquals(21, result.validExperiments.size)
        assertEquals(domainIds, result.validScenarios.map { it.domainId }.toSet())
        assertEquals(domainIds, result.validExperiments.map { it.domainId }.toSet())
        assertEquals(
            ExperimentCategory.entries.toSet(),
            result.validExperiments.map { it.category }.toSet(),
        )
        assertTrue(result.validScenarios.all { it.options.size >= 3 })
        assertTrue(result.validScenarios.all { s -> s.options.all { it.supportedPriorities.isNotEmpty() } })
    }

    @Test
    fun catalogValidator_rejectsBlankDuplicateInvalidLinksAndIncompleteOptions() {
        val baseScenario = CURATED_PRACTICAL_SCENARIO_SPECS.first()
        val baseExp = CURATED_PRACTICAL_EXPERIMENT_SPECS.first()
        val validTopics = setOf("di_01", "st_01", "lp_03")

        val badScenarios = listOf(
            baseScenario,
            baseScenario.copy(), // duplicate ID
            baseScenario.copy(id = "   "), // blank ID
            baseScenario.copy(id = "bad_topic", relatedTopicIds = listOf("unknown_topic")),
            baseScenario.copy(id = "bad_opts", options = baseScenario.options.take(1)),
            baseScenario.copy(
                id = "bad_tradeoff",
                options = listOf(
                    baseScenario.options[0].copy(hardToReverseEffectsEn = ""),
                    baseScenario.options[1],
                ),
            ),
        )
        val badExperiments = listOf(
            baseExp,
            baseExp.copy(), // duplicate ID
            baseExp.copy(id = ""), // blank ID
            baseExp.copy(id = "bad_exp_topic", relatedTopicIds = listOf("missing_topic")),
            baseExp.copy(id = "bad_exp_sc", relatedScenarioIds = listOf("missing_scenario")),
            baseExp.copy(id = "bad_exp_meta", hypothesisEn = ""),
        )

        val res = validatePracticalCatalog(
            scenarios = badScenarios,
            experiments = badExperiments,
            validTopicIds = validTopics,
        )

        assertEquals(1, res.validScenarios.size)
        assertEquals(1, res.validExperiments.size)
        assertEquals(10, res.issues.size)
    }

    @Test
    fun decisionSimulator_evaluatesAlignmentStatesRiskMismatchConstraintsAndHighImpactCaveat() {
        val highImpactSpec = CURATED_PRACTICAL_SCENARIO_SPECS.first { it.highImpactAdvisoryRequired }
        val nonHighImpactSpec = CURATED_PRACTICAL_SCENARIO_SPECS.first { !it.highImpactAdvisoryRequired }
        val scenario = highImpactSpec.localize(AppLanguage.EN)
        val nonHighImpact = nonHighImpactSpec.localize(AppLanguage.EN)

        val evidenceOption = scenario.options.first { PracticalPriorityKeys.EVIDENCE in it.supportedPriorities }
        val noPriority = evaluateDecisionSimulation(
            scenario = scenario,
            chosenOption = evidenceOption,
            selectedPriorities = emptyList(),
            riskTolerance = evidenceOption.riskLevel,
            language = AppLanguage.EN,
        )
        assertEquals(PriorityAlignmentState.NO_PRIORITY_SELECTED, noPriority.alignmentState)
        assertTrue(noPriority.constraintCheckNote.isNotBlank())
        assertNotNull(noPriority.highImpactCaveat)

        val aligned = evaluateDecisionSimulation(
            scenario = scenario,
            chosenOption = evidenceOption,
            selectedPriorities = evidenceOption.supportedPriorities + evidenceOption.supportedPriorities.first(),
            riskTolerance = evidenceOption.riskLevel,
            language = AppLanguage.EN,
        )
        assertEquals(PriorityAlignmentState.ALIGNED, aligned.alignmentState)
        assertEquals(evidenceOption.supportedPriorities.distinct(), aligned.matchedPriorities)
        assertTrue(aligned.unmetPriorities.isEmpty())

        val partial = evaluateDecisionSimulation(
            scenario = scenario,
            chosenOption = evidenceOption,
            selectedPriorities = listOf(
                evidenceOption.supportedPriorities.first(),
                PracticalPriorityKeys.ALL.first { it !in evidenceOption.supportedPriorities },
            ),
            riskTolerance = RiskToleranceLevel.CAUTIOUS,
            language = AppLanguage.EN,
        )
        assertEquals(PriorityAlignmentState.PARTIAL_TRADEOFF, partial.alignmentState)
        assertEquals(1, partial.matchedPriorities.size)
        assertEquals(1, partial.unmetPriorities.size)

        val tensionPriorities = PracticalPriorityKeys.ALL.filter { it !in evidenceOption.supportedPriorities }.take(2)
        val tension = evaluateDecisionSimulation(
            scenario = scenario,
            chosenOption = evidenceOption,
            selectedPriorities = tensionPriorities,
            riskTolerance = RiskToleranceLevel.CAUTIOUS,
            language = AppLanguage.EN,
        )
        assertEquals(PriorityAlignmentState.TENSION, tension.alignmentState)

        val exploratoryOption = scenario.options.firstOrNull { it.riskLevel == RiskToleranceLevel.EXPLORATORY }
            ?: evidenceOption.copy(riskLevel = RiskToleranceLevel.EXPLORATORY)
        val cautiousMismatch = evaluateDecisionSimulation(
            scenario = nonHighImpact,
            chosenOption = exploratoryOption,
            selectedPriorities = emptyList(),
            riskTolerance = RiskToleranceLevel.CAUTIOUS,
            language = AppLanguage.EN,
        )
        assertNull(cautiousMismatch.highImpactCaveat)
        assertTrue(cautiousMismatch.riskToleranceNote.contains("cautious", ignoreCase = true))
    }

    @Test
    fun experimentLifecycle_transitionsTimestampsValidationAndCalmAbandonment() {
        val spec = sampleExperimentSpec()
        val t1 = 1_760_000_000_000L
        val t2 = t1 + 3_600_000L
        val t3 = t2 + 86_400_000L
        val t4 = t3 + 3_600_000L

        val planned = applyExperimentLifecycleTransition(spec, null, ExperimentLifecycleStatus.PLANNED, nowEpochMs = t1, language = AppLanguage.ID)
        assertFalse(planned.wasDuplicateOrNoOp)
        assertEquals(t1, planned.updatedRecord?.plannedAtEpochMs)
        assertEquals(ActionHistoryEventType.EXPERIMENT_PLANNED, planned.historyEvent?.eventType)

        val started = applyExperimentLifecycleTransition(spec, planned.updatedRecord, ExperimentLifecycleStatus.STARTED, nowEpochMs = t2, language = AppLanguage.ID)
        assertEquals(t1, started.updatedRecord?.plannedAtEpochMs)
        assertEquals(t2, started.updatedRecord?.startedAtEpochMs)
        assertEquals(ActionHistoryEventType.EXPERIMENT_STARTED, started.historyEvent?.eventType)

        val completed = applyExperimentLifecycleTransition(spec, started.updatedRecord, ExperimentLifecycleStatus.COMPLETED, nowEpochMs = t3, language = AppLanguage.ID)
        assertEquals(t3, completed.updatedRecord?.completedAtEpochMs)
        assertEquals(ActionHistoryEventType.EXPERIMENT_COMPLETED, completed.historyEvent?.eventType)

        // Evaluating without outcome OR outcome note must fail validation cleanly
        val invalidEvalId = applyExperimentLifecycleTransition(
            spec = spec,
            existing = completed.updatedRecord,
            targetStatus = ExperimentLifecycleStatus.EVALUATED,
            actualOutcomeNote = "   ",
            evaluationOutcome = null,
            nowEpochMs = t4,
            language = AppLanguage.ID,
        )
        assertTrue(invalidEvalId.wasDuplicateOrNoOp)
        assertNull(invalidEvalId.updatedRecord)
        assertNull(invalidEvalId.historyEvent)
        assertNotNull(invalidEvalId.validationError)

        val evaluated = applyExperimentLifecycleTransition(
            spec = spec,
            existing = completed.updatedRecord,
            targetStatus = ExperimentLifecycleStatus.EVALUATED,
            actualOutcomeNote = "Berhasil menahan 3 forward.",
            evaluationOutcome = ExperimentEvaluationOutcome.HELPFUL_KEEP,
            obstacleNote = "Judul provokatif",
            reflectionNote = "Jeda 30 detik cukup",
            nowEpochMs = t4,
            language = AppLanguage.ID,
        )
        assertFalse(evaluated.wasDuplicateOrNoOp)
        assertEquals(t4, evaluated.updatedRecord?.evaluatedAtEpochMs)
        assertEquals(ExperimentEvaluationOutcome.HELPFUL_KEEP, evaluated.updatedRecord?.evaluationOutcome)
        assertEquals(ActionHistoryEventType.EXPERIMENT_EVALUATED, evaluated.historyEvent?.eventType)

        // Calm non-shaming abandonment fallback
        val abandoned = applyExperimentLifecycleTransition(
            spec = spec,
            existing = started.updatedRecord,
            targetStatus = ExperimentLifecycleStatus.ABANDONED,
            abandonedReason = "",
            nowEpochMs = t3,
            language = AppLanguage.EN,
        )
        assertEquals(t3, abandoned.updatedRecord?.abandonedAtEpochMs)
        assertEquals(ActionHistoryEventType.EXPERIMENT_ABANDONED, abandoned.historyEvent?.eventType)
        assertTrue(abandoned.historyEvent!!.summary.contains("Paused", ignoreCase = true))
    }

    @Test
    fun duplicateActionPrevention_blocksNoOpTransitionsAndSuppressesDuplicateHistoryOnNoteEdits() {
        val spec = sampleExperimentSpec()
        val t1 = 1_760_000_000_000L
        val t2 = t1 + 5_000L

        val eval1 = applyExperimentLifecycleTransition(
            spec = spec,
            existing = null,
            targetStatus = ExperimentLifecycleStatus.EVALUATED,
            actualOutcomeNote = "Kept the pause habit",
            evaluationOutcome = ExperimentEvaluationOutcome.HELPFUL_KEEP,
            nowEpochMs = t1,
            language = AppLanguage.EN,
        )
        assertFalse(eval1.wasDuplicateOrNoOp)
        assertNotNull(eval1.historyEvent)

        // Exact repeat -> strict no-op, zero history event
        val exactRepeat = applyExperimentLifecycleTransition(
            spec = spec,
            existing = eval1.updatedRecord,
            targetStatus = ExperimentLifecycleStatus.EVALUATED,
            actualOutcomeNote = "  Kept the pause habit  ",
            evaluationOutcome = ExperimentEvaluationOutcome.HELPFUL_KEEP,
            nowEpochMs = t2,
            language = AppLanguage.EN,
        )
        assertTrue(exactRepeat.wasDuplicateOrNoOp)
        assertNull(exactRepeat.historyEvent)
        assertEquals(eval1.updatedRecord, exactRepeat.updatedRecord)

        // Updating reflection note while remaining EVALUATED updates record without duplicate history event
        val noteEdit = applyExperimentLifecycleTransition(
            spec = spec,
            existing = eval1.updatedRecord,
            targetStatus = ExperimentLifecycleStatus.EVALUATED,
            actualOutcomeNote = "Kept the pause habit",
            evaluationOutcome = ExperimentEvaluationOutcome.HELPFUL_KEEP,
            reflectionNote = "Works best in family chats",
            nowEpochMs = t2,
            language = AppLanguage.EN,
        )
        assertFalse(noteEdit.wasDuplicateOrNoOp)
        assertNull(noteEdit.historyEvent)
        assertEquals("Works best in family chats", noteEdit.updatedRecord?.reflectionNote)
        assertEquals(t1, noteEdit.updatedRecord?.evaluatedAtEpochMs)
    }

    @Test
    fun knowledgeToActionConnections_andActionHistoryFiltersLinkAll18TopicsProperly() {
        val (_, lessons) = loadRealCatalog(AppLanguage.EN)

        lessons.forEach { lesson ->
            assertTrue(
                "Lesson ${lesson.id} should map to >=1 practical scenario",
                scenariosForLesson(lesson.id, AppLanguage.EN).isNotEmpty(),
            )
            assertTrue(
                "Lesson ${lesson.id} should map to >=1 practical experiment",
                experimentsForLesson(lesson.id, AppLanguage.EN).isNotEmpty(),
            )
        }

        val now = 1_760_000_000_000L
        val emptyInsights = computePracticalGrowthInsights(StoredActivityData(), lessons, AppLanguage.EN, now)
        assertEquals(1, emptyInsights.size)
        assertEquals(InsightDataSufficiency.INSUFFICIENT, emptyInsights.first().dataSufficiency)
        assertNotNull(emptyInsights.first().targetScenarioId)

        val activeActivity = StoredActivityData(
            decisionSimulations = mapOf(
                "prac_di_family_health_forward" to DecisionSimulationRecord(
                    scenarioId = "prac_di_family_health_forward",
                    domainId = "digital_intelligence",
                    relatedTopicIds = listOf("di_01"),
                    selectedOptionId = "opt_verify_kindly",
                    reflectionNote = "",
                    updatedAtEpochMs = now,
                ),
            ),
            actionExperiments = mapOf(
                "exp_crit_sift_pause" to ActionExperimentRecord(
                    experimentId = "exp_crit_sift_pause",
                    domainId = "digital_intelligence",
                    relatedLessonIds = listOf("di_01", "st_01"),
                    status = ExperimentLifecycleStatus.EVALUATED,
                    evaluationOutcome = ExperimentEvaluationOutcome.HELPFUL_KEEP,
                    actualOutcomeNote = "Verified two claims",
                    updatedAtEpochMs = now,
                ),
                "exp_sec_least_privilege" to ActionExperimentRecord(
                    experimentId = "exp_sec_least_privilege",
                    domainId = "digital_intelligence",
                    relatedLessonIds = listOf("di_02", "st_02"),
                    status = ExperimentLifecycleStatus.STARTED,
                    updatedAtEpochMs = now - 2L * 24 * 60 * 60 * 1000L,
                ),
            ),
        )
        val activeInsights = computePracticalGrowthInsights(activeActivity, lessons, AppLanguage.EN, now)
        assertTrue(activeInsights.any { it.id == "practical_eval_pending" && it.opensActionHistory })
        assertTrue(activeInsights.any { it.id == "practical_decision_reflect" && it.targetScenarioId == "prac_di_family_health_forward" })
        assertTrue(activeInsights.any { it.id == "practical_transfer_to_topic" && it.targetLessonId == "di_01" })

        val dayMs = 24L * 60L * 60L * 1000L
        val events = listOf(
            ActionHistoryEvent(1L, "digital_intelligence", listOf("di_01"), "exp_crit_sift_pause", ActionHistoryEventType.EXPERIMENT_STARTED, "T1", statusTag = "STARTED", timestampEpochMs = now - 2 * dayMs),
            ActionHistoryEvent(2L, "money_entrepreneurship", listOf("me_01"), "exp_fin_cashflow_opportunity", ActionHistoryEventType.EXPERIMENT_EVALUATED, "T2", statusTag = "EVALUATED", timestampEpochMs = now - 12 * dayMs),
            ActionHistoryEvent(3L, "science_technology", listOf("st_01"), "exp_crit_causation_checklist", ActionHistoryEventType.EXPERIMENT_COMPLETED, "T3", statusTag = "COMPLETED", timestampEpochMs = now - 40 * dayMs),
        )
        assertEquals(1, filterActionHistory(events, dateRange = ActionDateRangeFilter.LAST_7_DAYS, nowEpochMs = now).size)
        assertEquals(2, filterActionHistory(events, dateRange = ActionDateRangeFilter.LAST_30_DAYS, nowEpochMs = now).size)
        assertEquals(1, filterActionHistory(events, domainId = "money_entrepreneurship", statusFilter = ExperimentLifecycleStatus.EVALUATED, topicId = "me_01").size)
    }

    @Test
    fun metricsIntegrity_separatesPracticalOutcomesFromLessonCompletionAndTopicMastery() {
        val (categories, lessons) = loadRealCatalog(AppLanguage.EN)
        val now = 1_760_000_000_000L

        val activityWithPracticalOnly = StoredActivityData(
            decisionSimulations = mapOf(
                "prac_di_family_health_forward" to DecisionSimulationRecord(
                    scenarioId = "prac_di_family_health_forward",
                    domainId = "digital_intelligence",
                    selectedOptionId = "opt_a",
                    reflectionNote = "Checked source",
                    updatedAtEpochMs = now,
                ),
                // Draft only (no chosen option) must NOT count as simulated decision
                "prac_td_upskill_program_choice" to DecisionSimulationRecord(
                    scenarioId = "prac_td_upskill_program_choice",
                    domainId = "thinking_decision_making",
                    identifiedProblem = "Draft note only",
                    selectedOptionId = null,
                    updatedAtEpochMs = now,
                ),
            ),
            actionExperiments = mapOf(
                "exp_crit_sift_pause" to ActionExperimentRecord(
                    experimentId = "exp_crit_sift_pause",
                    status = ExperimentLifecycleStatus.EVALUATED,
                    evaluationOutcome = ExperimentEvaluationOutcome.HELPFUL_KEEP,
                    actualOutcomeNote = "Worked",
                    updatedAtEpochMs = now,
                ),
                "exp_sec_least_privilege" to ActionExperimentRecord(
                    experimentId = "exp_sec_least_privilege",
                    status = ExperimentLifecycleStatus.ABANDONED,
                    abandonedReason = "Too busy",
                    updatedAtEpochMs = now,
                ),
            ),
        )

        val metrics = computePracticalMetricsSummary(activityWithPracticalOnly)
        assertEquals(21, metrics.totalScenarios)
        assertEquals(21, metrics.totalExperiments)
        assertEquals(1, metrics.simulatedDecisionsCount)
        assertEquals(1, metrics.decisionsWithReflectionCount)
        assertEquals(1, metrics.evaluatedCount)
        assertEquals(1, metrics.evaluatedHelpfulCount)
        assertEquals(1, metrics.abandonedCount)
        assertTrue(metrics.hasAnyPracticalActivity)

        val pillars = computePillarProgressStats(
            lessons = lessons,
            growthLogs = emptyList(),
            totalExperiments = 21,
            totalThinkExercises = 21,
            reflectionsCount = 0,
        )
        assertEquals(0, pillars.first { it.pillar == GrowthPillar.DISCOVER }.completed)

        val retention = computeRetentionAnalytics(lessons, activityWithPracticalOnly, emptyList(), emptyList(), now)
        assertEquals(0, retention.completedCount)
        assertEquals(0, retention.masteredCount)
        assertEquals(0, retention.retainedOnlyCount)

        val graph = buildPersonalKnowledgeGraph(
            categories = categories,
            lessons = lessons,
            activity = activityWithPracticalOnly,
            growthLogs = emptyList(),
            focusCategoryIds = emptyList(),
            language = AppLanguage.EN,
            retentionAnalytics = retention,
            nowEpochMs = now,
        )
        assertTrue(graph.nodes.all { it.status == TopicNodeStatus.NOT_STARTED })
    }

    @Test
    fun bilingualLocalization_hasCompleteDistinctIdAndEnPracticalCopyAndLabels() {
        val idExp = experienceStringsForLanguage(AppLanguage.ID)
        val enExp = experienceStringsForLanguage(AppLanguage.EN)

        assertNotEquals(idExp.practical.simulatorTitle, enExp.practical.simulatorTitle)
        assertNotEquals(idExp.practical.actionHistoryTitle, enExp.practical.actionHistoryTitle)
        assertNotEquals(idExp.practical.experimentSectionTitle, enExp.practical.experimentSectionTitle)
        assertNotEquals(idExp.practical.progressPracticalTitle, enExp.practical.progressPracticalTitle)

        PracticalPriorityKeys.ALL.forEach { key ->
            val idLabel = practicalPriorityLabel(idExp, key)
            val enLabel = practicalPriorityLabel(enExp, key)
            assertTrue(idLabel.isNotBlank() && enLabel.isNotBlank())
            assertNotEquals(idLabel, enLabel)
        }
        RiskToleranceLevel.entries.forEach { level ->
            assertNotEquals(riskToleranceLabel(idExp, level), riskToleranceLabel(enExp, level))
        }
        ExperimentLifecycleStatus.entries.forEach { st ->
            assertNotEquals(experimentStatusLabel(idExp, st), experimentStatusLabel(enExp, st))
        }
        ExperimentCategory.entries.forEach { cat ->
            assertNotEquals(experimentCategoryLabel(idExp, cat), experimentCategoryLabel(enExp, cat))
        }
        ExperimentEvaluationOutcome.entries.forEach { ev ->
            assertNotEquals(evaluationOutcomeLabel(idExp, ev), evaluationOutcomeLabel(enExp, ev))
        }

        CURATED_PRACTICAL_SCENARIO_SPECS.forEach { spec ->
            val scId = spec.localize(AppLanguage.ID)
            val scEn = spec.localize(AppLanguage.EN)
            assertNotEquals(scId.title, scEn.title)
            assertNotEquals(scId.situation, scEn.situation)
            assertEquals(scId.options.size, scEn.options.size)
            scId.options.zip(scEn.options).forEach { (oId, oEn) ->
                assertNotEquals(oId.label, oEn.label)
                assertNotEquals(oId.tradeOffSummary, oEn.tradeOffSummary)
            }
        }
        CURATED_PRACTICAL_EXPERIMENT_SPECS.forEach { spec ->
            val eId = spec.localize(AppLanguage.ID)
            val eEn = spec.localize(AppLanguage.EN)
            assertNotEquals(eId.title, eEn.title)
            assertNotEquals(eId.intendedAction, eEn.intendedAction)
            assertTrue(eId.expectedObstacles.isNotEmpty() && eEn.expectedObstacles.isNotEmpty())
        }
    }
}
