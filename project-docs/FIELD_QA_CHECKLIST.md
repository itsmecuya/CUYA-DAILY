# CUYA DAILY — Physical Device Field QA Test Matrix (`v1.8.0`)

## Artifact & Baseline Under Test
- **App Name**: `CUYA DAILY`
- **Package ID (`applicationId`)**: `com.aistudio.cuyadaily.qxrptk` *(unchanged)*
- **Namespace**: `com.example` *(unchanged)*
- **App Version**: `1.0.0` (`versionCode = 1`; Engineering Milestone `v1.8.0`)
- **Min / Target / Compile SDK**: API `24` (Android 7.0) / API `36` / API `36`
- **DataStore Schema**: `schemaVersion = 1`
- **Release Optimization & Signing Note**: `buildTypes.release` enables `isMinifyEnabled = true`, `isShrinkResources = true`, and `app/proguard-rules.pro`. Unless built with owner `CUYA_UPLOAD_*` credentials (`BuildConfig.HAS_PRODUCTION_UPLOAD_SIGNING == true`), `app-release.apk` falls back to `debugConfig` (`debug.keystore`) strictly for local QA sideloading — **NOT** Google Play Store ready.
- **Environment Status at Release Prep (`v1.8.0` + Google Identity Phase 1)**: Local JVM verification (`200/200` unit tests across `26` suites) and `:app:lintDebug` (`0` errors) pass; all `44` physical-device scenarios below (including `QA-ID-01` live Google Sign-In) remain **`NOT RUN`** in the cloud build sandbox (no physical Android hardware, RAM profiler, owner OAuth client ID, or ADB emulator exists here).

---

## Device & Tester Execution Header (Fill Before Testing)
| Field | Recorded Value |
| :--- | :--- |
| **Tester Name / Initials** | `______________________________` |
| **Test Date (YYYY-MM-DD)** | `______________________________` |
| **Device Brand & Model** | `______________________________` |
| **Android Version / API Level** | `______________________________` |
| **Physical RAM Capacity** | `________ GB` *(include a 3 GB RAM device run if available)* |
| **Screen Width / Density Class** | `Compact (<600dp)` / `Medium (600–719dp)` / `Expanded (>=720dp)` |
| **APK Build Source / Checksum** | `______________________________` |

### Status Legend
Mark exactly one box per scenario during physical testing:
- `[ ] PASS` — Observed behavior matches Expected Result completely.
- `[ ] FAIL` — Defect, crash, visual clipping, R8 serialization issue, or data loss observed (attach screenshot/Logcat with zero PII).
- `[x] NOT RUN` — Default state prior to physical device testing.

---

## 1. Fresh Install & First Launch
| ID | Scenario & Steps | Expected Result | Actual Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| **QA-INST-01** | **Clean Install & Onboarding Entry**<br>1. Uninstall any prior CUYA DAILY build.<br>2. Install `app-debug.apk` or R8-minified QA `app-release.apk` (`com.aistudio.cuyadaily.qxrptk`).<br>3. Cold-launch from launcher. | App launches directly into `OnboardingScreen` (Step 0) without crash, ProGuard/R8 crash, or permission pop-up; custom adaptive launcher icon & name `CUYA DAILY` display cleanly. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-INST-02** | **Onboarding Steps, Options & Skip/Complete**<br>1. Toggle Language (`ID`/`EN`), Daily Goal (`5/10/15`), and Theme (`System/Light/Dark`) pills.<br>2. Enter name or test Skip button.<br>3. Tap Continue through Step 2 to Home. | Every option pill responds cleanly (`>=48dp` touch target), transitions cleanly through all 3 steps, saves preferences, and lands on `HomeScreen` without network warning badges. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |

---

## 2. Core Navigation & Learning Flows
| ID | Scenario & Steps | Expected Result | Actual Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| **QA-NAV-01** | **Home Screen** (`HomeScreen`)<br>1. Inspect greeting, Hero Mission, Visual Discovery, Streak, 5 Pillars, 6 Life Areas, Quick Reflection, and Expansion Studios entry.<br>2. Submit 1 Quick Reflection. | Greeting matches device clock; **zero** `Online`/`Offline`/`Offline-first` badges shown; Quick Reflection saves and clears input cleanly. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-NAV-02** | **Discover / Explore** (`LearnScreen`)<br>1. Open Explore tab.<br>2. Search across all 21 built-in topics (including `di_04`, `lp_04`, `me_04`).<br>3. Filter by domain category and toggle bookmarks. | Instant search and domain filter return accurate localized topics; bookmark icon toggles immediately without list flicker. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-NAV-03** | **Lesson Detail & Quiz** (`LessonDetailScreen`)<br>1. Open any topic.<br>2. Switch across Concepts, Compare, Quiz (64 Qs pool/lang), Decision Lab, Practical Scenarios & Experiments, and Reflect.<br>3. Mark topic complete & navigate back. | All tabs render smoothly; completing quiz updates pillar mastery transparently; reflection & completion persist; back button returns cleanly. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-NAV-04** | **Challenge — THINK / DO / DECIDE & Experiments** (`ChallengeScreen`)<br>1. Open Challenge tab.<br>2. Complete 1 THINK exercise and 1 DO micro-experiment.<br>3. Step `StructuredExperimentCard` through `Plan` -> `Start` -> `Complete` -> `Evaluate`/`Adjust`. | Exercise completion updates progress counters cleanly; structured experiment lifecycle transitions cleanly across every phase and saves state. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-NAV-05** | **Decision Simulator & Action History** (`DecisionSimulatorScreen`, `ActionHistoryScreen`)<br>1. Pick one of 21 scenarios, select up to 3 priorities, set risk tolerance, choose option, and Save.<br>2. Tap Save a second time with identical inputs.<br>3. Open Action History and filter by date, domain, status, and topic. | Decision is recorded once in Action History; duplicate identical save does **not** create a duplicate entry; all 4 filter dimensions work accurately. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-NAV-06** | **Knowledge Map & Review Session** (`KnowledgeMapScreen`, `ReviewSessionScreen`)<br>1. Open Knowledge Map (21 nodes / 35 curated links).<br>2. Filter by each of 6 domains, tap Focus Subgraph, inspect `TopicInspectorPanel` action buttons.<br>3. Launch Review Session and complete all 4 review steps. | Interactive graph renders without clipping/crash, Focus Subgraph isolates connected neighbors cleanly, and 4-step review saves retention results. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-NAV-07** | **Progress, Bookmarks, Profile & Settings** (`ProgressScreen`, `BookmarksScreen`, `ProfileScreen`, `SettingsScreen`)<br>1. Inspect 5 pillars (`0..100%`), Heatmap, Mind Map, Practical Application Insights, 7-Day Adventure, Reflection journal.<br>2. Open Bookmarks, Profile, and Settings and verify every control including AI Context Privacy & Connected Services. | Practical Application metric stays strictly separated from topic mastery; Bookmarks list matches toggled topics; Profile/Settings edits persist immediately. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |

---

## 3. All 38 Expansion Studios (`ExpansionHubScreen` & `ExpansionLabScreen`)
Every studio **`#01` through `#38`** from `ExpansionCatalog` must be reachable, searchable, localized, interactive, and exit cleanly via header Back and Android system Back (`BackHandler`).

| ID | Studios Covered & Verification Steps | Expected Result | Actual Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| **QA-EXP-01** | **Hub Navigation, Search & Category Filter**<br>1. Open Expansion Hub from Home, Challenge, Progress, Profile, and Settings.<br>2. Filter all 5 `ExpansionLabCategory` tabs.<br>3. Search by studio number (`01`..`38`) and keyword; exit with system Back. | All 38 studios (`#01`–`#38`) appear cleanly across categories; search filters accurately in both ID & EN; `BackHandler` returns without leaving phantom state. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-EXP-02** | **#01 `CUYA Expert Council` & #06 `CUYA Debate Arena`**<br>1. Open `#01`: run multi-lens prompt analysis (`IntelligenceCoreBriefCard` visible).<br>2. Open `#06`: run Intelligence synthesis, write steelman arguments for two sides, counter-evidence, and fallacy check, then save. | `#01` explicitly shows 5 synthetic analytical lenses (*not real people*) + live AI provider badge; `#06` saves localized debate drill and preserves content cleanly. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-EXP-03** | **#02 `CUYA Life Simulator` (9 Domains)**<br>1. Open `#02` and test domain simulations (`FINANCIAL`, `BUSINESS`, `CAREER`, `NEGOTIATION`, `CONFLICT_RESOLUTION`, `CRISIS_EDUCATION`, etc.).<br>2. Adjust variable sliders and step through decision nodes. | Variables stay strictly within declared min/max bounds; educational non-advisory disclaimer displays clearly; simulation results reflect explicit trade-offs. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-EXP-04** | **#03 `CUYA Personal Mentor`, #04 `CUYA Knowledge Universe`, #05 `Real-World Case Library`, #08 `CUYA World Intelligence`**<br>1. Open each studio `#03`, `#04`, `#05`, `#08`.<br>2. Inspect recommendations + Intelligence brief (`#03`), 6-area bridges (`#04`), fact/assumption/interpretation separation (`#05`), and institutional source provenance (`#08`). | All 4 studios render localized content cleanly; `#05` separates Facts vs Assumptions; `#08` preserves HTTPS provenance without misleading claims. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-EXP-05** | **#07 `CUYA Skill Forge` & #30 `Benchmark & Self-Assessment`**<br>1. Open `#07` and `#30`.<br>2. Verify that merely reading a topic does not auto-promote mastery past `EXPOSURE`.<br>3. Log self-assessment vs verified competence evidence. | Strict anti-inflation rule holds (`EXPOSURE` cap until quiz/practice/project evidence); `#30` displays honest gap between confidence and evidence. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-EXP-06** | **#09 `CUYA Decision Intelligence`, #16 `Communication & Negotiation Lab`, #17 `Crisis & Resilience Simulator`, #22 `CUYA Financial Intelligence`, #26 `Systems Thinking & Foresight`**<br>1. Open `#09`, `#16`, `#17`, `#22`, `#26`.<br>2. Test weighted criteria + Intelligence brief (`#09`), BATNA prep (`#16`), crisis drills with educational disclaimer (`#17`), runway/compound calculators (`#22`), and feedback loops/foresight (`#26`). | Numerical calculators compute deterministically without crash on edge values (e.g. `0` months/rate); `#17` & `#22` display educational non-advisory notices clearly. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-EXP-07** | **#10 `CUYA Creative Studio`, #15 `Personal Knowledge Vault`, #28 `Offline Knowledge Library`, #32 `Creator & Static Pack Studio`**<br>1. In `#10`, inspect Intelligence synthesis and generate SCAMPER/analogy synthesis exported to Vault.<br>2. In `#15`, create tag-linked Zettelkasten note and verify `#10` export arrived.<br>3. Open `#28` offline glossary; in `#32` draft bilingual pack JSON and compute static SHA-256. | Cross-studio Vault export from `#10` appears immediately in `#15`; `#28` works 100% offline; `#32` outputs valid schema JSON + 64-char SHA-256 digest. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-EXP-08** | **#11 `Personal Life Dashboard`, #12 `Adaptive Experience Engine`, #20 `Modular Ecosystem & Performance`, #27 `CUYA Life Architect`**<br>1. Open `#11`, `#12`, `#20`, `#27`.<br>2. Inspect unified retention/calibration cockpit (`#11`), pacing toggles (`#12`), active 38-module registry + 3 GB RAM metrics (`#20`), and 90-day alignment linked to projects (`#27`). | Metrics reflect real stored user activity (zero fabricated charts); `#20` accurately lists loaded modules & non-manipulative resource limits. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-EXP-09** | **#13 `Research & Fact-Checking Lab`, #14 `Project & Execution Studio`, #21 `Scientific Method & Experiment Lab`, #23 `Career & Future Skills Navigator`, #24 `Language & Cultural Intelligence`, #25 `Media Literacy & Deepfake Triage`, #29 `Family & Group Learning Circles`**<br>1. Test claim audit + Intelligence brief (`#13`), milestone creation + DAG cycle prevention + *Unblock & Resume* (`#14`), hypothesis/falsification (`#21`), career tracks (`#23`), ID-EN context drill (`#24`), honest manual media checklist (`#25`), and circle discussion prompts with share consent (`#29`). | `#14` blocks cyclic task dependencies cleanly; `#25` explicitly clarifies checklist (not automated deepfake scanner); `#29` enforces explicit consent gate before share. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-EXP-10** | **#18 `Accessibility & Inclusive Learning`, #19 `Trust, Consent & AI Governance`, #31 `Data Ownership, Archive & Updates`**<br>1. Open `#18`: toggle Calm Mode, High Contrast Boost, Guided Focus.<br>2. Open `#19`: toggle `ConsentLedger` scopes, inspect Google Identity status, select AI Provider/Model, test Keystore vault seal/revoke & live context disclosure.<br>3. Open `#31`: inspect `PublisherProvisioning` `TrustedKeyRing` status, backup export, and dynamic update controls. | `#18` updates theme/focus live across app; `#19` clearly distinguishes `cuya_local_rules` Rp0 active vs separate-auth online providers & reveals redacted context; `#31` displays real provisioned vs `NOT CONFIGURED` state honestly. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-EXP-11** | **Cross-Module Intelligence #33 `Multi-Perspective Reasoning`, #34 `Long-Term Personal Intelligence`, #35 `Real-World Opportunity Radar`, #36 `Knowledge-to-Action Bridge`, #37 `Intelligence Benchmark Over Time`, #38 `Decision Calibration Journal`**<br>1. Inspect `#33` synthesis + Intelligence Core brief, `#34` data-sufficiency gate, `#35` skill/domain match, `#36` confirmed insight-to-task handoff, `#37` longitudinal snapshot recording.<br>2. In `#38`, log predictions (`1..99%` confidence + reasoning + expected outcome), resolve *Occurred*, *Did Not Occur*, and *Ambiguous (Skip Score)*. | `#34` refuses overconfident insight when data is below threshold; `#36` requires confirmation before creating project/experiment; `#38` excludes `AMBIGUOUS_SKIPPED` from Brier denominator and warns cleanly when resolved sample `<3` / `<5`. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |

---

## 4. Bilingual Localization (`Bahasa Indonesia` & `English`)
| ID | Scenario & Steps | Expected Result | Actual Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| **QA-I18N-01** | **Runtime Switch ID <-> EN**<br>1. Switch app language in `Settings` (or Onboarding) from `Bahasa Indonesia` to `English` and back.<br>2. Check Bottom Bar, Home, Explore (21 topics + 64 quizzes), Action History, Knowledge Map, Settings, and Expansion Hub (`#01`–`#38`). | Entire UI updates dynamically without restart; zero untranslated placeholder keys, mixed-language headers, or `StringIndexOutOfBounds` errors. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |

---

## 5. Appearance Modes (`Light`, `Dark`, `System`) & Visual Aids
| ID | Scenario & Steps | Expected Result | Actual Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| **QA-THM-01** | **Light, Dark & Follow System**<br>1. Set Theme to `Light`, then `Dark`, then `System` while toggling OS Dark Mode in Android System Settings. | Background, surface cards, primary/secondary text, icons, and Knowledge Map canvas invert cleanly with legible contrast in every screen. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-THM-02** | **Calm Mode, High Contrast & Guided Reading Focus (`#18`)**<br>1. Enable `Calm Mode` & `High Contrast Boost` in `#18` across both Light and Dark themes.<br>2. Enable `Guided Reading Focus` and open `LessonDetailScreen`. | Palette shifts smoothly without harsh flicker; `Guided Reading Focus` banner appears in `LessonDetailScreen` and toggles cleanly. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |

---

## 6. Offline-First Behavior & Connectivity Recovery
| ID | Scenario & Steps | Expected Result | Actual Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| **QA-NET-01** | **Pure Airplane / Offline Operation**<br>1. Enable Android Airplane Mode (Wi-Fi & Cellular OFF).<br>2. Navigate across Home, Explore, Quizzes, Simulators, Vault, Calibration, AI-brief studios, and all offline Expansion Studios. | Zero offline warning banners on Home; 100% of local lessons, quizzes, simulations, AI local rules, and studios work smoothly at full speed. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-NET-02** | **Open Knowledge Gate & Error Recovery**<br>1. Ensure Settings Open Knowledge toggle is **OFF**, Wi-Fi **ON** -> search query -> verify zero network request.<br>2. Toggle Open Knowledge **ON**, enable **Airplane Mode**, search query -> inspect error -> tap **Retry** after turning **Wi-Fi ON**. | Toggle OFF serves only cache; Airplane Mode shows localized contextual error while keeping typed query; turning Wi-Fi ON and tapping **Retry** succeeds cleanly. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-NET-03** | **Service Diagnostics (`Settings -> Connected Services -> Diagnostics`)**<br>1. Open collapsed Diagnostics section.<br>2. Run diagnostic offline, then online with Wi-Fi ON.<br>3. Verify no private/http URL can be probed if tested via host validation. | Offline check reports clean offline status without crash; online check validates public HTTPS endpoints with `instanceFollowRedirects = false`; zero sensitive headers or tokens logged. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |

---

## 7. Data Saving, App Restart & Force-Close Persistence
| ID | Scenario & Steps | Expected Result | Actual Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| **QA-PER-01** | **Force-Close Persistence (`DataStore`)**<br>1. Complete 1 lesson, 1 quiz, 1 bookmark, 1 reflection, 1 simulation, 1 structured experiment, 1 Vault note (`#15`), 1 calibration prediction (`#38`), and 1 project task (`#14`), plus select AI provider/privacy settings.<br>2. Swipe CUYA DAILY away from Recent Apps and cold-launch again. | Every single artifact, pillar score, streak, Vault note, Brier score, AI/privacy setting, and studio preference restores identically with zero loss. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-PER-02** | **Personal Data Reset Confirmation**<br>1. In Settings, trigger Reset Personal Data -> cancel dialog first -> confirm on second try.<br>2. Inspect Progress, Bookmarks, Action History, Vault, Calibration, and Keystore Vault. | Canceling leaves data intact; confirming atomically clears personal logs/metrics back to `0` / empty insight thresholds while preserving app stability. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |

---

## 8. SAF Import/Export Backup & OAuth Vault Isolation
| ID | Scenario & Steps | Expected Result | Actual Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| **QA-BAK-01** | **SAF JSON Backup & Restore**<br>1. Export `cuya-daily-backup.json` via Settings / Studio `#31` (`CreateDocument`).<br>2. Tap Import -> cancel file picker.<br>3. Modify local progress, then Import saved JSON -> confirm dialog -> cold-restart app. | Picker cancel exits safely; valid JSON restore runs off-main-thread cleanly without UI freeze, restores all Wave 1 + `v1.4.0` preference fields, and survives restart. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-BAK-02** | **SAF Size Cap, Corrupted JSON & CSV Formula Escaping**<br>1. Try importing a dummy file `> 5 MB` and a corrupted/truncated `.json` file.<br>2. Enter reflection text starting with `=SUM(1,2)`, export CSV, and open in Sheets/Excel. | `> 5 MB` and invalid JSON fail with clear error message while leaving existing user data intact; CSV escapes dangerous prefixes cleanly (`'=SUM(1,2)`) and displays honest *"not uploaded"* notice. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-BAK-03** | **OAuth & API Vault Isolation + Auto Backup Rules Verification**<br>1. Seal an optional AI key or Google session in Android Keystore Vault (`#19`), then export `cuya-daily-backup.json`.<br>2. Inspect exported JSON contents and `backup_rules.xml` / `data_extraction_rules.xml`. | JSON export contains **zero** OAuth tokens, AI API keys, or `cuya_daily_oauth_vault_v1` entries; Android Auto Backup excludes OAuth/API vault, `adaptive_packs/`, and `open_knowledge_cache/`. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |

---

## 9. Dynamic Content Pack Lifecycle (`Studio #31`)
*(Execute using a test signing fixture / owner HTTPS staging server when configured; when `PublisherProvisioning` is unconfigured Rp0 default, confirm gated notice instead.)*

| ID | Scenario & Steps | Expected Result | Actual Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| **QA-PACK-01** | **Install Signed Pack & Catalog Merge**<br>1. Configure test trusted public key (`CUYA_TRUSTED_PUB_KEY_*`) & HTTPS manifest (`CUYA_CDN_MANIFEST_URL`).<br>2. Download & install signed pack in `#31`.<br>3. Open Explore, Lesson Detail, and `#05` Real-World Case Library. | Pack downloads, verifies ECDSA-P256 + SHA-256, merges lessons & cases into catalog with visible `RemoteContentProvenance` badge without breaking built-in items. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-PACK-02** | **Pack Refresh / Upgrade, Rollback, Remove & Restart**<br>1. Install `manifestVersion = 2` over `v1`.<br>2. Tap **Rollback** -> verify `v1` active.<br>3. Re-apply or test **Remove Pack** -> force-close & cold-restart app. | Upgrade promotes `v2` atomically; Rollback restores `v1` without corrupting saved user progress; Remove Pack cleans pack cleanly and persists across restart. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |

---

## 10. Dynamic Pack Security, Signature & Untrusted Publisher Rejection
| ID | Scenario & Steps | Expected Result | Actual Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| **QA-SEC-01** | **Empty `TrustedKeyRing` & Tampered Signature Rejection**<br>1. In default Rp0 build (`TrustedKeyRing` empty), attempt remote pack verification.<br>2. With key configured, supply manifest with corrupted ECDSA signature or modified payload bytes. | Both fail closed with explicit `SecurityException`/error UI; zero partial `.part` files or untrusted lessons enter catalog. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-SEC-02** | **Untrusted / Rotated Publisher Key, Rollback & Unsafe URL Rejection**<br>1. Supply manifest signed by unknown or rotated `keyId`.<br>2. Supply lower `manifestVersion` than `lastVerifiedManifestVersion`.<br>3. Supply `http://`, localhost/private IP (`127.0.0.1` / `10.0.0.1`), `.dex` payload URL, or colliding built-in topic ID (`ct_01`). | Every attack vector is rejected cleanly before storage/merge; previously verified active pack and user DataStore progress remain untouched. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |

---

## 11. Adaptive Layout, Orientation, `48dp` Touch Targets & Accessibility
| ID | Scenario & Steps | Expected Result | Actual Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| **QA-A11Y-01** | **Orientation Change & Multi-Size Responsive Layouts**<br>1. Rotate between Portrait and Landscape on Home, Lesson Detail, Knowledge Map, Decision Simulator, and Studio `#38`.<br>2. Test on `320dp` narrow screen/split-screen and tablet/foldable (`>=600dp` and `>=720dp`). | `NavigationRail` replaces bottom bar at `>=600dp`; dual-pane Knowledge Map/Simulator activates at `>=720dp`; rotation preserves UI state without clipped cards or `320dp` horizontal overflow. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-A11Y-02** | **Touch Targets (`>=48dp`), Font Scaling (`1.3x–1.4x`) & TalkBack**<br>1. Enable Android **TalkBack** & set System Font Size to **Largest / 1.3x–1.4x**.<br>2. Navigate Onboarding pills, Lesson Detail header buttons, Settings rows, Connected Services buttons, and Challenge cards. | Every interactive pill/icon/button meets `>=48dp` comfortable tap area, speaks meaningful non-null TalkBack labels, and displays full text without truncation. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |

---

## 12. Stability, Memory Usage & 3 GB RAM Device Scenarios
| ID | Scenario & Steps | Expected Result | Actual Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| **QA-MEM-01** | **3 GB RAM Heavy Navigation & Canvas Stress**<br>1. On a **3 GB RAM** device (or low-RAM profile), switch rapidly across all 5 main tabs, open 15+ Expansion Studios sequentially, pan/zoom Knowledge Map, and inspect Android Memory Profiler / Settings App RAM. | Zero `OutOfMemoryError`, zero ANR dialogs, smooth scrolling without sustained frame drops; asset footprints remain bounded. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-MEM-02** | **Long Lists, 5 MB SAF JSON & Pack Capacity Bounds on 3 GB RAM**<br>1. Populate 50+ Vault notes / Action History events / Calibration rows and scroll rapidly.<br>2. Trigger SAF 5 MB backup export & restore while observing UI responsiveness. | Main thread stays responsive (`Dispatchers.IO` offloads file I/O & JSON); pack limits (`50 lessons/pack`, `100 cases/pack`, `250 global`) prevent memory exhaustion. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |

---

## 13. Graceful Error Handling Without Data Loss
| ID | Scenario & Steps | Expected Result | Actual Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| **QA-ERR-01** | **Failure Paths Preserve Existing Data**<br>1. Record baseline progress (streak, XP/pillars, Vault note, Calibration entry).<br>2. Trigger every recoverable failure: cancelled SAF picker, malformed backup JSON, `>5 MB` import, offline Open Knowledge search, offline Service Diagnostic, rejected dynamic pack, out-of-range calibration confidence (`0` or `100`). | Every error displays honest localized feedback; **zero** crashes and **100%** of baseline DataStore records remain intact before & after errors. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |

---

## 14. `v1.5.0` Integration Readiness Dashboard, Identity, AI Provider & Cache Controls
| ID | Scenario & Steps | Expected Result | Actual Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| **QA-ID-01** | **Google Identity & Cloud Sync Gate (`ConnectedServicesCard`, `#19`)**<br>1. In unprovisioned default build (`CUYA_GOOGLE_WEB_CLIENT_ID` empty), tap *Sign in with Google* and verify `ConsentLedger`.<br>2. In an owner-provisioned build, test Sign-In -> Cancel -> Sign-In Success -> Sync Now Offline -> Disconnect / Toggle Consent OFF -> Account Switch (and test on device without Play Services if applicable). | Unprovisioned build returns honest `OWNER_ACTION_REQUIRED` message without granting `GOOGLE_IDENTITY_PROFILE` consent; cancelled/failed sign-in never persists consent; missing Play Services surfaces `Unsupported`; provisioned build verifies `RS256` ID token, seals credential in Keystore vault, queues offline sync cleanly (`OFFLINE_QUEUED`), revokes vault tokens on Disconnect or consent toggle-off, clears stale mutations on account switch, and never requests passwords or unlocks Gemini API quota. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-AI-01** | **AI Provider Selection, Keystore Vault, Privacy Redaction & Fallback (`Settings`, `#19`, `#01`, `#03`, `#06`, `#09`, `#10`, `#13`, `#33`)**<br>1. Inspect live *"What Context Leaves Device?"* panel and toggle Vault Personal Notes off vs on.<br>2. Switch AI provider (`cuya_local_rules` -> `gemini_official` / `external_official_provider`), seal/revoke test API key in Vault, and trigger synthesis offline / without key / with invalid key. | Personal Vault notes are excluded unless explicitly opted in; missing key, offline state, or HTTP error/cooldown cleanly falls back to `cuya_local_rules` (Rp0) with accurate diagnostic log and zero PII leaked. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-CACHE-01** | **Local Cache & Storage Control (`ConnectedServicesCard`)**<br>1. Use Open Knowledge Explorer online so cache KB readout > `0 KB`.<br>2. Tap **Clear Open Knowledge Cache**. | Cache KB readout drops cleanly after clearing; lessons completed, bookmarks, Vault notes, and Keystore tokens remain 100% preserved. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-DASH-01** | **Integration Readiness Dashboard — Honest Unprovisioned Defaults**<br>1. On a fresh unprovisioned build, open `Settings -> Connected Services -> Integration Readiness Dashboard` in both `ID` and `EN`. | All 8 services display without crash; zero services claim `Connected` (`Not configured` for Identity/Drive/CDN/Publisher Key/Signing; `Disabled` for Gemini/Other AI/Cloud Sync when off); optional Rp0 note displays clearly. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-DASH-02** | **Integration Readiness Dashboard — Consent Gate & Placeholder Error Verification**<br>1. Store valid AI/CDN settings while keeping `ConsentLedger` scope toggled OFF, then inspect dashboard.<br>2. Test entering a malformed/HTTP URL or placeholder string in Studio `#19`/`#31`. | Unconsented configured services surface `Permission required` (never `Connected`); malformed/placeholder URLs surface `Error` honestly; quick buttons open Studio `#19` (`AI Vault (#19)`) and Studio `#31` (`CDN Sync (#31)`) accurately. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-DASH-03** | **Integration Readiness Dashboard — Live Verification Transitions (Owner Build Only)**<br>1. With owner build config + real credentials, complete live Google Sign-In, 1 live Gemini call (`PROVIDER_SUCCESS`), and 1 signed manifest check. | Only verified services transition to `Connected`; `Google Drive` remains `Not configured` unless `drive.appdata` OAuth flow is wired & synced; `Production Signing` reflects `uploadRelease` vs `debugConfig` accurately. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |

---

## 15. `v1.6.0` Visual Experience Overhaul, Developer Hub & Studio #31 Download UX
| ID | Scenario & Steps | Expected Result | Actual Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| **QA-VIS-01** | **Lesson Detail Visual Progressive Disclosure & Guided Focus (`LessonDetailScreen`, `VisualDesignSystem`)**<br>1. Open any topic across all 6 life areas and inspect Stage `LEARN`.<br>2. Toggle **"Baca Mendalam / Read Deep Dive"** on a concept section, then enable `Guided Reading Focus` in Studio `#26` and re-check Stage `LEARN`. | Stage `LEARN` opens with `TopicConceptDiagram`, `VisualSummaryCard`, `InfographicCard`, `StorytellingCard`, and concise step cards without overwhelming prose; Deep Dive expands full explanation on tap; `readingGuidedFocus` hides decorative diagram headers cleanly. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-VIS-02** | **Visual Diagrams Across Home, Learn, Challenge, Progress & All 38 Studios (`#01`–`#38`)**<br>1. Open `Home`, `Learn` (Visual Discovery Deck & 6 Life Areas), `Challenge` (`Think vs Do`), `Progress` (`Completed vs Retained`), and sample all 5 `ExpansionLabCategory` studio groups (`#01`–`#38`).<br>2. Rotate device and inspect Light, Dark, and `Calm Mode` themes. | Every surface renders crisp Canvas schematics without bitmap allocations or visual clipping; `Calm Mode` suppresses animations (`rememberPrefersReducedMotion`); `38/38` Expansion Studios show live `StudioVisualBlueprintCard` headers. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-DEV-01** | **Developer Hub, Authentic Logo & Voluntary Support QRIS (`Profile`, `Settings`, `DeveloperProfileScreen`)**<br>1. Open Developer Profile card from **Profile** and **Settings → About Application**.<br>2. Verify developer identity (`SURYA ALFARIZKY`, `@ITSME.CUYA`, `Bandar Lampung, Indonesia`), tap sample links across the 9 verified URLs, inspect QRIS preview (`PapSky`` / `NMID : ID1022193763185`), open Full-Screen QRIS Zoom dialog, and press system Back. | Logo (`CY`) and QRIS image render unmodified with clean `ContentScale.Fit` & white quiet-zone padding; Zoom dialog closes cleanly; all 9 external links launch gracefully or show notice; system Back returns to originating tab; **Rp0** zero-lock notice visible. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-UPD-01** | **Studio `#31` Pre-Download Manifest Preview, Pause & Cancel UX (`ExpansionGovernanceScreens`)**<br>1. Open **Studio `#31`**, enable Remote Update consent, and tap **Pratinjau & Cek / Preview Updates** against a valid signed manifest endpoint.<br>2. Observe pack sizes, metered-network alert, and duplicate skip badges, then confirm download and test **Pause** / **Cancel** plus **Storage Breakdown** cleanup. | Preview shows pack titles & byte totals *before* downloading; Pause retains `.part` resume progress; Cancel deletes `.part` files cleanly; Storage Breakdown accurately separates Open Knowledge Cache vs Adaptive Content Packs; JSON vs APK banner clear. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-VIS-MEM** | **3 GB RAM Visual Surface & Bitmap Memory Check (`DeveloperProfileScreen`, `Onboarding`, `38` Studios)**<br>1. Open `DeveloperProfileScreen`, trigger QRIS zoom dialog repeatedly (5x), navigate rapidly through `Learn`, `LessonDetail`, and `ExpansionHub` -> `10+` Studios on a 3 GB RAM device. | Subsampled `BitmapFactory` decoding keeps bitmap allocations small; zero `OutOfMemoryError`, zero texture flicker, and smooth `60fps` scroll fluidity. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |

---

## 16. `v1.7.0` Daily Growth Pulse, Interactive Studios & Localization Audit
| ID | Scenario & Steps | Expected Result | Actual Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| **QA-V170-01** | **Daily Growth Pulse & Cross-Studio Bridges (`#11`, `#12`, `#27`, `#35`, `#36`)**<br>1. Inspect **Daily Growth Pulse** card inside `#11` and `#12`, tap its recommended Studio CTA.<br>2. In `#35` tap *Buat Proyek / Create Project*; verify creation in `#14` and active roadmap alignment in `#27`; confirm a proposal in `#36`. | Pulse score reflects real activity cleanly and navigates straight to highest-priority Studio; `#35` -> `#14` -> `#27` project bridge persists cleanly; `#36` requires explicit confirmation and updates queue immediately. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-V170-02** | **Interactive Studios (`#08`, `#14`, `#23`, `#24`, `#25`, `#28`, `#38`) & Clean Localization**<br>1. Filter region & save Vault brief in `#08`; test starter preset + `BLOCKED` obstacle dialog in `#14`; test `#23`/`#24`/`#25` persistence, `#28` search, and `#38` empty-state sample prefill.<br>2. Switch language `ID <-> EN` across all Studios and Connected Services. | Zero raw enum identifiers (`EXPOSURE`, `DEMONSTRATED_COMPETENCE`, `FACT`, `FINANCIAL`, `SYNC_BACKEND_NOT_CONFIGURED`) appear anywhere in UI; all interactive studio states save reliably across navigation. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |

---

## 17. `v1.8.0` Integration Security, 8-Status Disclosures & Live AI Probe
| ID | Scenario & Steps | Expected Result | Actual Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| **QA-V180-01** | **8-Status Disclosures & SAF SHA-256 Integrity (`ConnectedServicesCard`)**<br>1. Expand **Integration Readiness Dashboard** in `Settings -> Connected Services` in both `ID` & `EN`.<br>2. Export a JSON backup (`v1.8.0`), verify restore confirmation shows `SHA-256 verified`, then edit 1 character in the backup file and try importing again. | Every service row displays honest status plus explicit `Data accessed`, `Offline behavior`, `Cost`, and `Disconnect` rows; tampered backup JSON fails closed with SHA-256 mismatch notice while leaving local progress untouched. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |
| **QA-V180-02** | **Studio `#19` Live AI Connection Probe & Safe Auth Errors**<br>1. Open **Studio `#19`**, select `Gemini API`, revoke or enter invalid test key, and tap **Test Live Connection / Uji Koneksi Langsung**.<br>2. Inspect recent diagnostics and dashboard state; repeat with real owner key + consent if testing live. | Invalid `401`/`403` key falls back to `cuya_local_rules` (`Rp0`) without exposing token characters in notices/diagnostics; genuine `PROVIDER_SUCCESS` updates dashboard cleanly to `Connected & verified`. | `________________________` | `[ ] PASS  [ ] FAIL  [x] NOT RUN` |

---

## Sign-Off Summary
- **Total Scenarios**: `44` structured test cases across `17` Field QA categories covering all `38` Expansion Studios (`#01`–`#38`), `8` integration readiness controls & disclosures, `v1.6.0` visual overhaul & Developer Identity Hub, `v1.7.0` Daily Growth Pulse, and `v1.8.0` integration hardening.
- **Passed**: `____ / 44`  |  **Failed**: `____ / 44`  |  **Not Run**: `____ / 44`
- **Blocking Defects Found**: `None recorded yet (Field QA pending)`
