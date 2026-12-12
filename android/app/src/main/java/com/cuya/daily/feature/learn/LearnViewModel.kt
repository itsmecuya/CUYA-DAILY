package com.cuya.daily.feature.learn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.model.CategorySummary
import com.cuya.daily.core.model.LessonSummary
import com.cuya.daily.core.preferences.UserPreferencesSource
import com.cuya.daily.core.repository.OfflineLearningRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface LearnUiState {
    data object Loading : LearnUiState
    data class Empty(
        val searchQuery: String,
        val selectedCategoryId: String?,
        val categories: List<CategorySummary>
    ) : LearnUiState
    data class Error(val message: String) : LearnUiState
    data class Success(
        val language: AppLanguage,
        val categories: List<CategorySummary>,
        val lessons: List<LessonSummary>,
        val searchQuery: String,
        val selectedCategoryId: String?
    ) : LearnUiState
}

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class LearnViewModel(
    private val repository: OfflineLearningRepository,
    private val preferencesSource: UserPreferencesSource
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategoryId = MutableStateFlow<String?>(null)
    val selectedCategoryId: StateFlow<String?> = _selectedCategoryId.asStateFlow()

    private val reloadTrigger = MutableStateFlow(0)

    private val debouncedQuery = _searchQuery
        .map { it.trim() }
        .debounce { if (it.isEmpty()) 0L else 200L }
        .distinctUntilChanged()

    val uiState: StateFlow<LearnUiState> = combine(
        preferencesSource.preferencesFlow.map { it.language }.distinctUntilChanged(),
        debouncedQuery,
        _selectedCategoryId,
        reloadTrigger
    ) { language, query, categoryId, _ ->
        QueryParams(language = language, query = query, categoryId = categoryId)
    }.flatMapLatest { params ->
        val lessonsFlow = if (params.query.isBlank() && params.categoryId != null) {
            repository.observeLessonsByCategory(params.categoryId, params.language)
        } else {
            repository.searchLessonsOffline(params.query, params.language)
                .map { lessons ->
                    if (params.categoryId == null) {
                        lessons
                    } else {
                        lessons.filter { it.categoryId == params.categoryId }
                    }
                }
        }

        combine(
            repository.observeCategorySummaries(params.language),
            lessonsFlow
        ) { categories, lessons ->
            if (lessons.isEmpty()) {
                LearnUiState.Empty(
                    searchQuery = params.query,
                    selectedCategoryId = params.categoryId,
                    categories = categories
                )
            } else {
                LearnUiState.Success(
                    language = params.language,
                    categories = categories,
                    lessons = lessons,
                    searchQuery = params.query,
                    selectedCategoryId = params.categoryId
                )
            }
        }
            .onStart { emit(LearnUiState.Loading) }
            .catch { throwable ->
                if (throwable is CancellationException) throw throwable
                emit(
                    LearnUiState.Error(
                        message = throwable.message ?: "Unable to load offline lesson catalog."
                    )
                )
            }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LearnUiState.Loading
    )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onSelectCategory(categoryId: String?) {
        _selectedCategoryId.value = if (_selectedCategoryId.value == categoryId) {
            null
        } else {
            categoryId
        }
    }

    fun applyCategoryFilter(categoryId: String?) {
        _selectedCategoryId.value = categoryId
    }

    fun openCategoryFromOverview(categoryId: String) {
        _searchQuery.value = ""
        _selectedCategoryId.value = categoryId
    }

    fun clearFilters() {
        _searchQuery.value = ""
        _selectedCategoryId.value = null
    }

    fun toggleBookmark(lessonId: String) {
        viewModelScope.launch {
            try {
                repository.toggleBookmark(lessonId)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
                // Repository flow remains authoritative.
            }
        }
    }

    fun retry() {
        reloadTrigger.value += 1
    }

    private data class QueryParams(
        val language: AppLanguage,
        val query: String,
        val categoryId: String?
    )
}
