# CUYA DAILY — Master Owner Setup Guide (`v1.8.0`)

Welcome! This guide gives the **project owner** a single, plain-language checklist to take **CUYA DAILY** (`com.aistudio.cuyadaily.qxrptk`) from its clean **Rp0 offline-first default** to optionally enabled external integrations when you are ready.

> **Important Guarantee**: None of these external services are activated in the repository or sandbox, and **zero credentials, API keys, or private signing keys** are shipped inside this codebase. Without completing any step below, all **21 core lessons**, **64 quizzes**, **Knowledge Map**, **Decision Simulator**, **38 Expansion Studios**, **Rp0 deterministic local AI**, and **SAF Backup/Restore** continue to run 100% offline.

---

## 1. Quick Decision: Do You Need Each Service?

| Service in `Settings -> Connected Services` | Default Status in Unprovisioned Build | Cost Governance Tag | Required? | Dedicated Guide |
| :--- | :--- | :--- | :---: | :--- |
| **1. Google Identity (Passwordless Sign-In)** | `Not configured` | `ZERO-COST VERIFIED` | No | [`GOOGLE_IDENTITY_SETUP.md`](./GOOGLE_IDENTITY_SETUP.md) |
| **2. Google Drive (`appDataFolder` API)** | `Not configured` | `FREE TIER WITH LIMITS` *(Manual SAF = `ZERO-COST VERIFIED`)* | No | [`GOOGLE_IDENTITY_SETUP.md`](./GOOGLE_IDENTITY_SETUP.md) |
| **3. Gemini Official API (BYO Key / Proxy)** | `Disabled by user` *(or `Not configured`)* | `LOCAL ALTERNATIVE AVAILABLE` / `POTENTIAL BILLING RISK` *(if proxy)* | No | [`AI_PROVIDER_SETUP.md`](./AI_PROVIDER_SETUP.md) |
| **4. Other AI Providers (OpenAI-Compatible)** | `Disabled by user` | `PAYMENT METHOD REQUIRED` / `PAID — NOT APPROVED` | No | [`AI_PROVIDER_SETUP.md`](./AI_PROVIDER_SETUP.md) |
| **5. Multi-Device Cloud Sync (`SyncEngineCoordinator`)** | `Disabled by user` / `Not configured` | `LOCAL ALTERNATIVE AVAILABLE` *(SAF)* / `OWNER DECISION REQUIRED` | No | [`GOOGLE_IDENTITY_SETUP.md`](./GOOGLE_IDENTITY_SETUP.md) |
| **6. Dynamic Content CDN (`Studio #31`)** | `Not configured` | `FREE TIER WITH LIMITS` *(GitHub/Cloudflare Pages)* | No | [`REMOTE_UPDATE_AND_PUBLISHING.md`](./REMOTE_UPDATE_AND_PUBLISHING.md) |
| **7. Trusted Publisher Public Key (`ECDSA P-256`)** | `Not configured` | `ZERO-COST VERIFIED` | No | [`REMOTE_UPDATE_AND_PUBLISHING.md`](./REMOTE_UPDATE_AND_PUBLISHING.md) |
| **8. Production APK Release Signing (`GitHub + Website`)** | `Not configured` *(uses `debugConfig_sandbox`)* | `ZERO-COST VERIFIED` *(Rp0 independent APK distribution)* | Release only | [`PRODUCTION_SIGNING_GUIDE.md`](./PRODUCTION_SIGNING_GUIDE.md) |

---

## 2. Where Each Kind of Configuration Lives (Never Mix Them Up!)

CUYA DAILY separates configuration into **three strict security tiers**:

| Tier | Examples | Where It Goes | Safe Inside Git? |
| :--- | :--- | :--- | :--- |
| **Public Build-Time Non-Secrets** (`BuildConfig`) | `CUYA_GOOGLE_WEB_CLIENT_ID`, `CUYA_CDN_MANIFEST_URL`, `CUYA_APP_RELEASE_MANIFEST_URL`, `CUYA_TRUSTED_PUB_KEY_ID`, `CUYA_TRUSTED_PUB_KEY_B64` | Gitignored `owner-integration.properties` on your local machine, env vars, or CI variables | Template (`owner-integration.properties.example`) YES; active local file **NO** |
| **Owner Build Signing Secrets** | `CUYA_UPLOAD_STORE_FILE`, `CUYA_UPLOAD_STORE_PASSWORD`, `CUYA_UPLOAD_KEY_ALIAS`, `CUYA_UPLOAD_KEY_PASSWORD`, `.jks` keystore, offline ECDSA P-256 **private** key | Stored **outside** the repository folder (`~/keys/cuyadaily/...`), encrypted CI secrets, or hardware key/password manager | **NEVER** |
| **User / Runtime Credentials on Device** | Google OAuth ID Token, Gemini Developer API Key, OpenAI-compatible Bearer Token | Entered inside the app (**Settings -> Connected Services** or **Studio #19 -> Keystore Vault**) and encrypted with `AES/GCM/NoPadding` (`cuya_daily_oauth_vault_v1`) | **NEVER** (also excluded from JSON backups & Auto Backup) |

---

## 3. Recommended Step-by-Step Owner Activation Order

Follow this order on your trusted workstation:

### Step 1 — Prepare Your Local Owner Config File
```bash
cp owner-integration.properties.example owner-integration.properties
```
Verify `owner-integration.properties` is ignored by Git (already listed in `.gitignore`). Never commit it. `OwnerIntegrationConfig` (`app/src/main/java/com/example/integrations/OwnerIntegrationConfig.kt`) automatically rejects placeholder values like `YOUR_...`, `placeholder`, `http://`, or malformed public keys so invalid templates can never silently pass as valid.

### Step 2 — Run Full Local Quality Checks First
Before configuring any external accounts, confirm the baseline passes on your workstation (Phase 4 verified baseline: `224/224` JVM unit tests across `28` suites, `0` errors / `55` warnings / `1` hint in `:app:lintDebug`, `:app:verifyIndependentReleaseReadiness` PASS, and clean `compile_applet` / `:app:assembleDebug`). On **Windows PowerShell**, use `.\gradlew.bat`; on macOS/Linux, use `./gradlew`:
```bash
./gradlew :app:testDebugUnitTest :app:verifyIndependentReleaseReadiness --rerun-tasks --console=plain
./gradlew :app:lintDebug --console=plain
./gradlew :app:assembleDebug --console=plain
```

### Step 3 — Activate Optional Integrations One at a Time
1. **Independent Signed APK Release Signing (GitHub Releases + Official Website — `Rp0`)**: follow [`PRODUCTION_SIGNING_GUIDE.md`](./PRODUCTION_SIGNING_GUIDE.md) (complete Windows PowerShell guide) to create `$HOME\keys\cuyadaily\cuya-release.jks` outside Git, back it up encrypted in 2+ offline places, set `CUYA_UPLOAD_*` using forward slashes, build via `.\gradlew.bat :app:assembleRelease -PCUYA_REQUIRE_RELEASE_SIGNING=true`, verify via `apksigner verify --print-certs` & `aapt2`, and generate `.sha256` checksums via `Get-FileHash -Algorithm SHA256`. *(Google Play Store & Play Console are NOT used.)*
2. **Google Identity & Google Drive `appDataFolder` Backup** *(if you want Google Sign-In and optional encrypted cloud backup)*: follow [`GOOGLE_IDENTITY_SETUP.md`](./GOOGLE_IDENTITY_SETUP.md). `RS256` JWKS verification (`GoogleOidcTokenVerifier`), Play Services detection, atomic `GOOGLE_IDENTITY_PROFILE` consent persistence, separate `AuthorizationClient` (`https://www.googleapis.com/auth/drive.appdata` only), Keystore token isolation (`DRIVE_APPDATA_VAULT_PROVIDER_ID`), and `12`-state `DriveBackupCoordinator` + confirmation restore modal are locally verified (`UNIT TESTED` / `LOCALLY VERIFIED`), while live Google OAuth sign-in & Drive `appDataFolder` calls still require enabling **Google Drive API** in GCP, setting `CUYA_GOOGLE_WEB_CLIENT_ID` plus SHA-1/SHA-256 fingerprints from **debug** (`C5:0D:4B:...`) and **owner independent release APK** keystores (`OWNER CONFIGURATION REQUIRED`), and executing `QA-ID-01..10` + `QA-DRV-01..10` on a real Android device (`LIVE DEVICE TEST REQUIRED`).
3. **Dynamic Content CDN & App Release Discovery (`Studio #31`)** *(if publishing JSON lesson/case packs or hosting `CUYA_APP_RELEASE_MANIFEST_URL` on `https://itsme-cuya-hub.vercel.app/` / GitHub Releases)*: follow [`REMOTE_UPDATE_AND_PUBLISHING.md`](./REMOTE_UPDATE_AND_PUBLISHING.md).
4. **AI Providers (`Studio #19`)** *(if testing user BYO keys or evaluating an owner-hosted proxy)*: read [`AI_PROVIDER_SETUP.md`](./AI_PROVIDER_SETUP.md) carefully, including cost/billing risks if considering keyless end-user AI.

### Step 4 — Verify Honest Statuses & Disclosures Inside the App
Open **Settings -> Connected Services -> Integration Readiness Dashboard**. You will see all **8 services** evaluated live via `IntegrationReadinessEvaluator` using strictly **8 honest states** alongside explicit **Data accessed**, **Offline behavior**, **Cost**, and **Disconnect** disclosures:
- **Not configured** (`NOT_CONFIGURED`) — Build config or optional backend is empty (`Rp0` fallback intact).
- **Ready for configuration** (`READY_FOR_CONFIGURATION`) — Build value or Keystore entry is valid, waiting for live verification (`Sign In`, Studio `#19` **Test Live Connection**, or signed release verification).
- **Connected & verified** (`CONNECTED`) — Verified in-session (active OAuth session, live `PROVIDER_SUCCESS` AI call, verified CDN manifest fetch, or confirmed sync report).
- **Authorization required** (`PERMISSION_REQUIRED`) — Config exists, but the corresponding `ConsentScope` in `ConsentLedger` is turned off.
- **Connection error** (`ERROR`) — Placeholder/invalid config, revoked credential, expired token, or failed live call.
- **Disabled by user** (`DISABLED`) — Intentionally turned off by user preference (e.g., AI companion off, Local-Only mode).
- **Unsupported** (`UNSUPPORTED`) — Device or Play Services environment lacks Credential Manager support.
- **Blocked by cost/policy** (`BLOCKED_BY_COST_OR_POLICY`) — Blocked by strict `Rp0` policy or provider billing/HTTP `402` guardrail; local fallback remains active.

### Step 5 — Run Physical Device QA Before Any Public Release
Run every test in [`FIELD_QA_CHECKLIST.md`](./FIELD_QA_CHECKLIST.md) (`82` scenarios organized into 3 practical sessions), especially:
- 3 GB RAM cold-start and heavy navigation (`QA-MEM-01`, `QA-MEM-02`),
- R8-minified APK smoke testing (`isMinifyEnabled = true`) & APK signature / SHA-256 / upgrade DataStore preservation (`QA-REL-01..08`),
- Offline airplane mode verification across all **38 Expansion Studios**, and
- Live checks for whichever optional integrations you activated.

---

## 4. Reference Links Across Documentation
- [`PHASE4_FIRST_RELEASE_CHECKPOINT.md`](./PHASE4_FIRST_RELEASE_CHECKPOINT.md) — Phase 4 audit status, Windows PowerShell checklist & honest release blockers.
- [`INTEGRATION_ROADMAP.md`](./INTEGRATION_ROADMAP.md) — Architecture matrix & full 7-tag **Cost Governance Classification**.
- [`GOOGLE_IDENTITY_SETUP.md`](./GOOGLE_IDENTITY_SETUP.md) — Google Cloud Console, Credential Manager, OIDC claim checks, Debug vs Release SHA fingerprints & Drive API paths.
- [`AI_PROVIDER_SETUP.md`](./AI_PROVIDER_SETUP.md) — OAuth vs Consumer Subscription vs Gemini API vs BYO Key vs Backend Proxy analysis & Studio `#19` live test button.
- [`REMOTE_UPDATE_AND_PUBLISHING.md`](./REMOTE_UPDATE_AND_PUBLISHING.md) — ECDSA P-256 signing, GitHub Releases SOP, Official Website `AppReleaseManifest` spec & Rp0 quota audit.
- [`PRODUCTION_SIGNING_GUIDE.md`](./PRODUCTION_SIGNING_GUIDE.md) — Windows PowerShell & Bash independent release keystore creation, encrypted backups, `-PCUYA_REQUIRE_RELEASE_SIGNING=true`, R8/ProGuard, `apksigner` & `Get-FileHash` SHA-256 checklist.
- [`FIELD_QA_CHECKLIST.md`](./FIELD_QA_CHECKLIST.md) — `82` physical device test scenarios across 3 owner QA sessions.
