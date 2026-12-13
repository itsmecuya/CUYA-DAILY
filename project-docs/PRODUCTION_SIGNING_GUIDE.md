# CUYA DAILY — Independent Release APK Signing & R8 Guide (`v1.8.0` Phase 4)

**CUYA DAILY** (`com.aistudio.cuyadaily.qxrptk`) is distributed independently at **Rp0** via:
1. **Official GitHub Releases**: `https://github.com/itsmecuya/CUYA-DAILY/releases`
2. **Official CUYA Website**: `https://itsme-cuya-hub.vercel.app/`

Google Play Store publication and Play App Signing are **NOT planned**. Every official public release is a **signed Android APK** built cleanly on the owner's workstation with R8 enabled and verified by SHA-256 checksum. *(`.aab` remains strictly optional for future use and is not a current deliverable.)*

> **Phase 4 Honest Activation Status**: **`BLOCKED — OWNER ACTION REQUIRED`**. The external release keystore (`$HOME\keys\cuyadaily\cuya-release.jks`) does not exist in this repository or cloud sandbox (`HAS_PRODUCTION_UPLOAD_SIGNING = false`, `SIGNING_MODE_LABEL = "debugConfig_sandbox"`). Follow the **Windows PowerShell** workflow below on your own trusted workstation before cutting `v1.0.0`.

---

## 1. Current Gradle Signing & Guard Audit (`app/build.gradle.kts`)

| Configuration | Current State in Repository | Purpose | Public APK Eligible? |
| :--- | :--- | :--- | :---: |
| **`applicationId` / `namespace`** | `com.aistudio.cuyadaily.qxrptk` / `com.example` | Fixed package identity & resource namespace | — |
| **`signingConfigs.debugConfig`** | Uses `./debug.keystore` (`android` / `androiddebugkey`) | Sandbox testing, debug builds, and fallback local QA | **NO — NEVER distribute publicly** |
| **`signingConfigs.uploadRelease`** | Created **only when** all 4 `CUYA_UPLOAD_*` properties are non-empty **and** the external keystore exists on disk | Signs official release APKs with the owner's permanent independent release key | **YES** |
| **`-PCUYA_REQUIRE_RELEASE_SIGNING=true`** | Opt-in fail-closed `gradle.taskGraph.whenReady` guard | Throws `GradleException` if `assembleRelease` / `packageRelease` / `bundleRelease` runs without valid external `uploadRelease` or with a keystore inside the repo | **Enforced for official releases** |
| **`:app:verifyIndependentReleaseReadiness`** | Registered `verification` task | Prints honest `Signing mode`, keystore containment status, and `CUYA_APP_RELEASE_MANIFEST_URL` status without leaking secrets | Verification check |
| **`buildTypes.release`** | `isMinifyEnabled = true`, `isShrinkResources = true`, `proguard-rules.pro` (`R8`) | Shrinks code/resources cleanly and runs `:app:lintVitalRelease` | **YES** *(when paired with `uploadRelease`)* |
| **`BuildConfig.SIGNING_MODE_LABEL`** | `"debugConfig_sandbox"` (default) or `"uploadRelease"` | Displayed transparently in **Studio #31** (`Data Ownership, Archive & Updates`) | Honest runtime truth |

> **Critical Policy**: Never alter `debug.keystore` or `signingConfigs.debugConfig`, never remove `isMinifyEnabled = true`, and never commit `.jks`, `.keystore`, `.p12`, `.pk8`, `.key`, `*.apk`, `*.aab`, `*.sha256`, `*.idsig`, `keystore.properties`, or `owner-integration.properties` to Git.

---

## 2. Windows PowerShell — Permanent Release Keystore Creation (Recommended Owner Workflow)

> **CRITICAL UPGRADE RULE**: Because CUYA DAILY is distributed directly as a signed APK (without Play App Signing key reset), **Android enforces that every future APK update has the exact same signing certificate as the installed app**. If you lose this keystore or switch signing keys later, existing users **cannot upgrade in place** and must uninstall first (risking loss of local Jetpack DataStore progress unless backed up first!).

Open **Windows PowerShell** inside your local CUYA DAILY repository folder and create your single permanent release keystore **outside** the repository folder (`$HOME\keys\cuyadaily\`):

```powershell
# 1. Create the external directory outside Git (for example C:\Users\<YOU>\keys\cuyadaily)
$KeyDir = "$HOME\keys\cuyadaily"
New-Item -ItemType Directory -Force -Path $KeyDir | Out-Null

# Confirm it is outside your repository path
Resolve-Path $KeyDir

# 2. Verify Java keytool is available (uses JDK 17+ bundled with Android Studio or JAVA_HOME)
keytool -version

# 3. Generate permanent RSA-2048 release keystore (prompts interactively so passwords stay out of terminal history)
keytool -genkeypair -v `
  -keystore "$KeyDir\cuya-release.jks" `
  -alias cuya_release `
  -keyalg RSA `
  -keysize 2048 `
  -validity 10000
```

When prompted by `keytool`:
- Enter a **strong, unique keystore password** and **key password** and save both immediately in a password manager (Bitwarden, 1Password, KeePassXC, etc.) — **never** paste passwords into AI chat or Git commits.
- Fill the Distinguished Name fields cleanly (e.g., `First and last name`: `CUYA DAILY`, `Organizational Unit`: `Android Release`, `Organization`: `CUYA`, `City`: `Bandar Lampung`, `State`: `Lampung`, `Country`: `ID`).

### Mandatory Encrypted Backup Procedure (Before Building or Publishing!)
1. Copy `cuya-release.jks` to **at least two physically separate encrypted locations**:
   - **Location A**: Encrypted offline USB drive (Windows **BitLocker To Go**, **VeraCrypt**, or **7-Zip AES-256** encrypted `.7z` archive with filename header encryption).
   - **Location B**: Offline password-manager secure file attachment or a second encrypted cold backup drive.
2. Extract and record your public **SHA-1** and **SHA-256** fingerprints (safe to inspect; never share the `.jks` file itself):
   ```powershell
   keytool -list -v -keystore "$HOME\keys\cuyadaily\cuya-release.jks" -alias cuya_release
   ```

*(Linux/macOS equivalent uses `mkdir -p ~/keys/cuyadaily && chmod 700 ~/keys/cuyadaily` and `~/keys/cuyadaily/cuya-release.jks`.)*

---

## 3. Supplying `owner-integration.properties` Safely in Windows PowerShell

First, confirm `.gitignore` blocks all sensitive artifacts (run inside repo root if `.git` is present):
```powershell
git check-ignore -v owner-integration.properties ReleaseTemp.jks release-artifacts/test.apk release-artifacts/test.sha256
```

Create `owner-integration.properties` from the tracked template without putting passwords in PowerShell command lines or scripts:
```powershell
Copy-Item owner-integration.properties.example owner-integration.properties
notepad owner-integration.properties
```

> **Windows `.properties` Path Rule (IMPORTANT)**: Inside Java `.properties` files, backslashes `\` act as escape characters! Always write `CUYA_UPLOAD_STORE_FILE` using **forward slashes (`/`)** on Windows:

```properties
# owner-integration.properties (gitignored; local workstation only — NEVER commit!)
CUYA_UPLOAD_STORE_FILE=C:/Users/YOUR_WINDOWS_USER/keys/cuyadaily/cuya-release.jks
CUYA_UPLOAD_KEY_ALIAS=cuya_release
CUYA_UPLOAD_STORE_PASSWORD=<your-strong-store-password>
CUYA_UPLOAD_KEY_PASSWORD=<your-strong-key-password>

# Optional (populate only after configuring Google Cloud Console or static release manifest):
# CUYA_GOOGLE_WEB_CLIENT_ID=1234567890-abcdefg123456.apps.googleusercontent.com
# CUYA_APP_RELEASE_MANIFEST_URL=https://itsme-cuya-hub.vercel.app/cuya-daily-release.json
```

Alternatively, supply `CUYA_UPLOAD_STORE_PASSWORD` and `CUYA_UPLOAD_KEY_PASSWORD` strictly in your current PowerShell session via `Read-Host -AsSecureString` / `$env:CUYA_UPLOAD_STORE_PASSWORD` if you prefer not to store them in `owner-integration.properties`.

---

## 4. Building, Signing & Verifying the Official Release APK (Windows PowerShell, `Rp0`)

Building locally on your workstation keeps CI costs at **Rp0** and ensures your release keystore never leaves your machine:

```powershell
# 1. Verify unit suite, readiness report, and fail-closed config (expected: Signing mode = uploadRelease)
.\gradlew.bat :app:testDebugUnitTest :app:verifyIndependentReleaseReadiness --rerun-tasks --console=plain

# 2. Build the R8-minified signed APK with fail-closed release signing enforcement
.\gradlew.bat :app:assembleRelease -PCUYA_REQUIRE_RELEASE_SIGNING=true --console=plain

# 3. Copy APK + R8 mapping into gitignored local staging folder
New-Item -ItemType Directory -Force -Path release-artifacts | Out-Null
Copy-Item app\build\outputs\apk\release\app-release.apk release-artifacts\CUYA-DAILY-v1.0.0-vc1-release.apk -Force
Copy-Item app\build\outputs\mapping\release\mapping.txt release-artifacts\CUYA-DAILY-v1.0.0-vc1-mapping.txt -Force

# 4. Verify APK signature & confirm signer is CN=CUYA DAILY (NEVER CN=Android Debug)
$BuildToolsDir = Get-ChildItem "$env:LOCALAPPDATA\Android\Sdk\build-tools" | Sort-Object Name -Descending | Select-Object -First 1
& "$($BuildToolsDir.FullName)\apksigner.bat" verify --print-certs -v release-artifacts\CUYA-DAILY-v1.0.0-vc1-release.apk

# 5. Verify package ID, versionCode, versionName, and minSdk inside the built APK
& "$($BuildToolsDir.FullName)\aapt2.exe" dump badging release-artifacts\CUYA-DAILY-v1.0.0-vc1-release.apk | Select-String "package:|sdkVersion:"

# 6. Compute official SHA-256 checksum & write .sha256 file (UTF-8)
$ApkPath = "release-artifacts\CUYA-DAILY-v1.0.0-vc1-release.apk"
$Sha256 = (Get-FileHash $ApkPath -Algorithm SHA256).Hash.ToLower()
"$Sha256  CUYA-DAILY-v1.0.0-vc1-release.apk" | Set-Content -Encoding utf8 "$ApkPath.sha256"
Get-Content "$ApkPath.sha256"
```

*Expected APK metadata verification checks*:
- `apksigner verify`: `Verified using v2 scheme (APK Signature Scheme v2): true`, `Verified using v3 scheme: true`, signer SHA-256 matches `cuya-release.jks` (`keytool -list -v`), **no `CN=Android Debug`**.
- `aapt2 dump badging`: `package: name='com.aistudio.cuyadaily.qxrptk' versionCode='1' versionName='1.0.0'`, `sdkVersion:'24'`.
- *Bash/Linux note*: equivalent commands use `./gradlew :app:assembleRelease -PCUYA_REQUIRE_RELEASE_SIGNING=true`, `$ANDROID_SDK_ROOT/build-tools/*/apksigner verify --print-certs -v`, and `sha256sum`. Optional `.aab` support (`:app:bundleRelease -PCUYA_REQUIRE_RELEASE_SIGNING=true`) remains intact for future needs, though not required for GitHub Releases or website distribution.

---

## 5. Versioning Policy (`versionCode` & `versionName`)

- **`versionCode`** (`app/build.gradle.kts`): Strictly monotonic increasing integer (`1`, `2`, `3`, ...). Increment on **every** public APK release so Android allows in-place upgrades and `AppReleaseDiscoveryCoordinator` anti-rollback accepts the newer `AppReleaseManifest`.
- **`versionName`**: Semantic `MAJOR.MINOR.PATCH` string (`"1.0.0"` in Gradle currently).
- Both dynamic content pack manifests (`Studio #31`) and `AppReleaseManifest` validate against `BuildConfig.VERSION_CODE`.

---

## 6. Final Pre-Release Sign-Off Checklist (GitHub Releases + Official Website)

- [ ] `/LICENSE` explicitly chosen and verified before wide public release (preserve unchanged until owner decision).
- [ ] `$HOME\keys\cuyadaily\cuya-release.jks` created outside Git & backed up in 2+ offline encrypted locations.
- [ ] `CUYA_UPLOAD_*` configured locally using forward slashes (`BuildConfig.HAS_PRODUCTION_UPLOAD_SIGNING == true` & `BuildConfig.SIGNING_MODE_LABEL == "uploadRelease"`).
- [ ] Built with `.\gradlew.bat :app:assembleRelease -PCUYA_REQUIRE_RELEASE_SIGNING=true`, verified via `apksigner verify --print-certs` (no `Android Debug`), `aapt2` metadata check (`com.aistudio.cuyadaily.qxrptk`, `versionCode 1`, `minSdk 24`), and PowerShell `Get-FileHash -Algorithm SHA256`.
- [ ] Release keystore SHA-1 & SHA-256 added to Google Cloud Android OAuth client (`com.aistudio.cuyadaily.qxrptk`) if Google Sign-In / Drive `appDataFolder` is enabled.
- [ ] `release-artifacts\CUYA-DAILY-v1.0.0-vc1-mapping.txt` archived safely by owner for R8 crash deobfuscation.
- [ ] Executed physical device QA (`82` scenarios in [`FIELD_QA_CHECKLIST.md`](./FIELD_QA_CHECKLIST.md), including `QA-REL-01..08`, `QA-ID-01..10`, `QA-DRV-01..10`).
- [ ] Explicitly authorized and published signed `.apk` + `.sha256` on **GitHub Releases** and **Official Website (`https://itsme-cuya-hub.vercel.app/`)** following [`REMOTE_UPDATE_AND_PUBLISHING.md`](./REMOTE_UPDATE_AND_PUBLISHING.md).
