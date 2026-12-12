package com.cuya.daily.ui.state

import com.cuya.daily.core.seed.SeedResult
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
class AppShellViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun init_runsSeederAndTransitionsToReady() = runTest {
        val prefs = FakeUserPreferencesSource()
        val viewModel = AppShellViewModel(
            preferencesSource = prefs,
            seedRunner = { SeedResult.Seeded(lessonCount = 12, contentVersion = 1) }
        )

        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val state = viewModel.uiState.value
        assertTrue(state.seedState is SeedUiState.Ready)
        val ready = state.seedState as SeedUiState.Ready
        assertEquals(12, ready.lessonCount)
        assertEquals(1, ready.contentVersion)
        assertTrue(state.isOfflineCoreOnly)
        job.cancel()
    }

    @Test
    fun seedFailure_exposesErrorAndRetryRecovers() = runTest {
        var attempts = 0
        val viewModel = AppShellViewModel(
            preferencesSource = FakeUserPreferencesSource(),
            seedRunner = {
                attempts += 1
                if (attempts == 1) {
                    throw IllegalStateException("Disk temporarily busy")
                }
                SeedResult.AlreadyUpToDate(lessonCount = 12, contentVersion = 1)
            }
        )

        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        assertTrue(viewModel.uiState.value.seedState is SeedUiState.Error)
        viewModel.retrySeed()
        assertTrue(viewModel.uiState.value.seedState is SeedUiState.Ready)
        job.cancel()
    }

    @Test
    fun completeOnboarding_persistsFlag() = runTest {
        val prefs = FakeUserPreferencesSource()
        val viewModel = AppShellViewModel(
            preferencesSource = prefs,
            seedRunner = { SeedResult.AlreadyUpToDate(12, 1) }
        )

        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.completeOnboarding()
        assertTrue(viewModel.uiState.value.preferences.onboardingCompleted)
        job.cancel()
    }

    @Test
    fun onboardingSetup_updatesLanguageAndThemeImmediately() = runTest {
        val prefs = FakeUserPreferencesSource()
        val viewModel = AppShellViewModel(
            preferencesSource = prefs,
            seedRunner = { SeedResult.AlreadyUpToDate(12, 1) }
        )

        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.setLanguage(com.cuya.daily.core.model.AppLanguage.ENGLISH)
        viewModel.setThemeMode(com.cuya.daily.core.model.ThemeMode.DARK)

        assertEquals(
            com.cuya.daily.core.model.AppLanguage.ENGLISH,
            viewModel.uiState.value.preferences.language
        )
        assertEquals(
            com.cuya.daily.core.model.ThemeMode.DARK,
            viewModel.uiState.value.preferences.themeMode
        )
        job.cancel()
    }
}
