# CUYA DAILY — Phase 4 First Release & Owner Activation Checkpoint (`v1.0.0` / `v1.8.0`)

- **Target Release**: **CUYA DAILY `v1.0.0`** (`versionCode = 1`, Engineering Milestone `v1.8.0`)
- **Package ID (`applicationId`)**: `com.aistudio.cuyadaily.qxrptk` | **Namespace**: `com.example`
- **Min / Target / Compile SDK**: `24` (Android 7.0+) / `36` / `36`
- **Distribution Strategy (`Strict Rp0`, Outside Google Play Store)**:
  1. **Official GitHub Releases**: `https://github.com/itsmecuya/CUYA-DAILY/releases`
  2. **Official CUYA Website**: `https://itsme-cuya-hub.vercel.app/`
- **Developer**: `SURYA ALFARIZKY — @ITSME.CUYA`
- **Release Readiness Decision (Honest Baseline)**: **`BLOCKED — OWNER ACTION REQUIRED`** *(Engineering codebase and automated verification pass cleanly; owner release keystore `cuya-release.jks`, GCP OAuth client ID & SHA fingerprints, live device QA across `82` scenarios, and explicit owner release authorization cannot be created or executed inside this cloud sandbox).*

---

## 1. Phase 4 Engineering Audit & Completed Work

1. **GitHub Releases Manifest Redirect Hardening (`AppReleaseDiscoveryEngine.kt`, `AppReleaseDiscoveryTest.kt`)**:
   - Audited `HttpsAppReleaseManifestTransport.fetchReleaseManifest()`: discovered that `github.com/itsmecuya/CUYA-DAILY/releases/...` asset downloads redirect (`302`) to `objects.githubusercontent.com` / `release-assets.githubusercontent.com`, which previously failed redirect origin validation.
   - Added `AppDistributionSpecs.isTrustedManifestRedirectUrl(sourceUrl, targetUrl)` permitting `objects.githubusercontent.com` and `release-assets.githubusercontent.com` **strictly** on redirects originating from `github.com/itsmecuya/CUYA-DAILY/releases/...` (while keeping `isTrustedManifestOriginUrl` strict for direct inputs, enforcing `verifyPublicHttpsHost` DNS SSRF checks on every hop, and adding `release-assets.githubusercontent.com` to `isTrustedApkDownloadUrl(..., allowGitHubCdnRedirectHost = true)`).
   - Expanded `AppReleaseDiscoveryTest.kt` to cover GitHub Releases CDN redirects, rejection of non-release GitHub redirects/chained CDN hops, untrusted `releaseNotesUrl` / `officialDownloadPageUrl`, and negative `apkSizeBytes`.
2. **Studio `#31` Full SHA-256 Visibility & Manual Download Confirmation (`ExpansionGovernanceScreens.kt`)**:
   - Replaced truncated 20-char SHA-256 display in `ExpansionGovernanceScreens.kt` with full 64-character lowercase monospace `apkSha256` output + `apkSizeBytes` display.
   - Added `open_discovered_release_download_button` (`>= 48.dp`) when `UPDATE_AVAILABLE` is returned, triggering `confirm_release_browser_dialog` (`AlertDialog`) reminding the user that CUYA DAILY never side-installs APKs inside the app and showing the exact official URL and full SHA-256 checksum prior to `launchTrustedOfficialReleasePage()` (`Intent.ACTION_VIEW`).
3. **Windows PowerShell Release Signing & GCP OAuth Procedures (`PRODUCTION_SIGNING_GUIDE.md`, `GOOGLE_IDENTITY_SETUP.md`, `OWNER_SETUP_GUIDE.md`)**:
   - Documented exact Windows PowerShell workflow for creating `$HOME\keys\cuyadaily\cuya-release.jks` outside Git, encrypting 2+ offline backups (BitLocker / VeraCrypt / 7-Zip AES-256), avoiding `\` escape pitfalls in `owner-integration.properties`, extracting public SHA-1/SHA-256 fingerprints (`keytool -list -v`), building fail-closed via `.\gradlew.bat :app:assembleRelease -PCUYA_REQUIRE_RELEASE_SIGNING=true`, verifying `CN=CUYA DAILY` (`apksigner verify --print-certs -v` & `aapt2 dump badging`), and writing `.apk.sha256` via `Get-FileHash -Algorithm SHA256`.
   - Documented exact Debug (`C5:0D:4B:63:10:7A:40:C2:06:97:6B:12:F2:A6:7C:30:80:A3:3E:4D` / `7D:23:D2:A1:07:03:85:04:D4:90:70:10:8E:C2:AC:4B:D6:54:D8:3F:10:86:CE:EC:EC:A9:9C:FA:61:D4:67:07`) vs Owner Release (`<OWNER_RELEASE_SHA1>` / `<OWNER_RELEASE_SHA256>`) separation for Google Cloud OAuth + `drive.appdata`-only scope.
4. **Website Repository Boundary Audit (`REMOTE_UPDATE_AND_PUBLISHING.md`)**:
   - Verified `/public` in this workspace contains only `assets/` — **website source for `https://itsme-cuya-hub.vercel.app/` is not in this repository**. Documented the exact download card, full SHA-256 UI, sideload continuity instructions, and `AppReleaseManifest` JSON schema for the separate Vercel website repo with zero fabricated hashes.
5. **Reconciled Physical Device QA Sessions (`FIELD_QA_CHECKLIST.md`)**:
   - Corrected `open_official_website_release_button` testTag in `QA-REL-04`, updated `QA-REL-05` for full SHA-256 + browser confirmation dialog, reconciled total count accurately to **`82` scenarios across `19` categories**, and organized them into **3 practical owner sessions** (Session 1: `36` Offline/Studios, Session 2: `21` Release APK/Backup/CDN, Session 3: `25` Live Google Identity/Drive/AI).
6. **Preserved Workspace Integrity**:
   - `LICENSE` untouched (`LICENSE SELECTION PENDING`).
   - `applicationId`, `namespace`, DataStore `schemaVersion = 1`, `signingConfigs.debugConfig`, all 38 Studios, and `Rp0` local operation 100% preserved.

---

## 2. Phase 4 Verified Command Baseline

| Verification Check | Result | Measured Details |
| :--- | :--- | :--- |
| **`compile_applet`** (`assembleDebug`) | **PASS** | Compiles cleanly after all Phase 4 Kotlin & UI edits |
| **`./gradlew :app:testDebugUnitTest :app:verifyIndependentReleaseReadiness --rerun-tasks --console=plain`** | **PASS** | **`224/224`** unit tests across **`28` XML suites** (`0` errors, `0` failures, `0` skipped); readiness confirms `debugConfig_sandbox`, `uploadKeystoreInsideRepo=false`, no provisioned OAuth/CDN secrets |
| **`./gradlew :app:lintDebug --console=plain`** | **PASS** | **`0` errors**, `55` warnings, `1` hint |
| **`./gradlew :app:assembleRelease -PCUYA_REQUIRE_RELEASE_SIGNING=true --console=plain`** | **PASS (Fail-Closed Guard)** | Exits `1` with `GradleException` when `CUYA_UPLOAD_*` release keystore is absent |
| **Static Security Scan (`app/src/main/`)** | **CLEAN** | Zero `REQUEST_INSTALL_PACKAGES`, zero Firebase SDKs, zero `signInAnonymously`, zero `requestOfflineAccess`, zero `drive.file`/`drive.readonly`, zero active `http://` endpoints, zero hardcoded keys |
| **Live OAuth / Drive / Release APK Signing / Physical Device QA (`82` scenarios)** | **`BLOCKED — OWNER ACTION REQUIRED` / `NOT RUN`** | Zero `.git` metadata, zero physical device/ADB, zero owner keystore, and zero GCP Web Client ID in cloud sandbox |
