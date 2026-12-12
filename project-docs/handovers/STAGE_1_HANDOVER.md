# STAGE_1_HANDOVER.md — CUYA DAILY Ready-for-Device-QA & GitHub Sync Handover

**Date:** 2026-12-12  
**Identity:** `CUYA DAILY` · `com.cuya.daily` · `versionName = "1.0.0"` · `versionCode = 1` · `minSdk = 23`

---

## 1. Current Verified State

- **Codebase:** Stage 1 Offline Core complete (`6` categories, `12` bilingual lessons, `74` quizzes, `24` Decision Labs, `172` bilingual UI strings, Room v1 with `1.json` exported schema, DataStore preferences, Ocean Blue Material 3 Light/Dark/System theme, `@Immutable` domain models, stateless `*ScreenContent` previews across all 11 screens & 4 Lesson stages).
- **Latest Verification Results (Post-Prompt 2 Edits):**
  - `./gradlew :app:testDebugUnitTest`: **PASS** (`15` suites, `36` tests, `0` failures/errors/skips — includes `EndToEndLearningFlowTest`, expanded `OfflineSeedIntegrityTest`, and `BookmarksViewModelTest`)
  - `./gradlew :app:lintDebug`: **PASS** (`0` errors, `22` warnings — all 5 `[IconLauncherShape]` warnings fixed)
  - `./gradlew :app:assembleDebug` + `compile_applet`: **PASS** (`app/build/outputs/apk/debug/app-debug.apk`, `20.05 MB`)
  - `./gradlew :app:assembleRelease`: **PASS** (`app/build/outputs/apk/release/app-release.apk`, `1.82 MB`, R8 + resource shrinking + `lintVitalRelease` clean)
- **Privacy & Cost Verification:** Zero `INTERNET` / `AD_ID` permissions in merged debug/release manifests, zero hardcoded credentials, zero ads/billing/analytics/AI SDKs, Rp0 runtime cost.
- **New Documentation in `project-docs/`:**
  - `project-docs/progress-reports/FINAL_QA_AND_RELEASE_READINESS_REPORT.md`
  - `project-docs/progress-reports/DEVICE_TEST_CHECKLIST.md`

---

## 2. Immediate Next Steps in Android Studio / Local Workstation

1. **Run Instrumented SQLite Tests (`CuyaDailyDatabaseInstrumentedTest`):**
   ```bash
   ./gradlew :app:connectedDebugAndroidTest
   ```
2. **Visual Previews & Device QA Checklist (`project-docs/progress-reports/DEVICE_TEST_CHECKLIST.md`):**
   - Inspect `ui/preview/DesignSystemPreviews.kt` and `ui/preview/ScreenPreviews.kt` in Android Studio Preview across Light/Dark/System, ID/EN, and `360dp @ 1.40x`.
   - Execute full Airplane Mode manual QA on **Android 6.0 (API 23)** and **Android 16/17 (API 36/37)** with a **3 GB RAM** baseline and **TalkBack** enabled.
3. **Pre-Release Hardening & Editorial Sign-Off:**
   - Replace `debugConfig` signing on `buildTypes.release` with a secure production keystore (passed via environment/local secrets outside git).
   - Restore `compileSdk = 37` and `targetSdk = 37` in `app/build.gradle.kts` when building with Android SDK 37.
   - Complete human editorial review of the 12 bilingual lessons, 74 quizzes, and 24 Decision Labs.
4. **GitHub Sync (`https://github.com/itsmecuya/CUYA-DAILY`):**
   - Review `git status` locally, commit updated source, launcher icons, tests, `1.json`, and `project-docs/`, push, and verify `.github/workflows/android-ci.yml`.
