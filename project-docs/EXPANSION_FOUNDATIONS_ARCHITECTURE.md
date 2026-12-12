# CUYA DAILY — Expansion Foundations Architecture (`v1.1.0-foundations` → Live in `v1.2.0-wave1`)

> **Wave 1 Integration Note**: All 10 foundations documented below are now wired into active UI workflows, persistence, and verification across 38 modules in `v1.2.0-wave1`. See `project-docs/EXPANSION_WAVE1_ARCHITECTURE.md` and `project-docs/REMOTE_UPDATE_AND_PUBLISHING.md`.

## 1. Architectural Decisions & Dependency Boundaries (Foundation 1)
To enable continuous feature growth without destabilizing CUYA DAILY's offline-first core or introducing premature multi-module Gradle build overhead, dependencies inside `com.example` follow an acyclic layered policy enforced by `ModuleDependencyPolicy` (`com.example.core.architecture.ModuleArchitecture.kt`):

- `CORE_CONTRACTS` (`com.example.model`, `com.example.core.contracts`, `com.example.core.architecture`) -> zero upstream dependencies.
- `DOMAIN` (`com.example.domain`) -> `CORE_CONTRACTS`.
- `DATA_PERSISTENCE` (`com.example.data`) -> `CORE_CONTRACTS`, `DOMAIN`.
- `CONTENT_KNOWLEDGE` (`com.example.knowledge`, `com.example.updates`) -> `CORE_CONTRACTS`, `DOMAIN`.
- `INTELLIGENCE` (`com.example.intelligence`) -> `CORE_CONTRACTS`, `DOMAIN`, `CONTENT_KNOWLEDGE`.
- `INTEGRATIONS` (`com.example.integrations`, `com.example.identity`) -> `CORE_CONTRACTS`, `DOMAIN`, `DATA_PERSISTENCE`.
- `RUNTIME_INFRA` (`com.example.connectivity`, `com.example.runtime`) -> `CORE_CONTRACTS`, `DOMAIN`, `DATA_PERSISTENCE`, `CONTENT_KNOWLEDGE`, `INTELLIGENCE`, `INTEGRATIONS`.
- `OPTIONAL_EXPANSION` (`com.example.simulation`, `com.example.skills`, `com.example.projects`) -> `CORE_CONTRACTS`, `DOMAIN`, `CONTENT_KNOWLEDGE`, `INTELLIGENCE`, `RUNTIME_INFRA`.
- `UI_PRESENTATION` (`com.example.ui`, `com.example.i18n`) -> composes all lower layers.

`ExpansionModuleRegistry` registers modules declaratively with `minAppVersionCode`, network/consent requirements, and offline fallback flags. Gradle subproject extraction can later split `OPTIONAL_EXPANSION` or `CORE_CONTRACTS` cleanly because dependency direction is already acyclic.

## 2. Shared Intelligence Core & Provider-Agnostic AI (Foundation 2)
- `CuyaIntelligenceProvider`, `IntelligenceRouter`, `IntelligenceContextAssembler`, and `LocalRuleBasedIntelligenceProvider` (`com.example.intelligence`).
- Deterministic rule-based outputs explicitly tag `isGenerativeAi = false` and `EpistemicStatus.PRACTICAL_GUIDANCE`, never claiming generative AI status.
- `IntelligenceProviderCatalog` separates:
  - `cuya_local_rules` (`READY`, Rp0, offline),
  - `on_device_slm` (`UNSUPPORTED_IN_BUILD`, local inference hook for future Android AICore/LiteRT),
  - `gemini_official` (`REQUIRES_SEPARATE_AUTHORIZATION` — official API/user authorization, NOT implied by Google consumer sign-in),
  - `external_official_provider` (`REQUIRES_SEPARATE_AUTHORIZATION`).
- Requests run through `UserApprovedProfileContext.sanitized()` and `ProvenanceValidator` so unapproved notes and non-HTTPS sources are stripped prior to provider dispatch.

## 3. Versioned Contracts & Evidence Provenance (Foundations 3–4)
- `VersionedContract`, `PersistenceClass` (`PERSISTENT_USER_DATA`, `TRANSIENT_SESSION_STATE`, `CACHED_DERIVED_DATA`), `DomainEventEnvelope`, `FeatureConfigEntry`, and `ContractSchemaRegistry` (`com.example.core.contracts`).
- `EvidenceRecord` & `ProvenanceValidator` track source, author/publisher, retrieval & verification timestamps, `EvidenceType`, `EpistemicStatus` (`FACT`, `INTERPRETATION`, `ASSUMPTION`, `AI_SYNTHESIS`, `PRACTICAL_GUIDANCE`), license, attribution, and limitations, plus `LearningReference.toEvidenceRecord()` adapter for existing catalog lessons.

## 4. Privacy, Consent Ledger, OAuth & Migration Safety (Foundation 5)
- `ConsentLedger` records explicit opt-in grants and revocations per `ConsentScope`.
- `GoogleOAuthBoundarySpec` prevents assuming Google OAuth unlocks Gemini API quota or consumer AI subscriptions, and forbids raw password prompts.
- `SecureTokenVault` defines the Keystore-backed token storage contract (`CUYA_KEYSTORE_ALIAS = "cuya_daily_oauth_vault_v1"`), accompanied by `InMemoryTokenVault` for runtime/JVM tests.
- `AccountPrivacyCoordinator` evaluates data-preserving `AccountMigrationPlan`s (`LOCAL_ONLY_NO_ACCOUNT` <-> `GOOGLE_OAUTH_USER_CONTROLLED`) and `MultiDeviceSyncDescriptor` (honestly reporting `SYNC_BACKEND_NOT_CONFIGURED` while no cloud backend exists).

## 5. Adaptive Content & Zero-APK Evolution (Foundation 6)
- `AdaptiveUpdateCoordinator`, `LocalPackStore`, `AdaptiveManifest`, `UpdateEndpointConfig`, `UpdateStorageQuotaPolicy`, and `UpdateCapabilityBoundary` (`com.example.updates`).
- Defaults to `UpdateEndpointConfig(isConfigured = false)` at Rp0, returning `ENDPOINT_NOT_CONFIGURED` cleanly without faking network updates.
- Supports HTTPS-only manifests, `minAppVersionCode..maxAppVersionCode` checks, SHA-256 checksum verification, `.part` interrupted-download resumption, atomic `.tmp` installs, `previousVersion` rollback (`rollbackPack`), strict `25 MB` default cache quota, metered-network deferral, and rejection of executable extensions (`.dex`, `.apk`, `.so`, `.jar`, `.sh`, `.js`, `.exe`, `.bat`, `.ps1`, `.vbs`).

## 6. Simulation, Skill & Project Expansion Engines (Foundations 7–9)
- **Foundation 7 (`GeneralizedSimulationEngine`)**: Multi-domain branching scenarios (`FINANCIAL`, `BUSINESS`, `CAREER`, `NEGOTIATION`, `CONFLICT_RESOLUTION`, `CRISIS_EDUCATION`, `SCIENTIFIC_EXPERIMENT`, `SYSTEMS_THINKING`, `STRATEGIC_FORESIGHT`), deterministic variable deltas, constraint checks, assumptions, and non-advisory disclosures.
- **Foundation 8 (`SkillAssessmentEvaluator`)**: Enforces `NOT_EXPOSED -> EXPOSURE -> PARTICIPATION -> PRACTICE -> DEMONSTRATED_COMPETENCE -> MASTERY` strictly from verifiable evidence (`CONTENT_OPENED` and `SELF_ASSESSMENT` alone cannot advance beyond `EXPOSURE`).
- **Foundation 9 (`ProjectActionEngine`)**: Goal/Project/Milestone/Task dependency graph with cycle detection, progress calculation, and `ExternalActionApprovalState` requiring explicit user confirmation before external intents.

## 7. Adaptive Runtime Reliability & Compatibility (Foundation 10)
- `ResourceBudgetPolicy`: Tuned for ~3 GB RAM devices (`25 MB` cap, max 2 concurrent background tasks, battery/power-save/metered guards).
- `ConflictResolutionEngine`: Merges `StoredActivityData` deterministically without downgrading completed topics or losing quiz high scores, reflections, or bookmarks.
- `LocalPerformanceMonitor`: Zero-PII circular latency buffer (`maxSamples = 100`) wired into `CuyaViewModel` catalog preloading.
- `ProgressiveFeatureGate` & `SchemaMigrationCoordinator`: Explainable capability gating and forward schema migration chains (`DataStore schemaVersion = 1` preserved intact).
