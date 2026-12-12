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

- **21 Verified Bilingual Offline Lessons** across 6 life areas (`di_01..04`, `td_01..03`, `lp_01..04`, `me_01..04`, `st_01..03`, `wc_01..03`) with concepts, comparisons, 64 quizzes/language (with explanations), 21 Decision Lab scenarios, micro-experiments, Think Labs, and personal reflections.
- **Everyday Life Intelligence & Practical Application Engine**: `21` curated bilingual Decision Simulator scenarios with priority/risk trade-off evaluation (`DecisionSimulatorScreen.kt`), `21` structured practical experiments across `8` categories with full lifecycle tracking (`Planned` -> `Started` -> `Completed` -> `Evaluated` / `Abandoned`), filterable **Action History** (`ActionHistoryScreen.kt`), and conservative practical insights kept strictly separate from lesson mastery.
- **Cross-Domain Intelligence & Interactive Knowledge Map**: Curated conceptual knowledge graph (`35` validated cross-domain & foundational links across all `6` domains and `21` topics) separating catalog structure from personal mastery (`Not Started` -> `Started` -> `Completed` -> `Reviewed` -> `Retained` -> `Mastered` / `Needs Reinforcement`), interactive visual Canvas + Focus Subgraph inspection, and Smart Cross-Domain Next Steps.
- **Open Knowledge Discovery (Optional Online, Cached Offline)**: HTTPS-only search across **Wikipedia REST + MediaWiki Search fallback**, **Open Library**, and **OpenAlex**, bounded `512 KB` response reads, `14`-day enveloped disk cache (max `40` files), and clear attribution/error recovery controlled by the Settings toggle.
- **Adaptive Spaced-Repetition Retention Engine**: Transparent rule-based local scheduler (`1d` / `2d` / `3d` / `4d` -> up to `30d`) with a dedicated 4-step Retrieval, Misconception Check, Scenario Application, and Confidence Review session.
- **CUYA Mind Map & Cross-Domain Insights**: Lightweight interactive Compose `Canvas` radial overview + evidence-grounded on-device insights explaining *why* each pattern appears from real local progress (including reflection and practical-action awareness without inflating mastery).
- **CUYA Adventure (7 Steps)**: Optional, zero-shame growth journey linked to real lessons and logged `DO` experiments.
- **Zero-Cost User-Mediated Google Ecosystem** (in **Settings → Connected Services**):
  - **Backup & Restore (Local / Google Drive via SAF)**: Versioned JSON (`schemaVersion = 1`) backup with bounded `5 MB` UTF-8 stream reads, `sanitizeBackupEnvelope()` bounds/deduplication, and atomic single-transaction DataStore restore.
  - **Google Calendar**: User-confirmed `ACTION_INSERT` event scheduling.
  - **Google Sheets**: RFC-4180 CSV export via SAF with spreadsheet formula neutralization (`=`, `+`, `-`, `@`, `\t`, `\r`).
  - **Gmail**: User-confirmed `mailto:` summary draft composer.
  - **Google Maps**: `geo:0,0?q=...` URI discovery for libraries and science museums (no Maps SDK or location permission).
  - *Note*: Direct Google OAuth API sync is **not active** and clearly labeled in the UI.
- **Adaptive & Off-Main-Thread Performance**: Catalog preloading (`Dispatchers.IO`) and reactive graph/retention computations (`Dispatchers.Default`); bottom `NavigationBar` on compact phones (`< 600dp`), side `NavigationRail` with centered `880dp` max-width container and two-pane responsive Knowledge Map & Decision Simulator on tablets/large screens; `>=48dp` interactive targets.
- **Expansion Foundations (`v1.1.0-foundations`)**: Shared acyclic architecture boundaries (`ModuleDependencyPolicy`, `ExpansionModuleRegistry`), versioned contracts (`DomainContracts`, `EvidenceRecord`), provider-agnostic intelligence core (`IntelligenceRouter` with local deterministic fallback), privacy/consent & OAuth boundary specs (`ConsentLedger`, `GoogleOAuthBoundarySpec`, `SecureTokenVault`), resumable/rollback adaptive pack engine (`AdaptiveUpdateCoordinator` — endpoint honestly unconfigured at Rp0), generalized simulation (`GeneralizedSimulationEngine`), anti-inflation skill framework (`SkillAssessmentEvaluator`), acyclic project/action engine (`ProjectActionEngine`), and conflict/budget runtime reliability (`AdaptiveRuntimeInfrastructure`). See `project-docs/EXPANSION_FOUNDATIONS_ARCHITECTURE.md`.
- **Themes & Typography**: Light, Dark, and System themes; bundled Outfit, Plus Jakarta Sans, and Lora fonts; optimized image assets for 3 GB RAM devices.

## Build & Test

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest --rerun-tasks
```

### Current Verification Status (`v1.1.0-foundations`)
- Debug compile & Compose Previews (`compile_applet`): **PASS** (0 Kotlin compiler warnings)
- JVM unit tests (`133/133` across `18` suites): **PASS**
- Release APK build (`assembleRelease`): **NOT RUN** in current verification cycle (see `project-docs/CONTINUATION_CHECKPOINT.md`)
- Physical device / live HTTP / multi-viewport visual render QA: **NOT RUN** (no emulator/ADB in cloud build environment)

## Privacy & Permissions

Only two normal install-time permissions are declared (no runtime popups):
- `android.permission.ACCESS_NETWORK_STATE` — automatic offline/online connectivity detection.
- `android.permission.INTERNET` — explicit HTTPS queries to public open knowledge APIs (Wikipedia, Open Library, OpenAlex) with local offline caching and zero personal data sent.

There are no location, storage, camera, microphone, contacts, or calendar-read permissions.
