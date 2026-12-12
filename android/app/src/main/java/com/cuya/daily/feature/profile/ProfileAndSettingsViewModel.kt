package com.cuya.daily.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.model.ThemeMode
import com.cuya.daily.core.preferences.UserPreferences
import com.cuya.daily.core.preferences.UserPreferencesSource
import com.cuya.daily.core.repository.OfflineLearningRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private data class SettingsActionState(
    val isConfirmingWipe: Boolean = false,
    val isProcessing: Boolean = false,
    val actionError: String? = null,
    val preferencesResetAtMs: Long? = null,
    val privateDataClearedAtMs: Long? = null
)

sealed interface ProfileSettingsUiState {
    data object Loading : ProfileSettingsUiState
    data class Error(val message: String) : ProfileSettingsUiState
    data class Success(
        val preferences: UserPreferences,
        val completedLessonCount: Int,
        val bookmarkCount: Int,
        val isLocalOnlyProfile: Boolean = true,
        val isConfirmingWipe: Boolean = false,
        val isProcessing: Boolean = false,
        val actionError: String? = null,
        val preferencesResetAtMs: Long? = null,
        val privateDataClearedAtMs: Long? = null
    ) : ProfileSettingsUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileAndSettingsViewModel(
    private val preferencesSource: UserPreferencesSource,
    private val repository: OfflineLearningRepository,
    private val clock: () -> Long = { System.currentTimeMillis() }
) : ViewModel() {

    private val actionState = MutableStateFlow(SettingsActionState())
    private val reloadTrigger = MutableStateFlow(0)

    val uiState: StateFlow<ProfileSettingsUiState> = reloadTrigger
        .flatMapLatest {
            combine(
                preferencesSource.preferencesFlow,
                repository.observeCompletedLessonCount(),
                repository.observeBookmarkCount(),
                actionState
            ) { prefs, completedCount, bookmarkCount, action ->
                ProfileSettingsUiState.Success(
                    preferences = prefs,
                    completedLessonCount = completedCount,
                    bookmarkCount = bookmarkCount,
                    isLocalOnlyProfile = true,
                    isConfirmingWipe = action.isConfirmingWipe,
                    isProcessing = action.isProcessing,
                    actionError = action.actionError,
                    preferencesResetAtMs = action.preferencesResetAtMs,
                    privateDataClearedAtMs = action.privateDataClearedAtMs
                ) as ProfileSettingsUiState
            }
                .onStart { emit(ProfileSettingsUiState.Loading) }
                .catch { throwable ->
                    if (throwable is CancellationException) throw throwable
                    emit(
                        ProfileSettingsUiState.Error(
                            message = throwable.message ?: "Unable to load profile and preferences."
                        )
                    )
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ProfileSettingsUiState.Loading
        )

    fun setThemeMode(mode: ThemeMode) {
        runSettingUpdate { preferencesSource.setThemeMode(mode) }
    }

    fun setLanguage(language: AppLanguage) {
        runSettingUpdate { preferencesSource.setLanguage(language) }
    }

    fun setReaderFontScale(scale: Float) {
        val clamped = scale.coerceIn(UserPreferences.MIN_FONT_SCALE, UserPreferences.MAX_FONT_SCALE)
        val currentScale = (uiState.value as? ProfileSettingsUiState.Success)
            ?.preferences
            ?.readerFontScale
        if (currentScale != null && kotlin.math.abs(currentScale - clamped) < 0.001f) return
        runSettingUpdate { preferencesSource.setReaderFontScale(clamped) }
    }

    fun setOnlineExplorerOptIn(enabled: Boolean) {
        runSettingUpdate { preferencesSource.setOnlineExplorerEnabled(enabled) }
    }

    fun setAiCompanionOptIn(enabled: Boolean) {
        runSettingUpdate { preferencesSource.setAiCompanionEnabled(enabled) }
    }

    fun resetPreferencesToDefault() {
        runSettingUpdate {
            preferencesSource.resetPrivacyAndPreferences()
            actionState.update { it.copy(preferencesResetAtMs = clock()) }
        }
    }

    fun requestWipePrivateData() {
        actionState.update { it.copy(isConfirmingWipe = true, actionError = null) }
    }

    fun cancelWipePrivateData() {
        actionState.update { it.copy(isConfirmingWipe = false) }
    }

    fun confirmWipePrivateData() {
        viewModelScope.launch {
            actionState.update { it.copy(isProcessing = true, actionError = null) }
            try {
                repository.clearAllPrivateData()
                actionState.update {
                    it.copy(
                        isConfirmingWipe = false,
                        isProcessing = false,
                        privateDataClearedAtMs = clock()
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                actionState.update {
                    it.copy(
                        isProcessing = false,
                        actionError = t.message ?: "Failed to erase private local records."
                    )
                }
            }
        }
    }

    fun dismissActionError() {
        actionState.update { it.copy(actionError = null) }
    }

    fun dismissPreferencesResetNotice() {
        actionState.update { it.copy(preferencesResetAtMs = null) }
    }

    fun dismissPrivateDataClearedNotice() {
        actionState.update { it.copy(privateDataClearedAtMs = null) }
    }

    fun retry() {
        reloadTrigger.value += 1
    }

    private fun runSettingUpdate(block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                actionState.update { it.copy(actionError = null) }
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                actionState.update {
                    it.copy(actionError = t.message ?: "Unable to save preference locally.")
                }
            }
        }
    }
}
