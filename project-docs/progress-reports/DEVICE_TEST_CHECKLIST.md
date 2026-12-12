# DEVICE_TEST_CHECKLIST.md — Manual & Emulator QA Checklist CUYA DAILY

**Target Build:** `CUYA DAILY` (`com.cuya.daily` / `com.cuya.daily.debug`) · `versionName = "1.0.0"` · `versionCode = 1`  
**Mode Pengujian Wajib:** Airplane Mode **ON** untuk membuktikan operasi 100% offline-first.

---

## 1. Verifikasi Automated Instrumented & Preview di Android Studio

- [ ] Buka proyek di Android Studio, sinkronkan Gradle, lalu buka `ui/preview/DesignSystemPreviews.kt` dan `ui/preview/ScreenPreviews.kt`.
- [ ] Periksa visual seluruh preview pada **Light**, **Dark**, **System**, **Indonesia**, **English**, dan **360dp @ 1.40x font scale**:
  - [ ] Onboarding (Langkah 0, 1, 2 — pastikan tombol back menekan mundur antar langkah).
  - [ ] Home (banner offline, hero progress card, rekomendasi, Decision Lab spotlight, grid/kartu kategori).
  - [ ] Learn (search bar, filter chip kategori, hasil kosong terfilter, kartu materi).
  - [ ] Lesson Detail — seluruh 4 stage (`LEARN`, `QUIZ` setelah submit, `DECISION_LAB` setelah opsi dipilih, `REFLECT` dengan catatan & tombol selesai).
  - [ ] Challenge (filter chips `Semua`, `Belum Kuis`, `Belum Decision Lab`, `Selesai`, serta state kosong).
  - [ ] Progress (mastery %, ringkasan kategori, riwayat terbaru, tombol & dialog konfirmasi hapus data privat).
  - [ ] Bookmarks (state kosong bersih tanpa chip filter kategori, state berisi daftar + Undo Snackbar).
  - [ ] Profile (kartu profil lokal, kartu statistik setinggi sama / tidak kepotong di `1.40x`).
  - [ ] Settings (bahasa, tema, slider ukuran huruf `0.85x–1.40x`, opt-in yang terkunci offline, reset preferensi, hapus data privat).
- [ ] Jalankan SQLite instrumented tests pada emulator/perangkat terhubung:
  ```bash
  ./gradlew :app:connectedDebugAndroidTest
  ```
  Pastikan seluruh tes `CuyaDailyDatabaseInstrumentedTest` **PASS**.

---

## 2. Matriks Perangkat & Konfigurasi Minimum

| Target Lingkungan | Fokus Pengujian | Status |
| :--- | :--- | :---: |
| **Android 6.0 (API 23)** | Startup awal, ikon launcher adaptif/legacy rounded, Room SQLite v1, DataStore, warna & kontras Ocean Blue | `[ ]` |
| **Android 16 / 17 (API 36 / 37)** | Edge-to-edge system bars, predictive back / BackHandler Onboarding & Lesson, adaptive width tablet/foldable | `[ ]` |
| **Baseline RAM 3 GB** | Kelancaran scroll `LazyColumn` di Learn, Lesson, Challenge, Progress tanpa jank atau OOM | `[ ]` |
| **Layar Sempit `360dp` + Font Scale `1.40x`** | Tidak ada teks terpotong, button wrapping rapi (`TextAlign.Center`), chip filter tidak menumpuk | `[ ]` |
| **Airplane Mode ON** | Seluruh alur belajar, kuis, Decision Lab, refleksi, bookmark, progress, dan pengaturan berjalan penuh tanpa error | `[ ]` |

---

## 3. Smoke Test Fungsional & Persistence

- [ ] **Onboarding -> Home:** Pilih bahasa Indonesia & tema Terang di Onboarding, selesaikan langkah 1–3, tutup paksa aplikasi, buka kembali -> aplikasi langsung masuk Home dengan bahasa & tema tersimpan.
- [ ] **Learn & Search Sanitization:** Ketik karakter wildcard (`%`, `_`, `\`) di pencarian Learn -> tidak crash dan menampilkan hasil pencarian / empty state yang tepat.
- [ ] **Alur Lesson Lengkap (`di_01`):**
  - [ ] Buka stage **Materi**, scroll ke bawah, pindah ke **Kuis** -> posisi scroll otomatis kembali ke paling atas (`index 0`).
  - [ ] Jawab seluruh soal kuis & kirim -> skor dan penjelasan tampil.
  - [ ] Pindah ke **Decision Lab**, pilih salah satu opsi -> analisis rasional, konsekuensi, perspektif alternatif, dan bias kognitif tampil.
  - [ ] Pindah ke **Refleksi**, ketik catatan pribadi (verifikasi huruf kapital otomatis awal kalimat), klik **Simpan Refleksi**, lalu **Tandai Selesai** -> Snackbar muncul dan status selesai tersimpan.
  - [ ] Tutup paksa aplikasi & buka kembali -> skor kuis terbaik, pilihan Decision Lab, refleksi, bookmark, dan status selesai tetap utuh.
- [ ] **Bookmarks & Undo:** Hapus bookmark di layar Bookmarks -> Snackbar Undo tampil -> klik **Urungkan/Undo** -> materi kembali muncul. Saat 0 bookmark, chip filter kategori tidak tampil.
- [ ] **Reset Preferensi vs Hapus Data Privat:**
  - [ ] Di Settings, klik **Reset Preferensi** -> bahasa/tema/skala huruf kembali default, namun progres belajar dan `onboardingCompleted` **tetap utuh**.
  - [ ] Di Progress/Settings, klik **Hapus Data Privat** lalu **Batal** -> data tetap aman; ulangi lalu **Konfirmasi** -> progres, bookmark, dan riwayat terhapus bersih tanpa menghapus katalog materi.
- [ ] **Aksesibilitas (TalkBack):**
  - [ ] Navigasi ke baris switch di Settings mengumumkan peran `Switch` + status aktif/nonaktif dengan touch target `>= 48dp`.
  - [ ] Slider ukuran huruf mengumumkan deskripsi aksesibilitas.
  - [ ] Judul utama Home dan Profile terbaca sebagai `heading`.

---

## 4. Verifikasi Release APK Sebelum Rilis

- [ ] Pastikan `buildTypes.release` menggunakan release keystore produksi (bukan `debugConfig`).
- [ ] Install `app-release.apk` (hasil R8 minify & shrinkResources) di perangkat nyata, nyalakan Airplane Mode, dan jalankan minimal 1 siklus belajar penuh (Home -> Learn -> Lesson -> Quiz -> Decision Lab -> Reflect -> Progress -> Settings).
- [ ] Pastikan logcat bersih dari `FATAL EXCEPTION`, `SQLiteException`, maupun `SerializationException`.
