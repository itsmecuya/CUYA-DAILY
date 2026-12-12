package com.cuya.daily.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.cuya.daily.CuyaDailyAppContainer
import com.cuya.daily.core.ui.components.CuyaErrorState
import com.cuya.daily.core.ui.components.CuyaLoadingState
import com.cuya.daily.core.ui.strings.LocalAppStrings
import com.cuya.daily.core.ui.theme.CuyaSpacing
import com.cuya.daily.feature.bookmarks.BookmarksScreen
import com.cuya.daily.feature.bookmarks.BookmarksViewModel
import com.cuya.daily.feature.challenge.ChallengeScreen
import com.cuya.daily.feature.challenge.ChallengeViewModel
import com.cuya.daily.feature.home.HomeScreen
import com.cuya.daily.feature.home.HomeViewModel
import com.cuya.daily.feature.learn.LearnScreen
import com.cuya.daily.feature.learn.LearnViewModel
import com.cuya.daily.feature.lesson.LessonDetailScreen
import com.cuya.daily.feature.lesson.LessonStage
import com.cuya.daily.feature.lesson.LessonViewModel
import com.cuya.daily.feature.onboarding.OnboardingScreen
import com.cuya.daily.feature.profile.ProfileAndSettingsViewModel
import com.cuya.daily.feature.profile.ProfileScreen
import com.cuya.daily.feature.profile.SettingsScreen
import com.cuya.daily.feature.progress.ProgressScreen
import com.cuya.daily.feature.progress.ProgressViewModel
import com.cuya.daily.ui.navigation.BottomNavTab
import com.cuya.daily.ui.navigation.CuyaRoutes
import com.cuya.daily.ui.state.AppShellUiState
import com.cuya.daily.ui.state.AppShellViewModel
import com.cuya.daily.ui.state.SeedUiState

@Composable
fun CuyaDailyApp(
    container: CuyaDailyAppContainer,
    appShellViewModel: AppShellViewModel,
    shellState: AppShellUiState,
    modifier: Modifier = Modifier
) {
    when (val seed = shellState.seedState) {
        SeedUiState.Loading -> {
            Surface(
                modifier = modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(CuyaSpacing.Default),
                    verticalArrangement = Arrangement.Center
                ) {
                    CuyaLoadingState()
                }
            }
        }

        is SeedUiState.Error -> {
            Surface(
                modifier = modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(CuyaSpacing.Default),
                    verticalArrangement = Arrangement.Center
                ) {
                    CuyaErrorState(
                        message = seed.message,
                        onRetry = appShellViewModel::retrySeed
                    )
                }
            }
        }

        is SeedUiState.Ready -> {
            if (!shellState.preferences.onboardingCompleted) {
                OnboardingScreen(
                    preferences = shellState.preferences,
                    onSelectLanguage = appShellViewModel::setLanguage,
                    onSelectThemeMode = appShellViewModel::setThemeMode,
                    onSetLearnerName = appShellViewModel::setLearnerName,
                    onSetDailyGoalMinutes = appShellViewModel::setDailyGoalMinutes,
                    onFinishOnboarding = appShellViewModel::completeOnboarding,
                    modifier = modifier
                )
            } else {
                CuyaMainScaffold(
                    container = container,
                    modifier = modifier
                )
            }
        }
    }
}

@Composable
private fun CuyaMainScaffold(
    container: CuyaDailyAppContainer,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val strings = LocalAppStrings.current
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = currentDestination?.route in CuyaRoutes.topLevelRoutes

    var pendingLearnCategoryId by rememberSaveable { mutableStateOf<String?>(null) }

    // Shared across ProfileScreen (tab) and SettingsScreen (supporting route) so
    // DataStore/Room flows are never duplicated.
    val profileAndSettingsViewModel: ProfileAndSettingsViewModel = viewModel(
        factory = container.profileAndSettingsViewModelFactory()
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    BottomNavTab.entries.forEach { tab ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.route == tab.route
                        } == true
                        val label = tab.label(strings)
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToTopLevelTab(navController, tab.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = label
                                )
                            },
                            label = {
                                Text(
                                    text = label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            NavHost(
                navController = navController,
                startDestination = CuyaRoutes.HOME,
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
            ) {
            composable(CuyaRoutes.HOME) {
                val homeViewModel: HomeViewModel = viewModel(
                    factory = container.homeViewModelFactory()
                )
                HomeScreen(
                    viewModel = homeViewModel,
                    onOpenLesson = { lessonId ->
                        navController.navigate(CuyaRoutes.lessonDetail(lessonId)) {
                            launchSingleTop = true
                        }
                    },
                    onOpenDecisionLab = { lessonId ->
                        navController.navigate(
                            CuyaRoutes.lessonDetail(lessonId, LessonStage.DECISION_LAB)
                        ) {
                            launchSingleTop = true
                        }
                    },
                    onOpenCategory = { categoryId ->
                        pendingLearnCategoryId = categoryId
                        navigateToTopLevelTab(navController, CuyaRoutes.LEARN)
                    },
                    onOpenLearn = {
                        navigateToTopLevelTab(navController, CuyaRoutes.LEARN)
                    },
                    onOpenChallenge = {
                        navigateToTopLevelTab(navController, CuyaRoutes.CHALLENGE)
                    },
                    onOpenBookmarks = {
                        navController.navigate(CuyaRoutes.BOOKMARKS) {
                            launchSingleTop = true
                        }
                    },
                    onOpenSettings = {
                        navController.navigate(CuyaRoutes.SETTINGS) {
                            launchSingleTop = true
                        }
                    },
                    onOpenLessonStage = { lessonId, stage ->
                        navController.navigate(CuyaRoutes.lessonDetail(lessonId, stage)) {
                            launchSingleTop = true
                        }
                    },
                    onOpenProgress = {
                        navigateToTopLevelTab(navController, CuyaRoutes.PROGRESS)
                    }
                )
            }

            composable(CuyaRoutes.LEARN) {
                val learnViewModel: LearnViewModel = viewModel(
                    factory = container.learnViewModelFactory()
                )
                LaunchedEffect(pendingLearnCategoryId) {
                    val categoryId = pendingLearnCategoryId
                    if (categoryId != null) {
                        learnViewModel.openCategoryFromOverview(categoryId)
                        pendingLearnCategoryId = null
                    }
                }
                LearnScreen(
                    viewModel = learnViewModel,
                    onOpenLesson = { lessonId ->
                        navController.navigate(CuyaRoutes.lessonDetail(lessonId)) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(CuyaRoutes.CHALLENGE) {
                val challengeViewModel: ChallengeViewModel = viewModel(
                    factory = container.challengeViewModelFactory()
                )
                ChallengeScreen(
                    viewModel = challengeViewModel,
                    onOpenLessonStage = { lessonId, stage ->
                        navController.navigate(CuyaRoutes.lessonDetail(lessonId, stage)) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(CuyaRoutes.PROGRESS) {
                val progressViewModel: ProgressViewModel = viewModel(
                    factory = container.progressViewModelFactory()
                )
                ProgressScreen(
                    viewModel = progressViewModel,
                    onOpenCategory = { categoryId ->
                        pendingLearnCategoryId = categoryId
                        navigateToTopLevelTab(navController, CuyaRoutes.LEARN)
                    },
                    onOpenLesson = { lessonId ->
                        navController.navigate(CuyaRoutes.lessonDetail(lessonId)) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(CuyaRoutes.PROFILE) {
                ProfileScreen(
                    viewModel = profileAndSettingsViewModel,
                    onOpenBookmarks = {
                        navController.navigate(CuyaRoutes.BOOKMARKS) {
                            launchSingleTop = true
                        }
                    },
                    onOpenProgress = {
                        navigateToTopLevelTab(navController, CuyaRoutes.PROGRESS)
                    },
                    onOpenSettings = {
                        navController.navigate(CuyaRoutes.SETTINGS) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(
                route = CuyaRoutes.LESSON_DETAIL_PATTERN,
                arguments = listOf(
                    navArgument(CuyaRoutes.ARG_LESSON_ID) {
                        type = NavType.StringType
                    },
                    navArgument(CuyaRoutes.ARG_STAGE) {
                        type = NavType.StringType
                        defaultValue = LessonStage.LEARN.name
                    }
                )
            ) { backStackEntry ->
                val lessonId = backStackEntry.arguments?.getString(CuyaRoutes.ARG_LESSON_ID).orEmpty()
                val stageName = backStackEntry.arguments?.getString(CuyaRoutes.ARG_STAGE)
                val initialStage = LessonStage.entries.firstOrNull { it.name == stageName }
                    ?: LessonStage.LEARN
                val lessonViewModel: LessonViewModel = viewModel(
                    factory = container.lessonViewModelFactory(
                        lessonId = lessonId,
                        initialStage = initialStage
                    )
                )
                LessonDetailScreen(
                    viewModel = lessonViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(CuyaRoutes.BOOKMARKS) {
                val bookmarksViewModel: BookmarksViewModel = viewModel(
                    factory = container.bookmarksViewModelFactory()
                )
                BookmarksScreen(
                    viewModel = bookmarksViewModel,
                    onBack = { navController.popBackStack() },
                    onOpenLesson = { lessonId ->
                        navController.navigate(CuyaRoutes.lessonDetail(lessonId)) {
                            launchSingleTop = true
                        }
                    },
                    onExploreLessons = {
                        navController.popBackStack()
                        navigateToTopLevelTab(navController, CuyaRoutes.LEARN)
                    }
                )
            }

            composable(CuyaRoutes.SETTINGS) {
                SettingsScreen(
                    viewModel = profileAndSettingsViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
        }
    }
}

private fun navigateToTopLevelTab(
    navController: NavHostController,
    route: String
) {
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
