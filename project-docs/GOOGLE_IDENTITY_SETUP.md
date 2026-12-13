# CUYA DAILY — Google Identity & Google Drive Sync Preparation (`v1.8.0`)

This guide covers everything needed on **Google Cloud Console** and the **owner's local machine** to activate optional **Google Sign-In (Passwordless)** via Jetpack `CredentialManager` and explains the exact engineering gap between manual SAF Drive backup (**active now at Rp0**) vs automatic Google Drive `appDataFolder` API sync (**contract hardened, owner-gated**).

---

## 1. Current Implementation Audit (Honest Baseline)

| Component | File | Current State in `v1.8.0` (Phase 1) | Validation Category | Requires Owner Setup? |
| :--- | :--- | :--- | :--- | :--- |
| **Token Vault** | `identity/AndroidKeystoreTokenVault.kt` | `AES/GCM/NoPadding`, alias `cuya_daily_oauth_vault_v1`, excluded from Auto Backup & JSON exports | `IMPLEMENTED` · `LOCAL TEST PASSED` | No |
| **OIDC RS256 & JWKS Verifier** | `identity/GoogleOidcTokenVerifier.kt` | `HttpsGoogleJwkProvider` (`https://www.googleapis.com/oauth2/v3/certs`, SSRF DNS guard, cache + key-rotation refresh), `RS256` `SHA256withRSA` signature verification, required `iss`, `aud`/`azp`, constant-time `nonce`, `exp`, `iat`/`nbf`, `sub` | `IMPLEMENTED` · `LOCAL TEST PASSED` *(RSA-2048 keys)* | No |
| **Identity Coordinator & Gateway** | `identity/GoogleIdentityCoordinator.kt` | `GetGoogleIdOption` / `GetSignInWithGoogleOption`, Activity unwrap + `MutableContextWrapper`, `ClearCredentialStateRequest`, `SecureRandom` nonce, `detectGooglePlayServicesSupport`, `UnsupportedOnDevice` / `Interrupted` handling, offline stored-JWT claim checks, dual-token revocation | `IMPLEMENTED` · `LOCAL TEST PASSED` *(mock gateway)* | **Yes** (`OWNER CONFIGURATION REQUIRED` + `LIVE DEVICE TEST REQUIRED`) |
| **ViewModel & Consent Lifecycle** | `ui/CuyaViewModel.kt`, `connectivity/IntegrationReadiness.kt`, `ui/components/ConnectedServicesCard.kt` | Consent only persisted **after** verified `Authenticated` outcome; revoking `GOOGLE_IDENTITY_PROFILE` auto-disconnects & wipes tokens; runtime Play Services check surfaces `Unsupported` honestly | `IMPLEMENTED` · `LOCAL TEST PASSED` | No |
| **Sync Engine & Conflict Merge** | `sync/CloudSyncEngine.kt` | `SyncEngineCoordinator` using `DRIVE_APPDATA_VAULT_PROVIDER_ID`, SHA-256 snapshot integrity verification, offline queue `MAX = 20`, account isolation, `lastCloudSyncEpochMs` persistence *(unchanged in Phase 1)* | Uses `LocalSafNullSyncAdapter` by default | Deferred (separate Drive/Sync phase) |
| **Google Drive API Adapter** | `sync/GoogleDriveAppDataContractAdapter` | Contract hardened, disabled by default *(unchanged/not enabled in Phase 1)* | `IMPLEMENTED` *(not activated in Phase 1)* | Yes (deferred to Drive phase) |
| **Manual Drive / SAF Backup** | `ui/components/ConnectedServicesCard.kt` | `CreateDocument` / `OpenDocument`, `5 MB` cap, SHA-256 export checksums, CSV formula escaping | Active Today at Rp0 | **No** |

> **Critical Scope Distinction**: `AndroidCredentialManagerGateway` obtains an **OIDC ID Token** (`openid`, `profile`, `email`) for authentication only. **It does NOT grant a Google Drive OAuth access token** (`https://www.googleapis.com/auth/drive.appdata`) or Gemini Developer API quota. Both remain intentionally unactivated in Phase 1.

---

## 2. Google Cloud Project Setup Checklist

1. **Create or Select a Google Cloud Project**
   - Visit [Google Cloud Console](https://console.cloud.google.com/) and create a dedicated project (e.g., `cuya-daily-prod`).
   - Billing account is **not required** for basic Google Sign-In (`CredentialManager` / Google Identity Services) or basic Google Drive `appDataFolder` quota, though quota enforcement still applies.

2. **Configure the OAuth Consent Screen (`Google Auth Platform -> Branding / Audience / Data Access`)**
   - **User Type / Audience**: `External`. Keep publishing status in **Testing** with explicit developer/QA test users (up to `100` users) while testing locally; move to **In production** before wide Play release.
   - **App Name**: `CUYA DAILY`.
   - **Support Email & Developer Contact**: Owner email.
   - **App Domain Links**: Homepage and Privacy Policy URL matching your hosted `PRIVACY_POLICY` page.
   - **Minimal Scopes & Consent Prerequisites**:
     - For Sign-In only (Phase 1): `openid`, `.../auth/userinfo.email`, `.../auth/userinfo.profile` *(non-sensitive scopes; no Google restricted-scope review required)*.
     - **In-App Consent Prerequisite (`ConsentScope.GOOGLE_IDENTITY_PROFILE`)**: When the user taps *Sign in with Google* in Settings or Studio `#19`, `CuyaViewModel` only persists `GOOGLE_IDENTITY_PROFILE` to DataStore **after** Credential Manager + `verifyGoogleIdToken()` succeed; cancelled or failed sign-ins never flip consent to granted, and toggling `GOOGLE_IDENTITY_PROFILE` off in Studio `#19` immediately calls `disconnectGoogleAccount()` to clear Credential Manager state and revoke Keystore vault tokens.
     - **Only if later activating automatic Drive sync**: add `https://www.googleapis.com/auth/drive.appdata` *(requires `MULTI_DEVICE_SYNC` consent + `AuthorizationClient` flow + Google OAuth app verification beyond 100 test users if published broadly)*.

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

## 5A. Locally Verified vs. Live Google Authentication Boundary (Honest Status)

| Capability / Verification Step | Status | What Was Actually Verified vs. What Still Needs Owner + Real Device |
| :--- | :--- | :--- |
| **OIDC `RS256` + JWKS Signature & Claim Validation** (`GoogleOidcTokenVerifier.kt`) | **`IMPLEMENTED` · `LOCAL TEST PASSED`** | Verified on JVM (`IdentityAndPrivacyTest` — `8/8` tests inside `200/200` total suite) with real 2048-bit RSA keys, `SHA256withRSA`, JWKS `Cache-Control` caching & key rotation (`kid-1` -> `kid-2`), tamper/`alg=none`/wrong-key rejection, and loopback SSRF rejection. Uses an injected test JWKS fetcher locally — **live HTTPS fetch to `https://www.googleapis.com/oauth2/v3/certs` on-device is NOT tested yet**. |
| **Credential Manager Coordinator & Consent Hardening** (`GoogleIdentityCoordinator.kt`, `CuyaViewModel.kt`, `IntegrationReadiness.kt`) | **`IMPLEMENTED` · `LOCAL TEST PASSED`** | Verified with mock `GoogleCredentialGateway`: unconfigured/placeholder `CUYA_GOOGLE_WEB_CLIENT_ID` fails closed (`OwnerConfigurationRequired`), missing consent blocks sign-in (`ConsentRequired`), `GetCredentialUnsupportedException` & Play Services absence map to `UNSUPPORTED`, `GetCredentialInterruptedException`/`CancelledByUser` preserve local state, account switching/disconnect revokes both SIWG & Drive vault slots. |
| **Google Cloud OAuth Provisioning** (`CUYA_GOOGLE_WEB_CLIENT_ID` + Android OAuth SHA-1/SHA-256) | **`OWNER CONFIGURATION REQUIRED`** | Owner must create the GCP OAuth Consent Screen, Web Application Client ID (`CUYA_GOOGLE_WEB_CLIENT_ID`), and Android Client ID (`com.aistudio.cuyadaily.qxrptk` + Debug/Upload/Play Signing fingerprints) in Google Cloud Console and local gitignored `owner-integration.properties`. |
| **Real Play Services Bottom Sheet & Live OIDC Sign-In** (`QA-ID-01`, `QA-DASH-03`) | **`LIVE DEVICE TEST REQUIRED`** (`VERIFIED LIVE`: None yet) | Requires installing an owner-configured APK on a physical Android device with Google Play Services & a logged-in Google account to verify live `GetSignInWithGoogleOption` UI, live Google JWKS verification, Cancel, Offline, Switch Account, and Disconnect transitions. |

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
