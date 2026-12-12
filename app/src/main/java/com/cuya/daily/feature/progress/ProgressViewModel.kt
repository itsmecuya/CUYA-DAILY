package com.cuya.daily.feature.progress

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cuya.daily.core.domain.LearningMetricsCalculator
import com.cuya.daily.core.model.AchievementMilestone
import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.model.CategorySummary
import com.cuya.daily.core.model.GrowthPillar
import com.cuya.daily.core.model.HeatmapDayCell
import com.cuya.daily.core.model.LearnerRank
import com.cuya.daily.core.model.LearningHistoryItem
import com.cuya.daily.core.model.LearningStreakSummary
import com.cuya.daily.core.model.LessonSummary
import com.cuya.daily.core.preferences.UserPreferences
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

@Immutable
data class GrowthTimelineEntry(
    val id: String,
    val lessonId: String,
    val lessonTitle: String,
    val pillar: GrowthPillar,
    val note: String,
    val timestampEpochMs: Long
)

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
        val wipeCompletedAtMs: Long? = null,
        val streakSummary: LearningStreakSummary = LearningStreakSummary(),
        val achievements: List<AchievementMilestone> = emptyList(),
        val learnerRank: LearnerRank = LearnerRank(level = 1, completedCount = 0, nextTargetCount = 1),
        val quizCompletedCount: Int = 0,
        val decisionLabCompletedCount: Int = 0,
        val heatmapDays: List<HeatmapDayCell> = emptyList(),
        val experimentsCompletedCount: Int = 0,
        val thinkExercisesCompletedCount: Int = 0,
        val growthTimelineEntries: List<GrowthTimelineEntry> = emptyList()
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
        preferencesSource.preferencesFlow
            .map { it.language to it.growthActionLogs }
            .distinctUntilChanged(),
        reloadTrigger
    ) { (language, growthLogs), _ -> language to growthLogs }
        .flatMapLatest { (language, growthLogs) ->
            val growthRecords = UserPreferences(growthActionLogs = growthLogs).parsedGrowthActions
            combine(
                repository.observeCategorySummaries(language),
                repository.observeRecentHistory(language = language, limit = 50),
                repository.observeCompletedLessonCount(),
                repository.observeBookmarkCount(),
                repository.observeActivityTimestamps(),
                repository.searchLessonsOffline(query = "", language = language),
                dialogState
            ) { flows ->
                @Suppress("UNCHECKED_CAST")
                val categories = flows[0] as List<CategorySummary>
                @Suppress("UNCHECKED_CAST")
                val history = flows[1] as List<LearningHistoryItem>
                val completedCount = flows[2] as Int
                val bookmarkCount = flows[3] as Int
                @Suppress("UNCHECKED_CAST")
                val timestamps = flows[4] as List<Long>
                @Suppress("UNCHECKED_CAST")
                val lessons = flows[5] as List<LessonSummary>
                val dialog = flows[6] as ProgressDialogState

                val nowMs = clock()
                val totalLessons = categories.sumOf { it.totalLessons }
                    .coerceAtLeast(lessons.size)
                val masteryPercent = if (totalLessons > 0) {
                    ((completedCount * 100f) / totalLessons).toInt().coerceIn(0, 100)
                } else {
                    0
                }
                val mergedTimestamps = LearningMetricsCalculator.mergeActivityTimestamps(
                    historyTimestamps = timestamps,
                    growthRecords = growthRecords
                )
                val streak = LearningMetricsCalculator.computeStreakSummary(
                    activityTimestampsEpochMs = mergedTimestamps,
                    language = language,
                    nowEpochMs = nowMs
                )
                val heatmap = LearningMetricsCalculator.computeHeatmapDays(
                    activityTimestampsEpochMs = mergedTimestamps,
                    daysCount = 28,
                    nowEpochMs = nowMs
                )
                val achievements = LearningMetricsCalculator.computeAchievements(
                    lessons = lessons,
                    streakSummary = streak
                )
                val rank = LearningMetricsCalculator.computeRank(completedCount, totalLessons)
                val lessonTitleById = lessons.associate { it.id to it.title }
                val growthTimeline = growthRecords
                    .sortedByDescending { it.timestampEpochMs }
                    .map { record ->
                        GrowthTimelineEntry(
                            id = record.actionId,
                            lessonId = record.lessonId,
                            lessonTitle = lessonTitleById[record.lessonId] ?: record.lessonId,
                            pillar = record.pillar,
                            note = record.note,
                            timestampEpochMs = record.timestampEpochMs
                        )
                    }

                ProgressUiState.Success(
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
                    wipeCompletedAtMs = dialog.wipeCompletedAtMs,
                    streakSummary = streak,
                    achievements = achievements,
                    learnerRank = rank,
                    quizCompletedCount = lessons.count { it.bestQuizScore != null },
                    decisionLabCompletedCount = lessons.count { it.isDecisionLabCompleted },
                    heatmapDays = heatmap,
                    experimentsCompletedCount = growthRecords.count { it.pillar == GrowthPillar.DO },
                    thinkExercisesCompletedCount = growthRecords.count { it.pillar == GrowthPillar.THINK },
                    growthTimelineEntries = growthTimeline
                ) as ProgressUiState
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
                preferencesSource.clearGrowthActions()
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
