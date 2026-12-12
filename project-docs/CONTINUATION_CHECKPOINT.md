# CUYA DAILY — Release Candidate Checkpoint (v1.0.0)

- **Package ID**: `com.aistudio.cuyadaily.qxrptk`
- **Version**: `1.0.0` (`versionCode = 1`)
- **Min / Target / Compile SDK**: `24` (Android 7.0+) / `36` / `36`
- **APK Release**: `app/build/outputs/apk/release/app-release.apk` (`14M`)
- **Biaya Operasional**: **Rp0**
- **Keputusan Release Candidate**: **READY FOR FIELD QA (Automated: PASS | Physical Device: NOT RUN)**

## Ringkasan Audit
- **Merged Release Manifest**: Bersih — tidak ada `debuggable="true"`, izin minimal (`ACCESS_NETWORK_STATE`, `INTERNET`, `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`).
- **Automated Verification**: `compile_applet` **PASS**, `:app:testDebugUnitTest` **PASS (50/50)**, `:app:lintVitalRelease` **PASS**, `:app:assembleRelease` **PASS**.
- **Metrik 5 Pilar**: Tervalidasi di `computePillarProgressStats()` (`GROW` memakai rasio sebanding `reflections/lessons`, deduplikasi `actionId`, batas `0..100%`, `localDayKey()` aman DST/WIB).
- **Checklist Pengujian Manual**: Tersedia di `project-docs/FIELD_QA_CHECKLIST.md`.

## Catatan Terbuka Sebelum Rilis Publik
1. Jalankan `project-docs/FIELD_QA_CHECKLIST.md` pada perangkat fisik Android 7.0+ (termasuk perangkat RAM 3 GB).
2. Jika akan dirilis ke Google Play Store, ganti penandatanganan dari `debugConfig` ke production release keystore milik pemilik proyek.
3. Tentukan pilihan lisensi pada `LICENSE` (`LICENSE SELECTION PENDING`).
