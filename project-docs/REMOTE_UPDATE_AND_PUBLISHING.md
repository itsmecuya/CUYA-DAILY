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
