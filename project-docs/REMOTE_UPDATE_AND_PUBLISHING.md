# CUYA DAILY — Remote Update & Static Publishing Architecture (`v1.3.0-rc`)

## 1. Purpose & Capability Boundary
CUYA DAILY separates **evolutionary content/configuration** from **native APK capabilities**:

- **Remote Data-Only Delivery (No APK Update Needed)**:
  - Learning lessons (`LEARNING_LESSONS`, dynamically merged into `CuyaCatalogRepository`, **Explore**, **Lesson Detail** with provenance banner, and **Knowledge Universe**), case studies (`CASE_STUDIES`, dynamically merged into **RealWorldCaseLibraryLab** with source/license attribution), knowledge records (`KNOWLEDGE_RECORDS`), provenance/references (`REFERENCES_PROVENANCE`), exercises, simulations, experiment specs, compatible feature flags (`COMPATIBLE_FEATURE_CONFIG`), and localization bundles.
- **Native System Updates (APK Rebuild Required)**:
  - New Kotlin/Compose screens, Android permissions, Gradle dependencies, native libraries, or runtime security boundaries.
- **Zero-Execution Policy**:
  - Downloaded payloads are declarative JSON only. `UpdateCapabilityBoundary`, `parseAndValidateAdaptiveManifest`, and `CuyaCatalogRepository` strictly reject `.dex`, `.apk`, `.so`, `.jar`, `.sh`, `.js`, `.exe`, `.bat`, `.cmd`, `.ps1`, and `.vbs`.

## 2. Transport, Integrity & Signature Verification
- **Bounded HTTPS Transport & Multi-Layer SSRF Protection (`HttpsRemoteManifestTransport`, `isValidSafeHttpsUrl`)**:
  - Rejects `http://`, URI `userInfo` (`@` in authority), `localhost`/`.local`/`.internal`/single-label intranet hosts, literal IPv6, loopback/private/link-local/CGNAT, and multicast/broadcast IPv4 (`>= 224.0.0.0`).
  - Performs an **in-process DNS resolution SSRF check** (`InetAddress.getAllByName` via `hostAddressResolver`) right before every socket connection & HTTPS redirect (`maxRedirects = 3`), blocking resolved loopback, site-local, link-local, multicast, CGNAT (`100.64/10`), ULA IPv6 (`fc00::/7`), and link-local IPv6 (`fe80::/10`).
  - Enforces explicit timeouts (`8s` connect, `10s` read), `CancellationException`-safe transient retries (`maxAttempts = 2`), and bounded response sizes (`1 MB` manifest max, `5 MB` single pack max, `25 MB` total cache quota).
  - Supports HTTP `Range: bytes=<offset>-` `.part` resumption, recovers cleanly from CDN HTTP `416` (`RangeNotSatisfiableException`) by clearing stale `.part` state and retrying from byte `0`, and serializes `checkAndSync()` with a coroutine `Mutex`.
- **Fail-Closed Publisher Signature Verification (`ManifestSignatureVerifier`)**:
  - Production `CuyaViewModel` initializes `AdaptiveUpdateCoordinator` with `ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE`: manifests are rejected before advancing `lastVerifiedManifestVersion` or applying configs whenever `TrustedKeyRing` is empty or the signature is missing/invalid/revoked/retired.
  - Enforces **key rotation & validity windows**: rejects any signing `keyId` present in `manifest.rotatedKeyIds`, checks `TrustedPublisherKey.revoked`, and enforces UTC ISO-8601 `validFromIso <= manifest.generatedAtIso` (using API-24-compatible `SimpleDateFormat` in UTC).
  - **Private signing keys are NEVER embedded in the Android APK.** `TrustedKeyRing` holds only public X.509 DER Base64 keys (`TrustedPublisherKey`).

## 3. Canonical Signing & Publishing Specification
`ManifestSignatureVerifier` verifies `SHA256withECDSA` (ASN.1/DER Base64 signature) over the exact UTF-8 byte sequence produced by `canonicalManifestSigningPayload(manifest)`:

1. Construct `AdaptiveManifest` with all `encodeDefaults = true` fields in exact schema declaration order:
   `app`, `schemaVersion`, `manifestVersion`, `generatedAtIso`, `packs`, `compatibleConfigs`, `signature`, `rotatedKeyIds`.
2. Set `signature = null` (`"signature":null` appears explicitly in the canonical JSON).
3. Serialize minified JSON (no whitespace/pretty-printing) preserving exact field order and explicit default fields (verified against the golden vector in `AdaptiveUpdateEngineTest.canonicalManifestSigningPayload_matchesDeterministicGoldenVectorAndSignsEcdsa`).
4. Encode UTF-8 bytes and sign with the owner's offline **ECDSA P-256 (`secp256r1` / `prime256v1`)** private key using `SHA256withECDSA`, storing Base64(DER) in `manifest.signature.signatureBase64`.

### Owner Offline Keypair Generation (OpenSSL Reference)
```bash
# 1. Generate offline private key (NEVER commit to Git or embed in APK!)
openssl ecparam -name prime256v1 -genkey -noout -out cuya_publisher_private.pem

# 2. Extract X.509 SPKI DER Base64 public key for TrustedKeyRing
openssl ec -in cuya_publisher_private.pem -pubout -outform DER | base64 -w 0

# 3. Sign canonical manifest bytes offline (from Kotlin/JVM or CI publisher script)
openssl dgst -sha256 -sign cuya_publisher_private.pem canonical_manifest.json | base64 -w 0
```

## 4. Runtime Catalog Merge, Rollback & Removal (`LocalPackStore` -> `CuyaCatalogRepository`)
- Synchronized `LocalPackStore` protects all index/file mutations and enforces `quotaPolicy.maxSinglePackBytes` before reading disk files into memory (safe for 3 GB RAM devices).
- `CuyaCatalogRepository.refreshRemotePacks(localPackStore)` parses validated active bundles off-main-thread (`Dispatchers.IO`) and atomically swaps an immutable `@Volatile` snapshot:
  - **Built-in Precedence**: Built-in bundled lessons and case studies (`di_01..wc_03`, `ExpansionContentLibrary.caseStudies`) can never be overwritten by remote packs.
  - **Bounds & Deduplication**: Rejects cross-pack duplicate IDs, unknown categories, incomplete/unsafe records, >50 lessons/pack, >100 cases/pack, and >250 total remote items per kind.
  - **Provenance & Lifecycle**: Tracks `RemoteContentProvenance` (`packId`, `packVersion`, `sourceName`, `license`, `attribution`, `updatedDate`), survives app restarts, and updates immediately on pack replacement, `rollbackPack(packId)`, and `removePack(packId)`.

## 5. Rp0 Static Hosting & Current Status
- **Hosting Options**: GitHub Pages / GitHub Releases static HTTPS assets (Rp0) or Cloudflare Pages static JSON hosting (Rp0).
- **Current Pre-Integration Default**: `UpdateEndpointConfig(isConfigured = false)` and `TrustedKeyRing()` empty (`NOT CONFIGURED`). CUYA DAILY runs offline-first at Rp0 on bundled assets and shows an honest disclosure banner in **Studio #31** until the owner provisions a real static HTTPS URL and public X.509 key.
