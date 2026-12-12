# Security & Privacy Policy — CUYA DAILY

## Supported Versions

| Version | Status |
| --- | --- |
| 1.0.0 (`versionCode = 1`) | Active (pre-device-validation candidate) |

## Reporting a Vulnerability

If you discover a security or privacy issue, please report it privately to the repository maintainer via a private security advisory on GitHub (do **not** post sensitive details in public issues).

## Privacy & Data Principles

- **100% Local Source of Truth**: User preferences, progress, bookmarks, quiz scores, Decision Lab choices, growth logs, practical simulations/experiments, and reflections are stored locally via Jetpack DataStore Preferences (`cuya_daily_store`) using atomic single-transaction writes (`replaceAllData()`, `clearActivityAndGrowthLogs()`).
- **Minimal Permissions**: The manifest declares only two normal install-time permissions (no runtime popups):
  - `android.permission.ACCESS_NETWORK_STATE` — used by `ConnectivityManager.NetworkCallback` to detect offline/online status automatically.
  - `android.permission.INTERNET` — used strictly for explicit HTTPS queries to public open knowledge APIs (Wikipedia, Open Library, OpenAlex) with `512 KB` bounded response reads, `14`-day enveloped disk caching (max `40` files), and zero personal data transmitted.
  The app does **not** request storage, location, camera, microphone, contacts, or calendar-read permissions.
- **No Tracking or Ads**: Zero advertising SDKs, zero analytics trackers, zero telemetry. `LocalPerformanceMonitor` keeps transient operation timings strictly in memory with zero PII or network export.
- **No Embedded Secrets**: No API keys, OAuth client secrets, or service-account credentials are included in source code or builds. `GoogleOAuthBoundarySpec` explicitly enforces that user sign-in never requests Google passwords and never grants automatic access to Gemini developer APIs or consumer AI subscriptions (`SEPARATE_PROVIDER_AUTH_REQUIRED`).
- **Explicit Consent & Token Vault Contract**: `ConsentLedger` tracks opt-in and revocation across scopes (`ConsentScope`); `SecureTokenVault` defines Android Keystore isolation (`cuya_daily_oauth_vault_v1`) and expiry/revocation enforcement.
- **Safe Zero-APK Content Updates (`AdaptiveUpdateCoordinator`)**: Rejects `.dex`, `.apk`, `.so`, `.jar`, `.sh`, `.js`, `.exe`, `.bat`, `.ps1`, and `.vbs` payloads, requires HTTPS + SHA-256 checksums, enforces path-safe pack IDs and storage caps (`25 MB` default), and honestly reports `ENDPOINT_NOT_CONFIGURED` until a static HTTPS manifest host is configured.

## Backup, Export & Google Ecosystem Limitations

- **Bounded & Sanitized SAF Backup / Restore**: Versioned JSON backup (`schemaVersion = 1`) uses Android's Storage Access Framework so the user chooses where to store or load files (including the Google Drive app). Restores read streams through `readBoundedBackupUtf8()` (`5 MB` hard cap prior to JSON decoding), validate `app`/`schemaVersion`, sanitize/clamp values and deduplicate records via `sanitizeBackupEnvelope()`, ask for confirmation, and apply changes in a single atomic DataStore transaction.
- **Formula-Safe User-Mediated Exports & Intents**: Calendar (`ACTION_INSERT`), RFC-4180 CSV export (SAF `text/csv`, neutralizing leading `=`, `+`, `-`, `@`, `\t`, `\r` spreadsheet formula injections while keeping `"-"` empty scores), Gmail (`ACTION_SENDTO`), and Maps (`geo:` URI) hand control directly to the user's chosen app, gated by `ExternalActionApprovalState` confirmation. CUYA DAILY never reads inbox contents, never auto-sends emails, never silently creates events, and never reads location history.
- **Direct OAuth APIs & Cloud Sync**: Not active (`OAUTH_CLIENT_NOT_CONFIGURED_IN_BUILD`, `SYNC_BACKEND_NOT_CONFIGURED`); no OAuth tokens are collected, stored, or transmitted.

## Honest Limitations

- Local DataStore files rely on standard Android app-sandbox isolation. If a user exports a JSON or CSV file to shared storage or a third-party app, protection of that exported copy is governed by the destination app/provider.
- Physical device security, live HTTP endpoint testing, and R8/ProGuard shrinking (`isMinifyEnabled = false` in current release config) have not yet been audited on hardware.
