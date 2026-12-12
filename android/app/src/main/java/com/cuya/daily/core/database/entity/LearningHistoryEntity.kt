package com.cuya.daily.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.cuya.daily.core.model.LearningActivityType

@Entity(
    tableName = "learning_history",
    foreignKeys = [
        ForeignKey(
            entity = LessonEntity::class,
            parentColumns = ["id"],
            childColumns = ["lesson_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["lesson_id"]),
        Index(value = ["created_at_epoch_ms"])
    ]
)
data class LearningHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,

    @ColumnInfo(name = "lesson_id")
    val lessonId: String,

    @ColumnInfo(name = "activity_type")
    val activityType: LearningActivityType,

    @ColumnInfo(name = "summary_label")
    val summaryLabel: String,

    @ColumnInfo(name = "score_value")
    val scoreValue: Int? = null,

    @ColumnInfo(name = "created_at_epoch_ms")
    val createdAtEpochMs: Long
)
