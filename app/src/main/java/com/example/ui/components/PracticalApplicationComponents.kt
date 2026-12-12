package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PauseCircle
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.ExperimentTransitionOutcome
import com.example.domain.InsightDataSufficiency
import com.example.domain.PracticalExperimentSpec
import com.example.domain.PracticalGrowthInsight
import com.example.domain.PracticalMetricsSummary
import com.example.i18n.ExperienceStrings
import com.example.i18n.evaluationOutcomeLabel
import com.example.i18n.experimentCategoryLabel
import com.example.i18n.experimentStatusLabel
import com.example.model.ActionExperimentRecord
import com.example.model.AppLanguage
import com.example.model.ExperimentEvaluationOutcome
import com.example.model.ExperimentLifecycleStatus
import com.example.model.LessonStage
import com.example.ui.theme.LocalCuyaColors
import com.example.ui.theme.categoryVisualPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StructuredExperimentCard(
    experiment: PracticalExperimentSpec,
    record: ActionExperimentRecord?,
    exp: ExperienceStrings,
    language: AppLanguage,
    onTransition: (
        experimentId: String,
        targetStatus: ExperimentLifecycleStatus,
        actualOutcomeNote: String,
        evaluationOutcome: ExperimentEvaluationOutcome?,
        obstacleNote: String,
        reflectionNote: String,
        abandonedReason: String,
    ) -> ExperimentTransitionOutcome,
    modifier: Modifier = Modifier,
    onOpenLesson: ((String, LessonStage) -> Unit)? = null,
    onOpenScenario: ((String) -> Unit)? = null,
    initiallyExpanded: Boolean = false,
) {
    val p = exp.practical
    val extra = LocalCuyaColors.current
    val palette = categoryVisualPalette(experiment.domainId, extra.isDark)
    val currentStatus = record?.status

    var detailsExpanded by rememberSaveable(experiment.id) { mutableStateOf(initiallyExpanded || currentStatus != null) }
    var showEvaluateForm by rememberSaveable(experiment.id) { mutableStateOf(false) }
    var showAdjustForm by rememberSaveable(experiment.id) { mutableStateOf(false) }

    var outcomeNote by rememberSaveable(experiment.id, record?.actualOutcomeNote) {
        mutableStateOf(record?.actualOutcomeNote.orEmpty())
    }
    var obstacleNote by rememberSaveable(experiment.id, record?.obstacleNote) {
        mutableStateOf(record?.obstacleNote.orEmpty())
    }
    var reflectionNote by rememberSaveable(experiment.id, record?.reflectionNote) {
        mutableStateOf(record?.reflectionNote.orEmpty())
    }
    var abandonReason by rememberSaveable(experiment.id, record?.abandonedReason) {
        mutableStateOf(record?.abandonedReason.orEmpty())
    }
    var selectedEvalOutcomeName by rememberSaveable(experiment.id, record?.evaluationOutcome?.name) {
        mutableStateOf(record?.evaluationOutcome?.name)
    }
    var validationError by rememberSaveable(experiment.id) { mutableStateOf<String?>(null) }

    val statusColor: Color = when (currentStatus) {
        ExperimentLifecycleStatus.PLANNED -> MaterialTheme.colorScheme.secondary
        ExperimentLifecycleStatus.STARTED -> MaterialTheme.colorScheme.primary
        ExperimentLifecycleStatus.COMPLETED -> extra.success
        ExperimentLifecycleStatus.EVALUATED -> extra.success
        ExperimentLifecycleStatus.ABANDONED -> MaterialTheme.colorScheme.onSurfaceVariant
        null -> palette.accent
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (currentStatus == ExperimentLifecycleStatus.STARTED) palette.accent else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("experiment_card_${experiment.id}"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = palette.container,
                    ) {
                        Text(
                            text = experimentCategoryLabel(exp, experiment.category),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.onContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    if (currentStatus != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = statusColor.copy(alpha = 0.14f),
                        ) {
                            Text(
                                text = experimentStatusLabel(exp, currentStatus),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = statusColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
                TextButton(
                    onClick = { detailsExpanded = !detailsExpanded },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(
                        text = if (detailsExpanded) {
                            if (language == AppLanguage.ID) "Ringkas" else "Compact"
                        } else {
                            if (language == AppLanguage.ID) "Detail" else "Details"
                        },
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }

            Text(
                text = experiment.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Text(
                text = "${p.experimentIntendedActionLabel}: ${experiment.intendedAction}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (detailsExpanded) {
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
                            text = "${p.experimentHypothesisLabel}: ${experiment.hypothesis}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${p.experimentDurationLabel}: ${experiment.durationCondition}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "${p.experimentMeasureLabel}: ${experiment.measurementCriteria}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (experiment.expectedObstacles.isNotEmpty()) {
                            Text(
                                text = "${p.experimentObstaclesLabel}: ${experiment.expectedObstacles.joinToString("; ")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (experiment.followUpRecommendation.isNotBlank()) {
                            Text(
                                text = "${p.experimentFollowUpLabel}: ${experiment.followUpRecommendation}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }

                if (record != null && record.status == ExperimentLifecycleStatus.EVALUATED) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = extra.success.copy(alpha = 0.1f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            record.evaluationOutcome?.let { ev ->
                                Text(
                                    text = evaluationOutcomeLabel(exp, ev),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = extra.success,
                                )
                            }
                            if (record.actualOutcomeNote.isNotBlank()) {
                                Text(
                                    text = record.actualOutcomeNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            if (record.reflectionNote.isNotBlank()) {
                                Text(
                                    text = record.reflectionNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                if (record != null && record.status == ExperimentLifecycleStatus.ABANDONED) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = p.experimentAbandonCalmNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (record.abandonedReason.isNotBlank()) {
                                Text(
                                    text = record.abandonedReason,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }

                if (showEvaluateForm) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            ExperimentEvaluationOutcome.entries.forEach { ev ->
                                val selected = selectedEvalOutcomeName == ev.name
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        selectedEvalOutcomeName = ev.name
                                        validationError = null
                                    },
                                    label = { Text(evaluationOutcomeLabel(exp, ev)) },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                )
                            }
                        }
                        OutlinedTextField(
                            value = outcomeNote,
                            onValueChange = {
                                outcomeNote = it
                                validationError = null
                            },
                            placeholder = { Text(p.experimentOutcomePlaceholder) },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                        )
                        OutlinedTextField(
                            value = obstacleNote,
                            onValueChange = { obstacleNote = it },
                            placeholder = { Text(p.experimentObstaclePlaceholder) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                        )
                        OutlinedTextField(
                            value = reflectionNote,
                            onValueChange = { reflectionNote = it },
                            placeholder = { Text(p.experimentReflectionPlaceholder) },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                        )
                        validationError?.let { err ->
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = {
                                    val chosenEval = ExperimentEvaluationOutcome.entries.find {
                                        it.name == selectedEvalOutcomeName
                                    }
                                    val res = onTransition(
                                        experiment.id,
                                        ExperimentLifecycleStatus.EVALUATED,
                                        outcomeNote,
                                        chosenEval,
                                        obstacleNote,
                                        reflectionNote,
                                        "",
                                    )
                                    if (res.validationError != null) {
                                        validationError = res.validationError
                                    } else {
                                        validationError = null
                                        showEvaluateForm = false
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("exp_save_eval_${experiment.id}"),
                            ) {
                                Text(p.experimentEvaluateAction)
                            }
                            TextButton(
                                onClick = {
                                    showEvaluateForm = false
                                    validationError = null
                                },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text(if (language == AppLanguage.ID) "Batal" else "Cancel")
                            }
                        }
                    }
                }

                if (showAdjustForm) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = p.experimentAbandonCalmNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        OutlinedTextField(
                            value = abandonReason,
                            onValueChange = { abandonReason = it },
                            placeholder = { Text(p.experimentAbandonPlaceholder) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    onTransition(
                                        experiment.id,
                                        ExperimentLifecycleStatus.ABANDONED,
                                        outcomeNote,
                                        null,
                                        obstacleNote,
                                        reflectionNote,
                                        abandonReason,
                                    )
                                    showAdjustForm = false
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("exp_confirm_abandon_${experiment.id}"),
                            ) {
                                Icon(Icons.Outlined.PauseCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(6.dp))
                                Text(p.experimentAbandonAction)
                            }
                            TextButton(
                                onClick = { showAdjustForm = false },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text(if (language == AppLanguage.ID) "Batal" else "Cancel")
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (currentStatus == null || currentStatus == ExperimentLifecycleStatus.ABANDONED) {
                        OutlinedButton(
                            onClick = {
                                onTransition(
                                    experiment.id,
                                    ExperimentLifecycleStatus.PLANNED,
                                    "",
                                    null,
                                    "",
                                    "",
                                    "",
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("exp_plan_${experiment.id}"),
                        ) {
                            Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(if (currentStatus == ExperimentLifecycleStatus.ABANDONED) p.experimentReopenAction else p.experimentPlanAction)
                        }
                        Button(
                            onClick = {
                                onTransition(
                                    experiment.id,
                                    ExperimentLifecycleStatus.STARTED,
                                    "",
                                    null,
                                    "",
                                    "",
                                    "",
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("exp_start_${experiment.id}"),
                        ) {
                            Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(p.experimentStartAction)
                        }
                    } else if (currentStatus == ExperimentLifecycleStatus.PLANNED) {
                        Button(
                            onClick = {
                                onTransition(
                                    experiment.id,
                                    ExperimentLifecycleStatus.STARTED,
                                    "",
                                    null,
                                    "",
                                    "",
                                    "",
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("exp_start_${experiment.id}"),
                        ) {
                            Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(p.experimentStartAction)
                        }
                        OutlinedButton(
                            onClick = { showAdjustForm = !showAdjustForm },
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(p.experimentAbandonAction)
                        }
                    } else if (currentStatus == ExperimentLifecycleStatus.STARTED) {
                        Button(
                            onClick = {
                                onTransition(
                                    experiment.id,
                                    ExperimentLifecycleStatus.COMPLETED,
                                    outcomeNote,
                                    null,
                                    obstacleNote,
                                    reflectionNote,
                                    "",
                                )
                                showEvaluateForm = true
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("exp_complete_${experiment.id}"),
                        ) {
                            Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(p.experimentCompleteAction)
                        }
                        OutlinedButton(
                            onClick = { showAdjustForm = !showAdjustForm },
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(p.experimentAbandonAction)
                        }
                    } else if (currentStatus == ExperimentLifecycleStatus.COMPLETED) {
                        Button(
                            onClick = { showEvaluateForm = !showEvaluateForm },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("exp_open_eval_${experiment.id}"),
                        ) {
                            Icon(Icons.Outlined.RateReview, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(p.experimentEvaluateAction)
                        }
                    } else if (currentStatus == ExperimentLifecycleStatus.EVALUATED) {
                        OutlinedButton(
                            onClick = { showEvaluateForm = !showEvaluateForm },
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Icon(Icons.Outlined.RateReview, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(if (language == AppLanguage.ID) "Perbarui Evaluasi" else "Edit Evaluation")
                        }
                    }

                    onOpenScenario?.let { openSc ->
                        experiment.relatedScenarioIds.firstOrNull()?.let { scId ->
                            TextButton(
                                onClick = { openSc(scId) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text(p.simulatorOpenAction)
                            }
                        }
                    }

                    onOpenLesson?.let { openLesson ->
                        experiment.relatedTopicIds.firstOrNull()?.let { topicId ->
                            TextButton(
                                onClick = { openLesson(topicId, LessonStage.LEARN) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text(p.simulatorLinkedTopicAction)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PracticalMetricsOverviewCard(
    metrics: PracticalMetricsSummary,
    exp: ExperienceStrings,
    modifier: Modifier = Modifier,
    onOpenActionHistory: (() -> Unit)? = null,
    onOpenSimulator: (() -> Unit)? = null,
) {
    val p = exp.practical
    val extra = LocalCuyaColors.current

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("practical_metrics_overview_card"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Outlined.Science,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Column {
                        Text(
                            text = p.progressPracticalTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = p.progressPracticalSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PracticalMetricPill(
                    label = p.progressSimulatedDecisionsLabel,
                    value = "${metrics.simulatedDecisionsCount}/${metrics.totalScenarios}",
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth(0.47f),
                )
                PracticalMetricPill(
                    label = p.progressPlannedActiveLabel,
                    value = "${metrics.plannedCount + metrics.startedCount}",
                    accent = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.fillMaxWidth(0.47f),
                )
                PracticalMetricPill(
                    label = p.progressActionCompletedLabel,
                    value = "${metrics.completedCount}",
                    accent = extra.success,
                    modifier = Modifier.fillMaxWidth(0.47f),
                )
                PracticalMetricPill(
                    label = p.progressEvaluatedOutcomesLabel,
                    value = "${metrics.evaluatedCount}",
                    accent = extra.success,
                    modifier = Modifier.fillMaxWidth(0.47f),
                )
                if (metrics.abandonedCount > 0) {
                    PracticalMetricPill(
                        label = p.progressAdjustedPausedLabel,
                        value = "${metrics.abandonedCount}",
                        accent = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth(0.47f),
                    )
                }
            }

            if (onOpenActionHistory != null || onOpenSimulator != null) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    onOpenActionHistory?.let { openHist ->
                        OutlinedButton(
                            onClick = openHist,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("open_action_history_button"),
                        ) {
                            Icon(Icons.Outlined.History, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(p.actionHistoryOpenAction)
                        }
                    }
                    onOpenSimulator?.let { openSim ->
                        Button(
                            onClick = openSim,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("open_decision_simulator_button"),
                        ) {
                            Icon(Icons.Outlined.Psychology, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(p.simulatorOpenAction)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PracticalMetricPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val extra = LocalCuyaColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = extra.surfaceTinted,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = accent,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun PracticalGrowthInsightsCard(
    insights: List<PracticalGrowthInsight>,
    exp: ExperienceStrings,
    onOpenScenario: (String?) -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenActionHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = exp.practical
    val extra = LocalCuyaColors.current

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = p.progressPracticalInsightsTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = p.progressPracticalInsightsSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            insights.forEach { insight ->
                val sufficiencyLabel = when (insight.dataSufficiency) {
                    InsightDataSufficiency.INSUFFICIENT -> exp.homeInsightDataInsufficient
                    InsightDataSufficiency.LOW -> exp.homeInsightDataLow
                    InsightDataSufficiency.GOOD -> exp.homeInsightDataGood
                }
                val sufficiencyColor = when (insight.dataSufficiency) {
                    InsightDataSufficiency.INSUFFICIENT -> MaterialTheme.colorScheme.onSurfaceVariant
                    InsightDataSufficiency.LOW -> MaterialTheme.colorScheme.tertiary
                    InsightDataSufficiency.GOOD -> extra.success
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = extra.surfaceTinted,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = insight.timeframeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = sufficiencyColor.copy(alpha = 0.14f),
                            ) {
                                Text(
                                    text = sufficiencyLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = sufficiencyColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }
                        Text(
                            text = insight.claim,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = insight.evidence,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .heightIn(min = 48.dp)
                                .clickable {
                                    when {
                                        insight.opensActionHistory -> onOpenActionHistory()
                                        insight.targetScenarioId != null -> onOpenScenario(insight.targetScenarioId)
                                        insight.targetLessonId != null -> onOpenLesson(insight.targetLessonId)
                                        else -> onOpenActionHistory()
                                    }
                                }
                                .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = insight.suggestedActionLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
