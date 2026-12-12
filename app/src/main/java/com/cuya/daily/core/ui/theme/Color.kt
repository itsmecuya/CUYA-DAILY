package com.cuya.daily.core.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.cuya.daily.core.model.GrowthPillar
import com.cuya.daily.core.model.LearningCategoryId

/**
 * CUYA DAILY Ocean Blue Material 3 Color Tokens.
 * Designed with intentional depth, serene paper/slate surfaces, and WCAG AA contrast
 * across Light and Dark modes.
 */
object OceanBluePalette {
    val DeepOcean = Color(0xFF005B96)
    val DeepAbyss = Color(0xFF003B66)
    val OceanPrimary = Color(0xFF0369A1)
    val OceanBright = Color(0xFF38BDF8)
    val OceanSkyContainer = Color(0xFFD6EEFF)
    val DeepOceanContainer = Color(0xFF0C4A6E)

    val TealSecondary = Color(0xFF0E7490)
    val TealSoft = Color(0xFFCCFBF1)
    val TealLight = Color(0xFF5EEAD4)
    val TealDarkContainer = Color(0xFF134E4A)

    val AmberTertiary = Color(0xFFB45309)
    val AmberSoft = Color(0xFFFEF3C7)
    val AmberLight = Color(0xFFFCD34D)
    val AmberDarkContainer = Color(0xFF78350F)

    // Light Surfaces: sunlit coastal mist + crisp editorial white cards
    val LightBackground = Color(0xFFF4F8FC)
    val LightSurface = Color(0xFFFFFFFF)
    val LightSurfaceTinted = Color(0xFFEDF4FA)
    val LightSurfaceVariant = Color(0xFFE5EFF7)
    val LightOnSurface = Color(0xFF0F172A)
    val LightOnSurfaceVariant = Color(0xFF475569)
    val LightOutline = Color(0xFFCBD5E1)
    val LightOutlineVariant = Color(0xFFDCE6F0)

    // Dark Surfaces: layered maritime midnight navy (never flat #000000)
    val DarkBackground = Color(0xFF09121D)
    val DarkSurface = Color(0xFF101D2D)
    val DarkSurfaceTinted = Color(0xFF15253A)
    val DarkSurfaceVariant = Color(0xFF1A2D44)
    val DarkOnSurface = Color(0xFFE8F1F8)
    val DarkOnSurfaceVariant = Color(0xFFA7B8CC)
    val DarkOutline = Color(0xFF334760)
    val DarkOutlineVariant = Color(0xFF21344A)

    // Hero Canvas Gradient Anchors
    val HeroStartLight = Color(0xFF004E82)
    val HeroMidLight = Color(0xFF00649F)
    val HeroEndLight = Color(0xFF0E7490)

    val HeroStartDark = Color(0xFF0D2847)
    val HeroMidDark = Color(0xFF0C4A6E)
    val HeroEndDark = Color(0xFF134E4A)

    // Semantic feedback
    val ErrorLight = Color(0xFFB91C1C)
    val ErrorContainerLight = Color(0xFFFEE2E2)
    val OnErrorContainerLight = Color(0xFF7F1D1D)
    val ErrorDark = Color(0xFFFCA5A5)
    val ErrorContainerDark = Color(0xFF7F1D1D)
    val OnErrorContainerDark = Color(0xFFFEE2E2)

    val SuccessLight = Color(0xFF15803D)
    val SuccessDark = Color(0xFF4ADE80)
}

data class CategoryVisualPalette(
    val accent: Color,
    val container: Color,
    val onContainer: Color
)

fun categoryVisualPalette(
    categoryId: String,
    isDark: Boolean
): CategoryVisualPalette = when (categoryId) {
    LearningCategoryId.DIGITAL_INTELLIGENCE.slug -> if (isDark) {
        CategoryVisualPalette(Color(0xFF38BDF8), Color(0xFF0C3654), Color(0xFFD6EEFF))
    } else {
        CategoryVisualPalette(Color(0xFF0284C7), Color(0xFFE0F2FE), Color(0xFF075985))
    }

    LearningCategoryId.THINKING_DECISION_MAKING.slug -> if (isDark) {
        CategoryVisualPalette(Color(0xFF60A5FA), Color(0xFF132E5C), Color(0xFFDBEAFE))
    } else {
        CategoryVisualPalette(Color(0xFF005B96), Color(0xFFDCECFB), Color(0xFF003B66))
    }

    LearningCategoryId.LIFE_PERSONAL_DEVELOPMENT.slug -> if (isDark) {
        CategoryVisualPalette(Color(0xFF2DD4BF), Color(0xFF114242), Color(0xFFCCFBF1))
    } else {
        CategoryVisualPalette(Color(0xFF0E7490), Color(0xFFD9F7F7), Color(0xFF155E75))
    }

    LearningCategoryId.MONEY_ENTREPRENEURSHIP.slug -> if (isDark) {
        CategoryVisualPalette(Color(0xFFFBBF24), Color(0xFF4B300D), Color(0xFFFEF3C7))
    } else {
        CategoryVisualPalette(Color(0xFFB45309), Color(0xFFFEF3C7), Color(0xFF78350F))
    }

    LearningCategoryId.SCIENCE_TECHNOLOGY.slug -> if (isDark) {
        CategoryVisualPalette(Color(0xFF818CF8), Color(0xFF1E295E), Color(0xFFE0E7FF))
    } else {
        CategoryVisualPalette(Color(0xFF1D4ED8), Color(0xFFE0E7FF), Color(0xFF1E3A8A))
    }

    else -> if (isDark) {
        CategoryVisualPalette(Color(0xFF34D399), Color(0xFF0E3F37), Color(0xFFD1FAE5))
    } else {
        CategoryVisualPalette(Color(0xFF0F766E), Color(0xFFD5F5EC), Color(0xFF115E59))
    }
}

fun pillarVisualPalette(
    pillar: GrowthPillar,
    isDark: Boolean
): CategoryVisualPalette = when (pillar) {
    GrowthPillar.DISCOVER -> if (isDark) {
        CategoryVisualPalette(Color(0xFF38BDF8), Color(0xFF0C3654), Color(0xFFD6EEFF))
    } else {
        CategoryVisualPalette(Color(0xFF0284C7), Color(0xFFE0F2FE), Color(0xFF075985))
    }

    GrowthPillar.THINK -> if (isDark) {
        CategoryVisualPalette(Color(0xFF818CF8), Color(0xFF1E295E), Color(0xFFE0E7FF))
    } else {
        CategoryVisualPalette(Color(0xFF1D4ED8), Color(0xFFE0E7FF), Color(0xFF1E3A8A))
    }

    GrowthPillar.DECIDE -> if (isDark) {
        CategoryVisualPalette(Color(0xFF60A5FA), Color(0xFF132E5C), Color(0xFFDBEAFE))
    } else {
        CategoryVisualPalette(Color(0xFF005B96), Color(0xFFDCECFB), Color(0xFF003B66))
    }

    GrowthPillar.DO -> if (isDark) {
        CategoryVisualPalette(Color(0xFFFBBF24), Color(0xFF4B300D), Color(0xFFFEF3C7))
    } else {
        CategoryVisualPalette(Color(0xFFB45309), Color(0xFFFEF3C7), Color(0xFF78350F))
    }

    GrowthPillar.GROW -> if (isDark) {
        CategoryVisualPalette(Color(0xFF2DD4BF), Color(0xFF114242), Color(0xFFCCFBF1))
    } else {
        CategoryVisualPalette(Color(0xFF0E7490), Color(0xFFD9F7F7), Color(0xFF155E75))
    }
}

val CuyaLightColorScheme = lightColorScheme(
    primary = OceanBluePalette.DeepOcean,
    onPrimary = Color.White,
    primaryContainer = OceanBluePalette.OceanSkyContainer,
    onPrimaryContainer = Color(0xFF002744),
    secondary = OceanBluePalette.TealSecondary,
    onSecondary = Color.White,
    secondaryContainer = OceanBluePalette.TealSoft,
    onSecondaryContainer = Color(0xFF042F2E),
    tertiary = OceanBluePalette.AmberTertiary,
    onTertiary = Color.White,
    tertiaryContainer = OceanBluePalette.AmberSoft,
    onTertiaryContainer = Color(0xFF451A03),
    background = OceanBluePalette.LightBackground,
    onBackground = OceanBluePalette.LightOnSurface,
    surface = OceanBluePalette.LightSurface,
    onSurface = OceanBluePalette.LightOnSurface,
    surfaceVariant = OceanBluePalette.LightSurfaceVariant,
    onSurfaceVariant = OceanBluePalette.LightOnSurfaceVariant,
    outline = OceanBluePalette.LightOutline,
    outlineVariant = OceanBluePalette.LightOutlineVariant,
    error = OceanBluePalette.ErrorLight,
    onError = Color.White,
    errorContainer = OceanBluePalette.ErrorContainerLight,
    onErrorContainer = OceanBluePalette.OnErrorContainerLight
)

val CuyaDarkColorScheme = darkColorScheme(
    primary = OceanBluePalette.OceanBright,
    onPrimary = Color(0xFF003252),
    primaryContainer = OceanBluePalette.DeepOceanContainer,
    onPrimaryContainer = OceanBluePalette.OceanSkyContainer,
    secondary = OceanBluePalette.TealLight,
    onSecondary = Color(0xFF042F2E),
    secondaryContainer = OceanBluePalette.TealDarkContainer,
    onSecondaryContainer = OceanBluePalette.TealSoft,
    tertiary = OceanBluePalette.AmberLight,
    onTertiary = Color(0xFF451A03),
    tertiaryContainer = OceanBluePalette.AmberDarkContainer,
    onTertiaryContainer = OceanBluePalette.AmberSoft,
    background = OceanBluePalette.DarkBackground,
    onBackground = OceanBluePalette.DarkOnSurface,
    surface = OceanBluePalette.DarkSurface,
    onSurface = OceanBluePalette.DarkOnSurface,
    surfaceVariant = OceanBluePalette.DarkSurfaceVariant,
    onSurfaceVariant = OceanBluePalette.DarkOnSurfaceVariant,
    outline = OceanBluePalette.DarkOutline,
    outlineVariant = OceanBluePalette.DarkOutlineVariant,
    error = OceanBluePalette.ErrorDark,
    onError = Color(0xFF450A0A),
    errorContainer = OceanBluePalette.ErrorContainerDark,
    onErrorContainer = OceanBluePalette.OnErrorContainerDark
)
