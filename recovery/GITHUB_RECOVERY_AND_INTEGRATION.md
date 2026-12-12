# CUYA DAILY — Safe Source Recovery, GitHub Integration & Android Preview Guide

**Generated:** 2026-12-12  
**Identity:** `CUYA DAILY` · `com.cuya.daily` · `versionName = "1.0.0"` · `versionCode = 1` · `minSdk = 23` · `compileSdk = 37` · `targetSdk = 37`

---

## 1. Environment & Git Status Disclosure

- **Git Metadata in Sandbox:** `NOT INITIALIZED` (`git status` returns `fatal: not a git repository`).
- **GitHub Integration / Credentials in Sandbox:** `UNAVAILABLE` (no `.git`, no `gh` CLI, no SSH keys, no GitHub tokens or configured `origin` remote).
- **Important:** Because GitHub integration is unavailable in this sandbox, **no code has been committed or pushed to GitHub**. Do **NOT** run `git init` blindly if an official CUYA DAILY GitHub repository already exists.

---

## 2. Contents of This Recovery Package (`/recovery/`)

1. `recovery/CUYA_DAILY_ANDROID_SOURCE_EXPORT.tar.gz`  
   Compressed archive preserving POSIX permissions (`chmod +x` on `android/gradlew`) and hidden files, containing:
   - `android/` (complete Android Native project: Gradle wrapper `gradlew`, `gradlew.bat`, `gradle-wrapper.jar`, `gradle-wrapper.properties`, `libs.versions.toml`, `build.gradle.kts`, `app/build.gradle.kts`, `app/proguard-rules.pro`, `android/.gitignore`, `57` main `.kt`, `16` test `.kt`, `1` `androidTest` `.kt`, `10` XML manifest/resources, `README.md`, `CONTRIBUTING.md`, `6` docs under `android/docs/`)
   - `.github/workflows/android-ci.yml`
   - `PROJECT_AI_GUIDE.md`, `PROJECT_CONTINUATION_STATE.md`, `.gitignore`, `.env.example`
   *(Excludes `node_modules/`, internal `.aistudio/`, and binary `*.tar.gz` archives.)*
2. `recovery/CUYA_DAILY_EXPORT.tar.gz.sha256`  
   SHA-256 checksum for verifying download integrity of the archive.
3. `recovery/CUYA_DAILY_SOURCE_MANIFEST_SHA256.txt`  
   Per-file SHA-256 checksum manifest across all `117` tracked workspace files (`android/**`, `.github/**`, docs, and root config files).

*Note on Room Schema:* `android/app/schemas/` does not exist yet because KSP/Gradle cannot execute in the Node.js sandbox (`BLOCKED`). `android/app/build.gradle.kts` already sets `room.schemaLocation = "$projectDir/schemas"`, so `1.json` will be generated on the first Android Studio or CI KSP build.

---

## 3. Verify Export Integrity Before Syncing

Run these commands locally after downloading the archive/workspace:

```bash
# 1. Verify archive integrity
sha256sum -c recovery/CUYA_DAILY_EXPORT.tar.gz.sha256

# 2. Extract to a clean staging directory (do not overwrite an active repo blindly)
mkdir -p /tmp/cuya-daily-recovery
tar -xzf recovery/CUYA_DAILY_ANDROID_SOURCE_EXPORT.tar.gz -C /tmp/cuya-daily-recovery

# 3. Inspect executable permission on gradlew and hidden files
ls -la /tmp/cuya-daily-recovery/android/gradlew /tmp/cuya-daily-recovery/.github/workflows/android-ci.yml
```

---

## 4. Safe GitHub Integration Playbook (Zero Overwrite / Zero Force-Push)

### Scenario A — Official GitHub Repository Already Exists (Recommended)
1. Clone the official repository cleanly:
   ```bash
   git clone <OFFICIAL_CUYA_DAILY_GITHUB_URL> cuya-daily-official
   cd cuya-daily-official
   git fetch --all --prune
   ```
2. Check existing remote structure & default branch (`main` or `master`):
   ```bash
   git branch -a
   git log -n 5 --oneline
   ```
3. Create an integration branch from the official base branch (never commit directly over `main` without diff review):
   ```bash
   git checkout -b sync/stage1-source-recovery
   ```
4. Preview differences before copying from `/tmp/cuya-daily-recovery` (if the official repo keeps Android under `android/`, sync `android/`, `.github/workflows/android-ci.yml`, `PROJECT_AI_GUIDE.md`, `PROJECT_CONTINUATION_STATE.md`):
   ```bash
   diff -ru --exclude=.git --exclude=node_modules --exclude=.gradle --exclude=build \
     ./android /tmp/cuya-daily-recovery/android | less
   ```
5. Apply non-destructively (never overwriting unrelated upstream files), review `git status` and `git diff`, run Android Studio / Gradle verification:
   ```bash
   cd android
   ./gradlew :app:dependencies --configuration debugRuntimeClasspath
   ./gradlew processDebugMainManifest
   ./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
   cd ..
   ```
6. Stage, commit (excluding any `*.tar.gz`), push the feature branch, and merge via Pull Request:
   ```bash
   git status
   git add android .github/workflows/android-ci.yml PROJECT_AI_GUIDE.md PROJECT_CONTINUATION_STATE.md
   git commit -m "chore(stage1): sync verified CUYA DAILY Android offline core (com.cuya.daily v1.0.0)"
   git push -u origin sync/stage1-source-recovery
   ```

### Scenario B — Owner Confirms No Official GitHub Repository Exists Yet
Only if you intentionally want a brand-new repository on GitHub:
1. Create an empty GitHub repository first (no auto-README/license mismatch).
2. In your extracted workspace root (after removing `recovery/*.tar.gz` or excluding `recovery/`):
   ```bash
   git init
   git branch -M main
   git add android .github/workflows/android-ci.yml .gitignore .env.example PROJECT_AI_GUIDE.md PROJECT_CONTINUATION_STATE.md
   git status
   git commit -m "chore(stage1): initial commit of CUYA DAILY Android offline core (com.cuya.daily v1.0.0)"
   git remote add origin <NEW_GITHUB_REPO_URL>
   git push -u origin main
   ```

---

## 5. Android Preview Branch Procedure (Only After GitHub Sync Passes)

**Gate Condition:** Do **NOT** create `android-preview` until Scenario A/B above is pushed to GitHub and verified.

Why `android-preview` works cleanly with `/android/`:
- Google AI Studio Android Preview requires Gradle at repository root (`settings.gradle.kts`, `build.gradle.kts`, `app/`), no `package.json`, no product flavors, and debug output at `app/build/outputs/apk/debug/app-debug.apk`.
- `android/` already satisfies single-flavor structure and produces `app/build/outputs/apk/debug/app-debug.apk`.

Once `main` on GitHub contains synced `/android/`:
```bash
# Split /android/ cleanly into a dedicated root-level Android Preview branch:
git subtree split --prefix=android -b android-preview
git push -u origin android-preview

# When pulling fixes from android-preview back into main/android later:
git checkout main
git subtree merge --prefix=android android-preview
```
