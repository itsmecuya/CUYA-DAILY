package com.cuya.daily.feature.home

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
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuya.daily.core.model.GrowthPillar
import com.cuya.daily.core.model.MissionTargetAction
import com.cuya.daily.core.ui.components.AchievementBadgeCard
import com.cuya.daily.core.ui.components.CuyaCategoryCard
import com.cuya.daily.core.ui.components.CuyaEmptyState
import com.cuya.daily.core.ui.components.CuyaErrorState
import com.cuya.daily.core.ui.components.CuyaFilterChip
import com.cuya.daily.core.ui.components.CuyaLoadingState
import com.cuya.daily.core.ui.components.CuyaSectionHeader
import com.cuya.daily.core.ui.components.CuyaTonalActionButton
import com.cuya.daily.core.ui.components.DailyInsightCard
import com.cuya.daily.core.ui.components.DailyMissionHeroSurface
import com.cuya.daily.core.ui.components.FivePillarsExplorerRow
import com.cuya.daily.core.ui.components.InteractiveVisualDiscoveryCard
import com.cuya.daily.core.ui.components.StreakIndicatorCard
import com.cuya.daily.core.ui.strings.LocalAppStrings
import com.cuya.daily.core.ui.strings.LocalExperienceStrings
import com.cuya.daily.core.ui.theme.CuyaSpacing
import com.cuya.daily.core.ui.theme.LocalIsDarkTheme
import com.cuya.daily.core.ui.theme.categoryVisualPalette
import com.cuya.daily.feature.lesson.LessonStage

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenLesson: (String) -> Unit,
    onOpenDecisionLab: (String) -> Unit,
    onOpenCategory: (String) -> Unit,
    onOpenLearn: () -> Unit,
    onOpenChallenge: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenLessonStage: (String, LessonStage) -> Unit = { lessonId, stage ->
        if (stage == LessonStage.DECISION_LAB) {
            onOpenDecisionLab(lessonId)
        } else {
            onOpenLesson(lessonId)
        }
    },
    onOpenProgress: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreenContent(
        uiState = uiState,
        onOpenLesson = onOpenLesson,
        onOpenDecisionLab = onOpenDecisionLab,
        onOpenCategory = onOpenCategory,
        onOpenLearn = onOpenLearn,
        onOpenChallenge = onOpenChallenge,
        onOpenBookmarks = onOpenBookmarks,
        onOpenSettings = onOpenSettings,
        onToggleBookmark = viewModel::toggleBookmark,
        onRetry = viewModel::retry,
        onOpenLessonStage = onOpenLessonStage,
        onOpenProgress = onOpenProgress,
        modifier = modifier
    )
}

@Composable
internal fun HomeScreenContent(
    uiState: HomeUiState,
    onOpenLesson: (String) -> Unit,
    onOpenDecisionLab: (String) -> Unit,
    onOpenCategory: (String) -> Unit,
    onOpenLearn: () -> Unit,
    onOpenChallenge: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleBookmark: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenLessonStage: (String, LessonStage) -> Unit = { lessonId, stage ->
        if (stage == LessonStage.DECISION_LAB) {
            onOpenDecisionLab(lessonId)
        } else {
            onOpenLesson(lessonId)
        }
    },
    onOpenProgress: () -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val exp = LocalExperienceStrings.current
    val isDark = LocalIsDarkTheme.current

    when (val state = uiState) {
        HomeUiState.Loading -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(CuyaSpacing.Default),
                verticalArrangement = Arrangement.Center
            ) {
                CuyaLoadingState()
            }
        }

        HomeUiState.Empty -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(CuyaSpacing.Default),
                verticalArrangement = Arrangement.Center
            ) {
                CuyaEmptyState(
                    title = strings.learnEmptyCatalogTitle,
                    subtitle = strings.learnEmptyCatalogSubtitle,
                    actionLabel = strings.retryLabel,
                    onAction = onRetry
                )
            }
        }

        is HomeUiState.Error -> {
            Column(
                modifier = modifier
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

        is HomeUiState.Success -> {
            val defaultPillarName = state.primaryMission?.pillar?.name ?: GrowthPillar.DO.name
            var selectedMissionPillarName by rememberSaveable(defaultPillarName) {
                mutableStateOf(defaultPillarName)
            }
            val activeMission = state.dailyMissions.firstOrNull {
                it.pillar.name == selectedMissionPillarName
            } ?: state.primaryMission

            val missionLesson = state.recommendedLesson
            val heroBadge = activeMission?.let {
                "${exp.heroMissionBadge} • ${exp.pillarTitle(it.pillar)}"
            } ?: if (state.isMissionInProgress) exp.heroContinueBadge else exp.heroMissionBadge
            val heroTitle = activeMission?.title ?: missionLesson.title
            val heroSubtitle = activeMission?.let {
                "${it.categoryTitle} — ${it.purpose}"
            } ?: "${missionLesson.categoryTitle} — ${missionLesson.summaryIntro}"
            val heroMinutes = activeMission?.estimatedMinutes ?: missionLesson.estimatedMinutes
            val heroCta = activeMission?.ctaLabel ?: if (state.isMissionInProgress || missionLesson.isCompleted) {
                strings.homeContinueLessonAction
            } else {
                strings.homeStartLessonAction
            }

            val rankTitle = exp.rankTitle(state.learnerRank.level)
            val unlockedBadges = state.achievements.count { it.isUnlocked }

            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    vertical = CuyaSpacing.Default
                ),
                verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Large)
            ) {
                item(key = "header") {
                    Column(
                        modifier = Modifier.padding(horizontal = CuyaSpacing.Default),
                        verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = exp.platformPositioningBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = exp.greetingByHour(state.hourOfDay, state.learnerName),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.semantics { heading() }
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${exp.supportingTagline} • ${
                                        exp.progressRankFormat
                                            .replace("%1\$d", state.learnerRank.level.toString())
                                            .replace("%2\$s", rankTitle)
                                    }",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = onOpenBookmarks,
                                modifier = Modifier
                                    .sizeIn(
                                        minWidth = CuyaSpacing.MinTouchTarget,
                                        minHeight = CuyaSpacing.MinTouchTarget
                                    )
                                    .testTag("home_bookmarks_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.BookmarkBorder,
                                    contentDescription = strings.homeBookmarksCd,
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            IconButton(
                                onClick = onOpenSettings,
                                modifier = Modifier
                                    .sizeIn(
                                        minWidth = CuyaSpacing.MinTouchTarget,
                                        minHeight = CuyaSpacing.MinTouchTarget
                                    )
                                    .testTag("home_settings_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Settings,
                                    contentDescription = strings.homeSettingsCd,
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }

                        if (state.isOfflineCoreActive) {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CloudOff,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "${strings.offlineBadgeTitle} • ${exp.homeTodayCountFormat.replace("%d", state.streakSummary.todayActivityCount.toString())} • ${strings.formatBookmarksCount(state.bookmarkCount)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "daily_mission_hero") {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
                    ) {
                        DailyMissionHeroSurface(
                            badgeLabel = heroBadge,
                            goalLabel = exp.heroDailyTargetFormat.replace("%d", state.dailyGoalMinutes.toString()),
                            title = heroTitle,
                            subtitle = heroSubtitle,
                            estimatedMinutesLabel = strings.formatMinutes(heroMinutes),
                            progressRatio = state.overallProgressRatio,
                            progressSummaryLabel = strings.formatProgressSummary(
                                state.completedLessonCount,
                                state.totalLessonCount
                            ),
                            ctaLabel = heroCta,
                            onPrimaryAction = {
                                when (activeMission?.targetAction) {
                                    MissionTargetAction.OPEN_THINK_CHALLENGE -> onOpenChallenge()
                                    MissionTargetAction.OPEN_DECISION_LAB ->
                                        onOpenLessonStage(activeMission.linkedLessonId, LessonStage.DECISION_LAB)
                                    MissionTargetAction.OPEN_REFLECTION ->
                                        onOpenLessonStage(activeMission.linkedLessonId, LessonStage.REFLECT)
                                    MissionTargetAction.OPEN_DISCOVERY,
                                    MissionTargetAction.OPEN_MICRO_EXPERIMENT ->
                                        onOpenLessonStage(activeMission.linkedLessonId, LessonStage.LEARN)
                                    null -> onOpenLesson(missionLesson.id)
                                }
                            },
                            modifier = Modifier
                                .padding(horizontal = CuyaSpacing.Default)
                                .testTag("home_daily_mission_hero")
                        )

                        if (state.dailyMissions.size > 1) {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = CuyaSpacing.Default),
                                horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
                            ) {
                                items(
                                    items = state.dailyMissions,
                                    key = { "mission_mode_${it.pillar.name}" }
                                ) { mission ->
                                    CuyaFilterChip(
                                        selected = activeMission?.pillar == mission.pillar,
                                        label = exp.pillarTitle(mission.pillar),
                                        onClick = { selectedMissionPillarName = mission.pillar.name }
                                    )
                                }
                            }
                        }
                    }
                }

                state.dailyVisualDiscovery?.let { discovery ->
                    item(key = "visual_discovery") {
                        Column(
                            modifier = Modifier.padding(horizontal = CuyaSpacing.Default),
                            verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
                        ) {
                            CuyaSectionHeader(
                                title = exp.homeVisualDiscoveryTitle,
                                subtitle = strings.tagline
                            )
                            InteractiveVisualDiscoveryCard(
                                discovery = discovery,
                                onOpenTopic = { onOpenLesson(discovery.lessonId) }
                            )
                        }
                    }
                }

                item(key = "daily_journey_streak") {
                    Column(
                        modifier = Modifier.padding(horizontal = CuyaSpacing.Default),
                        verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
                    ) {
                        CuyaSectionHeader(
                            title = exp.homeDailyJourneyTitle,
                            subtitle = exp.homeTodayCountFormat.replace(
                                "%d",
                                state.streakSummary.todayActivityCount.toString()
                            )
                        )
                        StreakIndicatorCard(streak = state.streakSummary)
                    }
                }

                item(key = "five_pillars_explorer") {
                    Column(verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)) {
                        CuyaSectionHeader(
                            title = exp.homePillarsTitle,
                            subtitle = exp.homePillarsSubtitle,
                            modifier = Modifier.padding(horizontal = CuyaSpacing.Default)
                        )
                        FivePillarsExplorerRow(
                            onSelectPillar = { pillar ->
                                when (pillar) {
                                    GrowthPillar.DISCOVER -> onOpenLearn()
                                    GrowthPillar.THINK,
                                    GrowthPillar.DO -> onOpenChallenge()
                                    GrowthPillar.DECIDE -> {
                                        val targetId = state.decisionLabSpotlight?.id ?: missionLesson.id
                                        onOpenDecisionLab(targetId)
                                    }
                                    GrowthPillar.GROW -> onOpenProgress()
                                }
                            }
                        )
                    }
                }

                state.decisionLabSpotlight?.let { spotlight ->
                    item(key = "featured_experience") {
                        val spotlightPalette = categoryVisualPalette(spotlight.categoryId, isDark)
                        Column(
                            modifier = Modifier.padding(horizontal = CuyaSpacing.Default),
                            verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
                        ) {
                            CuyaSectionHeader(
                                title = exp.homeFeaturedExperienceTitle,
                                subtitle = strings.homeDecisionSpotlightTitle
                            )
                            Surface(
                                onClick = { onOpenDecisionLab(spotlight.id) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home_featured_decision_card"),
                                shape = MaterialTheme.shapes.large,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, spotlightPalette.accent.copy(alpha = 0.34f))
                            ) {
                                Column(modifier = Modifier.padding(CuyaSpacing.Default)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            shape = MaterialTheme.shapes.small,
                                            color = spotlightPalette.container
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Psychology,
                                                contentDescription = null,
                                                tint = spotlightPalette.onContainer,
                                                modifier = Modifier
                                                    .padding(CuyaSpacing.Small)
                                                    .size(22.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(CuyaSpacing.Medium))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = strings.decisionLabBadge,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = spotlightPalette.accent
                                            )
                                            Text(
                                                text = spotlight.categoryTitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(CuyaSpacing.Small))
                                    Text(
                                        text = spotlight.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(CuyaSpacing.ExtraSmall))
                                    Text(
                                        text = strings.homeDecisionSpotlightSubtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(CuyaSpacing.Medium))
                                    CuyaTonalActionButton(
                                        text = strings.homeOpenDecisionLabAction,
                                        onClick = { onOpenDecisionLab(spotlight.id) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }

                state.dailyInsight?.let { insight ->
                    item(key = "daily_insight") {
                        DailyInsightCard(
                            insight = insight,
                            onOpenLesson = { onOpenLesson(insight.lessonId) },
                            modifier = Modifier.padding(horizontal = CuyaSpacing.Default)
                        )
                    }
                }

                if (state.categories.isNotEmpty()) {
                    item(key = "life_areas_carousel") {
                        Column(verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)) {
                            CuyaSectionHeader(
                                title = strings.homeCategoriesTitle,
                                subtitle = strings.learningPrinciple,
                                modifier = Modifier.padding(horizontal = CuyaSpacing.Default)
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = CuyaSpacing.Default),
                                horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
                            ) {
                                items(
                                    items = state.categories,
                                    key = { it.id }
                                ) { category ->
                                    CuyaCategoryCard(
                                        category = category,
                                        onClick = { onOpenCategory(category.id) },
                                        modifier = Modifier.width(248.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (state.achievements.isNotEmpty()) {
                    item(key = "achievements_strip") {
                        Column(verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)) {
                            CuyaSectionHeader(
                                title = exp.homeAchievementsTitle,
                                subtitle = exp.homeAchievementsUnlockedFormat
                                    .replace("%1\$d", unlockedBadges.toString())
                                    .replace("%2\$d", state.achievements.size.toString()),
                                modifier = Modifier.padding(horizontal = CuyaSpacing.Default)
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = CuyaSpacing.Default),
                                horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
                            ) {
                                items(
                                    items = state.achievements,
                                    key = { it.id.name }
                                ) { milestone ->
                                    AchievementBadgeCard(
                                        milestone = milestone,
                                        compact = true,
                                        modifier = Modifier.width(196.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "quick_nav") {
                    Column(
                        modifier = Modifier.padding(horizontal = CuyaSpacing.Default),
                        verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
                    ) {
                        CuyaSectionHeader(title = strings.homeQuickNavTitle)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
                        ) {
                            QuickNavButton(
                                icon = Icons.Outlined.Explore,
                                label = strings.homeBrowseCatalogAction,
                                onClick = onOpenLearn,
                                modifier = Modifier.weight(1f)
                            )
                            QuickNavButton(
                                icon = Icons.Outlined.Psychology,
                                label = strings.homeOpenChallengesAction,
                                onClick = onOpenChallenge,
                                modifier = Modifier.weight(1f)
                            )
                            QuickNavButton(
                                icon = Icons.Outlined.TrendingUp,
                                label = strings.navProgress,
                                onClick = onOpenProgress,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickNavButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 68.dp),
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(horizontal = CuyaSpacing.Small, vertical = CuyaSpacing.Small)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
