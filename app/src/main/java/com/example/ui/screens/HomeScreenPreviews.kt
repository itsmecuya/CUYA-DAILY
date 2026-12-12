package com.example.ui.screens

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.i18n.experienceStringsForLanguage
import com.example.i18n.stringsForLanguage
import com.example.model.AppLanguage
import com.example.model.CategorySummary
import com.example.model.DailyInsightModel
import com.example.model.GrowthActionRecord
import com.example.model.GrowthPillar
import com.example.model.LessonSummary
import com.example.model.MicroExperimentSpec
import com.example.model.ReflectionEntry
import com.example.model.ThemeMode
import com.example.model.ThinkExerciseSpec
import com.example.model.UserPreferences
import com.example.model.VisualDiscoveryHighlight
import com.example.ui.CuyaUiState
import com.example.ui.theme.CuyaTheme

private const val PREVIEW_NOW_MS = 1_760_000_000_000L

private fun previewCategories(): List<CategorySummary> = listOf(
    CategorySummary("digital_intelligence", 1, "shield", "#0284C7", "Digital Intelligence", "Navigasi dunia digital", 2, 1),
    CategorySummary("thinking_decision_making", 2, "brain", "#005B96", "Thinking & Decision", "Nalar & bias kognitif", 2, 0),
    CategorySummary("life_personal_development", 3, "spa", "#0E7490", "Personal Growth", "Kebiasaan & fokus", 2, 0),
    CategorySummary("money_entrepreneurship", 4, "wallet", "#B45309", "Money & Value", "Keputusan finansial", 2, 0),
)

private fun previewLessons(
    allCompleted: Boolean = false,
    withInProgress: Boolean = false,
): List<LessonSummary> = listOf(
    LessonSummary(
        id = "l_algo",
        categoryId = "digital_intelligence",
        categoryTitle = "Digital Intelligence",
        title = "Algoritma & Atensi Sehari-hari",
        summaryIntro = "Pahami cara feed digital membentuk fokus harian Anda dan langkah sederhana mengambil kendali.",
        estimatedMinutes = 4,
        isCompleted = allCompleted,
        isBookmarked = true,
        bestQuizScore = if (allCompleted || withInProgress) 3 else null,
        totalQuizQuestions = 3,
        isDecisionLabCompleted = allCompleted,
    ),
    LessonSummary(
        id = "l_bias",
        categoryId = "thinking_decision_making",
        categoryTitle = "Thinking & Decision",
        title = "Bias Konfirmasi dalam Pilihan Nyata",
        summaryIntro = "Kenali jebakan mencari bukti pembenaran sebelum mengambil keputusan penting.",
        estimatedMinutes = 5,
        isCompleted = allCompleted,
        isBookmarked = false,
        bestQuizScore = if (allCompleted) 3 else null,
        totalQuizQuestions = 3,
        isDecisionLabCompleted = allCompleted,
    ),
    LessonSummary(
        id = "l_money",
        categoryId = "money_entrepreneurship",
        categoryTitle = "Money & Value",
        title = "Nilai Majemuk Kebiasaan Kecil",
        summaryIntro = "Amati bagaimana keputusan finansial kecil berakumulasi dalam 12 bulan.",
        estimatedMinutes = 4,
        isCompleted = allCompleted,
        isBookmarked = false,
        bestQuizScore = if (allCompleted) 3 else null,
        totalQuizQuestions = 3,
        isDecisionLabCompleted = allCompleted,
    ),
)

private fun previewExperiments() = listOf(
    MicroExperimentSpec("exp_1", "l_algo", "digital_intelligence", "Audit 3 Notifikasi", "Matikan 3 notifikasi non-esensial hari ini.", estimatedMinutes = 2),
    MicroExperimentSpec("exp_2", "l_bias", "thinking_decision_making", "Cari 1 Argumen Sebaliknya", "Tulis satu alasan mengapa asumsi awal Anda bisa keliru.", estimatedMinutes = 3),
)

private fun previewThinks() = listOf(
    ThinkExerciseSpec("th_1", "l_bias", "thinking_decision_making", "claim", "Uji Klaim Viral", "Latih pemilahan fakta vs opini.", "Apa bukti primer di balik klaim ini?", idealInsight = "Periksa sumber primer sebelum bereaksi.", estimatedMinutes = 2),
)

private fun previewDiscoveries() = listOf(
    VisualDiscoveryHighlight(
        id = "vd_1",
        lessonId = "l_bias",
        categoryId = "thinking_decision_making",
        categoryTitle = "Thinking & Decision",
        badgeLabel = "Kilas Visual",
        headline = "Mengapa Kita Percaya Kabar yang Terasa Akrab",
        coreInsight = "Paparan berulang membuat otak menukar rasa familier dengan kebenaran.",
        visualCueTitle = "Efek Ilusi Kebenaran",
        visualCueMetric = "2x lebih mudah dipercaya",
        interactiveRevealPrompt = "Ketuk untuk melihat penerapan praktis",
        practicalTakeaway = "Tanyakan: apakah ini terbukti, atau hanya sering saya dengar?",
    )
)

private fun previewInsights() = listOf(
    DailyInsightModel(
        lessonId = "l_algo",
        categoryId = "digital_intelligence",
        categoryTitle = "Digital Intelligence",
        lessonTitle = "Algoritma & Atensi Sehari-hari",
        insightText = "Perhatian adalah mata uang paling langka sebelum hari dimulai.",
        practicalTip = "Sisihkan 10 menit pagi tanpa layar sebelum membuka umpan berita.",
    )
)

private fun previewState(
    language: AppLanguage = AppLanguage.ID,
    themeMode: ThemeMode = ThemeMode.LIGHT,
    empty: Boolean = false,
    activeUser: Boolean = false,
    allCompleted: Boolean = false,
): CuyaUiState {
    val lessons = if (empty) emptyList() else previewLessons(allCompleted = allCompleted, withInProgress = activeUser)
    val dayMs = 86_400_000L
    val timestamps = when {
        allCompleted -> listOf(PREVIEW_NOW_MS, PREVIEW_NOW_MS - dayMs, PREVIEW_NOW_MS - 2 * dayMs, PREVIEW_NOW_MS - 3 * dayMs)
        activeUser -> listOf(PREVIEW_NOW_MS, PREVIEW_NOW_MS - dayMs)
        else -> emptyList()
    }
    val logs = if (activeUser || allCompleted) {
        listOf(GrowthActionRecord("exp_1", GrowthPillar.DO, "l_algo", PREVIEW_NOW_MS))
    } else {
        emptyList()
    }
    val reflections = if (activeUser || allCompleted) {
        listOf(ReflectionEntry("l_algo", "Algoritma & Atensi Sehari-hari", "digital_intelligence", "Digital Intelligence", "Matikan notifikasi grup saat jam fokus.", PREVIEW_NOW_MS))
    } else {
        emptyList()
    }

    return CuyaUiState(
        isLoaded = true,
        preferences = UserPreferences(
            themeMode = themeMode,
            language = language,
            onboardingCompleted = true,
            learnerName = if (activeUser || allCompleted) "Surya" else "",
            dailyGoalMinutes = 5,
            focusCategoryIds = if (activeUser) listOf("thinking_decision_making") else emptyList(),
            growthActionLogs = logs,
        ),
        strings = stringsForLanguage(language),
        exp = experienceStringsForLanguage(language),
        categories = if (empty) emptyList() else previewCategories(),
        lessons = lessons,
        savedReflections = reflections,
        dailyInsights = if (empty) emptyList() else previewInsights(),
        activityTimestamps = timestamps,
        completedLessonCount = lessons.count { it.isCompleted },
        bookmarkCount = lessons.count { it.isBookmarked },
    )
}

@Preview(name = "1. New User • Compact Light", widthDp = 360, heightDp = 780, showBackground = true)
@Composable
private fun HomePreviewNewUserCompactLight() {
    CuyaTheme(darkTheme = false) {
        Surface {
            HomeScreenContent(
                state = previewState(language = AppLanguage.ID, activeUser = false),
                experiments = previewExperiments(),
                thinks = previewThinks(),
                discoveries = previewDiscoveries(),
                onOpenLesson = { _, _ -> },
                onOpenLearn = {},
                onOpenChallenge = {},
                onOpenBookmarks = {},
                onOpenSettings = {},
                onOpenProgress = {},
                onSaveReflection = { _, _ -> },
                nowMsOverride = PREVIEW_NOW_MS,
                hourOverride = 8,
            )
        }
    }
}

@Preview(name = "2. Active User • Compact Dark", widthDp = 390, heightDp = 844, showBackground = true)
@Composable
private fun HomePreviewActiveCompactDark() {
    CuyaTheme(darkTheme = true) {
        Surface {
            HomeScreenContent(
                state = previewState(language = AppLanguage.EN, themeMode = ThemeMode.DARK, activeUser = true),
                experiments = previewExperiments(),
                thinks = previewThinks(),
                discoveries = previewDiscoveries(),
                onOpenLesson = { _, _ -> },
                onOpenLearn = {},
                onOpenChallenge = {},
                onOpenBookmarks = {},
                onOpenSettings = {},
                onOpenProgress = {},
                onSaveReflection = { _, _ -> },
                nowMsOverride = PREVIEW_NOW_MS,
                hourOverride = 14,
            )
        }
    }
}

@Preview(name = "3. All Completed • Medium Foldable", widthDp = 680, heightDp = 820, showBackground = true)
@Composable
private fun HomePreviewCompletedMedium() {
    CuyaTheme(darkTheme = false) {
        Surface {
            HomeScreenContent(
                state = previewState(language = AppLanguage.ID, allCompleted = true),
                experiments = previewExperiments(),
                thinks = previewThinks(),
                discoveries = previewDiscoveries(),
                onOpenLesson = { _, _ -> },
                onOpenLearn = {},
                onOpenChallenge = {},
                onOpenBookmarks = {},
                onOpenSettings = {},
                onOpenProgress = {},
                onSaveReflection = { _, _ -> },
                nowMsOverride = PREVIEW_NOW_MS,
                hourOverride = 19,
            )
        }
    }
}

@Preview(name = "4. Tablet / Landscape • Two-Column", widthDp = 960, heightDp = 640, showBackground = true)
@Composable
private fun HomePreviewTabletLandscape() {
    CuyaTheme(darkTheme = false) {
        Surface {
            HomeScreenContent(
                state = previewState(language = AppLanguage.ID, activeUser = true),
                experiments = previewExperiments(),
                thinks = previewThinks(),
                discoveries = previewDiscoveries(),
                onOpenLesson = { _, _ -> },
                onOpenLearn = {},
                onOpenChallenge = {},
                onOpenBookmarks = {},
                onOpenSettings = {},
                onOpenProgress = {},
                onSaveReflection = { _, _ -> },
                nowMsOverride = PREVIEW_NOW_MS,
                hourOverride = 9,
            )
        }
    }
}

@Preview(name = "5. Empty State • Compact", widthDp = 360, heightDp = 720, showBackground = true)
@Composable
private fun HomePreviewEmptyState() {
    CuyaTheme(darkTheme = false) {
        Surface {
            HomeScreenContent(
                state = previewState(empty = true),
                experiments = emptyList(),
                thinks = emptyList(),
                discoveries = emptyList(),
                onOpenLesson = { _, _ -> },
                onOpenLearn = {},
                onOpenChallenge = {},
                onOpenBookmarks = {},
                onOpenSettings = {},
                onOpenProgress = {},
                onSaveReflection = { _, _ -> },
                nowMsOverride = PREVIEW_NOW_MS,
                hourOverride = 10,
            )
        }
    }
}

@Preview(
    name = "6. Narrow 320dp • Large Font Scale",
    widthDp = 320,
    heightDp = 640,
    fontScale = 1.3f,
    showBackground = true,
)
@Composable
private fun HomePreviewCompactAccessibleFontScale() {
    CuyaTheme(darkTheme = false) {
        Surface {
            HomeScreenContent(
                state = previewState(language = AppLanguage.ID, activeUser = true),
                experiments = previewExperiments(),
                thinks = previewThinks(),
                discoveries = previewDiscoveries(),
                onOpenLesson = { _, _ -> },
                onOpenLearn = {},
                onOpenChallenge = {},
                onOpenBookmarks = {},
                onOpenSettings = {},
                onOpenProgress = {},
                onSaveReflection = { _, _ -> },
                nowMsOverride = PREVIEW_NOW_MS,
                hourOverride = 21,
            )
        }
    }
}
