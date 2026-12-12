# Security & Privacy Policy — CUYA DAILY

## Supported Versions

| Version | Status |
| --- | --- |
| 1.0.0 (`versionCode = 1`, `v1.2.1`) | Active (Expansion Wave 1 verified & hardened; device/CDN QA pending) |

## Reporting a Vulnerability

If you discover a security or privacy issue, please report it privately to the repository maintainer via a private security advisory on GitHub (do **not** post sensitive details in public issues).

## Privacy & Data Principles

- **100% Local Source of Truth**: User preferences, progress, bookmarks, quiz scores, Decision Lab choices, growth logs, practical simulations/experiments, reflections, **Decision Calibration Journal** predictions/outcomes, **Personal Knowledge Vault** notes, creator drafts, expansion project DAGs, and calm/high-contrast accessibility flags are stored locally via Jetpack DataStore Preferences (`cuya_daily_store`) using atomic single-transaction writes (`replaceAllData()`, `clearActivityAndGrowthLogs()`).
- **Minimal Permissions**: The manifest declares only two normal install-time permissions (no runtime popups):
  - `android.permission.ACCESS_NETWORK_STATE` — used by `ConnectivityManager.NetworkCallback` to detect offline/online status automatically.
  - `android.permission.INTERNET` — used strictly for explicit HTTPS queries to public open knowledge APIs (Wikipedia, Open Library, OpenAlex; `512 KB` bounded read, `14`-day cache) and optional user-configured static signed manifest sync, with zero personal data transmitted.
  The app does **not** request storage, location, camera, microphone, contacts, or calendar-read permissions.
- **No Tracking or Ads**: Zero advertising SDKs, zero analytics trackers, zero telemetry. `LocalPerformanceMonitor` keeps transient operation timings strictly in memory with zero PII or network export.
- **No Embedded Secrets or Private Signing Keys**: No API keys, OAuth client secrets, service-account credentials, or manifest private signing keys are included in source code or builds. `GoogleOAuthBoundarySpec` explicitly enforces that user sign-in never requests Google passwords and never grants automatic access to Gemini developer APIs or consumer AI subscriptions (`SEPARATE_PROVIDER_AUTH_REQUIRED`).
- **Explicit Consent & Token Vault Contract**: `ConsentLedger` tracks user-modifiable opt-in and revocation across scopes (`ConsentScope`) in `DataStore` (with `OPEN_KNOWLEDGE_NETWORK` kept synchronized with the Open Knowledge explorer toggle); `SecureTokenVault` defines Android Keystore isolation (`cuya_daily_oauth_vault_v1`) and expiry/revocation enforcement.
- **Signed Zero-APK Content Updates (`AdaptiveUpdateCoordinator`, `REMOTE_UPDATE_AND_PUBLISHING.md`)**:
  - Uses bounded `HttpsRemoteManifestTransport` (`maxRedirects = 3`, `8s`/`10s` timeouts, `1 MB` manifest / `5 MB` pack / `25 MB` total quota, metered-network deferral, HTTP `Range` resumption) and strict `isValidSafeHttpsUrl()` validation (blocking `http://`, URI `userInfo`, `localhost`/`.local`/`.internal`/single-label hosts, literal IPv6, and private/loopback/link-local/CGNAT IPv4 ranges across both initial URLs and redirect targets, plus backup/endpoint imports).
  - Enforces fail-closed `ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE` in `CuyaViewModel` using `ECDSA_P256_SHA256` (`SHA256withECDSA`) against `TrustedKeyRing` public X.509 keys supporting key rotation and key revocation (`revoked = true`). Until a real HTTPS endpoint and trusted public key are provisioned, remote sync fails closed (`ENDPOINT_NOT_CONFIGURED` / signature rejection) with zero unverified manifest acceptance.
  - Validates `PublishedAdaptivePackBundle` JSON schema + pack identity (`packId`/`version`) before atomic swap, cleans up invalid `.part` staging files, preserves `lastVerifiedManifestVersion` anti-rollback checks plus `previousSha256Hex`-verified `previousVersion` rollback recovery, and strictly blocks executable payloads (`.dex`, `.apk`, `.so`, `.jar`, `.sh`, `.js`, `.exe`, `.bat`, `.cmd`, `.ps1`, `.vbs`).

## Backup, Export & Google Ecosystem Limitations

- **Bounded & Sanitized SAF Backup / Restore**: Versioned JSON backup (`schemaVersion = 1`) uses Android's Storage Access Framework so the user chooses where to store or load files (including the Google Drive app). Restores read streams through `readBoundedBackupUtf8()` (`5 MB` hard cap prior to JSON decoding), validate `app`/`schemaVersion`, sanitize/clamp values, strip unsafe URLs, and deduplicate records (including Wave 1 calibration, vault, project, and accessibility fields) via `sanitizeBackupEnvelope()`, ask for confirmation, and apply changes in a single atomic DataStore transaction.
- **Formula-Safe User-Mediated Exports & Intents**: Calendar (`ACTION_INSERT`), RFC-4180 CSV export (SAF `text/csv`, neutralizing leading `=`, `+`, `-`, `@`, `\t`, `\r` spreadsheet formula injections while keeping `"-"` empty scores), Gmail (`ACTION_SENDTO`), and Maps (`geo:` URI) hand control directly to the user's chosen app, gated by `ExternalActionApprovalState` confirmation. CUYA DAILY never reads inbox contents, never auto-sends emails, never silently creates events, and never reads location history.
- **Direct OAuth APIs & Cloud Sync**: Not active (`OAUTH_CLIENT_NOT_CONFIGURED_IN_BUILD`, `SYNC_BACKEND_NOT_CONFIGURED`); no OAuth tokens are collected, stored, or transmitted.

## Honest Limitations

- Local DataStore files rely on standard Android app-sandbox isolation. If a user exports a JSON or CSV file to shared storage or a third-party app, protection of that exported copy is governed by the destination app/provider.
- Physical device security, live HTTPS CDN endpoint delivery, and R8/ProGuard shrinking (`isMinifyEnabled = false` in current release config) have not yet been audited on hardware.
