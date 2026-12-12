package com.cuya.daily.feature.bookmarks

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
class BookmarksViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun removeAndUndoBookmark_restoresLessonSafely() = runTest {
        val repository = FakeOfflineLearningRepository()
        repository.toggleBookmark("di_01")
        val viewModel = BookmarksViewModel(repository, FakeUserPreferencesSource())

        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val initial = viewModel.uiState.value as BookmarksUiState.Success
        assertEquals(1, initial.bookmarks.size)

        viewModel.removeBookmark(initial.bookmarks.first())
        val empty = viewModel.uiState.value as BookmarksUiState.Empty
        assertNotNull(empty.undoPromptLessonTitle)

        viewModel.undoLastRemoval()
        val restored = viewModel.uiState.value as BookmarksUiState.Success
        assertEquals(1, restored.bookmarks.size)
        assertNull(restored.undoPromptLessonTitle)
        assertTrue(restored.bookmarks.first().isBookmarked)
        job.cancel()
    }

    @Test
    fun emptyBookmarksState_tracksCategoryFilterAccurately() = runTest {
        val repository = FakeOfflineLearningRepository()
        val viewModel = BookmarksViewModel(repository, FakeUserPreferencesSource())

        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val initialEmpty = viewModel.uiState.value as BookmarksUiState.Empty
        assertFalse(initialEmpty.hasCategoryFilter)

        repository.toggleBookmark("di_01")
        viewModel.selectCategoryFilter("money_entrepreneurship")
        val filteredEmpty = viewModel.uiState.value as BookmarksUiState.Empty
        assertTrue(filteredEmpty.hasCategoryFilter)

        viewModel.clearCategoryFilter()
        val unfilteredSuccess = viewModel.uiState.value as BookmarksUiState.Success
        assertEquals(1, unfilteredSuccess.bookmarks.size)
        job.cancel()
    }
}
