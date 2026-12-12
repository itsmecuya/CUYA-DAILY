package com.cuya.daily.feature.progress

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Quiz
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.model.LearningActivityType
import com.cuya.daily.core.model.LearningHistoryItem
import com.cuya.daily.core.ui.components.CuyaCategoryCard
import com.cuya.daily.core.ui.components.CuyaEmptyState
import com.cuya.daily.core.ui.components.CuyaErrorState
import com.cuya.daily.core.ui.components.CuyaLoadingState
import com.cuya.daily.core.ui.components.CuyaProgressHeroCard
import com.cuya.daily.core.ui.components.CuyaSectionHeader
import com.cuya.daily.core.ui.strings.LocalAppStrings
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
                        onRetry = viewModel::retry
                    )
                }
            }

            is ProgressUiState.Success -> {
                if (state.isConfirmingWipe) {
                    AlertDialog(
                        onDismissRequest = viewModel::cancelWipeConfirmation,
                        title = { Text(text = strings.settingsDeleteDialogTitle) },
                        text = { Text(text = strings.settingsDeleteDialogBody) },
                        confirmButton = {
                            TextButton(
                                onClick = viewModel::confirmWipePrivateData,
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
                                onClick = viewModel::cancelWipeConfirmation,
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
                    CuyaProgressHeroCard(
                        title = "${strings.progressMasteryTitle} • ${state.masteryPercentage}%",
                        subtitle = strings.learningPrinciple,
                        progressRatio = ratio,
                        progressSummaryLabel = "${
                            strings.formatProgressSummary(
                                state.completedLessonCount,
                                state.totalLessonCount
                            )
                        } • ${strings.formatBookmarksCount(state.bookmarkCount)}"
                    )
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
                    CuyaSectionHeader(title = strings.progressHistoryTitle)
                }

                if (state.recentHistory.isEmpty()) {
                    item(key = "history_empty") {
                        CuyaEmptyState(
                            title = strings.emptyHistoryTitle,
                            subtitle = strings.emptyHistorySubtitle,
                            icon = Icons.Outlined.History
                        )
                    }
                } else {
                    items(
                        items = state.recentHistory,
                        key = { "hist_${it.id}" }
                    ) { item ->
                        HistoryItemCard(
                            item = item,
                            formattedDate = dateFormatter.format(Date(item.createdAtEpochMs)),
                            onClick = { onOpenLesson(item.lessonId) }
                        )
                    }
                }

                val hasAnyPrivateData = state.recentHistory.isNotEmpty() ||
                    state.completedLessonCount > 0 ||
                    state.bookmarkCount > 0
                if (hasAnyPrivateData) {
                    item(key = "clear_history_btn") {
                        OutlinedButton(
                            onClick = viewModel::requestWipeConfirmation,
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
                            Text(text = strings.progressClearPrivateData)
                        }
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun HistoryItemCard(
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

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(CuyaSpacing.Default),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .padding(CuyaSpacing.Small)
                        .size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(CuyaSpacing.Medium))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.lessonTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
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
