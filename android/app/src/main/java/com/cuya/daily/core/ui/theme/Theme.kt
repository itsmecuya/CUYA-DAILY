package com.cuya.daily.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.model.ThemeMode
import com.cuya.daily.core.ui.strings.LocalAppStrings
import com.cuya.daily.core.ui.strings.stringsForLanguage

/**
 * Root theme for CUYA DAILY.
 * Intentionally avoids dynamic wallpaper color overrides so Ocean Blue brand identity
 * and reading contrast remain consistent across Android 6.0 (API 23) through Android 17 (API 37).
 */
@Composable
fun CuyaDailyTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    language: AppLanguage = AppLanguage.INDONESIAN,
    readerFontScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val useDarkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (useDarkTheme) CuyaDarkColorScheme else CuyaLightColorScheme
    val typography = remember(readerFontScale) { createCuyaTypography(readerFontScale) }
    val strings = remember(language) { stringsForLanguage(language) }

    CompositionLocalProvider(LocalAppStrings provides strings) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = CuyaShapes,
            content = content
        )
    }
}
