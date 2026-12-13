# CUYA DAILY — Remote Update & Static Publishing Architecture (`v1.6.0`)

## 1. Purpose & Capability Boundary
CUYA DAILY separates **evolutionary content/configuration** from **native APK capabilities**:

- **Remote Data-Only Delivery (No APK Update Needed)**:
  - Learning lessons (`LEARNING_LESSONS`, dynamically merged into `CuyaCatalogRepository`, **Explore**, **Lesson Detail** with provenance banner, and **Knowledge Universe**), case studies (`CASE_STUDIES`, dynamically merged into **RealWorldCaseLibraryLab** with source/license attribution), knowledge records (`KNOWLEDGE_RECORDS`), provenance/references (`REFERENCES_PROVENANCE`), exercises, simulations, experiment specs, compatible feature flags (`COMPATIBLE_FEATURE_CONFIG`), and localization bundles.
- **Native System Updates (APK Rebuild Required)**:
  - New Kotlin/Compose screens, Android permissions, Gradle dependencies, native libraries, or runtime security boundaries. Studio `#31` displays an explicit **JSON Content Packs vs APK Release** banner clarifying this boundary.
- **Zero-Execution Policy**:
  - Downloaded payloads are declarative JSON only. `UpdateCapabilityBoundary`, `parseAndValidateAdaptiveManifest`, and `CuyaCatalogRepository` strictly reject `.dex`, `.apk`, `.so`, `.jar`, `.sh`, `.js`, `.exe`, `.bat`, `.cmd`, `.ps1`, and `.vbs`.

## 2. Transport, Integrity & Signature Verification (`v1.6.0` Pre-Download UX)
- **Pre-Download Manifest Inspection, Pause/Cancel & Storage Control (`Studio #31`)**:
  - `AdaptiveUpdateCoordinator.inspectManifest()` downloads and cryptographically verifies the signed manifest *before* transferring pack chunks, previewing pack versions, byte totals (`formatCompactBytes`), `.part` resume progress, duplicate installed pack skips (`isDuplicateOrCurrent`), and cellular metered warnings (`meteredWarning`).
  - Live downloads support coroutine **Pause** (`pauseUpdateDownload()` keeping `.part` resume state) and **Cancel** (`cancelUpdateDownload()` clearing `.part` partials), paired with separate **Open Knowledge Cache** and **Adaptive Content Packs** storage cleanup controls.
- **Bounded HTTPS Transport & Multi-Layer SSRF Protection (`HttpsRemoteManifestTransport`, `isValidSafeHttpsUrl`)**:
  - Rejects `http://`, URI `userInfo` (`@` in authority), `localhost`/`.local`/`.internal`/single-label intranet hosts, literal IPv6, loopback/private/link-local/CGNAT, and multicast/broadcast IPv4 (`>= 224.0.0.0`).
  - Performs an **in-process DNS resolution SSRF check** (`verifyPublicHttpsHost` / `InetAddress.getAllByName` via `hostAddressResolver`) right before every socket connection & HTTPS redirect (`maxRedirects = 3`), blocking resolved loopback, site-local, link-local, multicast, CGNAT (`100.64/10`), ULA IPv6 (`fc00::/7`), and link-local IPv6 (`fe80::/10`).
  - Enforces explicit timeouts (`8s` connect, `10s` read), `CancellationException`-safe transient retries (`maxAttempts = 2`), and bounded response sizes (`1 MB` manifest max, `5 MB` single pack max, `25 MB` total cache quota).
  - Supports HTTP `Range: bytes=<offset>-` `.part` resumption, recovers cleanly from CDN HTTP `416` (`RangeNotSatisfiableException`) by clearing stale `.part` state and retrying from byte `0`, and serializes `checkAndSync()` and `inspectManifest()` with a coroutine `Mutex`.
- **Fail-Closed Publisher Signature Verification (`ManifestSignatureVerifier`, `PublisherProvisioning` & `OwnerIntegrationConfig`)**:
  - `CuyaViewModel` wires `AdaptiveUpdateCoordinator` with `ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE`, `PublisherProvisioning.defaultEndpointConfig()`, and `PublisherProvisioning.defaultTrustedKeyRing()` (sourced from non-secret `BuildConfig.CDN_MANIFEST_URL`, `BuildConfig.TRUSTED_PUB_KEY_ID`, and `BuildConfig.TRUSTED_PUB_KEY_B64`).
  - `OwnerIntegrationConfig` strictly validates build-time CDN URLs (`isValidSafeHttpsUrl`), rejects template/placeholder values (`YOUR_`, `placeholder`, `<`, `>`), validates `CUYA_TRUSTED_PUB_KEY_ID`, and parses X.509 SPKI DER public keys with explicit EC P-256 (`secp256r1`) curve checks before trusting them. When unprovisioned or invalid, both endpoint and keyring fail closed cleanly (`ENDPOINT_NOT_CONFIGURED` / `TrustedKeyRing: NOT CONFIGURED` and `Error` on the Settings dashboard).
  - Enforces **key rotation & validity windows**: rejects any signing `keyId` present in `manifest.rotatedKeyIds`, checks `TrustedPublisherKey.revoked`, and enforces UTC ISO-8601 `validFromIso <= manifest.generatedAtIso` (using API-24-compatible `SimpleDateFormat` in UTC).
  - **Private signing keys are NEVER embedded in the Android APK.** `PublisherSigningHelper` provides JVM-only key generation and signing helpers for publisher tooling while `TrustedKeyRing` holds only public X.509 DER Base64 keys (`TrustedPublisherKey`).

## 3. Canonical Signing & Publishing Specification
`ManifestSignatureVerifier` verifies `SHA256withECDSA` (ASN.1/DER Base64 signature) over the exact UTF-8 byte sequence produced by `canonicalManifestSigningPayload(manifest)`:

1. Construct `AdaptiveManifest` with all `encodeDefaults = true` fields in exact schema declaration order:
   `app`, `schemaVersion`, `manifestVersion`, `generatedAtIso`, `packs`, `compatibleConfigs`, `signature`, `rotatedKeyIds`.
2. Set `signature = null` (`"signature":null` appears explicitly in the canonical JSON).
3. Serialize minified JSON (no whitespace/pretty-printing) preserving exact field order and explicit default fields (verified against `AdaptiveUpdateEngineTest`).
4. Encode UTF-8 bytes and sign with the owner's offline **ECDSA P-256 (`secp256r1` / `prime256v1`)** private key using `SHA256withECDSA` (via OpenSSL or `PublisherSigningHelper.signManifest(...)`), storing Base64(DER) in `manifest.signature.signatureBase64`.

### Owner Offline Keypair Generation (OpenSSL Reference)
```bash
# 1. Generate offline private key (NEVER commit to Git or embed in APK!)
openssl ecparam -name prime256v1 -genkey -noout -out cuya_publisher_private.pem

# 2. Extract X.509 SPKI DER Base64 public key for CUYA_TRUSTED_PUB_KEY_B64 / TrustedKeyRing
openssl ec -in cuya_publisher_private.pem -pubout -outform DER | base64 -w 0

# 3. Compute SHA-256 checksum & sizeBytes for each pack bundle .json
sha256sum packs/pack_civic_01_v1.json
wc -c packs/pack_civic_01_v1.json

# 4. Sign exact canonical_manifest_unsigned.json bytes (signature:null, compact JSON)
openssl dgst -sha256 -sign cuya_publisher_private.pem canonical_manifest_unsigned.json | base64 -w 0
```

## 4. Concrete JSON Schema Examples

### A. Example `manifest.json` (`AdaptiveManifest`)
```json
{
  "app": "CUYA DAILY",
  "schemaVersion": 1,
  "manifestVersion": 2,
  "generatedAtIso": "2026-12-12T08:00:00Z",
  "packs": [
    {
      "packId": "pack_civic_01",
      "category": "LEARNING_LESSONS",
      "version": 1,
      "schemaVersion": 1,
      "minAppVersionCode": 1,
      "maxAppVersionCode": null,
      "language": "id",
      "title": "Literasi Data Publik & Kebijakan Lokal",
      "sourceName": "CUYA Editorial Open Pack",
      "license": "CC BY 4.0",
      "attribution": "Compiled from OpenStax & public statistical releases",
      "contentUrl": "https://owner.github.io/cuya-content/packs/pack_civic_01_v1.json",
      "sha256Hex": "<64-char lowercase sha256 of pack_civic_01_v1.json>",
      "sizeBytes": 14820,
      "publishedDate": "2026-12-12",
      "updatedDate": "2026-12-12"
    }
  ],
  "compatibleConfigs": [
    {
      "schemaVersion": 1,
      "key": "studio_pack_notice",
      "value": "edisi_desember_2026",
      "minAppVersionCode": 1
    }
  ],
  "signature": {
    "keyId": "cuya-pub-2026-01",
    "algorithm": "ECDSA_P256_SHA256",
    "signatureBase64": "<Base64 ASN.1/DER SHA256withECDSA signature of canonical payload>"
  },
  "rotatedKeyIds": []
}
```

### B. Example Pack Bundle `packs/pack_civic_01_v1.json` (`PublishedAdaptivePackBundle`)
```json
{
  "schemaVersion": 1,
  "packId": "pack_civic_01",
  "version": 1,
  "lessons": [
    {
      "id": "wc_pack_01",
      "categoryId": "world_civics",
      "language": "id",
      "title": "Membaca Anggaran Publik Secara Kritis",
      "subtitle": "Membedakan alokasi, realisasi, dan dampak nyata.",
      "summary": "Ringkasan konsep membaca pos anggaran daerah tanpa salah tafsir angka mentah.",
      "readMinutes": 5,
      "concepts": ["Belanja Modal vs Rutin", "Rasio Realisasi", "Baseline Perbandingan"],
      "keyTakeaways": ["Selalu cek angka per kapita dan baseline inflasi."],
      "actionPrompt": "Bandingkan 2 pos belanja layanan publik di kota Anda.",
      "practicalTip": "Cari laporan realisasi semesteran di portal resmi Pemda."
    }
  ],
  "caseStudies": [
    {
      "id": "case_pack_civic_01",
      "domainId": "world_civics",
      "titleId": "Audit Transparansi Pengadaan Terbuka",
      "titleEn": "Open Contracting Transparency Audit",
      "summaryId": "Studi kasus pemantauan publik menggunakan data kontrak terbuka.",
      "summaryEn": "Case study on civic monitoring using open contracting records.",
      "sourceName": "Open Contracting Partnership",
      "sourceUrl": "https://www.open-contracting.org/",
      "license": "CC BY 4.0"
    }
  ],
  "configs": []
}
```

## 5. Realistic `Rp0` Static Hosting Comparison (`Studio #31`)

All content packs are tiny JSON payloads (`<= 5 MB` max enforced in code, typically `10 KB – 200 KB`), making static HTTPS hosting highly viable at `Rp0`:

| Static Host | Cost Tier | Published Free Limits & Caveats | Compatibility With `HttpsRemoteManifestTransport` |
| :--- | :--- | :--- | :--- |
| **GitHub Pages** *(Public Repo)* | **Free Tier (`Rp0`)** | **1 GB** site storage cap, **100 GB/month** soft bandwidth, max **10 builds/hour**. Private repo Pages require paid GitHub Pro/Team. | Excellent (`https://<user>.github.io/<repo>/manifest.json`, direct HTTPS with `Range` support, zero redirects) |
| **Cloudflare Pages** *(Free Plan)* | **Free Tier (`Rp0`)** | **Unlimited static bandwidth** on Free plan, **500 builds/month**, max **20,000 files**, **25 MiB** per file. | Excellent (`https://<project>.pages.dev/manifest.json`, global CDN HTTPS, supports HTTP `Range` cleanly) |
| **GitHub Releases** *(Asset URLs)* | **Free Tier (`Rp0`)** | Up to **2 GB** per file asset; note that `/releases/latest/download/...` triggers 1–2 HTTPS redirects (`302 -> objects.githubusercontent.com`) and aggressive automated polling may hit GitHub rate limits. | Works within `maxRedirects = 3` (pin exact HTTPS asset or use GitHub Pages/Cloudflare Pages first for reliability) |

**Cost Guardrail**: Never serve executable binaries or media streaming blobs through free CDN tiers; check `Content-Type: application/json` and CDN bandwidth alerts if active installs surpass tens of thousands of daily manifest checks.

## 6. Rp0 Static Deployment, Key Rotation & Emergency Rollback SOP
- **Rp0 Hosting Workflow (GitHub Pages / Cloudflare Pages)**:
  1. Generate pack JSON and compute exact `sha256Hex` + `sizeBytes` via `PublisherSigningHelper.createPackDescriptor(...)`.
  2. Sign the canonical unsigned manifest payload offline (CI secret or offline owner workstation).
  3. Commit static JSON files (`manifest.json` + `packs/*.json`) to your public `gh-pages` branch or Cloudflare Pages project (HTTPS enforced automatically, Rp0).
- **Zero-Downtime Key Rotation**:
  - Ship an APK update first adding the new `TrustedPublisherKey(keyId = "cuya-pub-2027-01", validFromIso = "2026-12-01T00:00:00Z")` alongside the previous key, or keep both keys active during overlap.
  - Once ready to retire the old key, add the old `keyId` to `manifest.rotatedKeyIds` and sign with the new key.
- **Key Compromise / Bad Pack Emergency Rollback SOP**:
  1. **Immediate Remote Mitigation**: Bump `manifestVersion` (must strictly exceed prior version due to anti-rollback `lastVerifiedManifestVersion`), list the compromised `keyId` in `rotatedKeyIds`, remove the bad pack from `packs`, and publish a re-signed `manifest.json` using a healthy backup key.
  2. **On-Device User Recovery**: Users can tap **Rollback** (`LocalPackStore.rollbackPack`) or **Remove Pack** (`removePack`) inside **Studio #31** without reinstalling the APK or losing local progress.
  3. **Native Key Revocation (if needed)**: Release an APK patch marking the compromised `TrustedPublisherKey(..., revoked = true)`.

---

## 7. Stage E — GitHub Releases Distribution SOP (`https://github.com/itsmecuya/CUYA-DAILY/releases`, Rp0)

CUYA DAILY skips Google Play Console and keeps CI costs strictly at **Rp0** by building signed release APKs on the owner's workstation (`-PCUYA_REQUIRE_RELEASE_SIGNING=true`) and publishing release assets manually on GitHub Releases:

1. **Tag & Release Naming**: Use semantic tag matching the release milestone (e.g., `v1.8.0-apk1` or `v1.9.0`, matching Gradle `versionName` / `versionCode` increment).
2. **Required Release Assets**:
   - `CUYA-DAILY-v<versionName>-vc<versionCode>-release.apk` *(signed exclusively by `uploadRelease` keystore — verified NOT `Android Debug`)*
   - `CUYA-DAILY-v<versionName>-vc<versionCode>-release.apk.sha256` *(output of `sha256sum`)*
3. **Mandatory Release Notes Template**:
   - App version (`versionName` & `versionCode`), release date (`YYYY-MM-DD`), minimum Android SDK (`Android 7.0 / API 24`), and exact APK file size.
   - Summary of changes + highlights (e.g., offline-first, 38 Studios, Rp0).
   - **SHA-256 Checksum Verification Block**:
     ```bash
     sha256sum -c CUYA-DAILY-v1.8.0-release.apk.sha256
     ```
   - **Signer Certificate Fingerprint**: Display your `uploadRelease` certificate SHA-256 (`keytool -list -v`) so returning users know updates preserve DataStore progress cleanly without uninstalling.
   - **Official Source Warning**: State clearly that legitimate APKs are distributed ONLY via `https://github.com/itsmecuya/CUYA-DAILY/releases` and `https://itsme-cuya-hub.vercel.app/` (no third-party APK mirrors).

---

## 8. Stage F & G — Official Website Distribution Spec (`https://itsme-cuya-hub.vercel.app/`) & Safe In-App Release Discovery (`AppReleaseDiscoveryEngine`)

*(Note: The website source repository for `itsme-cuya-hub.vercel.app` is maintained separately from this Android repository. Below is the exact integration specification required on the website side + the live Android client contract already implemented and unit-tested in `AppReleaseDiscoveryEngine.kt`.)*

### A. Official Website Download Page Requirements (`https://itsme-cuya-hub.vercel.app/`)
- Prominent Android APK download link pointing directly to the pinned GitHub Release `.apk` asset (or mirrored static `.apk`) with visible `versionName`, `versionCode`, release date, `Android 7.0+ (API 24)` requirement, and file size.
- Visible full **64-character lowercase SHA-256 checksum** + copy button and instructions to verify integrity before installing.
- Clear Android sideloading instructions (*"Download from official GitHub/website only -> verify SHA-256 -> allow browser install permission once -> keep existing app installed to preserve progress"*), plus link to Changelog / Release Notes.

### B. Exact `AppReleaseManifest` JSON Schema (`CUYA_APP_RELEASE_MANIFEST_URL`)
Host a compact static JSON file (e.g., `https://itsme-cuya-hub.vercel.app/cuya-daily-release.json` or GitHub Releases asset JSON, capped `<= 64 KB`) conforming to the strict 9-field schema validated by `parseAndValidateAppReleaseManifest`:

```json
{
  "manifestSchemaVersion": 1,
  "versionName": "1.0.1",
  "versionCode": 2,
  "releaseDate": "2026-12-20",
  "minimumSdk": 24,
  "apkDownloadUrl": "https://github.com/itsmecuya/CUYA-DAILY/releases/download/v1.0.1/CUYA-DAILY-v1.0.1-release.apk",
  "apkSha256": "<64-char-lowercase-sha256-of-apk>",
  "apkSizeBytes": 4950000,
  "releaseNotesUrl": "https://github.com/itsmecuya/CUYA-DAILY/releases/tag/v1.0.1",
  "officialDownloadPageUrl": "https://itsme-cuya-hub.vercel.app/",
  "mandatoryUpdate": false,
  "releaseChannel": "stable",
  "signature": {
    "keyId": "cuya-pub-2026-01",
    "algorithm": "ECDSA_P256_SHA256",
    "signatureBase64": "<optional Base64 DER signature over canonical payload>"
  },
  "rotatedKeyIds": []
}
```

Sign cleanly offline via `PublisherSigningHelper.signAppReleaseManifest(manifest, keyId, privateKey)` and encode via `encodeAppReleaseManifestJson(signedManifest)` (or set `CUYA_APP_RELEASE_MANIFEST_URL` in gitignored `owner-integration.properties` after provisioning `CUYA_TRUSTED_PUB_KEY_*`).

### C. In-App Security & Policy Guarantees (`AppReleaseDiscoveryEngine.kt`, Studio `#31`)
1. **Strict Origin Allowlist**: `isTrustedManifestOriginUrl` and `isTrustedApkDownloadUrl` allow **only** `https://github.com/itsmecuya/CUYA-DAILY...`, `https://objects.githubusercontent.com/...`, `https://itsme-cuya-hub.vercel.app/...`, and `https://itsmecuya.vercel.app/...`. All other hosts, `http://`, `.local`, private IPs, and `@` authority tricks fail closed.
2. **DNS SSRF & Redirect Guards**: Pre-socket `verifyPublicHttpsHost()`, `instanceFollowRedirects = false` (max `2` allowlisted hops), `64 KB` payload cap, `15`-minute cache TTL, and offline fallback (`OFFLINE_CACHED` / `OFFLINE_UNAVAILABLE` / `LOCAL_VERSION_ONLY`).
3. **Anti-Rollback & Signature Enforcement**: Rejects any manifest with `versionCode < local.versionCode` (`ANTI_ROLLBACK_REJECTED`), rejects incompatible `minimumSdk > deviceSdk` (`INCOMPATIBLE_DEVICE_SDK`), and enforces `ECDSA P-256` (`SHA256withECDSA`) verification whenever `TrustedKeyRing` is configured or a signature block is supplied.
4. **Zero In-App Sideloading (`REQUEST_INSTALL_PACKAGES`-Free)**: Pressing **Unduh dari Situs Resmi / Download from Official Website** or **Rilis GitHub / GitHub Releases** calls `launchTrustedOfficialReleasePage()` -> opens an external browser (`Intent.ACTION_VIEW`) after origin validation. The app **never** downloads `.apk` binaries internally and **never** calls `PackageInstaller`.
5. **Upgrade Preservation Notice**: Tracks `UserPreferences.lastSeenAppVersionCode` (`schemaVersion = 1` compatible) and displays a welcoming upgrade banner in Studio `#31` when `currentVersionCode > lastSeenAppVersionCode`.

---

## 9. Stage H — Independent Distribution Free-Tier Cost & Quota Audit (`Strict Rp0`)

| Service / Channel | Free Tier Limits & Realistic Constraints | Guardrail in CUYA DAILY | Billing Risk |
| :--- | :--- | :--- | :--- |
| **GitHub Releases** *(Public Repo)* | **Rp0** — Up to **2 GB** per release file asset, unlimited public releases; automated unauthenticated API polling can hit `60 req/hr/IP` | APK build runs locally on owner workstation (`0` CI minutes used); in-app discovery points directly to static release manifest JSON (15-min cache) + browser launch | **None (`Rp0`)** |
| **Official Website (`itsme-cuya-hub.vercel.app` / Vercel Hobby)** | **Rp0** — Vercel Hobby non-commercial tier includes **100 GB/month** fast data transfer & serverless limits | Keep large `.apk` binary downloads hosted on GitHub Releases and host lightweight HTML download page + tiny `<5 KB` `AppReleaseManifest` JSON on Vercel so bandwidth stays minimal | **None (`Rp0`)** while non-commercial & linking APK binary to GitHub Releases |
| **GitHub Pages / Cloudflare Pages** *(Studio #31 JSON Packs)* | **Rp0** — GitHub Pages `1 GB` site / `100 GB/mo` soft limit; Cloudflare Pages `Unlimited static bandwidth` / `500 builds/mo` | Static JSON packs `<= 5 MB` max (`10–200 KB` typical); `15`-min client manifest cache | **None (`Rp0`)** |
| **Google Sign-In & Drive `appDataFolder`** | **Rp0** — Drive API courtesy project quota + end-user's personal Google Drive space; OAuth Testing capped at `100` test users before public verification | Manual on-demand backups (`Backup Now`), `5 MB` cap, offline queue, `HTTP 429` handling, and **zero** paid GCP billing account linked | **None (`Rp0`)** |

