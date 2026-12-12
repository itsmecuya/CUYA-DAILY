# CUYA DAILY — Android Native (Stage 1)

**Developer:** SURYA ALFARIZKY — ITSME.CUYA  
**Official Identity:** `com.cuya.daily` · Version `1.0.0` (`versionCode = 1`)  
**Tagline:** *Learn Something. Do Something. Grow Every Day.*  
**Learning Loop:** `Learn → Think → Apply → Reflect → Grow`

CUYA DAILY is an offline-first Android Native learning application built with **Kotlin**, **Jetpack Compose**, **Material 3 (Ocean Blue)**, **Room**, and **DataStore**. Stage 1 operates 100% locally with **Rp0 operational cost**, zero mandatory login, zero ads/paywalls, and zero `INTERNET` permission.

---

## Key Capabilities (Stage 1 Offline Core)

- **12 Original Bilingual Lessons (`id` & `en`)** across 6 knowledge categories (`Digital Intelligence`, `Thinking & Decision Making`, `Life & Personal Development`, `Money & Entrepreneurship`, `Science & Technology`, `World, Civics & Environment`).
- **4-Stage Learning Flow per Lesson:**
  1. **Concept Summary** (3–5 minute read, practical examples, key takeaways, licensed references).
  2. **Comprehension Quiz** (3–4 questions per lesson with per-question explanations and best-score tracking).
  3. **1-Step Decision Lab** (non-absolutist dilemma with rationale analysis, likely consequences, alternative perspective, and cognitive biases).
  4. **Personal Reflection & Completion** (private local notes stored in Room).
- **5-Tab Navigation:** `Home`, `Learn` (debounced offline search + category filters), `Challenge` (quiz & Decision Lab readiness), `Progress` (mastery + history), `Profile`, plus supporting `Bookmarks` (with Undo snackbar) and `Settings`.
- **Accessibility & Comfort:** Light, Dark, and System themes; live Reader Font Scale (`0.85x–1.40x`); `48.dp` minimum touch targets; WCAG AA contrast tokens; tuned for **3 GB RAM** devices across **Android 6.0 (API 23) – Android 17 (API 37)**.

---

## Verified Toolchain

| Component | Version | Notes |
| :--- | :--- | :--- |
| Gradle Wrapper | `9.3.1` | Included (`gradlew`, `gradlew.bat`, `gradle-wrapper.jar`) |
| Android Gradle Plugin | `9.1.1` | Minimum AGP officially supporting Android API 37 |
| Kotlin | `2.4.21` | Built-in AGP 9.x Kotlin + Compose & Serialization plugins |
| KSP | `2.3.6` | Room annotation processing (`exportSchema = true`) |
| JDK | `17` | Required for Gradle / AGP 9.1.1 |
| `minSdk` / `compileSdk` / `targetSdk` | `23` / `37` / `37` | Android 6.0 Marshmallow through Android 17 |

---

## Opening & Building in Android Studio

1. Open the **`/android/`** directory (not the repository root) in Android Studio.
2. Ensure **JDK 17** and **Android SDK Platform 37** (plus SDK 23 for compatibility testing) are installed.
3. Sync Gradle, then run from `/android/`:

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
./gradlew :app:assembleDebug
```

> **Note on Google AI Studio Browser Preview:** The Google AI Studio workspace preview only renders the unused root Vite web stub (`/src/App.tsx`). It cannot execute Android Runtime or Jetpack Compose. Use **Android Studio Compose Preview** (`ui/preview/DesignSystemPreviews.kt`) or an **Android Emulator / Device** to inspect the actual UI.

---

## Documentation Index

- [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) — Module layout, StateFlow lifecycle, 5-tab navigation, and 3 GB RAM tuning
- [`docs/DATABASE_AND_MIGRATION.md`](docs/DATABASE_AND_MIGRATION.md) — Room schema v1, DAOs, `@Upsert` seeding, DataStore, and migration rules
- [`docs/TESTING_AND_QA.md`](docs/TESTING_AND_QA.md) — JVM unit tests, Room instrumented tests, and API 23–37 QA checklist
- [`docs/CONTENT_REVIEW_AND_ATTRIBUTION.md`](docs/CONTENT_REVIEW_AND_ATTRIBUTION.md) — Content inventory, sources, and open licenses
- [`docs/STAGE_1_FINAL_AUDIT.md`](docs/STAGE_1_FINAL_AUDIT.md) — Technical audit report & verification boundaries
- [`docs/DEVELOPMENT_CHECKPOINT.md`](docs/DEVELOPMENT_CHECKPOINT.md) — Official identity audit, Stage 1 checkpoint, CI status & next steps
- [`CONTRIBUTING.md`](CONTRIBUTING.md) — Engineering and content contribution guidelines
