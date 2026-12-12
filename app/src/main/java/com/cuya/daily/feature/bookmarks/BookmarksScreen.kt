package com.cuya.daily.feature.bookmarks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuya.daily.core.model.CategorySummary
import com.cuya.daily.core.ui.components.CuyaEmptyState
import com.cuya.daily.core.ui.components.CuyaErrorState
import com.cuya.daily.core.ui.components.CuyaFilterChip
import com.cuya.daily.core.ui.components.CuyaLessonCard
import com.cuya.daily.core.ui.components.CuyaLoadingState
import com.cuya.daily.core.ui.strings.LocalAppStrings
import com.cuya.daily.core.ui.theme.CuyaSpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarksScreen(
    viewModel: BookmarksViewModel,
    onBack: () -> Unit,
    onOpenLesson: (String) -> Unit,
    onExploreLessons: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = LocalAppStrings.current
    val snackbarHostState = remember { SnackbarHostState() }

    val undoTitle = when (val state = uiState) {
        is BookmarksUiState.Success -> state.undoPromptLessonTitle
        is BookmarksUiState.Empty -> state.undoPromptLessonTitle
        else -> null
    }

    LaunchedEffect(undoTitle) {
        if (!undoTitle.isNullOrBlank()) {
            val result = snackbarHostState.showSnackbar(
                message = strings.formatUndoRemoved(undoTitle),
                actionLabel = strings.undoLabel,
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.undoLastRemoval()
            } else {
                viewModel.dismissUndoPrompt()
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(text = strings.bookmarksTitle) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.sizeIn(
                            minWidth = CuyaSpacing.MinTouchTarget,
                            minHeight = CuyaSpacing.MinTouchTarget
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = strings.backCd
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        val categories: List<CategorySummary>
        val selectedCategoryId: String?
        when (val state = uiState) {
            is BookmarksUiState.Success -> {
                categories = state.categories
                selectedCategoryId = state.selectedCategoryId
            }
            is BookmarksUiState.Empty -> {
                categories = state.categories
                selectedCategoryId = state.selectedCategoryId
            }
            else -> {
                categories = emptyList()
                selectedCategoryId = null
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (categories.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(
                        horizontal = CuyaSpacing.Default,
                        vertical = CuyaSpacing.Small
                    ),
                    horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
                ) {
                    item(key = "all_bookmarks") {
                        CuyaFilterChip(
                            selected = selectedCategoryId == null,
                            label = strings.learnAllCategories,
                            onClick = viewModel::clearCategoryFilter
                        )
                    }
                    items(
                        items = categories,
                        key = { it.id }
                    ) { category ->
                        CuyaFilterChip(
                            selected = selectedCategoryId == category.id,
                            label = category.title,
                            onClick = { viewModel.selectCategoryFilter(category.id) }
                        )
                    }
                }
            }

            when (val state = uiState) {
                BookmarksUiState.Loading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(CuyaSpacing.Default),
                        verticalArrangement = Arrangement.Center
                    ) {
                        CuyaLoadingState()
                    }
                }

                is BookmarksUiState.Error -> {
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

                is BookmarksUiState.Empty -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(CuyaSpacing.Default),
                        verticalArrangement = Arrangement.Center
                    ) {
                        CuyaEmptyState(
                            title = if (state.hasCategoryFilter) {
                                strings.emptySearchTitle
                            } else {
                                strings.emptyBookmarksTitle
                            },
                            subtitle = if (state.hasCategoryFilter) {
                                strings.emptySearchSubtitle
                            } else {
                                strings.emptyBookmarksSubtitle
                            },
                            icon = Icons.Outlined.BookmarkBorder,
                            actionLabel = if (state.hasCategoryFilter) {
                                strings.bookmarksClearFilterAction
                            } else {
                                strings.bookmarksExploreAction
                            },
                            onAction = if (state.hasCategoryFilter) {
                                viewModel::clearCategoryFilter
                            } else {
                                onExploreLessons
                            }
                        )
                    }
                }

                is BookmarksUiState.Success -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(CuyaSpacing.Default),
                        verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
                    ) {
                        items(
                            items = state.bookmarks,
                            key = { it.id }
                        ) { lesson ->
                            CuyaLessonCard(
                                lesson = lesson,
                                onOpenLesson = { onOpenLesson(lesson.id) },
                                onToggleBookmark = { viewModel.removeBookmark(lesson) }
                            )
                        }
                    }
                }
            }
        }
    }
}
