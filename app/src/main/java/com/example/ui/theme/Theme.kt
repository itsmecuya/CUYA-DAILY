package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GrowthPillar

val OutfitFontFamily = FontFamily(Font(R.font.outfit, FontWeight.Normal))
val PlusJakartaSansFontFamily = FontFamily(Font(R.font.plus_jakarta_sans, FontWeight.Normal))
val LoraFontFamily = FontFamily(Font(R.font.lora, FontWeight.Normal))

@Immutable
data class VisualPalette(
    val accent: Color,
    val container: Color,
    val onContainer: Color,
)

@Immutable
data class CuyaExtraColors(
    val isDark: Boolean,
    val surfaceTinted: Color,
    val success: Color,
    val heroStart: Color,
    val heroMid: Color,
    val heroEnd: Color,
    val outlineSubtle: Color,
) {
    val heroBrush: Brush
        get() = Brush.linearGradient(listOf(heroStart, heroMid, heroEnd))
}

val LocalCuyaColors = staticCompositionLocalOf {
    CuyaExtraColors(
        isDark = false,
        surfaceTinted = Color(0xFFEDF4FA),
        success = Color(0xFF15803D),
        heroStart = Color(0xFF004E82),
        heroMid = Color(0xFF00649F),
        heroEnd = Color(0xFF0E7490),
        outlineSubtle = Color(0xFFDCE6F0),
    )
}

private val LightColors = lightColorScheme(
    primary = Color(0xFF005B96),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6EEFF),
    onPrimaryContainer = Color(0xFF002744),
    secondary = Color(0xFF0E7490),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCFBF1),
    onSecondaryContainer = Color(0xFF042F2E),
    tertiary = Color(0xFFB45309),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFF451A03),
    background = Color(0xFFF4F8FC),
    onBackground = Color(0xFF0F172A),
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE5EFF7),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFCBD5E1),
    outlineVariant = Color(0xFFDCE6F0),
    error = Color(0xFFB91C1C),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF38BDF8),
    onPrimary = Color(0xFF003252),
    primaryContainer = Color(0xFF0C4A6E),
    onPrimaryContainer = Color(0xFFD6EEFF),
    secondary = Color(0xFF5EEAD4),
    onSecondary = Color(0xFF042F2E),
    secondaryContainer = Color(0xFF134E4A),
    onSecondaryContainer = Color(0xFFCCFBF1),
    tertiary = Color(0xFFFCD34D),
    onTertiary = Color(0xFF451A03),
    tertiaryContainer = Color(0xFF78350F),
    onTertiaryContainer = Color(0xFFFEF3C7),
    background = Color(0xFF09121D),
    onBackground = Color(0xFFE8F1F8),
    surface = Color(0xFF101D2D),
    onSurface = Color(0xFFE8F1F8),
    surfaceVariant = Color(0xFF1A2D44),
    onSurfaceVariant = Color(0xFFA7B8CC),
    outline = Color(0xFF334760),
    outlineVariant = Color(0xFF21344A),
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF7F1D1D),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2),
)

private val LightExtraColors = CuyaExtraColors(
    isDark = false,
    surfaceTinted = Color(0xFFEDF4FA),
    success = Color(0xFF15803D),
    heroStart = Color(0xFF004E82),
    heroMid = Color(0xFF00649F),
    heroEnd = Color(0xFF0E7490),
    outlineSubtle = Color(0xFFDCE6F0),
)

private val DarkExtraColors = CuyaExtraColors(
    isDark = true,
    surfaceTinted = Color(0xFF15253A),
    success = Color(0xFF4ADE80),
    heroStart = Color(0xFF0D2847),
    heroMid = Color(0xFF0C4A6E),
    heroEnd = Color(0xFF134E4A),
    outlineSubtle = Color(0xFF21344A),
)

val CuyaTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 25.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 23.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
    ),
)

val CuyaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

fun categoryVisualPalette(categoryId: String, isDark: Boolean): VisualPalette {
    return when (categoryId) {
        "digital_intelligence" -> if (isDark) {
            VisualPalette(Color(0xFF38BDF8), Color(0xFF0C3654), Color(0xFFD6EEFF))
        } else {
            VisualPalette(Color(0xFF0284C7), Color(0xFFE0F2FE), Color(0xFF075985))
        }
        "thinking_decision_making" -> if (isDark) {
            VisualPalette(Color(0xFF60A5FA), Color(0xFF132E5C), Color(0xFFDBEAFE))
        } else {
            VisualPalette(Color(0xFF005B96), Color(0xFFDCECFB), Color(0xFF003B66))
        }
        "life_personal_development" -> if (isDark) {
            VisualPalette(Color(0xFF2DD4BF), Color(0xFF114242), Color(0xFFCCFBF1))
        } else {
            VisualPalette(Color(0xFF0E7490), Color(0xFFD9F7F7), Color(0xFF155E75))
        }
        "money_entrepreneurship" -> if (isDark) {
            VisualPalette(Color(0xFFFBBF24), Color(0xFF4B300D), Color(0xFFFEF3C7))
        } else {
            VisualPalette(Color(0xFFB45309), Color(0xFFFEF3C7), Color(0xFF78350F))
        }
        "science_technology" -> if (isDark) {
            VisualPalette(Color(0xFF818CF8), Color(0xFF1E295E), Color(0xFFE0E7FF))
        } else {
            VisualPalette(Color(0xFF1D4ED8), Color(0xFFE0E7FF), Color(0xFF1E3A8A))
        }
        else -> if (isDark) {
            VisualPalette(Color(0xFF34D399), Color(0xFF0E3F37), Color(0xFFD1FAE5))
        } else {
            VisualPalette(Color(0xFF0F766E), Color(0xFFD5F5EC), Color(0xFF115E59))
        }
    }
}

fun pillarVisualPalette(pillar: GrowthPillar, isDark: Boolean): VisualPalette {
    return when (pillar) {
        GrowthPillar.DISCOVER -> if (isDark) {
            VisualPalette(Color(0xFF38BDF8), Color(0xFF0C3654), Color(0xFFD6EEFF))
        } else {
            VisualPalette(Color(0xFF0284C7), Color(0xFFE0F2FE), Color(0xFF075985))
        }
        GrowthPillar.THINK -> if (isDark) {
            VisualPalette(Color(0xFF818CF8), Color(0xFF1E295E), Color(0xFFE0E7FF))
        } else {
            VisualPalette(Color(0xFF1D4ED8), Color(0xFFE0E7FF), Color(0xFF1E3A8A))
        }
        GrowthPillar.DECIDE -> if (isDark) {
            VisualPalette(Color(0xFF60A5FA), Color(0xFF132E5C), Color(0xFFDBEAFE))
        } else {
            VisualPalette(Color(0xFF005B96), Color(0xFFDCECFB), Color(0xFF003B66))
        }
        GrowthPillar.DO -> if (isDark) {
            VisualPalette(Color(0xFFFBBF24), Color(0xFF4B300D), Color(0xFFFEF3C7))
        } else {
            VisualPalette(Color(0xFFB45309), Color(0xFFFEF3C7), Color(0xFF78350F))
        }
        GrowthPillar.GROW -> if (isDark) {
            VisualPalette(Color(0xFF2DD4BF), Color(0xFF114242), Color(0xFFCCFBF1))
        } else {
            VisualPalette(Color(0xFF0E7490), Color(0xFFD9F7F7), Color(0xFF155E75))
        }
    }
}

@Composable
fun CuyaTheme(
    darkTheme: Boolean,
    calmMode: Boolean = false,
    highContrastBoost: Boolean = false,
    content: @Composable () -> Unit,
) {
    val baseScheme = if (darkTheme) DarkColors else LightColors
    val colorScheme = when {
        highContrastBoost && darkTheme -> baseScheme.copy(
            background = Color(0xFF040910),
            surface = Color(0xFF0A1422),
            onBackground = Color(0xFFFFFFFF),
            onSurface = Color(0xFFFFFFFF),
            onSurfaceVariant = Color(0xFFD5E4F4),
            outline = Color(0xFF6482A3),
            outlineVariant = Color(0xFF476382),
            primary = Color(0xFF67D4FF),
        )
        highContrastBoost && !darkTheme -> baseScheme.copy(
            background = Color(0xFFFFFFFF),
            surface = Color(0xFFFFFFFF),
            onBackground = Color(0xFF020617),
            onSurface = Color(0xFF020617),
            onSurfaceVariant = Color(0xFF1E293B),
            outline = Color(0xFF475569),
            outlineVariant = Color(0xFF64748B),
            primary = Color(0xFF004578),
        )
        calmMode && darkTheme -> baseScheme.copy(
            background = Color(0xFF0F1824),
            surface = Color(0xFF162231),
            primary = Color(0xFF7DD3FC),
            tertiary = Color(0xFFE5C77B),
        )
        calmMode && !darkTheme -> baseScheme.copy(
            background = Color(0xFFF6F9FB),
            surface = Color(0xFFFCFDFE),
            primary = Color(0xFF1D628F),
            tertiary = Color(0xFF9A5B25),
        )
        else -> baseScheme
    }
    val extraColors = when {
        highContrastBoost && darkTheme -> DarkExtraColors.copy(
            surfaceTinted = Color(0xFF0E1D30),
            outlineSubtle = Color(0xFF567394),
        )
        highContrastBoost && !darkTheme -> LightExtraColors.copy(
            surfaceTinted = Color(0xFFE2EEF8),
            outlineSubtle = Color(0xFF64748B),
        )
        calmMode && darkTheme -> DarkExtraColors.copy(
            surfaceTinted = Color(0xFF192738),
            outlineSubtle = Color(0xFF2B3F56),
        )
        calmMode && !darkTheme -> LightExtraColors.copy(
            surfaceTinted = Color(0xFFEFF4F7),
            outlineSubtle = Color(0xFFD0DCE5),
        )
        darkTheme -> DarkExtraColors
        else -> LightExtraColors
    }

    CompositionLocalProvider(LocalCuyaColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CuyaTypography,
            shapes = CuyaShapes,
            content = content,
        )
    }
}
