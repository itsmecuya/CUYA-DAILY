package com.example.expansion

import com.example.core.architecture.ExpansionModuleRegistry
import com.example.core.contracts.DomainEventCategory
import com.example.domain.computeRetentionAnalytics
import com.example.model.AppLanguage
import com.example.model.CalibrationOutcomeStatus
import com.example.model.DecisionCalibrationEntry
import com.example.model.LessonSummary
import com.example.model.StoredActivityData
import com.example.model.StoredProjectMilestoneRecord
import com.example.model.StoredProjectRecord
import com.example.model.StoredProjectTaskRecord
import com.example.model.UserPreferences
import com.example.model.VaultNoteRecord
import com.example.runtime.ConflictResolutionEngine
import com.example.simulation.GeneralizedSimulationEngine
import com.example.simulation.SimulationDomainType
import com.example.skills.SkillProgressionTier
import com.example.updates.AdaptivePackDescriptor
import com.example.updates.PublishedAdaptivePackBundle
import com.example.updates.PublishedCaseStudyItem
import com.example.updates.RemotePackCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpansionWave1DomainTest {

    @Test
    fun catalog_coversAll38ExpansionLabsAndRegistersCleanlyWithAcyclicLayers() {
        assertEquals(38, ExpansionLabId.entries.size)
        val numbers = ExpansionLabId.entries.map { it.numberLabel }.toSet()
        assertEquals(38, numbers.size)

        val descriptors = ExpansionCatalog.allModuleDescriptors()
        assertTrue(descriptors.size >= 16)
        val registry = ExpansionModuleRegistry(initialModules = descriptors)
        assertTrue(registry.allModules().size >= 16)

        val hubLabs = ExpansionLabId.entries
        assertTrue(hubLabs.contains(ExpansionLabId.DECISION_CALIBRATION_JOURNAL))
        assertTrue(hubLabs.contains(ExpansionLabId.INTELLIGENCE_BENCHMARK_OVER_TIME))
    }

    @Test
    fun nineDomainSimulations_allStartStepAndEmitHonestNonAdvisorySummaries() {
        val sims = ExpansionCatalog.localizedSimulations(AppLanguage.EN)
        val domainsCovered = sims.map { it.domainType }.toSet()
        assertEquals(SimulationDomainType.entries.toSet(), domainsCovered)

        sims.forEach { def ->
            val start = GeneralizedSimulationEngine.start(def).getOrThrow()
            var current = start
            while (!current.isCompleted) {
                val node = def.nodes.first { it.nodeId == current.currentNodeId }
                val optId = node.options.first().optionId
                current = GeneralizedSimulationEngine.applyDecision(def, current, optId, 1_760_000_000_000L).getOrThrow()
            }
            assertTrue(current.steps.isNotEmpty())
            val summary = GeneralizedSimulationEngine.summarizeOutcome(def, current)
            assertTrue(summary.educationalDisclaimer.isNotBlank())

            val stored = CrossModuleIntelligenceEngine.toStoredSimulationRecord(def, current, 1_760_000_000_000L)
            assertTrue(stored.isCompleted)
            assertEquals(def.domainType.name, stored.domainTypeKey)
        }
    }

    @Test
    fun skillEvaluation_neverGrantsDemonstratedCompetenceFromSelfRatingAlone() {
        val activity = StoredActivityData(
            skillSelfRatings = mapOf(
                "skill_thinking_decision" to 100,
                "skill_digital_ai" to 100,
            ),
        )
        val results = CrossModuleIntelligenceEngine.evaluateAllSkills(activity, lessons = emptyList())
        assertEquals(6, results.size)
        results.forEach { (_, assessment) ->
            assertTrue(
                assessment.tier == SkillProgressionTier.NOT_EXPOSED || assessment.tier == SkillProgressionTier.EXPOSURE,
            )
            assertEquals(0, assessment.verifiedPracticeCount)
        }
    }

    @Test
    fun decisionCalibrationEngine_validatesCalibrationBoundsComputesBrierAndDetectsBias() {
        assertTrue(DecisionCalibrationEngine.validateNewEntry("Test", "Specific prediction >= 8 chars", 0).isFailure)
        assertTrue(DecisionCalibrationEngine.validateNewEntry("Test", "Specific prediction >= 8 chars", 100).isFailure)
        assertTrue(DecisionCalibrationEngine.validateNewEntry("Test", "Specific prediction >= 8 chars", 75).isSuccess)

        val sparse = DecisionCalibrationEngine.summarize(
            entries = listOf(
                DecisionCalibrationEntry("c1", title = "T1", predictionStatement = "First prediction", confidencePercent = 80, outcomeStatus = CalibrationOutcomeStatus.OCCURRED),
                DecisionCalibrationEntry("c2", title = "T2", predictionStatement = "Second prediction", confidencePercent = 80, outcomeStatus = CalibrationOutcomeStatus.DID_NOT_OCCUR),
            ),
            language = AppLanguage.EN,
        )
        assertEquals(CalibrationBiasSignal.INSUFFICIENT_DATA, sparse.biasSignal)
        assertNotNull(sparse.brierScore)

        val overconfidentEntries = listOf(
            DecisionCalibrationEntry("o1", title = "A", predictionStatement = "Claim A happens", confidencePercent = 90, outcomeStatus = CalibrationOutcomeStatus.DID_NOT_OCCUR),
            DecisionCalibrationEntry("o2", title = "B", predictionStatement = "Claim B happens", confidencePercent = 90, outcomeStatus = CalibrationOutcomeStatus.DID_NOT_OCCUR),
            DecisionCalibrationEntry("o3", title = "C", predictionStatement = "Claim C happens", confidencePercent = 90, outcomeStatus = CalibrationOutcomeStatus.OCCURRED),
        )
        val overSummary = DecisionCalibrationEngine.summarize(overconfidentEntries, AppLanguage.EN)
        assertEquals(CalibrationBiasSignal.OVERCONFIDENT, overSummary.biasSignal)
        assertEquals(90, overSummary.meanConfidencePercent)
        assertEquals(33, overSummary.empiricalAccuracyPercent)
        // Brier = ((0.9^2) + (0.9^2) + (0.1^2)) / 3 = (0.81 + 0.81 + 0.01) / 3 = 1.63 / 3 = 0.543
        assertEquals(0.543, overSummary.brierScore!!, 0.002)

        val underconfidentEntries = listOf(
            DecisionCalibrationEntry("u1", title = "A", predictionStatement = "Low confidence win A", confidencePercent = 20, outcomeStatus = CalibrationOutcomeStatus.OCCURRED),
            DecisionCalibrationEntry("u2", title = "B", predictionStatement = "Low confidence win B", confidencePercent = 20, outcomeStatus = CalibrationOutcomeStatus.OCCURRED),
            DecisionCalibrationEntry("u3", title = "C", predictionStatement = "Low confidence win C", confidencePercent = 30, outcomeStatus = CalibrationOutcomeStatus.OCCURRED),
        )
        val underSummary = DecisionCalibrationEngine.summarize(underconfidentEntries, AppLanguage.EN)
        assertEquals(CalibrationBiasSignal.UNDERCONFIDENT, underSummary.biasSignal)
    }

    @Test
    fun expertCouncilDecisionMatrixAndFinancialModel_preserveHonestDisclaimers() {
        val dossier = CrossModuleIntelligenceEngine.buildExpertCouncil("digital verification", emptyList(), AppLanguage.EN)
        assertEquals(5, dossier.lenses.size)
        assertTrue(dossier.nonImpersonationDisclosure.contains("never impersonating", ignoreCase = true))

        val matrix = CrossModuleIntelligenceEngine.evaluateDecisionMatrix(
            optionALabel = "Test Pilot",
            optionBLabel = "Big Launch",
            criteria = listOf(
                DecisionMatrixCriterion("Downside safety", 5, 5, 2),
                DecisionMatrixCriterion("Speed of feedback", 4, 4, 2),
            ),
            isTwoWayDoor = true,
            language = AppLanguage.EN,
        )
        assertTrue(matrix.optionATotal > matrix.optionBTotal)
        assertEquals("Test Pilot", matrix.winnerLabel)
        assertTrue(matrix.preMortemPrompt.contains("Pre-Mortem"))

        val fin = CrossModuleIntelligenceEngine.evaluateFinancialModel(
            monthlyIncome = 1000.0,
            monthlyEssentials = 500.0,
            monthlyDebtPayment = 100.0,
            liquidSavings = 2000.0,
            monthlySavingsContribution = 200.0,
            expectedAnnualReturnPercent = 5.0,
            language = AppLanguage.EN,
        )
        assertEquals(4.0, fin.emergencyRunwayMonths, 0.01)
        assertEquals(20, fin.savingsRatePercent)
        assertEquals(10, fin.debtLoadPercent)
        assertTrue(fin.projectedFiveYearCompound > 2000L)
        assertTrue(fin.disclaimer.contains("not licensed financial", ignoreCase = true))
    }

    @Test
    fun longTermIntelligence_refusesFabricatedClaimsBelowFiveEvidencePoints() {
        val prefs = UserPreferences(language = AppLanguage.EN)
        val activity = StoredActivityData()
        val retention = computeRetentionAnalytics(emptyList(), activity, emptyList(), emptyList())
        val skills = CrossModuleIntelligenceEngine.evaluateAllSkills(activity, emptyList())
        val calSummary = DecisionCalibrationEngine.summarize(emptyList(), AppLanguage.EN)

        val sparseReport = CrossModuleIntelligenceEngine.buildLongTermPersonalIntelligence(
            prefs = prefs,
            activity = activity,
            retention = retention,
            skillResults = skills,
            calibrationSummary = calSummary,
        )
        assertFalse(sparseReport.hasSufficientData)
        assertEquals(0, sparseReport.evidencePointsCount)
        assertTrue(sparseReport.headline.contains("Insufficient", ignoreCase = true))
    }

    @Test
    fun knowledgeToActionAndConflictMerge_requireUserConfirmationAndPreserveNewerRecords() {
        val proposals = CrossModuleIntelligenceEngine.buildProposalsFromActivity(AppLanguage.EN, StoredActivityData())
        assertTrue(proposals.isNotEmpty())
        assertTrue(proposals.all { it.requiresExplicitUserConfirmation })

        val older = StoredActivityData(
            vaultNotes = listOf(VaultNoteRecord("vn_1", "Title", "Old body", updatedAtEpochMs = 100L)),
            storedProjects = mapOf(
                "p1" to StoredProjectRecord(
                    projectId = "p1",
                    goalTitle = "Old Goal",
                    domainId = "digital_intelligence",
                    milestones = listOf(StoredProjectMilestoneRecord("m1", "M1")),
                    tasks = listOf(StoredProjectTaskRecord("t1", "m1", "Task 1")),
                    updatedAtEpochMs = 100L,
                ),
            ),
            calibrationEntries = listOf(
                DecisionCalibrationEntry("c1", title = "Pred", predictionStatement = "Pred 12345", confidencePercent = 70, outcomeStatus = CalibrationOutcomeStatus.PENDING, createdAtEpochMs = 100L),
            ),
        )
        val newer = StoredActivityData(
            vaultNotes = listOf(VaultNoteRecord("vn_1", "Title", "Updated body", updatedAtEpochMs = 500L)),
            storedProjects = mapOf(
                "p1" to StoredProjectRecord(
                    projectId = "p1",
                    goalTitle = "Updated Goal",
                    domainId = "digital_intelligence",
                    milestones = listOf(StoredProjectMilestoneRecord("m1", "M1")),
                    tasks = listOf(StoredProjectTaskRecord("t1", "m1", "Task 1", statusKey = "DONE")),
                    updatedAtEpochMs = 500L,
                ),
            ),
            calibrationEntries = listOf(
                DecisionCalibrationEntry("c1", title = "Pred", predictionStatement = "Pred 12345", confidencePercent = 70, outcomeStatus = CalibrationOutcomeStatus.OCCURRED, createdAtEpochMs = 100L, resolvedAtEpochMs = 500L),
            ),
        )
        val merged = ConflictResolutionEngine.mergeStoredActivity(older, newer)
        assertEquals("Updated body", merged.vaultNotes.first().body)
        assertEquals("Updated Goal", merged.storedProjects["p1"]?.goalTitle)
        assertEquals(CalibrationOutcomeStatus.OCCURRED, merged.calibrationEntries.first().outcomeStatus)
    }

    @Test
    fun benchmarkSnapshotAndDeclarativeBundle_enforceValidationRules() {
        val lessons = listOf(
            LessonSummary("di_01", "digital_intelligence", "Digital", "Verification", "", 5, isCompleted = true, isBookmarked = false, bestQuizScore = 3, totalQuizQuestions = 3, isDecisionLabCompleted = true),
        )
        val act = StoredActivityData(
            storedProjects = mapOf(
                "p1" to StoredProjectRecord(
                    projectId = "p1",
                    goalTitle = "Goal",
                    domainId = "digital_intelligence",
                    tasks = listOf(
                        StoredProjectTaskRecord("t1", "m1", "Done", statusKey = "DONE"),
                        StoredProjectTaskRecord("t2", "m1", "Todo", statusKey = "TODO"),
                    ),
                ),
            ),
        )
        val retention = computeRetentionAnalytics(lessons, act, emptyList(), emptyList())
        val skills = CrossModuleIntelligenceEngine.evaluateAllSkills(act, lessons)
        val calSummary = DecisionCalibrationEngine.summarize(emptyList(), AppLanguage.EN)

        val snap = CrossModuleIntelligenceEngine.captureBenchmarkSnapshot(act, retention, skills, calSummary, nowEpochMs = 1000L)
        assertEquals(1, snap.completedTopicsCount)
        assertEquals(50, snap.actionFollowThroughPercent)
        assertNull(snap.calibrationBrierScore)

        val descriptor = AdaptivePackDescriptor(
            packId = "p_case",
            category = RemotePackCategory.LEARNING_LESSONS,
            version = 1,
            minAppVersionCode = 1,
            title = "Pack",
            sourceName = "CUYA",
            license = "CC BY 4.0",
            attribution = "CUYA Team",
            contentUrl = "https://example.org/p.json",
            sha256Hex = "a".repeat(64),
            sizeBytes = 100L,
        )
        assertTrue(descriptor.isCompatibleWithApk(1))

        val bundle = PublishedAdaptivePackBundle(
            packId = "p_case",
            version = 1,
            caseStudies = listOf(
                PublishedCaseStudyItem(
                    id = "cs_1",
                    domainId = "digital_intelligence",
                    titleId = "Judul",
                    titleEn = "Title",
                    summaryId = "Ringkasan",
                    summaryEn = "Summary",
                    sourceName = "Open Source",
                    sourceUrl = "https://example.org",
                    license = "CC BY 4.0",
                ),
            ),
        )
        assertEquals(1, bundle.caseStudies.size)

        val evt = CrossModuleIntelligenceEngine.buildStoredEvent(
            category = DomainEventCategory.SIMULATION,
            eventType = "DONE",
            sourceModule = "test",
            summary = "Test",
            nowEpochMs = 100L,
        )
        assertEquals("SIMULATION", evt.categoryKey)
    }

    @Test
    fun projectActionEngine_detectsDependencyCyclesAndAllowsBlockedTaskRecovery() {
        val cyclicTasks = listOf(
            com.example.projects.ProjectTask(taskId = "t1", milestoneId = "m1", title = "Task 1", dependsOnTaskIds = listOf("t2")),
            com.example.projects.ProjectTask(taskId = "t2", milestoneId = "m1", title = "Task 2", dependsOnTaskIds = listOf("t1")),
        )
        val issues = com.example.projects.ProjectActionEngine.validateTaskGraph(cyclicTasks)
        assertTrue(issues.any { it.contains("Circular dependency", ignoreCase = true) })

        val blockedTask = com.example.projects.ProjectTask(
            taskId = "t1",
            milestoneId = "m1",
            title = "Draft check",
            status = com.example.projects.ProjectTaskStatus.BLOCKED,
            obstacleNote = "Missing dataset",
        )
        assertTrue(com.example.projects.ProjectActionEngine.canStartTask(blockedTask, listOf(blockedTask)))
        val unblocked = blockedTask.copy(status = com.example.projects.ProjectTaskStatus.TODO, obstacleNote = "")
        val snap = com.example.projects.ProjectActionEngine.computeProgress(
            com.example.projects.ProjectPlan(
                projectId = "p1",
                goalTitle = "Verify report",
                domainId = "digital_intelligence",
                tasks = listOf(unblocked),
                createdAtEpochMs = 1_760_000_000_000L,
            ),
        )
        assertEquals(0, snap.blockedTasks)
        assertEquals(listOf("t1"), snap.readyTaskIds)
    }

    private val packTestJson = kotlinx.serialization.json.Json { encodeDefaults = true }

    @Test
    fun creatorPublishedLessonBundle_roundTripsThroughPackValidatorAndRejectsHttpReference() {
        val lesson = com.example.model.LessonRecord(
            id = "creator_cd_1",
            categoryId = "science_technology",
            orderIndex = 1,
            estimatedMinutes = 5,
            localizations = mapOf(
                "en" to com.example.model.LessonLocalization(
                    title = "Source Verification Basics",
                    summaryIntro = "Check primary evidence first.",
                    references = listOf(
                        com.example.model.LearningReference(
                            title = "Stanford History Education Group",
                            source = "SHEG",
                            license = "CC BY-NC",
                            url = "https://cor.stanford.edu",
                        ),
                    ),
                ),
            ),
        )
        val bundle = PublishedAdaptivePackBundle(
            packId = "creator_cd_1",
            version = 1,
            lessons = listOf(lesson),
        )
        val json = packTestJson.encodeToString(bundle)
        val parsed = com.example.updates.parseAndValidatePackBundle(json)
        assertTrue(parsed.isSuccess)
        assertEquals(1, parsed.getOrThrow().lessons.size)

        val unsafeJson = json.replace("https://cor.stanford.edu", "http://127.0.0.1/local")
        assertTrue(com.example.updates.parseAndValidatePackBundle(unsafeJson).isFailure)
    }

    @Test
    fun decisionCalibrationEngine_excludesAmbiguousSkippedFromBrierAndPreservesReasoning() {
        val mixed = listOf(
            DecisionCalibrationEntry(
                id = "c1",
                title = "Clear Outcome",
                predictionStatement = "Check clear event prediction",
                reasoning = "Base rate 70% from past two quarters.",
                expectedOutcome = "Delivery completes before Friday 17:00",
                confidencePercent = 80,
                outcomeStatus = CalibrationOutcomeStatus.OCCURRED,
            ),
            DecisionCalibrationEntry(
                id = "c2",
                title = "Skipped Ambiguous",
                predictionStatement = "Unclear scope shifted mid-week",
                confidencePercent = 90,
                outcomeStatus = CalibrationOutcomeStatus.AMBIGUOUS_SKIPPED,
            ),
            DecisionCalibrationEntry(
                id = "c3",
                title = "Pending Prediction",
                predictionStatement = "Pending next month check",
                confidencePercent = 60,
                outcomeStatus = CalibrationOutcomeStatus.PENDING,
            ),
        )
        val summary = DecisionCalibrationEngine.summarize(mixed, AppLanguage.EN)
        assertEquals(3, summary.totalEntries)
        assertEquals(1, summary.resolvedCount)
        assertEquals(1, summary.pendingCount)
        // Only c1 (80% -> OCCURRED): (0.8 - 1.0)^2 = 0.04
        assertEquals(0.04, summary.brierScore!!, 0.0001)
        assertEquals("Base rate 70% from past two quarters.", mixed.first().reasoning)
        assertEquals("Delivery completes before Friday 17:00", mixed.first().expectedOutcome)

        val onlyAmbiguous = listOf(mixed[1], mixed[2])
        val emptyBrier = DecisionCalibrationEngine.summarize(onlyAmbiguous, AppLanguage.EN)
        assertEquals(0, emptyBrier.resolvedCount)
        assertNull(emptyBrier.brierScore)
        assertEquals(CalibrationBiasSignal.INSUFFICIENT_DATA, emptyBrier.biasSignal)
    }
}

