# PROJECT_AI_GUIDE.md — CUYA DAILY Permanent Master Engineering & AI Continuity Guide

**Last Updated:** 2026-12-12  
**Status:** Stage 1 Offline Core MVP (Code Complete & Statically Verified; Gradle/Device Verification Pending in Android Studio / CI)

---

## 1. Official Application Identity (Immutable Without Explicit Developer Directive)

| Attribute | Official Value | Enforcement Location |
| :--- | :--- | :--- |
| **App Name** | `CUYA DAILY` | `android/app/src/main/res/values/strings.xml` (`@string/app_name`) |
| **Tagline** | *Learn Something. Do Something. Grow Every Day.* | `AppStrings.kt` (`tagline`) |
| **Philosophy** | *Professional by Design. Useful by Purpose. Comfortable by Nature.* | Product & UX Standard |
| **Learning Principle** | `Learn → Think → Apply → Reflect → Grow` | `AppStrings.kt`, 4-stage `LessonDetailScreen` |
| **Developer** | `SURYA ALFARIZKY — ITSME.CUYA` | `AppStrings.kt`, Docs |
| **Application ID** | `com.cuya.daily` (`com.cuya.daily.debug` on debug buildType) | `android/app/build.gradle.kts` |
| **Namespace & Kotlin Package Root** | `com.cuya.daily` | `android/app/build.gradle.kts` & all Kotlin source/test files |
| **Version Name** | `1.0.0` (`1.0.0-debug` on debug buildType) | `android/app/build.gradle.kts` |
| **Version Code** | `1` | `android/app/build.gradle.kts` |
| **SDK Targets** | `minSdk = 23` (Android 6.0) · `compileSdk = 37` · `targetSdk = 37` (Android 17) | `android/app/build.gradle.kts` |
| **Toolchain** | Gradle `9.3.1` · AGP `9.1.1` · Kotlin `2.4.21` · KSP `2.3.6` · JDK `17` | `android/gradle/libs.versions.toml`, `gradle-wrapper.properties` |

**Hard Rule:** Never change `applicationId`, `namespace`, `versionCode`, `versionName`, `minSdk`, or `compileSdk` unless the project owner explicitly instructs you to.

---

## 2. Workspace Architecture & Dual-Root Boundary

This Google AI Studio workspace currently runs inside a `nodejs22` web runtime container (`package.json`, `vite.config.ts`, `src/App.tsx` at repo root), while the **real CUYA DAILY product** lives exclusively in `/android/`:

- **`/` (Root Workspace):** Web runtime stub required only to keep the existing AI Studio Node workspace intact. **Do NOT convert CUYA DAILY to Web/PWA**, and **do NOT delete/break root Vite files** unless explicitly migrating into a dedicated Google AI Studio Android App workspace.
- **`/android/` (Production App):** Complete Android Native Kotlin + Jetpack Compose + Material 3 project (`settings.gradle.kts`, `build.gradle.kts`, `app/`, `gradle/`, `gradlew`, `docs/`).
- **`/.github/workflows/android-ci.yml`:** Cost-optimized GitHub Actions CI targeting `working-directory: android`.

### Google AI Studio Android Preview Protocol (Zero Data Loss)
Google AI Studio's browser-based Android Emulator workspace expects Gradle files at the repository root (no `package.json`, and debug APK built at `app/build/outputs/apk/debug/app-debug.apk` without product flavors). Because this workspace uses a Node.js container with `/android/` as a subdirectory:
1. Keep `/android/` as the source of truth (already structured with single-flavor `debug`/`release` producing `app/build/outputs/apk/debug/app-debug.apk`).
2. To test inside an AI Studio Android workspace or dedicated preview repo/branch, extract `/android/` cleanly using `git subtree split --prefix=android -b android-preview` (see Section 6) so Gradle is at root without disturbing the web workspace.

---

## 3. Product Architecture & Core Principles (Rp0 Offline-First)

### Stage Roadmap Boundaries
- **Stage 1 (Current — Offline Core MVP):**
  - 100% offline, zero `INTERNET` permission, zero login, zero ads/paywalls/tracking/billing, Rp0 cost.
  - Room database `cuya_daily_offline.db` (`version = 1`, `exportSchema = true`, 9 tables) + DataStore (`cuya_daily_user_prefs`).
  - 6 Knowledge Pillars, 12 curated bilingual lessons (`id` & `en`, 24 localizations), 74 quiz questions with explanations, 24 non-absolutist 1-step Decision Labs, personal reflections, bookmarks, learning history.
- **Stage 2 (Planned — NOT STARTED):** Optional Online Knowledge Explorer & downloadable offline study packs via `UserPreferences.onlineExplorerEnabled` (`default = false`).
- **Stage 3 (Planned — NOT STARTED):** Optional AI Companion via `UserPreferences.aiCompanionEnabled` (`default = false`), strictly opt-in, leaving Offline Core 100% functional at Rp0.

### Layering (`com.cuya.daily`)
1. **`core/model/`**: Pure Kotlin models & stable-code enums (`AppLanguage`, `ThemeMode`, `ContentOrigin`, `LearningActivityType`).
2. **`core/database/`**: Room `v1` entities, `CatalogDao`, `LearningActivityDao`, `CuyaDailyConverters`, `DatabaseMigrations` (never `fallbackToDestructiveMigration()`).
3. **`core/seed/`**: `SeedBundle`, `CoreSeedAssembler`, `SeedIntegrityValidator`, `OfflineContentSeeder` (Mutex + `@Upsert` idempotent seeding — **NEVER use `OnConflictStrategy.REPLACE` on `categories` or `lessons`** so `ON DELETE CASCADE` never wipes user progress), and modular packs (`DigitalAndThinkingSeed`, `LifeAndMoneySeed`, `ScienceAndWorldSeed`).
4. **`core/preferences/`**: `UserPreferences` (`readerFontScale` clamped `[0.85f..1.40f]`) and `UserPreferencesDataStore` (`resetPrivacyAndPreferences()` preserves `onboardingCompleted`).
5. **`core/repository/`**: `OfflineLearningRepository` interface & `RoomOfflineLearningRepository` (uses `SearchQuerySanitizer` for SQL `LIKE ... ESCAPE '\'` safety).
6. **`core/ui/`**: Ocean Blue Material 3 `Color.kt`, `Shape.kt`, `Typography.kt` (dynamic `readerFontScale`), `Theme.kt` (`CuyaDailyTheme` + `LocalAppStrings`), `AppStrings.kt` (`IndonesianAppStrings` & `EnglishAppStrings` kept in 1:1 parity), and reusable components (`CuyaCards.kt`, `CuyaControls.kt`, `CuyaStates.kt`).
7. **`feature/*` & `ui/`**: 8 ViewModels + 8 screens + `CuyaMainScaffold` 5-tab navigation (`Home`, `Learn`, `Challenge`, `Progress`, `Profile`) + supporting routes (`Bookmarks`, `Settings`, `LessonDetail`). Manual lazy DI via `CuyaDailyAppContainer` (zero Dagger/Hilt reflection overhead).

---

## 4. Non-Negotiable Engineering Rules

1. **Android 6.0 – 17 (`minSdk 23`, `compileSdk 37`) Compatibility:**
   - Do NOT upgrade libraries (`navigation-compose`, `datastore-preferences`, `core-ktx`, etc.) to versions enforcing `minSdk > 23` without running `:app:dependencies` & `processDebugMainManifest`.
   - Never use `@RequiresApi` without an API 23 fallback; never enable Android 12+ `dynamicColor` (protects Ocean Blue branding & API 23 consistency); use `Locale.forLanguageTag` (API 21+) instead of API 24+ APIs.
   - Maintain `SystemBarStyle.light` dark scrim for API 23–25 3-button nav contrast (`MainActivity.kt`) and `Theme.CuyaDaily` cold-start backgrounds (`values/styles.xml`, `values-night/styles.xml`).
2. **3 GB RAM Budget:**
   - All ViewModel `StateFlow`s MUST use `SharingStarted.WhileSubscribed(5_000)` and screens MUST use `collectAsStateWithLifecycle()`.
   - Keep `CuyaDailyAppContainer` lazy on `applicationContext`.
   - Use SQL projections (e.g., `isDecisionLabCompleted` in `CatalogDao`) rather than loading large history lists into memory.
   - Use keyed `LazyColumn` / `LazyRow` lists without heavy bitmaps.
3. **Concurrency & State Integrity:**
   - Guard all DB write actions synchronously (`isSavingAction`) before `viewModelScope.launch` to block double-tap duplicate history records.
   - Keep one-shot snackbar triggers (`reflectionSavedAtMs`, `wipeCompletedAtMs`, `preferencesResetAtMs`, `actionError`) paired with explicit ViewModel dismiss callbacks so screen rotation does not replay them.
4. **Design System & Accessibility:**
   - Every interactive target MUST be `>= 48.dp` (`CuyaSpacing.MinTouchTarget`).
   - Every screen and control MUST support `readerFontScale` up to `1.40f` on `360dp`-wide viewports without clipped text (use wrapping / `BoxWithConstraints` / `FlowRow` where narrow buttons or badges exist).
   - Never pass system `WindowInsets` into nested tab `Scaffold`s inside `CuyaMainScaffold` (use `contentWindowInsets = WindowInsets(0, 0, 0, 0)` on nested tab scaffolds like `ProgressScreen`).
5. **Bilingual Parity (`id` & `en`):**
   - Never add a UI string to `AppStrings` without adding both `IndonesianAppStrings` and `EnglishAppStrings` translations and keeping placeholder tokens (`%d`, `%1$d`, `%s`) aligned.
   - All new lessons require complete `id` + `en` localizations, 3–5 quizzes + explanations, 1 non-absolutist Decision Lab (2+ options with rationale, consequences, alternative perspective, cognitive biases), reflection prompt, and open/academic attribution (`source`, `license`).

---

## 5. Content & Editorial Quality Policy (Seed Packs)

Every lesson in `cuya_core_v1` MUST satisfy these standards:
- [x] **Automated Structural Integrity (`SeedIntegrityValidator` + `OfflineSeedIntegrityTest`):** 6 categories, 12 lessons, 24 `id`/`en` localizations, 3–5 quiz questions per lesson/language (74 total) with valid `correctOptionIndex` and non-blank `explanationText`, 1 Decision Lab per lesson/language (24 total) with multi-perspective non-absolutist options, non-blank `reflectionPrompt`, and open-license/academic attribution.
- [x] **Original Writing & License Safety (Code Author Audit):** No verbatim copyrighted third-party textbook dumps; concise 3–5 minute original explanations referencing OpenStax (CC BY 4.0), UNESCO MIL, NIST, EFF, WHO, Ostrom, Tversky & Kahneman, Bender et al.
- [ ] **External Human Subject-Matter / Native Copy Review (`UNREVIEWED BY HUMAN EDITOR`):** Automated checks and AI static audits cannot substitute for a human Indonesian/English educator reviewing domain accuracy, tone, and pedagogy before public Play Store distribution. Mark new or modified packs with `UNREVIEWED BY HUMAN EDITOR` until reviewed by SURYA ALFARIZKY or a designated human editor.

---

## 6. Git, GitHub & Multi-Environment Sync Workflow

### Current Environment Note
The headless AI Studio container starts **without a `.git` repository** initialized (`git status` returns `fatal: not a git repository`). Before pushing to GitHub or creating an `android-preview` branch, initialize Git from `/app/applet` and sync carefully with your remote repo.

### Standard Workflow (Android Studio / GitHub ↔ AI Studio)
1. **Before editing in a new session:** Pull/inspect `project-docs/checkpoints/PROJECT_CONTINUATION_STATE.md` and `docs/DEVELOPMENT_CHECKPOINT.md`. Never overwrite upstream work from another IDE without rebasing/merging.
2. **Commit Conventions (Conventional Commits):**
   - `feat(android): ...`, `fix(ui): ...`, `test(lesson): ...`, `docs(guide): ...`, `chore(ci): ...`
   - Keep Stage 1 changes strictly decoupled from Stage 2/3 experiments (use dedicated feature branches when Stage 2 begins).
3. **Never Commit Sensitive or Generated Files:**
   - Keep `local.properties`, `.gradle/`, `build/`, `*.jks`, `*.keystore`, `.env` untracked (`android/.gitignore`).
   - **DO commit** `android/app/schemas/com.cuya.daily.core.database.CuyaDailyDatabase/1.json` once generated on the first successful Android Studio/CI KSP build!
4. **Creating Clean Root-Level Android Preview Branch (`git subtree split`):**
   ```bash
   git subtree split --prefix=android -b android-preview
   # Push android-preview to a preview branch/repo whose root IS Android Gradle:
   git push origin android-preview
   ```
5. **Syncing Changes Back from Android Studio into `/android/`:**
   - If you edited inside the `/android/` monorepo directly: `git pull --rebase origin main`.
   - If you made quick fixes on `android-preview`: pull them back cleanly via `git subtree merge --prefix=android android-preview` (never copy-paste whole folders blindly).

---

## 7. Verification Policy & Release Quality Gates

**Golden Rule of Honest Reporting:**
- **NEVER** claim `./gradlew assembleDebug`, `./gradlew testDebugUnitTest`, `./gradlew lintDebug`, `./gradlew connectedDebugAndroidTest`, or Android 6.0–17 device tests passed if they were only inspected statically or ran in a container without JDK/Android SDK. Always label checks accurately as **`STATIC PASS`**, **`EXECUTED PASS`**, **`FAILED`**, or **`BLOCKED`** with the exact blocker.

### Mandatory Quality Gates Before Any Public Release (`versionCode > 1`)
1. `./gradlew --version` (Gradle `9.3.1`, JDK `17`)
2. `./gradlew :app:dependencies --configuration debugRuntimeClasspath` (confirm zero transitive deps require `minSdk > 23`)
3. `./gradlew processDebugMainManifest` (confirm `applicationId = com.cuya.daily`, zero `INTERNET` permission)
4. `./gradlew :app:testDebugUnitTest` (100% pass across all 13 JVM unit test suites)
5. `./gradlew :app:lintDebug` (0 errors)
6. `./gradlew :app:assembleDebug :app:assembleRelease` (compile Kotlin/Compose/KSP, generate `schemas/.../1.json`, verify R8/ProGuard)
7. `./gradlew :app:connectedDebugAndroidTest` (verify `CuyaDailyDatabaseInstrumentedTest` on real SQLite Android)
8. Manual Airplane Mode smoke test on **API 23** (Android 6.0) and **API 37** (Android 17) with **3 GB RAM** profiling and `1.40x` reader font scale.
