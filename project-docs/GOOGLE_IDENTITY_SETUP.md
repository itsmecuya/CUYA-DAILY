# CUYA DAILY — Google Identity & Google Drive `appDataFolder` Setup (`v1.8.0` Phase 4)

This guide gives a beginner-friendly, exact sequence on **Google Cloud Console** and the **owner's local machine** to activate optional **Google Sign-In (Passwordless)** via Jetpack `CredentialManager` AND optional isolated **Google Drive `appDataFolder` Cloud Backup** via Play Services `AuthorizationClient`, while contrasting both with manual SAF backup (**active today at Rp0**).

> **Honest Live Verification Status**: **`NOT VERIFIED LIVE`** (`OWNER CONFIGURATION REQUIRED` + `LIVE DEVICE TEST REQUIRED`). All OIDC `RS256` JWKS, Credential Manager, `drive.appdata`, and 12-state Drive backup behaviors pass JVM unit tests with mock gateways/transports, while live Google Sign-In and Drive backup on a real Android device remain **`NOT RUN`** until configured below.

---

## 1. Current Implementation Audit (Honest Baseline)

| Component | File | Current State in `v1.8.0` (Phase 2) | Validation Category | Requires Owner Setup? |
| :--- | :--- | :--- | :--- | :--- |
| **Token Vault** | `identity/AndroidKeystoreTokenVault.kt` | `AES/GCM/NoPadding`, alias `cuya_daily_oauth_vault_v1`, separate `GOOGLE_OAUTH_VAULT_PROVIDER_ID` and `DRIVE_APPDATA_VAULT_PROVIDER_ID` slots, excluded from Auto Backup & JSON exports | `IMPLEMENTED` · `UNIT TESTED` · `LOCALLY VERIFIED` | No |
| **OIDC RS256 & JWKS Verifier** | `identity/GoogleOidcTokenVerifier.kt` | `HttpsGoogleJwkProvider` (`https://www.googleapis.com/oauth2/v3/certs`, SSRF DNS guard, cache + key-rotation refresh), `RS256` `SHA256withRSA` signature verification, required `iss`, `aud`/`azp`, constant-time `nonce`, `exp`, `iat`/`nbf`, `sub` | `IMPLEMENTED` · `UNIT TESTED` · `LOCALLY VERIFIED` *(RSA-2048 keys)* | No |
| **Identity Coordinator & Gateway** | `identity/GoogleIdentityCoordinator.kt` | `GetGoogleIdOption` / `GetSignInWithGoogleOption`, Activity unwrap + `MutableContextWrapper`, `ClearCredentialStateRequest`, `SecureRandom` nonce, `detectGooglePlayServicesSupport`, `UnsupportedOnDevice` / `Interrupted` handling, offline stored-JWT claim checks, dual-token revocation | `IMPLEMENTED` · `UNIT TESTED` · `LOCALLY VERIFIED` *(mock gateway)* | **Yes** (`OWNER CONFIGURATION REQUIRED` + `LIVE DEVICE TEST REQUIRED`) |
| **Drive `appDataFolder` Authorization** | `identity/GoogleDriveAuthorizationCoordinator.kt` | Play Services `AuthorizationClient` (`play-services-auth:22.0.0`), strictly `https://www.googleapis.com/auth/drive.appdata` (`validateDriveRequestedScopes`), `ResolutionRequired(intentSender)` -> `StartIntentSenderForResult`, `AtomicBoolean` concurrency guard, `50`-min safe TTL vault sealing | `IMPLEMENTED` · `UNIT TESTED` · `LOCALLY VERIFIED` *(mock gateway)* | **Yes** (`OWNER CONFIGURATION REQUIRED` + `LIVE DEVICE TEST REQUIRED`) |
| **Drive `appDataFolder` Backup Engine** | `sync/CloudSyncEngine.kt`, `sync/DriveBackupCoordinator.kt` | **12-state** lifecycle (`NOT_CONFIGURED`..`ERROR`), paginated `appDataFolder` list/upload (`<= 5 MB` SHA-256 JSON)/download/delete, mandatory confirmation (`RESTORE_REQUIRES_CONFIRMATION`), account-switch revocation & cross-account rejection, HTTP `401`/`403`/`429` handling | `IMPLEMENTED` · `UNIT TESTED` · `LOCALLY VERIFIED` *(mock HTTPS transport)* | **Yes** (enable Drive API in GCP + live test) |
| **ViewModel, Studio #19 & Readiness UI** | `ui/CuyaViewModel.kt`, `connectivity/IntegrationReadiness.kt`, `ui/components/GoogleDriveBackupSection.kt`, `ui/components/ConnectedServicesCard.kt` | Separate **Authorize Drive**, **Backup Now**, **Restore** (with metadata + SHA-256 confirm dialog), **Refresh**, **Delete Cloud** (with local-preservation confirm dialog), **Disconnect**, and **12->8** dashboard status mapping | `IMPLEMENTED` · `UNIT TESTED` · `LOCALLY VERIFIED` | No |
| **Manual Drive / SAF Backup** | `ui/components/ConnectedServicesCard.kt` | `CreateDocument` / `OpenDocument`, `5 MB` cap, SHA-256 export checksums, CSV formula escaping | `IMPLEMENTED` · Active Today at Rp0 | **No** |

> **Critical Scope & Cost Distinction**:
> - `AndroidCredentialManagerGateway` obtains an **OIDC ID Token** (`openid`, `profile`, `email`) for sign-in only (`GOOGLE_OAUTH_VAULT_PROVIDER_ID`).
> - `AndroidDriveAuthorizationGateway` separately requests **ONLY** `https://www.googleapis.com/auth/drive.appdata` via `AuthorizationClient` (`DRIVE_APPDATA_VAULT_PROVIDER_ID`) — never full `drive`, `drive.file`, or `drive.readonly`, and never `requestOfflineAccess` (zero backend servers, **Rp0**). Neither flow ever unlocks Gemini Developer API quota.

---

## 2. Google Cloud Project Setup Checklist

1. **Create or Select a Google Cloud Project & Enable Drive API**
   - Visit [Google Cloud Console](https://console.cloud.google.com/) and create a dedicated project (e.g., `cuya-daily-prod`).
   - Enable **Google Drive API** (`drive.googleapis.com`) under *APIs & Services -> Library* for `appDataFolder` backup.
   - Billing account is **not required** for basic Google Sign-In (`CredentialManager` / Google Identity Services) or Google Drive API courtesy free quota (**Rp0**), though per-minute courtesy rate limits (`HTTP 429`) apply and user backups consume the user's own Drive storage.

2. **Configure the OAuth Consent Screen (`Google Auth Platform -> Branding / Audience / Data Access`)**
   - **User Type / Audience**: `External`. Keep publishing status in **Testing** with explicit developer/QA test users (up to `100` users) while verifying on physical devices; move to **In production** before wide independent GitHub/website public APK release.
   - **App Name**: `CUYA DAILY`.
   - **Support Email & Developer Contact**: Owner email.
   - **App Domain Links**: Homepage (`https://itsme-cuya-hub.vercel.app/`) and Privacy Policy URL matching your hosted `PRIVACY_POLICY` page.
   - **Minimal Scopes & Consent Prerequisites**:
     - Sign-In (non-sensitive): `openid`, `.../auth/userinfo.email`, `.../auth/userinfo.profile`.
     - Isolated Drive Backup (separate `AuthorizationClient` prompt): **`https://www.googleapis.com/auth/drive.appdata`** *(hidden app-specific folder only — CUYA DAILY rejects `drive`, `drive.file`, and `drive.readonly`)*.
     - **Google OAuth App Verification Note**: Non-sensitive Sign-In scopes need no restricted review; `drive.appdata` is classified under Google Drive API scopes — while Testing supports up to 100 test users at **Rp0**, moving **In production** for general public APK users requires completing Google's OAuth consent verification (screencast + privacy policy link) without requiring paid billing or Google Play Store registration.
     - **In-App Consent Prerequisites**:
       - `ConsentScope.GOOGLE_IDENTITY_PROFILE` is persisted to DataStore **only after** Credential Manager + `verifyGoogleIdToken()` succeed; turning it off in Studio `#19` disconnects Identity + wipes both vault tokens.
       - `ConsentScope.GOOGLE_DRIVE_APPDATA` is granted separately for Drive backup **only after** Play Services `AuthorizationClient` succeeds (or explicit user consent toggle); turning it off or tapping Disconnect revokes `DRIVE_APPDATA_VAULT_PROVIDER_ID` cleanly while keeping Sign-In intact if the user only disconnected Drive.

3. **Create Two OAuth 2.0 Client IDs in Google Cloud Console**

   Jetpack Credential Manager uses **both**:
   1. **Web Application OAuth 2.0 Client ID** *(this goes into `CUYA_GOOGLE_WEB_CLIENT_ID`)*:
      - Application type: **Web application**
      - Name: `CUYA DAILY Credential Manager Web Client`
      - Authorized JavaScript origins / redirect URIs: **leave empty** (Android `CredentialManager` passes the Web Client ID directly as `serverClientId` to Google Play Services without browser redirects; do not invent dummy URLs).
      - Copy the generated Client ID ending in `.apps.googleusercontent.com`.
   2. **Android OAuth 2.0 Client ID(s)** *(not placed in app code — verified by Google Play Services via Package Name + SHA-1/SHA-256)*:
      - Application type: **Android**
      - Package name: **`com.aistudio.cuyadaily.qxrptk`** *(exact match, never `com.example`)*
      - **SHA-1 & SHA-256 certificate fingerprints**: Create Android OAuth clients (or register fingerprints) for **both** independent distribution signing keys:
        - **Local Debug Keystore** (for local debug emulator/device testing)
        - **Owner Independent Release APK Keystore** (`CUYA_UPLOAD_*` — signs APKs published on GitHub Releases and `https://itsme-cuya-hub.vercel.app/`)
        - *(Google Play App Signing is NOT required because Play Store distribution is outside project scope.)*

---

## 3. Extracting SHA-1 & SHA-256 Fingerprints Safely (Debug vs Release — Do Not Mix!)

Run these commands on your workstation (**never** share or commit `cuya-release.jks`; only copy the public `SHA1:` and `SHA256:` lines into Google Cloud Console):

**Windows PowerShell**:
```powershell
# 1. Local sandbox Debug keystore (for local debug APK / emulator QA only)
keytool -list -v -keystore .\debug.keystore -alias androiddebugkey -storepass android -keypass android

# 2. Owner permanent Release APK keystore (created outside repo — prompts securely for password)
keytool -list -v -keystore "$HOME\keys\cuyadaily\cuya-release.jks" -alias cuya_release
```

*(macOS/Linux Bash uses `-keystore ./debug.keystore` and `-keystore ~/keys/cuyadaily/cuya-release.jks`.)*

### Exact Certificate Fingerprint Comparison

| Keystore | Purpose | SHA-1 | SHA-256 |
| :--- | :--- | :--- | :--- |
| **Debug (`./debug.keystore`)** | Local debug builds (`debugConfig_sandbox`) | `C5:0D:4B:63:10:7A:40:C2:06:97:6B:12:F2:A6:7C:30:80:A3:3E:4D` *(extracted via `keytool`)* | `7D:23:D2:A1:07:03:85:04:D4:90:70:10:8E:C2:AC:4B:D6:54:D8:3F:10:86:CE:EC:EC:A9:9C:FA:61:D4:67:07` *(extracted via `keytool`)* |
| **Release (`cuya-release.jks`)** | Official signed APK (`uploadRelease`) distributed on GitHub & `itsme-cuya-hub.vercel.app` | `<OWNER_RELEASE_SHA1_FROM_KEYTOOL>` *(not created in sandbox)* | `<OWNER_RELEASE_SHA256_FROM_KEYTOOL>` *(not created in sandbox)* |

In Google Cloud Console -> **Credentials**, register **both** fingerprints (either two separate Android OAuth 2.0 Client IDs or separate entries for `com.aistudio.cuyadaily.qxrptk`) so Google Sign-In works in both local debug builds and your official signed release APK.

---

## 4. Configuring `owner-integration.properties` Locally

Once you have the **Web Application** Client ID (not the Android Client ID and **never** a Client Secret):

```properties
# owner-integration.properties (gitignored; local workstation only)
CUYA_GOOGLE_WEB_CLIENT_ID=1234567890-abcdefg123456.apps.googleusercontent.com
```

Verify `OwnerIntegrationConfig` rejects placeholders: strings containing `YOUR_`, `placeholder`, `example`, `<`, `>`, whitespace, or lacking `.apps.googleusercontent.com` automatically trigger `ConfigFieldStatus.INVALID_OR_PLACEHOLDER` and surface `Error` in Settings until fixed.

---

## 5. Lifecycle, Cryptography, Privacy & Error Handling Already Built In

- **Sign-In (`AndroidCredentialManagerGateway.signInWithGoogle` & `GoogleOidcTokenVerifier`)**:
  - Unwraps foreground `Activity` context safely (`unwrapActivityContext` + `MutableContextWrapper`) as recommended by Credential Manager docs.
  - Uses `SecureRandom` cryptographic nonce (`32` bytes URL-safe Base64, memory-only per request — never stored in DataStore).
  - Enforces full fail-closed `verifyGoogleIdToken()` before trusting the credential:
    1. JWT header must specify `alg == "RS256"` (blocks `alg=none` / algorithm confusion) and non-blank `kid`.
    2. Verifies `SHA256withRSA` signature against Google's official JWKS (`https://www.googleapis.com/oauth2/v3/certs`), protected by pre-socket `verifyPublicHttpsHost` DNS SSRF validation, no redirects, `256 KB` cap, `Cache-Control` caching, and `forceRefresh` fallback on key rotation.
    3. Strictly requires valid `iss` (`accounts.google.com` / `https://accounts.google.com`), `aud` matching `CUYA_GOOGLE_WEB_CLIENT_ID` (plus `azp` if multi-audience), constant-time `MessageDigest.isEqual` `nonce`, `exp` window, `nbf`/`iat` sanity bounds, and `sub`.
  - Attaches UI email hint only when `email_verified != false`, and persists `GOOGLE_IDENTITY_PROFILE` consent only **after** authentication & verification succeed.
- **Session Inspection & Expiration (`inspectCurrentSession`)**:
  - Restores deterministic `subjectIdHash` via `StoredTokenMetadata.subjectIdHash` and re-validates persisted JWT claims offline (`iss`, `aud` matching current build Web Client ID, `exp`) from Keystore Vault.
  - Detects expired/mismatched credentials cleanly (`ProviderAuthStatus.REVOKED_OR_EXPIRED`), checks Play Services support (`detectGooglePlayServicesSupport`), and maps `GetCredentialUnsupportedException` -> `ProviderAuthStatus.UNSUPPORTED_ON_DEVICE` (`IntegrationDashboardStatus.UNSUPPORTED`).
- **Account Switching & Revocation (`disconnectAndDowngrade` / consent toggle)**:
  - Calls `CredentialManager.clearCredentialState(ClearCredentialStateRequest())`.
  - Revokes **both** `GOOGLE_OAUTH_VAULT_PROVIDER_ID` and `DRIVE_APPDATA_VAULT_PROVIDER_ID` entries in `AndroidKeystoreTokenVault` (`cuya_daily_oauth_vault_v1`).
  - Turning off `ConsentScope.GOOGLE_IDENTITY_PROFILE` in Studio `#19` immediately disconnects and wipes stored vault tokens.
  - Clears pending offline sync mutations and stale `cloudSyncReport` on account switch or disconnect so Account A's queue can never leak into Account B.
- **Password & Scope Boundary (`GoogleOAuthBoundarySpec`)**:
  - Never collects or stores user passwords (`Rp0` offline-first without login always preserved).
  - Never unlocks Gemini Developer API (`grantsGeminiDeveloperApiAccess = false`) or OpenAI-compatible APIs.

---

## 5A. Locally Verified vs. Live Google Authentication & Drive Boundary (Honest Status)

| Capability / Verification Step | Status | What Was Actually Verified vs. What Still Needs Owner + Real Device |
| :--- | :--- | :--- |
| **OIDC `RS256` + JWKS Signature & Claim Validation** (`GoogleOidcTokenVerifier.kt`) | `IMPLEMENTED` · `UNIT TESTED` · `LOCALLY VERIFIED` | Verified on JVM (`IdentityAndPrivacyTest` `8/8`) with real 2048-bit RSA keys, `SHA256withRSA`, JWKS `Cache-Control` caching & key rotation (`kid-1` -> `kid-2`), tamper/`alg=none`/wrong-key rejection, and loopback SSRF rejection. Live fetch to `https://www.googleapis.com/oauth2/v3/certs` on-device is NOT tested yet. |
| **Credential Manager Coordinator & Consent Hardening** (`GoogleIdentityCoordinator.kt`, `CuyaViewModel.kt`) | `IMPLEMENTED` · `UNIT TESTED` · `LOCALLY VERIFIED` | Verified with mock gateway (`224/224` total unit suite): unconfigured/placeholder `CUYA_GOOGLE_WEB_CLIENT_ID` fails closed, Play Services absence maps to `UNSUPPORTED`, `Interrupted`/`Cancelled` preserve local state, account switch/disconnect wipes both SIWG & Drive slots. |
| **Drive `appDataFolder` Authorization & Backup/Restore Engine** (`GoogleDriveAuthorizationCoordinator.kt`, `DriveBackupCoordinator.kt`, `CloudSyncEngine.kt`) | `IMPLEMENTED` · `UNIT TESTED` · `LOCALLY VERIFIED` | Verified across `18/18` tests (`GoogleDriveAppDataTest`) + `6/6` tests (`IntegrationReadinessTest`): `drive.appdata`-only scope enforcement, 12-state machine, SHA-256 verification & tamper rejection, schema check, `>5 MB` limit, interrupted I/O local preservation, offline gate, `429`/`403` quota, account-switch revocation, owned-delete isolation, and UI compilation (`compile_applet` & `:app:lintDebug` `0 errors`). Uses mock `GoogleDriveAuthorizationGateway` & `DriveHttpTransport`. |
| **Google Cloud OAuth & Drive API Provisioning** | **`OWNER CONFIGURATION REQUIRED`** | Owner must enable `drive.googleapis.com`, configure OAuth Consent Screen (`Testing` test users or `In production` verification), create Web Client ID (`CUYA_GOOGLE_WEB_CLIENT_ID`) + Android Client ID (`com.aistudio.cuyadaily.qxrptk` + Debug SHA-1/256 + Independent Release APK keystore SHA-1/256) in Google Cloud Console & local `owner-integration.properties`. |
| **Real Play Services Bottom Sheet, Consent Sheet & Live `appDataFolder` Calls** (`QA-ID-01..10`, `QA-DRV-01..10`) | **`LIVE DEVICE TEST REQUIRED`** (`VERIFIED LIVE`: None yet) | Requires installing an owner-configured APK on a physical Android device with Play Services to run `QA-ID-01..10` and `QA-DRV-01..10` end-to-end against real Google OAuth & Drive API servers. |

---

## 6. Google Drive Backup Paths Compared

| Dimension | Path A: Manual SAF Backup (Active Now) | Path B: Automatic `drive.appdata` API (Activated Code — Owner Config Required) |
| :--- | :--- | :--- |
| **User Consent & Storage** | OS Document Picker (`CreateDocument` / `OpenDocument`); user selects local folder or Google Drive folder directly | Separate `GOOGLE_DRIVE_APPDATA` consent + Play Services `AuthorizationClient` (`https://www.googleapis.com/auth/drive.appdata` hidden folder only) |
| **GCP Setup Needed?** | Zero (`Rp0`, works offline/online today) | Yes: enable Drive API (`drive.googleapis.com`), configure `CUYA_GOOGLE_WEB_CLIENT_ID` + Android SHA-1/256, add test users or complete OAuth verification beyond 100 users |
| **Backup Format** | Versioned JSON (`CuyaBackupEnvelope`, `schemaVersion = 1`, `<= 5 MB`, SHA-256 checksum), tokens & AI keys excluded | Same `CuyaBackupEnvelope` (`schemaVersion = 1`, `<= 5 MB`, SHA-256 `appProperties` & payload verification) stored as `cuya_daily_backup_<accountKey16>.json` inside `appDataFolder` |
| **Restore Safety** | User previews details & confirms before atomic DataStore replace (`sanitizeBackupEnvelope`) | Mandatory two-step flow: downloads & validates SHA-256 + schema + account ownership into `PendingDriveRestoreBackup` (`RESTORE_REQUIRES_CONFIRMATION`) without touching local storage until user confirms dialog |
| **Offline & Concurrency** | Immediate local file save | `OFFLINE` pauses cleanly while local data stays intact; `AtomicBoolean` rejects duplicate requests; account switch wipes previous vault token & pending restore |
| **Revocation & Deletion** | User deletes file in their Drive UI | In-app **Disconnect Drive** & **Delete Cloud** (with local-preservation dialog), plus documented Google Account Security & Drive *Manage Apps -> CUYA DAILY* removal |

---

## 7. Pre-Activation Verification Checklist for Google Sign-In & Drive `appDataFolder`
- [ ] Google Cloud Project created, **Google Drive API** (`drive.googleapis.com`) enabled, and OAuth Consent Screen configured (`CUYA DAILY`, `External`, test users added for `Testing` before `In production` verification).
- [ ] Web Application OAuth Client ID (`.apps.googleusercontent.com`) pasted into `CUYA_GOOGLE_WEB_CLIENT_ID` inside gitignored `owner-integration.properties`.
- [ ] Android OAuth Client created with exact package ID `com.aistudio.cuyadaily.qxrptk` (neither `com.example` nor Play App Signing required).
- [ ] SHA-1 & SHA-256 added for Debug (`C5:0D:4B:63:10:7A:40:C2:06:97:6B:12:F2:A6:7C:30:80:A3:3E:4D` / `7D:23:D2:A1:...`) and Owner Independent Release APK keystore (`cuya-release.jks`).
- [ ] Built signed release APK (`.\gradlew.bat :app:assembleRelease -PCUYA_REQUIRE_RELEASE_SIGNING=true`), verified checksum & signature, installed on physical Android device with Google Play Services, and executed `QA-ID-01..10` + `QA-DRV-01..10` + `QA-REL-01..08` in `project-docs/FIELD_QA_CHECKLIST.md`.
