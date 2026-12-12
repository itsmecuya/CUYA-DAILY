package com.cuya.daily.feature.lesson

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuya.daily.core.model.DecisionOption
import com.cuya.daily.core.model.DecisionScenarioModel
import com.cuya.daily.core.model.LearningReference
import com.cuya.daily.core.model.LessonDetailModel
import com.cuya.daily.core.model.QuizQuestionModel
import com.cuya.daily.core.ui.components.CategoryVisualEmblem
import com.cuya.daily.core.ui.components.CelebrationOverlay
import com.cuya.daily.core.ui.components.CuyaChoiceOptionCard
import com.cuya.daily.core.ui.components.CuyaEmptyState
import com.cuya.daily.core.ui.components.CuyaErrorState
import com.cuya.daily.core.ui.components.CuyaFilterChip
import com.cuya.daily.core.ui.components.CuyaLoadingState
import com.cuya.daily.core.ui.components.CuyaPrimaryActionButton
import com.cuya.daily.core.ui.components.CuyaTonalActionButton
import com.cuya.daily.core.ui.components.DecisionSituationDiagram
import com.cuya.daily.core.ui.components.InteractiveConceptExplorer
import com.cuya.daily.core.ui.components.MicroExperimentActionCard
import com.cuya.daily.core.ui.components.OptionFeedbackState
import com.cuya.daily.core.ui.components.TopicComparisonCard
import com.cuya.daily.core.ui.strings.LocalAppStrings
import com.cuya.daily.core.ui.strings.LocalExperienceStrings
import com.cuya.daily.core.ui.theme.CuyaSpacing
import com.cuya.daily.core.ui.theme.LocalIsDarkTheme
import com.cuya.daily.core.ui.theme.LocalReaderFontScale
import com.cuya.daily.core.ui.theme.OceanBluePalette
import com.cuya.daily.core.ui.theme.categoryVisualPalette
import com.cuya.daily.core.ui.theme.createEditorialQuoteStyle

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
                    onToggleTopicExperiment = viewModel::toggleTopicExperiment,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
        }
    }
}

@Composable
internal fun LessonSuccessBody(
    state: LessonUiState.Success,
    onSelectStage: (LessonStage) -> Unit,
    onSelectQuizOption: (String, Int) -> Unit,
    onSubmitQuiz: () -> Unit,
    onResetQuiz: () -> Unit,
    onSelectDecisionOption: (String) -> Unit,
    onReflectionDraftChange: (String) -> Unit,
    onSaveReflection: () -> Unit,
    onMarkCompleted: () -> Unit,
    modifier: Modifier = Modifier,
    onToggleTopicExperiment: (String) -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val exp = LocalExperienceStrings.current
    val detail = state.detail
    val interaction = state.interaction
    val listState = rememberLazyListState()

    var showLessonCelebration by rememberSaveable(detail.id) { mutableStateOf(false) }
    var wasCompletedBeforeAction by rememberSaveable(detail.id) { mutableStateOf(detail.isCompleted) }
    var showPerfectQuizCelebration by rememberSaveable(detail.id) { mutableStateOf(false) }
    var celebratedQuizSubmission by rememberSaveable(detail.id) { mutableStateOf(false) }

    LaunchedEffect(detail.isCompleted) {
        if (!wasCompletedBeforeAction && detail.isCompleted) {
            showLessonCelebration = true
        }
        wasCompletedBeforeAction = detail.isCompleted
    }

    LaunchedEffect(interaction.quizSubmitted, interaction.lastQuizScore) {
        val total = detail.quizQuestions.size
        if (interaction.quizSubmitted &&
            total > 0 &&
            interaction.lastQuizScore == total &&
            !celebratedQuizSubmission
        ) {
            celebratedQuizSubmission = true
            showPerfectQuizCelebration = true
        } else if (!interaction.quizSubmitted) {
            celebratedQuizSubmission = false
        }
    }

    LaunchedEffect(interaction.activeStage) {
        listState.scrollToItem(0)
    }

    CelebrationOverlay(
        visible = showLessonCelebration,
        title = exp.celebrationLessonTitle,
        subtitle = exp.celebrationLessonSubtitle,
        dismissLabel = exp.celebrationDismiss,
        onDismiss = { showLessonCelebration = false }
    )

    CelebrationOverlay(
        visible = showPerfectQuizCelebration,
        title = exp.celebrationQuizTitle,
        subtitle = exp.celebrationQuizSubtitle,
        dismissLabel = exp.celebrationDismiss,
        onDismiss = { showPerfectQuizCelebration = false }
    )

    Column(modifier = modifier) {
        LessonStageStepper(
            activeStage = interaction.activeStage,
            detail = detail,
            quizSubmitted = interaction.quizSubmitted,
            onSelectStage = onSelectStage
        )

        LazyColumn(
            state = listState,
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
                    item(key = "interactive_concepts") {
                        InteractiveConceptExplorer(
                            sections = detail.conceptSections,
                            categoryId = detail.categoryId
                        )
                    }
                    state.comparisonSpec?.let { comparison ->
                        item(key = "topic_comparison") {
                            TopicComparisonCard(
                                comparison = comparison,
                                categoryId = detail.categoryId
                            )
                        }
                    }
                    state.microExperiment?.let { experiment ->
                        item(key = "topic_micro_experiment") {
                            Column(verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)) {
                                Text(
                                    text = exp.exploreTryExperimentTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.semantics { heading() }
                                )
                                MicroExperimentActionCard(
                                    experiment = experiment,
                                    isCompleted = state.experimentCompleted,
                                    savedNote = state.experimentNote,
                                    onToggleComplete = onToggleTopicExperiment
                                )
                            }
                        }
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
                    if (detail.quizQuestions.isEmpty()) {
                        item(key = "quiz_empty") {
                            Column(verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Default)) {
                                CuyaEmptyState(
                                    title = strings.lessonQuizTitle,
                                    subtitle = strings.challengeEmptySubtitle,
                                    icon = Icons.Outlined.Quiz
                                )
                                CuyaPrimaryActionButton(
                                    text = strings.lessonProceedToDecisionLab,
                                    onClick = { onSelectStage(LessonStage.DECISION_LAB) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    } else {
                        item(key = "quiz_header") {
                            val totalQ = detail.quizQuestions.size.coerceAtLeast(1)
                            val answeredRatio = state.answeredQuizCount.toFloat() / totalQ.toFloat()
                            Column(verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)) {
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
                                LinearProgressIndicator(
                                    progress = { answeredRatio.coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp),
                                    strokeCap = StrokeCap.Round,
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                                if (interaction.quizSubmitted && interaction.lastQuizScore != null) {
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
                                        Text(
                                            text = strings.lessonQuizRetry,
                                            textAlign = TextAlign.Center
                                        )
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
                }

                LessonStage.DECISION_LAB -> {
                    val scenario = detail.decisionScenario
                    if (scenario != null) {
                        val selectedIdx = scenario.options.indexOfFirst {
                            it.id == detail.selectedDecisionOptionId
                        }.takeIf { it >= 0 }

                        item(key = "decision_intro") {
                            DecisionScenarioBriefCard(
                                scenario = scenario,
                                categoryId = detail.categoryId
                            )
                        }
                        item(key = "decision_situation_map") {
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
                                        text = exp.decisionLabSituationMapTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = exp.decisionLabStepMapLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    DecisionSituationDiagram(
                                        optionCount = scenario.options.size,
                                        selectedIndex = selectedIdx
                                    )
                                }
                            }
                        }
                        item(key = "decision_prompt_note") {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = exp.decisionLabPathsHeader,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.semantics { heading() }
                                )
                                Text(
                                    text = exp.decisionLabExplorePrompt,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = exp.decisionLabNotRightOrWrongNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        items(
                            items = scenario.options,
                            key = { it.id }
                        ) { option ->
                            val isSelected = detail.selectedDecisionOptionId == option.id
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (isSelected) {
                                    Surface(
                                        shape = MaterialTheme.shapes.extraSmall,
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = exp.decisionLabYourChoiceBadge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                CuyaChoiceOptionCard(
                                    text = option.label,
                                    selected = isSelected,
                                    onSelect = { onSelectDecisionOption(option.id) },
                                    enabled = !interaction.isSavingAction
                                )
                            }
                        }
                        item(key = "decision_reasoning_check") {
                            DecisionReasoningCheckCard(scenarioId = scenario.id)
                        }
                        state.selectedDecisionOption?.let { chosen ->
                            item(key = "decision_analysis") {
                                DecisionAnalysisCard(option = chosen)
                            }
                        }
                        item(key = "to_reflect") {
                            CuyaPrimaryActionButton(
                                text = exp.decisionLabOpenReflectionAction,
                                onClick = { onSelectStage(LessonStage.REFLECT) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        item(key = "decision_empty") {
                            Column(verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Default)) {
                                CuyaEmptyState(
                                    title = strings.lessonDecisionEmptyTitle,
                                    subtitle = strings.lessonDecisionEmptySubtitle,
                                    icon = Icons.Outlined.Psychology
                                )
                                CuyaPrimaryActionButton(
                                    text = strings.lessonProceedToReflect,
                                    onClick = { onSelectStage(LessonStage.REFLECT) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                LessonStage.REFLECT -> {
                    item(key = "reflect_card") {
                        val fontScale = LocalReaderFontScale.current
                        val quoteStyle = createEditorialQuoteStyle(fontScale)
                        val isDark = LocalIsDarkTheme.current
                        val palette = categoryVisualPalette(detail.categoryId, isDark)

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
                                color = palette.container.copy(alpha = 0.48f),
                                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.30f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(CuyaSpacing.Default),
                                    horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    CategoryVisualEmblem(
                                        categoryId = detail.categoryId,
                                        size = 40.dp
                                    )
                                    Text(
                                        text = detail.reflectionPrompt,
                                        style = quoteStyle,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = interaction.reflectionDraft,
                                onValueChange = onReflectionDraftChange,
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 4,
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Sentences
                                ),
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
private fun LessonStageStepper(
    activeStage: LessonStage,
    detail: LessonDetailModel,
    quizSubmitted: Boolean,
    onSelectStage: (LessonStage) -> Unit
) {
    val strings = LocalAppStrings.current
    val stages = LessonStage.entries

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = CuyaSpacing.Small, vertical = CuyaSpacing.Small),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            stages.forEachIndexed { index, stage ->
                val isSelected = activeStage == stage
                val isDone = when (stage) {
                    LessonStage.LEARN -> detail.isCompleted || detail.bestQuizScore != null || detail.selectedDecisionOptionId != null
                    LessonStage.QUIZ -> quizSubmitted || detail.bestQuizScore != null
                    LessonStage.DECISION_LAB -> detail.selectedDecisionOptionId != null
                    LessonStage.REFLECT -> detail.isCompleted || !detail.reflectionNote.isNullOrBlank()
                }
                val shortLabel = when (stage) {
                    LessonStage.LEARN -> strings.lessonStageLearn
                    LessonStage.QUIZ -> strings.lessonStageQuiz
                    LessonStage.DECISION_LAB -> strings.lessonStageDecisionLab
                    LessonStage.REFLECT -> strings.lessonStageReflect
                }

                Surface(
                    onClick = { onSelectStage(stage) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = CuyaSpacing.MinTouchTarget),
                    shape = MaterialTheme.shapes.small,
                    color = when {
                        isSelected -> MaterialTheme.colorScheme.primaryContainer
                        isDone -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    },
                    border = if (isSelected) {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                    } else {
                        null
                    }
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isSelected -> MaterialTheme.colorScheme.primary
                                        isDone -> MaterialTheme.colorScheme.secondary
                                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isDone && !isSelected) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondary,
                                    modifier = Modifier.size(12.dp)
                                )
                            } else {
                                Text(
                                    text = "${index + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                        }
                        Text(
                            text = shortLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonIntroHeader(detail: LessonDetailModel) {
    val strings = LocalAppStrings.current
    val exp = LocalExperienceStrings.current
    val isDark = LocalIsDarkTheme.current
    val palette = categoryVisualPalette(detail.categoryId, isDark)

    Column(verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
        ) {
            CategoryVisualEmblem(categoryId = detail.categoryId, size = 36.dp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = strings.formatMinutes(detail.estimatedMinutes),
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.accent
                )
            }
        }
        Text(
            text = exp.lessonFlowBanner,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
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
            takeaways.forEachIndexed { index, point ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Small),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${index + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondary
                        )
                    }
                    Text(
                        text = point,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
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
private fun DecisionScenarioBriefCard(
    scenario: DecisionScenarioModel,
    categoryId: String
) {
    val strings = LocalAppStrings.current
    val exp = LocalExperienceStrings.current
    val isDark = LocalIsDarkTheme.current
    val gradient = if (isDark) {
        listOf(OceanBluePalette.HeroStartDark, OceanBluePalette.HeroMidDark)
    } else {
        listOf(OceanBluePalette.HeroStartLight, OceanBluePalette.HeroEndLight)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = Color.Transparent
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(gradient))
                .padding(CuyaSpacing.Large),
            verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
            ) {
                CategoryVisualEmblem(categoryId = categoryId, size = 34.dp)
                Column {
                    Text(
                        text = strings.decisionLabBadge,
                        style = MaterialTheme.typography.labelLarge,
                        color = OceanBluePalette.AmberLight
                    )
                    Text(
                        text = exp.decisionLabBriefTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.80f)
                    )
                }
            }
            Text(
                text = scenario.title,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = scenario.contextPrompt,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.92f)
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = Color.White.copy(alpha = 0.14f)
            ) {
                Column(modifier = Modifier.padding(CuyaSpacing.Medium)) {
                    Text(
                        text = strings.lessonDecisionQuestionLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = OceanBluePalette.AmberLight
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = scenario.reflectionQuestion,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun DecisionReasoningCheckCard(scenarioId: String) {
    val exp = LocalExperienceStrings.current
    val tags = listOf(
        exp.decisionLabTagSpeed,
        exp.decisionLabTagTrust,
        exp.decisionLabTagEvidence,
        exp.decisionLabTagSafety
    )
    var selectedTag by rememberSaveable(scenarioId) { mutableStateOf("") }
    var reasoningNote by rememberSaveable(scenarioId) { mutableStateOf("") }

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
                text = exp.decisionLabReasoningTitle,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = exp.decisionLabReasoningSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Small),
                verticalArrangement = Arrangement.spacedBy(CuyaSpacing.ExtraSmall)
            ) {
                tags.forEach { tag ->
                    CuyaFilterChip(
                        selected = selectedTag == tag,
                        label = tag,
                        onClick = {
                            selectedTag = if (selectedTag == tag) "" else tag
                        }
                    )
                }
            }
            OutlinedTextField(
                value = reasoningNote,
                onValueChange = { reasoningNote = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(exp.decisionLabReasoningPlaceholder) },
                singleLine = true,
                shape = MaterialTheme.shapes.medium
            )
        }
    }
}

@Composable
private fun DecisionAnalysisCard(option: DecisionOption) {
    val strings = LocalAppStrings.current
    val exp = LocalExperienceStrings.current
    val fontScale = LocalReaderFontScale.current
    val quoteStyle = createEditorialQuoteStyle(fontScale)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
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
                title = exp.decisionLabStepConsequences,
                body = option.likelyConsequences
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier.padding(CuyaSpacing.Medium),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = strings.lessonDecisionAlternativeTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = option.alternativePerspective,
                        style = quoteStyle,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            if (option.cognitiveBiases.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = exp.decisionLabBiasRadarTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Small),
                        verticalArrangement = Arrangement.spacedBy(CuyaSpacing.ExtraSmall)
                    ) {
                        option.cognitiveBiases.forEach { bias ->
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.tertiaryContainer
                            ) {
                                Text(
                                    text = bias,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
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
