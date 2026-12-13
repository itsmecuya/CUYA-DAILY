# Contributing to CUYA DAILY

Thank you for helping improve **CUYA DAILY**.

## Core Project Rules

1. **Zero-Cost Requirement (Rp0)**: Do not introduce paid APIs, subscriptions, mandatory cloud services, billing-dependent SDKs, advertising, or analytics trackers.
2. **Offline-First & Automatic Hybrid**: Every core feature must remain usable offline. Never add manual Offline/Online mode switches.
3. **Privacy-First**: Follow least-privilege permissions. Do not log sensitive user notes, tokens, or personal identifiers. Do not commit API keys or client secrets.
4. **Honest Capabilities**: Never add fake connected states, mock cloud sync claims, or placeholder buttons.
5. **Bilingual Parity & Verified Catalog Integrity**: Keep all user-facing strings, catalog assets (`lessons.json`, `growth_catalog.json`, `PracticalScenariosCatalog`, `KnowledgeConnectionEngine`), and all 38 Wave 1 Expansion Labs (`com.example.expansion`) synchronized in both **Bahasa Indonesia** and **English** with verified HTTPS references.
6. **Adaptive, Zero-Warning & Accessible UI**: Respect Light/Dark/System themes, **Calm Mode** (`accessibleCalmMode`) and **High Contrast Boost** (`highContrastBoost`), `contentDescription` semantics, `>= 48dp` touch targets, `BackHandler` on non-tab screens, compact/medium/expanded layouts, and zero Kotlin deprecation warnings.
7. **Modular Dependency Direction & Zero-Exec Content**: Respect `ModuleDependencyPolicy` (`com.example.core.architecture`); never create circular layer dependencies or allow lower layers (`core`, `domain`, `intelligence`, `updates`, `expansion`) to depend on `ui`. Remote update manifests/packs must remain declarative JSON verified via public ECDSA P-256 keys (never embed private signing keys or executable payloads).

## Development Setup

- **Android / Kotlin**: JDK 17+, Android Gradle Plugin configured via `gradle/libs.versions.toml`, `compileSdk = 36`, `minSdk = 24`.
- **Owner Credentials & Signing Safety**: **Do not commit** `local.properties`, `owner-integration.properties`, `keystore.properties`, release keystores (`.jks`/`.keystore`/`.p12`/`.pk8`/`.key`), keystore passwords, or built release artifacts (`*.apk`, `*.aab`, `*.sha256`, `*.idsig`, `release-artifacts/`). Copy `owner-integration.properties.example` locally only when provisioning external services. Do not modify `debug.keystore` or `signingConfigs.debugConfig` without explicit approval, and preserve DataStore `schemaVersion = 1` + `applicationId` (`com.aistudio.cuyadaily.qxrptk`). External integration keys (`CUYA_GOOGLE_WEB_CLIENT_ID`, `CUYA_CDN_MANIFEST_URL`, `CUYA_APP_RELEASE_MANIFEST_URL`, `CUYA_TRUSTED_PUB_KEY_*`, `CUYA_UPLOAD_*`) are read safely at build time via `readOwnerConfig()` and validated by `OwnerIntegrationConfig`.

## Verification Before Pull Requests

Run and verify:
```bash
./gradlew :app:testDebugUnitTest --rerun-tasks --console=plain
./gradlew :app:verifyIndependentReleaseReadiness --console=plain
./gradlew :app:assembleDebug
./gradlew :app:lintDebug
# Production owner release check (Windows PowerShell uses .\gradlew.bat; fails closed without real CUYA_UPLOAD_* keystore):
./gradlew :app:assembleRelease -PCUYA_REQUIRE_RELEASE_SIGNING=true
```
Current verified baseline (`v1.0.0` / `v1.8.0` Phase 4 First Release Readiness): **`224/224` unit tests across `28` suites (`0` failed, `0` errors, `0` skipped; `0` errors, `55` warnings, `1` hint in `lintDebug`; `compile_applet` PASS; `:app:verifyIndependentReleaseReadiness` PASS; `-PCUYA_REQUIRE_RELEASE_SIGNING=true` fail-closed guard verified)**. Document exact test/lint counts and clearly mark anything not tested locally (e.g., physical device `82`-scenario QA matrix, 3 GB RAM profiling, owner `cuya-release.jks` APK upgrade/SHA-256 verification, live Google OAuth/Drive/AI/CDN calls, or emulator checks).

## Documentation Placement

- Keep project documentation and reports under `project-docs/`.
- Keep root-level docs limited to `README.md`, `CHANGELOG.md`, `CONTRIBUTING.md`, `LICENSE`, and `SECURITY.md`.
