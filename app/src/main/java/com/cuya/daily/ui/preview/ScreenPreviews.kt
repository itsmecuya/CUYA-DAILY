package com.cuya.daily.ui.preview

import android.content.res.Configuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import com.cuya.daily.core.domain.GrowthExperienceCatalog
import com.cuya.daily.core.model.AchievementId
import com.cuya.daily.core.model.AchievementMilestone
import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.model.CategorySummary
import com.cuya.daily.core.model.ConceptSection
import com.cuya.daily.core.model.DailyInsightModel
import com.cuya.daily.core.model.DecisionOption
import com.cuya.daily.core.model.DecisionScenarioModel
import com.cuya.daily.core.model.GrowthPillar
import com.cuya.daily.core.model.HeatmapDayCell
import com.cuya.daily.core.model.LearnerRank
import com.cuya.daily.core.model.LearningActivityType
import com.cuya.daily.core.model.LearningHistoryItem
import com.cuya.daily.core.model.LearningReference
import com.cuya.daily.core.model.LearningStreakSummary
import com.cuya.daily.core.model.LessonDetailModel
import com.cuya.daily.core.model.LessonSummary
import com.cuya.daily.core.model.QuizQuestionModel
import com.cuya.daily.core.model.ThemeMode
import com.cuya.daily.core.model.WeeklyActivityDay
import com.cuya.daily.core.preferences.UserPreferences
import com.cuya.daily.core.ui.theme.CuyaDailyTheme
import com.cuya.daily.feature.bookmarks.BookmarksScreenContent
import com.cuya.daily.feature.bookmarks.BookmarksUiState
import com.cuya.daily.feature.challenge.ActionCenterFocus
import com.cuya.daily.feature.challenge.ChallengeFilter
import com.cuya.daily.feature.challenge.ChallengeLessonItem
import com.cuya.daily.feature.challenge.ChallengeScreenContent
import com.cuya.daily.feature.challenge.ChallengeUiState
import com.cuya.daily.feature.home.HomeScreenContent
import com.cuya.daily.feature.home.HomeUiState
import com.cuya.daily.feature.learn.LearnScreenContent
import com.cuya.daily.feature.learn.LearnUiState
import com.cuya.daily.feature.lesson.LessonInteractionState
import com.cuya.daily.feature.lesson.LessonStage
import com.cuya.daily.feature.lesson.LessonSuccessBody
import com.cuya.daily.feature.lesson.LessonUiState
import com.cuya.daily.feature.onboarding.OnboardingScreen
import com.cuya.daily.feature.profile.ProfileScreenContent
import com.cuya.daily.feature.profile.ProfileSettingsUiState
import com.cuya.daily.feature.profile.SettingsScreenContent
import com.cuya.daily.feature.progress.GrowthTimelineEntry
import com.cuya.daily.feature.progress.ProgressScreenContent
import com.cuya.daily.feature.progress.ProgressUiState

private object PreviewFixtures {
    val weeklyDaysId = listOf(
        WeeklyActivityDay("Sen", "7", 1, false),
        WeeklyActivityDay("Sel", "8", 0, false),
        WeeklyActivityDay("Rab", "9", 2, false),
        WeeklyActivityDay("Kam", "10", 1, false),
        WeeklyActivityDay("Jum", "11", 3, false),
        WeeklyActivityDay("Sab", "12", 1, false),
        WeeklyActivityDay("Min", "13", 2, true)
    )

    val streakSummary = LearningStreakSummary(
        currentStreakDays = 5,
        longestStreakDays = 5,
        activeDaysCount = 6,
        isActiveToday = true,
        todayActivityCount = 2,
        weeklyDays = weeklyDaysId
    )

    val achievements = listOf(
        AchievementMilestone(AchievementId.FIRST_SPARK, 1, 1, isUnlocked = true),
        AchievementMilestone(AchievementId.QUIZ_SHARPSHOOTER, 1, 1, isUnlocked = true),
        AchievementMilestone(AchievementId.DECISION_EXPLORER, 2, 3, isUnlocked = false),
        AchievementMilestone(AchievementId.STREAK_RHYTHM, 3, 3, isUnlocked = true)
    )

    val insightId = DailyInsightModel(
        lessonId = "di_01",
        categoryId = "digital_intelligence",
        categoryTitle = "Kecerdasan Digital",
        lessonTitle = "Verifikasi Informasi Cepat dengan Metode SIFT",
        insightText = "Berhenti 30 detik sebelum meneruskan kabar viral mencegah 80% salah tafsir impulsif."
    )

    val categories = listOf(
        CategorySummary(
            id = "digital_intelligence",
            sortOrder = 1,
            iconKey = "shield_search",
            accentHex = "#0284C7",
            title = "Kecerdasan Digital",
            subtitle = "Verifikasi informasi, privasi data, dan keamanan digital sehari-hari.",
            totalLessons = 2,
            completedLessons = 1
        ),
        CategorySummary(
            id = "thinking_decision_making",
            sortOrder = 2,
            iconKey = "psychology",
            accentHex = "#005B96",
            title = "Berpikir & Pengambilan Keputusan",
            subtitle = "Model mental, penalaran logis, dan kesadaran terhadap bias kognitif.",
            totalLessons = 2,
            completedLessons = 0
        ),
        CategorySummary(
            id = "money_entrepreneurship",
            sortOrder = 4,
            iconKey = "account_balance_wallet",
            accentHex = "#0369A1",
            title = "Keuangan & Kewirausahaan",
            subtitle = "Arus kas pribadi, biaya peluang, dan validasi masalah usaha.",
            totalLessons = 2,
            completedLessons = 1
        )
    )

    val categoriesEn = listOf(
        CategorySummary(
            id = "digital_intelligence",
            sortOrder = 1,
            iconKey = "shield_search",
            accentHex = "#0284C7",
            title = "Digital Intelligence",
            subtitle = "Information verification, data privacy, and everyday digital security.",
            totalLessons = 2,
            completedLessons = 1
        ),
        CategorySummary(
            id = "thinking_decision_making",
            sortOrder = 2,
            iconKey = "psychology",
            accentHex = "#005B96",
            title = "Thinking & Decision Making",
            subtitle = "Mental models, structured reasoning, and cognitive biases.",
            totalLessons = 2,
            completedLessons = 0
        )
    )

    val lessonRecommended = LessonSummary(
        id = "di_01",
        categoryId = "digital_intelligence",
        categoryTitle = "Kecerdasan Digital",
        title = "Verifikasi Informasi Cepat dengan Metode SIFT",
        summaryIntro = "Memeriksa kebenaran klaim digital dalam hitungan menit sebelum dibagikan.",
        estimatedMinutes = 4,
        isCompleted = false,
        isBookmarked = true,
        bestQuizScore = 3,
        totalQuizQuestions = 4,
        isDecisionLabCompleted = true
    )

    val lessonSpotlight = LessonSummary(
        id = "td_01",
        categoryId = "thinking_decision_making",
        categoryTitle = "Berpikir & Pengambilan Keputusan",
        title = "Pohon Keputusan Sederhana di Tengah Ketidakpastian",
        summaryIntro = "Menimbang peluang, dampak terburuk, dan langkah mitigasi sebelum memilih.",
        estimatedMinutes = 5,
        isCompleted = true,
        isBookmarked = false,
        bestQuizScore = 3,
        totalQuizQuestions = 3,
        isDecisionLabCompleted = true
    )

    val lessonDetailId = LessonDetailModel(
        id = "di_01",
        categoryId = "digital_intelligence",
        language = AppLanguage.INDONESIAN,
        title = "Verifikasi Informasi Cepat dengan Metode SIFT",
        summaryIntro = "Empat langkah praktis untuk menguji keandalan berita dan klaim viral.",
        estimatedMinutes = 4,
        conceptSections = listOf(
            ConceptSection(
                heading = "Stop & Investigasi Sumber",
                body = "Berhenti sejenak sebelum bereaksi emosional, lalu kenali siapa penulis atau media di balik klaim tersebut.",
                practicalExample = "Cek halaman Tentang Kami dan rekam jejak publikasi sebelum meneruskan pesan berantai."
            ),
            ConceptSection(
                heading = "Temukan Cakupan Lebih Baik",
                body = "Bandingkan klaim dengan sumber primer atau dua media tepercaya lain yang merujuk data asli."
            )
        ),
        keyTakeaways = listOf(
            "Jangan menilai kredibilitas hanya dari tampilan visual atau jumlah suka.",
            "Lacak kutipan kembali ke dokumen atau studi aslinya."
        ),
        references = listOf(
            LearningReference(
                title = "Web Literacy for Student Fact-Checkers",
                source = "Mike Caulfield",
                license = "CC BY 4.0",
                url = "https://pressbooks.pub/webliteracy/"
            )
        ),
        reflectionPrompt = "Kapan terakhir kali kamu menahan diri memeriksa sumber sebelum membagikan info?",
        quizQuestions = listOf(
            QuizQuestionModel(
                id = "q_di01_1",
                orderIndex = 1,
                questionText = "Apa langkah pertama pada metode SIFT saat membaca klaim mengejutkan?",
                options = listOf(
                    "Segera membagikan agar teman ikut memberi komentar",
                    "Stop sejenak untuk menahan reaksi impulsif",
                    "Mengandalkan jumlah tayangan sebagai bukti kebenaran"
                ),
                correctOptionIndex = 1,
                explanationText = "Berhenti sejenak memutus reaksi emosional sehingga kamu bisa memeriksa sumber secara objektif."
            ),
            QuizQuestionModel(
                id = "q_di01_2",
                orderIndex = 2,
                questionText = "Mengapa membaca lateral lebih efektif daripada hanya menelusuri satu situs?",
                options = listOf(
                    "Karena memverifikasi reputasi situs lewat sumber independen lain",
                    "Karena lebih cepat tanpa membaca isi sama sekali",
                    "Karena mengubah pengaturan privasi peramban"
                ),
                correctOptionIndex = 0,
                explanationText = "Sumber independen mengungkap afiliasi, rekam jejak koreksi, dan konteks yang tidak ditulis situs itu sendiri."
            )
        ),
        decisionScenario = DecisionScenarioModel(
            id = "ds_di01",
            title = "Broadcast Grup Keluarga Soal Kebijakan Baru",
            contextPrompt = "Sebuah pesan diteruskan tanpa tautan resmi dan meminta semua orang segera menyebarkannya.",
            reflectionQuestion = "Apa tindakan paling bertanggung jawab untuk menjaga kualitas informasi di grup?",
            options = listOf(
                DecisionOption(
                    id = "opt_a",
                    label = "Cek sumber resmi selama 2 menit lalu bagikan klarifikasi ringkas",
                    rationaleAnalysis = "Memprioritaskan akurasi di atas kecepatan reaksi menjaga kepercayaan grup.",
                    likelyConsequences = "Anggota grup terhindar dari kepanikan dan belajar kebiasaan cek fakta.",
                    alternativePerspective = "Jika pesan ternyata mendesak, cek fakta 2 menit tetap memadai sebelum meneruskan.",
                    cognitiveBiases = listOf("Availability Cascade", "Urgency Bias")
                ),
                DecisionOption(
                    id = "opt_b",
                    label = "Langsung meneruskan dengan catatan 'mungkin benar'",
                    rationaleAnalysis = "Pengirim sering merasa aman karena sudah memberi disclaimer.",
                    likelyConsequences = "Klaim keliru tetap menyebar karena penerima jarang membaca catatan kecil.",
                    alternativePerspective = "Membuka tab sumber resmi jauh lebih cepat daripada meralat kabar telanjur viral.",
                    cognitiveBiases = listOf("Illusory Truth Effect")
                )
            )
        ),
        isCompleted = true,
        isBookmarked = true,
        bestQuizScore = 2,
        selectedDecisionOptionId = "opt_a",
        reflectionNote = "Selalu buka sumber primer sebelum meneruskan pesan grup keluarga."
    )

    val historyItems = listOf(
        LearningHistoryItem(
            id = 1L,
            lessonId = "di_01",
            lessonTitle = "Verifikasi Informasi Cepat dengan Metode SIFT",
            activityType = LearningActivityType.QUIZ_COMPLETED,
            summaryLabel = "Skor kuis 4/4",
            scoreValue = 4,
            createdAtEpochMs = 1_765_526_400_000L
        ),
        LearningHistoryItem(
            id = 2L,
            lessonId = "td_01",
            lessonTitle = "Pohon Keputusan Sederhana di Tengah Ketidakpastian",
            activityType = LearningActivityType.DECISION_LAB_COMPLETED,
            summaryLabel = "Decision Lab selesai",
            scoreValue = null,
            createdAtEpochMs = 1_765_440_000_000L
        )
    )

    val heatmapDays = (27 downTo 0).map { offset ->
        HeatmapDayCell(
            dayOffsetFromToday = offset,
            activityCount = when {
                offset == 0 -> 2
                offset % 4 == 0 -> 3
                offset % 3 == 0 -> 1
                else -> 0
            },
            isToday = offset == 0
        )
    }

    val growthTimelineEntries = listOf(
        GrowthTimelineEntry(
            id = "exp_di_01",
            lessonId = "di_01",
            lessonTitle = "Verifikasi Informasi Cepat dengan Metode SIFT",
            pillar = GrowthPillar.DO,
            note = "Cek sumber asli sebelum meneruskan broadcast grup",
            timestampEpochMs = 1_765_530_000_000L
        )
    )
}

@Preview(name = "Onboarding Step 0 - Light ID", showBackground = true)
@Composable
private fun OnboardingWelcomeLightPreview() {
    CuyaDailyTheme(themeMode = ThemeMode.LIGHT, language = AppLanguage.INDONESIAN) {
        OnboardingScreen(
            preferences = UserPreferences(language = AppLanguage.INDONESIAN, themeMode = ThemeMode.LIGHT),
            onSelectLanguage = {},
            onSelectThemeMode = {},
            onFinishOnboarding = {},
            initialStepIndex = 0
        )
    }
}

@Preview(
    name = "Onboarding Step 1 - Dark EN",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun OnboardingSetupDarkEnPreview() {
    CuyaDailyTheme(themeMode = ThemeMode.DARK, language = AppLanguage.ENGLISH) {
        OnboardingScreen(
            preferences = UserPreferences(
                language = AppLanguage.ENGLISH,
                themeMode = ThemeMode.DARK,
                learnerName = "Alex",
                dailyGoalMinutes = 10
            ),
            onSelectLanguage = {},
            onSelectThemeMode = {},
            onFinishOnboarding = {},
            initialStepIndex = 1
        )
    }
}

@Preview(name = "Onboarding Step 2 - Narrow 360dp 1.40x", showBackground = true, widthDp = 360)
@Composable
private fun OnboardingPillarsNarrowScaledPreview() {
    CuyaDailyTheme(
        themeMode = ThemeMode.SYSTEM,
        language = AppLanguage.INDONESIAN,
        readerFontScale = 1.40f
    ) {
        OnboardingScreen(
            preferences = UserPreferences(readerFontScale = 1.40f),
            onSelectLanguage = {},
            onSelectThemeMode = {},
            onFinishOnboarding = {},
            initialStepIndex = 2
        )
    }
}

@Preview(name = "Home - Light ID", showBackground = true)
@Composable
private fun HomeLightPreview() {
    CuyaDailyTheme(themeMode = ThemeMode.LIGHT, language = AppLanguage.INDONESIAN) {
        val sampleMissions = GrowthExperienceCatalog.buildDailyMissions(
            lessons = listOf(PreviewFixtures.lessonRecommended, PreviewFixtures.lessonSpotlight),
            completedActionIds = emptySet(),
            language = AppLanguage.INDONESIAN,
            dayIndex = 1L
        )
        HomeScreenContent(
            uiState = HomeUiState.Success(
                language = AppLanguage.INDONESIAN,
                recommendedLesson = PreviewFixtures.lessonRecommended,
                decisionLabSpotlight = PreviewFixtures.lessonSpotlight,
                categories = PreviewFixtures.categories,
                completedLessonCount = 2,
                totalLessonCount = 12,
                bookmarkCount = 3,
                overallProgressRatio = 2f / 12f,
                isMissionInProgress = true,
                learnerName = "Surya",
                dailyGoalMinutes = 10,
                hourOfDay = 8,
                streakSummary = PreviewFixtures.streakSummary,
                dailyInsight = PreviewFixtures.insightId,
                achievements = PreviewFixtures.achievements,
                learnerRank = LearnerRank(level = 2, completedCount = 2, nextTargetCount = 4),
                dailyMissions = sampleMissions,
                primaryMission = sampleMissions.firstOrNull(),
                dailyVisualDiscovery = GrowthExperienceCatalog.visualDiscoveries(AppLanguage.INDONESIAN).first()
            ),
            onOpenLesson = {},
            onOpenDecisionLab = {},
            onOpenCategory = {},
            onOpenLearn = {},
            onOpenChallenge = {},
            onOpenBookmarks = {},
            onOpenSettings = {},
            onToggleBookmark = {},
            onRetry = {}
        )
    }
}

@Preview(
    name = "Home - Dark EN Narrow 360dp 1.40x",
    showBackground = true,
    widthDp = 360,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun HomeDarkScaledPreview() {
    CuyaDailyTheme(
        themeMode = ThemeMode.DARK,
        language = AppLanguage.ENGLISH,
        readerFontScale = 1.40f
    ) {
        HomeScreenContent(
            uiState = HomeUiState.Success(
                language = AppLanguage.ENGLISH,
                recommendedLesson = PreviewFixtures.lessonRecommended.copy(categoryTitle = "Digital Intelligence"),
                decisionLabSpotlight = PreviewFixtures.lessonSpotlight.copy(categoryTitle = "Thinking & Decision Making"),
                categories = PreviewFixtures.categoriesEn,
                completedLessonCount = 5,
                totalLessonCount = 12,
                bookmarkCount = 2,
                overallProgressRatio = 5f / 12f,
                streakSummary = PreviewFixtures.streakSummary,
                dailyInsight = PreviewFixtures.insightId.copy(categoryTitle = "Digital Intelligence"),
                achievements = PreviewFixtures.achievements,
                learnerRank = LearnerRank(level = 3, completedCount = 5, nextTargetCount = 8)
            ),
            onOpenLesson = {},
            onOpenDecisionLab = {},
            onOpenCategory = {},
            onOpenLearn = {},
            onOpenChallenge = {},
            onOpenBookmarks = {},
            onOpenSettings = {},
            onToggleBookmark = {},
            onRetry = {}
        )
    }
}

@Preview(name = "Learn Success - Light ID", showBackground = true)
@Composable
private fun LearnSuccessLightPreview() {
    CuyaDailyTheme(themeMode = ThemeMode.LIGHT, language = AppLanguage.INDONESIAN) {
        LearnScreenContent(
            uiState = LearnUiState.Success(
                language = AppLanguage.INDONESIAN,
                categories = PreviewFixtures.categories,
                lessons = listOf(PreviewFixtures.lessonRecommended, PreviewFixtures.lessonSpotlight),
                searchQuery = "",
                selectedCategoryId = null
            ),
            searchQuery = "",
            selectedCategoryId = null,
            onSearchQueryChange = {},
            onApplyCategoryFilter = {},
            onSelectCategory = {},
            onClearFilters = {},
            onRetry = {},
            onOpenLesson = {},
            onToggleBookmark = {}
        )
    }
}

@Preview(
    name = "Learn Empty Search - Dark EN",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun LearnEmptyDarkEnPreview() {
    CuyaDailyTheme(themeMode = ThemeMode.DARK, language = AppLanguage.ENGLISH) {
        LearnScreenContent(
            uiState = LearnUiState.Empty(
                searchQuery = "quantum",
                selectedCategoryId = "digital_intelligence",
                categories = PreviewFixtures.categoriesEn
            ),
            searchQuery = "quantum",
            selectedCategoryId = "digital_intelligence",
            onSearchQueryChange = {},
            onApplyCategoryFilter = {},
            onSelectCategory = {},
            onClearFilters = {},
            onRetry = {},
            onOpenLesson = {},
            onToggleBookmark = {}
        )
    }
}

@Preview(name = "Lesson Concept Stage - Light ID", showBackground = true)
@Composable
private fun LessonConceptLightPreview() {
    CuyaDailyTheme(themeMode = ThemeMode.LIGHT, language = AppLanguage.INDONESIAN) {
        LessonSuccessBody(
            state = LessonUiState.Success(
                detail = PreviewFixtures.lessonDetailId,
                interaction = LessonInteractionState(activeStage = LessonStage.LEARN),
                language = AppLanguage.INDONESIAN,
                readerFontScale = 1.0f,
                selectedDecisionOption = PreviewFixtures.lessonDetailId.decisionScenario?.options?.first(),
                allQuizQuestionsAnswered = false,
                comparisonSpec = GrowthExperienceCatalog.comparisonForLesson("di_01", AppLanguage.INDONESIAN),
                microExperiment = GrowthExperienceCatalog.microExperiments(AppLanguage.INDONESIAN).first()
            ),
            onSelectStage = {},
            onSelectQuizOption = { _, _ -> },
            onSubmitQuiz = {},
            onResetQuiz = {},
            onSelectDecisionOption = {},
            onReflectionDraftChange = {},
            onSaveReflection = {},
            onMarkCompleted = {}
        )
    }
}

@Preview(name = "Lesson Quiz Submitted - Light 360dp 1.40x", showBackground = true, widthDp = 360)
@Composable
private fun LessonQuizScaledPreview() {
    CuyaDailyTheme(
        themeMode = ThemeMode.LIGHT,
        language = AppLanguage.INDONESIAN,
        readerFontScale = 1.40f
    ) {
        LessonSuccessBody(
            state = LessonUiState.Success(
                detail = PreviewFixtures.lessonDetailId,
                interaction = LessonInteractionState(
                    activeStage = LessonStage.QUIZ,
                    selectedQuizAnswers = mapOf("q_di01_1" to 1, "q_di01_2" to 0),
                    quizSubmitted = true,
                    lastQuizScore = 2
                ),
                language = AppLanguage.INDONESIAN,
                readerFontScale = 1.40f,
                selectedDecisionOption = PreviewFixtures.lessonDetailId.decisionScenario?.options?.first(),
                allQuizQuestionsAnswered = true
            ),
            onSelectStage = {},
            onSelectQuizOption = { _, _ -> },
            onSubmitQuiz = {},
            onResetQuiz = {},
            onSelectDecisionOption = {},
            onReflectionDraftChange = {},
            onSaveReflection = {},
            onMarkCompleted = {}
        )
    }
}

@Preview(
    name = "Lesson Decision Lab - Dark EN",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun LessonDecisionLabDarkPreview() {
    CuyaDailyTheme(themeMode = ThemeMode.DARK, language = AppLanguage.ENGLISH) {
        LessonSuccessBody(
            state = LessonUiState.Success(
                detail = PreviewFixtures.lessonDetailId.copy(language = AppLanguage.ENGLISH),
                interaction = LessonInteractionState(activeStage = LessonStage.DECISION_LAB),
                language = AppLanguage.ENGLISH,
                readerFontScale = 1.0f,
                selectedDecisionOption = PreviewFixtures.lessonDetailId.decisionScenario?.options?.first(),
                allQuizQuestionsAnswered = true
            ),
            onSelectStage = {},
            onSelectQuizOption = { _, _ -> },
            onSubmitQuiz = {},
            onResetQuiz = {},
            onSelectDecisionOption = {},
            onReflectionDraftChange = {},
            onSaveReflection = {},
            onMarkCompleted = {}
        )
    }
}

@Preview(name = "Lesson Reflect Stage - Light ID", showBackground = true)
@Composable
private fun LessonReflectLightPreview() {
    CuyaDailyTheme(themeMode = ThemeMode.LIGHT, language = AppLanguage.INDONESIAN) {
        LessonSuccessBody(
            state = LessonUiState.Success(
                detail = PreviewFixtures.lessonDetailId,
                interaction = LessonInteractionState(
                    activeStage = LessonStage.REFLECT,
                    reflectionDraft = PreviewFixtures.lessonDetailId.reflectionNote.orEmpty()
                ),
                language = AppLanguage.INDONESIAN,
                readerFontScale = 1.0f,
                selectedDecisionOption = PreviewFixtures.lessonDetailId.decisionScenario?.options?.first(),
                allQuizQuestionsAnswered = true
            ),
            onSelectStage = {},
            onSelectQuizOption = { _, _ -> },
            onSubmitQuiz = {},
            onResetQuiz = {},
            onSelectDecisionOption = {},
            onReflectionDraftChange = {},
            onSaveReflection = {},
            onMarkCompleted = {}
        )
    }
}

@Preview(name = "Challenge - Narrow 360dp 1.40x", showBackground = true, widthDp = 360)
@Composable
private fun ChallengeNarrowScaledPreview() {
    CuyaDailyTheme(
        themeMode = ThemeMode.LIGHT,
        language = AppLanguage.INDONESIAN,
        readerFontScale = 1.40f
    ) {
        val nextQuest = ChallengeLessonItem(
            lesson = PreviewFixtures.lessonSpotlight.copy(
                isCompleted = false,
                bestQuizScore = null,
                isDecisionLabCompleted = false
            ),
            quizCompleted = false,
            decisionLabCompleted = false
        )
        ChallengeScreenContent(
            uiState = ChallengeUiState.Success(
                language = AppLanguage.INDONESIAN,
                activeFilter = ChallengeFilter.ALL,
                items = listOf(
                    ChallengeLessonItem(
                        lesson = PreviewFixtures.lessonRecommended,
                        quizCompleted = true,
                        decisionLabCompleted = true
                    ),
                    nextQuest
                ),
                totalChallenges = 12,
                quizzesCompletedCount = 4,
                decisionLabsCompletedCount = 3,
                fullyCompletedCount = 2,
                streakSummary = PreviewFixtures.streakSummary,
                achievements = PreviewFixtures.achievements,
                nextQuestLesson = nextQuest,
                activeFocus = ActionCenterFocus.ALL,
                thinkExercises = GrowthExperienceCatalog.thinkExercises(AppLanguage.INDONESIAN).take(2),
                microExperiments = GrowthExperienceCatalog.microExperiments(AppLanguage.INDONESIAN).take(2),
                experimentsCompletedCount = 2,
                thinkExercisesCompletedCount = 1
            ),
            selectedFilter = ChallengeFilter.ALL,
            onSelectFilter = {},
            onRetry = {},
            onOpenLessonStage = { _, _ -> }
        )
    }
}

@Preview(
    name = "Progress - Dark EN",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun ProgressDarkEnPreview() {
    CuyaDailyTheme(themeMode = ThemeMode.DARK, language = AppLanguage.ENGLISH) {
        val snackbarHostState = remember { SnackbarHostState() }
        ProgressScreenContent(
            uiState = ProgressUiState.Success(
                language = AppLanguage.ENGLISH,
                categories = PreviewFixtures.categoriesEn,
                recentHistory = PreviewFixtures.historyItems,
                completedLessonCount = 3,
                totalLessonCount = 12,
                bookmarkCount = 2,
                masteryPercentage = 25,
                isConfirmingWipe = false,
                isWiping = false,
                actionError = null,
                streakSummary = PreviewFixtures.streakSummary,
                achievements = PreviewFixtures.achievements,
                learnerRank = LearnerRank(level = 2, completedCount = 3, nextTargetCount = 4),
                quizCompletedCount = 5,
                decisionLabCompletedCount = 4,
                heatmapDays = PreviewFixtures.heatmapDays,
                experimentsCompletedCount = 3,
                thinkExercisesCompletedCount = 2,
                growthTimelineEntries = PreviewFixtures.growthTimelineEntries
            ),
            snackbarHostState = snackbarHostState,
            onRetry = {},
            onRequestWipe = {},
            onCancelWipe = {},
            onConfirmWipe = {},
            onOpenCategory = {},
            onOpenLesson = {}
        )
    }
}

@Preview(name = "Bookmarks Empty - Light ID", showBackground = true)
@Composable
private fun BookmarksEmptyLightPreview() {
    CuyaDailyTheme(themeMode = ThemeMode.LIGHT, language = AppLanguage.INDONESIAN) {
        val snackbarHostState = remember { SnackbarHostState() }
        BookmarksScreenContent(
            uiState = BookmarksUiState.Empty(
                hasCategoryFilter = false,
                categories = PreviewFixtures.categories,
                selectedCategoryId = null,
                undoPromptLessonTitle = null
            ),
            snackbarHostState = snackbarHostState,
            onBack = {},
            onClearCategoryFilter = {},
            onSelectCategoryFilter = {},
            onRetry = {},
            onOpenLesson = {},
            onRemoveBookmark = {},
            onExploreLessons = {}
        )
    }
}

@Preview(name = "Bookmarks Success - Light 360dp", showBackground = true, widthDp = 360)
@Composable
private fun BookmarksSuccessNarrowPreview() {
    CuyaDailyTheme(themeMode = ThemeMode.LIGHT, language = AppLanguage.INDONESIAN) {
        val snackbarHostState = remember { SnackbarHostState() }
        BookmarksScreenContent(
            uiState = BookmarksUiState.Success(
                language = AppLanguage.INDONESIAN,
                bookmarks = listOf(PreviewFixtures.lessonRecommended),
                categories = PreviewFixtures.categories,
                selectedCategoryId = null,
                undoPromptLessonTitle = null
            ),
            snackbarHostState = snackbarHostState,
            onBack = {},
            onClearCategoryFilter = {},
            onSelectCategoryFilter = {},
            onRetry = {},
            onOpenLesson = {},
            onRemoveBookmark = {},
            onExploreLessons = {}
        )
    }
}

@Preview(name = "Profile - Narrow 360dp 1.40x", showBackground = true, widthDp = 360)
@Composable
private fun ProfileNarrowScaledPreview() {
    CuyaDailyTheme(
        themeMode = ThemeMode.SYSTEM,
        language = AppLanguage.INDONESIAN,
        readerFontScale = 1.40f
    ) {
        ProfileScreenContent(
            uiState = ProfileSettingsUiState.Success(
                preferences = UserPreferences(
                    themeMode = ThemeMode.SYSTEM,
                    language = AppLanguage.INDONESIAN,
                    readerFontScale = 1.40f,
                    onboardingCompleted = true,
                    learnerName = "Surya",
                    dailyGoalMinutes = 10
                ),
                completedLessonCount = 4,
                bookmarkCount = 2,
                streakSummary = PreviewFixtures.streakSummary,
                achievements = PreviewFixtures.achievements,
                quizzesCompletedCount = 6,
                learnerRank = LearnerRank(level = 3, completedCount = 4, nextTargetCount = 8),
                totalLessonCount = 12
            ),
            onRetry = {},
            onOpenBookmarks = {},
            onOpenProgress = {},
            onOpenSettings = {}
        )
    }
}

@Preview(
    name = "Settings - Dark EN 360dp 1.40x",
    showBackground = true,
    widthDp = 360,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun SettingsDarkScaledPreview() {
    CuyaDailyTheme(
        themeMode = ThemeMode.DARK,
        language = AppLanguage.ENGLISH,
        readerFontScale = 1.40f
    ) {
        val snackbarHostState = remember { SnackbarHostState() }
        SettingsScreenContent(
            uiState = ProfileSettingsUiState.Success(
                preferences = UserPreferences(
                    themeMode = ThemeMode.DARK,
                    language = AppLanguage.ENGLISH,
                    readerFontScale = 1.40f,
                    onboardingCompleted = true,
                    learnerName = "Alex",
                    dailyGoalMinutes = 10
                ),
                completedLessonCount = 4,
                bookmarkCount = 2
            ),
            snackbarHostState = snackbarHostState,
            onBack = {},
            onRetry = {},
            onSetLanguage = {},
            onSetThemeMode = {},
            onSetReaderFontScale = {},
            onSetOnlineExplorerOptIn = {},
            onSetAiCompanionOptIn = {},
            onResetPreferences = {},
            onRequestWipe = {},
            onCancelWipe = {},
            onConfirmWipe = {}
        )
    }
}
