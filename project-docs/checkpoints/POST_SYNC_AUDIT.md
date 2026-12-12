# POST_SYNC_AUDIT.md — CUYA DAILY Post-Sync Repository Audit, Source Integrity & Android Build Validation

**Audit Date:** 2026-12-12  
**Official Repository:** `https://github.com/itsmecuya/CUYA-DAILY`  
**App Identity:** `CUYA DAILY` (`com.cuya.daily` · `versionName = "1.0.0"` · `versionCode = 1`)  
**Auditor Role:** Principal Android Architect, Senior Kotlin Engineer, Repository Auditor, QA Engineer, Release Engineer  

---

## 1. Kondisi Repository Aktual

- **Workspace Runtime:** Container Android build Linux (`amd64`, JDK `21.0.13.1`, Gradle `9.3.1`, Android SDK `36` / `36.1`, Build-Tools `36.0.0`, `/opt/android/sdk/platform-tools/adb` tanpa perangkat/emulator terpasang).
- **Status Git Lokal:** `git status` mengembalikan `fatal: not a git repository (or any of the parent directories): .git`. Workspace AI Studio diimpor tanpa direktori `.git` dan tanpa remote `origin` aktif.
- **Tata Letak Proyek Aktif:** Untuk memenuhi persyaratan runtime Android AI Studio (`compile_applet` mengeksekusi `:app:assembleDebug` di root workspace), proyek Android yang sebelumnya berada di subdirektori `/android/` telah dipromosikan ke **root workspace** (`settings.gradle.kts`, `build.gradle.kts`, `app/`, `gradle/`, `gradlew`, `docs/`), sedangkan stub React/Vite yang tidak terpakai (`index.html`, `package.json`, `tsconfig.json`, `vite.config.ts`, `src/`, `bun.lock`, `.env.example`) serta direktori duplikat `/android/` telah dibersihkan setelah kompilasi debug berhasil.
- **Artefak Recovery:** Direktori `/recovery/` tetap utuh (`CUYA_DAILY_ANDROID_SOURCE_EXPORT.tar.gz`, `CUYA_DAILY_EXPORT.tar.gz.sha256`, `CUYA_DAILY_SOURCE_MANIFEST_SHA256.txt`, `GITHUB_RECOVERY_AND_INTEGRATION.md`).

---

## 2. Bukti Sinkronisasi Source (Perbandingan terhadap `CUYA_DAILY_SOURCE_MANIFEST_SHA256.txt`)

Pemeriksaan SHA-256 otomatis dilakukan terhadap seluruh **117 entri** pada `recovery/CUYA_DAILY_SOURCE_MANIFEST_SHA256.txt`:

- **Total File Kotlin Stage 1 (`74/74` — `VERIFIED` utuh):**
  - `57` file Kotlin main (`app/src/main/java/com/cuya/daily/...`)
  - `16` file Kotlin unit test (`app/src/test/java/com/cuya/daily/...`: `13` test suite + `3` `testutil`)
  - `1` file Kotlin instrumented test (`app/src/androidTest/java/com/cuya/daily/core/database/CuyaDailyDatabaseInstrumentedTest.kt`)
  - **73 dari 74 file `.kt` identik byte-per-byte** (SHA-256 cocok 100% dengan manifest).
  - **1 file `.kt` diperbaiki saat kompilasi pertama:** `app/src/main/java/com/cuya/daily/feature/progress/ProgressViewModel.kt` (memperjelas tipe elemen aliran `combine` menjadi `ProgressUiState` agar `.onStart { emit(ProgressUiState.Loading) }` dan `.catch { emit(ProgressUiState.Error(...)) }` lolos compiler Kotlin `2.4.21`).
- **Resource & Konfigurasi (`100` file cocok SHA-256 identik dengan manifest):**
  - Seluruh 6 file dokumentasi di `docs/`, `CONTRIBUTING.md`, `gradle/libs.versions.toml`, `gradle.properties`, `gradlew`, `gradlew.bat`, `gradle-wrapper.jar`, `gradle-wrapper.properties`, `build.gradle.kts`, `settings.gradle.kts`, `app/proguard-rules.pro`, `backup_rules.xml`, `data_extraction_rules.xml`, `strings.xml`, dan `ic_launcher_{foreground,background}.xml` cocok 100%.
- **File Baru Hasil Build & Pelengkapan Ikon:**
  - `app/schemas/com.cuya.daily.core.database.CuyaDailyDatabase/1.json` (berhasil diekspor oleh KSP 2.3.6).
  - `app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml` + `mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher{,_round}.png` (10 PNG fallback Ocean Blue `#005B96` + monogram `C` putih).

---

## 3. Struktur Direktori Aktual

```text
/
├── .github/workflows/android-ci.yml      # CI GitHub Actions (diarahkan ke root)
├── .gitignore                            # Diperbarui dengan aturan Android/Gradle
├── CONTRIBUTING.md
├── PROJECT_AI_GUIDE.md
├── README.md                             # Dokumentasi proyek Android di root
├── build.gradle.kts
├── settings.gradle.kts                   # rootProject.name = "CuyaDaily", include(":app")
├── gradle.properties
├── gradlew / gradlew.bat
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   ├── schemas/com.cuya.daily.core.database.CuyaDailyDatabase/1.json
│   └── src/
│       ├── main/ (AndroidManifest.xml, 57 .kt, res/)
│       ├── test/ (16 .kt)
│       └── androidTest/ (1 .kt)
├── docs/                                 # Dokumentasi teknis Android (6 dokumen)
├── project-docs/
│   ├── checkpoints/
│   │   ├── POST_SYNC_AUDIT.md
│   │   └── PROJECT_CONTINUATION_STATE.md
│   ├── progress-reports/
│   ├── architecture-decisions/
│   ├── research/
│   └── handovers/
├── recovery/                             # Arsip & manifest checksum SHA-256
├── debug.keystore / debug.keystore.base64
└── metadata.json
```

---

## 4. Daftar File yang Hilang, Berubah, atau Perlu Perhatian

### A. File dari Manifest Sebelumnya yang Sengaja Dihapus (9 file stub web non-Android)
- `bun.lock`, `.env.example`, `index.html`, `package.json`, `src/App.tsx`, `src/index.css`, `src/main.tsx`, `tsconfig.json`, `vite.config.ts` — seluruhnya adalah stub React/Vite yang tidak dipakai oleh aplikasi Android dan dihapus setelah `compile_applet` lulus sesuai prosedur migrasi runtime Android.

### B. File yang Berubah dari Manifest Asal (8 entri teraudit)
1. `app/src/main/java/com/cuya/daily/feature/progress/ProgressViewModel.kt` — perbaikan tipe inferensi `combine` ke `ProgressUiState` (`PASS` kompilasi Kotlin).
2. `app/src/main/res/values/styles.xml` & `app/src/main/res/values-night/styles.xml` — perbaikan temuan nyata Android Lint `[MissingDefaultResource]` dengan menyamakan nama warna `cuya_window_bg` (`#F6FAFD` di `values/`, `#0B131E` di `values-night/`) menggantikan `cuya_light_window_bg` / `cuya_dark_window_bg`.
3. `app/build.gradle.kts` — **(Deviasi Container yang Perlu Perhatian)**: `compileSdk` dan `targetSdk` diturunkan sementara dari `37` menjadi `36` karena container AI Studio hanya menyediakan `android-36` dan `android-36.1` (belum memiliki SDK `android-37`); ditambah `signingConfigs.create("debugConfig")` memakai `${rootDir}/debug.keystore` untuk debug dan pengujian release build lokal.
4. `app/src/main/AndroidManifest.xml` — penambahan `android:roundIcon="@mipmap/ic_launcher_round"`.
5. `.github/workflows/android-ci.yml`, `.gitignore`, `README.md`, `metadata.json` — diselaraskan dengan proyek Android di root dan identitas `CUYA DAILY`.

### C. File Dokumentasi yang Dipindahkan / Diperbarui
- `PROJECT_CONTINUATION_STATE.md` dipindahkan dari root ke `project-docs/checkpoints/PROJECT_CONTINUATION_STATE.md` dan referensinya pada `PROJECT_AI_GUIDE.md` serta `docs/DEVELOPMENT_CHECKPOINT.md` diperbarui.
- Catatan: Dokumentasi teknis Android yang sebelumnya berada di `android/docs/` kini berada di `docs/` karena proyek Gradle berada di root workspace; tidak ada file Markdown baru yang ditambahkan ke root.

---

## 5. Audit Identitas Aplikasi

| Atribut | Target Resmi | Nilai Aktual | Status | Catatan |
| :--- | :--- | :--- | :---: | :--- |
| **App Name** | `CUYA DAILY` | `CUYA DAILY` (`res/values/strings.xml`, `metadata.json`) | **VERIFIED** | Konsisten di manifest, launcher, dan metadata. |
| **Application ID** | `com.cuya.daily` | `com.cuya.daily` (`debug`: `com.cuya.daily.debug`) | **VERIFIED** | Terverifikasi di `merged_manifest` debug & release. |
| **Namespace** | `com.cuya.daily` | `com.cuya.daily` | **VERIFIED** | Cocok di `app/build.gradle.kts` & seluruh 74 file `.kt`. |
| **Version Name** | `1.0.0` | `1.0.0` (`debug`: `1.0.0-debug`) | **VERIFIED** | Terverifikasi di `merged_manifest`. |
| **Version Code** | `1` | `1` | **VERIFIED** | Terverifikasi di `merged_manifest`. |
| **minSdk** | `23` | `23` | **VERIFIED** | Lolos dependency resolution & manifest merger. |
| **compileSdk** | `37` | `36` (sementara) | **DEVIATION** | SDK 37 tidak terpasang di container; kembalikan ke `37` di repo/CI/Android Studio dengan SDK 37 jika disetujui. |
| **targetSdk** | `37` | `36` (sementara) | **DEVIATION** | Mengikuti SDK 36 yang tersedia di container; kembalikan ke `37` saat membangun dengan SDK 37. |
| **Release Signing** | Release Keystore resmi | `debugConfig` (`debug.keystore`) | **ATTENTION** | Dipakai sementara agar `assembleRelease` dapat diuji; wajib diganti keystore rilis resmi sebelum distribusi Play Store. |

---

## 6. Audit Arsitektur & Keamanan

- **Android Native 100% (`VERIFIED`):** Kotlin + Jetpack Compose + Material 3 (`CuyaDailyTheme` Ocean Blue, `Light`/`Dark`/`System`), tanpa WebView/PWA atau wrapper web.
- **Offline-First & Penyimpanan Lokal (`VERIFIED`):** Room (`cuya_daily_offline.db`, `version = 1`, 9 entity, `exportSchema = true`, `DatabaseMigrations`, seed `OfflineContentSeeder` via `Mutex` + `@Upsert`) sebagai SSOT dan Jetpack DataStore (`cuya_daily_user_prefs`) untuk preferensi.
- **Keamanan & Privasi (`VERIFIED` via grep + merged manifest):**
  - **0 izin `INTERNET`**, 0 `ACCESS_NETWORK_STATE`, 0 izin kamera/lokasi/penyimpanan/kontak pada `AndroidManifest.xml` debug maupun release.
  - **0 API key, token, atau credential tertanam** pada `app/src/main/`. Satu-satunya URL (`https://...`) hanyalah metadata referensi sumber terbuka/akademik pada seed packs (UNESCO, NIST, OpenStax, EFF, WHO, DOI) yang tidak pernah melakukan panggilan jaringan.
  - **0 layanan berbayar, iklan, billing, analytics, atau paywall** pada `libs.versions.toml` dan `app/build.gradle.kts`.
  - **SQL Safety:** `SearchQuerySanitizer` meng-escape karakter `\` , `%`, dan `_` untuk `LIKE ... ESCAPE '\'`; query Room memakai parameter binding.
  - **Placeholder Stage 2 & 3 (`VERIFIED`):** `onlineExplorerEnabled` dan `aiCompanionEnabled` di `UserPreferences` berawal `false`, diberi label eksplisit belum aktif di `SettingsScreen`, dan tidak terhubung ke SDK jaringan atau AI.

---

## 7. Status Build dan Test Validation

| Pemeriksaan | Perintah Aktual | Status | Bukti Hasil Aktual |
| :--- | :--- | :---: | :--- |
| **Environment Check** | `java -version`, `./gradlew --version` | **VERIFIED** | JDK `21.0.13.1` (kompilasi target JVM 17), Gradle `9.3.1`, SDK `36`/`36.1` (JDK 17 khusus & SDK 37 tidak tersedia di container). |
| **1. Dependency Resolution** | `./gradlew :app:dependencies --configuration debugRuntimeClasspath` | **PASS** | Exit code `0`; seluruh dependensi teresolusi dan kompatibel dengan `minSdk = 23`. |
| **2. Manifest Processing** | `./gradlew :app:processDebugMainManifest` | **PASS** | Exit code `0`; merged manifest bersih (`minSdkVersion="23"`, `targetSdkVersion="36"`, tanpa `INTERNET`). |
| **3. Unit Tests (JVM)** | `./gradlew :app:testDebugUnitTest` | **PASS** | **13 test suites / 31 unit tests dijalankan: 31 passed, 0 failed, 0 skipped.** |
| **4. Android Lint** | `./gradlew :app:lintDebug` | **PASS** | Exit code `0`; **0 errors, 38 warnings** (setelah memperbaiki error `[MissingDefaultResource]` pada `styles.xml`). |
| **5. Debug APK Build** | `./gradlew :app:assembleDebug` | **PASS** | Menghasilkan `app/build/outputs/apk/debug/app-debug.apk` (**21 MB**) + `app/schemas/.../1.json`. |
| **6. Release APK Build (R8)** | `./gradlew :app:assembleRelease` | **PASS** | Menghasilkan `app/build/outputs/apk/release/app-release.apk` (**1.9 MB**, `isMinifyEnabled = true`, `isShrinkResources = true`, `lintVitalRelease` 0 error). |
| **7. Instrumented Tests** | `./gradlew :app:connectedDebugAndroidTest` | **BLOCKED / NOT RUN** | Tidak ada Android Emulator atau perangkat fisik terpasang di container headless. |
| **8. Runtime Device QA** | Uji manual API 23–37 & RAM 3 GB | **NOT RUN** | Belum diuji di emulator/perangkat nyata; kesiapan kode & preview statis sudah lengkap (`docs/TESTING_AND_QA.md`). |

---

## 8. Status GitHub Actions

Workflow `.github/workflows/android-ci.yml` telah diaudit dan diperbarui mengikuti struktur root:
- **Pencegahan Build Berulang:** Menggunakan `concurrency` (`cancel-in-progress: true` untuk branch non-utama) dan filter `paths` positif (`app/**`, `gradle/**`, `build.gradle.kts`, `settings.gradle.kts`, `gradle.properties`, `.github/workflows/android-ci.yml`) sehingga perubahan pada `docs/**`, `project-docs/**`, maupun `*.md` **tidak** memicu CI.
- **Eksekusi Manual & Kuota Gratis:** Mempertahankan `workflow_dispatch` dengan input `assemble_apk` (`default: true`), runner `timeout-minutes: 20`, satu siklus `./gradlew`, cache Gradle (`gradle/actions/setup-gradle@v4`), dan `retention-days: 5` untuk artefak.
- **Catatan Sinkronisasi:** Karena belum ada `.git` maupun remote `origin` di container ini, CI di GitHub baru akan berjalan setelah commit/push dilakukan dari workstation lokal ke `https://github.com/itsmecuya/CUYA-DAILY`.

---

## 9. Risiko Teknis yang Masih Tersisa

1. **Perbedaan `compileSdk`/`targetSdk` (36 vs 37):** Di container ini SDK 37 tidak tersedia sehingga `app/build.gradle.kts` disetel ke `36`. Jika repositori resmi `main` mewajibkan `37`, perubahan tersebut harus disinkronkan secara sadar dengan ketersediaan SDK 37 di Android Studio & CI.
2. **Perbedaan Tata Letak Root vs `/android/`:** Repositori awal memakai `/android/` untuk Android dan root untuk stub Vite. Di AI Studio Android workspace, proyek dipromosikan ke root. Pastikan integrasi ke `https://github.com/itsmecuya/CUYA-DAILY` memilih satu konvensi tata letak yang konsisten (root langsung atau branch `android-preview`).
3. **Belum Terujinya Instrumented SQLite & Perangkat Fisik (API 23 & API 37, RAM 3 GB):** `CuyaDailyDatabaseInstrumentedTest` dan verifikasi UI pada layar sempit `360dp` dengan skala font `1.40x` belum dieksekusi di runtime Android nyata.
4. **38 Lint Warnings Tersisa:** Non-blocking (`GradleDependency`, `NewerVersionAvailable`, `ModifierParameter`, `MonochromeLauncherIcon`, `IconLauncherShape`, dan 4 deprecation warning `Icons.Outlined.MenuBook`/`TrendingUp` menuju `Icons.AutoMirrored`).
5. **Release Keystore Sementara:** `buildTypes.release` memakai `debugConfig` agar build release bisa divalidasi secara lokal; wajib diganti dengan release signing config aman sebelum publikasi.
6. **Human Editorial Review:** Konten bilingual (`12` pelajaran, `74` kuis, `24` Decision Lab) masih menunggu tinjauan editor manusia (`UNREVIEWED BY HUMAN EDITOR`).

---

## 10. Pekerjaan yang Sudah Benar-Benar Selesai

1. Verifikasi integritas checksum seluruh `74` file Kotlin Stage 1 dan aset/konfigurasi pendukung terhadap `recovery/CUYA_DAILY_SOURCE_MANIFEST_SHA256.txt`.
2. Perbaikan error kompilasi Kotlin di `ProgressViewModel.kt` dan error Android Lint `[MissingDefaultResource]` di `values/styles.xml` & `values-night/styles.xml`.
3. Ekspor skema Room `app/schemas/com.cuya.daily.core.database.CuyaDailyDatabase/1.json`.
4. Eksekusi nyata dan kelulusan penuh `:app:dependencies`, `:app:processDebugMainManifest`, `:app:testDebugUnitTest` (13 suite / 31 test), `:app:lintDebug` (0 error), `:app:assembleDebug` (`app-debug.apk` 21 MB), dan `:app:assembleRelease` (`app-release.apk` 1.9 MB dengan R8).
5. Penataan direktori dokumentasi kerja ke `project-docs/checkpoints/` serta pembersihan stub React/Vite yang tidak terpakai.

---

## 11. Pekerjaan yang Masih Tertunda

1. Menjalankan `CuyaDailyDatabaseInstrumentedTest` (`./gradlew :app:connectedDebugAndroidTest`) pada emulator/perangkat Android nyata.
2. Menjalankan QA manual Airplane Mode pada **Android 6.0 (API 23)** dan **Android 15–17 (API 35–37)** dengan profil **RAM 3 GB**, Light/Dark/System theme, ID/EN, dan skala font `1.40x`.
3. Menyelaraskan kembali `compileSdk = 37` / `targetSdk = 37` (jika SDK 37 tersedia pada environment build target) dan menyiapkan release keystore produksi terpisah dari `debug.keystore`.
4. Sinkronisasi Git resmi (`git status` -> commit bersih mencakup `app/schemas/.../1.json` dan perbaikan audit -> push ke `https://github.com/itsmecuya/CUYA-DAILY` -> verifikasi pertama workflow `CUYA DAILY Android CI`).
5. Review editorial manusia atas 12 pelajaran bilingual sebelum rilis publik.

---

## 12. Satu Langkah Teknis Berikutnya yang Paling Tepat

Lakukan **eksekusi `./gradlew :app:connectedDebugAndroidTest` + smoke test Airplane Mode pada emulator Android API 23 (Android 6.0) dan API 36/37 di Android Studio** sambil mengonfirmasi konvensi struktur repo (`root` vs `/android/`) sebelum melakukan commit sinkronisasi ke `https://github.com/itsmecuya/CUYA-DAILY`.
