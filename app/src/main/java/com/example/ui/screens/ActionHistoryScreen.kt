package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.ActionDateRangeFilter
import com.example.domain.CURATED_PRACTICAL_EXPERIMENT_SPECS
import com.example.domain.CURATED_PRACTICAL_SCENARIO_SPECS
import com.example.domain.ExperimentTransitionOutcome
import com.example.domain.filterActionHistory
import com.example.domain.localize
import com.example.i18n.ExperienceStrings
import com.example.i18n.experimentStatusLabel
import com.example.model.ActionHistoryEvent
import com.example.model.ActionHistoryEventType
import com.example.model.AppLanguage
import com.example.model.ExperimentEvaluationOutcome
import com.example.model.ExperimentLifecycleStatus
import com.example.model.LessonStage
import com.example.ui.CuyaUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PracticalMetricsOverviewCard
import com.example.ui.components.StructuredExperimentCard
import com.example.ui.theme.LocalCuyaColors
import com.example.ui.theme.categoryVisualPalette
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ActionHistoryScreen(
    state: CuyaUiState,
    initialDomainId: String? = null,
    initialTopicId: String? = null,
    onBack: () -> Unit,
    onOpenDecisionSimulator: (String?, String?) -> Unit,
    onOpenLesson: (String, LessonStage) -> Unit,
    onTransitionExperiment: (
        experimentId: String,
        targetStatus: ExperimentLifecycleStatus,
        actualOutcomeNote: String,
        evaluationOutcome: ExperimentEvaluationOutcome?,
        obstacleNote: String,
        reflectionNote: String,
        abandonedReason: String,
    ) -> ExperimentTransitionOutcome,
) {
    BackHandler { onBack() }

    val lang = state.preferences.language
    val exp = state.exp
    val p = exp.practical
    val extra = LocalCuyaColors.current

    var selectedDomain by rememberSaveable(initialDomainId) { mutableStateOf(initialDomainId) }
    var selectedTopicId by rememberSaveable(initialTopicId) { mutableStateOf(initialTopicId) }
    var selectedStatusName by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedDateRangeName by rememberSaveable { mutableStateOf(ActionDateRangeFilter.ALL.name) }

    val selectedStatus = ExperimentLifecycleStatus.entries.find { it.name == selectedStatusName }
    val selectedDateRange = ActionDateRangeFilter.entries.find { it.name == selectedDateRangeName }
        ?: ActionDateRangeFilter.ALL

    val filteredEvents = remember(
        state.actionHistoryEvents,
        selectedDomain,
        selectedStatus,
        selectedTopicId,
        selectedDateRange,
    ) {
        filterActionHistory(
            events = state.actionHistoryEvents,
            domainId = selectedDomain,
            statusFilter = selectedStatus,
            topicId = selectedTopicId,
            dateRange = selectedDateRange,
        )
    }

    val activeExperiments = remember(
        state.activity.actionExperiments,
        selectedDomain,
        selectedStatus,
        selectedTopicId,
        lang,
    ) {
        CURATED_PRACTICAL_EXPERIMENT_SPECS
            .filter { spec ->
                val rec = state.activity.actionExperiments[spec.id] ?: return@filter false
                (selectedDomain.isNullOrBlank() || spec.domainId == selectedDomain) &&
                    (selectedTopicId.isNullOrBlank() || selectedTopicId in spec.relatedTopicIds) &&
                    (selectedStatus == null || rec.status == selectedStatus)
            }
            .map { it.localize(lang) }
    }

    val dateFormatter = remember(lang) {
        val locale = if (lang == AppLanguage.ID) Locale.forLanguageTag("id-ID") else Locale.ENGLISH
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, locale)
    }

    val categoryTitleById = remember(state.categories) {
        state.categories.associate { it.id to it.title }
    }
    val scenarioIds = remember { CURATED_PRACTICAL_SCENARIO_SPECS.map { it.id }.toSet() }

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
                        modifier = Modifier.testTag("action_history_back_button"),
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
                            text = p.actionHistoryTitle,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = p.actionHistorySubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "metrics_overview") {
                    PracticalMetricsOverviewCard(
                        metrics = state.practicalMetrics,
                        exp = exp,
                        onOpenSimulator = { onOpenDecisionSimulator(null, selectedTopicId) },
                    )
                }

                item(key = "filters") {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                FilterChip(
                                    selected = selectedDateRange == ActionDateRangeFilter.ALL,
                                    onClick = { selectedDateRangeName = ActionDateRangeFilter.ALL.name },
                                    label = { Text(p.actionHistoryRangeAll) },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                )
                                FilterChip(
                                    selected = selectedDateRange == ActionDateRangeFilter.LAST_7_DAYS,
                                    onClick = { selectedDateRangeName = ActionDateRangeFilter.LAST_7_DAYS.name },
                                    label = { Text(p.actionHistoryRange7d) },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                )
                                FilterChip(
                                    selected = selectedDateRange == ActionDateRangeFilter.LAST_30_DAYS,
                                    onClick = { selectedDateRangeName = ActionDateRangeFilter.LAST_30_DAYS.name },
                                    label = { Text(p.actionHistoryRange30d) },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                )
                            }

                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                FilterChip(
                                    selected = selectedDomain == null,
                                    onClick = { selectedDomain = null },
                                    label = { Text(p.actionHistoryFilterAllDomains) },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                )
                                state.categories.forEach { cat ->
                                    FilterChip(
                                        selected = selectedDomain == cat.id,
                                        onClick = {
                                            selectedDomain = if (selectedDomain == cat.id) null else cat.id
                                        },
                                        label = { Text(cat.title) },
                                        modifier = Modifier.heightIn(min = 48.dp),
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                FilterChip(
                                    selected = selectedStatus == null,
                                    onClick = { selectedStatusName = null },
                                    label = { Text(p.actionHistoryFilterAllStatuses) },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                )
                                ExperimentLifecycleStatus.entries.forEach { st ->
                                    FilterChip(
                                        selected = selectedStatus == st,
                                        onClick = {
                                            selectedStatusName = if (selectedStatus == st) null else st.name
                                        },
                                        label = { Text(experimentStatusLabel(exp, st)) },
                                        modifier = Modifier.heightIn(min = 48.dp),
                                    )
                                }
                            }

                            selectedTopicId?.let { topic ->
                                val topicTitle = state.lessons.find { it.id == topic }?.title ?: topic
                                FilterChip(
                                    selected = true,
                                    onClick = { selectedTopicId = null },
                                    label = {
                                        Text(
                                            if (lang == AppLanguage.ID) {
                                                "Topik: $topicTitle ×"
                                            } else {
                                                "Topic: $topicTitle ×"
                                            },
                                        )
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                )
                            }
                        }
                    }
                }

                if (activeExperiments.isNotEmpty()) {
                    item(key = "active_experiments_header") {
                        Text(
                            text = p.experimentSectionTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    items(activeExperiments, key = { "active_exp_${it.id}" }) { expSpec ->
                        StructuredExperimentCard(
                            experiment = expSpec,
                            record = state.activity.actionExperiments[expSpec.id],
                            exp = exp,
                            language = lang,
                            onTransition = onTransitionExperiment,
                            onOpenLesson = onOpenLesson,
                            onOpenScenario = { scId -> onOpenDecisionSimulator(scId, null) },
                        )
                    }
                }

                if (filteredEvents.isEmpty()) {
                    item(key = "empty_history") {
                        EmptyStateCard(
                            icon = Icons.Outlined.History,
                            title = p.actionHistoryEmptyTitle,
                            subtitle = p.actionHistoryEmptySubtitle,
                            actionLabel = p.simulatorOpenAction,
                            onAction = { onOpenDecisionSimulator(null, selectedTopicId) },
                            modifier = Modifier.testTag("action_history_empty_card"),
                        )
                    }
                } else {
                    items(filteredEvents, key = { "ev_${it.id}_${it.timestampEpochMs}" }) { event ->
                        ActionHistoryEventCard(
                            event = event,
                            domainTitle = categoryTitleById[event.domainId] ?: event.domainId,
                            formattedTime = dateFormatter.format(Date(event.timestampEpochMs)),
                            exp = exp,
                            isScenarioEvent = event.entityId in scenarioIds,
                            onOpenScenario = { scId -> onOpenDecisionSimulator(scId, null) },
                            onOpenLesson = onOpenLesson,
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
private fun ActionHistoryEventCard(
    event: ActionHistoryEvent,
    domainTitle: String,
    formattedTime: String,
    exp: ExperienceStrings,
    isScenarioEvent: Boolean,
    onOpenScenario: (String) -> Unit,
    onOpenLesson: (String, LessonStage) -> Unit,
) {
    val p = exp.practical
    val extra = LocalCuyaColors.current
    val palette = categoryVisualPalette(event.domainId, extra.isDark)
    val typeBadge = when (event.eventType) {
        ActionHistoryEventType.DECISION_SIMULATED -> p.simulatorTitle
        ActionHistoryEventType.DECISION_REFLECTED -> p.simulatorReflectionHeader
        ActionHistoryEventType.EXPERIMENT_PLANNED -> p.experimentStatusPlanned
        ActionHistoryEventType.EXPERIMENT_STARTED -> p.experimentStatusStarted
        ActionHistoryEventType.EXPERIMENT_COMPLETED -> p.experimentStatusCompleted
        ActionHistoryEventType.EXPERIMENT_EVALUATED -> p.experimentStatusEvaluated
        ActionHistoryEventType.EXPERIMENT_ABANDONED -> p.experimentStatusAbandoned
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("history_event_${event.entityId}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = palette.container,
                    ) {
                        Text(
                            text = domainTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.onContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = extra.surfaceTinted,
                    ) {
                        Text(
                            text = typeBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
                Text(
                    text = formattedTime,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = event.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (event.summary.isNotBlank()) {
                Text(
                    text = event.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (isScenarioEvent) {
                    TextButton(
                        onClick = { onOpenScenario(event.entityId) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(p.simulatorOpenAction)
                    }
                }
                event.topicIds.firstOrNull()?.let { topicId ->
                    TextButton(
                        onClick = { onOpenLesson(topicId, LessonStage.LEARN) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(p.simulatorLinkedTopicAction)
                    }
                }
            }
        }
    }
}
