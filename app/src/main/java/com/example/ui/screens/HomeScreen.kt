package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CuyaCatalogRepository
import com.example.domain.buildDailyMissions
import com.example.domain.computeAchievements
import com.example.domain.computeRank
import com.example.domain.computeStreakSummary
import com.example.domain.localDayKey
import com.example.domain.mergeActivityTimestamps
import com.example.domain.pickDailyInsight
import com.example.domain.pickDailyVisualDiscovery
import com.example.domain.pickDecisionLabSpotlight
import com.example.domain.pickPrimaryGrowthMission
import com.example.domain.pickRecommendedLessons
import com.example.i18n.fmt1
import com.example.i18n.fmt2
import com.example.i18n.greetingByHour
import com.example.i18n.rankTitle
import com.example.model.ChallengeFocus
import com.example.model.DailyGrowthMission
import com.example.model.GrowthPillar
import com.example.model.LessonStage
import com.example.model.MissionTargetAction
import com.example.ui.CuyaUiState
import com.example.ui.components.AchievementBadgeCard
import com.example.ui.components.CuyaCategoryCard
import com.example.ui.components.CuyaSectionHeader
import com.example.ui.components.DailyInsightCard
import com.example.ui.components.DailyMissionHeroCard
import com.example.ui.components.FivePillarsExplorerRow
import com.example.ui.components.InteractiveVisualDiscoveryCard
import com.example.ui.components.StreakIndicatorCard
import java.util.Calendar

@Composable
fun HomeScreen(
    state: CuyaUiState,
    catalog: CuyaCatalogRepository,
    onOpenLesson: (String, LessonStage) -> Unit,
    onOpenLearn: (String?) -> Unit,
    onOpenChallenge: (ChallengeFocus) -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenProgress: () -> Unit,
    onSaveReflection: (String, String) -> Unit,
) {
    val strings = state.strings
    val exp = state.exp
    val prefs = state.preferences

    var selectedPillar by remember { mutableStateOf<GrowthPillar?>(null) }
    var quickReflection by remember { mutableStateOf("") }
    var quickReflectionSavedTitle by remember { mutableStateOf<String?>(null) }

    val nowMs = remember { System.currentTimeMillis() }
    val dayKey = remember(nowMs) { localDayKey(nowMs) }
    val hour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }

    val completedGrowthIds = remember(prefs.growthActionLogs) {
        prefs.growthActionLogs.map { it.actionId }.toSet()
    }
    val mergedTimestamps = remember(state.activityTimestamps, prefs.growthActionLogs) {
        mergeActivityTimestamps(state.activityTimestamps, prefs.growthActionLogs)
    }
    val streak = remember(mergedTimestamps, prefs.language) {
        computeStreakSummary(mergedTimestamps, prefs.language, nowMs)
    }
    val achievements = remember(state.lessons, streak) {
        computeAchievements(state.lessons, streak)
    }
    val rank = remember(state.completedLessonCount, state.lessons.size) {
        computeRank(state.completedLessonCount, state.lessons.size)
    }

    val experiments = remember(prefs.language) { catalog.microExperiments(prefs.language) }
    val thinks = remember(prefs.language) { catalog.thinkExercises(prefs.language) }
    val discoveries = remember(prefs.language) { catalog.visualDiscoveries(prefs.language) }

    val missions = remember(state.lessons, experiments, thinks, discoveries, completedGrowthIds, prefs.language, dayKey) {
        buildDailyMissions(state.lessons, experiments, thinks, discoveries, completedGrowthIds, prefs.language, dayKey)
    }
    val activeMission = remember(missions, selectedPillar, nowMs) {
        selectedPillar?.let { p -> missions.find { it.pillar == p } }
            ?: pickPrimaryGrowthMission(missions, nowMs)
            ?: missions.firstOrNull()
    }

    val dailyDiscovery = remember(discoveries, nowMs) { pickDailyVisualDiscovery(discoveries, nowMs) }
    val dailyInsight = remember(state.dailyInsights, nowMs) { pickDailyInsight(state.dailyInsights, nowMs) }
    val continueRec = remember(state.lessons, prefs.focusCategoryIds, prefs.language) {
        pickRecommendedLessons(state.lessons, prefs.focusCategoryIds, prefs.language, limit = 1).firstOrNull()
    }

    val decisionSpotlight = remember(state.lessons, continueRec) {
        pickDecisionLabSpotlight(state.lessons, excludeLessonId = continueRec?.lesson?.id)
    }

    val continueStage = continueRec?.targetStage ?: LessonStage.LEARN
    val quickReflectionTargetTitle = activeMission?.title ?: continueRec?.lesson?.title

    val unlockedCount = achievements.count { it.isUnlocked }
    val greeting = greetingByHour(exp, hour, prefs.learnerName)

    fun handleStartMission(mission: DailyGrowthMission) {
        when (mission.targetAction) {
            MissionTargetAction.OPEN_MICRO_EXPERIMENT -> onOpenChallenge(ChallengeFocus.DO)
            MissionTargetAction.OPEN_THINK_CHALLENGE -> onOpenChallenge(ChallengeFocus.THINK)
            MissionTargetAction.OPEN_DECISION_LAB -> onOpenLesson(mission.linkedLessonId, LessonStage.DECISION_LAB)
            MissionTargetAction.OPEN_REFLECTION -> onOpenLesson(mission.linkedLessonId, LessonStage.REFLECT)
            MissionTargetAction.OPEN_DISCOVERY -> onOpenLesson(mission.linkedLessonId, LessonStage.LEARN)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Greeting Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = fmt2(exp.progressRankFormat, rank.level, rankTitle(exp, rank.level)),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = greeting,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = strings.homeGreetingSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    IconButton(onClick = onOpenBookmarks, modifier = Modifier.testTag("home_bookmarks_button")) {
                        Icon(Icons.Outlined.BookmarkBorder, contentDescription = strings.homeBookmarksCd, tint = MaterialTheme.colorScheme.primary)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("home_settings_button")) {
                        Icon(Icons.Outlined.Settings, contentDescription = strings.homeSettingsCd, tint = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }

        // Quiet Daily Progress Summary (no technical connectivity chrome)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${fmt1(exp.homeTodayCountFormat, streak.todayActivityCount)} • ${fmt1(strings.homeBookmarksCountFormat, state.bookmarkCount)}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        // Hero Mission Card
        if (activeMission != null) {
            DailyMissionHeroCard(
                mission = activeMission,
                allMissions = missions,
                completedCount = state.completedLessonCount,
                totalCount = state.lessons.size,
                dailyGoalMinutes = prefs.dailyGoalMinutes,
                strings = strings,
                exp = exp,
                onSelectPillar = { selectedPillar = it },
                onStartMission = ::handleStartMission,
            )
        }

        // Visual Discovery + Streak
        if (dailyDiscovery != null) {
            InteractiveVisualDiscoveryCard(
                discovery = dailyDiscovery,
                exp = exp,
                onOpenTopic = { onOpenLesson(it, LessonStage.LEARN) },
            )
        }

        StreakIndicatorCard(streak = streak, exp = exp)

        // 5 Pillars Explorer
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            CuyaSectionHeader(title = exp.homePillarsTitle, subtitle = exp.homePillarsSubtitle)
            FivePillarsExplorerRow(
                exp = exp,
                activePillar = selectedPillar,
                onSelectPillar = { pillar ->
                    selectedPillar = pillar
                    when (pillar) {
                        GrowthPillar.DO -> onOpenChallenge(ChallengeFocus.DO)
                        GrowthPillar.THINK -> onOpenChallenge(ChallengeFocus.THINK)
                        GrowthPillar.DECIDE -> {
                            if (decisionSpotlight != null) onOpenLesson(decisionSpotlight.id, LessonStage.DECISION_LAB)
                            else onOpenChallenge(ChallengeFocus.DECIDE)
                        }
                        GrowthPillar.GROW -> onOpenProgress()
                        GrowthPillar.DISCOVER -> onOpenLearn(null)
                    }
                },
            )
        }

        // Continue Journey Card
        if (continueRec != null) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Explore, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(exp.homeContinueTitle.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(continueRec.lesson.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(3.dp))
                    Text(
                        continueRec.reason,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        continueRec.lesson.summaryIntro,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                            Text(
                                continueRec.lesson.categoryTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                        Button(
                            onClick = { onOpenLesson(continueRec.lesson.id, continueStage) },
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(if (continueRec.isInProgress) strings.homeContinueLessonAction else strings.homeStartLessonAction)
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(15.dp))
                        }
                    }
                }
            }
        }

        // Quick Reflection
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(exp.homeQuickReflectTitle.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                }
                Spacer(Modifier.height(4.dp))
                Text(exp.homeQuickReflectSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (!quickReflectionTargetTitle.isNullOrBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (prefs.language == com.example.model.AppLanguage.ID) {
                            "Topik terkait: $quickReflectionTargetTitle"
                        } else {
                            "Linked topic: $quickReflectionTargetTitle"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = quickReflection,
                    onValueChange = {
                        quickReflection = it
                        quickReflectionSavedTitle = null
                    },
                    placeholder = { Text(strings.lessonReflectPlaceholder, style = MaterialTheme.typography.bodySmall) },
                    modifier = Modifier.fillMaxWidth().testTag("quick_reflection_input"),
                    shape = RoundedCornerShape(14.dp),
                    minLines = 2,
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (quickReflectionSavedTitle != null) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = fmt1(exp.homeQuickReflectSavedBadge, quickReflectionSavedTitle!!),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    } else {
                        TextButton(onClick = onOpenProgress) {
                            Text(strings.navProgress)
                        }
                    }
                    Button(
                        enabled = quickReflection.isNotBlank(),
                        onClick = {
                            val targetId = activeMission?.linkedLessonId ?: continueRec?.lesson?.id ?: return@Button
                            val targetTitle = activeMission?.title ?: continueRec?.lesson?.title ?: strings.appName
                            onSaveReflection(targetId, quickReflection)
                            quickReflection = ""
                            quickReflectionSavedTitle = targetTitle
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(strings.lessonSaveReflection)
                    }
                }
            }
        }

        // Decision Lab Spotlight
        if (decisionSpotlight != null) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AccountTree, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.homeDecisionSpotlightTitle.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(decisionSpotlight.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(4.dp))
                    Text(strings.homeDecisionSpotlightSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.tertiaryContainer) {
                            Text(
                                decisionSpotlight.categoryTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                        Button(
                            onClick = { onOpenLesson(decisionSpotlight.id, LessonStage.DECISION_LAB) },
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(strings.homeOpenDecisionLabAction)
                        }
                    }
                }
            }
        }

        // Daily Insight
        if (dailyInsight != null) {
            DailyInsightCard(
                insight = dailyInsight,
                exp = exp,
                onOpenTopic = { onOpenLesson(it, LessonStage.LEARN) },
            )
        }

        // Six Everyday Life Pillars Carousel
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            CuyaSectionHeader(
                title = strings.homeCategoriesTitle,
                subtitle = exp.exploreAreasSubtitle,
                trailing = {
                    TextButton(onClick = { onOpenLearn(null) }) {
                        Text(strings.homeBrowseCatalogAction)
                    }
                },
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                state.categories.forEach { cat ->
                    CuyaCategoryCard(category = cat, compact = true, onClick = { onOpenLearn(cat.id) })
                }
            }
        }

        // Achievements Carousel
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            CuyaSectionHeader(
                title = exp.homeAchievementsTitle,
                trailing = {
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                        Text(
                            text = fmt2(exp.homeAchievementsUnlockedFormat, unlockedCount, achievements.size),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                },
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                achievements.forEach { m ->
                    AchievementBadgeCard(milestone = m, exp = exp)
                }
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}
