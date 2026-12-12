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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuya.daily.core.model.GrowthPillar
import com.cuya.daily.core.ui.components.AchievementBadgeCard
import com.cuya.daily.core.ui.components.AnimatedProgressRing
import com.cuya.daily.core.ui.components.CategoryVisualEmblem
import com.cuya.daily.core.ui.components.CuyaEmptyState
import com.cuya.daily.core.ui.components.CuyaErrorState
import com.cuya.daily.core.ui.components.CuyaFilterChip
import com.cuya.daily.core.ui.components.CuyaLoadingState
import com.cuya.daily.core.ui.components.CuyaPrimaryActionButton
import com.cuya.daily.core.ui.components.CuyaSectionHeader
import com.cuya.daily.core.ui.components.CuyaTonalActionButton
import com.cuya.daily.core.ui.components.EmptyVisualKind
import com.cuya.daily.core.ui.components.MicroExperimentActionCard
import com.cuya.daily.core.ui.components.ThinkExerciseCard
import com.cuya.daily.core.ui.strings.LocalAppStrings
import com.cuya.daily.core.ui.strings.LocalExperienceStrings
import com.cuya.daily.core.ui.theme.CuyaSpacing
import com.cuya.daily.core.ui.theme.LocalIsDarkTheme
import com.cuya.daily.core.ui.theme.categoryVisualPalette
import com.cuya.daily.feature.lesson.LessonStage

@Composable
fun ChallengeScreen(
    viewModel: ChallengeViewModel,
    onOpenLessonStage: (lessonId: String, stage: LessonStage) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedFilter by viewModel.selectedFilter.collectAsStateWithLifecycle()
    val selectedFocus by viewModel.selectedFocus.collectAsStateWithLifecycle()

    ChallengeScreenContent(
        uiState = uiState,
        selectedFilter = selectedFilter,
        selectedFocus = selectedFocus,
        onSelectFilter = viewModel::selectFilter,
        onSelectFocus = viewModel::selectFocus,
        onToggleGrowthAction = viewModel::toggleGrowthAction,
        onRetry = viewModel::retry,
        onOpenLessonStage = onOpenLessonStage,
        modifier = modifier
    )
}

@Composable
internal fun ChallengeScreenContent(
    uiState: ChallengeUiState,
    selectedFilter: ChallengeFilter,
    onSelectFilter: (ChallengeFilter) -> Unit,
    onRetry: () -> Unit,
    onOpenLessonStage: (lessonId: String, stage: LessonStage) -> Unit,
    modifier: Modifier = Modifier,
    selectedFocus: ActionCenterFocus = ActionCenterFocus.ALL,
    onSelectFocus: (ActionCenterFocus) -> Unit = {},
    onToggleGrowthAction: (String, GrowthPillar, String, String) -> Unit = { _, _, _, _ -> }
) {
    val strings = LocalAppStrings.current
    val exp = LocalExperienceStrings.current
    val isDark = LocalIsDarkTheme.current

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
                vertical = CuyaSpacing.Small
            ),
            horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
        ) {
            items(
                items = ActionCenterFocus.entries,
                key = { "focus_${it.name}" }
            ) { focus ->
                val focusLabel = when (focus) {
                    ActionCenterFocus.ALL -> exp.challengeFocusAll
                    ActionCenterFocus.THINK -> exp.challengeFocusThink
                    ActionCenterFocus.DECIDE -> exp.challengeFocusDecide
                    ActionCenterFocus.DO -> exp.challengeFocusDo
                }
                CuyaFilterChip(
                    selected = selectedFocus == focus,
                    label = focusLabel,
                    onClick = { onSelectFocus(focus) }
                )
            }
        }

        if (selectedFocus == ActionCenterFocus.ALL || selectedFocus == ActionCenterFocus.DECIDE) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(
                    horizontal = CuyaSpacing.Default,
                    vertical = CuyaSpacing.ExtraSmall
                ),
                horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
            ) {
                items(
                    items = ChallengeFilter.entries,
                    key = { it.name }
                ) { filter ->
                    val label = when (filter) {
                        ChallengeFilter.ALL -> strings.challengeFilterAll
                        ChallengeFilter.PENDING_QUIZ -> strings.challengeFilterPendingQuiz
                        ChallengeFilter.PENDING_DECISION_LAB -> strings.challengeFilterPendingDecision
                        ChallengeFilter.COMPLETED -> strings.challengeFilterCompleted
                    }
                    CuyaFilterChip(
                        selected = selectedFilter == filter,
                        label = label,
                        onClick = { onSelectFilter(filter) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(CuyaSpacing.Small))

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
                        onRetry = onRetry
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
                        visualKind = EmptyVisualKind.CHALLENGES,
                        actionLabel = if (state.activeFilter != ChallengeFilter.ALL) {
                            strings.challengeFilterAll
                        } else {
                            null
                        },
                        onAction = if (state.activeFilter != ChallengeFilter.ALL) {
                            { onSelectFilter(ChallengeFilter.ALL) }
                        } else {
                            null
                        }
                    )
                }
            }

            is ChallengeUiState.Success -> {
                val ratio = if (state.totalChallenges > 0) {
                    state.fullyCompletedCount.toFloat() / state.totalChallenges.toFloat()
                } else {
                    0f
                }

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
                            Row(
                                modifier = Modifier.padding(CuyaSpacing.Default),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Default)
                            ) {
                                AnimatedProgressRing(
                                    progress = ratio,
                                    size = 64.dp,
                                    strokeWidth = 6.dp,
                                    trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
                                    indicatorColor = MaterialTheme.colorScheme.primary
                                ) {
                                    Text(
                                        text = "${state.fullyCompletedCount}/${state.totalChallenges}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = strings.formatChallengeSummary(
                                            quizzes = state.quizzesCompletedCount,
                                            labs = state.decisionLabsCompletedCount,
                                            total = state.totalChallenges
                                        ),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "${exp.progressExperimentsCountLabel}: ${state.experimentsCompletedCount}/${state.microExperiments.size} • ${exp.progressThinkCountLabel}: ${state.thinkExercisesCompletedCount}/${state.thinkExercises.size}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    if (selectedFocus == ActionCenterFocus.ALL) {
                        state.nextQuestLesson?.let { quest ->
                            item(key = "next_quest_spotlight") {
                                val questStage = if (!quest.quizCompleted) {
                                    LessonStage.QUIZ
                                } else {
                                    LessonStage.DECISION_LAB
                                }
                                val questPalette = categoryVisualPalette(quest.lesson.categoryId, isDark)
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = MaterialTheme.shapes.large,
                                    color = questPalette.container.copy(alpha = 0.52f),
                                    border = BorderStroke(1.dp, questPalette.accent.copy(alpha = 0.35f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(CuyaSpacing.Default),
                                        verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
                                        ) {
                                            CategoryVisualEmblem(
                                                categoryId = quest.lesson.categoryId,
                                                size = 36.dp
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = exp.challengeQuestTitle,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = questPalette.accent
                                                )
                                                Text(
                                                    text = quest.lesson.title,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                        CuyaPrimaryActionButton(
                                            text = "${exp.challengeQuestAction} • ${
                                                if (questStage == LessonStage.QUIZ) {
                                                    strings.lessonStageQuiz
                                                } else {
                                                    strings.decisionLabBadge
                                                }
                                            }",
                                            onClick = { onOpenLessonStage(quest.lesson.id, questStage) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("action_center_next_quest")
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (selectedFocus == ActionCenterFocus.ALL || selectedFocus == ActionCenterFocus.THINK) {
                        if (state.thinkExercises.isNotEmpty()) {
                            item(key = "think_labs_header") {
                                CuyaSectionHeader(
                                    title = exp.challengeThinkLabHeader,
                                    subtitle = exp.challengeThinkLabSubtitle
                                )
                            }
                            items(
                                items = if (selectedFocus == ActionCenterFocus.THINK) {
                                    state.thinkExercises
                                } else {
                                    state.thinkExercises.take(2)
                                },
                                key = { "think_${it.id}" }
                            ) { exercise ->
                                val savedRecord = state.completedGrowthActions[exercise.id]
                                ThinkExerciseCard(
                                    exercise = exercise,
                                    isCompleted = savedRecord != null,
                                    savedNote = savedRecord?.note.orEmpty(),
                                    onToggleComplete = { note ->
                                        onToggleGrowthAction(
                                            exercise.id,
                                            GrowthPillar.THINK,
                                            exercise.lessonId,
                                            note
                                        )
                                    }
                                )
                            }
                        }
                    }

                    if (selectedFocus == ActionCenterFocus.ALL || selectedFocus == ActionCenterFocus.DO) {
                        if (state.microExperiments.isNotEmpty()) {
                            item(key = "micro_experiments_header") {
                                CuyaSectionHeader(
                                    title = exp.challengeMicroExpHeader,
                                    subtitle = exp.challengeMicroExpSubtitle
                                )
                            }
                            items(
                                items = if (selectedFocus == ActionCenterFocus.DO) {
                                    state.microExperiments
                                } else {
                                    state.microExperiments.take(3)
                                },
                                key = { "exp_${it.id}" }
                            ) { experiment ->
                                val savedRecord = state.completedGrowthActions[experiment.id]
                                MicroExperimentActionCard(
                                    experiment = experiment,
                                    isCompleted = savedRecord != null,
                                    savedNote = savedRecord?.note.orEmpty(),
                                    onToggleComplete = { note ->
                                        onToggleGrowthAction(
                                            experiment.id,
                                            GrowthPillar.DO,
                                            experiment.lessonId,
                                            note
                                        )
                                    }
                                )
                            }
                        }
                    }

                    if (selectedFocus == ActionCenterFocus.ALL && state.achievements.isNotEmpty()) {
                        item(key = "challenge_badges") {
                            Column(verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)) {
                                Text(
                                    text = exp.challengeBadgesHeader,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
                                ) {
                                    items(
                                        items = state.achievements,
                                        key = { "badge_${it.id.name}" }
                                    ) { milestone ->
                                        AchievementBadgeCard(
                                            milestone = milestone,
                                            compact = false,
                                            modifier = Modifier.width(210.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (selectedFocus == ActionCenterFocus.ALL || selectedFocus == ActionCenterFocus.DECIDE) {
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
}

@Composable
private fun ChallengeCard(
    item: ChallengeLessonItem,
    onOpenLessonStage: (lessonId: String, stage: LessonStage) -> Unit
) {
    val strings = LocalAppStrings.current
    val isDark = LocalIsDarkTheme.current
    val lesson = item.lesson
    val palette = categoryVisualPalette(lesson.categoryId, isDark)

    Surface(
        onClick = { onOpenLessonStage(lesson.id, LessonStage.LEARN) },
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(CuyaSpacing.Default)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
            ) {
                CategoryVisualEmblem(categoryId = lesson.categoryId, size = 40.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = lesson.categoryTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.accent
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = lesson.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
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
