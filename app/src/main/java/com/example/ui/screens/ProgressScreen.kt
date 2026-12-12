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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.LocalFireDepartment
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CuyaCatalogRepository
import com.example.domain.computeAchievements
import com.example.domain.computeHeatmapDays
import com.example.domain.computeMindMapNodes
import com.example.domain.computePersonalInsights
import com.example.domain.computeRank
import com.example.domain.computeSevenDayAdventure
import com.example.domain.computeStreakSummary
import com.example.domain.mergeActivityTimestamps
import com.example.i18n.fmt1
import com.example.i18n.fmt2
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
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.ConsistencyHeatmapGrid
import com.example.ui.components.CuyaMindMapCard
import com.example.ui.components.CuyaSectionHeader
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GrowthPillarEmblem
import com.example.ui.components.PersonalIntelligenceCard
import com.example.ui.components.PillarArtwork
import com.example.ui.components.PillarRadarBalanceChart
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
) {
    val strings = state.strings
    val exp = state.exp
    val prefs = state.preferences
    val extra = LocalCuyaColors.current

    var confirmClear by remember { mutableStateOf(false) }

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
    val personalInsights = remember(state.categories, state.lessons, prefs.growthActionLogs, streak, state.savedReflections.size, prefs.language) {
        computePersonalInsights(state.categories, state.lessons, prefs.growthActionLogs, streak, state.savedReflections.size, prefs.language)
    }
    val adventureSteps = remember(state.lessons, prefs.growthActionLogs, prefs.language) {
        computeSevenDayAdventure(state.lessons, prefs.growthActionLogs, prefs.language)
    }

    val totalCount = state.lessons.size.coerceAtLeast(1)
    val overallRatio = state.completedLessonCount.toFloat() / totalCount
    val quizDoneCount = state.lessons.count { it.bestQuizScore != null }
    val decisionDoneCount = state.lessons.count { it.isDecisionLabCompleted }
    val experimentsDoneCount = prefs.growthActionLogs.count { it.pillar == GrowthPillar.DO }
    val thinkDoneCount = prefs.growthActionLogs.count { it.pillar == GrowthPillar.THINK }

    val allExperimentsCount = remember(prefs.language) { catalog.microExperiments(prefs.language).size.coerceAtLeast(1) }
    val allThinkCount = remember(prefs.language) { catalog.thinkExercises(prefs.language).size }

    val pillarStats = remember(state.completedLessonCount, quizDoneCount, decisionDoneCount, experimentsDoneCount, thinkDoneCount, state.savedReflections.size, streak.activeDaysCount, totalCount, allExperimentsCount, allThinkCount) {
        val thinkTarget = (allThinkCount + totalCount).coerceAtLeast(1)
        val growTarget = (totalCount + 7).coerceAtLeast(1)
        val growCurrent = state.savedReflections.size + streak.activeDaysCount
        listOf(
            Triple(GrowthPillar.DISCOVER, min(100, ((state.completedLessonCount.toFloat() / totalCount) * 100).roundToInt()), "${state.completedLessonCount}/$totalCount"),
            Triple(GrowthPillar.THINK, min(100, (((thinkDoneCount + quizDoneCount).toFloat() / thinkTarget) * 100).roundToInt()), "${thinkDoneCount + quizDoneCount}/$thinkTarget"),
            Triple(GrowthPillar.DECIDE, min(100, ((decisionDoneCount.toFloat() / totalCount) * 100).roundToInt()), "$decisionDoneCount/$totalCount"),
            Triple(GrowthPillar.DO, min(100, ((experimentsDoneCount.toFloat() / allExperimentsCount) * 100).roundToInt()), "$experimentsDoneCount/$allExperimentsCount"),
            Triple(GrowthPillar.GROW, min(100, ((growCurrent.toFloat() / growTarget) * 100).roundToInt()), "${state.savedReflections.size} + ${streak.activeDaysCount}d"),
        )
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

        // Signature Experiences: Personal Intelligence, Mind Map & 7-Step Adventure
        PersonalIntelligenceCard(
            insights = personalInsights,
            language = prefs.language,
            onOpenCategory = onOpenLearn,
        )

        CuyaMindMapCard(
            nodes = mindMapNodes,
            language = prefs.language,
            onSelectCategory = onOpenLearn,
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
