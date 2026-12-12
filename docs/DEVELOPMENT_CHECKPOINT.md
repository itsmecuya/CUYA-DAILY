# CUYA DAILY — STAGE 1 DEVELOPMENT CHECKPOINT

**Last Updated:** 2026-12-12  
**Milestone:** Stage 1 Offline Core MVP (Pre-Stage 2 Baseline, siap untuk Master Development Guide permanen)

---

## 1. IDENTITAS APLIKASI RESMI

| Atribut | Nilai Resmi Terkonfigurasi | Sumber Konfigurasi |
| :--- | :--- | :--- |
| **App Name** | `CUYA DAILY` | `android/app/src/main/res/values/strings.xml` (`@string/app_name` di `AndroidManifest.xml`) |
| **Application ID** | `com.cuya.daily` | `android/app/build.gradle.kts` (`defaultConfig.applicationId`) |
| **Debug Variant Suffix** | `.debug` (`com.cuya.daily.debug`) | `android/app/build.gradle.kts` (`buildTypes.debug.applicationIdSuffix`, release tetap `com.cuya.daily`) |
| **Namespace & Kotlin Package Root** | `com.cuya.daily` | `android/app/build.gradle.kts` (`namespace`) & seluruh `74` file `.kt` |
| **Version Name** | `1.0.0` (`-debug` pada build debug) | `android/app/build.gradle.kts` (`defaultConfig.versionName`) |
| **Version Code** | `1` | `android/app/build.gradle.kts` (`defaultConfig.versionCode`) |
| **Min / Compile / Target SDK** | `23` / `37` / `37` | `android/app/build.gradle.kts` (Android 6.0 – Android 17) |
| **Toolchain** | Gradle `9.3.1` · AGP `9.1.1` · Kotlin `2.4.21` · KSP `2.3.6` · JDK `17` | `android/gradle/libs.versions.toml` & `gradle-wrapper.properties` |

---

## 2. KONDISI STAGE 1 TERBARU

- **Stage 1A (Offline Data & Seed Core):** Selesai secara kode & inspeksi statis. Room Database (`version = 1`, `cuya_daily_offline.db`, 9 tabel, `exportSchema = true`), `OfflineContentSeeder` berbasis `Mutex` + `@Upsert` idempoten, `UserPreferencesDataStore` (`cuya_daily_user_prefs`), serta `12` pelajaran bilingual (`id`/`en`) across `6` kategori (`74` kuis, `24` Decision Lab 1 langkah, referensi berlisensi terbuka) lengkap.
- **Stage 1B (Design System & ViewModel Layer):** Selesai. Material 3 Ocean Blue (Light/Dark/System), `AppStrings` (`172` kunci ID/EN sinkron), `CuyaDailyAppContainer` manual tanpa refleksi DI berat, serta `8` ViewModel berbasis `StateFlow` (`WhileSubscribed(5_000)`) dan unit test JVM (`13` suite + `3` fakes/rules).
- **Stage 1C (UI Screens & Navigation):** Selesai. `8` layar utama/pendukung (`Onboarding`, `Home`, `Learn`, `LessonDetail`, `Challenge`, `Progress`, `Bookmarks`, `Profile`, `Settings`), navigasi 5 tab, zero `INTERNET` permission, Rp0 offline-first.
- **Stage 2 & Stage 3:** **BELUM DIMULAI** sesuai batasan. Hanya terdapat placeholder preferensi default-`false` (`onlineExplorerEnabled`, `aiCompanionEnabled`) dengan penandaan eksplisit di `SettingsScreen`.

---

## 3. PERUBAHAN YANG SUDAH DILAKUKAN

### A. Penyelarasan Identitas Resmi (`com.itsmecuya.cuyadaily` → `com.cuya.daily`, `1.0.0`)
1. `android/app/build.gradle.kts`: Memperbarui `namespace` dan `applicationId` menjadi `"com.cuya.daily"`, memperbarui `versionName` menjadi `"1.0.0"`, serta mempertahankan `versionCode = 1`.
2. `android/app/proguard-rules.pro`: Memperbarui aturan keep Kotlinx Serialization ke `com.cuya.daily.core.model.**`.
3. `android/app/src/{main,test,androidTest}/java/`: Memindahkan seluruh `74` file Kotlin (`57` main, `16` test, `1` androidTest) dari direktori `com/itsmecuya/cuyadaily/...` ke `com/cuya/daily/...` dan menyelaraskan seluruh `package`, `import`, serta referensi tipe berkualifikasi penuh (`OfflineLearningRepository.kt`, `CuyaDailyAppContainer.kt`, `AppShellViewModelTest.kt`, `LessonViewModelTest.kt`).
4. `AndroidManifest.xml`, `strings.xml`, `CuyaDailyDatabase.kt`, `UserPreferencesDataStore.kt`: Terverifikasi memakai relative class names (`.CuyaDailyApplication`, `.MainActivity`), `@string/app_name` (`CUYA DAILY`), dan tidak memiliki referensi hardcoded ke package lama.
5. Dokumentasi (`README.md`, `docs/ARCHITECTURE.md`, `docs/DATABASE_AND_MIGRATION.md`, `docs/TESTING_AND_QA.md`, `docs/STAGE_1_FINAL_AUDIT.md`, `docs/DEVELOPMENT_CHECKPOINT.md`): Diselaraskan ke identitas resmi `com.cuya.daily` dan `1.0.0`.

### B. Ringkasan Hardening Stage 1 Sebelumnya
- Guard penghapusan & penyimpanan catatan refleksi + konsumsi event snackbar setelah rotasi layar (`LessonViewModel`, `LessonDetailScreen`).
- Layout layar sempit (`FlowRow` pada `CuyaLessonCard`, `weight(1f)` pada header slider font `SettingsScreen`) dan `48.dp` minimum touch targets (`CuyaStates`, `LessonDetailScreen`).
- Deduplikasi tulis DataStore saat drag slider font (`ProfileAndSettingsViewModel`).
- Proyeksi SQL `isDecisionLabCompleted` langsung di `CatalogDao`/`LearningActivityDao` (menghapus batas riwayat 200 di `ChallengeViewModel` tanpa mengubah Room `version = 1`).
- Penguatan `CuyaDailyDatabaseInstrumentedTest` dengan ID opsi seed aktual (`"di_01_opt_verify_first"`) dan >200 baris riwayat SQLite, serta penambahan `OceanBlueComponentsNarrowScaledPreview` & `OceanBlueStatesPreview`.
- Perbaikan UI/UX & state Stage 1 lanjutan (`2026-12-12`):
  - `ChallengeScreen`: kartu tappable membuka pelajaran, badge status `maxLines = 2`, tombol aksi responsif via `BoxWithConstraints` (menumpuk rapi di layar `< 330.dp` atau `fontScale >= 1.2f`), dan akses ulang Decision Lab selalu tersedia.
  - `HomeScreen`: `QuickNavButton` mendukung `maxLines = 2` rata tengah dengan tinggi minimum `64.dp`.
  - `LearnViewModel` & `CuyaDailyApp`: `openCategoryFromOverview()` menghapus kueri pencarian lama saat melompat dari kartu kategori Home/Progress, clear search tanpa delay, dan `launchSingleTop = true` pada rute `LessonDetail`.
  - `LessonViewModel` & `LessonDetailScreen`: indikator progres soal kuis terjawab (`answeredQuizCount`), fallback `CuyaEmptyState` jika `decisionScenario == null`, dan tombol *Simpan Refleksi* nonaktif saat draf belum berubah (`canSaveReflection`).
  - `ProgressViewModel` & `ProgressScreen`: `Scaffold` + `SnackbarHost` menampilkan `actionError` serta konfirmasi penghapusan data privat (`wipeCompletedAtMs`), dan tombol hapus tetap muncul bila terdapat bookmark/progres meski riwayat kosong.
  - `BookmarksScreen`: membedakan empty state hasil filter kategori vs daftar bookmark benar-benar kosong.
  - `ProfileAndSettingsViewModel`, `ProfileScreen`, & `SettingsScreen`: menambahkan `retry()`, callback `onRetry`, dan notifikasi snackbar satu kali untuk reset preferensi maupun penghapusan data privat.

---

## 4. VALIDASI YANG BENAR-BENAR DIJALANKAN

| Jenis Pemeriksaan | Status | Cakupan Aktual |
| :--- | :--- | :--- |
| **Audit Konfigurasi Identitas & Grep Lintas Repo** | **Dijalankan — LULUS** | Memeriksa seluruh `android/` dan `.github/` terhadap referensi `com.itsmecuya.cuyadaily`, `0.1.0-phase1`, `applicationId`, `namespace`, `versionCode`, `versionName`, `app_name`, `R`, `BuildConfig`, ProGuard, dan XML manifest/resources. |
| **Inspeksi Statis Skrip Otomatis (Node.js)** | **Dijalankan — LULUS (0 error)** | Memverifikasi `74` file `.kt` pasca-pembaruan: kecocokan 100% deklarasi `package` vs jalur direktori `com/cuya/daily/...`, 0 sisa `com.itsmecuya.cuyadaily`, paritas delimiter `{}`/`()`, 0 unused import, paritas `172/172` kunci `AppStrings`, integritas seed `12` pelajaran/`74` kuis/`24` Decision Lab, Room `version = 1`, `minSdk = 23`, `compileSdk = 37`, `targetSdk = 37`, validitas XML, dan konfigurasi CI. |

---

## 5. PENGUJIAN YANG MASIH BLOCKED

Karena container workspace Google AI Studio tidak menyediakan JDK, `kotlinc`, Android SDK, Gradle daemon, maupun Android Emulator, pengujian berikut **belum dijalankan** (`BLOCKED`) dan **tidak boleh diklaim lulus** sebelum dieksekusi di Android Studio atau GitHub Actions:

1. `./gradlew :app:dependencies --configuration debugRuntimeClasspath` (verifikasi dependensi transitif terhadap `minSdk 23`).
2. `./gradlew processDebugMainManifest` (verifikasi manifest merger terhadap `namespace` & `applicationId = com.cuya.daily`).
3. `./gradlew :app:testDebugUnitTest` (eksekusi 13 suite unit test JVM).
4. `./gradlew :app:lintDebug` (analisis lint Android API 23–37 & resource).
5. `./gradlew :app:assembleDebug` & `./gradlew :app:assembleRelease` (kompilasi Kotlin/Compose/KSP, generasi `app/schemas/com.cuya.daily.core.database.CuyaDailyDatabase/1.json`, dan validasi R8/ProGuard `com.cuya.daily.core.model.**`).
6. `./gradlew :app:connectedDebugAndroidTest` (eksekusi `CuyaDailyDatabaseInstrumentedTest` pada SQLite Android nyata).
7. Pengujian manual Airplane Mode pada emulator/perangkat **Android 6.0 (API 23)**, **Android 15–17 (API 35–37)**, dan profil **RAM 3 GB**.

---

## 6. KONDISI GITHUB WORKFLOW

File workflow: `.github/workflows/android-ci.yml` (`CUYA DAILY Android CI`)
- **Trigger:** Mengutamakan `workflow_dispatch` (dengan input boolean `assemble_apk`, default `true`), plus `push` (`main`/`master`) dan `pull_request` dengan filter `paths` (`android/**`) yang mengecualikan file dokumentasi (`!android/**/*.md`, `!android/docs/**`, `!android/.gitignore`) agar perubahan docs tidak memicu build ulang.
- **Efisiensi Runner & Memori:** `concurrency` membatalkan run lama pada branch/PR non-utama; `timeout-minutes: 20`; caching via `gradle/actions/setup-gradle@v4`; eksekusi Gradle digabung dengan argumen `-Dorg.gradle.jvmargs=-Xmx3072M -XX:MaxMetaspaceSize=768m -Dfile.encoding=UTF-8`.
- **Artefak & Kuota:** Retensi artefak dibatasi `retention-days: 5`; laporan failure hanya diunggah saat `if: failure()`; Debug APK (`cuya-daily-stage1-build`) + `schemas/` hanya diunggah saat `if: success()` pada `workflow_dispatch` atau `main`/`master` (bila `assemble_apk == true`). Tidak memakai layanan berbayar; durasi runtime aktual menunggu eksekusi CI pertama.

---

## 7. LANGKAH BERIKUTNYA YANG SPESIFIK

1. **Verifikasi Gradle & Unit Test Pertama:** Sinkronkan/push ke repositori dan jalankan workflow **`CUYA DAILY Android CI`** via `workflow_dispatch` (atau buka `/android/` di Android Studio dengan JDK 17 lalu jalankan `testDebugUnitTest`, `lintDebug`, dan `assembleDebug`).
2. **Commit Room Exported Schema:** Setelah build/KSP sukses pertama kali, periksa dan commit `android/app/schemas/com.cuya.daily.core.database.CuyaDailyDatabase/1.json` sebagai baseline migrasi Room `version = 1`.
3. **Verifikasi R8 & Device API 23–37:** Jalankan `assembleRelease` (memastikan aturan ProGuard `com.cuya.daily.core.model.**` bersih) dan `connectedDebugAndroidTest` + smoke test Airplane Mode pada emulator API 23 dan API 37.
4. **Dokumen Panduan Permanen Tersedia:** Lihat `/PROJECT_AI_GUIDE.md` dan `/project-docs/checkpoints/PROJECT_CONTINUATION_STATE.md` sebagai panduan permanen lintas-sesi sebelum memulai Stage 2.
