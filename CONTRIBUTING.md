# Contributing to CUYA DAILY

Thank you for contributing to **CUYA DAILY** (*Professional by Design. Useful by Purpose. Comfortable by Nature.*).

## Non-Negotiable Engineering Rules

1. **Android Native Only:** Keep UI in Kotlin + Jetpack Compose + Material 3 inside `/android/`. Do not replace core screens with WebViews or hybrid wrappers.
2. **Rp0 & Privacy First:**
   - Do not add paid SDKs, ads, paywalls, analytics trackers, or hardcoded secrets.
   - Stage 1 Offline Core must remain fully functional without `INTERNET` permission or mandatory login.
3. **API 23–37 Compatibility (`minSdk = 23`):**
   - Never bump `navigation-compose`, `datastore-preferences`, `core-ktx`, or `compose-bom` to versions that enforce `minSdk > 23` without verifying every transitive dependency.
   - Avoid `@RequiresApi` calls without safe fallbacks down to Android 6.0 (API 23).
4. **3 GB RAM Budget:**
   - Use `SharingStarted.WhileSubscribed(5_000)` for UI `StateFlow`s.
   - Keep `CuyaDailyAppContainer` dependencies lazy on `applicationContext`.
   - Use keyed `LazyColumn` / `LazyRow` lists and avoid unnecessary heavy bitmaps.
5. **Bilingual Parity (`id` & `en`):**
   - Every UI string added to `AppStrings` must exist in both `IndonesianAppStrings` and `EnglishAppStrings`.
   - Every lesson added to seed packs must include full `id` and `en` localizations, 3–5 quiz questions with explanations, 1 non-absolutist 1-step Decision Lab, reflection prompt, and attributed open/academic references.
6. **Room Schema Discipline:**
   - Never use `OnConflictStrategy.REPLACE` on `categories` or `lessons` (it triggers `ON DELETE CASCADE` on user progress and bookmarks). Always use `@Upsert`.
   - Increment `CuyaDailyDatabase` version and add explicit `Migration` objects in `DatabaseMigrations.kt` whenever table columns or indices change.
7. **Honest Verification Reporting:**
   - Distinguish clearly between static inspection, Gradle compilation, JVM unit tests, instrumented Room tests, and physical/emulator device runs.

## Pre-PR Verification Checklist

```bash
cd android
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
./gradlew :app:assembleDebug
```
