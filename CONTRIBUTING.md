# Contributing to CUYA DAILY

Thank you for helping improve **CUYA DAILY**.

## Core Project Rules

1. **Zero-Cost Requirement (Rp0)**: Do not introduce paid APIs, subscriptions, mandatory cloud services, billing-dependent SDKs, advertising, or analytics trackers.
2. **Offline-First & Automatic Hybrid**: Every core feature must remain usable offline. Never add manual Offline/Online mode switches.
3. **Privacy-First**: Follow least-privilege permissions. Do not log sensitive user notes, tokens, or personal identifiers. Do not commit API keys or client secrets.
4. **Honest Capabilities**: Never add fake connected states, mock cloud sync claims, or placeholder buttons.
5. **Bilingual Parity**: Keep all user-facing strings consistent in both **Bahasa Indonesia** and **English**.
6. **Adaptive & Accessible UI**: Respect Light/Dark/System themes, `contentDescription` semantics, 48dp touch targets, and compact/medium/expanded layouts.

## Development Setup

- **Android / Kotlin**: JDK 17+, Android Gradle Plugin configured via `gradle/libs.versions.toml`, `compileSdk = 36`, `minSdk = 24`.
- **Do not commit** `local.properties` or modify `debug.keystore` / signing configs without explicit approval.

## Verification Before Pull Requests

Run and verify:
```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```
Document what was verified and clearly mark anything not tested (e.g., physical device or emulator checks).

## Documentation Placement

- Keep project documentation and reports under `project-docs/`.
- Keep root-level docs limited to `README.md`, `CHANGELOG.md`, `CONTRIBUTING.md`, `LICENSE`, and `SECURITY.md`.
