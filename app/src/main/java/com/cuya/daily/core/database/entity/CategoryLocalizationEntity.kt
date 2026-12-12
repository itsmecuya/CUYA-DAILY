package com.cuya.daily.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "category_localizations",
    primaryKeys = ["category_id", "language_code"],
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["category_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["language_code"])
    ]
)
data class CategoryLocalizationEntity(
    @ColumnInfo(name = "category_id")
    val categoryId: String,

    @ColumnInfo(name = "language_code")
    val languageCode: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "subtitle")
    val subtitle: String
)
