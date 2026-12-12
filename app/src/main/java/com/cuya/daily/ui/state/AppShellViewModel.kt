package com.cuya.daily.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.model.ThemeMode
import com.cuya.daily.core.preferences.UserPreferences
import com.cuya.daily.core.preferences.UserPreferencesSource
import com.cuya.daily.core.seed.OfflineContentSeeder
import com.cuya.daily.core.seed.SeedResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SeedUiState {
    data object Loading : SeedUiState
    data class Ready(val lessonCount: Int, val contentVersion: Int) : SeedUiState
    data class Error(val message: String) : SeedUiState
}

data class AppShellUiState(
    val preferences: UserPreferences = UserPreferences(),
    val seedState: SeedUiState = SeedUiState.Loading,
    val isOfflineCoreOnly: Boolean = true
)

class AppShellViewModel(
    private val preferencesSource: UserPreferencesSource,
    private val seedRunner: suspend () -> SeedResult
) : ViewModel() {

    constructor(
        preferencesSource: UserPreferencesSource,
        contentSeeder: OfflineContentSeeder
    ) : this(
        preferencesSource = preferencesSource,
        seedRunner = { contentSeeder.ensureCoreContentSeeded() }
    )

    private val seedState = MutableStateFlow<SeedUiState>(SeedUiState.Loading)

    val uiState: StateFlow<AppShellUiState> = combine(
        preferencesSource.preferencesFlow,
        seedState
    ) { prefs, seed ->
        AppShellUiState(
            preferences = prefs,
            seedState = seed,
            isOfflineCoreOnly = true
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppShellUiState()
    )

    init {
        ensureSeeded()
    }

    fun retrySeed() {
        ensureSeeded()
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            preferencesSource.setOnboardingCompleted(true)
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferencesSource.setLanguage(language)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            preferencesSource.setThemeMode(mode)
        }
    }

    fun setLearnerName(name: String) {
        viewModelScope.launch {
            preferencesSource.setLearnerName(name)
        }
    }

    fun setDailyGoalMinutes(minutes: Int) {
        viewModelScope.launch {
            preferencesSource.setDailyGoalMinutes(minutes)
        }
    }

    private fun ensureSeeded() {
        viewModelScope.launch {
            seedState.value = SeedUiState.Loading
            try {
                when (val result = seedRunner()) {
                    is SeedResult.Seeded -> {
                        seedState.value = SeedUiState.Ready(
                            lessonCount = result.lessonCount,
                            contentVersion = result.contentVersion
                        )
                    }
                    is SeedResult.AlreadyUpToDate -> {
                        seedState.value = SeedUiState.Ready(
                            lessonCount = result.lessonCount,
                            contentVersion = result.contentVersion
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                seedState.value = SeedUiState.Error(
                    message = t.message ?: "Failed to prepare local offline learning catalog."
                )
            }
        }
    }
}
