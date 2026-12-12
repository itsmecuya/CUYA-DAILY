package com.example.expansion

import com.example.projects.ExternalActionApprovalState
import com.example.projects.ExternalActionChannel
import com.example.projects.ProjectActionEngine
import com.example.projects.ProjectMilestone
import com.example.projects.ProjectPlan
import com.example.projects.ProjectTask
import com.example.projects.ProjectTaskStatus
import com.example.simulation.GeneralizedSimulationEngine
import com.example.simulation.SimulationBranchOption
import com.example.simulation.SimulationDefinition
import com.example.simulation.SimulationDomainType
import com.example.simulation.SimulationNode
import com.example.simulation.SimulationVariable
import com.example.skills.SkillAssessmentEvaluator
import com.example.skills.SkillDefinition
import com.example.skills.SkillEvidenceItem
import com.example.skills.SkillEvidenceKind
import com.example.skills.SkillProgressionTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpansionEnginesTest {

    @Test
    fun foundation7_simulationEngineEvaluatesBranchingVariablesConstraintsAndDisclaimers() {
        val def = SimulationDefinition(
            simulationId = "sim_fin_buffer",
            domainType = SimulationDomainType.FINANCIAL,
            title = "Emergency Buffer vs High-Risk Yield",
            startNodeId = "n1",
            variables = listOf(
                SimulationVariable("cash", "Cash Buffer", 1000.0, minAllowed = 300.0, unit = " USD"),
                SimulationVariable("stress", "Risk Stress", 20.0, maxAllowed = 80.0),
            ),
            assumptions = listOf("Income remains stable over next 3 months."),
            constraintsDescription = listOf("Cash Buffer must stay >= 300 USD."),
            nodes = listOf(
                SimulationNode(
                    nodeId = "n1",
                    prompt = "Choose allocation:",
                    options = listOf(
                        SimulationBranchOption(
                            optionId = "opt_all_in",
                            label = "Move 850 USD into volatile asset",
                            variableDeltas = mapOf("cash" to -850.0, "stress" to 40.0),
                            consequenceSummary = "Buffer drops sharply below floor.",
                            uncertaintyNote = "Short-term drawdown magnitude uncertain.",
                            reversible = false,
                            nextNodeId = null,
                        ),
                    ),
                ),
            ),
        )
        val initial = GeneralizedSimulationEngine.start(def).getOrThrow()
        val stepped = GeneralizedSimulationEngine.applyDecision(def, initial, "opt_all_in", 1_760_000_000_000L).getOrThrow()
        assertTrue(stepped.isCompleted)
        assertEquals(150.0, stepped.variables["cash"]!!, 0.01)
        assertEquals(1, stepped.constraintViolations.size)
        val report = GeneralizedSimulationEngine.summarizeOutcome(def, stepped)
        assertTrue(report.educationalDisclaimer.contains("not financial", ignoreCase = true))
    }

    @Test
    fun foundation8_skillFrameworkNeverInflatesMasteryFromReadingOrSelfAssessmentOnly() {
        val skill = SkillDefinition(
            skillId = "sk_sift",
            domainId = "digital_intelligence",
            titleId = "Verifikasi Klaim",
            titleEn = "Claim Verification",
            learningObjectives = listOf("Check original sources before sharing"),
            assessmentCriteria = listOf("Demonstrate lateral reading in practice"),
        )
        val exposureOnly = SkillAssessmentEvaluator.evaluate(
            definition = skill,
            evidenceItems = listOf(
                SkillEvidenceItem("e1", "sk_sift", SkillEvidenceKind.CONTENT_OPENED, recordedAtEpochMs = 100L),
            ),
            selfAssessmentPercent = 100,
        )
        assertEquals(SkillProgressionTier.EXPOSURE, exposureOnly.tier)

        val mastery = SkillAssessmentEvaluator.evaluate(
            definition = skill,
            evidenceItems = listOf(
                SkillEvidenceItem("e2", "sk_sift", SkillEvidenceKind.PRACTICAL_SIMULATION, recordedAtEpochMs = 200L),
                SkillEvidenceItem("e3", "sk_sift", SkillEvidenceKind.SPACED_REVIEW_STRONG, scorePercent = 90, recordedAtEpochMs = 300L),
                SkillEvidenceItem("e4", "sk_sift", SkillEvidenceKind.SPACED_REVIEW_STRONG, scorePercent = 85, recordedAtEpochMs = 400L),
            ),
        )
        assertEquals(SkillProgressionTier.MASTERY, mastery.tier)
    }

    @Test
    fun foundation9_projectActionEngineRejectsCyclesChecksDependenciesAndGatesExternalActions() {
        val cyclicPlan = ProjectPlan(
            projectId = "proj_bad",
            goalTitle = "Cyclic",
            domainId = "life_personal_development",
            tasks = listOf(
                ProjectTask("t1", "m1", "Task 1", dependsOnTaskIds = listOf("t2")),
                ProjectTask("t2", "m1", "Task 2", dependsOnTaskIds = listOf("t1")),
            ),
            createdAtEpochMs = 1000L,
        )
        assertFalse(cyclicPlan.validate().isValid)

        val t1 = ProjectTask("t1", "m1", "Draft study outline", status = ProjectTaskStatus.TODO)
        val t2 = ProjectTask(
            taskId = "t2",
            milestoneId = "m1",
            title = "Add calendar reminder",
            dependsOnTaskIds = listOf("t1"),
            externalActionChannel = ExternalActionChannel.CALENDAR_INTENT,
        )
        val validPlan = ProjectPlan(
            projectId = "proj_good",
            goalTitle = "Apply Spacing",
            domainId = "life_personal_development",
            milestones = listOf(ProjectMilestone("m1", "Week 1")),
            tasks = listOf(t1, t2),
            createdAtEpochMs = 1000L,
        )
        assertTrue(validPlan.validate().isValid)
        assertFalse(ProjectActionEngine.canStartTask(t2, validPlan.tasks))
        assertEquals(
            ExternalActionApprovalState.REQUIRES_EXPLICIT_USER_CONFIRMATION,
            ProjectActionEngine.evaluateExternalActionGate(t2, explicitUserConfirmed = false),
        )
        assertEquals(
            ExternalActionApprovalState.APPROVED_FOR_USER_HANDOFF,
            ProjectActionEngine.evaluateExternalActionGate(t2, explicitUserConfirmed = true),
        )

        val updated = validPlan.copy(tasks = listOf(t1.copy(status = ProjectTaskStatus.DONE), t2))
        val snapshot = ProjectActionEngine.computeProgress(updated)
        assertEquals(50, snapshot.completionPercent)
        assertEquals(listOf("t2"), snapshot.readyTaskIds)
    }
}
