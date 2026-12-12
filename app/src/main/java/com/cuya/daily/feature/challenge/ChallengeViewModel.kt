package com.cuya.daily.feature.challenge

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.model.LessonSummary
import com.cuya.daily.core.preferences.UserPreferencesSource
import com.cuya.daily.core.repository.OfflineLearningRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn

enum class ChallengeFilter {
    ALL,
    PENDING_QUIZ,
    PENDING_DECISION_LAB,
    COMPLETED
}

data class ChallengeLessonItem(
    val lesson: LessonSummary,
    val quizCompleted: Boolean,
    val decisionLabCompleted: Boolean
) {
    val fullyCompleted: Boolean
        get() = lesson.isCompleted || (quizCompleted && decisionLabCompleted)
}

sealed interface ChallengeUiState {
    data object Loading : ChallengeUiState
    data class Empty(val activeFilter: ChallengeFilter) : ChallengeUiState
    data class Error(val message: String) : ChallengeUiState
    data class Success(
        val language: AppLanguage,
        val activeFilter: ChallengeFilter,
        val items: List<ChallengeLessonItem>,
        val totalChallenges: Int,
        val quizzesCompletedCount: Int,
        val decisionLabsCompletedCount: Int,
        val fullyCompletedCount: Int
    ) : ChallengeUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class ChallengeViewModel(
    private val repository: OfflineLearningRepository,
    private val preferencesSource: UserPreferencesSource
) : ViewModel() {

    private val _selectedFilter = MutableStateFlow(ChallengeFilter.ALL)
    val selectedFilter: StateFlow<ChallengeFilter> = _selectedFilter.asStateFlow()

    private val reloadTrigger = MutableStateFlow(0)

    val uiState: StateFlow<ChallengeUiState> = combine(
        preferencesSource.preferencesFlow.map { it.language }.distinctUntilChanged(),
        reloadTrigger
    ) { language, _ -> language }
        .flatMapLatest { language ->
            combine(
                repository.searchLessonsOffline(query = "", language = language),
                _selectedFilter
            ) { lessons, filter ->
                val allItems = lessons.map { lesson ->
                    ChallengeLessonItem(
                        lesson = lesson,
                        quizCompleted = lesson.bestQuizScore != null,
                        decisionLabCompleted = lesson.isDecisionLabCompleted
                    )
                }

                val filtered = when (filter) {
                    ChallengeFilter.ALL -> allItems
                    ChallengeFilter.PENDING_QUIZ -> allItems.filter { !it.quizCompleted }
                    ChallengeFilter.PENDING_DECISION_LAB -> allItems.filter { !it.decisionLabCompleted }
                    ChallengeFilter.COMPLETED -> allItems.filter { it.fullyCompleted }
                }

                if (filtered.isEmpty()) {
                    ChallengeUiState.Empty(activeFilter = filter)
                } else {
                    ChallengeUiState.Success(
                        language = language,
                        activeFilter = filter,
                        items = filtered,
                        totalChallenges = allItems.size,
                        quizzesCompletedCount = allItems.count { it.quizCompleted },
                        decisionLabsCompletedCount = allItems.count { it.decisionLabCompleted },
                        fullyCompletedCount = allItems.count { it.fullyCompleted }
                    )
                }
            }
                .onStart { emit(ChallengeUiState.Loading) }
                .catch { throwable ->
                    if (throwable is CancellationException) throw throwable
                    emit(
                        ChallengeUiState.Error(
                            message = throwable.message ?: "Unable to load quizzes and Decision Labs."
                        )
                    )
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ChallengeUiState.Loading
        )

    fun selectFilter(filter: ChallengeFilter) {
        _selectedFilter.value = filter
    }

    fun retry() {
        reloadTrigger.value += 1
    }
}
