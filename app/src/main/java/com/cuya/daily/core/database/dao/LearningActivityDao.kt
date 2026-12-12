package com.cuya.daily.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.cuya.daily.core.database.entity.BookmarkEntity
import com.cuya.daily.core.database.entity.LearningHistoryEntity
import com.cuya.daily.core.database.entity.UserProgressEntity
import com.cuya.daily.core.model.LearningActivityType
import kotlinx.coroutines.flow.Flow

data class LearningHistoryRow(
    val id: Long,
    val lessonId: String,
    val lessonTitle: String,
    val activityType: LearningActivityType,
    val summaryLabel: String,
    val scoreValue: Int?,
    val createdAtEpochMs: Long
)

@Dao
interface LearningActivityDao {

    @Query("SELECT * FROM user_progress WHERE lesson_id = :lessonId LIMIT 1")
    fun observeProgressForLesson(lessonId: String): Flow<UserProgressEntity?>

    @Query("SELECT * FROM user_progress WHERE lesson_id = :lessonId LIMIT 1")
    suspend fun getProgressForLesson(lessonId: String): UserProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: UserProgressEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE lesson_id = :lessonId)")
    fun observeIsBookmarked(lessonId: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE lesson_id = :lessonId)")
    suspend fun isBookmarked(lessonId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE lesson_id = :lessonId")
    suspend fun deleteBookmark(lessonId: String)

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
            1 AS isBookmarked,
            up.best_quiz_score AS bestQuizScore,
            (
                SELECT COUNT(*)
                FROM quiz_questions q
                WHERE q.lesson_id = l.id AND q.language_code = :languageCode
            ) AS totalQuizQuestions,
            CASE WHEN up.selected_decision_option_id IS NOT NULL THEN 1 ELSE 0 END AS isDecisionLabCompleted
        FROM bookmarks b
        INNER JOIN lessons l ON l.id = b.lesson_id
        INNER JOIN lesson_localizations ll
            ON ll.lesson_id = l.id AND ll.language_code = :languageCode
        INNER JOIN category_localizations cl
            ON cl.category_id = l.category_id AND cl.language_code = :languageCode
        LEFT JOIN user_progress up ON up.lesson_id = l.id
        ORDER BY b.created_at_epoch_ms DESC
        """
    )
    fun observeBookmarkedLessons(languageCode: String): Flow<List<LessonSummaryRow>>

    @Insert
    suspend fun insertHistory(entry: LearningHistoryEntity)

    @Query(
        """
        SELECT
            h.id AS id,
            h.lesson_id AS lessonId,
            COALESCE(ll.title, h.lesson_id) AS lessonTitle,
            h.activity_type AS activityType,
            h.summary_label AS summaryLabel,
            h.score_value AS scoreValue,
            h.created_at_epoch_ms AS createdAtEpochMs
        FROM learning_history h
        LEFT JOIN lesson_localizations ll
            ON ll.lesson_id = h.lesson_id AND ll.language_code = :languageCode
        ORDER BY h.created_at_epoch_ms DESC
        LIMIT :limit
        """
    )
    fun observeRecentHistory(
        languageCode: String,
        limit: Int = 50
    ): Flow<List<LearningHistoryRow>>

    @Query("SELECT created_at_epoch_ms FROM learning_history ORDER BY created_at_epoch_ms DESC")
    fun observeActivityTimestamps(): Flow<List<Long>>

    @Query("SELECT COUNT(*) FROM user_progress WHERE is_completed = 1")
    fun observeCompletedLessonCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM bookmarks")
    fun observeBookmarkCount(): Flow<Int>

    @Query("DELETE FROM user_progress")
    suspend fun clearAllProgress()

    @Query("DELETE FROM bookmarks")
    suspend fun clearAllBookmarks()

    @Query("DELETE FROM learning_history")
    suspend fun clearAllHistory()

    @Transaction
    suspend fun toggleBookmark(lessonId: String, nowEpochMs: Long): Boolean {
        return if (isBookmarked(lessonId)) {
            deleteBookmark(lessonId)
            false
        } else {
            insertBookmark(
                BookmarkEntity(
                    lessonId = lessonId,
                    createdAtEpochMs = nowEpochMs
                )
            )
            true
        }
    }

    @Transaction
    suspend fun recordLessonCompleted(
        lessonId: String,
        summaryLabel: String,
        nowEpochMs: Long
    ) {
        val existing = getProgressForLesson(lessonId)
        val updated = existing?.copy(
            isCompleted = true,
            studyCount = existing.studyCount + 1,
            lastStudiedAtEpochMs = nowEpochMs
        ) ?: UserProgressEntity(
            lessonId = lessonId,
            isCompleted = true,
            studyCount = 1,
            lastStudiedAtEpochMs = nowEpochMs
        )
        upsertProgress(updated)
        insertHistory(
            LearningHistoryEntity(
                lessonId = lessonId,
                activityType = LearningActivityType.LESSON_COMPLETED,
                summaryLabel = summaryLabel,
                createdAtEpochMs = nowEpochMs
            )
        )
    }

    @Transaction
    suspend fun recordQuizResult(
        lessonId: String,
        score: Int,
        totalQuestions: Int,
        summaryLabel: String,
        nowEpochMs: Long
    ) {
        val safeTotal = totalQuestions.coerceAtLeast(0)
        val safeScore = score.coerceIn(0, safeTotal)
        val existing = getProgressForLesson(lessonId)
        val bestScore = maxOf(existing?.bestQuizScore ?: 0, safeScore)
        val updated = existing?.copy(
            bestQuizScore = bestScore,
            totalQuizQuestions = safeTotal,
            studyCount = existing.studyCount + 1,
            lastStudiedAtEpochMs = nowEpochMs
        ) ?: UserProgressEntity(
            lessonId = lessonId,
            bestQuizScore = bestScore,
            totalQuizQuestions = safeTotal,
            studyCount = 1,
            lastStudiedAtEpochMs = nowEpochMs
        )
        upsertProgress(updated)
        insertHistory(
            LearningHistoryEntity(
                lessonId = lessonId,
                activityType = LearningActivityType.QUIZ_COMPLETED,
                summaryLabel = summaryLabel,
                scoreValue = safeScore,
                createdAtEpochMs = nowEpochMs
            )
        )
    }

    @Transaction
    suspend fun recordDecisionLabSelection(
        lessonId: String,
        selectedOptionId: String,
        summaryLabel: String,
        nowEpochMs: Long
    ) {
        val existing = getProgressForLesson(lessonId)
        val updated = existing?.copy(
            selectedDecisionOptionId = selectedOptionId,
            studyCount = existing.studyCount + 1,
            lastStudiedAtEpochMs = nowEpochMs
        ) ?: UserProgressEntity(
            lessonId = lessonId,
            selectedDecisionOptionId = selectedOptionId,
            studyCount = 1,
            lastStudiedAtEpochMs = nowEpochMs
        )
        upsertProgress(updated)
        insertHistory(
            LearningHistoryEntity(
                lessonId = lessonId,
                activityType = LearningActivityType.DECISION_LAB_COMPLETED,
                summaryLabel = summaryLabel,
                createdAtEpochMs = nowEpochMs
            )
        )
    }

    @Transaction
    suspend fun saveReflectionNote(
        lessonId: String,
        note: String,
        summaryLabel: String,
        nowEpochMs: Long
    ) {
        val trimmed = note.trim()
        val existing = getProgressForLesson(lessonId)
        val updated = existing?.copy(
            reflectionNote = trimmed,
            lastStudiedAtEpochMs = nowEpochMs
        ) ?: UserProgressEntity(
            lessonId = lessonId,
            reflectionNote = trimmed,
            lastStudiedAtEpochMs = nowEpochMs
        )
        upsertProgress(updated)
        if (trimmed.isNotEmpty()) {
            insertHistory(
                LearningHistoryEntity(
                    lessonId = lessonId,
                    activityType = LearningActivityType.REFLECTION_SAVED,
                    summaryLabel = summaryLabel,
                    createdAtEpochMs = nowEpochMs
                )
            )
        }
    }

    @Transaction
    suspend fun clearAllPrivateUserData() {
        clearAllHistory()
        clearAllBookmarks()
        clearAllProgress()
    }
}
