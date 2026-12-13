# CUYA DAILY — Google Identity & Google Drive Sync Preparation (`v1.8.0`)

This guide covers everything needed on **Google Cloud Console** and the **owner's local machine** to activate optional **Google Sign-In (Passwordless)** via Jetpack `CredentialManager` and explains the exact engineering gap between manual SAF Drive backup (**active now at Rp0**) vs automatic Google Drive `appDataFolder` API sync (**contract hardened, owner-gated**).

---

## 1. Current Implementation Audit (Honest Baseline)

| Component | File | Current State in `v1.8.0` | Requires Owner Setup? |
| :--- | :--- | :--- | :--- |
| **Token Vault** | `identity/AndroidKeystoreTokenVault.kt` | **Implemented & Tested** (`AES/GCM/NoPadding`, alias `cuya_daily_oauth_vault_v1`, excluded from backups) | No |
| **Identity Coordinator** | `identity/GoogleIdentityCoordinator.kt` | **Implemented & Tested** (`GetGoogleIdOption` / `GetSignInWithGoogleOption`, `ClearCredentialStateRequest`, `SecureRandom` nonce, `validateGoogleIdTokenClaims` `iss`/`aud`/constant-time `nonce`/`exp`, dual-token revocation, `OwnerIntegrationConfig` validation) | Yes (`CUYA_GOOGLE_WEB_CLIENT_ID` + GCP Android OAuth Client) |
| **Sync Engine & Conflict Merge** | `sync/CloudSyncEngine.kt` | **Implemented & Tested** (`SyncEngineCoordinator` using `DRIVE_APPDATA_VAULT_PROVIDER_ID`, SHA-256 snapshot integrity verification, offline queue `MAX = 20`, account isolation, `lastCloudSyncEpochMs` persistence) | Uses `LocalSafNullSyncAdapter` by default |
| **Google Drive API Adapter** | `sync/GoogleDriveAppDataContractAdapter` | **Contract Hardened, Untested Live & Disabled by Default** — calls Drive v3 `appDataFolder` (`verifyPublicHttpsHost` SSRF guard, regex file ID check, HTTP `401`/`403` `SecurityException`, `PATCH`/`POST`) | **Yes**: requires OAuth `AuthorizationClient` (`drive.appdata` access token) + GCP Drive API + live testing |
| **Manual Drive / SAF Backup** | `ui/components/ConnectedServicesCard.kt` | **Active Today at Rp0** (`CreateDocument` / `OpenDocument`, `5 MB` cap, SHA-256 export checksums, CSV formula escaping) | **No** |

> **Critical Scope Distinction**: `AndroidCredentialManagerGateway` obtains an **OIDC ID Token** (`openid`, `profile`, `email`) for authentication only. **It does NOT grant a Google Drive OAuth access token** (`https://www.googleapis.com/auth/drive.appdata`). Automatic Drive sync requires an additional runtime `Identity.getAuthorizationClient(context).authorize(...)` step in Android before `GoogleDriveAppDataContractAdapter` can be wired in `CuyaViewModel`.

---

## 2. Google Cloud Project Setup Checklist

1. **Create or Select a Google Cloud Project**
   - Visit [Google Cloud Console](https://console.cloud.google.com/) and create a dedicated project (e.g., `cuya-daily-prod`).
   - Billing account is **not required** for basic Google Sign-In (`CredentialManager` / Google Identity Services) or basic Google Drive `appDataFolder` quota, though quota enforcement still applies.

2. **Configure the OAuth Consent Screen (`Google Auth Platform -> Branding / Audience / Data Access`)**
   - **User Type**: `External`.
   - **App Name**: `CUYA DAILY`.
   - **Support Email & Developer Contact**: Owner email.
   - **App Domain Links**: Homepage and Privacy Policy URL matching your hosted `PRIVACY_POLICY` page.
   - **Minimal Scopes**:
     - For Sign-In only: `openid`, `.../auth/userinfo.email`, `.../auth/userinfo.profile` *(non-sensitive scopes)*.
     - **Only if later activating automatic Drive sync**: add `https://www.googleapis.com/auth/drive.appdata` *(non-sensitive/restricted review depends on Google's current app verification policy — keep Testing Mode with explicit test users until verified)*.

3. **Create Two OAuth 2.0 Client IDs in Google Cloud Console**

   Jetpack Credential Manager uses **both**:
   1. **Web Application OAuth 2.0 Client ID** *(this goes into `CUYA_GOOGLE_WEB_CLIENT_ID`)*:
      - Application type: **Web application**
      - Name: `CUYA DAILY Credential Manager Web Client`
      - Authorized JavaScript origins / redirect URIs: **leave empty** (Android `CredentialManager` passes the Web Client ID directly as `serverClientId` to Google Play Services without browser redirects; do not invent dummy URLs).
      - Copy the generated Client ID ending in `.apps.googleusercontent.com`.
   2. **Android OAuth 2.0 Client ID(s)** *(not placed in app code — verified by Google Play Services via Package Name + SHA-1)*:
      - Application type: **Android**
      - Package name: **`com.aistudio.cuyadaily.qxrptk`** *(exact match, never `com.example`)*
      - **SHA-1 & SHA-256 certificate fingerprints**: Create Android OAuth clients (or add fingerprints) for **all three** signing keys you may use:
        - **Local Debug Keystore** (for local debug emulator/device testing)
        - **Upload Keystore** (for local signed sideload release APKs before Play upload)
        - **Google Play App Signing Key** (copied from *Google Play Console -> Release -> Setup -> App integrity -> App signing key certificate* — mandatory for Play Store installs!)

---

## 3. Extracting SHA-1 & SHA-256 Fingerprints Safely

Run these commands on your workstation (only print public hashes, never commit keystores):

```bash
# 1. Sandbox / local debug keystore (password is standard 'android')
keytool -list -v \
  -keystore ./debug.keystore \
  -alias androiddebugkey \
  -storepass android -keypass android

# 2. Owner upload keystore (outside repo — prompts safely without putting passwords in bash history)
keytool -list -v \
  -keystore ~/keys/cuya-upload.jks \
  -alias cuya_upload
```

Copy both **SHA1** and **SHA256** lines into Google Cloud Console's Android OAuth client configuration.

---

## 4. Configuring `owner-integration.properties` Locally

Once you have the **Web Application** Client ID (not the Android Client ID and **never** a Client Secret):

```properties
# owner-integration.properties (gitignored; local workstation only)
CUYA_GOOGLE_WEB_CLIENT_ID=1234567890-abcdefg123456.apps.googleusercontent.com
```

Verify `OwnerIntegrationConfig` rejects placeholders: strings containing `YOUR_`, `placeholder`, `example`, `<`, `>`, whitespace, or lacking `.apps.googleusercontent.com` automatically trigger `ConfigFieldStatus.INVALID_OR_PLACEHOLDER` and surface `Error` in Settings until fixed.

---

## 5. Lifecycle, Privacy & Error Handling Already Built In

- **Sign-In (`GoogleIdentityCoordinator.signInWithGoogle`)**:
  - Uses `SecureRandom` cryptographic nonce (never stored in DataStore preferences).
  - Enforces fail-closed `validateGoogleIdTokenClaims()` (`iss` in trusted Google issuers, `aud` matching Web Client ID, constant-time `nonce` match, and `exp` window) before trusting profile claims or deriving `subjectIdHash`.
  - Persists `StoredTokenMetadata` with real `subjectIdHash`, `issuedAtEpochMs`, and `expiresAtEpochMs`.
- **Session Inspection & Expiration (`inspectCurrentSession`)**:
  - Restores deterministic `subjectIdHash` via `StoredTokenMetadata.subjectIdHash` (even across internal key alias changes).
  - Detects expired credentials cleanly (`ProviderAuthStatus.REVOKED_OR_EXPIRED`) and handles `GetCredentialUnsupportedException` cleanly.
- **Account Switching & Revocation (`disconnectAndDowngrade` / account-change hook)**:
  - Calls `CredentialManager.clearCredentialState(ClearCredentialStateRequest())`.
  - Revokes **both** `GOOGLE_OAUTH_VAULT_PROVIDER_ID` and `DRIVE_APPDATA_VAULT_PROVIDER_ID` entries in `AndroidKeystoreTokenVault` (`cuya_daily_oauth_vault_v1`).
  - Clears pending offline sync mutations and stale `cloudSyncReport` on account switch or disconnect so Account A's progress queue can never leak into Account B (`CuyaViewModel` + `SyncEngineCoordinator.clearPendingMutationsForSubject`).
- **Password & Scope Boundary (`GoogleOAuthBoundarySpec`)**:
  - Never collects or stores user passwords.
  - Never unlocks Gemini Developer API (`grantsGeminiDeveloperApiAccess = false`) or OpenAI-compatible APIs.

---

## 6. Google Drive Sync Paths Compared

| Dimension | Path A: Manual SAF Backup (Active Now) | Path B: Automatic `drive.appdata` API (Deferred Owner Integration) |
| :--- | :--- | :--- |
| **User Consent & Storage** | OS Document Picker (`CreateDocument` / `OpenDocument`); user selects local folder or Google Drive folder directly | Requires `GOOGLE_IDENTITY_PROFILE` + `MULTI_DEVICE_SYNC` consent + Google `AuthorizationClient` (`drive.appdata` hidden folder) |
| **GCP Setup Needed?** | Zero (`Rp0`, works offline/online today) | Yes: enable Drive API, configure `drive.appdata` scope, wire OAuth Access Token authorization flow, run Google OAuth App Verification if shipping publicly beyond 100 test users |
| **Backup Format** | Versioned JSON (`CuyaBackupEnvelope`, `schemaVersion = 1`, `<= 5 MB`), tokens & AI keys excluded | Same `CloudSyncSnapshotEnvelope` (`schemaVersion = 1`, JSON up to bounded limit) stored as `cuya-daily-sync-<subjectHash>.json` inside `appDataFolder` |
| **Conflict Resolution** | User confirms full restore or keeps local state (`sanitizeBackupEnvelope`) | `ConflictResolutionEngine.mergeStoredActivity`: unions completed lessons, keeps higher quiz best scores, merges Vault/Calibration/Experiments without losing progress |
| **Offline Queue & Retry** | Immediate local file save | `SyncEngineCoordinator` queues up to `20` pending snapshots offline (`OFFLINE_QUEUED`) and replays when network + authorization are available |
| **Account Isolation** | Single device DataStore | Snapshot keyed and verified by `subjectIdHash` (`computeAccountKeyHash`); mismatched account payloads are rejected |
| **Revocation & Deletion** | User deletes file in their Drive UI | Revoking consent or signing out clears local vault/queue; owner should also document Drive *Manage Apps -> CUYA DAILY -> Delete hidden app data* instructions for users |

---

## 7. Pre-Activation Verification Checklist for Google Sign-In
- [ ] Google Cloud Project created and OAuth Consent Screen configured.
- [ ] Web Application OAuth Client ID pasted into `CUYA_GOOGLE_WEB_CLIENT_ID` inside gitignored `owner-integration.properties`.
- [ ] Android OAuth Client created with exact package ID `com.aistudio.cuyadaily.qxrptk`.
- [ ] SHA-1 & SHA-256 added for Debug, Upload, and Play App Signing keys.
- [ ] Built signed test APK, installed on physical Android device with Google Play Services, confirmed **Sign-In**, **Cancel**, **Offline**, **Switch Account**, and **Disconnect** states in `Settings -> Connected Services`.
- [ ] Verified Settings dashboard shows `Connected` **only after** real sign-in, and drops to `Ready for configuration` / `Disabled` upon Disconnect.
