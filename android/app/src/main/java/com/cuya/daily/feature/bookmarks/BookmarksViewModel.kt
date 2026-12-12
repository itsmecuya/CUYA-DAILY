package com.cuya.daily.feature.bookmarks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.model.CategorySummary
import com.cuya.daily.core.model.LessonSummary
import com.cuya.daily.core.preferences.UserPreferencesSource
import com.cuya.daily.core.repository.OfflineLearningRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private data class UndoBookmarkTarget(
    val lessonId: String,
    val title: String
)

sealed interface BookmarksUiState {
    data object Loading : BookmarksUiState
    data class Empty(
        val hasCategoryFilter: Boolean,
        val categories: List<CategorySummary>,
        val selectedCategoryId: String?,
        val undoPromptLessonTitle: String?
    ) : BookmarksUiState
    data class Error(val message: String) : BookmarksUiState
    data class Success(
        val language: AppLanguage,
        val bookmarks: List<LessonSummary>,
        val categories: List<CategorySummary>,
        val selectedCategoryId: String?,
        val undoPromptLessonTitle: String?
    ) : BookmarksUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class BookmarksViewModel(
    private val repository: OfflineLearningRepository,
    private val preferencesSource: UserPreferencesSource
) : ViewModel() {

    private val selectedCategoryId = MutableStateFlow<String?>(null)
    private val lastRemovedTarget = MutableStateFlow<UndoBookmarkTarget?>(null)
    private val reloadTrigger = MutableStateFlow(0)

    val uiState: StateFlow<BookmarksUiState> = combine(
        preferencesSource.preferencesFlow.map { it.language }.distinctUntilChanged(),
        reloadTrigger
    ) { language, _ -> language }
        .flatMapLatest { language ->
            combine(
                repository.observeBookmarkedLessons(language),
                repository.observeCategorySummaries(language),
                selectedCategoryId,
                lastRemovedTarget
            ) { bookmarks, categories, activeCategoryId, undoTarget ->
                val filtered = if (activeCategoryId == null) {
                    bookmarks
                } else {
                    bookmarks.filter { it.categoryId == activeCategoryId }
                }

                if (filtered.isEmpty()) {
                    BookmarksUiState.Empty(
                        hasCategoryFilter = activeCategoryId != null,
                        categories = categories,
                        selectedCategoryId = activeCategoryId,
                        undoPromptLessonTitle = undoTarget?.title
                    )
                } else {
                    BookmarksUiState.Success(
                        language = language,
                        bookmarks = filtered,
                        categories = categories,
                        selectedCategoryId = activeCategoryId,
                        undoPromptLessonTitle = undoTarget?.title
                    )
                }
            }
                .onStart { emit(BookmarksUiState.Loading) }
                .catch { throwable ->
                    if (throwable is CancellationException) throw throwable
                    emit(
                        BookmarksUiState.Error(
                            message = throwable.message ?: "Unable to load saved bookmarks."
                        )
                    )
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = BookmarksUiState.Loading
        )

    fun selectCategoryFilter(categoryId: String?) {
        selectedCategoryId.value = if (selectedCategoryId.value == categoryId) null else categoryId
    }

    fun clearCategoryFilter() {
        selectedCategoryId.value = null
    }

    fun removeBookmark(lesson: LessonSummary) {
        viewModelScope.launch {
            try {
                val nowBookmarked = repository.toggleBookmark(lesson.id)
                if (!nowBookmarked) {
                    lastRemovedTarget.value = UndoBookmarkTarget(
                        lessonId = lesson.id,
                        title = lesson.title
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
                // Keep state consistent with Room flow.
            }
        }
    }

    fun undoLastRemoval() {
        val target = lastRemovedTarget.value ?: return
        lastRemovedTarget.value = null
        val alreadyBookmarked = (uiState.value as? BookmarksUiState.Success)
            ?.bookmarks
            ?.any { it.id == target.lessonId } == true
        if (alreadyBookmarked) return
        viewModelScope.launch {
            try {
                repository.toggleBookmark(target.lessonId)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
                // Keep state consistent with Room flow.
            }
        }
    }

    fun dismissUndoPrompt() {
        lastRemovedTarget.value = null
    }

    fun retry() {
        reloadTrigger.value += 1
    }
}
