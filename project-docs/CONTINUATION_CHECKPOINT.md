# CUYA DAILY — Continuation Checkpoint (`v1.3.1`)

- **Package ID**: `com.aistudio.cuyadaily.qxrptk`
- **Version**: `1.0.0` (`versionCode = 1`; current milestone `v1.3.1 — Field QA Preparation & Release Safety Validation`)
- **Min / Target / Compile SDK**: `24` (Android 7.0+) / `36` / `36`
- **Biaya Operasional**: **Rp0**
- **Status Stage 1–5 (`v1.0.5`)**: **PASS (`113/113` JVM unit tests PASS across `12` suites)**
- **Status Expansion Foundations 1–10 (`v1.1.0-foundations`)**: **PASS (`133/133` JVM unit tests PASS across `18` suites)**
- **Status Expansion Wave 1 (`v1.2.0-wave1`)**: **PASS (`146/146` JVM unit tests PASS across `19` suites)**
- **Status Independent Audit & Hardening (`v1.2.1`)**: **PASS (`153/153` JVM unit tests PASS across `19` suites | Debug Compile PASS)**
- **Status Pre-Integration Release Candidate (`v1.3.0-rc`)**: **PASS (`161/161` JVM unit tests PASS across `20` suites | Debug Compile & Release APK PASS)**
- **Status Field QA Prep & Release Safety Validation (`v1.3.1`)**: **PASS (`162/162` JVM unit tests PASS across `20` suites | `compile_applet` PASS | `:app:lintDebug` PASS (`0 errors`, `40 warnings`, `1 hint`) | `./gradlew :app:assembleRelease` & `:app:lintVitalRelease` PASS (`14.57 MiB`, `debugConfig` QA-only, NOT Play ready) | Physical Device / 3 GB RAM / Live CDN / Git Remote: NOT RUN / UNAVAILABLE)**

## Ringkasan Pembaruan Terbaru — Field QA Prep & Release Safety (`v1.3.1`)
- **Temuan & Perbaikan Terbukti Saat Audit + Static Analysis**:
  - **`AdaptiveUpdateEngine.kt` (`NewApi` API 24 Fix)**: Mengganti `java.util.Base64.getDecoder()` (API 26+) dengan `decodeBase64Strict()` yang aman untuk Android 7.0–7.1 (`minSdk = 24`), menutup risiko crash verifikasi tanda tangan ECDSA P-256 pada perangkat API 24–25 serta menyelesaikan 4 error Lint `[NewApi]`.
  - **`ServiceDiagnostics.kt` & `ServiceDiagnosticsTest.kt`**: Menambahkan validasi `isValidSafeHttpsUrl()` sebelum koneksi, `instanceFollowRedirects = false`, propagasi `CancellationException`, serta `safeLogDebug`/`safeLogWarn` agar teruji di JVM murni (+1 test menjadi `4` test).
  - **`ConnectedServicesCard.kt`**: Memindahkan baca/tulis SAF (JSON backup/restore hingga `5 MB` dan ekspor CSV) ke `Dispatchers.IO` menggunakan `applicationContext` agar thread UI tetap responsif pada perangkat RAM 3 GB.
  - **`ActionHistoryScreen.kt` & `OnboardingScreen.kt`**: Mengganti `BoxWithConstraints` tak terpakai dengan `Box` + `widthIn(max = 840.dp)` (menutup 1 error Lint `[UnusedBoxWithConstraintsScope]`) dan menetapkan `heightIn(min = 48.dp)` pada `SelectableOptionPill`.
- **Desain Uji Lapangan & Keamanan Release Signing**:
  - `project-docs/FIELD_QA_CHECKLIST.md` diperluas menjadi **29 skenario** terstruktur (`Actual Result` kosong + `PASS / FAIL / NOT RUN`) yang mencakup semua **13 area wajib**, termasuk cakupan eksplisit **38 Expansion Studios (`#01`–`#38`)** dan skenario beban perangkat **RAM 3 GB**.
  - Audit `app/build.gradle.kts`: `buildTypes.release` masih memakai `signingConfigs.getByName("debugConfig")` (`isMinifyEnabled = false`, `app/proguard-rules.pro` belum dibuat) agar APK sandbox dapat dirakit tanpa menyimpan secret; **belum siap distribusi Google Play Store**. Panduan pemisahan Debug vs Production Release Keystore didokumentasikan di `project-docs/INTEGRATION_ROADMAP.md` & `SECURITY.md`.
- **Integritas Sumber & Batasan Lingkungan**:
  - Tidak ada direktori `.git` di container (`fatal: not a git repository`), sehingga status commit/branch/remote tidak dapat diverifikasi di sini; seluruh `applicationId`, `namespace`, `schemaVersion = 1`, `signingConfigs`, dan `LICENSE` (`LICENSE SELECTION PENDING`) dipertahankan utuh.
  - Perangkat fisik, emulator ADB, profiler RAM 3 GB, CDN HTTPS eksternal, Google OAuth, dan Upload Keystore belum dijalankan/tersedia di lingkungan cloud (`NOT RUN`).

## Ringkasan Pembaruan Sebelumnya — Pre-Integration Release Candidate (`v1.3.0-rc`)
- **Penyelesaian Integrasi Runtime Studio #31 (`CuyaCatalogRepository.kt`, `LearningModels.kt`, `CuyaViewModel.kt`, `CuyaApp.kt`, `LessonDetailScreen.kt`, `ExpansionGovernanceScreens.kt`, `ExpansionIntelligenceScreens.kt`)**:
  - Menghubungkan `LocalPackStore.readActivePackBundleEntries()` langsung ke `CuyaCatalogRepository` (`refreshRemotePacks`, `applyValidatedPackBundles`, snapshot `@Volatile` thread-safe, `catalogRevision` `MutableStateFlow`), sehingga materi pelajaran & studi kasus jarak jauh tampil di **Explore**, **Lesson Detail**, **Knowledge Universe**, dan **RealWorldCaseLibraryLab** tanpa pembaruan APK.
  - Menegakkan prioritas aset bawaan (materi & kasus bawaan tidak dapat ditimpa), anti-duplikasi lintas paket, batas memori 3 GB RAM (`50` topik/paket, `100` kasus/paket, `250` total), banner `RemoteContentProvenance`, pemulihan `rollbackPack()`, penghapusan `removePack()`, serta pengungkapan eksplisit `TrustedKeyRing: NOT CONFIGURED` di **Studio #31**.
- **Hardening Keamanan Update, Privasi Backup & Studio #38 (`DomainContracts.kt`, `AdaptiveUpdateEngine.kt`, `DecisionCalibrationEngine.kt`, `ExpansionSimulationDecisionScreens.kt`, `backup_rules.xml`, `data_extraction_rules.xml`, `AndroidManifest.xml`, `SettingsScreen.kt`, `LessonDetailScreen.kt`)**:
  - Menambahkan validasi DNS-resolved SSRF pada `HttpsRemoteManifestTransport` (sebelum request & redirect), pemblokiran IPv4 multicast/broadcast `>= 224.0.0.0` & karakter `@` otoritas di `isValidSafeHttpsUrl()`, pengecekan `manifest.rotatedKeyIds` & `validFromIso` aman API 24, sinkronisasi `LocalPackStore`, serialisasi `Mutex` di `AdaptiveUpdateCoordinator`, serta pemulihan HTTP `416`.
  - Mengonfigurasi Auto Backup allowlist (`backup_rules.xml` & `data_extraction_rules.xml`: hanya `datastore/`) agar cache sementara dan ruang token OAuth (`cuya_daily_oauth_vault_v1.xml`) tidak ikut cadangan cloud.
  - Melengkapi **Studio #38 (`DecisionCalibrationJournalLab`)** dengan `CalibrationOutcomeStatus.AMBIGUOUS_SKIPPED` (dikecualikan dari skor Brier), input `reasoning` & `expectedOutcome`, peringatan sampel `<5`, serta target sentuh `>= 48dp` pada `LessonDetailScreen` & `SettingsScreen`.
- **Verifikasi `v1.3.0-rc`**:
  - `compile_applet` (Debug compile): **PASS**.
  - `./gradlew :app:testDebugUnitTest --rerun-tasks --console=plain`: **PASS (`161/161` di `20` suite, `0` failed, `0` skipped)** — menambah `DynamicPackIntegrationTest` (`3`), serta memperluas `AdaptiveUpdateEngineTest` (`14`) & `ExpansionWave1DomainTest` (`11`).
  - `./gradlew :app:assembleRelease --console=plain`: **PASS (`app/build/outputs/apk/release/app-release.apk`, 15 MB, `:app:lintVitalRelease` PASS)**.
  - Pemindaian rahasia/URL statis di `app/src/main/`: **CLEAN** (`0` private key/API key tertanam, `0` endpoint `http://`, `0` placeholder `FIXME`).
  - **Belum Diverifikasi / Belum Dikonfigurasi**: Uji perangkat fisik/emulator ADB (tidak ada emulator/ADB di lingkungan cloud), pengiriman CDN HTTPS aktif (`UpdateEndpointConfig.isConfigured = false` & `TrustedKeyRing` kosong secara default), serta kredensial Google OAuth / Play Release keystore (lihat `project-docs/INTEGRATION_ROADMAP.md`).

## Ringkasan Pembaruan Sebelumnya — Independent Audit & Hardening (`v1.2.1`)
- **Remote Update & Network Hardening (`DomainContracts.kt`, `AdaptiveUpdateEngine.kt`, `OpenKnowledgeRepository.kt`, `GoogleEcosystemHelpers.kt`, `CuyaViewModel.kt`)**:
  - Mengubah inisialisasi produksi `AdaptiveUpdateCoordinator` ke mode fail-closed (`ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE`) dengan validasi eksplisit `TrustedKeyRing` tidak boleh kosong.
  - Menambahkan `isValidSafeHttpsUrl()` untuk memblokir URL `http://`, `userInfo`, `localhost`/`.local`/`.internal`/single-label host, IPv6 literal, serta rentang IPv4 privat/loopback/link-local/CGNAT pada endpoint update, redirect transport (maks 3 hop + cek ekstensi eksekusi), pencarian Open Knowledge (redirect manual maks 2 hop), dan sanitasi cadangan JSON.
  - Memverifikasi skema + identitas `(packId, version)` `PublishedAdaptivePackBundle` sebelum instalasi atomik, membersihkan `.part` korup saat commit gagal, menambahkan verifikasi `previousSha256Hex` saat `rollbackPack()`, serta memastikan kegagalan download/checksum dilaporkan sebagai `AdaptiveUpdateStatus.ERROR`.
  - Sinkronisasi dua arah antara `onlineExplorerEnabled` dengan `ConsentScope.OPEN_KNOWLEDGE_NETWORK`.
- **Hardening Studio, Aksesibilitas & UI (`Theme.kt`, `LessonDetailScreen.kt`, `Expansion*.kt`)**:
  - Menghubungkan `accessibleCalmMode` & `highContrastBoost` ke `CuyaExtraColors` (`surfaceTinted`, `outlineSubtle`) serta `readingGuidedFocus` ke tahap `LEARN` di `LessonDetailScreen.kt`.
  - Menegakkan jeda modul (`disabledModuleIds`) di `ExpansionLabScreen` dengan tombol `Resume Module`, memisahkan diagnostik kalibrasi Lab `#30` pada `SkillForgeLab`, menambah aksi buka hambatan (`BLOCKED -> TODO`) di `#14 ProjectExecutionStudio`, melokalisasi catatan Vault di `#06`/`#16`, memperbaiki state per-entri/pemilih domain di `#38`/`#29`, dan melengkapi serialisasi `LessonRecord` penuh pada `#32 CreatorStudio`.
- **Verifikasi `v1.2.1`**:
  - `compile_applet` (Debug compile termasuk Compose `@Preview` & seluruh 38 lab UI): **PASS** (`0` peringatan Kotlin).
  - `./gradlew :app:testDebugUnitTest --rerun-tasks --console=plain`: **PASS (`153/153` di `19` suite, `0` failed, `0` skipped)** — menambah 7 uji adversarial/terarah pada `AdaptiveUpdateEngineTest` (`10`), `ExpansionWave1DomainTest` (`10`), dan `HybridEcosystemTest` (`18`).
  - **Belum dijalankan (Jujur)**: `./gradlew :app:assembleRelease`, uji perangkat fisik/emulator ADB (tidak tersedia di container), profil RAM 3 GB, serta hosting manifest CDN HTTPS aktif (`UpdateEndpointConfig` tetap non-aktif dan `TrustedKeyRing` kosong secara default). Catatan teknis tambahan: `PublishedAdaptivePackBundle` tervalidasi dan tersimpan di `LocalPackStore`, sementara penggabungan runtime ke katalog `CuyaCatalogRepository` masih ditunda ke rilis lanjutan.

## Ringkasan Pembaruan Sebelumnya — Expansion Wave 1 (`v1.2.0-wave1`)
- **Phase A — Signed Remote Updates (`AdaptiveUpdateEngine.kt`, `REMOTE_UPDATE_AND_PUBLISHING.md`)**:
  - `HttpsRemoteManifestTransport`: HTTPS-only, batas redirect `3`, timeout `8s`/`10s`, batas `1 MB` manifest / `5 MB` pack / `25 MB` kuota, dukungan HTTP `Range` untuk resume `.part`, serta retry sementara yang aman terhadap `CancellationException`.
  - `ManifestSignatureVerifier` (`ECDSA_P256_SHA256` / `SHA256withECDSA`) & `TrustedKeyRing` (hanya kunci publik X.509 DER Base64 dengan dukungan rotasi kunci & `revoked`; nol private key di APK).
  - `LocalPackStore`: persistensi `lastVerifiedManifestVersion` anti-rollback, staging `.tmp` atomik, pemulihan `previousVersion` (`rollbackPack`), serta penolakan keras payload eksekusi (`.dex`, `.apk`, `.so`, `.jar`, `.sh`, `.js`, `.exe`, `.bat`, `.cmd`, `.ps1`, `.vbs`). Default tetap Rp0 jujur (`UpdateEndpointConfig.isConfigured = false` -> `ENDPOINT_NOT_CONFIGURED`).
- **Phases B–F — 38 Connected Expansion Studios & Engines (`com.example.expansion.*`, `com.example.ui.screens.expansion.*`)**:
  - **Katalog & Model Wave 1 (`ExpansionModels.kt`, `ExpansionCatalog.kt`, `ExpansionContentLibrary.kt`, `ModuleArchitecture.kt`)**: Seluruh 38 kapabilitas (#1–#32 fitur produk, #33–#37 Cross-Module Intelligence, #38 Decision Calibration Journal) terdaftar di `ExpansionModuleRegistry`, dwibahasa ID/EN, dan terhubung dari `HomeScreen`, `ChallengeScreen`, `ProgressScreen`, `ProfileScreen`, serta `SettingsScreen` via `RouteState.ExpansionHub` & `RouteState.ExpansionLab` (Bundle-safe `Saver` + `BackHandler`).
  - **Mesin Domain Baru (`DecisionCalibrationEngine.kt`, `CrossModuleIntelligenceEngine.kt`)**: Brier score presisi, kalibrasi kepercayaan `1%..99%`, bias index, deteksi sampel `<5`, serta orkestrasi Learning->Decision, Evidence->Action, Longitudinal Synthesis (`>=5` bukti), dan Knowledge->Project.
  - **Tema, Persistensi & Sinkronisasi (`Theme.kt`, `MainActivity.kt`, `CuyaViewModel.kt`, `LearningModels.kt`, `GoogleEcosystemHelpers.kt`, `AdaptiveRuntimeInfrastructure.kt`)**: Dukungan langsung `accessibleCalmMode` & `highContrastBoost`, ekstensi kompatibel mundur `schemaVersion = 1` pada DataStore & SAF JSON backup (`sanitizeBackupEnvelope()`), dan merge `ConflictResolutionEngine.mergeStoredActivity` untuk seluruh data Wave 1.
- **Phase G — Verifikasi Final `v1.2.0-wave1`**:
  - `compile_applet` (Debug compile termasuk Compose `@Preview` & seluruh 38 lab UI): **PASS** (`0` peringatan Kotlin).
  - `./gradlew :app:testDebugUnitTest --rerun-tasks --console=plain`: **PASS (`146/146` di `19` suite)** — 18 suite sebelumnya tetap hijau penuh, dengan ekspansi pada `AdaptiveUpdateEngineTest` (`6`), `CuyaNavigationPersistenceTest` (`10`), `HybridEcosystemTest` (`17`), dan suite baru `ExpansionWave1DomainTest` (`8`).
  - **Belum dijalankan (Jujur)**: `./gradlew :app:assembleRelease`, uji perangkat fisik/emulator ADB (tidak tersedia di environment build cloud), serta hosting manifest CDN HTTPS aktif (`UpdateEndpointConfig` tetap non-aktif secara default di Rp0).

## Ringkasan Pembaruan Sebelumnya — Expansion Foundations 1–10 (`v1.1.0-foundations`)
- **Arsitektur & Modul (`EXPANSION_FOUNDATIONS_ARCHITECTURE.md`)**:
  - **F1 (`com.example.core.architecture.ModuleArchitecture`)**: Menegakkan graf dependensi asiklik antar-lapisan dan `ExpansionModuleRegistry`.
  - **F2 (`com.example.intelligence.*`)**: `CuyaIntelligenceProvider`, `IntelligenceRouter`, `IntelligenceContextAssembler`, katalog provider jujur (lokal deterministik siap pakai; Gemini/external ditandai `REQUIRES_SEPARATE_AUTHORIZATION`; `on_device_slm` ditandai `UNSUPPORTED_IN_BUILD`), serta `LocalRuleBasedIntelligenceProvider` (`isGenerativeAi = false`).
  - **F3 & F4 (`com.example.core.contracts.*`)**: Kontrak berversi `VersionedContract`, `PersistenceClass`, `UserApprovedProfileContext`, `DomainEventEnvelope`, `FeatureConfigEntry`, `EvidenceRecord`, `EpistemicStatus`, `ProvenanceValidator`, dan adaptor `LearningReference.toEvidenceRecord()`.
  - **F5 (`com.example.identity.IdentityAndPrivacyContracts`)**: `ConsentLedger`, `GoogleOAuthBoundarySpec` (memisahkan login akun dari akses AI API, melarang permintaan kata sandi), `SecureTokenVault` / `InMemoryTokenVault`, `AccountPrivacyCoordinator`, dan `MultiDeviceSyncDescriptor` (`SYNC_BACKEND_NOT_CONFIGURED`).
  - **F6 (`com.example.updates.AdaptiveUpdateEngine`)**: Manifest berversi HTTPS-only, penolakan payload eksekusi (`.dex`/`.apk`/`.so`/`.jar`/`.js`), pemulihan unduhan `.part`, penyimpanan `LocalPackStore` dengan rollback `previousVersion` & kuota `25 MB`, serta `AdaptiveUpdateCoordinator` (endpoint default `isConfigured = false` -> `ENDPOINT_NOT_CONFIGURED`).
  - **F7, F8 & F9 (`com.example.simulation`, `com.example.skills`, `com.example.projects`)**: `GeneralizedSimulationEngine`, `SkillAssessmentEvaluator` (anti-inflasi `EXPOSURE..MASTERY`), dan `ProjectActionEngine` (graf dependensi tugas bebas siklus + gerbang konfirmasi eksplisit aksi eksternal).
  - **F10 (`com.example.runtime.AdaptiveRuntimeInfrastructure`, `CuyaViewModel`)**: `ResourceBudgetPolicy`, `ConflictResolutionEngine` (merge `StoredActivityData` aman), `LocalPerformanceMonitor` tanpa PII, `ProgressiveFeatureGate`, `SchemaMigrationCoordinator`, dan integrasi ringan di `CuyaViewModel`.
- **Verifikasi Final `v1.1.0-foundations`**:
  - `compile_applet` (Debug compile termasuk Compose `@Preview`): **PASS** (0 peringatan Kotlin).
  - `./gradlew :app:testDebugUnitTest --rerun-tasks --console=plain`: **PASS (`133/133` di `18` suite)** — 12 suite baseline (`113/113`) tetap hijau penuh, ditambah 6 suite baru (`CoreFoundationsTest` 4, `IntelligenceCoreTest` 3, `IdentityAndPrivacyTest` 4, `AdaptiveUpdateEngineTest` 3, `ExpansionEnginesTest` 3, `AdaptiveRuntimeTest` 3).

## Ringkasan Pembaruan Sebelumnya — Stage 5 (`v1.0.5`)
- **Penyelarasan Preview & Audit Loop Produk (`PracticalApplicationPreviews.kt`, `CuyaApp.kt`)**:
  - Memperbarui ID preview pada `PracticalApplicationPreviews.kt` agar mengacu ke skenario & eksperimen kurasi aktif (`prac_di_family_health_forward`, `opt_sift_gentle_reply`, `exp_crit_sift_pause`, `prac_me_unit_margin_discount`, `prac_td_upskill_program_choice`).
  - Memastikan seluruh 8 layar sekunder (`Bookmarks`, `Settings`, `LessonDetail`, `ReviewSession`, `KnowledgeMap`, `DecisionSimulator`, `ActionHistory`, dan langkah `Onboarding`) memiliki `BackHandler`, serta `0` placeholder `TODO`/`FIXME`.
- **Sinkronisasi Dokumentasi Proyek**:
  - Memperbarui `README.md`, `CONTRIBUTING.md`, `SECURITY.md`, `CHANGELOG.md`, `project-docs/FIELD_QA_CHECKLIST.md`, dan `project-docs/CONTINUATION_CHECKPOINT.md` agar akurat terhadap baseline `21` topik, `64` kuis/bahasa, `21` skenario & eksperimen praktis, `35` tautan graf tervalidasi, keamanan SAF `5 MB`, dan eksekusi thread off-UI. (`LICENSE` sengaja tidak disentuh).
- **Verifikasi Final `v1.0.5`**:
  - `compile_applet` (Debug compile termasuk Compose `@Preview`): **PASS** (0 peringatan Kotlin).
  - `./gradlew :app:testDebugUnitTest --rerun-tasks --console=plain`: **PASS (`113/113` di `12` suite: `ConnectivityPresentationTest` 8, `ServiceDiagnosticsTest` 3, `AdaptiveReviewEngineTest` 8, `KnowledgeConnectionEngineTest` 7, `MetricsCalculatorTest` 13, `PersonalIntelligenceIntegrityTest` 16, `PracticalApplicationEngineTest` 8, `HybridEcosystemTest` 16, `CatalogIntelligenceTest` 6, `DynamicContentAndKnowledgeTest` 13, `CuyaNavigationPersistenceTest` 9, `HomePersonalizationTest` 6)**.

## Ringkasan Pembaruan Sebelumnya — Stage 4 (`1.0.5-stage4`)
- **Off-Main-Thread Catalog & Analytics (`CuyaCatalogRepository.kt`, `CuyaViewModel.kt`)**:
  - Menambahkan peta lookup O(1) lazy (`categoriesById`, `lessonsById`) dan `preloadAll()` pada `CuyaCatalogRepository`, dijalankan pada `Dispatchers.IO` saat inisialisasi ViewModel, serta memindahkan pipeline `combine(preferencesFlow, activityFlow)` (pembangunan grafik pengetahuan & analitik retensi) ke `Dispatchers.Default`.
- **Optimasi Render Compose & Target Sentuh Aksesibilitas (`KnowledgeMapScreen.kt`, `LearnScreen.kt`, `ProfileScreen.kt`)**:
  - Meng-hoist `PathEffect.dashPathEffect(...)` di luar `Canvas.onDraw` pada `KnowledgeMapScreen`.
  - Memperbesar tombol panah carousel (`34.dp` -> `48.dp`) dan `FilterChipPill` (`heightIn(min = 48.dp)`) di `LearnScreen.kt`, serta memastikan opsi target harian & `QuickLinkCard` di `ProfileScreen.kt` memenuhi standar sentuh `>=48dp`.
- **Kompatibilitas Android & Pembersihan Deprecation (`ActionHistoryScreen.kt`, `ProfileScreen.kt`, `CuyaVisuals.kt`)**:
  - Mengganti konstruktor usang `Locale("id", "ID")` dengan `Locale.forLanguageTag("id-ID")`, mengadopsi ikon `Icons.AutoMirrored.Outlined.*` untuk dukungan RTL, dan menghapus impor ikon tak terpakai di `CuyaVisuals.kt` sehingga kompilasi Debug menghasilkan **0 peringatan Kotlin**.
- **Verifikasi Stage 4**: `./gradlew :app:testDebugUnitTest --rerun-tasks --console=plain` **PASS (`113/113` di `12` suite)**, dengan tambahan uji skala & performa `stage4_catalogGraphAndDenseHistoryAnalyticsScaleFast` di `CatalogIntelligenceTest` (`6/6`).

## Ringkasan Pembaruan Sebelumnya — Stage 3 (`1.0.5-stage3`)
- **Pembacaan Backup SAF Berbatas RAM (`GoogleEcosystemHelpers.kt`, `ConnectedServicesCard.kt`)**:
  - Menambahkan `readBoundedBackupUtf8()` untuk membaca aliran input SAF per chunk hingga batas maksimum `5 MB` sebelum decoding JSON, mencegah kehabisan memori bila pengguna memilih berkas besar lewat pemilih dokumen `*/*`.
- **Sanitasi Skema & Batas Cadangan (`GoogleEcosystemHelpers.kt`, `CuyaViewModel.kt`)**:
  - Menambahkan `sanitizeBackupEnvelope()` (dipanggil pada `decodeAndValidateBackup()` & `restoreBackup()`) untuk menormalisasi `readerFontScale`, memvalidasi `dailyGoalMinutes`, membatasi `learnerName` & `focusCategoryIds`, menghapus entri kosong/duplikat, serta menjepit skor dan stempel waktu negatif (`schemaVersion = 1` lama tetap kompatibel penuh).
  - Menjepit rentang skor pada `submitQuizResult()`, dan memperkuat `sanitizeSpreadsheetFormula()` agar menetralkan awalan tab (`\t`), carriage return (`\r`), dan formula `-...` sambil mempertahankan nilai kosong `"-"`.
- **Transaksi DataStore Tunggal Atomik (`CuyaPreferencesStore.kt`, `CuyaViewModel.kt`)**:
  - Menambahkan `replaceAllData()` dan `clearActivityAndGrowthLogs()` agar pemulihan cadangan serta penghapusan data privat berjalan atomik dalam satu transaksi `DataStore.edit`.
- **Verifikasi Stage 3**: `./gradlew :app:testDebugUnitTest --rerun-tasks --console=plain` **PASS (`112/112` di `12` suite)**, dengan 3 unit test baru pada `HybridEcosystemTest` (`16/16`).

## Ringkasan Pembaruan Sebelumnya — Stage 2 (`1.0.5-stage2`)
- **Konsistensi Rekomendasi & Pengakuan Aktivitas Praktis (`MetricsCalculator.kt`, `HomeScreen.kt`, `LearnScreen.kt`)**:
  - Menambahkan parameter opsional `startedLessonIds` pada `pickRecommendedLessons()` dan `computePersonalInsights()`, serta `practicalActivityCount` pada `computePersonalInsights()` tanpa mencampur metrik aplikasi praktis ke skor penguasaan materi.
  - Topik yang sudah memiliki catatan refleksi, micro-experiment, simulasi keputusan, atau eksperimen terstruktur kini terbaca sebagai `startedLessonIds`, sehingga Home/Explore tidak melaporkan `"0 aktivitas tercatat"` ketika pengguna baru memulai dari jalur praktik.
- **Anti-Duplikasi Lintas Kartu (`HomeScreen.kt`, `LearnScreen.kt`)**:
  - Memperluas `selectHomePersonalInsight()` dengan `additionalExcludeIds` agar kartu `TertiaryGrowthSection` tidak mengulang topik yang sedang tampil di `PrimaryFocusCard`, `SecondaryJourneySection`, atau `HomeReviewSpotlightState.DueReady`.
  - Di `LearnScreen.kt`, **Smart Cross-Domain Next Steps** menyaring topik yang sedang tampil di **Antrean Review & Retensi** bila tersedia alternatif lintas domain lain.
- **Prioritas Challenge Hub & Kejujuran Salinan AI (`ChallengeScreen.kt`, `AppStrings.kt`)**:
  - Memprioritaskan eksperimen terstruktur `STARTED`/`COMPLETED` yang menunggu evaluasi serta item yang sesuai `focusCategoryIds` dan `startedLessonIds` pada `nextSuggested` maupun ringkasan `ChallengeFocus.ALL`.
  - Membersihkan label internal `"Phase 1/3"` / `"Tahap 1/3"` pada `AppStrings.kt` menjadi salinan produk Rp0 offline-first yang jujur bahwa pendamping AI tidak aktif.
- **Verifikasi Stage 2**: `./gradlew :app:testDebugUnitTest --rerun-tasks --console=plain` **PASS (`109/109` di `12` suite)**, dengan 3 unit test baru pada `PersonalIntelligenceIntegrityTest` (`16/16`) dan `HomePersonalizationTest` (`6/6`).

## Ringkasan Pembaruan Sebelumnya — Stage 1 (`1.0.5-stage1`)
- **Ekspansi Konten Kurasi Berdampak Tinggi (`lessons.json`, `growth_catalog.json`, `PracticalScenariosCatalog.kt`, `KnowledgeConnectionEngine.kt`, `ExperienceStrings.kt`)**:
  - Menambah **3 topik dwibahasa (ID/EN)** untuk menutup celah praktis kritis: `di_04` (*Social Engineering, Phishing & Impersonation Traps*), `lp_04` (*How Learning Sticks: Active Recall, Spacing & Fluency Traps*), dan `me_04` (*Compounding, Inflation & The True Cost of Debt / BNPL*), sehingga katalog kini berisi **21 topik dwibahasa** dengan **64 kuis/bahasa** (seluruh 64/64 kuis memiliki `explanationText` & distribusi indeks `{0: 16, 1: 16, 2: 17, 3: 15}`), **21** set `growth_catalog.json` (`comparisons`, `microExperiments`, `thinkExercises`, `visualDiscoveries`), **21** skenario & **21** eksperimen praktis, serta **35** tautan `KnowledgeConnectionEngine` tervalidasi lintas seluruh 6 domain.
  - Seluruh 6 URL referensi baru (`CISA`, `FTC`, `OpenStax Psychology 2e`, `WWC Practice Guide`, `OpenStax Principles of Finance`) terverifikasi melalui *web search grounding* (live device HTTP click-check tetap pending di QA lapangan). Menghapus angka hardcoded `"18"` pada `knowledgeMapSubtitle`.
- **Hardening Open Knowledge Discovery (`OpenKnowledgeRepository.kt`, `OpenKnowledgeExplorerCard.kt`, `OPEN_KNOWLEDGE_SOURCE_REGISTRY.md`)**:
  - Menambahkan fallback `parseWikipediaSearchApiJson` (`w/api.php`) saat ringkasan Wikipedia mengembalikan `404` atau halaman `disambiguation`, sanitasi tag HTML & entitas, rekonstruksi abstrak pendek & upgrade `http://doi.org|dx.doi.org|openalex.org` -> `https://` pada OpenAlex, deduplikasi hasil, pembacaan respons berbatas `512 KB`, envelope cache **14 hari** dengan batas **40 file** & `clearCache()`, serta pemisahan status kosong yang tenang vs banner galat + tombol Retry dan atribusi/tahun pada UI.
- **Verifikasi Stage 1**: `./gradlew :app:testDebugUnitTest --rerun-tasks --console=plain` **PASS (`106/106` di `12` suite)**, termasuk `DynamicContentAndKnowledgeTest` (`13/13`), `CatalogIntelligenceTest` (`5/5`), `KnowledgeConnectionEngineTest` (`7/7`), `PracticalApplicationEngineTest` (`8/8`), dan `AdaptiveReviewEngineTest` (`8/8`).

## Ringkasan Pembaruan Sebelumnya (`1.0.4-practical`)
- **Everyday Life Intelligence & Practical Application Engine (`PracticalScenariosCatalog.kt`, `PracticalApplicationEngine.kt`)**:
  - **18 Skenario Keputusan & 18 Eksperimen Praktis Dwibahasa** melintasi seluruh **6 domain kehidupan** dan **8 kategori eksperimen**, lengkap dengan fakta vs asumsi vs ketidakpastian, 3 opsi trade-off (manfaat, risiko, jangka pendek/panjang, reversibilitas), hipotesis, durasi, kriteria ukur, hambatan, dan saran tindak lanjut.
  - **Decision Simulator (`DecisionSimulatorScreen.kt`)**: Mengevaluasi keselarasan pilihan terhadap hingga 3 prioritas pribadi (`PriorityAlignmentState`) & toleransi risiko (`RiskToleranceLevel`), catatan kendala nyata, serta peringatan kehati-hatian pada skenario berdampak tinggi.
  - **Experiment Lifecycle & Action History (`ActionHistoryScreen.kt`, `PracticalApplicationComponents.kt`)**: Mesin status deterministik (`PLANNED` -> `STARTED` -> `COMPLETED` -> `EVALUATED` / `ABANDONED`) dengan validasi evaluasi, anti-duplikasi aksi & riwayat (`wasDuplicateOrNoOp`), penonaktifan nada menghakimi saat jeda/batal, serta pemisahan metrik aplikasi praktis dari penyelesaian & penguasaan topik (`LessonSummary` / `TopicReviewState` / `TopicNodeStatus`).
  - **Integrasi & Persistensi (`CuyaNavigation.kt`, `CuyaViewModel.kt`, `LearningModels.kt`, `HomeScreen.kt`, `ChallengeScreen.kt`, `LessonDetailScreen.kt`, `KnowledgeMapScreen.kt`, `ProgressScreen.kt`)**: Rute `DecisionSimulator` & `ActionHistory` persisten di `CuyaNavState.Saver`; `StoredActivityData` kompatibel mundur (`schemaVersion = 1`) dengan field default untuk `decisionSimulations`, `actionExperiments`, dan `actionHistory`.
- **Perbaikan Kompilasi & Verifikasi Terbaru**:
  - Memperbaiki sintaks `listOf(...)` & tanda kurung berlebih pada `expectedObstaclesId`/`expectedObstaclesEn` di `PracticalScenariosCatalog.kt`, menambahkan `import com.example.domain.localize` pada `CuyaViewModel.kt`, `ActionHistoryScreen.kt`, `ChallengeScreen.kt`, dan `DecisionSimulatorScreen.kt`, menyelaraskan properti model/string (`expectedObstacles`, `followUpRecommendation`, `backCd`, `shortTermConsequences`, `longTermConsequences`, prioritas default dari opsi skenario), dan memindahkan panel tautan praktis ke dalam `TopicInspectorPanel` di `KnowledgeMapScreen.kt`.
  - **Automated Verification**: `compile_applet` (debug compile termasuk `PracticalApplicationPreviews.kt`) **PASS**; full JVM unit test suite (`./gradlew :app:testDebugUnitTest --rerun-tasks`) **PASS (`101/101` di `12` suite)** termasuk `PracticalApplicationEngineTest` (`8/8`), `HybridEcosystemTest` (`13/13`), dan `CuyaNavigationPersistenceTest` (`9/9`). Catatan minor: `PracticalApplicationPreviews.kt` memakai beberapa ID preview contoh lama (`prac_di_viral_claim`, `exp_di_sift_pause`, dll.) yang aman dengan fallback layar, dan belum dirender visual karena tidak ada emulator/ADB di container; `assembleRelease` **NOT RUN**.

## Ringkasan Pembaruan Sebelumnya (`1.0.3-graph`)
- **Cross-Domain Intelligence, Knowledge Connection & Personal Growth Graph (`KnowledgeConnectionEngine.kt`)**:
  - **28 Koneksi Kurasi Tervalidasi** melintasi seluruh **18 topik** dan **6 domain kehidupan** dengan relasi bertipe (`PREREQUISITE`, `BUILDS_ON`, `COMPLEMENTS`, `APPLIES_TO`, `CONTRASTS_WITH`, `CAUSES_OR_INFLUENCES`), penjelasan dwibahasa ID/EN, dasar konsep, dan contoh transfer praktis. Validator menolak self-loop, ID kosong/hilang, duplikat, dan siklus berarah pada `PREREQUISITE`/`BUILDS_ON`.
  - **Pemisahan Tegas Struktur Katalog vs. Penguasaan Pribadi**: `TopicNodeStatus` (`NOT_STARTED` -> `STARTED` -> `COMPLETED` -> `REVIEWED` -> `RETAINED` -> `MASTERED` / `NEEDS_REINFORCEMENT`) hanya bergerak dari bukti belajar nyata; pengguna tanpa aktivitas tetap menunjukkan progres pribadi 0 sambil tetap dapat menjelajahi peta katalog.
  - **Mesin Rekomendasi & Wawasan Lintas Domain**: Mengikuti prioritas `DUE_REVIEW` -> `UNFINISHED_STARTED` -> `PREREQUISITE_NEEDED` -> `CONNECTED_EXPANSION` -> `CROSS_DOMAIN_BRIDGE` tanpa duplikasi antar kartu Home (`excludeLessonIds`).
- **Peta Pengetahuan Visual Interaktif (`KnowledgeMapScreen.kt`, `KnowledgeMapPreviews.kt`, `CuyaNavigation.kt`)**:
  - Mode **Peta Penuh** & **Fokus Topik (Subgraf)**, filter 6 domain, Canvas interaktif + chip aksesibel (`>=48dp`), panel inspektor topik dengan aksi langsung (`Buka Materi`, `Decision Lab`, `Review Retensi`, `Lihat Subgraf`), layout responsif 2-panel (`>=720dp`), `BackHandler`, serta persistensi rute `RouteState.KnowledgeMap`.
  - Terintegrasi tenang di `HomeScreen` (`DiscoverySection` + `resolveHomeNextStep`), `LearnScreen` (Smart Cross-Domain Next Steps), `LessonDetailScreen` (`Cross-Domain Connections` pada tahap `LEARN`), dan `ProgressScreen` (`CuyaMindMapCard` + `CrossDomainInsightsCard`).
- **Automated Verification (Terbaru)**: `compile_applet` (debug compile termasuk 5 `@Preview` di `KnowledgeMapPreviews.kt`) **PASS**, full JVM unit test suite (`./gradlew :app:testDebugUnitTest --rerun-tasks`) **PASS (`91/91` di `11` suite)** termasuk `KnowledgeConnectionEngineTest` (`7/7`) dan `CuyaNavigationPersistenceTest` (`8/8`). Preview Compose terkompilasi namun **tidak dirender secara visual** karena tidak ada emulator/ADB di lingkungan container; `assembleRelease` **NOT RUN**.

## Ringkasan Pembaruan Sebelumnya (`1.0.2-retention`)
- **Adaptive Learning, Spaced Repetition & Knowledge Retention Engine**:
  - **Penjadwalan Lokal Transparan (`AdaptiveReviewEngine.kt`)**: Menggunakan aturan interval eksplisit berbasis skor sesi (`<60%` ulang **1 hari**), keyakinan (`UNSURE` **2–7 hari**, `STEADY` **3–30 hari**, `CONFIDENT >=80%` **4–30 hari**), riwayat keberhasilan, dan kalender lokal aman DST/zona waktu. Tidak mengklaim SM-2/FSRS dan tidak pernah membuat jadwal/riwayat palsu tanpa bukti belajar nyata.
  - **Sesi Review Retensi 4 Tahap (`ReviewSessionScreen.kt`)**: 1) Retrieval Practice & Concept Recall -> 2) Cek Miskonsepsi -> 3) Aplikasi Situasi Baru -> 4) Refleksi Keyakinan + Ringkasan jadwal berikutnya.
  - **Prioritas Antrean & Non-Duplikasi**: `HomeScreen` (`HomeAdaptiveReviewCard`) mengecualikan topik Primary Focus dan Next Step agar tidak bertabrakan/duplikat; `LearnScreen` menambahkan **Antrean Review & Retensi** dengan filter `Semua Aktif` / `Jatuh Tempo`; `LessonDetailScreen` menampilkan status jadwal retensi topik.
  - **Pemisahan Completion vs. Retention vs. Mastery (`ProgressScreen.kt`)**: Menampilkan metrik dengan pembilang/penyebut jujur (`Review Success`), tren performa bila `>=4` sesi tersedia, serta syarat ketat `Mastered` (`isCompleted` + `>=2` review tertunda berturut-turut `>=80%` + interval `>=4` hari + refleksi/aplikasi).
  - **Kompatibilitas DataStore & Backup (`schemaVersion = 1`)**: Field baru `reviewStates` dan `reviewHistory` di `StoredActivityData` menggunakan nilai default kosong agar backup JSON lama tetap terbaca utuh.

## Ringkasan Audit Sebelumnya (`1.0.1-audit`)
- **Evidence Verification, Factual Accuracy & Learning Integrity Audit (18 Topik)**:
  - **Fakta & Keselarasan Katalog**: Seluruh **18 topik dwibahasa** (`lessons.json`) dan **18/18/18/18** entri `growth_catalog.json` (`comparisons`, `microExperiments`, `thinkExercises`, `visualDiscoveries`) diaudit menyeluruh. Perbaikan meliputi penyelarasan pohon keputusan & sunk cost pada `td_01`, penambahan perhitungan Expected Value eksplisit & penyelarasan peluang `td_03`, konsistensi batas minimum `2–5 menit` (`lp_01`), klarifikasi klasifikasi okupasional WHO ICD-11 (`lp_02`), pembedaan upah borongan variabel vs biaya tetap pemilik serta asumsi rentang operasi normal (`me_03`), kehati-hatian RAG/retrieval pada `st_02`, atribusi konteks riset Subak Bali bersama kerangka Ostrom (`wc_01`), serta sinkronisasi `Ritme Fokus` di `growth_catalog.json`.
  - **Verifikasi Referensi (33 slot/bahasa; 32 URL unik)**:
    - **29 URL unik terbuka/publik** terverifikasi melalui *web search grounding*, termasuk **8 URL rusak/lemah yang diganti** (`me_01`, `me_02`, `me_03`, `di_03`, `lp_03` [2 URL], `wc_01`, `wc_03`) dengan sumber OpenStax, OECD, dan UNEP yang langsung mendukung klaim materi.
    - **3 DOI akademik berbayar (paywalled)** (`td_02` Science 1974, `lp_01` Annual Review of Psychology 2016, `lp_02` Kaplan 1995) terverifikasi metadata/DOI, tetapi teks penuh tidak dapat diakses terbuka dan ditandai eksplisit sebagai `"Academic Reference (DOI verified; full text paywalled)"` pada field `license`.
    - **Batasan Verifikasi**: Lingkungan container tidak menjalankan pemeriksaan HTTP GET langsung ke seluruh 32 URL maupun uji klik tautan dari perangkat; validasi dilakukan melalui penelusuran web terindeks.
  - **Kuis, Decision Lab & Flow Integrity**: Seluruh **55 soal kuis/bahasa** (110 entri ID/EN) diseimbangkan indeks jawabannya (`0`: 14, `1`: 14, `2`: 14, `3`: 13), `computeSevenDayAdventure()` mewajibkan aksi `DO` nyata, dan `ThinkExerciseCard` mewajibkan pilihan atau catatan Feynman `>= 8` karakter.
- **Merged Release Manifest**: Bersih — izin minimal (`ACCESS_NETWORK_STATE`, `INTERNET`), tanpa `debuggable="true"` di build rilis.
- **Checklist Pengujian Manual**: Tersedia di `project-docs/FIELD_QA_CHECKLIST.md`.

## Catatan Terbuka Sebelum Rilis Publik
1. Lakukan uji perangkat fisik menggunakan `project-docs/FIELD_QA_CHECKLIST.md` untuk alur lengkap `DISCOVER -> THINK -> DECIDE -> DO -> GROW -> REVIEW -> APPLY AGAIN` serta seluruh **38 Expansion Studios** (9-Domain Simulator, Decision Calibration Journal, Expert Council, Knowledge Vault, Calm/High-Contrast mode), rotasi layar & tablet split-screen (`>= 600dp` / `>= 720dp`), pencarian Open Knowledge online & airplane mode, serta uji restore SAF (`v1` lama + Wave 1 penuh + file >5 MB).
2. Lakukan verifikasi klik langsung di perangkat nyata pada seluruh tautan referensi (`35` publik + `3` DOI berbayar pada `td_02`, `lp_01`, `lp_02`), dan pertimbangkan pengganti open-access bagi 3 DOI berbayar bila diperlukan.
3. Siapkan static HTTPS host Rp0 (GitHub Pages/Releases atau Cloudflare Pages) serta pasang public X.509 key pada `TrustedKeyRing` + URL manifest pada `UpdateEndpointConfig` apabila ingin mengaktifkan sinkronisasi paket JSON bertanda tangan ECDSA P-256 tanpa pembaruan APK.
4. Bangun APK Release (`./gradlew :app:assembleRelease`) di mesin lokal saat siap melakukan uji perangkat fisik Android 7.0+ (`minSdk 24`).
5. Ganti penandatanganan rilis dari `debugConfig` ke production release keystore milik proyek sebelum distribusi ke Google Play Store (serta audit opsional R8/ProGuard `isMinifyEnabled`).
6. Tentukan pilihan lisensi pada `LICENSE` (`LICENSE SELECTION PENDING` — tidak diubah).

## Panduan Lanjutan Workspace Berikutnya
- **Konteks Workspace**: Tidak ada direktori `.git` di lingkungan impor; gunakan `project-docs/CONTINUATION_CHECKPOINT.md`, `CHANGELOG.md`, `project-docs/EXPANSION_WAVE1_ARCHITECTURE.md`, dan `project-docs/REMOTE_UPDATE_AND_PUBLISHING.md` sebagai rujukan resmi.
- **Perintah Verifikasi Cepat**: Jalankan `./gradlew :app:testDebugUnitTest --rerun-tasks --console=plain` (baseline saat ini **`146/146` di `19` suite**) sebelum memulai gelombang fitur berikutnya.
- **Gelombang Implementasi Berikutnya yang Direkomendasikan (Opsional Pasca-Wave 1)**: 1) Deploy host manifest statis Rp0 (GitHub Pages/Releases atau Cloudflare Pages) bertanda tangan ECDSA P-256 (`private key` disimpan aman di CI/owner, bukan di APK); 2) Apabila menginginkan akun Google OAuth nyata atau sinkronisasi antar-perangkat, tambahkan konfigurasi OAuth client resmi di GCP + `CredentialManager` & Android Keystore `SecureTokenVault` secara eksplisit tanpa mengasumsikan akses Gemini API gratis otomatis.
- **Batasan Tetap**: Pertahankan `applicationId = "com.aistudio.cuyadaily.qxrptk"`, `namespace = "com.example"`, biaya **Rp0**, mode offline-first, kompatibilitas `schemaVersion = 1`, serta `LICENSE` (`LICENSE SELECTION PENDING`).

