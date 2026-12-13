package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CuyaCatalogRepository
import com.example.domain.CURATED_PRACTICAL_EXPERIMENT_SPECS
import com.example.domain.TopicReviewAssessment
import com.example.domain.TopicReviewStatus
import com.example.domain.localDayKey
import com.example.domain.pickRecommendedLessons
import com.example.i18n.ExperienceStrings
import com.example.i18n.fmt1
import com.example.i18n.fmt2
import com.example.i18n.relationshipTypeLabel
import com.example.model.LessonStage
import com.example.model.MasteryStage
import com.example.ui.CuyaUiState
import com.example.ui.components.CategoryVisualEmblem
import com.example.ui.components.CuyaCategoryCard
import com.example.connectivity.ConnectivityState
import com.example.knowledge.OpenKnowledgeRepository
import com.example.ui.components.CuyaLessonCard
import com.example.ui.components.CuyaSectionHeader
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InteractiveVisualDiscoveryCard
import com.example.ui.components.OpenKnowledgeExplorerCard
import com.example.ui.theme.LocalCuyaColors
import com.example.ui.theme.categoryVisualPalette
import kotlin.math.max

@Composable
fun LearnScreen(
    state: CuyaUiState,
    catalog: CuyaCatalogRepository,
    openKnowledgeRepository: OpenKnowledgeRepository,
    connectivity: ConnectivityState,
    selectedCategoryId: String?,
    onSelectCategory: (String?) -> Unit,
    onOpenLesson: (String, LessonStage) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenReview: (String) -> Unit = {},
    onOpenKnowledgeMap: (String?, String?) -> Unit = { _, _ -> },
) {
    val strings = state.strings
    val exp = state.exp
    val prefs = state.preferences

    var searchQuery by rememberSaveable { mutableStateOf("") }
    val discoveries = remember(prefs.language) { catalog.visualDiscoveries(prefs.language) }
    var deckIndex by rememberSaveable(discoveries.size) {
        mutableIntStateOf(if (discoveries.isNotEmpty()) max(0, localDayKey(System.currentTimeMillis())) % discoveries.size else 0)
    }

    val normalizedQuery = searchQuery.trim().lowercase()
    val filteredLessons = remember(state.lessons, selectedCategoryId, normalizedQuery) {
        state.lessons.filter { lesson ->
            if (selectedCategoryId != null && lesson.categoryId != selectedCategoryId) return@filter false
            if (normalizedQuery.isEmpty()) return@filter true
            lesson.title.lowercase().contains(normalizedQuery) ||
                lesson.summaryIntro.lowercase().contains(normalizedQuery) ||
                lesson.categoryTitle.lowercase().contains(normalizedQuery)
        }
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

    val recommendedLessons = remember(state.lessons, prefs.focusCategoryIds, prefs.language, startedLessonIds) {
        pickRecommendedLessons(
            lessons = state.lessons,
            focusCategoryIds = prefs.focusCategoryIds,
            language = prefs.language,
            limit = 2,
            startedLessonIds = startedLessonIds,
        )
    }

    val isUnfiltered = normalizedQuery.isEmpty() && selectedCategoryId == null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column {
            Text(strings.learnTitle, style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(2.dp))
            Text(
                fmt1(strings.learnLessonsCountFormat, filteredLessons.size),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "${exp.exploreFormatMapBadge} · ${exp.exploreFormatCompareBadge} · ${exp.exploreFormatExperimentBadge}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        // Search
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text(strings.learnSearchPlaceholder, style = MaterialTheme.typography.bodySmall) },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Outlined.Close, contentDescription = strings.learnClearSearchCd)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth().testTag("learn_search_input"),
        )

        // Category Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChipPill(
                label = strings.learnAllCategories,
                selected = selectedCategoryId == null,
                onClick = { onSelectCategory(null) },
            )
            state.categories.forEach { cat ->
                val active = selectedCategoryId == cat.id
                FilterChipPill(
                    label = cat.title,
                    selected = active,
                    onClick = { onSelectCategory(if (active) null else cat.id) },
                )
            }
        }

        if (isUnfiltered) {
            var reviewDueOnly by rememberSaveable { mutableStateOf(false) }
            var showAllReviewItems by rememberSaveable { mutableStateOf(false) }
            val analytics = state.retentionAnalytics
            val visibleQueue = remember(analytics.prioritizedQueue, reviewDueOnly, showAllReviewItems) {
                val filtered = if (reviewDueOnly) {
                    analytics.prioritizedQueue.filter { it.isDueForReview || it.needsReinforcement }
                } else {
                    analytics.prioritizedQueue
                }
                if (showAllReviewItems) filtered else filtered.take(3)
            }
            val totalFilteredCount = remember(analytics.prioritizedQueue, reviewDueOnly) {
                if (reviewDueOnly) {
                    analytics.prioritizedQueue.count { it.isDueForReview || it.needsReinforcement }
                } else {
                    analytics.prioritizedQueue.size
                }
            }

            // 1. Visual Spotlight Deck first for immediate visual curiosity
            if (discoveries.isNotEmpty()) {
                val activeDiscovery = discoveries[deckIndex % discoveries.size]
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CuyaSectionHeader(
                        title = exp.learnFeaturedHeader,
                        trailing = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = fmt2(exp.exploreDeckCounterFormat, (deckIndex % discoveries.size) + 1, discoveries.size),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                IconButton(
                                    onClick = { deckIndex = (deckIndex - 1 + discoveries.size) % discoveries.size },
                                    modifier = Modifier.size(48.dp),
                                ) {
                                    Icon(Icons.Outlined.ChevronLeft, contentDescription = "Previous discovery")
                                }
                                IconButton(
                                    onClick = { deckIndex = (deckIndex + 1) % discoveries.size },
                                    modifier = Modifier.size(48.dp),
                                ) {
                                    Icon(Icons.Outlined.ChevronRight, contentDescription = "Next discovery")
                                }
                            }
                        },
                    )
                    InteractiveVisualDiscoveryCard(
                        discovery = activeDiscovery,
                        exp = exp,
                        onOpenTopic = { onOpenLesson(it, LessonStage.LEARN) },
                    )
                }
            }

            // 2. Visual 6 Life Areas Grid (2 columns with custom motifs & progress)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CuyaSectionHeader(title = exp.learnPillarsHeader, subtitle = exp.exploreAreasSubtitle)
                state.categories.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { cat ->
                            CuyaCategoryCard(
                                category = cat,
                                onClick = { onSelectCategory(cat.id) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }

            // 3. Cross-Domain Smart Recommendations & Knowledge Map Shortcut
            val visibleReviewIds = remember(visibleQueue) {
                visibleQueue.map { it.lesson.id }.toSet()
            }
            val crossDomainRecs = remember(state.crossDomainRecommendations, visibleReviewIds) {
                val distinct = state.crossDomainRecommendations.filter { it.lesson.id !in visibleReviewIds }
                if (distinct.isNotEmpty()) distinct else state.crossDomainRecommendations
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CuyaSectionHeader(
                    title = if (crossDomainRecs.isNotEmpty()) exp.crossDomain.learnCrossDomainTitle else exp.exploreRecommendedHeader,
                    subtitle = if (crossDomainRecs.isNotEmpty()) exp.crossDomain.learnCrossDomainSubtitle else exp.exploreRecommendedSubtitle,
                    trailing = {
                        TextButton(
                            onClick = { onOpenKnowledgeMap(null, selectedCategoryId) },
                            modifier = Modifier.testTag("learn_open_knowledge_map_button"),
                        ) {
                            Icon(Icons.Outlined.Hub, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(exp.crossDomain.homeKnowledgeMapAction, style = MaterialTheme.typography.labelMedium)
                        }
                    },
                )
                if (crossDomainRecs.isNotEmpty()) {
                    crossDomainRecs.take(3).forEach { rec ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            val prefix = rec.relationshipType?.let { "${relationshipTypeLabel(exp, it)} • " }.orEmpty()
                            Text(
                                text = "$prefix${rec.reason}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 4.dp),
                            )
                            CuyaLessonCard(
                                lesson = rec.lesson,
                                strings = strings,
                                exp = exp,
                                onOpen = { onOpenLesson(rec.lesson.id, rec.targetStage) },
                                onToggleBookmark = { onToggleBookmark(rec.lesson.id) },
                            )
                        }
                    }
                } else {
                    recommendedLessons.forEach { rec ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = rec.reason,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 4.dp),
                            )
                            CuyaLessonCard(
                                lesson = rec.lesson,
                                strings = strings,
                                exp = exp,
                                onOpen = { onOpenLesson(rec.lesson.id, rec.targetStage) },
                                onToggleBookmark = { onToggleBookmark(rec.lesson.id) },
                            )
                        }
                    }
                }
            }

            // 4. Retention & Review Queue
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CuyaSectionHeader(
                    title = exp.learnReviewSectionTitle,
                    subtitle = exp.learnReviewSectionSubtitle,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChipPill(
                        label = "${exp.learnReviewFilterAll} (${analytics.prioritizedQueue.size})",
                        selected = !reviewDueOnly,
                        onClick = { reviewDueOnly = false },
                    )
                    FilterChipPill(
                        label = "${exp.learnReviewFilterDueOnly} (${analytics.dueReviewsCount})",
                        selected = reviewDueOnly,
                        onClick = { reviewDueOnly = true },
                    )
                }

                if (visibleQueue.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Outlined.Schedule,
                        title = if (reviewDueOnly && analytics.prioritizedQueue.isNotEmpty()) {
                            exp.homeReviewCaughtUpTitle
                        } else {
                            exp.learnReviewEmptyTitle
                        },
                        subtitle = if (reviewDueOnly && analytics.prioritizedQueue.isNotEmpty()) {
                            analytics.nextScheduledDays?.let { fmt1(exp.homeReviewCaughtUpNextFormat, it) }
                                ?: exp.homeReviewCaughtUpUnscheduled
                        } else {
                            exp.learnReviewEmptySubtitle
                        },
                    )
                } else {
                    visibleQueue.forEach { item ->
                        ReviewQueueItemCard(
                            item = item,
                            exp = exp,
                            onStartReview = { onOpenReview(item.lesson.id) },
                            onFinishLesson = {
                                val nextStage = when {
                                    item.lesson.bestQuizScore == null -> LessonStage.QUIZ
                                    !item.lesson.isDecisionLabCompleted -> LessonStage.DECISION_LAB
                                    else -> LessonStage.REFLECT
                                }
                                onOpenLesson(item.lesson.id, nextStage)
                            },
                        )
                    }
                    if (totalFilteredCount > 3) {
                        TextButton(
                            onClick = { showAllReviewItems = !showAllReviewItems },
                            modifier = Modifier.align(Alignment.End),
                        ) {
                            Text(
                                if (showAllReviewItems) exp.homeVisualDiscoveryHide
                                else "${exp.learnReviewFilterAll} ($totalFilteredCount)"
                            )
                        }
                    }
                }
            }
        }

        // All Lessons
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            CuyaSectionHeader(
                title = exp.learnAllLessonsHeader,
                trailing = if (!isUnfiltered) {
                    {
                        TextButton(onClick = {
                            searchQuery = ""
                            onSelectCategory(null)
                        }) {
                            Text(strings.learnClearFilters)
                        }
                    }
                } else null,
            )

            if (filteredLessons.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Outlined.Book,
                    title = strings.emptySearchTitle,
                    subtitle = strings.emptySearchSubtitle,
                    actionLabel = strings.learnClearFilters,
                    onAction = {
                        searchQuery = ""
                        onSelectCategory(null)
                    },
                )
            } else {
                filteredLessons.forEach { lesson ->
                    CuyaLessonCard(
                        lesson = lesson,
                        strings = strings,
                        exp = exp,
                        onOpen = { onOpenLesson(lesson.id, LessonStage.LEARN) },
                        onToggleBookmark = { onToggleBookmark(lesson.id) },
                    )
                }
            }
        }

        // Open Knowledge Ecosystem (HTTPS + Offline Cache)
        OpenKnowledgeExplorerCard(
            repository = openKnowledgeRepository,
            connectivity = connectivity,
            language = prefs.language,
            onlineEnabled = prefs.onlineExplorerEnabled,
        )

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
internal fun FilterChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clickable { onClick() },
    ) {
        androidx.compose.foundation.layout.Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ReviewQueueItemCard(
    item: TopicReviewAssessment,
    exp: ExperienceStrings,
    onStartReview: () -> Unit,
    onFinishLesson: () -> Unit,
) {
    val extra = LocalCuyaColors.current
    val palette = categoryVisualPalette(item.lesson.categoryId, extra.isDark)
    val isUnfinished = item.status == TopicReviewStatus.STARTED_UNFINISHED

    val statusText = when (item.status) {
        TopicReviewStatus.DUE_NOW -> if (item.overdueDays > 0) {
            fmt1(exp.learnReviewOverdueFormat, item.overdueDays)
        } else {
            exp.learnReviewDueNowBadge
        }
        TopicReviewStatus.DUE_BASELINE -> exp.learnReviewBaselineBadge
        TopicReviewStatus.WEAK_REINFORCEMENT -> exp.learnReviewWeakBadge
        TopicReviewStatus.STARTED_UNFINISHED -> exp.learnReviewUnfinishedBadge
        TopicReviewStatus.SCHEDULED_UPCOMING -> fmt1(exp.learnReviewUpcomingFormat, item.daysUntilDue ?: 1)
        TopicReviewStatus.NO_EVIDENCE -> ""
    }

    val masteryBadge = when (item.masteryStage) {
        MasteryStage.MASTERED -> exp.progressStageMasteredLabel
        MasteryStage.RETAINED -> exp.progressStageRetainedLabel
        MasteryStage.LEARNING -> exp.progressStageCompletionLabel
        MasteryStage.NOT_STARTED -> ""
    }

    val badgeColor = when (item.status) {
        TopicReviewStatus.DUE_NOW, TopicReviewStatus.DUE_BASELINE -> palette.accent
        TopicReviewStatus.WEAK_REINFORCEMENT -> MaterialTheme.colorScheme.error
        TopicReviewStatus.STARTED_UNFINISHED -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.secondary
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (item.isDueForReview || item.needsReinforcement) badgeColor.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable { if (isUnfinished) onFinishLesson() else onStartReview() }
            .testTag("learn_review_item_${item.lesson.id}"),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CategoryVisualEmblem(item.lesson.categoryId, size = 38.dp, iconSize = 18.dp)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (masteryBadge.isNotBlank()) "$statusText • $masteryBadge" else statusText,
                    style = MaterialTheme.typography.labelSmall,
                    color = badgeColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = item.lesson.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = item.lesson.categoryTitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isUnfinished) MaterialTheme.colorScheme.secondaryContainer else palette.accent,
                modifier = Modifier.heightIn(min = 40.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = if (isUnfinished) exp.learnReviewContinueCta else exp.learnReviewStartCta,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isUnfinished) MaterialTheme.colorScheme.onSecondaryContainer else Color.White,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = if (isUnfinished) MaterialTheme.colorScheme.onSecondaryContainer else Color.White,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
        }
    }
}
