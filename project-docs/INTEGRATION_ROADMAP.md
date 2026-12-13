# CUYA DAILY — Integration Roadmap & Owner External Setup Guide (`v1.3.1`)

## 1. Completed Offline-First & Zero-Cost Integrations
- **Automatic Hybrid Connectivity (`NetworkMonitor.kt`)**: Real `ConnectivityManager.NetworkCallback` (`ACCESS_NETWORK_STATE` + `INTERNET`), zero manual mode switches.
- **Open Knowledge Explorer Wave 1 (`OpenKnowledgeRepository.kt`)**: HTTPS-only queries with validated redirect guards (`maxRedirects = 2`) to **Wikipedia REST + Search fallback**, **Open Library**, and **OpenAlex**, bounded `512 KB` reads, and `14`-day local disk cache (`40` files max).
- **User-Mediated Google Ecosystem (`ConnectedServicesCard.kt`)**:
  - SAF JSON Backup/Restore (`5 MB` stream limit, `sanitizeBackupEnvelope()`, atomic DataStore transaction).
  - Google Calendar `ACTION_INSERT`, Google Sheets RFC-4180 CSV export (formula-neutralized), Gmail `mailto:` draft composer, Google Maps `geo:` discovery.
- **Dynamic Signed Content Pack Pipeline (`AdaptiveUpdateEngine.kt` + `CuyaCatalogRepository.kt`)**:
  - Complete runtime merge into `CuyaCatalogRepository`, `LessonDetailScreen`, and `RealWorldCaseLibraryLab` with `LocalPackStore` persistence, rollback, and pack removal (`Studio #31`).

---

## 2. Owner External Integration Readiness Guide (When Using Main Google Developer Account)

None of the external cloud/developer credentials below are active or embedded in this repository. Use this checklist when ready to activate them on your main developer workstation:

### A. Google Sign-In (`CredentialManager`), OAuth 2.0 & Android Keystore Vault
1. **Google Cloud Console**:
   - Create or select your production Google Cloud project and configure the **OAuth Consent Screen** (External/Internal, privacy policy URL, app icon).
   - Register **Android OAuth 2.0 Client ID(s)** using package name `com.aistudio.cuyadaily.qxrptk` paired with both your **Play App Signing SHA-1/SHA-256** and local release/upload keystore fingerprints.
2. **Client Integration Wiring**:
   - Wire Jetpack `androidx.credentials:credentials` (`GetSignInWithGoogleOption`) cleanly behind `ConsentScope` in `IdentityAndPrivacyContracts.kt` (`GoogleOAuthBoundarySpec`).
   - Persist session/refresh tokens strictly in an `EncryptedSharedPreferences` / Android Keystore implementation of `SecureTokenVault` (`CUYA_KEYSTORE_ALIAS = "cuya_daily_oauth_vault_v1"` — already excluded from cloud backup via `backup_rules.xml` & `data_extraction_rules.xml`).
   - Keep `ConsentScope` granular: Google sign-in NEVER requests account passwords and NEVER unlocks Gemini Developer API quota (`SEPARATE_PROVIDER_AUTH_REQUIRED`).
3. **Optional Google Workspace Sync Scopes**:
   - Add opt-in Drive `drive.appdata` / `drive.file` scopes only after OAuth verification, keeping `ConflictResolutionEngine.mergeStoredActivity` as the deterministic merge layer and existing SAF backup as Rp0 offline fallback.

### B. Release Signing Safety, Play Console Prep & Optional Firebase Sync

> **Critical Release Safety Notice (`v1.3.1`)**: `buildTypes.release` in `app/build.gradle.kts` currently uses `signingConfig = signingConfigs.getByName("debugConfig")` (`debug.keystore`) strictly as an automated cloud-build sandbox convenience so `:app:assembleRelease` can validate compilation & `lintVitalRelease` without storing real release credentials. **`app/build/outputs/apk/release/app-release.apk` is for internal local sideload QA only — it is NOT signed or ready for Google Play Store distribution.**

| Dimension | Debug / Cloud QA Sandbox (`debugConfig`) | Production Release (Owner Workstation / CI Only) |
| :--- | :--- | :--- |
| **Signing Key** | `${rootDir}/debug.keystore` (`signingConfigs.debugConfig`) | Dedicated owner **Upload Keystore** (`.jks` / `.p12`) kept **outside Git** + **Play App Signing** enabled in Google Play Console |
| **Credential Storage** | Ephemeral sandbox debug credentials (existing Gradle setup untouched) | OS environment variables (`CUYA_UPLOAD_STORE_FILE`, `CUYA_UPLOAD_KEY_ALIAS`, `CUYA_UPLOAD_STORE_PASSWORD`, `CUYA_UPLOAD_KEY_PASSWORD`) or a gitignored `keystore.properties` on the owner's machine — **never** committed or pasted into chat |
| **Code Shrinking & Obfuscation** | `isMinifyEnabled = false` (current build config; `app/proguard-rules.pro` not created yet) | Create `app/proguard-rules.pro` (keep rules for `@Serializable` models, `kotlinx.serialization`, `TrustedPublisherKey`/JSON contracts), enable `isMinifyEnabled = true` + `isShrinkResources = true`, then re-run full Field QA on APK/AAB |
| **Artifact Format & Distribution** | Sideload `app-release.apk` for Field QA only | Signed `.aab` (`./gradlew :app:bundleRelease`) uploaded to Google Play Console Internal Testing first |

1. **Owner Production Signing Configuration Steps (Outside Sandbox)**:
   - On your private workstation, generate an Upload Keystore (`keytool -genkeypair -v -keystore ~/keys/cuya-upload.jks -alias cuya_upload -keyalg RSA -keysize 2048 -validity 10000`) and store its backup + passwords in your password manager (never inside the repository).
   - Wire `signingConfigs.create("release")` in `app/build.gradle.kts` **only when building on your local/CI release host**, reading paths/passwords via `System.getenv(...)` or a gitignored properties file (`if (releaseSigningConfigured)` fallback guard so debug builds remain zero-config).
   - Keep `applicationId = "com.aistudio.cuyadaily.qxrptk"`, `namespace = "com.example"`, and existing `debugConfig` intact so existing debug installs remain distinct from production upload signatures.
2. **Optional Firebase Cloud Sync (Deferred)**:
   - Only provision Firebase (`google-services.json`, Auth + Firestore) when multi-device encrypted cloud sync is desired; update `AccountPrivacyCoordinator` (`remoteBackendConfigured = true`) only after security rules and Auth gates are deployed.

### C. Remote Content Hosting & Offline ECDSA P-256 Key Provisioning
1. Generate an offline ECDSA P-256 keypair (see `project-docs/REMOTE_UPDATE_AND_PUBLISHING.md` Section 3). Keep the private key strictly in offline/CI secret storage — **never** inside the repo or APK.
2. Embed only the public X.509 SPKI Base64 key (`TrustedPublisherKey(keyId, publicKeyBase64, validFromIso)`) into the production `TrustedKeyRing` passed to `AdaptiveUpdateCoordinator` in `CuyaViewModel.kt`.
3. Publish signed `manifest.json` + pack `.json` bundles (`PublishedAdaptivePackBundle`) to an Rp0 static HTTPS host (**GitHub Pages / GitHub Releases** or **Cloudflare Pages**).
4. Keep `rotatedKeyIds` and `validFromIso` active for safe zero-downtime key rotation.

### D. Optional Cloud / BYO AI Provider Integration
1. Implement `CuyaIntelligenceProvider` (`com.example.intelligence.IntelligenceContracts`) for any external/cloud LLM adapter.
2. Route through `IntelligenceRouter` only when the matching `ConsentScope` in `ConsentLedger` is explicitly granted by the user and redacted context (`IntelligenceContextAssembler`) excludes vault private notes unless explicitly opted in.
3. Preserve `LocalRuleBasedIntelligenceProvider` (`isGenerativeAi = false`, Rp0) as the automatic offline fallback and keep non-impersonating epistemic notices visible.

---

## 3. Future Zero-Cost Open Content Candidates (Wave 2+)
- World Bank Indicators API (open macro/economics series for Finance Lab extensions).
- Our World in Data public CSV/JSON datasets (deliverable via signed static `PublishedAdaptivePackBundle` packs).
- Crossref metadata & Project Gutenberg/OPDS reading links.
- BPS WebAPI / NASA Open APIs (only if owner supplies personal free keys via AI Studio Secrets / BuildConfig).
