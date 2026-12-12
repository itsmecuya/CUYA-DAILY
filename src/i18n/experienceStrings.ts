import type { AchievementId, AppLanguage, GrowthPillar } from '../types/learning';

export interface ExperienceStrings {
  greetingMorning: string;
  greetingAfternoon: string;
  greetingEvening: string;
  greetingPersonalFormat: string;
  heroMissionBadge: string;
  heroContinueBadge: string;
  heroDailyTargetFormat: string;
  streakSectionTitle: string;
  streakDaysFormat: string;
  streakZeroTitle: string;
  streakActiveToday: string;
  streakReadyToday: string;
  streakBestFormat: string;
  dailyInsightTitle: string;
  dailyInsightAction: string;
  homeAchievementsTitle: string;
  homeAchievementsUnlockedFormat: string;
  learnFeaturedHeader: string;
  learnPillarsHeader: string;
  learnAllLessonsHeader: string;
  learnInProgressBadge: string;
  lessonFlowBanner: string;
  lessonInteractiveCheckTitle: string;
  lessonInteractiveCheckReveal: string;
  lessonInteractiveCheckHide: string;
  lessonDiagramStepPrefix: string;
  decisionLabBriefTitle: string;
  decisionLabYourChoiceBadge: string;
  decisionLabExplorePrompt: string;
  decisionLabNotRightOrWrongNote: string;
  celebrationLessonTitle: string;
  celebrationLessonSubtitle: string;
  celebrationQuizTitle: string;
  celebrationQuizSubtitle: string;
  celebrationDismiss: string;
  challengeQuestTitle: string;
  challengeQuestEmptyTitle: string;
  challengeQuestAction: string;
  challengeBadgesHeader: string;
  progressStreakLabel: string;
  progressWeeklyChartTitle: string;
  progressWeeklyChartSubtitle: string;
  progressWeeklyChartEmpty: string;
  progressInsightsTitle: string;
  progressRankFormat: string;
  progressActivitiesCountFormat: string;
  profileLearnerNameLabel: string;
  profileLearnerNamePlaceholder: string;
  profileLearnerNameSave: string;
  profileDailyGoalTitle: string;
  profileDailyGoalOptionFormat: string;
  profileStreakStatLabel: string;
  profileQuizStatLabel: string;
  profileDefaultLearnerName: string;
  badgeFirstSparkTitle: string;
  badgeFirstSparkDesc: string;
  badgeQuizSharpTitle: string;
  badgeQuizSharpDesc: string;
  badgeDecisionExplorerTitle: string;
  badgeDecisionExplorerDesc: string;
  badgeStreakRhythmTitle: string;
  badgeStreakRhythmDesc: string;
  badgeCrossPillarTitle: string;
  badgeCrossPillarDesc: string;
  badgeCoreMasterTitle: string;
  badgeCoreMasterDesc: string;
  badgeUnlockedLabel: string;
  rankStarter: string;
  rankExplorer: string;
  rankBuilder: string;
  rankThinker: string;
  rankMaster: string;
  onboardingNamePrompt: string;
  onboardingGoalPrompt: string;
  platformPositioningBadge: string;
  supportingTagline: string;
  platformIdentityMotto: string;
  pillarDiscoverTitle: string;
  pillarDiscoverDesc: string;
  pillarThinkTitle: string;
  pillarThinkDesc: string;
  pillarDecideTitle: string;
  pillarDecideDesc: string;
  pillarDoTitle: string;
  pillarDoDesc: string;
  pillarGrowTitle: string;
  pillarGrowDesc: string;
  homePillarsTitle: string;
  homePillarsSubtitle: string;
  homeMissionModesTitle: string;
  homeDailyJourneyTitle: string;
  homeTodayCountFormat: string;
  homeVisualDiscoveryTitle: string;
  homeVisualDiscoveryTapReveal: string;
  homeVisualDiscoveryHide: string;
  homeVisualDiscoveryTakeawayLabel: string;
  homeFeaturedExperienceTitle: string;
  exploreAreasSubtitle: string;
  exploreFormatMapBadge: string;
  exploreFormatCompareBadge: string;
  exploreFormatExperimentBadge: string;
  exploreOpenTopicAction: string;
  exploreComparisonHeader: string;
  exploreTryExperimentTitle: string;
  challengeFocusAll: string;
  challengeFocusThink: string;
  challengeFocusDecide: string;
  challengeFocusDo: string;
  challengeThinkLabHeader: string;
  challengeThinkLabSubtitle: string;
  challengeMicroExpHeader: string;
  challengeMicroExpSubtitle: string;
  thinkCheckRevealAction: string;
  thinkCheckHideAction: string;
  thinkIdealInsightLabel: string;
  thinkMarkDoneAction: string;
  thinkCompletedLabel: string;
  thinkFeynmanPlaceholder: string;
  experimentStepsHeader: string;
  experimentNotePlaceholder: string;
  experimentMarkTriedAction: string;
  experimentTriedBadge: string;
  decisionLabStepMapLabel: string;
  decisionLabSituationMapTitle: string;
  decisionLabPathsHeader: string;
  decisionLabReasoningTitle: string;
  decisionLabReasoningSubtitle: string;
  decisionLabReasoningPlaceholder: string;
  decisionLabTagSpeed: string;
  decisionLabTagTrust: string;
  decisionLabTagEvidence: string;
  decisionLabTagSafety: string;
  decisionLabStepConsequences: string;
  decisionLabBiasRadarTitle: string;
  decisionLabOpenReflectionAction: string;
  progressHeatmapTitle: string;
  progressHeatmapSubtitle: string;
  progressHeatmapLess: string;
  progressHeatmapMore: string;
  progressExperimentsCountLabel: string;
  progressThinkCountLabel: string;
  progressTimelineGrowthExperiment: string;
  progressTimelineGrowthThink: string;
  profileGrowthIdentityHeader: string;
  bookmarksSubtitle: string;
  homeContinueTitle: string;
  homeQuickReflectTitle: string;
  homeQuickReflectSubtitle: string;
  homeQuickReflectSavedBadge: string;
  exploreRecommendedHeader: string;
  exploreRecommendedSubtitle: string;
  exploreDeckCounterFormat: string;
  decisionLabCompareTitle: string;
  decisionLabCompareSubtitle: string;
  decisionLabCheckpointSaved: string;
  decisionLabAdvisoryDisclaimer: string;
  progressPillarsTitle: string;
  progressPillarsSubtitle: string;
  progressReflectionsTitle: string;
  progressReflectionsEmpty: string;
  progressInsightStrongestFormat: string;
  progressInsightActiveDaysFormat: string;
  progressInsightEmpty: string;
  profileFocusAreasTitle: string;
  profileFocusAreasSubtitle: string;
  settingsAppInfoSection: string;
  settingsAppVersionLabel: string;
}

export const IndonesianExperienceStrings: ExperienceStrings = {
  greetingMorning: 'Selamat pagi',
  greetingAfternoon: 'Selamat siang',
  greetingEvening: 'Selamat malam',
  greetingPersonalFormat: '%1$s, %2$s',
  heroMissionBadge: 'Misi Pertumbuhan Hari Ini',
  heroContinueBadge: 'Lanjutkan Langkah',
  heroDailyTargetFormat: 'Target %d mnt/hari',
  streakSectionTitle: 'Ritme Pertumbuhan Mingguan',
  streakDaysFormat: '%d hari berturut-turut',
  streakZeroTitle: 'Mulai hari ke-1 Anda hari ini',
  streakActiveToday: 'Aktif hari ini',
  streakReadyToday: 'Siap bergerak hari ini',
  streakBestFormat: 'Rekor terbaik: %d hari',
  dailyInsightTitle: 'Kilas Penemuan Hari Ini',
  dailyInsightAction: 'Buka Topik Terkait',
  homeAchievementsTitle: 'Pencapaian Nyata Anda',
  homeAchievementsUnlockedFormat: '%1$d/%2$d lencana terbuka',
  learnFeaturedHeader: 'Penemuan Pilihan Hari Ini',
  learnPillarsHeader: '6 Area Pengetahuan Hidup',
  learnAllLessonsHeader: 'Jelajahi Topik & Praktik',
  learnInProgressBadge: 'Sedang dijalani',
  lessonFlowBanner: 'Discover → Think → Decide → Do → Grow',
  lessonInteractiveCheckTitle: 'Uji Konteks Nyata',
  lessonInteractiveCheckReveal: 'Lihat Penerapan Nyata',
  lessonInteractiveCheckHide: 'Tutup Penerapan',
  lessonDiagramStepPrefix: 'Gagasan %d',
  decisionLabBriefTitle: 'Peta Situasi Nyata',
  decisionLabYourChoiceBadge: 'Arah Pilihan Anda',
  decisionLabExplorePrompt:
    'Pilih jalur di bawah untuk mengamati alasan, konsekuensi jangka pendek vs. panjang, dan bias kognitif.',
  decisionLabNotRightOrWrongNote:
    'Decision Lab tidak menghakimi benar/salah mutlak — setiap jalur melatih kesadaran trade-off nyata.',
  celebrationLessonTitle: 'Siklus Topik Tuntas!',
  celebrationLessonSubtitle:
    'Satu langkah nyata bertambah di perjalanan pertumbuhan pribadi Anda.',
  celebrationQuizTitle: 'Pemahaman Tajam 100%!',
  celebrationQuizSubtitle: 'Seluruh konsep inti di topik ini berhasil Anda kuasai dengan jernih.',
  celebrationDismiss: 'Lanjutkan',
  challengeQuestTitle: 'Langkah Aksi Berikutnya',
  challengeQuestEmptyTitle: 'Semua Tantangan Tuntas!',
  challengeQuestAction: 'Jalankan Sekarang',
  challengeBadgesHeader: 'Lencana Pertumbuhan Lokal',
  progressStreakLabel: 'Hari Beruntun',
  progressWeeklyChartTitle: 'Konsistensi 7 Hari Terakhir',
  progressWeeklyChartSubtitle:
    'Dihitung langsung dari seluruh eksplorasi, Think Lab, Decision Lab, dan eksperimen di perangkat.',
  progressWeeklyChartEmpty:
    'Belum ada aktivitas 7 hari terakhir. Selesaikan penemuan, Think Lab, Decision Lab, atau eksperimen pertama Anda.',
  progressInsightsTitle: 'Tahap Pertumbuhan Pribadi',
  progressRankFormat: 'Tahap %1$d • %2$s',
  progressActivitiesCountFormat: '%d aksi & sesi tercatat',
  profileLearnerNameLabel: 'Nama Panggilan Lokal (Opsional)',
  profileLearnerNamePlaceholder: 'Contoh: Surya',
  profileLearnerNameSave: 'Simpan',
  profileDailyGoalTitle: 'Target Fokus Harian',
  profileDailyGoalOptionFormat: '%d mnt',
  profileStreakStatLabel: 'Streak Aktif',
  profileQuizStatLabel: 'Think Check',
  profileDefaultLearnerName: 'Penjelajah Mandiri',
  badgeFirstSparkTitle: 'Percikan Pertama',
  badgeFirstSparkDesc: 'Selesaikan 1 topik hingga tuntas.',
  badgeQuizSharpTitle: 'Nalar Tajam',
  badgeQuizSharpDesc: 'Raih skor 100% pada satu cek pemahaman.',
  badgeDecisionExplorerTitle: 'Arsitek Keputusan',
  badgeDecisionExplorerDesc: 'Uji 3 skenario di Decision Lab.',
  badgeStreakRhythmTitle: 'Ritme 3 Hari',
  badgeStreakRhythmDesc: 'Aktif bertumbuh minimal 3 hari berturut-turut.',
  badgeCrossPillarTitle: 'Lintas Area Hidup',
  badgeCrossPillarDesc: 'Eksplorasi minimal 3 area pengetahuan.',
  badgeCoreMasterTitle: 'Penguasaan Penuh',
  badgeCoreMasterDesc: 'Tuntaskan seluruh 12 topik inti.',
  badgeUnlockedLabel: 'Terbuka',
  rankStarter: 'Penjelajah Baru',
  rankExplorer: 'Pembangun Rutinitas',
  rankBuilder: 'Perangkai Wawasan',
  rankThinker: 'Pemikir Sistemik',
  rankMaster: 'Penggerak Harian',
  onboardingNamePrompt: 'Bagaimana kami menyapa Anda? (Opsional, tersimpan lokal)',
  onboardingGoalPrompt: 'Target waktu bertumbuh harian',
  platformPositioningBadge: 'EVERYDAY GROWTH PLATFORM',
  supportingTagline: 'Make Every Day Count.',
  platformIdentityMotto: 'Jangan hanya tahu sesuatu — jadilah pribadi yang terus bertumbuh.',
  pillarDiscoverTitle: 'Discover',
  pillarDiscoverDesc: 'Pahami ide penting lewat konsep visual & perbandingan.',
  pillarThinkTitle: 'Think',
  pillarThinkDesc: 'Uji klaim, sudut pandang, dan kejernihan nalar.',
  pillarDecideTitle: 'Decide',
  pillarDecideDesc: 'Simulasikan dilema nyata dan kenali bias Anda.',
  pillarDoTitle: 'Do',
  pillarDoDesc: 'Terapkan lewat eksperimen mikro 2–5 menit.',
  pillarGrowTitle: 'Grow',
  pillarGrowDesc: 'Bangun konsistensi nyata dan refleksi pribadi.',
  homePillarsTitle: '5 Pilar Pertumbuhan Harian',
  homePillarsSubtitle: 'Pilih cara bertumbuh yang paling cocok untuk momen Anda hari ini.',
  homeMissionModesTitle: 'Ganti Fokus Misi',
  homeDailyJourneyTitle: 'Perjalanan Hari Ini',
  homeTodayCountFormat: '%d aksi hari ini',
  homeVisualDiscoveryTitle: 'Penemuan Visual Hari Ini',
  homeVisualDiscoveryTapReveal: 'Ketuk untuk buka penerapan praktis',
  homeVisualDiscoveryHide: 'Tutup penerapan',
  homeVisualDiscoveryTakeawayLabel: 'Aksi Cepat yang Bisa Dipakai',
  homeFeaturedExperienceTitle: 'Pengalaman Pilihan',
  exploreAreasSubtitle: 'Setiap area melatih kejelasan berpikir, keputusan, dan tindakan nyata.',
  exploreFormatMapBadge: 'Peta Konsep',
  exploreFormatCompareBadge: 'Perbandingan',
  exploreFormatExperimentBadge: 'Eksperimen',
  exploreOpenTopicAction: 'Jelajahi Topik',
  exploreComparisonHeader: 'Insting Cepat vs. Langkah Sadar',
  exploreTryExperimentTitle: 'Coba di Dunia Nyata',
  challengeFocusAll: 'Semua Aksi',
  challengeFocusThink: 'Think Labs',
  challengeFocusDecide: 'Decision Labs',
  challengeFocusDo: 'Eksperimen Do',
  challengeThinkLabHeader: 'Laboratorium Berpikir Kritis',
  challengeThinkLabSubtitle:
    'Bukan hafalan — latih verifikasi klaim, dua sudut pandang, perangkap logika, dan penjelasan Feynman.',
  challengeMicroExpHeader: 'Eksperimen Mikro Harian',
  challengeMicroExpSubtitle:
    'Tindakan kecil 2–5 menit untuk mengubah wawasan menjadi kebiasaan nyata.',
  thinkCheckRevealAction: 'Bandingkan dengan Wawasan Kunci',
  thinkCheckHideAction: 'Sembunyikan Wawasan',
  thinkIdealInsightLabel: 'Wawasan Nalar Kunci',
  thinkMarkDoneAction: 'Tandai Selesai Dilatih',
  thinkCompletedLabel: 'Terlatih',
  thinkFeynmanPlaceholder: 'Tulis penjelasan Anda dengan bahasa sederhana...',
  experimentStepsHeader: 'Langkah Aksi 2–5 Menit',
  experimentNotePlaceholder: 'Catatan singkat setelah mencoba (opsional)...',
  experimentMarkTriedAction: 'Tandai Sudah Dicoba',
  experimentTriedBadge: 'Sudah Dicoba',
  decisionLabStepMapLabel: '1. Peta Situasi • 2. Pilih Jalur • 3. Analisis Dampak',
  decisionLabSituationMapTitle: 'Simpul Ketegangan Keputusan',
  decisionLabPathsHeader: 'Jalur Tindakan Tersedia',
  decisionLabReasoningTitle: 'Apa yang Mendorong Pilihan Anda?',
  decisionLabReasoningSubtitle:
    'Tandai pemicu utama atau tulis alasan 1 baris sebelum melihat dampak lengkap.',
  decisionLabReasoningPlaceholder: 'Alasan singkat Anda (opsional)...',
  decisionLabTagSpeed: 'Kecepatan',
  decisionLabTagTrust: 'Kepercayaan Jangka Panjang',
  decisionLabTagEvidence: 'Bukti & Fakta',
  decisionLabTagSafety: 'Ruang Aman',
  decisionLabStepConsequences: 'Konsekuensi Jangka Pendek vs. Jangka Panjang',
  decisionLabBiasRadarTitle: 'Radar Bias Kognitif',
  decisionLabOpenReflectionAction: 'Catat Pelajaran ke Refleksi',
  progressHeatmapTitle: 'Peta Konsistensi 28 Hari',
  progressHeatmapSubtitle:
    'Jejak nyata 4 minggu terakhir dari seluruh aktivitas Anda di perangkat.',
  progressHeatmapLess: 'Sunyi',
  progressHeatmapMore: 'Aktif',
  progressExperimentsCountLabel: 'Eksperimen',
  progressThinkCountLabel: 'Think Labs',
  progressTimelineGrowthExperiment: 'Eksperimen Mikro',
  progressTimelineGrowthThink: 'Think Lab',
  profileGrowthIdentityHeader: 'Identitas Pertumbuhan Pribadi',
  bookmarksSubtitle: 'Kumpulan topik, peta konsep, dan eksperimen yang ingin Anda kunjungi lagi.',
  homeContinueTitle: 'Lanjutkan Langkah Anda',
  homeQuickReflectTitle: 'Refleksi Singkat Hari Ini',
  homeQuickReflectSubtitle: 'Catat satu gagasan praktis yang ingin Anda bawa ke hari ini.',
  homeQuickReflectSavedBadge: 'Tersimpan di %s',
  exploreRecommendedHeader: 'Rekomendasi Untuk Anda',
  exploreRecommendedSubtitle: 'Disaring dari area fokus pilihan dan progres lokal Anda.',
  exploreDeckCounterFormat: '%1$d / %2$d',
  decisionLabCompareTitle: 'Bandingkan Dua Jalur',
  decisionLabCompareSubtitle:
    'Amati perbedaan pertimbangan, konsekuensi, dan potensi bias antar dua opsi.',
  decisionLabCheckpointSaved: 'Pertimbangan tersimpan aman di perangkat',
  decisionLabAdvisoryDisclaimer:
    'Simulasi ini adalah latihan kesadaran keputusan, bukan nasihat profesional atau kepastian hasil.',
  progressPillarsTitle: 'Perkembangan 5 Pilar Pertumbuhan',
  progressPillarsSubtitle:
    'Dihitung langsung dari topik tuntas, Think Labs, Decision Lab, eksperimen, dan refleksi.',
  progressReflectionsTitle: 'Jurnal Refleksi Pribadi',
  progressReflectionsEmpty:
    'Belum ada refleksi tersimpan. Tulis catatan di akhir topik atau lewat Refleksi Singkat di Beranda.',
  progressInsightStrongestFormat: 'Area teraktif saat ini: %s',
  progressInsightActiveDaysFormat: '%d hari bertumbuh aktif tercatat di perangkat ini.',
  progressInsightEmpty:
    'Selesaikan satu penemuan atau eksperimen 2 menit untuk memunculkan wawasan nyata Anda.',
  profileFocusAreasTitle: 'Area Fokus Pribadi (Maks. 3)',
  profileFocusAreasSubtitle:
    'Memprioritaskan rekomendasi di halaman Eksplorasi dan tersimpan privat secara lokal.',
  settingsAppInfoSection: 'Tentang Aplikasi',
  settingsAppVersionLabel: 'v1.0.0 • Offline (Rp0)',
};

export const EnglishExperienceStrings: ExperienceStrings = {
  greetingMorning: 'Good morning',
  greetingAfternoon: 'Good afternoon',
  greetingEvening: 'Good evening',
  greetingPersonalFormat: '%1$s, %2$s',
  heroMissionBadge: "Today's Growth Mission",
  heroContinueBadge: 'Continue Step',
  heroDailyTargetFormat: '%d min/day goal',
  streakSectionTitle: 'Weekly Growth Rhythm',
  streakDaysFormat: '%d-day streak',
  streakZeroTitle: 'Start Day 1 today',
  streakActiveToday: 'Active today',
  streakReadyToday: 'Ready to grow today',
  streakBestFormat: 'Best streak: %d days',
  dailyInsightTitle: "Today's Discovery Spark",
  dailyInsightAction: 'Open Source Topic',
  homeAchievementsTitle: 'Real Milestones',
  homeAchievementsUnlockedFormat: '%1$d/%2$d badges unlocked',
  learnFeaturedHeader: 'Featured Discovery Today',
  learnPillarsHeader: '6 Everyday Life Areas',
  learnAllLessonsHeader: 'Topics & Practice Library',
  learnInProgressBadge: 'In progress',
  lessonFlowBanner: 'Discover → Think → Decide → Do → Grow',
  lessonInteractiveCheckTitle: 'Real-World Checkpoint',
  lessonInteractiveCheckReveal: 'Reveal Practical Case',
  lessonInteractiveCheckHide: 'Hide Practical Case',
  lessonDiagramStepPrefix: 'Idea %d',
  decisionLabBriefTitle: 'Situation Map',
  decisionLabYourChoiceBadge: 'Your Chosen Path',
  decisionLabExplorePrompt:
    'Pick a path below to inspect your reasoning, short vs. long-term consequences, and cognitive biases.',
  decisionLabNotRightOrWrongNote:
    'Decision Lab avoids rigid right/wrong scores — every path sharpens real trade-off awareness.',
  celebrationLessonTitle: 'Growth Loop Complete!',
  celebrationLessonSubtitle: 'Another meaningful step added to your personal growth rhythm.',
  celebrationQuizTitle: '100% Sharp Understanding!',
  celebrationQuizSubtitle: 'You nailed every core idea in this concept check.',
  celebrationDismiss: 'Continue',
  challengeQuestTitle: 'Next Suggested Action',
  challengeQuestEmptyTitle: 'All Actions Complete!',
  challengeQuestAction: 'Launch Action',
  challengeBadgesHeader: 'Local Growth Badges',
  progressStreakLabel: 'Day Streak',
  progressWeeklyChartTitle: 'Last 7 Days Consistency',
  progressWeeklyChartSubtitle:
    'Computed directly from every discovery, Think Lab, Decision Lab, and experiment saved locally.',
  progressWeeklyChartEmpty:
    'No activity recorded over the last 7 days yet. Try a discovery, Think Lab, Decision Lab, or micro-experiment to begin.',
  progressInsightsTitle: 'Personal Growth Stage',
  progressRankFormat: 'Stage %1$d • %2$s',
  progressActivitiesCountFormat: '%d actions & sessions logged',
  profileLearnerNameLabel: 'Local Nickname (Optional)',
  profileLearnerNamePlaceholder: 'e.g. Alex',
  profileLearnerNameSave: 'Save',
  profileDailyGoalTitle: 'Daily Growth Target',
  profileDailyGoalOptionFormat: '%d min',
  profileStreakStatLabel: 'Active Streak',
  profileQuizStatLabel: 'Think Checks',
  profileDefaultLearnerName: 'Independent Explorer',
  badgeFirstSparkTitle: 'First Spark',
  badgeFirstSparkDesc: 'Complete your first growth topic loop.',
  badgeQuizSharpTitle: 'Sharp Mind',
  badgeQuizSharpDesc: 'Score 100% on any concept check.',
  badgeDecisionExplorerTitle: 'Decision Architect',
  badgeDecisionExplorerDesc: 'Simulate 3 Decision Lab scenarios.',
  badgeStreakRhythmTitle: '3-Day Rhythm',
  badgeStreakRhythmDesc: 'Stay active across 3 consecutive days.',
  badgeCrossPillarTitle: 'Cross-Area Explorer',
  badgeCrossPillarDesc: 'Engage with at least 3 life knowledge areas.',
  badgeCoreMasterTitle: 'Core Mastery',
  badgeCoreMasterDesc: 'Complete all 12 core growth topics.',
  badgeUnlockedLabel: 'Unlocked',
  rankStarter: 'Curious Explorer',
  rankExplorer: 'Daily Builder',
  rankBuilder: 'Insight Weaver',
  rankThinker: 'Systems Thinker',
  rankMaster: 'Everyday Grower',
  onboardingNamePrompt: 'How should we greet you? (Optional, saved locally)',
  onboardingGoalPrompt: 'Daily growth focus target',
  platformPositioningBadge: 'EVERYDAY GROWTH PLATFORM',
  supportingTagline: 'Make Every Day Count.',
  platformIdentityMotto: "Don't just learn something. Become something.",
  pillarDiscoverTitle: 'Discover',
  pillarDiscoverDesc: 'Grasp meaningful ideas via visual maps & comparisons.',
  pillarThinkTitle: 'Think',
  pillarThinkDesc: 'Test claims, weigh perspectives, and sharpen judgment.',
  pillarDecideTitle: 'Decide',
  pillarDecideDesc: 'Simulate real-life dilemmas and spot hidden biases.',
  pillarDoTitle: 'Do',
  pillarDoDesc: 'Turn insight into a 2–5 minute real micro-experiment.',
  pillarGrowTitle: 'Grow',
  pillarGrowDesc: 'Build honest daily consistency and private reflection.',
  homePillarsTitle: '5 Core Growth Pillars',
  homePillarsSubtitle: 'Pick the growth mode that fits your moment today.',
  homeMissionModesTitle: 'Switch Mission Mode',
  homeDailyJourneyTitle: 'Your Daily Journey',
  homeTodayCountFormat: '%d actions today',
  homeVisualDiscoveryTitle: 'Daily Visual Discovery',
  homeVisualDiscoveryTapReveal: 'Tap to reveal practical takeaway',
  homeVisualDiscoveryHide: 'Hide takeaway',
  homeVisualDiscoveryTakeawayLabel: 'Real-Life Move',
  homeFeaturedExperienceTitle: 'Featured Experience',
  exploreAreasSubtitle: 'Each life area builds sharper thinking, wiser choices, and real habits.',
  exploreFormatMapBadge: 'Concept Map',
  exploreFormatCompareBadge: 'Comparison',
  exploreFormatExperimentBadge: 'Experiment',
  exploreOpenTopicAction: 'Explore Topic',
  exploreComparisonHeader: 'Default Habit vs. Intentional Move',
  exploreTryExperimentTitle: 'Try This in Real Life',
  challengeFocusAll: 'All Actions',
  challengeFocusThink: 'Think Labs',
  challengeFocusDecide: 'Decision Labs',
  challengeFocusDo: 'Do Experiments',
  challengeThinkLabHeader: 'Critical Thinking Labs',
  challengeThinkLabSubtitle:
    'Not rote trivia — practice verifying claims, two-sided framing, logic traps, and Feynman clarity.',
  challengeMicroExpHeader: 'Daily Micro-Experiments',
  challengeMicroExpSubtitle: 'Concrete 2–5 minute actions that turn reading into lived behavior.',
  thinkCheckRevealAction: 'Compare Key Insight',
  thinkCheckHideAction: 'Hide Insight',
  thinkIdealInsightLabel: 'Key Reasoning Takeaway',
  thinkMarkDoneAction: 'Mark Practiced',
  thinkCompletedLabel: 'Practiced',
  thinkFeynmanPlaceholder: 'Write your plain-language explanation...',
  experimentStepsHeader: '2–5 Min Action Steps',
  experimentNotePlaceholder: 'Quick note after trying it (optional)...',
  experimentMarkTriedAction: 'Mark Tried Today',
  experimentTriedBadge: 'Tried Today',
  decisionLabStepMapLabel: '1. Map Situation • 2. Choose Path • 3. Inspect Impact',
  decisionLabSituationMapTitle: 'Decision Tension Map',
  decisionLabPathsHeader: 'Choose Your Path',
  decisionLabReasoningTitle: "What's Driving Your Choice?",
  decisionLabReasoningSubtitle:
    'Pick your main driver or add a 1-line rationale before inspecting full consequences.',
  decisionLabReasoningPlaceholder: 'Optional 1-line rationale...',
  decisionLabTagSpeed: 'Speed',
  decisionLabTagTrust: 'Long-Term Trust',
  decisionLabTagEvidence: 'Evidence First',
  decisionLabTagSafety: 'Safety Buffer',
  decisionLabStepConsequences: 'Short-Term vs. Long-Term Consequences',
  decisionLabBiasRadarTitle: 'Cognitive Bias Radar',
  decisionLabOpenReflectionAction: 'Carry Insight to Reflection',
  progressHeatmapTitle: '28-Day Consistency Heatmap',
  progressHeatmapSubtitle: 'Your real 4-week daily rhythm across every offline pillar.',
  progressHeatmapLess: 'Quiet',
  progressHeatmapMore: 'Active',
  progressExperimentsCountLabel: 'Experiments',
  progressThinkCountLabel: 'Think Labs',
  progressTimelineGrowthExperiment: 'Micro-Experiment',
  progressTimelineGrowthThink: 'Think Lab',
  profileGrowthIdentityHeader: 'Personal Growth Identity',
  bookmarksSubtitle: 'Topics, visual maps, and experiments saved for deeper revisits.',
  homeContinueTitle: 'Continue Where You Left Off',
  homeQuickReflectTitle: "Today's Quick Reflection",
  homeQuickReflectSubtitle: 'Capture one practical idea you want to carry into today.',
  homeQuickReflectSavedBadge: 'Saved to %s',
  exploreRecommendedHeader: 'Recommended For You',
  exploreRecommendedSubtitle: 'Personalized from your chosen focus areas and local progress.',
  exploreDeckCounterFormat: '%1$d / %2$d',
  decisionLabCompareTitle: 'Compare Two Paths Side-by-Side',
  decisionLabCompareSubtitle:
    'Inspect how rationale, consequences, and cognitive biases shift across options.',
  decisionLabCheckpointSaved: 'Reasoning checkpoint saved locally',
  decisionLabAdvisoryDisclaimer:
    'This simulation is a judgment exercise, not professional advice or a guaranteed outcome.',
  progressPillarsTitle: 'Five-Pillar Growth Development',
  progressPillarsSubtitle:
    'Computed directly from your completed topics, Think Labs, Decision Labs, experiments, and reflections.',
  progressReflectionsTitle: 'Personal Reflection Journal',
  progressReflectionsEmpty:
    'No reflections saved yet. Capture a note at the end of a topic or from Today’s Quick Reflection on Home.',
  progressInsightStrongestFormat: 'Most active area right now: %s',
  progressInsightActiveDaysFormat: '%d active growth days recorded on this device.',
  progressInsightEmpty:
    'Complete one discovery or 2-minute experiment to unlock real journey insights.',
  profileFocusAreasTitle: 'Personal Focus Areas (Max 3)',
  profileFocusAreasSubtitle:
    'Shapes recommendations on Explore and remains strictly private on your device.',
  settingsAppInfoSection: 'About Application',
  settingsAppVersionLabel: 'v1.0.0 • Offline (Rp0)',
};

export function experienceStringsForLanguage(language: AppLanguage): ExperienceStrings {
  return language === 'en' ? EnglishExperienceStrings : IndonesianExperienceStrings;
}

export function greetingByHour(
  exp: ExperienceStrings,
  hourOfDay: number,
  learnerName: string,
): string {
  const base =
    hourOfDay >= 4 && hourOfDay <= 10
      ? exp.greetingMorning
      : hourOfDay >= 11 && hourOfDay <= 16
        ? exp.greetingAfternoon
        : exp.greetingEvening;
  const cleanName = learnerName.trim();
  if (!cleanName) return base;
  return exp.greetingPersonalFormat.replace('%1$s', base).replace('%2$s', cleanName);
}

export function badgeTitle(exp: ExperienceStrings, id: AchievementId): string {
  switch (id) {
    case 'FIRST_SPARK':
      return exp.badgeFirstSparkTitle;
    case 'QUIZ_SHARPSHOOTER':
      return exp.badgeQuizSharpTitle;
    case 'DECISION_EXPLORER':
      return exp.badgeDecisionExplorerTitle;
    case 'STREAK_RHYTHM':
      return exp.badgeStreakRhythmTitle;
    case 'CROSS_PILLAR':
      return exp.badgeCrossPillarTitle;
    case 'CORE_MASTER':
      return exp.badgeCoreMasterTitle;
  }
}

export function badgeDescription(exp: ExperienceStrings, id: AchievementId): string {
  switch (id) {
    case 'FIRST_SPARK':
      return exp.badgeFirstSparkDesc;
    case 'QUIZ_SHARPSHOOTER':
      return exp.badgeQuizSharpDesc;
    case 'DECISION_EXPLORER':
      return exp.badgeDecisionExplorerDesc;
    case 'STREAK_RHYTHM':
      return exp.badgeStreakRhythmDesc;
    case 'CROSS_PILLAR':
      return exp.badgeCrossPillarDesc;
    case 'CORE_MASTER':
      return exp.badgeCoreMasterDesc;
  }
}

export function rankTitle(exp: ExperienceStrings, level: number): string {
  switch (level) {
    case 1:
      return exp.rankStarter;
    case 2:
      return exp.rankExplorer;
    case 3:
      return exp.rankBuilder;
    case 4:
      return exp.rankThinker;
    default:
      return exp.rankMaster;
  }
}

export function pillarTitle(exp: ExperienceStrings, pillar: GrowthPillar): string {
  switch (pillar) {
    case 'DISCOVER':
      return exp.pillarDiscoverTitle;
    case 'THINK':
      return exp.pillarThinkTitle;
    case 'DECIDE':
      return exp.pillarDecideTitle;
    case 'DO':
      return exp.pillarDoTitle;
    case 'GROW':
      return exp.pillarGrowTitle;
  }
}

export function pillarDescription(exp: ExperienceStrings, pillar: GrowthPillar): string {
  switch (pillar) {
    case 'DISCOVER':
      return exp.pillarDiscoverDesc;
    case 'THINK':
      return exp.pillarThinkDesc;
    case 'DECIDE':
      return exp.pillarDecideDesc;
    case 'DO':
      return exp.pillarDoDesc;
    case 'GROW':
      return exp.pillarGrowDesc;
  }
}
