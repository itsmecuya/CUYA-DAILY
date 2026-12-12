package com.cuya.daily.core.ui.theme

import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.model.ThemeMode
import com.cuya.daily.core.ui.strings.LocalAppStrings
import com.cuya.daily.core.ui.strings.LocalExperienceStrings
import com.cuya.daily.core.ui.strings.experienceStringsForLanguage
import com.cuya.daily.core.ui.strings.stringsForLanguage

val LocalIsDarkTheme = compositionLocalOf { false }
val LocalReaderFontScale = compositionLocalOf { 1.0f }
val LocalPrefersReducedMotion = compositionLocalOf { false }

/**
 * Root theme for CUYA DAILY.
 * Keeps Ocean Blue brand identity and reading contrast consistent across Android 6.0–17,
 * provides localized strings, font scale, and respects Android reduced-motion accessibility settings.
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
    val experienceStrings = remember(language) { experienceStringsForLanguage(language) }

    val context = LocalContext.current
    val prefersReducedMotion = remember(context) {
        runCatching {
            val scale = Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1.0f
            )
            scale == 0f
        }.getOrDefault(false)
    }

    CompositionLocalProvider(
        LocalAppStrings provides strings,
        LocalExperienceStrings provides experienceStrings,
        LocalIsDarkTheme provides useDarkTheme,
        LocalReaderFontScale provides readerFontScale,
        LocalPrefersReducedMotion provides prefersReducedMotion
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = CuyaShapes,
            content = content
        )
    }
}
