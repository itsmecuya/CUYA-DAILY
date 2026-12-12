import type { AppLanguage } from '../types/learning';

export interface AppStrings {
  appName: string;
  tagline: string;
  developerCredit: string;
  learningPrinciple: string;
  navHome: string;
  navLearn: string;
  navChallenge: string;
  navProgress: string;
  navProfile: string;
  backCd: string;
  offlineBadgeTitle: string;
  offlineBadgeSubtitle: string;
  loadingMessage: string;
  retryLabel: string;
  emptySearchTitle: string;
  emptySearchSubtitle: string;
  emptyBookmarksTitle: string;
  emptyBookmarksSubtitle: string;
  emptyHistoryTitle: string;
  emptyHistorySubtitle: string;
  errorLoadTitle: string;
  errorLoadFallback: string;
  minutesReadFormat: string;
  completedLabel: string;
  addBookmarkCd: string;
  removeBookmarkCd: string;
  undoLabel: string;
  quizScoreLabelFormat: string;
  quizCountFormat: string;
  decisionLabBadge: string;
  themeLight: string;
  themeDark: string;
  themeSystem: string;
  languageIndonesian: string;
  languageEnglish: string;
  onboardingSkip: string;
  onboardingNext: string;
  onboardingBack: string;
  onboardingStartLearning: string;
  onboardingWelcomeTitle: string;
  onboardingWelcomeBody: string;
  onboardingSetupTitle: string;
  onboardingSetupSubtitle: string;
  onboardingLanguageLabel: string;
  onboardingThemeLabel: string;
  onboardingIntroTitle: string;
  onboardingPillarConceptTitle: string;
  onboardingPillarConceptBody: string;
  onboardingPillarQuizTitle: string;
  onboardingPillarQuizBody: string;
  onboardingPillarDecisionTitle: string;
  onboardingPillarDecisionBody: string;
  homeGreetingTitle: string;
  homeGreetingSubtitle: string;
  homeRecommendedTitle: string;
  homeDecisionSpotlightTitle: string;
  homeDecisionSpotlightSubtitle: string;
  homeQuickNavTitle: string;
  homeCategoriesTitle: string;
  homeStartLessonAction: string;
  homeContinueLessonAction: string;
  homeOpenDecisionLabAction: string;
  homeProgressOverviewTitle: string;
  homeProgressSummaryFormat: string;
  homeSavedBookmarksAction: string;
  homeBrowseCatalogAction: string;
  homeOpenChallengesAction: string;
  homeBookmarksCountFormat: string;
  homeSettingsCd: string;
  homeBookmarksCd: string;
  learnTitle: string;
  learnSearchPlaceholder: string;
  learnClearSearchCd: string;
  learnAllCategories: string;
  learnClearFilters: string;
  learnLessonsCountFormat: string;
  learnEmptyCatalogTitle: string;
  learnEmptyCatalogSubtitle: string;
  lessonNotFoundTitle: string;
  lessonNotFoundSubtitle: string;
  lessonStageLearn: string;
  lessonStageQuiz: string;
  lessonStageDecisionLab: string;
  lessonStageReflect: string;
  lessonPracticalExampleLabel: string;
  lessonKeyTakeawaysTitle: string;
  lessonReferencesTitle: string;
  lessonProceedToQuiz: string;
  lessonQuizTitle: string;
  lessonQuizInstruction: string;
  lessonQuizSubmit: string;
  lessonQuizAnsweredFormat: string;
  lessonQuizRetry: string;
  lessonQuizResultFormat: string;
  lessonQuizExplanationLabel: string;
  lessonProceedToDecisionLab: string;
  lessonDecisionEmptyTitle: string;
  lessonDecisionEmptySubtitle: string;
  lessonDecisionQuestionLabel: string;
  lessonDecisionRationaleTitle: string;
  lessonDecisionConsequencesTitle: string;
  lessonDecisionAlternativeTitle: string;
  lessonDecisionBiasesTitle: string;
  lessonProceedToReflect: string;
  lessonReflectTitle: string;
  lessonReflectPlaceholder: string;
  lessonSaveReflection: string;
  lessonReflectionSaved: string;
  lessonMarkCompleted: string;
  lessonAlreadyCompleted: string;
  lessonCompletedBannerTitle: string;
  lessonCompletedBannerBody: string;
  challengeTitle: string;
  challengeSubtitle: string;
  challengeFilterAll: string;
  challengeFilterPendingQuiz: string;
  challengeFilterPendingDecision: string;
  challengeFilterCompleted: string;
  challengeQuizDone: string;
  challengeQuizPending: string;
  challengeDecisionDone: string;
  challengeDecisionPending: string;
  challengeTakeQuizAction: string;
  challengeOpenDecisionAction: string;
  challengeReviewAction: string;
  challengeSummaryFormat: string;
  challengeEmptyTitle: string;
  challengeEmptySubtitle: string;
  progressTitle: string;
  progressMasteryTitle: string;
  progressMasterySubtitle: string;
  progressCategoryMasteryTitle: string;
  progressHistoryTitle: string;
  progressActivityLessonDone: string;
  progressActivityQuizDone: string;
  progressActivityDecisionDone: string;
  progressActivityReflectionSaved: string;
  progressClearPrivateData: string;
  bookmarksTitle: string;
  bookmarksUndoBannerFormat: string;
  bookmarksClearFilterAction: string;
  bookmarksExploreAction: string;
  profileTitle: string;
  profileLocalBadge: string;
  profileSubtitle: string;
  profileCompletedStatLabel: string;
  profileBookmarksStatLabel: string;
  profileQuickActionsTitle: string;
  profileOpenBookmarks: string;
  profileOpenProgress: string;
  profileOpenSettings: string;
  profilePrivacyGuaranteeTitle: string;
  profilePrivacyGuaranteeBody: string;
  settingsTitle: string;
  settingsAppearanceSection: string;
  settingsLanguageSection: string;
  settingsReaderFontSection: string;
  settingsFontPreviewSample: string;
  settingsFontScaleValueFormat: string;
  settingsPrivacySection: string;
  settingsOnlineExplorerTitle: string;
  settingsOnlineExplorerSubtitle: string;
  settingsAiCompanionTitle: string;
  settingsAiCompanionSubtitle: string;
  settingsResetPreferences: string;
  settingsPreferencesResetNotice: string;
  settingsDeletePrivateData: string;
  privateDataClearedNotice: string;
  settingsDeleteDialogTitle: string;
  settingsDeleteDialogBody: string;
  settingsDeleteDialogConfirm: string;
  settingsDeleteDialogCancel: string;
}

export const IndonesianAppStrings: AppStrings = {
  appName: 'CUYA DAILY',
  tagline: 'Discover. Think. Do. Grow.',
  developerCredit: 'SURYA ALFARIZKY — ITSME.CUYA',
  learningPrinciple: 'Discover → Think → Decide → Do → Grow',
  navHome: 'Beranda',
  navLearn: 'Eksplorasi',
  navChallenge: 'Tantangan',
  navProgress: 'Progres',
  navProfile: 'Profil',
  backCd: 'Kembali',
  offlineBadgeTitle: 'Mode Offline Aktif',
  offlineBadgeSubtitle:
    'Seluruh penemuan, tantangan berpikir, eksperimen harian, dan Decision Lab tersimpan lokal tanpa login atau kuota internet.',
  loadingMessage: 'Menyiapkan ruang bertumbuh lokal...',
  retryLabel: 'Coba Lagi',
  emptySearchTitle: 'Topik tidak ditemukan',
  emptySearchSubtitle:
    'Coba kata kunci lain atau hapus filter area untuk melihat seluruh topik penemuan offline.',
  emptyBookmarksTitle: 'Belum ada penemuan tersimpan',
  emptyBookmarksSubtitle:
    'Tandai topik atau wawasan penting agar mudah dibuka ulang dari ruang simpan pribadi ini.',
  emptyHistoryTitle: 'Belum ada jejak pertumbuhan',
  emptyHistorySubtitle:
    'Coba satu penemuan, tantangan berpikir, eksperimen nyata, atau Decision Lab untuk mencatat perjalanan privat Anda.',
  errorLoadTitle: 'Gagal memuat data lokal',
  errorLoadFallback:
    'Terjadi kendala saat membaca penyimpanan lokal. Anda dapat mencoba memuat ulang.',
  minutesReadFormat: '%d mnt',
  completedLabel: 'Tuntas',
  addBookmarkCd: 'Simpan penemuan: %s',
  removeBookmarkCd: 'Hapus dari simpanan: %s',
  undoLabel: 'Urungkan',
  quizScoreLabelFormat: 'Cek %1$d/%2$d',
  quizCountFormat: '%d Cek',
  decisionLabBadge: 'Decision Lab',
  themeLight: 'Terang',
  themeDark: 'Gelap',
  themeSystem: 'Ikuti Sistem',
  languageIndonesian: 'Bahasa Indonesia',
  languageEnglish: 'English',
  onboardingSkip: 'Lewati',
  onboardingNext: 'Lanjut',
  onboardingBack: 'Kembali',
  onboardingStartLearning: 'Mulai Bertumbuh',
  onboardingWelcomeTitle: 'Selamat datang di CUYA DAILY',
  onboardingWelcomeBody:
    'Everyday Growth Platform untuk memperluas wawasan, mengasah nalar, melatih keputusan nyata, dan bertumbuh setiap hari secara offline.',
  onboardingSetupTitle: 'Atur ruang bertumbuh Anda',
  onboardingSetupSubtitle:
    'Pilih bahasa utama, sapaan lokal, dan tampilan yang paling nyaman. Dapat diubah kapan saja.',
  onboardingLanguageLabel: 'Bahasa Utama',
  onboardingThemeLabel: 'Tema Tampilan',
  onboardingIntroTitle: 'Ekosistem bertumbuh dalam 3–5 menit setiap hari',
  onboardingPillarConceptTitle: '1. Discover & Think',
  onboardingPillarConceptBody:
    'Temukan perspektif baru secara visual dan uji asumsi dengan perbandingan serta tantangan berpikir singkat.',
  onboardingPillarQuizTitle: '2. Decide & Do',
  onboardingPillarQuizBody:
    'Simulasikan dilema dunia nyata di Decision Lab dan coba eksperimen kecil yang realistis hari ini.',
  onboardingPillarDecisionTitle: '3. Reflect & Grow',
  onboardingPillarDecisionBody:
    'Catat refleksi pribadi dan pantau ritme konsistensi nyata Anda tanpa tekanan angka palsu.',
  homeGreetingTitle: 'Siap bertumbuh hari ini?',
  homeGreetingSubtitle: 'Jadikan setiap hari bermakna.',
  homeRecommendedTitle: 'Misi Bertumbuh Hari Ini',
  homeDecisionSpotlightTitle: 'Sorotan Decision Lab',
  homeDecisionSpotlightSubtitle:
    'Jelajahi dilema kehidupan nyata, konsekuensi, dan bias kognitif tanpa penilaian hitam-putih.',
  homeQuickNavTitle: 'Jelajah Cepat',
  homeCategoriesTitle: 'Enam Area Pengetahuan Hidup',
  homeStartLessonAction: 'Mulai Aktivitas',
  homeContinueLessonAction: 'Lanjutkan Aktivitas',
  homeOpenDecisionLabAction: 'Buka Decision Lab',
  homeProgressOverviewTitle: 'Ringkasan Perjalanan Lokal',
  homeProgressSummaryFormat: '%1$d dari %2$d eksplorasi selesai',
  homeSavedBookmarksAction: 'Tersimpan',
  homeBrowseCatalogAction: 'Eksplorasi',
  homeOpenChallengesAction: 'Aksi Harian',
  homeBookmarksCountFormat: '%d tersimpan',
  homeSettingsCd: 'Buka Pengaturan',
  homeBookmarksCd: 'Buka Simpanan',
  learnTitle: 'Eksplorasi & Penemuan',
  learnSearchPlaceholder: 'Cari ide, keterampilan hidup, atau area topik...',
  learnClearSearchCd: 'Hapus kata kunci pencarian',
  learnAllCategories: 'Semua',
  learnClearFilters: 'Reset Filter',
  learnLessonsCountFormat: '%d topik penemuan tersedia offline',
  learnEmptyCatalogTitle: 'Katalog offline belum tersedia',
  learnEmptyCatalogSubtitle: 'Coba muat ulang agar konten lokal dapat dibaca.',
  lessonNotFoundTitle: 'Topik tidak ditemukan',
  lessonNotFoundSubtitle: 'Topik yang Anda pilih tidak tersedia di penyimpanan lokal saat ini.',
  lessonStageLearn: 'Eksplorasi',
  lessonStageQuiz: 'Cek Nalar',
  lessonStageDecisionLab: 'Decision Lab',
  lessonStageReflect: 'Refleksi',
  lessonPracticalExampleLabel: 'Contoh Praktis',
  lessonKeyTakeawaysTitle: 'Intisari Utama',
  lessonReferencesTitle: 'Referensi & Atribusi',
  lessonProceedToQuiz: 'Lanjut ke Kuis Pemahaman',
  lessonQuizTitle: 'Kuis Pemahaman',
  lessonQuizInstruction:
    'Pilih satu jawaban paling tepat untuk setiap pertanyaan guna melihat pembahasan lengkap.',
  lessonQuizSubmit: 'Periksa Jawaban',
  lessonQuizAnsweredFormat: '%1$d dari %2$d soal terjawab',
  lessonQuizRetry: 'Ulangi Kuis',
  lessonQuizResultFormat: 'Hasil: %1$d benar dari %2$d soal',
  lessonQuizExplanationLabel: 'Pembahasan',
  lessonProceedToDecisionLab: 'Lanjut ke Decision Lab',
  lessonDecisionEmptyTitle: 'Decision Lab belum tersedia',
  lessonDecisionEmptySubtitle: 'Studi kasus untuk pelajaran ini belum ditemukan di penyimpanan lokal.',
  lessonDecisionQuestionLabel: 'Pertanyaan Refleksi Keputusan',
  lessonDecisionRationaleTitle: 'Analisis Pertimbangan',
  lessonDecisionConsequencesTitle: 'Kemungkinan Konsekuensi',
  lessonDecisionAlternativeTitle: 'Perspektif Alternatif',
  lessonDecisionBiasesTitle: 'Bias Kognitif yang Perlu Diwaspadai',
  lessonProceedToReflect: 'Lanjut ke Refleksi',
  lessonReflectTitle: 'Refleksi Pribadi',
  lessonReflectPlaceholder:
    'Tuliskan bagaimana Anda akan menerapkan konsep ini dalam situasi nyata...',
  lessonSaveReflection: 'Simpan Refleksi',
  lessonReflectionSaved: 'Refleksi tersimpan aman di perangkat.',
  lessonMarkCompleted: 'Tandai Pelajaran Selesai',
  lessonAlreadyCompleted: 'Pelajaran telah ditandai selesai',
  lessonCompletedBannerTitle: 'Siklus belajar selesai',
  lessonCompletedBannerBody:
    'Anda tetap dapat meninjau ulang bacaan, kuis, Decision Lab, atau memperbarui refleksi kapan saja.',
  challengeTitle: 'Pusat Aksi Harian',
  challengeSubtitle:
    'Lakukan eksperimen nyata, asah pola pikir kritis, dan uji keputusan di Decision Lab.',
  challengeFilterAll: 'Semua',
  challengeFilterPendingQuiz: 'Belum Cek Nalar',
  challengeFilterPendingDecision: 'Belum Decision Lab',
  challengeFilterCompleted: 'Tuntas',
  challengeQuizDone: 'Cek Nalar selesai',
  challengeQuizPending: 'Cek Nalar menunggu',
  challengeDecisionDone: 'Decision Lab selesai',
  challengeDecisionPending: 'Decision Lab menunggu',
  challengeTakeQuizAction: 'Uji Nalar',
  challengeOpenDecisionAction: 'Buka Decision Lab',
  challengeReviewAction: 'Tinjau Kembali',
  challengeSummaryFormat: '%1$d/%3$d Cek Nalar • %2$d/%3$d Decision Lab',
  challengeEmptyTitle: 'Belum ada aktivitas di filter ini',
  challengeEmptySubtitle:
    'Ubah filter untuk mencoba eksperimen, latihan berpikir, atau Decision Lab lain.',
  progressTitle: 'Perjalanan Bertumbuh',
  progressMasteryTitle: 'Jejak Perkembangan Pribadi',
  progressMasterySubtitle:
    'Seluruh pencapaian, eksperimen, dan refleksi disimpan privat di perangkat Anda.',
  progressCategoryMasteryTitle: 'Eksplorasi per Area Hidup',
  progressHistoryTitle: 'Linimasa Aktivitas Nyata',
  progressActivityLessonDone: 'Menuntaskan topik eksplorasi',
  progressActivityQuizDone: 'Menyelesaikan cek nalar',
  progressActivityDecisionDone: 'Menyelesaikan Decision Lab',
  progressActivityReflectionSaved: 'Menulis refleksi pribadi',
  progressClearPrivateData: 'Hapus Data Pertumbuhan',
  bookmarksTitle: 'Penemuan Tersimpan',
  bookmarksUndoBannerFormat: '"%s" dihapus dari simpanan',
  bookmarksClearFilterAction: 'Tampilkan Semua',
  bookmarksExploreAction: 'Jelajahi Penemuan',
  profileTitle: 'Identitas Bertumbuh',
  profileLocalBadge: 'Identitas Lokal Privat • Tanpa Login',
  profileSubtitle: 'Semua perjalanan, eksperimen, dan refleksi pribadi Anda aman di perangkat ini.',
  profileCompletedStatLabel: 'Eksplorasi Tuntas',
  profileBookmarksStatLabel: 'Penemuan Tersimpan',
  profileQuickActionsTitle: 'Akses & Pengaturan',
  profileOpenBookmarks: 'Buka Bookmark Tersimpan',
  profileOpenProgress: 'Lihat Detail Progres',
  profileOpenSettings: 'Pengaturan & Privasi',
  profilePrivacyGuaranteeTitle: 'Komitmen Privasi & Biaya Rp0',
  profilePrivacyGuaranteeBody:
    'Tahap 1 berjalan 100% offline tanpa izin internet, tanpa pelacakan akun, dan tanpa layanan berbayar.',
  settingsTitle: 'Pengaturan',
  settingsAppearanceSection: 'Tema Tampilan',
  settingsLanguageSection: 'Bahasa Antarmuka & Materi',
  settingsReaderFontSection: 'Ukuran Teks Bacaan',
  settingsFontPreviewSample:
    'Pratinjau teks bacaan: membaca dengan nyaman membantu pemahaman bertahan lebih lama.',
  settingsFontScaleValueFormat: 'Skala %d%',
  settingsPrivacySection: 'Kontrol Privasi & Kesiapan Tahap Lanjutan',
  settingsOnlineExplorerTitle: 'Eksplorasi Online (Tahap 2 — Belum Aktif)',
  settingsOnlineExplorerSubtitle:
    'Menyimpan preferensi opt-in saja. Tahap 1 tidak memiliki izin jaringan.',
  settingsAiCompanionTitle: 'Pendamping AI Opsional (Tahap 3 — Belum Aktif)',
  settingsAiCompanionSubtitle:
    'Menyimpan preferensi opt-in saja. Tidak ada SDK AI atau panggilan API di Tahap 1.',
  settingsResetPreferences: 'Kembalikan Pengaturan Awal',
  settingsPreferencesResetNotice: 'Pengaturan bahasa, tema, dan teks dikembalikan ke awal.',
  settingsDeletePrivateData: 'Hapus Seluruh Riwayat & Progres',
  privateDataClearedNotice: 'Seluruh progres dan riwayat belajar privat telah dihapus.',
  settingsDeleteDialogTitle: 'Hapus seluruh data belajar privat?',
  settingsDeleteDialogBody:
    'Tindakan ini akan menghapus progres pelajaran, skor kuis, pilihan Decision Lab, bookmark, dan catatan refleksi di perangkat ini. Materi pelajaran offline tetap ada.',
  settingsDeleteDialogConfirm: 'Hapus Semua',
  settingsDeleteDialogCancel: 'Batal',
};

export const EnglishAppStrings: AppStrings = {
  appName: 'CUYA DAILY',
  tagline: 'Discover. Think. Do. Grow.',
  developerCredit: 'SURYA ALFARIZKY — ITSME.CUYA',
  learningPrinciple: 'Discover → Think → Decide → Do → Grow',
  navHome: 'Home',
  navLearn: 'Explore',
  navChallenge: 'Challenge',
  navProgress: 'Progress',
  navProfile: 'Profile',
  backCd: 'Navigate back',
  offlineBadgeTitle: 'Offline Companion Ready',
  offlineBadgeSubtitle:
    'Every discovery, thinking challenge, daily experiment, and Decision Lab runs locally with no sign-in required.',
  loadingMessage: 'Preparing your everyday growth space...',
  retryLabel: 'Retry',
  emptySearchTitle: 'No matching discoveries',
  emptySearchSubtitle: 'Try another keyword or clear the area filter to explore all offline topics.',
  emptyBookmarksTitle: 'No saved discoveries yet',
  emptyBookmarksSubtitle:
    'Save topics and insights you want to revisit quickly from this private collection.',
  emptyHistoryTitle: 'Your growth timeline is empty',
  emptyHistorySubtitle:
    'Complete a discovery, thinking challenge, real-life experiment, or Decision Lab to start logging progress.',
  errorLoadTitle: 'Unable to load local data',
  errorLoadFallback: 'Local storage encountered an unexpected read issue. Please try again.',
  minutesReadFormat: '%d min',
  completedLabel: 'Done',
  addBookmarkCd: 'Save discovery: %s',
  removeBookmarkCd: 'Remove saved item: %s',
  undoLabel: 'Undo',
  quizScoreLabelFormat: 'Check %1$d/%2$d',
  quizCountFormat: '%d Checks',
  decisionLabBadge: 'Decision Lab',
  themeLight: 'Light',
  themeDark: 'Dark',
  themeSystem: 'System',
  languageIndonesian: 'Bahasa Indonesia',
  languageEnglish: 'English',
  onboardingSkip: 'Skip',
  onboardingNext: 'Next',
  onboardingBack: 'Back',
  onboardingStartLearning: 'Start Growing',
  onboardingWelcomeTitle: 'Welcome to CUYA DAILY',
  onboardingWelcomeBody:
    'Your Everyday Growth Companion for sharpening thinking, navigating real-life decisions, and turning insight into daily action — 100% offline.',
  onboardingSetupTitle: 'Personalize your growth space',
  onboardingSetupSubtitle:
    'Choose your preferred language, local name, and theme. Adjust anytime in Settings.',
  onboardingLanguageLabel: 'Preferred Language',
  onboardingThemeLabel: 'Appearance Theme',
  onboardingIntroTitle: 'Grow in 3–5 intentional minutes a day',
  onboardingPillarConceptTitle: '1. Discover & Think',
  onboardingPillarConceptBody:
    'Explore crisp visual concepts, compare perspectives, and test assumptions with interactive prompts.',
  onboardingPillarQuizTitle: '2. Decide & Do',
  onboardingPillarQuizBody:
    'Step inside Decision Lab simulations and try realistic everyday micro-experiments.',
  onboardingPillarDecisionTitle: '3. Reflect & Grow',
  onboardingPillarDecisionBody:
    'Capture private reflections and build genuine daily consistency without noisy scoreboards.',
  homeGreetingTitle: 'Ready to grow today?',
  homeGreetingSubtitle: 'Make Every Day Count.',
  homeRecommendedTitle: "Today's Growth Mission",
  homeDecisionSpotlightTitle: 'Decision Lab Spotlight',
  homeDecisionSpotlightSubtitle:
    'Navigate a real-life dilemma with consequences, alternatives, and bias awareness.',
  homeQuickNavTitle: 'Quick Access',
  homeCategoriesTitle: 'Six Everyday Life Pillars',
  homeStartLessonAction: 'Start Activity',
  homeContinueLessonAction: 'Continue Activity',
  homeOpenDecisionLabAction: 'Open Decision Lab',
  homeProgressOverviewTitle: 'Offline Growth Snapshot',
  homeProgressSummaryFormat: '%1$d of %2$d explorations completed',
  homeSavedBookmarksAction: 'Saved',
  homeBrowseCatalogAction: 'Explore',
  homeOpenChallengesAction: 'Daily Action',
  homeBookmarksCountFormat: '%d saved',
  homeSettingsCd: 'Open Settings',
  homeBookmarksCd: 'Open Saved',
  learnTitle: 'Explore & Discover',
  learnSearchPlaceholder: 'Search ideas, life skills, or topics...',
  learnClearSearchCd: 'Clear search query',
  learnAllCategories: 'All',
  learnClearFilters: 'Reset Filters',
  learnLessonsCountFormat: '%d discovery topics available offline',
  learnEmptyCatalogTitle: 'Offline catalog unavailable',
  learnEmptyCatalogSubtitle: 'Try reloading to read the bundled local exploration library.',
  lessonNotFoundTitle: 'Topic not found',
  lessonNotFoundSubtitle: 'This topic is currently unavailable in local storage.',
  lessonStageLearn: 'Explore',
  lessonStageQuiz: 'Think Check',
  lessonStageDecisionLab: 'Decision Lab',
  lessonStageReflect: 'Reflect',
  lessonPracticalExampleLabel: 'Practical Example',
  lessonKeyTakeawaysTitle: 'Key Takeaways',
  lessonReferencesTitle: 'References & Attribution',
  lessonProceedToQuiz: 'Continue to Quiz',
  lessonQuizTitle: 'Comprehension Quiz',
  lessonQuizInstruction: 'Choose one answer for each question to unlock full explanations.',
  lessonQuizSubmit: 'Submit Answers',
  lessonQuizAnsweredFormat: '%1$d of %2$d questions answered',
  lessonQuizRetry: 'Retake Quiz',
  lessonQuizResultFormat: 'Result: %1$d correct out of %2$d',
  lessonQuizExplanationLabel: 'Explanation',
  lessonProceedToDecisionLab: 'Continue to Decision Lab',
  lessonDecisionEmptyTitle: 'Decision Lab unavailable',
  lessonDecisionEmptySubtitle: 'The scenario for this lesson was not found in local storage.',
  lessonDecisionQuestionLabel: 'Decision Reflection Prompt',
  lessonDecisionRationaleTitle: 'Rationale Analysis',
  lessonDecisionConsequencesTitle: 'Likely Consequences',
  lessonDecisionAlternativeTitle: 'Alternative Perspective',
  lessonDecisionBiasesTitle: 'Cognitive Biases to Watch',
  lessonProceedToReflect: 'Continue to Reflection',
  lessonReflectTitle: 'Personal Reflection',
  lessonReflectPlaceholder: 'Write how you might apply this concept in a real situation...',
  lessonSaveReflection: 'Save Reflection',
  lessonReflectionSaved: 'Reflection saved privately on this device.',
  lessonMarkCompleted: 'Mark Lesson Completed',
  lessonAlreadyCompleted: 'Lesson marked as completed',
  lessonCompletedBannerTitle: 'Learning loop completed',
  lessonCompletedBannerBody:
    'You can revisit the concept, retake the quiz, explore alternatives, or update your reflection anytime.',
  challengeTitle: 'Daily Action Center',
  challengeSubtitle:
    'Try real-world micro-experiments, sharpen critical thinking, and test real dilemmas.',
  challengeFilterAll: 'All',
  challengeFilterPendingQuiz: 'Pending Checks',
  challengeFilterPendingDecision: 'Pending Decision Lab',
  challengeFilterCompleted: 'Completed',
  challengeQuizDone: 'Think Check done',
  challengeQuizPending: 'Think Check pending',
  challengeDecisionDone: 'Decision Lab done',
  challengeDecisionPending: 'Decision Lab pending',
  challengeTakeQuizAction: 'Run Think Check',
  challengeOpenDecisionAction: 'Open Decision Lab',
  challengeReviewAction: 'Revisit',
  challengeSummaryFormat: '%1$d/%3$d Think Checks • %2$d/%3$d Decision Labs',
  challengeEmptyTitle: 'No actions in this filter',
  challengeEmptySubtitle:
    'Switch filters to explore other experiments, thinking challenges, or Decision Labs.',
  progressTitle: 'Growth Journey',
  progressMasteryTitle: 'Personal Growth Footprint',
  progressMasterySubtitle:
    'All milestones, experiments, and reflections stay private on your device.',
  progressCategoryMasteryTitle: 'Exploration by Life Pillar',
  progressHistoryTitle: 'Growth Activity Timeline',
  progressActivityLessonDone: 'Completed exploration',
  progressActivityQuizDone: 'Completed think check',
  progressActivityDecisionDone: 'Completed Decision Lab',
  progressActivityReflectionSaved: 'Saved personal reflection',
  progressClearPrivateData: 'Erase Growth Records',
  bookmarksTitle: 'Saved Discoveries',
  bookmarksUndoBannerFormat: 'Removed "%s" from saved',
  bookmarksClearFilterAction: 'Show All',
  bookmarksExploreAction: 'Explore Topics',
  profileTitle: 'Growth Identity',
  profileLocalBadge: 'Private Local Identity • No Sign-In',
  profileSubtitle:
    'Every milestone, experiment, and private reflection remains exclusively on your device.',
  profileCompletedStatLabel: 'Topics Explored',
  profileBookmarksStatLabel: 'Saved Discoveries',
  profileQuickActionsTitle: 'Quick Links & Settings',
  profileOpenBookmarks: 'Open Saved Bookmarks',
  profileOpenProgress: 'View Detailed Progress',
  profileOpenSettings: 'Settings & Privacy',
  profilePrivacyGuaranteeTitle: 'Privacy & Rp0 Offline Commitment',
  profilePrivacyGuaranteeBody:
    'Phase 1 runs 100% offline with zero internet permission, zero account tracking, and zero paid APIs.',
  settingsTitle: 'Settings',
  settingsAppearanceSection: 'Appearance Theme',
  settingsLanguageSection: 'Interface & Content Language',
  settingsReaderFontSection: 'Reader Font Scale',
  settingsFontPreviewSample:
    'Reader preview: comfortable line spacing helps complex ideas stick.',
  settingsFontScaleValueFormat: 'Scale %d%',
  settingsPrivacySection: 'Privacy & Future Stage Controls',
  settingsOnlineExplorerTitle: 'Online Explorer (Phase 2 — Inactive)',
  settingsOnlineExplorerSubtitle:
    'Stores your opt-in preference only. Phase 1 declares no network permission.',
  settingsAiCompanionTitle: 'Optional AI Companion (Phase 3 — Inactive)',
  settingsAiCompanionSubtitle:
    'Stores your opt-in preference only. No AI SDK or API calls exist in Phase 1.',
  settingsResetPreferences: 'Reset Preferences to Default',
  settingsPreferencesResetNotice: 'Language, theme, and reader preferences reset to default.',
  settingsDeletePrivateData: 'Erase All Progress & History',
  privateDataClearedNotice: 'All private learning progress and history have been cleared.',
  settingsDeleteDialogTitle: 'Erase all private learning records?',
  settingsDeleteDialogBody:
    'This removes your lesson progress, quiz scores, Decision Lab selections, bookmarks, and reflections on this device. Offline lessons remain intact.',
  settingsDeleteDialogConfirm: 'Erase All',
  settingsDeleteDialogCancel: 'Cancel',
};

export function stringsForLanguage(language: AppLanguage): AppStrings {
  return language === 'en' ? EnglishAppStrings : IndonesianAppStrings;
}

export function fmt1(template: string, val: string | number): string {
  return template.replaceAll('%d', String(val)).replaceAll('%s', String(val));
}

export function fmt2(template: string, v1: string | number, v2: string | number): string {
  return template
    .replaceAll('%1$d', String(v1))
    .replaceAll('%1$s', String(v1))
    .replaceAll('%2$d', String(v2))
    .replaceAll('%2$s', String(v2));
}

export function fmt3(
  template: string,
  v1: string | number,
  v2: string | number,
  v3: string | number,
): string {
  return template
    .replaceAll('%1$d', String(v1))
    .replaceAll('%1$s', String(v1))
    .replaceAll('%2$d', String(v2))
    .replaceAll('%2$s', String(v2))
    .replaceAll('%3$d', String(v3))
    .replaceAll('%3$s', String(v3));
}
