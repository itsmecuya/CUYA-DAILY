package com.example.ui.screens

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.domain.buildPersonalKnowledgeGraph
import com.example.i18n.experienceStringsForLanguage
import com.example.i18n.stringsForLanguage
import com.example.model.AppLanguage
import com.example.model.CategorySummary
import com.example.model.LessonSummary
import com.example.model.ReviewConfidence
import com.example.model.ReviewOutcome
import com.example.model.StoredActivityData
import com.example.model.ThemeMode
import com.example.model.TopicReviewState
import com.example.model.UserPreferences
import com.example.model.UserProgressRecord
import com.example.ui.CuyaUiState
import com.example.ui.theme.CuyaTheme

private const val MAP_PREVIEW_NOW = 1_760_000_000_000L

private fun mapPreviewCategories(): List<CategorySummary> = listOf(
    CategorySummary("digital_intelligence", 1, "shield", "#0284C7", "Digital Intelligence", "Navigasi dunia digital", 1, 1),
    CategorySummary("thinking_decision_making", 2, "brain", "#005B96", "Thinking & Decision", "Nalar & bias kognitif", 2, 1),
    CategorySummary("life_personal_development", 3, "spa", "#0E7490", "Personal Growth", "Kebiasaan & fokus", 1, 0),
    CategorySummary("money_entrepreneurship", 4, "wallet", "#B45309", "Money & Value", "Keputusan finansial", 1, 0),
    CategorySummary("science_technology", 5, "science", "#1D4ED8", "Science & Tech", "Kausalitas & sistem", 2, 0),
    CategorySummary("world_civics_environment", 6, "public", "#0F766E", "World & Civics", "Kebijakan & sirkular", 1, 0),
)

private fun mapPreviewLessons(populated: Boolean): List<LessonSummary> = listOf(
    LessonSummary("di_01", "digital_intelligence", "Digital Intelligence", "Metode SIFT", "Verifikasi informasi cepat sebelum bereaksi.", 4, populated, false, if (populated) 3 else null, 3, populated),
    LessonSummary("td_02", "thinking_decision_making", "Thinking & Decision", "Bias Konfirmasi", "Mengenali pencarian pembenaran sepihak.", 5, populated, false, if (populated) 3 else null, 3, populated),
    LessonSummary("td_03", "thinking_decision_making", "Thinking & Decision", "Berpikir Probabilistik", "Menimbang peluang & expected value.", 5, false, false, if (populated) 1 else null, 3, false),
    LessonSummary("lp_01", "life_personal_development", "Personal Growth", "Arsitektur Kebiasaan", "Pemicu, friksi, dan desain lingkungan.", 4, false, false, null, 3, false),
    LessonSummary("me_02", "money_entrepreneurship", "Money & Value", "Validasi Masalah", "Menguji masalah nyata sebelum membangun solusi.", 5, false, false, null, 3, false),
    LessonSummary("st_01", "science_technology", "Science & Tech", "Korelasi & Kausalitas", "Kekuatan kelompok pembanding.", 5, false, false, null, 3, false),
    LessonSummary("st_02", "science_technology", "Science & Tech", "Model Bahasa AI", "Cara kerja dan batas halusinasi.", 4, false, false, null, 3, false),
    LessonSummary("wc_02", "world_civics_environment", "World & Civics", "Insentif Kebijakan", "Membaca dampak tak terduga aturan publik.", 5, false, false, null, 3, false),
)

private fun mapPreviewState(
    language: AppLanguage = AppLanguage.ID,
    themeMode: ThemeMode = ThemeMode.LIGHT,
    populated: Boolean = true,
): CuyaUiState {
    val cats = mapPreviewCategories()
    val lessons = mapPreviewLessons(populated)
    val activity = if (populated) {
        StoredActivityData(
            progress = mapOf(
                "di_01" to UserProgressRecord(isCompleted = true, bestQuizScore = 3, selectedDecisionOptionId = "a", reflectionNote = "Cek sumber primer", updatedAtEpochMs = MAP_PREVIEW_NOW - 5 * 86_400_000L),
                "td_02" to UserProgressRecord(isCompleted = true, bestQuizScore = 3, selectedDecisionOptionId = "b", updatedAtEpochMs = MAP_PREVIEW_NOW - 10 * 86_400_000L),
                "td_03" to UserProgressRecord(isCompleted = false, bestQuizScore = 1, updatedAtEpochMs = MAP_PREVIEW_NOW - 86_400_000L),
            ),
            reviewStates = mapOf(
                "di_01" to TopicReviewState(
                    lessonId = "di_01",
                    intervalDays = 7,
                    nextReviewDueAtEpochMs = MAP_PREVIEW_NOW + 4 * 86_400_000L,
                    lastReviewedAtEpochMs = MAP_PREVIEW_NOW - 3 * 86_400_000L,
                    reviewCount = 2,
                    consecutiveSuccessCount = 2,
                    totalSuccessCount = 2,
                    lastScorePercent = 100,
                    lastConfidence = ReviewConfidence.CONFIDENT,
                    lastOutcome = ReviewOutcome.RECALLED_STRONG,
                ),
            ),
        )
    } else {
        StoredActivityData()
    }
    val graph = buildPersonalKnowledgeGraph(
        categories = cats,
        lessons = lessons,
        activity = activity,
        growthLogs = emptyList(),
        focusCategoryIds = listOf("thinking_decision_making"),
        language = language,
        nowEpochMs = MAP_PREVIEW_NOW,
    )
    return CuyaUiState(
        isLoaded = true,
        preferences = UserPreferences(themeMode = themeMode, language = language, onboardingCompleted = true),
        activity = activity,
        strings = stringsForLanguage(language),
        exp = experienceStringsForLanguage(language),
        categories = cats,
        lessons = lessons,
        knowledgeGraph = graph,
    )
}

@Preview(name = "1. Map Compact Light (Empty)", widthDp = 360, heightDp = 780, showBackground = true)
@Composable
private fun KnowledgeMapPreviewCompactEmptyLight() {
    CuyaTheme(darkTheme = false) {
        Surface {
            KnowledgeMapScreen(
                state = mapPreviewState(AppLanguage.ID, ThemeMode.LIGHT, populated = false),
                onBack = {},
                onOpenLesson = { _, _ -> },
                onOpenReview = {},
            )
        }
    }
}

@Preview(name = "2. Map Compact Dark (Populated)", widthDp = 390, heightDp = 844, showBackground = true)
@Composable
private fun KnowledgeMapPreviewCompactDark() {
    CuyaTheme(darkTheme = true) {
        Surface {
            KnowledgeMapScreen(
                state = mapPreviewState(AppLanguage.EN, ThemeMode.DARK, populated = true),
                initialFocusLessonId = "td_02",
                onBack = {},
                onOpenLesson = { _, _ -> },
                onOpenReview = {},
            )
        }
    }
}

@Preview(name = "3. Map Medium Foldable", widthDp = 660, heightDp = 820, showBackground = true)
@Composable
private fun KnowledgeMapPreviewMedium() {
    CuyaTheme(darkTheme = false) {
        Surface {
            KnowledgeMapScreen(
                state = mapPreviewState(AppLanguage.ID, ThemeMode.LIGHT, populated = true),
                onBack = {},
                onOpenLesson = { _, _ -> },
                onOpenReview = {},
            )
        }
    }
}

@Preview(name = "4. Map Expanded Tablet Two-Pane", widthDp = 960, heightDp = 680, showBackground = true)
@Composable
private fun KnowledgeMapPreviewExpandedTablet() {
    CuyaTheme(darkTheme = false) {
        Surface {
            KnowledgeMapScreen(
                state = mapPreviewState(AppLanguage.EN, ThemeMode.LIGHT, populated = true),
                initialFocusLessonId = "di_01",
                onBack = {},
                onOpenLesson = { _, _ -> },
                onOpenReview = {},
            )
        }
    }
}

@Preview(name = "5. Map Narrow 320dp Large Font", widthDp = 320, heightDp = 640, fontScale = 1.3f, showBackground = true)
@Composable
private fun KnowledgeMapPreviewNarrowLargeFont() {
    CuyaTheme(darkTheme = false) {
        Surface {
            KnowledgeMapScreen(
                state = mapPreviewState(AppLanguage.ID, ThemeMode.LIGHT, populated = true),
                onBack = {},
                onOpenLesson = { _, _ -> },
                onOpenReview = {},
            )
        }
    }
}
