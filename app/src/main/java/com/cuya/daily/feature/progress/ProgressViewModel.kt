package com.cuya.daily.feature.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.model.CategorySummary
import com.cuya.daily.core.model.LearningHistoryItem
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
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private data class ProgressDialogState(
    val isConfirmingWipe: Boolean = false,
    val isWiping: Boolean = false,
    val actionError: String? = null,
    val wipeCompletedAtMs: Long? = null
)

sealed interface ProgressUiState {
    data object Loading : ProgressUiState
    data class Error(val message: String) : ProgressUiState
    data class Success(
        val language: AppLanguage,
        val categories: List<CategorySummary>,
        val recentHistory: List<LearningHistoryItem>,
        val completedLessonCount: Int,
        val totalLessonCount: Int,
        val bookmarkCount: Int,
        val masteryPercentage: Int,
        val isConfirmingWipe: Boolean,
        val isWiping: Boolean,
        val actionError: String?,
        val wipeCompletedAtMs: Long? = null
    ) : ProgressUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class ProgressViewModel(
    private val repository: OfflineLearningRepository,
    private val preferencesSource: UserPreferencesSource,
    private val clock: () -> Long = { System.currentTimeMillis() }
) : ViewModel() {

    private val dialogState = MutableStateFlow(ProgressDialogState())
    private val reloadTrigger = MutableStateFlow(0)

    val uiState: StateFlow<ProgressUiState> = combine(
        preferencesSource.preferencesFlow.map { it.language }.distinctUntilChanged(),
        reloadTrigger
    ) { language, _ -> language }
        .flatMapLatest { language ->
            combine(
                repository.observeCategorySummaries(language),
                repository.observeRecentHistory(language = language, limit = 50),
                repository.observeCompletedLessonCount(),
                repository.observeBookmarkCount(),
                dialogState
            ) { categories, history, completedCount, bookmarkCount, dialog ->
                val totalLessons = categories.sumOf { it.totalLessons }
                val masteryPercent = if (totalLessons > 0) {
                    ((completedCount * 100f) / totalLessons).toInt().coerceIn(0, 100)
                } else {
                    0
                }
                val state: ProgressUiState = ProgressUiState.Success(
                    language = language,
                    categories = categories,
                    recentHistory = history,
                    completedLessonCount = completedCount,
                    totalLessonCount = totalLessons,
                    bookmarkCount = bookmarkCount,
                    masteryPercentage = masteryPercent,
                    isConfirmingWipe = dialog.isConfirmingWipe,
                    isWiping = dialog.isWiping,
                    actionError = dialog.actionError,
                    wipeCompletedAtMs = dialog.wipeCompletedAtMs
                )
                state
            }
                .onStart { emit(ProgressUiState.Loading) }
                .catch { throwable ->
                    if (throwable is CancellationException) throw throwable
                    emit(
                        ProgressUiState.Error(
                            message = throwable.message ?: "Unable to read local learning progress."
                        )
                    )
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ProgressUiState.Loading
        )

    fun requestWipeConfirmation() {
        dialogState.update { it.copy(isConfirmingWipe = true, actionError = null) }
    }

    fun cancelWipeConfirmation() {
        dialogState.update { it.copy(isConfirmingWipe = false) }
    }

    fun confirmWipePrivateData() {
        viewModelScope.launch {
            dialogState.update { it.copy(isWiping = true, actionError = null) }
            try {
                repository.clearAllPrivateData()
                dialogState.update {
                    it.copy(
                        isConfirmingWipe = false,
                        isWiping = false,
                        wipeCompletedAtMs = clock()
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                dialogState.update {
                    it.copy(
                        isWiping = false,
                        actionError = t.message ?: "Failed to clear private learning records."
                    )
                }
            }
        }
    }

    fun dismissActionError() {
        dialogState.update { it.copy(actionError = null) }
    }

    fun dismissWipeNotice() {
        dialogState.update { it.copy(wipeCompletedAtMs = null) }
    }

    fun retry() {
        reloadTrigger.value += 1
    }
}
