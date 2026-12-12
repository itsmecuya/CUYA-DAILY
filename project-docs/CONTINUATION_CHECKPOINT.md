# CUYA DAILY — Release Candidate Checkpoint (v1.0.3-graph)

- **Package ID**: `com.aistudio.cuyadaily.qxrptk`
- **Version**: `1.0.0` (`versionCode = 1`; cross-domain knowledge graph `1.0.3-graph`)
- **Min / Target / Compile SDK**: `24` (Android 7.0+) / `36` / `36`
- **Biaya Operasional**: **Rp0**
- **Keputusan Release Candidate**: **READY FOR FIELD QA (Automated: PASS 91/91 | Debug + Previews Compile: PASS | Release Build & Physical Device Visual Render: NOT RUN)**

## Ringkasan Pembaruan Terbaru (`1.0.3-graph`)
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
1. Lakukan uji perangkat fisik untuk alur lengkap `DISCOVER -> THINK -> DECIDE -> DO -> GROW -> REVIEW` termasuk rotasi layar pada `ReviewSessionScreen`, verifikasi transisi tanggal jatuh tempo lokal, serta uji restore file JSON lama (`v1`) & baru (`reviewStates`).
2. Lakukan verifikasi klik langsung pada seluruh **29 URL publik + 3 tautan DOI** di jaringan/perangkat nyata saat QA lapangan, dan pertimbangkan pengganti open-access jika ingin seluruh 32 tautan bebas paywall bagi pembaca.
3. Bangun ulang APK Release (`./gradlew :app:assembleRelease`) saat siap melakukan uji lapangan di perangkat fisik Android 7.0+.
4. Jika akan dirilis ke Google Play Store, ganti penandatanganan dari `debugConfig` ke production release keystore milik proyek.
5. Tentukan pilihan lisensi pada `LICENSE` (`LICENSE SELECTION PENDING` — tidak diubah).

