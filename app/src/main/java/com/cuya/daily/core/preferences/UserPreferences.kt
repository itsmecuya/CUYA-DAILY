package com.cuya.daily.core.preferences

import androidx.compose.runtime.Immutable
import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.model.ThemeMode

@Immutable
data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.INDONESIAN,
    val readerFontScale: Float = 1.0f,
    val onboardingCompleted: Boolean = false,
    val onlineExplorerEnabled: Boolean = false,
    val aiCompanionEnabled: Boolean = false,
    val learnerName: String = "",
    val dailyGoalMinutes: Int = DEFAULT_DAILY_GOAL_MINUTES,
    val growthActionLogs: Set<String> = emptySet()
) {
    val parsedGrowthActions: List<com.cuya.daily.core.model.GrowthActionRecord>
        get() = growthActionLogs.mapNotNull(com.cuya.daily.core.model.GrowthActionRecord::parseOrNull)
            .sortedByDescending { it.timestampEpochMs }

    companion object {
        const val MIN_FONT_SCALE = 0.85f
        const val MAX_FONT_SCALE = 1.40f
        const val DEFAULT_DAILY_GOAL_MINUTES = 5
        val SUPPORTED_DAILY_GOALS = listOf(5, 10, 15)
    }
}
