# ADR 001: Container SDK 36 Alignment, Root Gradle Layout, and Temporary Release Validation Signing

**Date:** 2026-12-12  
**Status:** Accepted (Container-Scoped Deviations Documented for Production Alignment)  
**Scope:** `app/build.gradle.kts`, repository root layout

---

## Context

1. The Google AI Studio Android build container provides **JDK 21.0.13.1**, **Gradle 9.3.1**, **Android SDK 36 / 36.1**, and **Build-Tools 36.0.0**, and does **not** currently provide **Android SDK 37**.
2. The AI Studio Android build verification runtime executes `:app:assembleDebug` from the workspace root rather than `/android/`.
3. Validating R8 minification (`isMinifyEnabled = true`, `isShrinkResources = true`) and `lintVitalRelease` via `./gradlew :app:assembleRelease` requires a configured signing config on the `release` build type.

## Decisions

1. **Temporary `compileSdk = 36` & `targetSdk = 36`:** Retained `compileSdk = 36` and `targetSdk = 36` in `app/build.gradle.kts` so local Gradle builds, unit tests, lint, and R8 release verification execute reliably in the container without missing-platform failures.
2. **Root Android Gradle Layout:** Promoted the Android project (`app/`, `gradle/`, `build.gradle.kts`, `settings.gradle.kts`, `gradle.properties`, `gradlew`, `docs/`) to workspace root and removed unused React/Vite template stubs so `compile_applet` builds cleanly.
3. **Temporary `debugConfig` on `buildTypes.release`:** Configured `signingConfigs.create("debugConfig")` pointing to `${rootDir}/debug.keystore` so `./gradlew :app:assembleRelease` validates ProGuard/R8 rules (`proguard-rules.pro`) and resource shrinking end-to-end.

## Consequences & Required Follow-Up Before Play Store Release

- Before uploading AAB/APK artifacts to Google Play Console, replace `signingConfig = signingConfigs.getByName("debugConfig")` in `buildTypes.release` with a dedicated production release keystore (injected via CI secrets / environment variables, never committed to Git).
- When building in Android Studio or a CI runner that has Android SDK 37 installed, restore `compileSdk = 37` and `targetSdk = 37` if targeting Android 17 (API 37) is required.
- When syncing to `https://github.com/itsmecuya/CUYA-DAILY`, keep a single consistent directory convention (either root Gradle layout or `/android/`).
