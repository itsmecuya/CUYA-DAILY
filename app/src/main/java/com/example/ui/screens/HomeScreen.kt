package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.expansion.ExpansionLabId
import com.example.model.AppLanguage
import com.example.data.CuyaCatalogRepository
import com.example.domain.CURATED_PRACTICAL_EXPERIMENT_SPECS
import com.example.domain.CURATED_PRACTICAL_SCENARIO_SPECS
import com.example.domain.CrossDomainRecommendation
import com.example.domain.HomeReviewSpotlightState
import com.example.domain.PersonalInsight
import com.example.domain.RecommendedLesson
import com.example.domain.computeAchievements
import com.example.domain.computeNextLoopTopics
import com.example.domain.computePersonalInsights
import com.example.domain.computeRank
import com.example.domain.computeRetentionAnalytics
import com.example.domain.computeStreakSummary
import com.example.domain.mergeActivityTimestamps
import com.example.domain.pickDailyInsight
import com.example.domain.pickDailyVisualDiscovery
import com.example.domain.pickDecisionLabSpotlight
import com.example.domain.pickRecommendedLessons
import com.example.domain.selectHomeReviewSpotlight
import com.example.i18n.ExperienceStrings
import com.example.i18n.fmt2
import com.example.i18n.greetingByHour
import com.example.i18n.rankTitle
import com.example.model.ChallengeFocus
import com.example.model.LessonStage
import com.example.model.LessonSummary
import com.example.model.MicroExperimentSpec
import com.example.model.ThinkExerciseSpec
import com.example.model.VisualDiscoveryHighlight
import com.example.ui.CuyaUiState
import com.example.ui.components.DiscoverySection
import com.example.ui.components.GrowthLoopQuickMetrics
import com.example.ui.components.HomeHeader
import com.example.ui.components.PrimaryFocusCard
import com.example.ui.components.SecondaryJourneySection
import com.example.ui.components.SecondaryNextStep
import com.example.ui.components.TertiaryGrowthSection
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
    onOpenReview: (String) -> Unit = {},
    onOpenKnowledgeMap: (String?, String?) -> Unit = { _, _ -> },
    onOpenDecisionSimulator: ((String?, String?) -> Unit)? = null,
    onOpenExpansionHub: () -> Unit = {},
    onOpenExpansionLab: (ExpansionLabId) -> Unit = {},
) {
    val lang = state.preferences.language
    val experiments = remember(lang) { catalog.microExperiments(lang) }
    val thinks = remember(lang) { catalog.thinkExercises(lang) }
    val discoveries = remember(lang) { catalog.visualDiscoveries(lang) }

    HomeScreenContent(
        state = state,
        experiments = experiments,
        thinks = thinks,
        discoveries = discoveries,
        onOpenLesson = onOpenLesson,
        onOpenLearn = onOpenLearn,
        onOpenChallenge = onOpenChallenge,
        onOpenBookmarks = onOpenBookmarks,
        onOpenSettings = onOpenSettings,
        onOpenProgress = onOpenProgress,
        onSaveReflection = onSaveReflection,
        onOpenReview = onOpenReview,
        onOpenKnowledgeMap = onOpenKnowledgeMap,
        onOpenDecisionSimulator = onOpenDecisionSimulator,
        onOpenExpansionHub = onOpenExpansionHub,
        onOpenExpansionLab = onOpenExpansionLab,
    )
}

@Composable
fun HomeScreenContent(
    state: CuyaUiState,
    experiments: List<MicroExperimentSpec>,
    thinks: List<ThinkExerciseSpec>,
    discoveries: List<VisualDiscoveryHighlight>,
    onOpenLesson: (String, LessonStage) -> Unit,
    onOpenLearn: (String?) -> Unit,
    onOpenChallenge: (ChallengeFocus) -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenProgress: () -> Unit,
    onSaveReflection: (String, String) -> Unit,
    nowMsOverride: Long? = null,
    hourOverride: Int? = null,
    onOpenReview: (String) -> Unit = {},
    onOpenKnowledgeMap: (String?, String?) -> Unit = { _, _ -> },
    onOpenDecisionSimulator: ((String?, String?) -> Unit)? = null,
    onOpenExpansionHub: () -> Unit = {},
    onOpenExpansionLab: (ExpansionLabId) -> Unit = {},
) {
    val strings = state.strings
    val exp = state.exp
    val prefs = state.preferences

    val nowMs = remember(nowMsOverride) { nowMsOverride ?: System.currentTimeMillis() }
    val hour = remember(hourOverride) { hourOverride ?: Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }

    val completedGrowthIds = remember(prefs.growthActionLogs) {
        prefs.growthActionLogs.map { it.actionId }.toSet()
    }
    val mergedTimestamps = remember(state.activityTimestamps, prefs.growthActionLogs) {
        mergeActivityTimestamps(state.activityTimestamps, prefs.growthActionLogs)
    }
    val streak = remember(mergedTimestamps, prefs.language, nowMs) {
        computeStreakSummary(mergedTimestamps, prefs.language, nowMs)
    }
    val achievements = remember(state.lessons, streak) {
        computeAchievements(state.lessons, streak)
    }
    val rank = remember(state.completedLessonCount, state.lessons.size) {
        computeRank(state.completedLessonCount, state.lessons.size)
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
    val practicalActivityCount = remember(state.activity) {
        state.activity.decisionSimulations.size +
            state.activity.actionExperiments.size +
            state.activity.reviewHistory.size
    }

    // Unified Recommendation Engine (single source of truth)
    val recommendations = remember(state.lessons, prefs.focusCategoryIds, prefs.language, startedLessonIds) {
        pickRecommendedLessons(
            lessons = state.lessons,
            focusCategoryIds = prefs.focusCategoryIds,
            language = prefs.language,
            limit = 3,
            startedLessonIds = startedLessonIds,
        )
    }
    val primaryRec = recommendations.firstOrNull()
    val secondaryRec = recommendations.getOrNull(1)

    val decisionSpotlight = remember(state.lessons, primaryRec) {
        pickDecisionLabSpotlight(state.lessons, excludeLessonId = primaryRec?.lesson?.id)
    }
    val nextLoopTopics = remember(primaryRec, state.lessons) {
        if (primaryRec != null) {
            computeNextLoopTopics(
                currentLessonId = primaryRec.lesson.id,
                currentCategoryId = primaryRec.lesson.categoryId,
                allLessons = state.lessons,
                limit = 2,
            )
        } else {
            emptyList()
        }
    }

    val nextStep = remember(primaryRec, secondaryRec, nextLoopTopics, prefs.focusCategoryIds, exp, state.crossDomainRecommendations) {
        resolveHomeNextStep(
            primaryRec = primaryRec,
            secondaryRec = secondaryRec,
            nextLoopTopics = nextLoopTopics,
            focusCategoryIds = prefs.focusCategoryIds,
            exp = exp,
            crossDomainRecommendations = state.crossDomainRecommendations,
        )
    }

    val retentionAnalytics = remember(
        state.lessons,
        state.activity,
        prefs.growthActionLogs,
        prefs.focusCategoryIds,
        nowMs,
        nowMsOverride,
    ) {
        if (nowMsOverride == null && state.lessons.size == state.retentionAnalytics.totalTopics) {
            state.retentionAnalytics
        } else {
            computeRetentionAnalytics(
                lessons = state.lessons,
                activity = state.activity,
                growthLogs = prefs.growthActionLogs,
                focusCategoryIds = prefs.focusCategoryIds,
                nowEpochMs = nowMs,
            )
        }
    }

    val reviewSpotlight = remember(retentionAnalytics, primaryRec, nextStep) {
        selectHomeReviewSpotlight(
            analytics = retentionAnalytics,
            excludeLessonIds = setOfNotNull(primaryRec?.lesson?.id, nextStep?.lesson?.id),
        )
    }

    val loopMetrics = remember(state.lessons, thinks, experiments, completedGrowthIds, decisionSpotlight) {
        GrowthLoopQuickMetrics(
            totalTopicsCount = state.lessons.size,
            pendingThinkCount = thinks.count { it.id !in completedGrowthIds },
            pendingDecisionCount = state.lessons.count { !it.isDecisionLabCompleted },
            pendingDoCount = experiments.count { it.id !in completedGrowthIds },
            decisionSpotlight = decisionSpotlight,
        )
    }

    val topDueReview = remember(retentionAnalytics) {
        retentionAnalytics.prioritizedQueue.firstOrNull { it.isDueForReview }
    }

    val personalInsights = remember(
        state.categories,
        state.lessons,
        prefs.growthActionLogs,
        streak,
        state.savedReflections.size,
        prefs.language,
        mergedTimestamps,
        nowMs,
        retentionAnalytics,
        startedLessonIds,
        practicalActivityCount,
    ) {
        computePersonalInsights(
            categories = state.categories,
            lessons = state.lessons,
            growthLogs = prefs.growthActionLogs,
            streakSummary = streak,
            reflectionsCount = state.savedReflections.size,
            language = prefs.language,
            activityTimestampsEpochMs = mergedTimestamps,
            nowEpochMs = nowMs,
            dueReviewCount = retentionAnalytics.dueReviewsCount,
            weakReviewCount = retentionAnalytics.weakTopicsCount,
            dueReviewTopicId = topDueReview?.lesson?.id,
            dueReviewTopicTitle = topDueReview?.lesson?.title,
            startedLessonIds = startedLessonIds,
            practicalActivityCount = practicalActivityCount,
        )
    }

    // Avoid duplicating Primary, Secondary Next Step, or Review Spotlight lessons inside Tertiary's insight
    val homeInsight = remember(personalInsights, primaryRec, nextStep, reviewSpotlight) {
        selectHomePersonalInsight(
            insights = personalInsights,
            primaryLessonId = primaryRec?.lesson?.id,
            additionalExcludeIds = setOfNotNull(
                nextStep?.lesson?.id,
                (reviewSpotlight as? HomeReviewSpotlightState.DueReady)?.topItem?.lesson?.id,
            ),
        )
    }

    val dailyDiscovery = remember(discoveries, nowMs) { pickDailyVisualDiscovery(discoveries, nowMs) }
    val dailyInsight = remember(state.dailyInsights, nowMs) { pickDailyInsight(state.dailyInsights, nowMs) }

    val unlockedCount = achievements.count { it.isUnlocked }
    val greeting = greetingByHour(exp, hour, prefs.learnerName)
    val rankLabel = fmt2(exp.progressRankFormat, rank.level, rankTitle(exp, rank.level))

    var reflectExpanded by rememberSaveable { mutableStateOf(false) }
    var quickReflection by rememberSaveable { mutableStateOf("") }
    var savedTopicTitle by rememberSaveable { mutableStateOf<String?>(null) }
    var moreExpanded by rememberSaveable { mutableStateOf(false) }
    var sparkRevealed by rememberSaveable(dailyDiscovery?.id, dailyInsight?.lessonId) {
        mutableStateOf(false)
    }

    LaunchedEffect(primaryRec?.lesson?.id) {
        savedTopicTitle = null
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isMedium = maxWidth >= 600.dp
        val isExpandedTwoColumn = maxWidth >= 720.dp
        val horizontalPadding = if (isMedium) 24.dp else 16.dp
        val verticalSpacing = if (isMedium) 22.dp else 20.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = horizontalPadding, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(verticalSpacing),
        ) {
            HomeHeader(
                greeting = greeting,
                rankLabel = rankLabel,
                dailyGoalMinutes = prefs.dailyGoalMinutes,
                bookmarkCount = state.bookmarkCount,
                strings = strings,
                exp = exp,
                onOpenBookmarks = onOpenBookmarks,
                onOpenSettings = onOpenSettings,
            )

            // TIER 1 — PRIMARY: Today's single focus
            PrimaryFocusCard(
                recommendation = primaryRec,
                completedCount = state.completedLessonCount,
                totalCount = state.lessons.size,
                strings = strings,
                exp = exp,
                isWideLayout = isMedium,
                onOpenLesson = onOpenLesson,
                onOpenExplore = { onOpenLearn(null) },
            )

            if (isExpandedTwoColumn) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    // TIER 2 — SECONDARY: Continue journey & Growth Loop
                    SecondaryJourneySection(
                        nextStep = nextStep,
                        loopMetrics = loopMetrics,
                        strings = strings,
                        exp = exp,
                        isFourColumnLoop = false,
                        onOpenLesson = onOpenLesson,
                        onOpenLearn = onOpenLearn,
                        onOpenChallenge = onOpenChallenge,
                        modifier = Modifier.weight(1.05f),
                        reviewSpotlight = reviewSpotlight,
                        onOpenReview = onOpenReview,
                    )

                    // TIER 3 — TERTIARY: Compact Growth Summary, Insight & Reflection
                    TertiaryGrowthSection(
                        streak = streak,
                        completedLessons = state.completedLessonCount,
                        totalLessons = state.lessons.size,
                        unlockedBadges = unlockedCount,
                        totalBadges = achievements.size,
                        insight = homeInsight,
                        reflectionTargetLesson = primaryRec?.lesson,
                        language = prefs.language,
                        strings = strings,
                        exp = exp,
                        reflectExpanded = reflectExpanded,
                        onToggleReflect = { reflectExpanded = !reflectExpanded },
                        quickReflection = quickReflection,
                        onQuickReflectionChange = { quickReflection = it },
                        savedTopicTitle = savedTopicTitle,
                        onSavedTopicTitleChange = { savedTopicTitle = it },
                        onOpenProgress = onOpenProgress,
                        onOpenLesson = onOpenLesson,
                        onOpenCategory = { catId -> onOpenLearn(catId) },
                        onSaveReflection = onSaveReflection,
                        modifier = Modifier.weight(0.95f),
                    )
                }

                // TIER 4 — DISCOVERY: Merged Spark + Progressive Disclosure (side-by-side on wide screens)
                DiscoverySection(
                    dailyDiscovery = dailyDiscovery,
                    dailyInsight = dailyInsight,
                    categories = state.categories,
                    focusCategoryIds = prefs.focusCategoryIds,
                    unlockedBadges = unlockedCount,
                    totalBadges = achievements.size,
                    strings = strings,
                    exp = exp,
                    isWideLayout = true,
                    moreExpanded = moreExpanded,
                    onToggleMore = { moreExpanded = !moreExpanded },
                    sparkRevealed = sparkRevealed,
                    onToggleSparkReveal = { sparkRevealed = !sparkRevealed },
                    onOpenLesson = onOpenLesson,
                    onOpenLearn = onOpenLearn,
                    onOpenProgress = onOpenProgress,
                    totalConnectionsCount = state.knowledgeGraph.totalConnectionsCount,
                    onOpenKnowledgeMap = onOpenKnowledgeMap,
                    practicalScenariosCount = CURATED_PRACTICAL_SCENARIO_SPECS.size,
                    practicalExperimentsCount = CURATED_PRACTICAL_EXPERIMENT_SPECS.size,
                    onOpenDecisionSimulator = onOpenDecisionSimulator,
                )
            } else {
                // TIER 2 — SECONDARY
                SecondaryJourneySection(
                    nextStep = nextStep,
                    loopMetrics = loopMetrics,
                    strings = strings,
                    exp = exp,
                    isFourColumnLoop = false,
                    onOpenLesson = onOpenLesson,
                    onOpenLearn = onOpenLearn,
                    onOpenChallenge = onOpenChallenge,
                    reviewSpotlight = reviewSpotlight,
                    onOpenReview = onOpenReview,
                )

                // TIER 3 — TERTIARY
                TertiaryGrowthSection(
                    streak = streak,
                    completedLessons = state.completedLessonCount,
                    totalLessons = state.lessons.size,
                    unlockedBadges = unlockedCount,
                    totalBadges = achievements.size,
                    insight = homeInsight,
                    reflectionTargetLesson = primaryRec?.lesson,
                    language = prefs.language,
                    strings = strings,
                    exp = exp,
                    reflectExpanded = reflectExpanded,
                    onToggleReflect = { reflectExpanded = !reflectExpanded },
                    quickReflection = quickReflection,
                    onQuickReflectionChange = { quickReflection = it },
                    savedTopicTitle = savedTopicTitle,
                    onSavedTopicTitleChange = { savedTopicTitle = it },
                    onOpenProgress = onOpenProgress,
                    onOpenLesson = onOpenLesson,
                    onOpenCategory = { catId -> onOpenLearn(catId) },
                    onSaveReflection = onSaveReflection,
                )

                // TIER 4 — DISCOVERY
                DiscoverySection(
                    dailyDiscovery = dailyDiscovery,
                    dailyInsight = dailyInsight,
                    categories = state.categories,
                    focusCategoryIds = prefs.focusCategoryIds,
                    unlockedBadges = unlockedCount,
                    totalBadges = achievements.size,
                    strings = strings,
                    exp = exp,
                    isWideLayout = false,
                    moreExpanded = moreExpanded,
                    onToggleMore = { moreExpanded = !moreExpanded },
                    sparkRevealed = sparkRevealed,
                    onToggleSparkReveal = { sparkRevealed = !sparkRevealed },
                    onOpenLesson = onOpenLesson,
                    onOpenLearn = onOpenLearn,
                    onOpenProgress = onOpenProgress,
                    totalConnectionsCount = state.knowledgeGraph.totalConnectionsCount,
                    onOpenKnowledgeMap = onOpenKnowledgeMap,
                    practicalScenariosCount = CURATED_PRACTICAL_SCENARIO_SPECS.size,
                    practicalExperimentsCount = CURATED_PRACTICAL_EXPERIMENT_SPECS.size,
                    onOpenDecisionSimulator = onOpenDecisionSimulator,
                )
            }

            val isId = prefs.language == AppLanguage.ID
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_expansion_hub_card"),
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
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = if (isId) "Studio & Lab Ekspansi CUYA (38 Lab)" else "CUYA Expansion Studios (38 Labs)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Text(
                        text = if (isId) {
                            "Akses Dewan Ahli, Simulator Hidup 9-Domain, Jurnal Kalibrasi Brier, Skill Forge, & Vault Pengetahuan."
                        } else {
                            "Explore Expert Council, 9-Domain Life Simulator, Brier Calibration Journal, Skill Forge, & Knowledge Vault."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = { onOpenExpansionLab(ExpansionLabId.LIFE_SIMULATOR) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        ) {
                            Text(if (isId) "Simulator 9-Domain" else "9-Domain Sim", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { onOpenExpansionLab(ExpansionLabId.DECISION_CALIBRATION_JOURNAL) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        ) {
                            Text(if (isId) "Kalibrasi Brier" else "Calibration", maxLines = 1)
                        }
                    }
                    Button(
                        onClick = onOpenExpansionHub,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("open_expansion_hub_button"),
                    ) {
                        Text(if (isId) "Buka Semua 38 Studio" else "Open All 38 Studios")
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

internal fun resolveHomeNextStep(
    primaryRec: RecommendedLesson?,
    secondaryRec: RecommendedLesson?,
    nextLoopTopics: List<LessonSummary>,
    focusCategoryIds: List<String>,
    exp: ExperienceStrings,
    crossDomainRecommendations: List<CrossDomainRecommendation> = emptyList(),
): SecondaryNextStep? {
    if (primaryRec == null) return null
    val primaryId = primaryRec.lesson.id
    val primaryCategoryId = primaryRec.lesson.categoryId

    if (secondaryRec != null && secondaryRec.lesson.id != primaryId && secondaryRec.isInProgress) {
        return SecondaryNextStep(
            lesson = secondaryRec.lesson,
            reason = secondaryRec.reason,
            targetStage = secondaryRec.targetStage,
        )
    }

    val crossDomainBridge = crossDomainRecommendations.firstOrNull {
        it.lesson.id != primaryId &&
            it.lesson.categoryId != primaryCategoryId &&
            !it.lesson.isCompleted
    }
    if (crossDomainBridge != null) {
        return SecondaryNextStep(
            lesson = crossDomainBridge.lesson,
            reason = crossDomainBridge.reason,
            targetStage = crossDomainBridge.targetStage,
        )
    }

    val crossAreaTopic = nextLoopTopics.firstOrNull {
        it.id != primaryId && !it.isCompleted && it.categoryId != primaryCategoryId
    }
    if (crossAreaTopic != null) {
        val reason = if (crossAreaTopic.categoryId in focusCategoryIds) {
            exp.homeSecondaryCrossAreaFocusReason
        } else {
            exp.homeSecondaryCrossAreaReason
        }
        return SecondaryNextStep(
            lesson = crossAreaTopic,
            reason = reason,
            targetStage = LessonStage.LEARN,
        )
    }

    if (secondaryRec != null && secondaryRec.lesson.id != primaryId) {
        return SecondaryNextStep(
            lesson = secondaryRec.lesson,
            reason = secondaryRec.reason,
            targetStage = secondaryRec.targetStage,
        )
    }

    val fallback = nextLoopTopics.firstOrNull { it.id != primaryId } ?: return null
    return SecondaryNextStep(
        lesson = fallback,
        reason = if (fallback.isCompleted) exp.homeSecondaryCrossAreaReviewReason else exp.homeSecondaryCrossAreaReason,
        targetStage = LessonStage.LEARN,
    )
}

internal fun selectHomePersonalInsight(
    insights: List<PersonalInsight>,
    primaryLessonId: String?,
    additionalExcludeIds: Set<String> = emptySet(),
): PersonalInsight? {
    if (insights.isEmpty()) return null
    val allExcluded = additionalExcludeIds + listOfNotNull(primaryLessonId)
    return insights.firstOrNull { it.targetLessonId == null || it.targetLessonId !in allExcluded }
        ?: insights.firstOrNull { it.targetLessonId == null || it.targetLessonId != primaryLessonId }
        ?: insights.firstOrNull()
}
