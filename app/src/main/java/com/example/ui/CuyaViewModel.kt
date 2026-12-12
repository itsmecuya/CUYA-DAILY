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
import com.example.data.CuyaCatalogRepository
import com.example.data.CuyaPreferencesStore
import com.example.domain.AdaptiveReviewSessionSpec
import com.example.domain.CURATED_PRACTICAL_EXPERIMENT_SPECS
import com.example.domain.CURATED_PRACTICAL_SCENARIO_SPECS
import com.example.domain.CrossDomainRecommendation
import com.example.domain.ExperimentTransitionOutcome
import com.example.domain.KnowledgeGraphModel
import com.example.identity.GoogleOAuthBoundarySpec
import com.example.intelligence.IntelligenceRouter
import com.example.runtime.LocalPerformanceMonitor
import com.example.updates.AdaptiveUpdateCoordinator
import com.example.updates.LocalPackStore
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
import com.example.model.UserProgressRecord
import kotlinx.coroutines.Dispatchers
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
    val notice: String? = null,
)

class CuyaViewModel(application: Application) : AndroidViewModel(application) {
    val catalog = CuyaCatalogRepository(application)
    val openKnowledge = OpenKnowledgeRepository(application)
    private val store = CuyaPreferencesStore(application)
    private val networkMonitor = NetworkMonitor(application)

    val perfMonitor = LocalPerformanceMonitor()
    val oauthBoundarySpec = GoogleOAuthBoundarySpec(isOAuthClientConfiguredInBuild = false)
    val intelligenceRouter = IntelligenceRouter(providers = emptyList())
    val adaptivePackStore by lazy { LocalPackStore(File(application.filesDir, "adaptive_packs")) }
    val adaptiveUpdateCoordinator by lazy { AdaptiveUpdateCoordinator(store = adaptivePackStore) }
    val expansionRegistry = ExpansionModuleRegistry(
        initialModules = listOf(
            ExpansionModuleDescriptor(
                moduleId = "generalized_simulation",
                titleId = "Mesin Simulasi Multi-Domain",
                titleEn = "Multi-Domain Simulation Engine",
                ownerLayer = CuyaModuleLayer.OPTIONAL_EXPANSION,
                offlineFallbackAvailable = true,
            ),
            ExpansionModuleDescriptor(
                moduleId = "skill_framework",
                titleId = "Kerangka Kompetensi & Asesmen",
                titleEn = "Skill & Assessment Framework",
                ownerLayer = CuyaModuleLayer.OPTIONAL_EXPANSION,
                offlineFallbackAvailable = true,
            ),
            ExpansionModuleDescriptor(
                moduleId = "project_action_engine",
                titleId = "Mesin Proyek & Aksi Nyata",
                titleEn = "Project & Action Engine",
                ownerLayer = CuyaModuleLayer.OPTIONAL_EXPANSION,
                offlineFallbackAvailable = true,
            ),
            ExpansionModuleDescriptor(
                moduleId = "adaptive_remote_updates",
                titleId = "Pembaruan Konten Adaptif",
                titleEn = "Adaptive Content Updates",
                ownerLayer = CuyaModuleLayer.CONTENT_KNOWLEDGE,
                requiresNetwork = true,
                requiresExplicitConsent = true,
                offlineFallbackAvailable = true,
                dependencies = setOf(CuyaModuleLayer.CORE_CONTRACTS, CuyaModuleLayer.DOMAIN),
            ),
        ),
    )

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

    private val _uiState = MutableStateFlow(CuyaUiState())
    val uiState: StateFlow<CuyaUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val preloadStartMs = System.currentTimeMillis()
            withContext(Dispatchers.IO) {
                catalog.preloadAll()
            }
            perfMonitor.record("catalog_preload", System.currentTimeMillis() - preloadStartMs, budgetMs = 500L)
            combine(store.preferencesFlow, store.activityFlow) { prefs, act ->
                buildUiState(prefs, act, _uiState.value.notice)
            }
                .flowOn(Dispatchers.Default)
                .collect { state ->
                    _uiState.value = state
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
            notice = notice,
        )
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

    fun setOnlineExplorerEnabled(enabled: Boolean) = updatePrefs { it.copy(onlineExplorerEnabled = enabled) }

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
}
