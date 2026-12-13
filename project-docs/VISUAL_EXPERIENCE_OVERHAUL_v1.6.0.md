# CUYA DAILY — Visual Experience Overhaul (`v1.6.0`)

## 1. Visual Experience Audit Summary
Prior to `v1.6.0`, CUYA DAILY's dense reading blocks, flat multi-paragraph cards, and sparse visual anchors made core discovery feel like a static article reader rather than an interactive **Everyday Growth Platform** (*Discover. Think. Do. Grow.*).

Key issues addressed:
- **Dense text walls in `LessonDetailScreen`**: Long concept paragraphs forced heavy reading before engagement.
- **Weak visual hierarchy on discovery surfaces (`HomeScreen`, `LearnScreen`, `CuyaCards`)**: Domain themes lacked distinctive custom diagrams and instant completion/mastery indicators.
- **Action vs. reflection blind spots (`ChallengeScreen`, `ProgressScreen`)**: Users had numeric counts without proportional visual balance strips (`Think vs. Do`, `Completed vs. Retained`).
- **All 38 Expansion Studios lacked visual blueprints**: Studios `#01`–`#38` displayed form controls and prose immediately without studio workflow schematics or KPI snapshots.

## 2. Visual-First Architecture (`VisualAssetArchitecture.kt`, `VisualDesignSystem.kt`, `ExpansionStudioVisuals.kt`)
- **6 Domain Visual Archetypes (`VisualDiagramArchetype`)**:
  - `SHIELD_SIGNAL` (`digital_intelligence`)
  - `DECISION_TREE` (`thinking_decision_making`)
  - `COMPASS_LOOP` (`life_personal_development`)
  - `CASHFLOW_CURVE` (`money_entrepreneurship`)
  - `ORBIT_HYPOTHESIS` (`science_technology`)
  - `ECOSYSTEM_NODES` (`world_civics_environment`)
- **Zero-Overhead Compose Canvas Primitives**:
  - `TopicConceptDiagram`: Domain-specific schematic graphic paired with dynamic section node pills (`resolveDiagramNodesForLesson`). Honors `readingGuidedFocus` by collapsing decorative graphics cleanly when guided focus mode is active.
  - `DomainMotifBadge`: Compact geometric vector motif embedded on domain tiles, Home focus cards, Daily Spark cards, Challenge Decision Labs, Knowledge previews, and the 38-Studio Hub.
  - `VisualSummaryCard`, `InfographicCard`, `StorytellingCard` (Misconception vs. Objective comparison), `ComparisonVisualCard` (animated ratio bars respecting `rememberPrefersReducedMotion(accessibleCalmMode)`), and `InteractiveLearningCard` (concise 1–2 sentence core essence via `extractConciseEssence()` with on-demand **"Baca Mendalam / Read Deep Dive"** toggle).
- **All 38 Expansion Studios Visualized (`ExpansionStudioVisuals.kt`)**:
  - Every destination in `ExpansionLabId` (`#01`–`#38`) renders a live `StudioVisualBlueprintCard` with a category-matched Canvas schematic (`INTELLIGENCE_COUNSEL`, `SIMULATION_DECISION`, `SKILLS_EXECUTION`, `KNOWLEDGE_CREATION`, `GOVERNANCE_ECOSYSTEM`), numbered workflow pills, and 3 real-time local metrics.
  - Added `ComparisonVisualCard` diagnostics in Studio `#22` (Financial Intelligence), Studio `#38` (Decision Calibration Journal), Studio `#07` (Skill Forge), and Studio `#30` (Benchmark Self-Assessment).
- **Deduplicated Asset Registry (`VisualAssetCacheIndex`)**:
  - Bounded (`maxEntries = 256`) deduplicated registry indexing authentic developer images (`AUTHENTIC_DEVELOPER_IMAGE`) separately from optional remote metadata (`clearNonBundled()`).

## 3. Studio #31 Remote Content Update UX Upgrade (`AdaptiveUpdateEngine.kt`, `CuyaViewModel.kt`, `ExpansionGovernanceScreens.kt`)
- **Pre-Download Manifest Inspection (`inspectManifest`)**: Fetches & cryptographically verifies signed HTTPS manifests *without* modifying installed packs or writing chunk downloads first; previews total remaining download size (`formatCompactBytes`), `.part` resume progress, duplicate installed packs (`Already installed / Skipped`), APK version compatibility, and metered cellular connection warnings.
- **Explicit Confirmation, Pause & Cancel Controls**: Users preview pack sizes and press **Confirm Download**, **Pause** (cancels active coroutine job cleanly while retaining `.part` resume progress), or **Cancel** (cancels and deletes `.part` files cleanly).
- **Local Storage Breakdown & JSON vs. APK Transparency**: Shows `Open Knowledge Cache` vs. `Adaptive Content Packs` byte usage with individual cleanup buttons (`Clear Web Cache` / `Clear Packs`), plus an explicit notice distinguishing static declarative JSON content packs from native APK releases.
