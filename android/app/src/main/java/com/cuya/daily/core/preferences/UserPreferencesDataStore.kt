package com.cuya.daily.core.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.cuyaPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "cuya_daily_user_prefs"
)

interface UserPreferencesSource {
    val preferencesFlow: Flow<UserPreferences>
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setLanguage(language: AppLanguage)
    suspend fun setReaderFontScale(scale: Float)
    suspend fun setOnboardingCompleted(completed: Boolean)
    suspend fun setOnlineExplorerEnabled(enabled: Boolean)
    suspend fun setAiCompanionEnabled(enabled: Boolean)
    suspend fun resetPrivacyAndPreferences()
}

class UserPreferencesDataStore(
    context: Context
) : UserPreferencesSource {
    private val appContext: Context = context.applicationContext

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val READER_FONT_SCALE = floatPreferencesKey("reader_font_scale")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val ONLINE_EXPLORER_ENABLED = booleanPreferencesKey("online_explorer_enabled")
        val AI_COMPANION_ENABLED = booleanPreferencesKey("ai_companion_enabled")
    }

    override val preferencesFlow: Flow<UserPreferences> = appContext.cuyaPreferencesDataStore.data
        .catch { throwable ->
            if (throwable is IOException) {
                emit(emptyPreferences())
            } else {
                throw throwable
            }
        }
        .map { prefs ->
            UserPreferences(
                themeMode = ThemeMode.fromName(prefs[Keys.THEME_MODE]),
                language = AppLanguage.fromCode(prefs[Keys.LANGUAGE_CODE]),
                readerFontScale = (prefs[Keys.READER_FONT_SCALE] ?: 1.0f)
                    .coerceIn(UserPreferences.MIN_FONT_SCALE, UserPreferences.MAX_FONT_SCALE),
                onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
                onlineExplorerEnabled = prefs[Keys.ONLINE_EXPLORER_ENABLED] ?: false,
                aiCompanionEnabled = prefs[Keys.AI_COMPANION_ENABLED] ?: false
            )
        }

    override suspend fun setThemeMode(mode: ThemeMode) {
        appContext.cuyaPreferencesDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    override suspend fun setLanguage(language: AppLanguage) {
        appContext.cuyaPreferencesDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE_CODE] = language.code
        }
    }

    override suspend fun setReaderFontScale(scale: Float) {
        val clamped = scale.coerceIn(UserPreferences.MIN_FONT_SCALE, UserPreferences.MAX_FONT_SCALE)
        appContext.cuyaPreferencesDataStore.edit { prefs ->
            prefs[Keys.READER_FONT_SCALE] = clamped
        }
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        appContext.cuyaPreferencesDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = completed
        }
    }

    override suspend fun setOnlineExplorerEnabled(enabled: Boolean) {
        appContext.cuyaPreferencesDataStore.edit { prefs ->
            prefs[Keys.ONLINE_EXPLORER_ENABLED] = enabled
        }
    }

    override suspend fun setAiCompanionEnabled(enabled: Boolean) {
        appContext.cuyaPreferencesDataStore.edit { prefs ->
            prefs[Keys.AI_COMPANION_ENABLED] = enabled
        }
    }

    override suspend fun resetPrivacyAndPreferences() {
        appContext.cuyaPreferencesDataStore.edit { prefs ->
            val wasOnboarded = prefs[Keys.ONBOARDING_COMPLETED] ?: false
            prefs.clear()
            if (wasOnboarded) {
                prefs[Keys.ONBOARDING_COMPLETED] = true
            }
        }
    }
}
