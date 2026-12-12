package com.cuya.daily.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cuya.daily.core.domain.GrowthExperienceCatalog
import com.cuya.daily.core.domain.LearningMetricsCalculator
import com.cuya.daily.core.model.AchievementMilestone
import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.model.CategorySummary
import com.cuya.daily.core.model.DailyGrowthMission
import com.cuya.daily.core.model.DailyInsightModel
import com.cuya.daily.core.model.LearnerRank
import com.cuya.daily.core.model.LearningStreakSummary
import com.cuya.daily.core.model.LessonSummary
import com.cuya.daily.core.model.VisualDiscoveryHighlight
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
        val isOfflineCoreActive: Boolean = true,
        val isMissionInProgress: Boolean = false,
        val learnerName: String = "",
        val dailyGoalMinutes: Int = UserPreferences.DEFAULT_DAILY_GOAL_MINUTES,
        val hourOfDay: Int = 9,
        val streakSummary: LearningStreakSummary = LearningStreakSummary(),
        val dailyInsight: DailyInsightModel? = null,
        val achievements: List<AchievementMilestone> = emptyList(),
        val learnerRank: LearnerRank = LearnerRank(level = 1, completedCount = 0, nextTargetCount = 1),
        val dailyMissions: List<DailyGrowthMission> = emptyList(),
        val primaryMission: DailyGrowthMission? = null,
        val dailyVisualDiscovery: VisualDiscoveryHighlight? = null,
        val completedGrowthActionIds: Set<String> = emptySet()
    ) : HomeUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val repository: OfflineLearningRepository,
    private val preferencesSource: UserPreferencesSource,
    private val clock: () -> Long = { System.currentTimeMillis() }
) : ViewModel() {

    private data class HomePrefsTuple(
        val language: AppLanguage,
        val learnerName: String,
        val dailyGoalMinutes: Int,
        val growthActionLogs: Set<String>
    )

    private val reloadTrigger = MutableStateFlow(0)

    val uiState: StateFlow<HomeUiState> = combine(
        preferencesSource.preferencesFlow
            .map {
                HomePrefsTuple(
                    language = it.language,
                    learnerName = it.learnerName,
                    dailyGoalMinutes = it.dailyGoalMinutes,
                    growthActionLogs = it.growthActionLogs
                )
            }
            .distinctUntilChanged(),
        reloadTrigger
    ) { prefsTuple, _ -> prefsTuple }
        .flatMapLatest { prefsTuple ->
            val language = prefsTuple.language
            val parsedGrowthRecords = UserPreferences(growthActionLogs = prefsTuple.growthActionLogs).parsedGrowthActions
            combine(
                repository.observeCategorySummaries(language),
                repository.searchLessonsOffline(query = "", language = language),
                repository.observeCompletedLessonCount(),
                repository.observeBookmarkCount(),
                repository.observeActivityTimestamps(),
                repository.observeDailyInsights(language)
            ) { flows ->
                @Suppress("UNCHECKED_CAST")
                val categories = flows[0] as List<CategorySummary>
                @Suppress("UNCHECKED_CAST")
                val lessons = flows[1] as List<LessonSummary>
                val completedCount = flows[2] as Int
                val bookmarkCount = flows[3] as Int
                @Suppress("UNCHECKED_CAST")
                val activityTimestamps = flows[4] as List<Long>
                @Suppress("UNCHECKED_CAST")
                val insights = flows[5] as List<DailyInsightModel>

                if (lessons.isEmpty() && categories.isEmpty()) {
                    HomeUiState.Empty
                } else {
                    val nowMs = clock()
                    val dayIdx = LearningMetricsCalculator.dayKey(nowMs).coerceAtLeast(0L)
                    val totalCount = lessons.size.coerceAtLeast(categories.sumOf { it.totalLessons })
                    val missionPair = LearningMetricsCalculator.pickMissionLesson(lessons)
                    val recommended = missionPair?.first ?: lessons.first()
                    val isMissionInProgress = missionPair?.second ?: false
                    val spotlight = selectDecisionLabSpotlight(lessons, recommended.id)
                    val ratio = if (totalCount > 0) {
                        (completedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                    val mergedTimestamps = LearningMetricsCalculator.mergeActivityTimestamps(
                        historyTimestamps = activityTimestamps,
                        growthRecords = parsedGrowthRecords
                    )
                    val streak = LearningMetricsCalculator.computeStreakSummary(
                        activityTimestampsEpochMs = mergedTimestamps,
                        language = language,
                        nowEpochMs = nowMs
                    )
                    val achievements = LearningMetricsCalculator.computeAchievements(
                        lessons = lessons,
                        streakSummary = streak
                    )
                    val rank = LearningMetricsCalculator.computeRank(completedCount, totalCount)
                    val insight = LearningMetricsCalculator.pickDailyInsight(
                        insights = insights,
                        nowEpochMs = nowMs
                    )
                    val completedActionIds = parsedGrowthRecords.mapTo(HashSet()) { it.actionId }
                    val dailyMissions = GrowthExperienceCatalog.buildDailyMissions(
                        lessons = lessons,
                        completedActionIds = completedActionIds,
                        language = language,
                        dayIndex = dayIdx
                    )
                    val primaryMission = LearningMetricsCalculator.pickPrimaryGrowthMission(
                        missions = dailyMissions,
                        nowEpochMs = nowMs
                    )
                    val visualDiscovery = LearningMetricsCalculator.pickDailyVisualDiscovery(
                        language = language,
                        nowEpochMs = nowMs
                    )

                    HomeUiState.Success(
                        language = language,
                        recommendedLesson = recommended,
                        decisionLabSpotlight = spotlight,
                        categories = categories,
                        completedLessonCount = completedCount,
                        totalLessonCount = totalCount,
                        bookmarkCount = bookmarkCount,
                        overallProgressRatio = ratio,
                        isOfflineCoreActive = true,
                        isMissionInProgress = isMissionInProgress,
                        learnerName = prefsTuple.learnerName,
                        dailyGoalMinutes = prefsTuple.dailyGoalMinutes,
                        hourOfDay = LearningMetricsCalculator.currentHourOfDay(nowMs),
                        streakSummary = streak,
                        dailyInsight = insight,
                        achievements = achievements,
                        learnerRank = rank,
                        dailyMissions = dailyMissions,
                        primaryMission = primaryMission,
                        dailyVisualDiscovery = visualDiscovery,
                        completedGrowthActionIds = completedActionIds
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

    private fun selectDecisionLabSpotlight(
        lessons: List<LessonSummary>,
        excludeLessonId: String
    ): LessonSummary? {
        return lessons.firstOrNull { !it.isDecisionLabCompleted && it.id != excludeLessonId }
            ?: lessons.firstOrNull { !it.isCompleted && it.id != excludeLessonId }
            ?: lessons.firstOrNull { it.id != excludeLessonId }
            ?: lessons.firstOrNull()
    }
}
