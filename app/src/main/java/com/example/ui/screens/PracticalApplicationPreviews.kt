package com.example.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.domain.ExperimentTransitionOutcome
import com.example.domain.PracticalPriorityKeys
import com.example.domain.computePracticalGrowthInsights
import com.example.domain.computePracticalMetricsSummary
import com.example.i18n.experienceStringsForLanguage
import com.example.i18n.stringsForLanguage
import com.example.model.ActionExperimentRecord
import com.example.model.ActionHistoryEvent
import com.example.model.ActionHistoryEventType
import com.example.model.AppLanguage
import com.example.model.CategorySummary
import com.example.model.DecisionSimulationRecord
import com.example.model.ExperimentCategory
import com.example.model.ExperimentEvaluationOutcome
import com.example.model.ExperimentLifecycleStatus
import com.example.model.LessonSummary
import com.example.model.RiskToleranceLevel
import com.example.model.StoredActivityData
import com.example.model.UserPreferences
import com.example.ui.CuyaUiState
import com.example.ui.theme.CuyaTheme

private fun previewPracticalUiState(empty: Boolean = false): CuyaUiState {
    val lang = AppLanguage.ID
    val categories = listOf(
        CategorySummary("digital_intelligence", 1, "shield", "#0284C7", "Kecerdasan Digital", "", 3, 1),
        CategorySummary("thinking_decision_making", 2, "brain", "#005B96", "Berpikir & Keputusan", "", 3, 1),
        CategorySummary("money_entrepreneurship", 4, "wallet", "#B45309", "Uang & Usaha", "", 3, 0),
    )
    val lessons = listOf(
        LessonSummary("di_01", "digital_intelligence", "Kecerdasan Digital", "Verifikasi Info SIFT", "", 5, true, false, 3, 3, true),
        LessonSummary("td_02", "thinking_decision_making", "Berpikir & Keputusan", "Probabilitas & Risiko", "", 6, false, false, null, 3, false),
        LessonSummary("me_01", "money_entrepreneurship", "Uang & Usaha", "Unit Economics Dasar", "", 6, false, false, null, 3, false),
    )
    val now = 1_770_000_000_000L
    val activity = if (empty) {
        StoredActivityData()
    } else {
        StoredActivityData(
            decisionSimulations = mapOf(
                "prac_di_family_health_forward" to DecisionSimulationRecord(
                    scenarioId = "prac_di_family_health_forward",
                    domainId = "digital_intelligence",
                    relatedTopicIds = listOf("di_01", "st_01", "lp_03"),
                    identifiedProblem = "Perlu memverifikasi klaim viral sebelum meneruskan ke grup keluarga.",
                    selectedPriorities = listOf(PracticalPriorityKeys.EVIDENCE, PracticalPriorityKeys.TRUST_RELATIONSHIP),
                    riskTolerance = RiskToleranceLevel.CAUTIOUS,
                    selectedOptionId = "opt_sift_gentle_reply",
                    reasoningNote = "Menahan 2 menit menjaga akurasi tanpa mempermalukan pengirim.",
                    reflectionNote = "SIFT membantu mencegah informasi menyesatkan menyebar.",
                    unresolvedTradeOffsAck = true,
                    updatedAtEpochMs = now - 3_600_000L,
                ),
            ),
            actionExperiments = mapOf(
                "exp_crit_sift_pause" to ActionExperimentRecord(
                    experimentId = "exp_crit_sift_pause",
                    domainId = "digital_intelligence",
                    relatedLessonIds = listOf("di_01"),
                    category = ExperimentCategory.CRITICAL_THINKING,
                    status = ExperimentLifecycleStatus.EVALUATED,
                    plannedAtEpochMs = now - 86_400_000L,
                    startedAtEpochMs = now - 72_000_000L,
                    completedAtEpochMs = now - 12_000_000L,
                    evaluatedAtEpochMs = now - 6_000_000L,
                    actualOutcomeNote = "Berhasil menahan 2 pesan berantai dan menemukan konteks aslinya.",
                    evaluationOutcome = ExperimentEvaluationOutcome.HELPFUL_KEEP,
                    reflectionNote = "Aturan jeda 60 detik mudah dipertahankan.",
                    updatedAtEpochMs = now - 6_000_000L,
                ),
            ),
            actionHistory = listOf(
                ActionHistoryEvent(
                    id = 2L,
                    domainId = "digital_intelligence",
                    topicIds = listOf("di_01"),
                    entityId = "exp_crit_sift_pause",
                    eventType = ActionHistoryEventType.EXPERIMENT_EVALUATED,
                    title = "Jeda Verifikasi SIFT 60 Detik",
                    summary = "Berhasil menahan 2 pesan berantai sebelum meneruskan.",
                    statusTag = ExperimentLifecycleStatus.EVALUATED.name,
                    timestampEpochMs = now - 6_000_000L,
                ),
            ),
        )
    }

    return CuyaUiState(
        isLoaded = true,
        preferences = UserPreferences(language = lang, onboardingCompleted = true),
        activity = activity,
        strings = stringsForLanguage(lang),
        exp = experienceStringsForLanguage(lang),
        categories = categories,
        lessons = lessons,
        practicalMetrics = computePracticalMetricsSummary(activity),
        practicalInsights = computePracticalGrowthInsights(activity, lessons, lang, now),
        actionHistoryEvents = activity.actionHistory,
    )
}

private val previewNoOpTransition: (
    String,
    ExperimentLifecycleStatus,
    String,
    ExperimentEvaluationOutcome?,
    String,
    String,
    String,
) -> ExperimentTransitionOutcome = { _, _, _, _, _, _, _ ->
    ExperimentTransitionOutcome(null, null, wasDuplicateOrNoOp = true)
}

@Preview(name = "Simulator Compact Light", showBackground = true, widthDp = 390, heightDp = 800)
@Composable
private fun DecisionSimulatorCompactLightPreview() {
    CuyaTheme(darkTheme = false) {
        DecisionSimulatorScreen(
            state = previewPracticalUiState(),
            initialScenarioId = "prac_di_family_health_forward",
            onBack = {},
            onSaveSimulation = { _, _, _, _, _, _, _, _ -> },
            onTransitionExperiment = previewNoOpTransition,
            onOpenLesson = { _, _ -> },
            onOpenActionHistory = { _, _ -> },
            onShowNotice = {},
        )
    }
}

@Preview(name = "Simulator Compact Dark", showBackground = true, widthDp = 390, heightDp = 800)
@Composable
private fun DecisionSimulatorCompactDarkPreview() {
    CuyaTheme(darkTheme = true) {
        DecisionSimulatorScreen(
            state = previewPracticalUiState(),
            initialScenarioId = "prac_me_unit_margin_discount",
            onBack = {},
            onSaveSimulation = { _, _, _, _, _, _, _, _ -> },
            onTransitionExperiment = previewNoOpTransition,
            onOpenLesson = { _, _ -> },
            onOpenActionHistory = { _, _ -> },
            onShowNotice = {},
        )
    }
}

@Preview(name = "Simulator Tablet Two-Pane", showBackground = true, widthDp = 840, heightDp = 640)
@Composable
private fun DecisionSimulatorExpandedPreview() {
    CuyaTheme(darkTheme = false) {
        DecisionSimulatorScreen(
            state = previewPracticalUiState(),
            initialScenarioId = "prac_td_upskill_program_choice",
            onBack = {},
            onSaveSimulation = { _, _, _, _, _, _, _, _ -> },
            onTransitionExperiment = previewNoOpTransition,
            onOpenLesson = { _, _ -> },
            onOpenActionHistory = { _, _ -> },
            onShowNotice = {},
        )
    }
}

@Preview(name = "Simulator Narrow Large Font", showBackground = true, widthDp = 320, fontScale = 1.3f)
@Composable
private fun DecisionSimulatorNarrowLargeFontPreview() {
    CuyaTheme(darkTheme = false) {
        DecisionSimulatorScreen(
            state = previewPracticalUiState(),
            initialScenarioId = "prac_di_family_health_forward",
            onBack = {},
            onSaveSimulation = { _, _, _, _, _, _, _, _ -> },
            onTransitionExperiment = previewNoOpTransition,
            onOpenLesson = { _, _ -> },
            onOpenActionHistory = { _, _ -> },
            onShowNotice = {},
        )
    }
}

@Preview(name = "Action History Empty State", showBackground = true, widthDp = 390, heightDp = 760)
@Composable
private fun ActionHistoryEmptyPreview() {
    CuyaTheme(darkTheme = false) {
        ActionHistoryScreen(
            state = previewPracticalUiState(empty = true),
            onBack = {},
            onOpenDecisionSimulator = { _, _ -> },
            onOpenLesson = { _, _ -> },
            onTransitionExperiment = previewNoOpTransition,
        )
    }
}
