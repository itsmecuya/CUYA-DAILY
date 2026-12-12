package com.example.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.ui.Alignment
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Surface
import com.example.connectivity.ConnectivityStatus
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppLanguage
import com.example.model.ChallengeFocus
import com.example.model.LessonStage
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.ChallengeScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SettingsScreen

enum class CuyaTab(val routeKey: String) {
    HOME("home"),
    LEARN("learn"),
    CHALLENGE("challenge"),
    PROGRESS("progress"),
    PROFILE("profile"),
}

private sealed interface RouteState {
    data class Tab(val tab: CuyaTab) : RouteState
    data object Bookmarks : RouteState
    data object Settings : RouteState
    data class Lesson(val lessonId: String, val initialStage: LessonStage) : RouteState
}

@Composable
fun CuyaApp(
    viewModel: CuyaViewModel,
    state: CuyaUiState,
) {
    if (!state.isLoaded) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        )
        return
    }

    if (!state.preferences.onboardingCompleted) {
        OnboardingScreen(
            state = state,
            onSetLanguage = viewModel::setLanguage,
            onSetThemeMode = viewModel::setThemeMode,
            onSetLearnerName = viewModel::setLearnerName,
            onSetDailyGoal = viewModel::setDailyGoalMinutes,
            onFinish = { viewModel.setOnboardingCompleted(true) },
        )
        return
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val connectivity by viewModel.connectivityState.collectAsStateWithLifecycle()
    val lastDiagnostic by viewModel.lastDiagnostic.collectAsStateWithLifecycle()
    val isDiagnosticRunning by viewModel.isDiagnosticRunning.collectAsStateWithLifecycle()
    var route by remember { mutableStateOf<RouteState>(RouteState.Tab(CuyaTab.HOME)) }
    var returnTab by rememberSaveable { mutableStateOf(CuyaTab.HOME) }
    var learnCategoryId by rememberSaveable { mutableStateOf<String?>(null) }
    var challengeFocus by rememberSaveable { mutableStateOf(ChallengeFocus.ALL) }

    LaunchedEffect(state.notice) {
        val message = state.notice ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearNotice()
    }

    fun navigateTab(tab: CuyaTab) {
        returnTab = tab
        route = RouteState.Tab(tab)
    }

    fun openLesson(lessonId: String, initialStage: LessonStage = LessonStage.LEARN) {
        val current = route
        if (current is RouteState.Tab) {
            returnTab = current.tab
        }
        route = RouteState.Lesson(lessonId = lessonId, initialStage = initialStage)
    }

    fun openLearn(categoryId: String? = null) {
        learnCategoryId = categoryId
        returnTab = CuyaTab.LEARN
        route = RouteState.Tab(CuyaTab.LEARN)
    }

    fun openChallenge(focus: ChallengeFocus = ChallengeFocus.ALL) {
        challengeFocus = focus
        returnTab = CuyaTab.CHALLENGE
        route = RouteState.Tab(CuyaTab.CHALLENGE)
    }

    fun openBookmarks() {
        val current = route
        if (current is RouteState.Tab) {
            returnTab = current.tab
        }
        route = RouteState.Bookmarks
    }

    fun openSettings() {
        val current = route
        if (current is RouteState.Tab) {
            returnTab = current.tab
        }
        route = RouteState.Settings
    }

    fun goBackToTab() {
        route = RouteState.Tab(returnTab)
    }

    val strings = state.strings
    val navItems = remember(strings) {
        listOf(
            NavItem(CuyaTab.HOME, strings.navHome, Icons.Filled.Home, Icons.Outlined.Home),
            NavItem(CuyaTab.LEARN, strings.navLearn, Icons.Filled.Explore, Icons.Outlined.Explore),
            NavItem(
                CuyaTab.CHALLENGE,
                strings.navChallenge,
                Icons.Filled.LocalFireDepartment,
                Icons.Outlined.LocalFireDepartment,
            ),
            NavItem(
                CuyaTab.PROGRESS,
                strings.navProgress,
                Icons.AutoMirrored.Filled.TrendingUp,
                Icons.AutoMirrored.Outlined.TrendingUp,
            ),
            NavItem(CuyaTab.PROFILE, strings.navProfile, Icons.Filled.Person, Icons.Outlined.Person),
        )
    }

    val activeRoute = route
    val showChrome = activeRoute is RouteState.Tab

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showChrome && !useNavRail) {
                    val activeTab = (activeRoute as RouteState.Tab).tab
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                    ) {
                        navItems.forEach { item ->
                            val selected = activeTab == item.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag("nav_${item.tab.routeKey}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (showChrome && useNavRail) {
                    val activeTab = (activeRoute as RouteState.Tab).tab
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        Spacer(Modifier.weight(1f))
                        navItems.forEach { item ->
                            val selected = activeTab == item.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag("rail_${item.tab.routeKey}"),
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .widthIn(max = 880.dp),
                    ) {
                        val isId = state.preferences.language == AppLanguage.ID
                        AnimatedVisibility(
                            visible = connectivity.status == ConnectivityStatus.OFFLINE ||
                                connectivity.status == ConnectivityStatus.LIMITED,
                        ) {
                            val limited = connectivity.status == ConnectivityStatus.LIMITED
                            Surface(
                                color = if (limited) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.WifiOff,
                                        contentDescription = null,
                                        tint = if (limited) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = when {
                                            limited && isId -> "Koneksi terbatas — semua fitur lokal tetap aktif"
                                            limited -> "Limited connection — all local features stay active"
                                            isId -> "Offline otomatis — semua data & materi lokal tetap tersedia"
                                            else -> "Automatic offline mode — all local content & data stay ready"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (limited) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                        Box(modifier = Modifier.weight(1f)) {
                        Crossfade(
                            targetState = activeRoute,
                            label = "cuya_route",
                        ) { current ->
                when (current) {
                    is RouteState.Tab -> when (current.tab) {
                        CuyaTab.HOME -> HomeScreen(
                            state = state,
                            catalog = viewModel.catalog,
                            onOpenLesson = ::openLesson,
                            onOpenLearn = ::openLearn,
                            onOpenChallenge = ::openChallenge,
                            onOpenBookmarks = ::openBookmarks,
                            onOpenSettings = ::openSettings,
                            onOpenProgress = { navigateTab(CuyaTab.PROGRESS) },
                            onSaveReflection = { lessonId, note ->
                                viewModel.saveReflectionNote(lessonId, note)
                                viewModel.showNotice(state.strings.lessonReflectionSaved)
                            },
                        )

                        CuyaTab.LEARN -> LearnScreen(
                            state = state,
                            catalog = viewModel.catalog,
                            openKnowledgeRepository = viewModel.openKnowledge,
                            connectivity = connectivity,
                            selectedCategoryId = learnCategoryId,
                            onSelectCategory = { learnCategoryId = it },
                            onOpenLesson = ::openLesson,
                            onToggleBookmark = { lessonId ->
                                val added = viewModel.toggleBookmark(lessonId)
                                val isId = state.preferences.language == AppLanguage.ID
                                viewModel.showNotice(
                                    when {
                                        added && isId -> "Disimpan ke bookmark"
                                        added -> "Saved to bookmarks"
                                        isId -> "Dihapus dari simpanan"
                                        else -> "Removed from bookmarks"
                                    },
                                )
                            },
                        )

                        CuyaTab.CHALLENGE -> ChallengeScreen(
                            state = state,
                            catalog = viewModel.catalog,
                            focus = challengeFocus,
                            onChangeFocus = { challengeFocus = it },
                            onOpenLesson = ::openLesson,
                            onToggleGrowthAction = viewModel::toggleGrowthAction,
                        )

                        CuyaTab.PROGRESS -> ProgressScreen(
                            state = state,
                            catalog = viewModel.catalog,
                            onOpenLesson = ::openLesson,
                            onOpenLearn = { categoryId -> openLearn(categoryId) },
                            onClearAllData = viewModel::clearAllPrivateData,
                            onShowNotice = viewModel::showNotice,
                        )

                        CuyaTab.PROFILE -> ProfileScreen(
                            state = state,
                            onSetLearnerName = viewModel::setLearnerName,
                            onSetDailyGoal = viewModel::setDailyGoalMinutes,
                            onToggleFocusCategory = viewModel::toggleFocusCategory,
                            onOpenBookmarks = ::openBookmarks,
                            onOpenProgress = { navigateTab(CuyaTab.PROGRESS) },
                            onOpenSettings = ::openSettings,
                            onShowNotice = viewModel::showNotice,
                        )
                    }

                    RouteState.Bookmarks -> BookmarksScreen(
                        state = state,
                        onBack = ::goBackToTab,
                        onOpenLesson = ::openLesson,
                        onOpenLearn = { openLearn(null) },
                        onToggleBookmark = viewModel::toggleBookmark,
                    )

                    RouteState.Settings -> SettingsScreen(
                        state = state,
                        connectivity = connectivity,
                        lastDiagnostic = lastDiagnostic,
                        isDiagnosticRunning = isDiagnosticRunning,
                        onRunDiagnostic = viewModel::runConnectivityDiagnostic,
                        onBack = ::goBackToTab,
                        onSetThemeMode = viewModel::setThemeMode,
                        onSetLanguage = viewModel::setLanguage,
                        onSetReaderFontScale = viewModel::setReaderFontScale,
                        onSetLearnerName = viewModel::setLearnerName,
                        onSetDailyGoal = viewModel::setDailyGoalMinutes,
                        onSetOnlineExplorer = viewModel::setOnlineExplorerEnabled,
                        onSetAiCompanion = viewModel::setAiCompanionEnabled,
                        onRestoreBackup = viewModel::restoreBackup,
                        onResetPreferences = viewModel::resetPrivacyAndPreferences,
                        onClearAllData = viewModel::clearAllPrivateData,
                        onShowNotice = viewModel::showNotice,
                    )

                    is RouteState.Lesson -> {
                        val detail = remember(current.lessonId, state.preferences.language, state.activity) {
                            viewModel.getLessonDetail(current.lessonId)
                        }
                        LessonDetailScreen(
                            lessonId = current.lessonId,
                            initialStage = current.initialStage,
                            detail = detail,
                            state = state,
                            catalog = viewModel.catalog,
                            onBack = ::goBackToTab,
                            onToggleBookmark = viewModel::toggleBookmark,
                            onToggleGrowthAction = viewModel::toggleGrowthAction,
                            onSubmitQuiz = viewModel::submitQuizResult,
                            onSubmitDecision = viewModel::submitDecisionChoice,
                            onSaveDecisionReasoning = viewModel::saveDecisionReasoning,
                            onSaveReflection = viewModel::saveReflectionNote,
                            onMarkCompleted = viewModel::markLessonCompleted,
                            onShowNotice = viewModel::showNotice,
                        )
                        }
                        }
                    }
                }
            }
        }
    }
}
}
}

private data class NavItem(
    val tab: CuyaTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)
