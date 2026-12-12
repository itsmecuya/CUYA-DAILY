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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.CuyaCatalogRepository
import com.example.domain.localDayKey
import com.example.domain.pickRecommendedLessons
import com.example.i18n.fmt1
import com.example.i18n.fmt2
import com.example.model.LessonStage
import com.example.ui.CuyaUiState
import com.example.ui.components.CuyaCategoryCard
import com.example.connectivity.ConnectivityState
import com.example.knowledge.OpenKnowledgeRepository
import com.example.ui.components.CuyaLessonCard
import com.example.ui.components.CuyaSectionHeader
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InteractiveVisualDiscoveryCard
import com.example.ui.components.OpenKnowledgeExplorerCard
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

    val recommendedLessons = remember(state.lessons, prefs.focusCategoryIds, prefs.language) {
        pickRecommendedLessons(state.lessons, prefs.focusCategoryIds, prefs.language, limit = 2)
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
            // Featured discovery deck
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
                                    modifier = Modifier.size(34.dp),
                                ) {
                                    Icon(Icons.Outlined.ChevronLeft, contentDescription = "Previous discovery")
                                }
                                IconButton(
                                    onClick = { deckIndex = (deckIndex + 1) % discoveries.size },
                                    modifier = Modifier.size(34.dp),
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

            // Recommended
            if (recommendedLessons.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CuyaSectionHeader(title = exp.exploreRecommendedHeader, subtitle = exp.exploreRecommendedSubtitle)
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

            // 6 Areas Grid (2 columns)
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
        modifier = Modifier.clickable { onClick() },
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            maxLines = 1,
        )
    }
}
