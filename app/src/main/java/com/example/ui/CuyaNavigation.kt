package com.example.ui

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import com.example.expansion.ExpansionLabId
import com.example.model.ChallengeFocus
import com.example.model.LessonStage

enum class CuyaTab(val routeKey: String) {
    HOME("home"),
    LEARN("learn"),
    CHALLENGE("challenge"),
    PROGRESS("progress"),
    PROFILE("profile"),
}

sealed interface RouteState {
    data class Tab(val tab: CuyaTab) : RouteState
    data object Bookmarks : RouteState
    data object Settings : RouteState
    data class Lesson(val lessonId: String, val initialStage: LessonStage) : RouteState
    data class Review(val lessonId: String) : RouteState
    data class KnowledgeMap(
        val focusLessonId: String? = null,
        val domainFilter: String? = null,
    ) : RouteState
    data class DecisionSimulator(
        val scenarioId: String? = null,
        val focusLessonId: String? = null,
    ) : RouteState
    data class ActionHistory(
        val domainId: String? = null,
        val topicId: String? = null,
    ) : RouteState
    data object ExpansionHub : RouteState
    data class ExpansionLab(
        val labId: ExpansionLabId,
        val focusId: String? = null,
    ) : RouteState
    data object DeveloperProfile : RouteState
}

data class CuyaNavState(
    val route: RouteState = RouteState.Tab(CuyaTab.HOME),
    val returnTab: CuyaTab = CuyaTab.HOME,
    val learnCategoryId: String? = null,
    val challengeFocus: ChallengeFocus = ChallengeFocus.ALL,
    val returnToHub: Boolean = false,
) {
    fun navigateTab(tab: CuyaTab): CuyaNavState = copy(
        route = RouteState.Tab(tab),
        returnTab = tab,
        returnToHub = false,
    )

    fun openLesson(
        lessonId: String,
        initialStage: LessonStage = LessonStage.LEARN,
    ): CuyaNavState {
        val nextReturnTab = (route as? RouteState.Tab)?.tab ?: returnTab
        return copy(
            route = RouteState.Lesson(lessonId = lessonId, initialStage = initialStage),
            returnTab = nextReturnTab,
            returnToHub = false,
        )
    }

    fun openReview(lessonId: String): CuyaNavState {
        val nextReturnTab = (route as? RouteState.Tab)?.tab ?: returnTab
        return copy(
            route = RouteState.Review(lessonId = lessonId),
            returnTab = nextReturnTab,
            returnToHub = false,
        )
    }

    fun openKnowledgeMap(
        focusLessonId: String? = null,
        domainFilter: String? = null,
    ): CuyaNavState {
        val nextReturnTab = (route as? RouteState.Tab)?.tab ?: returnTab
        return copy(
            route = RouteState.KnowledgeMap(
                focusLessonId = focusLessonId?.takeIf { it.isNotBlank() },
                domainFilter = domainFilter?.takeIf { it.isNotBlank() },
            ),
            returnTab = nextReturnTab,
            returnToHub = false,
        )
    }

    fun openDecisionSimulator(
        scenarioId: String? = null,
        focusLessonId: String? = null,
    ): CuyaNavState {
        val nextReturnTab = (route as? RouteState.Tab)?.tab ?: returnTab
        return copy(
            route = RouteState.DecisionSimulator(
                scenarioId = scenarioId?.takeIf { it.isNotBlank() },
                focusLessonId = focusLessonId?.takeIf { it.isNotBlank() },
            ),
            returnTab = nextReturnTab,
            returnToHub = false,
        )
    }

    fun openActionHistory(
        domainId: String? = null,
        topicId: String? = null,
    ): CuyaNavState {
        val nextReturnTab = (route as? RouteState.Tab)?.tab ?: returnTab
        return copy(
            route = RouteState.ActionHistory(
                domainId = domainId?.takeIf { it.isNotBlank() },
                topicId = topicId?.takeIf { it.isNotBlank() },
            ),
            returnTab = nextReturnTab,
            returnToHub = false,
        )
    }

    fun openExpansionHub(): CuyaNavState {
        val nextReturnTab = (route as? RouteState.Tab)?.tab ?: returnTab
        return copy(
            route = RouteState.ExpansionHub,
            returnTab = nextReturnTab,
            returnToHub = false,
        )
    }

    fun openExpansionLab(
        labId: ExpansionLabId,
        focusId: String? = null,
        fromHub: Boolean = (route is RouteState.ExpansionHub),
    ): CuyaNavState {
        val nextReturnTab = (route as? RouteState.Tab)?.tab ?: returnTab
        return copy(
            route = RouteState.ExpansionLab(
                labId = labId,
                focusId = focusId?.takeIf { it.isNotBlank() },
            ),
            returnTab = nextReturnTab,
            returnToHub = fromHub,
        )
    }

    fun openLearn(categoryId: String? = null): CuyaNavState = copy(
        route = RouteState.Tab(CuyaTab.LEARN),
        returnTab = CuyaTab.LEARN,
        learnCategoryId = categoryId,
        returnToHub = false,
    )

    fun selectLearnCategory(categoryId: String?): CuyaNavState = copy(
        learnCategoryId = categoryId,
    )

    fun openChallenge(focus: ChallengeFocus = ChallengeFocus.ALL): CuyaNavState = copy(
        route = RouteState.Tab(CuyaTab.CHALLENGE),
        returnTab = CuyaTab.CHALLENGE,
        challengeFocus = focus,
        returnToHub = false,
    )

    fun selectChallengeFocus(focus: ChallengeFocus): CuyaNavState = copy(
        challengeFocus = focus,
    )

    fun openBookmarks(): CuyaNavState {
        val nextReturnTab = (route as? RouteState.Tab)?.tab ?: returnTab
        return copy(
            route = RouteState.Bookmarks,
            returnTab = nextReturnTab,
            returnToHub = false,
        )
    }

    fun openSettings(): CuyaNavState {
        val nextReturnTab = (route as? RouteState.Tab)?.tab ?: returnTab
        return copy(
            route = RouteState.Settings,
            returnTab = nextReturnTab,
            returnToHub = false,
        )
    }

    fun openDeveloperProfile(): CuyaNavState {
        val nextReturnTab = (route as? RouteState.Tab)?.tab ?: returnTab
        return copy(
            route = RouteState.DeveloperProfile,
            returnTab = nextReturnTab,
            returnToHub = false,
        )
    }

    fun goBack(): CuyaNavState = if (route is RouteState.ExpansionLab && returnToHub) {
        copy(route = RouteState.ExpansionHub, returnToHub = false)
    } else {
        copy(route = RouteState.Tab(returnTab), returnToHub = false)
    }

    fun goBackToTab(): CuyaNavState = copy(
        route = RouteState.Tab(returnTab),
        returnToHub = false,
    )

    companion object {
        private const val ROUTE_TAB = "tab"
        private const val ROUTE_BOOKMARKS = "bookmarks"
        private const val ROUTE_SETTINGS = "settings"
        private const val ROUTE_LESSON = "lesson"
        private const val ROUTE_REVIEW = "review"
        private const val ROUTE_KNOWLEDGE_MAP = "knowledge_map"
        private const val ROUTE_DECISION_SIM = "decision_sim"
        private const val ROUTE_ACTION_HISTORY = "action_history"
        private const val ROUTE_EXPANSION_HUB = "expansion_hub"
        private const val ROUTE_EXPANSION_LAB = "expansion_lab"
        private const val ROUTE_DEVELOPER_PROFILE = "developer_profile"

        val Saver: Saver<CuyaNavState, Any> = listSaver(
            save = { state ->
                val encodedRoute = when (val r = state.route) {
                    is RouteState.Tab -> listOf(ROUTE_TAB, r.tab.name, "")
                    RouteState.Bookmarks -> listOf(ROUTE_BOOKMARKS, "", "")
                    RouteState.Settings -> listOf(ROUTE_SETTINGS, "", "")
                    is RouteState.Lesson -> listOf(ROUTE_LESSON, r.lessonId, r.initialStage.name)
                    is RouteState.Review -> listOf(ROUTE_REVIEW, r.lessonId, "")
                    is RouteState.KnowledgeMap -> listOf(
                        ROUTE_KNOWLEDGE_MAP,
                        r.focusLessonId.orEmpty(),
                        r.domainFilter.orEmpty(),
                    )
                    is RouteState.DecisionSimulator -> listOf(
                        ROUTE_DECISION_SIM,
                        r.scenarioId.orEmpty(),
                        r.focusLessonId.orEmpty(),
                    )
                    is RouteState.ActionHistory -> listOf(
                        ROUTE_ACTION_HISTORY,
                        r.domainId.orEmpty(),
                        r.topicId.orEmpty(),
                    )
                    RouteState.ExpansionHub -> listOf(ROUTE_EXPANSION_HUB, "", "")
                    is RouteState.ExpansionLab -> listOf(
                        ROUTE_EXPANSION_LAB,
                        r.labId.name,
                        r.focusId.orEmpty(),
                    )
                    RouteState.DeveloperProfile -> listOf(ROUTE_DEVELOPER_PROFILE, "", "")
                }
                listOf(
                    encodedRoute[0],
                    encodedRoute[1],
                    encodedRoute[2],
                    state.returnTab.name,
                    state.learnCategoryId.orEmpty(),
                    state.challengeFocus.name,
                    if (state.returnToHub) "1" else "0",
                )
            },
            restore = { saved ->
                if (saved.size < 6) return@listSaver CuyaNavState()
                val kind = saved[0]
                val arg1 = saved[1]
                val arg2 = saved[2]
                val returnTab = CuyaTab.entries.find { it.name == saved[3] } ?: CuyaTab.HOME
                val learnCategoryId = saved[4].ifEmpty { null }
                val challengeFocus = ChallengeFocus.entries.find { it.name == saved[5] } ?: ChallengeFocus.ALL
                val returnToHub = saved.getOrNull(6) == "1"

                val restoredRoute: RouteState = when (kind) {
                    ROUTE_TAB -> {
                        val tab = CuyaTab.entries.find { it.name == arg1 } ?: CuyaTab.HOME
                        RouteState.Tab(tab)
                    }
                    ROUTE_BOOKMARKS -> RouteState.Bookmarks
                    ROUTE_SETTINGS -> RouteState.Settings
                    ROUTE_LESSON -> {
                        val stage = LessonStage.entries.find { it.name == arg2 } ?: LessonStage.LEARN
                        if (arg1.isNotBlank()) {
                            RouteState.Lesson(lessonId = arg1, initialStage = stage)
                        } else {
                            RouteState.Tab(returnTab)
                        }
                    }
                    ROUTE_REVIEW -> {
                        if (arg1.isNotBlank()) {
                            RouteState.Review(lessonId = arg1)
                        } else {
                            RouteState.Tab(returnTab)
                        }
                    }
                    ROUTE_KNOWLEDGE_MAP -> {
                        RouteState.KnowledgeMap(
                            focusLessonId = arg1.ifBlank { null },
                            domainFilter = arg2.ifBlank { null },
                        )
                    }
                    ROUTE_DECISION_SIM -> {
                        RouteState.DecisionSimulator(
                            scenarioId = arg1.ifBlank { null },
                            focusLessonId = arg2.ifBlank { null },
                        )
                    }
                    ROUTE_ACTION_HISTORY -> {
                        RouteState.ActionHistory(
                            domainId = arg1.ifBlank { null },
                            topicId = arg2.ifBlank { null },
                        )
                    }
                    ROUTE_EXPANSION_HUB -> RouteState.ExpansionHub
                    ROUTE_EXPANSION_LAB -> {
                        val lab = ExpansionLabId.entries.find { it.name == arg1 }
                        if (lab != null) {
                            RouteState.ExpansionLab(labId = lab, focusId = arg2.ifBlank { null })
                        } else {
                            RouteState.ExpansionHub
                        }
                    }
                    ROUTE_DEVELOPER_PROFILE -> RouteState.DeveloperProfile
                    else -> RouteState.Tab(CuyaTab.HOME)
                }

                CuyaNavState(
                    route = restoredRoute,
                    returnTab = returnTab,
                    learnCategoryId = learnCategoryId,
                    challengeFocus = challengeFocus,
                    returnToHub = returnToHub,
                )
            },
        )
    }
}
