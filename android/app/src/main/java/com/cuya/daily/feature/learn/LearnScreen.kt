package com.cuya.daily.feature.learn

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuya.daily.core.model.CategorySummary
import com.cuya.daily.core.ui.components.CuyaEmptyState
import com.cuya.daily.core.ui.components.CuyaErrorState
import com.cuya.daily.core.ui.components.CuyaFilterChip
import com.cuya.daily.core.ui.components.CuyaLessonCard
import com.cuya.daily.core.ui.components.CuyaLoadingState
import com.cuya.daily.core.ui.components.CuyaSearchField
import com.cuya.daily.core.ui.components.CuyaSectionHeader
import com.cuya.daily.core.ui.strings.LocalAppStrings
import com.cuya.daily.core.ui.theme.CuyaSpacing

@Composable
fun LearnScreen(
    viewModel: LearnViewModel,
    onOpenLesson: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategoryId by viewModel.selectedCategoryId.collectAsStateWithLifecycle()
    val strings = LocalAppStrings.current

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
                subtitle = strings.learningPrinciple
            )
            Spacer(modifier = Modifier.height(CuyaSpacing.Medium))
            CuyaSearchField(
                query = searchQuery,
                onQueryChange = viewModel::onSearchQueryChange,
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
                        onClick = { viewModel.applyCategoryFilter(null) }
                    )
                }
                items(
                    items = categories,
                    key = { it.id }
                ) { category ->
                    CuyaFilterChip(
                        selected = selectedCategoryId == category.id,
                        label = category.title,
                        onClick = { viewModel.onSelectCategory(category.id) }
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
                        onRetry = viewModel::retry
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
                        icon = if (hasActiveFilters) Icons.Outlined.SearchOff else Icons.Outlined.Inbox,
                        actionLabel = if (hasActiveFilters) strings.learnClearFilters else strings.retryLabel,
                        onAction = if (hasActiveFilters) viewModel::clearFilters else viewModel::retry
                    )
                }
            }

            is LearnUiState.Success -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = CuyaSpacing.Default,
                        end = CuyaSpacing.Default,
                        bottom = CuyaSpacing.Large
                    ),
                    verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
                ) {
                    item(key = "count_label") {
                        Text(
                            text = strings.formatLessonsCount(state.lessons.size),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    items(
                        items = state.lessons,
                        key = { it.id }
                    ) { lesson ->
                        CuyaLessonCard(
                            lesson = lesson,
                            onOpenLesson = { onOpenLesson(lesson.id) },
                            onToggleBookmark = { viewModel.toggleBookmark(lesson.id) }
                        )
                    }
                }
            }
        }
    }
}
