package com.cuya.daily.feature.lesson

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cuya.daily.core.domain.GrowthExperienceCatalog
import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.model.DecisionOption
import com.cuya.daily.core.model.GrowthActionRecord
import com.cuya.daily.core.model.GrowthPillar
import com.cuya.daily.core.model.LessonDetailModel
import com.cuya.daily.core.model.MicroExperimentSpec
import com.cuya.daily.core.model.ThinkExerciseSpec
import com.cuya.daily.core.model.TopicComparisonSpec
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
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class LessonStage {
    LEARN,
    QUIZ,
    DECISION_LAB,
    REFLECT
}

data class LessonInteractionState(
    val activeStage: LessonStage = LessonStage.LEARN,
    val selectedQuizAnswers: Map<String, Int> = emptyMap(),
    val quizSubmitted: Boolean = false,
    val lastQuizScore: Int? = null,
    val reflectionDraft: String = "",
    val hasEditedReflection: Boolean = false,
    val reflectionSavedAtMs: Long? = null,
    val isSavingAction: Boolean = false,
    val actionError: String? = null
)

sealed interface LessonUiState {
    data object Loading : LessonUiState
    data class NotFound(val lessonId: String) : LessonUiState
    data class Error(val message: String) : LessonUiState
    data class Success(
        val detail: LessonDetailModel,
        val interaction: LessonInteractionState,
        val language: AppLanguage,
        val readerFontScale: Float,
        val selectedDecisionOption: DecisionOption?,
        val allQuizQuestionsAnswered: Boolean,
        val comparisonSpec: TopicComparisonSpec? = null,
        val microExperiment: MicroExperimentSpec? = null,
        val experimentCompleted: Boolean = false,
        val experimentNote: String = "",
        val thinkExercise: ThinkExerciseSpec? = null,
        val thinkCompleted: Boolean = false,
        val thinkNote: String = ""
    ) : LessonUiState {
        val answeredQuizCount: Int
            get() = detail.quizQuestions.count { q ->
                interaction.selectedQuizAnswers.containsKey(q.id)
            }

        val canSaveReflection: Boolean
            get() = !interaction.isSavingAction &&
                interaction.reflectionDraft.trim() != detail.reflectionNote.orEmpty().trim()
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class LessonViewModel(
    private val lessonId: String,
    private val repository: OfflineLearningRepository,
    private val preferencesSource: UserPreferencesSource,
    private val clock: () -> Long = { System.currentTimeMillis() },
    initialStage: LessonStage = LessonStage.LEARN
) : ViewModel() {

    private val interactionState = MutableStateFlow(
        LessonInteractionState(activeStage = initialStage)
    )
    private val reloadTrigger = MutableStateFlow(0)

    private val prefsFlow = preferencesSource.preferencesFlow
        .distinctUntilChanged()

    val uiState: StateFlow<LessonUiState> = combine(
        prefsFlow,
        reloadTrigger
    ) { prefs, _ -> prefs }
        .flatMapLatest { prefs ->
            combine(
                repository.observeLessonDetail(lessonId, prefs.language),
                interactionState
            ) { detail, interaction ->
                buildSuccessOrNotFound(detail, interaction, prefs)
            }
                .onStart { emit(LessonUiState.Loading) }
                .catch { throwable ->
                    if (throwable is CancellationException) throw throwable
                    emit(
                        LessonUiState.Error(
                            message = throwable.message ?: "Failed to load lesson details."
                        )
                    )
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = LessonUiState.Loading
        )

    private fun buildSuccessOrNotFound(
        detail: LessonDetailModel?,
        interaction: LessonInteractionState,
        prefs: UserPreferences
    ): LessonUiState {
        if (detail == null) {
            return LessonUiState.NotFound(lessonId)
        }

        val effectiveInteraction = if (!interaction.hasEditedReflection &&
            interaction.reflectionDraft.isEmpty() &&
            interaction.reflectionSavedAtMs == null &&
            !detail.reflectionNote.isNullOrBlank()
        ) {
            interaction.copy(reflectionDraft = detail.reflectionNote)
        } else {
            interaction
        }

        val selectedDecision = detail.decisionScenario?.options?.firstOrNull {
            it.id == detail.selectedDecisionOptionId
        }
        val allAnswered = detail.quizQuestions.isNotEmpty() &&
            detail.quizQuestions.all { q -> effectiveInteraction.selectedQuizAnswers.containsKey(q.id) }

        val recordsById = prefs.parsedGrowthActions.associateBy { it.actionId }
        val comparison = GrowthExperienceCatalog.comparisonForLesson(detail.id, prefs.language)
        val experiment = GrowthExperienceCatalog.microExperiments(prefs.language)
            .firstOrNull { it.lessonId == detail.id }
        val experimentRecord = experiment?.let { recordsById[it.id] }
        val think = GrowthExperienceCatalog.thinkExercises(prefs.language)
            .firstOrNull { it.lessonId == detail.id }
        val thinkRecord = think?.let { recordsById[it.id] }

        return LessonUiState.Success(
            detail = detail,
            interaction = effectiveInteraction,
            language = prefs.language,
            readerFontScale = prefs.readerFontScale,
            selectedDecisionOption = selectedDecision,
            allQuizQuestionsAnswered = allAnswered,
            comparisonSpec = comparison,
            microExperiment = experiment,
            experimentCompleted = experimentRecord != null,
            experimentNote = experimentRecord?.note.orEmpty(),
            thinkExercise = think,
            thinkCompleted = thinkRecord != null,
            thinkNote = thinkRecord?.note.orEmpty()
        )
    }

    fun selectStage(stage: LessonStage) {
        interactionState.update { it.copy(activeStage = stage, actionError = null) }
    }

    fun selectQuizOption(questionId: String, optionIndex: Int) {
        interactionState.update { state ->
            state.copy(
                selectedQuizAnswers = state.selectedQuizAnswers + (questionId to optionIndex),
                actionError = null
            )
        }
    }

    fun resetQuizAttempt() {
        interactionState.update {
            it.copy(
                selectedQuizAnswers = emptyMap(),
                quizSubmitted = false,
                lastQuizScore = null,
                actionError = null
            )
        }
    }

    fun submitQuiz() {
        val current = uiState.value as? LessonUiState.Success ?: return
        if (current.interaction.quizSubmitted || current.interaction.isSavingAction) return
        val questions = current.detail.quizQuestions
        if (questions.isEmpty()) return

        val score = questions.count { q ->
            current.interaction.selectedQuizAnswers[q.id] == q.correctOptionIndex
        }
        val total = questions.size
        val summaryLabel = "${current.detail.title} ($score/$total)"

        runWriteAction(
            onSuccess = {
                interactionState.update {
                    it.copy(
                        quizSubmitted = true,
                        lastQuizScore = score
                    )
                }
            }
        ) {
            repository.submitQuizResult(
                lessonId = current.detail.id,
                score = score,
                totalQuestions = total,
                summaryLabel = summaryLabel
            )
        }
    }

    fun selectDecisionOption(optionId: String) {
        val current = uiState.value as? LessonUiState.Success ?: return
        if (current.interaction.isSavingAction || current.detail.selectedDecisionOptionId == optionId) {
            return
        }
        val option = current.detail.decisionScenario?.options?.firstOrNull { it.id == optionId }
            ?: return
        runWriteAction {
            repository.submitDecisionChoice(
                lessonId = current.detail.id,
                selectedOptionId = option.id,
                summaryLabel = "${current.detail.title}: ${option.label}"
            )
        }
    }

    fun toggleTopicExperiment(note: String = "") {
        val current = uiState.value as? LessonUiState.Success ?: return
        val experiment = current.microExperiment ?: return
        if (current.interaction.isSavingAction) return
        runWriteAction {
            if (current.experimentCompleted && note.isBlank()) {
                preferencesSource.removeGrowthAction(experiment.id)
            } else {
                preferencesSource.recordGrowthAction(
                    GrowthActionRecord(
                        actionId = experiment.id,
                        pillar = GrowthPillar.DO,
                        lessonId = current.detail.id,
                        timestampEpochMs = clock(),
                        note = note
                    )
                )
            }
        }
    }

    fun toggleTopicThinkExercise(note: String = "") {
        val current = uiState.value as? LessonUiState.Success ?: return
        val think = current.thinkExercise ?: return
        if (current.interaction.isSavingAction) return
        runWriteAction {
            if (current.thinkCompleted && note.isBlank()) {
                preferencesSource.removeGrowthAction(think.id)
            } else {
                preferencesSource.recordGrowthAction(
                    GrowthActionRecord(
                        actionId = think.id,
                        pillar = GrowthPillar.THINK,
                        lessonId = current.detail.id,
                        timestampEpochMs = clock(),
                        note = note
                    )
                )
            }
        }
    }

    fun onReflectionDraftChange(text: String) {
        interactionState.update {
            it.copy(
                reflectionDraft = text,
                hasEditedReflection = true,
                actionError = null
            )
        }
    }

    fun saveReflection() {
        val current = uiState.value as? LessonUiState.Success ?: return
        if (current.interaction.isSavingAction) return
        val note = current.interaction.reflectionDraft.trim()
        if (note == current.detail.reflectionNote.orEmpty().trim()) return
        runWriteAction(
            onSuccess = {
                interactionState.update {
                    it.copy(
                        reflectionDraft = note,
                        hasEditedReflection = false,
                        reflectionSavedAtMs = clock()
                    )
                }
            }
        ) {
            repository.saveReflectionNote(
                lessonId = current.detail.id,
                note = note,
                summaryLabel = current.detail.title
            )
        }
    }

    fun markCompleted() {
        val current = uiState.value as? LessonUiState.Success ?: return
        if (current.detail.isCompleted || current.interaction.isSavingAction) return
        runWriteAction {
            repository.markLessonCompleted(
                lessonId = current.detail.id,
                summaryLabel = current.detail.title
            )
        }
    }

    fun toggleBookmark() {
        val current = uiState.value as? LessonUiState.Success ?: return
        if (current.interaction.isSavingAction) return
        runWriteAction {
            repository.toggleBookmark(current.detail.id)
        }
    }

    fun dismissActionError() {
        interactionState.update { it.copy(actionError = null) }
    }

    fun dismissReflectionSavedNotice() {
        interactionState.update { it.copy(reflectionSavedAtMs = null) }
    }

    fun retry() {
        reloadTrigger.value += 1
    }

    private fun runWriteAction(
        onSuccess: () -> Unit = {},
        block: suspend () -> Unit
    ) {
        if (interactionState.value.isSavingAction) return
        interactionState.update { it.copy(isSavingAction = true, actionError = null) }
        viewModelScope.launch {
            try {
                block()
                interactionState.update { it.copy(isSavingAction = false) }
                onSuccess()
            } catch (e: CancellationException) {
                interactionState.update { it.copy(isSavingAction = false) }
                throw e
            } catch (t: Throwable) {
                interactionState.update {
                    it.copy(
                        isSavingAction = false,
                        actionError = t.message ?: "Failed to save learning activity locally."
                    )
                }
            }
        }
    }
}
