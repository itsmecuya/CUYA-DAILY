# CUYA DAILY — TESTING & QA STRATEGY

**Product:** CUYA DAILY  
**Target Compatibility:** Android 6.0 (API 23) – Android 17 (API 37)  
**Memory Baseline:** 3 GB RAM devices  

---

## 1. ENVIRONMENT EXECUTION STATUS

> **Honest Status Notice:** This repository was authored and statically audited inside a headless Linux container without JDK, `kotlinc`, Android SDK, or an emulator runtime. Therefore:
> - **Static code & asset verification:** Executed & passed.
> - **Gradle compilation, JVM unit tests (`testDebugUnitTest`), Android Lint (`lintDebug`), and Instrumented Tests (`connectedDebugAndroidTest`):** **BLOCKED** in this container and **MUST** be executed in Android Studio or via GitHub Actions CI before final release sign-off.

---

## 2. AUTOMATED TEST INVENTORY

### A. JVM Unit Tests (`app/src/test/java/com/cuya/daily/`, 13 Test Classes + 3 Test Utilities)

| Test Class | Package | Scope Verified |
| :--- | :--- | :--- |
| `CuyaDailyConvertersTest` | `core.database` | JSON round-trip & malformed input fallback for lists, `ConceptSection`, `LearningReference`, `DecisionOption`, and enums |
| `LearningEnumsTest` | `core.model` | Stable serialization & fallback mapping for `AppLanguage`, `ThemeMode`, `ContentOrigin`, `LearningActivityType` |
| `UserPreferencesTest` | `core.preferences` | Default preference values and font-scale bounds (`0.85f..1.40f`) |
| `SearchQuerySanitizerTest` | `core.repository` | Trimming and escaping of SQL `LIKE` wildcards (`\`, `%`, `_`) |
| `OfflineSeedIntegrityTest` | `core.seed` | Full validation of bundled `CoreSeedAssembler` pack (6 categories, 12 lessons, 24 ID/EN localizations, 74 quizzes, 24 Decision Labs, references) |
| `AppShellViewModelTest` | `ui.state` | Seeder execution on launch, error/retry path, DataStore preference projection |
| `HomeViewModelTest` | `feature.home` | Bilingual greeting, next recommended lesson selection, Decision Lab spotlight, progress count |
| `LearnViewModelTest` | `feature.learn` | Search query filtering, instant empty clear, category chip filtering, `openCategoryFromOverview`, bilingual switching |
| `LessonViewModelTest` | `feature.lesson` | 4-stage progression, `answeredQuizCount`, synchronous `isSavingAction` double-tap guard, quiz scoring/guard, reflection draft preservation & `canSaveReflection` guard, snackbar notice consumption, completion & bookmark persistence |
| `ChallengeViewModelTest` | `feature.challenge` | Pending/completed Decision Lab aggregation via `isDecisionLabCompleted` including >200 history rows regression test |
| `ProgressViewModelTest` | `feature.progress` | Completion metrics, recent history timeline formatting, private wipe + snackbar notice consumption |
| `BookmarksViewModelTest` | `feature.bookmarks` | Bookmark listing, optimistic removal + Undo restoration |
| `ProfileAndSettingsViewModelTest` | `feature.profile` | Language, theme, clamped font scale, Stage 2/3 placeholder toggles, preference reset preserving `onboardingCompleted`, private wipe, retry & snackbar notice consumption |

Test fakes in `testutil/`: `MainDispatcherRule`, `FakeUserPreferencesSource`, and `FakeOfflineLearningRepository`.

### B. Instrumented Android Tests (`app/src/androidTest/java/com/cuya/daily/`, 1 Suite)

| Test Class | Scope Verified on Real Android SQLite + Room |
| :--- | :--- |
| `CuyaDailyDatabaseInstrumentedTest` | 1. Idempotent `OfflineContentSeeder` preserving user progress/bookmarks across relaunches<br>2. Literal wildcard escaping (`%_%`) and bilingual search (`SIFT`) in real SQLite `LIKE ... ESCAPE '\'`<br>3. Real SQLite `isDecisionLabCompleted` projection above 200 `learning_history` rows (`searchLessonsOffline`, `observeLessonsByCategory`, `observeBookmarkedLessons`) & `clearAllPrivateData()` preserving all 12 seeded lessons |

---

## 3. GRADLE VERIFICATION COMMANDS (RUN IN ANDROID STUDIO / CI)

Run inside `/android`:

```bash
# 1. Verify Gradle 9.3.1 & JDK 17 wrapper
./gradlew --version

# 2. Verify dependency tree & manifest merger respect minSdk 23
./gradlew :app:dependencies --configuration debugRuntimeClasspath
./gradlew processDebugMainManifest

# 3. Run all 13 JVM unit test suites
./gradlew testDebugUnitTest

# 4. Run Android Lint
./gradlew lintDebug

# 5. Build Debug & R8-minified Release APK (also verifies Room 1.json schema export)
./gradlew assembleDebug assembleRelease

# 6. Run Room Instrumented Tests on connected device / emulator
./gradlew connectedDebugAndroidTest
```

---

## 4. DEVICE & RUNTIME QA CHECKLIST

### 4.1 API Level Matrix
- **Android 6.0 (API 23 — Minimum Target):**
  - Confirm cold start uses `Theme.CuyaDaily` window background (`#F6FAFD` Light / `#0B131E` Dark) without blank flash.
  - Confirm Light mode 3-button navigation bar uses dark scrim so navigation icons remain legible.
  - Confirm `Locale.forLanguageTag` and `NumberFormat` render cleanly on `ProgressScreen`.
- **Android 15–17 (API 35–37 — Forced Edge-to-Edge):**
  - Confirm `safeDrawingPadding()` prevents overlap with status bar, display cutouts, and gesture navigation handle across all 8 screens and dialogs.

### 4.2 End-to-End Functional Scenarios (Airplane Mode)
1. **Onboarding & Skip:** Fresh install → change language/theme on `OnboardingScreen` → tap Skip → relaunch app → verify app enters `HomeScreen` directly without onboarding flicker.
2. **Search & Category Filter:** On `LearnScreen`, filter by category, enter special characters (`%`, `_`, `\`), confirm literal matching and clean empty state reset button.
3. **Full 4-Stage Lesson Loop:** Open lesson → read Concepts & References → complete Quiz (verify explanations & double-tap does not duplicate history) → pick Decision Lab option → save Reflection note → mark Completed → verify updates reflect on `Home`, `Challenge`, and `Progress`.
4. **Bookmarks + Undo:** Bookmark lesson → remove from `BookmarksScreen` → tap Undo in Snackbar → verify restoration.
5. **Live Localization, Theme, & Accessibility Scaling:** Toggle ID ↔ EN, Light ↔ Dark ↔ System, and slide Reader Font Scale to `1.40x` in `SettingsScreen`; verify no clipped labels or overflow on `360dp`-wide screens.
6. **Reset vs. Wipe:**
   - *"Reset Default Settings"* resets theme/language/font scale/toggles while keeping `onboardingCompleted = true` and learning progress intact.
   - *"Clear All Private Data"* prompts confirmation dialog, wipes progress/bookmarks/history, and keeps all 12 offline lessons intact.

### 4.3 Memory & Performance Profile (3 GB RAM)
- Scroll through `LearnScreen`, `ProgressScreen`, and multi-section `LessonDetailScreen` while rotating orientation (`portrait` ↔ `landscape`); inspect Android Studio Profiler to confirm no `Activity` or `ViewModel` leaks and bounded heap allocation.
