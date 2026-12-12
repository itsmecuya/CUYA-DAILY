# CUYA DAILY — Physical Device Field QA Checklist (v1.0.5)

**Artifact under test**
- File: `app/build/outputs/apk/release/app-release.apk` *(pending local `./gradlew :app:assembleRelease` run)*
- Package ID: `com.aistudio.cuyadaily.qxrptk`
- Version: `1.0.0` (`versionCode = 1`; milestone `1.0.5`)
- Min Android: **API 24 (Android 7.0+)** | Target: **API 36**
- Status di cloud build environment: **NOT RUN** *(tidak ada perangkat fisik/emulator ADB)*

Tandai setiap baris dengan `PASS` / `FAIL` / `SKIP` saat diuji di HP/tablet Anda.

---

## 1. Core Navigation
- [ ] **Onboarding**: Muncul saat instalasi bersih, pilih bahasa/tema/nama, lanjut ke Beranda.
- [ ] **Home**: Greeting sesuai jam, ringkasan harian bersih (tanpa badge `Online`/`Offline`/`Offline-first`), Hero Mission, Visual Discovery, Streak, 5 Pilar, 6 Life Areas, Quick Reflection.
- [ ] **Discover / Explore (`LearnScreen`)**: Pencarian topik lokal di 21 topik (termasuk `di_04`, `lp_04`, `me_04`), filter kategori, tombol bookmark.
- [ ] **Lesson Detail**: Tab konsep, perbandingan, kuis (64 soal/bahasa), **DECIDE / Decision Lab**, **Skenario & Eksperimen Praktis** pada tahap Learn, refleksi, tandai selesai.
- [ ] **THINK & DO (`ChallengeScreen`)**: Selesaikan 1 micro-experiment, 1 think exercise, dan uji alur siklus `StructuredExperimentCard` (`Rencanakan` -> `Mulai` -> `Selesai` -> `Evaluasi` / `Sesuaikan`).
- [ ] **Decision Simulator & Action History (`DecisionSimulatorScreen`, `ActionHistoryScreen`)**: Uji dari 21 skenario & 21 eksperimen kurasi; pilih prioritas (maks 3), toleransi risiko, dan opsi keputusan -> simpan simulasi -> pastikan event muncul di **Riwayat Aksi**; ulangi simpan yang sama persis dan pastikan tidak muncul duplikat; uji filter rentang tanggal/domain/status/topik.
- [ ] **Knowledge Map (`KnowledgeMapScreen`)**: Cek 21 node & 35 relasi tervalidasi, filter 6 domain, Focus Subgraph, dan tombol aksi di `TopicInspectorPanel`.
- [ ] **Progress (`ProgressScreen`)**: Statistik 5 pilar (`0..100%`), heatmap, Mind Map, **Ringkasan & Wawasan Aplikasi Praktis** (terpisah dari penyelesaian/penguasaan topik), **Analisis Aktivitas & Insight**, **7-Day Adventure**, jurnal refleksi.
- [ ] **Bookmarks, Profile, Settings**: Semua tombol dan perubahan langsung tersimpan.

## 2. Data Persistence (Force Close Test)
- [ ] Selesaikan 1 materi, 1 kuis, 1 bookmark, dan 1 refleksi.
- [ ] Tutup paksa aplikasi (*swipe away* dari Recent Apps), lalu buka kembali.
- [ ] Pastikan seluruh status, angka 5 pilar, streak, dan refleksi tetap utuh.
- [ ] Hapus data pribadi melalui dialog konfirmasi → pastikan metrik kembali ke `0` dan insight kembali ke *Data belum cukup*.

## 3. Invisible Connectivity & Open Knowledge
- [ ] Saat Wi-Fi/seluler aktif: Home **tidak** menampilkan badge `Online` atau `Offline-first`.
- [ ] Aktifkan Mode Pesawat: Home **tidak** memunculkan banner warning; materi lokal tetap berjalan lancar.
- [ ] Di **Explore → Jelajahi Pengetahuan Terbuka**:
  - Toggle Settings **ON** + internet aktif → pencarian Wikipedia/Open Library/OpenAlex berhasil.
  - Toggle Settings **ON** + Mode Pesawat → muncul pesan error kontekstual + tombol **Coba lagi** (kata kunci tidak terhapus).
  - Toggle Settings **OFF** + internet aktif → tidak memanggil internet; hanya menampilkan cache lokal jika ada.
- [ ] Di **Settings → Layanan Terhubung → Diagnostik** (tertutup secara default): buka toggle dan tekan **Jalankan Diagnosis** untuk cek status jaringan & HTTP.

## 4. External Integrations (User-Mediated)
- [ ] **Calendar**: Tekan *Jadwalkan di Kalender* → dialog konfirmasi menampilkan judul, tanggal, jam, catatan → lanjutkan membuka aplikasi Kalender (bukan tersimpan diam-diam).
- [ ] **Gmail / Email**: Membuka layar tulis email (`mailto:`) dengan pesan *"belum terkirim"*.
- [ ] **Maps**: Membuka lokasi di aplikasi Maps (`geo:`) atau fallback browser HTTPS.
- [ ] **SAF JSON Backup & Restore**: Ekspor file JSON, batalkan file picker (tidak crash), impor kembali file valid dengan dialog konfirmasi.
- [ ] **SAF CSV Export**: Ekspor file CSV dan buka di Google Sheets/Excel (pesan jujur *"belum diunggah ke Google Sheets"*).

## 5. Visual, Responsive & Accessibility
- [ ] Tema **Terang**, **Gelap**, dan **Ikuti Sistem**.
- [ ] Ukuran teks sistem normal dan besar (tidak terpotong/overflow).
- [ ] Portrait dan Landscape.
- [ ] Tablet / split-screen (`NavigationRail` muncul pada lebar `>= 600dp`).
- [ ] Seluruh tombol utama mudah disentuh dan terbaca jelas.
