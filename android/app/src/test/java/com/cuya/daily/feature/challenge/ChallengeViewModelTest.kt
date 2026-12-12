package com.cuya.daily.feature.challenge

import com.cuya.daily.testutil.FakeOfflineLearningRepository
import com.cuya.daily.testutil.FakeUserPreferencesSource
import com.cuya.daily.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ChallengeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun filtersTrackQuizAndDecisionLabCompletionSeparately() = runTest {
        val repository = FakeOfflineLearningRepository()
        val viewModel = ChallengeViewModel(repository, FakeUserPreferencesSource())

        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        // Initially no challenges completed -> COMPLETED filter should be Empty
        viewModel.selectFilter(ChallengeFilter.COMPLETED)
        assertTrue(viewModel.uiState.value is ChallengeUiState.Empty)

        // Complete quiz and Decision Lab for di_01
        repository.submitQuizResult("di_01", score = 4, totalQuestions = 4, summaryLabel = "di_01 (4/4)")
        repository.submitDecisionChoice("di_01", selectedOptionId = "opt_a", summaryLabel = "di_01: opt_a")

        val completedState = viewModel.uiState.value as ChallengeUiState.Success
        assertEquals(1, completedState.items.size)
        assertEquals("di_01", completedState.items.first().lesson.id)
        assertEquals(1, completedState.quizzesCompletedCount)
        assertEquals(1, completedState.decisionLabsCompletedCount)

        viewModel.selectFilter(ChallengeFilter.PENDING_QUIZ)
        val pendingQuiz = viewModel.uiState.value as ChallengeUiState.Success
        assertEquals(11, pendingQuiz.items.size)
        job.cancel()
    }

    @Test
    fun decisionLabStatus_remainsAccurateEvenWhenHistoryExceedsTwoHundredRows() = runTest {
        val repository = FakeOfflineLearningRepository()
        repository.submitDecisionChoice("di_01", selectedOptionId = "opt_a", summaryLabel = "di_01: opt_a")

        repeat(210) { idx ->
            repository.saveReflectionNote("di_02", "Note $idx", "di_02")
        }

        val viewModel = ChallengeViewModel(repository, FakeUserPreferencesSource())
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val state = viewModel.uiState.value as ChallengeUiState.Success
        assertEquals(1, state.decisionLabsCompletedCount)
        assertTrue(state.items.first { it.lesson.id == "di_01" }.decisionLabCompleted)
        job.cancel()
    }
}
