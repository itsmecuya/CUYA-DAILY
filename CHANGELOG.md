# CHANGELOG

All notable changes to the **CUYA DAILY** native Android application are recorded here.

## [Unreleased] — Phase 4: Owner Activation Readiness, GitHub CDN Redirect Hardening & First Release Prep (`v1.0.0` / `v1.8.0`)

### Hardened — Release Manifest CDN Redirects & Studio `#31` Checksum Confirmation (`AppReleaseDiscoveryEngine.kt`, `ExpansionGovernanceScreens.kt`, `AppReleaseDiscoveryTest.kt`)
- **GitHub Releases Asset Redirect Allowlist (`AppReleaseDiscoveryEngine.kt`)**: Added `AppDistributionSpecs.isTrustedManifestRedirectUrl(sourceUrl, targetUrl)` inside `HttpsAppReleaseManifestTransport.fetchReleaseManifest()` so `302` redirects originating specifically from `https://github.com/itsmecuya/CUYA-DAILY/releases/...` safely follow `objects.githubusercontent.com` and `release-assets.githubusercontent.com` (also permitted for redirected `.apk` URLs via `allowGitHubCdnRedirectHost = true`) while keeping `isTrustedManifestOriginUrl()` strict against direct CDN origins, non-release paths, and chained CDN hops, and keeping per-hop `verifyPublicHttpsHost()` DNS SSRF validation active.
- **Studio `#31` Full SHA-256 Display & Manual Browser Confirmation (`ExpansionGovernanceScreens.kt`)**: Updated the discovered release status card to render the complete 64-character lowercase `apkSha256` checksum (plus `apkSizeBytes`) instead of a 20-char prefix, and added an explicit confirmation `AlertDialog` (`open_discovered_release_download_button` -> `confirm_release_browser_dialog`) reminding users to verify the APK SHA-256 manually before launching `launchTrustedOfficialReleasePage()` (`Intent.ACTION_VIEW`) — preserving zero `REQUEST_INSTALL_PACKAGES` and zero in-app sideloading.
- **Phase 4 Unit Tests & Verification (`AppReleaseDiscoveryTest.kt`)**: Expanded manifest parser and origin/redirect tests for GitHub CDN redirects, untrusted `releaseNotesUrl`/`officialDownloadPageUrl`, and negative `apkSizeBytes`; re-verified `compile_applet` **PASS**, `:app:testDebugUnitTest :app:verifyIndependentReleaseReadiness` **`224/224` PASS across `28` suites (`0` failed, `0` errors, `0` skipped)**, `:app:lintDebug` **`0 errors` (`55 warnings`, `1 hint`)**, `-PCUYA_REQUIRE_RELEASE_SIGNING=true` fail-closed `GradleException` guard, and static `app/src/main/` security scan **CLEAN**.

### Added & Synchronized — Windows PowerShell Release SOP, Website Boundary Spec, QA Sessions & Phase 4 Checkpoint (`project-docs/`, `README.md`, `SECURITY.md`, `CONTRIBUTING.md`)
- **Windows PowerShell Owner Procedures (`PRODUCTION_SIGNING_GUIDE.md`, `GOOGLE_IDENTITY_SETUP.md`, `OWNER_SETUP_GUIDE.md`)**: Documented end-to-end Windows PowerShell workflow for creating `$HOME\keys\cuyadaily\cuya-release.jks` outside Git, encrypting 2+ offline backups, escaping Windows paths with forward slashes in `owner-integration.properties`, building via `.\gradlew.bat :app:assembleRelease -PCUYA_REQUIRE_RELEASE_SIGNING=true`, verifying `apksigner` + `aapt2` metadata, computing `.apk.sha256` via `Get-FileHash`, and pairing Debug vs Release SHA-1/SHA-256 fingerprints in GCP Console.
- **Website Repo Boundary & Reconciled 3-Session QA Matrix (`REMOTE_UPDATE_AND_PUBLISHING.md`, `FIELD_QA_CHECKLIST.md`, `PHASE4_FIRST_RELEASE_CHECKPOINT.md`, `CONTINUATION_CHECKPOINT.md`)**: Confirmed `itsme-cuya-hub.vercel.app` website source is absent from this Android repo (`/public` contains only `assets/`), documented the exact website download/SHA-256/`AppReleaseManifest` spec with zero fabricated checksums, fixed `open_official_website_release_button` testTag in `QA-REL-04`, reconciled the full matrix count cleanly (`82` scenarios across `19` categories grouped into 3 practical owner sessions), and recorded `PHASE4_FIRST_RELEASE_CHECKPOINT.md` (`BLOCKED — OWNER ACTION REQUIRED` until local `cuya-release.jks`, GCP OAuth setup, and real-device QA complete).

## [Unreleased] — Phase 3: Independent APK Distribution, Signing Hardening & Release Discovery (Post-v1.8.0)

### Added & Hardened — Independent APK Signing Guard & Distribution Readiness (`.gitignore`, `owner-integration.properties.example`, `app/build.gradle.kts`, `IntegrationReadiness.kt`, `OwnerIntegrationConfig.kt`)
- **Fail-Closed Release Signing Enforcement (`app/build.gradle.kts`)**: Preserved `debugConfig` and `uploadRelease` without changing `applicationId` or keystores; added partial `CUYA_UPLOAD_*` and inside-repository keystore warnings without logging secrets; exposed `BuildConfig.APP_RELEASE_MANIFEST_URL` and `BuildConfig.SIGNING_MODE_LABEL` (`uploadRelease` vs `debugConfig_sandbox`); added opt-in `-PCUYA_REQUIRE_RELEASE_SIGNING=true` `GradleException` guard for `assembleRelease` / `packageRelease` / `bundleRelease`; and registered `:app:verifyIndependentReleaseReadiness`.
- **Independent Distribution Model (`IntegrationReadiness.kt`, `OwnerIntegrationConfig.kt`, `.gitignore`, `owner-integration.properties.example`)**: Updated `PRODUCTION_SIGNING` readiness evaluation from Play Console (`$25`) / `.aab` to **Rp0 Independent Signed APK Distribution** (GitHub Releases + Official CUYA Website, `apksigner verify` + `sha256sum`); added `validateAppReleaseManifestUrl()` (`isValidSafeHttpsUrl`, placeholder rejection, `auditFromBuildConfig()`); and added `*.apk`, `*.aab`, `*.sha256`, `*.idsig`, and `release-artifacts/` to `.gitignore`.

### Added — Safe In-App Release Discovery Engine & Studio `#31` Distribution UI (`AppReleaseDiscoveryEngine.kt`, `PublisherProvisioning.kt`, `AdaptiveUpdateEngine.kt`, `LearningModels.kt`, `GoogleEcosystemHelpers.kt`, `CuyaViewModel.kt`, `ExpansionGovernanceScreens.kt`, `ExpansionLabScreen.kt`, `CuyaApp.kt`, `ExperienceStrings.kt`)
- **Trusted Release Discovery (`AppReleaseDiscoveryEngine.kt`)**: Implemented `AppDistributionSpecs` (`https://itsme-cuya-hub.vercel.app/` & `https://github.com/itsmecuya/CUYA-DAILY/releases`), strict 9-field `AppReleaseManifest` JSON schema validation (`versionName`, `versionCode`, `releaseDate`, `minimumSdk`, `apkDownloadUrl`, `apkSha256`, `releaseNotesUrl`, `mandatoryUpdate`, `releaseChannel`), optional `ECDSA P-256` signature verification (`AppReleaseSignatureVerifier`), `HttpsAppReleaseManifestTransport` (allowlisted official origins only, `verifyPublicHttpsHost` DNS SSRF guard, `instanceFollowRedirects = false`, `64 KB` cap, `15`-minute cache, offline fallback), anti-rollback (`manifest.versionCode < local.versionCode` rejected), `detectInstalledAppUpgrade(...)` (`lastSeenAppVersionCode` in `UserPreferences` preserving `schemaVersion = 1`), and browser-only `launchTrustedOfficialReleasePage()` (**zero** `REQUEST_INSTALL_PACKAGES`, **zero** in-app APK sideloading).
- **Studio `#31` Distribution & Upgrade Banner (`ExpansionGovernanceScreens.kt`, `CuyaViewModel.kt`)**: Added bilingual local version + signing mode card, one-tap upgrade banner acknowledging new version upgrades, optional manifest check button (`check_app_release_button`), and official Website / GitHub Releases browser launch buttons (`>= 48.dp`, dedicated `testTag`s).

### Added & Verified — Tests, Signing Checks & Documentation Synchronization (`project-docs/`, `README.md`, `SECURITY.md`, `CONTRIBUTING.md`)
- **Phase 3 Tests (`AppReleaseDiscoveryTest.kt`, `IntegrationReadinessTest.kt`, `OwnerIntegrationConfigTest.kt`)**: Added `5` new `AppReleaseDiscoveryTest` cases (strict 9-field manifest + `ECDSA P-256` verification, untrusted origin & HTTP rejection, anti-rollback & incompatible SDK rejection, upgrade detection & `OFFLINE_UNAVAILABLE` fallback) plus Rp0 GitHub signing & `CUYA_APP_RELEASE_MANIFEST_URL` tests -> **`224/224` unit tests PASSED across `28` suites (`0` failed, `0` errors, `0` skipped)**.
- **Phase 3 Build, Lint & Fail-Closed Guard Verification**: `compile_applet` **PASS**; `./gradlew :app:lintDebug --console=plain` **PASS (`0 errors`, `55 warnings`, `1 hint`)**; `./gradlew :app:verifyIndependentReleaseReadiness` **PASS**; `./gradlew :app:assembleRelease -PCUYA_REQUIRE_RELEASE_SIGNING=true` verified expected fail-closed `GradleException`; `keytool` extracted real `debug.keystore` SHA-1/SHA-256 fingerprints; static scan `app/src/main/` **CLEAN**.
- **Phase 3 Documentation & Checkpoint Sync**: Synchronized `README.md`, `SECURITY.md`, `CONTRIBUTING.md`, `CHANGELOG.md`, `GOOGLE_IDENTITY_SETUP.md`, `PRODUCTION_SIGNING_GUIDE.md`, `REMOTE_UPDATE_AND_PUBLISHING.md`, `OWNER_SETUP_GUIDE.md`, `INTEGRATION_ROADMAP.md`, `FIELD_QA_CHECKLIST.md` (`+8` scenarios `QA-REL-01..08`, total `71`), and `CONTINUATION_CHECKPOINT.md` for independent GitHub + official website APK distribution (`VERIFIED LIVE`: None yet; owner provisioning & live device QA pending).

## [1.8.0] — Final Integration Hardening, 8-Status Owner Activation & Security Verification

### Hardened — Google Identity, Drive `appDataFolder`, Backup Integrity & Unified SSRF Guards (`DomainContracts.kt`, `GoogleIdentityCoordinator.kt`, `GoogleEcosystemHelpers.kt`, `CloudSyncEngine.kt`, `ServiceDiagnostics.kt`, `OpenKnowledgeRepository.kt`, `IntelligenceProviders.kt`)
- **Unified DNS-Resolved SSRF Protection (`verifyPublicHttpsHost`)**: Centralized `isNonPublicResolvedIp` & `verifyPublicHttpsHost` inside `DomainContracts.kt` and applied it across `GoogleDriveAppDataContractAdapter`, `ServiceDiagnostics`, `OpenKnowledgeRepository` (including redirect hops), `IntelligenceProviders`, and `AdaptiveUpdateEngine`, blocking private/loopback/link-local/CGNAT/multicast resolution before opening sockets and stripping query strings from diagnostics logs.
- **OIDC Claim Validation & Dual-Token Revocation (`GoogleIdentityCoordinator.kt`)**: Added `validateGoogleIdTokenClaims` (verifying `iss`, `aud`, constant-time `MessageDigest.isEqual` `nonce`, and `exp` inside `AndroidCredentialManagerGateway`), clean `GetCredentialUnsupportedException` / `GetCredentialProviderConfigurationException` handling, and automatic revocation of both `GOOGLE_OAUTH_VAULT_PROVIDER_ID` and `DRIVE_APPDATA_VAULT_PROVIDER_ID` on account switch or disconnect.
- **Tamper Detection on Backups & Sync Snapshots (`GoogleEcosystemHelpers.kt`, `CloudSyncEngine.kt`)**: Added backward-compatible `contentSha256Hex` SHA-256 integrity checks (`computeBackupEnvelopeChecksum`, `computeSyncSnapshotChecksum`) rejecting modified payloads via constant-time `MessageDigest.isEqual` while retaining legacy null-checksum `schemaVersion = 1` restore compatibility; switched `SyncEngineCoordinator` default token slot to `DRIVE_APPDATA_VAULT_PROVIDER_ID` and hardened `GoogleDriveAppDataContractAdapter` file-ID validation & HTTP `401`/`403` `SecurityException` mapping.
- **Safe AI Error Sanitization & Sync Timestamp Persistence (`IntelligenceProviders.kt`, `CuyaViewModel.kt`)**: Mapped HTTP `400`/`401`/`403` responses without exposing bearer tokens or raw error payloads, added `testAiProviderConnection()` to verify live AI endpoints on user tap, and persisted `lastCloudSyncEpochMs` in `CuyaViewModel.triggerCloudSync()`.

### Improved — 8-Status Integration Readiness Center, User Disclosures & Studio #19 Test Control (`IntegrationReadiness.kt`, `ConnectedServicesCard.kt`, `ExpansionGovernanceScreens.kt`, `ExperienceStrings.kt`, `VisualAssetArchitecture.kt`)
- **All 8 Honest Dashboard Statuses & Per-Service Disclosures**: Expanded `IntegrationDashboardStatus` with `UNSUPPORTED` and `BLOCKED_BY_COST_OR_POLICY` alongside `NOT_CONFIGURED`, `READY_FOR_CONFIGURATION`, `PERMISSION_REQUIRED`, `CONNECTED`, `ERROR`, and `DISABLED`; added non-empty `dataAccessed`, `offlineBehavior`, `costNote`, and `revokeMethod` disclosures for all 8 services and surfaced them in `ConnectedServicesCard.kt` plus SHA-256 status in SAF restore dialogs.
- **Live AI Connection Verification (`Studio #19`) & Version Alignment**: Added explicit `>= 48.dp` *Test Live Connection / Uji Koneksi Langsung* button (`ai_test_connection_button`) in `TrustAndAiGovernanceLab`, updated `APP_VERSION_DISPLAY = "1.8.0"` and `settingsAppVersionLabel = "v1.8.0 • Rp0"`.

### Added & Verified — Regression Tests & Release Checks (`v1.8.0`)
- Expanded `IdentityAndPrivacyTest.kt`, `CloudSyncEngineTest.kt`, `HybridEcosystemTest.kt`, `IntelligenceCoreTest.kt`, and `IntegrationReadinessTest.kt`, and updated `DeveloperIdentityTest.kt` -> **`199/199` tests across `26` suites (`0` failed, `0` errors, `0` skipped)**.
- Verified `compile_applet`, `./gradlew :app:lintDebug --console=plain` (**`0 errors`**, `54` warnings), `./gradlew :app:assembleRelease --console=plain` (`app-release.apk`, R8 + `:app:lintVitalRelease` clean), byte-for-byte SHA-256 integrity of `dev_cuya_logo.png` & `dev_cuya_qris.jpg`, and static source security scan (`0` embedded keys/tokens). Synchronized all `project-docs/` playbooks, cost governance classification tags, and `44`-scenario `FIELD_QA_CHECKLIST.md`.

### Hardened — Google Identity Owner Activation Phase 1 (`GoogleOidcTokenVerifier.kt`, `GoogleIdentityCoordinator.kt`, `CuyaViewModel.kt`)
- **Cryptographic `RS256` & Google JWKS Verification (`GoogleOidcTokenVerifier.kt`)**: Added `verifyGoogleIdToken()` and `HttpsGoogleJwkProvider` (`https://www.googleapis.com/oauth2/v3/certs` with pre-socket `verifyPublicHttpsHost` SSRF check, disabled redirects, `256 KB` cap, `Cache-Control` caching, and `forceRefresh` key-rotation fallback); enforces `alg == "RS256"`, `kid`, `SHA256withRSA` signature check, and non-bypassable `iss`, `aud`/`azp`, constant-time `nonce`, `exp`, `nbf`/`iat`, and `sub` claims.
- **Play Services Detection, Atomic Consent & Revocation Sync (`GoogleIdentityCoordinator.kt`, `CuyaViewModel.kt`, `ConnectedServicesCard.kt`)**: Added `detectGooglePlayServicesSupport()`, `ProviderAuthStatus.UNSUPPORTED_ON_DEVICE`, `IdentitySignInOutcome.UnsupportedOnDevice`, offline stored-JWT re-validation during `inspectCurrentSession`, delayed persistence of `ConsentScope.GOOGLE_IDENTITY_PROFILE` until sign-in verification succeeds, and automatic token revocation when identity consent is turned off in Studio `#19`.
- **Phase 1 Documentation Sync & Resumable Checkpoint (`SECURITY.md`, `CONTRIBUTING.md`, `project-docs/`)**: Synchronized `SECURITY.md`, `CONTRIBUTING.md`, `GOOGLE_IDENTITY_SETUP.md`, `OWNER_SETUP_GUIDE.md`, `INTEGRATION_ROADMAP.md`, `FIELD_QA_CHECKLIST.md`, and `CONTINUATION_CHECKPOINT.md` with OAuth consent-screen prerequisites, atomic consent behavior, and an explicit boundary separating locally verified Phase 1 checks from live device OAuth verification (`OWNER CONFIGURATION REQUIRED` / `LIVE DEVICE TEST REQUIRED`).
- **Phase 1 Local Verification**: `compile_applet` (`assembleDebug`) **PASS**, `./gradlew :app:testDebugUnitTest --rerun-tasks --console=plain` **`200/200` PASS across `26` suites** (`0` failed, `0` errors, `0` skipped; incl. RSA-2048 JWKS verification/rotation/tamper tests in `IdentityAndPrivacyTest` `8/8` and `IntegrationReadinessTest` `5/5`), and `./gradlew :app:lintDebug --console=plain` **`0 errors`** (`54 warnings`, `1 hint`). Live OAuth sign-in remains `OWNER CONFIGURATION REQUIRED` / `LIVE DEVICE TEST REQUIRED`.

### Added & Hardened — Phase 2: Live Google Identity Readiness + Google Drive `appDataFolder` Activation (`GoogleDriveAuthorizationCoordinator.kt`, `DriveBackupCoordinator.kt`, `CloudSyncEngine.kt`, `CuyaViewModel.kt`, `IntegrationReadiness.kt`, `GoogleDriveBackupSection.kt`)
- **Separate Least-Privilege Drive Authorization (`GoogleDriveAuthorizationCoordinator.kt`, `IdentityAndPrivacyContracts.kt`, `gradle/libs.versions.toml`, `app/build.gradle.kts`, `app/proguard-rules.pro`)**: Added `com.google.android.gms:play-services-auth:22.0.0` (`AuthorizationClient`) requesting **exclusively** `https://www.googleapis.com/auth/drive.appdata` (`validateDriveRequestedScopes` rejects empty or broad scopes `drive`/`drive.file`/`drive.readonly`; never requests offline server auth codes at Rp0), added `ConsentScope.GOOGLE_DRIVE_APPDATA` + `ConsentLedger` UI labels, handled `ResolutionRequired(intentSender)` cleanly through `CuyaApp.kt`'s `StartIntentSenderForResult` launcher, guarded concurrent calls via `AtomicBoolean`, and sealed Drive tokens in `AndroidKeystoreTokenVault` (`DRIVE_APPDATA_VAULT_PROVIDER_ID`, `50`-minute TTL, `subjectIdHash` isolation).
- **`appDataFolder` HTTPS Client, Backup/Restore State Machine & Explicit Confirmation UI (`CloudSyncEngine.kt`, `DriveBackupCoordinator.kt`, `GoogleDriveBackupSection.kt`, `ConnectedServicesCard.kt`, `SettingsScreen.kt`, `ExpansionGovernanceScreens.kt`, `ExperienceStrings.kt`)**: Implemented full **12-state** `DriveBackupStatus` lifecycle (`NOT_CONFIGURED`..`ERROR`), `HttpsDriveHttpTransport` (`verifyPublicHttpsHost`, `instanceFollowRedirects = false`, bounded IO, HTTP `401`/`403`/`429` categorization), `GoogleDriveAppDataContractAdapter` (`listAppDataBackups` with `nextPageToken` pagination, `<= 5 MB` upload/download caps with SHA-256 `appProperties` & `contentSha256Hex` checks, `downloadAndVerifyBackup` staging `PendingDriveRestoreBackup` without mutating local storage, `deleteAppDataBackup` verifying `appDataFolder` ownership), `DriveBackupCoordinator` (automatic previous-account revocation & cross-account restore blocking on account switch), bilingual `driveBackupStatusLabel()`, updated `IntegrationReadinessEvaluator` mapping all 12 Drive statuses into `IntegrationDashboardStatus`, and modular `GoogleDriveBackupSection` surfaced inside **Settings -> Connected Services** and **Studio #19 (`TrustAndAiGovernanceLab`)** with destructive confirmation dialogs for Restore & Delete Cloud Backup plus external Google Drive revocation instructions.
- **Phase 2 Regression Suite & Verification (`GoogleDriveAppDataTest.kt`, `IntegrationReadinessTest.kt`, `project-docs/`)**: Added `GoogleDriveAppDataTest` (`18` tests covering all 22 scenarios: unconfigured/invalid/Play Services gates, consent gate, cancel/resolution, upload & download SHA-256 tamper rejection, schema mismatch, empty & `>5 MB` rejection, interrupted I/O local-data preservation, offline blocking, `429`/`403` quota, account-switch revocation & cross-account block, duplicate concurrency guard, `drive.appdata`-only scope enforcement, pagination, owned-delete isolation, and disconnect wipe) plus 12-status dashboard mapping in `IntegrationReadinessTest` (`6/6`). Synchronized `README.md`, `SECURITY.md`, `CONTRIBUTING.md`, `CHANGELOG.md`, `GOOGLE_IDENTITY_SETUP.md`, `OWNER_SETUP_GUIDE.md`, `INTEGRATION_ROADMAP.md`, `FIELD_QA_CHECKLIST.md` (`QA-ID-01..10`, `QA-DRV-01..10`), and `CONTINUATION_CHECKPOINT.md`.
- **Phase 2 Local Verification**: `./gradlew :app:testDebugUnitTest --rerun-tasks --console=plain` **`219/219` PASS across `27` suites (`0` failed, `0` errors, `0` skipped)**; `compile_applet` **PASS**; `./gradlew :app:lintDebug --console=plain` **PASS (`0 errors`, `54 warnings`, `1 hint`)**; static scan CLEAN (no hardcoded secrets, no active `http://`, no Firebase, no offline auth codes, only `drive.appdata`). Owner Cloud provisioning and real-device OAuth/Drive tests remain `OWNER CONFIGURATION REQUIRED` / `LIVE DEVICE TEST REQUIRED` (`VERIFIED LIVE`: None yet).

## [1.7.0] — Independent Product Innovation, Experience Intelligence & Interactive Studio Upgrades

### Added — Daily Growth Pulse & Multi-Source Cross-Studio Intelligence (`CrossModuleIntelligenceEngine.kt`, `ExpansionPersonalCreationScreens.kt`)
- **Daily Growth Pulse (`DailyGrowthPulse`, `computeDailyGrowthPulse`)**: Deterministic readiness score (`15..98%`) combining real active streak/learning days, due retention reviews, pending Decision Calibration predictions, open Project tasks, and Knowledge Vault notes, with one-tap smart routing to the highest-priority studio inside **Studio #11 (`Personal Life Dashboard`)** and **Studio #12 (`Adaptive Experience Engine`)**.
- **Enriched Knowledge-to-Action Bridge (`#36`)**: Extended `buildProposalsFromActivity()` to synthesize actionable proposals directly from active `decisionSimulations`, pending `calibrationEntries`, completed `storedSimulations`, and recent `vaultNotes` alongside fallback `caseStudies` (preserving `requiresExplicitUserConfirmation = true`), and fixed `remember` key freshness when proposals are confirmed.
- **Opportunity-to-Project Bridge (`#35`) & Active Project Alignment (`#27`)**: Added one-tap *"Buat Proyek / Create Project"* action in **Studio #35 (`OpportunityRadarLab`)** that persists a structured project directly into `#14` and opens it, plus live active project progress & milestone bridge inside **Studio #27 (`LifeArchitectLab`)**.

### Improved — Converting Static Expansion Studios into Interactive Tools (`Expansion*Screens.kt`)
- **Studio #08 (`WorldIntelligenceLab`)**: Added interactive regional topic filters (*Global / Asia-SE / Indonesia*), source-verification check toggle, and one-tap **Save Brief to Personal Knowledge Vault (`#15`)**.
- **Studio #14 (`ProjectExecutionLab`)**: Added one-tap **Starter Project Preset** for new users and an inline obstacle-note input dialog when marking tasks `BLOCKED`.
- **Studios #23, #24, #25 (`ExpansionSkillsProjectsScreens.kt`)**: Added persisted career track selection, readiness slider, and direct Project Creation bridge (`#23`), interactive domain & context phrase drills (`#24`), and persisted interactive verification triage checklist with reset control (`#25`).
- **Studios #28, #38 (`ExpansionPersonalCreationScreens.kt`, `ExpansionSimulationDecisionScreens.kt`)**: Added real-time bilingual glossary search & mastered checkmarks (`#28`) plus a calm empty-state card with one-tap sample calibration prefill (`#38`), alongside friendly empty states across `#15`, `#29`, `#32`, and `#37`.

### Fixed — Complete Bilingual Localization (ID/EN), Accessibility & Design Token Polish
- **Zero Raw Enum Leaks**: Added localized helpers (`EpistemicStatus.localizedLabel`, `SkillProgressionTier.localizedLabel`, `SkillAssessmentResult.localizedRationale`, `SimulationDomainType`, `ProviderKind`, `ProviderAvailabilityStatus`, `SyncReadinessState`, `CalibrationOutcomeStatus`) and updated `ConnectedServicesCard.kt`, `ChallengeScreen.kt`, `LessonDetailScreen.kt`, `DecisionSimulatorScreen.kt`, `ExpansionHubScreen.kt`, `ExpansionLabScreen.kt`, `ExpansionGovernanceScreens.kt`, `ExpansionSimulationDecisionScreens.kt`, and `ExpansionSkillsProjectsScreens.kt`.
- **UI Consistency, Version Alignment & Accessibility**: Updated `APP_VERSION_DISPLAY = "1.7.0"` (`VisualAssetArchitecture.kt`) and `settingsAppVersionLabel = "v1.7.0 • Rp0"` (`ExperienceStrings.kt`), normalized Material 3 tokens (`VisualDesignSystem.kt`, `ProfileScreen.kt`, `BookmarksScreen.kt`), and hardened `>= 48.dp` touch targets across filter/status pills.

### Added & Updated — Unit Tests & Full Verification (`v1.7.0`)
- Added `V170InnovationAndContractTest.kt` (`4` tests validating localized skill tiers/rationales, `computeDailyGrowthPulse` bounds/routing, multi-source `#36` proposals, `computeOpportunityRadar`, and SAF `schemaVersion == 1` round-trip).
- Updated `DeveloperIdentityTest.kt` (`1.7.0` display assertion) and added `coordinator_respectsSelectedPackIdsDuringSelectiveDownload` in `AdaptiveUpdateEngineTest.kt` -> **`192/192` tests across `26` suites (`0` failed, `0` errors, `0` skipped)**.
- Verified `compile_applet`, `./gradlew :app:lintDebug` (**`0 errors`**, `54 warnings`, `1 hint`), and R8-minified `./gradlew :app:assembleRelease` (`4,886,480` bytes, `:app:lintVitalRelease` clean; sandbox `debugConfig` fallback intact). Physical device QA, TalkBack testing, live Google OAuth/Drive/Gemini/CDN calls, and owner upload keystore remain `NOT RUN / OWNER ACTION REQUIRED`.

## [1.6.0] — Visual Experience Overhaul, Immersive Discovery & Developer Identity

### Added — Visual-First Architecture & Domain Diagram System (`VisualAssetArchitecture.kt`, `VisualDesignSystem.kt`, `ExpansionStudioVisuals.kt`)
- **6 Domain Visual Archetypes & Deduplicated Asset Registry**: Implemented `VisualDiagramArchetype` (`SHIELD_SIGNAL`, `DECISION_TREE`, `COMPASS_LOOP`, `CASHFLOW_CURVE`, `ORBIT_HYPOTHESIS`, `ECOSYSTEM_NODES`), bounded `VisualAssetCacheIndex` (`maxEntries = 256`), `extractConciseEssence()`, `formatCompactBytes()`, and `rememberPrefersReducedMotion()` respecting system Animator Duration Scale = 0 and CUYA `accessibleCalmMode`.
- **Visual Design Components (`VisualDesignSystem.kt`)**: Added zero-bitmap Compose Canvas `TopicConceptDiagram` & `DomainMotifBadge`, `VisualSummaryCard`, `InfographicCard`, `StorytellingCard` (Misconception vs Learning Objective framing), `KnowledgePreviewCard`, `ComparisonVisualCard`, `ActionInsightCard`, and `InteractiveLearningCard` with collapsible **"Baca Mendalam / Read Deep Dive"** progression.
- **Visual Transformation Across Core Screens & All 38 Expansion Studios**:
  - Upgraded `CuyaCards.kt`, `HomeSections.kt`, `LearnScreen.kt` (Visual Discovery Deck & 6-domain grid prioritized before recommendations), `ChallengeScreen.kt` (`Think vs Do` visual balance), `ProgressScreen.kt` (`Completed vs Retained`), `OnboardingScreen.kt` (`DeveloperLogoMark` + `TopicConceptDiagram` preview), and `LessonDetailScreen.kt` (visual-first progressive disclosure respecting `readingGuidedFocus`).
  - Added `StudioVisualBlueprintCard` schematics + 3-metric KPI headers across all **38 Expansion Studios (`#01`–`#38`)** in `ExpansionLabScreen.kt`, `DomainMotifBadge` headers in `ExpansionHubScreen.kt`, and `ComparisonVisualCard` calibration/evidence bars in Studios `#07`, `#22`, `#30`, and `#38`.

### Added — Developer Identity Hub & Byte-Exact Authentic Assets (`DeveloperProfileScreen.kt`, `DeveloperProfileComponents.kt`, `CuyaNavigation.kt`)
- **Authentic Assets (`res/drawable/dev_cuya_logo.png`, `res/drawable/dev_cuya_qris.jpg`)**: Bundled unmodified author-supplied binaries verified byte-for-byte via SHA-256 (`a83bf424...` logo; `5b19eafb...` QRIS) with subsampled `BitmapFactory` decoding and clean white quiet-zone `ContentScale.Fit` full-screen QRIS zoom viewer (`PapSky`` / `NMID : ID1022193763185`).
- **Developer Hub & 9 Verified External Links (`RouteState.DeveloperProfile`)**: Wired `SURYA ALFARIZKY` (`@ITSME.CUYA`, `Bandar Lampung, Indonesia`), Portfolio Website, WhatsApp Channel/Community/Contact, Instagram, TikTok, YouTube, Trakteer, and Saweria with Bundle-safe `CuyaNavState.Saver` navigation from **Profile** and **Settings -> About Application**, plus explicit zero-lock **Rp0** disclaimer (`v1.6.0 • Rp0`).

### Improved — Studio #31 Pre-Download Preview, Pause/Cancel & Storage Breakdown (`AdaptiveUpdateEngine.kt`, `CuyaViewModel.kt`, `ExpansionGovernanceScreens.kt`)
- **Manifest Inspection & Download Control**: Added `inspectManifest()` (`AdaptiveManifestPreview`, `PendingPackPreview`), metered cellular warning, duplicate installed pack detection (`Already installed / Skipped`), live **Pause** (`pauseUpdateDownload()` keeping `.part` resume chunks) and **Cancel** (`cancelUpdateDownload()` calling `clearAllPartialPacks()`), explicit **JSON Content Packs vs APK Release** clarity banner, and split `Open Knowledge Cache` vs `Adaptive Content Packs` cleanup controls.

### Added & Updated — Regression Tests, Docs & Verification (`v1.6.0`)
- Added `VisualAssetArchitectureTest.kt` (`5` tests) and `DeveloperIdentityTest.kt` (`2` tests verifying exact 9 URLs & SHA-256 checksums of on-disk drawables), plus expanded `CuyaNavigationPersistenceTest.kt` (`+1` test) and `AdaptiveUpdateEngineTest.kt` (`+1` test) -> **`187/187` tests across `25` suites (`0` failed, `0` errors, `0` skipped)**.
- Updated `README.md`, `CHANGELOG.md`, `CONTRIBUTING.md`, `SECURITY.md`, `CONTINUATION_CHECKPOINT.md`, `FIELD_QA_CHECKLIST.md` (`40` scenarios), `REMOTE_UPDATE_AND_PUBLISHING.md`, and created `VISUAL_EXPERIENCE_OVERHAUL_v1.6.0.md` + `DEVELOPER_IDENTITY_ASSETS_v1.6.0.md`.

## [1.5.0] — Owner Integration Preparation & Deployment Readiness

### Added — Owner Configuration Hardening & Honest Integration Readiness Dashboard (`OwnerIntegrationConfig.kt`, `IntegrationReadiness.kt`, `owner-integration.properties.example`, `.gitignore`)
- **Fail-Closed Owner Build Config Validator (`OwnerIntegrationConfig`)**: Added pure-JVM validators for `CUYA_GOOGLE_WEB_CLIENT_ID` (must end with `.apps.googleusercontent.com`), `CUYA_CDN_MANIFEST_URL` (strict public HTTPS check via `isValidSafeHttpsUrl`), `CUYA_TRUSTED_PUB_KEY_ID`, and `CUYA_TRUSTED_PUB_KEY_B64` (strict API-24-safe X.509 SPKI ECDSA P-256 curve validation), rejecting placeholder values (`YOUR_`, `placeholder`, `<`, `>`, etc.) across `GoogleIdentityCoordinator` and `PublisherProvisioning`.
- **Safe Local Owner Template (`owner-integration.properties.example`, `.gitignore`)**: Documented all build-time non-secrets and conditional `CUYA_UPLOAD_*` release signing properties while explicitly keeping user/owner AI keys in `AndroidKeystoreTokenVault` and adding `*.keystore`, `*.pk8`, and `*.key` to `.gitignore` (preserving `!debug.keystore`).
- **8-Service / 6-Status Integration Readiness Dashboard (`IntegrationReadinessEvaluator`, `ConnectedServicesCard.kt`, `SettingsScreen.kt`, `CuyaApp.kt`, `ExperienceStrings.kt`)**: Added live dashboard inside **Settings -> Connected Services** covering Google Identity, Google Drive (`appDataFolder`), Gemini API, Other AI Providers, Multi-Device Cloud Sync, Dynamic Content CDN (`Studio #31`), Trusted Publisher Key (`ECDSA P-256`), and Production Release Signing (`AAB`) with 6 localized honest states (`Not configured`, `Ready for configuration`, `Connected`, `Permission required`, `Error`, `Disabled`) and direct navigation buttons to **Studio #19** and **Studio #31**.

### Hardened — Account Switch Isolation, Deterministic Session Hash & Drive Contract (`GoogleIdentityCoordinator.kt`, `IdentityAndPrivacyContracts.kt`, `CloudSyncEngine.kt`, `CuyaViewModel.kt`)
- **Deterministic Session Identity & Account Switch Safety**: Added nullable backward-compatible `subjectIdHash` persistence in `StoredTokenMetadata` so `GoogleIdentityCoordinator.inspectCurrentSession()` restores stable subject hashes without alias drift; revoked stale credentials when switching Google accounts and cleared stale pending sync mutations (`SyncEngineCoordinator.clearPendingMutationsForSubject`) + `cloudSyncReport` on disconnect or account change in `CuyaViewModel`.
- **Google Drive `appDataFolder` Contract Refinement (`GoogleDriveAppDataContractAdapter`)**: Added `findSnapshotFileId` lookup with conditional `PATCH` update vs `POST` multipart creation and explicit KDoc distinguishing Credential Manager OIDC ID tokens from `drive.appdata` OAuth access tokens (adapter remains disabled by default until GCP Drive API + `AuthorizationClient` provisioning).
- **Studio Reference Consistency**: Unified quick-navigation labels and setup guidance across `SettingsScreen`, `ConnectedServicesCard`, `IntegrationReadiness`, and `owner-integration.properties.example` to reference **Studio #19 (`Trust, Consent & AI Governance`)** rather than Studio #38.

### Added — Regression Tests & Owner Playbooks (`project-docs/`, `src/test/`)
- **Owner Playbooks & Doc Reconciliation**: Created `project-docs/OWNER_SETUP_GUIDE.md`, `project-docs/GOOGLE_IDENTITY_SETUP.md`, `project-docs/AI_PROVIDER_SETUP.md`, and `project-docs/PRODUCTION_SIGNING_GUIDE.md`; fixed pre-existing `ConsentScope.CLOUD_AI_ASSISTANT` -> `ConsentScope.EXTERNAL_AI_PROVIDER` doc drift in `SECURITY.md` and `INTEGRATION_ROADMAP.md`; added explicit Cost Classification Matrix (`Rp0` vs quota vs owner billing risk) and GitHub Pages / GitHub Releases / Cloudflare Pages static CDN limits.
- **Expanded Regression Suite (`178/178` across `23` suites)**: Added `OwnerIntegrationConfigTest.kt` (`4` tests), `IntegrationReadinessTest.kt` (`4` tests), and expanded `IdentityAndPrivacyTest.kt` (deterministic AES-GCM tamper test + placeholder Web Client ID / deterministic `subjectIdHash` / account switch tests) and `CloudSyncEngineTest.kt` (`clearPendingMutationsPerAccountOnDisconnectOrSwitch`).

### Verified (`v1.5.0`)
- `./gradlew :app:testDebugUnitTest --rerun-tasks --console=plain`: **PASS (`178/178` tests across `23` XML suites, `0` failed, `0` errors, `0` skipped)**.
- `compile_applet` (Debug compile & Compose Previews): **PASS**.
- `./gradlew :app:lintDebug --console=plain`: **PASS (`0` errors)**.
- `./gradlew :app:assembleRelease --console=plain`: **PASS** (`isMinifyEnabled = true`, `isShrinkResources = true`, `:app:lintVitalRelease` clean; sandbox `debugConfig` fallback intact).
- **Deferred / Owner Action Required (`NOT RUN` / `OWNER ACTION REQUIRED`)**: Physical device & 3 GB RAM Field QA (`35` scenarios in `FIELD_QA_CHECKLIST.md`), live Google OAuth / `drive.appdata` / Gemini / External AI / CDN verification, owner Upload Keystore + Play App Signing, and Git remote tracking (no `.git` in container).

## [1.4.0] — Final Integration, Intelligence Connectivity & Production Readiness

### Added — Build Readiness, R8/ProGuard & Conditional Upload Signing (`app/build.gradle.kts`, `app/proguard-rules.pro`, `.gitignore`, `gradle/libs.versions.toml`)
- **Non-Secret Owner Config & Conditional Upload Keystore**: Enabled `buildConfig = true` with safe empty/false defaults (`GOOGLE_WEB_CLIENT_ID`, `CDN_MANIFEST_URL`, `TRUSTED_PUB_KEY_ID`, `TRUSTED_PUB_KEY_B64`, `HAS_PRODUCTION_UPLOAD_SIGNING`) resolved via `readOwnerConfig()` (Gradle property -> OS env -> gitignored `owner-integration.properties`). Added conditional `uploadRelease` signing when `CUYA_UPLOAD_*` credentials and keystore exist on disk (retaining `debugConfig` fallback in sandbox without embedded secrets).
- **R8 Code & Resource Shrinking**: Created `app/proguard-rules.pro` preserving `kotlinx.serialization`, `CredentialManager`, and `Play Services Auth` contracts and enabled `isMinifyEnabled = true` + `isShrinkResources = true` on `buildTypes.release`.
- **Credential Manager Dependencies**: Added `androidx.credentials`, `androidx.credentials.play.services.auth`, and `google.identity.googleid` via `libs.versions.toml`.

### Added — Google Identity & Android Keystore AEAD Vault (`AndroidKeystoreTokenVault.kt`, `GoogleIdentityCoordinator.kt`, `IdentityAndPrivacyContracts.kt`)
- **Hardware-Backed AEAD Token Vault (`AndroidKeystoreTokenVault`)**: Implemented `AES/GCM/NoPadding` encryption/decryption (`AndroidKeystoreCipherEngine`, `256`-bit key alias `cuya_daily_oauth_vault_v1`, `128`-bit GCM tag) over `cuya_daily_oauth_vault_v1.xml` (excluded from Auto Backup), separated cleanly from pure-JVM JCA testing via `VaultCipherEngine`/`KeyValueVaultStore` and API-24-safe Base64 codecs.
- **Passwordless Google Sign-In (`GoogleIdentityCoordinator`, `AndroidCredentialManagerGateway`)**: Added `GetGoogleIdOption` / `GetSignInWithGoogleOption`, `ClearCredentialStateRequest`, `SecureRandom` nonces, `MutableContextWrapper(uiContext)`, safe JWT claims parsing, email masking for UI, fail-closed `OwnerConfigurationRequired` state when `CUYA_GOOGLE_WEB_CLIENT_ID` is absent, and explicit boundaries preventing password collection or implicit Gemini API quota unlocking.

### Added — Multi-Provider AI Router, Model Registry & Privacy Redaction (`IntelligenceCore.kt`, `IntelligenceProviders.kt`, `IntelligenceContracts.kt`, `CrossModuleIntelligenceEngine.kt`)
- **Provider Catalog & HTTP Transports**: Added `ModelCapabilityRegistry` (`deterministic-rules-v1`, `gemini-2.5-flash`, `gemini-2.5-flash-lite`, `gpt-4o-mini` with `ProviderCostTier`), `VaultBackedProviderCredentialResolver` (scoping `externalEndpointSupplier` & `externalModelSupplier` strictly to `EXTERNAL_PROVIDER_ID`), `HttpsAiHttpTransport` (SSRF guards, `instanceFollowRedirects = false`, `512 KB` response cap), `GeminiOfficialApiProvider`, `ExternalOpenAiCompatibleProvider`, bounded retries, HTTP `429` cooldowns, non-PII diagnostic ring buffer (max 40 entries), and strict `allowPersonalNotesSummary` context redaction (`ContextMinimizationReport`) with automatic offline **Rp0** fallback to `cuya_local_rules`.
- **Cross-Studio & Governance Wiring (`Expansion*Screens.kt`, `SettingsScreen.kt`, `CuyaViewModel.kt`)**: Embedded `IntelligenceCoreBriefCard` in Studios `#01`, `#03`, `#06`, `#09`, `#10`, `#13`, and `#33`, and surfaced full Google Identity, AI provider/model selection, Keystore vault sealing/revocation, live *"What Context Leaves Device?"* controls, and diagnostic summaries inside **Studio #19** and **Settings**.

### Added — Cloud Sync Engine, Publisher Provisioning & Storage Control (`CloudSyncEngine.kt`, `PublisherProvisioning.kt`, `OpenKnowledgeRepository.kt`, `ConnectedServicesCard.kt`)
- **Account-Isolated Sync Coordinator (`SyncEngineCoordinator`)**: Implemented `LocalSafNullSyncAdapter` (default honest `OWNER_ACTION_REQUIRED` fallback), `GoogleDriveAppDataContractAdapter` (HTTPS `drive.appdata` REST contract), account hash isolation, offline mutation queue (`MAX_PENDING_MUTATIONS = 20`), and deterministic `ConflictResolutionEngine.mergeStoredActivity` merges.
- **Publisher Provisioning & Storage Controls**: Wired `AdaptiveUpdateCoordinator` in `CuyaViewModel` to fail-closed `PublisherProvisioning` (`BuildConfig` CDN URL + public ECDSA P-256 key) and added `PublisherSigningHelper` for publisher tooling without bundled private keys. Added **Google Identity & Optional Cloud Sync** and **Local Cache & Storage Control** (`Clear Open Knowledge Cache`) rows to `ConnectedServicesCard.kt`, preserving backward-compatible `UserPreferences` / SAF `schemaVersion = 1` sanitization.

### Added & Updated — Unit Tests & Documentation (`v1.4.0`)
- Added `CloudSyncEngineTest.kt` (`2` tests) and expanded `IdentityAndPrivacyTest.kt` (+`2` real JCA AES-GCM + `GoogleIdentityCoordinator` tests), `IntelligenceCoreTest.kt` (+`1` comprehensive HTTP/429/redaction/scoping test), `AdaptiveUpdateEngineTest.kt` (+`1` `PublisherSigningHelper` test), and `HybridEcosystemTest.kt` (+`1` `v1.4.0` sanitization test).
- Updated `README.md`, `SECURITY.md`, `CONTRIBUTING.md`, `project-docs/INTEGRATION_ROADMAP.md`, `project-docs/REMOTE_UPDATE_AND_PUBLISHING.md`, `project-docs/FIELD_QA_CHECKLIST.md` (`32` scenarios), and `project-docs/CONTINUATION_CHECKPOINT.md`.

### Verified (`v1.4.0`)
- `./gradlew :app:testDebugUnitTest --rerun-tasks --console=plain`: **PASS (`169/169` tests across `21` XML suites, `0` failed, `0` errors, `0` skipped)**.
- `compile_applet` (Debug compile & Compose Previews): **PASS**.
- `./gradlew :app:lintDebug --console=plain`: **PASS (`0 errors`, `46 warnings`)**.
- `./gradlew :app:assembleDebug --console=plain` & `./gradlew :app:assembleRelease --console=plain` (`minifyReleaseWithR8`, `optimizeReleaseResources`, `:app:lintVitalRelease`): **PASS**.
- Static source scan (`app/src/main/java/`): **CLEAN** (`0` hardcoded API keys/secrets, `0` `java.util.Base64`, `0` unsafe `http://` links).
- **Deferred / Requires Owner Provisioning (`NOT RUN` / `OWNER ACTION REQUIRED`)**: Physical device / 3 GB RAM Field QA (`32/32` `NOT RUN`), live Google Sign-In / Drive / Gemini / External AI / CDN requests, owner Upload Keystore & `owner-integration.properties`, and Git remote tracking (no `.git` in container).

## [1.3.1] — Field QA Preparation & Release Safety Validation

### Fixed — Real Security, Android API-24 Compatibility & Performance Findings
- **Android 7.0+ (`minSdk 24`) Signature Verification Fix (`AdaptiveUpdateEngine.kt`)**: Replaced API-26-only `java.util.Base64.getDecoder()` in `ManifestSignatureVerifier.verify()` with strict RFC-4648 API-24-compatible `decodeBase64Strict()`, preventing `NoClassDefFoundError` / `NoSuchMethodError` crashes on Android 7.0–7.1 (API 24–25) during dynamic pack verification while resolving 4 Android Lint `[NewApi]` errors.
- **Diagnostics SSRF, Redirect & Cancellation Hardening (`ServiceDiagnostics.kt`, `ServiceDiagnosticsTest.kt`)**: Enforced `isValidSafeHttpsUrl()` (blocking HTTP, localhost, private/loopback/CGNAT hosts) before opening connections, disabled `instanceFollowRedirects` (`false`), propagated coroutine `CancellationException`, and guarded `android.util.Log` calls for pure JVM testability (+1 test in `ServiceDiagnosticsTest`, now `4` tests).
- **Off-Main-Thread SAF Backup / CSV I/O (`ConnectedServicesCard.kt`)**: Offloaded SAF `CreateDocument` (JSON backup & CSV export) and `OpenDocument` (up to `5 MB` JSON restore decode) onto `Dispatchers.IO` via `applicationContext` to eliminate UI-thread disk/JSON jank on 3 GB RAM devices and avoid Activity context retention.
- **Compose Subcomposition & Onboarding Touch Targets (`ActionHistoryScreen.kt`, `OnboardingScreen.kt`)**: Replaced unused `BoxWithConstraints` with `Box` + `widthIn(max = 840.dp)` in `ActionHistoryScreen` (eliminating wasted subcomposition & `[UnusedBoxWithConstraintsScope]` Lint error), and added `heightIn(min = 48.dp)` to `SelectableOptionPill` in `OnboardingScreen`.

### Added & Updated — Field QA Matrix & Release Signing Safety Documentation (`v1.3.1`)
- **Comprehensive Physical Device Test Matrix (`project-docs/FIELD_QA_CHECKLIST.md`)**: Rebuilt with device/tester execution header and `29` structured scenarios across all `13` mandatory Field QA areas — including explicit scenario IDs covering all **38 Expansion Studios (`#01`–`#38`)**, **3 GB RAM** memory/OOM bounds, SAF/OAuth vault isolation, dynamic pack install/upgrade/rollback/remove, tampered/untrusted publisher key rejection, responsive layout/orientation, TalkBack/`>=48dp` targets, and fillable `Actual Result` + `PASS / FAIL / NOT RUN` statuses.
- **Release Signing Separation (`SECURITY.md`, `project-docs/INTEGRATION_ROADMAP.md`, `CONTRIBUTING.md`, `README.md`, `project-docs/CONTINUATION_CHECKPOINT.md`)**: Audited `app/build.gradle.kts` (`buildTypes.release` still referencing `debugConfig` + `isMinifyEnabled = false`; `app/proguard-rules.pro` absent), documented strict Debug vs Production Upload Keystore separation without touching signing configs or secrets, and noted explicitly that `app-release.apk` is **not** Google Play Store ready.

### Verified (`v1.3.1`)
- `compile_applet` (Debug compile): **PASS**.
- `./gradlew :app:testDebugUnitTest --rerun-tasks --console=plain`: **PASS (`162/162` across `20` suites, `0` failed, `0` skipped)**.
- `./gradlew :app:lintDebug`: **PASS (`0 errors`, `40 warnings`, `1 hint`)**.
- `./gradlew :app:assembleRelease --console=plain`: **PASS (`app/build/outputs/apk/release/app-release.apk`, `15,274,403` bytes / `14.57 MiB`, `:app:lintVitalRelease` PASS)**.
- Static source scan (`app/src/main/`): **CLEAN** (`0` hardcoded secrets/keys/passwords, `0` `http://` endpoints, `0` PII/token logs, `0` `runBlocking`/`Thread.sleep`/`LocalConfiguration`).
- **Not Available / Not Run in Cloud Environment**: `.git` metadata/remote push checks (workspace has no `.git` directory), physical device Field QA (`29/29` scenarios `NOT RUN`), 3 GB RAM hardware profiling, live remote HTTPS CDN endpoint, Google OAuth, and Play Upload Keystore.

## [1.3.0-rc] — Pre-Integration Release Candidate

### Added & Completed — Studio #31 Dynamic Content Pack Runtime Integration (`CuyaCatalogRepository.kt`, `LearningModels.kt`, `CuyaViewModel.kt`, `CuyaApp.kt`, `LessonDetailScreen.kt`, `Expansion*.kt`)
- **Runtime Catalog & Case Library Merge**: Completed end-to-end runtime injection from `LocalPackStore.readActivePackBundleEntries()` into `CuyaCatalogRepository` (`refreshRemotePacks`, `applyValidatedPackBundles`, `@Volatile` immutable snapshot, `catalogRevision` `MutableStateFlow`), surfacing validated remote lessons (`LessonSummary.isRemoteContent` / `sourcePackLabel`) and verified remote case studies (`RealWorldCaseLibraryLab`) without APK rebuilds.
- **Built-In Precedence, Provenance & Bounded Safety**: Enforced strict built-in ID precedence (`di_01..wc_03` and built-in `ExpansionContentLibrary.caseStudies` cannot be overwritten), cross-pack duplicate rejection, category/HTTPS/non-executable checks, bounded 3 GB RAM caps (`50` lessons/pack, `100` case studies/pack, `250` total remote per kind), explicit `RemoteContentProvenance` banners inside `LessonDetailScreen.kt` and `RealWorldCaseLibraryLab`, and clean refresh across pack upgrades, `rollbackPack()`, `removePack()`, and simulated app restarts.
- **Honest Key Ring Disclosure**: Added explicit `TrustedKeyRing: NOT CONFIGURED` disclosure banner inside `RemoteUpdatesControlCard` (`ExpansionGovernanceScreens.kt`) plus live runtime pack counts, rejection notes, and `Rollback` / `Remove Pack` controls.

### Security, Privacy, Accessibility & Studio #38 Hardening (`DomainContracts.kt`, `AdaptiveUpdateEngine.kt`, `DecisionCalibrationEngine.kt`, `backup_rules.xml`, `data_extraction_rules.xml`, `SettingsScreen.kt`, `LessonDetailScreen.kt`)
- **Remote Update Defense-in-Depth**: Added DNS-resolution SSRF protection (`hostAddressResolver` + `isNonPublicResolvedAddress()` blocking loopback, private, link-local, CGNAT, multicast, ULA `fc00::/7`, link-local `fe80::/10`, and broadcast/multicast IPv4 `>= 224.0.0.0`), `@` authority guards, `manifest.rotatedKeyIds` enforcement, API-24-safe UTC ISO-8601 `validFromIso` checks (`SimpleDateFormat`), `LocalPackStore` thread synchronization + bounded disk reads, `AdaptiveUpdateCoordinator` `Mutex` serialization, and HTTP `416` stale `.part` recovery.
- **Android Auto Backup Allowlist (`AndroidManifest.xml`, `backup_rules.xml`, `data_extraction_rules.xml`)**: Enabled `android:fullBackupContent` and `android:dataExtractionRules` with a strict `datastore/` allowlist excluding transient caches, partial downloads, and reserved OAuth vault files (`cuya_daily_oauth_vault_v1.xml`).
- **Studio #38 & Accessibility**: Added `CalibrationOutcomeStatus.AMBIGUOUS_SKIPPED` (excluded from Brier numerator/denominator), persisted `reasoning` & `expectedOutcome` form inputs + small-sample (`n < 5`) caution badge in `DecisionCalibrationJournalLab`, and enforced `>= 48.dp` touch targets across `LessonDetailScreen` navigation/bookmark/stage controls and `SettingsScreen` option rows.

### Documentation & Automated Verification (`v1.3.0-rc`)
- Updated `README.md`, `SECURITY.md`, `CONTRIBUTING.md`, `project-docs/REMOTE_UPDATE_AND_PUBLISHING.md`, `project-docs/INTEGRATION_ROADMAP.md` (comprehensive Owner External Integration Readiness Guide), `project-docs/FIELD_QA_CHECKLIST.md`, and `project-docs/CONTINUATION_CHECKPOINT.md`.
- **Automated Verification**: Added `DynamicPackIntegrationTest` (`3` tests) plus expanded `AdaptiveUpdateEngineTest` (`14` tests) and `ExpansionWave1DomainTest` (`11` tests). Full JVM suite (`./gradlew :app:testDebugUnitTest --rerun-tasks --console=plain`): **PASS (`161/161` across `20` suites, `0` failed, `0` skipped)**; `compile_applet` (Debug compile): **PASS**; `./gradlew :app:assembleRelease --console=plain` (Release APK + `lintVitalRelease`): **PASS (`app-release.apk`, 15 MB)**.
- **Not Verified / Not Configured in Environment**: Physical device / ADB emulator UI rendering, live remote HTTPS CDN endpoint fetch, `TrustedKeyRing` production public key, and Google OAuth client (`OAUTH_CLIENT_NOT_CONFIGURED_IN_BUILD`).

## [1.2.1] — Independent Verification & Hardening Audit

### Security & Privacy Hardening (`DomainContracts.kt`, `AdaptiveUpdateEngine.kt`, `OpenKnowledgeRepository.kt`, `GoogleEcosystemHelpers.kt`, `CuyaViewModel.kt`)
- **Fail-Closed Signature Enforcement**: Switched production `AdaptiveUpdateCoordinator` in `CuyaViewModel` to `ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE` and added an explicit non-empty `TrustedKeyRing` guard inside `ManifestSignatureVerifier.verify()`, rejecting unsigned or untrusted manifests before updating `lastVerifiedManifestVersion` or applying configs.
- **SSRF, Host & Redirect Validation (`isValidSafeHttpsUrl`)**: Enforced public-HTTPS validation rejecting `http://`, URI `userInfo`, `localhost`/`.local`/`.internal`/single-label hosts, literal IPv6, and private/loopback/link-local/CGNAT IPv4 blocks across `UpdateEndpointConfig`, `HttpsRemoteManifestTransport` redirects (plus executable-extension checks on redirect targets), `OpenKnowledgeRepository` (replaced automatic `HttpURLConnection` redirects with a validated max-2 redirect loop), `GoogleEcosystemHelpers.sanitizeBackupEnvelope()`, `CuyaViewModel`, and `ExpansionGovernanceScreens`.
- **Atomic Pack Validation & Rollback Integrity (`LocalPackStore`, `AdaptiveUpdateCoordinator`)**: Validated `PublishedAdaptivePackBundle` JSON schema + matching `packId`/`version` prior to installation, guaranteed `.part` cleanup on failed commits, added `previousSha256Hex` + bundle identity verification inside `rollbackPack()`, handled exact pre-staged `.part` sizes cleanly without triggering HTTP 416, and ensured failed chunk/checksum updates report `AdaptiveUpdateStatus.ERROR`.
- **Bidirectional Consent Sync**: Synchronized `ConsentScope.OPEN_KNOWLEDGE_NETWORK` in `ConsentLedger` bidirectionally with `onlineExplorerEnabled`.

### Studio, Accessibility & UX Hardening (`Theme.kt`, `LessonDetailScreen.kt`, `CuyaViewModel.kt`, `Expansion*.kt`)
- **Accessibility & Module Lifecycle**: Applied `accessibleCalmMode` and `highContrastBoost` to `CuyaExtraColors` (`surfaceTinted`, `outlineSubtle`) in `Theme.kt`; wired `readingGuidedFocus` into `LessonDetailScreen.kt` (Stage LEARN focused banner + decorative artwork suppression); enforced `disabledModuleIds` inside `ExpansionLabScreen.kt` with a 1-tap `Resume Module` state.
- **Studio Domain & Validation Polish**: Added Benchmark calibration-gap diagnostics (`#30`) inside `SkillForgeLab`, task unblock-and-resume controls clearing `obstacleNote` (`#14`), localized Vault notes in `DebateArenaLab` (`#06`) & `NegotiationAndCommunicationLab` (`#16`), per-entry `rememberSaveable` state and domain pickers in `DecisionCalibrationJournalLab` (`#38`) & `FamilyGroupLearning` (`#29`), non-blank validation checks in `LifeSimulatorLab`/`LifeArchitect`, and full `LessonRecord` bundle serialization + byte/JSON inspection in `CreatorStudio` (`#32`).

### Documentation Reconciliation & Verification (`v1.2.1`)
- Reconciled `README.md`, `SECURITY.md`, `project-docs/EXPANSION_WAVE1_ARCHITECTURE.md`, `project-docs/REMOTE_UPDATE_AND_PUBLISHING.md`, `project-docs/CONTINUATION_CHECKPOINT.md`, and `project-docs/FIELD_QA_CHECKLIST.md` to fix minor spec drift (`#01`–`#38` catalog IDs/numbers, 5 synthetic Council lenses, exact `UserPreferences`/`StoredActivityData` fields, deferred catalog injection of downloaded JSON packs, and fail-closed CDN defaults).
- **Automated Verification**: Added 7 targeted/adversarial unit tests across `AdaptiveUpdateEngineTest` (`10`), `ExpansionWave1DomainTest` (`10`), and `HybridEcosystemTest` (`18`). Full JVM suite (`./gradlew :app:testDebugUnitTest --rerun-tasks --console=plain`): **PASS (`153/153` across `19` suites, `0` failed, `0` skipped, `0` Kotlin compiler warnings)**.
- **Not Executed in Sandbox**: `assembleRelease`, physical Android device / ADB emulator rendering, 3 GB RAM profiling, and live remote HTTPS CDN tests.

## [1.2.0-wave1] — Expansion Wave 1 (38 Connected Studios, Decision Calibration Journal & Signed Rp0 Updates)

### Added — Signed Zero-APK Updates & Static Publishing (`AdaptiveUpdateEngine.kt`, `project-docs/REMOTE_UPDATE_AND_PUBLISHING.md`)
- **Real Bounded HTTPS Transport (`HttpsRemoteManifestTransport`)**: Enforces HTTPS-only URLs and redirects (`maxRedirects = 3`), `8s` connect / `10s` read timeouts, bounded `1 MB` manifest / `5 MB` pack / `25 MB` total cache quota, HTTP `Range` `.part` resumption, and `CancellationException`-safe transient retries.
- **ECDSA P-256 Publisher Verification & Rollback Protection (`ManifestSignatureVerifier`, `TrustedKeyRing`, `LocalPackStore`)**: Verifies canonical manifest signatures using `SHA256withECDSA` public X.509 keys supporting key rotation and revocation (`revoked`), persists `lastVerifiedManifestVersion` anti-rollback checks, preserves `previousVersion` rollback recovery, validates SHA-256 digests, and rejects executable payloads (`.dex`, `.apk`, `.so`, `.jar`, `.sh`, `.js`, `.exe`, `.bat`, `.cmd`, `.ps1`, `.vbs`). Defaults cleanly to `ENDPOINT_NOT_CONFIGURED` at Rp0 until an owner configures a static HTTPS manifest host (GitHub Pages/Releases or Cloudflare Pages).

### Added — 38 Connected Expansion Capabilities, Decision Calibration & Cross-Module Intelligence (`com.example.expansion.*`, `com.example.ui.screens.expansion.*`)
- **Full 38-Lab Registry & Bilingual Catalog (`ExpansionCatalog.kt`, `ExpansionContentLibrary.kt`, `ExpansionModels.kt`, `ModuleArchitecture.kt`)**: Registered all 38 Wave 1 modules (#1–#32 product features, #33–#37 Cross-Module Intelligence layers, #38 Decision Calibration Journal) with bilingual (ID/EN) metadata, Bundle-safe `RouteState.ExpansionHub` & `RouteState.ExpansionLab` navigation (`CuyaNavigation.kt`, `BackHandler`), and clean launch entry points across **Home**, **Challenge**, **Progress**, **Profile**, and **Settings**.
- **9-Domain Life Simulator (`LIFE_SIMULATOR`), Expert Council (`EXPERT_COUNCIL`), Debate Arena (`DEBATE_ARENA`), Decision Matrix (`DECISION_INTELLIGENCE`), Financial Lab (`FINANCIAL_ECONOMIC_INTELLIGENCE`) & Research/Fact Studios (`ExpansionIntelligenceScreens.kt`, `ExpansionSimulationDecisionScreens.kt`)**: Interactive deterministic multi-domain simulations across all 9 domains, explicitly non-impersonating mental-model personas, weighted criteria decision matrices, and BNPL/compounding calculators.
- **Decision Calibration Journal (#38 — `DecisionCalibrationEngine.kt`)**: Confidence-bounded prediction logging (`1%..99%`), resolution (`OCCURRED`, `DID_NOT_OCCUR`, `AMBIGUOUS_SKIPPED`), exact Brier score & bias index computation, confidence buckets, and explicit `<5` sample-size insufficiency guards.
- **Skill Forge, Project Execution Engine, Vault, Playbooks, Creation & Community Labs (`ExpansionSkillsProjectsScreens.kt`, `ExpansionPersonalCreationScreens.kt`, `CrossModuleIntelligenceEngine.kt`)**: Live anti-inflation `SkillAssessmentEvaluator` UI, cycle-safe `ProjectActionEngine` goal/milestone/task graphs with external confirmation gates, persistent Personal Knowledge Vault, Life Playbooks, Creative/Creator declarative JSON pack builder, Longitudinal Intelligence (`>=5` verified evidence guard), and opt-in local community benchmark snapshots.
- **Live Calm & High-Contrast Accessibility + Governance (`Theme.kt`, `MainActivity.kt`, `ExpansionGovernanceScreens.kt`, `CuyaViewModel.kt`)**: Integrated `accessibleCalmMode` and `highContrastBoost` into `CuyaTheme`, user-modifiable `ConsentLedger` scopes, signed remote update & archive controls, and `ConflictResolutionEngine.mergeStoredActivity` / `sanitizeBackupEnvelope()` updates preserving DataStore & SAF `schemaVersion = 1` backward compatibility.

### Verified (`v1.2.0-wave1`)
- **Debug Build & Compose Previews (`compile_applet`)**: **PASS** (`0` Kotlin compiler warnings).
- **Full JVM Unit Test Suite (`./gradlew :app:testDebugUnitTest --rerun-tasks --console=plain`)**: **PASS (`146/146` across `19` suites)** — expanded `AdaptiveUpdateEngineTest` (`6`), `CuyaNavigationPersistenceTest` (`10`), `HybridEcosystemTest` (`17`), and added `ExpansionWave1DomainTest` (`8`).
- **Not Run in Sandbox**: `assembleRelease`, physical Android device / emulator rendering (`adb` unavailable), and live CDN manifest deployment.

## [1.1.0-foundations] — Expansion Foundations (10 Shared Architectural Foundations)

### Added — Shared Expansion Infrastructure (Zero Breaking UI or DataStore Changes)
- **Foundation 1 — Modular Architecture (`com.example.core.architecture.ModuleArchitecture`)**: Acyclic layer dependency policy (`CuyaModuleLayer`, `ModuleDependencyPolicy`), package classifier, and `ExpansionModuleRegistry` for apk-version, network, and consent compatibility.
- **Foundation 2 — Shared CUYA Intelligence Core (`com.example.intelligence.*`)**: Provider-agnostic `CuyaIntelligenceProvider`, `IntelligenceRouter`, redacted `IntelligenceContextAssembler`, honest `IntelligenceProviderCatalog` (local rules, on-device slot, separate-auth Gemini & external slots), and deterministic `LocalRuleBasedIntelligenceProvider` (`isGenerativeAi = false`).
- **Foundations 3 & 4 — Versioned Domain Contracts & Provenance (`com.example.core.contracts.*`)**: `VersionedContract`, `PersistenceClass`, `UserApprovedProfileContext`, `DomainEventEnvelope`, `FeatureConfigEntry`, `EvidenceRecord`, `EpistemicStatus`, `ProvenanceValidator`, and `LearningReference.toEvidenceRecord()` adapter.
- **Foundation 5 — Privacy, Consent & OAuth Boundaries (`com.example.identity.IdentityAndPrivacyContracts`)**: `ConsentLedger`, `GoogleOAuthBoundarySpec` (explicitly isolating consumer Google login from AI API access and forbidding password capture), `SecureTokenVault` / `InMemoryTokenVault`, `AccountPrivacyCoordinator`, and `MultiDeviceSyncDescriptor` (`SYNC_BACKEND_NOT_CONFIGURED`).
- **Foundation 6 — Adaptive Content & Zero-APK Update Engine (`com.example.updates.AdaptiveUpdateEngine`)**: Versioned manifests, `UpdateCapabilityBoundary`, `LocalPackStore` (resumable `.part`, SHA-256 verification, atomic swaps, `previousVersion` rollback, `25 MB` quota), and `AdaptiveUpdateCoordinator` (`ENDPOINT_NOT_CONFIGURED` default).
- **Foundations 7, 8 & 9 — Simulation, Skill & Project Engines (`com.example.simulation`, `com.example.skills`, `com.example.projects`)**: `GeneralizedSimulationEngine` (9 domains, deterministic variable constraints), `SkillAssessmentEvaluator` (anti-inflation `EXPOSURE..MASTERY` progression), and `ProjectActionEngine` (acyclic task dependencies & mandatory `ExternalActionApprovalState` confirmation gate).
- **Foundation 10 — Runtime Reliability & Compatibility (`com.example.runtime.AdaptiveRuntimeInfrastructure`, `CuyaViewModel`)**: `ResourceBudgetPolicy` (~3 GB RAM friendly), `ConflictResolutionEngine` (completion-safe `StoredActivityData` merges), zero-PII `LocalPerformanceMonitor`, `ProgressiveFeatureGate`, `SchemaMigrationCoordinator`, and non-invasive wiring in `CuyaViewModel`.

### Verified (`v1.1.0-foundations`)
- Debug build & Compose Previews (`compile_applet`): **PASS** (`0` Kotlin compiler warnings).
- Full JVM unit test suite (`./gradlew :app:testDebugUnitTest --rerun-tasks --console=plain`): **PASS (`133/133` across `18` suites, adding `20` new foundation tests across 6 new suites)**.

## [1.0.5] — Product Intelligence & Maturity Upgrade (Stages 1–5 Complete)

### Fixed & Polished — Stage 5 (`PracticalApplicationPreviews.kt`, Documentation & End-to-End Loop Audit)
- **Compose Preview Alignment (`PracticalApplicationPreviews.kt`)**: Updated sample simulation/option/experiment IDs from deprecated sample names (`prac_di_viral_claim`, `exp_di_sift_pause`, `prac_me_side_hustle_pricing`, `prac_td_career_offer`) to verified curated IDs (`prac_di_family_health_forward`, `opt_sift_gentle_reply`, `exp_crit_sift_pause`, `prac_me_unit_margin_discount`, `prac_td_upskill_program_choice`).
- **End-to-End Loop & Documentation Sync**: Audited `DISCOVER -> THINK -> DECIDE -> DO -> GROW -> REVIEW -> APPLY AGAIN` routing and `BackHandler` coverage across all secondary screens (`0` `TODO`/`FIXME` placeholders), and synchronized `README.md`, `CONTRIBUTING.md`, `SECURITY.md`, `project-docs/CONTINUATION_CHECKPOINT.md`, and `project-docs/FIELD_QA_CHECKLIST.md`.
- **Final Verification (`v1.0.5`)**: Debug build & Compose Previews (`compile_applet`) **PASS** (`0` Kotlin compiler warnings); full JVM unit test suite (`./gradlew :app:testDebugUnitTest --rerun-tasks --console=plain`) **PASS (`113/113` across `12` suites)**. `assembleRelease` and physical device/emulator rendering **NOT RUN** in container.

## [1.0.5-stage4] — Performance & Android Compatibility Optimization

### Improved — Threading, Compose Efficiency, Accessibility & API Compatibility (`CuyaCatalogRepository.kt`, `CuyaViewModel.kt`, `KnowledgeMapScreen.kt`, `LearnScreen.kt`, `ProfileScreen.kt`, `ActionHistoryScreen.kt`, `CuyaVisuals.kt`)
- **Off-UI Asset Decoding & Graph Pipeline**: Added lazy O(1) lookup maps (`categoriesById`, `lessonsById`) and `preloadAll()` on `CuyaCatalogRepository` dispatched on `Dispatchers.IO`, and moved the `CuyaViewModel` reactive state combination (knowledge graph, retention analytics, and practical metrics) onto `Dispatchers.Default`.
- **Compose Canvas & Touch Target Polish**: Hoisted `PathEffect.dashPathEffect` outside `KnowledgeMapScreen` `Canvas` `onDraw`, increased `LearnScreen` carousel buttons and `FilterChipPill` heights to `>=48.dp`, and enforced `heightIn(min = 48.dp)` on `ProfileScreen` goal/quick-link targets.
- **Zero-Warning Kotlin Compatibility**: Replaced deprecated `Locale("id", "ID")` with `Locale.forLanguageTag("id-ID")`, updated deprecated `ProfileScreen` icons to `Icons.AutoMirrored.Outlined.*`, and removed an unused icon import in `CuyaVisuals.kt`.

### Verified — Stage 4 (`113/113` JVM Unit Tests PASS across `12` Suites, 0 Compiler Warnings)
- Added `stage4_catalogGraphAndDenseHistoryAnalyticsScaleFast` in `CatalogIntelligenceTest` (`6/6`), verified via `./gradlew :app:testDebugUnitTest --rerun-tasks --console=plain`.

## [1.0.5-stage3] — Privacy, Security & Data Reliability Hardening

### Hardened — SAF Backup Safety, Sanitization, Atomic DataStore & CSV Escaping (`GoogleEcosystemHelpers.kt`, `ConnectedServicesCard.kt`, `CuyaPreferencesStore.kt`, `CuyaViewModel.kt`)
- **Bounded SAF Input Stream (`readBoundedBackupUtf8`)**: Enforced the `5 MB` cap while streaming SAF backup files before JSON decoding, protecting low-RAM devices from OOM on oversized selections.
- **Full Backup Sanitization (`sanitizeBackupEnvelope`)**: Clamped `readerFontScale`, validated `dailyGoalMinutes`, trimmed `learnerName`/notes, deduplicated logs/history/focus tags, removed blank keys/IDs, and clamped out-of-range scores/negative timestamps while keeping legacy `v1` backups compatible.
- **Atomic DataStore Transactions (`replaceAllData`, `clearActivityAndGrowthLogs`)**: Consolidated `restoreBackup()` and `clearAllPrivateData()` into single-transaction `DataStore.edit` operations and clamped `submitQuizResult()` bounds.
- **Hardened CSV Export (`sanitizeSpreadsheetFormula`)**: Extended spreadsheet formula neutralization to raw leading `\t`, `\r`, and multi-character `-...` inputs while preserving standalone `"-"` empty scores.

### Verified — Stage 3 (`112/112` JVM Unit Tests PASS across `12` Suites)
- Added 3 unit tests in `HybridEcosystemTest` (`16/16`) verifying bounded stream reads, backup sanitization/deduplication, and CSV formula escaping via `./gradlew :app:testDebugUnitTest --rerun-tasks --console=plain`.

## [1.0.5-stage2] — Personalization & Cross-Surface Intelligence Refinement

### Refined — Personalization, Deduplication & Honest Copy (`MetricsCalculator.kt`, `HomeScreen.kt`, `LearnScreen.kt`, `ChallengeScreen.kt`, `AppStrings.kt`)
- **Practice-Aware Recommendation & Insight Signals (`MetricsCalculator.kt`, `HomeScreen.kt`, `LearnScreen.kt`)**: Added defaulted `startedLessonIds` and `practicalActivityCount` parameters so reflections, micro-experiments, decision simulations, and structured experiments surface started topics cleanly and avoid falsely reporting `0 activities recorded` without mixing practical counts into mastery.
- **Cross-Surface Non-Collision (`HomeScreen.kt`, `LearnScreen.kt`)**: Extended `selectHomePersonalInsight()` to exclude `nextStep` and `HomeReviewSpotlightState.DueReady` topic IDs alongside `primaryRec`, and filtered visible Review Queue topics out of **Smart Cross-Domain Next Steps** on `LearnScreen` when alternatives exist.
- **Challenge Hub Prioritization (`ChallengeScreen.kt`)**: Ranked awaiting `STARTED`/`COMPLETED` structured experiments and user-focused/started topics first in the Challenge hero suggestion and `ChallengeFocus.ALL` previews.
- **Honest Offline-First AI Readiness Copy (`AppStrings.kt`)**: Removed internal roadmap `"Phase 1/3"` / `"Tahap 1/3"` phrasing from `settingsPrivacySection` and `settingsAiCompanion*` in both ID and EN while clearly stating AI remains inactive.

### Verified — Stage 2 (`109/109` JVM Unit Tests PASS across `12` Suites)
- Added 3 unit tests across `PersonalIntelligenceIntegrityTest` (`16/16`) and `HomePersonalizationTest` (`6/6`), verified via `./gradlew :app:testDebugUnitTest --rerun-tasks --console=plain`.

## [1.0.5-stage1] — Content Expansion & Open Knowledge Discovery Hardening

### Added & Updated — Curated Bilingual Catalog (`lessons.json`, `growth_catalog.json`, `PracticalScenariosCatalog.kt`, `KnowledgeConnectionEngine.kt`, `ExperienceStrings.kt`)
- **Expanded Catalog from `18` to `21` Bilingual Topics (preserving all existing IDs)**:
  - `di_04`: *Social Engineering, Phishing & Impersonation Traps* (Digital Intelligence) grounded in CISA & FTC public guides.
  - `lp_04`: *How Learning Sticks: Active Recall, Spacing & Fluency Traps* (Life & Personal Development) grounded in OpenStax *Psychology 2e* & IES WWC Practice Guide.
  - `me_04`: *Compounding, Inflation & The True Cost of Debt / BNPL* (Money & Entrepreneurship) grounded in OpenStax *Principles of Finance*.
- **Full Cross-Catalog Parity (`21/21` across ID & EN)**: Expanded quizzes to `64` questions per language (all `64/64` with `explanationText` and balanced `{0..3}` answers), `growth_catalog.json` to `21/21/21/21`, `PracticalScenariosCatalog` to `21` scenarios & `21` experiments, and `KnowledgeConnectionEngine` to `35` validated curated relationships across all `6` domains. Removed hardcoded `"18"` from `knowledgeMapSubtitle`.

### Hardened — Open Knowledge Discovery (`OpenKnowledgeRepository.kt`, `OpenKnowledgeExplorerCard.kt`, `OPEN_KNOWLEDGE_SOURCE_REGISTRY.md`)
- Added `parseWikipediaSearchApiJson` fallback (`w/api.php`) on Wikipedia `404` or `"disambiguation"` responses, HTML tag/entity cleanup, OpenAlex abstract reconstruction + `https://` DOI upgrades, cross-result deduplication, bounded `512 KB` response reads, `14`-day enveloped TTL cache (max `40` files) with backward-compatible legacy reads and `clearCache()`, plus calm empty-state vs error+Retry separation and attribution/year display in `OpenKnowledgeExplorerCard`.

### Verified — Stage 1 (`106/106` JVM Unit Tests PASS across `12` Suites)
- Expanded `DynamicContentAndKnowledgeTest` (`13` tests) and updated `CatalogIntelligenceTest` (`5`), `KnowledgeConnectionEngineTest` (`7`), `PracticalApplicationEngineTest` (`8`), and `AdaptiveReviewEngineTest` (`8`) to validate all `21` topics, `64` quizzes, `35` graph edges, Open Knowledge parsers/URL sanitizer, and repository cache/offline handling.

## [1.0.4-practical] — Everyday Life Intelligence & Practical Application Engine

### Added — Practical Catalog, Decision Simulator & Experiment Engine (`PracticalScenariosCatalog.kt`, `PracticalApplicationEngine.kt`, `LearningModels.kt`)
- **Curated Bilingual Catalog (`18` Everyday Decision Scenarios & `18` Structured Experiments across all `6` domains and `8` `ExperimentCategory` values)**:
  - Each scenario includes real situation context, problem statement, constraints, known facts, assumptions, uncertain outcomes, `3` bilingual trade-off options (`benefits`, `risks`, `shortTermConsequences`, `longTermConsequences`, `reversibleEffects`, `hardToReverseEffects`, `supportedPriorities`, `riskLevel`), reflection questions, next step, uncertainty note, knowledge connection note, and `highImpactAdvisoryRequired` flagging where relevant.
  - Each experiment defines bilingual hypothesis, intended action, duration condition, measurement criteria, expected obstacles (`List<String>`), and follow-up recommendation, linked back to catalog topics and scenarios via `scenariosForLesson()` and `experimentsForLesson()`.
  - Built-in validator (`validatePracticalCatalog`) enforces unique non-blank IDs, valid topic/scenario links, bilingual completeness, `>=2` options, and complete option trade-off fields.
- **Decision Simulator Evaluator (`evaluateDecisionSimulation`)**:
  - Compares user-selected priorities (`PracticalPriorityKeys`, up to 3) and `RiskToleranceLevel` (`CAUTIOUS`, `BALANCED`, `EXPLORATORY`) against the chosen option to compute `PriorityAlignmentState` (`ALIGNED`, `PARTIAL_TRADEOFF`, `TENSION`, `NO_PRIORITY_SELECTED`), risk-profile alignment notes, constraint reminders, and non-advisory high-impact caveats.
- **Deterministic Experiment Lifecycle State Machine (`applyExperimentLifecycleTransition`)**:
  - Supports voluntary lifecycle progression (`PLANNED`, `STARTED`, `COMPLETED`, `EVALUATED`, `ABANDONED`) with preserved milestone timestamps (`plannedAtEpochMs`, `startedAtEpochMs`, `completedAtEpochMs`, `evaluatedAtEpochMs`, `abandonedAtEpochMs`), calm non-shaming abandonment copy, and strict evaluation validation (requires `evaluationOutcome` or non-blank `actualOutcomeNote` before marking `EVALUATED`).
  - Prevents duplicate actions and duplicate timeline spam: exact repeat submissions return `wasDuplicateOrNoOp = true`, and note edits within the same lifecycle status update the record without emitting duplicate `ActionHistoryEvent` entries.
- **Separated Metrics, Insights & Action Filtering (`computePracticalMetricsSummary`, `computePracticalGrowthInsights`, `filterActionHistory`)**:
  - Tracks simulated decisions, reflected decisions, experiment lifecycle counts, and `HELPFUL_KEEP` outcomes strictly separate from lesson completion (`isCompleted`), pillar `DISCOVER` percentages, retention mastery (`TopicReviewState`), and `KnowledgeConnectionEngine` mastery tiers (`TopicNodeStatus`).
  - Generates conservative, non-diagnostic local `PracticalGrowthInsight` cards and filters `ActionHistoryEvent` records by domain, lifecycle status, topic ID, and date window (`ALL`, `LAST_7_DAYS`, `LAST_30_DAYS`).

### Added — Decision Simulator, Action History & Reusable Components (`DecisionSimulatorScreen.kt`, `ActionHistoryScreen.kt`, `PracticalApplicationComponents.kt`, `PracticalApplicationPreviews.kt`, `CuyaNavigation.kt`)
- **Decision Simulator (`DecisionSimulatorScreen.kt`)**: Responsive two-pane (`>=720dp`) and compact stacked simulator supporting scenario switching, domain filtering, problem check, up to 3 personal priority chips, risk tolerance selection, option comparison, reasoning/reflection notes, alignment evaluation, linked experiment expansion, and `BackHandler`.
- **Action History (`ActionHistoryScreen.kt`)**: Local log of decision simulations and experiment lifecycle transitions filterable by date range, domain, lifecycle status, and topic ID, plus active `StructuredExperimentCard` controls.
- **Shared UI Components (`PracticalApplicationComponents.kt`) & Previews (`PracticalApplicationPreviews.kt`)**: Added `StructuredExperimentCard`, `PracticalMetricsOverviewCard`, and `PracticalGrowthInsightsCard`, plus 5 Compose `@Preview`s.
- **Navigation, Persistence & Bilingual Copy (`CuyaNavigation.kt`, `CuyaViewModel.kt`, `LearningModels.kt`, `ExperienceStrings.kt`)**:
  - Added Bundle-safe `RouteState.DecisionSimulator` and `RouteState.ActionHistory` to `CuyaNavState.Saver`.
  - Extended `StoredActivityData` with backward-compatible defaulted fields `decisionSimulations`, `actionExperiments`, and `actionHistory` (`schemaVersion = 1` intact) and ViewModel actions `saveDecisionSimulation()` and `transitionPracticalExperiment()`.
  - Added `PracticalApplicationStrings` (ID/EN) and enum label helpers in `ExperienceStrings.kt`.

### Integrated Across Core Screens (`HomeScreen.kt`, `ChallengeScreen.kt`, `LessonDetailScreen.kt`, `KnowledgeMapScreen.kt`, `ProgressScreen.kt`, `CuyaApp.kt`)
- **Home (`HomeScreen.kt`)**: Passes practical scenario/experiment counts and simulator entry into `DiscoverySection`.
- **Challenge (`ChallengeScreen.kt`)**: Adds simulator test links on Think Labs and curated `StructuredExperimentCard` + Action History / Simulator navigation in `DO` and `DECIDE` sections.
- **Lesson Detail (`LessonDetailScreen.kt`)**: Renders linked scenarios and `StructuredExperimentCard` items inside `LessonStage.LEARN`.
- **Knowledge Map (`KnowledgeMapScreen.kt`)**: Displays linked practical scenarios and experiments inside `TopicInspectorPanel` with direct navigation to Simulator and Action History.
- **Progress (`ProgressScreen.kt`)**: Adds `PracticalMetricsOverviewCard` and `PracticalGrowthInsightsCard` alongside existing Mastery, Retention, Mind Map, and 7-Step Adventure cards.

### Fixed & Verified (`101/101` JVM Unit Tests PASS across `12` Suites; Debug Compile PASS)
- **Compilation & Wiring Fixes Resolved During Verification**:
  - Wrapped bare `String` literals and stray closing parentheses in `listOf(...)` for `expectedObstaclesId`/`expectedObstaclesEn` across `CURATED_PRACTICAL_EXPERIMENT_SPECS` in `PracticalScenariosCatalog.kt`.
  - Added missing `import com.example.domain.localize` in `CuyaViewModel.kt`, `ActionHistoryScreen.kt`, `ChallengeScreen.kt`, and `DecisionSimulatorScreen.kt`.
  - Fixed property/copy mismatches: `expectedObstacles` (`List<String>`) and `followUpRecommendation` in `PracticalApplicationComponents.kt`; `state.strings.backCd` in `ActionHistoryScreen.kt` and `DecisionSimulatorScreen.kt`; `shortTermConsequences` / `longTermConsequences` and option-derived default priorities in `DecisionSimulatorScreen.kt`.
  - Moved the linked scenario/experiment panel inside `TopicInspectorPanel` in `KnowledgeMapScreen.kt` where `lesson` and navigation callbacks are in scope.
- **Unit Tests Added (`10` new tests, total `101/101 PASS` across `12` suites via `./gradlew :app:testDebugUnitTest --rerun-tasks`)**:
  - Created `PracticalApplicationEngineTest.kt` (`8` tests) covering catalog validation (`18` scenarios / `18` experiments / `6` domains / `8` categories + malformed spec rejection), Decision Simulator evaluation states & high-impact caveats, Experiment Lifecycle transitions/timestamps/validation/calm abandonment, duplicate action & duplicate history prevention, Knowledge-to-Action topic mapping (`18/18`) & insight/filter behavior, metrics separation from lesson mastery, and ID/EN bilingual parity.
  - Extended `HybridEcosystemTest.kt` (`13` tests) with backup/restore round-trip and legacy `v1` JSON compatibility for `decisionSimulations`, `actionExperiments`, and `actionHistory`.
  - Extended `CuyaNavigationPersistenceTest.kt` (`9` tests) with `RouteState.DecisionSimulator` and `RouteState.ActionHistory` Saver round-trip tests.
- **Build & Runtime Scope**: Debug compilation (`compile_applet`) **PASS**; unit test compilation & execution **PASS (`101/101`)**. `assembleRelease` and live emulator/physical-device UI rendering **NOT RUN** in this verification cycle.

## [1.0.3-graph] — Cross-Domain Intelligence, Knowledge Connection & Personal Growth Graph

### Added — Knowledge Connection & Personal Growth Graph Engine (`KnowledgeConnectionEngine.kt`)
- **Evidence-Grounded Curated Conceptual Graph (`28` links across all `18` topics and `6` domains)**:
  - Structured typed relations (`PREREQUISITE`, `BUILDS_ON`, `COMPLEMENTS`, `APPLIES_TO`, `CONTRASTS_WITH`, `CAUSES_OR_INFLUENCES`) with relevance tiers (`FOUNDATIONAL`, `HIGH`, `MEDIUM`), full Indonesian & English explanations, explicit catalog evidence basis, and practical everyday transfer examples.
  - Graph validator (`validateTopicConnections`) automatically rejects blank IDs, self-loops, missing catalog IDs, incomplete bilingual explanations, duplicate `(source, target, type)` links, and directed circular dependencies across `PREREQUISITE`/`BUILDS_ON`.
- **Strict Separation of Catalog Structure vs. Personal Mastery (`TopicNodeStatus`)**:
  - Maps real activity evidence onto `NOT_STARTED`, `STARTED`, `COMPLETED`, `REVIEWED`, `RETAINED`, `MASTERED`, and `NEEDS_REINFORCEMENT` aligned with `AdaptiveReviewEngine`. Viewing screens never increments personal mastery; zero-activity users retain 0 personal progress while exploring the full catalog knowledge map.
- **Cross-Domain Priority Recommendation Engine (`computeCrossDomainRecommendations`)**:
  - Preserves deterministic non-colliding priority order: `DUE_REVIEW` → `UNFINISHED_STARTED` → `PREREQUISITE_NEEDED` → `CONNECTED_EXPANSION` → `CROSS_DOMAIN_BRIDGE`, deduplicated with `excludeLessonIds` so Home cards never overlap.
- **Conservative Cross-Domain Growth Insights (`computeCrossDomainGrowthInsights`)**:
  - Surfaces only locally verifiable cross-domain bridges, missing prerequisites, ready cross-domain transfers, and reinforcement needs with explicit local evidence, timeframe, data sufficiency (`INSUFFICIENT` / `LOW` / `GOOD`), and working navigation actions.

### Added — Interactive Visual Knowledge Map & Previews (`KnowledgeMapScreen.kt`, `KnowledgeMapPreviews.kt`, `CuyaNavigation.kt`)
- **Full Interactive `KnowledgeMapScreen`**:
  - Dual exploration modes (**Full Map** overview vs. **Topic Focus Subgraph**), 6-domain filter chips, clear structure-vs-personal status banner, status & relationship legends, interactive Compose `Canvas` network graph paired with `>=48dp` accessible topic chips, and a rich Topic Inspector panel (incoming foundations, outgoing cross-domain transfers, practical transfer examples, and working `Open Topic` / `Decision Lab` / `Retention Review` / `Focus Subgraph` actions).
  - Responsive `BoxWithConstraints` layout switching cleanly to a two-pane canvas + inspector layout at `>=720dp` and stacked layout on compact screens, complete with `BackHandler` and Bundle-safe `RouteState.KnowledgeMap` persistence (`CuyaNavState.Saver`).
  - Added 5 compiled Compose `@Preview`s covering Compact Empty Light, Compact Dark Populated, Medium Foldable, Expanded Tablet Two-Pane, and Narrow `320dp` (`fontScale = 1.3f`).

### Integrated — Calm Cross-App Experience (`HomeScreen.kt`, `LearnScreen.kt`, `LessonDetailScreen.kt`, `ProgressScreen.kt`, `CuyaViewModel.kt`)
- **Memoized Graph State (`CuyaViewModel`)**: Builds `knowledgeGraph` and `crossDomainRecommendations` once per UI state emission without redundant recomputation during Compose recompositions.
- **Home (`HomeScreen.kt`, `HomeSections.kt`)**: Integrates cross-domain recommendations into `resolveHomeNextStep` without colliding with `PrimaryFocusCard` and adds a compact Knowledge Map entry card in `DiscoverySection`.
- **Explore (`LearnScreen.kt`)**: Adds **Smart Cross-Domain Next Steps** with relationship badges and a direct Interactive Knowledge Map entry button.
- **Lesson Detail (`LessonDetailScreen.kt`)**: Adds a **Cross-Domain Connections** card in `LessonStage.LEARN` with 1-tap related topic opening and `Inspect in Knowledge Map`.
- **Progress (`ProgressScreen.kt`, `CuyaSignatureComponents.kt`)**: Upgrades `CuyaMindMapCard` with active cross-domain bridge count + `Open Full Map` action, and adds `CrossDomainInsightsCard`.
- **Bilingual Copy (`ExperienceStrings.kt`)**: Grouped all 46 Indonesian/English cross-domain strings cleanly inside `CrossDomainExperienceStrings`.

### Verified (`91/91` JVM Unit Tests PASS across `11` Suites)
- Added `KnowledgeConnectionEngineTest` (`7` tests) covering link validation/cycle rejection, real 18-topic catalog validation across all 6 domains, zero-activity & mastery separation, priority ordering & non-collision, conservative insights, bilingual ID/EN parity, and 120-node / 480-edge performance (`<1000ms`), plus extended `CuyaNavigationPersistenceTest` (`8` tests).
- `compile_applet` (debug build + Compose `@Preview`s) **PASS**; `./gradlew :app:testDebugUnitTest --rerun-tasks` **PASS (`91/91` across `11` suites)**. Visual preview rendering / physical device QA & `assembleRelease` **NOT RUN** in this sandbox turn.

## [1.0.2-retention] — Adaptive Learning, Spaced Repetition & Knowledge Retention Engine

### Added — Adaptive Review & Knowledge Retention Engine (`AdaptiveReviewEngine.kt`, `LearningModels.kt`)
- **Transparent Local Spaced-Repetition Scheduler (Offline-First, Rp0)**:
  - Rule-based interval calculator driven by session score (`<60%` resets to **1 day**), self-rated confidence (`UNSURE`: **2d -> 4d -> 7d**, `STEADY`: **3d -> 7d -> 14d -> 30d**, `CONFIDENT` with `>=80%`: **4d -> 10d -> 21d -> 30d**), consecutive pass streak, and prior review state. Never mislabeled as SM-2 or FSRS.
  - Timezone & DST-safe due-date arithmetic (`addLocalCalendarDays`, `localDayKey`).
  - Zero fabricated history or fake review tasks: schedules appear only from genuine learning evidence (quizzes, Decision Lab choices, reflections, or completed lessons). Legacy completed topics without review state receive a `DUE_BASELINE` initial prompt with `reviewCount = 0` and `overdueDays = 0`.
- **Distinct 4-Step Active Retention Review Session (`ReviewSessionScreen.kt`, `CuyaNavigation.kt`)**:
  - **Step 1 — Retrieval Practice & Concept Recall**: Free recall prompt before revealing `keyTakeaways` and the learner's prior reflection note, followed by recall verification.
  - **Step 2 — Misconception Check**: Interactive discrimination between accurate core understanding and common misconception distractors with deterministic option shuffling across topics.
  - **Step 3 — Scenario Application**: Apply-to-fresh-situation exercise comparing learner reasoning against practical trade-off guidance from the curated catalog.
  - **Step 4 — Confidence Reflection & Schedule Summary**: Honest `UNSURE` / `STEADY` / `CONFIDENT` self-assessment calculating transparent weighted scores (`35%` Retrieval + `45%` Misconception + `20%` Scenario, capped below `60%` if misconception missed) and displaying assigned interval & next due date.
- **Deterministic Prioritization & Non-Duplicating Surfaces (`HomeSections.kt`, `LearnScreen.kt`, `LessonDetailScreen.kt`)**:
  - Queue priority order: `DUE_NOW` / `DUE_BASELINE` > `WEAK_REINFORCEMENT` > `STARTED_UNFINISHED` > `SCHEDULED_UPCOMING`.
  - **Home (`HomeAdaptiveReviewCard`)**: Excludes topics already shown in Primary Focus or Cross-Area Next Step so cards never duplicate recommendations or contradict Today's Focus; honestly displays unscheduled/caught-up states.
  - **Explore (`LearnScreen`)**: Added **Retention & Review Queue** with `All Active` / `Due Now` filters and priority/mastery badges.
  - **Lesson Detail (`LessonDetailScreen`)**: Added retention schedule status indicator and direct `Retention Review` launch button after topic activity.
- **Clear Separation of Completion vs. Retention vs. Mastery (`ProgressScreen.kt`, `MetricsCalculator.kt`)**:
  - Progress hub **Completion, Retention & Mastery** card separates one-time completion (`Completed`), active delayed recall (`Retained`), and `Mastered` (`isCompleted` + `>=2` consecutive passes at `>=80%` + interval `>=4d` + applied/reflective evidence).
  - Displays In-Progress count, Reviewed count, Due Now count, Review Success Rate with explicit numerator/denominator, Over-Time Trend (`>=4` review sessions required), Weak Topics needing reinforcement, and `"retention_due"` insight surfacing in `computePersonalInsights()`.
- **Bilingual Support & Refactored Localization (`ExperienceStrings.kt`)**:
  - Full Indonesian (`ID`) & English (`EN`) retention copy packaged in `RetentionExperienceStrings` with delegating accessors on `ExperienceStrings` (staying safely under the JVM 255-argument constructor limit).

### Persistence & Backward Compatibility (`LearningModels.kt`, `CuyaPreferencesStore.kt`, `GoogleEcosystemHelpers.kt`)
- Extended `StoredActivityData` with defaulted `reviewStates: Map<String, TopicReviewState> = emptyMap()` and `reviewHistory: List<ReviewHistoryRecord> = emptyList()`, plus `LearningActivityType.REVIEW_COMPLETED` (preserving `schemaVersion = 1` DataStore and SAF backup compatibility without breaking legacy JSON backups).

### Verified (`83/83` JVM Unit Tests PASS)
- Added `AdaptiveReviewEngineTest` (`8` tests), plus extended `CuyaNavigationPersistenceTest` (`7` tests) and `HybridEcosystemTest` (`12` tests). Full `:app:testDebugUnitTest --rerun-tasks` (`83/83 PASS` across `10` suites) and `compile_applet` (`assembleDebug`) both succeeded cleanly.

## [1.0.1-audit] — Evidence Verification, Factual Accuracy & Learning Integrity Audit

### Audited & Corrected — Catalog Content (`lessons.json`, `growth_catalog.json`)
- **Full 18-Topic Factual & Conceptual Audit**: Audited all 18 bilingual topics (`di_01..03`, `td_01..03`, `lp_01..03`, `me_01..03`, `st_01..03`, `wc_01..03`) plus all 18/18/18/18 `growth_catalog.json` entries (`comparisons`, `microExperiments`, `thinkExercises`, `visualDiscoveries`):
  - **`td_01`**: Unified first-principles constraint decomposition with 2-branch Decision Trees and sunk-cost exclusion to match `growth_catalog.json` (`exp_td_01`, `disc_decision_tree`, `think_bias_sunk`).
  - **`td_03`**: Added explicit numeric Expected Value calculation (`+Rp230.000` ID / `+$23` EN) with clear caveats on subjective probability estimates and survivable downside; aligned `td_03_id_q1` odds (`95%` / `5%`).
  - **`lp_01` & `lp_02`**: Harmonized `lp_01` minimum threshold (`2–5 menit` / `2–5 minute`) with `growth_catalog.json`; clarified in `lp_02` that WHO ICD-11 classifies burnout specifically as an *occupational phenomenon* (not a standalone clinical medical condition).
  - **`st_02` & `wc_01` & `me_03`**: Refined RAG nuance in `st_02` (retrieval reduces fabrication from scratch, but models can still misread or cherry-pick snippets so primary-source checks remain essential); clarified Balinese Subak fieldwork attribution alongside Ostrom's commons framework in `wc_01`; distinguished piecework variable owner labor from fixed living draw and added normal operating range context in `me_03`.
- **Source & Reference Verification (33 reference slots/language; 32 unique URLs)**:
  - **29 unique public/open URLs verified via web search grounding**, including **8 replaced broken/weak URLs** (`me_01` OECD `financial-education.html`, `me_02` OpenStax `5-2-researching-potential-business-opportunities`, `me_03` OpenStax Accounting Vol. 2 `3-2-calculate-a-break-even-point-in-units-and-dollars`, `di_03` OpenStax Sociology `8-2-media-and-technology-in-society`, `lp_03` OpenStax Organizational Behavior `11-1` & `14-3`, `wc_01` OpenStax Economics `13-3-public-goods`, `wc_03` `unep.org/topics/resource-efficiency`).
  - **3 academic DOIs marked honestly as paywalled** (`td_02` Science 1974 `10.1126/science.185.4157.1124`, `lp_01` Annual Review of Psychology 2016 `10.1146/annurev-psych-122414-033417`, `lp_02` Kaplan 1995 `10.1016/0272-4944(95)90001-2`): metadata/DOI verified, full-text behind publisher paywall (labeled explicitly in `license` as `Academic Reference (DOI verified; full text paywalled)`).
  - Note: Direct live HTTP GET link checks from the Android device/network were not executed inside the sandbox environment; URL verification relied on web search grounding.
- **Quiz & Decision Lab Integrity (55 Qs/lang, 18 Decision Scenarios/lang)**:
  - Fixed ID/EN `correctOptionIndex` mismatches on `di_02_q1` and `me_01_q2`, replaced implausible/joke distractors across `di_01`, `di_02`, `td_01`, `lp_01`, `lp_02`, `st_01`, and `wc_02`, and rebalanced all 55 questions evenly across options `0..3` (`{0: 14, 1: 14, 2: 14, 3: 13}`) identically in both languages.
  - Softened strawman wording in `wc_02_opt_drop_goal` and `st_01_opt_dismiss_all`, and clarified Cognitive Bias Radar copy in `ExperienceStrings.kt` (`"Radar Bias Kognitif (Dipicu atau Ditahan)"` / `"Cognitive Bias Radar (Active or Resisted)"`).
- **Bilingual Parity Fixes**: Fixed `"Penulis produk"` -> `"Pembuat produk"` (`me_02`), `'biodegradable'` English leak in Indonesian `wc_03_id_q2`, and `"Ritme Ultradian"` -> `"Ritme Fokus"` (`growth_catalog.json` `disc_deep_recovery`).

### Hardened — Learning Flow Integrity & Automated Verification
- **Real Activity Gating (`MetricsCalculator.kt`, `CuyaCards.kt`)**:
  - Updated `computeSevenDayAdventure()` so `GrowthPillar.DO` steps require an actual logged `GrowthPillar.DO` record (`lesson.id in doDoneLessons`) instead of marking DO complete from `lesson.isCompleted` alone.
  - Updated `ThinkExerciseCard` to require either a selected option or a `>= 8`-character Feynman note before allowing completion.
- **Automated Tests (`CatalogIntelligenceTest.kt`, `MetricsCalculatorTest.kt`)**: Expanded suite to **73 passing JVM unit tests** (`73/73 PASS`) verifying all 18 preserved IDs, zero legacy broken URLs, transparent paywalled DOI labeling, ID/EN quiz option uniqueness & index parity, balanced `{0..3}` distribution, bilingual regression guards, and honest `DO` adventure completion gating.

## [1.0.0] — Native Android Release Candidate (Device Validation Pending)

### Added
- **Native Android Rewrite (Kotlin 2.2 + Jetpack Compose + Material 3)** replacing the earlier React/Vite web prototype.
- **Five-Pillar Everyday Growth Loop**: Discover, Think, Decide, Do, and Grow across **6 life areas** and **18 offline bilingual lessons** (`app/src/main/assets/lessons/`).
- **Interactive Lesson Experience**: Concepts with learning objectives, why-it-matters briefs, misconception watchouts, visual comparisons, comprehension quizzes + integrated Think Labs, Decision Lab scenarios with reasoning drivers, micro-experiments, and local reflection notes.
- **Challenge Hub**: 18 daily micro-experiments, 18 critical-thinking labs, and 18 decision simulations filterable by pillar.
- **Signature Features (in Progress Hub)**:
  - **CUYA Mind Map**: Lightweight interactive Compose `Canvas` radial map driven solely by real local exploration/completion data, with accessibility semantics.
  - **CUYA Personal Intelligence**: Transparent, non-judgmental local insights explaining *why* each insight appears (no fake stats or psychological diagnoses).
  - **CUYA Adventure (7 Steps)**: Optional, zero-shame 7-step progression linked to real lessons across the five pillars.
- **Automatic Hybrid Connectivity (`NetworkMonitor.kt`)**:
  - Real `ConnectivityManager.NetworkCallback` detection with states `OFFLINE`, `CHECKING`, `LIMITED` (unvalidated), and `CONNECTED` (validated internet).
  - Zero manual mode switches. Non-intrusive automatic status banner appears only when `OFFLINE` or `LIMITED`.
  - Uses only normal install-time `android.permission.ACCESS_NETWORK_STATE`.
- **Zero-Cost User-Mediated Google Ecosystem (`ConnectedServicesCard.kt`)**:
  - **Local / Google Drive Backup & Restore**: Versioned JSON (`schemaVersion = 1`) with integrity validation via Android Storage Access Framework (`CreateDocument` / `OpenDocument`).
  - **Google Calendar**: User-confirmed `ACTION_INSERT` intent for scheduling daily growth sessions.
  - **Google Sheets**: RFC-4180 CSV export via SAF ready for Sheets or Excel.
  - **Gmail**: User-confirmed `ACTION_SENDTO` (`mailto:`) progress summary draft composer.
  - **Google Maps**: `geo:0,0?q=...` URI + web fallback for nearby libraries and science museums (zero Maps SDK or location permission).
- **Data Integrity & Local Ownership**:
  - Atomic `DataStore.edit` updates in `CuyaPreferencesStore.kt` to prevent lost updates or duplicate completion rewards.
  - Local summary export (`Intent.ACTION_SEND`) with safe error handling.
  - User-controlled reset and delete-all confirmation dialogs.
- **Adaptive & Responsive UI**:
  - Bottom `NavigationBar` on compact widths (`< 600dp`), side `NavigationRail` + centered `880dp` max-width layout on medium/expanded screens.
  - Light, Dark, and System themes with bundled Outfit, Plus Jakarta Sans, and Lora typography.
  - Optimized hero/pillar JPEG assets (~590 KB total, down from ~5.2 MB) for 3 GB RAM comfort.
- **Automated Tests**: 71 JVM unit tests total (`MetricsCalculatorTest.kt` 12, `PersonalIntelligenceIntegrityTest.kt` 14, `HybridEcosystemTest.kt` 11, `DynamicContentAndKnowledgeTest.kt` 8, `CatalogIntelligenceTest.kt` 4, `ServiceDiagnosticsTest.kt` 3, `ConnectivityPresentationTest.kt` 8, `CuyaNavigationPersistenceTest.kt` 6, `HomePersonalizationTest.kt` 5).

### Expanded — Content Intelligence, Learning Depth & Everyday Value
- **Structured Pedagogical Schema & Catalog Expansion (`LearningModels.kt`, `lessons.json`)**:
  - Added backward-compatible `learningObjective`, `whyItMatters`, and `commonMisconception` fields to `LessonLocalization` and `LessonDetailModel`, preserving all existing DataStore IDs.
  - Enriched all 12 existing lessons in Indonesian and English and added **6 new verified bilingual topics** (balancing all 6 life areas at 3 lessons each = **18 total lessons**):
    - `di_03`: Recommendation Algorithms & The Attention Economy (UNESCO MIL + OpenStax Sociology 3e)
    - `td_03`: Probabilistic Thinking & Expected Value (OpenStax Introductory Statistics 2e)
    - `lp_03`: Non-Defensive Communication & Active Listening (OpenStax Organizational Behavior + Psychology 2e)
    - `me_03`: Unit Margins, Break-Even & Value Pricing (OpenStax Principles of Accounting Vol 2 + Entrepreneurship)
    - `st_03`: Systems Thinking, Feedback Loops & Bottlenecks (OpenStax Biology 2e + Donella Meadows)
    - `wc_03`: Circular Thinking, Hidden Costs & Conscious Consumption (OpenStax Principles of Economics 3e + UNEP)
- **Full Growth Catalog Parity & Translation Hygiene (`growth_catalog.json`, `CuyaCatalogRepository.kt`)**:
  - Expanded `comparisons`, `microExperiments`, `thinkExercises`, and `visualDiscoveries` from asymmetric `12/12/6/6` to full **`18/18/18/18`** parity in both Indonesian and English.
  - Realigned `wc_02` comparisons & micro-experiment to match *Public Policy Literacy: Incentives & Unintended Effects*, separated lifecycle reuse cleanly onto `wc_03`, fixed mixed-language visual cue metrics (`"1 Tab → 3 Sources"`, `"Dasar • Sampel • Sebab"`), and added `thinkExerciseForLesson()` and `visualDiscoveryForLesson()` helpers.
  - Replaced hardcoded `"12"` in `badgeCoreMasterDesc` with dynamic catalog wording in `ExperienceStrings.kt`.
- **Stage Differentiation & Configuration-Safe Practice (`LessonDetailScreen.kt`, `CuyaCards.kt`)**:
  - **LEARN (`DISCOVER`)**: Renders Learning Objective, Why It Matters, Common Misconception watchout, and practical DO experiment guidance directly inside the structured reading flow.
  - **QUIZ (`THINK`)**: Pairs comprehension questions with the topic's interactive `ThinkExerciseCard` synced directly to `GrowthPillar.THINK` progress tracking.
  - **DECISION_LAB (`DECIDE`) & REFLECT (`GROW`)**: Added path-impact header and a live topic-loop readiness snapshot (`Think Check • Decision Lab • Do Action`) prior to reflection completion.
  - Upgraded `MicroExperimentActionCard` (rendering `reflectionPrompt` + `rememberSaveable` draft) and `ThinkExerciseCard` (`rememberSaveable` selection/insight/Feynman draft) with `>= 48dp` interactive touch targets.
- **Catalog Quality Verification (`CatalogIntelligenceTest.kt`)**: Added 4 comprehensive unit tests verifying 6-area balance, bilingual parity, `https://` reference metadata, quiz bounds, Think/Experiment/Discovery coverage, translation hygiene, and domain recommendations across all 18 topics.

### Hardened — Navigation State Persistence & Configuration Change Reliability
- **Unified Saveable Navigation State (`CuyaNavigation.kt`, `CuyaApp.kt`)**:
  - Replaced volatile `remember` route state with unified `CuyaNavState` (`route`, `returnTab`, `learnCategoryId`, `challengeFocus`) backed by a Bundle-safe `listSaver` (`CuyaNavState.Saver`) storing only primitive `List<String>` entries.
  - Declared `rememberSaveable(stateSaver = CuyaNavState.Saver)` above the `!state.isLoaded` and `!state.preferences.onboardingCompleted` early returns in `CuyaApp` so saved route/returnTab state is registered and restored immediately without dropping state before DataStore emits on cold start or Activity/process recreation.
- **Screen-Level Configuration Change Persistence**:
  - **Lesson Detail (`LessonDetailScreen.kt`)**: Persisted `stage`, `quizSubmitted`, `reflectionDraft`, `reasoningNote`, expandable example cards, `selectedQuizAnswers` (via `QuizAnswersSaver`), and `reasoningTags` (via `StringListSaver`) with `rememberSaveable(lessonId)`; removed the redundant `LaunchedEffect(lessonId)` that overwrote unsaved drafts on Activity recreation.
  - **Onboarding (`OnboardingScreen.kt`)**: Persisted `step` and `nameInput` via `rememberSaveable` and added `BackHandler(enabled = step > 0)` so Android system Back steps backward consistently.
  - **Explore, Challenge, Bookmarks, Settings, Profile, Progress & Services**: Switched search queries (`searchQuery`, `OpenKnowledgeExplorerCard.query`/`selectedSource`), discovery `deckIndex`, `decisionFilter`, `selectedCategoryId`, `nameDraft`, `confirmClear`, and `showDiagnostics` to `rememberSaveable`.
- **Navigation Persistence Tests (`CuyaNavigationPersistenceTest.kt`)**: Added 6 JUnit 4 tests covering normal tab navigation, `CuyaNavState.Saver` round-trips for all route types, back navigation after chained sub-screens, malformed saved-state fallback, and `QuizAnswersSaver` / `StringListSaver` restoration.

### Hardened — Home Screen Visual QA, Responsive Validation & Interaction Integrity
- **Narrow Screen & Font-Scale Safety (`HomeSections.kt`)**:
  - Replaced rigid `Row` in `LessonLoopStepStrip` with `FlowRow` so the 4 localized stage indicators wrap cleanly at `320dp–360dp` and `fontScale = 1.3f` without clipping.
  - Added `Modifier.weight(1f, fill = false)` and `textAlign = TextAlign.End` to category metadata in `PrimaryFocusTopMeta` and `MergedDailySparkCard`, and expanded `PersonalInsight` card title `maxLines` from `1` to `2` to prevent cramped truncation.
  - Added `.heightIn(min = 48.dp)` touch targets across `home_next_step_card` and `home_insight_card`, plus an explicit `actionLabel` + arrow follow-up cue on clickable `PersonalInsight` cards.
  - Guarded `DiscoverySection` to omit its header when both daily spark and categories are empty (eliminating dead bottom space in Empty State).
- **Medium & Expanded Responsive Reflow (`HomeScreen.kt`)**:
  - Kept the Growth Loop quick-access grid in 2x2 layout across Medium (`600–719dp`) and Expanded columns so `NavigationRail` (`80dp`) doesn't compress 4 horizontal tiles into unreadable labels.
  - Rebalanced Expanded (`>= 720dp`) 2-column geometry: `SecondaryJourneySection` (`1.05f`) + `TertiaryGrowthSection` (`0.95f`) sit side-by-side above a 2-column `DiscoverySection` (`MergedDailySparkCard` left `1.05f`, Life Areas drawer right `0.95f`), eliminating the ~280dp column height void.
  - Hoisted Quick Reflection (`reflectExpanded`, `quickReflection`, `savedTopicTitle`) and Discovery (`moreExpanded`, `sparkRevealed`) state to `HomeScreenContent` with `rememberSaveable` (clearing `savedTopicTitle` on primary lesson change) so drafts and disclosures survive breakpoint switches and rotation.
- **Previews & Tests (`HomeScreenPreviews.kt`, `HomePersonalizationTest.kt`)**: Added 6th preview (`Narrow 320dp • Large Font Scale`) and unit test `insightSufficiencyAndNonDuplicationAcrossStates` verifying `INSUFFICIENT`/`LOW`/`GOOD` states and primary-vs-tertiary non-duplication.

### Redesigned — Home Experience & Information Architecture
- **4-Tier Personal Growth Command Center (`HomeScreen.kt`, `HomeSections.kt`)**:
  - **PRIMARY (`PrimaryFocusCard`)**: Single clear daily focus driven directly by `pickRecommendedLessons()` (respecting `focusCategoryIds` and prioritizing started-but-uncompleted topics), displaying a concise reason, 4-stage lesson loop progress strip, and one high-contrast CTA button.
  - **SECONDARY (`SecondaryJourneySection`)**: Eliminated competing Hero/Continue/Decision cards by combining a single non-conflicting next/cross-area step (`resolveHomeNextStep()` via `pickRecommendedLessons()` + `computeNextLoopTopics()`) with a compact 4-pillar Growth Loop quick-access grid (`Discover`, `Think`, `Decide` via `pickDecisionLabSpotlight()`, `Do`).
  - **TERTIARY (`TertiaryGrowthSection`)**: Consolidated Streak, completed topics, unlocked badges, non-conflicting `PersonalInsight` (with honest `Data belum cukup` / `Data awal` / `Data cukup` sufficiency indicator), and progressive-disclosure Quick Reflection bound explicitly to the primary topic.
  - **DISCOVERY (`DiscoverySection`)**: Merged Visual Discovery & Daily Insight into a single `MergedDailySparkCard` with expandable practical takeaway, paired with a collapsed-by-default **Life Areas & Milestones** progressive-disclosure drawer.
- **Adaptive & Responsive Home Layout**: Uses `BoxWithConstraints` (`Compact < 600dp`, `Medium 600–719dp`, `Expanded/Tablet >= 720dp`) to reflow Primary internally and switch Secondary/Tertiary/Discovery into a balanced 2-column command-center layout on wider windows and tablets while preserving Light, Dark, and System themes.
- **Compose Previews (`HomeScreenPreviews.kt`)**: Added 6 previews covering compact Light/Dark, medium foldable, 2-column tablet/landscape, empty state, narrow `320dp` large font scale, new user (`INSUFFICIENT` insight data), active in-progress user, and all-completed review mode.

### Improved — Product Experience Depth & Unified Recommendations
- **Unified Recommendation Engine (`pickRecommendedLessons`, `pickDecisionLabSpotlight`)**: Consolidated previously fragmented recommendation logic across `HomeScreen` and `LearnScreen` into pure domain helpers in `MetricsCalculator.kt`, prioritizing started-but-uncompleted topics (with direct smart `targetStage`), then user `focusCategoryIds`, and never flagging completed topics as unfinished.
- **Transparent Recommendation & Reflection Context**:
  - `HomeScreen` **Continue Journey** and `LearnScreen` **Recommended** now display explicit bilingual reasons for why each topic is suggested.
  - `HomeScreen` **Quick Reflection** now shows the exact linked topic name before saving (instead of silently binding to the active mission or continue lesson).
  - `LessonDetailScreen` **Continue Your Growth Loop** cards now label whether each suggestion is cross-area unfinished, follow-up unfinished, or cross-area review.
- **Targeted Tests**: Added 3 focused tests in `PersonalIntelligenceIntegrityTest.kt` (now **14/14 PASS**).

### Added — Product Transformation: Closed CUYA Growth Loop
- **Cross-Disciplinary Next-Topic Engine (`computeNextLoopTopics`)**: Added pure selector in `MetricsCalculator.kt` that excludes the current lesson and prioritizes uncompleted topics from *different* Life Areas before falling back to same-area or completed lessons.
- **Growth Loop Continuation in `LessonDetailScreen`**: Inside `LessonStage.REFLECT` (`GROW`), added a **Lanjutkan Siklus Bertumbuh / Continue Your Growth Loop** card linking directly to **Think Practice / Do Experiment** and up to 2 cross-disciplinary next topics via `CuyaApp` navigation callbacks (`onOpenLesson`, `onOpenChallenge`), eliminating the dead end back to Home.
- **Growth Loop Unit Tests**: Added 3 focused JVM tests in `PersonalIntelligenceIntegrityTest.kt` covering cross-disciplinary prioritization, fallback order, and boundary cases (empty list, single lesson, `limit <= 0`).

### Fixed — Metric Validation, Data Integrity & Release Reliability
- **Fixed Mixed-Unit `GROW` Pillar Formula**: Replaced `(reflections + activeDays) / (totalLessons + 7)` with apples-to-apples `reflectionsCount / totalLessons` inside pure `computePillarProgressStats()` so numerator and denominator share the exact same unit. Active days remain reported separately in the habit/streak metric.
- **Prevented Action-Log Double Counting**: Deduplicated `DO` and `THINK` logs by `actionId` in both `computePillarProgressStats()` and `ProgressScreen`, with safe zero-denominator handling and `0..100%` clamping.
- **Timezone & DST-Safe `localDayKey()`**: Updated `localDayKey()` to add the local timezone offset before `Math.floorDiv(..., DAY_MS)` so consecutive local dates always differ by exactly 1 across DST transitions and negative epochs.
- **Backup Size Guard**: Added `MAX_BACKUP_SIZE_BYTES = 5 MB` check in `decodeAndValidateBackup()` to protect low-RAM devices against oversized JSON payloads.

### Enhanced — Personal Intelligence & Growth Engine
- **6-Field Transparent Insights**: Enriched `PersonalInsight` with `timeframeLabel`, `dataSufficiency` (`INSUFFICIENT` / `LOW` / `GOOD`), `actionLabel`, and `targetLessonId`. Relabeled UI honestly as **Analisis Aktivitas & Insight / Personal Insights** (rule-based local analysis, not generative AI).
- **Period Comparison & Incomplete-Activity Detection**: Added `computePeriodComparison()` (deduplicated active calendar days in last 7d vs previous 7d) and unfinished-started topic detection with direct 1-tap navigation to finish the topic.

### Improved — Google Ecosystem Integration & Privacy-First UX
- **Calendar Review Confirmation**: Added `computeCalendarEventWindow()` and a review `ConfirmDialog` in `ConnectedServicesCard` displaying title, date, start–end time, and notes before opening the Calendar app via `ACTION_INSERT`.
- **Honest External Action Notices**: Clarified explicitly that CSV files are saved locally via SAF (not uploaded to Google Sheets), email drafts merely open the composer (not sent yet), and Calendar merely opens for user confirmation.
- **CSV Export Hardening**: Added spreadsheet formula neutralization (`=`, `+`, `@`), UTC ISO-8601 `Exported At (UTC)` column, and explicit `Charsets.UTF_8` SAF read/write streams.
- **Backup & Maps Hardening**: Added negative timestamp and non-finite `readerFontScale` validation in `decodeAndValidateBackup()`, and pure-Kotlin `buildMapsGeoUriString()` / `buildMapsWebUrl()` helpers with blank-query protection.

### Fixed — Core Experience & Feature Integrity
- **Enforced `onlineExplorerEnabled` Opt-In Toggle**: Wired `prefs.onlineExplorerEnabled` from `LearnScreen` into `OpenKnowledgeExplorerCard` so turning off Open Knowledge HTTPS access in Settings genuinely blocks live network requests while still serving local cached results.
- **Atomic `clearAllPrivateData()`**: Switched `CuyaViewModel.clearAllPrivateData()` from `savePreferences(snapshot.copy(...))` to atomic `store.updatePreferences { it.copy(growthActionLogs = emptyList()) }` to prevent overwriting concurrent preference changes.
- **Reduced Redundant DataStore Writes**: Guarded `CuyaPreferencesStore.updatePreferences()` with `if (next != current)` to match `updateActivity()`.

### Refined — Invisible Connectivity & Calm Home Experience
- **Removed Permanent Connectivity UI**: Removed the status pill from `HomeScreen`, the global `OFFLINE`/`LIMITED` banner in `CuyaApp`, the permanent online/offline subtitle in `OpenKnowledgeExplorerCard`, and the header status badge in `ConnectedServicesCard`.
- **Smart Contextual Connectivity**: Added `resolveContextualActionError()` and `SyncOperationState` / `shouldShowSyncIndicator()` in `ConnectivityPresentation.kt`. Internet-dependent searches in `OpenKnowledgeExplorerCard` now show concise bilingual contextual errors with a **Retry / Coba lagi** action while preserving user input.
- **Collapsible Technical Diagnostics**: `ConnectedServicesCard` keeps full `NetworkMonitor` + HTTPS diagnostic capabilities tucked behind a collapsed-by-default **Diagnostics / Diagnostik** toggle in Settings.
- **Calm Product Copy**: Replaced decorative technical labels (`offlineBadgeTitle`, `settingsAppVersionLabel`) with clean user-facing language (`"Privat & Selalu Siap"` / `"Private & Always Ready"`, `"v1.0.0 • Rp0"`).
- **Fixed Home Connectivity Desynchronization**: Earlier hardcoded `offlineBadgeTitle` (`"Mode Offline Aktif"`) defect resolved and superseded by the invisible-connectivity architecture.


### Deferred / Not Yet Implemented
- **Direct Google Account OAuth Sync** (direct Drive/Sheets/Calendar API calls): Deferred to avoid unconfigured OAuth secrets, verification burdens, or billing risks.
- **Optional Online Content Pack Downloads**: Deferred until a reliable zero-cost public source is established.
- **Physical Device / 6-Viewport / Live Emulator Verification**: Pending (no emulator/ADB available in the cloud build environment).
