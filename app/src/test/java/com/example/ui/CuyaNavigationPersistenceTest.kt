package com.example.ui

import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.saveable.SaverScope
import com.example.model.ChallengeFocus
import com.example.model.LessonStage
import com.example.ui.screens.QuizAnswersSaver
import com.example.ui.screens.StringListSaver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CuyaNavigationPersistenceTest {

    private val permissiveScope = SaverScope { value ->
        value is String || value is Int || value is Boolean || value is List<*>
    }

    private fun roundTripNav(state: CuyaNavState): CuyaNavState {
        val saved = with(CuyaNavState.Saver) { permissiveScope.save(state) }
        return CuyaNavState.Saver.restore(saved!!)!!
    }

    @Test
    fun normalTabNavigationUpdatesRouteAndReturnTab() {
        var nav = CuyaNavState()
        assertEquals(RouteState.Tab(CuyaTab.HOME), nav.route)

        nav = nav.navigateTab(CuyaTab.PROGRESS)
        assertEquals(RouteState.Tab(CuyaTab.PROGRESS), nav.route)
        assertEquals(CuyaTab.PROGRESS, nav.returnTab)

        nav = nav.openLearn(categoryId = "thinking_decision_making")
        assertEquals(RouteState.Tab(CuyaTab.LEARN), nav.route)
        assertEquals(CuyaTab.LEARN, nav.returnTab)
        assertEquals("thinking_decision_making", nav.learnCategoryId)

        nav = nav.openChallenge(focus = ChallengeFocus.DECIDE)
        assertEquals(RouteState.Tab(CuyaTab.CHALLENGE), nav.route)
        assertEquals(CuyaTab.CHALLENGE, nav.returnTab)
        assertEquals(ChallengeFocus.DECIDE, nav.challengeFocus)
    }

    @Test
    fun activeTabSurvivesConfigurationChangeRestorationWithoutResettingToHome() {
        val original = CuyaNavState()
            .navigateTab(CuyaTab.PROFILE)

        val restored = roundTripNav(original)
        assertEquals(RouteState.Tab(CuyaTab.PROFILE), restored.route)
        assertEquals(CuyaTab.PROFILE, restored.returnTab)
    }

    @Test
    fun bookmarksSettingsAndLessonRoutesPreserveTargetAndReturnTabAcrossRestoration() {
        val fromLearnToBookmarks = CuyaNavState()
            .openLearn("money_entrepreneurship")
            .openBookmarks()
        val restoredBookmarks = roundTripNav(fromLearnToBookmarks)
        assertEquals(RouteState.Bookmarks, restoredBookmarks.route)
        assertEquals(CuyaTab.LEARN, restoredBookmarks.returnTab)
        assertEquals("money_entrepreneurship", restoredBookmarks.learnCategoryId)
        assertEquals(RouteState.Tab(CuyaTab.LEARN), restoredBookmarks.goBackToTab().route)

        val fromChallengeToSettings = CuyaNavState()
            .openChallenge(ChallengeFocus.DO)
            .openSettings()
        val restoredSettings = roundTripNav(fromChallengeToSettings)
        assertEquals(RouteState.Settings, restoredSettings.route)
        assertEquals(CuyaTab.CHALLENGE, restoredSettings.returnTab)
        assertEquals(ChallengeFocus.DO, restoredSettings.challengeFocus)
        assertEquals(RouteState.Tab(CuyaTab.CHALLENGE), restoredSettings.goBackToTab().route)

        val fromProgressToLesson = CuyaNavState()
            .navigateTab(CuyaTab.PROGRESS)
            .openLesson("lesson:bias_01", LessonStage.DECISION_LAB)
        val restoredLesson = roundTripNav(fromProgressToLesson)
        assertEquals(RouteState.Lesson("lesson:bias_01", LessonStage.DECISION_LAB), restoredLesson.route)
        assertEquals(CuyaTab.PROGRESS, restoredLesson.returnTab)
        assertEquals(RouteState.Tab(CuyaTab.PROGRESS), restoredLesson.goBackToTab().route)
    }

    @Test
    fun backNavigationAfterChainedSubScreensReturnsToOriginatingTab() {
        val nav = CuyaNavState()
            .navigateTab(CuyaTab.HOME)
            .openBookmarks()
            .openLesson("l_algo", LessonStage.REFLECT)

        val restored = roundTripNav(nav)
        assertEquals(RouteState.Lesson("l_algo", LessonStage.REFLECT), restored.route)
        assertEquals(CuyaTab.HOME, restored.returnTab)
        assertEquals(RouteState.Tab(CuyaTab.HOME), restored.goBackToTab().route)
    }

    @Test
    fun reviewRoutePreservesTargetAndReturnTabAndRejectsBlankLessonId() {
        val nav = CuyaNavState()
            .openLearn("digital_intelligence")
            .openReview("di_01")

        val restored = roundTripNav(nav)
        assertEquals(RouteState.Review("di_01"), restored.route)
        assertEquals(CuyaTab.LEARN, restored.returnTab)
        assertEquals(RouteState.Tab(CuyaTab.LEARN), restored.goBackToTab().route)

        val blankReviewPayload = CuyaNavState.Saver.restore(
            listOf("review", "", "", "PROGRESS", "", "ALL")
        )
        assertEquals(RouteState.Tab(CuyaTab.PROGRESS), blankReviewPayload?.route)
    }

    @Test
    fun knowledgeMapRoutePreservesFocusLessonDomainFilterAndReturnTab() {
        val navWithFocus = CuyaNavState()
            .navigateTab(CuyaTab.PROGRESS)
            .openKnowledgeMap(focusLessonId = "di_01", domainFilter = "science_technology")

        val restored = roundTripNav(navWithFocus)
        assertEquals(
            RouteState.KnowledgeMap(focusLessonId = "di_01", domainFilter = "science_technology"),
            restored.route,
        )
        assertEquals(CuyaTab.PROGRESS, restored.returnTab)
        assertEquals(RouteState.Tab(CuyaTab.PROGRESS), restored.goBackToTab().route)

        val navUnfiltered = CuyaNavState()
            .openLearn("money_entrepreneurship")
            .openKnowledgeMap()
        val restoredUnfiltered = roundTripNav(navUnfiltered)
        assertEquals(RouteState.KnowledgeMap(focusLessonId = null, domainFilter = null), restoredUnfiltered.route)
        assertEquals(CuyaTab.LEARN, restoredUnfiltered.returnTab)
    }

    @Test
    fun decisionSimulatorAndActionHistoryRoutesPreserveFiltersAndReturnTab() {
        val simNav = CuyaNavState()
            .openChallenge(ChallengeFocus.DECIDE)
            .openDecisionSimulator(
                scenarioId = "prac_di_family_health_forward",
                focusLessonId = "di_01",
            )
        val restoredSim = roundTripNav(simNav)
        assertEquals(
            RouteState.DecisionSimulator(
                scenarioId = "prac_di_family_health_forward",
                focusLessonId = "di_01",
            ),
            restoredSim.route,
        )
        assertEquals(CuyaTab.CHALLENGE, restoredSim.returnTab)
        assertEquals(RouteState.Tab(CuyaTab.CHALLENGE), restoredSim.goBackToTab().route)

        val historyNav = CuyaNavState()
            .navigateTab(CuyaTab.PROGRESS)
            .openActionHistory(domainId = "money_entrepreneurship", topicId = "me_01")
        val restoredHistory = roundTripNav(historyNav)
        assertEquals(
            RouteState.ActionHistory(domainId = "money_entrepreneurship", topicId = "me_01"),
            restoredHistory.route,
        )
        assertEquals(CuyaTab.PROGRESS, restoredHistory.returnTab)
        assertEquals(RouteState.Tab(CuyaTab.PROGRESS), restoredHistory.goBackToTab().route)
    }

    @Test
    fun malformedSavedPayloadFallsBackGracefullyToSafeDefaults() {
        val emptyPayload = CuyaNavState.Saver.restore(emptyList<String>())
        assertEquals(RouteState.Tab(CuyaTab.HOME), emptyPayload?.route)

        val blankLessonPayload = CuyaNavState.Saver.restore(
            listOf("lesson", "", "QUIZ", "PROFILE", "", "THINK")
        )
        assertEquals(RouteState.Tab(CuyaTab.PROFILE), blankLessonPayload?.route)
        assertEquals(CuyaTab.PROFILE, blankLessonPayload?.returnTab)
        assertNull(blankLessonPayload?.learnCategoryId)
        assertEquals(ChallengeFocus.THINK, blankLessonPayload?.challengeFocus)
    }

    @Test
    fun lessonQuizAnswersAndReasoningTagsRoundTripCleanly() {
        val answers = mutableStateMapOf("q1" to 2, "q2:special" to 0)
        val savedAnswers = with(QuizAnswersSaver) { permissiveScope.save(answers) }
        val restoredAnswers = QuizAnswersSaver.restore(savedAnswers!!)!!
        assertEquals(2, restoredAnswers["q1"])
        assertEquals(0, restoredAnswers["q2:special"])
        assertEquals(2, restoredAnswers.size)

        val tags = listOf("Bukti", "Kepercayaan")
        val savedTags = with(StringListSaver) { permissiveScope.save(tags) }
        val restoredTags = StringListSaver.restore(savedTags!!)!!
        assertTrue(restoredTags == tags)
    }

    @Test
    fun expansionHubAndLabRoutesRoundTripAndRespectReturnToHub() {
        val fromProfileToHub = CuyaNavState()
            .navigateTab(CuyaTab.PROFILE)
            .openExpansionHub()
        val restoredHub = roundTripNav(fromProfileToHub)
        assertEquals(RouteState.ExpansionHub, restoredHub.route)
        assertEquals(CuyaTab.PROFILE, restoredHub.returnTab)
        assertEquals(RouteState.Tab(CuyaTab.PROFILE), restoredHub.goBack().route)

        val hubToLab = restoredHub.openExpansionLab(
            labId = com.example.expansion.ExpansionLabId.DECISION_CALIBRATION_JOURNAL,
            focusId = "cal_1",
        )
        val restoredLabFromHub = roundTripNav(hubToLab)
        assertEquals(
            RouteState.ExpansionLab(
                labId = com.example.expansion.ExpansionLabId.DECISION_CALIBRATION_JOURNAL,
                focusId = "cal_1",
            ),
            restoredLabFromHub.route,
        )
        assertTrue(restoredLabFromHub.returnToHub)
        assertEquals(RouteState.ExpansionHub, restoredLabFromHub.goBack().route)

        val directFromHomeToLab = CuyaNavState()
            .navigateTab(CuyaTab.HOME)
            .openExpansionLab(com.example.expansion.ExpansionLabId.LIFE_SIMULATOR)
        val restoredDirect = roundTripNav(directFromHomeToLab)
        assertEquals(RouteState.Tab(CuyaTab.HOME), restoredDirect.goBack().route)

        val invalidLabPayload = CuyaNavState.Saver.restore(
            listOf("expansion_lab", "UNKNOWN_LAB_XYZ", "", "HOME", "", "ALL", "0")
        )
        assertEquals(RouteState.ExpansionHub, invalidLabPayload?.route)
    }

    @Test
    fun developerProfileRouteRoundTripsAndReturnsToOriginatingTab() {
        val fromProfile = CuyaNavState()
            .navigateTab(CuyaTab.PROFILE)
            .openDeveloperProfile()
        val restored = roundTripNav(fromProfile)
        assertEquals(RouteState.DeveloperProfile, restored.route)
        assertEquals(CuyaTab.PROFILE, restored.returnTab)
        assertEquals(RouteState.Tab(CuyaTab.PROFILE), restored.goBack().route)
        assertEquals(RouteState.Tab(CuyaTab.PROFILE), restored.goBackToTab().route)
    }
}
