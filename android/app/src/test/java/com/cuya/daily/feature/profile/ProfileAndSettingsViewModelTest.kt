package com.cuya.daily.feature.profile

import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.model.ThemeMode
import com.cuya.daily.core.preferences.UserPreferences
import com.cuya.daily.testutil.FakeOfflineLearningRepository
import com.cuya.daily.testutil.FakeUserPreferencesSource
import com.cuya.daily.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileAndSettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun themeLanguageAndFontScale_clampAndPersistCleanly() = runTest {
        val prefs = FakeUserPreferencesSource(
            initial = UserPreferences(onboardingCompleted = true)
        )
        val repository = FakeOfflineLearningRepository()
        val viewModel = ProfileAndSettingsViewModel(prefs, repository)

        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.setThemeMode(ThemeMode.DARK)
        viewModel.setLanguage(AppLanguage.ENGLISH)
        viewModel.setReaderFontScale(2.5f)
        viewModel.setOnlineExplorerOptIn(true)
        viewModel.setAiCompanionOptIn(true)

        val updated = viewModel.uiState.value as ProfileSettingsUiState.Success
        assertEquals(ThemeMode.DARK, updated.preferences.themeMode)
        assertEquals(AppLanguage.ENGLISH, updated.preferences.language)
        assertEquals(UserPreferences.MAX_FONT_SCALE, updated.preferences.readerFontScale, 0.001f)
        assertTrue(updated.preferences.onlineExplorerEnabled)
        assertTrue(updated.preferences.aiCompanionEnabled)
        assertTrue(updated.isLocalOnlyProfile)

        viewModel.resetPreferencesToDefault()
        val reset = viewModel.uiState.value as ProfileSettingsUiState.Success
        assertEquals(ThemeMode.SYSTEM, reset.preferences.themeMode)
        assertEquals(AppLanguage.INDONESIAN, reset.preferences.language)
        assertEquals(1.0f, reset.preferences.readerFontScale, 0.001f)
        assertTrue(reset.preferences.onboardingCompleted)
        assertNotNull(reset.preferencesResetAtMs)

        viewModel.dismissPreferencesResetNotice()
        assertNull((viewModel.uiState.value as ProfileSettingsUiState.Success).preferencesResetAtMs)

        viewModel.requestWipePrivateData()
        viewModel.confirmWipePrivateData()
        val wiped = viewModel.uiState.value as ProfileSettingsUiState.Success
        assertNotNull(wiped.privateDataClearedAtMs)

        viewModel.dismissPrivateDataClearedNotice()
        assertNull((viewModel.uiState.value as ProfileSettingsUiState.Success).privateDataClearedAtMs)

        viewModel.retry()
        assertTrue(viewModel.uiState.value is ProfileSettingsUiState.Success)
        job.cancel()
    }
}
