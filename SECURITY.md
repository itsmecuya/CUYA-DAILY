# Security & Privacy Policy — CUYA DAILY

## Supported Versions

| Version | Status |
| --- | --- |
| 1.0.0 (`versionCode = 1`) | Active (pre-device-validation candidate) |

## Reporting a Vulnerability

If you discover a security or privacy issue, please report it privately to the repository maintainer via a private security advisory on GitHub (do **not** post sensitive details in public issues).

## Privacy & Data Principles

- **100% Local Source of Truth**: User preferences, progress, bookmarks, quiz scores, Decision Lab choices, growth logs, and reflections are stored locally via Jetpack DataStore Preferences (`cuya_daily_store`).
- **Minimal Permissions**: The manifest declares only two normal install-time permissions (no runtime popups):
  - `android.permission.ACCESS_NETWORK_STATE` — used by `ConnectivityManager.NetworkCallback` to detect offline/online status automatically.
  - `android.permission.INTERNET` — used strictly for explicit HTTPS queries to public open knowledge APIs (Wikipedia, Open Library, OpenAlex) with zero personal data transmitted.
  The app does **not** request storage, location, camera, microphone, contacts, or calendar-read permissions.
- **No Tracking or Ads**: Zero advertising SDKs, zero analytics trackers, zero telemetry.
- **No Embedded Secrets**: No API keys, OAuth client secrets, or service-account credentials are included in source code or builds.

## Backup, Export & Google Ecosystem Limitations

- **SAF Backup & Restore**: Versioned JSON backup (`schemaVersion = 1`) uses Android's Storage Access Framework so the user chooses where to store or load files (including the Google Drive app). Restore validates the `app` marker and `schemaVersion` before asking for confirmation.
- **User-Mediated Intents**: Calendar (`ACTION_INSERT`), CSV export (SAF `text/csv`), Gmail (`ACTION_SENDTO`), and Maps (`geo:` URI) hand control directly to the user's chosen app. CUYA DAILY never reads inbox contents, never auto-sends emails, never silently creates events, and never reads location history.
- **Direct OAuth APIs**: Not active in v1.0.0; no OAuth tokens are collected, stored, or transmitted.

## Honest Limitations

- Local DataStore files rely on standard Android app-sandbox isolation. If a user exports a JSON or CSV file to shared storage or a third-party app, protection of that exported copy is governed by the destination app/provider.
- Physical device security, dynamic runtime testing, and R8/ProGuard shrinking (`isMinifyEnabled = false` in current release config) have not yet been fully audited on hardware.
