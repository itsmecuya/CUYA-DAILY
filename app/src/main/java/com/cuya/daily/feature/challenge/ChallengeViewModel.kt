package com.cuya.daily.feature.challenge

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cuya.daily.core.domain.GrowthExperienceCatalog
import com.cuya.daily.core.domain.LearningMetricsCalculator
import com.cuya.daily.core.model.AchievementMilestone
import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.model.GrowthActionRecord
import com.cuya.daily.core.model.GrowthPillar
import com.cuya.daily.core.model.LearningStreakSummary
import com.cuya.daily.core.model.LessonSummary
import com.cuya.daily.core.model.MicroExperimentSpec
import com.cuya.daily.core.model.ThinkExerciseSpec
import com.cuya.daily.core.preferences.UserPreferences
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
import kotlinx.coroutines.launch

enum class ChallengeFilter {
    ALL,
    PENDING_QUIZ,
    PENDING_DECISION_LAB,
    COMPLETED
}

enum class ActionCenterFocus {
    ALL,
    THINK,
    DECIDE,
    DO
}

@Immutable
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
        val fullyCompletedCount: Int,
        val streakSummary: LearningStreakSummary = LearningStreakSummary(),
        val achievements: List<AchievementMilestone> = emptyList(),
        val nextQuestLesson: ChallengeLessonItem? = null,
        val activeFocus: ActionCenterFocus = ActionCenterFocus.ALL,
        val thinkExercises: List<ThinkExerciseSpec> = emptyList(),
        val microExperiments: List<MicroExperimentSpec> = emptyList(),
        val completedGrowthActions: Map<String, GrowthActionRecord> = emptyMap(),
        val experimentsCompletedCount: Int = 0,
        val thinkExercisesCompletedCount: Int = 0
    ) : ChallengeUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class ChallengeViewModel(
    private val repository: OfflineLearningRepository,
    private val preferencesSource: UserPreferencesSource,
    private val clock: () -> Long = { System.currentTimeMillis() }
) : ViewModel() {

    private val _selectedFilter = MutableStateFlow(ChallengeFilter.ALL)
    val selectedFilter: StateFlow<ChallengeFilter> = _selectedFilter.asStateFlow()

    private val _selectedFocus = MutableStateFlow(ActionCenterFocus.ALL)
    val selectedFocus: StateFlow<ActionCenterFocus> = _selectedFocus.asStateFlow()

    private val reloadTrigger = MutableStateFlow(0)

    val uiState: StateFlow<ChallengeUiState> = combine(
        preferencesSource.preferencesFlow
            .map { it.language to it.growthActionLogs }
            .distinctUntilChanged(),
        reloadTrigger
    ) { (language, growthLogs), _ -> language to growthLogs }
        .flatMapLatest { (language, growthLogs) ->
            val growthRecords = UserPreferences(growthActionLogs = growthLogs).parsedGrowthActions
            val growthById = growthRecords.associateBy { it.actionId }
            combine(
                repository.searchLessonsOffline(query = "", language = language),
                repository.observeActivityTimestamps(),
                _selectedFilter,
                _selectedFocus
            ) { lessons, activityTimestamps, filter, focus ->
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
                    val mergedTimestamps = LearningMetricsCalculator.mergeActivityTimestamps(
                        historyTimestamps = activityTimestamps,
                        growthRecords = growthRecords
                    )
                    val streak = LearningMetricsCalculator.computeStreakSummary(
                        activityTimestampsEpochMs = mergedTimestamps,
                        language = language,
                        nowEpochMs = clock()
                    )
                    val achievements = LearningMetricsCalculator.computeAchievements(
                        lessons = lessons,
                        streakSummary = streak
                    )
                    val nextQuest = allItems.firstOrNull { !it.quizCompleted || !it.decisionLabCompleted }
                    val thinkExercises = GrowthExperienceCatalog.thinkExercises(language)
                    val microExperiments = GrowthExperienceCatalog.microExperiments(language)

                    ChallengeUiState.Success(
                        language = language,
                        activeFilter = filter,
                        items = filtered,
                        totalChallenges = allItems.size,
                        quizzesCompletedCount = allItems.count { it.quizCompleted },
                        decisionLabsCompletedCount = allItems.count { it.decisionLabCompleted },
                        fullyCompletedCount = allItems.count { it.fullyCompleted },
                        streakSummary = streak,
                        achievements = achievements,
                        nextQuestLesson = nextQuest,
                        activeFocus = focus,
                        thinkExercises = thinkExercises,
                        microExperiments = microExperiments,
                        completedGrowthActions = growthById,
                        experimentsCompletedCount = growthRecords.count { it.pillar == GrowthPillar.DO },
                        thinkExercisesCompletedCount = growthRecords.count { it.pillar == GrowthPillar.THINK }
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

    fun selectFocus(focus: ActionCenterFocus) {
        _selectedFocus.value = focus
    }

    fun toggleGrowthAction(
        actionId: String,
        pillar: GrowthPillar,
        lessonId: String,
        note: String = ""
    ) {
        viewModelScope.launch {
            try {
                val current = (uiState.value as? ChallengeUiState.Success)
                    ?.completedGrowthActions
                    ?.containsKey(actionId) == true
                if (current && note.isBlank()) {
                    preferencesSource.removeGrowthAction(actionId)
                } else {
                    preferencesSource.recordGrowthAction(
                        GrowthActionRecord(
                            actionId = actionId,
                            pillar = pillar,
                            lessonId = lessonId,
                            timestampEpochMs = clock(),
                            note = note
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
                // Keep UI calm on local persistence failure.
            }
        }
    }

    fun retry() {
        reloadTrigger.value += 1
    }
}
