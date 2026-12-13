package com.example.expansion

import com.example.domain.RetentionAnalyticsSummary
import com.example.domain.RetentionTrendDirection
import com.example.integrations.CUYA_BACKUP_SCHEMA_VERSION
import com.example.integrations.decodeAndValidateBackup
import com.example.integrations.encodeCuyaBackup
import com.example.model.AppLanguage
import com.example.model.CalibrationOutcomeStatus
import com.example.model.DecisionCalibrationEntry
import com.example.model.DecisionSimulationRecord
import com.example.model.GrowthActionRecord
import com.example.model.GrowthPillar
import com.example.model.StoredActivityData
import com.example.model.StoredProjectMilestoneRecord
import com.example.model.StoredProjectRecord
import com.example.model.StoredProjectTaskRecord
import com.example.model.StoredSimulationRecord
import com.example.model.UserPreferences
import com.example.model.VaultNoteRecord
import com.example.skills.SkillAssessmentEvaluator
import com.example.skills.SkillDefinition
import com.example.skills.SkillProgressionTier
import com.example.skills.localizedLabel
import com.example.skills.localizedRationale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class V170InnovationAndContractTest {

    private fun makeRetentionSummary(
        totalTopics: Int,
        completedCount: Int,
        dueReviewsCount: Int,
    ) = RetentionAnalyticsSummary(
        totalTopics = totalTopics,
        completedCount = completedCount,
        inProgressCount = 0,
        retainedOnlyCount = 0,
        masteredCount = 0,
        eligibleForReviewCount = completedCount,
        reviewedTopicsCount = 0,
        dueReviewsCount = dueReviewsCount,
        weakTopicsCount = 0,
        totalReviewAttempts = 0,
        passedReviewAttempts = 0,
        reviewSuccessRatePercent = null,
        recentAverageScorePercent = null,
        priorAverageScorePercent = null,
        trendDeltaPercent = null,
        trendDirection = RetentionTrendDirection.INSUFFICIENT_DATA,
        nextScheduledDays = null,
        assessments = emptyList(),
        prioritizedQueue = emptyList(),
        weakTopics = emptyList(),
    )

    @Test
    fun skillTiersAndRationales_localizeCleanlyWithoutRawEnumIdentifiers() {
        val sampleDef = SkillDefinition(
            skillId = "skill_test",
            domainId = "thinking_decision_making",
            titleId = "Uji",
            titleEn = "Test",
            learningObjectives = listOf("Objective"),
            assessmentCriteria = listOf("Criteria"),
        )
        SkillProgressionTier.entries.forEach { tier ->
            val idLabel = tier.localizedLabel(AppLanguage.ID)
            val enLabel = tier.localizedLabel(AppLanguage.EN)
            assertTrue(idLabel.isNotBlank())
            assertTrue(enLabel.isNotBlank())
            assertFalse("Raw enum leaked in ID: $idLabel", idLabel.contains('_'))
            assertFalse("Raw enum leaked in EN: $enLabel", enLabel.contains('_'))
        }
        val emptyAssessment = SkillAssessmentEvaluator.evaluate(sampleDef, emptyList())
        assertTrue(emptyAssessment.localizedRationale(AppLanguage.ID).isNotBlank())
        assertTrue(emptyAssessment.localizedRationale(AppLanguage.EN).isNotBlank())
    }

    @Test
    fun computeDailyGrowthPulse_boundsReadinessAndRoutesToHighestPriorityStudio() {
        val dayMs = 86_400_000L
        val prefs = UserPreferences(
            language = AppLanguage.ID,
            growthActionLogs = listOf(
                GrowthActionRecord("a1", GrowthPillar.DISCOVER, "t1", 10L * dayMs),
                GrowthActionRecord("a2", GrowthPillar.THINK, "t1", 11L * dayMs),
            ),
        )
        val calEmpty = DecisionCalibrationEngine.summarize(emptyList(), AppLanguage.ID)

        // 1) Due reviews >= 3 prioritizes Personal Mentor
        val dueReviewsPulse = CrossModuleIntelligenceEngine.computeDailyGrowthPulse(
            prefs = prefs,
            activity = StoredActivityData(),
            retention = makeRetentionSummary(totalTopics = 10, completedCount = 5, dueReviewsCount = 3),
            calibrationSummary = calEmpty,
        )
        assertTrue(dueReviewsPulse.readinessScorePercent in 15..98)
        assertEquals(2, dueReviewsPulse.streakOrActiveDays)
        assertEquals(ExpansionLabId.PERSONAL_MENTOR, dueReviewsPulse.targetLabId)

        // 2) Pending calibrations take precedence over open project tasks
        val pendingCalAct = StoredActivityData(
            calibrationEntries = listOf(
                DecisionCalibrationEntry(
                    id = "c_1",
                    title = "Forecast",
                    predictionStatement = "Finish weekly audit",
                    confidencePercent = 70,
                    outcomeStatus = CalibrationOutcomeStatus.PENDING,
                ),
            ),
        )
        val calPulse = CrossModuleIntelligenceEngine.computeDailyGrowthPulse(
            prefs = prefs.copy(language = AppLanguage.EN),
            activity = pendingCalAct,
            retention = makeRetentionSummary(totalTopics = 10, completedCount = 3, dueReviewsCount = 0),
            calibrationSummary = DecisionCalibrationEngine.summarize(pendingCalAct.calibrationEntries, AppLanguage.EN),
        )
        assertEquals(ExpansionLabId.DECISION_CALIBRATION_JOURNAL, calPulse.targetLabId)
        assertEquals(1, calPulse.pendingCalibrationsCount)

        // 3) Empty Vault when no reviews/calibrations/projects pending
        val vaultPulse = CrossModuleIntelligenceEngine.computeDailyGrowthPulse(
            prefs = prefs,
            activity = StoredActivityData(),
            retention = makeRetentionSummary(totalTopics = 5, completedCount = 2, dueReviewsCount = 0),
            calibrationSummary = calEmpty,
        )
        assertEquals(ExpansionLabId.PERSONAL_KNOWLEDGE_VAULT, vaultPulse.targetLabId)

        // 4) Balanced state with existing vault note routes to Knowledge-to-Action Bridge
        val balancedPulse = CrossModuleIntelligenceEngine.computeDailyGrowthPulse(
            prefs = prefs,
            activity = StoredActivityData(
                vaultNotes = listOf(VaultNoteRecord("vn1", "Note", "Body", "thinking_decision_making")),
            ),
            retention = makeRetentionSummary(totalTopics = 5, completedCount = 2, dueReviewsCount = 0),
            calibrationSummary = calEmpty,
        )
        assertEquals(ExpansionLabId.KNOWLEDGE_TO_ACTION_AUTOMATION, balancedPulse.targetLabId)
    }

    @Test
    fun enrichedKnowledgeToActionProposals_synthesizeFromAllActivitySourcesAndRequireConfirmation() {
        val act = StoredActivityData(
            decisionSimulations = mapOf(
                "td_01" to DecisionSimulationRecord(
                    scenarioId = "td_01",
                    domainId = "thinking_decision_making",
                    selectedOptionId = "opt_a",
                    updatedAtEpochMs = 500L,
                ),
            ),
            calibrationEntries = listOf(
                DecisionCalibrationEntry(
                    id = "cal_open",
                    title = "Budget Variance",
                    domainId = "money_entrepreneurship",
                    predictionStatement = "Keep discretionary spend below target",
                    confidencePercent = 75,
                    outcomeStatus = CalibrationOutcomeStatus.PENDING,
                    createdAtEpochMs = 400L,
                ),
            ),
            storedSimulations = mapOf(
                "sim_fin" to StoredSimulationRecord(
                    simulationId = "sim_fin",
                    domainTypeKey = "FINANCIAL_LITERACY",
                    isCompleted = true,
                ),
            ),
            vaultNotes = listOf(
                VaultNoteRecord(
                    id = "vn_test",
                    title = "Lateral Check Habit",
                    body = "Verify issuer before sharing.",
                    domainId = "digital_intelligence",
                    updatedAtEpochMs = 600L,
                ),
            ),
        )
        val proposals = CrossModuleIntelligenceEngine.buildProposalsFromActivity(AppLanguage.EN, act)
        assertTrue(proposals.any { it.proposalId == "prop_dec_td_01" })
        assertTrue(proposals.any { it.proposalId == "prop_cal_cal_open" })
        assertTrue(proposals.any { it.proposalId == "prop_sim_sim_fin" })
        assertTrue(proposals.any { it.proposalId == "prop_vault_vn_test" })
        assertEquals(proposals.size, proposals.map { it.proposalId }.distinct().size)
        assertTrue(proposals.all { it.requiresExplicitUserConfirmation })
    }

    @Test
    fun opportunityRadarAndSafBackup_preserveLocalizedLabelsAndSchemaV1Compatibility() {
        val prefs = UserPreferences(
            language = AppLanguage.ID,
            focusCategoryIds = listOf("money_entrepreneurship"),
        )
        val act = StoredActivityData(
            storedProjects = mapOf(
                "p1" to StoredProjectRecord(
                    projectId = "p1",
                    goalTitle = "Cashflow",
                    domainId = "money_entrepreneurship",
                    milestones = listOf(StoredProjectMilestoneRecord("m1", "Baseline")),
                    tasks = listOf(StoredProjectTaskRecord("t1", "m1", "Track 7d")),
                ),
            ),
        )
        val skills = CrossModuleIntelligenceEngine.evaluateAllSkills(act, emptyList())
        val radar = CrossModuleIntelligenceEngine.computeOpportunityRadar(prefs, skills, act)
        assertTrue(radar.isNotEmpty())
        assertTrue(radar.none { it.rationale.contains("NOT_EXPOSED") || it.rationale.contains("DEMONSTRATED_COMPETENCE") })

        val encoded = encodeCuyaBackup(prefs, act, exportedAtEpochMs = 1_760_000_000_000L)
        val decoded = decodeAndValidateBackup(encoded).getOrThrow()
        assertEquals(CUYA_BACKUP_SCHEMA_VERSION, decoded.schemaVersion)
        assertEquals(1, decoded.schemaVersion)
        assertEquals("Cashflow", decoded.activity.storedProjects["p1"]?.goalTitle)
    }
}
