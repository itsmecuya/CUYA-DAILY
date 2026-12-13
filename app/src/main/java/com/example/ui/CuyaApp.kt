package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppLanguage
import com.example.model.ChallengeFocus
import com.example.model.LessonStage
import com.example.ui.screens.ActionHistoryScreen
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.ChallengeScreen
import com.example.ui.screens.DecisionSimulatorScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.KnowledgeMapScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.ReviewSessionScreen
import com.example.expansion.ExpansionLabId
import com.example.ui.screens.DeveloperProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.expansion.ExpansionHubScreen
import com.example.ui.screens.expansion.ExpansionLabScreen

@Composable
fun CuyaApp(
    viewModel: CuyaViewModel,
    state: CuyaUiState,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val connectivity by viewModel.connectivityState.collectAsStateWithLifecycle()
    val lastDiagnostic by viewModel.lastDiagnostic.collectAsStateWithLifecycle()
    val isDiagnosticRunning by viewModel.isDiagnosticRunning.collectAsStateWithLifecycle()
    val remoteUpdateReport by viewModel.remoteUpdateReport.collectAsStateWithLifecycle()
    val appReleaseReport by viewModel.appReleaseReport.collectAsStateWithLifecycle()
    val isAppReleaseChecking by viewModel.isAppReleaseChecking.collectAsStateWithLifecycle()
    val manifestPreview by viewModel.manifestPreview.collectAsStateWithLifecycle()
    val isUpdateSyncing by viewModel.isUpdateSyncing.collectAsStateWithLifecycle()
    val installedPackRecords by viewModel.installedPackRecords.collectAsStateWithLifecycle()
    val activeRemoteConfigs by viewModel.activeRemoteConfigs.collectAsStateWithLifecycle()
    val mentorResponse by viewModel.mentorResponse.collectAsStateWithLifecycle()
    val accountSession by viewModel.accountSession.collectAsStateWithLifecycle()
    val deviceSupportsCredentialManager by viewModel.deviceSupportsCredentialManager.collectAsStateWithLifecycle()
    val providerDescriptors by viewModel.providerDescriptors.collectAsStateWithLifecycle()
    val studioIntelligenceResponses by viewModel.studioIntelligenceResponses.collectAsStateWithLifecycle()
    val aiRouterDiagnostics by viewModel.aiRouterDiagnostics.collectAsStateWithLifecycle()
    val cloudSyncReport by viewModel.cloudSyncReport.collectAsStateWithLifecycle()
    val driveBackupState by viewModel.driveBackupState.collectAsStateWithLifecycle()
    val pendingDriveAuthIntentSender by viewModel.pendingDriveAuthIntentSender.collectAsStateWithLifecycle()
    val storageSummary by viewModel.storageSummary.collectAsStateWithLifecycle()
    var navState by rememberSaveable(stateSaver = CuyaNavState.Saver) { mutableStateOf(CuyaNavState()) }

    val appContext = LocalContext.current
    val driveAuthResolutionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult(),
    ) { result ->
        viewModel.completeDriveAuthorizationResult(
            activityContext = appContext,
            resultCode = result.resultCode,
            data = result.data,
        )
    }
    LaunchedEffect(pendingDriveAuthIntentSender) {
        val sender = pendingDriveAuthIntentSender ?: return@LaunchedEffect
        viewModel.consumePendingDriveAuthIntentSender()
        runCatching {
            driveAuthResolutionLauncher.launch(IntentSenderRequest.Builder(sender).build())
        }.onFailure { err ->
            viewModel.showNotice(err.message ?: "Unable to launch Google Drive consent prompt.")
        }
    }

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

    LaunchedEffect(state.notice) {
        val message = state.notice ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearNotice()
    }

    fun navigateTab(tab: CuyaTab) {
        navState = navState.navigateTab(tab)
    }

    fun openLesson(lessonId: String, initialStage: LessonStage = LessonStage.LEARN) {
        navState = navState.openLesson(lessonId = lessonId, initialStage = initialStage)
    }

    fun openReview(lessonId: String) {
        navState = navState.openReview(lessonId = lessonId)
    }

    fun openKnowledgeMap(focusLessonId: String? = null, domainFilter: String? = null) {
        navState = navState.openKnowledgeMap(focusLessonId = focusLessonId, domainFilter = domainFilter)
    }

    fun openDecisionSimulator(scenarioId: String? = null, focusLessonId: String? = null) {
        navState = navState.openDecisionSimulator(scenarioId = scenarioId, focusLessonId = focusLessonId)
    }

    fun openActionHistory(domainId: String? = null, topicId: String? = null) {
        navState = navState.openActionHistory(domainId = domainId, topicId = topicId)
    }

    fun openLearn(categoryId: String? = null) {
        navState = navState.openLearn(categoryId = categoryId)
    }

    fun openChallenge(focus: ChallengeFocus = ChallengeFocus.ALL) {
        navState = navState.openChallenge(focus = focus)
    }

    fun openBookmarks() {
        navState = navState.openBookmarks()
    }

    fun openSettings() {
        navState = navState.openSettings()
    }

    fun openDeveloperProfile() {
        navState = navState.openDeveloperProfile()
    }

    fun openExpansionHub() {
        navState = navState.openExpansionHub()
    }

    fun openExpansionLab(labId: ExpansionLabId, focusId: String? = null) {
        navState = navState.openExpansionLab(labId = labId, focusId = focusId)
    }

    fun goBack() {
        navState = navState.goBack()
    }

    fun goBackToTab() {
        navState = navState.goBackToTab()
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

    val activeRoute = navState.route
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
                            onOpenReview = ::openReview,
                            onOpenKnowledgeMap = ::openKnowledgeMap,
                            onOpenDecisionSimulator = ::openDecisionSimulator,
                            onOpenExpansionHub = ::openExpansionHub,
                            onOpenExpansionLab = { labId -> openExpansionLab(labId) },
                        )

                        CuyaTab.LEARN -> LearnScreen(
                            state = state,
                            catalog = viewModel.catalog,
                            openKnowledgeRepository = viewModel.openKnowledge,
                            connectivity = connectivity,
                            selectedCategoryId = navState.learnCategoryId,
                            onSelectCategory = { navState = navState.selectLearnCategory(it) },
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
                            onOpenReview = ::openReview,
                            onOpenKnowledgeMap = ::openKnowledgeMap,
                        )

                        CuyaTab.CHALLENGE -> ChallengeScreen(
                            state = state,
                            catalog = viewModel.catalog,
                            focus = navState.challengeFocus,
                            onChangeFocus = { navState = navState.selectChallengeFocus(it) },
                            onOpenLesson = ::openLesson,
                            onToggleGrowthAction = viewModel::toggleGrowthAction,
                            onOpenDecisionSimulator = ::openDecisionSimulator,
                            onOpenActionHistory = ::openActionHistory,
                            onTransitionExperiment = viewModel::transitionPracticalExperiment,
                            onOpenExpansionLab = { labId -> openExpansionLab(labId) },
                        )

                        CuyaTab.PROGRESS -> ProgressScreen(
                            state = state,
                            catalog = viewModel.catalog,
                            onOpenLesson = ::openLesson,
                            onOpenLearn = { categoryId -> openLearn(categoryId) },
                            onClearAllData = viewModel::clearAllPrivateData,
                            onShowNotice = viewModel::showNotice,
                            onOpenReview = ::openReview,
                            onOpenKnowledgeMap = ::openKnowledgeMap,
                            onOpenDecisionSimulator = ::openDecisionSimulator,
                            onOpenActionHistory = ::openActionHistory,
                            onOpenExpansionLab = { labId -> openExpansionLab(labId) },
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
                            onOpenExpansionHub = ::openExpansionHub,
                            onOpenExpansionLab = { labId -> openExpansionLab(labId) },
                            onOpenDeveloperProfile = ::openDeveloperProfile,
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
                        onOpenExpansionHub = ::openExpansionHub,
                        onOpenExpansionLab = { labId -> openExpansionLab(labId) },
                        accountSession = accountSession,
                        cloudSyncReport = cloudSyncReport,
                        driveBackupState = driveBackupState,
                        storageSummary = storageSummary,
                        providerDescriptors = providerDescriptors,
                        aiRouterDiagnostics = aiRouterDiagnostics,
                        remoteUpdateReport = remoteUpdateReport,
                        deviceSupportsCredentialManager = deviceSupportsCredentialManager,
                        onSignInWithGoogle = { ctx -> viewModel.signInWithGoogle(ctx, autoGrantConsentFromUi = true) },
                        onDisconnectGoogle = viewModel::disconnectGoogleAccount,
                        onTriggerCloudSync = viewModel::triggerCloudSync,
                        onAuthorizeDrive = { ctx -> viewModel.authorizeGoogleDriveBackup(ctx, autoGrantConsentFromUi = true) },
                        onRefreshDriveBackups = viewModel::refreshGoogleDriveBackups,
                        onBackupToDriveNow = viewModel::backupToGoogleDriveNow,
                        onPrepareDriveRestore = viewModel::prepareRestoreFromGoogleDrive,
                        onConfirmDriveRestore = viewModel::confirmGoogleDriveRestore,
                        onDismissDriveRestore = viewModel::dismissGoogleDriveRestore,
                        onDeleteDriveBackup = viewModel::deleteGoogleDriveBackup,
                        onDisconnectDrive = viewModel::disconnectGoogleDriveOnly,
                        onClearOpenKnowledgeCache = viewModel::clearOpenKnowledgeCache,
                        onSetConsentScope = viewModel::setConsentScope,
                        onOpenDeveloperProfile = ::openDeveloperProfile,
                    )

                    is RouteState.Lesson -> {
                        val detail = remember(current.lessonId, state.preferences.language, state.activity, state.catalogRevision) {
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
                            onOpenLesson = ::openLesson,
                            onOpenChallenge = ::openChallenge,
                            onOpenReview = ::openReview,
                            onOpenKnowledgeMap = ::openKnowledgeMap,
                            onOpenDecisionSimulator = ::openDecisionSimulator,
                            onArchiveReflectionToVault = { title, body, domainId ->
                                val ok = viewModel.saveVaultNote(
                                    title = if (state.preferences.language == AppLanguage.ID) "Refleksi: $title" else "Reflection: $title",
                                    body = body,
                                    domainId = domainId,
                                    tags = listOf("reflection", domainId),
                                )
                                if (ok) {
                                    viewModel.showNotice(
                                        if (state.preferences.language == AppLanguage.ID) {
                                            "Refleksi diarsipkan ke Knowledge Vault (#15)"
                                        } else {
                                            "Reflection archived to Knowledge Vault (#15)"
                                        },
                                    )
                                }
                            },
                            onTransitionExperiment = viewModel::transitionPracticalExperiment,
                        )
                    }

                    is RouteState.Review -> {
                        val spec = remember(current.lessonId, state.preferences.language) {
                            viewModel.getReviewSessionSpec(current.lessonId)
                        }
                        ReviewSessionScreen(
                            lessonId = current.lessonId,
                            spec = spec,
                            state = state,
                            onBack = ::goBackToTab,
                            onOpenLesson = ::openLesson,
                            onSubmitReview = { id, recallOk, misconceptionOk, scenarioOk, note, conf ->
                                viewModel.submitReviewResult(
                                    lessonId = id,
                                    recallConfirmed = recallOk,
                                    misconceptionPassed = misconceptionOk,
                                    scenarioPassed = scenarioOk,
                                    conceptRecallNote = note,
                                    confidence = conf,
                                )
                            },
                        )
                    }

                    is RouteState.KnowledgeMap -> {
                        KnowledgeMapScreen(
                            state = state,
                            initialFocusLessonId = current.focusLessonId,
                            initialDomainFilter = current.domainFilter,
                            onBack = ::goBackToTab,
                            onOpenLesson = ::openLesson,
                            onOpenReview = ::openReview,
                            onOpenDecisionSimulator = ::openDecisionSimulator,
                            onOpenActionHistory = ::openActionHistory,
                        )
                    }

                    is RouteState.DecisionSimulator -> {
                        DecisionSimulatorScreen(
                            state = state,
                            initialScenarioId = current.scenarioId,
                            initialFocusLessonId = current.focusLessonId,
                            onBack = ::goBackToTab,
                            onSaveSimulation = viewModel::saveDecisionSimulation,
                            onTransitionExperiment = viewModel::transitionPracticalExperiment,
                            onOpenLesson = ::openLesson,
                            onOpenActionHistory = ::openActionHistory,
                            onShowNotice = viewModel::showNotice,
                            onLogCalibrationPrediction = { title, domainId, statement, conf ->
                                val res = viewModel.addCalibrationEntry(
                                    title = title,
                                    domainId = domainId,
                                    predictionStatement = statement,
                                    confidencePercent = conf,
                                    reasoning = "",
                                    assumptions = "",
                                    expectedOutcome = "",
                                )
                                val isId = state.preferences.language == AppLanguage.ID
                                if (res.isSuccess) {
                                    viewModel.showNotice(
                                        if (isId) "Prediksi dicatat ke Calibration Journal (#38)" else "Prediction logged to Calibration Journal (#38)",
                                    )
                                } else {
                                    viewModel.showNotice(
                                        if (isId) "Gagal mencatat prediksi kalibrasi" else "Unable to log calibration prediction",
                                    )
                                }
                            },
                        )
                    }

                    is RouteState.ActionHistory -> {
                        ActionHistoryScreen(
                            state = state,
                            initialDomainId = current.domainId,
                            initialTopicId = current.topicId,
                            onBack = ::goBackToTab,
                            onOpenDecisionSimulator = ::openDecisionSimulator,
                            onOpenLesson = ::openLesson,
                            onTransitionExperiment = viewModel::transitionPracticalExperiment,
                        )
                    }

                    RouteState.ExpansionHub -> {
                        ExpansionHubScreen(
                            state = state,
                            registry = viewModel.expansionRegistry,
                            remoteConfigs = activeRemoteConfigs,
                            connectivity = connectivity,
                            onBack = ::goBackToTab,
                            onOpenLab = { labId -> openExpansionLab(labId) },
                        )
                    }

                    is RouteState.ExpansionLab -> {
                        ExpansionLabScreen(
                            labId = current.labId,
                            state = state,
                            viewModelCatalog = viewModel.catalog,
                            openKnowledgeRepository = viewModel.openKnowledge,
                            connectivity = connectivity,
                            registry = viewModel.expansionRegistry,
                            perfMonitor = viewModel.perfMonitor,
                            oauthBoundarySpec = viewModel.oauthBoundarySpec,
                            mentorResponse = mentorResponse,
                            remoteUpdateReport = remoteUpdateReport,
                            isUpdateSyncing = isUpdateSyncing,
                            installedPacks = installedPackRecords,
                            activeConfigs = activeRemoteConfigs,
                            onBack = ::goBack,
                            onOpenLab = { labId -> openExpansionLab(labId) },
                            onOpenLesson = ::openLesson,
                            onOpenKnowledgeMap = ::openKnowledgeMap,
                            onOpenSettings = ::openSettings,
                            onAskMentor = viewModel::askPersonalMentor,
                            onStepSimulation = viewModel::startOrStepSimulation,
                            onResetSimulation = viewModel::resetSimulation,
                            onSaveSimulationReflection = viewModel::saveSimulationReflection,
                            onSetSkillSelfRating = viewModel::setSkillSelfRating,
                            onCreateProject = { goal, dom, ms, tasks ->
                                viewModel.createProject(goal, dom, ms, tasks)
                            },
                            onUpdateProjectTaskStatus = viewModel::updateProjectTaskStatus,
                            onDeleteProject = viewModel::deleteProject,
                            onSaveVaultNote = { title, body, dom, tags, caseId ->
                                viewModel.saveVaultNote(
                                    title = title,
                                    body = body,
                                    domainId = dom,
                                    tags = tags,
                                    linkedCaseId = caseId,
                                )
                            },
                            onDeleteVaultNote = viewModel::deleteVaultNote,
                            onAddCalibrationEntry = viewModel::addCalibrationEntry,
                            onResolveCalibrationEntry = viewModel::resolveCalibrationEntry,
                            onCreateGroupSession = viewModel::createGroupSession,
                            onAddGroupNote = viewModel::addGroupParticipantNote,
                            onSaveCreatorDraft = viewModel::saveCreatorDraft,
                            onDeleteCreatorDraft = viewModel::deleteCreatorDraft,
                            onRecordBenchmark = viewModel::recordIntelligenceBenchmarkSnapshot,
                            onConfirmProposalToProject = viewModel::convertProposalToProject,
                            onSetCalmMode = viewModel::setAccessibleCalmMode,
                            onSetHighContrast = viewModel::setHighContrastBoost,
                            onSetGuidedFocus = viewModel::setReadingGuidedFocus,
                            onSetFontScale = viewModel::setReaderFontScale,
                            onSetConsentScope = viewModel::setConsentScope,
                            onToggleModuleEnabled = viewModel::toggleModuleEnabled,
                            onSetEndpointUrl = viewModel::setUpdateEndpointUrl,
                            onSetAllowMetered = viewModel::setAllowMeteredUpdates,
                            onSetFrequencyMode = viewModel::setUpdateFrequencyMode,
                            onSyncUpdates = { viewModel.syncAdaptiveUpdates(userTriggeredManually = true) },
                            onRollbackPack = viewModel::rollbackAdaptivePack,
                            onRemovePack = viewModel::removeAdaptivePack,
                            onShowNotice = viewModel::showNotice,
                            accountSession = accountSession,
                            providerDescriptors = providerDescriptors,
                            studioResponses = studioIntelligenceResponses,
                            aiRouterDiagnostics = aiRouterDiagnostics,
                            cloudSyncReport = cloudSyncReport,
                            driveBackupState = driveBackupState,
                            onDispatchStudioIntelligence = { id, kind, query ->
                                viewModel.dispatchStudioIntelligence(labId = id, taskKind = kind, query = query)
                            },
                            onSaveBriefToVault = { response, domainId ->
                                viewModel.saveReasoningResponseToVault(response, domainId)
                            },
                            onSignInGoogle = { ctx -> viewModel.signInWithGoogle(ctx, autoGrantConsentFromUi = true) },
                            onDisconnectGoogle = viewModel::disconnectGoogleAccount,
                            onTriggerCloudSync = viewModel::triggerCloudSync,
                            onAuthorizeDrive = { ctx -> viewModel.authorizeGoogleDriveBackup(ctx, autoGrantConsentFromUi = true) },
                            onRefreshDriveBackups = viewModel::refreshGoogleDriveBackups,
                            onBackupToDriveNow = viewModel::backupToGoogleDriveNow,
                            onPrepareDriveRestore = viewModel::prepareRestoreFromGoogleDrive,
                            onConfirmDriveRestore = viewModel::confirmGoogleDriveRestore,
                            onDismissDriveRestore = viewModel::dismissGoogleDriveRestore,
                            onDeleteDriveBackup = viewModel::deleteGoogleDriveBackup,
                            onDisconnectDrive = viewModel::disconnectGoogleDriveOnly,
                            onSelectAiProvider = viewModel::setPreferredAiProvider,
                            onConfigureExternalAi = viewModel::configureExternalAiEndpoint,
                            onSaveProviderToken = viewModel::saveProviderVaultToken,
                            onRevokeProviderToken = viewModel::revokeProviderVaultToken,
                            onTestAiProviderConnection = viewModel::testAiProviderConnection,
                            manifestPreview = manifestPreview,
                            storageSummary = storageSummary,
                            onInspectUpdates = viewModel::inspectUpdatesBeforeDownload,
                            onConfirmManifestDownload = { selectedIds ->
                                viewModel.confirmManifestDownload(selectedIds)
                            },
                            onDismissManifestPreview = viewModel::dismissManifestPreview,
                            onPauseUpdateDownload = viewModel::pauseUpdateDownload,
                            onCancelUpdateDownload = { viewModel.cancelUpdateDownload(discardPartial = true) },
                            onClearOpenKnowledgeCache = viewModel::clearOpenKnowledgeCache,
                            onClearAdaptivePackStorage = viewModel::clearAllAdaptivePackStorage,
                            appReleaseReport = appReleaseReport,
                            isAppReleaseChecking = isAppReleaseChecking,
                            onCheckAppRelease = { viewModel.checkForAppReleaseUpdate(forceRefresh = true) },
                            onAcknowledgeAppUpgrade = viewModel::acknowledgeAppUpgradeNotice,
                        )
                    }

                    RouteState.DeveloperProfile -> DeveloperProfileScreen(
                        state = state,
                        onBack = ::goBackToTab,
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

private data class NavItem(
    val tab: CuyaTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)
