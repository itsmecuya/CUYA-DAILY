package com.cuya.daily.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.cuya.daily.core.database.entity.CategoryEntity
import com.cuya.daily.core.database.entity.CategoryLocalizationEntity
import com.cuya.daily.core.database.entity.DecisionScenarioEntity
import com.cuya.daily.core.database.entity.LessonEntity
import com.cuya.daily.core.database.entity.LessonLocalizationEntity
import com.cuya.daily.core.database.entity.QuizQuestionEntity
import com.cuya.daily.core.model.ConceptSection
import kotlinx.coroutines.flow.Flow

data class CategorySummaryRow(
    val id: String,
    val sortOrder: Int,
    val iconKey: String,
    val accentHex: String,
    val title: String,
    val subtitle: String,
    val totalLessons: Int,
    val completedLessons: Int
)

data class LessonSummaryRow(
    val id: String,
    val categoryId: String,
    val categoryTitle: String,
    val title: String,
    val summaryIntro: String,
    val estimatedMinutes: Int,
    val isCompleted: Boolean,
    val isBookmarked: Boolean,
    val bestQuizScore: Int?,
    val totalQuizQuestions: Int,
    val isDecisionLabCompleted: Boolean
)

data class DailyInsightRow(
    val lessonId: String,
    val categoryId: String,
    val categoryTitle: String,
    val lessonTitle: String,
    val keyTakeaways: List<String>,
    val conceptSections: List<ConceptSection>
)

@Dao
interface CatalogDao {

    @Upsert
    suspend fun upsertCategories(categories: List<CategoryEntity>)

    @Upsert
    suspend fun upsertCategoryLocalizations(localizations: List<CategoryLocalizationEntity>)

    @Upsert
    suspend fun upsertLessons(lessons: List<LessonEntity>)

    @Upsert
    suspend fun upsertLessonLocalizations(localizations: List<LessonLocalizationEntity>)

    @Upsert
    suspend fun upsertQuizQuestions(questions: List<QuizQuestionEntity>)

    @Upsert
    suspend fun upsertDecisionScenarios(scenarios: List<DecisionScenarioEntity>)

    @Query("SELECT COUNT(*) FROM lessons WHERE source_pack_id = :packId")
    suspend fun countLessonsInPack(packId: String): Int

    @Query("SELECT COALESCE(MIN(content_version), 0) FROM lessons WHERE source_pack_id = :packId")
    suspend fun getMinContentVersionInPack(packId: String): Int

    @Query(
        """
        SELECT
            c.id AS id,
            c.sort_order AS sortOrder,
            c.icon_key AS iconKey,
            c.accent_hex AS accentHex,
            cl.title AS title,
            cl.subtitle AS subtitle,
            COUNT(l.id) AS totalLessons,
            SUM(CASE WHEN COALESCE(up.is_completed, 0) = 1 THEN 1 ELSE 0 END) AS completedLessons
        FROM categories c
        INNER JOIN category_localizations cl
            ON cl.category_id = c.id AND cl.language_code = :languageCode
        LEFT JOIN lessons l
            ON l.category_id = c.id
        LEFT JOIN user_progress up
            ON up.lesson_id = l.id
        GROUP BY c.id, c.sort_order, c.icon_key, c.accent_hex, cl.title, cl.subtitle
        ORDER BY c.sort_order ASC
        """
    )
    fun observeCategorySummaries(languageCode: String): Flow<List<CategorySummaryRow>>

    @Query(
        """
        SELECT
            l.id AS id,
            l.category_id AS categoryId,
            cl.title AS categoryTitle,
            ll.title AS title,
            ll.summary_intro AS summaryIntro,
            l.estimated_minutes AS estimatedMinutes,
            COALESCE(up.is_completed, 0) AS isCompleted,
            CASE WHEN b.lesson_id IS NOT NULL THEN 1 ELSE 0 END AS isBookmarked,
            up.best_quiz_score AS bestQuizScore,
            (
                SELECT COUNT(*)
                FROM quiz_questions q
                WHERE q.lesson_id = l.id AND q.language_code = :languageCode
            ) AS totalQuizQuestions,
            CASE WHEN up.selected_decision_option_id IS NOT NULL THEN 1 ELSE 0 END AS isDecisionLabCompleted
        FROM lessons l
        INNER JOIN lesson_localizations ll
            ON ll.lesson_id = l.id AND ll.language_code = :languageCode
        INNER JOIN category_localizations cl
            ON cl.category_id = l.category_id AND cl.language_code = :languageCode
        LEFT JOIN user_progress up
            ON up.lesson_id = l.id
        LEFT JOIN bookmarks b
            ON b.lesson_id = l.id
        WHERE l.category_id = :categoryId
        ORDER BY l.order_index ASC
        """
    )
    fun observeLessonsByCategory(
        categoryId: String,
        languageCode: String
    ): Flow<List<LessonSummaryRow>>

    @Query(
        """
        SELECT
            l.id AS id,
            l.category_id AS categoryId,
            cl.title AS categoryTitle,
            ll.title AS title,
            ll.summary_intro AS summaryIntro,
            l.estimated_minutes AS estimatedMinutes,
            COALESCE(up.is_completed, 0) AS isCompleted,
            CASE WHEN b.lesson_id IS NOT NULL THEN 1 ELSE 0 END AS isBookmarked,
            up.best_quiz_score AS bestQuizScore,
            (
                SELECT COUNT(*)
                FROM quiz_questions q
                WHERE q.lesson_id = l.id AND q.language_code = :languageCode
            ) AS totalQuizQuestions,
            CASE WHEN up.selected_decision_option_id IS NOT NULL THEN 1 ELSE 0 END AS isDecisionLabCompleted
        FROM lessons l
        INNER JOIN lesson_localizations ll
            ON ll.lesson_id = l.id AND ll.language_code = :languageCode
        INNER JOIN category_localizations cl
            ON cl.category_id = l.category_id AND cl.language_code = :languageCode
        LEFT JOIN user_progress up
            ON up.lesson_id = l.id
        LEFT JOIN bookmarks b
            ON b.lesson_id = l.id
        WHERE (
            :escapedQuery = ''
            OR ll.title LIKE '%' || :escapedQuery || '%' ESCAPE '\'
            OR ll.summary_intro LIKE '%' || :escapedQuery || '%' ESCAPE '\'
            OR cl.title LIKE '%' || :escapedQuery || '%' ESCAPE '\'
        )
        ORDER BY COALESCE(up.is_completed, 0) ASC, l.order_index ASC
        """
    )
    fun searchLessonsOffline(
        escapedQuery: String,
        languageCode: String
    ): Flow<List<LessonSummaryRow>>

    @Query("SELECT * FROM lessons WHERE id = :lessonId LIMIT 1")
    fun observeLessonMeta(lessonId: String): Flow<LessonEntity?>

    @Query(
        """
        SELECT * FROM lesson_localizations
        WHERE lesson_id = :lessonId AND language_code = :languageCode
        LIMIT 1
        """
    )
    fun observeLessonLocalization(
        lessonId: String,
        languageCode: String
    ): Flow<LessonLocalizationEntity?>

    @Query(
        """
        SELECT * FROM quiz_questions
        WHERE lesson_id = :lessonId AND language_code = :languageCode
        ORDER BY order_index ASC
        """
    )
    fun observeQuizQuestions(
        lessonId: String,
        languageCode: String
    ): Flow<List<QuizQuestionEntity>>

    @Query(
        """
        SELECT * FROM decision_scenarios
        WHERE lesson_id = :lessonId AND language_code = :languageCode
        LIMIT 1
        """
    )
    fun observeDecisionScenario(
        lessonId: String,
        languageCode: String
    ): Flow<DecisionScenarioEntity?>

    @Query(
        """
        SELECT
            l.id AS lessonId,
            l.category_id AS categoryId,
            cl.title AS categoryTitle,
            ll.title AS lessonTitle,
            ll.key_takeaways AS keyTakeaways,
            ll.concept_sections AS conceptSections
        FROM lessons l
        INNER JOIN lesson_localizations ll
            ON ll.lesson_id = l.id AND ll.language_code = :languageCode
        INNER JOIN category_localizations cl
            ON cl.category_id = l.category_id AND cl.language_code = :languageCode
        ORDER BY l.order_index ASC
        """
    )
    fun observeDailyInsights(languageCode: String): Flow<List<DailyInsightRow>>

    @Transaction
    suspend fun replaceCoreContentBundle(
        categories: List<CategoryEntity>,
        categoryLocalizations: List<CategoryLocalizationEntity>,
        lessons: List<LessonEntity>,
        lessonLocalizations: List<LessonLocalizationEntity>,
        quizQuestions: List<QuizQuestionEntity>,
        decisionScenarios: List<DecisionScenarioEntity>
    ) {
        upsertCategories(categories)
        upsertCategoryLocalizations(categoryLocalizations)
        upsertLessons(lessons)
        upsertLessonLocalizations(lessonLocalizations)
        upsertQuizQuestions(quizQuestions)
        upsertDecisionScenarios(decisionScenarios)
    }
}
