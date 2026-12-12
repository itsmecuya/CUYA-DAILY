package com.cuya.daily.core.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.model.GrowthActionRecord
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
    suspend fun setLearnerName(name: String) {}
    suspend fun setDailyGoalMinutes(minutes: Int) {}
    suspend fun recordGrowthAction(record: GrowthActionRecord) {}
    suspend fun removeGrowthAction(actionId: String) {}
    suspend fun clearGrowthActions() {}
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
        val LEARNER_NAME = stringPreferencesKey("learner_name")
        val DAILY_GOAL_MINUTES = intPreferencesKey("daily_goal_minutes")
        val GROWTH_ACTION_LOGS = stringSetPreferencesKey("growth_action_logs")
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
            val rawGoal = prefs[Keys.DAILY_GOAL_MINUTES] ?: UserPreferences.DEFAULT_DAILY_GOAL_MINUTES
            val goal = if (rawGoal in UserPreferences.SUPPORTED_DAILY_GOALS) {
                rawGoal
            } else {
                UserPreferences.DEFAULT_DAILY_GOAL_MINUTES
            }
            UserPreferences(
                themeMode = ThemeMode.fromName(prefs[Keys.THEME_MODE]),
                language = AppLanguage.fromCode(prefs[Keys.LANGUAGE_CODE]),
                readerFontScale = (prefs[Keys.READER_FONT_SCALE] ?: 1.0f)
                    .coerceIn(UserPreferences.MIN_FONT_SCALE, UserPreferences.MAX_FONT_SCALE),
                onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
                onlineExplorerEnabled = prefs[Keys.ONLINE_EXPLORER_ENABLED] ?: false,
                aiCompanionEnabled = prefs[Keys.AI_COMPANION_ENABLED] ?: false,
                learnerName = prefs[Keys.LEARNER_NAME].orEmpty(),
                dailyGoalMinutes = goal,
                growthActionLogs = prefs[Keys.GROWTH_ACTION_LOGS] ?: emptySet()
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

    override suspend fun setLearnerName(name: String) {
        val sanitized = name.trim().take(28)
        appContext.cuyaPreferencesDataStore.edit { prefs ->
            prefs[Keys.LEARNER_NAME] = sanitized
        }
    }

    override suspend fun setDailyGoalMinutes(minutes: Int) {
        val goal = if (minutes in UserPreferences.SUPPORTED_DAILY_GOALS) {
            minutes
        } else {
            UserPreferences.DEFAULT_DAILY_GOAL_MINUTES
        }
        appContext.cuyaPreferencesDataStore.edit { prefs ->
            prefs[Keys.DAILY_GOAL_MINUTES] = goal
        }
    }

    override suspend fun recordGrowthAction(record: GrowthActionRecord) {
        appContext.cuyaPreferencesDataStore.edit { prefs ->
            val current = prefs[Keys.GROWTH_ACTION_LOGS] ?: emptySet()
            val filtered = current.filterNot { entry ->
                entry.startsWith("${record.actionId}|")
            }.toSet()
            prefs[Keys.GROWTH_ACTION_LOGS] = filtered + record.serialize()
        }
    }

    override suspend fun removeGrowthAction(actionId: String) {
        appContext.cuyaPreferencesDataStore.edit { prefs ->
            val current = prefs[Keys.GROWTH_ACTION_LOGS] ?: emptySet()
            prefs[Keys.GROWTH_ACTION_LOGS] = current.filterNot { it.startsWith("$actionId|") }.toSet()
        }
    }

    override suspend fun clearGrowthActions() {
        appContext.cuyaPreferencesDataStore.edit { prefs ->
            prefs.remove(Keys.GROWTH_ACTION_LOGS)
        }
    }

    override suspend fun resetPrivacyAndPreferences() {
        appContext.cuyaPreferencesDataStore.edit { prefs ->
            val wasOnboarded = prefs[Keys.ONBOARDING_COMPLETED] ?: false
            val preservedActions = prefs[Keys.GROWTH_ACTION_LOGS]
            prefs.clear()
            if (wasOnboarded) {
                prefs[Keys.ONBOARDING_COMPLETED] = true
            }
            if (preservedActions != null) {
                prefs[Keys.GROWTH_ACTION_LOGS] = preservedActions
            }
        }
    }
}
