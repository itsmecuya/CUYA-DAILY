# CUYA DAILY — Independent Release APK Signing & R8 Guide (`v1.8.0` Phase 3)

**CUYA DAILY** (`com.aistudio.cuyadaily.qxrptk`) is distributed independently at **Rp0** via:
1. **Official GitHub Releases**: `https://github.com/itsmecuya/CUYA-DAILY/releases`
2. **Official CUYA Website**: `https://itsme-cuya-hub.vercel.app/`

Google Play Store publication and Play App Signing are **NOT planned**. Every official public release is a **signed Android APK** built cleanly on the owner's workstation with R8 enabled and verified by SHA-256 checksum. *(`.aab` remains strictly optional for future use and is not a current deliverable.)*

---

## 1. Current Gradle Signing & Guard Audit (`app/build.gradle.kts`)

| Configuration | Current State in Repository | Purpose | Public APK Eligible? |
| :--- | :--- | :--- | :---: |
| **`applicationId` / `namespace`** | `com.aistudio.cuyadaily.qxrptk` / `com.example` | Fixed package identity & resource namespace | — |
| **`signingConfigs.debugConfig`** | Uses `./debug.keystore` (`android` / `androiddebugkey`) | Sandbox testing, debug builds, and fallback local QA | **NO — NEVER distribute publicly** |
| **`signingConfigs.uploadRelease`** | Created **only when** all 4 `CUYA_UPLOAD_*` properties are non-empty **and** the external keystore exists on disk | Signs official release APKs with the owner's permanent independent release key | **YES** |
| **`-PCUYA_REQUIRE_RELEASE_SIGNING=true`** | Opt-in fail-closed `gradle.taskGraph.whenReady` guard | Throws `GradleException` if `assembleRelease` / `packageRelease` runs without valid external `uploadRelease` or with a keystore inside the repo | **Enforced for official releases** |
| **`:app:verifyIndependentReleaseReadiness`** | Registered `verification` task | Prints honest `Signing mode`, keystore containment status, and `CUYA_APP_RELEASE_MANIFEST_URL` status without leaking secrets | Verification check |
| **`buildTypes.release`** | `isMinifyEnabled = true`, `isShrinkResources = true`, `proguard-rules.pro` (`R8`) | Shrinks code/resources cleanly and runs `:app:lintVitalRelease` | **YES** *(when paired with `uploadRelease`)* |
| **`BuildConfig.SIGNING_MODE_LABEL`** | `"debugConfig_sandbox"` (default) or `"uploadRelease"` | Displayed transparently in **Studio #31** (`Data Ownership, Archive & Updates`) | Honest runtime truth |

> **Critical Policy**: Never alter `debug.keystore` or `signingConfigs.debugConfig`, never remove `isMinifyEnabled = true`, and never commit `.jks`, `.keystore`, `.p12`, `.pk8`, `.key`, `*.apk`, `*.aab`, `*.sha256`, `keystore.properties`, or `owner-integration.properties` to Git.

---

## 2. Step-by-Step Independent Release Keystore Creation (Owner Workstation Only)

> **CRITICAL UPGRADE RULE**: Because CUYA DAILY is distributed directly as a signed APK (without Play App Signing key reset), **Android enforces that every future APK update has the exact same signing certificate as the installed app**. If you lose this keystore or switch signing keys later, existing users **cannot upgrade in place** and must uninstall first (risking loss of local Jetpack DataStore progress unless backed up first!).

Create your single permanent release keystore **outside** the repository folder (for example in `~/keys/cuyadaily/`):

```bash
mkdir -p ~/keys/cuyadaily
chmod 700 ~/keys/cuyadaily

keytool -genkeypair -v \
  -keystore ~/keys/cuyadaily/cuya-release.jks \
  -alias cuya_release \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000
```

When prompted:
- Use a **strong unique keystore password** and **key password** stored immediately in an encrypted password manager — **never** paste passwords into AI chat or Git commits.
- Record your Distinguished Name fields cleanly (`CN=CUYA DAILY`, `O=CUYA`, `C=ID`).

### Backup & Recovery Rules (Mandatory Before First Release!)
1. Back up `~/keys/cuyadaily/cuya-release.jks` in **at least two** physically separate encrypted locations (e.g., encrypted offline USB drive + encrypted vault).
2. Extract and record its **SHA-1** and **SHA-256** fingerprints for:
   - Google Cloud Android OAuth Client (see [`GOOGLE_IDENTITY_SETUP.md`](./GOOGLE_IDENTITY_SETUP.md)), and
   - Public signing-certificate transparency on GitHub Releases & `https://itsme-cuya-hub.vercel.app/`:
   ```bash
   keytool -list -v -keystore ~/keys/cuyadaily/cuya-release.jks -alias cuya_release
   ```

---

## 3. Supplying Release Keystore Properties Safely

Verify `.gitignore` excludes `owner-integration.properties`, `keystore.properties`, `*.jks`, `*.keystore`, `*.p12`, `*.pk8`, `*.key`, `*.apk`, `*.aab`, `*.sha256`, `*.idsig`, and `release-artifacts/`.

```properties
# owner-integration.properties (gitignored; store outside Git!)
CUYA_UPLOAD_STORE_FILE=/absolute/path/outside/repo/keys/cuyadaily/cuya-release.jks
CUYA_UPLOAD_STORE_PASSWORD=<your-strong-store-password>
CUYA_UPLOAD_KEY_ALIAS=cuya_release
CUYA_UPLOAD_KEY_PASSWORD=<your-strong-key-password>
```

You can also pass these via OS environment variables (`export CUYA_UPLOAD_STORE_FILE=...`) or `-PCUYA_UPLOAD_*` Gradle flags so CI runners (if ever used later) never write secrets to disk.

---

## 4. Building, Signing & Verifying the Official Release APK (`Rp0` Local Workflow)

Using your workstation avoids burning GitHub Actions minutes or leaking signing keys to third-party build caches:

1. Verify signing config & unit suite:
   ```bash
   ./gradlew :app:testDebugUnitTest :app:verifyIndependentReleaseReadiness --rerun-tasks --console=plain
   ```
2. Build the R8-minified signed APK with **fail-closed release signing enforcement**:
   ```bash
   ./gradlew :app:assembleRelease -PCUYA_REQUIRE_RELEASE_SIGNING=true --console=plain
   ```
   *(Confirmed verified in Phase 3: running this flag without `CUYA_UPLOAD_*` or with a keystore inside the repo aborts immediately with `GradleException`.)*
3. Copy and rename the verified APK into a local staging folder (never committed to Git):
   ```bash
   mkdir -p release-artifacts
   cp app/build/outputs/apk/release/app-release.apk release-artifacts/CUYA-DAILY-v1.8.0-release.apk
   cp app/build/outputs/mapping/release/mapping.txt release-artifacts/CUYA-DAILY-v1.8.0-mapping.txt
   ```
4. **Verify APK signature & confirm it is NOT signed by `Android Debug`**:
   ```bash
   $ANDROID_SDK_ROOT/build-tools/*/apksigner verify --print-certs -v release-artifacts/CUYA-DAILY-v1.8.0-release.apk
   ```
   Check that the signer certificate SHA-256 matches your `cuya-release.jks` fingerprint (`CN=CUYA DAILY`, never `CN=Android Debug`) and v2/v3 APK Signature Scheme is active.
5. **Generate the official SHA-256 checksum file**:
   ```bash
   (cd release-artifacts && sha256sum CUYA-DAILY-v1.8.0-release.apk > CUYA-DAILY-v1.8.0-release.apk.sha256)
   cat release-artifacts/CUYA-DAILY-v1.8.0-release.apk.sha256
   ```

*(Optional future `.aab` support remains intact via `:app:bundleRelease -PCUYA_REQUIRE_RELEASE_SIGNING=true`, but `.aab` is not required for GitHub Releases or website APK distribution.)*

---

## 5. Versioning Policy (`versionCode` & `versionName`)

- **`versionCode`** (`app/build.gradle.kts`): Strictly monotonic increasing integer (`1`, `2`, `3`, ...). Increment on **every** public APK release so Android allows in-place upgrades and `AppReleaseDiscoveryCoordinator` anti-rollback accepts the newer `AppReleaseManifest`.
- **`versionName`**: Semantic `MAJOR.MINOR.PATCH` string (`"1.0.0"` in Gradle currently; keep aligned when cutting tagged releases).
- Both dynamic content pack manifests (`Studio #31`) and `AppReleaseManifest` check against `BuildConfig.VERSION_CODE`.

---

## 6. Final Pre-Release Checklist (GitHub Releases + Official Website)

- [ ] `/LICENSE` explicitly chosen and verified before wide public release (preserve unchanged until owner decision).
- [ ] `~/keys/cuyadaily/cuya-release.jks` created outside Git & backed up in 2+ offline encrypted places.
- [ ] `CUYA_UPLOAD_*` configured locally (`BuildConfig.HAS_PRODUCTION_UPLOAD_SIGNING == true` & `BuildConfig.SIGNING_MODE_LABEL == "uploadRelease"`).
- [ ] Built with `./gradlew :app:assembleRelease -PCUYA_REQUIRE_RELEASE_SIGNING=true`, verified via `apksigner verify --print-certs` (no `Android Debug`), and checksummed via `sha256sum`.
- [ ] Release keystore SHA-1 & SHA-256 added to Google Cloud Android OAuth client (`com.aistudio.cuyadaily.qxrptk`) if Google Sign-In / Drive `appDataFolder` is enabled.
- [ ] `release-artifacts/CUYA-DAILY-*-mapping.txt` archived safely by owner for crash deobfuscation.
- [ ] Executed physical device QA including `QA-REL-01..08` (fresh sideload, upgrade preserving DataStore, SHA-256 check, Studio `#31` release discovery & browser links) and `QA-ID-01..10` / `QA-DRV-01..10` in [`FIELD_QA_CHECKLIST.md`](./FIELD_QA_CHECKLIST.md).
- [ ] Uploaded signed `.apk` + `.sha256` to **GitHub Releases** and updated [`https://itsme-cuya-hub.vercel.app/`](https://itsme-cuya-hub.vercel.app/) (plus optional signed `AppReleaseManifest` JSON) following [`REMOTE_UPDATE_AND_PUBLISHING.md`](./REMOTE_UPDATE_AND_PUBLISHING.md).

