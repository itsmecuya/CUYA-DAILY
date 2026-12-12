# CUYA DAILY — Remote Update & Static Publishing Architecture

## 1. Purpose & Capability Boundary
CUYA DAILY separates **evolutionary content/configuration** from **native APK capabilities**:

- **Remote Data-Only Delivery (No APK Update Needed)**:
  - Learning lessons (`LEARNING_LESSONS`), knowledge records (`KNOWLEDGE_RECORDS`), provenance/references (`REFERENCES_PROVENANCE`), case studies (`CASE_STUDIES`), exercises, simulations, experiment specs, compatible feature flags (`COMPATIBLE_FEATURE_CONFIG`), and localization bundles.
- **Native System Updates (APK Rebuild Required)**:
  - New Kotlin/Compose screens, Android permissions, Gradle dependencies, native libraries, or runtime security boundaries.
- **Zero-Execution Policy**:
  - Downloaded payloads are declarative JSON only. `UpdateCapabilityBoundary` and `parseAndValidateAdaptiveManifest` strictly reject `.dex`, `.apk`, `.so`, `.jar`, `.sh`, `.js`, `.exe`, `.bat`, `.cmd`, `.ps1`, and `.vbs`.

## 2. Transport, Integrity & Signature Verification
- **Bounded HTTPS Transport & SSRF Protection (`HttpsRemoteManifestTransport`, `isValidSafeHttpsUrl`)**:
  - Enforces public HTTPS-only URLs on manifest/pack endpoints, redirects (`maxRedirects = 3`), and Open Knowledge lookups: rejects `http://`, URI `userInfo`, `localhost`/`.local`/`.internal`/single-label intranet names, literal IPv6, and loopback/private/link-local/CGNAT IPv4 ranges (`0.*`, `10.*`, `127.*`, `169.254.*`, `172.16-31.*`, `192.168.*`, `100.64-127.*`) without synchronous DNS lookups.
  - Uses explicit timeouts (`8s` connect, `10s` read), transient retry (`maxAttempts = 2`) preserving `CancellationException`, and bounded response sizes (`1 MB` manifest max, `5 MB` single pack max, `25 MB` total cache quota).
  - Supports HTTP `Range: bytes=<offset>-` for `.part` download resumption, skips redundant downloads when an exact-length `.part` file is already staged, and surfaces download/checksum failures explicitly as `AdaptiveUpdateStatus.ERROR`.
- **Fail-Closed Publisher Signature Verification (`ManifestSignatureVerifier`)**:
  - Production `CuyaViewModel` initializes `AdaptiveUpdateCoordinator` with `ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE`: manifests are rejected before advancing `lastVerifiedManifestVersion` or applying configs whenever `TrustedKeyRing` is empty or the signature is missing/invalid/revoked.
  - Supports `ECDSA_P256_SHA256` (`SHA256withECDSA`) over `canonicalManifestSigningPayload(manifest)`, which serializes `AdaptiveManifest` with `signature = null` using Kotlin `Json { encodeDefaults = true }` (external publisher tooling must preserve identical field order and defaults).
  - **Private signing keys are NEVER embedded in the Android APK.**
  - `TrustedKeyRing` holds only public X.509 DER Base64 keys (`TrustedPublisherKey`) with `keyId`, `validFromIso`, and `revoked` flags to support clean **key rotation** and revocation.
- **Atomic Staging, Bundle Identity & Rollback Protection (`LocalPackStore`)**:
  - Validates `PublishedAdaptivePackBundle` JSON syntax, public HTTPS links, and exact `(packId, version)` identity before atomic write, and removes corrupt `.part` staging files on failure.
  - `LocalPackStore` persists `lastVerifiedManifestVersion` to reject replayed older manifests, while retaining `previousVersion` + `previousSha256Hex` for tamper-checked local recovery via `rollbackPack(packId)`.
  - *Runtime Scope Note*: Downloaded packs are staged and readable via `LocalPackStore.readActivePackBundles()`; dynamic merging of downloaded bundles into `CuyaCatalogRepository` / `RealWorldCaseLibraryLab` is deferred beyond `v1.2.1`.

## 3. Safe Static Publishing Format
Static host serves `manifest.json` + referenced pack JSON files (`PublishedAdaptivePackBundle`) over HTTPS:

```json
{
  "app": "CUYA DAILY",
  "schemaVersion": 1,
  "manifestVersion": 1,
  "generatedAtIso": "2026-12-12T00:00:00Z",
  "packs": [
    {
      "packId": "world_case_pack_01",
      "category": "CASE_STUDIES",
      "version": 1,
      "minAppVersionCode": 1,
      "language": "id",
      "title": "Decision Case Pack",
      "sourceName": "CUYA Curated",
      "license": "CC BY 4.0",
      "attribution": "CUYA Curriculum",
      "contentUrl": "https://example.github.io/cuya-content/packs/world_case_pack_01_v1.json",
      "sha256Hex": "<64-hex-sha256>",
      "sizeBytes": 4096
    }
  ],
  "compatibleConfigs": [],
  "signature": {
    "keyId": "cuya_pub_2026_01",
    "algorithm": "ECDSA_P256_SHA256",
    "signatureBase64": "<base64-der-ecdsa-signature>"
  }
}
```

## 4. Rp0 Static Hosting Evaluation (Pending Owner Deployment)
- **GitHub Pages / GitHub Releases Static Assets**: Rp0 for public repositories, native HTTPS, immutable release asset URLs, zero server maintenance.
- **Cloudflare Pages**: Rp0 free tier for static JSON hosting with global CDN and HTTPS, requires owner account setup.
- **Current Build Default**: `UpdateEndpointConfig(isConfigured = false)` — CUYA DAILY operates offline-first using bundled assets (`app/src/main/assets/lessons/`) and never fakes remote update success until the owner configures an HTTPS manifest endpoint.
