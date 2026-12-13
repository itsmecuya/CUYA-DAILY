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
- **Expansion Wave 1 — 38 Connected Growth & Intelligence Studios (`v1.2.0-wave1`)**: Built directly on the `v1.1.0-foundations` acyclic core (`ModuleDependencyPolicy`, `ExpansionModuleRegistry`, `IntelligenceRouter`, `ConsentLedger`, `AdaptiveUpdateCoordinator`, `GeneralizedSimulationEngine`, `SkillAssessmentEvaluator`, `ProjectActionEngine`, `ConflictResolutionEngine`). Accessible via **Home**, **Challenge**, **Progress**, **Profile**, and **Settings**:
  - **9-Domain Life Simulator**: Interactive sliders & deterministic variable deltas across Financial, Business, Career, Negotiation, Conflict Resolution, Crisis Education, Scientific Experiment, Systems Thinking, and Strategic Foresight.
  - **Decision Calibration Journal (#38)**: Log time-bounded predictions (`1%..99%`), resolve real outcomes, and inspect exact Brier scores, confidence calibration buckets, bias index, and honest sample-size checks (`<5` samples flagged clearly).
  - **Expert Council (non-impersonating mental models), Debate Arena, Decision Matrix, Financial/BNPL Lab & Research Hub**.
  - **Anti-Inflation Skill Forge & Cycle-Safe Project Execution Engine**, **Personal Knowledge Vault**, **Life Playbook Builder**, **Creative & Creator Pack Studios**, **Longitudinal Personal Intelligence (`>=5` evidence guard)**, and **Trust & AI Governance**.
  - **ECDSA P-256 Signed Zero-APK Update Engine & Dynamic Catalog Merge (`AdaptiveUpdateCoordinator`, `CuyaCatalogRepository`, Studio `#31`)**: Real bounded HTTPS transport (`8s`/`10s` timeouts, `.part` HTTP Range resume, HTTP `416` recovery, pre-request & redirect DNS-resolved SSRF/IPv4/IPv6 checks), fail-closed canonical manifest signature verification (`ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE` with `TrustedKeyRing` key rotation, `validFromIso`, `rotatedKeyIds`, and zero private keys in APK), `lastVerifiedManifestVersion` rollback protection, `previousSha256Hex` + `previousVersion` rollback, pack removal, and runtime injection of validated remote lessons & case studies (`RemoteContentProvenance`) into **Explore**, **Lesson Detail**, and **Real-World Case Library** without overwriting built-in content. Defaults honestly to `ENDPOINT_NOT_CONFIGURED` / `TrustedKeyRing: NOT CONFIGURED` at Rp0 until an owner provisions an HTTPS manifest host and public key. See `project-docs/EXPANSION_WAVE1_ARCHITECTURE.md`, `project-docs/REMOTE_UPDATE_AND_PUBLISHING.md`, and `project-docs/INTEGRATION_ROADMAP.md`.
- **Themes, Accessibility & Typography**: Light, Dark, and System themes, plus **Calm Mode** (`accessibleCalmMode`), **High Contrast Boost** (`highContrastBoost`), **Guided Reading Focus** (`readingGuidedFocus`), `>= 48dp` interactive targets on settings/lesson/studio actions, dynamic reader typography scale, bundled Outfit, Plus Jakarta Sans, and Lora fonts, Auto Backup allowlist rules (`backup_rules.xml` / `data_extraction_rules.xml`), and 3 GB RAM asset discipline.

## Build & Test

```bash
./gradlew :app:assembleDebug
./gradlew :app:lintDebug
./gradlew :app:assembleRelease
./gradlew :app:testDebugUnitTest --rerun-tasks
```

### Current Verification Status (`v1.3.1`)
- Debug compile & Compose Previews (`compile_applet`): **PASS** (0 Kotlin compiler warnings)
- JVM unit tests (`162/162` across `20` suites): **PASS** (`0` failed, `0` skipped)
- Android Lint (`./gradlew :app:lintDebug`): **PASS (`0 errors`, `40 warnings`, `1 hint`)**
- Release APK build & Lint Vital (`./gradlew :app:assembleRelease`): **PASS** (`app/build/outputs/apk/release/app-release.apk`, `14.57 MiB` — signed with `debugConfig` for local QA only; **NOT Play Store ready**)
- Physical device / 3 GB RAM / emulator UI / live HTTPS CDN / Google OAuth external flows: **NOT RUN / NOT CONFIGURED** (no physical device, RAM profiler, ADB emulator, or external credentials in cloud build environment; see `project-docs/FIELD_QA_CHECKLIST.md` & `project-docs/INTEGRATION_ROADMAP.md`)

## Privacy & Permissions

Only two normal install-time permissions are declared (no runtime popups):
- `android.permission.ACCESS_NETWORK_STATE` — automatic offline/online connectivity detection.
- `android.permission.INTERNET` — explicit HTTPS queries to public open knowledge APIs (Wikipedia, Open Library, OpenAlex) and optional user-configured signed static manifest updates, with zero personal data transmitted.

There are no location, storage, camera, microphone, contacts, or calendar-read permissions.
