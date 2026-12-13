package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.unit.sp
import com.example.data.CuyaCatalogRepository
import com.example.domain.RetentionAnalyticsSummary
import com.example.domain.RetentionTrendDirection
import com.example.domain.computeAchievements
import com.example.domain.computeCrossDomainGrowthInsights
import com.example.domain.computeHeatmapDays
import com.example.domain.computeMindMapNodes
import com.example.domain.computePersonalInsights
import com.example.domain.computePillarProgressStats
import com.example.domain.computeRank
import com.example.domain.computeSevenDayAdventure
import com.example.domain.computeStreakSummary
import com.example.domain.mergeActivityTimestamps
import com.example.i18n.ExperienceStrings
import com.example.i18n.fmt1
import com.example.i18n.fmt2
import com.example.i18n.fmt3
import com.example.i18n.pillarDescription
import com.example.i18n.pillarTitle
import com.example.i18n.rankTitle
import com.example.model.AppLanguage
import com.example.model.GrowthPillar
import com.example.model.LearningActivityType
import com.example.model.LessonStage
import com.example.model.TimelineEntry
import com.example.ui.CuyaUiState
import com.example.ui.components.AchievementBadgeCard
import com.example.ui.components.AnimatedProgressRing
import com.example.ui.components.CategoryVisualEmblem
import com.example.ui.components.ComparisonVisualCard
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.ConsistencyHeatmapGrid
import com.example.ui.components.CrossDomainInsightsCard
import com.example.ui.components.CuyaMindMapCard
import com.example.ui.components.CuyaSectionHeader
import com.example.ui.components.DomainMotifBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GrowthPillarEmblem
import com.example.ui.components.PersonalIntelligenceCard
import com.example.ui.components.PillarArtwork
import com.example.ui.components.PillarRadarBalanceChart
import com.example.ui.components.PracticalGrowthInsightsCard
import com.example.ui.components.PracticalMetricsOverviewCard
import com.example.ui.components.RadarPoint
import com.example.ui.components.SevenDayAdventureCard
import com.example.ui.components.WeeklyActivityBarChart
import com.example.ui.theme.LocalCuyaColors
import com.example.ui.theme.pillarVisualPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun ProgressScreen(
    state: CuyaUiState,
    catalog: CuyaCatalogRepository,
    onOpenLesson: (String, LessonStage) -> Unit,
    onOpenLearn: (String) -> Unit,
    onClearAllData: () -> Unit,
    onShowNotice: (String) -> Unit,
    onOpenReview: (String) -> Unit = {},
    onOpenKnowledgeMap: (String?, String?) -> Unit = { _, _ -> },
    onOpenDecisionSimulator: (String?, String?) -> Unit = { _, _ -> },
    onOpenActionHistory: (String?, String?) -> Unit = { _, _ -> },
    onOpenExpansionLab: (com.example.expansion.ExpansionLabId) -> Unit = {},
) {
    val strings = state.strings
    val exp = state.exp
    val prefs = state.preferences
    val extra = LocalCuyaColors.current
    val retention = state.retentionAnalytics

    var confirmClear by rememberSaveable { mutableStateOf(false) }

    val mergedTimestamps = remember(state.activityTimestamps, prefs.growthActionLogs) {
        mergeActivityTimestamps(state.activityTimestamps, prefs.growthActionLogs)
    }
    val streak = remember(mergedTimestamps, prefs.language) {
        computeStreakSummary(mergedTimestamps, prefs.language)
    }
    val heatmapCells = remember(mergedTimestamps) { computeHeatmapDays(mergedTimestamps, 28) }
    val achievements = remember(state.lessons, streak) { computeAchievements(state.lessons, streak) }
    val rank = remember(state.completedLessonCount, state.lessons.size) {
        computeRank(state.completedLessonCount, state.lessons.size)
    }
    val mindMapNodes = remember(state.categories, state.lessons) {
        computeMindMapNodes(state.categories, state.lessons)
    }
    val topDue = remember(retention) {
        retention.prioritizedQueue.firstOrNull { it.isDueForReview }
    }
    val personalInsights = remember(state.categories, state.lessons, prefs.growthActionLogs, streak, state.savedReflections.size, prefs.language, mergedTimestamps, retention) {
        computePersonalInsights(
            categories = state.categories,
            lessons = state.lessons,
            growthLogs = prefs.growthActionLogs,
            streakSummary = streak,
            reflectionsCount = state.savedReflections.size,
            language = prefs.language,
            activityTimestampsEpochMs = mergedTimestamps,
            dueReviewCount = retention.dueReviewsCount,
            weakReviewCount = retention.weakTopicsCount,
            dueReviewTopicId = topDue?.lesson?.id,
            dueReviewTopicTitle = topDue?.lesson?.title,
        )
    }
    val crossDomainInsights = remember(state.knowledgeGraph, prefs.language) {
        computeCrossDomainGrowthInsights(state.knowledgeGraph, prefs.language)
    }
    val adventureSteps = remember(state.lessons, prefs.growthActionLogs, prefs.language) {
        computeSevenDayAdventure(state.lessons, prefs.growthActionLogs, prefs.language)
    }

    val totalCount = state.lessons.size.coerceAtLeast(1)
    val overallRatio = state.completedLessonCount.toFloat() / totalCount
    val quizDoneCount = state.lessons.count { it.bestQuizScore != null }
    val decisionDoneCount = state.lessons.count { it.isDecisionLabCompleted }
    val experimentsDoneCount = remember(prefs.growthActionLogs) {
        prefs.growthActionLogs.filter { it.pillar == GrowthPillar.DO }.distinctBy { it.actionId }.size
    }
    val thinkDoneCount = remember(prefs.growthActionLogs) {
        prefs.growthActionLogs.filter { it.pillar == GrowthPillar.THINK }.distinctBy { it.actionId }.size
    }

    val allExperimentsCount = remember(prefs.language) { catalog.microExperiments(prefs.language).size }
    val allThinkCount = remember(prefs.language) { catalog.thinkExercises(prefs.language).size }

    val pillarStats = remember(state.lessons, prefs.growthActionLogs, allExperimentsCount, allThinkCount, state.savedReflections.size) {
        computePillarProgressStats(
            lessons = state.lessons,
            growthLogs = prefs.growthActionLogs,
            totalExperiments = allExperimentsCount,
            totalThinkExercises = allThinkCount,
            reflectionsCount = state.savedReflections.size,
        ).map { Triple(it.pillar, it.percent, it.label) }
    }

    val strongestCategory = remember(state.categories, state.lessons) {
        state.categories.mapNotNull { cat ->
            val score = state.lessons.filter { it.categoryId == cat.id }.sumOf {
                (if (it.isCompleted) 3 else 0) + (if (it.bestQuizScore != null) 1 else 0) + (if (it.isDecisionLabCompleted) 1 else 0)
            }
            if (score > 0) Triple(cat.id, cat.title, score) else null
        }.maxByOrNull { it.third }
    }

    val timelineEntries = remember(prefs.growthActionLogs, state.recentHistory, prefs.language, strings, exp) {
        val expMap = catalog.microExperiments(prefs.language).associateBy { it.id }
        val thinkMap = catalog.thinkExercises(prefs.language).associateBy { it.id }
        val growth = prefs.growthActionLogs.mapIndexed { idx, log ->
            val lesson = catalog.getLessonRecord(log.lessonId)
            val title = if (log.pillar == GrowthPillar.DO) expMap[log.actionId]?.title else thinkMap[log.actionId]?.title
            val prefix = if (log.pillar == GrowthPillar.DO) exp.progressTimelineGrowthExperiment else exp.progressTimelineGrowthThink
            TimelineEntry(
                key = "g_${log.actionId}_$idx",
                title = title ?: lesson?.localizations?.get(prefs.language.code)?.title ?: log.lessonId,
                subtitle = if (log.note.isNotBlank()) "$prefix • ${log.note}" else prefix,
                categoryId = lesson?.categoryId ?: "digital_intelligence",
                lessonId = log.lessonId,
                timestampEpochMs = log.timestampEpochMs,
                isGrowthAction = true,
                pillar = log.pillar,
            )
        }
        val hist = state.recentHistory.map { item ->
            val lesson = catalog.getLessonRecord(item.lessonId)
            val label = when (item.activityType) {
                LearningActivityType.LESSON_COMPLETED -> strings.progressActivityLessonDone
                LearningActivityType.QUIZ_COMPLETED -> "${strings.progressActivityQuizDone} (${item.summaryLabel})"
                LearningActivityType.DECISION_LAB_COMPLETED -> "${strings.progressActivityDecisionDone}: ${item.summaryLabel}"
                LearningActivityType.REFLECTION_SAVED -> strings.progressActivityReflectionSaved
                LearningActivityType.REVIEW_COMPLETED -> "${exp.progressActivityReviewDone} (${item.summaryLabel})"
                else -> item.summaryLabel
            }
            TimelineEntry(
                key = "h_${item.id}_${item.createdAtEpochMs}",
                title = item.lessonTitle,
                subtitle = label,
                categoryId = lesson?.categoryId ?: "digital_intelligence",
                lessonId = item.lessonId,
                timestampEpochMs = item.createdAtEpochMs,
                isGrowthAction = false,
            )
        }
        (growth + hist).sortedByDescending { it.timestampEpochMs }.take(30)
    }

    val dateFormatter = remember(prefs.language) {
        val locale = if (prefs.language == AppLanguage.ID) Locale.forLanguageTag("id-ID") else Locale.US
        SimpleDateFormat("MMM d, HH:mm", locale)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(strings.progressTitle, style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onSurface)
                Text(strings.progressMasterySubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            OutlinedButton(
                onClick = { confirmClear = true },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
            ) {
                Icon(Icons.Outlined.DeleteOutline, contentDescription = strings.progressClearPrivateData, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
            }
        }

        // Hero Mastery Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(extra.heroBrush)
                .padding(20.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    AnimatedProgressRing(progress = overallRatio, size = 82.dp, strokeWidth = 7.dp) {
                        Text(
                            text = "${(overallRatio * 100).roundToInt()}%",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.16f)) {
                            Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.EmojiEvents, contentDescription = null, tint = Color(0xFFFDE68A), modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(fmt2(exp.progressRankFormat, rank.level, rankTitle(exp, rank.level)), style = MaterialTheme.typography.labelSmall, color = Color.White)
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(strings.progressMasteryTitle, style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Text(fmt1(exp.progressActivitiesCountFormat, mergedTimestamps.size), style = MaterialTheme.typography.labelSmall, color = Color(0xFFBAE6FD))
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HeroStatTile(Icons.Outlined.LocalFireDepartment, exp.progressStreakLabel, "${streak.currentStreakDays}", Modifier.weight(1f))
                    HeroStatTile(Icons.Rounded.AccountTree, strings.decisionLabBadge, "$decisionDoneCount/${state.lessons.size}", Modifier.weight(1f))
                    HeroStatTile(Icons.Outlined.Science, exp.progressExperimentsCountLabel, "$experimentsDoneCount", Modifier.weight(1f))
                    HeroStatTile(Icons.Outlined.Lightbulb, exp.progressThinkCountLabel, "$thinkDoneCount", Modifier.weight(1f))
                }

                Surface(shape = RoundedCornerShape(14.dp), color = Color.White.copy(alpha = 0.13f), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFFFDE68A), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (mergedTimestamps.isEmpty() && state.savedReflections.isEmpty()) {
                                exp.progressInsightEmpty
                            } else {
                                buildString {
                                    append(fmt1(exp.progressInsightActiveDaysFormat, streak.activeDaysCount))
                                    if (strongestCategory != null) {
                                        append(" • ")
                                        append(fmt1(exp.progressInsightStrongestFormat, strongestCategory.second))
                                    }
                                }
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                        )
                    }
                }
            }
        }

        // Completion vs. Retention vs. Mastery Intelligence
        RetentionIntelligenceSection(
            retention = retention,
            exp = exp,
            accessibleCalmMode = prefs.accessibleCalmMode,
            onOpenReview = onOpenReview,
        )

        // Practical Application & Real Outcomes (kept strictly separate from mastery & completion)
        PracticalMetricsOverviewCard(
            metrics = state.practicalMetrics,
            exp = exp,
            onOpenActionHistory = { onOpenActionHistory(null, null) },
            onOpenSimulator = { onOpenDecisionSimulator(null, null) },
        )

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            val isId = prefs.language == AppLanguage.ID
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isId) "Lab Kecerdasan & Kalibrasi Jangka Panjang" else "Long-Term Intelligence & Calibration Studios",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onOpenExpansionLab(com.example.expansion.ExpansionLabId.PERSONAL_LIFE_DASHBOARD) },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) {
                        Text(if (isId) "Dasbor Hidup" else "Life Cockpit", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onOpenExpansionLab(com.example.expansion.ExpansionLabId.SKILL_FORGE) },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) {
                        Text("Skill Forge", maxLines = 1)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onOpenExpansionLab(com.example.expansion.ExpansionLabId.LONG_TERM_PERSONAL_INTELLIGENCE) },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) {
                        Text(if (isId) "Tren Pribadi" else "Longitudinal", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onOpenExpansionLab(com.example.expansion.ExpansionLabId.DECISION_CALIBRATION_JOURNAL) },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) {
                        Text(if (isId) "Brier Kalibrasi" else "Calibration", maxLines = 1)
                    }
                }
            }
        }

        if (state.practicalInsights.isNotEmpty()) {
            PracticalGrowthInsightsCard(
                insights = state.practicalInsights,
                exp = exp,
                onOpenScenario = { scId -> onOpenDecisionSimulator(scId, null) },
                onOpenLesson = { lessonId -> onOpenLesson(lessonId, LessonStage.LEARN) },
                onOpenActionHistory = { onOpenActionHistory(null, null) },
            )
        }

        // Signature Experiences: Personal Intelligence, Cross-Domain Insights, Mind Map & 7-Step Adventure
        PersonalIntelligenceCard(
            insights = personalInsights,
            language = prefs.language,
            onOpenCategory = onOpenLearn,
            onOpenLesson = { lessonId -> onOpenLesson(lessonId, LessonStage.LEARN) },
        )

        CrossDomainInsightsCard(
            insights = crossDomainInsights,
            exp = exp,
            language = prefs.language,
            onOpenLesson = { lessonId -> onOpenLesson(lessonId, LessonStage.LEARN) },
            onOpenCategory = onOpenLearn,
            onOpenKnowledgeMap = { lessonId -> onOpenKnowledgeMap(lessonId, null) },
        )

        CuyaMindMapCard(
            nodes = mindMapNodes,
            language = prefs.language,
            onSelectCategory = { catId -> onOpenKnowledgeMap(null, catId) },
            onOpenFullMap = { onOpenKnowledgeMap(null, null) },
            openFullMapLabel = exp.crossDomain.progressOpenKnowledgeMapAction,
            crossDomainSubtitle = fmt2(
                exp.crossDomain.progressCrossDomainSummaryFormat,
                state.knowledgeGraph.exploredCrossDomainBridgesCount,
                state.knowledgeGraph.totalConnectionsCount,
            ),
        )

        SevenDayAdventureCard(
            steps = adventureSteps,
            exp = exp,
            language = prefs.language,
            onOpenLesson = onOpenLesson,
        )

        // Five-Pillar Radar + Cards
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CuyaSectionHeader(title = exp.progressPillarsTitle, subtitle = exp.progressPillarsSubtitle)
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(modifier = Modifier.padding(16.dp), contentAlignment = Alignment.Center) {
                    PillarRadarBalanceChart(
                        data = pillarStats.map { (pillar, pct, _) ->
                            RadarPoint(
                                pillar = pillar,
                                label = pillarTitle(exp, pillar),
                                pct = pct,
                                color = pillarVisualPalette(pillar, extra.isDark).accent,
                            )
                        }
                    )
                }
            }
            pillarStats.chunked(2).forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { (pillar, pct, counter) ->
                        val palette = pillarVisualPalette(pillar, extra.isDark)
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                PillarArtwork(pillar, pillarTitle(exp, pillar), Modifier.fillMaxWidth().height(56.dp))
                                Spacer(Modifier.height(8.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    GrowthPillarEmblem(pillar, size = 28.dp, iconSize = 14.dp)
                                    Text(counter, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = palette.accent)
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(pillarTitle(exp, pillar), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                Text(pillarDescription(exp, pillar), style = MaterialTheme.typography.bodySmall, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                Spacer(Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { pct / 100f },
                                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                                    color = palette.accent,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                )
                            }
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }

        // Heatmap + Weekly Chart
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CuyaSectionHeader(title = exp.progressHeatmapTitle, subtitle = exp.progressHeatmapSubtitle)
                ConsistencyHeatmapGrid(heatmapCells, exp.progressHeatmapLess, exp.progressHeatmapMore)
            }
        }

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CuyaSectionHeader(title = exp.progressWeeklyChartTitle, subtitle = exp.progressWeeklyChartSubtitle)
                WeeklyActivityBarChart(streak.weeklyDays, exp.progressWeeklyChartEmpty)
            }
        }

        // Category Mastery
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            CuyaSectionHeader(title = strings.progressCategoryMasteryTitle)
            state.categories.forEach { cat ->
                val ratio = if (cat.totalLessons > 0) cat.completedLessons.toFloat() / cat.totalLessons else 0f
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth().clickable { onOpenLearn(cat.id) },
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CategoryVisualEmblem(cat.id, size = 40.dp, iconSize = 20.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(cat.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                Spacer(Modifier.width(6.dp))
                                Text("${cat.completedLessons}/${cat.totalLessons}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { ratio },
                                modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        // Personal Reflection Journal
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            CuyaSectionHeader(title = exp.progressReflectionsTitle)
            if (state.savedReflections.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)).background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Outlined.Book, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        }
                        Text(exp.progressReflectionsEmpty, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                    }
                }
            } else {
                state.savedReflections.forEach { entry ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth().clickable { onOpenLesson(entry.lessonId, LessonStage.REFLECT) },
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                                    CategoryVisualEmblem(entry.categoryId, size = 34.dp, iconSize = 17.dp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(entry.categoryTitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(entry.lessonTitle, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                Text(dateFormatter.format(Date(entry.updatedAtEpochMs)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Surface(shape = RoundedCornerShape(12.dp), color = extra.surfaceTinted, modifier = Modifier.fillMaxWidth()) {
                                Text("“${entry.note}”", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(10.dp))
                            }
                        }
                    }
                }
            }
        }

        // Achievements
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            CuyaSectionHeader(title = exp.homeAchievementsTitle)
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                achievements.forEach { AchievementBadgeCard(it, exp) }
            }
        }

        // Timeline
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            CuyaSectionHeader(title = strings.progressHistoryTitle)
            if (timelineEntries.isEmpty()) {
                EmptyStateCard(Icons.Outlined.History, strings.emptyHistoryTitle, strings.emptyHistorySubtitle)
            } else {
                timelineEntries.forEach { entry ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth().clickable { onOpenLesson(entry.lessonId, LessonStage.LEARN) },
                    ) {
                        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                                CategoryVisualEmblem(entry.categoryId, size = 34.dp, iconSize = 17.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(entry.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(dateFormatter.format(Date(entry.timestampEpochMs)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
    }

    ConfirmDialog(
        open = confirmClear,
        title = strings.settingsDeleteDialogTitle,
        body = strings.settingsDeleteDialogBody,
        confirmLabel = strings.settingsDeleteDialogConfirm,
        cancelLabel = strings.settingsDeleteDialogCancel,
        destructive = true,
        onCancel = { confirmClear = false },
        onConfirm = {
            onClearAllData()
            confirmClear = false
            onShowNotice(strings.privateDataClearedNotice)
        },
    )
}

@Composable
private fun HeroStatTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.14f),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)) {
            Icon(icon, contentDescription = null, tint = Color(0xFFBAE6FD), modifier = Modifier.size(14.dp))
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleSmall, color = Color.White)
            Text(label, style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = Color(0xFFE0F2FE), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun RetentionIntelligenceSection(
    retention: RetentionAnalyticsSummary,
    exp: ExperienceStrings,
    accessibleCalmMode: Boolean,
    onOpenReview: (String) -> Unit,
) {
    val extra = LocalCuyaColors.current
    val total = retention.totalTopics.coerceAtLeast(1)

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("progress_retention_section"),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            CuyaSectionHeader(
                title = exp.progressRetentionSectionTitle,
                subtitle = exp.progressRetentionSectionSubtitle,
            )

            // Distinct Completion vs Retention vs Mastery row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StageMetricPill(
                    label = exp.progressStageCompletionLabel,
                    value = "${retention.completedCount}/$total",
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                StageMetricPill(
                    label = exp.progressStageRetainedLabel,
                    value = "${retention.retainedOnlyCount + retention.masteredCount}/$total",
                    accent = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f),
                )
                StageMetricPill(
                    label = exp.progressStageMasteredLabel,
                    value = "${retention.masteredCount}/$total",
                    accent = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f),
                )
            }

            ComparisonVisualCard(
                title = "${exp.progressStageCompletionLabel} vs ${exp.progressStageMasteredLabel}",
                leftLabel = exp.progressStageCompletionLabel,
                leftRatio = retention.completedCount.toFloat() / total,
                leftValueText = "${retention.completedCount}/$total",
                rightLabel = exp.progressStageMasteredLabel,
                rightRatio = (retention.retainedOnlyCount + retention.masteredCount).toFloat() / total,
                rightValueText = "${retention.retainedOnlyCount + retention.masteredCount}/$total",
                accessibleCalmMode = accessibleCalmMode,
            )

            // Activity counts: in-progress, reviewed, due now
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StageMetricPill(
                    label = exp.progressRetentionInProgressLabel,
                    value = "${retention.inProgressCount}",
                    accent = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                StageMetricPill(
                    label = exp.progressRetentionReviewedLabel,
                    value = "${retention.reviewedTopicsCount}",
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                StageMetricPill(
                    label = exp.progressRetentionDueLabel,
                    value = "${retention.dueReviewsCount}",
                    accent = if (retention.dueReviewsCount > 0) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f),
                )
            }

            // Success rate + over-time trend
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = extra.surfaceTinted,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = exp.progressRetentionSuccessLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        val successText = if (retention.reviewSuccessRatePercent != null) {
                            fmt3(
                                exp.progressRetentionSuccessDenomFormat,
                                retention.reviewSuccessRatePercent,
                                retention.passedReviewAttempts,
                                retention.totalReviewAttempts,
                            )
                        } else {
                            exp.progressRetentionSuccessEmpty
                        }
                        Text(
                            text = successText,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = exp.progressRetentionTrendLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        val delta = retention.trendDeltaPercent ?: 0
                        val trendText = when (retention.trendDirection) {
                            RetentionTrendDirection.INSUFFICIENT_DATA -> exp.progressRetentionTrendInsufficient
                            RetentionTrendDirection.IMPROVING -> fmt1(exp.progressRetentionTrendUpFormat, delta)
                            RetentionTrendDirection.DECLINING -> fmt1(exp.progressRetentionTrendDownFormat, delta)
                            RetentionTrendDirection.STEADY -> fmt1(exp.progressRetentionTrendSteadyFormat, delta)
                        }
                        Text(
                            text = trendText,
                            style = MaterialTheme.typography.labelSmall,
                            color = when (retention.trendDirection) {
                                RetentionTrendDirection.IMPROVING -> MaterialTheme.colorScheme.secondary
                                RetentionTrendDirection.DECLINING -> MaterialTheme.colorScheme.error
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                            textAlign = androidx.compose.ui.text.style.TextAlign.End,
                        )
                    }
                }
            }

            if (retention.weakTopics.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = exp.progressRetentionWeakHeader,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                    retention.weakTopics.take(3).forEach { item ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable { onOpenReview(item.lesson.id) },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Psychology,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.lesson.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = item.lastScorePercent?.let { "${item.lesson.categoryTitle} • $it%" }
                                            ?: item.lesson.categoryTitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = exp.homeReviewDueCta,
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

@Composable
private fun StageMetricPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = LocalCuyaColors.current.surfaceTinted,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, color = accent)
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
