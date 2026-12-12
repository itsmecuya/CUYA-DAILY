package com.cuya.daily.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "user_progress",
    foreignKeys = [
        ForeignKey(
            entity = LessonEntity::class,
            parentColumns = ["id"],
            childColumns = ["lesson_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["is_completed"]),
        Index(value = ["last_studied_at_epoch_ms"])
    ]
)
data class UserProgressEntity(
    @PrimaryKey
    @ColumnInfo(name = "lesson_id")
    val lessonId: String,

    @ColumnInfo(name = "is_completed")
    val isCompleted: Boolean = false,

    @ColumnInfo(name = "best_quiz_score")
    val bestQuizScore: Int? = null,

    @ColumnInfo(name = "total_quiz_questions")
    val totalQuizQuestions: Int = 0,

    @ColumnInfo(name = "selected_decision_option_id")
    val selectedDecisionOptionId: String? = null,

    @ColumnInfo(name = "reflection_note")
    val reflectionNote: String? = null,

    @ColumnInfo(name = "study_count")
    val studyCount: Int = 0,

    @ColumnInfo(name = "last_studied_at_epoch_ms")
    val lastStudiedAtEpochMs: Long
)
