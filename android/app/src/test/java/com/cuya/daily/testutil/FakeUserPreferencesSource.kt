package com.cuya.daily.testutil

import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.model.ThemeMode
import com.cuya.daily.core.preferences.UserPreferences
import com.cuya.daily.core.preferences.UserPreferencesSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class FakeUserPreferencesSource(
    initial: UserPreferences = UserPreferences()
) : UserPreferencesSource {

    private val state = MutableStateFlow(initial)
    override val preferencesFlow: Flow<UserPreferences> = state.asStateFlow()

    var shouldThrowOnWrite: Throwable? = null

    override suspend fun setThemeMode(mode: ThemeMode) {
        shouldThrowOnWrite?.let { throw it }
        state.update { it.copy(themeMode = mode) }
    }

    override suspend fun setLanguage(language: AppLanguage) {
        shouldThrowOnWrite?.let { throw it }
        state.update { it.copy(language = language) }
    }

    override suspend fun setReaderFontScale(scale: Float) {
        shouldThrowOnWrite?.let { throw it }
        val clamped = scale.coerceIn(UserPreferences.MIN_FONT_SCALE, UserPreferences.MAX_FONT_SCALE)
        state.update { it.copy(readerFontScale = clamped) }
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        shouldThrowOnWrite?.let { throw it }
        state.update { it.copy(onboardingCompleted = completed) }
    }

    override suspend fun setOnlineExplorerEnabled(enabled: Boolean) {
        shouldThrowOnWrite?.let { throw it }
        state.update { it.copy(onlineExplorerEnabled = enabled) }
    }

    override suspend fun setAiCompanionEnabled(enabled: Boolean) {
        shouldThrowOnWrite?.let { throw it }
        state.update { it.copy(aiCompanionEnabled = enabled) }
    }

    override suspend fun resetPrivacyAndPreferences() {
        shouldThrowOnWrite?.let { throw it }
        val wasOnboarded = state.value.onboardingCompleted
        state.value = UserPreferences(onboardingCompleted = wasOnboarded)
    }
}
