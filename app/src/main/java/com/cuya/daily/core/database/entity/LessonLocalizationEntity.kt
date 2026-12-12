package com.cuya.daily.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import com.cuya.daily.core.model.ConceptSection
import com.cuya.daily.core.model.LearningReference

@Entity(
    tableName = "lesson_localizations",
    primaryKeys = ["lesson_id", "language_code"],
    foreignKeys = [
        ForeignKey(
            entity = LessonEntity::class,
            parentColumns = ["id"],
            childColumns = ["lesson_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["language_code"]),
        Index(value = ["title"])
    ]
)
data class LessonLocalizationEntity(
    @ColumnInfo(name = "lesson_id")
    val lessonId: String,

    @ColumnInfo(name = "language_code")
    val languageCode: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "summary_intro")
    val summaryIntro: String,

    @ColumnInfo(name = "concept_sections")
    val conceptSections: List<ConceptSection>,

    @ColumnInfo(name = "key_takeaways")
    val keyTakeaways: List<String>,

    @ColumnInfo(name = "references")
    val references: List<LearningReference>,

    @ColumnInfo(name = "reflection_prompt")
    val reflectionPrompt: String
)
