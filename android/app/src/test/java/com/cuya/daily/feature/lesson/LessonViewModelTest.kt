package com.cuya.daily.feature.lesson

import com.cuya.daily.testutil.FakeOfflineLearningRepository
import com.cuya.daily.testutil.FakeUserPreferencesSource
import com.cuya.daily.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LessonViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun quizDecisionLabReflectionAndCompletion_updatePersistedState() = runTest {
        val repository = FakeOfflineLearningRepository()
        val viewModel = LessonViewModel(
            lessonId = "di_01",
            repository = repository,
            preferencesSource = FakeUserPreferencesSource()
        )

        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val loaded = viewModel.uiState.value as LessonUiState.Success
        val questions = loaded.detail.quizQuestions
        assertEquals(4, questions.size)
        assertEquals(0, loaded.answeredQuizCount)
        assertFalse(loaded.canSaveReflection)

        // Answer all quiz questions correctly
        questions.forEach { q ->
            viewModel.selectQuizOption(q.id, q.correctOptionIndex)
        }
        val answered = viewModel.uiState.value as LessonUiState.Success
        assertEquals(4, answered.answeredQuizCount)
        assertTrue(answered.allQuizQuestionsAnswered)

        viewModel.submitQuiz()
        val afterQuiz = viewModel.uiState.value as LessonUiState.Success
        assertTrue(afterQuiz.interaction.quizSubmitted)
        assertEquals(4, afterQuiz.interaction.lastQuizScore)
        assertEquals(4, afterQuiz.detail.bestQuizScore)

        // Decision Lab 1-step choice
        val optionId = afterQuiz.detail.decisionScenario!!.options.first().id
        viewModel.selectDecisionOption(optionId)
        val afterDecision = viewModel.uiState.value as LessonUiState.Success
        assertEquals(optionId, afterDecision.detail.selectedDecisionOptionId)
        assertNotNull(afterDecision.selectedDecisionOption)

        // Reflection note + completion
        viewModel.onReflectionDraftChange("Selalu verifikasi sumber sebelum membagikan.")
        viewModel.saveReflection()
        viewModel.markCompleted()

        val completed = viewModel.uiState.value as LessonUiState.Success
        assertEquals("Selalu verifikasi sumber sebelum membagikan.", completed.detail.reflectionNote)
        assertTrue(completed.detail.isCompleted)
        job.cancel()
    }

    @Test
    fun unknownLessonId_emitsNotFoundState() = runTest {
        val viewModel = LessonViewModel(
            lessonId = "missing_lesson",
            repository = FakeOfflineLearningRepository(),
            preferencesSource = FakeUserPreferencesSource()
        )

        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        assertTrue(viewModel.uiState.value is LessonUiState.NotFound)
        job.cancel()
    }

    @Test
    fun initialStage_opensRequestedStageDirectly() = runTest {
        val viewModel = LessonViewModel(
            lessonId = "di_01",
            repository = FakeOfflineLearningRepository(),
            preferencesSource = FakeUserPreferencesSource(),
            initialStage = LessonStage.DECISION_LAB
        )

        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val state = viewModel.uiState.value as LessonUiState.Success
        assertEquals(LessonStage.DECISION_LAB, state.interaction.activeStage)
        job.cancel()
    }

    @Test
    fun repeatedActions_doNotCreateDuplicateHistoryEntries() = runTest {
        val repository = FakeOfflineLearningRepository()
        val viewModel = LessonViewModel(
            lessonId = "di_01",
            repository = repository,
            preferencesSource = FakeUserPreferencesSource()
        )

        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val loaded = viewModel.uiState.value as LessonUiState.Success
        loaded.detail.quizQuestions.forEach { q ->
            viewModel.selectQuizOption(q.id, q.correctOptionIndex)
        }
        viewModel.submitQuiz()
        viewModel.submitQuiz()

        val optionId = loaded.detail.decisionScenario!!.options.first().id
        viewModel.selectDecisionOption(optionId)
        viewModel.selectDecisionOption(optionId)

        viewModel.markCompleted()
        viewModel.markCompleted()

        var historySize = 0
        val histJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            repository.observeRecentHistory(
                com.cuya.daily.core.model.AppLanguage.INDONESIAN,
                limit = 20
            ).collect { list -> historySize = list.size }
        }
        assertEquals(3, historySize)
        histJob.cancel()
        job.cancel()
    }

    @Test
    fun clearingSavedReflection_keepsDraftEmptyAndConsumesNotice() = runTest {
        val repository = FakeOfflineLearningRepository()
        repository.saveReflectionNote("di_01", "Catatan awal", "di_01")

        val viewModel = LessonViewModel(
            lessonId = "di_01",
            repository = repository,
            preferencesSource = FakeUserPreferencesSource()
        )
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val initial = viewModel.uiState.value as LessonUiState.Success
        assertEquals("Catatan awal", initial.interaction.reflectionDraft)
        assertFalse(initial.canSaveReflection)

        viewModel.onReflectionDraftChange("")
        assertTrue((viewModel.uiState.value as LessonUiState.Success).canSaveReflection)
        viewModel.saveReflection()

        val afterSave = viewModel.uiState.value as LessonUiState.Success
        assertEquals("", afterSave.interaction.reflectionDraft)
        assertNotNull(afterSave.interaction.reflectionSavedAtMs)
        assertFalse(afterSave.canSaveReflection)

        viewModel.dismissReflectionSavedNotice()
        val afterDismiss = viewModel.uiState.value as LessonUiState.Success
        assertNull(afterDismiss.interaction.reflectionSavedAtMs)
        job.cancel()
    }
}
