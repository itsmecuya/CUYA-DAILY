package com.cuya.daily.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.cuya.daily.core.model.DecisionOption

@Entity(
    tableName = "decision_scenarios",
    foreignKeys = [
        ForeignKey(
            entity = LessonEntity::class,
            parentColumns = ["id"],
            childColumns = ["lesson_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["lesson_id", "language_code"], unique = true)
    ]
)
data class DecisionScenarioEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "lesson_id")
    val lessonId: String,

    @ColumnInfo(name = "language_code")
    val languageCode: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "context_prompt")
    val contextPrompt: String,

    @ColumnInfo(name = "reflection_question")
    val reflectionQuestion: String,

    @ColumnInfo(name = "options")
    val options: List<DecisionOption>
)
