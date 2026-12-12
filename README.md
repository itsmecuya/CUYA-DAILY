# CUYA DAILY (Android)

> **Discover. Think. Do. Grow.** — *Make Every Day Count.*

**CUYA DAILY** is a privacy-first, offline-first, bilingual (**Bahasa Indonesia / English**) Everyday Growth Platform built natively for Android with **Kotlin** and **Jetpack Compose**.

---

## Core Architecture

- **Five Pillars**: Discover, Think, Decide, Do, Grow.
- **Six Life Areas**:
  1. Digital Intelligence
  2. Thinking & Decision Making
  3. Life & Personal Development
  4. Money & Entrepreneurship
  5. Science & Technology
  6. World, Civics & Environment
- **Automatic Hybrid Connectivity**: Uses Android `ConnectivityManager.NetworkCallback` to detect `OFFLINE`, `CHECKING`, `LIMITED`, and `CONNECTED` automatically with **zero manual mode switches**. All core learning, progress, and insight features work completely offline.
- **Rp0 Operating Cost**: Zero paid APIs, zero billing accounts, zero advertising SDKs, zero analytics trackers.

## Key Features

- **12 Bilingual Offline Lessons** with concepts, comparisons, quizzes, Decision Lab scenarios, and personal reflections.
- **CUYA Mind Map**: Lightweight interactive Compose `Canvas` radial map connecting the 6 life areas from real local activity.
- **CUYA Personal Intelligence**: Transparent on-device insights explaining *why* each insight appears.
- **CUYA Adventure (7 Steps)**: Optional, zero-shame growth journey linked to real lessons.
- **Zero-Cost User-Mediated Google Ecosystem** (in **Settings → Connected Services**):
  - **Backup & Restore (Local / Google Drive via SAF)**: Versioned JSON (`schemaVersion = 1`) backup and validated restore.
  - **Google Calendar**: User-confirmed `ACTION_INSERT` event scheduling.
  - **Google Sheets**: RFC-4180 CSV export via SAF.
  - **Gmail**: User-confirmed `mailto:` summary draft composer.
  - **Google Maps**: `geo:0,0?q=...` URI discovery for libraries and science museums (no Maps SDK or location permission).
  - *Note*: Direct Google OAuth API sync is **deferred** and clearly labeled in the UI.
- **Adaptive Layout**: Bottom `NavigationBar` on compact phones (`< 600dp`), side `NavigationRail` with centered `880dp` max-width container on tablets/large screens.
- **Themes & Typography**: Light, Dark, and System themes; bundled Outfit, Plus Jakarta Sans, and Lora fonts; optimized image assets (~590 KB total) for 3 GB RAM devices.

## Build & Test

```bash
./gradlew :app:assembleDebug
./gradlew :app:assembleRelease
./gradlew :app:testDebugUnitTest
```

### Current Verification Status
- Debug & Release APK builds: **PASS**
- Release vital lint: **PASS**
- JVM unit tests (`18/18`): **PASS**
- Physical device / 6-viewport emulator QA: **Pending** (see `project-docs/CONTINUATION_CHECKPOINT.md`)

## Privacy & Permissions

Only two normal install-time permissions are declared (no runtime popups):
- `android.permission.ACCESS_NETWORK_STATE` — automatic offline/online connectivity detection.
- `android.permission.INTERNET` — explicit HTTPS queries to public open knowledge APIs (Wikipedia, Open Library, OpenAlex) with local offline caching and zero personal data sent.

There are no location, storage, camera, microphone, contacts, or calendar-read permissions.
