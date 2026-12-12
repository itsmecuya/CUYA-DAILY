package com.cuya.daily.feature.challenge

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.PendingActions
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuya.daily.core.ui.components.CuyaEmptyState
import com.cuya.daily.core.ui.components.CuyaErrorState
import com.cuya.daily.core.ui.components.CuyaFilterChip
import com.cuya.daily.core.ui.components.CuyaLoadingState
import com.cuya.daily.core.ui.components.CuyaPrimaryActionButton
import com.cuya.daily.core.ui.components.CuyaSectionHeader
import com.cuya.daily.core.ui.components.CuyaTonalActionButton
import com.cuya.daily.core.ui.strings.LocalAppStrings
import com.cuya.daily.core.ui.theme.CuyaSpacing
import com.cuya.daily.feature.lesson.LessonStage

@Composable
fun ChallengeScreen(
    viewModel: ChallengeViewModel,
    onOpenLessonStage: (lessonId: String, stage: LessonStage) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedFilter by viewModel.selectedFilter.collectAsStateWithLifecycle()
    val strings = LocalAppStrings.current

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = CuyaSpacing.Default,
                    end = CuyaSpacing.Default,
                    top = CuyaSpacing.Default
                )
        ) {
            CuyaSectionHeader(
                title = strings.challengeTitle,
                subtitle = strings.challengeSubtitle
            )
        }

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(
                horizontal = CuyaSpacing.Default,
                vertical = CuyaSpacing.Medium
            ),
            horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
        ) {
            items(ChallengeFilter.entries) { filter ->
                val label = when (filter) {
                    ChallengeFilter.ALL -> strings.challengeFilterAll
                    ChallengeFilter.PENDING_QUIZ -> strings.challengeFilterPendingQuiz
                    ChallengeFilter.PENDING_DECISION_LAB -> strings.challengeFilterPendingDecision
                    ChallengeFilter.COMPLETED -> strings.challengeFilterCompleted
                }
                CuyaFilterChip(
                    selected = selectedFilter == filter,
                    label = label,
                    onClick = { viewModel.selectFilter(filter) }
                )
            }
        }

        when (val state = uiState) {
            ChallengeUiState.Loading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(CuyaSpacing.Default),
                    verticalArrangement = Arrangement.Center
                ) {
                    CuyaLoadingState()
                }
            }

            is ChallengeUiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(CuyaSpacing.Default),
                    verticalArrangement = Arrangement.Center
                ) {
                    CuyaErrorState(
                        message = state.message,
                        onRetry = viewModel::retry
                    )
                }
            }

            is ChallengeUiState.Empty -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(CuyaSpacing.Default),
                    verticalArrangement = Arrangement.Center
                ) {
                    CuyaEmptyState(
                        title = strings.challengeEmptyTitle,
                        subtitle = strings.challengeEmptySubtitle,
                        icon = Icons.Outlined.EmojiEvents,
                        actionLabel = if (state.activeFilter != ChallengeFilter.ALL) {
                            strings.challengeFilterAll
                        } else {
                            null
                        },
                        onAction = if (state.activeFilter != ChallengeFilter.ALL) {
                            { viewModel.selectFilter(ChallengeFilter.ALL) }
                        } else {
                            null
                        }
                    )
                }
            }

            is ChallengeUiState.Success -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = CuyaSpacing.Default,
                        end = CuyaSpacing.Default,
                        bottom = CuyaSpacing.Large
                    ),
                    verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
                ) {
                    item(key = "challenge_summary") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Column(modifier = Modifier.padding(CuyaSpacing.Default)) {
                                Text(
                                    text = strings.formatChallengeSummary(
                                        quizzes = state.quizzesCompletedCount,
                                        labs = state.decisionLabsCompletedCount,
                                        total = state.totalChallenges
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    items(
                        items = state.items,
                        key = { it.lesson.id }
                    ) { item ->
                        ChallengeCard(
                            item = item,
                            onOpenLessonStage = onOpenLessonStage
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChallengeCard(
    item: ChallengeLessonItem,
    onOpenLessonStage: (lessonId: String, stage: LessonStage) -> Unit
) {
    val strings = LocalAppStrings.current
    val lesson = item.lesson

    Surface(
        onClick = { onOpenLessonStage(lesson.id, LessonStage.LEARN) },
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(CuyaSpacing.Default)) {
            Text(
                text = lesson.categoryTitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = lesson.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(CuyaSpacing.Medium))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
            ) {
                StatusIndicatorBox(
                    icon = if (item.quizCompleted) Icons.Outlined.CheckCircle else Icons.Outlined.Quiz,
                    text = if (item.quizCompleted) {
                        lesson.bestQuizScore?.let { best ->
                            strings.formatQuizScore(best, lesson.totalQuizQuestions)
                        } ?: strings.challengeQuizDone
                    } else {
                        strings.challengeQuizPending
                    },
                    done = item.quizCompleted,
                    modifier = Modifier.weight(1f)
                )
                StatusIndicatorBox(
                    icon = if (item.decisionLabCompleted) {
                        Icons.Outlined.CheckCircle
                    } else {
                        Icons.Outlined.PendingActions
                    },
                    text = if (item.decisionLabCompleted) {
                        strings.challengeDecisionDone
                    } else {
                        strings.challengeDecisionPending
                    },
                    done = item.decisionLabCompleted,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(CuyaSpacing.Medium))

            val fontScale = LocalDensity.current.fontScale
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val stackActions = maxWidth < 330.dp || fontScale >= 1.2f
                val decisionActionText = if (!item.decisionLabCompleted) {
                    strings.challengeOpenDecisionAction
                } else {
                    strings.decisionLabBadge
                }

                if (stackActions) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
                    ) {
                        if (!item.quizCompleted) {
                            CuyaPrimaryActionButton(
                                text = strings.challengeTakeQuizAction,
                                onClick = { onOpenLessonStage(lesson.id, LessonStage.QUIZ) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            CuyaTonalActionButton(
                                text = strings.challengeReviewAction,
                                onClick = { onOpenLessonStage(lesson.id, LessonStage.QUIZ) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        CuyaTonalActionButton(
                            text = decisionActionText,
                            onClick = { onOpenLessonStage(lesson.id, LessonStage.DECISION_LAB) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
                    ) {
                        if (!item.quizCompleted) {
                            CuyaPrimaryActionButton(
                                text = strings.challengeTakeQuizAction,
                                onClick = { onOpenLessonStage(lesson.id, LessonStage.QUIZ) },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            CuyaTonalActionButton(
                                text = strings.challengeReviewAction,
                                onClick = { onOpenLessonStage(lesson.id, LessonStage.QUIZ) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        CuyaTonalActionButton(
                            text = decisionActionText,
                            onClick = { onOpenLessonStage(lesson.id, LessonStage.DECISION_LAB) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusIndicatorBox(
    icon: ImageVector,
    text: String,
    done: Boolean,
    modifier: Modifier = Modifier
) {
    val bg = if (done) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val fg = if (done) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = CuyaSpacing.Small, vertical = CuyaSpacing.Small),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
