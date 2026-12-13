# CUYA DAILY — Production Signing, R8 & Google Play Release Guide (`v1.8.0`)

This guide documents how **CUYA DAILY** (`com.aistudio.cuyadaily.qxrptk`) keeps sandbox release verification safe while enabling the owner to produce a genuine Google Play Store **Android App Bundle (`.aab`)** without ever exposing private keystores in Git.

---

## 1. Current Gradle Signing & Optimization Audit (`app/build.gradle.kts`)

| Configuration | Current State in Repository | Purpose | Play Store Eligible? |
| :--- | :--- | :--- | :---: |
| **`applicationId` / `namespace`** | `com.aistudio.cuyadaily.qxrptk` / `com.example` | Fixed unique package identity + resource namespace | — |
| **`signingConfigs.debugConfig`** | Uses `./debug.keystore` (`android` / `androiddebugkey`) | Sandbox testing, debug builds, and fallback QA release APK compilation | **NO** *(Never accepted by Play Console)* |
| **`signingConfigs.uploadRelease`** | Created **only when** all 4 `CUYA_UPLOAD_*` properties are non-empty **and** the keystore file exists on disk | Signs production APK/AAB using the owner's private upload key | **YES** *(Combined with Play App Signing)* |
| **`buildTypes.release`** | `isMinifyEnabled = true`, `isShrinkResources = true`, `proguard-rules.pro` (`R8`) | Shrinks code/resources cleanly and forces `:app:lintVitalRelease` checks | **YES** *(when `uploadRelease` is active)* |
| **`BuildConfig.HAS_PRODUCTION_UPLOAD_SIGNING`** | `false` by default in sandbox; `true` only when `uploadRelease` is active | Drives honest **Production Release Signing (`AAB`)** status in `Settings -> Connected Services` | Diagnostic truth flag |

> **Critical Policy**: Never alter `debug.keystore` or `signingConfigs.debugConfig`, never remove `isMinifyEnabled = true`, and never commit any `.jks`, `.keystore`, `.p12`, `.pk8`, `keystore.properties`, or `owner-integration.properties` file to Git.

---

## 2. Step-by-Step Upload Keystore Creation (Owner Workstation Only)

Perform these commands **outside** the repository folder (for example in `~/keys/cuyadaily/`):

```bash
mkdir -p ~/keys/cuyadaily
chmod 700 ~/keys/cuyadaily

keytool -genkeypair -v \
  -keystore ~/keys/cuya-upload.jks \
  -alias cuya_upload \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000
```

When prompted:
- Use a **strong unique keystore password** and **key password** (save both immediately in an encrypted password manager — **never** type passwords into AI chat or Git commits).
- Record your Distinguished Name fields (`CN=CUYA DAILY`, `O=...`, `C=ID`).

### Backup & Recovery Rules
1. Store an encrypted offline backup of `cuya-upload.jks` in **at least two** physically separate secure locations (e.g., encrypted hardware USB drive + encrypted vault).
2. Export the **public upload certificate** (`.pem`) for Google Play App Signing verification and SHA fingerprint registration:
   ```bash
   keytool -export -rfc \
     -keystore ~/keys/cuya-upload.jks \
     -alias cuya_upload \
     -file ~/keys/cuya-upload-cert.pem
   ```
3. If your upload key is ever lost or compromised later, **because Play App Signing is enabled**, Google Play Console lets you request an **Upload Key Reset** using a newly generated keystore + exported `.pem` certificate without breaking app updates for existing users.

---

## 3. Supplying Upload Credentials Safely (`owner-integration.properties` or CI Env)

Verify `.gitignore` includes `owner-integration.properties`, `keystore.properties`, `*.jks`, `*.keystore`, `*.p12`, `*.pem`, `*.pk8`, and `*.key`.

### Option A — Local Workstation (`owner-integration.properties`, gitignored)
```properties
CUYA_UPLOAD_STORE_FILE=/absolute/path/outside/repo/keys/cuya-upload.jks
CUYA_UPLOAD_STORE_PASSWORD=<your-strong-store-password>
CUYA_UPLOAD_KEY_ALIAS=cuya_upload
CUYA_UPLOAD_KEY_PASSWORD=<your-strong-key-password>
```

### Option B — CI/CD Runner (GitHub Actions Encrypted Secrets)
Pass `CUYA_UPLOAD_STORE_FILE`, `CUYA_UPLOAD_STORE_PASSWORD`, `CUYA_UPLOAD_KEY_ALIAS`, and `CUYA_UPLOAD_KEY_PASSWORD` as **environment variables** (`readOwnerConfig` checks Gradle CLI `-P` properties first, then `System.getenv(...)`, then `owner-integration.properties`). Base64-decode your keystore into a runner temp path (`$RUNNER_TEMP/upload.jks`) only for the build step and delete it immediately after.

---

## 4. Generating & Verifying Production `.aab` + R8 Mapping

1. Build the signed Android App Bundle:
   ```bash
   ./gradlew :app:bundleRelease --console=plain
   ```
2. Output artifacts:
   - Bundle: `app/build/outputs/bundle/release/app-release.aab`
   - R8 Deobfuscation Mapping: `app/build/outputs/mapping/release/mapping.txt` *(archive this per release & upload alongside your `.aab` in Play Console for readable crash stack traces)*.
3. Verify the `.aab` is genuinely signed with your upload certificate (and **NOT** `Android Debug`):
   ```bash
   jarsigner -verify -verbose -certs app/build/outputs/bundle/release/app-release.aab | head -n 35
   ```
4. Sideload-test the R8-minified APK on a real phone using `bundletool`:
   ```bash
   bundletool build-apks --bundle=app/build/outputs/bundle/release/app-release.aab \
     --output=cuya-release.apks --connected-device
   bundletool install-apks --apks=cuya-release.apks
   ```
5. Confirm `ConnectedServicesCard` in **Settings** reports **Production Release Signing (AAB): Ready for configuration** (`uploadRelease keystore configured`), never `debugConfig fallback`.

---

## 5. Google Play App Signing & Versioning Policy

### Play App Signing Enrollment
1. In **Google Play Console**, create app `CUYA DAILY`.
2. Navigate to **Release -> Setup -> App integrity -> Play App Signing**.
3. Let Google manage and protect the **App Signing Key** (recommended default). Upload your first `.aab` signed by `cuya_upload` (`uploadRelease`) — Google strips your upload signature and re-signs distributed APKs with your permanent Play App Signing key.
4. Immediately copy the **Play App Signing key SHA-1 and SHA-256** into Google Cloud Console (see [`GOOGLE_IDENTITY_SETUP.md`](./GOOGLE_IDENTITY_SETUP.md)) so Play Store installs can use Google Sign-In.

### Versioning Policy
- **`versionCode`** (`app/build.gradle.kts`): Strictly monotonically increasing integer (`1`, `2`, `3`, ...). Must increment on every Play Console upload (Internal, Closed, or Production).
- **`versionName`**: Semantic `MAJOR.MINOR.PATCH` string (`"1.0.0"` currently in Gradle; engineering prep track is documented alongside it).
- Remember dynamic content pack manifests (`AdaptiveManifest` in `Studio #31`) enforce `minAppVersionCode` / `maxAppVersionCode` against `BuildConfig.VERSION_CODE`.

---

## 6. Final Pre-Play Release Checklist

- [ ] `/LICENSE` selected and populated (replace `LICENSE SELECTION PENDING` before public release).
- [ ] `CUYA_UPLOAD_*` set locally outside Git (`HasProductionUploadSigning == true`); verified `jarsigner` does **not** show `CN=Android Debug`.
- [ ] Play App Signing enrolled and Play SHA-1/SHA-256 added to Google Cloud Android OAuth client (if Google Identity enabled).
- [ ] `app/build/outputs/mapping/release/mapping.txt` archived cleanly.
- [ ] All `44` scenarios in [`FIELD_QA_CHECKLIST.md`](./FIELD_QA_CHECKLIST.md) executed on real physical Android hardware (including a `3 GB` RAM device and the R8-minified release binary).
- [ ] Google Play Data Safety form completed accurately: minimal permissions (`ACCESS_NETWORK_STATE`, `INTERNET` only), zero ads/analytics SDKs, local-first storage, optional user-initiated Open Knowledge HTTPS / BYO AI / Google Sign-In disclosures.
- [ ] Uploaded first to **Internal Testing** track before Closed/Production rollout.
