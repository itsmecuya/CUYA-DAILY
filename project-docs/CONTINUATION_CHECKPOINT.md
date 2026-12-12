# CUYA DAILY — Release Candidate Checkpoint (v1.0.0)

- **Package ID**: `com.aistudio.cuyadaily.qxrptk`
- **Version**: `1.0.0` (`versionCode = 1`)
- **Min / Target / Compile SDK**: `24` (Android 7.0+) / `36` / `36`
- **APK Release**: `app/build/outputs/apk/release/app-release.apk` (`14M`)
- **Biaya Operasional**: **Rp0**
- **Keputusan Release Candidate**: **READY FOR FIELD QA (Automated: PASS | Physical Device: NOT RUN)**

## Ringkasan Audit
- **Merged Release Manifest**: Bersih — tidak ada `debuggable="true"`, izin minimal (`ACCESS_NETWORK_STATE`, `INTERNET`, `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`).
- **Automated Verification (Terbaru)**: `compile_applet` (`assembleDebug`) **PASS**, full JVM unit test suite (`./gradlew :app:testDebugUnitTest`) **PASS (71/71)** termasuk `CatalogIntelligenceTest` (4/4), `CuyaNavigationPersistenceTest` (6/6), dan `HomePersonalizationTest` (5/5). Kompilasi 6 `@Preview` di `HomeScreenPreviews.kt` **PASS**; rendering visual Preview, process-death OS simulation nyata (`adb` / `am kill`), Release build (`assembleRelease`), dan uji perangkat fisik **NOT RUN** (tidak ada emulator/ADB di lingkungan container).
- **Content Intelligence & 18-Topic Expansion (`lessons.json`, `growth_catalog.json`, `LessonDetailScreen.kt`, `CuyaCards.kt`)**: Seluruh 6 life areas seimbang menjadi **18 topik dwibahasa** (3 per area), dilengkapi `learningObjective`, `whyItMatters`, dan `commonMisconception`, paritas **18/18/18/18** untuk `comparisons`, `microExperiments`, `thinkExercises`, dan `visualDiscoveries`, penyelarasan topik kebijakan `wc_02` vs sirkular `wc_03`, perbaikan kebocoran terjemahan, integrasi `ThinkExerciseCard` di tahap `QUIZ`, ringkasan kesiapan loop di `REFLECT`, serta `rememberSaveable` + target sentuh `>= 48dp` pada latihan interaktif.
- **Navigation State Persistence & Config Change Hardening (`CuyaNavigation.kt`, `CuyaApp.kt`, layar utama)**: Seluruh state navigasi utama (`route`, `returnTab`, `learnCategoryId`, `challengeFocus`) dipersatukan dalam `CuyaNavState` dengan `rememberSaveable(stateSaver = CuyaNavState.Saver)` di atas early return `!state.isLoaded`, disertai `rememberSaveable` untuk state penting layar (`LessonDetailScreen` stage/quiz/draft via `QuizAnswersSaver` & `StringListSaver`, `OnboardingScreen` step/name + `BackHandler`, filter & input di `Learn`, `Challenge`, `Bookmarks`, `Settings`, `Profile`, `Progress`, `ConnectedServicesCard`, `OpenKnowledgeExplorerCard`).
- **Home Experience Redesign & QA Hardening (4-Tier Command Center)**: `HomeScreen.kt` & `HomeSections.kt` mengikuti hierarki `Primary` (`pickRecommendedLessons`), `Secondary` (`resolveHomeNextStep` + `pickDecisionLabSpotlight` dengan grid 2x2 konsisten di Compact/Medium/Expanded), `Tertiary` (`selectHomePersonalInsight` non-konflik + Quick Reflection dengan `rememberSaveable`), dan `Discovery` (2-kolom seimbang di Expanded `>= 720dp`, disembunyikan bersih saat kosong, plus `FlowRow` & touch target >= 48dp). Dilengkapi 6 Compose Preview di `HomeScreenPreviews.kt` (`Compact Light`, `Compact Dark`, `Medium Foldable`, `Tablet Landscape`, `Empty State`, `Narrow 320dp Large Font Scale`).
- **Unified Recommendations & Closed Growth Loop**: `pickRecommendedLessons()`, `pickDecisionLabSpotlight()`, dan `computeNextLoopTopics()` menjadi sumber rekomendasi tunggal di `HomeScreen`, `LearnScreen`, dan `LessonDetailScreen`.
- **Metrik 5 Pilar**: Tervalidasi di `computePillarProgressStats()` (`GROW` memakai rasio sebanding `reflections/lessons`, deduplikasi `actionId`, batas `0..100%`, `localDayKey()` aman DST/WIB).
- **Checklist Pengujian Manual**: Tersedia di `project-docs/FIELD_QA_CHECKLIST.md`.

## Catatan Terbuka Sebelum Rilis Publik
1. Bangun ulang APK Release (`./gradlew :app:assembleRelease`) hanya saat siap melakukan uji lapangan perubahan terbaru di perangkat fisik.
2. Jalankan `project-docs/FIELD_QA_CHECKLIST.md` dan verifikasi visual HomeScreen baru pada perangkat fisik Android 7.0+ (termasuk ponsel kecil, tablet/landscape, Light & Dark theme).
3. Jika akan dirilis ke Google Play Store, ganti penandatanganan dari `debugConfig` ke production release keystore milik pemilik proyek.
4. Tentukan pilihan lisensi pada `LICENSE` (`LICENSE SELECTION PENDING`).
