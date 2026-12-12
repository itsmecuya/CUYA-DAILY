package com.cuya.daily.feature.learn

import com.cuya.daily.core.model.LearningCategoryId
import com.cuya.daily.testutil.FakeOfflineLearningRepository
import com.cuya.daily.testutil.FakeUserPreferencesSource
import com.cuya.daily.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LearnViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun categoryFilterAndSearchDebounce_filterLessonsAccurately() = runTest {
        val repository = FakeOfflineLearningRepository()
        val viewModel = LearnViewModel(repository, FakeUserPreferencesSource())

        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        advanceTimeBy(250)
        advanceUntilIdle()
        val initial = viewModel.uiState.value as LearnUiState.Success
        assertEquals(12, initial.lessons.size)

        viewModel.onSelectCategory(LearningCategoryId.DIGITAL_INTELLIGENCE.slug)
        advanceUntilIdle()
        val filtered = viewModel.uiState.value as LearnUiState.Success
        assertEquals(2, filtered.lessons.size)
        assertTrue(filtered.lessons.all { it.categoryId == LearningCategoryId.DIGITAL_INTELLIGENCE.slug })

        viewModel.onSearchQueryChange("zzzz_tidak_ada")
        advanceTimeBy(250)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is LearnUiState.Empty)

        viewModel.clearFilters()
        advanceTimeBy(250)
        advanceUntilIdle()
        val reset = viewModel.uiState.value as LearnUiState.Success
        assertEquals(12, reset.lessons.size)

        viewModel.applyCategoryFilter(LearningCategoryId.SCIENCE_TECHNOLOGY.slug)
        viewModel.applyCategoryFilter(LearningCategoryId.SCIENCE_TECHNOLOGY.slug)
        advanceUntilIdle()
        val exact = viewModel.uiState.value as LearnUiState.Success
        assertEquals(2, exact.lessons.size)
        assertEquals(LearningCategoryId.SCIENCE_TECHNOLOGY.slug, exact.selectedCategoryId)

        viewModel.onSearchQueryChange("zzzz_tidak_ada")
        advanceTimeBy(250)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is LearnUiState.Empty)

        viewModel.openCategoryFromOverview(LearningCategoryId.DIGITAL_INTELLIGENCE.slug)
        advanceUntilIdle()
        val jumped = viewModel.uiState.value as LearnUiState.Success
        assertEquals("", jumped.searchQuery)
        assertEquals(LearningCategoryId.DIGITAL_INTELLIGENCE.slug, jumped.selectedCategoryId)
        assertEquals(2, jumped.lessons.size)
        job.cancel()
    }
}
