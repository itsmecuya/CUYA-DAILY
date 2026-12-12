# CUYA DAILY — STAGE 1 FINAL TECHNICAL AUDIT (STAGES 1A, 1B, 1C)

**Product:** CUYA DAILY  
**Official Identity:** `com.cuya.daily` · `versionName = "1.0.0"` · `versionCode = 1`  
**Developer:** SURYA ALFARIZKY — ITSME.CUYA  
**Tagline:** *Learn Something. Do Something. Grow Every Day.*  
**Audit Date:** 2026-12-12  
**Scope Audited:** Stage 1A (Room Schema v1, DAOs, DataStore, Repository, Bilingual Offline Seed Content), Stage 1B (Material 3 Ocean Blue Design System, AppStrings, AppContainer, ViewModels & StateFlows), Stage 1C (8 Screens, 5-Tab Navigation, MainActivity), dan Penyelarasan Identitas Resmi (`com.cuya.daily`).  

---

## 1. VERIFICATION CLASSIFICATION (STRICT SEPARATION)

| Verification Layer | Executed? | Scope & Tooling | Result |
| :--- | :--- | :--- | :--- |
| **Static Inspection (Automated Script)** | **YES** | Node.js script auditing all **74 `.kt` files** (`main`, `test`, `androidTest`), XML resources, `AndroidManifest.xml`, `CuyaDailyDatabase.kt`, `AppStrings.kt`, imports, package paths, delimiters, and WCAG contrast math. | **PASS (0 errors)** |
| **Source Code Review (Manual Line-by-Line)** | **YES** | Reviewed all 13 audit checkpoints across Stage 1A, 1B, and 1C source code + post-audit hardening. | **PASS after 3 major + 2 minor concrete fixes** |
| **Actual Kotlin / Compose Compilation** | **NO (BLOCKED)** | Container lacks JDK (`java`/`javac`), `kotlinc`, Android SDK, and Gradle daemon runtime. | **BLOCKED (Run via Android Studio / GitHub CI)** |
| **JVM Unit Tests (`testDebugUnitTest`)** | **NO (BLOCKED)** | 13 unit test files (`app/src/test/`) written, cannot execute without Gradle/JDK. | **BLOCKED (Run via Android Studio / GitHub CI)** |
| **Instrumented Room Tests (`androidTest`)** | **NO (BLOCKED)** | `CuyaDailyDatabaseInstrumentedTest` written (`app/src/androidTest/`), requires Android Emulator / physical device. | **BLOCKED (Run on Android Studio + Device)** |
| **Runtime Device Tests (API 23–37 & 3 GB RAM)** | **NO (BLOCKED)** | Requires Android 6.0 (API 23) and Android 17 (API 37) emulator/devices. | **PENDING on Device** |

---

## 2. AUDIT FINDINGS BY SEVERITY

### A. Temuan Kritis (Critical)
- **Tidak ada temuan kritis tersisa yang tidak tertangani.**
  - Tidak ada API key rahasia, backend URL, izin `INTERNET`, AI SDK, iklan, billing, atau layanan berbayar di dalam kode maupun manifest.
  - Tidak ada `OnConflictStrategy.REPLACE` pada tabel induk (`categories`, `lessons`) sehingga re-seed idempoten melalui `@Upsert` tidak pernah memicu `ON DELETE CASCADE` terhadap progres pengguna.
  - Room `version = 1` tidak diubah.

### B. Temuan Mayor (Major — Ditemukan Saat Audit & Diperbaiki Langsung)

1. **`[MAJOR-01 — FIXED]` Reset Preferensi di Settings Menghapus Status Onboarding (`UserPreferencesDataStore.kt`)**
   - **Akar Masalah:** `resetPrivacyAndPreferences()` memanggil `prefs.clear()`, yang ikut menghapus `Keys.ONBOARDING_COMPLETED`. Karena `CuyaDailyApp` mengamati `shellState.preferences.onboardingCompleted`, pengguna yang menekan *"Kembalikan Pengaturan Awal"* di `SettingsScreen` langsung terlempar keluar dari `CuyaMainScaffold` kembali ke `OnboardingScreen`.
   - **Perbaikan:** `resetPrivacyAndPreferences()` kini menyimpan nilai `ONBOARDING_COMPLETED` sebelum `prefs.clear()` dan memulihkannya jika `true`. Diuji secara statis dan diperkuat pada `ProfileAndSettingsViewModelTest` & `FakeUserPreferencesSource`.

2. **`[MAJOR-02 — FIXED]` Navigation Bar Light Mode pada Android 6.0–7.1 (API 23–25) Berisiko Ikon Putih di Atas Latar Terang (`MainActivity.kt`)**
   - **Akar Masalah:** `MainActivity` meneruskan `Color.TRANSPARENT` sebagai argumen `darkScrim` pada `SystemBarStyle.light(scrim, darkScrim)`. Pada API 23–25 (sebelum ikon navigation bar gelap didukung di API 26), `darkScrim = Color.TRANSPARENT` menonaktifkan scrim gelap bawaan AndroidX sehingga tombol navigasi 3-tombol berwarna putih di atas latar `#F6FAFD` menjadi sulit terlihat.
   - **Perbaikan:** Mengubah `darkScrim` pada `SystemBarStyle.light(...)` menjadi `Color.argb(0x80, 0x1B, 0x1B, 0x1B)` (sesuai standar `DefaultDarkScrim` AndroidX) agar kontras tetap aman di API 23–25 sambil tetap transparan penuh di API 26–37.

3. **`[MAJOR-03 — FIXED]` Risiko Duplicate Submission / Duplicate History akibat Double-Tap Satu Frame (`LessonViewModel.kt`)**
   - **Akar Masalah:** Pada implementasi sebelumnya, `isSavingAction = true` baru disetel di dalam blok `viewModelScope.launch { ... }` (asinkron), dan `selectDecisionOption()` tidak mengecek apakah `selectedDecisionOptionId == optionId`, serta `submitQuiz()` belum mengecek `quizSubmitted` di lapisan ViewModel. Ketukan ganda dalam satu frame berpotensi memicu dua penulisan ke `learning_history`.
   - **Perbaikan:** `runWriteAction` kini memeriksa dan mengunci `isSavingAction = true` secara sinkron sebelum `viewModelScope.launch`, ditambah guard `quizSubmitted` pada `submitQuiz()`, guard `selectedDecisionOptionId == optionId` pada `selectDecisionOption()`, serta `isSavingAction` pada `saveReflection()`, `markCompleted()`, dan `toggleBookmark()`.

### C. Temuan Minor (Minor)

1. **`[MINOR-01 — FIXED]` Label Jumlah Soal pada `CuyaCards.kt` Masih Menggunakan `"Q"` Hardcoded**
   - **Perbaikan:** Diganti dengan `strings.formatQuizCount(...)` (`"%d Soal"` untuk Bahasa Indonesia dan `"%d Q"` untuk English) di `AppStrings.kt` dan `CuyaCards.kt`.

2. **`[MINOR-02 — FIXED]` Batas `limit = 200` pada `ChallengeViewModel`**
   - **Akar Masalah:** Sebelumnya status `decisionLabCompleted` per pelajaran di tab `Challenge` diturunkan dari `repository.observeRecentHistory(language, limit = 200)`. Jika pengguna mencatat >200 aktivitas campuran, entri `DECISION_LAB_COMPLETED` lama berpotensi tergeser keluar jendela 200 baris meskipun `user_progress.selected_decision_option_id` masih ada di Room.
   - **Perbaikan (Tanpa Mengubah Skema `version = 1`):**
     - Memproyeksikan `CASE WHEN up.selected_decision_option_id IS NOT NULL THEN 1 ELSE 0 END AS isDecisionLabCompleted` langsung pada `CatalogDao` (`LessonSummaryRow`, `observeLessonsByCategory`, `searchLessonsOffline`) dan `LearningActivityDao` (`observeBookmarkedLessons`).
     - Menambahkan `isDecisionLabCompleted: Boolean = false` pada domain model `LessonSummary`, menyederhanakan `ChallengeViewModel` agar membaca `lesson.isDecisionLabCompleted` langsung (menghapus query `observeRecentHistory(..., 200)` sehingga lebih hemat memori di perangkat RAM 3 GB), serta menambahkan regression test `decisionLabStatus_remainsAccurateEvenWhenHistoryExceedsTwoHundredRows` di `ChallengeViewModelTest.kt` dan verifikasi SQL nyata di `CuyaDailyDatabaseInstrumentedTest.kt`.

3. **`[MINOR-03 — DOCUMENTED]` Status Kuis Ephemeral Saat Membuka Kembali `LessonDetailScreen`**
   - **Analisis:** Skor terbaik (`detail.bestQuizScore`) tersimpan permanen di `user_progress`, sedangkan status pembahasan per soal (`interaction.quizSubmitted`) bersifat per-sesi agar pengguna bisa mengulang kuis secara bersih saat membuka kembali pelajaran. Perilaku ini aman dan disengaja.

4. **`[MINOR-04 — FIXED]` Cold-Start Window Background, Touch Targets & Narrow-Screen High-Font-Scale Hardening**
   - **Perbaikan:**
     - Menambahkan `res/values/styles.xml` (`#F6FAFD`) dan `res/values-night/styles.xml` (`#0B131E`) dengan `Theme.CuyaDaily` di `AndroidManifest.xml`.
     - Mengganti `Row` meta badge di `CuyaLessonCard` (`CuyaCards.kt`) menjadi `FlowRow`, menambahkan `weight(1f)` pada label slider font di `SettingsScreen.kt`, serta memastikan tombol pada `CuyaEmptyState`, `CuyaErrorState`, dan `LessonDetailScreen` (`lessonQuizRetry`) memiliki `heightIn(min = 48.dp)`.
     - Menambahkan guard `reflectionSavedAtMs == null` + `dismissReflectionSavedNotice()` pada `LessonViewModel`/`LessonDetailScreen` agar penghapusan catatan refleksi tidak tertimpa emisi DB lama dan snackbar tidak berulang saat rotasi layar, serta deduplikasi write slider font di `ProfileAndSettingsViewModel`.
     - Memperbarui `.github/workflows/android-ci.yml` dengan filter path bebas dokumentasi, `workflow_dispatch` beropsi `assemble_apk`, `concurrency`, `timeout-minutes: 20`, satu siklus `./gradlew`, memori CI `-Xmx3072M`, serta retensi artefak 5 hari.
     - Penyempurnaan UX lanjutan: `ChallengeScreen` kartu tappable & tombol aksi responsif (`BoxWithConstraints`), `HomeScreen` `QuickNavButton` `maxLines = 2`, `LearnViewModel.openCategoryFromOverview` + `launchSingleTop = true` navigasi detail, `ProgressScreen` `SnackbarHost` & visibilitas hapus bookmark-only, `BookmarksScreen` empty state filter, `LessonDetailScreen` progres soal & fallback Decision Lab, serta `retry()` + snackbar konfirmasi `SettingsScreen`.

---

## 3. CHECKLIST VERIFIKASI 13 POIN AUDIT

| # | Fokus Audit | Status Inspeksi Kode | Catatan Audit |
| :-: | :--- | :--- | :--- |
| 1 | **Konsistensi `MainActivity`, `CuyaDailyApplication`, `CuyaDailyApp`, `NavHost`, & `CuyaDailyAppContainer`** | **PASS** | `AndroidManifest.xml` merujuk `.CuyaDailyApplication`, `.MainActivity`, dan `@style/Theme.CuyaDaily`. Container lazy di `Application`, seluruh factory ViewModel tersambung ke 1 instance `OfflineLearningRepository` & `UserPreferencesDataStore`. |
| 2 | **Lifecycle ViewModel & `NavBackStackEntry`** | **PASS** | Tab `Home`, `Learn`, `Challenge`, `Progress` terikat ke `NavBackStackEntry` masing-masing dengan `saveState = true`/`restoreState = true`. `ProfileAndSettingsViewModel` dibagikan tunggal di `CuyaMainScaffold`. Semua `StateFlow` memakai `WhileSubscribed(5_000)` + `collectAsStateWithLifecycle()`. |
| 3 | **Duplicate Quiz Submission, History, & Completion** | **PASS (Fixed)** | Guard sinkron `isSavingAction`, `quizSubmitted`, `isCompleted`, dan `selectedDecisionOptionId == optionId` menutup race double-tap. |
| 4 | **Konsistensi Decision Lab & Refleksi** | **PASS (Hardened)** | Pilihan Decision Lab & refleksi tersimpan atomik melalui `@Transaction` di `LearningActivityDao` (`user_progress` + `learning_history`). `LessonViewModel` menjaga draf refleksi tidak tertimpa emisi DB (`hasEditedReflection` & `reflectionSavedAtMs == null`) dan mengonsumsi event snackbar pasca tampil. |
| 5 | **Seluruh Jalur Penghapusan Data Privat** | **PASS** | Kedua jalur (`ProgressScreen` & `SettingsScreen`) wajib melewati `AlertDialog` konfirmasi dan memanggil `repository.clearAllPrivateData()` (`learning_history`, `bookmarks`, `user_progress` dibersihkan atomik tanpa menghapus materi offline). |
| 6 | **Onboarding Skip, Persistence, & First-Launch** | **PASS (Fixed)** | `SeedUiState.Loading` menahan render hingga DataStore & seed Room siap sehingga tidak terjadi kedipan onboarding. *Skip* dan *Start Learning* sama-sama memanggil `setOnboardingCompleted(true)`. Reset pengaturan di Settings tidak lagi menghapus `onboardingCompleted`. |
| 7 | **Pergantian Bahasa Langsung ke Seluruh Layar** | **PASS (Fixed)** | `CuyaDailyTheme` menyediakan `LocalAppStrings` reaktif terhadap `UserPreferences.language`; seluruh ViewModel melakukan `flatMapLatest` pada perubahan bahasa DataStore; minor label `"Q"` sudah dilokalkan (`%d Soal` / `%d Q`). |
| 8 | **Konsistensi Tema & Reader Font Scale** | **PASS (Hardened)** | `CuyaDailyTheme` mengikat `Light`, `Dark`, dan `System` + `createCuyaTypography(readerFontScale)` terpasang di root `MainActivity`. Slider Settings membatasi `[0.85f..1.40f]`, mendiskon tulis duplikat, dan menjaga layout layar sempit tetap aman hingga `1.40x`. |
| 9 | **Fungsi Nyata Seluruh Tombol & Navigasi** | **PASS** | Tidak ada tombol dead-end atau callback kosong. Semua CTA Onboarding, Home, Learn, Lesson (4 tahap), Challenge, Progress, Bookmarks (termasuk Snackbar Undo), Profile, dan Settings terhubung ke rute/aksi nyata dengan touch target minimal `48.dp`. |
| 10 | **Batas 200 Aktivitas `ChallengeViewModel`** | **PASS (Fixed)** | Diperbaiki tanpa mengubah skema Room v1 dengan proyeksi SQL `isDecisionLabCompleted` langsung dari `user_progress.selected_decision_option_id`. |
| 11 | **Potensi Crash Android API 23–37** | **PASS (Inspeksi Statis)** | `minSdk = 23`, `compileSdk = 37`, `targetSdk = 37`. Tidak ada `@RequiresApi`, `dynamicColor`, atau API di atas 23 tanpa pengaman (`Locale.forLanguageTag` = API 21+; `enableEdgeToEdge` dengan `darkScrim` API 23–25 + `Theme.CuyaDaily` API 21+ telah terpasang). |
| 12 | **Transparansi Fitur Placeholder Tahap Lanjutan** | **PASS** | Sakelar `Online Explorer (Tahap 2 — Belum Aktif)` dan `Optional AI Companion (Tahap 3 — Belum Aktif)` di `SettingsScreen` diberi label eksplisit dan penjelasan bahwa Tahap 1 tidak memiliki izin jaringan maupun AI SDK. |
| 13 | **Kepatuhan Prinsip Rp0 & Zero Network/AI/Ads/Billing** | **PASS** | `AndroidManifest.xml` tidak memiliki `INTERNET`; `libs.versions.toml` & `app/build.gradle.kts` bersih dari SDK AI, HTTP client, ads, atau billing; seluruh materi berasal dari seed offline lokal. |

---

## 4. RISIKO YANG BELUM DAPAT DIVERIFIKASI DI WORKSPACE INI

1. **Resolusi Dependensi Transitif & Manifest Merger (`compileSdk = 37`, `minSdk = 23`):** Hanya inspeksi manual `libs.versions.toml` dan `build.gradle.kts` yang dilakukan; pembuktian final bahwa tidak ada library transitif yang menuntut `minSdk > 23` membutuhkan eksekusi `./gradlew :app:dependencies` dan `./gradlew processDebugMainManifest` di Android Studio atau CI.
2. **Kompilasi Kotlin 2.4.21 + AGP 9.1.1 + KSP 2.3.6 + Compose BOM 2026.02.00:** Overload komponen Compose Material 3 (`NavigationBarItem`, `Slider`, `TopAppBar`, `FilterChip`, `FlowRow`) dan kode generasi Room KSP belum dikompilasi oleh compiler aktual.
3. **Kinerja Memori & Perilaku System Insets pada Perangkat Nyata RAM 3 GB (API 23 & API 37):** Konsumsi heap saat scrolling `LazyColumn` dan konsistensi `safeDrawingPadding()` pada notch/gesture bar perangkat fisik Android 6.0 hingga Android 17 belum diuji runtime.

---

## 5. DAFTAR PENGUJIAN ANDROID STUDIO YANG WAJIB DIJALANKAN

1. Gradle Sync & Wrapper verification: `./gradlew --version` (Gradle 9.3.1, JDK 17).
2. Dependency & Manifest audit: `./gradlew :app:dependencies --configuration debugRuntimeClasspath` dan `./gradlew processDebugMainManifest`.
3. Kompilasi penuh + KSP Room schema generation: `./gradlew compileDebugKotlin` (pastikan `app/schemas/com.cuya.daily.core.database.CuyaDailyDatabase/1.json` terbentuk).
4. Seluruh JVM Unit Test (13 file test): `./gradlew testDebugUnitTest`.
5. Instrumented Room Database Test (`androidTest`): `./gradlew connectedDebugAndroidTest`.
6. Android Lint & Release shrinking check: `./gradlew lintDebug` dan `./gradlew assembleRelease` (uji aturan `proguard-rules.pro` dengan `isMinifyEnabled = true`).

---

## 6. DAFTAR PENGUJIAN PERANGKAT (EMULATOR & FISIK)

1. **Android 6.0 (API 23 — Target Minimum):**
   - Verifikasi startup seed offline (12 pelajaran, 6 kategori, 74 soal kuis, 24 Decision Lab).
   - Verifikasi kontras ikon 3-button navigation bar dan status bar pada tema Light & Dark serta window background `Theme.CuyaDaily`.
   - Verifikasi `Locale.forLanguageTag` pada `ProgressScreen` & pergantian bahasa ID/EN.
2. **Android 15–17 (API 35–37 — Edge-to-Edge Wajib):**
   - Verifikasi `safeDrawingPadding()` bebas tumpang tindih dengan status bar, cutout kamera, dan gesture navigation bar.
3. **Perangkat RAM 3 GB (Low-Memory Profile):**
   - Buka seluruh 5 tab, keluar-masuk beberapa pelajaran, ubah font scale ke `1.40x`, lakukan rotasi layar, dan pantau Android Profiler (tidak ada kebocoran memory/OOM).
4. **Skenario End-to-End Offline Total (Airplane Mode):**
   - Onboarding → Home → Learn (search + filter) → Lesson Detail (Konsep → Kuis → Decision Lab → Refleksi → Selesai) → Challenge → Bookmarks (hapus + Undo) → Progress (riwayat) → Settings (ubah bahasa, tema, font scale, reset preferensi tanpa kembali ke Onboarding, lalu hapus data privat).

---

## 7. KRITERIA KELULUSAN STAGE 1 (EXIT CRITERIA)

Stage 1 dinyatakan lulus penuh (*Production-Ready Offline Core MVP*) hanya jika seluruh kriteria berikut terpenuhi:
1. Seluruh build Gradle (`assembleDebug`, `assembleRelease`, `lintDebug`) lolos **0 error** di Android Studio / GitHub CI dengan AGP 9.1.1, Kotlin 2.4.21, `minSdk 23`, `compileSdk 37`, `targetSdk 37`.
2. Seluruh **13 file JVM unit test** (`./gradlew testDebugUnitTest`) lolos 100%, ditambah instrumented test Room (`CuyaDailyDatabaseInstrumentedTest`) lolos.
3. Pengujian Airplane Mode pada perangkat/emulator **API 23** dan **API 37** lolos seluruh alur inti tanpa crash, tanpa kebocoran UI insets, dan tanpa kehilangan data saat rotasi layar atau restart aplikasi.
4. Tidak ada izin `INTERNET`, tidak ada panggilan jaringan, dan seluruh konten inti tersedia dalam Bahasa Indonesia dan English secara utuh.

---

## 8. MATRIKS STATUS PEKERJAAN STAGE 1

| Pekerjaan | Status | Keterangan |
| :--- | :--- | :--- |
| Arsitektur Android Native, Gradle 9.3.1 / AGP 9.1.1 / Kotlin 2.4.21 | **DONE** | Konfigurasi & wrapper lengkap (`minSdk 23`, `compileSdk 37`, `targetSdk 37`). |
| Stage 1A: Room DB v1, DAO, DataStore, Repository, 12 Pelajaran Bilingual | **DONE** | 24 lokalizasi pelajaran, 74 soal kuis, 24 Decision Lab 1 langkah, referensi berlisensi. |
| Stage 1B: Design System Ocean Blue, AppStrings (172 key), 8 ViewModel + Test | **DONE** | Seluruh komponen aksesibel >= 48dp, kontras WCAG AA terhitung, `StateFlow` siap. |
| Stage 1C: 8 Layar Utama & Pendukung + Navigasi 5 Tab + `MainActivity` | **DONE** | Seluruh layar terhubung langsung ke Repository melalui ViewModel tanpa data dummy. |
| Audit Sumber Kode & Hardening Final Stage 1 (3 Mayor + 4 Minor) | **DONE** | Reset preferensi, scrim API 23–25, guard double-tap, lokalisasi soal, penghapusan batas 200 Challenge, cold-start theme, `FlowRow` layar sempit, `48.dp` touch target, snackbar/draft reflection hardening. |
| Instrumented Test, Compose Previews, GitHub CI Hemat Kuota & Dokumentasi | **DONE** | `CuyaDailyDatabaseInstrumentedTest` (>200 baris SQLite), `DesignSystemPreviews` (Light/Dark/Narrow 1.40x), `.gitignore`, `.github/workflows/android-ci.yml`, dan 7 dokumen di `android/`. |
| Inspeksi Statis Otomatis (74 file Kotlin, XML, Manifest, Paritas String) | **DONE** | 0 error statis pasca hardening terakhir. |
| Penyelarasan Identitas Aplikasi Resmi (`com.cuya.daily`, `1.0.0`, `versionCode = 1`) | **DONE** | `build.gradle.kts`, `proguard-rules.pro`, 74 file Kotlin (`main`/`test`/`androidTest`), struktur direktori `com/cuya/daily/`, dan dokumentasi disinkronkan; detail ada di `docs/DEVELOPMENT_CHECKPOINT.md`. |
| Kompilasi Gradle Aktual & Eksekusi Unit Test (`./gradlew testDebugUnitTest`) | **BLOCKED** | Terhalang ketiadaan JDK, Kotlin compiler, dan Android SDK di workspace container ini; siap dijalankan di Android Studio / GitHub CI. |
| Instrumented Test & Pengujian Perangkat API 23–37 / RAM 3 GB | **PENDING** | Menunggu eksekusi di Android Studio + emulator/perangkat fisik. |
| Stage 2 (Online Knowledge Explorer & Paket Konten Terunduh) | **PENDING** | Belum dimulai sesuai instruksi; menunggu kelulusan & persetujuan Stage 1. |
