package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Science
import com.example.R
import com.example.data.CuyaCatalogRepository
import com.example.domain.CURATED_PRACTICAL_EXPERIMENT_SPECS
import com.example.domain.CURATED_PRACTICAL_SCENARIO_SPECS
import com.example.domain.ExperimentTransitionOutcome
import com.example.domain.computeAchievements
import com.example.domain.localize
import com.example.domain.computeStreakSummary
import com.example.domain.mergeActivityTimestamps
import com.example.i18n.fmt3
import com.example.model.AppLanguage
import com.example.model.ChallengeFocus
import com.example.model.ExperimentEvaluationOutcome
import com.example.model.ExperimentLifecycleStatus
import com.example.model.GrowthPillar
import com.example.model.LessonStage
import com.example.ui.CuyaUiState
import com.example.ui.components.AchievementBadgeCard
import com.example.ui.components.ComparisonVisualCard
import com.example.ui.components.CuyaSectionHeader
import com.example.ui.components.DomainMotifBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MicroExperimentActionCard
import com.example.ui.components.PillarArtwork
import com.example.ui.components.StructuredExperimentCard
import com.example.ui.components.ThinkExerciseCard
import com.example.ui.theme.LocalCuyaColors

private enum class DecisionFilter { ALL, PENDING_QUIZ, PENDING_DECISION, COMPLETED }

@Composable
fun ChallengeScreen(
    state: CuyaUiState,
    catalog: CuyaCatalogRepository,
    focus: ChallengeFocus,
    onChangeFocus: (ChallengeFocus) -> Unit,
    onOpenLesson: (String, LessonStage) -> Unit,
    onToggleGrowthAction: (String, GrowthPillar, String, String) -> Unit,
    onOpenDecisionSimulator: (String?, String?) -> Unit = { _, _ -> },
    onOpenActionHistory: (String?, String?) -> Unit = { _, _ -> },
    onTransitionExperiment: (
        experimentId: String,
        targetStatus: ExperimentLifecycleStatus,
        actualOutcomeNote: String,
        evaluationOutcome: ExperimentEvaluationOutcome?,
        obstacleNote: String,
        reflectionNote: String,
        abandonedReason: String,
    ) -> ExperimentTransitionOutcome = { _, _, _, _, _, _, _ ->
        ExperimentTransitionOutcome(null, null, wasDuplicateOrNoOp = true)
    },
    onOpenExpansionLab: (com.example.expansion.ExpansionLabId) -> Unit = {},
) {
    val strings = state.strings
    val exp = state.exp
    val prefs = state.preferences
    val extra = LocalCuyaColors.current

    var decisionFilter by rememberSaveable { mutableStateOf(DecisionFilter.ALL) }

    val completedLogsByAction = remember(prefs.growthActionLogs) {
        prefs.growthActionLogs.associate { it.actionId to it.note }
    }
    val exercises = remember(prefs.language) { catalog.thinkExercises(prefs.language) }
    val experiments = remember(prefs.language) { catalog.microExperiments(prefs.language) }

    val mergedTimestamps = remember(state.activityTimestamps, prefs.growthActionLogs) {
        mergeActivityTimestamps(state.activityTimestamps, prefs.growthActionLogs)
    }
    val streak = remember(mergedTimestamps, prefs.language) {
        computeStreakSummary(mergedTimestamps, prefs.language)
    }
    val achievements = remember(state.lessons, streak) { computeAchievements(state.lessons, streak) }

    val quizDoneCount = state.lessons.count { it.bestQuizScore != null }
    val decisionDoneCount = state.lessons.count { it.isDecisionLabCompleted }

    val focusLessonIds = remember(state.lessons, prefs.focusCategoryIds) {
        val focusSet = prefs.focusCategoryIds.toSet()
        state.lessons.filter { it.categoryId in focusSet }.map { it.id }.toSet()
    }
    val startedLessonIds = remember(
        state.savedReflections,
        prefs.growthActionLogs,
        state.activity.actionExperiments,
        state.activity.decisionSimulations,
    ) {
        buildSet {
            state.savedReflections.forEach { add(it.lessonId) }
            prefs.growthActionLogs.forEach { add(it.lessonId) }
            state.activity.actionExperiments.values.forEach { record ->
                CURATED_PRACTICAL_EXPERIMENT_SPECS.find { it.id == record.experimentId }
                    ?.relatedTopicIds
                    ?.let(::addAll)
            }
            state.activity.decisionSimulations.values.forEach { record ->
                addAll(record.relatedTopicIds)
            }
        }
    }
    val priorityLessonIds = remember(focusLessonIds, startedLessonIds) {
        focusLessonIds + startedLessonIds
    }

    val filteredLessons = remember(state.lessons, decisionFilter, prefs.focusCategoryIds, startedLessonIds) {
        val focusSet = prefs.focusCategoryIds.toSet()
        state.lessons.filter { l ->
            when (decisionFilter) {
                DecisionFilter.PENDING_QUIZ -> l.bestQuizScore == null
                DecisionFilter.PENDING_DECISION -> !l.isDecisionLabCompleted
                DecisionFilter.COMPLETED -> l.bestQuizScore != null && l.isDecisionLabCompleted
                DecisionFilter.ALL -> true
            }
        }.sortedWith(
            compareBy<com.example.model.LessonSummary>(
                { if (!it.isDecisionLabCompleted || it.bestQuizScore == null) 0 else 1 },
                { if (it.id in startedLessonIds) 0 else 1 },
                { if (it.categoryId in focusSet) 0 else 1 },
            )
        )
    }

    val practicalExps = remember(prefs.language) {
        CURATED_PRACTICAL_EXPERIMENT_SPECS.map { it.localize(prefs.language) }
    }

    val nextSuggested = remember(
        experiments,
        exercises,
        practicalExps,
        state.lessons,
        completedLogsByAction,
        state.activity.actionExperiments,
        priorityLessonIds,
        strings.challengeDecisionPending,
        prefs.language,
    ) {
        val awaitingPractical = practicalExps.firstOrNull { spec ->
            val rec = state.activity.actionExperiments[spec.id]
            rec != null && (rec.status == ExperimentLifecycleStatus.STARTED || rec.status == ExperimentLifecycleStatus.COMPLETED)
        }
        if (awaitingPractical != null) {
            val subtitle = if (prefs.language == AppLanguage.ID) {
                "Eksperimen terstruktur aktif — catat hasil atau evaluasi agar siklus aksi tuntas."
            } else {
                "Active structured experiment — log results or evaluate to close your action loop."
            }
            Triple(awaitingPractical.title, subtitle) { onChangeFocus(ChallengeFocus.DO) }
        } else {
            val pendingExp = experiments
                .filter { it.id !in completedLogsByAction }
                .sortedBy { if (it.lessonId in priorityLessonIds) 0 else 1 }
                .firstOrNull()
            if (pendingExp != null) {
                Triple(pendingExp.title, pendingExp.context) { onChangeFocus(ChallengeFocus.DO) }
            } else {
                val pendingThink = exercises
                    .filter { it.id !in completedLogsByAction }
                    .sortedBy { if (it.lessonId in priorityLessonIds) 0 else 1 }
                    .firstOrNull()
                if (pendingThink != null) {
                    Triple(pendingThink.title, pendingThink.context) { onChangeFocus(ChallengeFocus.THINK) }
                } else {
                    val pendingDec = state.lessons
                        .filter { !it.isDecisionLabCompleted }
                        .sortedBy { if (it.id in priorityLessonIds) 0 else 1 }
                        .firstOrNull()
                    pendingDec?.let {
                        Triple(it.title, strings.challengeDecisionPending) { onOpenLesson(it.id, LessonStage.DECISION_LAB) }
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Column {
            Text(strings.challengeTitle, style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(2.dp))
            Text(strings.challengeSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        // Next Suggested Quest Hero
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(extra.heroBrush),
        ) {
            Image(
                painter = painterResource(id = R.drawable.hero_cuya_companion),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(0.32f),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.linearGradient(listOf(Color(0xE0003B66), Color(0xCC004E82), Color(0xB30E7490)))
                    ),
            )
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFFFDE68A), modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (nextSuggested != null) exp.challengeQuestTitle.uppercase() else exp.challengeQuestEmptyTitle.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFDE68A),
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = nextSuggested?.first ?: fmt3(strings.challengeSummaryFormat, quizDoneCount, decisionDoneCount, state.lessons.size),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                )
                if (nextSuggested != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(nextSuggested.second, style = MaterialTheme.typography.bodySmall, color = Color(0xFFE0F2FE))
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = nextSuggested.third,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF004E82)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(exp.challengeQuestAction)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(15.dp))
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "${exp.challengeFocusThink}: ${exercises.count { it.id in completedLogsByAction }}/${exercises.size} · ${exp.challengeFocusDo}: ${experiments.count { it.id in completedLogsByAction }}/${experiments.size} · ${strings.decisionLabBadge}: $decisionDoneCount/${state.lessons.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFBAE6FD),
                )
            }
        }

        val thinkDoneTotal = exercises.count { it.id in completedLogsByAction }
        val doDoneTotal = experiments.count { it.id in completedLogsByAction }
        ComparisonVisualCard(
            title = if (prefs.language == AppLanguage.ID) "Keseimbangan Latihan Berpikir vs Aksi" else "Think vs Action Practice Balance",
            leftLabel = exp.challengeFocusThink,
            leftRatio = if (exercises.isNotEmpty()) thinkDoneTotal.toFloat() / exercises.size else 0f,
            leftValueText = "$thinkDoneTotal/${exercises.size}",
            rightLabel = exp.challengeFocusDo,
            rightRatio = if (experiments.isNotEmpty()) doDoneTotal.toFloat() / experiments.size else 0f,
            rightValueText = "$doDoneTotal/${experiments.size}",
            accessibleCalmMode = prefs.accessibleCalmMode,
        )

        // Focus Mode Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                ChallengeFocus.ALL to exp.challengeFocusAll,
                ChallengeFocus.THINK to exp.challengeFocusThink,
                ChallengeFocus.DECIDE to exp.challengeFocusDecide,
                ChallengeFocus.DO to exp.challengeFocusDo,
            ).forEach { (key, label) ->
                FilterChipPill(label = label, selected = focus == key, onClick = { onChangeFocus(key) })
            }
        }

        // Think Labs
        if (focus == ChallengeFocus.ALL || focus == ChallengeFocus.THINK) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PillarArtwork(GrowthPillar.THINK, exp.challengeThinkLabHeader, Modifier.size(width = 64.dp, height = 54.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(exp.challengeThinkLabHeader, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            if (focus == ChallengeFocus.ALL) {
                                TextButton(
                                    onClick = { onChangeFocus(ChallengeFocus.THINK) },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Text(
                                        text = if (prefs.language == AppLanguage.ID) "Semua (${exercises.size})" else "All (${exercises.size})",
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                }
                            }
                        }
                        Text(exp.challengeThinkLabSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                    }
                }
            }
            val list = if (focus == ChallengeFocus.ALL) {
                exercises.sortedWith(
                    compareBy<com.example.model.ThinkExerciseSpec>(
                        { if (it.id in completedLogsByAction) 1 else 0 },
                        { if (it.lessonId in priorityLessonIds) 0 else 1 },
                    )
                ).take(2)
            } else exercises
            list.forEach { exercise ->
                ThinkExerciseCard(
                    exercise = exercise,
                    isCompleted = exercise.id in completedLogsByAction,
                    savedNote = completedLogsByAction[exercise.id].orEmpty(),
                    strings = strings,
                    exp = exp,
                    onToggleComplete = { note -> onToggleGrowthAction(exercise.id, GrowthPillar.THINK, exercise.lessonId, note) },
                )
                val linkedScenario = remember(exercise.lessonId, prefs.language) {
                    CURATED_PRACTICAL_SCENARIO_SPECS.firstOrNull { exercise.lessonId in it.relatedTopicIds }
                        ?.localize(prefs.language)
                }
                if (linkedScenario != null) {
                    TextButton(
                        onClick = { onOpenDecisionSimulator(linkedScenario.id, exercise.lessonId) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Outlined.Psychology, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (prefs.language == AppLanguage.ID) {
                                "Uji konsep di Simulator: ${linkedScenario.title}"
                            } else {
                                "Test in Simulator: ${linkedScenario.title}"
                            },
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }
        }

        // Micro-Experiments (DO)
        if (focus == ChallengeFocus.ALL || focus == ChallengeFocus.DO) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PillarArtwork(GrowthPillar.DO, exp.challengeMicroExpHeader, Modifier.size(width = 64.dp, height = 54.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(exp.challengeMicroExpHeader, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            if (focus == ChallengeFocus.ALL) {
                                TextButton(
                                    onClick = { onChangeFocus(ChallengeFocus.DO) },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Text(
                                        text = if (prefs.language == AppLanguage.ID) "Semua (${experiments.size})" else "All (${experiments.size})",
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                }
                            }
                        }
                        Text(exp.challengeMicroExpSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                    }
                }
            }
            val list = if (focus == ChallengeFocus.ALL) {
                experiments.sortedWith(
                    compareBy<com.example.model.MicroExperimentSpec>(
                        { if (it.id in completedLogsByAction) 1 else 0 },
                        { if (it.lessonId in priorityLessonIds) 0 else 1 },
                    )
                ).take(2)
            } else experiments
            list.forEach { experiment ->
                MicroExperimentActionCard(
                    experiment = experiment,
                    isCompleted = experiment.id in completedLogsByAction,
                    savedNote = completedLogsByAction[experiment.id].orEmpty(),
                    strings = strings,
                    exp = exp,
                    onToggleComplete = { note -> onToggleGrowthAction(experiment.id, GrowthPillar.DO, experiment.lessonId, note) },
                )
            }

            val focusCatSet = prefs.focusCategoryIds.toSet()
            val visiblePracticalExps = remember(practicalExps, focus, state.activity.actionExperiments, focusCatSet, priorityLessonIds) {
                val sorted = practicalExps.sortedWith(
                    compareBy<com.example.domain.PracticalExperimentSpec>(
                        {
                            when (state.activity.actionExperiments[it.id]?.status) {
                                ExperimentLifecycleStatus.STARTED -> 0
                                ExperimentLifecycleStatus.COMPLETED -> 1
                                ExperimentLifecycleStatus.PLANNED -> 2
                                null -> 3
                                else -> 4
                            }
                        },
                        { if (it.domainId in focusCatSet || it.relatedTopicIds.any { tid -> tid in priorityLessonIds }) 0 else 1 },
                    )
                )
                if (focus == ChallengeFocus.ALL) sorted.take(2) else sorted
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            Icons.Outlined.Science,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Column {
                            Text(
                                text = exp.practical.experimentSectionTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = exp.practical.experimentSectionSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { onOpenActionHistory(null, null) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Outlined.History, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(exp.practical.actionHistoryOpenAction)
                    }
                }
            }
            visiblePracticalExps.forEach { practicalExp ->
                StructuredExperimentCard(
                    experiment = practicalExp,
                    record = state.activity.actionExperiments[practicalExp.id],
                    exp = exp,
                    language = prefs.language,
                    onTransition = onTransitionExperiment,
                    onOpenLesson = onOpenLesson,
                    onOpenScenario = { scId -> onOpenDecisionSimulator(scId, null) },
                )
            }
        }

        // Decision Labs & Think Checks
        if (focus == ChallengeFocus.ALL || focus == ChallengeFocus.DECIDE) {
            CuyaSectionHeader(
                title = strings.decisionLabBadge,
                subtitle = fmt3(strings.challengeSummaryFormat, quizDoneCount, decisionDoneCount, state.lessons.size),
                trailing = if (focus == ChallengeFocus.ALL) {
                    {
                        TextButton(
                            onClick = { onChangeFocus(ChallengeFocus.DECIDE) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(
                                text = if (prefs.language == AppLanguage.ID) "Semua (${state.lessons.size})" else "All (${state.lessons.size})",
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                } else null,
            )

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            Icons.Rounded.AccountTree,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = exp.practical.simulatorTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Text(
                        text = exp.practical.simulatorSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = { onOpenDecisionSimulator(null, null) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                        ) {
                            Text(exp.practical.simulatorOpenAction, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { onOpenActionHistory(null, null) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Icon(Icons.Outlined.History, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(exp.practical.actionHistoryOpenAction, maxLines = 1)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = { onOpenExpansionLab(com.example.expansion.ExpansionLabId.LIFE_SIMULATOR) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        ) {
                            Text(if (prefs.language == AppLanguage.ID) "Sim 9-Domain" else "9-Domain Sim", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { onOpenExpansionLab(com.example.expansion.ExpansionLabId.DECISION_CALIBRATION_JOURNAL) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        ) {
                            Text(if (prefs.language == AppLanguage.ID) "Jurnal Kalibrasi" else "Calibration", maxLines = 1)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    DecisionFilter.ALL to strings.challengeFilterAll,
                    DecisionFilter.PENDING_QUIZ to strings.challengeFilterPendingQuiz,
                    DecisionFilter.PENDING_DECISION to strings.challengeFilterPendingDecision,
                    DecisionFilter.COMPLETED to strings.challengeFilterCompleted,
                ).forEach { (key, label) ->
                    FilterChipPill(label = label, selected = decisionFilter == key, onClick = { decisionFilter = key })
                }
            }

            if (filteredLessons.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Outlined.Explore,
                    title = strings.challengeEmptyTitle,
                    subtitle = strings.challengeEmptySubtitle,
                    actionLabel = strings.challengeFilterAll,
                    onAction = { decisionFilter = DecisionFilter.ALL },
                )
            } else {
                val list = if (focus == ChallengeFocus.ALL) filteredLessons.take(4) else filteredLessons
                list.forEach { lesson ->
                    val quizDone = lesson.bestQuizScore != null
                    val decDone = lesson.isDecisionLabCompleted
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                DomainMotifBadge(categoryId = lesson.categoryId, modifier = Modifier.size(40.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(lesson.categoryTitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    Text(lesson.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatusPill(
                                    done = quizDone,
                                    label = if (quizDone) strings.challengeQuizDone else strings.challengeQuizPending,
                                    doneIcon = Icons.Rounded.CheckCircle,
                                    pendingIcon = Icons.AutoMirrored.Outlined.HelpOutline,
                                )
                                StatusPill(
                                    done = decDone,
                                    label = if (decDone) strings.challengeDecisionDone else strings.challengeDecisionPending,
                                    doneIcon = Icons.Rounded.CheckCircle,
                                    pendingIcon = Icons.Rounded.AccountTree,
                                )
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onOpenLesson(lesson.id, LessonStage.QUIZ) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                ) {
                                    Text(if (quizDone) strings.challengeReviewAction else strings.challengeTakeQuizAction, maxLines = 1)
                                }
                                Button(
                                    onClick = { onOpenLesson(lesson.id, LessonStage.DECISION_LAB) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                ) {
                                    Text(if (decDone) strings.challengeReviewAction else strings.challengeOpenDecisionAction, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Achievement Badges
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            CuyaSectionHeader(title = exp.challengeBadgesHeader)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                achievements.forEach { m -> AchievementBadgeCard(m, exp) }
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun StatusPill(
    done: Boolean,
    label: String,
    doneIcon: androidx.compose.ui.graphics.vector.ImageVector,
    pendingIcon: androidx.compose.ui.graphics.vector.ImageVector,
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (done) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (done) doneIcon else pendingIcon,
                contentDescription = null,
                tint = if (done) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(13.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (done) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
