# CUYA DAILY (Android)

> **Discover. Think. Do. Grow.** — *Make Every Day Count.*

**CUYA DAILY** is a privacy-first, offline-first, bilingual (**Bahasa Indonesia / English**) Everyday Growth Platform built natively for Android with **Kotlin** and **Jetpack Compose**.

---

## Core Architecture

- **Five Pillars**: Discover, Think, Decide, Do, Grow.
- **Six Life Areas**:
  1. Digital Intelligence
  2. Thinking & Decision Making
  3. Life & Personal Development
  4. Money & Entrepreneurship
  5. Science & Technology
  6. World, Civics & Environment
- **Automatic Hybrid Connectivity**: Uses Android `ConnectivityManager.NetworkCallback` to detect `OFFLINE`, `CHECKING`, `LIMITED`, and `CONNECTED` automatically with **zero manual mode switches**. All core learning, progress, and insight features work completely offline.
- **Rp0 Operating Cost**: Zero paid APIs, zero billing accounts, zero advertising SDKs, zero analytics trackers.

## Key Features

- **18 Verified Bilingual Offline Lessons** across 6 life areas (`di_01..03`, `td_01..03`, `lp_01..03`, `me_01..03`, `st_01..03`, `wc_01..03`) with concepts, comparisons, 55 quizzes/language, 18 Decision Lab scenarios, micro-experiments, Think Labs, and personal reflections.
- **Everyday Life Intelligence & Practical Application Engine**: `18` curated bilingual Decision Simulator scenarios with priority/risk trade-off evaluation (`DecisionSimulatorScreen.kt`), `18` structured practical experiments across `8` categories with full lifecycle tracking (`Planned` -> `Started` -> `Completed` -> `Evaluated` / `Abandoned`), filterable **Action History** (`ActionHistoryScreen.kt`), and conservative practical insights kept strictly separate from lesson mastery.
- **Cross-Domain Intelligence & Interactive Knowledge Map**: Curated conceptual knowledge graph (`28` validated cross-domain & foundational links across all `6` domains and `18` topics) separating catalog structure from personal mastery (`Not Started` -> `Started` -> `Completed` -> `Reviewed` -> `Retained` -> `Mastered` / `Needs Reinforcement`), interactive visual Canvas + Focus Subgraph inspection, and Smart Cross-Domain Next Steps.
- **Adaptive Spaced-Repetition Retention Engine**: Transparent rule-based local scheduler (`1d` / `2d` / `3d` / `4d` -> up to `30d`) with a dedicated 4-step Retrieval, Misconception Check, Scenario Application, and Confidence Review session.
- **CUYA Mind Map & Cross-Domain Insights**: Lightweight interactive Compose `Canvas` radial overview + evidence-grounded on-device insights explaining *why* each pattern appears from real local progress.
- **CUYA Adventure (7 Steps)**: Optional, zero-shame growth journey linked to real lessons and logged `DO` experiments.
- **Zero-Cost User-Mediated Google Ecosystem** (in **Settings → Connected Services**):
  - **Backup & Restore (Local / Google Drive via SAF)**: Versioned JSON (`schemaVersion = 1`) backup and validated restore.
  - **Google Calendar**: User-confirmed `ACTION_INSERT` event scheduling.
  - **Google Sheets**: RFC-4180 CSV export via SAF.
  - **Gmail**: User-confirmed `mailto:` summary draft composer.
  - **Google Maps**: `geo:0,0?q=...` URI discovery for libraries and science museums (no Maps SDK or location permission).
  - *Note*: Direct Google OAuth API sync is **deferred** and clearly labeled in the UI.
- **Adaptive Layout**: Bottom `NavigationBar` on compact phones (`< 600dp`), side `NavigationRail` with centered `880dp` max-width container and two-pane responsive Knowledge Map & Decision Simulator on tablets/large screens.
- **Themes & Typography**: Light, Dark, and System themes; bundled Outfit, Plus Jakarta Sans, and Lora fonts; optimized image assets (~590 KB total) for 3 GB RAM devices.

## Build & Test

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest --rerun-tasks
```

### Current Verification Status
- Debug compile & Compose Previews (`compile_applet`): **PASS**
- JVM unit tests (`101/101` across `12` suites): **PASS**
- Release APK build (`assembleRelease`): **NOT RUN** in current verification cycle (see `project-docs/CONTINUATION_CHECKPOINT.md`)
- Physical device / 6-viewport live visual render QA: **NOT RUN** (no emulator/ADB in cloud build environment)

## Privacy & Permissions

Only two normal install-time permissions are declared (no runtime popups):
- `android.permission.ACCESS_NETWORK_STATE` — automatic offline/online connectivity detection.
- `android.permission.INTERNET` — explicit HTTPS queries to public open knowledge APIs (Wikipedia, Open Library, OpenAlex) with local offline caching and zero personal data sent.

There are no location, storage, camera, microphone, contacts, or calendar-read permissions.
