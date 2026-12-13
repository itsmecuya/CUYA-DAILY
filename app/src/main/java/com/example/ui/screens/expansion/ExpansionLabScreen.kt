package com.example.ui.screens.expansion

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.connectivity.ConnectivityState
import com.example.core.architecture.ExpansionModuleRegistry
import com.example.core.contracts.FeatureConfigEntry
import com.example.expansion.ExpansionLabId
import com.example.expansion.KnowledgeToActionProposal
import com.example.identity.AccountSessionState
import com.example.identity.ConsentScope
import com.example.identity.GoogleOAuthBoundarySpec
import com.example.intelligence.AiProviderDescriptor
import com.example.intelligence.AiRouterDiagnosticEntry
import com.example.intelligence.IntelligenceProviderCatalog
import com.example.intelligence.IntelligenceTaskKind
import com.example.intelligence.ReasoningResponse
import com.example.knowledge.OpenKnowledgeRepository
import com.example.model.AppLanguage
import com.example.model.CalibrationOutcomeStatus
import com.example.model.LessonStage
import com.example.projects.ProjectTaskStatus
import com.example.runtime.LocalPerformanceMonitor
import com.example.simulation.SimulationDomainType
import com.example.sync.CloudSyncOperationReport
import com.example.sync.DriveBackupFileMetadata
import com.example.sync.DriveBackupUiState
import com.example.ui.CuyaUiState
import com.example.ui.StorageCacheSummary
import com.example.updates.AdaptiveManifestPreview
import com.example.updates.AppReleaseDiscoveryReport
import com.example.updates.InstalledPackRecord
import com.example.updates.UpdateCycleReport

@Composable
fun ExpansionLabScreen(
    labId: ExpansionLabId,
    state: CuyaUiState,
    viewModelCatalog: com.example.data.CuyaCatalogRepository,
    openKnowledgeRepository: OpenKnowledgeRepository,
    connectivity: ConnectivityState,
    registry: ExpansionModuleRegistry,
    perfMonitor: LocalPerformanceMonitor,
    oauthBoundarySpec: GoogleOAuthBoundarySpec,
    mentorResponse: ReasoningResponse?,
    remoteUpdateReport: UpdateCycleReport?,
    isUpdateSyncing: Boolean,
    installedPacks: Map<String, InstalledPackRecord>,
    activeConfigs: List<FeatureConfigEntry>,
    onBack: () -> Unit,
    onOpenLab: (ExpansionLabId) -> Unit,
    onOpenLesson: (String, LessonStage) -> Unit,
    onOpenKnowledgeMap: (String?, String?) -> Unit,
    onOpenSettings: () -> Unit,
    onAskMentor: (String) -> Unit,
    onStepSimulation: (String, String?) -> Unit,
    onResetSimulation: (String) -> Unit,
    onSaveSimulationReflection: (String, String) -> Unit,
    onSetSkillSelfRating: (String, Int) -> Unit,
    onCreateProject: (String, String, String, List<String>) -> Boolean,
    onUpdateProjectTaskStatus: (String, String, ProjectTaskStatus, String) -> Unit,
    onDeleteProject: (String) -> Unit,
    onSaveVaultNote: (String, String, String, List<String>, String?) -> Boolean,
    onDeleteVaultNote: (String) -> Unit,
    onAddCalibrationEntry: (String, String, String, Int, String, String, String) -> Result<Unit>,
    onResolveCalibrationEntry: (String, CalibrationOutcomeStatus, String) -> Unit,
    onCreateGroupSession: (String, String, String, List<String>, Boolean) -> Boolean,
    onAddGroupNote: (String, String, String) -> Unit,
    onSaveCreatorDraft: (String, String, String, String, String, String, String) -> Boolean,
    onDeleteCreatorDraft: (String) -> Unit,
    onRecordBenchmark: () -> Unit,
    onConfirmProposalToProject: (KnowledgeToActionProposal) -> Unit,
    onSetCalmMode: (Boolean) -> Unit,
    onSetHighContrast: (Boolean) -> Unit,
    onSetGuidedFocus: (Boolean) -> Unit,
    onSetFontScale: (Float) -> Unit,
    onSetConsentScope: (ConsentScope, Boolean) -> Unit,
    onToggleModuleEnabled: (String) -> Unit,
    onSetEndpointUrl: (String) -> Unit,
    onSetAllowMetered: (Boolean) -> Unit,
    onSetFrequencyMode: (String) -> Unit,
    onSyncUpdates: () -> Unit,
    onRollbackPack: (String) -> Unit,
    onRemovePack: (String) -> Unit,
    onShowNotice: (String) -> Unit,
    accountSession: AccountSessionState = AccountSessionState(),
    providerDescriptors: List<AiProviderDescriptor> = IntelligenceProviderCatalog.defaults(),
    studioResponses: Map<ExpansionLabId, ReasoningResponse> = emptyMap(),
    aiRouterDiagnostics: List<AiRouterDiagnosticEntry> = emptyList(),
    cloudSyncReport: CloudSyncOperationReport? = null,
    driveBackupState: DriveBackupUiState = DriveBackupUiState(),
    onDispatchStudioIntelligence: (ExpansionLabId, IntelligenceTaskKind, String) -> Unit = { _, _, _ -> },
    onSaveBriefToVault: (ReasoningResponse, String) -> Unit = { _, _ -> },
    onSignInGoogle: (Context?) -> Unit = {},
    onDisconnectGoogle: () -> Unit = {},
    onTriggerCloudSync: () -> Unit = {},
    onAuthorizeDrive: (Context?) -> Unit = {},
    onRefreshDriveBackups: () -> Unit = {},
    onBackupToDriveNow: () -> Unit = {},
    onPrepareDriveRestore: (DriveBackupFileMetadata?) -> Unit = {},
    onConfirmDriveRestore: () -> Unit = {},
    onDismissDriveRestore: () -> Unit = {},
    onDeleteDriveBackup: (String) -> Unit = {},
    onDisconnectDrive: () -> Unit = {},
    onSelectAiProvider: (String) -> Unit = {},
    onConfigureExternalAi: (String, String) -> Unit = { _, _ -> },
    onSaveProviderToken: (String, String) -> Unit = { _, _ -> },
    onRevokeProviderToken: (String) -> Unit = {},
    onTestAiProviderConnection: (String) -> Unit = {},
    manifestPreview: AdaptiveManifestPreview? = null,
    storageSummary: StorageCacheSummary = StorageCacheSummary(),
    onInspectUpdates: () -> Unit = onSyncUpdates,
    onConfirmManifestDownload: (Set<String>?) -> Unit = { onSyncUpdates() },
    onDismissManifestPreview: () -> Unit = {},
    onPauseUpdateDownload: () -> Unit = {},
    onCancelUpdateDownload: () -> Unit = {},
    onClearOpenKnowledgeCache: () -> Unit = {},
    onClearAdaptivePackStorage: () -> Unit = {},
    appReleaseReport: AppReleaseDiscoveryReport? = null,
    isAppReleaseChecking: Boolean = false,
    onCheckAppRelease: () -> Unit = {},
    onAcknowledgeAppUpgrade: () -> Unit = {},
) {
    BackHandler { onBack() }

    val lang = state.preferences.language
    val isId = lang == AppLanguage.ID

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        LabScaffoldHeader(
            title = labId.title(lang),
            subtitle = labId.subtitle(lang),
            backCd = state.strings.backCd,
            badgeLabel = "#${labId.numberLabel}",
            onBack = onBack,
        )

        StudioVisualBlueprintCard(
            labId = labId,
            state = state,
            isId = isId,
        )

        val isModulePaused = labId != ExpansionLabId.MODULAR_ECOSYSTEM &&
            labId.moduleId in state.preferences.disabledModuleIds
        if (isModulePaused) {
            LabCard(tinted = true) {
                Text(
                    text = if (isId) "Modul Ini Sedang Dijeda" else "This Module Is Currently Paused",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                )
                Text(
                    text = if (isId) {
                        "Anda menjeda modul ini di Registri Modul Ekspansi (#20). Aktifkan kembali untuk menggunakannya."
                    } else {
                        "You paused this module in the Modular Ecosystem Registry (#20). Resume it below to use this studio."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                    onClick = { onToggleModuleEnabled(labId.moduleId) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) {
                    Text(if (isId) "Aktifkan Kembali Modul" else "Resume Module")
                }
            }
            Spacer(Modifier.height(14.dp))
            return@Column
        }

        when (labId) {
            ExpansionLabId.EXPERT_COUNCIL -> ExpertCouncilLab(
                state = state,
                catalog = viewModelCatalog,
                studioResponse = studioResponses[ExpansionLabId.EXPERT_COUNCIL],
                onAskSynthesisVault = { t, b, d, tags -> onSaveVaultNote(t, b, d, tags, null) },
                onDispatchIntelligence = { query ->
                    onDispatchStudioIntelligence(ExpansionLabId.EXPERT_COUNCIL, IntelligenceTaskKind.CROSS_DOMAIN_SYNTHESIS, query)
                },
                onSaveBriefToVault = onSaveBriefToVault,
                onOpenLab = onOpenLab,
                onShowNotice = onShowNotice,
            )
            ExpansionLabId.LIFE_SIMULATOR -> LifeSimulatorLab(
                state = state,
                onStepSimulation = onStepSimulation,
                onResetSimulation = onResetSimulation,
                onSaveReflection = onSaveSimulationReflection,
                onShowNotice = onShowNotice,
            )
            ExpansionLabId.CRISIS_RESILIENCE_SIMULATOR -> LifeSimulatorLab(
                state = state,
                initialDomainFilter = SimulationDomainType.CRISIS_EDUCATION,
                onStepSimulation = onStepSimulation,
                onResetSimulation = onResetSimulation,
                onSaveReflection = onSaveSimulationReflection,
                onShowNotice = onShowNotice,
            )
            ExpansionLabId.SCIENTIFIC_METHOD_EXPERIMENT_LAB -> LifeSimulatorLab(
                state = state,
                initialDomainFilter = SimulationDomainType.SCIENTIFIC_EXPERIMENT,
                onStepSimulation = onStepSimulation,
                onResetSimulation = onResetSimulation,
                onSaveReflection = onSaveSimulationReflection,
                onShowNotice = onShowNotice,
            )
            ExpansionLabId.SYSTEMS_THINKING_FORESIGHT -> LifeSimulatorLab(
                state = state,
                initialDomainFilter = SimulationDomainType.SYSTEMS_THINKING,
                onStepSimulation = onStepSimulation,
                onResetSimulation = onResetSimulation,
                onSaveReflection = onSaveSimulationReflection,
                onShowNotice = onShowNotice,
            )
            ExpansionLabId.PERSONAL_MENTOR -> PersonalMentorLab(
                state = state,
                mentorResponse = mentorResponse ?: studioResponses[ExpansionLabId.PERSONAL_MENTOR],
                onAskMentor = onAskMentor,
                onSaveBriefToVault = onSaveBriefToVault,
                onOpenLab = onOpenLab,
            )
            ExpansionLabId.KNOWLEDGE_UNIVERSE -> KnowledgeUniverseLab(
                state = state,
                onOpenKnowledgeMap = onOpenKnowledgeMap,
                onOpenLesson = onOpenLesson,
            )
            ExpansionLabId.REAL_WORLD_CASE_LIBRARY -> RealWorldCaseLibraryLab(
                state = state,
                onCreateProjectFromCase = { goal, dom, ms, tasks -> onCreateProject(goal, dom, ms, tasks) },
                onSaveVaultNote = { t, b, d, tags, caseId -> onSaveVaultNote(t, b, d, tags, caseId) },
                onShowNotice = onShowNotice,
            )
            ExpansionLabId.DEBATE_ARENA -> DebateArenaLab(
                state = state,
                studioResponse = studioResponses[ExpansionLabId.DEBATE_ARENA],
                onDispatchIntelligence = { query ->
                    onDispatchStudioIntelligence(ExpansionLabId.DEBATE_ARENA, IntelligenceTaskKind.EVIDENCE_CHECK, query)
                },
                onSaveBriefToVault = onSaveBriefToVault,
                onSaveVaultNote = { t, b, d, tags -> onSaveVaultNote(t, b, d, tags, null) },
                onShowNotice = onShowNotice,
            )
            ExpansionLabId.WORLD_INTELLIGENCE -> WorldIntelligenceLab(
                state = state,
                onSaveVaultNote = { t, b, d, tags -> onSaveVaultNote(t, b, d, tags, null) },
                onShowNotice = onShowNotice,
            )
            ExpansionLabId.MULTI_PERSPECTIVE_REASONING -> MultiPerspectiveReasoningLab(
                state = state,
                catalog = viewModelCatalog,
                studioResponse = studioResponses[ExpansionLabId.MULTI_PERSPECTIVE_REASONING],
                onDispatchIntelligence = { query ->
                    onDispatchStudioIntelligence(ExpansionLabId.MULTI_PERSPECTIVE_REASONING, IntelligenceTaskKind.CROSS_DOMAIN_SYNTHESIS, query)
                },
                onSaveBriefToVault = onSaveBriefToVault,
                onSaveVaultNote = { t, b, d, tags -> onSaveVaultNote(t, b, d, tags, null) },
                onShowNotice = onShowNotice,
            )
            ExpansionLabId.DECISION_INTELLIGENCE -> DecisionIntelligenceLab(
                state = state,
                studioResponse = studioResponses[ExpansionLabId.DECISION_INTELLIGENCE],
                onDispatchIntelligence = { query ->
                    onDispatchStudioIntelligence(ExpansionLabId.DECISION_INTELLIGENCE, IntelligenceTaskKind.DECISION_TRADEOFF_ASSIST, query)
                },
                onSaveBriefToVault = onSaveBriefToVault,
            )
            ExpansionLabId.FINANCIAL_INTELLIGENCE -> FinancialIntelligenceLab(state)
            ExpansionLabId.COMMUNICATION_NEGOTIATION_LAB -> NegotiationAndCommunicationLab(
                state = state,
                onSaveVaultNote = { t, b, d, tags -> onSaveVaultNote(t, b, d, tags, null) },
                onShowNotice = onShowNotice,
            )
            ExpansionLabId.DECISION_CALIBRATION_JOURNAL -> DecisionCalibrationJournalLab(
                state = state,
                onAddEntry = onAddCalibrationEntry,
                onResolveEntry = onResolveCalibrationEntry,
                onShowNotice = onShowNotice,
            )
            ExpansionLabId.SKILL_FORGE,
            ExpansionLabId.BENCHMARK_SELF_ASSESSMENT -> SkillForgeLab(
                state = state,
                isBenchmarkAuditMode = (labId == ExpansionLabId.BENCHMARK_SELF_ASSESSMENT),
                onSetSelfRating = onSetSkillSelfRating,
            )
            ExpansionLabId.RESEARCH_FACT_CHECK -> ResearchAndFactCheckLab(
                state = state,
                openKnowledgeRepository = openKnowledgeRepository,
                connectivity = connectivity,
                studioResponse = studioResponses[ExpansionLabId.RESEARCH_FACT_CHECK],
                onDispatchIntelligence = { query ->
                    onDispatchStudioIntelligence(ExpansionLabId.RESEARCH_FACT_CHECK, IntelligenceTaskKind.EVIDENCE_CHECK, query)
                },
                onSaveBriefToVault = onSaveBriefToVault,
            )
            ExpansionLabId.PROJECT_EXECUTION_STUDIO -> ProjectExecutionStudioLab(
                state = state,
                onCreateProject = onCreateProject,
                onUpdateTaskStatus = onUpdateProjectTaskStatus,
                onDeleteProject = onDeleteProject,
                onShowNotice = onShowNotice,
            )
            ExpansionLabId.CAREER_FUTURE_SKILLS -> CareerAndCulturalAndMediaLabs(
                state = state,
                labKind = "CAREER",
                onSetSkillSelfRating = onSetSkillSelfRating,
                onCreateProject = onCreateProject,
                onSaveVaultNote = { t, b, d, tags -> onSaveVaultNote(t, b, d, tags, null) },
                onShowNotice = onShowNotice,
            )
            ExpansionLabId.LANGUAGE_CULTURAL_INTELLIGENCE -> CareerAndCulturalAndMediaLabs(
                state = state,
                labKind = "CULTURAL",
                onSetSkillSelfRating = onSetSkillSelfRating,
                onCreateProject = onCreateProject,
                onSaveVaultNote = { t, b, d, tags -> onSaveVaultNote(t, b, d, tags, null) },
                onShowNotice = onShowNotice,
            )
            ExpansionLabId.MEDIA_LITERACY_DEEPFAKE_VERIFICATION -> CareerAndCulturalAndMediaLabs(
                state = state,
                labKind = "MEDIA",
                onSetSkillSelfRating = onSetSkillSelfRating,
                onCreateProject = onCreateProject,
                onSaveVaultNote = { t, b, d, tags -> onSaveVaultNote(t, b, d, tags, null) },
                onShowNotice = onShowNotice,
            )
            ExpansionLabId.CREATIVE_STUDIO -> CreativeStudioLab(
                state = state,
                studioResponse = studioResponses[ExpansionLabId.CREATIVE_STUDIO],
                onDispatchIntelligence = { query ->
                    onDispatchStudioIntelligence(ExpansionLabId.CREATIVE_STUDIO, IntelligenceTaskKind.CROSS_DOMAIN_SYNTHESIS, query)
                },
                onSaveBriefToVault = onSaveBriefToVault,
                onSaveVaultNote = { t, b, d, tags -> onSaveVaultNote(t, b, d, tags, null) },
                onShowNotice = onShowNotice,
            )
            ExpansionLabId.PERSONAL_LIFE_DASHBOARD -> PersonalLifeDashboardAndAdaptiveLab(
                state = state,
                isAdaptiveModeView = false,
                onSetCalmMode = onSetCalmMode,
                onOpenLab = onOpenLab,
            )
            ExpansionLabId.ADAPTIVE_EXPERIENCE_ENGINE -> PersonalLifeDashboardAndAdaptiveLab(
                state = state,
                isAdaptiveModeView = true,
                onSetCalmMode = onSetCalmMode,
                onOpenLab = onOpenLab,
            )
            ExpansionLabId.PERSONAL_KNOWLEDGE_VAULT -> PersonalKnowledgeVaultLab(
                state = state,
                onSaveNote = { t, b, d, tags -> onSaveVaultNote(t, b, d, tags, null) },
                onDeleteNote = onDeleteVaultNote,
                onShowNotice = onShowNotice,
            )
            ExpansionLabId.OFFLINE_KNOWLEDGE_LIBRARY -> OfflineLibraryAndLifeArchitectAndFamilyLabs(
                state = state,
                mode = "OFFLINE_LIB",
                onCreateProject = onCreateProject,
                onCreateGroupSession = onCreateGroupSession,
                onAddGroupNote = onAddGroupNote,
                onSaveVaultNote = { t, b, d, tags -> onSaveVaultNote(t, b, d, tags, null) },
                onOpenLab = onOpenLab,
                onShowNotice = onShowNotice,
            )
            ExpansionLabId.LIFE_ARCHITECT -> OfflineLibraryAndLifeArchitectAndFamilyLabs(
                state = state,
                mode = "LIFE_ARCHITECT",
                onCreateProject = onCreateProject,
                onCreateGroupSession = onCreateGroupSession,
                onAddGroupNote = onAddGroupNote,
                onSaveVaultNote = { t, b, d, tags -> onSaveVaultNote(t, b, d, tags, null) },
                onOpenLab = onOpenLab,
                onShowNotice = onShowNotice,
            )
            ExpansionLabId.FAMILY_GROUP_LEARNING -> OfflineLibraryAndLifeArchitectAndFamilyLabs(
                state = state,
                mode = "FAMILY",
                onCreateProject = onCreateProject,
                onCreateGroupSession = onCreateGroupSession,
                onAddGroupNote = onAddGroupNote,
                onSaveVaultNote = { t, b, d, tags -> onSaveVaultNote(t, b, d, tags, null) },
                onOpenLab = onOpenLab,
                onShowNotice = onShowNotice,
            )
            ExpansionLabId.ACCESSIBILITY_INCLUSIVE_LEARNING -> AccessibilityInclusiveLab(
                state = state,
                onSetCalmMode = onSetCalmMode,
                onSetHighContrast = onSetHighContrast,
                onSetGuidedFocus = onSetGuidedFocus,
                onSetFontScale = onSetFontScale,
            )
            ExpansionLabId.TRUST_AI_GOVERNANCE -> TrustAndAiGovernanceLab(
                state = state,
                oauthBoundarySpec = oauthBoundarySpec,
                connectivity = connectivity,
                onSetConsentScope = onSetConsentScope,
                accountSession = accountSession,
                providerDescriptors = providerDescriptors,
                cloudSyncReport = cloudSyncReport,
                driveBackupState = driveBackupState,
                aiRouterDiagnostics = aiRouterDiagnostics,
                onSignInGoogle = onSignInGoogle,
                onDisconnectGoogle = onDisconnectGoogle,
                onTriggerCloudSync = onTriggerCloudSync,
                onAuthorizeDrive = onAuthorizeDrive,
                onRefreshDriveBackups = onRefreshDriveBackups,
                onBackupToDriveNow = onBackupToDriveNow,
                onPrepareDriveRestore = onPrepareDriveRestore,
                onConfirmDriveRestore = onConfirmDriveRestore,
                onDismissDriveRestore = onDismissDriveRestore,
                onDeleteDriveBackup = onDeleteDriveBackup,
                onDisconnectDrive = onDisconnectDrive,
                onSelectAiProvider = onSelectAiProvider,
                onConfigureExternalAi = onConfigureExternalAi,
                onSaveProviderToken = onSaveProviderToken,
                onRevokeProviderToken = onRevokeProviderToken,
                onTestAiProviderConnection = onTestAiProviderConnection,
            )
            ExpansionLabId.MODULAR_ECOSYSTEM -> ModularEcosystemLab(
                state = state,
                registry = registry,
                perfMonitor = perfMonitor,
                connectivity = connectivity,
                onToggleModuleEnabled = onToggleModuleEnabled,
            )
            ExpansionLabId.DATA_OWNERSHIP_ARCHIVE -> {
                RemoteUpdatesControlCard(
                    state = state,
                    connectivity = connectivity,
                    remoteUpdateReport = remoteUpdateReport,
                    isUpdateSyncing = isUpdateSyncing,
                    installedPacks = installedPacks,
                    activeConfigs = activeConfigs,
                    onSetEndpointUrl = onSetEndpointUrl,
                    onSetAllowMetered = onSetAllowMetered,
                    onSetFrequencyMode = onSetFrequencyMode,
                    onSetRemoteUpdateConsent = { granted -> onSetConsentScope(ConsentScope.REMOTE_CONTENT_UPDATES, granted) },
                    onSyncUpdates = onSyncUpdates,
                    onRollbackPack = onRollbackPack,
                    onRemovePack = onRemovePack,
                    manifestPreview = manifestPreview,
                    storageSummary = storageSummary,
                    onInspectUpdates = onInspectUpdates,
                    onConfirmManifestDownload = onConfirmManifestDownload,
                    onDismissManifestPreview = onDismissManifestPreview,
                    onPauseUpdateDownload = onPauseUpdateDownload,
                    onCancelUpdateDownload = onCancelUpdateDownload,
                    onClearOpenKnowledgeCache = onClearOpenKnowledgeCache,
                    onClearAdaptivePackStorage = onClearAdaptivePackStorage,
                    appReleaseReport = appReleaseReport,
                    isAppReleaseChecking = isAppReleaseChecking,
                    onCheckAppRelease = onCheckAppRelease,
                    onAcknowledgeAppUpgrade = onAcknowledgeAppUpgrade,
                    onShowNotice = onShowNotice,
                )
                LabCard {
                    Text(if (isId) "Arsip Cadangan & Ekspor Lengkap" else "Full Archive Backup & Restore", style = MaterialTheme.typography.titleSmall)
                    Button(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                        Text(if (isId) "Buka Cadangan SAF & Ekspor CSV di Pengaturan" else "Open SAF Backup & CSV Export in Settings")
                    }
                }
            }
            ExpansionLabId.KNOWLEDGE_CREATOR_PUBLISHING_STUDIO,
            ExpansionLabId.LONG_TERM_PERSONAL_INTELLIGENCE,
            ExpansionLabId.REAL_WORLD_OPPORTUNITY_RADAR,
            ExpansionLabId.KNOWLEDGE_TO_ACTION_AUTOMATION,
            ExpansionLabId.INTELLIGENCE_BENCHMARK_OVER_TIME -> CreatorStudioAndCrossModuleLabs(
                state = state,
                labId = labId,
                onSaveCreatorDraft = onSaveCreatorDraft,
                onDeleteCreatorDraft = onDeleteCreatorDraft,
                onRecordBenchmark = onRecordBenchmark,
                onConfirmProposalToProject = onConfirmProposalToProject,
                onCreateProject = onCreateProject,
                onOpenLab = onOpenLab,
                onShowNotice = onShowNotice,
            )
        }

        Spacer(Modifier.height(14.dp))
    }
}
