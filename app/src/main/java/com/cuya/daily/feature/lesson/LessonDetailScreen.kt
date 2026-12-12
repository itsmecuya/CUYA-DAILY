package com.cuya.daily.feature.lesson

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuya.daily.core.model.ConceptSection
import com.cuya.daily.core.model.DecisionOption
import com.cuya.daily.core.model.DecisionScenarioModel
import com.cuya.daily.core.model.LearningReference
import com.cuya.daily.core.model.LessonDetailModel
import com.cuya.daily.core.model.QuizQuestionModel
import com.cuya.daily.core.ui.components.CuyaChoiceOptionCard
import com.cuya.daily.core.ui.components.CuyaEmptyState
import com.cuya.daily.core.ui.components.CuyaErrorState
import com.cuya.daily.core.ui.components.CuyaFilterChip
import com.cuya.daily.core.ui.components.CuyaLoadingState
import com.cuya.daily.core.ui.components.CuyaPrimaryActionButton
import com.cuya.daily.core.ui.components.CuyaTonalActionButton
import com.cuya.daily.core.ui.components.OptionFeedbackState
import com.cuya.daily.core.ui.strings.LocalAppStrings
import com.cuya.daily.core.ui.theme.CuyaSpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonDetailScreen(
    viewModel: LessonViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = LocalAppStrings.current
    val snackbarHostState = remember { SnackbarHostState() }

    val successState = uiState as? LessonUiState.Success
    val actionError = successState?.interaction?.actionError
    val savedAtMs = successState?.interaction?.reflectionSavedAtMs

    LaunchedEffect(actionError) {
        if (!actionError.isNullOrBlank()) {
            snackbarHostState.showSnackbar(actionError)
            viewModel.dismissActionError()
        }
    }

    LaunchedEffect(savedAtMs) {
        if (savedAtMs != null) {
            snackbarHostState.showSnackbar(strings.lessonReflectionSaved)
            viewModel.dismissReflectionSavedNotice()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = successState?.detail?.title ?: strings.appName,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.sizeIn(
                            minWidth = CuyaSpacing.MinTouchTarget,
                            minHeight = CuyaSpacing.MinTouchTarget
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = strings.backCd
                        )
                    }
                },
                actions = {
                    if (successState != null) {
                        val bookmarked = successState.detail.isBookmarked
                        val cd = if (bookmarked) {
                            strings.removeBookmarkCd.replace("%s", successState.detail.title)
                        } else {
                            strings.addBookmarkCd.replace("%s", successState.detail.title)
                        }
                        IconButton(
                            onClick = viewModel::toggleBookmark,
                            modifier = Modifier.sizeIn(
                                minWidth = CuyaSpacing.MinTouchTarget,
                                minHeight = CuyaSpacing.MinTouchTarget
                            )
                        ) {
                            Icon(
                                imageVector = if (bookmarked) {
                                    Icons.Filled.Bookmark
                                } else {
                                    Icons.Outlined.BookmarkBorder
                                },
                                contentDescription = cd,
                                tint = if (bookmarked) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        when (val state = uiState) {
            LessonUiState.Loading -> {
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

            is LessonUiState.NotFound -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(CuyaSpacing.Default),
                    verticalArrangement = Arrangement.Center
                ) {
                    CuyaEmptyState(
                        title = strings.lessonNotFoundTitle,
                        subtitle = strings.lessonNotFoundSubtitle,
                        actionLabel = strings.backCd,
                        onAction = onBack
                    )
                }
            }

            is LessonUiState.Error -> {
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

            is LessonUiState.Success -> {
                LessonSuccessBody(
                    state = state,
                    onSelectStage = viewModel::selectStage,
                    onSelectQuizOption = viewModel::selectQuizOption,
                    onSubmitQuiz = viewModel::submitQuiz,
                    onResetQuiz = viewModel::resetQuizAttempt,
                    onSelectDecisionOption = viewModel::selectDecisionOption,
                    onReflectionDraftChange = viewModel::onReflectionDraftChange,
                    onSaveReflection = viewModel::saveReflection,
                    onMarkCompleted = viewModel::markCompleted,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
        }
    }
}

@Composable
private fun LessonSuccessBody(
    state: LessonUiState.Success,
    onSelectStage: (LessonStage) -> Unit,
    onSelectQuizOption: (String, Int) -> Unit,
    onSubmitQuiz: () -> Unit,
    onResetQuiz: () -> Unit,
    onSelectDecisionOption: (String) -> Unit,
    onReflectionDraftChange: (String) -> Unit,
    onSaveReflection: () -> Unit,
    onMarkCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val detail = state.detail
    val interaction = state.interaction

    Column(modifier = modifier) {
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(
                horizontal = CuyaSpacing.Default,
                vertical = CuyaSpacing.Small
            ),
            horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
        ) {
            items(LessonStage.entries) { stage ->
                val label = when (stage) {
                    LessonStage.LEARN -> strings.lessonStageLearn
                    LessonStage.QUIZ -> strings.lessonStageQuiz
                    LessonStage.DECISION_LAB -> strings.lessonStageDecisionLab
                    LessonStage.REFLECT -> strings.lessonStageReflect
                }
                CuyaFilterChip(
                    selected = interaction.activeStage == stage,
                    label = label,
                    onClick = { onSelectStage(stage) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = CuyaSpacing.Default,
                vertical = CuyaSpacing.Medium
            ),
            verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Default)
        ) {
            if (detail.isCompleted) {
                item(key = "completed_banner") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(CuyaSpacing.Default),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(CuyaSpacing.Medium))
                            Column {
                                Text(
                                    text = strings.lessonCompletedBannerTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = strings.lessonCompletedBannerBody,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.88f)
                                )
                            }
                        }
                    }
                }
            }

            when (interaction.activeStage) {
                LessonStage.LEARN -> {
                    item(key = "learn_header") {
                        LessonIntroHeader(detail = detail)
                    }
                    items(
                        items = detail.conceptSections,
                        key = { it.heading }
                    ) { section ->
                        ConceptSectionCard(section = section)
                    }
                    if (detail.keyTakeaways.isNotEmpty()) {
                        item(key = "takeaways") {
                            TakeawaysCard(takeaways = detail.keyTakeaways)
                        }
                    }
                    if (detail.references.isNotEmpty()) {
                        item(key = "references") {
                            ReferencesCard(references = detail.references)
                        }
                    }
                    item(key = "to_quiz") {
                        CuyaPrimaryActionButton(
                            text = strings.lessonProceedToQuiz,
                            onClick = { onSelectStage(LessonStage.QUIZ) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                LessonStage.QUIZ -> {
                    item(key = "quiz_header") {
                        Column(verticalArrangement = Arrangement.spacedBy(CuyaSpacing.ExtraSmall)) {
                            Text(
                                text = strings.lessonQuizTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.semantics { heading() }
                            )
                            Text(
                                text = strings.lessonQuizInstruction,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (interaction.quizSubmitted && interaction.lastQuizScore != null) {
                                Spacer(modifier = Modifier.height(CuyaSpacing.Small))
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = MaterialTheme.shapes.medium,
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = strings.lessonQuizResultFormat
                                            .replace("%1\$d", interaction.lastQuizScore.toString())
                                            .replace("%2\$d", detail.quizQuestions.size.toString()),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(CuyaSpacing.Default)
                                    )
                                }
                            } else if (detail.bestQuizScore != null) {
                                Spacer(modifier = Modifier.height(CuyaSpacing.Small))
                                Text(
                                    text = strings.formatQuizScore(
                                        detail.bestQuizScore,
                                        detail.quizQuestions.size
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    items(
                        items = detail.quizQuestions,
                        key = { it.id }
                    ) { question ->
                        QuizQuestionCard(
                            question = question,
                            selectedOptionIndex = interaction.selectedQuizAnswers[question.id],
                            submitted = interaction.quizSubmitted,
                            onSelectOption = { idx -> onSelectQuizOption(question.id, idx) }
                        )
                    }

                    item(key = "quiz_actions") {
                        Column(verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)) {
                            if (!interaction.quizSubmitted) {
                                Text(
                                    text = strings.formatQuizAnswered(
                                        answered = state.answeredQuizCount,
                                        total = detail.quizQuestions.size
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (state.allQuizQuestionsAnswered) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                                CuyaPrimaryActionButton(
                                    text = strings.lessonQuizSubmit,
                                    onClick = onSubmitQuiz,
                                    enabled = state.allQuizQuestionsAnswered && !interaction.isSavingAction,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                OutlinedButton(
                                    onClick = onResetQuiz,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = CuyaSpacing.MinTouchTarget),
                                    shape = MaterialTheme.shapes.medium
                                ) {
                                    Text(text = strings.lessonQuizRetry)
                                }
                                CuyaPrimaryActionButton(
                                    text = strings.lessonProceedToDecisionLab,
                                    onClick = { onSelectStage(LessonStage.DECISION_LAB) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                LessonStage.DECISION_LAB -> {
                    val scenario = detail.decisionScenario
                    if (scenario != null) {
                        item(key = "decision_intro") {
                            DecisionScenarioIntroCard(scenario = scenario)
                        }
                        items(
                            items = scenario.options,
                            key = { it.id }
                        ) { option ->
                            CuyaChoiceOptionCard(
                                text = option.label,
                                selected = detail.selectedDecisionOptionId == option.id,
                                onSelect = { onSelectDecisionOption(option.id) },
                                enabled = !interaction.isSavingAction
                            )
                        }
                        state.selectedDecisionOption?.let { chosen ->
                            item(key = "decision_analysis") {
                                DecisionAnalysisCard(option = chosen)
                            }
                        }
                        item(key = "to_reflect") {
                            CuyaPrimaryActionButton(
                                text = strings.lessonProceedToReflect,
                                onClick = { onSelectStage(LessonStage.REFLECT) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        item(key = "decision_empty") {
                            CuyaEmptyState(
                                title = strings.lessonDecisionEmptyTitle,
                                subtitle = strings.lessonDecisionEmptySubtitle,
                                icon = Icons.Outlined.Psychology
                            )
                        }
                    }
                }

                LessonStage.REFLECT -> {
                    item(key = "reflect_card") {
                        Column(verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Default)) {
                            Text(
                                text = strings.lessonReflectTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.semantics { heading() }
                            )
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.large,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Text(
                                    text = detail.reflectionPrompt,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(CuyaSpacing.Default)
                                )
                            }
                            OutlinedTextField(
                                value = interaction.reflectionDraft,
                                onValueChange = onReflectionDraftChange,
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 4,
                                label = { Text(text = strings.lessonReflectTitle) },
                                placeholder = { Text(text = strings.lessonReflectPlaceholder) },
                                shape = MaterialTheme.shapes.medium
                            )
                            CuyaTonalActionButton(
                                text = strings.lessonSaveReflection,
                                onClick = onSaveReflection,
                                enabled = state.canSaveReflection,
                                modifier = Modifier.fillMaxWidth()
                            )
                            CuyaPrimaryActionButton(
                                text = if (detail.isCompleted) {
                                    strings.lessonAlreadyCompleted
                                } else {
                                    strings.lessonMarkCompleted
                                },
                                onClick = onMarkCompleted,
                                enabled = !detail.isCompleted && !interaction.isSavingAction,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonIntroHeader(detail: LessonDetailModel) {
    val strings = LocalAppStrings.current
    Column(verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.Schedule,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = strings.formatMinutes(detail.estimatedMinutes),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Text(
            text = detail.title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() }
        )
        Text(
            text = detail.summaryIntro,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ConceptSectionCard(section: ConceptSection) {
    val strings = LocalAppStrings.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(CuyaSpacing.Default)) {
            Text(
                text = section.heading,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() }
            )
            Spacer(modifier = Modifier.height(CuyaSpacing.Small))
            Text(
                text = section.body,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!section.practicalExample.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(CuyaSpacing.Medium))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                ) {
                    Column(modifier = Modifier.padding(CuyaSpacing.Medium)) {
                        Text(
                            text = strings.lessonPracticalExampleLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = section.practicalExample,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TakeawaysCard(takeaways: List<String>) {
    val strings = LocalAppStrings.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
    ) {
        Column(
            modifier = Modifier.padding(CuyaSpacing.Default),
            verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
        ) {
            Text(
                text = strings.lessonKeyTakeawaysTitle,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.semantics { heading() }
            )
            takeaways.forEach { point ->
                Text(
                    text = "• $point",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}

@Composable
private fun ReferencesCard(references: List<LearningReference>) {
    val strings = LocalAppStrings.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(CuyaSpacing.Default),
            verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
        ) {
            Text(
                text = strings.lessonReferencesTitle,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() }
            )
            references.forEachIndexed { idx, ref ->
                if (idx > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
                Column {
                    Text(
                        text = ref.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${ref.source} • ${ref.license}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!ref.url.isNullOrBlank()) {
                        Text(
                            text = ref.url,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizQuestionCard(
    question: QuizQuestionModel,
    selectedOptionIndex: Int?,
    submitted: Boolean,
    onSelectOption: (Int) -> Unit
) {
    val strings = LocalAppStrings.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(CuyaSpacing.Default),
            verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
        ) {
            Text(
                text = "${question.orderIndex}. ${question.questionText}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            question.options.forEachIndexed { index, optionText ->
                val isSelected = selectedOptionIndex == index
                val feedback = when {
                    !submitted && isSelected -> OptionFeedbackState.SELECTED
                    !submitted -> OptionFeedbackState.NEUTRAL
                    index == question.correctOptionIndex -> OptionFeedbackState.CORRECT
                    isSelected -> OptionFeedbackState.INCORRECT
                    else -> OptionFeedbackState.NEUTRAL
                }
                CuyaChoiceOptionCard(
                    text = optionText,
                    selected = isSelected,
                    onSelect = { onSelectOption(index) },
                    feedbackState = feedback,
                    enabled = !submitted
                )
            }

            if (submitted) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(modifier = Modifier.padding(CuyaSpacing.Medium)) {
                        Text(
                            text = strings.lessonQuizExplanationLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = question.explanationText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DecisionScenarioIntroCard(scenario: DecisionScenarioModel) {
    val strings = LocalAppStrings.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(CuyaSpacing.Default),
            verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Psychology,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = strings.decisionLabBadge,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = scenario.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = scenario.contextPrompt,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(
                text = strings.lessonDecisionQuestionLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = scenario.reflectionQuestion,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun DecisionAnalysisCard(option: DecisionOption) {
    val strings = LocalAppStrings.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(CuyaSpacing.Default),
            verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
        ) {
            AnalysisBlock(
                title = strings.lessonDecisionRationaleTitle,
                body = option.rationaleAnalysis
            )
            AnalysisBlock(
                title = strings.lessonDecisionConsequencesTitle,
                body = option.likelyConsequences
            )
            AnalysisBlock(
                title = strings.lessonDecisionAlternativeTitle,
                body = option.alternativePerspective
            )
            if (option.cognitiveBiases.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = strings.lessonDecisionBiasesTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    option.cognitiveBiases.forEach { bias ->
                        Text(
                            text = "• $bias",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalysisBlock(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
