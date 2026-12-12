package com.cuya.daily.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.cuya.daily.R
import com.cuya.daily.core.preferences.UserPreferences

val OutfitFontFamily = FontFamily(
    Font(R.font.outfit)
)

val PlusJakartaFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans)
)

val LoraFontFamily = FontFamily(
    Font(R.font.lora)
)

/**
 * Generates Material 3 Typography pairing Outfit (display & headings),
 * Plus Jakarta Sans (clear UI & long-form reading), and Lora (editorial insights).
 * Respects both in-app readerFontScale (0.85x..1.40x) and system sp accessibility scale.
 */
fun createCuyaTypography(readerFontScale: Float = 1.0f): Typography {
    val scale = readerFontScale.coerceIn(
        UserPreferences.MIN_FONT_SCALE,
        UserPreferences.MAX_FONT_SCALE
    )
    val uiScale = 1.0f + ((scale - 1.0f) * 0.5f)

    return Typography(
        displaySmall = TextStyle(
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (30f * uiScale).sp,
            lineHeight = (36f * uiScale).sp,
            letterSpacing = (-0.4).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (24f * uiScale).sp,
            lineHeight = (31f * uiScale).sp,
            letterSpacing = (-0.25).sp
        ),
        headlineSmall = TextStyle(
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (21f * scale).sp,
            lineHeight = (28f * scale).sp,
            letterSpacing = (-0.15).sp
        ),
        titleLarge = TextStyle(
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (18.5f * scale).sp,
            lineHeight = (25f * scale).sp
        ),
        titleMedium = TextStyle(
            fontFamily = PlusJakartaFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (16f * uiScale).sp,
            lineHeight = (22f * uiScale).sp
        ),
        titleSmall = TextStyle(
            fontFamily = PlusJakartaFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (14f * uiScale).sp,
            lineHeight = (20f * uiScale).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = PlusJakartaFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (16f * scale).sp,
            lineHeight = (26f * scale).sp,
            letterSpacing = 0.1.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = PlusJakartaFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (14.5f * scale).sp,
            lineHeight = (22f * scale).sp,
            letterSpacing = 0.1.sp
        ),
        bodySmall = TextStyle(
            fontFamily = PlusJakartaFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (12.5f * uiScale).sp,
            lineHeight = (18f * uiScale).sp
        ),
        labelLarge = TextStyle(
            fontFamily = PlusJakartaFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (14f * uiScale).sp,
            lineHeight = (20f * uiScale).sp
        ),
        labelMedium = TextStyle(
            fontFamily = PlusJakartaFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (12f * uiScale).sp,
            lineHeight = (16f * uiScale).sp
        ),
        labelSmall = TextStyle(
            fontFamily = PlusJakartaFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (11f * uiScale).sp,
            lineHeight = (14f * uiScale).sp
        )
    )
}

fun createEditorialQuoteStyle(readerFontScale: Float = 1.0f): TextStyle {
    val scale = readerFontScale.coerceIn(
        UserPreferences.MIN_FONT_SCALE,
        UserPreferences.MAX_FONT_SCALE
    )
    return TextStyle(
        fontFamily = LoraFontFamily,
        fontWeight = FontWeight.Medium,
        fontStyle = FontStyle.Normal,
        fontSize = (16.5f * scale).sp,
        lineHeight = (26f * scale).sp
    )
}
