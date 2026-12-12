# CHANGELOG

All notable changes to the **CUYA DAILY** native Android application are recorded here.

## [1.0.0] — Native Android Release Candidate (Device Validation Pending)

### Added
- **Native Android Rewrite (Kotlin 2.2 + Jetpack Compose + Material 3)** replacing the earlier React/Vite web prototype.
- **Five-Pillar Everyday Growth Loop**: Discover, Think, Decide, Do, and Grow across **6 life areas** and **18 offline bilingual lessons** (`app/src/main/assets/lessons/`).
- **Interactive Lesson Experience**: Concepts with learning objectives, why-it-matters briefs, misconception watchouts, visual comparisons, comprehension quizzes + integrated Think Labs, Decision Lab scenarios with reasoning drivers, micro-experiments, and local reflection notes.
- **Challenge Hub**: 18 daily micro-experiments, 18 critical-thinking labs, and 18 decision simulations filterable by pillar.
- **Signature Features (in Progress Hub)**:
  - **CUYA Mind Map**: Lightweight interactive Compose `Canvas` radial map driven solely by real local exploration/completion data, with accessibility semantics.
  - **CUYA Personal Intelligence**: Transparent, non-judgmental local insights explaining *why* each insight appears (no fake stats or psychological diagnoses).
  - **CUYA Adventure (7 Steps)**: Optional, zero-shame 7-step progression linked to real lessons across the five pillars.
- **Automatic Hybrid Connectivity (`NetworkMonitor.kt`)**:
  - Real `ConnectivityManager.NetworkCallback` detection with states `OFFLINE`, `CHECKING`, `LIMITED` (unvalidated), and `CONNECTED` (validated internet).
  - Zero manual mode switches. Non-intrusive automatic status banner appears only when `OFFLINE` or `LIMITED`.
  - Uses only normal install-time `android.permission.ACCESS_NETWORK_STATE`.
- **Zero-Cost User-Mediated Google Ecosystem (`ConnectedServicesCard.kt`)**:
  - **Local / Google Drive Backup & Restore**: Versioned JSON (`schemaVersion = 1`) with integrity validation via Android Storage Access Framework (`CreateDocument` / `OpenDocument`).
  - **Google Calendar**: User-confirmed `ACTION_INSERT` intent for scheduling daily growth sessions.
  - **Google Sheets**: RFC-4180 CSV export via SAF ready for Sheets or Excel.
  - **Gmail**: User-confirmed `ACTION_SENDTO` (`mailto:`) progress summary draft composer.
  - **Google Maps**: `geo:0,0?q=...` URI + web fallback for nearby libraries and science museums (zero Maps SDK or location permission).
- **Data Integrity & Local Ownership**:
  - Atomic `DataStore.edit` updates in `CuyaPreferencesStore.kt` to prevent lost updates or duplicate completion rewards.
  - Local summary export (`Intent.ACTION_SEND`) with safe error handling.
  - User-controlled reset and delete-all confirmation dialogs.
- **Adaptive & Responsive UI**:
  - Bottom `NavigationBar` on compact widths (`< 600dp`), side `NavigationRail` + centered `880dp` max-width layout on medium/expanded screens.
  - Light, Dark, and System themes with bundled Outfit, Plus Jakarta Sans, and Lora typography.
  - Optimized hero/pillar JPEG assets (~590 KB total, down from ~5.2 MB) for 3 GB RAM comfort.
- **Automated Tests**: 71 JVM unit tests total (`MetricsCalculatorTest.kt` 12, `PersonalIntelligenceIntegrityTest.kt` 14, `HybridEcosystemTest.kt` 11, `DynamicContentAndKnowledgeTest.kt` 8, `CatalogIntelligenceTest.kt` 4, `ServiceDiagnosticsTest.kt` 3, `ConnectivityPresentationTest.kt` 8, `CuyaNavigationPersistenceTest.kt` 6, `HomePersonalizationTest.kt` 5).

### Expanded — Content Intelligence, Learning Depth & Everyday Value
- **Structured Pedagogical Schema & Catalog Expansion (`LearningModels.kt`, `lessons.json`)**:
  - Added backward-compatible `learningObjective`, `whyItMatters`, and `commonMisconception` fields to `LessonLocalization` and `LessonDetailModel`, preserving all existing DataStore IDs.
  - Enriched all 12 existing lessons in Indonesian and English and added **6 new verified bilingual topics** (balancing all 6 life areas at 3 lessons each = **18 total lessons**):
    - `di_03`: Recommendation Algorithms & The Attention Economy (UNESCO MIL + OpenStax Sociology 3e)
    - `td_03`: Probabilistic Thinking & Expected Value (OpenStax Introductory Statistics 2e)
    - `lp_03`: Non-Defensive Communication & Active Listening (OpenStax Organizational Behavior + Psychology 2e)
    - `me_03`: Unit Margins, Break-Even & Value Pricing (OpenStax Principles of Accounting Vol 2 + Entrepreneurship)
    - `st_03`: Systems Thinking, Feedback Loops & Bottlenecks (OpenStax Biology 2e + Donella Meadows)
    - `wc_03`: Circular Thinking, Hidden Costs & Conscious Consumption (OpenStax Principles of Economics 3e + UNEP)
- **Full Growth Catalog Parity & Translation Hygiene (`growth_catalog.json`, `CuyaCatalogRepository.kt`)**:
  - Expanded `comparisons`, `microExperiments`, `thinkExercises`, and `visualDiscoveries` from asymmetric `12/12/6/6` to full **`18/18/18/18`** parity in both Indonesian and English.
  - Realigned `wc_02` comparisons & micro-experiment to match *Public Policy Literacy: Incentives & Unintended Effects*, separated lifecycle reuse cleanly onto `wc_03`, fixed mixed-language visual cue metrics (`"1 Tab → 3 Sources"`, `"Dasar • Sampel • Sebab"`), and added `thinkExerciseForLesson()` and `visualDiscoveryForLesson()` helpers.
  - Replaced hardcoded `"12"` in `badgeCoreMasterDesc` with dynamic catalog wording in `ExperienceStrings.kt`.
- **Stage Differentiation & Configuration-Safe Practice (`LessonDetailScreen.kt`, `CuyaCards.kt`)**:
  - **LEARN (`DISCOVER`)**: Renders Learning Objective, Why It Matters, Common Misconception watchout, and practical DO experiment guidance directly inside the structured reading flow.
  - **QUIZ (`THINK`)**: Pairs comprehension questions with the topic's interactive `ThinkExerciseCard` synced directly to `GrowthPillar.THINK` progress tracking.
  - **DECISION_LAB (`DECIDE`) & REFLECT (`GROW`)**: Added path-impact header and a live topic-loop readiness snapshot (`Think Check • Decision Lab • Do Action`) prior to reflection completion.
  - Upgraded `MicroExperimentActionCard` (rendering `reflectionPrompt` + `rememberSaveable` draft) and `ThinkExerciseCard` (`rememberSaveable` selection/insight/Feynman draft) with `>= 48dp` interactive touch targets.
- **Catalog Quality Verification (`CatalogIntelligenceTest.kt`)**: Added 4 comprehensive unit tests verifying 6-area balance, bilingual parity, `https://` reference metadata, quiz bounds, Think/Experiment/Discovery coverage, translation hygiene, and domain recommendations across all 18 topics.

### Hardened — Navigation State Persistence & Configuration Change Reliability
- **Unified Saveable Navigation State (`CuyaNavigation.kt`, `CuyaApp.kt`)**:
  - Replaced volatile `remember` route state with unified `CuyaNavState` (`route`, `returnTab`, `learnCategoryId`, `challengeFocus`) backed by a Bundle-safe `listSaver` (`CuyaNavState.Saver`) storing only primitive `List<String>` entries.
  - Declared `rememberSaveable(stateSaver = CuyaNavState.Saver)` above the `!state.isLoaded` and `!state.preferences.onboardingCompleted` early returns in `CuyaApp` so saved route/returnTab state is registered and restored immediately without dropping state before DataStore emits on cold start or Activity/process recreation.
- **Screen-Level Configuration Change Persistence**:
  - **Lesson Detail (`LessonDetailScreen.kt`)**: Persisted `stage`, `quizSubmitted`, `reflectionDraft`, `reasoningNote`, expandable example cards, `selectedQuizAnswers` (via `QuizAnswersSaver`), and `reasoningTags` (via `StringListSaver`) with `rememberSaveable(lessonId)`; removed the redundant `LaunchedEffect(lessonId)` that overwrote unsaved drafts on Activity recreation.
  - **Onboarding (`OnboardingScreen.kt`)**: Persisted `step` and `nameInput` via `rememberSaveable` and added `BackHandler(enabled = step > 0)` so Android system Back steps backward consistently.
  - **Explore, Challenge, Bookmarks, Settings, Profile, Progress & Services**: Switched search queries (`searchQuery`, `OpenKnowledgeExplorerCard.query`/`selectedSource`), discovery `deckIndex`, `decisionFilter`, `selectedCategoryId`, `nameDraft`, `confirmClear`, and `showDiagnostics` to `rememberSaveable`.
- **Navigation Persistence Tests (`CuyaNavigationPersistenceTest.kt`)**: Added 6 JUnit 4 tests covering normal tab navigation, `CuyaNavState.Saver` round-trips for all route types, back navigation after chained sub-screens, malformed saved-state fallback, and `QuizAnswersSaver` / `StringListSaver` restoration.

### Hardened — Home Screen Visual QA, Responsive Validation & Interaction Integrity
- **Narrow Screen & Font-Scale Safety (`HomeSections.kt`)**:
  - Replaced rigid `Row` in `LessonLoopStepStrip` with `FlowRow` so the 4 localized stage indicators wrap cleanly at `320dp–360dp` and `fontScale = 1.3f` without clipping.
  - Added `Modifier.weight(1f, fill = false)` and `textAlign = TextAlign.End` to category metadata in `PrimaryFocusTopMeta` and `MergedDailySparkCard`, and expanded `PersonalInsight` card title `maxLines` from `1` to `2` to prevent cramped truncation.
  - Added `.heightIn(min = 48.dp)` touch targets across `home_next_step_card` and `home_insight_card`, plus an explicit `actionLabel` + arrow follow-up cue on clickable `PersonalInsight` cards.
  - Guarded `DiscoverySection` to omit its header when both daily spark and categories are empty (eliminating dead bottom space in Empty State).
- **Medium & Expanded Responsive Reflow (`HomeScreen.kt`)**:
  - Kept the Growth Loop quick-access grid in 2x2 layout across Medium (`600–719dp`) and Expanded columns so `NavigationRail` (`80dp`) doesn't compress 4 horizontal tiles into unreadable labels.
  - Rebalanced Expanded (`>= 720dp`) 2-column geometry: `SecondaryJourneySection` (`1.05f`) + `TertiaryGrowthSection` (`0.95f`) sit side-by-side above a 2-column `DiscoverySection` (`MergedDailySparkCard` left `1.05f`, Life Areas drawer right `0.95f`), eliminating the ~280dp column height void.
  - Hoisted Quick Reflection (`reflectExpanded`, `quickReflection`, `savedTopicTitle`) and Discovery (`moreExpanded`, `sparkRevealed`) state to `HomeScreenContent` with `rememberSaveable` (clearing `savedTopicTitle` on primary lesson change) so drafts and disclosures survive breakpoint switches and rotation.
- **Previews & Tests (`HomeScreenPreviews.kt`, `HomePersonalizationTest.kt`)**: Added 6th preview (`Narrow 320dp • Large Font Scale`) and unit test `insightSufficiencyAndNonDuplicationAcrossStates` verifying `INSUFFICIENT`/`LOW`/`GOOD` states and primary-vs-tertiary non-duplication.

### Redesigned — Home Experience & Information Architecture
- **4-Tier Personal Growth Command Center (`HomeScreen.kt`, `HomeSections.kt`)**:
  - **PRIMARY (`PrimaryFocusCard`)**: Single clear daily focus driven directly by `pickRecommendedLessons()` (respecting `focusCategoryIds` and prioritizing started-but-uncompleted topics), displaying a concise reason, 4-stage lesson loop progress strip, and one high-contrast CTA button.
  - **SECONDARY (`SecondaryJourneySection`)**: Eliminated competing Hero/Continue/Decision cards by combining a single non-conflicting next/cross-area step (`resolveHomeNextStep()` via `pickRecommendedLessons()` + `computeNextLoopTopics()`) with a compact 4-pillar Growth Loop quick-access grid (`Discover`, `Think`, `Decide` via `pickDecisionLabSpotlight()`, `Do`).
  - **TERTIARY (`TertiaryGrowthSection`)**: Consolidated Streak, completed topics, unlocked badges, non-conflicting `PersonalInsight` (with honest `Data belum cukup` / `Data awal` / `Data cukup` sufficiency indicator), and progressive-disclosure Quick Reflection bound explicitly to the primary topic.
  - **DISCOVERY (`DiscoverySection`)**: Merged Visual Discovery & Daily Insight into a single `MergedDailySparkCard` with expandable practical takeaway, paired with a collapsed-by-default **Life Areas & Milestones** progressive-disclosure drawer.
- **Adaptive & Responsive Home Layout**: Uses `BoxWithConstraints` (`Compact < 600dp`, `Medium 600–719dp`, `Expanded/Tablet >= 720dp`) to reflow Primary internally and switch Secondary/Tertiary/Discovery into a balanced 2-column command-center layout on wider windows and tablets while preserving Light, Dark, and System themes.
- **Compose Previews (`HomeScreenPreviews.kt`)**: Added 6 previews covering compact Light/Dark, medium foldable, 2-column tablet/landscape, empty state, narrow `320dp` large font scale, new user (`INSUFFICIENT` insight data), active in-progress user, and all-completed review mode.

### Improved — Product Experience Depth & Unified Recommendations
- **Unified Recommendation Engine (`pickRecommendedLessons`, `pickDecisionLabSpotlight`)**: Consolidated previously fragmented recommendation logic across `HomeScreen` and `LearnScreen` into pure domain helpers in `MetricsCalculator.kt`, prioritizing started-but-uncompleted topics (with direct smart `targetStage`), then user `focusCategoryIds`, and never flagging completed topics as unfinished.
- **Transparent Recommendation & Reflection Context**:
  - `HomeScreen` **Continue Journey** and `LearnScreen` **Recommended** now display explicit bilingual reasons for why each topic is suggested.
  - `HomeScreen` **Quick Reflection** now shows the exact linked topic name before saving (instead of silently binding to the active mission or continue lesson).
  - `LessonDetailScreen` **Continue Your Growth Loop** cards now label whether each suggestion is cross-area unfinished, follow-up unfinished, or cross-area review.
- **Targeted Tests**: Added 3 focused tests in `PersonalIntelligenceIntegrityTest.kt` (now **14/14 PASS**).

### Added — Product Transformation: Closed CUYA Growth Loop
- **Cross-Disciplinary Next-Topic Engine (`computeNextLoopTopics`)**: Added pure selector in `MetricsCalculator.kt` that excludes the current lesson and prioritizes uncompleted topics from *different* Life Areas before falling back to same-area or completed lessons.
- **Growth Loop Continuation in `LessonDetailScreen`**: Inside `LessonStage.REFLECT` (`GROW`), added a **Lanjutkan Siklus Bertumbuh / Continue Your Growth Loop** card linking directly to **Think Practice / Do Experiment** and up to 2 cross-disciplinary next topics via `CuyaApp` navigation callbacks (`onOpenLesson`, `onOpenChallenge`), eliminating the dead end back to Home.
- **Growth Loop Unit Tests**: Added 3 focused JVM tests in `PersonalIntelligenceIntegrityTest.kt` covering cross-disciplinary prioritization, fallback order, and boundary cases (empty list, single lesson, `limit <= 0`).

### Fixed — Metric Validation, Data Integrity & Release Reliability
- **Fixed Mixed-Unit `GROW` Pillar Formula**: Replaced `(reflections + activeDays) / (totalLessons + 7)` with apples-to-apples `reflectionsCount / totalLessons` inside pure `computePillarProgressStats()` so numerator and denominator share the exact same unit. Active days remain reported separately in the habit/streak metric.
- **Prevented Action-Log Double Counting**: Deduplicated `DO` and `THINK` logs by `actionId` in both `computePillarProgressStats()` and `ProgressScreen`, with safe zero-denominator handling and `0..100%` clamping.
- **Timezone & DST-Safe `localDayKey()`**: Updated `localDayKey()` to add the local timezone offset before `Math.floorDiv(..., DAY_MS)` so consecutive local dates always differ by exactly 1 across DST transitions and negative epochs.
- **Backup Size Guard**: Added `MAX_BACKUP_SIZE_BYTES = 5 MB` check in `decodeAndValidateBackup()` to protect low-RAM devices against oversized JSON payloads.

### Enhanced — Personal Intelligence & Growth Engine
- **6-Field Transparent Insights**: Enriched `PersonalInsight` with `timeframeLabel`, `dataSufficiency` (`INSUFFICIENT` / `LOW` / `GOOD`), `actionLabel`, and `targetLessonId`. Relabeled UI honestly as **Analisis Aktivitas & Insight / Personal Insights** (rule-based local analysis, not generative AI).
- **Period Comparison & Incomplete-Activity Detection**: Added `computePeriodComparison()` (deduplicated active calendar days in last 7d vs previous 7d) and unfinished-started topic detection with direct 1-tap navigation to finish the topic.

### Improved — Google Ecosystem Integration & Privacy-First UX
- **Calendar Review Confirmation**: Added `computeCalendarEventWindow()` and a review `ConfirmDialog` in `ConnectedServicesCard` displaying title, date, start–end time, and notes before opening the Calendar app via `ACTION_INSERT`.
- **Honest External Action Notices**: Clarified explicitly that CSV files are saved locally via SAF (not uploaded to Google Sheets), email drafts merely open the composer (not sent yet), and Calendar merely opens for user confirmation.
- **CSV Export Hardening**: Added spreadsheet formula neutralization (`=`, `+`, `@`), UTC ISO-8601 `Exported At (UTC)` column, and explicit `Charsets.UTF_8` SAF read/write streams.
- **Backup & Maps Hardening**: Added negative timestamp and non-finite `readerFontScale` validation in `decodeAndValidateBackup()`, and pure-Kotlin `buildMapsGeoUriString()` / `buildMapsWebUrl()` helpers with blank-query protection.

### Fixed — Core Experience & Feature Integrity
- **Enforced `onlineExplorerEnabled` Opt-In Toggle**: Wired `prefs.onlineExplorerEnabled` from `LearnScreen` into `OpenKnowledgeExplorerCard` so turning off Open Knowledge HTTPS access in Settings genuinely blocks live network requests while still serving local cached results.
- **Atomic `clearAllPrivateData()`**: Switched `CuyaViewModel.clearAllPrivateData()` from `savePreferences(snapshot.copy(...))` to atomic `store.updatePreferences { it.copy(growthActionLogs = emptyList()) }` to prevent overwriting concurrent preference changes.
- **Reduced Redundant DataStore Writes**: Guarded `CuyaPreferencesStore.updatePreferences()` with `if (next != current)` to match `updateActivity()`.

### Refined — Invisible Connectivity & Calm Home Experience
- **Removed Permanent Connectivity UI**: Removed the status pill from `HomeScreen`, the global `OFFLINE`/`LIMITED` banner in `CuyaApp`, the permanent online/offline subtitle in `OpenKnowledgeExplorerCard`, and the header status badge in `ConnectedServicesCard`.
- **Smart Contextual Connectivity**: Added `resolveContextualActionError()` and `SyncOperationState` / `shouldShowSyncIndicator()` in `ConnectivityPresentation.kt`. Internet-dependent searches in `OpenKnowledgeExplorerCard` now show concise bilingual contextual errors with a **Retry / Coba lagi** action while preserving user input.
- **Collapsible Technical Diagnostics**: `ConnectedServicesCard` keeps full `NetworkMonitor` + HTTPS diagnostic capabilities tucked behind a collapsed-by-default **Diagnostics / Diagnostik** toggle in Settings.
- **Calm Product Copy**: Replaced decorative technical labels (`offlineBadgeTitle`, `settingsAppVersionLabel`) with clean user-facing language (`"Privat & Selalu Siap"` / `"Private & Always Ready"`, `"v1.0.0 • Rp0"`).
- **Fixed Home Connectivity Desynchronization**: Earlier hardcoded `offlineBadgeTitle` (`"Mode Offline Aktif"`) defect resolved and superseded by the invisible-connectivity architecture.


### Deferred / Not Yet Implemented
- **Direct Google Account OAuth Sync** (direct Drive/Sheets/Calendar API calls): Deferred to avoid unconfigured OAuth secrets, verification burdens, or billing risks.
- **Optional Online Content Pack Downloads**: Deferred until a reliable zero-cost public source is established.
- **Physical Device / 6-Viewport / Live Emulator Verification**: Pending (no emulator/ADB available in the cloud build environment).
