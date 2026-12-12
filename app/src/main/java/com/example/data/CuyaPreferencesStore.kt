package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.StoredActivityData
import com.example.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

private val Context.cuyaDataStore: DataStore<Preferences> by preferencesDataStore(name = "cuya_daily_store")

class CuyaPreferencesStore(private val context: Context) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val prefsKey = stringPreferencesKey("cuya_daily_preferences_v1")
    private val activityKey = stringPreferencesKey("cuya_daily_activity_v1")

    val preferencesFlow: Flow<UserPreferences> = context.cuyaDataStore.data.map { prefs ->
        val raw = prefs[prefsKey] ?: return@map UserPreferences()
        runCatching { json.decodeFromString<UserPreferences>(raw) }.getOrDefault(UserPreferences())
    }

    val activityFlow: Flow<StoredActivityData> = context.cuyaDataStore.data.map { prefs ->
        val raw = prefs[activityKey] ?: return@map StoredActivityData()
        runCatching { json.decodeFromString<StoredActivityData>(raw) }.getOrDefault(StoredActivityData())
    }

    suspend fun savePreferences(preferences: UserPreferences) {
        val encoded = json.encodeToString(preferences)
        context.cuyaDataStore.edit { it[prefsKey] = encoded }
    }

    suspend fun saveActivity(activity: StoredActivityData) {
        val encoded = json.encodeToString(activity)
        context.cuyaDataStore.edit { it[activityKey] = encoded }
    }

    suspend fun updatePreferences(transform: (UserPreferences) -> UserPreferences) {
        context.cuyaDataStore.edit { prefs ->
            val current = prefs[prefsKey]
                ?.let { runCatching { json.decodeFromString<UserPreferences>(it) }.getOrNull() }
                ?: UserPreferences()
            val next = transform(current)
            if (next != current) {
                prefs[prefsKey] = json.encodeToString(next)
            }
        }
    }

    suspend fun updateActivity(transform: (StoredActivityData) -> StoredActivityData) {
        context.cuyaDataStore.edit { prefs ->
            val current = prefs[activityKey]
                ?.let { runCatching { json.decodeFromString<StoredActivityData>(it) }.getOrNull() }
                ?: StoredActivityData()
            val next = transform(current)
            if (next != current) {
                prefs[activityKey] = json.encodeToString(next)
            }
        }
    }

    suspend fun replaceAllData(
        preferences: UserPreferences,
        activity: StoredActivityData,
    ) {
        val encodedPrefs = json.encodeToString(preferences)
        val encodedActivity = json.encodeToString(activity)
        context.cuyaDataStore.edit { prefs ->
            prefs[prefsKey] = encodedPrefs
            prefs[activityKey] = encodedActivity
        }
    }

    suspend fun clearActivityAndGrowthLogs() {
        val emptyActivity = json.encodeToString(StoredActivityData())
        context.cuyaDataStore.edit { prefs ->
            val currentPrefs = prefs[prefsKey]
                ?.let { runCatching { json.decodeFromString<UserPreferences>(it) }.getOrNull() }
                ?: UserPreferences()
            val clearedPrefs = currentPrefs.copy(growthActionLogs = emptyList())
            prefs[prefsKey] = json.encodeToString(clearedPrefs)
            prefs[activityKey] = emptyActivity
        }
    }
}
