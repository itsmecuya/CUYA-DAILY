package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.connectivity.ConnectivityState
import com.example.connectivity.NetworkMonitor
import com.example.connectivity.ServiceDiagnosticResult
import com.example.connectivity.runServiceDiagnostic
import com.example.core.architecture.CuyaModuleLayer
import com.example.core.architecture.ExpansionModuleDescriptor
import com.example.core.architecture.ExpansionModuleRegistry
import com.example.data.CatalogRemoteDiagnostics
import com.example.data.CuyaCatalogRepository
import com.example.data.CuyaPreferencesStore
import com.example.data.RemoteCaseStudyEntry
import com.example.domain.AdaptiveReviewSessionSpec
import com.example.domain.CURATED_PRACTICAL_EXPERIMENT_SPECS
import com.example.domain.CURATED_PRACTICAL_SCENARIO_SPECS
import com.example.domain.CrossDomainRecommendation
import com.example.domain.ExperimentTransitionOutcome
import com.example.domain.KnowledgeGraphModel
import android.content.Context
import android.content.Intent
import android.content.IntentSender
import com.example.BuildConfig
import com.example.core.contracts.isValidSafeHttpsUrl
import com.example.expansion.ExpansionLabId
import com.example.identity.AccountIdentityMode
import com.example.identity.AccountSessionState
import com.example.identity.AndroidCredentialManagerGateway
import com.example.identity.AndroidDriveAuthorizationGateway
import com.example.identity.AndroidKeystoreTokenVault
import com.example.identity.GoogleDriveAuthorizationCoordinator
import com.example.identity.GoogleIdentityCoordinator
import com.example.identity.IdentitySignInOutcome
import com.example.identity.ProviderAuthStatus
import com.example.identity.StoredTokenMetadata
import com.example.identity.detectGooglePlayServicesSupport
import com.example.intelligence.AiProviderDescriptor
import com.example.intelligence.AiRouterDiagnosticEntry
import com.example.intelligence.EXTERNAL_PROVIDER_ID
import com.example.intelligence.ExternalOpenAiCompatibleProvider
import com.example.intelligence.GEMINI_PROVIDER_ID
import com.example.intelligence.GeminiOfficialApiProvider
import com.example.intelligence.IntelligenceProviderCatalog
import com.example.intelligence.IntelligenceTaskKind
import com.example.intelligence.ProviderAuthMethod
import com.example.intelligence.VaultBackedProviderCredentialResolver
import com.example.sync.CloudSyncOperationReport
import com.example.sync.DriveBackupActionOutcome
import com.example.sync.DriveBackupCoordinator
import com.example.sync.DriveBackupFileMetadata
import com.example.sync.DriveBackupStatus
import com.example.sync.DriveBackupUiState
import com.example.sync.GoogleDriveAppDataContractAdapter
import com.example.sync.LocalSafNullSyncAdapter
import com.example.sync.SyncEngineCoordinator
import com.example.updates.PublisherProvisioning
import com.example.identity.GoogleOAuthBoundarySpec
import com.example.intelligence.IntelligenceRouter
import com.example.runtime.LocalPerformanceMonitor
import com.example.updates.AdaptiveUpdateCoordinator
import com.example.updates.AppReleaseDiscoveryCoordinator
import com.example.updates.AppReleaseDiscoveryReport
import com.example.updates.LocalPackStore
import com.example.updates.ManifestSignaturePolicy
import java.io.File
import com.example.domain.PracticalGrowthInsight
import com.example.domain.PracticalMetricsSummary
import com.example.domain.RetentionAnalyticsSummary
import com.example.domain.applyExperimentLifecycleTransition
import com.example.domain.buildPersonalKnowledgeGraph
import com.example.domain.buildReviewSessionSpec
import com.example.domain.computeCrossDomainRecommendations
import com.example.domain.computeNextReviewSchedule
import com.example.domain.computePracticalGrowthInsights
import com.example.domain.computePracticalMetricsSummary
import com.example.domain.computeRetentionAnalytics
import com.example.domain.computeReviewScorePercent
import com.example.domain.localize
import com.example.i18n.AppStrings
import com.example.i18n.ExperienceStrings
import com.example.integrations.CuyaBackupEnvelope
import com.example.integrations.sanitizeBackupEnvelope
import com.example.knowledge.OpenKnowledgeRepository
import com.example.i18n.experienceStringsForLanguage
import com.example.i18n.stringsForLanguage
import com.example.model.ActionHistoryEvent
import com.example.model.ActionHistoryEventType
import com.example.model.AppLanguage
import com.example.model.CategorySummary
import com.example.model.DailyInsightModel
import com.example.model.DecisionSimulationRecord
import com.example.model.ExperimentEvaluationOutcome
import com.example.model.ExperimentLifecycleStatus
import com.example.model.GrowthActionRecord
import com.example.model.GrowthPillar
import com.example.model.LearningActivityType
import com.example.model.LearningHistoryItem
import com.example.model.LessonDetailModel
import com.example.model.LessonSummary
import com.example.model.PrefLimits
import com.example.model.ReflectionEntry
import com.example.model.ReviewConfidence
import com.example.model.ReviewHistoryRecord
import com.example.model.RiskToleranceLevel
import com.example.model.StoredActivityData
import com.example.model.ThemeMode
import com.example.model.TopicReviewState
import com.example.model.UserPreferences
import com.example.core.contracts.DomainEventCategory
import com.example.core.contracts.EpistemicStatus
import com.example.core.contracts.FeatureConfigEntry
import com.example.expansion.AdaptiveExperiencePlan
import com.example.expansion.CrossModuleIntelligenceEngine
import com.example.expansion.DailyGrowthPulse
import com.example.expansion.DecisionCalibrationEngine
import com.example.expansion.DecisionCalibrationSummary
import com.example.expansion.ExpansionCatalog
import com.example.expansion.KnowledgeToActionProposal
import com.example.expansion.LongitudinalIntelligenceReport
import com.example.expansion.OpportunityRadarMatch
import com.example.identity.ConsentLedger
import com.example.identity.ConsentRecord
import com.example.identity.ConsentScope
import com.example.intelligence.ReasoningResponse
import com.example.model.CalibrationOutcomeStatus
import com.example.model.CreatorPackDraft
import com.example.model.DecisionCalibrationEntry
import com.example.model.GroupLearningSession
import com.example.model.StoredProjectMilestoneRecord
import com.example.model.StoredProjectRecord
import com.example.model.StoredProjectTaskRecord
import com.example.model.VaultNoteRecord
import com.example.projects.ProjectActionEngine
import com.example.projects.ProjectTaskStatus
import com.example.simulation.GeneralizedSimulationEngine
import com.example.skills.SkillAssessmentResult
import com.example.skills.SkillDefinition
import com.example.updates.AdaptiveManifest
import com.example.updates.AdaptiveManifestPreview
import com.example.updates.AdaptiveUpdateStatus
import com.example.updates.InstalledPackRecord
import com.example.updates.UpdateCycleReport
import com.example.updates.UpdateEndpointConfig
import com.example.updates.UpdateFrequencyPolicy
import com.example.updates.UpdateStorageQuotaPolicy
import com.example.model.UserProgressRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

data class CuyaUiState(
    val isLoaded: Boolean = false,
    val preferences: UserPreferences = UserPreferences(),
    val activity: StoredActivityData = StoredActivityData(),
    val strings: AppStrings = stringsForLanguage(AppLanguage.ID),
    val exp: ExperienceStrings = experienceStringsForLanguage(AppLanguage.ID),
    val categories: List<CategorySummary> = emptyList(),
    val lessons: List<LessonSummary> = emptyList(),
    val bookmarkedLessons: List<LessonSummary> = emptyList(),
    val savedReflections: List<ReflectionEntry> = emptyList(),
    val dailyInsights: List<DailyInsightModel> = emptyList(),
    val recentHistory: List<LearningHistoryItem> = emptyList(),
    val activityTimestamps: List<Long> = emptyList(),
    val completedLessonCount: Int = 0,
    val bookmarkCount: Int = 0,
    val retentionAnalytics: RetentionAnalyticsSummary = computeRetentionAnalytics(
        lessons = emptyList(),
        activity = StoredActivityData(),
        growthLogs = emptyList(),
        focusCategoryIds = emptyList(),
    ),
    val knowledgeGraph: KnowledgeGraphModel = buildPersonalKnowledgeGraph(
        categories = emptyList(),
        lessons = emptyList(),
        activity = StoredActivityData(),
        growthLogs = emptyList(),
        focusCategoryIds = emptyList(),
        language = AppLanguage.ID,
    ),
    val crossDomainRecommendations: List<CrossDomainRecommendation> = emptyList(),
    val practicalMetrics: PracticalMetricsSummary = computePracticalMetricsSummary(StoredActivityData()),
    val practicalInsights: List<PracticalGrowthInsight> = emptyList(),
    val actionHistoryEvents: List<ActionHistoryEvent> = emptyList(),
    val consentLedger: ConsentLedger = ConsentLedger(),
    val skillAssessments: List<Pair<SkillDefinition, SkillAssessmentResult>> = emptyList(),
    val calibrationSummary: DecisionCalibrationSummary = DecisionCalibrationEngine.summarize(emptyList(), AppLanguage.ID),
    val longTermIntelligence: LongitudinalIntelligenceReport? = null,
    val adaptiveExperiencePlan: AdaptiveExperiencePlan? = null,
    val dailyGrowthPulse: DailyGrowthPulse? = null,
    val opportunityRadar: List<OpportunityRadarMatch> = emptyList(),
    val catalogRevision: Long = 0L,
    val activeRemoteCaseStudies: List<RemoteCaseStudyEntry> = emptyList(),
    val remoteCatalogDiagnostics: CatalogRemoteDiagnostics = CatalogRemoteDiagnostics(),
    val remotePackCount: Int = 0,
    val notice: String? = null,
)

data class StorageCacheSummary(
    val openKnowledgeBytes: Long = 0L,
    val adaptivePacksBytes: Long = 0L,
)

class CuyaViewModel(application: Application) : AndroidViewModel(application) {
    val catalog = CuyaCatalogRepository(application)
    val openKnowledge = OpenKnowledgeRepository(application)
    private val store = CuyaPreferencesStore(application)
    private val networkMonitor = NetworkMonitor(application)

    val perfMonitor = LocalPerformanceMonitor()
    val tokenVault = AndroidKeystoreTokenVault(application)
    val identityCoordinator = GoogleIdentityCoordinator(
        webClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID,
        tokenVault = tokenVault,
        gateway = AndroidCredentialManagerGateway(application),
    )
    val driveAuthCoordinator = GoogleDriveAuthorizationCoordinator(
        webClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID,
        tokenVault = tokenVault,
        gateway = AndroidDriveAuthorizationGateway(application),
        isPlayServicesSupported = { detectGooglePlayServicesSupport(application) },
    )
    private val driveAppDataAdapter = GoogleDriveAppDataContractAdapter(
        isDriveAppDataProvisionedInBuild = identityCoordinator.isConfiguredInBuild,
    )
    val driveBackupCoordinator = DriveBackupCoordinator(
        authCoordinator = driveAuthCoordinator,
        driveAdapter = driveAppDataAdapter,
        isPlayServicesSupported = { _deviceSupportsCredentialManager.value },
    )
    private val credentialResolver = VaultBackedProviderCredentialResolver(
        tokenVault = tokenVault,
        externalEndpointSupplier = { _uiState.value.preferences.externalAiEndpointUrl },
        externalModelSupplier = { _uiState.value.preferences.externalAiModelId },
    )
    val intelligenceRouter = IntelligenceRouter(
        providers = listOf(
            GeminiOfficialApiProvider(credentialResolver),
            ExternalOpenAiCompatibleProvider(credentialResolver),
        ),
    )
    val cloudSyncCoordinator = SyncEngineCoordinator(
        adapter = if (identityCoordinator.isConfiguredInBuild) driveAppDataAdapter else LocalSafNullSyncAdapter(),
        tokenVault = tokenVault,
    )
    val adaptivePackStore by lazy { LocalPackStore(File(application.filesDir, "adaptive_packs")) }
    val adaptiveUpdateCoordinator by lazy {
        AdaptiveUpdateCoordinator(
            store = adaptivePackStore,
            keyRing = PublisherProvisioning.defaultTrustedKeyRing(),
            signaturePolicy = ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE,
        )
    }
    val appReleaseCoordinator by lazy {
        AppReleaseDiscoveryCoordinator(
            keyRing = PublisherProvisioning.defaultTrustedKeyRing(),
            signaturePolicy = ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE,
        )
    }
    val expansionRegistry = ExpansionModuleRegistry(
        initialModules = ExpansionCatalog.allModuleDescriptors(),
    )

    private val _deviceSupportsCredentialManager = MutableStateFlow(
        detectGooglePlayServicesSupport(application),
    )
    val deviceSupportsCredentialManager: StateFlow<Boolean> = _deviceSupportsCredentialManager.asStateFlow()

    private val _accountSession = MutableStateFlow(
        AccountSessionState(configurationStatus = identityCoordinator.configurationStatus()),
    )
    val accountSession: StateFlow<AccountSessionState> = _accountSession.asStateFlow()

    val oauthBoundarySpec: GoogleOAuthBoundarySpec
        get() = identityCoordinator.boundarySpec(_accountSession.value.grantedScopes)

    private val _providerDescriptors = MutableStateFlow(IntelligenceProviderCatalog.defaults())
    val providerDescriptors: StateFlow<List<AiProviderDescriptor>> = _providerDescriptors.asStateFlow()

    private val _studioIntelligenceResponses = MutableStateFlow<Map<ExpansionLabId, ReasoningResponse>>(emptyMap())
    val studioIntelligenceResponses: StateFlow<Map<ExpansionLabId, ReasoningResponse>> = _studioIntelligenceResponses.asStateFlow()

    private val _aiRouterDiagnostics = MutableStateFlow<List<AiRouterDiagnosticEntry>>(emptyList())
    val aiRouterDiagnostics: StateFlow<List<AiRouterDiagnosticEntry>> = _aiRouterDiagnostics.asStateFlow()

    private val _cloudSyncReport = MutableStateFlow<CloudSyncOperationReport?>(null)
    val cloudSyncReport: StateFlow<CloudSyncOperationReport?> = _cloudSyncReport.asStateFlow()

    val driveBackupState: StateFlow<DriveBackupUiState> = driveBackupCoordinator.state

    private val _pendingDriveAuthIntentSender = MutableStateFlow<IntentSender?>(null)
    val pendingDriveAuthIntentSender: StateFlow<IntentSender?> = _pendingDriveAuthIntentSender.asStateFlow()

    private val _storageSummary = MutableStateFlow(StorageCacheSummary())
    val storageSummary: StateFlow<StorageCacheSummary> = _storageSummary.asStateFlow()

    private val _remoteUpdateReport = MutableStateFlow<UpdateCycleReport?>(null)
    val remoteUpdateReport: StateFlow<UpdateCycleReport?> = _remoteUpdateReport.asStateFlow()

    private val _appReleaseReport = MutableStateFlow<AppReleaseDiscoveryReport?>(null)
    val appReleaseReport: StateFlow<AppReleaseDiscoveryReport?> = _appReleaseReport.asStateFlow()

    private val _isAppReleaseChecking = MutableStateFlow(false)
    val isAppReleaseChecking: StateFlow<Boolean> = _isAppReleaseChecking.asStateFlow()

    private val _manifestPreview = MutableStateFlow<AdaptiveManifestPreview?>(null)
    val manifestPreview: StateFlow<AdaptiveManifestPreview?> = _manifestPreview.asStateFlow()

    private val _isUpdateSyncing = MutableStateFlow(false)
    val isUpdateSyncing: StateFlow<Boolean> = _isUpdateSyncing.asStateFlow()

    private var updateSyncJob: Job? = null

    private val _installedPackRecords = MutableStateFlow<Map<String, InstalledPackRecord>>(emptyMap())
    val installedPackRecords: StateFlow<Map<String, InstalledPackRecord>> = _installedPackRecords.asStateFlow()

    private val _activeRemoteConfigs = MutableStateFlow<List<FeatureConfigEntry>>(emptyList())
    val activeRemoteConfigs: StateFlow<List<FeatureConfigEntry>> = _activeRemoteConfigs.asStateFlow()

    private val _mentorResponse = MutableStateFlow<ReasoningResponse?>(null)
    val mentorResponse: StateFlow<ReasoningResponse?> = _mentorResponse.asStateFlow()

    val connectivityState: StateFlow<ConnectivityState> = networkMonitor.stateFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = networkMonitor.currentState(),
        )

    private val _lastDiagnostic = MutableStateFlow<ServiceDiagnosticResult?>(null)
    val lastDiagnostic: StateFlow<ServiceDiagnosticResult?> = _lastDiagnostic.asStateFlow()

    private val _isDiagnosticRunning = MutableStateFlow(false)
    val isDiagnosticRunning: StateFlow<Boolean> = _isDiagnosticRunning.asStateFlow()

    fun runConnectivityDiagnostic() {
        if (_isDiagnosticRunning.value) return
        _isDiagnosticRunning.value = true
        viewModelScope.launch {
            _lastDiagnostic.value = runServiceDiagnostic()
            _isDiagnosticRunning.value = false
        }
    }

    private val _catalogRevision = MutableStateFlow(0L)
    private val _uiState = MutableStateFlow(CuyaUiState())
    val uiState: StateFlow<CuyaUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val preloadStartMs = System.currentTimeMillis()
            withContext(Dispatchers.IO) {
                catalog.preloadAll()
                catalog.refreshRemotePacks(adaptivePackStore)
                _installedPackRecords.value = adaptivePackStore.installedRecords()
                _activeRemoteConfigs.value = adaptivePackStore.activeCompatibleConfigs()
                _catalogRevision.value = catalog.catalogRevision()
                _storageSummary.value = StorageCacheSummary(
                    openKnowledgeBytes = openKnowledge.cacheSizeBytes(),
                    adaptivePacksBytes = adaptivePackStore.totalUsedBytes(),
                )
            }
            _providerDescriptors.value = intelligenceRouter.listCurrentDescriptors()
            perfMonitor.record("catalog_preload", System.currentTimeMillis() - preloadStartMs, budgetMs = 500L)
            combine(store.preferencesFlow, store.activityFlow, _catalogRevision) { prefs, act, _ ->
                buildUiState(prefs, act, _uiState.value.notice)
            }
                .flowOn(Dispatchers.Default)
                .collect { state ->
                    _uiState.value = state
                    refreshAccountSession(state.preferences, state.consentLedger)
                    if (_appReleaseReport.value == null) {
                        _appReleaseReport.value = appReleaseCoordinator.localOnlyReport(
                            lastSeenVersionCode = state.preferences.lastSeenAppVersionCode,
                        )
                    }
                    val lastSeen = state.preferences.lastSeenAppVersionCode
                    if (lastSeen == 0) {
                        store.updatePreferences { prev ->
                            if (prev.lastSeenAppVersionCode == 0) {
                                prev.copy(lastSeenAppVersionCode = BuildConfig.VERSION_CODE)
                            } else {
                                prev
                            }
                        }
                    }
                }
        }
        viewModelScope.launch {
            connectivityState.collect { conn ->
                driveBackupCoordinator.refreshStatus(
                    session = _accountSession.value,
                    consentLedger = _uiState.value.consentLedger,
                    isOnline = conn.isOnline,
                )
            }
        }
    }

    private fun buildUiState(
        prefs: UserPreferences,
        act: StoredActivityData,
        notice: String?,
    ): CuyaUiState {
        val lang = prefs.language
        val langCode = lang.code
        val strings = stringsForLanguage(lang)
        val exp = experienceStringsForLanguage(lang)

        val categories = catalog.categories
            .sortedBy { it.sortOrder }
            .map { cat ->
                val catLessons = catalog.lessons.filter { it.categoryId == cat.id }
                val completed = catLessons.count { act.progress[it.id]?.isCompleted == true }
                val loc = cat.localizations[langCode] ?: cat.localizations["id"]
                CategorySummary(
                    id = cat.id,
                    sortOrder = cat.sortOrder,
                    iconKey = cat.iconKey,
                    accentHex = cat.accentHex,
                    title = loc?.title ?: cat.id,
                    subtitle = loc?.subtitle.orEmpty(),
                    totalLessons = catLessons.size,
                    completedLessons = completed,
                )
            }

        val lessons = catalog.lessons.map { lesson ->
            val loc = lesson.localizations[langCode] ?: lesson.localizations["id"]
            val catMeta = catalog.getCategoryMeta(lesson.categoryId)
            val catLoc = catMeta?.localizations?.get(langCode) ?: catMeta?.localizations?.get("id")
            val prog = act.progress[lesson.id]
            val quizList = lesson.quizQuestions[langCode] ?: lesson.quizQuestions["id"].orEmpty()
            val provenance = catalog.lessonProvenance(lesson.id)
            LessonSummary(
                id = lesson.id,
                categoryId = lesson.categoryId,
                categoryTitle = catLoc?.title ?: lesson.categoryId,
                title = loc?.title ?: lesson.id,
                summaryIntro = loc?.summaryIntro.orEmpty(),
                estimatedMinutes = lesson.estimatedMinutes,
                isCompleted = prog?.isCompleted == true,
                isBookmarked = act.bookmarks.containsKey(lesson.id),
                bestQuizScore = prog?.bestQuizScore,
                totalQuizQuestions = quizList.size,
                isDecisionLabCompleted = !prog?.selectedDecisionOptionId.isNullOrBlank(),
                isRemoteContent = provenance != null,
                sourcePackLabel = provenance?.let { "${it.sourceName} (v${it.packVersion})" },
            )
        }

        val bookmarkedLessons = lessons
            .filter { it.isBookmarked }
            .sortedByDescending { act.bookmarks[it.id] ?: 0L }

        val savedReflections = act.progress.mapNotNull { (lessonId, prog) ->
            val note = prog.reflectionNote?.trim().orEmpty()
            if (note.isEmpty()) return@mapNotNull null
            val lesson = catalog.getLessonRecord(lessonId) ?: return@mapNotNull null
            val loc = lesson.localizations[langCode] ?: lesson.localizations["id"]
            val catMeta = catalog.getCategoryMeta(lesson.categoryId)
            val catLoc = catMeta?.localizations?.get(langCode) ?: catMeta?.localizations?.get("id")
            ReflectionEntry(
                lessonId = lessonId,
                lessonTitle = loc?.title ?: lessonId,
                categoryId = lesson.categoryId,
                categoryTitle = catLoc?.title ?: lesson.categoryId,
                note = note,
                updatedAtEpochMs = prog.updatedAtEpochMs,
            )
        }.sortedByDescending { it.updatedAtEpochMs }

        val dailyInsights = catalog.lessons.map { lesson ->
            val loc = lesson.localizations[langCode] ?: lesson.localizations["id"]
            val catMeta = catalog.getCategoryMeta(lesson.categoryId)
            val catLoc = catMeta?.localizations?.get(langCode) ?: catMeta?.localizations?.get("id")
            DailyInsightModel(
                lessonId = lesson.id,
                categoryId = lesson.categoryId,
                categoryTitle = catLoc?.title ?: lesson.categoryId,
                lessonTitle = loc?.title ?: lesson.id,
                insightText = loc?.keyTakeaways?.firstOrNull()
                    ?: loc?.conceptSections?.firstOrNull()?.body.orEmpty(),
                practicalTip = loc?.conceptSections?.firstOrNull { !it.practicalExample.isNullOrBlank() }?.practicalExample,
            )
        }

        val recentHistory = act.history
            .map { item ->
                val lesson = catalog.getLessonRecord(item.lessonId)
                val loc = lesson?.localizations?.get(langCode) ?: lesson?.localizations?.get("id")
                item.copy(lessonTitle = loc?.title ?: item.lessonTitle)
            }
            .sortedByDescending { it.createdAtEpochMs }
            .take(50)

        val retentionAnalytics = computeRetentionAnalytics(
            lessons = lessons,
            activity = act,
            growthLogs = prefs.growthActionLogs,
            focusCategoryIds = prefs.focusCategoryIds,
        )

        val knowledgeGraph = buildPersonalKnowledgeGraph(
            categories = categories,
            lessons = lessons,
            activity = act,
            growthLogs = prefs.growthActionLogs,
            focusCategoryIds = prefs.focusCategoryIds,
            language = lang,
            retentionAnalytics = retentionAnalytics,
        )

        val crossDomainRecommendations = computeCrossDomainRecommendations(
            graph = knowledgeGraph,
            retentionAnalytics = retentionAnalytics,
            focusCategoryIds = prefs.focusCategoryIds,
            language = lang,
            limit = 6,
        )

        val practicalMetrics = computePracticalMetricsSummary(act)
        val practicalInsights = computePracticalGrowthInsights(
            activity = act,
            lessons = lessons,
            language = lang,
        )
        val actionHistoryEvents = act.actionHistory.sortedByDescending { it.timestampEpochMs }

        val consentLedger = buildConsentLedger(prefs)
        val skillAssessments = CrossModuleIntelligenceEngine.evaluateAllSkills(act, lessons)
        val calibrationSummary = DecisionCalibrationEngine.summarize(act.calibrationEntries, lang)
        val longTermIntelligence = CrossModuleIntelligenceEngine.buildLongTermPersonalIntelligence(
            prefs = prefs,
            activity = act,
            retention = retentionAnalytics,
            skillResults = skillAssessments,
            calibrationSummary = calibrationSummary,
        )
        val overdueProjects = act.storedProjects.values.count {
            CrossModuleIntelligenceEngine.computeProjectSnapshot(it).overdueTasks > 0
        }
        val adaptivePlan = CrossModuleIntelligenceEngine.evaluateAdaptiveExperience(
            prefs = prefs,
            retention = retentionAnalytics,
            overdueProjectsCount = overdueProjects,
        )
        val opportunityRadar = CrossModuleIntelligenceEngine.computeOpportunityRadar(
            prefs = prefs,
            skillResults = skillAssessments,
            activity = act,
        )
        val dailyGrowthPulse = CrossModuleIntelligenceEngine.computeDailyGrowthPulse(
            prefs = prefs,
            activity = act,
            retention = retentionAnalytics,
            calibrationSummary = calibrationSummary,
        )

        return CuyaUiState(
            isLoaded = true,
            preferences = prefs,
            activity = act,
            strings = strings,
            exp = exp,
            categories = categories,
            lessons = lessons,
            bookmarkedLessons = bookmarkedLessons,
            savedReflections = savedReflections,
            dailyInsights = dailyInsights,
            recentHistory = recentHistory,
            activityTimestamps = act.history.map { it.createdAtEpochMs } +
                act.actionHistory.map { it.timestampEpochMs },
            completedLessonCount = lessons.count { it.isCompleted },
            bookmarkCount = act.bookmarks.size,
            retentionAnalytics = retentionAnalytics,
            knowledgeGraph = knowledgeGraph,
            crossDomainRecommendations = crossDomainRecommendations,
            practicalMetrics = practicalMetrics,
            practicalInsights = practicalInsights,
            actionHistoryEvents = actionHistoryEvents,
            consentLedger = consentLedger,
            skillAssessments = skillAssessments,
            calibrationSummary = calibrationSummary,
            longTermIntelligence = longTermIntelligence,
            adaptiveExperiencePlan = adaptivePlan,
            dailyGrowthPulse = dailyGrowthPulse,
            opportunityRadar = opportunityRadar,
            catalogRevision = catalog.catalogRevision(),
            activeRemoteCaseStudies = catalog.remoteCaseStudies(),
            remoteCatalogDiagnostics = catalog.remoteDiagnostics(),
            remotePackCount = _installedPackRecords.value.size,
            notice = notice,
        )
    }

    private fun buildConsentLedger(prefs: UserPreferences): ConsentLedger {
        val mapped = LinkedHashMap<ConsentScope, ConsentRecord>()
        ConsentScope.entries.forEach { scope ->
            val granted = prefs.consentGrants[scope.name] ?: (scope == ConsentScope.LOCAL_LEARNING_STORAGE)
            val ts = prefs.consentUpdatedAtMs[scope.name] ?: 0L
            mapped[scope] = ConsentRecord(
                scope = scope,
                granted = granted,
                purposeSummary = scope.name,
                updatedAtEpochMs = ts,
            )
        }
        return ConsentLedger(records = mapped)
    }

    fun getReviewSessionSpec(lessonId: String): AdaptiveReviewSessionSpec? {
        val state = _uiState.value
        val lesson = catalog.getLessonRecord(lessonId) ?: return null
        val lang = state.preferences.language
        val langCode = lang.code
        val catMeta = catalog.getCategoryMeta(lesson.categoryId)
        val catLoc = catMeta?.localizations?.get(langCode) ?: catMeta?.localizations?.get("id")
        val priorCount = state.activity.reviewStates[lessonId]?.reviewCount ?: 0
        val priorReflection = state.activity.progress[lessonId]?.reflectionNote
        return buildReviewSessionSpec(
            lesson = lesson,
            categoryTitle = catLoc?.title ?: lesson.categoryId,
            growthCatalog = catalog.growthCatalog,
            language = lang,
            priorReviewCount = priorCount,
            userReflectionNote = priorReflection,
        )
    }

    fun getLessonDetail(lessonId: String): LessonDetailModel? {
        val state = _uiState.value
        val lesson = catalog.getLessonRecord(lessonId) ?: return null
        val lang = state.preferences.language
        val langCode = lang.code
        val loc = lesson.localizations[langCode] ?: lesson.localizations["id"] ?: return null
        val catMeta = catalog.getCategoryMeta(lesson.categoryId)
        val catLoc = catMeta?.localizations?.get(langCode) ?: catMeta?.localizations?.get("id")
        val prog = state.activity.progress[lessonId]
        return LessonDetailModel(
            id = lesson.id,
            categoryId = lesson.categoryId,
            categoryTitle = catLoc?.title ?: lesson.categoryId,
            language = lang,
            title = loc.title,
            summaryIntro = loc.summaryIntro,
            learningObjective = loc.learningObjective,
            whyItMatters = loc.whyItMatters,
            commonMisconception = loc.commonMisconception,
            estimatedMinutes = lesson.estimatedMinutes,
            conceptSections = loc.conceptSections,
            keyTakeaways = loc.keyTakeaways,
            references = loc.references,
            reflectionPrompt = loc.reflectionPrompt,
            quizQuestions = lesson.quizQuestions[langCode] ?: lesson.quizQuestions["id"].orEmpty(),
            decisionScenario = lesson.decisionScenario[langCode] ?: lesson.decisionScenario["id"],
            isCompleted = prog?.isCompleted == true,
            isBookmarked = state.activity.bookmarks.containsKey(lessonId),
            bestQuizScore = prog?.bestQuizScore,
            selectedDecisionOptionId = prog?.selectedDecisionOptionId,
            decisionDrivers = prog?.decisionDrivers.orEmpty(),
            decisionReasoningNote = prog?.decisionReasoningNote.orEmpty(),
            reflectionNote = prog?.reflectionNote,
            remoteProvenance = catalog.lessonProvenance(lessonId),
        )
    }

    fun showNotice(message: String) {
        _uiState.update { it.copy(notice = message) }
    }

    fun clearNotice() {
        _uiState.update { it.copy(notice = null) }
    }

    private fun updatePrefs(transform: (UserPreferences) -> UserPreferences) {
        viewModelScope.launch { store.updatePreferences(transform) }
    }

    private fun updateActivity(transform: (StoredActivityData) -> StoredActivityData) {
        viewModelScope.launch { store.updateActivity(transform) }
    }

    private fun appendHistory(
        prev: StoredActivityData,
        lessonId: String,
        type: LearningActivityType,
        summaryLabel: String,
        scoreValue: Int? = null,
    ): List<LearningHistoryItem> {
        val langCode = _uiState.value.preferences.language.code
        val lesson = catalog.getLessonRecord(lessonId)
        val title = lesson?.localizations?.get(langCode)?.title ?: lessonId
        val now = System.currentTimeMillis()
        val item = LearningHistoryItem(
            id = now + (0..999).random(),
            lessonId = lessonId,
            lessonTitle = title,
            activityType = type,
            summaryLabel = summaryLabel,
            scoreValue = scoreValue,
            createdAtEpochMs = now,
        )
        return (listOf(item) + prev.history).take(200)
    }

    fun setThemeMode(mode: ThemeMode) = updatePrefs { it.copy(themeMode = mode) }

    fun setLanguage(language: AppLanguage) = updatePrefs { it.copy(language = language) }

    fun setReaderFontScale(scale: Float) {
        val clamped = ((scale * 100f).roundToInt() / 100f)
            .coerceIn(PrefLimits.MIN_FONT_SCALE, PrefLimits.MAX_FONT_SCALE)
        updatePrefs { it.copy(readerFontScale = clamped) }
    }

    fun setOnboardingCompleted(completed: Boolean) = updatePrefs { it.copy(onboardingCompleted = completed) }

    fun setOnlineExplorerEnabled(enabled: Boolean) {
        val now = System.currentTimeMillis()
        updatePrefs { prev ->
            prev.copy(
                onlineExplorerEnabled = enabled,
                consentGrants = prev.consentGrants + (ConsentScope.OPEN_KNOWLEDGE_NETWORK.name to enabled),
                consentUpdatedAtMs = prev.consentUpdatedAtMs + (ConsentScope.OPEN_KNOWLEDGE_NETWORK.name to now),
            )
        }
    }

    fun setAiCompanionEnabled(enabled: Boolean) = updatePrefs { it.copy(aiCompanionEnabled = enabled) }

    fun setLearnerName(name: String) = updatePrefs { it.copy(learnerName = name.trim().take(28)) }

    fun setDailyGoalMinutes(minutes: Int) {
        val valid = if (minutes in PrefLimits.SUPPORTED_DAILY_GOALS) minutes else PrefLimits.DEFAULT_DAILY_GOAL_MINUTES
        updatePrefs { it.copy(dailyGoalMinutes = valid) }
    }

    fun toggleFocusCategory(categoryId: String) = updatePrefs { prev ->
        val next = when {
            categoryId in prev.focusCategoryIds -> prev.focusCategoryIds - categoryId
            prev.focusCategoryIds.size >= 3 -> prev.focusCategoryIds.drop(1) + categoryId
            else -> prev.focusCategoryIds + categoryId
        }
        prev.copy(focusCategoryIds = next)
    }

    fun toggleGrowthAction(actionId: String, pillar: GrowthPillar, lessonId: String, note: String = "") {
        val cleanNote = note.replace("|", " ").replace("\n", " ").trim().take(140)
        updatePrefs { prev ->
            val exists = prev.growthActionLogs.any { it.actionId == actionId }
            val nextLogs = if (exists) {
                prev.growthActionLogs.filterNot { it.actionId == actionId }
            } else {
                listOf(
                    GrowthActionRecord(
                        actionId = actionId,
                        pillar = pillar,
                        lessonId = lessonId,
                        timestampEpochMs = System.currentTimeMillis(),
                        note = cleanNote,
                    )
                ) + prev.growthActionLogs
            }
            prev.copy(growthActionLogs = nextLogs)
        }
    }

    fun toggleBookmark(lessonId: String): Boolean {
        val exists = _uiState.value.activity.bookmarks.containsKey(lessonId)
        updateActivity { prev ->
            val next = prev.bookmarks.toMutableMap()
            if (prev.bookmarks.containsKey(lessonId)) next.remove(lessonId)
            else next[lessonId] = System.currentTimeMillis()
            prev.copy(bookmarks = next)
        }
        return !exists
    }

    fun submitQuizResult(lessonId: String, score: Int, totalQuestions: Int) {
        val safeTotal = totalQuestions.coerceAtLeast(0)
        val safeScore = score.coerceIn(0, safeTotal)
        updateActivity { prev ->
            val current = prev.progress[lessonId] ?: UserProgressRecord()
            val best = if (current.bestQuizScore == null) safeScore else maxOf(current.bestQuizScore, safeScore)
            val now = System.currentTimeMillis()
            prev.copy(
                progress = prev.progress + (lessonId to current.copy(bestQuizScore = best, updatedAtEpochMs = now)),
                history = appendHistory(prev, lessonId, LearningActivityType.QUIZ_COMPLETED, "$safeScore/$safeTotal", safeScore),
            )
        }
    }

    fun submitDecisionChoice(lessonId: String, optionId: String) {
        val langCode = _uiState.value.preferences.language.code
        val lesson = catalog.getLessonRecord(lessonId)
        val chosen = lesson?.decisionScenario?.get(langCode)?.options?.find { it.id == optionId }
        val summaryLabel = chosen?.label?.take(80) ?: optionId
        updateActivity { prev ->
            val current = prev.progress[lessonId] ?: UserProgressRecord()
            val now = System.currentTimeMillis()
            prev.copy(
                progress = prev.progress + (lessonId to current.copy(selectedDecisionOptionId = optionId, updatedAtEpochMs = now)),
                history = appendHistory(prev, lessonId, LearningActivityType.DECISION_LAB_COMPLETED, summaryLabel),
            )
        }
    }

    fun saveDecisionReasoning(lessonId: String, drivers: List<String>, reasoningNote: String) {
        val cleanNote = reasoningNote.trim().take(180)
        updateActivity { prev ->
            val current = prev.progress[lessonId] ?: UserProgressRecord()
            prev.copy(
                progress = prev.progress + (
                    lessonId to current.copy(
                        decisionDrivers = drivers,
                        decisionReasoningNote = cleanNote,
                        updatedAtEpochMs = System.currentTimeMillis(),
                    )
                    ),
            )
        }
    }

    fun saveReflectionNote(lessonId: String, note: String) {
        val clean = note.trim()
        if (clean.isEmpty()) return
        val label = _uiState.value.strings.progressActivityReflectionSaved
        updateActivity { prev ->
            val current = prev.progress[lessonId] ?: UserProgressRecord()
            val now = System.currentTimeMillis()
            prev.copy(
                progress = prev.progress + (lessonId to current.copy(reflectionNote = clean, updatedAtEpochMs = now)),
                history = appendHistory(prev, lessonId, LearningActivityType.REFLECTION_SAVED, label),
            )
        }
    }

    fun markLessonCompleted(lessonId: String) {
        val label = _uiState.value.strings.progressActivityLessonDone
        updateActivity { prev ->
            val current = prev.progress[lessonId] ?: UserProgressRecord()
            if (current.isCompleted) return@updateActivity prev
            val now = System.currentTimeMillis()
            prev.copy(
                progress = prev.progress + (lessonId to current.copy(isCompleted = true, updatedAtEpochMs = now)),
                history = appendHistory(prev, lessonId, LearningActivityType.LESSON_COMPLETED, label),
            )
        }
    }

    fun submitReviewResult(
        lessonId: String,
        recallConfirmed: Boolean,
        misconceptionPassed: Boolean,
        scenarioPassed: Boolean,
        conceptRecallNote: String,
        confidence: ReviewConfidence,
        nowEpochMs: Long = System.currentTimeMillis(),
    ): TopicReviewState {
        val scorePercent = computeReviewScorePercent(
            recallConfirmed = recallConfirmed,
            misconceptionPassed = misconceptionPassed,
            scenarioPassed = scenarioPassed,
        )
        val previewState = computeNextReviewSchedule(
            lessonId = lessonId,
            previousState = _uiState.value.activity.reviewStates[lessonId],
            scorePercent = scorePercent,
            confidence = confidence,
            nowEpochMs = nowEpochMs,
        )
        val cleanNoteLength = conceptRecallNote.trim().length

        updateActivity { prev ->
            val nextState = computeNextReviewSchedule(
                lessonId = lessonId,
                previousState = prev.reviewStates[lessonId],
                scorePercent = scorePercent,
                confidence = confidence,
                nowEpochMs = nowEpochMs,
            )
            val record = ReviewHistoryRecord(
                id = nowEpochMs + (0..999).random(),
                lessonId = lessonId,
                timestampEpochMs = nowEpochMs,
                scorePercent = scorePercent,
                recallConfirmed = recallConfirmed,
                misconceptionPassed = misconceptionPassed,
                scenarioPassed = scenarioPassed,
                conceptRecallNoteLength = cleanNoteLength,
                confidence = confidence,
                outcome = nextState.lastOutcome!!,
                assignedIntervalDays = nextState.intervalDays,
                nextDueAtEpochMs = nextState.nextReviewDueAtEpochMs,
            )
            val summaryLabel = "$scorePercent% • ${nextState.intervalDays}d"
            prev.copy(
                reviewStates = prev.reviewStates + (lessonId to nextState),
                reviewHistory = (listOf(record) + prev.reviewHistory).take(200),
                history = appendHistory(
                    prev = prev,
                    lessonId = lessonId,
                    type = LearningActivityType.REVIEW_COMPLETED,
                    summaryLabel = summaryLabel,
                    scoreValue = scorePercent,
                ),
            )
        }
        return previewState
    }

    fun saveDecisionSimulation(
        scenarioId: String,
        identifiedProblem: String,
        selectedPriorities: List<String>,
        riskTolerance: RiskToleranceLevel,
        selectedOptionId: String?,
        reasoningNote: String,
        reflectionNote: String,
        unresolvedTradeOffsAck: Boolean,
        nowEpochMs: Long = System.currentTimeMillis(),
    ) {
        val spec = CURATED_PRACTICAL_SCENARIO_SPECS.find { it.id == scenarioId } ?: return
        val lang = _uiState.value.preferences.language
        val localized = spec.localize(lang)
        val cleanProblem = identifiedProblem.trim().take(240)
        val cleanPriorities = selectedPriorities.distinct().take(3)
        val cleanOptionId = selectedOptionId?.takeIf { id -> localized.options.any { it.id == id } }
        val cleanReasoning = reasoningNote.trim().take(280)
        val cleanReflection = reflectionNote.trim().take(280)

        updateActivity { prev ->
            val existing = prev.decisionSimulations[scenarioId]
            val sameRecord = existing != null &&
                existing.identifiedProblem == cleanProblem &&
                existing.selectedPriorities == cleanPriorities &&
                existing.riskTolerance == riskTolerance &&
                existing.selectedOptionId == cleanOptionId &&
                existing.reasoningNote == cleanReasoning &&
                existing.reflectionNote == cleanReflection &&
                existing.unresolvedTradeOffsAck == unresolvedTradeOffsAck
            if (sameRecord) return@updateActivity prev

            val nextRecord = DecisionSimulationRecord(
                scenarioId = spec.id,
                domainId = spec.domainId,
                relatedTopicIds = spec.relatedTopicIds,
                identifiedProblem = cleanProblem,
                selectedPriorities = cleanPriorities,
                riskTolerance = riskTolerance,
                selectedOptionId = cleanOptionId,
                reasoningNote = cleanReasoning,
                reflectionNote = cleanReflection,
                unresolvedTradeOffsAck = unresolvedTradeOffsAck,
                updatedAtEpochMs = nowEpochMs,
            )

            val shouldEmitEvent = !cleanOptionId.isNullOrBlank() && (
                existing?.selectedOptionId != cleanOptionId ||
                    (existing?.reflectionNote.isNullOrBlank() && cleanReflection.isNotBlank())
                )
            val chosenOption = localized.options.find { it.id == cleanOptionId }
            val nextHistory = if (shouldEmitEvent && chosenOption != null) {
                val evType = if (cleanReflection.isNotBlank()) {
                    ActionHistoryEventType.DECISION_REFLECTED
                } else {
                    ActionHistoryEventType.DECISION_SIMULATED
                }
                val summary = cleanReflection.ifBlank { chosenOption.label }
                val event = ActionHistoryEvent(
                    id = nowEpochMs + (0..999).random(),
                    domainId = spec.domainId,
                    topicIds = spec.relatedTopicIds,
                    entityId = spec.id,
                    eventType = evType,
                    title = localized.title,
                    summary = summary.take(140),
                    statusTag = if (cleanReflection.isNotBlank()) "REFLECTED" else "SIMULATED",
                    timestampEpochMs = nowEpochMs,
                )
                (listOf(event) + prev.actionHistory).take(250)
            } else {
                prev.actionHistory
            }

            prev.copy(
                decisionSimulations = prev.decisionSimulations + (scenarioId to nextRecord),
                actionHistory = nextHistory,
            )
        }
    }

    fun transitionPracticalExperiment(
        experimentId: String,
        targetStatus: ExperimentLifecycleStatus,
        actualOutcomeNote: String = "",
        evaluationOutcome: ExperimentEvaluationOutcome? = null,
        obstacleNote: String = "",
        reflectionNote: String = "",
        abandonedReason: String = "",
        nowEpochMs: Long = System.currentTimeMillis(),
    ): ExperimentTransitionOutcome {
        val specBilingual = CURATED_PRACTICAL_EXPERIMENT_SPECS.find { it.id == experimentId }
            ?: return ExperimentTransitionOutcome(
                updatedRecord = null,
                historyEvent = null,
                wasDuplicateOrNoOp = true,
                validationError = "Unknown experiment: $experimentId",
            )
        val lang = _uiState.value.preferences.language
        val localized = specBilingual.localize(lang)
        val currentSnapshot = _uiState.value.activity.actionExperiments[experimentId]
        val previewOutcome = applyExperimentLifecycleTransition(
            spec = localized,
            existing = currentSnapshot,
            targetStatus = targetStatus,
            actualOutcomeNote = actualOutcomeNote,
            evaluationOutcome = evaluationOutcome,
            obstacleNote = obstacleNote,
            reflectionNote = reflectionNote,
            abandonedReason = abandonedReason,
            nowEpochMs = nowEpochMs,
            language = lang,
        )
        if (!previewOutcome.wasDuplicateOrNoOp && previewOutcome.updatedRecord != null) {
            updateActivity { prev ->
                val res = applyExperimentLifecycleTransition(
                    spec = localized,
                    existing = prev.actionExperiments[experimentId],
                    targetStatus = targetStatus,
                    actualOutcomeNote = actualOutcomeNote,
                    evaluationOutcome = evaluationOutcome,
                    obstacleNote = obstacleNote,
                    reflectionNote = reflectionNote,
                    abandonedReason = abandonedReason,
                    nowEpochMs = nowEpochMs,
                    language = lang,
                )
                if (res.wasDuplicateOrNoOp || res.updatedRecord == null) {
                    prev
                } else {
                    val nextHistory = if (res.historyEvent != null) {
                        (listOf(res.historyEvent) + prev.actionHistory).take(250)
                    } else {
                        prev.actionHistory
                    }
                    prev.copy(
                        actionExperiments = prev.actionExperiments + (experimentId to res.updatedRecord),
                        actionHistory = nextHistory,
                    )
                }
            }
        }
        return previewOutcome
    }

    fun resetPrivacyAndPreferences() {
        updatePrefs { prev ->
            UserPreferences(
                onboardingCompleted = prev.onboardingCompleted,
                growthActionLogs = prev.growthActionLogs,
            )
        }
    }

    fun clearAllPrivateData() {
        viewModelScope.launch {
            store.clearActivityAndGrowthLogs()
        }
    }

    fun restoreBackup(envelope: CuyaBackupEnvelope) {
        val sanitized = sanitizeBackupEnvelope(envelope)
        viewModelScope.launch {
            store.replaceAllData(
                preferences = sanitized.preferences.copy(onboardingCompleted = true),
                activity = sanitized.activity,
            )
        }
    }

    // --- Wave 1 Expansion & Governance Actions ---

    fun setConsentScope(scope: ConsentScope, granted: Boolean) {
        val now = System.currentTimeMillis()
        updatePrefs { prev ->
            prev.copy(
                onlineExplorerEnabled = if (scope == ConsentScope.OPEN_KNOWLEDGE_NETWORK) granted else prev.onlineExplorerEnabled,
                consentGrants = prev.consentGrants + (scope.name to granted),
                consentUpdatedAtMs = prev.consentUpdatedAtMs + (scope.name to now),
            )
        }
        if (scope == ConsentScope.GOOGLE_IDENTITY_PROFILE && !granted &&
            (_accountSession.value.mode == AccountIdentityMode.GOOGLE_OAUTH_USER_CONTROLLED ||
                !_accountSession.value.subjectIdHash.isNullOrBlank())
        ) {
            disconnectGoogleAccount()
        } else if (scope == ConsentScope.GOOGLE_DRIVE_APPDATA && !granted) {
            viewModelScope.launch {
                driveBackupCoordinator.disconnectDriveOnly(markConsentRevoked = true)
            }
        } else if (scope == ConsentScope.GOOGLE_DRIVE_APPDATA && granted) {
            viewModelScope.launch {
                val updatedLedger = _uiState.value.consentLedger.grant(
                    scope = ConsentScope.GOOGLE_DRIVE_APPDATA,
                    purposeSummary = "User enabled Google Drive appDataFolder backup",
                    nowEpochMs = now,
                )
                driveBackupCoordinator.refreshStatus(
                    session = _accountSession.value,
                    consentLedger = updatedLedger,
                    isOnline = connectivityState.value.isOnline,
                )
            }
        }
    }

    fun setAccessibleCalmMode(enabled: Boolean) = updatePrefs { it.copy(accessibleCalmMode = enabled) }
    fun setHighContrastBoost(enabled: Boolean) = updatePrefs { it.copy(highContrastBoost = enabled) }
    fun setReadingGuidedFocus(enabled: Boolean) = updatePrefs { it.copy(readingGuidedFocus = enabled) }

    fun toggleModuleEnabled(moduleId: String) = updatePrefs { prev ->
        val next = if (moduleId in prev.disabledModuleIds) {
            prev.disabledModuleIds - moduleId
        } else {
            prev.disabledModuleIds + moduleId
        }
        prev.copy(disabledModuleIds = next)
    }

    fun setUpdateEndpointUrl(url: String) {
        val clean = url.trim().take(240)
        val isId = _uiState.value.preferences.language == AppLanguage.ID
        if (clean.isEmpty()) {
            updatePrefs { it.copy(updateEndpointUrl = "") }
            return
        }
        if (!com.example.core.contracts.isValidSafeHttpsUrl(clean)) {
            showNotice(
                if (isId) {
                    "URL endpoint harus berupa alamat HTTPS publik yang valid."
                } else {
                    "Endpoint URL must be a valid public HTTPS address."
                },
            )
            return
        }
        updatePrefs { it.copy(updateEndpointUrl = clean) }
    }

    fun setAllowMeteredUpdates(allow: Boolean) = updatePrefs { it.copy(allowMeteredUpdates = allow) }

    fun setUpdateFrequencyMode(mode: String) {
        val valid = mode.takeIf { it in setOf("MANUAL_ONLY", "WIFI_UNMETERED_DAILY", "ANY_NETWORK_DAILY") }
            ?: "WIFI_UNMETERED_DAILY"
        updatePrefs { it.copy(updateFrequencyMode = valid) }
    }

    fun inspectUpdatesBeforeDownload() {
        if (_isUpdateSyncing.value) return
        val prefs = _uiState.value.preferences
        val ledger = _uiState.value.consentLedger
        val isId = prefs.language == AppLanguage.ID
        if (!ledger.hasActiveConsent(ConsentScope.REMOTE_CONTENT_UPDATES)) {
            showNotice(
                if (isId) "Aktifkan persetujuan Pembaruan Konten Terverifikasi terlebih dahulu." else "Grant Remote Content Updates consent first.",
            )
            return
        }
        _isUpdateSyncing.value = true
        updateSyncJob?.cancel()
        updateSyncJob = viewModelScope.launch {
            try {
                val conn = connectivityState.value
                val endpointUrl = prefs.updateEndpointUrl.trim().ifBlank { PublisherProvisioning.defaultManifestUrl() }
                val config = UpdateEndpointConfig(
                    isConfigured = isValidSafeHttpsUrl(endpointUrl),
                    manifestUrl = endpointUrl.ifBlank { null },
                )
                val freq = UpdateFrequencyPolicy.entries.find { it.name == prefs.updateFrequencyMode }
                    ?: UpdateFrequencyPolicy.WIFI_UNMETERED_DAILY
                val preview = withContext(Dispatchers.IO) {
                    adaptiveUpdateCoordinator.inspectManifest(
                        endpointConfig = config,
                        isOnline = conn.isOnline,
                        isMetered = conn.isMetered,
                        policyOverride = UpdateStorageQuotaPolicy(
                            frequencyPolicy = freq,
                            allowOnMeteredNetwork = prefs.allowMeteredUpdates,
                        ),
                    )
                }
                _manifestPreview.value = preview
                if (preview.status == AdaptiveUpdateStatus.ERROR ||
                    preview.status == AdaptiveUpdateStatus.ENDPOINT_NOT_CONFIGURED ||
                    preview.status == AdaptiveUpdateStatus.OFFLINE_FALLBACK
                ) {
                    showNotice(preview.message)
                }
            } finally {
                _isUpdateSyncing.value = false
            }
        }
    }

    fun dismissManifestPreview() {
        _manifestPreview.value = null
    }

    fun confirmManifestDownload(selectedPackIds: Set<String>? = null) {
        _manifestPreview.value = null
        syncAdaptiveUpdates(userTriggeredManually = true, selectedPackIds = selectedPackIds)
    }

    fun checkForAppReleaseUpdate(forceRefresh: Boolean = false) {
        if (_isAppReleaseChecking.value) return
        _isAppReleaseChecking.value = true
        viewModelScope.launch {
            try {
                val conn = connectivityState.value
                val prefs = _uiState.value.preferences
                val report = withContext(Dispatchers.IO) {
                    appReleaseCoordinator.checkForAppRelease(
                        manifestUrl = PublisherProvisioning.defaultAppReleaseManifestUrl(),
                        isOnline = conn.isOnline,
                        lastSeenVersionCode = prefs.lastSeenAppVersionCode,
                        forceRefresh = forceRefresh,
                    )
                }
                _appReleaseReport.value = report
                showNotice(report.message)
            } finally {
                _isAppReleaseChecking.value = false
            }
        }
    }

    fun acknowledgeAppUpgradeNotice() {
        viewModelScope.launch {
            store.updatePreferences { it.copy(lastSeenAppVersionCode = BuildConfig.VERSION_CODE) }
            _appReleaseReport.value = _appReleaseReport.value?.copy(upgradeDetected = null)
        }
    }

    fun pauseUpdateDownload() {
        updateSyncJob?.cancel()
        updateSyncJob = null
        _isUpdateSyncing.value = false
        val isId = _uiState.value.preferences.language == AppLanguage.ID
        refreshStorageSummary()
        val partialBytes = adaptivePackStore.storageBreakdown().second
        _remoteUpdateReport.value = UpdateCycleReport(
            status = AdaptiveUpdateStatus.PARTIAL_DOWNLOAD_SAVED,
            message = if (isId) {
                "Unduhan dijeda aman (${partialBytes} B tersimpan di .part untuk dilanjutkan)."
            } else {
                "Download paused safely (${partialBytes} B staged in .part for resume)."
            },
            bytesUsedAfterCycle = adaptivePackStore.totalUsedBytes(),
        )
        showNotice(if (isId) "Unduhan dijeda." else "Download paused.")
    }

    fun cancelUpdateDownload(discardPartial: Boolean = true) {
        updateSyncJob?.cancel()
        updateSyncJob = null
        _isUpdateSyncing.value = false
        _manifestPreview.value = null
        val isId = _uiState.value.preferences.language == AppLanguage.ID
        viewModelScope.launch {
            val clearedCount = if (discardPartial) {
                withContext(Dispatchers.IO) { adaptivePackStore.clearAllPartialPacks() }
            } else {
                0
            }
            refreshStorageSummary()
            _remoteUpdateReport.value = UpdateCycleReport(
                status = AdaptiveUpdateStatus.IDLE,
                message = if (isId) {
                    "Unduhan dibatalkan ($clearedCount berkas sementara dibersihkan)."
                } else {
                    "Download cancelled ($clearedCount temporary partial file(s) cleared)."
                },
                bytesUsedAfterCycle = withContext(Dispatchers.IO) { adaptivePackStore.totalUsedBytes() },
            )
            showNotice(if (isId) "Unduhan dibatalkan." else "Download cancelled.")
        }
    }

    fun clearAllAdaptivePackStorage() {
        updateSyncJob?.cancel()
        updateSyncJob = null
        _isUpdateSyncing.value = false
        _manifestPreview.value = null
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                adaptivePackStore.clearAll()
                catalog.refreshRemotePacks(adaptivePackStore)
                _installedPackRecords.value = emptyMap()
                _activeRemoteConfigs.value = emptyList()
                _catalogRevision.value = catalog.catalogRevision()
            }
            refreshStorageSummary()
            val isId = _uiState.value.preferences.language == AppLanguage.ID
            showNotice(
                if (isId) "Cache & paket konten jarak jauh dibersihkan; konten bawaan tetap aktif." else "Adaptive content cache cleared; built-in offline catalog preserved.",
            )
        }
    }

    fun syncAdaptiveUpdates(
        userTriggeredManually: Boolean = true,
        selectedPackIds: Set<String>? = null,
    ) {
        if (_isUpdateSyncing.value) return
        val prefs = _uiState.value.preferences
        val ledger = _uiState.value.consentLedger
        val isId = prefs.language == AppLanguage.ID
        if (!ledger.hasActiveConsent(ConsentScope.REMOTE_CONTENT_UPDATES)) {
            showNotice(
                if (isId) "Aktifkan persetujuan Pembaruan Konten Terverifikasi terlebih dahulu." else "Grant Remote Content Updates consent first.",
            )
            return
        }
        _isUpdateSyncing.value = true
        updateSyncJob?.cancel()
        updateSyncJob = viewModelScope.launch {
            try {
                val conn = connectivityState.value
                val endpointUrl = prefs.updateEndpointUrl.trim().ifBlank { PublisherProvisioning.defaultManifestUrl() }
                val config = UpdateEndpointConfig(
                    isConfigured = isValidSafeHttpsUrl(endpointUrl),
                    manifestUrl = endpointUrl.ifBlank { null },
                )
                val freq = UpdateFrequencyPolicy.entries.find { it.name == prefs.updateFrequencyMode }
                    ?: UpdateFrequencyPolicy.WIFI_UNMETERED_DAILY
                val report = withContext(Dispatchers.IO) {
                    adaptiveUpdateCoordinator.checkAndSync(
                        endpointConfig = config,
                        isOnline = conn.isOnline,
                        isMetered = conn.isMetered,
                        userTriggeredManually = userTriggeredManually,
                        policyOverride = UpdateStorageQuotaPolicy(
                            frequencyPolicy = freq,
                            allowOnMeteredNetwork = prefs.allowMeteredUpdates,
                        ),
                        selectedPackIds = selectedPackIds,
                    )
                }
                withContext(Dispatchers.IO) {
                    catalog.refreshRemotePacks(adaptivePackStore)
                    _installedPackRecords.value = adaptivePackStore.installedRecords()
                    _activeRemoteConfigs.value = adaptivePackStore.activeCompatibleConfigs()
                    _catalogRevision.value = catalog.catalogRevision()
                    _storageSummary.value = StorageCacheSummary(
                        openKnowledgeBytes = openKnowledge.cacheSizeBytes(),
                        adaptivePacksBytes = adaptivePackStore.totalUsedBytes(),
                    )
                }
                _remoteUpdateReport.value = report
                _manifestPreview.value = null
                showNotice(report.message)
            } finally {
                _isUpdateSyncing.value = false
            }
        }
    }

    fun rollbackAdaptivePack(packId: String) {
        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) {
                val out = adaptivePackStore.rollbackPack(packId)
                catalog.refreshRemotePacks(adaptivePackStore)
                _installedPackRecords.value = adaptivePackStore.installedRecords()
                _catalogRevision.value = catalog.catalogRevision()
                out
            }
            refreshStorageSummary()
            val isId = _uiState.value.preferences.language == AppLanguage.ID
            showNotice(
                res.fold(
                    onSuccess = { rec ->
                        if (isId) "Rollback $packId ke v${rec.activeVersion} berhasil." else "Rolled back $packId to v${rec.activeVersion}."
                    },
                    onFailure = { err -> err.message ?: "Rollback unavailable." },
                ),
            )
        }
    }

    fun removeAdaptivePack(packId: String) {
        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) {
                val out = adaptivePackStore.removePack(packId)
                catalog.refreshRemotePacks(adaptivePackStore)
                _installedPackRecords.value = adaptivePackStore.installedRecords()
                _catalogRevision.value = catalog.catalogRevision()
                out
            }
            refreshStorageSummary()
            val isId = _uiState.value.preferences.language == AppLanguage.ID
            showNotice(
                res.fold(
                    onSuccess = { rec ->
                        if (isId) "Paket ${rec.packId} v${rec.activeVersion} dihapus dari katalog lokal." else "Removed pack ${rec.packId} v${rec.activeVersion} from local catalog."
                    },
                    onFailure = { err -> err.message ?: "Unable to remove pack." },
                ),
            )
        }
    }

    fun askPersonalMentor(query: String) {
        dispatchStudioIntelligence(
            labId = ExpansionLabId.PERSONAL_MENTOR,
            taskKind = IntelligenceTaskKind.MENTOR_REFLECTION_PROMPT,
            query = query,
        )
    }

    fun dispatchStudioIntelligence(
        labId: ExpansionLabId,
        taskKind: IntelligenceTaskKind,
        query: String,
        topicIds: Set<String> = emptySet(),
    ) {
        val state = _uiState.value
        val req = CrossModuleIntelligenceEngine.buildStudioReasoningRequest(
            taskKind = taskKind,
            query = query,
            prefs = state.preferences,
            activity = state.activity,
            retention = state.retentionAnalytics,
            lessonRecords = catalog.lessons,
            topicIds = topicIds,
        )
        viewModelScope.launch {
            val start = System.currentTimeMillis()
            val result = intelligenceRouter.dispatch(req, connectivityState.value.isOnline)
            perfMonitor.record("studio_intel_${labId.moduleId}", System.currentTimeMillis() - start, budgetMs = 400L)
            result.onSuccess { response ->
                _studioIntelligenceResponses.update { it + (labId to response) }
                if (labId == ExpansionLabId.PERSONAL_MENTOR) {
                    _mentorResponse.value = response
                }
                _aiRouterDiagnostics.value = intelligenceRouter.recentDiagnostics()
            }
        }
    }

    fun saveReasoningResponseToVault(response: ReasoningResponse, domainId: String): Boolean {
        val isId = _uiState.value.preferences.language == AppLanguage.ID
        val epistemicText = com.example.i18n.epistemicStatusLabel(
            response.epistemicStatus,
            _uiState.value.preferences.language,
        )
        val ok = saveVaultNote(
            title = response.headline,
            body = buildString {
                appendLine(response.answerText)
                if (!response.recommendedNextAction.isNullOrBlank()) {
                    appendLine()
                    appendLine(if (isId) "Langkah berikutnya: ${response.recommendedNextAction}" else "Next step: ${response.recommendedNextAction}")
                }
                appendLine()
                append(if (isId) "Sumber: ${response.providerId} ($epistemicText)" else "Source: ${response.providerId} ($epistemicText)")
            },
            domainId = domainId,
            tags = listOf("intelligence-core", response.providerId),
        )
        if (ok) {
            showNotice(if (isId) "Ringkasan disimpan ke Personal Knowledge Vault" else "Brief archived to Personal Knowledge Vault")
        }
        return ok
    }

    // --- Identity, AI Provider Configuration, Cloud Sync & Cache Controls ---

    private fun refreshAccountSession(prefs: UserPreferences, ledger: ConsentLedger) {
        viewModelScope.launch {
            val savedMode = AccountIdentityMode.entries.find { it.name == prefs.accountIdentityModeKey }
                ?: AccountIdentityMode.LOCAL_ONLY_NO_ACCOUNT
            val session = identityCoordinator.inspectCurrentSession(
                savedMode = savedMode,
                savedDisplayAlias = prefs.accountDisplayAlias,
                consentLedger = ledger,
            )
            _accountSession.value = session
            driveBackupCoordinator.refreshStatus(
                session = session,
                consentLedger = ledger,
                isOnline = connectivityState.value.isOnline,
            )
        }
    }

    fun signInWithGoogle(activityContext: Context?, autoGrantConsentFromUi: Boolean = false) {
        viewModelScope.launch {
            val currentState = _uiState.value
            val isId = currentState.preferences.language == AppLanguage.ID
            val now = System.currentTimeMillis()
            val needsAutoConsent = autoGrantConsentFromUi &&
                !currentState.consentLedger.hasActiveConsent(ConsentScope.GOOGLE_IDENTITY_PROFILE)
            val attemptedLedger = if (needsAutoConsent) {
                currentState.consentLedger.grant(
                    scope = ConsentScope.GOOGLE_IDENTITY_PROFILE,
                    purposeSummary = "User-initiated Google Identity sign-in",
                    nowEpochMs = now,
                )
            } else {
                currentState.consentLedger
            }
            when (val outcome = identityCoordinator.signIn(activityContext, attemptedLedger)) {
                is IdentitySignInOutcome.Authenticated -> {
                    val previousSubjectHash = _accountSession.value.subjectIdHash
                    if (!previousSubjectHash.isNullOrBlank() && previousSubjectHash != outcome.session.subjectIdHash) {
                        cloudSyncCoordinator.clearPendingMutationsForSubject(previousSubjectHash)
                        _cloudSyncReport.value = null
                    }
                    _accountSession.value = outcome.session
                    store.updatePreferences { prev ->
                        val updatedGrants = if (needsAutoConsent) {
                            prev.consentGrants + (ConsentScope.GOOGLE_IDENTITY_PROFILE.name to true)
                        } else {
                            prev.consentGrants
                        }
                        val updatedTimestamps = if (needsAutoConsent) {
                            prev.consentUpdatedAtMs + (ConsentScope.GOOGLE_IDENTITY_PROFILE.name to now)
                        } else {
                            prev.consentUpdatedAtMs
                        }
                        prev.copy(
                            consentGrants = updatedGrants,
                            consentUpdatedAtMs = updatedTimestamps,
                            accountIdentityModeKey = AccountIdentityMode.GOOGLE_OAUTH_USER_CONTROLLED.name,
                            accountDisplayAlias = outcome.session.displayAlias,
                        )
                    }
                    driveBackupCoordinator.refreshStatus(
                        session = outcome.session,
                        consentLedger = attemptedLedger,
                        isOnline = connectivityState.value.isOnline,
                    )
                    showNotice(
                        if (isId) {
                            "Masuk sebagai ${outcome.session.displayAlias} (progres lokal tetap aman)"
                        } else {
                            "Signed in as ${outcome.session.displayAlias} (local progress preserved)"
                        },
                    )
                }
                is IdentitySignInOutcome.OwnerConfigurationRequired -> showNotice(outcome.message)
                is IdentitySignInOutcome.ConsentRequired -> showNotice(
                    if (isId) "Aktifkan persetujuan GOOGLE_IDENTITY_PROFILE terlebih dahulu." else outcome.message,
                )
                is IdentitySignInOutcome.UnsupportedOnDevice -> {
                    _deviceSupportsCredentialManager.value = false
                    _accountSession.value = _accountSession.value.copy(
                        mode = AccountIdentityMode.LOCAL_ONLY_NO_ACCOUNT,
                        authStatus = ProviderAuthStatus.UNSUPPORTED_ON_DEVICE,
                        lastAuthMessage = outcome.reason,
                    )
                    showNotice(outcome.reason)
                }
                IdentitySignInOutcome.CancelledByUser -> showNotice(
                    if (isId) "Login Google dibatalkan; mode lokal tetap aktif." else "Google sign-in cancelled; staying in local-only mode.",
                )
                is IdentitySignInOutcome.Failed -> showNotice(outcome.reason)
            }
        }
    }

    fun disconnectGoogleAccount() {
        viewModelScope.launch {
            val previousSubjectHash = _accountSession.value.subjectIdHash
            if (!previousSubjectHash.isNullOrBlank()) {
                cloudSyncCoordinator.clearPendingMutationsForSubject(previousSubjectHash)
            } else {
                cloudSyncCoordinator.clearAllPendingMutations()
            }
            _cloudSyncReport.value = null
            _pendingDriveAuthIntentSender.value = null
            driveBackupCoordinator.disconnectDriveOnly(markConsentRevoked = false)
            val nextSession = identityCoordinator.disconnectAndDowngrade()
            _accountSession.value = nextSession
            store.updatePreferences { prev ->
                prev.copy(
                    accountIdentityModeKey = AccountIdentityMode.LOCAL_ONLY_NO_ACCOUNT.name,
                    accountDisplayAlias = "",
                )
            }
            val isId = _uiState.value.preferences.language == AppLanguage.ID
            showNotice(
                if (isId) {
                    "Akun Google diputus & token Keystore dicabut; data belajar lokal tetap utuh."
                } else {
                    "Google account disconnected & Keystore token revoked; local learning data preserved."
                },
            )
        }
    }

    fun setPreferredAiProvider(providerId: String) {
        val clean = providerId.trim().takeIf {
            it in setOf("cuya_local_rules", GEMINI_PROVIDER_ID, EXTERNAL_PROVIDER_ID)
        } ?: "cuya_local_rules"
        viewModelScope.launch {
            store.updatePreferences { it.copy(preferredAiProviderId = clean) }
            _providerDescriptors.value = intelligenceRouter.listCurrentDescriptors()
        }
    }

    fun configureExternalAiEndpoint(endpointUrl: String, modelId: String) {
        val cleanUrl = endpointUrl.trim().take(240)
        val cleanModel = modelId.trim().take(80)
        val isId = _uiState.value.preferences.language == AppLanguage.ID
        if (cleanUrl.isNotEmpty() && !isValidSafeHttpsUrl(cleanUrl)) {
            showNotice(
                if (isId) "Endpoint AI harus berupa HTTPS publik yang valid." else "AI endpoint must be a valid public HTTPS URL.",
            )
            return
        }
        viewModelScope.launch {
            store.updatePreferences {
                it.copy(
                    externalAiEndpointUrl = cleanUrl,
                    externalAiModelId = cleanModel,
                )
            }
            _providerDescriptors.value = intelligenceRouter.listCurrentDescriptors()
            showNotice(if (isId) "Konfigurasi penyedia AI diperbarui." else "AI provider settings updated.")
        }
    }

    fun saveProviderVaultToken(providerId: String, rawToken: String) {
        val cleanToken = rawToken.trim()
        val isId = _uiState.value.preferences.language == AppLanguage.ID
        if (providerId !in setOf(GEMINI_PROVIDER_ID, EXTERNAL_PROVIDER_ID) || cleanToken.isEmpty()) {
            showNotice(if (isId) "Token penyedia tidak boleh kosong." else "Provider token must not be blank.")
            return
        }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val res = tokenVault.saveToken(
                providerId = providerId,
                secretToken = cleanToken,
                metadata = StoredTokenMetadata(
                    providerId = providerId,
                    authMethodLabel = ProviderAuthMethod.OFFICIAL_USER_API_KEY.name,
                    scopes = listOf("explicit-user-ai-authorization"),
                    issuedAtEpochMs = now,
                    expiresAtEpochMs = null,
                ),
            )
            _providerDescriptors.value = intelligenceRouter.listCurrentDescriptors()
            showNotice(
                res.fold(
                    onSuccess = {
                        if (isId) "Token disegel aman di Android Keystore Vault." else "Token sealed securely in Android Keystore Vault."
                    },
                    onFailure = { err -> err.message ?: "Failed to save token." },
                ),
            )
        }
    }

    fun revokeProviderVaultToken(providerId: String) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            tokenVault.revoke(providerId, now)
            if (_uiState.value.preferences.preferredAiProviderId == providerId) {
                store.updatePreferences { it.copy(preferredAiProviderId = "cuya_local_rules") }
            }
            _providerDescriptors.value = intelligenceRouter.listCurrentDescriptors()
            val isId = _uiState.value.preferences.language == AppLanguage.ID
            showNotice(if (isId) "Token penyedia dicabut & dihapus dari vault." else "Provider token revoked & removed from vault.")
        }
    }

    fun testAiProviderConnection(providerId: String) {
        viewModelScope.launch {
            val current = _uiState.value
            val isId = current.preferences.language == AppLanguage.ID
            val targetProvider = providerId.trim().takeIf {
                it in setOf("cuya_local_rules", GEMINI_PROVIDER_ID, EXTERNAL_PROVIDER_ID)
            } ?: current.preferences.preferredAiProviderId
            if (current.preferences.preferredAiProviderId != targetProvider) {
                store.updatePreferences { it.copy(preferredAiProviderId = targetProvider) }
            }
            val latest = _uiState.value
            val req = CrossModuleIntelligenceEngine.buildStudioReasoningRequest(
                taskKind = IntelligenceTaskKind.EVIDENCE_CHECK,
                query = if (isId) {
                    "Uji konektivitas penyedia AI: berikan satu kalimat ringkas status verifikasi konsep belajar."
                } else {
                    "Verify live AI provider connectivity with one concise educational concept sentence."
                },
                prefs = latest.preferences.copy(preferredAiProviderId = targetProvider),
                activity = latest.activity,
                retention = latest.retentionAnalytics,
                lessonRecords = catalog.lessons,
            )
            val result = intelligenceRouter.dispatch(req, connectivityState.value.isOnline)
            _providerDescriptors.value = intelligenceRouter.listCurrentDescriptors()
            val updatedDiagnostics = intelligenceRouter.recentDiagnostics()
            _aiRouterDiagnostics.value = updatedDiagnostics
            val latestDiag = updatedDiagnostics.lastOrNull()
            result.fold(
                onSuccess = { response ->
                    val noticeText = if (response.providerId == targetProvider && latestDiag?.fallbackTriggered == false) {
                        if (isId) {
                            "Verifikasi berhasil: ${response.providerId} merespons (${latestDiag.latencyMs}ms)."
                        } else {
                            "Verification succeeded: ${response.providerId} responded (${latestDiag.latencyMs}ms)."
                        }
                    } else {
                        val reason = latestDiag?.reasonCode ?: "LOCAL_FALLBACK"
                        if (isId) {
                            "Dialihkan ke fallback lokal ($reason). Periksa token, izin, atau jaringan sebelum mengandalkan $targetProvider."
                        } else {
                            "Fell back locally ($reason). Check token, consent, or network before relying on $targetProvider."
                        }
                    }
                    showNotice(noticeText)
                },
                onFailure = { err ->
                    showNotice(err.message ?: if (isId) "Uji koneksi AI gagal." else "AI connection test failed.")
                },
            )
        }
    }

    fun triggerCloudSync() {
        viewModelScope.launch {
            val current = _uiState.value
            val report = cloudSyncCoordinator.syncNow(
                session = _accountSession.value,
                consentLedger = current.consentLedger,
                isOnline = connectivityState.value.isOnline,
                localPreferences = current.preferences,
                localActivity = current.activity,
            )
            val merged = report.mergedActivity
            if (merged != null) {
                store.updateActivity { merged }
            }
            if (report.status == com.example.sync.CloudSyncStatus.SYNCED && report.mergedRevisionEpochMs > 0L) {
                store.updatePreferences { it.copy(lastCloudSyncEpochMs = report.mergedRevisionEpochMs) }
            }
            _cloudSyncReport.value = report
            showNotice(report.message)
        }
    }

    fun authorizeGoogleDriveBackup(
        activityContext: Context?,
        autoGrantConsentFromUi: Boolean = true,
    ) {
        viewModelScope.launch {
            val current = _uiState.value
            val isId = current.preferences.language == AppLanguage.ID
            when (
                val outcome = driveBackupCoordinator.authorizeDrive(
                    activityContext = activityContext,
                    session = _accountSession.value,
                    consentLedger = current.consentLedger,
                    isOnline = connectivityState.value.isOnline,
                    allowConsentGrantOnSuccess = autoGrantConsentFromUi,
                )
            ) {
                is DriveBackupActionOutcome.AuthorizationResolutionRequired -> {
                    _pendingDriveAuthIntentSender.value = outcome.intentSender
                }
                is DriveBackupActionOutcome.AuthorizedAndRefreshed -> {
                    grantDriveConsentIfNeeded()
                    showNotice(
                        if (isId) {
                            "Google Drive appDataFolder diotorisasi (${outcome.backups.size} cadangan ditemukan)."
                        } else {
                            "Google Drive appDataFolder authorized (${outcome.backups.size} backup(s) found)."
                        },
                    )
                }
                is DriveBackupActionOutcome.NeedsAttention -> {
                    showNotice(outcome.message)
                }
                DriveBackupActionOutcome.DuplicateIgnored -> Unit
                else -> Unit
            }
        }
    }

    fun consumePendingDriveAuthIntentSender() {
        _pendingDriveAuthIntentSender.value = null
    }

    fun completeDriveAuthorizationResult(
        activityContext: Context?,
        resultCode: Int,
        data: Intent?,
    ) {
        viewModelScope.launch {
            val current = _uiState.value
            val isId = current.preferences.language == AppLanguage.ID
            when (
                val outcome = driveBackupCoordinator.completeAuthorizationResolution(
                    activityContext = activityContext,
                    session = _accountSession.value,
                    consentLedger = current.consentLedger,
                    resultCode = resultCode,
                    data = data,
                )
            ) {
                is DriveBackupActionOutcome.AuthorizedAndRefreshed -> {
                    grantDriveConsentIfNeeded()
                    showNotice(
                        if (isId) {
                            "Google Drive appDataFolder terhubung (${outcome.backups.size} cadangan ditemukan)."
                        } else {
                            "Google Drive appDataFolder connected (${outcome.backups.size} backup(s) found)."
                        },
                    )
                }
                is DriveBackupActionOutcome.NeedsAttention -> {
                    showNotice(outcome.message)
                }
                else -> Unit
            }
        }
    }

    private suspend fun grantDriveConsentIfNeeded() {
        val ledger = _uiState.value.consentLedger
        if (!ledger.hasActiveConsent(ConsentScope.GOOGLE_DRIVE_APPDATA)) {
            val now = System.currentTimeMillis()
            store.updatePreferences { prev ->
                prev.copy(
                    consentGrants = prev.consentGrants + (ConsentScope.GOOGLE_DRIVE_APPDATA.name to true),
                    consentUpdatedAtMs = prev.consentUpdatedAtMs + (ConsentScope.GOOGLE_DRIVE_APPDATA.name to now),
                )
            }
        }
    }

    fun refreshGoogleDriveBackups() {
        viewModelScope.launch {
            val current = _uiState.value
            val isId = current.preferences.language == AppLanguage.ID
            when (
                val outcome = driveBackupCoordinator.refreshBackupList(
                    session = _accountSession.value,
                    consentLedger = current.consentLedger,
                    isOnline = connectivityState.value.isOnline,
                )
            ) {
                is DriveBackupActionOutcome.AuthorizedAndRefreshed -> showNotice(
                    if (isId) "Daftar cadangan Drive diperbarui (${outcome.backups.size})." else "Drive backup list refreshed (${outcome.backups.size}).",
                )
                is DriveBackupActionOutcome.NeedsAttention -> showNotice(outcome.message)
                else -> Unit
            }
        }
    }

    fun backupToGoogleDriveNow() {
        viewModelScope.launch {
            val current = _uiState.value
            val isId = current.preferences.language == AppLanguage.ID
            when (
                val outcome = driveBackupCoordinator.backupNow(
                    session = _accountSession.value,
                    consentLedger = current.consentLedger,
                    isOnline = connectivityState.value.isOnline,
                    preferences = current.preferences,
                    activity = current.activity,
                )
            ) {
                is DriveBackupActionOutcome.BackupUploaded -> {
                    store.updatePreferences {
                        it.copy(lastCloudSyncEpochMs = outcome.report.uploadedAtEpochMs)
                    }
                    showNotice(
                        if (isId) {
                            "Cadangan diunggah aman ke Google Drive appDataFolder."
                        } else {
                            "Backup uploaded securely to Google Drive appDataFolder."
                        },
                    )
                }
                is DriveBackupActionOutcome.NeedsAttention -> showNotice(outcome.message)
                DriveBackupActionOutcome.DuplicateIgnored -> Unit
                else -> Unit
            }
        }
    }

    fun prepareRestoreFromGoogleDrive(fileMetadata: DriveBackupFileMetadata? = null) {
        viewModelScope.launch {
            val current = _uiState.value
            val isId = current.preferences.language == AppLanguage.ID
            when (
                val outcome = driveBackupCoordinator.prepareRestoreFromCloud(
                    session = _accountSession.value,
                    consentLedger = current.consentLedger,
                    isOnline = connectivityState.value.isOnline,
                    targetFile = fileMetadata,
                )
            ) {
                is DriveBackupActionOutcome.RestorePrepared -> {
                    showNotice(
                        if (isId) {
                            "Cadangan Drive terunduh & terverifikasi SHA-256. Konfirmasi sebelum menimpa data lokal."
                        } else {
                            "Drive backup downloaded & SHA-256 verified. Confirm before replacing local data."
                        },
                    )
                }
                is DriveBackupActionOutcome.NeedsAttention -> showNotice(outcome.message)
                DriveBackupActionOutcome.DuplicateIgnored -> Unit
                else -> Unit
            }
        }
    }

    fun confirmGoogleDriveRestore() {
        viewModelScope.launch {
            val isId = _uiState.value.preferences.language == AppLanguage.ID
            when (
                val outcome = driveBackupCoordinator.confirmRestorePendingBackup(
                    session = _accountSession.value,
                    applyRestore = { envelope ->
                        store.replaceAllData(
                            preferences = envelope.preferences.copy(onboardingCompleted = true),
                            activity = envelope.activity,
                        )
                    },
                )
            ) {
                is DriveBackupActionOutcome.RestoreConfirmed -> showNotice(
                    if (isId) "Cadangan Google Drive berhasil dipulihkan." else "Google Drive backup restored successfully.",
                )
                is DriveBackupActionOutcome.NeedsAttention -> showNotice(outcome.message)
                else -> Unit
            }
        }
    }

    fun dismissGoogleDriveRestore() {
        driveBackupCoordinator.dismissPendingRestore()
    }

    fun deleteGoogleDriveBackup(fileId: String) {
        viewModelScope.launch {
            val current = _uiState.value
            val isId = current.preferences.language == AppLanguage.ID
            when (
                val outcome = driveBackupCoordinator.deleteCloudBackup(
                    fileId = fileId,
                    session = _accountSession.value,
                    consentLedger = current.consentLedger,
                    isOnline = connectivityState.value.isOnline,
                )
            ) {
                is DriveBackupActionOutcome.BackupDeleted -> showNotice(
                    if (isId) "Cadangan cloud di appDataFolder dihapus; data lokal aman." else "Cloud backup deleted from appDataFolder; local data intact.",
                )
                is DriveBackupActionOutcome.NeedsAttention -> showNotice(outcome.message)
                else -> Unit
            }
        }
    }

    fun disconnectGoogleDriveOnly() {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            driveBackupCoordinator.disconnectDriveOnly(markConsentRevoked = true)
            store.updatePreferences { prev ->
                prev.copy(
                    consentGrants = prev.consentGrants + (ConsentScope.GOOGLE_DRIVE_APPDATA.name to false),
                    consentUpdatedAtMs = prev.consentUpdatedAtMs + (ConsentScope.GOOGLE_DRIVE_APPDATA.name to now),
                )
            }
            val isId = _uiState.value.preferences.language == AppLanguage.ID
            showNotice(
                if (isId) {
                    "Google Drive diputus & izin drive.appdata dicabut; data lokal tetap aman."
                } else {
                    "Google Drive disconnected & drive.appdata consent revoked; local data preserved."
                },
            )
        }
    }

    fun refreshStorageSummary() {
        viewModelScope.launch {
            _storageSummary.value = withContext(Dispatchers.IO) {
                StorageCacheSummary(
                    openKnowledgeBytes = openKnowledge.cacheSizeBytes(),
                    adaptivePacksBytes = adaptivePackStore.totalUsedBytes(),
                )
            }
        }
    }

    fun clearOpenKnowledgeCache() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { openKnowledge.clearCache() }
            refreshStorageSummary()
            val isId = _uiState.value.preferences.language == AppLanguage.ID
            showNotice(
                if (isId) "Cache Penjelajah Pengetahuan Terbuka dibersihkan." else "Open Knowledge Explorer cache cleared.",
            )
        }
    }

    fun startOrStepSimulation(simId: String, optionId: String?) {
        val lang = _uiState.value.preferences.language
        val definition = ExpansionCatalog.localizedSimulations(lang).find { it.simulationId == simId } ?: return
        val now = System.currentTimeMillis()
        updateActivity { prev ->
            val existingRec = prev.storedSimulations[simId]
            val currentRun = if (existingRec != null && !existingRec.isCompleted && optionId != null) {
                CrossModuleIntelligenceEngine.toSimulationRunState(existingRec)
            } else {
                GeneralizedSimulationEngine.start(definition).getOrNull() ?: return@updateActivity prev
            }
            val nextRun = if (optionId != null) {
                GeneralizedSimulationEngine.applyDecision(definition, currentRun, optionId, now).getOrNull() ?: currentRun
            } else {
                currentRun
            }
            val stored = CrossModuleIntelligenceEngine.toStoredSimulationRecord(definition, nextRun, now)
            val events = if (stored.isCompleted) {
                listOf(
                    CrossModuleIntelligenceEngine.buildStoredEvent(
                        category = DomainEventCategory.SIMULATION,
                        eventType = "SIMULATION_COMPLETED",
                        sourceModule = "generalized_simulation",
                        summary = definition.title,
                        relatedIds = listOf(simId),
                        nowEpochMs = now,
                    ),
                ) + prev.domainEvents
            } else {
                prev.domainEvents
            }
            prev.copy(
                storedSimulations = prev.storedSimulations + (simId to stored),
                domainEvents = events.take(250),
            )
        }
    }

    fun resetSimulation(simId: String) {
        val lang = _uiState.value.preferences.language
        val definition = ExpansionCatalog.localizedSimulations(lang).find { it.simulationId == simId } ?: return
        val initial = GeneralizedSimulationEngine.start(definition).getOrNull() ?: return
        val stored = CrossModuleIntelligenceEngine.toStoredSimulationRecord(definition, initial)
        updateActivity { prev ->
            prev.copy(storedSimulations = prev.storedSimulations + (simId to stored))
        }
    }

    fun saveSimulationReflection(simId: String, note: String) {
        val clean = note.trim().take(280)
        if (clean.isEmpty()) return
        updateActivity { prev ->
            val rec = prev.storedSimulations[simId] ?: return@updateActivity prev
            prev.copy(
                storedSimulations = prev.storedSimulations + (simId to rec.copy(reflectionNote = clean, updatedAtEpochMs = System.currentTimeMillis())),
            )
        }
    }

    fun setSkillSelfRating(skillId: String, percent: Int) {
        updateActivity { prev ->
            prev.copy(skillSelfRatings = prev.skillSelfRatings + (skillId to percent.coerceIn(0, 100)))
        }
    }

    fun createProject(
        goalTitle: String,
        domainId: String,
        milestoneTitle: String,
        taskTitles: List<String>,
        linkedTopicIds: List<String> = emptyList(),
    ): Boolean {
        val cleanGoal = goalTitle.trim().take(160)
        val cleanTasks = taskTitles.map { it.trim().take(140) }.filter { it.isNotEmpty() }.take(8)
        if (cleanGoal.isEmpty() || cleanTasks.isEmpty()) return false
        val now = System.currentTimeMillis()
        val projectId = "proj_$now"
        val milestoneId = "ms_1"
        val tasks = cleanTasks.mapIndexed { idx, title ->
            StoredProjectTaskRecord(
                taskId = "t_${idx + 1}",
                milestoneId = milestoneId,
                title = title,
                dependsOnTaskIds = if (idx == 0) emptyList() else listOf("t_$idx"),
                requiresExplicitUserConfirmation = true,
            )
        }
        val record = StoredProjectRecord(
            projectId = projectId,
            goalTitle = cleanGoal,
            domainId = domainId,
            linkedTopicIds = linkedTopicIds,
            milestones = listOf(StoredProjectMilestoneRecord(milestoneId, milestoneTitle.ifBlank { cleanGoal })),
            tasks = tasks,
            createdAtEpochMs = now,
            updatedAtEpochMs = now,
        )
        val validation = CrossModuleIntelligenceEngine.toProjectPlan(record).validate()
        if (!validation.isValid) return false
        updateActivity { prev ->
            prev.copy(
                storedProjects = prev.storedProjects + (projectId to record),
                domainEvents = (
                    listOf(
                        CrossModuleIntelligenceEngine.buildStoredEvent(
                            category = DomainEventCategory.PROJECT_ACTION,
                            eventType = "PROJECT_CREATED",
                            sourceModule = "project_action_engine",
                            summary = cleanGoal,
                            relatedIds = listOf(projectId),
                            nowEpochMs = now,
                        ),
                    ) + prev.domainEvents
                    ).take(250),
            )
        }
        return true
    }

    fun updateProjectTaskStatus(projectId: String, taskId: String, newStatus: ProjectTaskStatus, note: String = "") {
        val now = System.currentTimeMillis()
        updateActivity { prev ->
            val proj = prev.storedProjects[projectId] ?: return@updateActivity prev
            val plan = CrossModuleIntelligenceEngine.toProjectPlan(proj)
            val targetTask = plan.tasks.find { it.taskId == taskId } ?: return@updateActivity prev
            if (newStatus == ProjectTaskStatus.IN_PROGRESS && !ProjectActionEngine.canStartTask(targetTask, plan.tasks)) {
                return@updateActivity prev
            }
            val nextTasks = proj.tasks.map { t ->
                if (t.taskId != taskId) t
                else t.copy(
                    statusKey = newStatus.name,
                    outcomeNote = if (newStatus == ProjectTaskStatus.DONE && note.isNotBlank()) note.trim().take(200) else t.outcomeNote,
                    obstacleNote = when (newStatus) {
                        ProjectTaskStatus.BLOCKED -> note.trim().take(200).ifBlank { t.obstacleNote }
                        ProjectTaskStatus.TODO, ProjectTaskStatus.IN_PROGRESS, ProjectTaskStatus.DONE -> ""
                        else -> t.obstacleNote
                    },
                )
            }
            val nextProj = proj.copy(tasks = nextTasks, updatedAtEpochMs = now)
            val events = if (newStatus == ProjectTaskStatus.DONE) {
                (
                    listOf(
                        CrossModuleIntelligenceEngine.buildStoredEvent(
                            category = DomainEventCategory.PROJECT_ACTION,
                            eventType = "TASK_DONE",
                            sourceModule = "project_action_engine",
                            summary = "${proj.goalTitle}: ${targetTask.title}",
                            relatedIds = listOf(projectId, taskId),
                            nowEpochMs = now,
                        ),
                    ) + prev.domainEvents
                    ).take(250)
            } else {
                prev.domainEvents
            }
            prev.copy(storedProjects = prev.storedProjects + (projectId to nextProj), domainEvents = events)
        }
    }

    fun deleteProject(projectId: String) {
        updateActivity { prev -> prev.copy(storedProjects = prev.storedProjects - projectId) }
    }

    fun convertProposalToProject(proposal: KnowledgeToActionProposal) {
        createProject(
            goalTitle = proposal.targetGoalTitle,
            domainId = proposal.domainId,
            milestoneTitle = proposal.sourceLabel,
            taskTitles = proposal.suggestedSteps,
        )
    }

    fun saveVaultNote(
        title: String,
        body: String,
        domainId: String,
        tags: List<String>,
        linkedTopicIds: List<String> = emptyList(),
        linkedCaseId: String? = null,
    ): Boolean {
        val cleanTitle = title.trim().take(120)
        val cleanBody = body.trim().take(2000)
        if (cleanTitle.isEmpty() || cleanBody.isEmpty()) return false
        val now = System.currentTimeMillis()
        val note = VaultNoteRecord(
            id = "vault_$now",
            title = cleanTitle,
            body = cleanBody,
            domainId = domainId,
            tags = tags.map { it.trim().take(32) }.filter { it.isNotEmpty() }.distinct().take(8),
            linkedTopicIds = linkedTopicIds,
            linkedCaseId = linkedCaseId,
            createdAtEpochMs = now,
            updatedAtEpochMs = now,
        )
        updateActivity { prev ->
            prev.copy(vaultNotes = (listOf(note) + prev.vaultNotes).take(300))
        }
        return true
    }

    fun deleteVaultNote(noteId: String) {
        updateActivity { prev -> prev.copy(vaultNotes = prev.vaultNotes.filterNot { it.id == noteId }) }
    }

    fun addCalibrationEntry(
        title: String,
        domainId: String,
        predictionStatement: String,
        confidencePercent: Int,
        reasoning: String,
        assumptions: String,
        expectedOutcome: String,
    ): Result<Unit> {
        val check = DecisionCalibrationEngine.validateNewEntry(title, predictionStatement, confidencePercent)
        if (check.isFailure) return check
        val now = System.currentTimeMillis()
        val entry = DecisionCalibrationEntry(
            id = "cal_$now",
            domainId = domainId,
            title = title.trim().take(120),
            predictionStatement = predictionStatement.trim().take(280),
            confidencePercent = confidencePercent.coerceIn(1, 99),
            reasoning = reasoning.trim().take(400),
            assumptions = assumptions.trim().take(280),
            expectedOutcome = expectedOutcome.trim().take(280),
            createdAtEpochMs = now,
        )
        updateActivity { prev ->
            prev.copy(calibrationEntries = (listOf(entry) + prev.calibrationEntries).take(300))
        }
        return Result.success(Unit)
    }

    fun resolveCalibrationEntry(
        entryId: String,
        status: CalibrationOutcomeStatus,
        actualOutcomeNote: String,
    ) {
        val now = System.currentTimeMillis()
        updateActivity { prev ->
            val next = prev.calibrationEntries.map { entry ->
                if (entry.id != entryId) entry
                else entry.copy(
                    outcomeStatus = status,
                    actualOutcomeNote = actualOutcomeNote.trim().take(280),
                    resolvedAtEpochMs = if (status == CalibrationOutcomeStatus.PENDING) null else now,
                )
            }
            prev.copy(calibrationEntries = next)
        }
    }

    fun createGroupSession(
        title: String,
        domainId: String,
        promptQuestion: String,
        participants: List<String>,
        explicitShareConsentGranted: Boolean,
    ): Boolean {
        val cleanTitle = title.trim().take(120)
        val cleanPrompt = promptQuestion.trim().take(240)
        val cleanParts = participants.map { it.trim().take(32) }.filter { it.isNotEmpty() }.distinct().take(12)
        if (cleanTitle.isEmpty() || cleanPrompt.isEmpty() || cleanParts.isEmpty()) return false
        val now = System.currentTimeMillis()
        val session = GroupLearningSession(
            id = "grp_$now",
            title = cleanTitle,
            domainId = domainId,
            promptQuestion = cleanPrompt,
            participants = cleanParts,
            explicitShareConsentGranted = explicitShareConsentGranted,
            createdAtEpochMs = now,
        )
        updateActivity { prev ->
            prev.copy(groupSessions = (listOf(session) + prev.groupSessions).take(100))
        }
        return true
    }

    fun addGroupParticipantNote(sessionId: String, participant: String, note: String) {
        val clean = note.trim().take(400)
        if (clean.isEmpty()) return
        updateActivity { prev ->
            val next = prev.groupSessions.map { s ->
                if (s.id != sessionId) s
                else s.copy(notesByParticipant = s.notesByParticipant + (participant to clean))
            }
            prev.copy(groupSessions = next)
        }
    }

    fun saveCreatorDraft(
        domainId: String,
        titleId: String,
        titleEn: String,
        summaryId: String,
        summaryEn: String,
        sourceTitle: String,
        sourceUrl: String,
    ): Boolean {
        if (titleId.isBlank() || titleEn.isBlank()) return false
        val now = System.currentTimeMillis()
        val safeUrl = sourceUrl.trim().take(240)
            .takeIf { com.example.core.contracts.isValidSafeHttpsUrl(it) }
            .orEmpty()
        val draft = CreatorPackDraft(
            id = "draft_$now",
            domainId = domainId,
            titleId = titleId.trim().take(120),
            titleEn = titleEn.trim().take(120),
            summaryId = summaryId.trim().take(400),
            summaryEn = summaryEn.trim().take(400),
            sourceTitle = sourceTitle.trim().take(120),
            sourceUrl = safeUrl,
            createdAtEpochMs = now,
            updatedAtEpochMs = now,
        )
        updateActivity { prev ->
            prev.copy(creatorDrafts = (listOf(draft) + prev.creatorDrafts).take(100))
        }
        return true
    }

    fun deleteCreatorDraft(draftId: String) {
        updateActivity { prev -> prev.copy(creatorDrafts = prev.creatorDrafts.filterNot { it.id == draftId }) }
    }

    fun recordIntelligenceBenchmarkSnapshot() {
        val state = _uiState.value
        val snap = CrossModuleIntelligenceEngine.captureBenchmarkSnapshot(
            activity = state.activity,
            retention = state.retentionAnalytics,
            skillResults = state.skillAssessments,
            calibrationSummary = state.calibrationSummary,
        )
        updateActivity { prev ->
            prev.copy(benchmarkSnapshots = (listOf(snap) + prev.benchmarkSnapshots).take(100))
        }
    }
}
