package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.CURATED_PRACTICAL_EXPERIMENT_SPECS
import com.example.domain.CURATED_PRACTICAL_SCENARIO_SPECS
import com.example.domain.ExperimentTransitionOutcome
import com.example.domain.PracticalPriorityKeys
import com.example.domain.PracticalScenario
import com.example.domain.PriorityAlignmentState
import com.example.domain.evaluateDecisionSimulation
import com.example.domain.localize
import com.example.i18n.ExperienceStrings
import com.example.i18n.practicalPriorityLabel
import com.example.i18n.riskToleranceLabel
import com.example.model.AppLanguage
import com.example.model.DecisionSimulationRecord
import com.example.model.ExperimentEvaluationOutcome
import com.example.model.ExperimentLifecycleStatus
import com.example.model.LessonStage
import com.example.model.RiskToleranceLevel
import com.example.ui.CuyaUiState
import com.example.ui.components.StructuredExperimentCard
import com.example.ui.theme.LocalCuyaColors
import com.example.ui.theme.categoryVisualPalette

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DecisionSimulatorScreen(
    state: CuyaUiState,
    initialScenarioId: String? = null,
    initialFocusLessonId: String? = null,
    onBack: () -> Unit,
    onSaveSimulation: (
        scenarioId: String,
        identifiedProblem: String,
        selectedPriorities: List<String>,
        riskTolerance: RiskToleranceLevel,
        selectedOptionId: String?,
        reasoningNote: String,
        reflectionNote: String,
        unresolvedTradeOffsAck: Boolean,
    ) -> Unit,
    onTransitionExperiment: (
        experimentId: String,
        targetStatus: ExperimentLifecycleStatus,
        actualOutcomeNote: String,
        evaluationOutcome: ExperimentEvaluationOutcome?,
        obstacleNote: String,
        reflectionNote: String,
        abandonedReason: String,
    ) -> ExperimentTransitionOutcome,
    onOpenLesson: (String, LessonStage) -> Unit,
    onOpenActionHistory: (String?, String?) -> Unit,
    onShowNotice: (String) -> Unit,
    onLogCalibrationPrediction: ((title: String, domainId: String, statement: String, confidencePercent: Int) -> Unit)? = null,
) {
    BackHandler { onBack() }

    val lang = state.preferences.language
    val exp = state.exp
    val p = exp.practical
    val extra = LocalCuyaColors.current

    val localizedScenarios = remember(lang) {
        CURATED_PRACTICAL_SCENARIO_SPECS.map { it.localize(lang) }
    }
    val initialSelectedId = remember(initialScenarioId, initialFocusLessonId, localizedScenarios) {
        when {
            !initialScenarioId.isNullOrBlank() && localizedScenarios.any { it.id == initialScenarioId } ->
                initialScenarioId
            !initialFocusLessonId.isNullOrBlank() ->
                localizedScenarios.firstOrNull { initialFocusLessonId in it.relatedTopicIds }?.id
                    ?: localizedScenarios.firstOrNull()?.id.orEmpty()
            else -> localizedScenarios.firstOrNull()?.id.orEmpty()
        }
    }

    var domainFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedScenarioId by rememberSaveable(initialSelectedId) { mutableStateOf(initialSelectedId) }

    val filteredScenarios = remember(localizedScenarios, domainFilter) {
        if (domainFilter.isNullOrBlank()) localizedScenarios
        else localizedScenarios.filter { it.domainId == domainFilter }
    }

    val scenario = remember(selectedScenarioId, filteredScenarios, localizedScenarios) {
        localizedScenarios.find { it.id == selectedScenarioId }
            ?: filteredScenarios.firstOrNull()
            ?: localizedScenarios.first()
    }

    val savedRecord = state.activity.decisionSimulations[scenario.id]
    val linkedExperiment = remember(scenario.id, lang) {
        CURATED_PRACTICAL_EXPERIMENT_SPECS
            .firstOrNull { spec ->
                scenario.id in spec.relatedScenarioIds ||
                    spec.relatedTopicIds.any { it in scenario.relatedTopicIds }
            }
            ?.localize(lang)
    }

    var identifiedProblem by rememberSaveable(scenario.id, savedRecord?.updatedAtEpochMs) {
        mutableStateOf(savedRecord?.identifiedProblem.orEmpty())
    }
    var selectedPriorities by rememberSaveable(scenario.id, savedRecord?.updatedAtEpochMs) {
        mutableStateOf(
            savedRecord?.selectedPriorities
                ?: scenario.options.flatMap { it.supportedPriorities }.distinct().take(2),
        )
    }
    var riskToleranceName by rememberSaveable(scenario.id, savedRecord?.updatedAtEpochMs) {
        mutableStateOf((savedRecord?.riskTolerance ?: RiskToleranceLevel.BALANCED).name)
    }
    var selectedOptionId by rememberSaveable(scenario.id, savedRecord?.updatedAtEpochMs) {
        mutableStateOf(savedRecord?.selectedOptionId)
    }
    var reasoningNote by rememberSaveable(scenario.id, savedRecord?.updatedAtEpochMs) {
        mutableStateOf(savedRecord?.reasoningNote.orEmpty())
    }
    var reflectionNote by rememberSaveable(scenario.id, savedRecord?.updatedAtEpochMs) {
        mutableStateOf(savedRecord?.reflectionNote.orEmpty())
    }
    var tradeOffAck by rememberSaveable(scenario.id, savedRecord?.updatedAtEpochMs) {
        mutableStateOf(savedRecord?.unresolvedTradeOffsAck ?: false)
    }
    var showLinkedExperimentCard by rememberSaveable(scenario.id) { mutableStateOf(false) }

    val riskTolerance = RiskToleranceLevel.entries.find { it.name == riskToleranceName }
        ?: RiskToleranceLevel.BALANCED
    val chosenOption = scenario.options.find { it.id == selectedOptionId }
    val evaluation = remember(scenario, chosenOption, selectedPriorities, riskTolerance, lang) {
        chosenOption?.let {
            evaluateDecisionSimulation(
                scenario = scenario,
                chosenOption = it,
                selectedPriorities = selectedPriorities,
                riskTolerance = riskTolerance,
                language = lang,
            )
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("simulator_back_button"),
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = state.strings.backCd,
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = p.simulatorTitle,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = p.simulatorSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onOpenActionHistory(scenario.domainId, null) },
                        modifier = Modifier.testTag("simulator_history_button"),
                    ) {
                        Icon(
                            Icons.Outlined.History,
                            contentDescription = p.actionHistoryOpenAction,
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            val isWide = maxWidth >= 720.dp

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item(key = "scenario_picker") {
                    ScenarioSelectorStrip(
                        scenarios = filteredScenarios,
                        selectedId = scenario.id,
                        categories = state.categories,
                        domainFilter = domainFilter,
                        savedIds = state.activity.decisionSimulations.keys,
                        exp = exp,
                        onSelectDomain = { nextDomain ->
                            domainFilter = if (domainFilter == nextDomain) null else nextDomain
                        },
                        onSelectScenario = { scId -> selectedScenarioId = scId },
                    )
                }

                if (isWide) {
                    item(key = "wide_simulator_columns") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                ScenarioContextAndFactsCard(
                                    scenario = scenario,
                                    categories = state.categories,
                                    identifiedProblem = identifiedProblem,
                                    onIdentifiedProblemChange = { identifiedProblem = it },
                                    exp = exp,
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1.1f),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                SimulatorDecisionStepsColumn(
                                    scenario = scenario,
                                    selectedPriorities = selectedPriorities,
                                    onTogglePriority = { key ->
                                        selectedPriorities = when {
                                            key in selectedPriorities -> selectedPriorities - key
                                            selectedPriorities.size >= 3 -> selectedPriorities.drop(1) + key
                                            else -> selectedPriorities + key
                                        }
                                    },
                                    riskTolerance = riskTolerance,
                                    onSelectRiskTolerance = { riskToleranceName = it.name },
                                    selectedOptionId = selectedOptionId,
                                    onSelectOption = { selectedOptionId = it },
                                    reasoningNote = reasoningNote,
                                    onReasoningChange = { reasoningNote = it },
                                    tradeOffAck = tradeOffAck,
                                    onToggleTradeOffAck = { tradeOffAck = it },
                                    evaluation = evaluation,
                                    reflectionNote = reflectionNote,
                                    onReflectionChange = { reflectionNote = it },
                                    exp = exp,
                                    language = lang,
                                    onSave = {
                                        onSaveSimulation(
                                            scenario.id,
                                            identifiedProblem,
                                            selectedPriorities,
                                            riskTolerance,
                                            selectedOptionId,
                                            reasoningNote,
                                            reflectionNote,
                                            tradeOffAck,
                                        )
                                        onShowNotice(p.simulatorSavedNotice)
                                    },
                                    linkedExperiment = linkedExperiment,
                                    experimentRecord = linkedExperiment?.let { state.activity.actionExperiments[it.id] },
                                    showLinkedExperimentCard = showLinkedExperimentCard,
                                    onToggleLinkedExperiment = { showLinkedExperimentCard = !showLinkedExperimentCard },
                                    onTransitionExperiment = onTransitionExperiment,
                                    onOpenLesson = onOpenLesson,
                                    lessonTitles = state.lessons.associate { it.id to it.title },
                                    onLogCalibrationPrediction = onLogCalibrationPrediction?.let { logger ->
                                        {
                                            val chosen = scenario.options.find { it.id == selectedOptionId }
                                            val conf = when (riskTolerance) {
                                                RiskToleranceLevel.CAUTIOUS -> 65
                                                RiskToleranceLevel.BALANCED -> 75
                                                RiskToleranceLevel.EXPLORATORY -> 80
                                            }
                                            logger(
                                                scenario.title,
                                                scenario.domainId,
                                                chosen?.benefits ?: scenario.problemStatement,
                                                conf,
                                            )
                                        }
                                    },
                                )
                            }
                        }
                    }
                } else {
                    item(key = "context_card") {
                        ScenarioContextAndFactsCard(
                            scenario = scenario,
                            categories = state.categories,
                            identifiedProblem = identifiedProblem,
                            onIdentifiedProblemChange = { identifiedProblem = it },
                            exp = exp,
                        )
                    }
                    item(key = "steps_column") {
                        SimulatorDecisionStepsColumn(
                            scenario = scenario,
                            selectedPriorities = selectedPriorities,
                            onTogglePriority = { key ->
                                selectedPriorities = when {
                                    key in selectedPriorities -> selectedPriorities - key
                                    selectedPriorities.size >= 3 -> selectedPriorities.drop(1) + key
                                    else -> selectedPriorities + key
                                }
                            },
                            riskTolerance = riskTolerance,
                            onSelectRiskTolerance = { riskToleranceName = it.name },
                            selectedOptionId = selectedOptionId,
                            onSelectOption = { selectedOptionId = it },
                            reasoningNote = reasoningNote,
                            onReasoningChange = { reasoningNote = it },
                            tradeOffAck = tradeOffAck,
                            onToggleTradeOffAck = { tradeOffAck = it },
                            evaluation = evaluation,
                            reflectionNote = reflectionNote,
                            onReflectionChange = { reflectionNote = it },
                            exp = exp,
                            language = lang,
                            onSave = {
                                onSaveSimulation(
                                    scenario.id,
                                    identifiedProblem,
                                    selectedPriorities,
                                    riskTolerance,
                                    selectedOptionId,
                                    reasoningNote,
                                    reflectionNote,
                                    tradeOffAck,
                                )
                                onShowNotice(p.simulatorSavedNotice)
                            },
                            linkedExperiment = linkedExperiment,
                            experimentRecord = linkedExperiment?.let { state.activity.actionExperiments[it.id] },
                            showLinkedExperimentCard = showLinkedExperimentCard,
                            onToggleLinkedExperiment = { showLinkedExperimentCard = !showLinkedExperimentCard },
                            onTransitionExperiment = onTransitionExperiment,
                            onOpenLesson = onOpenLesson,
                            lessonTitles = state.lessons.associate { it.id to it.title },
                            onLogCalibrationPrediction = onLogCalibrationPrediction?.let { logger ->
                                {
                                    val chosen = scenario.options.find { it.id == selectedOptionId }
                                    val conf = when (riskTolerance) {
                                        RiskToleranceLevel.CAUTIOUS -> 65
                                        RiskToleranceLevel.BALANCED -> 75
                                        RiskToleranceLevel.EXPLORATORY -> 80
                                    }
                                    logger(
                                        scenario.title,
                                        scenario.domainId,
                                        chosen?.benefits ?: scenario.problemStatement,
                                        conf,
                                    )
                                }
                            },
                        )
                    }
                }

                item(key = "bottom_spacer") {
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScenarioSelectorStrip(
    scenarios: List<PracticalScenario>,
    selectedId: String,
    categories: List<com.example.model.CategorySummary>,
    domainFilter: String?,
    savedIds: Set<String>,
    exp: ExperienceStrings,
    onSelectDomain: (String) -> Unit,
    onSelectScenario: (String) -> Unit,
) {
    val p = exp.practical
    val extra = LocalCuyaColors.current

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = p.simulatorSwitchScenarioHeader,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = domainFilter == cat.id,
                        onClick = { onSelectDomain(cat.id) },
                        label = { Text(cat.title, maxLines = 1) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                scenarios.forEach { sc ->
                    val selected = sc.id == selectedId
                    val hasSaved = sc.id in savedIds
                    val palette = categoryVisualPalette(sc.domainId, extra.isDark)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) palette.container else extra.surfaceTinted,
                        border = BorderStroke(
                            1.dp,
                            if (selected) palette.accent else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable { onSelectScenario(sc.id) }
                            .testTag("scenario_chip_${sc.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            if (hasSaved) {
                                Icon(
                                    Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    tint = extra.success,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            Text(
                                text = sc.title,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) palette.onContainer else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScenarioContextAndFactsCard(
    scenario: PracticalScenario,
    categories: List<com.example.model.CategorySummary>,
    identifiedProblem: String,
    onIdentifiedProblemChange: (String) -> Unit,
    exp: ExperienceStrings,
) {
    val p = exp.practical
    val extra = LocalCuyaColors.current
    val palette = categoryVisualPalette(scenario.domainId, extra.isDark)
    val categoryTitle = categories.find { it.id == scenario.domainId }?.title ?: scenario.domainId

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = palette.container,
            ) {
                Text(
                    text = categoryTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.onContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }

            Text(
                text = scenario.title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Text(
                text = p.simulatorContextHeader,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = scenario.situation,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = scenario.backgroundInfo,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = extra.surfaceTinted,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = p.simulatorProblemHeader,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = scenario.problemStatement,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    OutlinedTextField(
                        value = identifiedProblem,
                        onValueChange = onIdentifiedProblemChange,
                        placeholder = { Text(p.simulatorProblemCheckPlaceholder) },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                    )
                }
            }

            if (scenario.constraints.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = p.simulatorConstraintsHeader,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    scenario.constraints.forEach { item ->
                        Text(
                            text = "• $item",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            EpistemicBlock(
                title = p.simulatorFactsHeader,
                items = scenario.knownFacts,
                containerColor = extra.success.copy(alpha = 0.08f),
                titleColor = extra.success,
            )
            EpistemicBlock(
                title = p.simulatorAssumptionsHeader,
                items = scenario.assumptions,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                titleColor = MaterialTheme.colorScheme.tertiary,
            )
            EpistemicBlock(
                title = p.simulatorUncertaintiesHeader,
                items = scenario.uncertainOutcomes,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                titleColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        Icons.Outlined.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = scenario.knowledgeConnectionNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
private fun EpistemicBlock(
    title: String,
    items: List<String>,
    containerColor: androidx.compose.ui.graphics.Color,
    titleColor: androidx.compose.ui.graphics.Color,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = titleColor,
            )
            items.forEach { bullet ->
                Text(
                    text = "• $bullet",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SimulatorDecisionStepsColumn(
    scenario: PracticalScenario,
    selectedPriorities: List<String>,
    onTogglePriority: (String) -> Unit,
    riskTolerance: RiskToleranceLevel,
    onSelectRiskTolerance: (RiskToleranceLevel) -> Unit,
    selectedOptionId: String?,
    onSelectOption: (String) -> Unit,
    reasoningNote: String,
    onReasoningChange: (String) -> Unit,
    tradeOffAck: Boolean,
    onToggleTradeOffAck: (Boolean) -> Unit,
    evaluation: com.example.domain.DecisionEvaluationResult?,
    reflectionNote: String,
    onReflectionChange: (String) -> Unit,
    exp: ExperienceStrings,
    language: AppLanguage,
    onSave: () -> Unit,
    linkedExperiment: com.example.domain.PracticalExperimentSpec?,
    experimentRecord: com.example.model.ActionExperimentRecord?,
    showLinkedExperimentCard: Boolean,
    onToggleLinkedExperiment: () -> Unit,
    onTransitionExperiment: (
        experimentId: String,
        targetStatus: ExperimentLifecycleStatus,
        actualOutcomeNote: String,
        evaluationOutcome: ExperimentEvaluationOutcome?,
        obstacleNote: String,
        reflectionNote: String,
        abandonedReason: String,
    ) -> ExperimentTransitionOutcome,
    onOpenLesson: (String, LessonStage) -> Unit,
    lessonTitles: Map<String, String>,
    onLogCalibrationPrediction: (() -> Unit)? = null,
) {
    val p = exp.practical
    val extra = LocalCuyaColors.current

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = p.simulatorPrioritiesHeader,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = p.simulatorPrioritiesHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    PracticalPriorityKeys.ALL.forEach { key ->
                        FilterChip(
                            selected = key in selectedPriorities,
                            onClick = { onTogglePriority(key) },
                            label = { Text(practicalPriorityLabel(exp, key)) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("priority_chip_$key"),
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = p.simulatorRiskToleranceHeader,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    RiskToleranceLevel.entries.forEach { level ->
                        FilterChip(
                            selected = riskTolerance == level,
                            onClick = { onSelectRiskTolerance(level) },
                            label = { Text(riskToleranceLabel(exp, level)) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("risk_chip_${level.name}"),
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = p.simulatorOptionsHeader,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                scenario.options.forEach { option ->
                    val isSelected = option.id == selectedOptionId
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else extra.surfaceTinted,
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectOption(option.id) }
                            .testTag("sim_option_${option.id}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = option.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                ) {
                                    Text(
                                        text = riskToleranceLabel(exp, option.riskLevel),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                            }
                            Text(
                                text = "${p.simulatorBenefitsLabel}: ${option.benefits}",
                                style = MaterialTheme.typography.bodySmall,
                                color = extra.success,
                            )
                            Text(
                                text = "${p.simulatorRisksLabel}: ${option.risks}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                            Text(
                                text = "${p.simulatorShortTermLabel}: ${option.shortTermConsequences}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "${p.simulatorLongTermLabel}: ${option.longTermConsequences}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "${p.simulatorReversibleLabel}: ${option.reversibleEffects} • ${p.simulatorHardToReverseLabel}: ${option.hardToReverseEffects}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "${p.simulatorTradeOffLabel}: ${option.tradeOffSummary}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = p.simulatorReasoningHeader,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                OutlinedTextField(
                    value = reasoningNote,
                    onValueChange = onReasoningChange,
                    placeholder = { Text(p.simulatorReasoningPlaceholder) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable { onToggleTradeOffAck(!tradeOffAck) },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = tradeOffAck,
                        onCheckedChange = onToggleTradeOffAck,
                        modifier = Modifier.testTag("sim_tradeoff_ack"),
                    )
                    Text(
                        text = p.simulatorTradeOffAckLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            if (evaluation != null) {
                val alignColor = when (evaluation.alignmentState) {
                    PriorityAlignmentState.ALIGNED -> extra.success
                    PriorityAlignmentState.PARTIAL_TRADEOFF -> MaterialTheme.colorScheme.primary
                    PriorityAlignmentState.TENSION -> MaterialTheme.colorScheme.tertiary
                    PriorityAlignmentState.NO_PRIORITY_SELECTED -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = alignColor.copy(alpha = 0.09f),
                    border = BorderStroke(1.dp, alignColor.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sim_evaluation_panel"),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                Icons.Outlined.Balance,
                                contentDescription = null,
                                tint = alignColor,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = p.simulatorEvaluationTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = alignColor,
                            )
                        }
                        Text(
                            text = evaluation.alignmentSummary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = evaluation.riskToleranceNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (evaluation.constraintCheckNote.isNotBlank()) {
                            Text(
                                text = evaluation.constraintCheckNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        evaluation.highImpactCaveat?.let { caveat ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Icon(
                                    Icons.Outlined.WarningAmber,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = caveat,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.tertiary,
                                )
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = p.simulatorReflectionHeader,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                scenario.reflectionQuestions.forEach { q ->
                    Text(
                        text = "• $q",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                OutlinedTextField(
                    value = reflectionNote,
                    onValueChange = onReflectionChange,
                    placeholder = { Text(p.simulatorReflectionPlaceholder) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                )
                Text(
                    text = scenario.suggestedNextStep,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Button(
                    onClick = onSave,
                    enabled = !selectedOptionId.isNullOrBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("sim_save_button"),
                ) {
                    Text(p.simulatorSaveButton)
                }
                if (onLogCalibrationPrediction != null) {
                    OutlinedButton(
                        onClick = onLogCalibrationPrediction,
                        enabled = !selectedOptionId.isNullOrBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("sim_log_calibration_button"),
                    ) {
                        Text(
                            text = if (language == AppLanguage.ID) {
                                "Catat Prediksi ke Kalibrasi (#38)"
                            } else {
                                "Log Prediction to Calibration (#38)"
                            },
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (linkedExperiment != null) {
                    OutlinedButton(
                        onClick = onToggleLinkedExperiment,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("sim_toggle_linked_experiment"),
                    ) {
                        Icon(Icons.Outlined.Science, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(p.simulatorLinkedExperimentAction)
                    }
                }
                scenario.relatedTopicIds.forEach { topicId ->
                    val label = lessonTitles[topicId] ?: topicId
                    TextButton(
                        onClick = { onOpenLesson(topicId, LessonStage.LEARN) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Outlined.Psychology, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(4.dp))
                        Text("${p.simulatorLinkedTopicAction}: $label")
                    }
                }
            }

            if (showLinkedExperimentCard && linkedExperiment != null) {
                StructuredExperimentCard(
                    experiment = linkedExperiment,
                    record = experimentRecord,
                    exp = exp,
                    language = language,
                    onTransition = onTransitionExperiment,
                    onOpenLesson = onOpenLesson,
                    initiallyExpanded = true,
                )
            }
        }
    }
}
