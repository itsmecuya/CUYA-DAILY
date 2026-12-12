package com.cuya.daily.feature.progress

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
class ProgressViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun completionAndPrivateWipe_updateMasteryPercentageAndHistory() = runTest {
        val repository = FakeOfflineLearningRepository()
        val viewModel = ProgressViewModel(repository, FakeUserPreferencesSource())

        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        repository.markLessonCompleted("di_01", "Literasi Informasi")
        repository.toggleBookmark("di_02")

        val updated = viewModel.uiState.value as ProgressUiState.Success
        assertEquals(1, updated.completedLessonCount)
        assertEquals(12, updated.totalLessonCount)
        assertEquals(1, updated.bookmarkCount)
        assertEquals(8, updated.masteryPercentage)
        assertEquals(1, updated.recentHistory.size)

        viewModel.requestWipeConfirmation()
        assertTrue((viewModel.uiState.value as ProgressUiState.Success).isConfirmingWipe)

        viewModel.confirmWipePrivateData()
        val wiped = viewModel.uiState.value as ProgressUiState.Success
        assertFalse(wiped.isConfirmingWipe)
        assertEquals(0, wiped.completedLessonCount)
        assertEquals(0, wiped.bookmarkCount)
        assertTrue(wiped.recentHistory.isEmpty())
        assertNotNull(wiped.wipeCompletedAtMs)

        viewModel.dismissWipeNotice()
        val dismissed = viewModel.uiState.value as ProgressUiState.Success
        assertNull(dismissed.wipeCompletedAtMs)
        job.cancel()
    }
}
