package com.cuya.daily.ui.preview

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.model.CategorySummary
import com.cuya.daily.core.model.LessonSummary
import com.cuya.daily.core.model.ThemeMode
import com.cuya.daily.core.ui.components.CuyaCategoryCard
import com.cuya.daily.core.ui.components.CuyaEmptyState
import com.cuya.daily.core.ui.components.CuyaErrorState
import com.cuya.daily.core.ui.components.CuyaLessonCard
import com.cuya.daily.core.ui.components.CuyaOfflineBanner
import com.cuya.daily.core.ui.components.CuyaProgressHeroCard
import com.cuya.daily.core.ui.theme.CuyaDailyTheme
import com.cuya.daily.core.ui.theme.CuyaSpacing

@Preview(name = "Ocean Blue Light", showBackground = true)
@Composable
private fun OceanBlueComponentsLightPreview() {
    CuyaDailyTheme(themeMode = ThemeMode.LIGHT, language = AppLanguage.INDONESIAN) {
        PreviewComponentStack()
    }
}

@Preview(
    name = "Ocean Blue Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun OceanBlueComponentsDarkPreview() {
    CuyaDailyTheme(themeMode = ThemeMode.DARK, language = AppLanguage.ENGLISH) {
        PreviewComponentStack()
    }
}

@Preview(
    name = "Ocean Blue Narrow 1.40x",
    showBackground = true,
    widthDp = 360
)
@Composable
private fun OceanBlueComponentsNarrowScaledPreview() {
    CuyaDailyTheme(
        themeMode = ThemeMode.LIGHT,
        language = AppLanguage.INDONESIAN,
        readerFontScale = 1.40f
    ) {
        PreviewComponentStack()
    }
}

@Composable
private fun PreviewComponentStack() {
    Surface {
        Column(
            modifier = Modifier.padding(CuyaSpacing.Default),
            verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
        ) {
            CuyaOfflineBanner()
            CuyaProgressHeroCard(
                title = "CUYA DAILY",
                subtitle = "Learn Something. Do Something. Grow Every Day.",
                progressRatio = 0.42f,
                progressSummaryLabel = "5 / 12"
            )
            CuyaCategoryCard(
                category = CategorySummary(
                    id = "digital_intelligence",
                    sortOrder = 1,
                    iconKey = "shield_search",
                    accentHex = "#0284C7",
                    title = "Kecerdasan Digital",
                    subtitle = "Verifikasi informasi dan keamanan digital sehari-hari.",
                    totalLessons = 2,
                    completedLessons = 1
                ),
                onClick = {}
            )
            CuyaLessonCard(
                lesson = LessonSummary(
                    id = "di_01",
                    categoryId = "digital_intelligence",
                    categoryTitle = "Kecerdasan Digital",
                    title = "Verifikasi Informasi Cepat dengan Metode SIFT",
                    summaryIntro = "Memeriksa kebenaran klaim digital dalam hitungan menit.",
                    estimatedMinutes = 4,
                    isCompleted = true,
                    isBookmarked = true,
                    bestQuizScore = 4,
                    totalQuizQuestions = 4,
                    isDecisionLabCompleted = true
                ),
                onOpenLesson = {},
                onToggleBookmark = {}
            )
        }
    }
}

@Preview(
    name = "Ocean Blue States 360dp",
    showBackground = true,
    widthDp = 360
)
@Composable
private fun OceanBlueStatesPreview() {
    CuyaDailyTheme(
        themeMode = ThemeMode.LIGHT,
        language = AppLanguage.INDONESIAN,
        readerFontScale = 1.25f
    ) {
        Surface {
            Column(
                modifier = Modifier.padding(CuyaSpacing.Default),
                verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
            ) {
                CuyaEmptyState(
                    title = "Materi tidak ditemukan",
                    subtitle = "Coba kata kunci lain atau hapus filter kategori.",
                    actionLabel = "Reset Filter",
                    onAction = {}
                )
                CuyaErrorState(
                    message = "Gagal membaca data lokal.",
                    onRetry = {}
                )
            }
        }
    }
}
