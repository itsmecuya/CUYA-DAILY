# PROJECT_CONTINUATION_STATE.md — Live Handoff & Continuation Snapshot

**Last Updated:** 2026-12-12  
**Project:** CUYA DAILY (`com.cuya.daily` · `versionName = "1.0.0"` · `versionCode = 1`)  
**Current Milestone:** Stage 1 Offline Core MVP — Source Preservation & GitHub Recovery Prepared (Awaiting Safe Sync to Official Repository & First Gradle Build)

---

## 1. Source Preservation & Repository Status Snapshot

| Dimension | Status | Evidence / Details |
| :--- | :---: | :--- |
| **Source Preservation Status** | **VERIFIED (LOCAL EXPORT READY)** | All `117` tracked workspace files audited (`57` main `.kt`, `16` test `.kt`, `1` `androidTest` `.kt`, `10` XML, `7` Gradle/wrapper files, `9` docs, `.github/workflows/android-ci.yml`, `PROJECT_AI_GUIDE.md`, `PROJECT_CONTINUATION_STATE.md`, root config/Vite stub). Export archive `recovery/CUYA_DAILY_ANDROID_SOURCE_EXPORT.tar.gz`, archive checksum `recovery/CUYA_DAILY_EXPORT.tar.gz.sha256`, per-file manifest `recovery/CUYA_DAILY_SOURCE_MANIFEST_SHA256.txt`, and `recovery/GITHUB_RECOVERY_AND_INTEGRATION.md` created and verified. |
| **Git Repository Status** | **NOT INITIALIZED** | `git rev-parse --is-inside-work-tree`, `git status`, `git remote -v`, `git branch -a`, `git log` all return `fatal: not a git repository (or any of the parent directories): .git`. Per safety directive, `git init` was **NOT** run blindly. |
| **GitHub Sync Status** | **BLOCKED / NOT SYNCED** | No `.git` metadata, no `origin` remote, no `gh` CLI, no `~/.ssh`, and no GitHub auth environment variables exist in this sandbox. **Source is NOT yet stored on GitHub.** |
| **Branch** | **NONE (NO `.git`)** | Target integration flow: clone official repo -> branch `sync/stage1-source-recovery` -> PR to `main` -> post-sync `git subtree split --prefix=android -b android-preview`. |
| **Commit** | **NONE (NO `.git`)** | No local or remote Git commits exist inside `/app/applet`. |
| **Official Identity & SDKs** | **VERIFIED (STATIC)** | `app_name = "CUYA DAILY"`, `applicationId = "com.cuya.daily"`, `namespace = "com.cuya.daily"`, `versionName = "1.0.0"`, `versionCode = 1`, `minSdk = 23`, `compileSdk = 37`, `targetSdk = 37`, Room `version = 1` (`exportSchema = true`). |
| **Room Schema Export (`1.json`)** | **NOT RUN (BLOCKED)** | `room.schemaLocation = "$projectDir/schemas"` is configured in `android/app/build.gradle.kts`, but `android/app/schemas/` does not exist yet because KSP/Gradle cannot execute in this Node.js container. |

---

## 2. Completed Work (Code, Static Audit & Recovery Artifacts)

- **Stage 1A/1B/1C Offline Core MVP + Hardening Pass:**
  - `CuyaDailyDatabase` (Room `v1`, 9 tables), `CatalogDao`, `LearningActivityDao`, `DatabaseMigrations`, `SearchQuerySanitizer`, `RoomOfflineLearningRepository`, `OfflineContentSeeder` (`Mutex` + `@Upsert`), `UserPreferencesDataStore` (preserves `onboardingCompleted` across reset; default-`false` Stage 2/3 opt-in flags).
  - Bundled `cuya_core_v1` pack: `6` categories, `12` lessons, `24` ID/EN localizations, `74` quizzes, `24` Decision Labs (`72` options), open-license attributions (`UNREVIEWED BY HUMAN EDITOR` externally).
  - Ocean Blue Material 3 design system, `AppStrings` (`172` ID/EN keys), `8` ViewModels, `8` screens, 5-tab navigation (`Home`, `Learn`, `Challenge`, `Progress`, `Profile`) + `Bookmarks`, `Settings`, `LessonDetail`, `DesignSystemPreviews`, `13` JVM unit tests + `1` instrumented Room test.
- **Source Preservation & Recovery Package (`/recovery/`):**
  - `recovery/CUYA_DAILY_SOURCE_MANIFEST_SHA256.txt` — SHA-256 manifest of all workspace project files.
  - `recovery/CUYA_DAILY_ANDROID_SOURCE_EXPORT.tar.gz` + `recovery/CUYA_DAILY_EXPORT.tar.gz.sha256` — complete compressed archive including hidden files (`.github/workflows/android-ci.yml`, `android/.gitignore`, `.gitignore`, `.env.example`) and executable Gradle wrapper (`gradlew`, `gradlew.bat`, `gradle-wrapper.jar`, `gradle-wrapper.properties`).
  - `recovery/GITHUB_RECOVERY_AND_INTEGRATION.md` — non-destructive GitHub integration & `android-preview` playbook.

---

## 3. Complete Inventory of Latest Changes (Recovery & Stage 1 Hardening)

- **New Recovery & Continuity Files:**
  - `PROJECT_AI_GUIDE.md`
  - `PROJECT_CONTINUATION_STATE.md`
  - `recovery/GITHUB_RECOVERY_AND_INTEGRATION.md`
  - `recovery/CUYA_DAILY_SOURCE_MANIFEST_SHA256.txt`
  - `recovery/CUYA_DAILY_ANDROID_SOURCE_EXPORT.tar.gz`
  - `recovery/CUYA_DAILY_EXPORT.tar.gz.sha256`
- **Modified Android Source, Tests & Docs (Prior Stage 1 Hardening Pass):**
  - Main Kotlin (`14` files): `AppStrings.kt`, `ChallengeScreen.kt`, `HomeScreen.kt`, `LearnViewModel.kt`, `CuyaDailyApp.kt`, `LessonViewModel.kt`, `LessonDetailScreen.kt`, `ProgressViewModel.kt`, `ProgressScreen.kt`, `BookmarksScreen.kt`, `ProfileAndSettingsViewModel.kt`, `ProfileScreen.kt`, `SettingsScreen.kt`, `DesignSystemPreviews.kt`.
  - Unit Test Kotlin (`4` files): `LearnViewModelTest.kt`, `LessonViewModelTest.kt`, `ProgressViewModelTest.kt`, `ProfileAndSettingsViewModelTest.kt`.
  - Docs (`4` files): `android/docs/DEVELOPMENT_CHECKPOINT.md`, `STAGE_1_FINAL_AUDIT.md`, `TESTING_AND_QA.md`, `CONTENT_REVIEW_AND_ATTRIBUTION.md`.
- **Deleted Files:** `0` files deleted in this pass (prior Identity Alignment moved legacy `com/itsmecuya/cuyadaily/...` Kotlin paths to `com/cuya/daily/...` and removed the old directory tree).
- **Untouched Root Web Stub Files:** `package.json`, `vite.config.ts`, `tsconfig.json`, `index.html`, `metadata.json`, `bun.lock`, `.env.example`, `.gitignore`, `src/*`.

---

## 4. Exact Blockers

1. **GitHub Connectivity & Repository Access (`BLOCKED`):** No `.git`, no `origin` remote, no `gh` CLI, no SSH/HTTPS credentials in sandbox.
2. **Gradle / JDK / Android SDK Execution (`BLOCKED`):** Container runs `nodejs22` without JDK 17, `kotlinc`, Android SDK, Gradle daemon, `adb`, or Emulator. Therefore:
   - `./gradlew :app:dependencies --configuration debugRuntimeClasspath` -> `BLOCKED`
   - `./gradlew processDebugMainManifest` -> `BLOCKED`
   - `./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleRelease` -> `BLOCKED`
   - `./gradlew :app:connectedDebugAndroidTest` & API 23/37 / 3 GB RAM device tests -> `NOT RUN (BLOCKED)`
3. **Android Preview Branch Feasibility:** Structurally `READY` (`android/` is single-flavor producing `app/build/outputs/apk/debug/app-debug.apk`), **EXECUTION BLOCKED** until source is synced to the official GitHub repository first.
4. **Stage 2 & Stage 3:** **NOT STARTED** (frozen until source recovery, GitHub sync, and Stage 1 Gradle/device verification pass).

---

## 5. Next Exact Action

1. Download the project or `recovery/CUYA_DAILY_ANDROID_SOURCE_EXPORT.tar.gz` (+ `.sha256`) to your local workstation and verify checksum with `sha256sum -c recovery/CUYA_DAILY_EXPORT.tar.gz.sha256`.
2. Follow `recovery/GITHUB_RECOVERY_AND_INTEGRATION.md` (Scenario A if an official GitHub repo exists): clone the official repo, create branch `sync/stage1-source-recovery`, diff against the extracted `/android/` and `.github/workflows/android-ci.yml`, and run:
   ```bash
   cd android
   ./gradlew :app:dependencies --configuration debugRuntimeClasspath
   ./gradlew processDebugMainManifest
   ./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
   ```
3. Commit synced files + generated `android/app/schemas/com.cuya.daily.core.database.CuyaDailyDatabase/1.json`, push to GitHub, and only **after** `main` is verified, optionally run `git subtree split --prefix=android -b android-preview` for Google AI Studio Android Preview.
