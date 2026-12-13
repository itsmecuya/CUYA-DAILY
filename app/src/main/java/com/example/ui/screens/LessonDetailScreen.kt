package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.outlined.Science
import com.example.data.CuyaCatalogRepository
import com.example.domain.ExperimentTransitionOutcome
import com.example.domain.computeNextLoopTopics
import com.example.domain.connectionsForLesson
import com.example.domain.experimentsForLesson
import com.example.domain.scenariosForLesson
import com.example.i18n.evaluationOutcomeLabel
import com.example.i18n.experimentStatusLabel
import com.example.i18n.fmt1
import com.example.i18n.fmt2
import com.example.i18n.fmt3
import com.example.i18n.relationshipTypeLabel
import com.example.model.AppLanguage
import com.example.model.ChallengeFocus
import com.example.model.ExperimentEvaluationOutcome
import com.example.model.ExperimentLifecycleStatus
import com.example.model.GrowthPillar
import com.example.model.LessonDetailModel
import com.example.model.LessonStage
import com.example.ui.CuyaUiState
import com.example.ui.components.CategoryVisualEmblem
import com.example.ui.components.CelebrationDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfographicCard
import com.example.ui.components.InteractiveLearningCard
import com.example.ui.components.MicroExperimentActionCard
import com.example.ui.components.PillarArtwork
import com.example.ui.components.StorytellingCard
import com.example.ui.components.StructuredExperimentCard
import com.example.ui.components.ThinkExerciseCard
import com.example.ui.components.TopicComparisonCard
import com.example.ui.components.TopicConceptDiagram
import com.example.ui.components.VisualSummaryCard
import com.example.ui.theme.LocalCuyaColors
import com.example.ui.theme.LoraFontFamily
import com.example.visuals.extractConciseEssence

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LessonDetailScreen(
    lessonId: String,
    initialStage: LessonStage,
    detail: LessonDetailModel?,
    state: CuyaUiState,
    catalog: CuyaCatalogRepository,
    onBack: () -> Unit,
    onToggleBookmark: (String) -> Boolean,
    onToggleGrowthAction: (String, GrowthPillar, String, String) -> Unit,
    onSubmitQuiz: (String, Int, Int) -> Unit,
    onSubmitDecision: (String, String) -> Unit,
    onSaveDecisionReasoning: (String, List<String>, String) -> Unit,
    onSaveReflection: (String, String) -> Unit,
    onMarkCompleted: (String) -> Unit,
    onShowNotice: (String) -> Unit,
    onOpenLesson: ((String, LessonStage) -> Unit)? = null,
    onOpenChallenge: ((ChallengeFocus) -> Unit)? = null,
    onOpenReview: ((String) -> Unit)? = null,
    onOpenKnowledgeMap: ((String?, String?) -> Unit)? = null,
    onOpenDecisionSimulator: ((String?, String?) -> Unit)? = null,
    onArchiveReflectionToVault: ((title: String, body: String, domainId: String) -> Unit)? = null,
    onTransitionExperiment: (
        (
            experimentId: String,
            targetStatus: ExperimentLifecycleStatus,
            actualOutcomeNote: String,
            evaluationOutcome: ExperimentEvaluationOutcome?,
            obstacleNote: String,
            reflectionNote: String,
            abandonedReason: String,
        ) -> ExperimentTransitionOutcome
    )? = null,
) {
    BackHandler { onBack() }

    val strings = state.strings
    val exp = state.exp
    val prefs = state.preferences
    val extra = LocalCuyaColors.current
    val readerScale = prefs.readerFontScale

    var stage by rememberSaveable(lessonId, initialStage) { mutableStateOf(initialStage) }
    val selectedQuizAnswers = rememberSaveable(lessonId, saver = QuizAnswersSaver) {
        mutableStateMapOf()
    }
    var quizSubmitted by rememberSaveable(lessonId) { mutableStateOf(false) }
    var reflectionDraft by rememberSaveable(lessonId) { mutableStateOf(detail?.reflectionNote.orEmpty()) }
    var reasoningTags by rememberSaveable(lessonId, stateSaver = StringListSaver) {
        mutableStateOf(detail?.decisionDrivers.orEmpty())
    }
    var reasoningNote by rememberSaveable(lessonId) { mutableStateOf(detail?.decisionReasoningNote.orEmpty()) }
    var celebration by remember { mutableStateOf<Pair<String, String>?>(null) }

    if (detail == null) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = onBack,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.backCd)
            }
            EmptyStateCard(
                icon = Icons.Outlined.Book,
                title = strings.lessonNotFoundTitle,
                subtitle = strings.lessonNotFoundSubtitle,
                actionLabel = strings.backCd,
                onAction = onBack,
            )
        }
        return
    }

    val comparison = remember(detail.id, prefs.language) { catalog.comparisonForLesson(detail.id, prefs.language) }
    val microExp = remember(detail.id, prefs.language) { catalog.microExperimentForLesson(detail.id, prefs.language) }
    val experimentLog = remember(microExp, prefs.growthActionLogs) {
        microExp?.let { expSpec -> prefs.growthActionLogs.find { it.actionId == expSpec.id } }
    }
    val thinkExercise = remember(detail.id, prefs.language) { catalog.thinkExerciseForLesson(detail.id, prefs.language) }
    val thinkLog = remember(thinkExercise, prefs.growthActionLogs) {
        thinkExercise?.let { spec -> prefs.growthActionLogs.find { it.actionId == spec.id } }
    }
    val linkedScenarios = remember(detail.id, prefs.language) { scenariosForLesson(detail.id, prefs.language) }
    val linkedExperiments = remember(detail.id, prefs.language) { experimentsForLesson(detail.id, prefs.language) }

    val stages = listOf(
        LessonStage.LEARN to strings.lessonStageLearn,
        LessonStage.QUIZ to strings.lessonStageQuiz,
        LessonStage.DECISION_LAB to strings.lessonStageDecisionLab,
        LessonStage.REFLECT to strings.lessonStageReflect,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Header Bar + 4-stage stepper
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp).testTag("lesson_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.backCd)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(detail.categoryTitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(detail.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    IconButton(onClick = { onToggleBookmark(detail.id) }, modifier = Modifier.size(48.dp).testTag("lesson_bookmark_button")) {
                        Icon(
                            imageVector = if (detail.isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (detail.isBookmarked) fmt1(strings.removeBookmarkCd, detail.title) else fmt1(strings.addBookmarkCd, detail.title),
                            tint = if (detail.isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    stages.forEach { (st, label) ->
                        val active = stage == st
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) MaterialTheme.colorScheme.primary else extra.surfaceTinted,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).clickable { stage = st },
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Flow Banner
        Surface(shape = RoundedCornerShape(12.dp), color = extra.surfaceTinted, modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(exp.lessonFlowBanner, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(fmt1(strings.minutesReadFormat, detail.estimatedMinutes), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        detail.remoteProvenance?.let { prov ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth().testTag("lesson_remote_provenance_banner"),
            ) {
                val label = if (prefs.language == AppLanguage.ID) {
                    "Paket Konten Remote Terverifikasi: ${prov.packId} v${prov.packVersion} • ${prov.sourceName} (${prov.license})"
                } else {
                    "Verified Remote Content Pack: ${prov.packId} v${prov.packVersion} • ${prov.sourceName} (${prov.license})"
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }

        if (detail.isCompleted) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.lessonCompletedBannerTitle, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                        Text(strings.lessonCompletedBannerBody, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        val reviewAssessment = remember(state.retentionAnalytics, lessonId) {
            state.retentionAnalytics.assessments.firstOrNull { it.lesson.id == lessonId }
        }
        if (onOpenReview != null && reviewAssessment != null && (reviewAssessment.isDueForReview || reviewAssessment.needsReinforcement || (reviewAssessment.daysUntilDue != null && reviewAssessment.daysUntilDue > 0))) {
            val statusCopy = when {
                reviewAssessment.isDueForReview || reviewAssessment.needsReinforcement -> exp.lessonReviewStatusDue
                else -> fmt1(exp.lessonReviewStatusUpcomingFormat, reviewAssessment.daysUntilDue ?: 1)
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = extra.surfaceTinted,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = statusCopy,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedButton(
                        onClick = { onOpenReview(lessonId) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(exp.lessonReviewStartAction, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        when (stage) {
            LessonStage.LEARN -> {
                if (prefs.readingGuidedFocus) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth().testTag("guided_reading_focus_banner"),
                    ) {
                        Text(
                            text = if (prefs.language == AppLanguage.ID) {
                                "Fokus Baca Terpandu aktif: elemen dekoratif diminimalkan agar fokus pada tujuan, langkah konsep, dan contoh nyata."
                            } else {
                                "Guided Reading Focus active: decorative artwork minimized to highlight objectives, structured steps, and practical checks."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }
                val isIndonesian = prefs.language == AppLanguage.ID
                if (!prefs.readingGuidedFocus) {
                    TopicConceptDiagram(
                        categoryId = detail.categoryId,
                        title = detail.title,
                        nodeLabels = detail.conceptSections.map { it.heading },
                        isIndonesian = isIndonesian,
                        accessibleCalmMode = prefs.accessibleCalmMode,
                    )
                }

                VisualSummaryCard(
                    categoryId = detail.categoryId,
                    title = detail.title,
                    coreSummary = detail.summaryIntro,
                    estimatedMinutes = detail.estimatedMinutes,
                    stepsCount = detail.conceptSections.size,
                    strings = strings,
                    readerScale = readerScale,
                    isIndonesian = isIndonesian,
                )

                val infoItems = remember(detail.id, detail.estimatedMinutes, detail.conceptSections.size, detail.keyTakeaways.size, isIndonesian) {
                    listOf(
                        "${detail.estimatedMinutes}m" to if (isIndonesian) "Durasi Fokus" else "Focus Time",
                        "${detail.conceptSections.size}" to if (isIndonesian) "Langkah Visual" else "Visual Steps",
                        "${detail.keyTakeaways.size}" to if (isIndonesian) "Poin Inti" else "Core Takeaways",
                    )
                }
                InfographicCard(
                    title = if (isIndonesian) "Ringkasan Visual Topik" else "Topic Visual Snapshot",
                    items = infoItems,
                    categoryId = detail.categoryId,
                )

                if (detail.commonMisconception.isNotBlank() && detail.learningObjective.isNotBlank()) {
                    StorytellingCard(
                        eyebrow = if (isIndonesian) "Pergeseran Cara Pandang" else "Mindset & Concept Shift",
                        beforeLabel = exp.lessonMisconceptionLabel,
                        beforeText = extractConciseEssence(detail.commonMisconception, 150),
                        shiftLabel = exp.lessonLearningObjectiveLabel,
                        shiftText = extractConciseEssence(detail.learningObjective, 150),
                        categoryId = detail.categoryId,
                    )
                } else if (detail.learningObjective.isNotBlank() || detail.whyItMatters.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = extra.surfaceTinted,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (detail.learningObjective.isNotBlank()) {
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = exp.lessonLearningObjectiveLabel.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        text = extractConciseEssence(detail.learningObjective, 175),
                                        fontSize = (14f * readerScale).sp,
                                        lineHeight = (20f * readerScale).sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                            if (detail.whyItMatters.isNotBlank()) {
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = exp.lessonWhyItMattersLabel.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary,
                                    )
                                    Text(
                                        text = extractConciseEssence(detail.whyItMatters, 175),
                                        fontSize = (14f * readerScale).sp,
                                        lineHeight = (20f * readerScale).sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }

                // Concept sections with concise summary first + progressive deep dive disclosure
                detail.conceptSections.forEachIndexed { idx, section ->
                    InteractiveLearningCard(
                        stepNumber = idx + 1,
                        heading = section.heading,
                        body = section.body,
                        practicalExample = section.practicalExample,
                        categoryId = detail.categoryId,
                        readerScale = readerScale,
                        accessibleCalmMode = prefs.accessibleCalmMode,
                        strings = strings,
                        exp = exp,
                        isIndonesian = isIndonesian,
                        initiallyDeepDiveExpanded = false,
                    )
                }

                if (detail.whyItMatters.isNotBlank() && detail.commonMisconception.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = extra.surfaceTinted,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = exp.lessonWhyItMattersLabel.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                            Text(
                                text = extractConciseEssence(detail.whyItMatters, 180),
                                fontSize = (14f * readerScale).sp,
                                lineHeight = (20f * readerScale).sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                if (comparison != null) {
                    TopicComparisonCard(comparison, detail.categoryId, exp)
                }

                if (microExp != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(exp.exploreTryExperimentTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text(exp.lessonDoExperimentNextHint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    MicroExperimentActionCard(
                        experiment = microExp,
                        isCompleted = experimentLog != null,
                        savedNote = experimentLog?.note.orEmpty(),
                        strings = strings,
                        exp = exp,
                        onToggleComplete = { note -> onToggleGrowthAction(microExp.id, GrowthPillar.DO, detail.id, note) },
                    )
                }

                // Key takeaways
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(strings.lessonKeyTakeawaysTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        detail.keyTakeaways.forEach { pt ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp).padding(top = 2.dp))
                                Text(pt, fontSize = (14f * readerScale).sp, lineHeight = (21f * readerScale).sp, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }

                // Cross-Domain Conceptual Connections
                val topicConnections = remember(detail.id, state.knowledgeGraph) {
                    connectionsForLesson(state.knowledgeGraph, detail.id)
                }
                if (topicConnections.isNotEmpty() || onOpenKnowledgeMap != null) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(Icons.Outlined.Hub, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Text(exp.crossDomain.lessonConnectionsTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                }
                                if (onOpenKnowledgeMap != null) {
                                    OutlinedButton(
                                        onClick = { onOpenKnowledgeMap(detail.id, null) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.heightIn(min = 48.dp),
                                    ) {
                                        Text(exp.crossDomain.lessonConnectionsOpenMapAction, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                            Text(
                                text = exp.crossDomain.lessonConnectionsSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (topicConnections.isEmpty()) {
                                Text(
                                    text = exp.crossDomain.lessonConnectionsEmpty,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            } else {
                                topicConnections.take(4).forEach { resolved ->
                                    val dirArrow = if (resolved.isOutgoingFromFocus) "→" else "←"
                                    val relLabel = relationshipTypeLabel(exp, resolved.connection.relationshipType)
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = extra.surfaceTinted,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .then(
                                                if (onOpenLesson != null) {
                                                    Modifier.clickable { onOpenLesson(resolved.relatedLesson.id, LessonStage.LEARN) }
                                                } else {
                                                    Modifier
                                                }
                                            ),
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(
                                                text = "$relLabel $dirArrow ${resolved.relatedLesson.categoryTitle}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                            Text(
                                                text = resolved.relatedLesson.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                            Text(
                                                text = resolved.connection.explanation,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            if (!resolved.connection.practicalExample.isNullOrBlank()) {
                                                Text(
                                                    text = "${exp.crossDomain.knowledgeMapExampleLabel}: ${resolved.connection.practicalExample}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.secondary,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Practical Real-Life Application (Scenarios & Structured Action Experiments)
                if (linkedScenarios.isNotEmpty() || linkedExperiments.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    Icons.Outlined.Science,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = exp.practical.lessonPracticalSectionTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Text(
                                text = exp.practical.lessonPracticalSectionSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            linkedScenarios.forEach { sc ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = extra.surfaceTinted,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .then(
                                            if (onOpenDecisionSimulator != null) {
                                                Modifier.clickable { onOpenDecisionSimulator(sc.id, detail.id) }
                                            } else {
                                                Modifier
                                            }
                                        ),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = exp.practical.simulatorTitle,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                            Text(
                                                text = sc.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                        }
                                        Icon(
                                            Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = exp.practical.simulatorOpenAction,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }
                            if (onTransitionExperiment != null) {
                                linkedExperiments.forEach { practicalExp ->
                                    StructuredExperimentCard(
                                        experiment = practicalExp,
                                        record = state.activity.actionExperiments[practicalExp.id],
                                        exp = exp,
                                        language = prefs.language,
                                        onTransition = onTransitionExperiment,
                                        onOpenScenario = onOpenDecisionSimulator?.let { openSim ->
                                            { scId -> openSim(scId, detail.id) }
                                        },
                                    )
                                }
                            }
                        }
                    }
                }

                // Collapsible References
                if (detail.references.isNotEmpty()) {
                    var refsExpanded by rememberSaveable(detail.id, "refs") { mutableStateOf(false) }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = extra.surfaceTinted,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { refsExpanded = !refsExpanded },
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${strings.lessonReferencesTitle} (${detail.references.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Icon(
                                    imageVector = if (refsExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = strings.lessonReferencesTitle,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (refsExpanded) {
                                detail.references.forEach { ref ->
                                    Column {
                                        Text(ref.title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                                        Text("${ref.source} • ${ref.license}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = { stage = LessonStage.QUIZ },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) {
                    Text(strings.lessonProceedToQuiz)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }

            LessonStage.QUIZ -> {
                val questions = detail.quizQuestions
                val answeredCount = questions.count { selectedQuizAnswers.containsKey(it.id) }
                val score = questions.count { selectedQuizAnswers[it.id] == it.correctOptionIndex }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.AutoMirrored.Outlined.HelpOutline, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Text(strings.lessonQuizTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                            }
                            Text(fmt2(strings.lessonQuizAnsweredFormat, answeredCount, questions.size), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(strings.lessonQuizInstruction, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        LinearProgressIndicator(
                            progress = { if (questions.isNotEmpty()) answeredCount.toFloat() / questions.size else 0f },
                            modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                        )
                    }
                }

                questions.forEachIndexed { qIdx, q ->
                    val chosen = selectedQuizAnswers[q.id]
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("${qIdx + 1} / ${questions.size}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text(q.questionText, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            q.options.forEachIndexed { optIdx, opt ->
                                val isSelected = chosen == optIdx
                                val isCorrect = optIdx == q.correctOptionIndex
                                val bg = when {
                                    quizSubmitted && isCorrect -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                                    quizSubmitted && isSelected && !isCorrect -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
                                    isSelected -> MaterialTheme.colorScheme.primaryContainer
                                    else -> extra.surfaceTinted
                                }
                                val borderColor = when {
                                    quizSubmitted && isCorrect -> extra.success
                                    quizSubmitted && isSelected && !isCorrect -> MaterialTheme.colorScheme.error
                                    isSelected -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.outlineVariant
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = bg,
                                    border = BorderStroke(1.dp, borderColor),
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(enabled = !quizSubmitted) { selectedQuizAnswers[q.id] = optIdx },
                                ) {
                                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(opt, style = MaterialTheme.typography.bodySmall, fontWeight = if (isSelected || (quizSubmitted && isCorrect)) FontWeight.SemiBold else FontWeight.Normal, modifier = Modifier.weight(1f))
                                        if (quizSubmitted && isCorrect) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = extra.success, modifier = Modifier.size(18.dp))
                                        } else if (quizSubmitted && isSelected) {
                                            Icon(Icons.Outlined.Cancel, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                            if (quizSubmitted) {
                                Surface(shape = RoundedCornerShape(12.dp), color = extra.surfaceTinted, modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(strings.lessonQuizExplanationLabel.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                        Spacer(Modifier.height(2.dp))
                                        Text(q.explanationText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                            }
                        }
                    }
                }

                if (quizSubmitted) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            fmt2(strings.lessonQuizResultFormat, score, questions.size),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                }

                if (quizSubmitted) {
                    OutlinedButton(
                        onClick = {
                            selectedQuizAnswers.clear()
                            quizSubmitted = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.lessonQuizRetry)
                    }
                } else {
                    Button(
                        enabled = answeredCount == questions.size && questions.isNotEmpty(),
                        onClick = {
                            quizSubmitted = true
                            onSubmitQuiz(detail.id, score, questions.size)
                            if (score == questions.size && questions.isNotEmpty()) {
                                celebration = exp.celebrationQuizTitle to exp.celebrationQuizSubtitle
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.lessonQuizSubmit)
                    }
                }

                if (thinkExercise != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Outlined.Lightbulb, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Text(exp.lessonThinkLabBridgeTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Text(exp.lessonThinkLabBridgeSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    ThinkExerciseCard(
                        exercise = thinkExercise,
                        isCompleted = thinkLog != null,
                        savedNote = thinkLog?.note.orEmpty(),
                        strings = strings,
                        exp = exp,
                        onToggleComplete = { note -> onToggleGrowthAction(thinkExercise.id, GrowthPillar.THINK, detail.id, note) },
                    )
                }

                Button(
                    onClick = { stage = LessonStage.DECISION_LAB },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) {
                    Text(strings.lessonStageDecisionLab)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(15.dp))
                }
            }

            LessonStage.DECISION_LAB -> {
                val scenario = detail.decisionScenario
                if (scenario == null) {
                    EmptyStateCard(Icons.Rounded.AccountTree, strings.lessonDecisionEmptyTitle, strings.lessonDecisionEmptySubtitle)
                } else {
                    val selectedOpt = scenario.options.find { it.id == detail.selectedDecisionOptionId }
                    val driverTags = listOf(exp.decisionLabTagSpeed, exp.decisionLabTagTrust, exp.decisionLabTagEvidence, exp.decisionLabTagSafety)

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            PillarArtwork(GrowthPillar.DECIDE, exp.decisionLabBriefTitle, Modifier.fillMaxWidth().height(90.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.AccountTree, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                                Text(exp.decisionLabBriefTitle.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                            }
                            Text(scenario.title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                            Text(scenario.contextPrompt, fontSize = (14f * readerScale).sp, lineHeight = (21f * readerScale).sp, color = MaterialTheme.colorScheme.onSurface)
                            Surface(shape = RoundedCornerShape(12.dp), color = extra.surfaceTinted, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(strings.lessonDecisionQuestionLabel.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.height(3.dp))
                                    Text(scenario.reflectionQuestion, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }

                    // Reasoning Drivers
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(exp.decisionLabReasoningTitle, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text(exp.decisionLabReasoningSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                driverTags.forEach { tag ->
                                    val active = tag in reasoningTags
                                    FilterChipPill(
                                        label = tag,
                                        selected = active,
                                        onClick = {
                                            val next = if (active) reasoningTags - tag else reasoningTags + tag
                                            reasoningTags = next
                                            onSaveDecisionReasoning(detail.id, next, reasoningNote)
                                        },
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = reasoningNote,
                                onValueChange = {
                                    reasoningNote = it
                                    onSaveDecisionReasoning(detail.id, reasoningTags, it)
                                },
                                placeholder = { Text(exp.decisionLabReasoningPlaceholder, style = MaterialTheme.typography.bodySmall) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }

                    // Decision Paths
                    Text(exp.decisionLabPathsHeader, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text(exp.decisionLabExplorePrompt, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    scenario.options.forEach { opt ->
                        val isSelected = opt.id == detail.selectedDecisionOptionId
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.5.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth().clickable { onSubmitDecision(detail.id, opt.id) },
                        ) {
                            Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(opt.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                                if (isSelected) {
                                    Spacer(Modifier.width(8.dp))
                                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                                        Text(exp.decisionLabYourChoiceBadge, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                    }
                                }
                            }
                        }
                    }
                    Text(exp.decisionLabNotRightOrWrongNote, style = MaterialTheme.typography.bodySmall, fontStyle = FontStyle.Italic, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    if (selectedOpt != null) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = exp.lessonDecisionOutcomeTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Surface(shape = RoundedCornerShape(12.dp), color = extra.surfaceTinted, modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(strings.lessonDecisionRationaleTitle.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                        Spacer(Modifier.height(3.dp))
                                        Text(selectedOpt.rationaleAnalysis, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f), modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(strings.lessonDecisionConsequencesTitle.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                                        Spacer(Modifier.height(3.dp))
                                        Text(selectedOpt.likelyConsequences, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                                Surface(shape = RoundedCornerShape(12.dp), color = extra.surfaceTinted, modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(strings.lessonDecisionAlternativeTitle.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                        Spacer(Modifier.height(3.dp))
                                        Text("“${selectedOpt.alternativePerspective}”", fontFamily = LoraFontFamily, fontStyle = FontStyle.Italic, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                                if (selectedOpt.cognitiveBiases.isNotEmpty()) {
                                    Text(exp.decisionLabBiasRadarTitle.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        selectedOpt.cognitiveBiases.forEach { bias ->
                                            Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.tertiaryContainer) {
                                                Text(bias, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onTertiaryContainer, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Text(exp.decisionLabAdvisoryDisclaimer, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (onOpenDecisionSimulator != null && linkedScenarios.isNotEmpty()) {
                        OutlinedButton(
                            onClick = { onOpenDecisionSimulator(linkedScenarios.first().id, detail.id) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        ) {
                            Icon(Icons.Rounded.AccountTree, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("${exp.practical.simulatorOpenAction}: ${linkedScenarios.first().title}", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Button(
                        onClick = { stage = LessonStage.REFLECT },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    ) {
                        Text(exp.decisionLabOpenReflectionAction)
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }

            LessonStage.REFLECT -> {
                val quizStatus = detail.bestQuizScore?.let { "$it/${detail.quizQuestions.size}" } ?: "—"
                val decisionStatus = if (detail.selectedDecisionOptionId != null) "✓" else "—"
                val doStatus = if (experimentLog != null) "✓" else "—"

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(17.dp))
                            Text(strings.lessonReflectTitle.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f), modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = fmt3(exp.lessonReflectSummaryReady, quizStatus, decisionStatus, doStatus),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                        val linkedExpRecords = linkedExperiments.mapNotNull { expSpec ->
                            state.activity.actionExperiments[expSpec.id]?.let { rec -> expSpec to rec }
                        }
                        if (linkedExpRecords.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = extra.surfaceTinted,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = exp.practical.experimentSectionTitle,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    linkedExpRecords.forEach { (expSpec, rec) ->
                                        val evalText = rec.evaluationOutcome?.let { " • ${evaluationOutcomeLabel(exp, it)}" }.orEmpty()
                                        Text(
                                            text = "${expSpec.title} (${experimentStatusLabel(exp, rec.status)}$evalText)",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        if (rec.actualOutcomeNote.isNotBlank()) {
                                            Text(
                                                text = rec.actualOutcomeNote,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Surface(shape = RoundedCornerShape(14.dp), color = extra.surfaceTinted, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = detail.reflectionPrompt,
                                fontFamily = LoraFontFamily,
                                fontSize = 15.sp,
                                lineHeight = 23.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(14.dp),
                            )
                        }
                        OutlinedTextField(
                            value = reflectionDraft,
                            onValueChange = { reflectionDraft = it },
                            placeholder = { Text(strings.lessonReflectPlaceholder) },
                            minLines = 5,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedButton(
                            enabled = reflectionDraft.isNotBlank(),
                            onClick = {
                                onSaveReflection(detail.id, reflectionDraft)
                                onShowNotice(strings.lessonReflectionSaved)
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        ) {
                            Text(strings.lessonSaveReflection)
                        }
                        if (onArchiveReflectionToVault != null) {
                            val isIdReflect = prefs.language == AppLanguage.ID
                            OutlinedButton(
                                enabled = reflectionDraft.isNotBlank(),
                                onClick = {
                                    onSaveReflection(detail.id, reflectionDraft)
                                    onArchiveReflectionToVault(
                                        detail.title,
                                        reflectionDraft.trim(),
                                        detail.categoryId,
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("archive_reflection_to_vault_button"),
                            ) {
                                Text(
                                    text = if (isIdReflect) "Arsipkan ke Knowledge Vault (#15)" else "Archive to Knowledge Vault (#15)",
                                )
                            }
                        }
                        Button(
                            onClick = {
                                val wasDone = detail.isCompleted
                                if (reflectionDraft.isNotBlank() && reflectionDraft.trim() != detail.reflectionNote?.trim().orEmpty()) {
                                    onSaveReflection(detail.id, reflectionDraft)
                                }
                                onMarkCompleted(detail.id)
                                if (!wasDone) {
                                    celebration = exp.celebrationLessonTitle to exp.celebrationLessonSubtitle
                                }
                            },
                            colors = if (detail.isCompleted) {
                                ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                            } else ButtonDefaults.buttonColors(),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (detail.isCompleted) strings.lessonAlreadyCompleted else strings.lessonMarkCompleted)
                        }
                    }
                }

                // Closed CUYA Growth Loop: GROW -> DO / DISCOVER AGAIN
                val isId = prefs.language == AppLanguage.ID
                val nextTopics = remember(detail.id, detail.categoryId, state.lessons) {
                    computeNextLoopTopics(detail.id, detail.categoryId, state.lessons, limit = 2)
                }
                if (nextTopics.isNotEmpty() || onOpenChallenge != null) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = if (isId) "LANJUTKAN SIKLUS BERTUMBUH" else "CONTINUE YOUR GROWTH LOOP",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = if (isId) {
                                    "Ubah refleksi menjadi aksi nyata atau jelajahi topik lintas bidang."
                                } else {
                                    "Turn reflection into action or explore a cross-disciplinary topic next."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (onOpenChallenge != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    OutlinedButton(
                                        onClick = { onOpenChallenge(ChallengeFocus.THINK) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                    ) {
                                        Text(if (isId) "Latihan Think" else "Think Practice", maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = { onOpenChallenge(ChallengeFocus.DO) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                    ) {
                                        Text(if (isId) "Eksperimen Do" else "Do Experiment", maxLines = 1)
                                    }
                                }
                            }
                            if (onOpenLesson != null) {
                                nextTopics.forEach { topic ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = extra.surfaceTinted,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .clickable { onOpenLesson(topic.id, LessonStage.LEARN) },
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                val topicReason = when {
                                                    topic.categoryId != detail.categoryId && !topic.isCompleted ->
                                                        if (isId) "Lintas bidang • belum selesai" else "Cross-area • unfinished"
                                                    !topic.isCompleted ->
                                                        if (isId) "Topik lanjutan • belum selesai" else "Follow-up • unfinished"
                                                    else ->
                                                        if (isId) "Tinjau ulang lintas bidang" else "Cross-area review"
                                                }
                                                Text(
                                                    text = "${topic.categoryTitle} • $topicReason",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                Text(
                                                    text = topic.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                            Icon(
                                                Icons.AutoMirrored.Rounded.ArrowForward,
                                                contentDescription = topic.title,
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
            }
        }

        Spacer(Modifier.height(16.dp))
    }

    CelebrationDialog(
        open = celebration != null,
        title = celebration?.first.orEmpty(),
        subtitle = celebration?.second.orEmpty(),
        dismissLabel = exp.celebrationDismiss,
        onDismiss = { celebration = null },
    )
}

internal val QuizAnswersSaver: Saver<SnapshotStateMap<String, Int>, Any> = listSaver(
    save = { map -> map.entries.flatMap { listOf(it.key, it.value.toString()) } },
    restore = { saved ->
        mutableStateMapOf<String, Int>().apply {
            saved.chunked(2).forEach { pair ->
                if (pair.size == 2) {
                    pair[1].toIntOrNull()?.let { put(pair[0], it) }
                }
            }
        }
    },
)

internal val StringListSaver: Saver<List<String>, Any> = listSaver(
    save = { it.toList() },
    restore = { it.toList() },
)
