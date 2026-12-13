package com.example.i18n

import com.example.model.AchievementId
import com.example.model.AppLanguage
import com.example.model.GrowthPillar

data class ExperienceStrings(
    val greetingMorning: String,
    val greetingAfternoon: String,
    val greetingEvening: String,
    val greetingPersonalFormat: String,
    val heroDailyTargetFormat: String,
    val streakSectionTitle: String,
    val streakDaysFormat: String,
    val streakZeroTitle: String,
    val streakActiveToday: String,
    val streakReadyToday: String,
    val streakBestFormat: String,
    val dailyInsightTitle: String,
    val dailyInsightAction: String,
    val homeAchievementsTitle: String,
    val homeAchievementsUnlockedFormat: String,
    val learnFeaturedHeader: String,
    val learnPillarsHeader: String,
    val learnAllLessonsHeader: String,
    val learnInProgressBadge: String,
    val lessonFlowBanner: String,
    val lessonInteractiveCheckReveal: String,
    val lessonInteractiveCheckHide: String,
    val lessonDiagramStepPrefix: String,
    val decisionLabBriefTitle: String,
    val decisionLabYourChoiceBadge: String,
    val decisionLabExplorePrompt: String,
    val decisionLabNotRightOrWrongNote: String,
    val celebrationLessonTitle: String,
    val celebrationLessonSubtitle: String,
    val celebrationQuizTitle: String,
    val celebrationQuizSubtitle: String,
    val celebrationDismiss: String,
    val challengeQuestTitle: String,
    val challengeQuestEmptyTitle: String,
    val challengeQuestAction: String,
    val challengeBadgesHeader: String,
    val progressStreakLabel: String,
    val progressWeeklyChartTitle: String,
    val progressWeeklyChartSubtitle: String,
    val progressWeeklyChartEmpty: String,
    val progressRankFormat: String,
    val progressActivitiesCountFormat: String,
    val profileLearnerNameLabel: String,
    val profileLearnerNamePlaceholder: String,
    val profileLearnerNameSave: String,
    val profileDailyGoalTitle: String,
    val profileDailyGoalOptionFormat: String,
    val profileStreakStatLabel: String,
    val profileQuizStatLabel: String,
    val profileDefaultLearnerName: String,
    val badgeFirstSparkTitle: String,
    val badgeFirstSparkDesc: String,
    val badgeQuizSharpTitle: String,
    val badgeQuizSharpDesc: String,
    val badgeDecisionExplorerTitle: String,
    val badgeDecisionExplorerDesc: String,
    val badgeStreakRhythmTitle: String,
    val badgeStreakRhythmDesc: String,
    val badgeCrossPillarTitle: String,
    val badgeCrossPillarDesc: String,
    val badgeCoreMasterTitle: String,
    val badgeCoreMasterDesc: String,
    val badgeUnlockedLabel: String,
    val rankStarter: String,
    val rankExplorer: String,
    val rankBuilder: String,
    val rankThinker: String,
    val rankMaster: String,
    val onboardingNamePrompt: String,
    val onboardingGoalPrompt: String,
    val platformPositioningBadge: String,
    val supportingTagline: String,
    val platformIdentityMotto: String,
    val pillarDiscoverTitle: String,
    val pillarDiscoverDesc: String,
    val pillarThinkTitle: String,
    val pillarThinkDesc: String,
    val pillarDecideTitle: String,
    val pillarDecideDesc: String,
    val pillarDoTitle: String,
    val pillarDoDesc: String,
    val pillarGrowTitle: String,
    val pillarGrowDesc: String,
    val homePillarsTitle: String,
    val homePillarsSubtitle: String,
    val homeMissionModesTitle: String,
    val homeTodayCountFormat: String,
    val homeVisualDiscoveryTitle: String,
    val homeVisualDiscoveryTapReveal: String,
    val homeVisualDiscoveryHide: String,
    val homeVisualDiscoveryTakeawayLabel: String,
    val exploreAreasSubtitle: String,
    val exploreFormatMapBadge: String,
    val exploreFormatCompareBadge: String,
    val exploreFormatExperimentBadge: String,
    val exploreComparisonHeader: String,
    val exploreTryExperimentTitle: String,
    val challengeFocusAll: String,
    val challengeFocusThink: String,
    val challengeFocusDecide: String,
    val challengeFocusDo: String,
    val challengeThinkLabHeader: String,
    val challengeThinkLabSubtitle: String,
    val challengeMicroExpHeader: String,
    val challengeMicroExpSubtitle: String,
    val thinkCheckRevealAction: String,
    val thinkCheckHideAction: String,
    val thinkIdealInsightLabel: String,
    val thinkMarkDoneAction: String,
    val thinkCompletedLabel: String,
    val thinkFeynmanPlaceholder: String,
    val experimentStepsHeader: String,
    val experimentNotePlaceholder: String,
    val experimentMarkTriedAction: String,
    val experimentTriedBadge: String,
    val decisionLabStepMapLabel: String,
    val decisionLabPathsHeader: String,
    val decisionLabReasoningTitle: String,
    val decisionLabReasoningSubtitle: String,
    val decisionLabReasoningPlaceholder: String,
    val decisionLabTagSpeed: String,
    val decisionLabTagTrust: String,
    val decisionLabTagEvidence: String,
    val decisionLabTagSafety: String,
    val decisionLabBiasRadarTitle: String,
    val decisionLabOpenReflectionAction: String,
    val progressHeatmapTitle: String,
    val progressHeatmapSubtitle: String,
    val progressHeatmapLess: String,
    val progressHeatmapMore: String,
    val progressExperimentsCountLabel: String,
    val progressThinkCountLabel: String,
    val progressTimelineGrowthExperiment: String,
    val progressTimelineGrowthThink: String,
    val profileGrowthIdentityHeader: String,
    val bookmarksSubtitle: String,
    val homeContinueTitle: String,
    val homeQuickReflectTitle: String,
    val homeQuickReflectSubtitle: String,
    val homeQuickReflectSavedBadge: String,
    val exploreRecommendedHeader: String,
    val exploreRecommendedSubtitle: String,
    val exploreDeckCounterFormat: String,
    val decisionLabCompareTitle: String,
    val decisionLabCompareSubtitle: String,
    val decisionLabCheckpointSaved: String,
    val decisionLabAdvisoryDisclaimer: String,
    val progressPillarsTitle: String,
    val progressPillarsSubtitle: String,
    val progressReflectionsTitle: String,
    val progressReflectionsEmpty: String,
    val progressInsightStrongestFormat: String,
    val progressInsightActiveDaysFormat: String,
    val progressInsightEmpty: String,
    val profileFocusAreasTitle: String,
    val profileFocusAreasSubtitle: String,
    val settingsAppInfoSection: String,
    val settingsAppVersionLabel: String,
    val homePrimaryFocusEyebrow: String,
    val homePrimaryResumeEyebrow: String,
    val homePrimaryReviewEyebrow: String,
    val homePrimaryReasonPrefix: String,
    val homePrimaryCtaLearn: String,
    val homePrimaryCtaQuiz: String,
    val homePrimaryCtaDecision: String,
    val homePrimaryCtaReflect: String,
    val homePrimaryCtaReview: String,
    val homeSecondaryTitle: String,
    val homeSecondaryCrossAreaReason: String,
    val homeSecondaryCrossAreaFocusReason: String,
    val homeSecondaryCrossAreaReviewReason: String,
    val homeLoopQuickTitle: String,
    val homeLoopPendingFormat: String,
    val homeLoopAllDoneLabel: String,
    val homeLoopCatalogCountFormat: String,
    val homeTertiaryTitle: String,
    val homeTertiaryViewDetails: String,
    val homeTertiaryStreakLabel: String,
    val homeTertiaryTopicsLabel: String,
    val homeTertiaryBadgesLabel: String,
    val homeInsightDataInsufficient: String,
    val homeInsightDataLow: String,
    val homeInsightDataGood: String,
    val homeDiscoverySectionTitle: String,
    val homeDiscoveryMoreTitle: String,
    val homeDiscoveryMoreSubtitleFormat: String,
    val homeDiscoveryViewAchievements: String,
    val homeEmptyTitle: String,
    val homeEmptySubtitle: String,
    val lessonLearningObjectiveLabel: String,
    val lessonWhyItMattersLabel: String,
    val lessonMisconceptionLabel: String,
    val lessonThinkLabBridgeTitle: String,
    val lessonThinkLabBridgeSubtitle: String,
    val lessonDoExperimentNextHint: String,
    val lessonDecisionOutcomeTitle: String,
    val lessonReflectSummaryReady: String,
    val retention: RetentionExperienceStrings,
    val crossDomain: CrossDomainExperienceStrings,
    val practical: PracticalApplicationStrings,
) {
    val reviewSessionTitle: String get() = retention.reviewSessionTitle
    val reviewStepRetrievalBadge: String get() = retention.reviewStepRetrievalBadge
    val reviewStepMisconceptionBadge: String get() = retention.reviewStepMisconceptionBadge
    val reviewStepScenarioBadge: String get() = retention.reviewStepScenarioBadge
    val reviewStepConfidenceBadge: String get() = retention.reviewStepConfidenceBadge
    val reviewRetrievalTitle: String get() = retention.reviewRetrievalTitle
    val reviewRetrievalInputPlaceholder: String get() = retention.reviewRetrievalInputPlaceholder
    val reviewRetrievalRevealAction: String get() = retention.reviewRetrievalRevealAction
    val reviewRetrievalTakeawaysHeader: String get() = retention.reviewRetrievalTakeawaysHeader
    val reviewRetrievalPriorReflectionHeader: String get() = retention.reviewRetrievalPriorReflectionHeader
    val reviewRetrievalConfirmPrompt: String get() = retention.reviewRetrievalConfirmPrompt
    val reviewRetrievalPassOption: String get() = retention.reviewRetrievalPassOption
    val reviewRetrievalMissOption: String get() = retention.reviewRetrievalMissOption
    val reviewMisconceptionTitle: String get() = retention.reviewMisconceptionTitle
    val reviewMisconceptionCorrectLabel: String get() = retention.reviewMisconceptionCorrectLabel
    val reviewMisconceptionTrapLabel: String get() = retention.reviewMisconceptionTrapLabel
    val reviewMisconceptionCheckAction: String get() = retention.reviewMisconceptionCheckAction
    val reviewMisconceptionPitfallPrefix: String get() = retention.reviewMisconceptionPitfallPrefix
    val reviewScenarioTitle: String get() = retention.reviewScenarioTitle
    val reviewScenarioOpenPromptHint: String get() = retention.reviewScenarioOpenPromptHint
    val reviewScenarioOpenPlaceholder: String get() = retention.reviewScenarioOpenPlaceholder
    val reviewScenarioRevealAction: String get() = retention.reviewScenarioRevealAction
    val reviewScenarioInsightHeader: String get() = retention.reviewScenarioInsightHeader
    val reviewScenarioConfirmPrompt: String get() = retention.reviewScenarioConfirmPrompt
    val reviewScenarioAppliedPass: String get() = retention.reviewScenarioAppliedPass
    val reviewScenarioAppliedNeedExample: String get() = retention.reviewScenarioAppliedNeedExample
    val reviewConfidenceTitle: String get() = retention.reviewConfidenceTitle
    val reviewConfidenceSubtitle: String get() = retention.reviewConfidenceSubtitle
    val reviewConfidenceUnsure: String get() = retention.reviewConfidenceUnsure
    val reviewConfidenceUnsureHint: String get() = retention.reviewConfidenceUnsureHint
    val reviewConfidenceSteady: String get() = retention.reviewConfidenceSteady
    val reviewConfidenceSteadyHint: String get() = retention.reviewConfidenceSteadyHint
    val reviewConfidenceConfident: String get() = retention.reviewConfidenceConfident
    val reviewConfidenceConfidentHint: String get() = retention.reviewConfidenceConfidentHint
    val reviewFinishAction: String get() = retention.reviewFinishAction
    val reviewNextStepAction: String get() = retention.reviewNextStepAction
    val reviewSummaryTitle: String get() = retention.reviewSummaryTitle
    val reviewSummaryScoreFormat: String get() = retention.reviewSummaryScoreFormat
    val reviewSummaryIntervalFormat: String get() = retention.reviewSummaryIntervalFormat
    val reviewSummaryNextDueFormat: String get() = retention.reviewSummaryNextDueFormat
    val reviewSummaryRuleNote: String get() = retention.reviewSummaryRuleNote
    val reviewSummaryDoneAction: String get() = retention.reviewSummaryDoneAction
    val reviewSummaryOpenLessonAction: String get() = retention.reviewSummaryOpenLessonAction
    val homeReviewBadge: String get() = retention.homeReviewBadge
    val homeReviewDueTitleFormat: String get() = retention.homeReviewDueTitleFormat
    val homeReviewDueCta: String get() = retention.homeReviewDueCta
    val homeReviewEmptyTitle: String get() = retention.homeReviewEmptyTitle
    val homeReviewEmptySubtitle: String get() = retention.homeReviewEmptySubtitle
    val homeReviewCaughtUpTitle: String get() = retention.homeReviewCaughtUpTitle
    val homeReviewCaughtUpNextFormat: String get() = retention.homeReviewCaughtUpNextFormat
    val homeReviewCaughtUpUnscheduled: String get() = retention.homeReviewCaughtUpUnscheduled
    val homeReviewCoveredByFocusFormat: String get() = retention.homeReviewCoveredByFocusFormat
    val learnReviewSectionTitle: String get() = retention.learnReviewSectionTitle
    val learnReviewSectionSubtitle: String get() = retention.learnReviewSectionSubtitle
    val learnReviewFilterAll: String get() = retention.learnReviewFilterAll
    val learnReviewFilterDueOnly: String get() = retention.learnReviewFilterDueOnly
    val learnReviewEmptyTitle: String get() = retention.learnReviewEmptyTitle
    val learnReviewEmptySubtitle: String get() = retention.learnReviewEmptySubtitle
    val learnReviewDueNowBadge: String get() = retention.learnReviewDueNowBadge
    val learnReviewOverdueFormat: String get() = retention.learnReviewOverdueFormat
    val learnReviewBaselineBadge: String get() = retention.learnReviewBaselineBadge
    val learnReviewWeakBadge: String get() = retention.learnReviewWeakBadge
    val learnReviewUnfinishedBadge: String get() = retention.learnReviewUnfinishedBadge
    val learnReviewUpcomingFormat: String get() = retention.learnReviewUpcomingFormat
    val learnReviewStartCta: String get() = retention.learnReviewStartCta
    val learnReviewContinueCta: String get() = retention.learnReviewContinueCta
    val progressRetentionSectionTitle: String get() = retention.progressRetentionSectionTitle
    val progressRetentionSectionSubtitle: String get() = retention.progressRetentionSectionSubtitle
    val progressStageCompletionLabel: String get() = retention.progressStageCompletionLabel
    val progressStageRetainedLabel: String get() = retention.progressStageRetainedLabel
    val progressStageMasteredLabel: String get() = retention.progressStageMasteredLabel
    val progressRetentionInProgressLabel: String get() = retention.progressRetentionInProgressLabel
    val progressRetentionReviewedLabel: String get() = retention.progressRetentionReviewedLabel
    val progressRetentionDueLabel: String get() = retention.progressRetentionDueLabel
    val progressRetentionSuccessLabel: String get() = retention.progressRetentionSuccessLabel
    val progressRetentionSuccessEmpty: String get() = retention.progressRetentionSuccessEmpty
    val progressRetentionSuccessDenomFormat: String get() = retention.progressRetentionSuccessDenomFormat
    val progressRetentionTrendLabel: String get() = retention.progressRetentionTrendLabel
    val progressRetentionTrendInsufficient: String get() = retention.progressRetentionTrendInsufficient
    val progressRetentionTrendUpFormat: String get() = retention.progressRetentionTrendUpFormat
    val progressRetentionTrendDownFormat: String get() = retention.progressRetentionTrendDownFormat
    val progressRetentionTrendSteadyFormat: String get() = retention.progressRetentionTrendSteadyFormat
    val progressRetentionWeakHeader: String get() = retention.progressRetentionWeakHeader
    val progressActivityReviewDone: String get() = retention.progressActivityReviewDone
    val lessonReviewStatusDue: String get() = retention.lessonReviewStatusDue
    val lessonReviewStatusUpcomingFormat: String get() = retention.lessonReviewStatusUpcomingFormat
    val lessonReviewStartAction: String get() = retention.lessonReviewStartAction
}

data class RetentionExperienceStrings(
    val reviewSessionTitle: String,
    val reviewStepRetrievalBadge: String,
    val reviewStepMisconceptionBadge: String,
    val reviewStepScenarioBadge: String,
    val reviewStepConfidenceBadge: String,
    val reviewRetrievalTitle: String,
    val reviewRetrievalInputPlaceholder: String,
    val reviewRetrievalRevealAction: String,
    val reviewRetrievalTakeawaysHeader: String,
    val reviewRetrievalPriorReflectionHeader: String,
    val reviewRetrievalConfirmPrompt: String,
    val reviewRetrievalPassOption: String,
    val reviewRetrievalMissOption: String,
    val reviewMisconceptionTitle: String,
    val reviewMisconceptionCorrectLabel: String,
    val reviewMisconceptionTrapLabel: String,
    val reviewMisconceptionCheckAction: String,
    val reviewMisconceptionPitfallPrefix: String,
    val reviewScenarioTitle: String,
    val reviewScenarioOpenPromptHint: String,
    val reviewScenarioOpenPlaceholder: String,
    val reviewScenarioRevealAction: String,
    val reviewScenarioInsightHeader: String,
    val reviewScenarioConfirmPrompt: String,
    val reviewScenarioAppliedPass: String,
    val reviewScenarioAppliedNeedExample: String,
    val reviewConfidenceTitle: String,
    val reviewConfidenceSubtitle: String,
    val reviewConfidenceUnsure: String,
    val reviewConfidenceUnsureHint: String,
    val reviewConfidenceSteady: String,
    val reviewConfidenceSteadyHint: String,
    val reviewConfidenceConfident: String,
    val reviewConfidenceConfidentHint: String,
    val reviewFinishAction: String,
    val reviewNextStepAction: String,
    val reviewSummaryTitle: String,
    val reviewSummaryScoreFormat: String,
    val reviewSummaryIntervalFormat: String,
    val reviewSummaryNextDueFormat: String,
    val reviewSummaryRuleNote: String,
    val reviewSummaryDoneAction: String,
    val reviewSummaryOpenLessonAction: String,
    val homeReviewBadge: String,
    val homeReviewDueTitleFormat: String,
    val homeReviewDueCta: String,
    val homeReviewEmptyTitle: String,
    val homeReviewEmptySubtitle: String,
    val homeReviewCaughtUpTitle: String,
    val homeReviewCaughtUpNextFormat: String,
    val homeReviewCaughtUpUnscheduled: String,
    val homeReviewCoveredByFocusFormat: String,
    val learnReviewSectionTitle: String,
    val learnReviewSectionSubtitle: String,
    val learnReviewFilterAll: String,
    val learnReviewFilterDueOnly: String,
    val learnReviewEmptyTitle: String,
    val learnReviewEmptySubtitle: String,
    val learnReviewDueNowBadge: String,
    val learnReviewOverdueFormat: String,
    val learnReviewBaselineBadge: String,
    val learnReviewWeakBadge: String,
    val learnReviewUnfinishedBadge: String,
    val learnReviewUpcomingFormat: String,
    val learnReviewStartCta: String,
    val learnReviewContinueCta: String,
    val progressRetentionSectionTitle: String,
    val progressRetentionSectionSubtitle: String,
    val progressStageCompletionLabel: String,
    val progressStageRetainedLabel: String,
    val progressStageMasteredLabel: String,
    val progressRetentionInProgressLabel: String,
    val progressRetentionReviewedLabel: String,
    val progressRetentionDueLabel: String,
    val progressRetentionSuccessLabel: String,
    val progressRetentionSuccessEmpty: String,
    val progressRetentionSuccessDenomFormat: String,
    val progressRetentionTrendLabel: String,
    val progressRetentionTrendInsufficient: String,
    val progressRetentionTrendUpFormat: String,
    val progressRetentionTrendDownFormat: String,
    val progressRetentionTrendSteadyFormat: String,
    val progressRetentionWeakHeader: String,
    val progressActivityReviewDone: String,
    val lessonReviewStatusDue: String,
    val lessonReviewStatusUpcomingFormat: String,
    val lessonReviewStartAction: String,
)

data class CrossDomainExperienceStrings(
    val knowledgeMapTitle: String,
    val knowledgeMapSubtitle: String,
    val knowledgeMapOverviewMode: String,
    val knowledgeMapSubgraphMode: String,
    val knowledgeMapAllDomainsFilter: String,
    val knowledgeMapStructureBannerFormat: String,
    val knowledgeMapPersonalBannerFormat: String,
    val knowledgeMapEmptyPersonalNote: String,
    val knowledgeMapLegendTitle: String,
    val knowledgeMapSelectedTopicHeader: String,
    val knowledgeMapNoSelectionHint: String,
    val knowledgeMapIncomingHeader: String,
    val knowledgeMapOutgoingHeader: String,
    val knowledgeMapNoConnectionsForTopic: String,
    val knowledgeMapOpenTopicAction: String,
    val knowledgeMapStartReviewAction: String,
    val knowledgeMapOpenDecisionLabAction: String,
    val knowledgeMapFocusSubgraphAction: String,
    val knowledgeMapExampleLabel: String,
    val knowledgeMapEvidenceLabel: String,
    val knowledgeMapStatusNotStarted: String,
    val knowledgeMapStatusStarted: String,
    val knowledgeMapStatusCompleted: String,
    val knowledgeMapStatusReviewed: String,
    val knowledgeMapStatusRetained: String,
    val knowledgeMapStatusMastered: String,
    val knowledgeMapStatusNeedsReinforcement: String,
    val relPrerequisite: String,
    val relBuildsOn: String,
    val relComplements: String,
    val relAppliesTo: String,
    val relContrastsWith: String,
    val relCausesOrInfluences: String,
    val lessonConnectionsTitle: String,
    val lessonConnectionsSubtitle: String,
    val lessonConnectionsEmpty: String,
    val lessonConnectionsOpenMapAction: String,
    val learnCrossDomainTitle: String,
    val learnCrossDomainSubtitle: String,
    val learnOpenKnowledgeMapAction: String,
    val progressOpenKnowledgeMapAction: String,
    val progressCrossDomainSummaryFormat: String,
    val progressCrossDomainInsightsTitle: String,
    val progressCrossDomainInsightsSubtitle: String,
    val homeKnowledgeMapAction: String,
    val homeKnowledgeMapSubtitleFormat: String,
)

data class PracticalApplicationStrings(
    val simulatorTitle: String,
    val simulatorSubtitle: String,
    val simulatorOpenAction: String,
    val simulatorContextHeader: String,
    val simulatorProblemHeader: String,
    val simulatorProblemCheckPlaceholder: String,
    val simulatorConstraintsHeader: String,
    val simulatorFactsHeader: String,
    val simulatorAssumptionsHeader: String,
    val simulatorUncertaintiesHeader: String,
    val simulatorPrioritiesHeader: String,
    val simulatorPrioritiesHint: String,
    val priorityEvidence: String,
    val priorityTrust: String,
    val priorityTimeEnergy: String,
    val priorityFinancialSafety: String,
    val priorityReversibility: String,
    val priorityLongTerm: String,
    val simulatorRiskToleranceHeader: String,
    val riskCautious: String,
    val riskBalanced: String,
    val riskExploratory: String,
    val simulatorOptionsHeader: String,
    val simulatorBenefitsLabel: String,
    val simulatorRisksLabel: String,
    val simulatorShortTermLabel: String,
    val simulatorLongTermLabel: String,
    val simulatorReversibleLabel: String,
    val simulatorHardToReverseLabel: String,
    val simulatorTradeOffLabel: String,
    val simulatorReasoningHeader: String,
    val simulatorReasoningPlaceholder: String,
    val simulatorTradeOffAckLabel: String,
    val simulatorEvaluationTitle: String,
    val simulatorReflectionHeader: String,
    val simulatorReflectionPlaceholder: String,
    val simulatorSaveButton: String,
    val simulatorSavedNotice: String,
    val simulatorLinkedExperimentAction: String,
    val simulatorLinkedTopicAction: String,
    val simulatorSwitchScenarioHeader: String,
    val simulatorDisclaimerGeneral: String,
    val experimentSectionTitle: String,
    val experimentSectionSubtitle: String,
    val experimentHypothesisLabel: String,
    val experimentIntendedActionLabel: String,
    val experimentDurationLabel: String,
    val experimentMeasureLabel: String,
    val experimentObstaclesLabel: String,
    val experimentFollowUpLabel: String,
    val experimentStatusPlanned: String,
    val experimentStatusStarted: String,
    val experimentStatusCompleted: String,
    val experimentStatusEvaluated: String,
    val experimentStatusAbandoned: String,
    val experimentPlanAction: String,
    val experimentStartAction: String,
    val experimentCompleteAction: String,
    val experimentEvaluateAction: String,
    val experimentAbandonAction: String,
    val experimentReopenAction: String,
    val experimentAbandonCalmNote: String,
    val experimentOutcomePlaceholder: String,
    val experimentObstaclePlaceholder: String,
    val experimentReflectionPlaceholder: String,
    val experimentAbandonPlaceholder: String,
    val evalHelpfulKeep: String,
    val evalNeedsAdjustment: String,
    val evalNotSuited: String,
    val catDigitalWellbeing: String,
    val catLearningTechniques: String,
    val catCommunication: String,
    val catFinancialAwareness: String,
    val catProductivity: String,
    val catCriticalThinking: String,
    val catEnvironmentalHabits: String,
    val catProblemSolving: String,
    val actionHistoryTitle: String,
    val actionHistorySubtitle: String,
    val actionHistoryEmptyTitle: String,
    val actionHistoryEmptySubtitle: String,
    val actionHistoryOpenAction: String,
    val actionHistoryFilterAllDomains: String,
    val actionHistoryFilterAllStatuses: String,
    val actionHistoryRangeAll: String,
    val actionHistoryRange7d: String,
    val actionHistoryRange30d: String,
    val progressPracticalTitle: String,
    val progressPracticalSubtitle: String,
    val progressSimulatedDecisionsLabel: String,
    val progressPlannedActiveLabel: String,
    val progressActionCompletedLabel: String,
    val progressEvaluatedOutcomesLabel: String,
    val progressAdjustedPausedLabel: String,
    val progressPracticalInsightsTitle: String,
    val progressPracticalInsightsSubtitle: String,
    val lessonPracticalSectionTitle: String,
    val lessonPracticalSectionSubtitle: String,
    val mapPracticalHeader: String,
    val homePracticalCueTitle: String,
    val homePracticalCueSubtitleFormat: String,
)

val IndonesianExperienceStrings = ExperienceStrings(
    greetingMorning = "Selamat pagi",
    greetingAfternoon = "Selamat siang",
    greetingEvening = "Selamat malam",
    greetingPersonalFormat = "%1\$s, %2\$s",
    heroDailyTargetFormat = "Target %d mnt/hari",
    streakSectionTitle = "Ritme Pertumbuhan Mingguan",
    streakDaysFormat = "%d hari berturut-turut",
    streakZeroTitle = "Mulai hari ke-1 Anda hari ini",
    streakActiveToday = "Aktif hari ini",
    streakReadyToday = "Siap bergerak hari ini",
    streakBestFormat = "Rekor terbaik: %d hari",
    dailyInsightTitle = "Kilas Penemuan Hari Ini",
    dailyInsightAction = "Buka Topik Terkait",
    homeAchievementsTitle = "Pencapaian Nyata Anda",
    homeAchievementsUnlockedFormat = "%1\$d/%2\$d lencana terbuka",
    learnFeaturedHeader = "Penemuan Pilihan Hari Ini",
    learnPillarsHeader = "6 Area Pengetahuan Hidup",
    learnAllLessonsHeader = "Jelajahi Topik & Praktik",
    learnInProgressBadge = "Sedang dijalani",
    lessonFlowBanner = "Discover → Think → Decide → Do → Grow",
    lessonInteractiveCheckReveal = "Lihat Penerapan Nyata",
    lessonInteractiveCheckHide = "Tutup Penerapan",
    lessonDiagramStepPrefix = "Gagasan %d",
    decisionLabBriefTitle = "Peta Situasi Nyata",
    decisionLabYourChoiceBadge = "Arah Pilihan Anda",
    decisionLabExplorePrompt = "Pilih jalur di bawah untuk mengamati alasan, konsekuensi jangka pendek vs. panjang, dan bias kognitif.",
    decisionLabNotRightOrWrongNote = "Decision Lab tidak menghakimi benar/salah mutlak — setiap jalur melatih kesadaran trade-off nyata.",
    celebrationLessonTitle = "Siklus Topik Tuntas!",
    celebrationLessonSubtitle = "Satu langkah nyata bertambah di perjalanan pertumbuhan pribadi Anda.",
    celebrationQuizTitle = "Pemahaman Tajam 100%!",
    celebrationQuizSubtitle = "Seluruh konsep inti di topik ini berhasil Anda kuasai dengan jernih.",
    celebrationDismiss = "Lanjutkan",
    challengeQuestTitle = "Langkah Aksi Berikutnya",
    challengeQuestEmptyTitle = "Semua Tantangan Tuntas!",
    challengeQuestAction = "Jalankan Sekarang",
    challengeBadgesHeader = "Lencana Pertumbuhan Lokal",
    progressStreakLabel = "Hari Beruntun",
    progressWeeklyChartTitle = "Konsistensi 7 Hari Terakhir",
    progressWeeklyChartSubtitle = "Dihitung langsung dari seluruh eksplorasi, Think Lab, Decision Lab, dan eksperimen di perangkat.",
    progressWeeklyChartEmpty = "Belum ada aktivitas 7 hari terakhir. Selesaikan penemuan, Think Lab, Decision Lab, atau eksperimen pertama Anda.",
    progressRankFormat = "Tahap %1\$d • %2\$s",
    progressActivitiesCountFormat = "%d aksi & sesi tercatat",
    profileLearnerNameLabel = "Nama Panggilan Lokal (Opsional)",
    profileLearnerNamePlaceholder = "Contoh: Surya",
    profileLearnerNameSave = "Simpan",
    profileDailyGoalTitle = "Target Fokus Harian",
    profileDailyGoalOptionFormat = "%d mnt",
    profileStreakStatLabel = "Streak Aktif",
    profileQuizStatLabel = "Think Check",
    profileDefaultLearnerName = "Penjelajah Mandiri",
    badgeFirstSparkTitle = "Percikan Pertama",
    badgeFirstSparkDesc = "Selesaikan 1 topik hingga tuntas.",
    badgeQuizSharpTitle = "Nalar Tajam",
    badgeQuizSharpDesc = "Raih skor 100% pada satu cek pemahaman.",
    badgeDecisionExplorerTitle = "Arsitek Keputusan",
    badgeDecisionExplorerDesc = "Uji 3 skenario di Decision Lab.",
    badgeStreakRhythmTitle = "Ritme 3 Hari",
    badgeStreakRhythmDesc = "Aktif bertumbuh minimal 3 hari berturut-turut.",
    badgeCrossPillarTitle = "Lintas Area Hidup",
    badgeCrossPillarDesc = "Eksplorasi minimal 3 area pengetahuan.",
    badgeCoreMasterTitle = "Penguasaan Penuh",
    badgeCoreMasterDesc = "Tuntaskan seluruh topik inti di katalog.",
    badgeUnlockedLabel = "Terbuka",
    rankStarter = "Penjelajah Baru",
    rankExplorer = "Pembangun Rutinitas",
    rankBuilder = "Perangkai Wawasan",
    rankThinker = "Pemikir Sistemik",
    rankMaster = "Penggerak Harian",
    onboardingNamePrompt = "Bagaimana kami menyapa Anda? (Opsional, tersimpan lokal)",
    onboardingGoalPrompt = "Target waktu bertumbuh harian",
    platformPositioningBadge = "EVERYDAY GROWTH PLATFORM",
    supportingTagline = "Make Every Day Count.",
    platformIdentityMotto = "Jangan hanya tahu sesuatu — jadilah pribadi yang terus bertumbuh.",
    pillarDiscoverTitle = "Discover",
    pillarDiscoverDesc = "Pahami ide penting lewat konsep visual & perbandingan.",
    pillarThinkTitle = "Think",
    pillarThinkDesc = "Uji klaim, sudut pandang, dan kejernihan nalar.",
    pillarDecideTitle = "Decide",
    pillarDecideDesc = "Simulasikan dilema nyata dan kenali bias Anda.",
    pillarDoTitle = "Do",
    pillarDoDesc = "Terapkan lewat eksperimen mikro 2–5 menit.",
    pillarGrowTitle = "Grow",
    pillarGrowDesc = "Bangun konsistensi nyata dan refleksi pribadi.",
    homePillarsTitle = "5 Pilar Pertumbuhan Harian",
    homePillarsSubtitle = "Pilih cara bertumbuh yang paling cocok untuk momen Anda hari ini.",
    homeMissionModesTitle = "Ganti Fokus Misi",
    homeTodayCountFormat = "%d aksi hari ini",
    homeVisualDiscoveryTitle = "Penemuan Visual Hari Ini",
    homeVisualDiscoveryTapReveal = "Ketuk untuk buka penerapan praktis",
    homeVisualDiscoveryHide = "Tutup penerapan",
    homeVisualDiscoveryTakeawayLabel = "Aksi Cepat yang Bisa Dipakai",
    exploreAreasSubtitle = "Setiap area melatih kejelasan berpikir, keputusan, dan tindakan nyata.",
    exploreFormatMapBadge = "Peta Konsep",
    exploreFormatCompareBadge = "Perbandingan",
    exploreFormatExperimentBadge = "Eksperimen",
    exploreComparisonHeader = "Insting Cepat vs. Langkah Sadar",
    exploreTryExperimentTitle = "Coba di Dunia Nyata",
    challengeFocusAll = "Semua Aksi",
    challengeFocusThink = "Think Labs",
    challengeFocusDecide = "Decision Labs",
    challengeFocusDo = "Eksperimen Do",
    challengeThinkLabHeader = "Laboratorium Berpikir Kritis",
    challengeThinkLabSubtitle = "Bukan hafalan — latih verifikasi klaim, dua sudut pandang, perangkap logika, dan penjelasan Feynman.",
    challengeMicroExpHeader = "Eksperimen Mikro Harian",
    challengeMicroExpSubtitle = "Tindakan kecil 2–5 menit untuk mengubah wawasan menjadi kebiasaan nyata.",
    thinkCheckRevealAction = "Bandingkan dengan Wawasan Kunci",
    thinkCheckHideAction = "Sembunyikan Wawasan",
    thinkIdealInsightLabel = "Wawasan Nalar Kunci",
    thinkMarkDoneAction = "Tandai Selesai Dilatih",
    thinkCompletedLabel = "Terlatih",
    thinkFeynmanPlaceholder = "Tulis penjelasan Anda dengan bahasa sederhana...",
    experimentStepsHeader = "Langkah Aksi 2–5 Menit",
    experimentNotePlaceholder = "Catatan singkat setelah mencoba (opsional)...",
    experimentMarkTriedAction = "Tandai Sudah Dicoba",
    experimentTriedBadge = "Sudah Dicoba",
    decisionLabStepMapLabel = "1. Peta Situasi • 2. Pilih Jalur • 3. Analisis Dampak",
    decisionLabPathsHeader = "Jalur Tindakan Tersedia",
    decisionLabReasoningTitle = "Apa yang Mendorong Pilihan Anda?",
    decisionLabReasoningSubtitle = "Tandai pemicu utama atau tulis alasan 1 baris sebelum melihat dampak lengkap.",
    decisionLabReasoningPlaceholder = "Alasan singkat Anda (opsional)...",
    decisionLabTagSpeed = "Kecepatan",
    decisionLabTagTrust = "Kepercayaan Jangka Panjang",
    decisionLabTagEvidence = "Bukti & Fakta",
    decisionLabTagSafety = "Ruang Aman",
    decisionLabBiasRadarTitle = "Radar Bias Kognitif (Dipicu atau Ditahan)",
    decisionLabOpenReflectionAction = "Catat Pelajaran ke Refleksi",
    progressHeatmapTitle = "Peta Konsistensi 28 Hari",
    progressHeatmapSubtitle = "Jejak nyata 4 minggu terakhir dari seluruh aktivitas Anda di perangkat.",
    progressHeatmapLess = "Sunyi",
    progressHeatmapMore = "Aktif",
    progressExperimentsCountLabel = "Eksperimen",
    progressThinkCountLabel = "Think Labs",
    progressTimelineGrowthExperiment = "Eksperimen Mikro",
    progressTimelineGrowthThink = "Think Lab",
    profileGrowthIdentityHeader = "Identitas Pertumbuhan Pribadi",
    bookmarksSubtitle = "Kumpulan topik, peta konsep, dan eksperimen yang ingin Anda kunjungi lagi.",
    homeContinueTitle = "Lanjutkan Langkah Anda",
    homeQuickReflectTitle = "Refleksi Singkat Hari Ini",
    homeQuickReflectSubtitle = "Catat satu gagasan praktis yang ingin Anda bawa ke hari ini.",
    homeQuickReflectSavedBadge = "Tersimpan di %s",
    exploreRecommendedHeader = "Rekomendasi Untuk Anda",
    exploreRecommendedSubtitle = "Disaring dari area fokus pilihan dan progres lokal Anda.",
    exploreDeckCounterFormat = "%1\$d / %2\$d",
    decisionLabCompareTitle = "Bandingkan Dua Jalur",
    decisionLabCompareSubtitle = "Amati perbedaan pertimbangan, konsekuensi, dan potensi bias antar dua opsi.",
    decisionLabCheckpointSaved = "Pertimbangan tersimpan aman di perangkat",
    decisionLabAdvisoryDisclaimer = "Simulasi ini adalah latihan kesadaran keputusan, bukan nasihat profesional atau kepastian hasil.",
    progressPillarsTitle = "Perkembangan 5 Pilar Pertumbuhan",
    progressPillarsSubtitle = "Dihitung langsung dari topik tuntas, Think Labs, Decision Lab, eksperimen, dan refleksi.",
    progressReflectionsTitle = "Jurnal Refleksi Pribadi",
    progressReflectionsEmpty = "Belum ada refleksi tersimpan. Tulis catatan di akhir topik atau lewat Refleksi Singkat di Beranda.",
    progressInsightStrongestFormat = "Area teraktif saat ini: %s",
    progressInsightActiveDaysFormat = "%d hari bertumbuh aktif tercatat di perangkat ini.",
    progressInsightEmpty = "Selesaikan satu penemuan atau eksperimen 2 menit untuk memunculkan wawasan nyata Anda.",
    profileFocusAreasTitle = "Area Fokus Pribadi (Maks. 3)",
    profileFocusAreasSubtitle = "Memprioritaskan rekomendasi di halaman Eksplorasi dan tersimpan privat secara lokal.",
    settingsAppInfoSection = "Tentang Aplikasi",
    settingsAppVersionLabel = "v1.8.0 • Rp0",
    homePrimaryFocusEyebrow = "Fokus Hari Ini",
    homePrimaryResumeEyebrow = "Lanjutkan Fokus",
    homePrimaryReviewEyebrow = "Tinjauan Harian",
    homePrimaryReasonPrefix = "Mengapa ini:",
    homePrimaryCtaLearn = "Mulai Eksplorasi",
    homePrimaryCtaQuiz = "Lanjut Cek Nalar",
    homePrimaryCtaDecision = "Masuk Decision Lab",
    homePrimaryCtaReflect = "Tulis Refleksi",
    homePrimaryCtaReview = "Tinjau Ulang Topik",
    homeSecondaryTitle = "Lanjutkan perjalanan",
    homeSecondaryCrossAreaReason = "Lintas bidang untuk sudut pandang baru",
    homeSecondaryCrossAreaFocusReason = "Lintas bidang • Sesuai fokus Anda",
    homeSecondaryCrossAreaReviewReason = "Tinjauan ulang lintas bidang",
    homeLoopQuickTitle = "Akses cepat Growth Loop",
    homeLoopPendingFormat = "%d menunggu",
    homeLoopAllDoneLabel = "Semua selesai",
    homeLoopCatalogCountFormat = "%d topik",
    homeTertiaryTitle = "Perkembangan pribadi",
    homeTertiaryViewDetails = "Detail",
    homeTertiaryStreakLabel = "Streak",
    homeTertiaryTopicsLabel = "Topik tuntas",
    homeTertiaryBadgesLabel = "Lencana",
    homeInsightDataInsufficient = "Data belum cukup",
    homeInsightDataLow = "Data awal",
    homeInsightDataGood = "Data cukup",
    homeDiscoverySectionTitle = "Eksplorasi tambahan",
    homeDiscoveryMoreTitle = "Bidang kehidupan & lencana",
    homeDiscoveryMoreSubtitleFormat = "%1\$d bidang • %2\$d/%3\$d lencana terbuka",
    homeDiscoveryViewAchievements = "Lihat semua lencana & peta pikiran di Progres",
    homeEmptyTitle = "Belum ada topik tersedia",
    homeEmptySubtitle = "Buka halaman Eksplorasi untuk memeriksa katalog materi lokal.",
    lessonLearningObjectiveLabel = "Tujuan Belajar",
    lessonWhyItMattersLabel = "Mengapa Ini Penting",
    lessonMisconceptionLabel = "Miskonsepsi Umum",
    lessonThinkLabBridgeTitle = "Latihan Nalar Kritis (Think Lab)",
    lessonThinkLabBridgeSubtitle = "Uji penerapan konsep di situasi nyata, bukan sekadar menghafal definisi.",
    lessonDoExperimentNextHint = "Coba aksi nyata 2–5 menit ini di kehidupan sehari-hari sebelum atau sesudah Cek Nalar.",
    lessonDecisionOutcomeTitle = "Peta Dampak & Bias Pilihan Anda",
    lessonReflectSummaryReady = "Ringkasan tahap topik: Cek Nalar %1\$s • Decision Lab %2\$s • Aksi Do %3\$s",
    retention = RetentionExperienceStrings(
        reviewSessionTitle = "Sesi Review & Retensi",
    reviewStepRetrievalBadge = "1/4 • Mengingat Aktif",
    reviewStepMisconceptionBadge = "2/4 • Cek Miskonsepsi",
    reviewStepScenarioBadge = "3/4 • Terapkan ke Situasi",
    reviewStepConfidenceBadge = "4/4 • Refleksi Keyakinan",
    reviewRetrievalTitle = "Coba ingat inti konsep sebelum membuka catatan",
    reviewRetrievalInputPlaceholder = "Ringkas 1–2 kalimat dengan kata-kata Anda sendiri (opsional)...",
    reviewRetrievalRevealAction = "Buka Intisari & Cek Mandiri",
    reviewRetrievalTakeawaysHeader = "Intisari Terverifikasi",
    reviewRetrievalPriorReflectionHeader = "Catatan Refleksi Anda Sebelumnya",
    reviewRetrievalConfirmPrompt = "Apakah Anda berhasil mengingat prinsip utamanya?",
    reviewRetrievalPassOption = "Ya, saya ingat prinsip intinya",
    reviewRetrievalMissOption = "Masih lupa / perlu penguatan",
    reviewMisconceptionTitle = "Bedakan Pemahaman Tepat vs. Miskonsepsi",
    reviewMisconceptionCorrectLabel = "Tepat! Pemahaman inti terjaga.",
    reviewMisconceptionTrapLabel = "Perlu koreksi — itu termasuk miskonsepsi atau reaksi impulsif.",
    reviewMisconceptionCheckAction = "Periksa Pilihan",
    reviewMisconceptionPitfallPrefix = "Miskonsepsi yang sering terjadi:",
    reviewScenarioTitle = "Terapkan dalam Situasi Baru",
    reviewScenarioOpenPromptHint = "Tulis 1 kalimat langkah nyata Anda sebelum membandingkan analisis:",
    reviewScenarioOpenPlaceholder = "Bagaimana Anda menerapkannya dalam konteks nyata?",
    reviewScenarioRevealAction = "Bandingkan Analisis & Trade-off",
    reviewScenarioInsightHeader = "Kompas Penerapan Kunci",
    reviewScenarioConfirmPrompt = "Setelah melihat analisis, bagaimana kesiapan Anda menerapkan konsep ini?",
    reviewScenarioAppliedPass = "Paham & siap diterapkan",
    reviewScenarioAppliedNeedExample = "Masih ragu — butuh penguatan lagi",
    reviewConfidenceTitle = "Seberapa yakin Anda atas pemahaman topik ini?",
    reviewConfidenceSubtitle = "Jawaban Anda mengatur interval review berikutnya secara transparan tanpa penalti.",
    reviewConfidenceUnsure = "Belum Yakin",
    reviewConfidenceUnsureHint = "Ulas kembali dalam ~2 hari agar cepat menguat",
    reviewConfidenceSteady = "Cukup Yakin",
    reviewConfidenceSteadyHint = "Jadwal bertahap mulai ~3 hari",
    reviewConfidenceConfident = "Sangat Yakin",
    reviewConfidenceConfidentHint = "Jadwal lebih longgar mulai ~4 hari (jika hasil >=80%)",
    reviewFinishAction = "Simpan Hasil & Jadwalkan Review",
    reviewNextStepAction = "Lanjut Langkah Berikutnya",
    reviewSummaryTitle = "Jadwal Retensi Diperbarui",
    reviewSummaryScoreFormat = "Skor Retensi Sesi: %d%%",
    reviewSummaryIntervalFormat = "Interval berikutnya: %d hari",
    reviewSummaryNextDueFormat = "Jadwal review berikut: %s",
    reviewSummaryRuleNote = "Aturan interval Cuya: skor <60% dijadwalkan ulang 1 hari; yakin berulang memperpanjang interval hingga 30 hari.",
    reviewSummaryDoneAction = "Kembali",
    reviewSummaryOpenLessonAction = "Buka Materi Lengkap",
    homeReviewBadge = "RETENSI ADAPTIF",
    homeReviewDueTitleFormat = "%d topik siap direview",
    homeReviewDueCta = "Mulai Review",
    homeReviewEmptyTitle = "Belum ada jadwal review",
    homeReviewEmptySubtitle = "Selesaikan cek pemahaman pertama pada salah satu topik untuk mengaktifkan jadwal retensi lokal.",
    homeReviewCaughtUpTitle = "Semua review terjadwal aman",
    homeReviewCaughtUpNextFormat = "Jadwal review terdekat dalam %d hari lagi.",
    homeReviewCaughtUpUnscheduled = "Lanjutkan topik yang sedang berjalan agar masuk jadwal retensi.",
    homeReviewCoveredByFocusFormat = "Topik jatuh tempo (%s) sudah tampil di Fokus Utama Anda hari ini.",
    learnReviewSectionTitle = "Antrean Review & Retensi",
    learnReviewSectionSubtitle = "Diprioritaskan dari jatuh tempo, pemahaman lemah, lalu topik yang belum tuntas.",
    learnReviewFilterAll = "Semua Aktif",
    learnReviewFilterDueOnly = "Jatuh Tempo",
    learnReviewEmptyTitle = "Belum ada materi dalam antrean review",
    learnReviewEmptySubtitle = "Mulai baca topik, ikuti kuis, atau selesaikan Decision Lab agar sistem membangun jadwal review nyata.",
    learnReviewDueNowBadge = "Jatuh tempo hari ini",
    learnReviewOverdueFormat = "Lewat %d hari",
    learnReviewBaselineBadge = "Siap cek retensi awal",
    learnReviewWeakBadge = "Perlu penguatan",
    learnReviewUnfinishedBadge = "Belum tuntas — selesaikan dahulu",
    learnReviewUpcomingFormat = "Jadwal %d hari lagi",
    learnReviewStartCta = "Review (2–3 mnt)",
    learnReviewContinueCta = "Tuntaskan Topik",
    progressRetentionSectionTitle = "Ketuntasan, Retensi & Penguasaan",
    progressRetentionSectionSubtitle = "Menyelesaikan materi sekali tidak langsung dihitung penguasaan penuh; Mastery menuntut review berkala yang berhasil.",
    progressStageCompletionLabel = "Topik Tuntas",
    progressStageRetainedLabel = "Retensi Aktif",
    progressStageMasteredLabel = "Penguasaan Penuh",
    progressRetentionInProgressLabel = "Sedang Dipelajari",
    progressRetentionReviewedLabel = "Pernah Direview",
    progressRetentionDueLabel = "Jatuh Tempo",
    progressRetentionSuccessLabel = "Keberhasilan Review",
    progressRetentionSuccessEmpty = "Belum ada sesi review",
    progressRetentionSuccessDenomFormat = "%1\$d%% (%2\$d/%3\$d sesi)",
    progressRetentionTrendLabel = "Tren Performa",
    progressRetentionTrendInsufficient = "Butuh >=4 sesi review untuk melihat tren",
    progressRetentionTrendUpFormat = "Membaik +%d%% vs sesi awal",
    progressRetentionTrendDownFormat = "Menurun %d%% — perkuat topik lemah",
    progressRetentionTrendSteadyFormat = "Stabil (%d%% selisih rata-rata)",
    progressRetentionWeakHeader = "Materi yang Membutuhkan Penguatan",
    progressActivityReviewDone = "Selesai Review Retensi",
    lessonReviewStatusDue = "Topik ini jatuh tempo untuk latihan mengingat aktif.",
    lessonReviewStatusUpcomingFormat = "Jadwal review retensi berikutnya: %d hari lagi.",
        lessonReviewStartAction = "Review Retensi",
    ),
    crossDomain = CrossDomainExperienceStrings(
        knowledgeMapTitle = "Peta Pengetahuan & Koneksi",
        knowledgeMapSubtitle = "Amati bagaimana topik lintas 6 area kehidupan saling terhubung dan berkembang dari aktivitas nyata Anda.",
        knowledgeMapOverviewMode = "Peta Penuh",
        knowledgeMapSubgraphMode = "Fokus Topik",
        knowledgeMapAllDomainsFilter = "Semua Domain",
        knowledgeMapStructureBannerFormat = "Struktur Katalog: %1\$d topik • %2\$d koneksi tervalidasi (%3\$d lintas domain)",
        knowledgeMapPersonalBannerFormat = "Progres Pribadi: %1\$d/%2\$d area aktif • %3\$d jembatan lintas domain terjalin",
        knowledgeMapEmptyPersonalNote = "Struktur relasi sudah siap dijelajahi. Progres pribadi tetap 0 hingga Anda menyelesaikan aktivitas belajar, latihan, atau review.",
        knowledgeMapLegendTitle = "Legenda Status & Relasi",
        knowledgeMapSelectedTopicHeader = "Inspektor Topik & Koneksi",
        knowledgeMapNoSelectionHint = "Ketuk simpul topik di peta atau daftar di bawah untuk memeriksa koneksi konsepnya.",
        knowledgeMapIncomingHeader = "Fondasi & Pengaruh Masuk",
        knowledgeMapOutgoingHeader = "Penerapan & Lanjutan Keluar",
        knowledgeMapNoConnectionsForTopic = "Belum ada koneksi kurasi pada filter aktif untuk topik ini.",
        knowledgeMapOpenTopicAction = "Buka Materi",
        knowledgeMapStartReviewAction = "Review Retensi",
        knowledgeMapOpenDecisionLabAction = "Decision Lab",
        knowledgeMapFocusSubgraphAction = "Lihat Subgraf",
        knowledgeMapExampleLabel = "Contoh Terapan",
        knowledgeMapEvidenceLabel = "Dasar Konsep",
        knowledgeMapStatusNotStarted = "Belum Dimulai",
        knowledgeMapStatusStarted = "Sudah Dimulai",
        knowledgeMapStatusCompleted = "Tuntas Sekali",
        knowledgeMapStatusReviewed = "Pernah Direview",
        knowledgeMapStatusRetained = "Retensi Aktif",
        knowledgeMapStatusMastered = "Penguasaan Penuh",
        knowledgeMapStatusNeedsReinforcement = "Perlu Penguatan",
        relPrerequisite = "Prasyarat",
        relBuildsOn = "Membangun",
        relComplements = "Melengkapi",
        relAppliesTo = "Diterapkan Pada",
        relContrastsWith = "Kontras Dengan",
        relCausesOrInfluences = "Memengaruhi",
        lessonConnectionsTitle = "Koneksi Lintas Domain",
        lessonConnectionsSubtitle = "Lihat bagaimana topik ini terhubung dengan area kehidupan lain dalam kehidupan nyata.",
        lessonConnectionsEmpty = "Topik ini berdiri mandiri tanpa koneksi kurasi tambahan saat ini.",
        lessonConnectionsOpenMapAction = "Buka di Peta Pengetahuan",
        learnCrossDomainTitle = "Langkah Lintas Domain Cerdas",
        learnCrossDomainSubtitle = "Urutan adaptif: review jatuh tempo → topik tertunda → prasyarat → perluasan terhubung.",
        learnOpenKnowledgeMapAction = "Buka Peta Pengetahuan Interaktif",
        progressOpenKnowledgeMapAction = "Buka Peta Interaktif",
        progressCrossDomainSummaryFormat = "%1\$d jembatan lintas domain aktif dari %2\$d koneksi tervalidasi",
        progressCrossDomainInsightsTitle = "Wawasan Lintas Domain",
        progressCrossDomainInsightsSubtitle = "Hanya menampilkan pola hubungan konsep yang benar-benar terbukti dari progres lokal Anda.",
        homeKnowledgeMapAction = "Peta Pengetahuan",
        homeKnowledgeMapSubtitleFormat = "%1\$d koneksi lintas 6 area hidup",
    ),
    practical = PracticalApplicationStrings(
        simulatorTitle = "Simulator Keputusan Harian",
        simulatorSubtitle = "Petakan masalah nyata, prioritaskan nilai Anda, dan bandingkan konsekuensi serta trade-off secara jujur.",
        simulatorOpenAction = "Buka Simulator Keputusan",
        simulatorContextHeader = "Situasi & Latar Belakang",
        simulatorProblemHeader = "Rumusan Masalah Inti",
        simulatorProblemCheckPlaceholder = "Tulis pemahaman Anda tentang masalah intinya (opsional)...",
        simulatorConstraintsHeader = "Batasan & Kendala Nyata",
        simulatorFactsHeader = "Fakta yang Diketahui",
        simulatorAssumptionsHeader = "Asumsi yang Perlu Diuji",
        simulatorUncertaintiesHeader = "Hasil yang Masih Tidak Pasti",
        simulatorPrioritiesHeader = "1. Pilih Prioritas Anda (Maks. 3)",
        simulatorPrioritiesHint = "Evaluasi membandingkan pilihan Anda terhadap prioritas pribadi — bukan skor benar/salah mutlak.",
        priorityEvidence = "Bukti Akurat",
        priorityTrust = "Kepercayaan & Relasi",
        priorityTimeEnergy = "Waktu & Energi",
        priorityFinancialSafety = "Keamanan Finansial",
        priorityReversibility = "Mudah Dibalik",
        priorityLongTerm = "Dampak Jangka Panjang",
        simulatorRiskToleranceHeader = "2. Toleransi Risiko Anda",
        riskCautious = "Berhati-hati",
        riskBalanced = "Seimbang",
        riskExploratory = "Berani Coba",
        simulatorOptionsHeader = "3. Bandingkan Opsi & Konsekuensi",
        simulatorBenefitsLabel = "Potensi Manfaat",
        simulatorRisksLabel = "Potensi Risiko",
        simulatorShortTermLabel = "Jangka Pendek",
        simulatorLongTermLabel = "Jangka Panjang",
        simulatorReversibleLabel = "Dapat Dibalik",
        simulatorHardToReverseLabel = "Sulit Dibalik",
        simulatorTradeOffLabel = "Inti Trade-Off",
        simulatorReasoningHeader = "4. Alasan Pilihan & Pengakuan Trade-Off",
        simulatorReasoningPlaceholder = "Mengapa opsi ini paling masuk akal bagi kendala Anda saat ini?",
        simulatorTradeOffAckLabel = "Saya menyadari ketidakpastian dan kompromi (trade-off) dari jalur ini",
        simulatorEvaluationTitle = "Analisis Kecocokan & Trade-Off",
        simulatorReflectionHeader = "5. Refleksi & Langkah Berikutnya",
        simulatorReflectionPlaceholder = "Pelajaran praktis atau langkah pengaman apa yang akan Anda terapkan?",
        simulatorSaveButton = "Simpan Simulasi Keputusan",
        simulatorSavedNotice = "Simulasi keputusan tersimpan secara lokal",
        simulatorLinkedExperimentAction = "Uji Lewat Eksperimen Nyata",
        simulatorLinkedTopicAction = "Buka Topik Terkait",
        simulatorSwitchScenarioHeader = "Pilih Skenario Kehidupan Nyata",
        simulatorDisclaimerGeneral = "Simulasi ini melatih cara menimbang risiko dan konsekuensi secara terstruktur; tidak meramal hasil masa depan.",
        experimentSectionTitle = "Eksperimen Aksi Terstruktur",
        experimentSectionSubtitle = "Rencanakan, jalankan, dan evaluasi hasil nyatanya. Menyelesaikan eksperimen tidak otomatis memberi penguasaan topik.",
        experimentHypothesisLabel = "Hipotesis",
        experimentIntendedActionLabel = "Aksi Nyata",
        experimentDurationLabel = "Durasi / Kondisi Selesai",
        experimentMeasureLabel = "Kriteria Pengamatan",
        experimentObstaclesLabel = "Potensi Hambatan",
        experimentFollowUpLabel = "Tindak Lanjut",
        experimentStatusPlanned = "Direncanakan",
        experimentStatusStarted = "Sedang Dijalankan",
        experimentStatusCompleted = "Selesai Dijalankan",
        experimentStatusEvaluated = "Sudah Dievaluasi",
        experimentStatusAbandoned = "Dijeda / Disesuaikan",
        experimentPlanAction = "Rencanakan",
        experimentStartAction = "Mulai Sekarang",
        experimentCompleteAction = "Tandai Selesai",
        experimentEvaluateAction = "Simpan Evaluasi Hasil",
        experimentAbandonAction = "Jeda / Sesuaikan",
        experimentReopenAction = "Ubah / Mulai Lagi",
        experimentAbandonCalmNote = "Menyesuaikan atau menghentikan eksperimen bukan kegagalan pribadi — ini bukti umpan balik bahwa desain langkahnya perlu diubah.",
        experimentOutcomePlaceholder = "Apa hasil nyata yang terjadi setelah dicoba?",
        experimentObstaclePlaceholder = "Hambatan apa yang muncul (opsional)?",
        experimentReflectionPlaceholder = "Refleksi singkat: apa yang layak dipertahankan atau diubah?",
        experimentAbandonPlaceholder = "Alasan menjeda atau menyesuaikan (opsional)...",
        evalHelpfulKeep = "Membantu — pertahankan",
        evalNeedsAdjustment = "Perlu penyesuaian",
        evalNotSuited = "Kurang cocok saat ini",
        catDigitalWellbeing = "Kesejahteraan Digital",
        catLearningTechniques = "Teknik Belajar",
        catCommunication = "Komunikasi",
        catFinancialAwareness = "Kesadaran Finansial",
        catProductivity = "Produktivitas",
        catCriticalThinking = "Berpikir Kritis",
        catEnvironmentalHabits = "Kebiasaan Lingkungan",
        catProblemSolving = "Pemecahan Masalah",
        actionHistoryTitle = "Riwayat Aksi & Eksperimen Pribadi",
        actionHistorySubtitle = "Catatan kronologis keputusan, eksperimen praktis, dan evaluasi hasil yang tersimpan lokal.",
        actionHistoryEmptyTitle = "Belum ada riwayat aksi tercatat",
        actionHistoryEmptySubtitle = "Simulasikan skenario di Decision Lab / Simulator atau jalankan satu eksperimen di Challenge → Do untuk mulai mencatat.",
        actionHistoryOpenAction = "Riwayat Aksi",
        actionHistoryFilterAllDomains = "Semua Area",
        actionHistoryFilterAllStatuses = "Semua Status",
        actionHistoryRangeAll = "Semua Waktu",
        actionHistoryRange7d = "7 Hari",
        actionHistoryRange30d = "30 Hari",
        progressPracticalTitle = "Aplikasi Praktis & Hasil Nyata",
        progressPracticalSubtitle = "Dipisahkan jelas dari penyelesaian pelajaran & retensi konsep agar metrik tetap jujur.",
        progressSimulatedDecisionsLabel = "Keputusan Disimulasikan",
        progressPlannedActiveLabel = "Rencana / Aktif",
        progressActionCompletedLabel = "Aksi Selesai",
        progressEvaluatedOutcomesLabel = "Hasil Dievaluasi",
        progressAdjustedPausedLabel = "Disesuaikan",
        progressPracticalInsightsTitle = "Wawasan Pertumbuhan Praktis",
        progressPracticalInsightsSubtitle = "Berdasarkan keputusan, eksperimen nyata, dan hambatan yang benar-benar Anda catat.",
        lessonPracticalSectionTitle = "Penerapan Kehidupan Nyata",
        lessonPracticalSectionSubtitle = "Terjemahkan konsep topik ini ke simulasi keputusan dan eksperimen nyata terukur.",
        mapPracticalHeader = "Skenario & Eksperimen Terkait",
        homePracticalCueTitle = "Simulator Keputusan & Aksi Nyata",
        homePracticalCueSubtitleFormat = "%1\$d skenario praktis • %2\$d eksperimen siap diuji",
    ),
)

val EnglishExperienceStrings = ExperienceStrings(
    greetingMorning = "Good morning",
    greetingAfternoon = "Good afternoon",
    greetingEvening = "Good evening",
    greetingPersonalFormat = "%1\$s, %2\$s",
    heroDailyTargetFormat = "%d min/day goal",
    streakSectionTitle = "Weekly Growth Rhythm",
    streakDaysFormat = "%d-day streak",
    streakZeroTitle = "Start Day 1 today",
    streakActiveToday = "Active today",
    streakReadyToday = "Ready to grow today",
    streakBestFormat = "Best streak: %d days",
    dailyInsightTitle = "Today's Discovery Spark",
    dailyInsightAction = "Open Source Topic",
    homeAchievementsTitle = "Real Milestones",
    homeAchievementsUnlockedFormat = "%1\$d/%2\$d badges unlocked",
    learnFeaturedHeader = "Featured Discovery Today",
    learnPillarsHeader = "6 Everyday Life Areas",
    learnAllLessonsHeader = "Topics & Practice Library",
    learnInProgressBadge = "In progress",
    lessonFlowBanner = "Discover → Think → Decide → Do → Grow",
    lessonInteractiveCheckReveal = "Reveal Practical Case",
    lessonInteractiveCheckHide = "Hide Practical Case",
    lessonDiagramStepPrefix = "Idea %d",
    decisionLabBriefTitle = "Situation Map",
    decisionLabYourChoiceBadge = "Your Chosen Path",
    decisionLabExplorePrompt = "Pick a path below to inspect your reasoning, short vs. long-term consequences, and cognitive biases.",
    decisionLabNotRightOrWrongNote = "Decision Lab avoids rigid right/wrong scores — every path sharpens real trade-off awareness.",
    celebrationLessonTitle = "Growth Loop Complete!",
    celebrationLessonSubtitle = "Another meaningful step added to your personal growth rhythm.",
    celebrationQuizTitle = "100% Sharp Understanding!",
    celebrationQuizSubtitle = "You nailed every core idea in this concept check.",
    celebrationDismiss = "Continue",
    challengeQuestTitle = "Next Suggested Action",
    challengeQuestEmptyTitle = "All Actions Complete!",
    challengeQuestAction = "Launch Action",
    challengeBadgesHeader = "Local Growth Badges",
    progressStreakLabel = "Day Streak",
    progressWeeklyChartTitle = "Last 7 Days Consistency",
    progressWeeklyChartSubtitle = "Computed directly from every discovery, Think Lab, Decision Lab, and experiment saved locally.",
    progressWeeklyChartEmpty = "No activity recorded over the last 7 days yet. Try a discovery, Think Lab, Decision Lab, or micro-experiment to begin.",
    progressRankFormat = "Stage %1\$d • %2\$s",
    progressActivitiesCountFormat = "%d actions & sessions logged",
    profileLearnerNameLabel = "Local Nickname (Optional)",
    profileLearnerNamePlaceholder = "e.g. Alex",
    profileLearnerNameSave = "Save",
    profileDailyGoalTitle = "Daily Growth Target",
    profileDailyGoalOptionFormat = "%d min",
    profileStreakStatLabel = "Active Streak",
    profileQuizStatLabel = "Think Checks",
    profileDefaultLearnerName = "Independent Explorer",
    badgeFirstSparkTitle = "First Spark",
    badgeFirstSparkDesc = "Complete your first growth topic loop.",
    badgeQuizSharpTitle = "Sharp Mind",
    badgeQuizSharpDesc = "Score 100% on any concept check.",
    badgeDecisionExplorerTitle = "Decision Architect",
    badgeDecisionExplorerDesc = "Simulate 3 Decision Lab scenarios.",
    badgeStreakRhythmTitle = "3-Day Rhythm",
    badgeStreakRhythmDesc = "Stay active across 3 consecutive days.",
    badgeCrossPillarTitle = "Cross-Area Explorer",
    badgeCrossPillarDesc = "Engage with at least 3 life knowledge areas.",
    badgeCoreMasterTitle = "Core Mastery",
    badgeCoreMasterDesc = "Complete every core growth topic in the catalog.",
    badgeUnlockedLabel = "Unlocked",
    rankStarter = "Curious Explorer",
    rankExplorer = "Daily Builder",
    rankBuilder = "Insight Weaver",
    rankThinker = "Systems Thinker",
    rankMaster = "Everyday Grower",
    onboardingNamePrompt = "How should we greet you? (Optional, saved locally)",
    onboardingGoalPrompt = "Daily growth focus target",
    platformPositioningBadge = "EVERYDAY GROWTH PLATFORM",
    supportingTagline = "Make Every Day Count.",
    platformIdentityMotto = "Don't just learn something. Become something.",
    pillarDiscoverTitle = "Discover",
    pillarDiscoverDesc = "Grasp meaningful ideas via visual maps & comparisons.",
    pillarThinkTitle = "Think",
    pillarThinkDesc = "Test claims, weigh perspectives, and sharpen judgment.",
    pillarDecideTitle = "Decide",
    pillarDecideDesc = "Simulate real-life dilemmas and spot hidden biases.",
    pillarDoTitle = "Do",
    pillarDoDesc = "Turn insight into a 2–5 minute real micro-experiment.",
    pillarGrowTitle = "Grow",
    pillarGrowDesc = "Build honest daily consistency and private reflection.",
    homePillarsTitle = "5 Core Growth Pillars",
    homePillarsSubtitle = "Pick the growth mode that fits your moment today.",
    homeMissionModesTitle = "Switch Mission Mode",
    homeTodayCountFormat = "%d actions today",
    homeVisualDiscoveryTitle = "Daily Visual Discovery",
    homeVisualDiscoveryTapReveal = "Tap to reveal practical takeaway",
    homeVisualDiscoveryHide = "Hide takeaway",
    homeVisualDiscoveryTakeawayLabel = "Real-Life Move",
    exploreAreasSubtitle = "Each life area builds sharper thinking, wiser choices, and real habits.",
    exploreFormatMapBadge = "Concept Map",
    exploreFormatCompareBadge = "Comparison",
    exploreFormatExperimentBadge = "Experiment",
    exploreComparisonHeader = "Default Habit vs. Intentional Move",
    exploreTryExperimentTitle = "Try This in Real Life",
    challengeFocusAll = "All Actions",
    challengeFocusThink = "Think Labs",
    challengeFocusDecide = "Decision Labs",
    challengeFocusDo = "Do Experiments",
    challengeThinkLabHeader = "Critical Thinking Labs",
    challengeThinkLabSubtitle = "Not rote trivia — practice verifying claims, two-sided framing, logic traps, and Feynman clarity.",
    challengeMicroExpHeader = "Daily Micro-Experiments",
    challengeMicroExpSubtitle = "Concrete 2–5 minute actions that turn reading into lived behavior.",
    thinkCheckRevealAction = "Compare Key Insight",
    thinkCheckHideAction = "Hide Insight",
    thinkIdealInsightLabel = "Key Reasoning Takeaway",
    thinkMarkDoneAction = "Mark Practiced",
    thinkCompletedLabel = "Practiced",
    thinkFeynmanPlaceholder = "Write your plain-language explanation...",
    experimentStepsHeader = "2–5 Min Action Steps",
    experimentNotePlaceholder = "Quick note after trying it (optional)...",
    experimentMarkTriedAction = "Mark Tried Today",
    experimentTriedBadge = "Tried Today",
    decisionLabStepMapLabel = "1. Map Situation • 2. Choose Path • 3. Inspect Impact",
    decisionLabPathsHeader = "Choose Your Path",
    decisionLabReasoningTitle = "What's Driving Your Choice?",
    decisionLabReasoningSubtitle = "Pick your main driver or add a 1-line rationale before inspecting full consequences.",
    decisionLabReasoningPlaceholder = "Optional 1-line rationale...",
    decisionLabTagSpeed = "Speed",
    decisionLabTagTrust = "Long-Term Trust",
    decisionLabTagEvidence = "Evidence First",
    decisionLabTagSafety = "Safety Buffer",
    decisionLabBiasRadarTitle = "Cognitive Bias Radar (Active or Resisted)",
    decisionLabOpenReflectionAction = "Carry Insight to Reflection",
    progressHeatmapTitle = "28-Day Consistency Heatmap",
    progressHeatmapSubtitle = "Your real 4-week daily rhythm across every offline pillar.",
    progressHeatmapLess = "Quiet",
    progressHeatmapMore = "Active",
    progressExperimentsCountLabel = "Experiments",
    progressThinkCountLabel = "Think Labs",
    progressTimelineGrowthExperiment = "Micro-Experiment",
    progressTimelineGrowthThink = "Think Lab",
    profileGrowthIdentityHeader = "Personal Growth Identity",
    bookmarksSubtitle = "Topics, visual maps, and experiments saved for deeper revisits.",
    homeContinueTitle = "Continue Where You Left Off",
    homeQuickReflectTitle = "Today's Quick Reflection",
    homeQuickReflectSubtitle = "Capture one practical idea you want to carry into today.",
    homeQuickReflectSavedBadge = "Saved to %s",
    exploreRecommendedHeader = "Recommended For You",
    exploreRecommendedSubtitle = "Personalized from your chosen focus areas and local progress.",
    exploreDeckCounterFormat = "%1\$d / %2\$d",
    decisionLabCompareTitle = "Compare Two Paths Side-by-Side",
    decisionLabCompareSubtitle = "Inspect how rationale, consequences, and cognitive biases shift across options.",
    decisionLabCheckpointSaved = "Reasoning checkpoint saved locally",
    decisionLabAdvisoryDisclaimer = "This simulation is a judgment exercise, not professional advice or a guaranteed outcome.",
    progressPillarsTitle = "Five-Pillar Growth Development",
    progressPillarsSubtitle = "Computed directly from your completed topics, Think Labs, Decision Labs, experiments, and reflections.",
    progressReflectionsTitle = "Personal Reflection Journal",
    progressReflectionsEmpty = "No reflections saved yet. Capture a note at the end of a topic or from Today’s Quick Reflection on Home.",
    progressInsightStrongestFormat = "Most active area right now: %s",
    progressInsightActiveDaysFormat = "%d active growth days recorded on this device.",
    progressInsightEmpty = "Complete one discovery or 2-minute experiment to unlock real journey insights.",
    profileFocusAreasTitle = "Personal Focus Areas (Max 3)",
    profileFocusAreasSubtitle = "Shapes recommendations on Explore and remains strictly private on your device.",
    settingsAppInfoSection = "About Application",
    settingsAppVersionLabel = "v1.8.0 • Rp0",
    homePrimaryFocusEyebrow = "Today's Focus",
    homePrimaryResumeEyebrow = "Resume Focus",
    homePrimaryReviewEyebrow = "Daily Review",
    homePrimaryReasonPrefix = "Why this:",
    homePrimaryCtaLearn = "Start Discovery",
    homePrimaryCtaQuiz = "Continue Think Check",
    homePrimaryCtaDecision = "Enter Decision Lab",
    homePrimaryCtaReflect = "Write Reflection",
    homePrimaryCtaReview = "Review Topic",
    homeSecondaryTitle = "Continue your journey",
    homeSecondaryCrossAreaReason = "Cross-area step for fresh perspective",
    homeSecondaryCrossAreaFocusReason = "Cross-area • Matches your focus",
    homeSecondaryCrossAreaReviewReason = "Cross-area review",
    homeLoopQuickTitle = "Growth Loop quick access",
    homeLoopPendingFormat = "%d ready",
    homeLoopAllDoneLabel = "All done",
    homeLoopCatalogCountFormat = "%d topics",
    homeTertiaryTitle = "Personal growth",
    homeTertiaryViewDetails = "Details",
    homeTertiaryStreakLabel = "Streak",
    homeTertiaryTopicsLabel = "Completed",
    homeTertiaryBadgesLabel = "Badges",
    homeInsightDataInsufficient = "Insufficient data",
    homeInsightDataLow = "Early data",
    homeInsightDataGood = "Sufficient data",
    homeDiscoverySectionTitle = "More to explore",
    homeDiscoveryMoreTitle = "Life areas & milestones",
    homeDiscoveryMoreSubtitleFormat = "%1\$d areas • %2\$d/%3\$d badges unlocked",
    homeDiscoveryViewAchievements = "View all badges & Mind Map in Progress",
    homeEmptyTitle = "No topics available yet",
    homeEmptySubtitle = "Open Explore to inspect your local offline topic library.",
    lessonLearningObjectiveLabel = "Learning Objective",
    lessonWhyItMattersLabel = "Why It Matters",
    lessonMisconceptionLabel = "Common Misconception",
    lessonThinkLabBridgeTitle = "Critical Thinking Drill (Think Lab)",
    lessonThinkLabBridgeSubtitle = "Practice applying this idea to real situations beyond rote recall.",
    lessonDoExperimentNextHint = "Try this 2–5 minute real-life action before or after your Think Check.",
    lessonDecisionOutcomeTitle = "Impact & Bias Breakdown for Your Path",
    lessonReflectSummaryReady = "Topic loop snapshot: Think Check %1\$s • Decision Lab %2\$s • Do Action %3\$s",
    retention = RetentionExperienceStrings(
        reviewSessionTitle = "Adaptive Retention Review",
    reviewStepRetrievalBadge = "1/4 • Active Recall",
    reviewStepMisconceptionBadge = "2/4 • Misconception Check",
    reviewStepScenarioBadge = "3/4 • Apply to Situation",
    reviewStepConfidenceBadge = "4/4 • Confidence Check",
    reviewRetrievalTitle = "Recall the core idea before opening your notes",
    reviewRetrievalInputPlaceholder = "Summarize in 1–2 sentences using your own words (optional)...",
    reviewRetrievalRevealAction = "Reveal Key Takeaways & Self-Check",
    reviewRetrievalTakeawaysHeader = "Verified Key Takeaways",
    reviewRetrievalPriorReflectionHeader = "Your Earlier Reflection Note",
    reviewRetrievalConfirmPrompt = "Were you able to recall the core principle accurately?",
    reviewRetrievalPassOption = "Yes, I recalled the core principle",
    reviewRetrievalMissOption = "Still blurry / needs reinforcement",
    reviewMisconceptionTitle = "Spot Accurate Understanding vs. Misconception",
    reviewMisconceptionCorrectLabel = "Spot on! Core understanding held.",
    reviewMisconceptionTrapLabel = "Needs correction — that is a common misconception or impulse trap.",
    reviewMisconceptionCheckAction = "Check Selection",
    reviewMisconceptionPitfallPrefix = "Common misconception:",
    reviewScenarioTitle = "Apply in a Fresh Situation",
    reviewScenarioOpenPromptHint = "Write 1 sentence describing your concrete move before revealing feedback:",
    reviewScenarioOpenPlaceholder = "How would you apply this principle in real life?",
    reviewScenarioRevealAction = "Compare Insight & Trade-offs",
    reviewScenarioInsightHeader = "Core Transfer Compass",
    reviewScenarioConfirmPrompt = "After checking the trade-offs, how solid is your practical grasp?",
    reviewScenarioAppliedPass = "Clear & ready to apply",
    reviewScenarioAppliedNeedExample = "Unsure — schedule reinforcement",
    reviewConfidenceTitle = "How confident are you in remembering this idea?",
    reviewConfidenceSubtitle = "Your confidence calibrates the next spaced interval transparently without penalties.",
    reviewConfidenceUnsure = "Not Sure",
    reviewConfidenceUnsureHint = "Review again in ~2 days to strengthen",
    reviewConfidenceSteady = "Steady",
    reviewConfidenceSteadyHint = "Gradual schedule starting at ~3 days",
    reviewConfidenceConfident = "Confident",
    reviewConfidenceConfidentHint = "Longer interval starting at ~4 days (when score >=80%)",
    reviewFinishAction = "Save & Schedule Next Review",
    reviewNextStepAction = "Continue to Next Step",
    reviewSummaryTitle = "Retention Schedule Updated",
    reviewSummaryScoreFormat = "Session Retention Score: %d%%",
    reviewSummaryIntervalFormat = "Next interval: %d day(s)",
    reviewSummaryNextDueFormat = "Next scheduled review: %s",
    reviewSummaryRuleNote = "Transparent interval rules: <60% resets to 1 day; repeated confident passes grow up to 30 days.",
    reviewSummaryDoneAction = "Done",
    reviewSummaryOpenLessonAction = "Open Full Topic",
    homeReviewBadge = "ADAPTIVE RETENTION",
    homeReviewDueTitleFormat = "%d topic(s) due for recall",
    homeReviewDueCta = "Start Review",
    homeReviewEmptyTitle = "No reviews scheduled yet",
    homeReviewEmptySubtitle = "Complete your first concept check or topic to build a genuine local review schedule.",
    homeReviewCaughtUpTitle = "All scheduled reviews caught up",
    homeReviewCaughtUpNextFormat = "Next scheduled recall is in %d day(s).",
    homeReviewCaughtUpUnscheduled = "Finish your in-progress topic to activate its review schedule.",
    homeReviewCoveredByFocusFormat = "Your due review topic (%s) is already highlighted in Today's Focus.",
    learnReviewSectionTitle = "Retention & Review Queue",
    learnReviewSectionSubtitle = "Prioritized by due status, weak recall history, then unfinished topics.",
    learnReviewFilterAll = "All Active",
    learnReviewFilterDueOnly = "Due Now",
    learnReviewEmptyTitle = "No topics in review queue yet",
    learnReviewEmptySubtitle = "Start reading a topic, finish a quiz, or explore a Decision Lab to schedule real reviews.",
    learnReviewDueNowBadge = "Due today",
    learnReviewOverdueFormat = "%d day(s) overdue",
    learnReviewBaselineBadge = "Ready for first retention check",
    learnReviewWeakBadge = "Needs reinforcement",
    learnReviewUnfinishedBadge = "Unfinished — complete loop first",
    learnReviewUpcomingFormat = "Due in %d day(s)",
    learnReviewStartCta = "Review (2–3 min)",
    learnReviewContinueCta = "Finish Topic",
    progressRetentionSectionTitle = "Completion, Retention & Mastery",
    progressRetentionSectionSubtitle = "Finishing a topic once starts learning; Mastery requires repeated successful delayed recall.",
    progressStageCompletionLabel = "Completed",
    progressStageRetainedLabel = "Retained",
    progressStageMasteredLabel = "Mastered",
    progressRetentionInProgressLabel = "In Progress",
    progressRetentionReviewedLabel = "Reviewed",
    progressRetentionDueLabel = "Due Now",
    progressRetentionSuccessLabel = "Review Success",
    progressRetentionSuccessEmpty = "No review sessions yet",
    progressRetentionSuccessDenomFormat = "%1\$d%% (%2\$d/%3\$d sessions)",
    progressRetentionTrendLabel = "Over-Time Trend",
    progressRetentionTrendInsufficient = "Complete >=4 review sessions to measure trend",
    progressRetentionTrendUpFormat = "Improving +%d%% vs earlier sessions",
    progressRetentionTrendDownFormat = "Down %d%% — reinforce weak topics",
    progressRetentionTrendSteadyFormat = "Steady (%d%% avg delta)",
    progressRetentionWeakHeader = "Topics Needing Reinforcement",
    progressActivityReviewDone = "Retention Review",
    lessonReviewStatusDue = "This topic is due for an active retention review.",
    lessonReviewStatusUpcomingFormat = "Next retention review scheduled in %d day(s).",
        lessonReviewStartAction = "Retention Review",
    ),
    crossDomain = CrossDomainExperienceStrings(
        knowledgeMapTitle = "Knowledge Connection Map",
        knowledgeMapSubtitle = "Explore how topics across 6 life areas reinforce each other and reflect your real local progress.",
        knowledgeMapOverviewMode = "Full Map",
        knowledgeMapSubgraphMode = "Topic Focus",
        knowledgeMapAllDomainsFilter = "All Domains",
        knowledgeMapStructureBannerFormat = "Catalog Structure: %1\$d topics • %2\$d validated links (%3\$d cross-domain)",
        knowledgeMapPersonalBannerFormat = "Personal Mastery: %1\$d/%2\$d active areas • %3\$d cross-domain bridges built",
        knowledgeMapEmptyPersonalNote = "The knowledge structure is ready to explore. Personal mastery stays at 0 until you complete real study, labs, or reviews.",
        knowledgeMapLegendTitle = "Status & Link Legend",
        knowledgeMapSelectedTopicHeader = "Topic & Connection Inspector",
        knowledgeMapNoSelectionHint = "Tap any topic node on the map or list below to inspect its conceptual links.",
        knowledgeMapIncomingHeader = "Foundations & Incoming Influences",
        knowledgeMapOutgoingHeader = "Transfers & Outgoing Extensions",
        knowledgeMapNoConnectionsForTopic = "No curated connections match the active filter for this topic.",
        knowledgeMapOpenTopicAction = "Open Topic",
        knowledgeMapStartReviewAction = "Retention Review",
        knowledgeMapOpenDecisionLabAction = "Decision Lab",
        knowledgeMapFocusSubgraphAction = "Focus Subgraph",
        knowledgeMapExampleLabel = "Practical Transfer",
        knowledgeMapEvidenceLabel = "Concept Basis",
        knowledgeMapStatusNotStarted = "Not Started",
        knowledgeMapStatusStarted = "Started",
        knowledgeMapStatusCompleted = "Completed Once",
        knowledgeMapStatusReviewed = "Reviewed",
        knowledgeMapStatusRetained = "Retained",
        knowledgeMapStatusMastered = "Mastered",
        knowledgeMapStatusNeedsReinforcement = "Needs Reinforcement",
        relPrerequisite = "Prerequisite",
        relBuildsOn = "Builds On",
        relComplements = "Complements",
        relAppliesTo = "Applies To",
        relContrastsWith = "Contrasts With",
        relCausesOrInfluences = "Influences",
        lessonConnectionsTitle = "Cross-Domain Connections",
        lessonConnectionsSubtitle = "See how this concept transfers to and reinforces other life areas.",
        lessonConnectionsEmpty = "This topic stands on its own without additional curated links right now.",
        lessonConnectionsOpenMapAction = "Inspect in Knowledge Map",
        learnCrossDomainTitle = "Smart Cross-Domain Next Steps",
        learnCrossDomainSubtitle = "Prioritized from due reviews, unfinished work, prerequisites, and conceptual links.",
        learnOpenKnowledgeMapAction = "Open Interactive Knowledge Map",
        progressOpenKnowledgeMapAction = "Open Full Map",
        progressCrossDomainSummaryFormat = "%1\$d active cross-domain bridge(s) across %2\$d curated links",
        progressCrossDomainInsightsTitle = "Cross-Domain Growth Insights",
        progressCrossDomainInsightsSubtitle = "Conservative patterns grounded strictly in your recorded local topic activity.",
        homeKnowledgeMapAction = "Knowledge Map",
        homeKnowledgeMapSubtitleFormat = "%1\$d links across 6 life areas",
    ),
    practical = PracticalApplicationStrings(
        simulatorTitle = "Everyday Decision Simulator",
        simulatorSubtitle = "Clarify the real problem, weigh your priorities, and inspect trade-offs honestly.",
        simulatorOpenAction = "Open Decision Simulator",
        simulatorContextHeader = "Situation & Context",
        simulatorProblemHeader = "Core Problem Statement",
        simulatorProblemCheckPlaceholder = "Summarize the real problem in your own words (optional)...",
        simulatorConstraintsHeader = "Real-World Constraints",
        simulatorFactsHeader = "Known Facts",
        simulatorAssumptionsHeader = "Assumptions to Verify",
        simulatorUncertaintiesHeader = "Uncertain Outcomes",
        simulatorPrioritiesHeader = "1. Select Your Priorities (Max 3)",
        simulatorPrioritiesHint = "Evaluation checks fit against your stated priorities — never a rigid 'objectively right' score.",
        priorityEvidence = "Evidence Accuracy",
        priorityTrust = "Trust & Relationships",
        priorityTimeEnergy = "Time & Energy",
        priorityFinancialSafety = "Financial Safety",
        priorityReversibility = "Easy to Reverse",
        priorityLongTerm = "Long-Term Impact",
        simulatorRiskToleranceHeader = "2. Your Risk Tolerance",
        riskCautious = "Cautious",
        riskBalanced = "Balanced",
        riskExploratory = "Exploratory",
        simulatorOptionsHeader = "3. Compare Options & Consequences",
        simulatorBenefitsLabel = "Potential Benefits",
        simulatorRisksLabel = "Potential Risks",
        simulatorShortTermLabel = "Short-Term",
        simulatorLongTermLabel = "Long-Term",
        simulatorReversibleLabel = "Reversible Effects",
        simulatorHardToReverseLabel = "Hard-to-Reverse Effects",
        simulatorTradeOffLabel = "Core Trade-Off",
        simulatorReasoningHeader = "4. Reasoning & Trade-Off Check",
        simulatorReasoningPlaceholder = "Why does this choice fit your constraints best right now?",
        simulatorTradeOffAckLabel = "I acknowledge the uncertainties and compromises in this path",
        simulatorEvaluationTitle = "Priority Fit & Trade-Off Analysis",
        simulatorReflectionHeader = "5. Reflection & Practical Next Step",
        simulatorReflectionPlaceholder = "What takeaway or safeguard will you carry forward?",
        simulatorSaveButton = "Save Decision Simulation",
        simulatorSavedNotice = "Decision simulation saved locally",
        simulatorLinkedExperimentAction = "Test With Action Experiment",
        simulatorLinkedTopicAction = "Open Related Topic",
        simulatorSwitchScenarioHeader = "Choose a Real-Life Scenario",
        simulatorDisclaimerGeneral = "This simulator trains structured judgment; it never predicts the future or guarantees outcomes.",
        experimentSectionTitle = "Structured Practical Experiments",
        experimentSectionSubtitle = "Plan, run, and evaluate real-world outcomes. Finishing an action never automatically marks a topic mastered.",
        experimentHypothesisLabel = "Hypothesis",
        experimentIntendedActionLabel = "Intended Action",
        experimentDurationLabel = "Duration / Completion Condition",
        experimentMeasureLabel = "Observation Criteria",
        experimentObstaclesLabel = "Expected Obstacles",
        experimentFollowUpLabel = "Follow-Up Guidance",
        experimentStatusPlanned = "Planned",
        experimentStatusStarted = "Started",
        experimentStatusCompleted = "Completed",
        experimentStatusEvaluated = "Evaluated",
        experimentStatusAbandoned = "Paused / Adjusted",
        experimentPlanAction = "Plan",
        experimentStartAction = "Start Now",
        experimentCompleteAction = "Mark Completed",
        experimentEvaluateAction = "Save Outcome Evaluation",
        experimentAbandonAction = "Pause / Adjust",
        experimentReopenAction = "Reopen / Adjust",
        experimentAbandonCalmNote = "Pausing or adjusting an experiment is never a personal failure — it is honest feedback to resize the step.",
        experimentOutcomePlaceholder = "What actually happened in real life?",
        experimentObstaclePlaceholder = "What obstacle appeared (optional)?",
        experimentReflectionPlaceholder = "Brief reflection: what to keep or adjust?",
        experimentAbandonPlaceholder = "Why pause or adjust (optional)...",
        evalHelpfulKeep = "Helpful — keep using",
        evalNeedsAdjustment = "Needs adjustment",
        evalNotSuited = "Not suited right now",
        catDigitalWellbeing = "Digital Wellbeing",
        catLearningTechniques = "Learning Techniques",
        catCommunication = "Communication",
        catFinancialAwareness = "Financial Awareness",
        catProductivity = "Productivity",
        catCriticalThinking = "Critical Thinking",
        catEnvironmentalHabits = "Environmental Habits",
        catProblemSolving = "Problem Solving",
        actionHistoryTitle = "Personal Action History",
        actionHistorySubtitle = "Chronological log of decision simulations, real experiments, and outcome evaluations stored locally.",
        actionHistoryEmptyTitle = "No practical actions recorded yet",
        actionHistoryEmptySubtitle = "Simulate a scenario in Decide or start an experiment in Do to start building real evidence.",
        actionHistoryOpenAction = "Action History",
        actionHistoryFilterAllDomains = "All Areas",
        actionHistoryFilterAllStatuses = "All Statuses",
        actionHistoryRangeAll = "All Time",
        actionHistoryRange7d = "7 Days",
        actionHistoryRange30d = "30 Days",
        progressPracticalTitle = "Practical Application & Real Outcomes",
        progressPracticalSubtitle = "Kept strictly separate from lesson completion and concept retention for honest tracking.",
        progressSimulatedDecisionsLabel = "Simulated Decisions",
        progressPlannedActiveLabel = "Planned / Active",
        progressActionCompletedLabel = "Actions Completed",
        progressEvaluatedOutcomesLabel = "Outcomes Evaluated",
        progressAdjustedPausedLabel = "Adjusted",
        progressPracticalInsightsTitle = "Practical Growth Insights",
        progressPracticalInsightsSubtitle = "Grounded strictly in recorded simulations, experiments, and real obstacles.",
        lessonPracticalSectionTitle = "Everyday Real-Life Application",
        lessonPracticalSectionSubtitle = "Translate this concept into a structured decision simulation and real experiment.",
        mapPracticalHeader = "Linked Scenarios & Experiments",
        homePracticalCueTitle = "Decision Simulator & Action Experiments",
        homePracticalCueSubtitleFormat = "%1\$d real scenarios • %2\$d experiments ready",
    ),
)

fun experienceStringsForLanguage(language: AppLanguage): ExperienceStrings =
    if (language == AppLanguage.EN) EnglishExperienceStrings else IndonesianExperienceStrings

fun greetingByHour(exp: ExperienceStrings, hourOfDay: Int, learnerName: String): String {
    val base = when (hourOfDay) {
        in 4..10 -> exp.greetingMorning
        in 11..16 -> exp.greetingAfternoon
        else -> exp.greetingEvening
    }
    val cleanName = learnerName.trim()
    return if (cleanName.isEmpty()) base else fmt2(exp.greetingPersonalFormat, base, cleanName)
}

fun badgeTitle(exp: ExperienceStrings, id: AchievementId): String = when (id) {
    AchievementId.FIRST_SPARK -> exp.badgeFirstSparkTitle
    AchievementId.QUIZ_SHARPSHOOTER -> exp.badgeQuizSharpTitle
    AchievementId.DECISION_EXPLORER -> exp.badgeDecisionExplorerTitle
    AchievementId.STREAK_RHYTHM -> exp.badgeStreakRhythmTitle
    AchievementId.CROSS_PILLAR -> exp.badgeCrossPillarTitle
    AchievementId.CORE_MASTER -> exp.badgeCoreMasterTitle
}

fun badgeDescription(exp: ExperienceStrings, id: AchievementId): String = when (id) {
    AchievementId.FIRST_SPARK -> exp.badgeFirstSparkDesc
    AchievementId.QUIZ_SHARPSHOOTER -> exp.badgeQuizSharpDesc
    AchievementId.DECISION_EXPLORER -> exp.badgeDecisionExplorerDesc
    AchievementId.STREAK_RHYTHM -> exp.badgeStreakRhythmDesc
    AchievementId.CROSS_PILLAR -> exp.badgeCrossPillarDesc
    AchievementId.CORE_MASTER -> exp.badgeCoreMasterDesc
}

fun rankTitle(exp: ExperienceStrings, level: Int): String = when (level) {
    1 -> exp.rankStarter
    2 -> exp.rankExplorer
    3 -> exp.rankBuilder
    4 -> exp.rankThinker
    else -> exp.rankMaster
}

fun pillarTitle(exp: ExperienceStrings, pillar: GrowthPillar): String = when (pillar) {
    GrowthPillar.DISCOVER -> exp.pillarDiscoverTitle
    GrowthPillar.THINK -> exp.pillarThinkTitle
    GrowthPillar.DECIDE -> exp.pillarDecideTitle
    GrowthPillar.DO -> exp.pillarDoTitle
    GrowthPillar.GROW -> exp.pillarGrowTitle
}

fun pillarDescription(exp: ExperienceStrings, pillar: GrowthPillar): String = when (pillar) {
    GrowthPillar.DISCOVER -> exp.pillarDiscoverDesc
    GrowthPillar.THINK -> exp.pillarThinkDesc
    GrowthPillar.DECIDE -> exp.pillarDecideDesc
    GrowthPillar.DO -> exp.pillarDoDesc
    GrowthPillar.GROW -> exp.pillarGrowDesc
}

fun relationshipTypeLabel(exp: ExperienceStrings, type: com.example.domain.RelationshipType): String = when (type) {
    com.example.domain.RelationshipType.PREREQUISITE -> exp.crossDomain.relPrerequisite
    com.example.domain.RelationshipType.BUILDS_ON -> exp.crossDomain.relBuildsOn
    com.example.domain.RelationshipType.COMPLEMENTS -> exp.crossDomain.relComplements
    com.example.domain.RelationshipType.APPLIES_TO -> exp.crossDomain.relAppliesTo
    com.example.domain.RelationshipType.CONTRASTS_WITH -> exp.crossDomain.relContrastsWith
    com.example.domain.RelationshipType.CAUSES_OR_INFLUENCES -> exp.crossDomain.relCausesOrInfluences
}

fun topicNodeStatusLabel(exp: ExperienceStrings, status: com.example.domain.TopicNodeStatus): String = when (status) {
    com.example.domain.TopicNodeStatus.NOT_STARTED -> exp.crossDomain.knowledgeMapStatusNotStarted
    com.example.domain.TopicNodeStatus.STARTED -> exp.crossDomain.knowledgeMapStatusStarted
    com.example.domain.TopicNodeStatus.COMPLETED -> exp.crossDomain.knowledgeMapStatusCompleted
    com.example.domain.TopicNodeStatus.REVIEWED -> exp.crossDomain.knowledgeMapStatusReviewed
    com.example.domain.TopicNodeStatus.RETAINED -> exp.crossDomain.knowledgeMapStatusRetained
    com.example.domain.TopicNodeStatus.MASTERED -> exp.crossDomain.knowledgeMapStatusMastered
    com.example.domain.TopicNodeStatus.NEEDS_REINFORCEMENT -> exp.crossDomain.knowledgeMapStatusNeedsReinforcement
}

fun practicalPriorityLabel(exp: ExperienceStrings, key: String): String = when (key) {
    com.example.domain.PracticalPriorityKeys.EVIDENCE -> exp.practical.priorityEvidence
    com.example.domain.PracticalPriorityKeys.TRUST_RELATIONSHIP -> exp.practical.priorityTrust
    com.example.domain.PracticalPriorityKeys.TIME_ENERGY -> exp.practical.priorityTimeEnergy
    com.example.domain.PracticalPriorityKeys.FINANCIAL_SAFETY -> exp.practical.priorityFinancialSafety
    com.example.domain.PracticalPriorityKeys.REVERSIBILITY -> exp.practical.priorityReversibility
    com.example.domain.PracticalPriorityKeys.LONG_TERM_IMPACT -> exp.practical.priorityLongTerm
    else -> key
}

fun riskToleranceLabel(exp: ExperienceStrings, level: com.example.model.RiskToleranceLevel): String = when (level) {
    com.example.model.RiskToleranceLevel.CAUTIOUS -> exp.practical.riskCautious
    com.example.model.RiskToleranceLevel.BALANCED -> exp.practical.riskBalanced
    com.example.model.RiskToleranceLevel.EXPLORATORY -> exp.practical.riskExploratory
}

fun experimentStatusLabel(exp: ExperienceStrings, status: com.example.model.ExperimentLifecycleStatus): String = when (status) {
    com.example.model.ExperimentLifecycleStatus.PLANNED -> exp.practical.experimentStatusPlanned
    com.example.model.ExperimentLifecycleStatus.STARTED -> exp.practical.experimentStatusStarted
    com.example.model.ExperimentLifecycleStatus.COMPLETED -> exp.practical.experimentStatusCompleted
    com.example.model.ExperimentLifecycleStatus.EVALUATED -> exp.practical.experimentStatusEvaluated
    com.example.model.ExperimentLifecycleStatus.ABANDONED -> exp.practical.experimentStatusAbandoned
}

fun experimentCategoryLabel(exp: ExperienceStrings, category: com.example.model.ExperimentCategory): String = when (category) {
    com.example.model.ExperimentCategory.DIGITAL_WELLBEING -> exp.practical.catDigitalWellbeing
    com.example.model.ExperimentCategory.LEARNING_TECHNIQUES -> exp.practical.catLearningTechniques
    com.example.model.ExperimentCategory.COMMUNICATION -> exp.practical.catCommunication
    com.example.model.ExperimentCategory.FINANCIAL_AWARENESS -> exp.practical.catFinancialAwareness
    com.example.model.ExperimentCategory.PRODUCTIVITY -> exp.practical.catProductivity
    com.example.model.ExperimentCategory.CRITICAL_THINKING -> exp.practical.catCriticalThinking
    com.example.model.ExperimentCategory.ENVIRONMENTAL_HABITS -> exp.practical.catEnvironmentalHabits
    com.example.model.ExperimentCategory.PROBLEM_SOLVING -> exp.practical.catProblemSolving
}

fun evaluationOutcomeLabel(exp: ExperienceStrings, outcome: com.example.model.ExperimentEvaluationOutcome): String = when (outcome) {
    com.example.model.ExperimentEvaluationOutcome.HELPFUL_KEEP -> exp.practical.evalHelpfulKeep
    com.example.model.ExperimentEvaluationOutcome.NEEDS_ADJUSTMENT -> exp.practical.evalNeedsAdjustment
    com.example.model.ExperimentEvaluationOutcome.NOT_SUITED -> exp.practical.evalNotSuited
}

fun epistemicStatusLabel(
    status: com.example.core.contracts.EpistemicStatus,
    language: AppLanguage,
): String = if (language == AppLanguage.ID) {
    when (status) {
        com.example.core.contracts.EpistemicStatus.FACT -> "Fakta Terverifikasi"
        com.example.core.contracts.EpistemicStatus.INTERPRETATION -> "Interpretasi Beralasan"
        com.example.core.contracts.EpistemicStatus.ASSUMPTION -> "Asumsi Uji"
        com.example.core.contracts.EpistemicStatus.AI_SYNTHESIS -> "Sintesis AI"
        com.example.core.contracts.EpistemicStatus.PRACTICAL_GUIDANCE -> "Panduan Praktis"
    }
} else {
    when (status) {
        com.example.core.contracts.EpistemicStatus.FACT -> "Verified Fact"
        com.example.core.contracts.EpistemicStatus.INTERPRETATION -> "Reasoned Interpretation"
        com.example.core.contracts.EpistemicStatus.ASSUMPTION -> "Working Assumption"
        com.example.core.contracts.EpistemicStatus.AI_SYNTHESIS -> "AI Synthesis"
        com.example.core.contracts.EpistemicStatus.PRACTICAL_GUIDANCE -> "Practical Guidance"
    }
}

fun providerKindLabel(
    kind: com.example.intelligence.IntelligenceProviderKind,
    language: AppLanguage,
): String = if (language == AppLanguage.ID) {
    when (kind) {
        com.example.intelligence.IntelligenceProviderKind.LOCAL_RULE_BASED -> "Mesin Aturan Lokal (Rp0)"
        com.example.intelligence.IntelligenceProviderKind.ON_DEVICE_MODEL -> "Model Lokal Perangkat"
        com.example.intelligence.IntelligenceProviderKind.GEMINI_API -> "Gemini API Resmi"
        com.example.intelligence.IntelligenceProviderKind.EXTERNAL_OFFICIAL_PROVIDER -> "Penyedia AI Eksternal Resmi"
    }
} else {
    when (kind) {
        com.example.intelligence.IntelligenceProviderKind.LOCAL_RULE_BASED -> "Local Rules Engine (Rp0)"
        com.example.intelligence.IntelligenceProviderKind.ON_DEVICE_MODEL -> "On-Device Model"
        com.example.intelligence.IntelligenceProviderKind.GEMINI_API -> "Official Gemini API"
        com.example.intelligence.IntelligenceProviderKind.EXTERNAL_OFFICIAL_PROVIDER -> "Official External AI Provider"
    }
}

fun providerAvailabilityLabel(
    state: com.example.intelligence.ProviderAvailabilityState,
    language: AppLanguage,
): String = if (language == AppLanguage.ID) {
    when (state) {
        com.example.intelligence.ProviderAvailabilityState.READY -> "Siap"
        com.example.intelligence.ProviderAvailabilityState.REQUIRES_SEPARATE_AUTHORIZATION -> "Perlu Token Resmi"
        com.example.intelligence.ProviderAvailabilityState.CONSENT_REQUIRED -> "Butuh Izin"
        com.example.intelligence.ProviderAvailabilityState.NETWORK_REQUIRED -> "Butuh Internet"
        com.example.intelligence.ProviderAvailabilityState.NOT_CONFIGURED -> "Belum Dikonfigurasi"
        com.example.intelligence.ProviderAvailabilityState.UNSUPPORTED_IN_BUILD -> "Belum Didukung"
    }
} else {
    when (state) {
        com.example.intelligence.ProviderAvailabilityState.READY -> "Ready"
        com.example.intelligence.ProviderAvailabilityState.REQUIRES_SEPARATE_AUTHORIZATION -> "Token Required"
        com.example.intelligence.ProviderAvailabilityState.CONSENT_REQUIRED -> "Consent Required"
        com.example.intelligence.ProviderAvailabilityState.NETWORK_REQUIRED -> "Network Required"
        com.example.intelligence.ProviderAvailabilityState.NOT_CONFIGURED -> "Not Configured"
        com.example.intelligence.ProviderAvailabilityState.UNSUPPORTED_IN_BUILD -> "Unsupported"
    }
}

fun cloudSyncStatusLabel(
    status: com.example.sync.CloudSyncStatus,
    language: AppLanguage,
): String = if (language == AppLanguage.ID) {
    when (status) {
        com.example.sync.CloudSyncStatus.DISABLED_LOCAL_ONLY -> "Khusus Lokal (Nonaktif)"
        com.example.sync.CloudSyncStatus.MISSING_CONSENT -> "Menunggu Izin Pengguna"
        com.example.sync.CloudSyncStatus.OWNER_ACTION_REQUIRED -> "Perlu Aktivasi Pemilik"
        com.example.sync.CloudSyncStatus.OFFLINE_QUEUED -> "Antrean Offline"
        com.example.sync.CloudSyncStatus.SYNCED -> "Tersinkronisasi"
        com.example.sync.CloudSyncStatus.ERROR -> "Gagal Sinkronisasi"
    }
} else {
    when (status) {
        com.example.sync.CloudSyncStatus.DISABLED_LOCAL_ONLY -> "Local Only (Disabled)"
        com.example.sync.CloudSyncStatus.MISSING_CONSENT -> "Consent Required"
        com.example.sync.CloudSyncStatus.OWNER_ACTION_REQUIRED -> "Owner Setup Required"
        com.example.sync.CloudSyncStatus.OFFLINE_QUEUED -> "Queued Offline"
        com.example.sync.CloudSyncStatus.SYNCED -> "Synced"
        com.example.sync.CloudSyncStatus.ERROR -> "Sync Error"
    }
}

fun driveBackupStatusLabel(
    status: com.example.sync.DriveBackupStatus,
    language: AppLanguage,
): String = if (language == AppLanguage.ID) {
    when (status) {
        com.example.sync.DriveBackupStatus.NOT_CONFIGURED -> "Belum Dikonfigurasi"
        com.example.sync.DriveBackupStatus.CONFIGURATION_REQUIRED -> "Perlu Perbaikan Konfigurasi"
        com.example.sync.DriveBackupStatus.READY_FOR_AUTHORIZATION -> "Siap Diotorisasi"
        com.example.sync.DriveBackupStatus.AUTHORIZATION_REQUIRED -> "Butuh Otorisasi Drive"
        com.example.sync.DriveBackupStatus.CONNECTED -> "Terhubung (appDataFolder)"
        com.example.sync.DriveBackupStatus.BACKUP_AVAILABLE -> "Cadangan Tersedia"
        com.example.sync.DriveBackupStatus.BACKUP_IN_PROGRESS -> "Sedang Memproses..."
        com.example.sync.DriveBackupStatus.RESTORE_REQUIRES_CONFIRMATION -> "Menunggu Konfirmasi Pulihkan"
        com.example.sync.DriveBackupStatus.CONSENT_REVOKED -> "Izin Dicabut"
        com.example.sync.DriveBackupStatus.OFFLINE -> "Offline"
        com.example.sync.DriveBackupStatus.UNSUPPORTED -> "Tidak Didukung Perangkat"
        com.example.sync.DriveBackupStatus.ERROR -> "Error Koneksi / Integritas"
    }
} else {
    when (status) {
        com.example.sync.DriveBackupStatus.NOT_CONFIGURED -> "Not Configured"
        com.example.sync.DriveBackupStatus.CONFIGURATION_REQUIRED -> "Configuration Required"
        com.example.sync.DriveBackupStatus.READY_FOR_AUTHORIZATION -> "Ready for Authorization"
        com.example.sync.DriveBackupStatus.AUTHORIZATION_REQUIRED -> "Authorization Required"
        com.example.sync.DriveBackupStatus.CONNECTED -> "Connected (appDataFolder)"
        com.example.sync.DriveBackupStatus.BACKUP_AVAILABLE -> "Backup Available"
        com.example.sync.DriveBackupStatus.BACKUP_IN_PROGRESS -> "In Progress..."
        com.example.sync.DriveBackupStatus.RESTORE_REQUIRES_CONFIRMATION -> "Restore Confirmation Required"
        com.example.sync.DriveBackupStatus.CONSENT_REVOKED -> "Consent Revoked"
        com.example.sync.DriveBackupStatus.OFFLINE -> "Offline"
        com.example.sync.DriveBackupStatus.UNSUPPORTED -> "Unsupported on Device"
        com.example.sync.DriveBackupStatus.ERROR -> "Connection / Integrity Error"
    }
}

