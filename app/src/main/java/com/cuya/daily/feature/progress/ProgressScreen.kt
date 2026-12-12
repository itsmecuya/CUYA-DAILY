package com.cuya.daily.feature.progress

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.model.GrowthPillar
import com.cuya.daily.core.model.LearningActivityType
import com.cuya.daily.core.model.LearningHistoryItem
import com.cuya.daily.core.ui.components.AchievementBadgeCard
import com.cuya.daily.core.ui.components.AnimatedProgressRing
import com.cuya.daily.core.ui.components.ConsistencyHeatmapGrid
import com.cuya.daily.core.ui.components.CuyaCategoryCard
import com.cuya.daily.core.ui.components.CuyaEmptyState
import com.cuya.daily.core.ui.components.CuyaErrorState
import com.cuya.daily.core.ui.components.CuyaLoadingState
import com.cuya.daily.core.ui.components.CuyaSectionHeader
import com.cuya.daily.core.ui.components.EmptyVisualKind
import com.cuya.daily.core.ui.components.WeeklyActivityBarChart
import com.cuya.daily.core.ui.strings.LocalAppStrings
import com.cuya.daily.core.ui.strings.LocalExperienceStrings
import com.cuya.daily.core.ui.theme.CuyaSpacing
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProgressScreen(
    viewModel: ProgressViewModel,
    onOpenCategory: (String) -> Unit,
    onOpenLesson: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = LocalAppStrings.current
    val snackbarHostState = remember { SnackbarHostState() }

    val successState = uiState as? ProgressUiState.Success
    val actionError = successState?.actionError
    val wipeCompletedAtMs = successState?.wipeCompletedAtMs

    LaunchedEffect(actionError) {
        if (!actionError.isNullOrBlank()) {
            snackbarHostState.showSnackbar(actionError)
            viewModel.dismissActionError()
        }
    }

    LaunchedEffect(wipeCompletedAtMs) {
        if (wipeCompletedAtMs != null) {
            snackbarHostState.showSnackbar(strings.privateDataClearedNotice)
            viewModel.dismissWipeNotice()
        }
    }

    ProgressScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onRetry = viewModel::retry,
        onRequestWipe = viewModel::requestWipeConfirmation,
        onCancelWipe = viewModel::cancelWipeConfirmation,
        onConfirmWipe = viewModel::confirmWipePrivateData,
        onOpenCategory = onOpenCategory,
        onOpenLesson = onOpenLesson,
        modifier = modifier
    )
}

@Composable
internal fun ProgressScreenContent(
    uiState: ProgressUiState,
    snackbarHostState: SnackbarHostState,
    onRetry: () -> Unit,
    onRequestWipe: () -> Unit,
    onCancelWipe: () -> Unit,
    onConfirmWipe: () -> Unit,
    onOpenCategory: (String) -> Unit,
    onOpenLesson: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val exp = LocalExperienceStrings.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        when (val state = uiState) {
            ProgressUiState.Loading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(CuyaSpacing.Default),
                    verticalArrangement = Arrangement.Center
                ) {
                    CuyaLoadingState()
                }
            }

            is ProgressUiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(CuyaSpacing.Default),
                    verticalArrangement = Arrangement.Center
                ) {
                    CuyaErrorState(
                        message = state.message,
                        onRetry = onRetry
                    )
                }
            }

            is ProgressUiState.Success -> {
                if (state.isConfirmingWipe) {
                    AlertDialog(
                        onDismissRequest = onCancelWipe,
                        title = { Text(text = strings.settingsDeleteDialogTitle) },
                        text = { Text(text = strings.settingsDeleteDialogBody) },
                        confirmButton = {
                            TextButton(
                                onClick = onConfirmWipe,
                                enabled = !state.isWiping,
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                )
                            ) {
                                Text(text = strings.settingsDeleteDialogConfirm)
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = onCancelWipe,
                                enabled = !state.isWiping
                            ) {
                                Text(text = strings.settingsDeleteDialogCancel)
                            }
                        }
                    )
                }

                val ratio = (state.masteryPercentage / 100f).coerceIn(0f, 1f)
                val dateFormatter = remember(state.language) {
                    val locale = when (state.language) {
                        AppLanguage.INDONESIAN -> Locale.forLanguageTag("id-ID")
                        AppLanguage.ENGLISH -> Locale.ENGLISH
                    }
                    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, locale)
                }
                val rankTitle = exp.rankTitle(state.learnerRank.level)
                val totalActivitiesCount = state.recentHistory.size + state.growthTimelineEntries.size

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(CuyaSpacing.Default),
                    verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Large)
                ) {
                    item(key = "progress_header") {
                        CuyaSectionHeader(
                            title = strings.progressTitle,
                            subtitle = strings.progressMasterySubtitle
                        )
                    }

                    item(key = "progress_hero") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.extraLarge,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Column(
                                modifier = Modifier.padding(CuyaSpacing.Large),
                                verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Default)
                                ) {
                                    AnimatedProgressRing(
                                        progress = ratio,
                                        size = 92.dp,
                                        strokeWidth = 9.dp,
                                        trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
                                        indicatorColor = MaterialTheme.colorScheme.primary
                                    ) {
                                        Text(
                                            text = "${state.masteryPercentage}%",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Surface(
                                            shape = MaterialTheme.shapes.small,
                                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
                                        ) {
                                            Text(
                                                text = exp.progressRankFormat
                                                    .replace("%1\$d", state.learnerRank.level.toString())
                                                    .replace("%2\$s", rankTitle),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                        Text(
                                            text = strings.progressMasteryTitle,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            text = strings.formatProgressSummary(
                                                state.completedLessonCount,
                                                state.totalLessonCount
                                            ),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.90f)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
                                ) {
                                    ProgressMiniMetric(
                                        value = state.streakSummary.currentStreakDays.toString(),
                                        label = exp.progressStreakLabel,
                                        modifier = Modifier.weight(1f)
                                    )
                                    ProgressMiniMetric(
                                        value = state.decisionLabCompletedCount.toString(),
                                        label = strings.decisionLabBadge,
                                        modifier = Modifier.weight(1f)
                                    )
                                    ProgressMiniMetric(
                                        value = state.experimentsCompletedCount.toString(),
                                        label = exp.progressExperimentsCountLabel,
                                        modifier = Modifier.weight(1f)
                                    )
                                    ProgressMiniMetric(
                                        value = state.thinkExercisesCompletedCount.toString(),
                                        label = exp.progressThinkCountLabel,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    if (state.heatmapDays.isNotEmpty()) {
                        item(key = "consistency_heatmap") {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.large,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier.padding(CuyaSpacing.Default),
                                    verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
                                ) {
                                    CuyaSectionHeader(
                                        title = exp.progressHeatmapTitle,
                                        subtitle = exp.progressHeatmapSubtitle
                                    )
                                    ConsistencyHeatmapGrid(
                                        cells = state.heatmapDays,
                                        lessLabel = exp.progressHeatmapLess,
                                        moreLabel = exp.progressHeatmapMore
                                    )
                                }
                            }
                        }
                    }

                    item(key = "weekly_activity") {
                        Column(verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)) {
                            CuyaSectionHeader(
                                title = exp.progressWeeklyChartTitle,
                                subtitle = exp.progressWeeklyChartSubtitle
                            )
                            WeeklyActivityBarChart(
                                days = state.streakSummary.weeklyDays,
                                emptyMessage = exp.progressWeeklyChartEmpty
                            )
                        }
                    }

                    if (state.achievements.isNotEmpty()) {
                        item(key = "progress_achievements") {
                            Column(verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)) {
                                CuyaSectionHeader(
                                    title = exp.challengeBadgesHeader,
                                    subtitle = exp.homeAchievementsUnlockedFormat
                                        .replace(
                                            "%1\$d",
                                            state.achievements.count { it.isUnlocked }.toString()
                                        )
                                        .replace("%2\$d", state.achievements.size.toString())
                                )
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
                                ) {
                                    items(
                                        items = state.achievements,
                                        key = { "prog_badge_${it.id.name}" }
                                    ) { milestone ->
                                        AchievementBadgeCard(
                                            milestone = milestone,
                                            compact = false,
                                            modifier = Modifier.width(208.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "category_mastery_header") {
                        CuyaSectionHeader(title = strings.progressCategoryMasteryTitle)
                    }

                    items(
                        items = state.categories,
                        key = { "cat_${it.id}" }
                    ) { category ->
                        CuyaCategoryCard(
                            category = category,
                            onClick = { onOpenCategory(category.id) }
                        )
                    }

                    item(key = "history_header") {
                        CuyaSectionHeader(
                            title = strings.progressHistoryTitle,
                            subtitle = if (totalActivitiesCount > 0) {
                                exp.progressActivitiesCountFormat.replace(
                                    "%d",
                                    totalActivitiesCount.toString()
                                )
                            } else {
                                null
                            }
                        )
                    }

                    if (totalActivitiesCount == 0) {
                        item(key = "history_empty") {
                            CuyaEmptyState(
                                title = strings.emptyHistoryTitle,
                                subtitle = strings.emptyHistorySubtitle,
                                visualKind = EmptyVisualKind.HISTORY
                            )
                        }
                    } else {
                        items(
                            items = state.growthTimelineEntries,
                            key = { "growth_${it.id}_${it.timestampEpochMs}" }
                        ) { entry ->
                            GrowthTimelineRow(
                                entry = entry,
                                formattedDate = dateFormatter.format(Date(entry.timestampEpochMs)),
                                onClick = { onOpenLesson(entry.lessonId) }
                            )
                        }
                        items(
                            items = state.recentHistory,
                            key = { "hist_${it.id}" }
                        ) { item ->
                            HistoryTimelineRow(
                                item = item,
                                formattedDate = dateFormatter.format(Date(item.createdAtEpochMs)),
                                onClick = { onOpenLesson(item.lessonId) }
                            )
                        }
                    }

                    val hasAnyPrivateData = state.recentHistory.isNotEmpty() ||
                        state.growthTimelineEntries.isNotEmpty() ||
                        state.completedLessonCount > 0 ||
                        state.bookmarkCount > 0
                    if (hasAnyPrivateData) {
                        item(key = "clear_history_btn") {
                            OutlinedButton(
                                onClick = onRequestWipe,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = CuyaSpacing.MinTouchTarget),
                                shape = MaterialTheme.shapes.medium,
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(CuyaSpacing.Small))
                                Text(
                                    text = strings.progressClearPrivateData,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressMiniMetric(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun GrowthTimelineRow(
    entry: GrowthTimelineEntry,
    formattedDate: String,
    onClick: () -> Unit
) {
    val exp = LocalExperienceStrings.current
    val (icon, label) = when (entry.pillar) {
        GrowthPillar.DO -> Icons.Outlined.PlayCircle to exp.progressTimelineGrowthExperiment
        GrowthPillar.THINK -> Icons.Outlined.Science to exp.progressTimelineGrowthThink
        else -> Icons.Outlined.CheckCircle to exp.pillarTitle(entry.pillar)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 8.dp, end = CuyaSpacing.Medium)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(16.dp)
                )
            }
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(22.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
        }

        Surface(
            onClick = onClick,
            modifier = Modifier.weight(1f),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.28f))
        ) {
            Column(modifier = Modifier.padding(CuyaSpacing.Default)) {
                Text(
                    text = entry.lessonTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (entry.note.isNotBlank()) "$label • ${entry.note}" else label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun HistoryTimelineRow(
    item: LearningHistoryItem,
    formattedDate: String,
    onClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    val (icon, label) = when (item.activityType) {
        LearningActivityType.LESSON_STARTED ->
            Icons.Outlined.History to item.summaryLabel
        LearningActivityType.LESSON_COMPLETED ->
            Icons.Outlined.CheckCircle to strings.progressActivityLessonDone
        LearningActivityType.QUIZ_COMPLETED ->
            Icons.Outlined.Quiz to strings.progressActivityQuizDone
        LearningActivityType.DECISION_LAB_COMPLETED ->
            Icons.Outlined.Psychology to strings.progressActivityDecisionDone
        LearningActivityType.REFLECTION_SAVED ->
            Icons.Outlined.EditNote to strings.progressActivityReflectionSaved
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 8.dp, end = CuyaSpacing.Medium)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(16.dp)
                )
            }
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(22.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
        }

        Surface(
            onClick = onClick,
            modifier = Modifier.weight(1f),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(CuyaSpacing.Default)) {
                Text(
                    text = item.lessonTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (item.scoreValue != null) {
                        "$label (${item.scoreValue})"
                    } else {
                        label
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
