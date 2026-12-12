# CUYA DAILY — Continuation Checkpoint (Forensic Connectivity Hardening)

- **Package ID**: `com.aistudio.cuyadaily.qxrptk`
- **Version**: `1.0.0` (`versionCode = 1`)
- **APK Release**: `app/build/outputs/apk/release/app-release.apk` (`14M`)
- **Biaya Operasional**: **Rp0**
- **Status Build & Test**: `compile_applet` **PASS**, `:app:testDebugUnitTest` **PASS (29/29)**, `:app:lintVitalRelease` **PASS**, `:app:assembleRelease` **PASS**, Physical Device **NOT RUN**

## Perubahan Terbaru
- Hardening thread-safe `NetworkMonitor.kt` (`AtomicReference`, `lastError` capture, `lastConnectedAtEpochMs`, log tag `CUYA_CONNECTIVITY`).
- Ditambahkan `ServiceDiagnostics.kt` (klasifikasi HTTP/DNS/TLS/timeout terpisah dari status Android).
- `CuyaViewModel.connectivityState` diubah ke `SharingStarted.Eagerly` + `runConnectivityDiagnostic()`.
- Ditambahkan tombol **Jalankan Diagnosis / Run Diagnostic** nyata di `ConnectedServicesCard.kt`.
- Ditambahkan `ServiceDiagnosticsTest.kt` (3 test baru, total **29/29**).

## Langkah Berikutnya
1. Instal APK Release terbaru di HP fisik, buka **Settings → Connected Services**, dan tekan **Jalankan Diagnosis**.
2. Jika masih menampilkan `Offline`, kirimkan hasil teks diagnostik (`Transport`, `Internet`, `Validated`, `CaptivePortal`, `Err`, `API`) atau output `adb logcat -s CUYA_CONNECTIVITY` untuk mengisolasi titik kegagalan pasti di perangkat tersebut.
