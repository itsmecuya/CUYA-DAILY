# CUYA DAILY — Dynamic Content Architecture

## Purpose
Allows CUYA DAILY to receive **declarative learning content updates** (lessons, metadata, manifests, references) without requiring a new APK for every content pack, while keeping native code strictly inside the signed APK.

## Safety & Security Boundaries
- **Allowed**: Versioned JSON manifests, lesson text, structured metadata, source attributions, licenses.
- **Strictly Prohibited**: Remote DEX loading, `.apk`, `.so`, `.jar`, `.sh`, `.js`, `.exe`, or arbitrary executable scripts.
- **Transport**: **HTTPS only** (`https://` enforced in `parseAndValidateManifest`).
- **Integrity**: Every pack requires a valid 64-character SHA-256 hex digest verified via `sha256Hex()` before writing.
- **Rollback Safety**: `verifyAndWritePackAtomically()` writes to a `.tmp` file, preserves a `.bak` copy of the last-known-good file, verifies the checksum, and restores automatically if rename fails.

## What Still Requires an APK Update
- New Kotlin/Compose screens or UI features.
- New Android permissions or manifest changes.
- Dependency upgrades or native library updates.

## Zero-Cost Delivery Options (Future Hosting)
- Public GitHub repository raw JSON / versioned Release assets.
- Cloudflare Pages or GitHub Pages static JSON manifests.
- Locally bundled starter packs (`app/src/main/assets/lessons/` — always present offline).

## Cross-Domain Knowledge Graph Boundary (`KnowledgeConnectionEngine.kt`)
- **Curated Structural Layer**: `CURATED_TOPIC_CONNECTION_SPECS` links verified lessons by `sourceTopicId` / `targetTopicId` and typed relationships (`PREREQUISITE`, `BUILDS_ON`, `COMPLEMENTS`, `APPLIES_TO`, `CONTRASTS_WITH`, `CAUSES_OR_INFLUENCES`).
- **Automated Integrity Gate**: `validateTopicConnections()` rejects missing lesson IDs, self-links, duplicates, missing bilingual explanations, and directed `PREREQUISITE`/`BUILDS_ON` cycles at graph-build time without trusting unvalidated external data.
- **Personal Overlay Separation**: Personal status (`TopicNodeStatus`) is layered strictly on top of validated catalog links from DataStore evidence (`AdaptiveReviewEngine`), ensuring catalog knowledge structure never fabricates personal mastery.
