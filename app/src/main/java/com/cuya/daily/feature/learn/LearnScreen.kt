package com.cuya.daily.feature.learn

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuya.daily.core.domain.LearningMetricsCalculator
import com.cuya.daily.core.model.CategorySummary
import com.cuya.daily.core.ui.components.CuyaCategoryCard
import com.cuya.daily.core.ui.components.CuyaEmptyState
import com.cuya.daily.core.ui.components.CuyaErrorState
import com.cuya.daily.core.ui.components.CuyaFilterChip
import com.cuya.daily.core.ui.components.CuyaLessonCard
import com.cuya.daily.core.ui.components.CuyaLoadingState
import com.cuya.daily.core.ui.components.CuyaSearchField
import com.cuya.daily.core.ui.components.CuyaSectionHeader
import com.cuya.daily.core.ui.components.EmptyVisualKind
import com.cuya.daily.core.ui.components.InteractiveVisualDiscoveryCard
import com.cuya.daily.core.ui.strings.LocalAppStrings
import com.cuya.daily.core.ui.strings.LocalExperienceStrings
import com.cuya.daily.core.ui.theme.CuyaSpacing
import com.cuya.daily.core.ui.theme.LocalIsDarkTheme
import com.cuya.daily.core.ui.theme.categoryVisualPalette

@Composable
fun LearnScreen(
    viewModel: LearnViewModel,
    onOpenLesson: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategoryId by viewModel.selectedCategoryId.collectAsStateWithLifecycle()

    LearnScreenContent(
        uiState = uiState,
        searchQuery = searchQuery,
        selectedCategoryId = selectedCategoryId,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onApplyCategoryFilter = viewModel::applyCategoryFilter,
        onSelectCategory = viewModel::onSelectCategory,
        onClearFilters = viewModel::clearFilters,
        onRetry = viewModel::retry,
        onOpenLesson = onOpenLesson,
        onToggleBookmark = viewModel::toggleBookmark,
        modifier = modifier
    )
}

@Composable
internal fun LearnScreenContent(
    uiState: LearnUiState,
    searchQuery: String,
    selectedCategoryId: String?,
    onSearchQueryChange: (String) -> Unit,
    onApplyCategoryFilter: (String?) -> Unit,
    onSelectCategory: (String?) -> Unit,
    onClearFilters: () -> Unit,
    onRetry: () -> Unit,
    onOpenLesson: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val exp = LocalExperienceStrings.current
    val isDark = LocalIsDarkTheme.current

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = CuyaSpacing.Default,
                    end = CuyaSpacing.Default,
                    top = CuyaSpacing.Default
                )
        ) {
            CuyaSectionHeader(
                title = strings.learnTitle,
                subtitle = exp.exploreAreasSubtitle
            )
            Spacer(modifier = Modifier.height(CuyaSpacing.Medium))
            CuyaSearchField(
                query = searchQuery,
                onQueryChange = onSearchQueryChange,
                placeholder = strings.learnSearchPlaceholder,
                clearContentDescription = strings.learnClearSearchCd
            )
        }

        val categories: List<CategorySummary> = when (val state = uiState) {
            is LearnUiState.Success -> state.categories
            is LearnUiState.Empty -> state.categories
            else -> emptyList()
        }

        if (categories.isNotEmpty()) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(
                    horizontal = CuyaSpacing.Default,
                    vertical = CuyaSpacing.Medium
                ),
                horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
            ) {
                item(key = "all_categories") {
                    CuyaFilterChip(
                        selected = selectedCategoryId == null,
                        label = strings.learnAllCategories,
                        onClick = { onApplyCategoryFilter(null) }
                    )
                }
                items(
                    items = categories,
                    key = { it.id }
                ) { category ->
                    CuyaFilterChip(
                        selected = selectedCategoryId == category.id,
                        label = category.title,
                        onClick = { onSelectCategory(category.id) }
                    )
                }
            }
        } else {
            Spacer(modifier = Modifier.height(CuyaSpacing.Medium))
        }

        when (val state = uiState) {
            LearnUiState.Loading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(CuyaSpacing.Default),
                    verticalArrangement = Arrangement.Center
                ) {
                    CuyaLoadingState()
                }
            }

            is LearnUiState.Error -> {
                Column(
                    modifier = Modifier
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

            is LearnUiState.Empty -> {
                val hasActiveFilters = state.searchQuery.isNotBlank() || state.selectedCategoryId != null
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(CuyaSpacing.Default),
                    verticalArrangement = Arrangement.Center
                ) {
                    CuyaEmptyState(
                        title = if (hasActiveFilters) {
                            strings.emptySearchTitle
                        } else {
                            strings.learnEmptyCatalogTitle
                        },
                        subtitle = if (hasActiveFilters) {
                            strings.emptySearchSubtitle
                        } else {
                            strings.learnEmptyCatalogSubtitle
                        },
                        visualKind = if (hasActiveFilters) EmptyVisualKind.SEARCH else null,
                        actionLabel = if (hasActiveFilters) strings.learnClearFilters else strings.retryLabel,
                        onAction = if (hasActiveFilters) onClearFilters else onRetry
                    )
                }
            }

            is LearnUiState.Success -> {
                val isUnfilteredDiscovery = state.searchQuery.isBlank() && state.selectedCategoryId == null
                val focusedLesson = if (isUnfilteredDiscovery) {
                    LearningMetricsCalculator.pickMissionLesson(state.lessons)?.first
                } else {
                    null
                }
                val dailyDiscovery = remember(state.language) {
                    LearningMetricsCalculator.pickDailyVisualDiscovery(state.language)
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = CuyaSpacing.Default,
                        end = CuyaSpacing.Default,
                        bottom = CuyaSpacing.Large
                    ),
                    verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
                ) {
                    if (isUnfilteredDiscovery) {
                        item(key = "visual_discovery_banner") {
                            InteractiveVisualDiscoveryCard(
                                discovery = dailyDiscovery,
                                onOpenTopic = { onOpenLesson(dailyDiscovery.lessonId) }
                            )
                        }
                    }

                    if (isUnfilteredDiscovery && state.categories.isNotEmpty()) {
                        item(key = "life_areas_browse") {
                            Column(verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)) {
                                Text(
                                    text = exp.learnPillarsHeader,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
                                ) {
                                    items(
                                        items = state.categories,
                                        key = { "area_${it.id}" }
                                    ) { category ->
                                        CuyaCategoryCard(
                                            category = category,
                                            onClick = { onSelectCategory(category.id) },
                                            modifier = Modifier.width(236.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (focusedLesson != null) {
                        item(key = "focused_pick") {
                            val palette = categoryVisualPalette(focusedLesson.categoryId, isDark)
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.large,
                                color = palette.container.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.30f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(CuyaSpacing.Default),
                                    verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
                                ) {
                                    Text(
                                        text = exp.learnFeaturedHeader,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = palette.accent
                                    )
                                    CuyaLessonCard(
                                        lesson = focusedLesson,
                                        onOpenLesson = { onOpenLesson(focusedLesson.id) },
                                        onToggleBookmark = { onToggleBookmark(focusedLesson.id) }
                                    )
                                }
                            }
                        }
                    }

                    item(key = "count_label") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isUnfilteredDiscovery) {
                                    exp.learnAllLessonsHeader
                                } else {
                                    strings.formatLessonsCount(state.lessons.size)
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = strings.formatLessonsCount(state.lessons.size),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    items(
                        items = state.lessons,
                        key = { it.id }
                    ) { lesson ->
                        CuyaLessonCard(
                            lesson = lesson,
                            onOpenLesson = { onOpenLesson(lesson.id) },
                            onToggleBookmark = { onToggleBookmark(lesson.id) }
                        )
                    }
                }
            }
        }
    }
}
