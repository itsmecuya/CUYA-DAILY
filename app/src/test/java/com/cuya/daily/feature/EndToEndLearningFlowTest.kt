package com.cuya.daily.feature

import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.model.LearningActivityType
import com.cuya.daily.core.model.ThemeMode
import com.cuya.daily.core.seed.SeedResult
import com.cuya.daily.feature.bookmarks.BookmarksUiState
import com.cuya.daily.feature.bookmarks.BookmarksViewModel
import com.cuya.daily.feature.challenge.ChallengeFilter
import com.cuya.daily.feature.challenge.ChallengeUiState
import com.cuya.daily.feature.challenge.ChallengeViewModel
import com.cuya.daily.feature.home.HomeUiState
import com.cuya.daily.feature.home.HomeViewModel
import com.cuya.daily.feature.learn.LearnUiState
import com.cuya.daily.feature.learn.LearnViewModel
import com.cuya.daily.feature.lesson.LessonStage
import com.cuya.daily.feature.lesson.LessonUiState
import com.cuya.daily.feature.lesson.LessonViewModel
import com.cuya.daily.feature.profile.ProfileAndSettingsViewModel
import com.cuya.daily.feature.profile.ProfileSettingsUiState
import com.cuya.daily.feature.progress.ProgressUiState
import com.cuya.daily.feature.progress.ProgressViewModel
import com.cuya.daily.testutil.FakeOfflineLearningRepository
import com.cuya.daily.testutil.FakeUserPreferencesSource
import com.cuya.daily.testutil.MainDispatcherRule
import com.cuya.daily.ui.state.AppShellViewModel
import com.cuya.daily.ui.state.SeedUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EndToEndLearningFlowTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun completeOfflineUserJourney_updatesAllTabsAndSurvivesSettingsResetSafely() = runTest {
        val repository = FakeOfflineLearningRepository()
        val preferencesSource = FakeUserPreferencesSource()

        val shellVm = AppShellViewModel(
            preferencesSource = preferencesSource,
            seedRunner = { SeedResult.Seeded(lessonCount = 12, contentVersion = 1) }
        )
        val homeVm = HomeViewModel(repository, preferencesSource)
        val learnVm = LearnViewModel(repository, preferencesSource)
        val lessonVm = LessonViewModel("di_01", repository, preferencesSource, clock = { 10_000L })
        val challengeVm = ChallengeViewModel(repository, preferencesSource)
        val bookmarksVm = BookmarksViewModel(repository, preferencesSource)
        val progressVm = ProgressViewModel(repository, preferencesSource, clock = { 20_000L })
        val settingsVm = ProfileAndSettingsViewModel(preferencesSource, repository, clock = { 30_000L })

        val jobs = listOf(
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { shellVm.uiState.collect() },
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { homeVm.uiState.collect() },
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { learnVm.uiState.collect() },
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { lessonVm.uiState.collect() },
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { challengeVm.uiState.collect() },
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { bookmarksVm.uiState.collect() },
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { progressVm.uiState.collect() },
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { settingsVm.uiState.collect() }
        )

        // 1. Seed ready & Onboarding completion
        assertTrue(shellVm.uiState.value.seedState is SeedUiState.Ready)
        shellVm.setLanguage(AppLanguage.ENGLISH)
        shellVm.setThemeMode(ThemeMode.DARK)
        shellVm.completeOnboarding()
        assertTrue(shellVm.uiState.value.preferences.onboardingCompleted)
        assertEquals(AppLanguage.ENGLISH, shellVm.uiState.value.preferences.language)

        // 2. Home & Learn discovery
        val initialHome = homeVm.uiState.value as HomeUiState.Success
        assertEquals(12, initialHome.totalLessonCount)
        assertEquals(0, initialHome.completedLessonCount)

        learnVm.applyCategoryFilter("digital_intelligence")
        val filteredLearn = learnVm.uiState.value as LearnUiState.Success
        assertEquals(2, filteredLearn.lessons.size)
        learnVm.onSearchQueryChange("SIFT")
        advanceTimeBy(250L)
        val searchedLearn = learnVm.uiState.value as LearnUiState.Success
        assertEquals(1, searchedLearn.lessons.size)
        assertEquals("di_01", searchedLearn.lessons.first().id)

        // 3. Complete full Lesson loop: Bookmark -> Quiz -> Decision Lab -> Reflection -> Complete
        lessonVm.toggleBookmark()
        lessonVm.selectStage(LessonStage.QUIZ)
        val detailBeforeQuiz = (lessonVm.uiState.value as LessonUiState.Success).detail
        detailBeforeQuiz.quizQuestions.forEach { q ->
            lessonVm.selectQuizOption(q.id, q.correctOptionIndex)
        }
        lessonVm.submitQuiz()

        lessonVm.selectStage(LessonStage.DECISION_LAB)
        val optionId = detailBeforeQuiz.decisionScenario!!.options.first().id
        lessonVm.selectDecisionOption(optionId)

        lessonVm.selectStage(LessonStage.REFLECT)
        lessonVm.onReflectionDraftChange("Verify primary sources before sharing.")
        lessonVm.saveReflection()
        lessonVm.markCompleted()

        val lessonAfter = lessonVm.uiState.value as LessonUiState.Success
        assertTrue(lessonAfter.detail.isCompleted)
        assertTrue(lessonAfter.detail.isBookmarked)
        assertEquals(detailBeforeQuiz.quizQuestions.size, lessonAfter.detail.bestQuizScore)
        assertEquals(optionId, lessonAfter.detail.selectedDecisionOptionId)

        // 4. Verify reactive updates across Home, Challenge, Bookmarks, and Progress
        val homeAfter = homeVm.uiState.value as HomeUiState.Success
        assertEquals(1, homeAfter.completedLessonCount)
        assertEquals(1, homeAfter.bookmarkCount)

        challengeVm.selectFilter(ChallengeFilter.COMPLETED)
        val challengeCompleted = challengeVm.uiState.value as ChallengeUiState.Success
        assertEquals(listOf("di_01"), challengeCompleted.items.map { it.lesson.id })

        val bookmarksSuccess = bookmarksVm.uiState.value as BookmarksUiState.Success
        assertEquals(listOf("di_01"), bookmarksSuccess.bookmarks.map { it.id })

        val progressSuccess = progressVm.uiState.value as ProgressUiState.Success
        assertEquals(1, progressSuccess.completedLessonCount)
        assertTrue(progressSuccess.recentHistory.any { it.activityType == LearningActivityType.QUIZ_COMPLETED })
        assertTrue(progressSuccess.recentHistory.any { it.activityType == LearningActivityType.DECISION_LAB_COMPLETED })
        assertTrue(progressSuccess.recentHistory.any { it.activityType == LearningActivityType.REFLECTION_SAVED })
        assertTrue(progressSuccess.recentHistory.any { it.activityType == LearningActivityType.LESSON_COMPLETED })

        // 5. Settings updates & Reset preferences preserves onboardingCompleted and learning data
        settingsVm.setReaderFontScale(1.40f)
        val settingsUpdated = settingsVm.uiState.value as ProfileSettingsUiState.Success
        assertEquals(1.40f, settingsUpdated.preferences.readerFontScale, 0.001f)

        settingsVm.resetPreferencesToDefault()
        val settingsReset = settingsVm.uiState.value as ProfileSettingsUiState.Success
        assertTrue(settingsReset.preferences.onboardingCompleted)
        assertEquals(AppLanguage.INDONESIAN, settingsReset.preferences.language)
        assertEquals(1.0f, settingsReset.preferences.readerFontScale, 0.001f)
        assertEquals(1, settingsReset.completedLessonCount)

        // 6. Cancel wipe leaves data intact; confirm wipe clears private records only
        progressVm.requestWipeConfirmation()
        progressVm.cancelWipeConfirmation()
        assertEquals(1, (progressVm.uiState.value as ProgressUiState.Success).completedLessonCount)

        progressVm.requestWipeConfirmation()
        progressVm.confirmWipePrivateData()
        val progressWiped = progressVm.uiState.value as ProgressUiState.Success
        assertEquals(0, progressWiped.completedLessonCount)
        assertEquals(0, progressWiped.bookmarkCount)
        assertTrue(progressWiped.recentHistory.isEmpty())
        assertTrue(bookmarksVm.uiState.value is BookmarksUiState.Empty)
        assertNull((homeVm.uiState.value as HomeUiState.Success).recommendedLesson.bestQuizScore)
        assertFalse((homeVm.uiState.value as HomeUiState.Success).recommendedLesson.isCompleted)

        jobs.forEach { it.cancel() }
    }
}
