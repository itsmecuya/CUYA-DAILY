# CUYA DAILY — DATABASE, DATASTORE & MIGRATION SPECIFICATION

**Database Name:** `cuya_daily_offline.db`  
**Room Schema Version:** `1` (`exportSchema = true`)  
**Migration Policy:** Strict non-destructive migrations (`fallbackToDestructiveMigration()` is explicitly prohibited).

---

## 1. ROOM DATABASE SCHEMA (`version = 1`)

`CuyaDailyDatabase` contains **9 tables**: 6 read-mostly bilingual catalog tables and 3 private user-data tables.

### A. Catalog Tables (Seeded & Updatable Offline)

| Table Name | Entity Class | Primary Key | Foreign Keys & Indexes |
| :--- | :--- | :--- | :--- |
| `categories` | `CategoryEntity` | `id` | Index on `sort_order` |
| `category_localizations` | `CategoryLocalizationEntity` | `(category_id, language_code)` | FK → `categories(id)` `ON DELETE CASCADE`; index on `language_code` |
| `lessons` | `LessonEntity` | `id` | FK → `categories(id)` `ON DELETE RESTRICT`; index on `(category_id, order_index)` |
| `lesson_localizations` | `LessonLocalizationEntity` | `(lesson_id, language_code)` | FK → `lessons(id)` `ON DELETE CASCADE`; indexes on `language_code`, `title` |
| `quiz_questions` | `QuizQuestionEntity` | `id` | FK → `lessons(id)` `ON DELETE CASCADE`; index on `(lesson_id, language_code, order_index)` |
| `decision_scenarios` | `DecisionScenarioEntity` | `id` | FK → `lessons(id)` `ON DELETE CASCADE`; unique index on `(lesson_id, language_code)` |

**Why `@Upsert` Instead of `OnConflictStrategy.REPLACE`:**  
SQLite implements `INSERT OR REPLACE` by deleting the conflicting row first before inserting the new row. Because `user_progress`, `bookmarks`, and `learning_history` hold `FOREIGN KEY(lesson_id) REFERENCES lessons(id) ON DELETE CASCADE`, using `REPLACE` on `lessons` or `categories` during an idempotent seed refresh would silently wipe user progress! Therefore, `CatalogDao` strictly uses Room `@Upsert` across all 6 catalog tables inside a single `@Transaction replaceCoreContentBundle(...)`.

### B. Private User-Data Tables

| Table Name | Entity Class | Primary Key | Purpose & Foreign Keys |
| :--- | :--- | :--- | :--- |
| `user_progress` | `UserProgressEntity` | `lesson_id` | Stores `is_completed`, `best_quiz_score`, `total_quiz_questions`, `selected_decision_option_id`, `reflection_note`, `study_count`, `last_studied_at_epoch_ms`. FK → `lessons(id)` `ON DELETE CASCADE`. |
| `bookmarks` | `BookmarkEntity` | `lesson_id` | Stores `created_at_epoch_ms`. FK → `lessons(id)` `ON DELETE CASCADE`; index on `created_at_epoch_ms`. |
| `learning_history` | `LearningHistoryEntity` | `id` (autoGenerate) | Stores activity feed (`lesson_id`, `activity_type`, `summary_label`, `score_value`, `created_at_epoch_ms`). FK → `lessons(id)` `ON DELETE CASCADE`; index on `lesson_id`, `created_at_epoch_ms`. |

---

## 2. TYPE CONVERTERS & RESILIENT SERIALIZATION

`CuyaDailyConverters` uses strict `kotlinx.serialization.json.Json` (`ignoreUnknownKeys = true`, `encodeDefaults = true`) for:
- `List<String>` (`quiz_questions.options`, `lesson_localizations.key_takeaways`)
- `List<ConceptSection>` (`lesson_localizations.concept_sections`)
- `List<LearningReference>` (`lesson_localizations.references`)
- `List<DecisionOption>` (`decision_scenarios.options`)
- `ContentOrigin` & `LearningActivityType` enum conversions (stored by `.name`, safely falling back to `ContentOrigin.BUNDLED_OFFLINE` / `LearningActivityType.LESSON_STARTED` if unknown).

All JSON `decodeFromString` converters use `runCatching { ... }.getOrDefault(emptyList())` so malformed local rows degrade gracefully instead of throwing uncaught exceptions on low-memory devices.

---

## 3. QUERY DESIGN & SECURITY

- **SQL `LIKE` Injection / Wildcard Escaping (`SearchQuerySanitizer`):**
  - User search terms pass through `SearchQuerySanitizer.escapeForLike(query)`, which trims input and escapes `\`, `%`, and `_` with `\`.
  - `CatalogDao.searchLessonsOffline` applies `LIKE '%' || :escapedQuery || '%' ESCAPE '\'`, guaranteeing literal search matching without wildcard abuse.
- **Full-History Decision Lab Accuracy (`isDecisionLabCompleted`):**
  - `CatalogDao.observeLessonsByCategory`, `CatalogDao.searchLessonsOffline`, and `LearningActivityDao.observeBookmarkedLessons` project:
    ```sql
    CASE WHEN up.selected_decision_option_id IS NOT NULL THEN 1 ELSE 0 END AS isDecisionLabCompleted
    ```
  - This guarantees accurate completion state on `ChallengeScreen` regardless of how many rows exist in `learning_history`, without adding schema tables or columns to Room `version = 1`.
- **Atomic Private Data Wipe (`LearningActivityDao.clearAllPrivateUserData()`):**
  - Clears `learning_history`, `bookmarks`, and `user_progress` inside a single `@Transaction`, preserving the seeded bilingual learning catalog (`categories`, `lessons`, quizzes, and Decision Labs).

---

## 4. SEEDING PIPELINE (`OfflineContentSeeder`)

1. Protected by a `kotlinx.coroutines.sync.Mutex` so rapid launches or parallel collectors never trigger concurrent re-seeding.
2. Checks `countLessonsInPack("core_v1")` and `getMinContentVersionInPack("core_v1")`:
   - If `existingCount >= bundle.lessons.size` and `existingMinVersion >= bundle.contentVersion`, exits early with `SeedResult.AlreadyUpToDate`.
   - Otherwise validates every invariant via `SeedIntegrityValidator.validate(bundle)` (ID uniqueness, ID/EN localization pairing for all categories, lessons, quizzes, and Decision Labs, quiz bounds `3..5`, valid `correctOptionIndex`, non-empty references) before committing via `@Upsert`.

---

## 5. JETPACK DATASTORE PREFERENCES (`cuya_daily_user_prefs`)

`UserPreferencesDataStore` catches `IOException` with `emptyPreferences()` fallback and stores:
- `theme_mode` (`LIGHT`, `DARK`, `SYSTEM`; default `SYSTEM`)
- `language_code` (`id`, `en`; default `id`)
- `reader_font_scale` (clamped `[0.85f .. 1.40f]`; default `1.0f`)
- `onboarding_completed` (Boolean; default `false`)
- `online_explorer_enabled` (Boolean; default `false` — Stage 2 placeholder)
- `ai_companion_enabled` (Boolean; default `false` — Stage 3 placeholder)

`resetPrivacyAndPreferences()` captures `onboarding_completed` before `prefs.clear()` and restores it if `true`, preventing onboarded users from being forced back to `OnboardingScreen` when resetting Settings.

---

## 6. FUTURE SCHEMA MIGRATION RULES (v1 → v2+)

When Stage 2 or later introduces schema changes:
1. Exported schemas (`app/schemas/com.cuya.daily.core.database.CuyaDailyDatabase/1.json`) generated by KSP (`exportSchema = true`) **must be committed to Git**.
2. Increment `@Database(version = 2)` only after adding an explicit `Migration(1, 2)` object to `DatabaseMigrations.ALL`.
3. Never call `fallbackToDestructiveMigration()` in production builds.
4. Test every migration path in `androidTest` using `MigrationTestHelper` with `Room` schema JSON fixtures.
