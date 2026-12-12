package com.cuya.daily.core.preferences

import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.model.ThemeMode

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.INDONESIAN,
    val readerFontScale: Float = 1.0f,
    val onboardingCompleted: Boolean = false,
    val onlineExplorerEnabled: Boolean = false,
    val aiCompanionEnabled: Boolean = false
) {
    companion object {
        const val MIN_FONT_SCALE = 0.85f
        const val MAX_FONT_SCALE = 1.40f
    }
}
