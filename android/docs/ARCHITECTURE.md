# CUYA DAILY — ARCHITECTURE SPECIFICATION (STAGE 1)

**Product:** CUYA DAILY  
**Application ID / Namespace:** `com.cuya.daily` (`versionCode = 1`, `versionName = "1.0.0"`)  
**Developer:** SURYA ALFARIZKY — ITSME.CUYA  
**Tagline:** *Learn Something. Do Something. Grow Every Day.*  
**Architecture Style:** Single-Activity Android Native Offline-First Clean Modularized App (`minSdk 23`, `compileSdk 37`, `targetSdk 37`)

---

## 1. HIGH-LEVEL SYSTEM ARCHITECTURE

CUYA DAILY Stage 1 is a **100% offline-first Android Native application** with zero network permissions, zero authentication requirements, zero ads/paywalls, and zero runtime AI calls.

```
┌─────────────────────────────────────────────────────────────────────────┐
│                           UI Layer (Jetpack Compose)                    │
│  MainActivity ─▶ CuyaDailyApp ─▶ Onboarding / CuyaMainScaffold (5 Tabs) │
│                     │              └─ Home, Learn, Challenge, Progress, │
│                     │                 Profile, Bookmarks, Settings,     │
│                     │                 LessonDetail (4-step learning)    │
│                     ▼                                                   │
│         Ocean Blue Theme + LocalAppStrings + Scaled Typography          │
└───────────────────────────────┬─────────────────────────────────────────┘
                                │ collectAsStateWithLifecycle()
                                ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                    Presentation Layer (8 ViewModels)                    │
│   AppShellViewModel, HomeViewModel, LearnViewModel, LessonViewModel,    │
│   ChallengeViewModel, ProgressViewModel, BookmarksViewModel,            │
│   ProfileAndSettingsViewModel                                           │
│   • Unidirectional StateFlow (SharingStarted.WhileSubscribed(5_000))    │
│   • flatMapLatest reactive switching on language & preferences          │
└───────────────┬─────────────────────────────────────┬───────────────────┘
                │                                     │
                ▼                                     ▼
┌───────────────────────────────┐     ┌───────────────────────────────────┐
│  OfflineLearningRepository    │     │  UserPreferencesSource            │
│  (RoomOfflineLearningRepo)    │     │  (UserPreferencesDataStore)       │
│  • Dispatchers.IO off-main    │     │  • ThemeMode, AppLanguage         │
│  • SearchQuerySanitizer       │     │  • readerFontScale [0.85..1.40]   │
└───────────────┬───────────────┘     │  • onboardingCompleted            │
                │                     │  • Stage 2/3 opt-in placeholders  │
                ▼                     └───────────────────────────────────┘
┌─────────────────────────────────────────────────────────────────────────┐
│                    Persistence & Seeding Layer                          │
│  CuyaDailyDatabase (Room v1, exportSchema = true)                       │
│  • CatalogDao (categories, lessons, quizzes, decision scenarios)        │
│  • LearningActivityDao (user_progress, bookmarks, learning_history)     │
│  • OfflineContentSeeder (Mutex-guarded, @Upsert idempotent seeding)     │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## 2. PACKAGE STRUCTURE (`com.cuya.daily`)

- `CuyaDailyApplication.kt` — Holds lazy `CuyaDailyAppContainer` so Room and DataStore do not initialize eagerly before first usage.
- `CuyaDailyAppContainer.kt` — Manual dependency container (no Dagger/Hilt reflection overhead on 3 GB RAM devices) exposing factory methods (`cuyaViewModelFactory`) for every ViewModel.
- `MainActivity.kt` — Edge-to-edge host (`enableEdgeToEdge`) with API 23–25 dark scrim fallback for Light mode 3-button navigation contrast, binding `CuyaDailyApp` to `AppShellViewModel`.
- `core/`
  - `database/` — `CuyaDailyDatabase`, `CuyaDailyConverters`, `DatabaseMigrations`, `CatalogDao`, `LearningActivityDao`, and 9 Room `@Entity` classes.
  - `model/` — Immutable domain models (`CategorySummary`, `LessonSummary`, `LessonDetailModel`, `QuizQuestionModel`, `DecisionScenarioModel`, `LearningHistoryItem`) and enums (`AppLanguage`, `ThemeMode`, `ContentOrigin`, `LearningActivityType`).
  - `preferences/` — `UserPreferences` data class and `UserPreferencesSource` / `UserPreferencesDataStore`.
  - `repository/` — `OfflineLearningRepository`, `RoomOfflineLearningRepository`, and `SearchQuerySanitizer`.
  - `seed/` — `OfflineContentSeeder`, `CoreSeedAssembler`, `SeedBundle` (incl. `SeedIntegrityValidator`), and 3 modular bilingual content packs (`DigitalAndThinkingSeed`, `LifeAndMoneySeed`, `ScienceAndWorldSeed`).
  - `ui/` — Material 3 Ocean Blue palette (`Color.kt`), shape & spacing tokens (`Shape.kt`), scaled typography (`Typography.kt`), `CuyaDailyTheme` + `LocalAppStrings` (`Theme.kt`), bilingual `AppStrings` (`IndonesianAppStrings` & `EnglishAppStrings`), and reusable UI primitives (`CuyaCards.kt`, `CuyaControls.kt`, `CuyaStates.kt`).
- `feature/`
  - `onboarding/` — Language/Theme setup + skip flow (`OnboardingScreen`).
  - `home/` — Greeting, daily recommendation, progress overview, Decision Lab spotlight, quick navigation (`HomeScreen`, `HomeViewModel`).
  - `learn/` — Search bar, category chips, lesson cards, empty/error states (`LearnScreen`, `LearnViewModel`).
  - `lesson/` — 4-stage interactive reader (`LEARN`, `QUIZ`, `DECISION_LAB`, `REFLECTION`) + references + bookmark/completion controls (`LessonDetailScreen`, `LessonViewModel`).
  - `challenge/` — Decision Lab directory backed directly by `LessonSummary.isDecisionLabCompleted` (`ChallengeScreen`, `ChallengeViewModel`).
  - `progress/` — Stats overview, completion metrics, 50-item recent history timeline, private data wipe confirmation (`ProgressScreen`, `ProgressViewModel`).
  - `bookmarks/` — Saved lessons + Undo Snackbar on removal (`BookmarksScreen`, `BookmarksViewModel`).
  - `profile/` — Learning profile overview (`ProfileScreen`), Settings (`SettingsScreen` — language, theme, live reader font-scale slider, Stage 2/3 opt-in placeholders, reset preferences, private data wipe), and shared `ProfileAndSettingsViewModel`.
- `ui/`
  - `CuyaDailyApp.kt` — Root shell gating on `SeedUiState` + `onboardingCompleted` before displaying `CuyaMainScaffold` and `NavHost`.
  - `navigation/CuyaRoutes.kt` — Route definitions (`home`, `learn`, `challenge`, `progress`, `profile`, `bookmarks`, `settings`, `lesson/{lessonId}?stage={stage}`) and `BottomNavTab`.
  - `state/AppShellViewModel.kt` — Coordinates `OfflineContentSeeder.ensureCoreContentSeeded()` and emits `AppShellUiState` (`preferences`, `seedState`).
  - `preview/DesignSystemPreviews.kt` — Light/Dark design system previews for Android Studio.

---

## 3. STATE MANAGEMENT & LIFECYCLE DECISIONS

1. **Unidirectional Data Flow (`StateFlow` + `collectAsStateWithLifecycle`)**:
   - Every screen observes immutable UI state via `collectAsStateWithLifecycle()` so collection pauses automatically when the Activity moves to `STOPPED`, saving CPU/battery on Android 6.0–17.
   - ViewModel `stateIn(...)` flows use `SharingStarted.WhileSubscribed(5_000)` to survive short configuration changes (screen rotation) without re-querying SQLite while releasing subscriptions cleanly after 5 seconds in background.
2. **Synchronous Double-Tap Write Guards (`LessonViewModel`)**:
   - Write actions (`toggleBookmark`, `submitQuiz`, `selectDecisionOption`, `saveReflection`, `markCompleted`) acquire `isSavingAction = true` synchronously *before* `viewModelScope.launch` and enforce idempotency guards (`quizSubmitted`, `isCompleted`, `selectedDecisionOptionId == optionId`) to prevent duplicate `learning_history` rows.
   - `hasEditedReflection` prevents incoming Room emissions (e.g., toggling a bookmark) from overwriting active user text in the reflection field.
3. **Navigation BackStack Scoping**:
   - Top-level tabs (`HOME`, `LEARN`, `CHALLENGE`, `PROGRESS`, `PROFILE`) navigate with `popUpTo(graph.findStartDestination().id) { saveState = true }`, `launchSingleTop = true`, and `restoreState = true`.
   - `ProfileAndSettingsViewModel` is scoped at `CuyaMainScaffold` level so `ProfileScreen` and `SettingsScreen` share one state source without duplicating DataStore collectors.
4. **Live Localization & Typography Scaling**:
   - `CuyaDailyTheme` switches `LocalAppStrings` (`IndonesianAppStrings` / `EnglishAppStrings`) and `createCuyaTypography(readerFontScale)` dynamically at the root without recreating the `Activity`.
   - `HomeViewModel`, `LearnViewModel`, `LessonViewModel`, `ChallengeViewModel`, `ProgressViewModel`, and `BookmarksViewModel` reactively `flatMapLatest` on `preferencesSource.preferencesFlow.map { it.language }.distinctUntilChanged()`.

---

## 4. MEMORY & COMPATIBILITY OPTIMIZATIONS (3 GB RAM / API 23–37)

- **Zero Heavy Reflection / DI Codegen Overhead:** Manual `CuyaDailyAppContainer` avoids reflection-heavy service locators and keeps APK size small with `isMinifyEnabled = true` and `isShrinkResources = true` in release builds.
- **No Unbounded In-Memory Caches:** `LazyColumn` screens subscribe directly to paged/indexed Room queries; `CatalogDao` projects `isDecisionLabCompleted` in SQL rather than pulling large history windows into memory.
- **Cold-Start Theme Parity:** `res/values/styles.xml` (`#F6FAFD`) and `res/values-night/styles.xml` (`#0B131E`) provide matching Material `NoActionBar` window backgrounds from API 23 upward before the first Compose frame renders.
- **Strict API Level Discipline:** Zero `@RequiresApi` calls, zero Material You `dynamicColor` (which requires API 31+ and would break Ocean Blue brand consistency), and `Locale.forLanguageTag` (API 21+) instead of API 24+ locale list APIs.

---

## 5. STAGE 2 & STAGE 3 EXPANSION BOUNDARIES

- `UserPreferences.onlineExplorerEnabled` and `UserPreferences.aiCompanionEnabled` exist purely as persisted **default-`false` opt-in switches** with explicit UI disclosures in `SettingsScreen`.
- Stage 2 (Online Knowledge Explorer & downloadable offline packs) will add an explicit network client behind a separate repository boundary and modular `sourcePackId` bundles without breaking Room `version = 1` content or user progress.
- Stage 3 (Optional AI Companion) will remain strictly opt-in, leaving the Offline Core 100% functional at Rp0.
