# CUYA DAILY — Connectivity Diagnostics & Forensic Report

## A. Temuan Audit Forensik
1. **Thread-safety & silent error swallow pada `NetworkMonitor.kt`**: `trackedNetwork` sebelumnya berupa variabel biasa di callback thread tanpa sinkronisasi, dan kegagalan `registerDefaultNetworkCallback` ditelan diam-diam menjadi `OFFLINE` tanpa mencatat penyebab error.
2. **Lifecycle `SharingStarted.WhileSubscribed(5_000)` pada `CuyaViewModel.kt`**: Diubah menjadi `SharingStarted.Eagerly` agar pemantauan default network aktif langsung selama ViewModel hidup.
3. **Pemisahan Status Konektivitas Perangkat vs Kesehatan API**: Ditambahkan `ServiceDiagnostics.kt` (`OK`, `UNAUTHORIZED_401`, `FORBIDDEN_403`, `NOT_FOUND_404`, `RATE_LIMITED_429`, `SERVER_ERROR_5XX`, `DNS_FAILURE`, `TLS_FAILURE`, `TIMEOUT`, `NETWORK_ERROR`, `HTTP_ERROR`).
4. **Tombol Diagnosis Nyata (`RUN DIAGNOSTIC` / `JALANKAN DIAGNOSIS`)**: Ditambahkan di **Settings → Connected Services** untuk menjalankan pemeriksaan HTTPS langsung ke `https://en.wikipedia.org/api/rest_v1/page/summary/Earth` (tanpa data pribadi) dan menampilkan status HTTP, durasi (ms), kategori kegagalan, serta `lastError` jika `ConnectivityManager` gagal.

## B. Audit Merged Manifest (Debug & Release — Identik)
- `package="com.aistudio.cuyadaily.qxrptk"`
- `android:versionCode="1"`, `android:versionName="1.0.0"`
- `<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />`
- `<uses-permission android:name="android.permission.INTERNET" />`
- `<uses-permission android:name="com.aistudio.cuyadaily.qxrptk.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION" />` (internal AndroidX)

Tidak ada izin berbahaya (`LOCATION`, `STORAGE`, `POST_NOTIFICATIONS`, dll.) yang ditambahkan.

## C. Perintah ADB untuk Validasi Perangkat Fisik (Pemilik)
```bash
# Cek versi & permission APK yang terinstal
adb shell dumpsys package com.aistudio.cuyadaily.qxrptk | grep -E "versionName|versionCode|INTERNET|ACCESS_NETWORK_STATE"

# Pantau log konektivitas non-PII secara real-time
adb logcat -s CUYA_CONNECTIVITY
```

## D. Temuan Desinkronisasi Label Home (`"Mode Offline Aktif"`)
- **Bukti Perangkat Fisik**: `Transport: WIFI`, `Internet: TRUE`, `Validated: TRUE`, `CaptivePortal: FALSE`, `Metered: FALSE`, `Android SDK: 33`, `API: OK`, `HTTP Status: 200`, `132 ms`.
- **Akar Masalah**: Strip status di `HomeScreen.kt:246` merender string statis `strings.offlineBadgeTitle` (`"Mode Offline Aktif"` di `AppStrings.kt:177`) tanpa membaca `ConnectivityState` dari `NetworkMonitor`.
- **Perbaikan**:
  - Ditambahkan `ConnectivityPresentation.kt` (`resolveConnectivityPresentation`) sebagai single source of truth untuk label `CHECKING`, `CONNECTED`, `CONNECTED_SERVICE_ISSUE`, `LIMITED`, dan `OFFLINE` di `HomeScreen.kt` dan banner global `CuyaApp.kt`.
  - Diperbarui `AppStrings.kt` dan `ExperienceStrings.kt` (ID/EN) untuk memisahkan arsitektur *offline-first* dari status koneksi perangkat aktual, serta menghapus teks usang `"Tahap 1 ... tanpa izin internet"`.
  - Ditambahkan `ConnectivityPresentationTest.kt` (6 regression tests).

## E. Status Pengujian
- Debug Build (`compile_applet`): **PASS**
- Release Build (`:app:assembleRelease`): **PASS** (`app/build/outputs/apk/release/app-release.apk`, `14M`)
- Release Vital Lint (`:app:lintVitalRelease`): **PASS**
- JVM Unit Tests (`:app:testDebugUnitTest`): **PASS** (**35/35**)
- Physical Device / ADB Test: **NOT RUN** (tidak ada perangkat/emulator ADB di environment build ini)
