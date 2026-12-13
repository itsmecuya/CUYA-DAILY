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
  - *Note*: Optional Google Sign-In (`CredentialManager` + Keystore vault) and automatic cloud sync (`GoogleDriveAppDataContractAdapter`) default to private `LOCAL_ONLY_NO_ACCOUNT` / `OWNER_ACTION_REQUIRED` until provisioned via owner config (never unlocks Gemini API quota or requires passwords).
- **Adaptive & Off-Main-Thread Performance**: Catalog preloading (`Dispatchers.IO`), reactive graph/retention computations (`Dispatchers.Default`), Local Cache & Storage Control readout (`Clear Open Knowledge Cache` preserving progress/vault), bottom `NavigationBar` on compact phones (`< 600dp`), side `NavigationRail` on tablets/large screens, and `>=48dp` interactive targets.
- **Expansion Wave 1 & Owner Integration Preparation (`v1.5.0`) — 38 Connected Studios + Honest Integration Readiness**: Built directly on the acyclic foundations (`ModuleDependencyPolicy`, `ExpansionModuleRegistry`, `IntelligenceRouter`, `ConsentLedger`, `AdaptiveUpdateCoordinator`, `SyncEngineCoordinator`, `GoogleIdentityCoordinator`, `OwnerIntegrationConfig`, `IntegrationReadinessEvaluator`). Accessible via **Home**, **Challenge**, **Progress**, **Profile**, and **Settings**:
  - **9-Domain Life Simulator**, **Decision Calibration Journal (#38)**, **Expert Council (#01)**, **Debate Arena (#06)**, **Decision Intelligence (#09)**, **Creative Studio (#10)**, **Research Lab (#13)**, **Anti-Inflation Skill Forge (#07)**, **Project Execution Engine (#14)**, **Personal Knowledge Vault (#15)**, and **Trust, Consent & AI Governance (#19)**.
  - **8-Service Integration Readiness Dashboard (`Settings -> Connected Services`)**: Live non-fabricated status overview for Google Identity, Google Drive (`appDataFolder`), Gemini API, Other AI Providers, Multi-Device Cloud Sync, Dynamic Content CDN, Trusted Publisher Key, and Production Signing across **8 honest states** (`Not configured`, `Ready for configuration`, `Authorization required`, `Connected & verified`, `Connection error`, `Disabled by user`, `Unsupported`, `Blocked by cost/policy`) plus per-service user disclosures (`data accessed`, `offline behavior`, `cost`, `disconnect`), fail-closed `OwnerIntegrationConfig` validation, and clean `owner-integration.properties.example` templates.
  - **Optional Multi-Provider AI & Privacy Redaction (`IntelligenceCore`, `IntelligenceProviders`, `ModelCapabilityRegistry`)**: Runs 100% offline at **Rp0** on `cuya_local_rules` (`deterministic-rules-v1`) by default across Studios `#01`, `#03`, `#06`, `#09`, `#10`, `#13`, `#33`, and optionally routes to user-supplied **Gemini Official API** (`gemini-2.5-flash` / `gemini-2.5-flash-lite`) or **External OpenAI-Compatible** endpoints with **AES-256-GCM Android Keystore** key sealing, unified DNS SSRF/512 KB guards, `429` cooldowns, safe `401`/`403` error sanitization, live **Test Live Connection** verification in Studio `#19`, strict note redaction disclosure (*"What Context Leaves Device?"*), and automatic offline fallback.
  - **Google Identity (`CredentialManager`) & Google Drive `appDataFolder` Cloud Backup (`GoogleIdentityCoordinator`, `GoogleOidcTokenVerifier`, `GoogleDriveAuthorizationCoordinator`, `DriveBackupCoordinator`, `CloudSyncEngine`)**: Optional passwordless Google Sign-In via `AndroidCredentialManagerGateway` + `GoogleOidcTokenVerifier` (`RS256` `SHA256withRSA` verification against Google JWKS with SSRF-guarded caching & key rotation, required `iss`/`aud`/`azp`/constant-time `nonce`/`exp`/`iat`/`nbf`, Play Services support detection, atomic consent persistence) + **separate least-privilege** `AuthorizationClient` integration (`https://www.googleapis.com/auth/drive.appdata` only, zero offline server auth code) with **12-state** lifecycle (`NOT_CONFIGURED`..`ERROR`), Keystore AES-256-GCM sealing (`DRIVE_APPDATA_VAULT_PROVIDER_ID`), paginated `appDataFolder` list/upload (`<= 5 MB` SHA-256 JSON)/download/delete, mandatory restore confirmation dialog, and dual-token / account-switch revocation across `Settings -> Connected Services` and **Studio #19** (`schemaVersion = 1` compatible).
  - **ECDSA P-256 Signed Zero-APK Update Engine & Dynamic Catalog Merge (`AdaptiveUpdateCoordinator`, `PublisherProvisioning`, `CuyaCatalogRepository`, Studio `#31`)**: Bounded HTTPS transport with unified DNS-resolved SSRF protection (`verifyPublicHttpsHost`), `.part` HTTP Range resume, fail-closed `TrustedKeyRing` sourced cleanly from non-secret `BuildConfig` fields (`NOT CONFIGURED` by default at Rp0), `lastVerifiedManifestVersion` rollback protection, `rollbackPack()`/`removePack()`, and built-in ID precedence.
  - **Owner Playbooks (`project-docs/`)**: See [`OWNER_SETUP_GUIDE.md`](project-docs/OWNER_SETUP_GUIDE.md), [`GOOGLE_IDENTITY_SETUP.md`](project-docs/GOOGLE_IDENTITY_SETUP.md), [`AI_PROVIDER_SETUP.md`](project-docs/AI_PROVIDER_SETUP.md), [`REMOTE_UPDATE_AND_PUBLISHING.md`](project-docs/REMOTE_UPDATE_AND_PUBLISHING.md), [`PRODUCTION_SIGNING_GUIDE.md`](project-docs/PRODUCTION_SIGNING_GUIDE.md), [`INTEGRATION_ROADMAP.md`](project-docs/INTEGRATION_ROADMAP.md), [`VISUAL_EXPERIENCE_OVERHAUL_v1.6.0.md`](project-docs/VISUAL_EXPERIENCE_OVERHAUL_v1.6.0.md), and [`DEVELOPER_IDENTITY_ASSETS_v1.6.0.md`](project-docs/DEVELOPER_IDENTITY_ASSETS_v1.6.0.md).
- **Visual-First Discovery & Developer Identity Hub (`v1.6.0`)**:
  - **Custom Domain Concept Diagrams & Visual Progressive Disclosure (`VisualDesignSystem.kt`, `VisualAssetArchitecture.kt`, `LessonDetailScreen.kt`)**: Zero-bitmap Compose `Canvas` diagrams across all 6 life domains, `VisualSummaryCard`, `InfographicCard`, `StorytellingCard` (Misconception vs Objective), `ComparisonVisualCard` (`Think vs Do`, `Completed vs Retained`, Studio `#07`/`#22`/`#30`/`#38`), `InteractiveLearningCard` with on-demand **"Baca Mendalam / Read Deep Dive"** toggles, and full reduced-motion / `readingGuidedFocus` support.
  - **All 38 Expansion Studios Visualized (`ExpansionStudioVisuals.kt`)**: Live `StudioVisualBlueprintCard` schematics and KPI strips across every studio (`#01`–`#38`) plus `DomainMotifBadge` headers in `ExpansionHubScreen`.
  - **Pre-Download Manifest Preview, Pause/Cancel & Storage Breakdown (`Studio #31`)**: `inspectManifest()` previews pack sizes (`formatCompactBytes`), `.part` resume progress, duplicate installed packs, and metered alerts prior to commit, paired with live **Pause** / **Cancel** download controls, JSON-pack vs APK clarity notice, and `Open Knowledge Cache` vs `Adaptive Packs` cleanup.
  - **Developer Hub & Authentic Support QRIS (`DeveloperProfileScreen.kt`, `DeveloperProfileComponents.kt`)**: Authentic unmodified assets (`dev_cuya_logo.png`, `dev_cuya_qris.jpg` verified byte-for-byte via SHA-256), **SURYA ALFARIZKY (`@ITSME.CUYA`)**, all **9 verified social/support links**, zoomable quiet-zone QRIS preview (`PapSky`` / `NMID : ID1022193763185`), and explicit Rp0 zero-lock guarantee.
- **Interactive Studio Upgrades, Experience Intelligence & Bilingual Polish (`v1.7.0`)**:
  - **Daily Growth Pulse Cockpit (`CrossModuleIntelligenceEngine.computeDailyGrowthPulse`, Studios `#11` & `#12`)**: Deterministic daily readiness calculation bounded `15..98%` from active growth streak/days, due retention reviews, pending decision calibrations, open project tasks, and Vault notes — routing directly to the highest-priority studio in 1 tap.
  - **Interactive Expansion Studio Upgrades (`#08`, `#14`, `#23`, `#24`, `#25`, `#27`, `#28`, `#35`, `#36`, `#38`)**: Added regional topic filters, source verification toggles & 1-tap Vault brief saving (`#08`), starter project preset & inline obstacle note dialog (`#14`), persisted career track / readiness slider & direct *Buat Proyek / Create Project* bridge (`#23`), persisted domain/context phrase drills (`#24`), persisted verification checklist with reset (`#25`), active project roadmap preview (`#27`), offline glossary search (`#28`), 1-tap opportunity-to-project conversion (`#35`), multi-source `#36` Knowledge-to-Action proposals from simulations/calibrations/Vault notes, and calm empty-state CTA + 1-tap sample prefill (`#38`).
  - **Complete Bilingual (ID/EN) & Accessibility Hardening**: Eliminated leaked raw enum identifiers (`EpistemicStatus`, `SkillProgressionTier`, `SimulationDomainType`, `ProviderKind`, `ProviderAvailabilityStatus`, `SyncReadinessState`, `CalibrationOutcomeStatus`) across all UI surfaces, standardized `>= 48.dp` pill/button touch targets, and normalized `VisualDesignSystem` token usage.
- **Themes, Accessibility & Release Safety**: Light, Dark, System, **Calm Mode**, **High Contrast Boost**, **Guided Reading Focus**, bundled Outfit / Plus Jakarta Sans / Lora fonts, Auto Backup allowlist rules (`backup_rules.xml` / `data_extraction_rules.xml` excluding OAuth/API Keystore vault), `app/proguard-rules.pro` with R8 code & resource shrinking on `release`, and conditional owner `uploadRelease` signing (`debugConfig` fallback in sandbox).

- **Build & Test**

- **Official Independent Distribution (GitHub Releases + Official Website — `Rp0`)**:
  - **CUYA DAILY** is distributed independently (outside Google Play Store) via:
    1. **Official GitHub Releases**: [`https://github.com/itsmecuya/CUYA-DAILY/releases`](https://github.com/itsmecuya/CUYA-DAILY/releases) (signed `.apk`, `.sha256` checksum, and release notes).
    2. **Official CUYA Website**: [`https://itsme-cuya-hub.vercel.app/`](https://itsme-cuya-hub.vercel.app/) (download page, SHA-256 verification guide, and optional signed `AppReleaseManifest` JSON).
  - **Safe In-App Release Discovery (`AppReleaseDiscoveryEngine`, Studio `#31`)**: Reports local `versionName`/`versionCode` + signing mode (`uploadRelease` vs `debugConfig_sandbox`), safely checks an optional owner-hosted `CUYA_APP_RELEASE_MANIFEST_URL` over HTTPS (trusted GitHub/`itsme-cuya-hub` origins, GitHub Releases CDN redirect allowlist for `objects.githubusercontent.com` / `release-assets.githubusercontent.com`, DNS SSRF guard, `ECDSA P-256` signature verification, `versionCode` anti-rollback, `minimumSdk` check), detects local app upgrades (`detectInstalledAppUpgrade`), displays full 64-character `apkSha256` checksums, confirms manual browser download via an explicit confirmation dialog, and opens the official website or GitHub Releases page in the user's browser — **zero** `REQUEST_INSTALL_PACKAGES`, **zero** in-app `.apk` sideloading.
  - **User Install & Upgrade Verification**: Download only from the two official URLs above, verify `sha256sum -c <apk>.sha256` (or Windows PowerShell `Get-FileHash -Algorithm SHA256`) before installing, and **always preserve the owner's single release signing key across upgrades** so existing Jetpack DataStore progress remains intact.

## Build & Test

```bash
./gradlew :app:assembleDebug
./gradlew :app:lintDebug
./gradlew :app:testDebugUnitTest --rerun-tasks
./gradlew :app:verifyIndependentReleaseReadiness
# Owner release build (Windows PowerShell uses .\gradlew.bat; fails closed if CUYA_UPLOAD_* release keystore is missing):
./gradlew :app:assembleRelease -PCUYA_REQUIRE_RELEASE_SIGNING=true
```

### Current Verification Status (`v1.0.0` / `v1.8.0` — Phase 4 First Release Readiness)
- JVM unit tests (`224/224` across `28` suites, including `AppReleaseDiscoveryTest` `5/5`, RSA-2048 JWKS verification, `GoogleDriveAppDataTest` `18/18`, `OwnerIntegrationConfigTest` `5/5`, & `IntegrationReadinessTest` `6/6`): **PASS** (`0` failed, `0` errors, `0` skipped)
- Android Lint (`./gradlew :app:lintDebug`): **PASS (`0 errors`, `55 warnings`, `1 hint`)**
- Debug compilation (`compile_applet`): **PASS**
- Independent Release Signing Guard (`-PCUYA_REQUIRE_RELEASE_SIGNING=true` & `:app:verifyIndependentReleaseReadiness`): **PASS** (fail-closed `GradleException` confirmed when `CUYA_UPLOAD_*` release keystore is absent)
- Physical device (`82`-scenario QA matrix across `3` sessions) / 3 GB RAM / owner release signing (`cuya-release.jks`) / website repo deployment (`itsme-cuya-hub.vercel.app`) / live Google OAuth sign-in (`CUYA_GOOGLE_WEB_CLIENT_ID` + Debug & Release SHA-1/256) / live Drive `appDataFolder` API / live Gemini or CDN checks: **BLOCKED — OWNER ACTION REQUIRED / LIVE DEVICE TEST REQUIRED** (`VERIFIED LIVE`: None yet; see `project-docs/PHASE4_FIRST_RELEASE_CHECKPOINT.md`, `project-docs/PRODUCTION_SIGNING_GUIDE.md`, `project-docs/GOOGLE_IDENTITY_SETUP.md`, `project-docs/REMOTE_UPDATE_AND_PUBLISHING.md`, `project-docs/FIELD_QA_CHECKLIST.md`, & `project-docs/OWNER_SETUP_GUIDE.md`)

## Privacy & Permissions

Only two normal install-time permissions are declared (no runtime popups):
- `android.permission.ACCESS_NETWORK_STATE` — automatic offline/online connectivity detection.
- `android.permission.INTERNET` — explicit HTTPS queries to public open knowledge APIs (Wikipedia, Open Library, OpenAlex) and optional user-configured signed static manifest updates, with zero personal data transmitted.

There are no location, storage, camera, microphone, contacts, or calendar-read permissions.
