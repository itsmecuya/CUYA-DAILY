package com.cuya.daily.feature.home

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

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data object Empty : HomeUiState
    data class Error(val message: String) : HomeUiState
    data class Success(
        val language: AppLanguage,
        val recommendedLesson: LessonSummary,
        val decisionLabSpotlight: LessonSummary?,
        val categories: List<CategorySummary>,
        val completedLessonCount: Int,
        val totalLessonCount: Int,
        val bookmarkCount: Int,
        val overallProgressRatio: Float,
        val isOfflineCoreActive: Boolean = true
    ) : HomeUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val repository: OfflineLearningRepository,
    private val preferencesSource: UserPreferencesSource
) : ViewModel() {

    private val reloadTrigger = MutableStateFlow(0)

    val uiState: StateFlow<HomeUiState> = combine(
        preferencesSource.preferencesFlow
            .map { it.language }
            .distinctUntilChanged(),
        reloadTrigger
    ) { language, _ -> language }
        .flatMapLatest { language ->
            combine(
                repository.observeCategorySummaries(language),
                repository.searchLessonsOffline(query = "", language = language),
                repository.observeCompletedLessonCount(),
                repository.observeBookmarkCount()
            ) { categories, lessons, completedCount, bookmarkCount ->
                if (lessons.isEmpty() && categories.isEmpty()) {
                    HomeUiState.Empty
                } else {
                    val totalCount = lessons.size.coerceAtLeast(categories.sumOf { it.totalLessons })
                    val recommended = selectRecommendedLesson(lessons) ?: lessons.first()
                    val spotlight = selectDecisionLabSpotlight(lessons, recommended.id)
                    val ratio = if (totalCount > 0) {
                        (completedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                    HomeUiState.Success(
                        language = language,
                        recommendedLesson = recommended,
                        decisionLabSpotlight = spotlight,
                        categories = categories,
                        completedLessonCount = completedCount,
                        totalLessonCount = totalCount,
                        bookmarkCount = bookmarkCount,
                        overallProgressRatio = ratio,
                        isOfflineCoreActive = true
                    )
                }
            }
                .onStart { emit(HomeUiState.Loading) }
                .catch { throwable ->
                    if (throwable is CancellationException) throw throwable
                    emit(
                        HomeUiState.Error(
                            message = throwable.message ?: "Unable to load home learning overview."
                        )
                    )
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState.Loading
        )

    fun toggleBookmark(lessonId: String) {
        viewModelScope.launch {
            try {
                repository.toggleBookmark(lessonId)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
                // Keep UI calm; next Room emission reflects source of truth.
            }
        }
    }

    fun retry() {
        reloadTrigger.value += 1
    }

    private fun selectRecommendedLesson(lessons: List<LessonSummary>): LessonSummary? {
        if (lessons.isEmpty()) return null
        return lessons.firstOrNull { !it.isCompleted && it.bestQuizScore == null }
            ?: lessons.firstOrNull { !it.isCompleted }
            ?: lessons.first()
    }

    private fun selectDecisionLabSpotlight(
        lessons: List<LessonSummary>,
        excludeLessonId: String
    ): LessonSummary? {
        return lessons.firstOrNull { !it.isCompleted && it.id != excludeLessonId }
            ?: lessons.firstOrNull { it.id != excludeLessonId }
            ?: lessons.firstOrNull()
    }
}
