package com.cuya.daily.core.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * CUYA DAILY Ocean Blue Material 3 Color Tokens.
 * Designed for long-form reading comfort and WCAG AA contrast across Light and Dark modes.
 */
object OceanBluePalette {
    val DeepOcean = Color(0xFF005B96)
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

    // Light Surfaces (soft ice-tinted paper, reduces glare compared to harsh #FFFFFF everywhere)
    val LightBackground = Color(0xFFF6FAFD)
    val LightSurface = Color(0xFFFFFFFF)
    val LightSurfaceVariant = Color(0xFFE7F0F7)
    val LightOnSurface = Color(0xFF0F172A)
    val LightOnSurfaceVariant = Color(0xFF475569)
    val LightOutline = Color(0xFFCBD5E1)
    val LightOutlineVariant = Color(0xFFE2E8F0)

    // Dark Surfaces (deep maritime slate, avoids pure black smearing and neon eye strain)
    val DarkBackground = Color(0xFF0B131E)
    val DarkSurface = Color(0xFF111C2B)
    val DarkSurfaceVariant = Color(0xFF1A293D)
    val DarkOnSurface = Color(0xFFE8F1F8)
    val DarkOnSurfaceVariant = Color(0xFFA7B8CC)
    val DarkOutline = Color(0xFF334760)
    val DarkOutlineVariant = Color(0xFF223349)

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
