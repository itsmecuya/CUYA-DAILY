# CUYA DAILY — Expansion Wave 1 Architecture (`v1.2.1`)

## 1. Overview & Preservation Guarantees
**Expansion Wave 1** operationalizes all ten architectural foundations from `v1.1.0-foundations` across **38 registered expansion studios and cross-module capabilities** inside the existing native Android codebase (`com.aistudio.cuyadaily.qxrptk`, `minSdk 24`, `targetSdk 36`, **Rp0 operating cost**, zero tracking, offline-first).

- **Backward Compatibility Preserved**:
  - `applicationId = "com.aistudio.cuyadaily.qxrptk"`, `namespace = "com.example"`, and signing configurations remain untouched.
  - Jetpack DataStore (`cuya_daily_store`) retains `schemaVersion = 1` with purely additive defaulted fields on `UserPreferences` (`consentGrants`, `consentUpdatedAtMs`, `updateEndpointUrl`, `allowMeteredUpdates`, `updateFrequencyMode`, `accessibleCalmMode`, `highContrastBoost`, `readingGuidedFocus`, `disabledModuleIds`) and `StoredActivityData` (`skillSelfRatings`, `storedProjects`, `storedSimulations`, `vaultNotes`, `calibrationEntries`, `groupSessions`, `creatorDrafts`, `benchmarkSnapshots`, `domainEvents`).
  - Existing SAF JSON backups and exports (`GoogleEcosystemHelpers.kt`) seamlessly upgrade, validate URLs, and sanitize all Wave 1 records (`sanitizeBackupEnvelope()`).

---

## 2. All 38 Connected Expansion Capabilities (`ExpansionCatalog.kt`, `ExpansionLabId`)
All 38 studios (`#01`–`#38`) are registered in `ExpansionModuleRegistry` (`com.example.core.architecture.ModuleArchitecture`), cataloged bilingually (ID/EN) in `ExpansionCatalog.kt`, persisted across routes via Bundle-safe `RouteState.ExpansionHub` & `RouteState.ExpansionLab` (`CuyaNavigation.kt`) with `disabledModuleIds` pause gating, and surfaced from `HomeScreen`, `ChallengeScreen`, `ProgressScreen`, `ProfileScreen`, and `SettingsScreen`.

### A. Intelligence, Case & Governance Studios (`ExpansionIntelligenceScreens.kt`)
- **#01 CUYA Expert Council (`EXPERT_COUNCIL`)**: Five deterministic local analytical lenses (1. First Principles, 2. Systems & Second-Order, 3. Behavioral & Bias Audit, 4. Empirical Evidence, 5. Execution & Reversibility) explicitly labeled as non-impersonating analytical frameworks (`nonImpersonationDisclosure`) with grounded lesson/case citations.
- **#03 CUYA Personal Mentor (`PERSONAL_MENTOR`)**: Offline goal/obstacle coach grounded strictly in local progress & `IntelligenceRouter` (`isGenerativeAi = false` unless separate external authorization is explicitly configured).
- **#04 CUYA Knowledge Universe (`KNOWLEDGE_UNIVERSE`)**: Multi-scale cross-domain map across all 21 topics, 6 life areas, and 35 validated conceptual bridges.
- **#05 Real-World Case Library (`REAL_WORLD_CASE_LIBRARY`)**: Bilingually curated decision case briefs grounded in open verified evidence with explicit facts/assumptions/uncertainty separation and project/Vault actions.
- **#06 CUYA Debate Arena (`DEBATE_ARENA`)**: Two-sided thesis, steelman counter-argument, fallacy spotlighting, and localized Vault saving.
- **#08 CUYA World Intelligence (`WORLD_INTELLIGENCE`)**: Curated global & Indonesia-relevant macro briefs (digital verification, monetary resilience, ecological transition) with source/license metadata.
- **#33 Multi-Perspective Reasoning (`MULTI_PERSPECTIVE_REASONING`)**: Synthesizes Council lenses, steelman counter-position, pre-mortem failure mode, and evidence provenance into optional Vault notes.

### B. Simulation, Financial & Decision Studios (`ExpansionSimulationDecisionScreens.kt`)
- **#02 CUYA Life Simulator (`LIFE_SIMULATOR`)**, **#17 Crisis & Resilience Simulator (`CRISIS_RESILIENCE_SIMULATOR`)**, **#21 Scientific Method & Experiment Lab (`SCIENTIFIC_METHOD_EXPERIMENT_LAB`)**, **#26 Systems Thinking & Foresight (`SYSTEMS_THINKING_FORESIGHT`)**: Live UI wiring across all **9 domains** of `GeneralizedSimulationEngine` (`FINANCIAL`, `BUSINESS`, `CAREER`, `NEGOTIATION`, `CONFLICT_RESOLUTION`, `CRISIS_EDUCATION`, `SCIENTIFIC_EXPERIMENT`, `SYSTEMS_THINKING`, `STRATEGIC_FORESIGHT`) with branching decisions, bounded constraint evaluation, persisted reflections, and non-advisory disclosures.
- **#09 CUYA Decision Intelligence (`DECISION_INTELLIGENCE`)**: Weighted criteria matrix (`Option A` vs `Option B`), reversibility tag, and pre-mortem prompt.
- **#16 Communication & Negotiation Lab (`COMMUNICATION_NEGOTIATION_LAB`)**: Negotiation goal, BATNA preparation, NVC framing, and localized Vault export.
- **#22 CUYA Financial Intelligence (`FINANCIAL_INTELLIGENCE`)**: Educational emergency runway, savings rate, debt load, and 5-year compound projector (`evaluateFinancialModel`).
- **#38 Decision Calibration Journal (`DECISION_CALIBRATION_JOURNAL`)**: Dedicated epistemic calibration engine (`DecisionCalibrationEngine.kt`):
  - Users log predictions with bounded confidence (`1%..99%`), rationale, domain, and horizon (`7d / 30d / 90d`).
  - Outcomes resolve as `OCCURRED`, `DID_NOT_OCCUR`, or `AMBIGUOUS_SKIPPED`.
  - Computes exact **Brier Score** (`(confidenceProb - outcome)^2`), calibration buckets (`1–39%`, `40–59%`, `60–79%`, `80–99%`), **Overconfidence / Underconfidence Bias Index** (`meanConfidence - observedFrequency`), domain breakdown, and honest sample-size checks (`<3` resolved entries flagged `INSUFFICIENT_DATA`; `<5` flagged with explicit small-sample warning).

### C. Skills, Projects & Behavioral Studios (`ExpansionSkillsProjectsScreens.kt`)
- **#07 CUYA Skill Forge (`SKILL_FORGE`)** & **#30 Benchmark & Self-Assessment (`BENCHMARK_SELF_ASSESSMENT`)**: Live `SkillAssessmentEvaluator` UI enforcing anti-inflation progression (`NOT_EXPOSED` -> `EXPOSURE` -> `PARTICIPATION` -> `PRACTICE` -> `DEMONSTRATED_COMPETENCE` -> `MASTERY`) where passive self-rating alone never unlocks demonstrated competence; Lab `#30` adds calibration-gap alignment vs overestimation diagnostics.
- **#13 Research & Fact-Checking Lab (`RESEARCH_FACT_CHECK`)**: Provenance evaluator separating Facts, Assumptions, and Practical Guidance plus bounded Open Knowledge lookup when online and consented.
- **#14 Project & Execution Studio (`PROJECT_EXECUTION_STUDIO`)**: Goal/milestone/task workspace backed by `ProjectActionEngine` DAG cycle checks, `BLOCKED -> TODO` unblocking that clears `obstacleNote`, and explicit `ExternalActionApprovalState` confirmation gates.
- **#23 Career & Future Skills Navigator (`CAREER_FUTURE_SKILLS`)**, **#24 Language & Cultural Intelligence (`LANGUAGE_CULTURAL_INTELLIGENCE`)**, **#25 Media Literacy & Deepfake Triage (`MEDIA_LITERACY_DEEPFAKE_VERIFICATION`)**: Curated checklists and framing guides (`Media Literacy` explicitly discloses it is a verification checklist, not an automated detector).

### D. Personal, Creation & Cross-Module Studios (`ExpansionPersonalCreationScreens.kt`)
- **#10 CUYA Creative Studio (`CREATIVE_STUDIO`)**: Structured SCAMPER & analogy synthesis studio saving directly into `Personal Knowledge Vault`.
- **#11 Personal Life Dashboard (`PERSONAL_LIFE_DASHBOARD`)** & **#12 Adaptive Experience Engine (`ADAPTIVE_EXPERIENCE_ENGINE`)**: Unified mastery, practical follow-through, calibration, and cognitive-load pacing controls.
- **#15 Personal Knowledge Vault (`PERSONAL_KNOWLEDGE_VAULT`)**: Searchable local Zettelkasten note vault (`vaultNotes`) stored in DataStore and exportable via SAF.
- **#27 CUYA Life Architect (`LIFE_ARCHITECT`)**: Converts validated 90-day core values + horizon goals into persisted projects.
- **#28 Offline Knowledge Library (`OFFLINE_KNOWLEDGE_LIBRARY`)**: Fast 100% offline cross-domain glossary & study reference handbook.
- **#29 Family & Group Learning Circles (`FAMILY_GROUP_LEARNING`)**: Offline discussion-circle planner (`groupSessions`) with per-session participant selection, share-consent status gating, and zero fake cloud sync.
- **#32 Creator & Static Pack Studio (`KNOWLEDGE_CREATOR_PUBLISHING_STUDIO`)**: Authors bilingual `CreatorPackDraft` entries with domain selector, HTTPS source validation, real `LessonRecord` serialization into `PublishedAdaptivePackBundle`, JSON preview toggle, byte count, and deterministic SHA-256 digest calculation.
- **#34 Long-Term Personal Intelligence (`LONG_TERM_PERSONAL_INTELLIGENCE`)**: Longitudinal synthesizer strictly requiring `>= 5` verified evidence points before claiming multi-week patterns.
- **#35 Real-World Opportunity Radar (`REAL_WORLD_OPPORTUNITY_RADAR`)**: Ranks practice tracks against user focus domains and verified skills.
- **#36 Knowledge-to-Action Bridge (`KNOWLEDGE_TO_ACTION_AUTOMATION`)**: Surfaces actionable proposals requiring explicit user confirmation before creating a project (`requiresExplicitUserConfirmation = true`).
- **#37 Intelligence Benchmark Over Time (`INTELLIGENCE_BENCHMARK_OVER_TIME`)**: Persists dated snapshots (`benchmarkSnapshots`) of completed topics, retention accuracy, action follow-through, and Brier scores.

### E. Governance, Accessibility & Archive Studios (`ExpansionGovernanceScreens.kt`)
- **#18 Accessibility & Inclusive Learning (`ACCESSIBILITY_INCLUSIVE_LEARNING`)**: Live **Calm Mode (`accessibleCalmMode`)**, **High Contrast Boost (`highContrastBoost`)** (integrated across `ColorScheme` and `CuyaExtraColors`), **Guided Reading Focus (`readingGuidedFocus`)** (integrated into `LessonDetailScreen.kt` Stage LEARN), and dynamic `readerFontScale` (`0.85x..1.40x`).
- **#19 Trust, Consent & AI Governance (`TRUST_AI_GOVERNANCE`)**: Granular `ConsentLedger` scope toggles (`OPEN_KNOWLEDGE_NETWORK` synchronized bidirectionally with `onlineExplorerEnabled`), `GoogleOAuthBoundarySpec`, and honest AI provider boundary inspection.
- **#20 Modular Ecosystem & Performance (`MODULAR_ECOSYSTEM`)**: Live `ExpansionModuleRegistry` pause/resume controls (`disabledModuleIds`), `LocalPerformanceMonitor`, and 3 GB RAM budget telemetry.
- **#31 Data Ownership, Archive & Updates (`DATA_OWNERSHIP_ARCHIVE`)**: Remote update staging (`AdaptiveUpdateCoordinator`), rollback control, and direct link to full SAF JSON backup / CSV export.
  - *Honest Architectural Note*: Downloaded `PublishedAdaptivePackBundle` files are verified, stored, and readable via `LocalPackStore.readActivePackBundles()`, while dynamic runtime injection of downloaded packs into `CuyaCatalogRepository` / `RealWorldCaseLibraryLab` remains deferred beyond `v1.2.1`.

---

## 3. Security, Privacy & Signed Update Architecture
- **Signed Zero-APK Remote Updates (`AdaptiveUpdateEngine.kt`, `REMOTE_UPDATE_AND_PUBLISHING.md`)**:
  - `HttpsRemoteManifestTransport`: Public HTTPS-only (`isValidSafeHttpsUrl()` blocks `http://`, `userInfo`, `localhost`/`.local`/`.internal`/single-label hosts, literal IPv6, and private/loopback/link-local/CGNAT IPv4 ranges), validated redirects (`maxRedirects = 3`), `8s` connect / `10s` read timeout, bounded `1 MB` manifest / `5 MB` pack / `25 MB` quota, HTTP `Range` resumption, and `CancellationException`-safe transient retries.
  - `ManifestSignatureVerifier`: Fail-closed `ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE` in `CuyaViewModel` using `ECDSA_P256_SHA256` (`SHA256withECDSA`) over canonical manifest payloads (`TrustedKeyRing` supports multiple X.509 public keys, `validFromIso`, and `revoked` key rotation, and fails cleanly when empty). **Zero private keys exist in the APK.**
  - `LocalPackStore`: Persistent `lastVerifiedManifestVersion` rollback guard, pre-swap `parseAndValidatePackBundle()` + `packId`/`version` identity validation, atomic `.tmp` installs, `previousSha256Hex`-verified `previousVersion` rollback (`rollbackPack`), automatic `.part` cleanup on failed commits, and executable blocklist rejecting `.dex`, `.apk`, `.so`, `.jar`, `.sh`, `.js`, `.exe`, `.bat`, `.cmd`, `.ps1`, and `.vbs`.
- **OAuth & Cloud Sync Honesty**:
  - Google OAuth (`OAUTH_CLIENT_NOT_CONFIGURED_IN_BUILD`), Firebase, Gemini API (`REQUIRES_SEPARATE_AUTHORIZATION`), and cloud sync (`SYNC_BACKEND_NOT_CONFIGURED`) are never faked and remain cleanly isolated behind explicit boundary specs.

---

## 4. Performance & Low-RAM (3 GB) Discipline
- `CuyaCatalogRepository.preloadAll()` runs on `Dispatchers.IO` with lazy O(1) lookup maps; analytics & cross-module intelligence pipelines run on `Dispatchers.Default`.
- Expansion state flows are memoized in `CuyaViewModel` and rendered cleanly using scrollable layouts and adaptive `BoxWithConstraints` (`<600dp` compact, `>=600dp` `NavigationRail`, `>=720dp` wide cards), avoiding heavy bitmaps or background polling.

---

## 5. Automated Verification Baseline (`v1.2.1`)
- **`compile_applet` (Debug compile + Compose previews)**: **PASS** (`0` Kotlin compiler warnings).
- **`./gradlew :app:testDebugUnitTest --rerun-tasks --console=plain`**: **PASS — `153/153` JVM unit tests across `19` suites (`0` failed, `0` skipped)**, adding `v1.2.1` adversarial security & studio logic coverage in `AdaptiveUpdateEngineTest` (`10`), `ExpansionWave1DomainTest` (`10`), and `HybridEcosystemTest` (`18`).
- **Deferred (Pending Local Device / Release Run)**: `./gradlew :app:assembleRelease`, live Android emulator/device rendering (`adb` unavailable in container), 3 GB RAM profiling, and live HTTPS CDN deployment (`UpdateEndpointConfig` intentionally defaults to `isConfigured = false` at Rp0 with empty `TrustedKeyRing`).
