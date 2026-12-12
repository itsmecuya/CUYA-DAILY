package com.cuya.daily.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.cuya.daily.core.preferences.UserPreferences

/**
 * Generates Material 3 Typography scaled cleanly for long-form educational reading.
 * Respects both the in-app readerFontScale setting (0.85x..1.40x) and Android system sp scaling.
 */
fun createCuyaTypography(readerFontScale: Float = 1.0f): Typography {
    val scale = readerFontScale.coerceIn(
        UserPreferences.MIN_FONT_SCALE,
        UserPreferences.MAX_FONT_SCALE
    )
    // Apply stronger scaling to reading body/title styles while keeping nav labels balanced
    val uiScale = 1.0f + ((scale - 1.0f) * 0.5f)

    return Typography(
        headlineMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            fontSize = (24f * uiScale).sp,
            lineHeight = (31f * uiScale).sp,
            letterSpacing = (-0.2).sp
        ),
        headlineSmall = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = (20f * scale).sp,
            lineHeight = (27f * scale).sp
        ),
        titleLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = (18f * scale).sp,
            lineHeight = (25f * scale).sp
        ),
        titleMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = (16f * uiScale).sp,
            lineHeight = (22f * uiScale).sp
        ),
        titleSmall = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = (14f * uiScale).sp,
            lineHeight = (20f * uiScale).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = (16f * scale).sp,
            lineHeight = (25f * scale).sp,
            letterSpacing = 0.15.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = (14f * scale).sp,
            lineHeight = (21f * scale).sp,
            letterSpacing = 0.15.sp
        ),
        bodySmall = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = (12.5f * uiScale).sp,
            lineHeight = (18f * uiScale).sp
        ),
        labelLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = (14f * uiScale).sp,
            lineHeight = (20f * uiScale).sp
        ),
        labelMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = (12f * uiScale).sp,
            lineHeight = (16f * uiScale).sp
        ),
        labelSmall = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = (11f * uiScale).sp,
            lineHeight = (14f * uiScale).sp
        )
    )
}
