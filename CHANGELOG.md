# CHANGELOG

All notable changes to the **CUYA DAILY** native Android application are recorded here.

## [1.0.0] — Native Android Release Candidate (Device Validation Pending)

### Added
- **Native Android Rewrite (Kotlin 2.2 + Jetpack Compose + Material 3)** replacing the earlier React/Vite web prototype.
- **Five-Pillar Everyday Growth Loop**: Discover, Think, Decide, Do, and Grow across **6 life areas** and **12 offline bilingual lessons** (`app/src/main/assets/lessons/`).
- **Interactive Lesson Experience**: Concepts, visual comparisons, quizzes, Decision Lab scenarios with reasoning drivers, and local reflection notes.
- **Challenge Hub**: Daily micro-experiments, thinking exercises, and decision simulations filterable by pillar.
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
- **Automated Tests**: 56 JVM unit tests total (`MetricsCalculatorTest.kt` 12, `PersonalIntelligenceIntegrityTest.kt` 14, `HybridEcosystemTest.kt` 11, `DynamicContentAndKnowledgeTest.kt` 8, `ServiceDiagnosticsTest.kt` 3, `ConnectivityPresentationTest.kt` 8).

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
