# CHANGELOG

All notable changes to the **CUYA DAILY** native Android application are recorded here.

## [1.0.0] — Native Android Release Candidate (Device Validation Pending)

### Added
- **Native Android Rewrite (Kotlin 2.2 + Jetpack Compose + Material 3)** replacing the earlier React/Vite web prototype.
- **Five-Pillar Everyday Growth Loop**: Discover, Think, Decide, Do, and Grow across **6 life areas** and **12 offline bilingual lessons** (`app/src/main/assets/lessons/`).
- **Interactive Lesson Experience**: Concepts, visual comparisons, quizzes, Decision Lab scenarios with reasoning drivers, and local reflection notes.
- **Challenge Hub**: Daily micro-experiments, thinking exercises, and decision simulations filterable by pillar.
- **Signature Features (in Progress Hub)**:
  - **CUYA Mind Map**: Lightweight interactive Compose `Canvas` radial map driven solely by real local exploration/completion data, with accessibility semantics.
  - **CUYA Personal Intelligence**: Transparent, non-judgmental local insights explaining *why* each insight appears (no fake stats or psychological diagnoses).
  - **CUYA Adventure (7 Steps)**: Optional, zero-shame 7-step progression linked to real lessons across the five pillars.
- **Automatic Hybrid Connectivity (`NetworkMonitor.kt`)**:
  - Real `ConnectivityManager.NetworkCallback` detection with states `OFFLINE`, `CHECKING`, `LIMITED` (unvalidated), and `CONNECTED` (validated internet).
  - Zero manual mode switches. Non-intrusive automatic status banner appears only when `OFFLINE` or `LIMITED`.
  - Uses only normal install-time `android.permission.ACCESS_NETWORK_STATE`.
- **Zero-Cost User-Mediated Google Ecosystem (`ConnectedServicesCard.kt`)**:
  - **Local / Google Drive Backup & Restore**: Versioned JSON (`schemaVersion = 1`) with integrity validation via Android Storage Access Framework (`CreateDocument` / `OpenDocument`).
  - **Google Calendar**: User-confirmed `ACTION_INSERT` intent for scheduling daily growth sessions.
  - **Google Sheets**: RFC-4180 CSV export via SAF ready for Sheets or Excel.
  - **Gmail**: User-confirmed `ACTION_SENDTO` (`mailto:`) progress summary draft composer.
  - **Google Maps**: `geo:0,0?q=...` URI + web fallback for nearby libraries and science museums (zero Maps SDK or location permission).
- **Data Integrity & Local Ownership**:
  - Atomic `DataStore.edit` updates in `CuyaPreferencesStore.kt` to prevent lost updates or duplicate completion rewards.
  - Local summary export (`Intent.ACTION_SEND`) with safe error handling.
  - User-controlled reset and delete-all confirmation dialogs.
- **Adaptive & Responsive UI**:
  - Bottom `NavigationBar` on compact widths (`< 600dp`), side `NavigationRail` + centered `880dp` max-width layout on medium/expanded screens.
  - Light, Dark, and System themes with bundled Outfit, Plus Jakarta Sans, and Lora typography.
  - Optimized hero/pillar JPEG assets (~590 KB total, down from ~5.2 MB) for 3 GB RAM comfort.
- **Automated Tests**: 18 JVM unit tests (`MetricsCalculatorTest.kt` + `HybridEcosystemTest.kt`).

### Deferred / Not Yet Implemented
- **Direct Google Account OAuth Sync** (direct Drive/Sheets/Calendar API calls): Deferred to avoid unconfigured OAuth secrets, verification burdens, or billing risks.
- **Optional Online Content Pack Downloads**: Deferred until a reliable zero-cost public source is established.
- **Physical Device / 6-Viewport / Live Emulator Verification**: Pending (no emulator/ADB available in the cloud build environment).
