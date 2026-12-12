package com.cuya.daily.feature.home

import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.testutil.FakeOfflineLearningRepository
import com.cuya.daily.testutil.FakeUserPreferencesSource
import com.cuya.daily.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun homeState_emitsTwelveLessonsSixCategoriesAndDistinctSpotlight() = runTest {
        val repository = FakeOfflineLearningRepository()
        val prefs = FakeUserPreferencesSource()
        val viewModel = HomeViewModel(repository, prefs)

        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val success = viewModel.uiState.value as HomeUiState.Success
        assertEquals(AppLanguage.INDONESIAN, success.language)
        assertEquals(6, success.categories.size)
        assertEquals(12, success.totalLessonCount)
        assertEquals(0, success.completedLessonCount)
        assertNotNull(success.decisionLabSpotlight)
        assertNotEquals(success.recommendedLesson.id, success.decisionLabSpotlight?.id)
        assertTrue(success.isOfflineCoreActive)

        // Switch language to English and verify bilingual propagation
        prefs.setLanguage(AppLanguage.ENGLISH)
        val englishSuccess = viewModel.uiState.value as HomeUiState.Success
        assertEquals(AppLanguage.ENGLISH, englishSuccess.language)
        assertEquals("Digital Intelligence", englishSuccess.categories.first().title)
        job.cancel()
    }

    @Test
    fun emptyCatalog_emitsEmptyStateAndReadFailureEmitsError() = runTest {
        val emptyRepo = FakeOfflineLearningRepository(emptyCatalog = true)
        val emptyVm = HomeViewModel(emptyRepo, FakeUserPreferencesSource())
        val emptyJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            emptyVm.uiState.collect()
        }
        assertTrue(emptyVm.uiState.value is HomeUiState.Empty)
        emptyJob.cancel()

        val failingRepo = FakeOfflineLearningRepository().apply {
            readError = IllegalStateException("Corrupt read")
        }
        val errorVm = HomeViewModel(failingRepo, FakeUserPreferencesSource())
        val errJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            errorVm.uiState.collect()
        }
        assertTrue(errorVm.uiState.value is HomeUiState.Error)
        errJob.cancel()
    }
}
