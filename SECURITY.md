# Security & Privacy Policy — CUYA DAILY

## Supported Versions

| Version | Status |
| --- | --- |
| 1.0.0 (`versionCode = 1`, `v1.3.1`) | Active (Field QA Prep & Release Safety Validated; `162/162` unit tests, `compile_applet`, `:app:lintDebug` `0 errors`, and `:app:assembleRelease` verified; physical device QA, live CDN, Google OAuth, and Play release signing pending owner provisioning) |

## Reporting a Vulnerability

If you discover a security or privacy issue, please report it privately to the repository maintainer via a private security advisory on GitHub (do **not** post sensitive details in public issues).

## Privacy & Data Principles

- **100% Local Source of Truth**: User preferences, progress, bookmarks, quiz scores, Decision Lab choices, growth logs, practical simulations/experiments, reflections, **Decision Calibration Journal** predictions/outcomes, **Personal Knowledge Vault** notes, creator drafts, expansion project DAGs, and calm/high-contrast accessibility flags are stored locally via Jetpack DataStore Preferences (`cuya_daily_store`) using atomic single-transaction writes (`replaceAllData()`, `clearActivityAndGrowthLogs()`).
- **Android Auto Backup Allowlist (`backup_rules.xml`, `data_extraction_rules.xml`)**: Android Auto Backup / device transfer uses a strict allowlist (`<include domain="file" path="datastore/" />`), ensuring reserved OAuth keystore/vault preferences (`cuya_daily_oauth_vault_v1.xml`), transient `open_knowledge_cache/`, and staged `adaptive_packs/` payloads are excluded from cloud backup.
- **Minimal Permissions**: The manifest declares only two normal install-time permissions (no runtime popups):
  - `android.permission.ACCESS_NETWORK_STATE` — used by `ConnectivityManager.NetworkCallback` to detect offline/online status automatically.
  - `android.permission.INTERNET` — used strictly for explicit HTTPS queries to public open knowledge APIs (Wikipedia, Open Library, OpenAlex; `512 KB` bounded read, `14`-day cache), optional collapsed zero-PII `ServiceDiagnostics` (`isValidSafeHttpsUrl()` + `instanceFollowRedirects = false` + `CancellationException` propagation), and optional user-configured static signed manifest sync, with zero personal data transmitted.
  The app does **not** request storage, location, camera, microphone, contacts, or calendar-read permissions.
- **No Tracking or Ads**: Zero advertising SDKs, zero analytics trackers, zero telemetry. `LocalPerformanceMonitor` keeps transient operation timings strictly in memory with zero PII or network export. Logcat output across the app logs zero secrets, zero tokens, zero private keys, and zero personal notes.
- **No Embedded Secrets or Private Signing Keys**: No API keys, OAuth client secrets, service-account credentials, or manifest private signing keys are included in source code or builds. `GoogleOAuthBoundarySpec` explicitly enforces that user sign-in never requests Google passwords and never grants automatic access to Gemini developer APIs or consumer AI subscriptions (`SEPARATE_PROVIDER_AUTH_REQUIRED`).
- **Explicit Consent & Token Vault Contract**: `ConsentLedger` tracks user-modifiable opt-in and revocation across scopes (`ConsentScope`) in `DataStore` (with `OPEN_KNOWLEDGE_NETWORK` kept synchronized with the Open Knowledge explorer toggle); `SecureTokenVault` defines Android Keystore isolation (`cuya_daily_oauth_vault_v1`) and expiry/revocation enforcement.
- **Signed Zero-APK Content Updates (`AdaptiveUpdateCoordinator`, `CuyaCatalogRepository`, `REMOTE_UPDATE_AND_PUBLISHING.md`)**:
  - Uses bounded `HttpsRemoteManifestTransport` (`maxRedirects = 3`, `8s`/`10s` timeouts, `1 MB` manifest / `5 MB` pack / `25 MB` total quota, metered-network deferral, HTTP `Range` resumption + HTTP `416` clean reset, `syncMutex` serialization) and multi-layer `isValidSafeHttpsUrl()` + DNS-resolved IP SSRF validation (blocking `http://`, URI `userInfo`/`@`, `localhost`/`.local`/`.internal`/single-label hosts, literal IPv6, private/loopback/link-local/CGNAT/multicast/broadcast IPv4, plus resolved loopback/site-local/ULA/link-local targets on both initial requests and redirects).
  - Enforces fail-closed `ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE` in `CuyaViewModel` using `ECDSA_P256_SHA256` (`SHA256withECDSA`) with API-24-compatible strict Base64 decoding (`decodeBase64Strict()`) against `TrustedKeyRing` public X.509 keys supporting `validFromIso` validity windows, `manifest.rotatedKeyIds` rejection, and `revoked = true`. Until a real HTTPS endpoint and trusted public key are provisioned, remote sync fails closed (`ENDPOINT_NOT_CONFIGURED` / `TrustedKeyRing: NOT CONFIGURED`).
  - Enforces built-in precedence during dynamic `CuyaCatalogRepository` merge: remote packs can never overwrite built-in lessons or case studies, reject cross-pack duplicate IDs and oversized packs (`50` lessons/pack, `100` case studies/pack, `250` global cap), validate `PublishedAdaptivePackBundle` JSON + `(packId, version)` + SHA-256 digests, and support `rollbackPack()` and `removePack()`.

## Backup, Export & Google Ecosystem Limitations

- **Bounded, Off-Main-Thread & Sanitized SAF Backup / Restore**: Versioned JSON backup (`schemaVersion = 1`) uses Android's Storage Access Framework so the user chooses where to store or load files (including the Google Drive app), running file reads/writes and JSON/CSV formatting on `Dispatchers.IO` via `applicationContext`. Restores read streams through `readBoundedBackupUtf8()` (`5 MB` hard cap prior to JSON decoding), validate `app`/`schemaVersion`, sanitize/clamp values, strip unsafe URLs, and deduplicate records (including Wave 1 calibration, vault, project, and accessibility fields) via `sanitizeBackupEnvelope()`, ask for confirmation, and apply changes in a single atomic DataStore transaction.
- **Formula-Safe User-Mediated Exports & Intents**: Calendar (`ACTION_INSERT`), RFC-4180 CSV export (SAF `text/csv`, neutralizing leading `=`, `+`, `-`, `@`, `\t`, `\r` spreadsheet formula injections while keeping `"-"` empty scores), Gmail (`ACTION_SENDTO`), and Maps (`geo:` URI) hand control directly to the user's chosen app, gated by `ExternalActionApprovalState` confirmation. CUYA DAILY never reads inbox contents, never auto-sends emails, never silently creates events, and never reads location history.
- **Direct OAuth APIs & Cloud Sync**: Not active (`OAUTH_CLIENT_NOT_CONFIGURED_IN_BUILD`, `SYNC_BACKEND_NOT_CONFIGURED`); no OAuth tokens are collected, stored, or transmitted.

## Honest Limitations

- **Release Signing Separation**: `buildTypes.release` in `app/build.gradle.kts` currently references `debugConfig` (`debug.keystore`) solely so sandbox/QA release builds assemble cleanly without embedding production secrets (`isMinifyEnabled = false`; `app/proguard-rules.pro` not yet created on disk). **This release APK is NOT Play Store ready** — the owner must configure a separate production upload keystore + Play App Signing outside Git (see `project-docs/INTEGRATION_ROADMAP.md` Section 2B).
- Physical device security, live HTTPS CDN endpoint delivery, and 3 GB RAM profiling have not yet been executed on hardware (`NOT RUN` in cloud environment; see `project-docs/FIELD_QA_CHECKLIST.md`).
