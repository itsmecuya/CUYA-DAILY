# CUYA DAILY — Integration Roadmap & Owner External Setup Guide (`v1.8.0`)

> **Dedicated Playbooks (`v1.8.0`)**: See [`OWNER_SETUP_GUIDE.md`](./OWNER_SETUP_GUIDE.md) (Master Order), [`GOOGLE_IDENTITY_SETUP.md`](./GOOGLE_IDENTITY_SETUP.md) (Cloud Console, Credential Manager & Drive), [`AI_PROVIDER_SETUP.md`](./AI_PROVIDER_SETUP.md) (OAuth vs APIs, Redaction & Billing Analysis), [`REMOTE_UPDATE_AND_PUBLISHING.md`](./REMOTE_UPDATE_AND_PUBLISHING.md) (ECDSA P-256 & Rp0 CDN), and [`PRODUCTION_SIGNING_GUIDE.md`](./PRODUCTION_SIGNING_GUIDE.md) (Upload Keystore, R8 & `.aab`).

## 1. Status Matrix Keseluruhan Integrasi (`v1.8.0`)

| Area | Implementasi di Kode | Status Verifikasi Build / JVM | Status Operasional Eksternal |
| :--- | :--- | :--- | :--- |
| **Offline-First Core & Connectivity** | `NetworkMonitor.kt` (`ConnectivityManager.NetworkCallback`) + `verifyPublicHttpsHost` SSRF guard | **PASS** | Aktif penuh di **Rp0** |
| **Open Knowledge Explorer** | `OpenKnowledgeRepository.kt` (Wikipedia + Search, Open Library, OpenAlex, `512 KB` cap, `14d` cache, redirect SSRF guard) | **PASS** | Opsional online (HTTPS-only) |
| **Google Ecosystem via SAF & Intent** | `ConnectedServicesCard.kt` (SAF JSON Backup/Restore ber-checksum SHA-256, CSV Sheets export, Calendar, Gmail, Maps) | **PASS** | Aktif penuh di **Rp0** |
| **8-Service Integration Readiness Dashboard** | `IntegrationReadiness.kt`, `OwnerIntegrationConfig.kt`, `ConnectedServicesCard.kt` (`8` status jujur + pengungkapan data/offline/biaya/putus) | **PASS** | Aktif live di Settings |
| **Google Identity (`CredentialManager`)** | `GoogleIdentityCoordinator.kt` & `GoogleOidcTokenVerifier.kt` (`GetGoogleIdOption`/`GetSignInWithGoogleOption`, `RS256` JWKS signature check `https://www.googleapis.com/oauth2/v3/certs`, strict `iss`/`aud`/`azp`/`nonce`/`exp`/`iat`/`nbf`, Play Services support detection, atomic consent, dual-token disconnect) | **`IMPLEMENTED` · `LOCAL TEST PASSED`** (`200/200` unit tests incl. real RSA-2048 JWKS rotation) | **`OWNER CONFIGURATION REQUIRED`** (`CUYA_GOOGLE_WEB_CLIENT_ID` + Android SHA-1/256) + **`LIVE DEVICE TEST REQUIRED`** |
| **Android Keystore AES-256-GCM Vault** | `AndroidKeystoreTokenVault.kt` (`AES/GCM/NoPadding`, `cuya_daily_oauth_vault_v1`, dikecualikan dari Auto Backup) | **PASS** (JCA real cipher test) | Aktif di perangkat Android |
| **Multi-Device Cloud Sync Engine** | `CloudSyncEngine.kt` (`SyncEngineCoordinator` memakai slot `DRIVE_APPDATA_VAULT_PROVIDER_ID`, SHA-256 snapshot check, `GoogleDriveAppDataContractAdapter`) | **PASS** | **OWNER ACTION REQUIRED** (Aktivasi OAuth `AuthorizationClient` + `drive.appdata` atau backend opsional) |
| **AI Provider Router & Redaction** | `IntelligenceCore.kt`, `IntelligenceProviders.kt`, `ModelCapabilityRegistry` + `testAiProviderConnection` (Studio #19) + sanitasi `401`/`403` | **PASS** | Aktif di **Rp0** (`cuya_local_rules`); provider online aktif bila pengguna memasukkan API key di Vault (`Studio #19`) |
| **Signed Dynamic Content Packs (`#31`)** | `AdaptiveUpdateEngine.kt`, `PublisherProvisioning.kt`, `PublisherSigningHelper`, `CuyaCatalogRepository.kt` | **PASS** | **OWNER ACTION REQUIRED** (Deploy static HTTPS CDN + `CUYA_CDN_MANIFEST_URL` + public key ECDSA P-256) |
| **Release Shrinking & Signing** | `app/proguard-rules.pro` (`isMinifyEnabled = true`, `isShrinkResources = true`), `uploadRelease` conditional block | **PASS** (`:app:assembleRelease` + `lintVitalRelease`) | **OWNER ACTION REQUIRED** (Upload Keystore lokal/CI + Play App Signing) |
| **Physical Device & 3 GB RAM Field QA** | `project-docs/FIELD_QA_CHECKLIST.md` (`44` skenario) | — | **NOT RUN** (Tertunda ke perangkat nyata) |

---

## 1A. Cost & Billing Governance Matrix (`v1.8.0` — All 7 Required Governance Tags)

> **Official Cost Tags**: `ZERO-COST VERIFIED` · `FREE TIER WITH LIMITS` · `PAYMENT METHOD REQUIRED` · `POTENTIAL BILLING RISK` · `PAID — NOT APPROVED` · `LOCAL ALTERNATIVE AVAILABLE` · `OWNER DECISION REQUIRED`

| Integration / Capability | Cost Governance Classification | Free Quota / Policy Notes | Owner Financial Risk |
| :--- | :--- | :--- | :--- |
| **Core Learning, 38 Studios, `cuya_local_rules`, SAF Backup, CSV/Intents** | `ZERO-COST VERIFIED` | 100% local on-device execution; zero external server or API calls | None (`Rp0`) |
| **Open Knowledge Explorer (Wikipedia / Open Library / OpenAlex)** | `ZERO-COST VERIFIED` | Public unauthenticated read APIs with user opt-in & `14d` local cache | None (`Rp0`) |
| **Static JSON Content CDN (GitHub Pages / Cloudflare Pages)** | `FREE TIER WITH LIMITS` · `LOCAL ALTERNATIVE AVAILABLE` | GitHub Pages (~1 GB storage / ~100 GB mo bandwidth, public repo); Cloudflare Pages Free (500 builds/mo, unlimited static bandwidth); built-in offline catalog stays active | Low — host static JSON packs only; move large traffic if exceeding soft bandwidth caps |
| **Google Sign-In (`CredentialManager` / OIDC)** | `ZERO-COST VERIFIED` | Free consumer sign-in via Google Identity Services | None for sign-in itself; subject to OAuth app verification policies |
| **Google Drive API `appDataFolder`** | `FREE TIER WITH LIMITS` · `LOCAL ALTERNATIVE AVAILABLE` | Drive API courtesy project quota; uses end user's own Drive storage; manual SAF picker is zero-cost active alternative | Requires Google OAuth app verification (`drive.appdata`) if publishing broadly; monitor API RPM limits |
| **Gemini Official API (User BYO Key in Studio `#19`)** | `FREE TIER WITH LIMITS` · `LOCAL ALTERNATIVE AVAILABLE` | User supplies their own AI Studio key; free tier RPM/RPD limits apply (paid if user enables billing); `cuya_local_rules` works offline | None to app owner (**Note**: does *not* provide keyless cloud AI to users) |
| **External OpenAI-Compatible AI Provider (User BYO Key)** | `PAYMENT METHOD REQUIRED` · `PAID — NOT APPROVED` · `LOCAL ALTERNATIVE AVAILABLE` | External pay-as-you-go API providers require user billing setup unless pointed to a local/self-hosted model | None to app owner when BYO Key; not enabled without user setup |
| **Owner-Hosted Keyless AI Proxy (`SERVER_MEDIATED_TOKEN`)** | `POTENTIAL BILLING RISK` · `OWNER DECISION REQUIRED` · `PAID — NOT APPROVED` | Requires HTTPS proxy + secret manager + Firebase App Check / Play Integrity + strict per-user quota caps | **HIGH** — automated traffic or exceeding Gemini free RPM/RPD causes direct token/compute charges to owner card |
| **Google Play Console Registration** | `PAID — NOT APPROVED` · `OWNER DECISION REQUIRED` | Mandatory one-time Google Play Developer registration fee ($25 USD) to publish APK/AAB on Play Store | One-time developer account fee before store release |

---

## 2. Perbandingan Solusi Cloud Sync & Static Hosting Biaya Rp0

Untuk menjaga biaya operasional **Rp0**, bebas iklan, dan bebas tracking:

| Opsi Infrastruktur | Estimasi Biaya | Batas Gratis & Risiko | Isolasi Privasi & Kepemilikan Data | Keputusan Arsitektur CUYA DAILY |
| :--- | :--- | :--- | :--- | :--- |
| **SAF Backup/Restore + Google Drive App** *(Default Aktif)* | **Rp0** | Tanpa kuota API proyek; memakai ruang Google Drive pribadi pengguna | 100% milik pengguna; nol server pengembang | **Default Aktif Sekarang** (`LocalSafNullSyncAdapter` fallback) |
| **Google Drive API `appDataFolder`** *(Kontrak Siap Pakai)* | **Rp0** | Kuota Drive API besar untuk file JSON per pengguna; memerlukan verifikasi OAuth Google untuk publik luas | Terisolasi di folder tersembunyi khusus aplikasi milik tiap pengguna Google | **Dipilih sebagai adapter sync resmi** (`GoogleDriveAppDataContractAdapter`) |
| **Firebase Spark Plan (Auth + Firestore)** | **Rp0** *(risiko batas kuota)* | 50k read / 20k write per hari; perlu pemantauan agar tidak melebihi batas gratis | Membutuhkan konfigurasi proyek & security rules di console pengembang | **Ditangguhkan** sampai kebutuhan sinkronisasi multi-user lintas platform muncul |
| **Supabase Free Tier** | **Rp0** *(jeda inaktivitas)* | Proyek dihentikan sementara jika tidak aktif 7 hari; batas penyimpanan 500 MB | Membutuhkan backend & migrasi skema Postgres eksternal | **Tidak dipakai** untuk arsitektur local-first saat ini |
| **GitHub Pages / Cloudflare Pages** *(Content CDN)* | **Rp0** | Bandwidth publik statis gratis untuk JSON manifest & pack bertanda tangan | Hanya memuat materi publik tanpa data pribadi pengguna | **Dipilih untuk Studio #31** (`PublisherProvisioning`) |

---

## 3. Panduan Aktivasi Eksternal di Workstation Pemilik (Owner Setup)

Seluruh konfigurasi pemilik dibaca aman oleh `app/build.gradle.kts` melalui fungsi `readOwnerConfig(name)` dengan urutan prioritas:
1. Gradle property (`-PCUYA_...=...`), atau
2. Environment variable OS (`export CUYA_...=...`), atau
3. Berkas lokal **`owner-integration.properties`** di root proyek (sudah terdaftar di `/.gitignore`, **JANGAN pernah di-commit**).

Jika properti belum diisi, aplikasi **tetap terkompilasi dan berjalan offline dengan status jujur (`OWNER_ACTION_REQUIRED` / `NOT CONFIGURED`)** tanpa menyematkan secret apa pun di APK.

### A. Mengaktifkan Google Sign-In (`CredentialManager`) & `drive.appdata` Sync
1. **Google Cloud Console**:
   - Buat/pilih proyek Google Cloud Anda dan lengkapi **OAuth Consent Screen** (`External`; gunakan status **Testing** dengan daftar test user eksplisit saat pengujian awal sebelum **In production**, nama aplikasi `CUYA DAILY`, email kontak, Privacy Policy URL, dan cakupan minimal non-sensitif `openid`, `profile`, `email`; tambahkan `https://www.googleapis.com/auth/drive.appdata` hanya jika ingin mengaktifkan sync otomatis pada fase lanjutan).
   - Buat **Web Application OAuth 2.0 Client ID** (nilai ini dipakai sebagai `serverClientId` untuk `GetGoogleIdOption` & `GetSignInWithGoogleOption` di Jetpack Credential Manager; biarkan Authorized JS origins / redirect URIs kosong).
   - Buat **Android OAuth 2.0 Client ID** dengan Package Name **`com.aistudio.cuyadaily.qxrptk`** dan daftarkan sidik jari **SHA-1 & SHA-256** dari:
     - **Play App Signing key** (Google Play Console -> App Integrity), **dan**
     - **Upload Keystore** / **Debug keystore** pengujian lokal Anda.
2. **Konfigurasi Lokal**:
   ```properties
   # owner-integration.properties (gitignored!)
   CUYA_GOOGLE_WEB_CLIENT_ID=1234567890-abcdefg.apps.googleusercontent.com
   ```
3. **Prasyarat Persetujuan & Batas Verifikasi Phase 1**:
   - **Persetujuan Atomik (`ConsentScope.GOOGLE_IDENTITY_PROFILE`)**: `CuyaViewModel` hanya menyimpan izin `GOOGLE_IDENTITY_PROFILE` ke DataStore **setelah** Credential Manager dan `verifyGoogleIdToken()` berhasil penuh; penolakan/pembatalan tidak pernah meninggalkan status izin aktif, dan mencabut izin di Studio `#19` otomatis memutus sesi serta mencabut token di Keystore Vault.
   - **Terverifikasi Lokal vs Live**: Pada Phase 1 (`200/200` unit test, `:app:lintDebug` `0 errors`), verifikasi `RS256` (`SHA256withRSA`), caching/rotasi JWKS, validasi klaim (`iss`, `aud`/`azp`, `nonce`, `exp`, `iat`/`nbf`, `sub`), deteksi Play Services, dan pembersihan token/antrean telah lulus uji lokal (`LOCAL TEST PASSED` dengan kunci RSA-2048 & gateway mock). Pengambilan JWKS langsung ke `https://www.googleapis.com/oauth2/v3/certs` dan dialog Google Play Services nyata masih **`OWNER CONFIGURATION REQUIRED`** + **`LIVE DEVICE TEST REQUIRED`**.
4. **Catatan Privasi Mutlak**:
   - Login Google **tidak pernah** meminta kata sandi Google di dalam CUYA DAILY.
   - Login Google **tidak pernah** otomatis mengaktifkan atau membuka kuota Gemini Developer API (`grantsGeminiDeveloperApiAccess = false`).

### B. Mengaktifkan AI Provider Opsional (Gemini Official API / External OpenAI-Compatible)
- **Rp0 Default**: Pengguna yang tidak mengisi kunci apa pun tetap memakai `cuya_local_rules` (`ProviderCostTier.RP0_OFFLINE_FREE`) secara penuh offline.
- **Model Registry (`ModelCapabilityRegistry`)**: Pengguna dapat memilih model (`deterministic-rules-v1`, `gemini-2.5-flash`, `gemini-2.5-flash-lite`, `gpt-4o-mini`) di **Settings** maupun **Studio #19 (`Trust, Consent & AI Governance`)**.
- **Penyimpanan Kunci Pengguna**:
  - Kunci API milik pengguna (BYO API Key dari Google AI Studio atau provider kompatibel OpenAI) disimpan terenkripsi **AES-256-GCM** di dalam perangkat melalui `AndroidKeystoreTokenVault` (`cuya_daily_oauth_vault_v1`, dikecualikan dari Android Auto Backup) dan dikirim hanya jika `ConsentScope.EXTERNAL_AI_PROVIDER` aktif.
  - Konteks sensitif seperti catatan pribadi Vault (`allowPersonalNotesSummary`) tetap **diredaksi secara default** (`ContextMinimizationReport`) dan hanya dikirim jika `ConsentScope.PERSONAL_NOTES_IN_AI_CONTEXT` diaktifkan eksplisit oleh pengguna.
  - Saat offline, kuota HTTP `429` cooldown, atau kegagalan jaringan/skema, `IntelligenceRouter` otomatis melakukan fallback aman ke `cuya_local_rules`.

### C. Mengaktifkan Hosting Konten Adaptif Statis Rp0 (`Studio #31`)
1. Buat pasangan kunci ECDSA P-256 offline memakai OpenSSL atau `PublisherSigningHelper` (lihat `project-docs/REMOTE_UPDATE_AND_PUBLISHING.md`).
2. Unggah `manifest.json` bertanda tangan & bundle pack `.json` ke **GitHub Pages / Cloudflare Pages**.
3. Isi konfigurasi publik (tanpa private key!) di `owner-integration.properties`:
   ```properties
   CUYA_CDN_MANIFEST_URL=https://username.github.io/cuya-content/manifest.json
   CUYA_TRUSTED_PUB_KEY_ID=cuya-pub-2026-01
   CUYA_TRUSTED_PUB_KEY_B64=MFkwEwYHKoZIzj0CAQYIKoZIzj0DAQcDQgAE...
   ```

### D. Release Signing, R8/ProGuard & Google Play App Bundle (`.aab`)

> **Peringatan Build Sandbox**: Apabila `CUYA_UPLOAD_*` belum disetel di workstation/CI, `app/build.gradle.kts` memakai `signingConfigs.debugConfig` agar `:app:assembleRelease` & `:app:lintVitalRelease` tetap dapat diverifikasi tanpa secret di repositori (`BuildConfig.HAS_PRODUCTION_UPLOAD_SIGNING == false`). **Build ber-`debugConfig` hanya untuk uji QA sideload internal — BUKAN untuk Google Play Store.**

| Dimensi | Build Sandbox / Sideload QA | Rilis Produksi (Workstation Pemilik / CI) |
| :--- | :--- | :--- |
| **Signing Config** | `debugConfig` (`debug.keystore`) | `uploadRelease` otomatis aktif saat `CUYA_UPLOAD_*` tersedia & file keystore ada di disk |
| **Shrinking & Obfuscation** | `isMinifyEnabled = true`, `isShrinkResources = true` + `app/proguard-rules.pro` | Sama (`isMinifyEnabled = true`, `isShrinkResources = true`, mapping `mapping.txt` disimpan untuk Play Console) |
| **Perintah Rakit Rilis** | `./gradlew :app:assembleRelease` | `./gradlew :app:bundleRelease` -> `app/build/outputs/bundle/release/app-release.aab` |

Langkah pembuatan & aktivasi Upload Keystore (di luar repositori):
```bash
# 1. Buat upload keystore (simpan di folder aman di luar repo Git, cadangkan beserta sandinya di password manager)
keytool -genkeypair -v -keystore ~/keys/cuya-upload.jks -alias cuya_upload -keyalg RSA -keysize 2048 -validity 10000

# 2. Isi variabel environment atau owner-integration.properties (gitignored):
CUYA_UPLOAD_STORE_FILE=/home/owner/keys/cuya-upload.jks
CUYA_UPLOAD_KEY_ALIAS=cuya_upload
CUYA_UPLOAD_STORE_PASSWORD=***
CUYA_UPLOAD_KEY_PASSWORD=***

# 3. Bangun Android App Bundle produksi & audit isi mapping/APK:
./gradlew :app:bundleRelease
```
Pastikan mengaktifkan **Play App Signing** di Google Play Console sebelum mengunggah ke jalur **Internal Testing**.
