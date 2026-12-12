package com.cuya.daily.core.database

import androidx.room.TypeConverter
import com.cuya.daily.core.model.ConceptSection
import com.cuya.daily.core.model.ContentOrigin
import com.cuya.daily.core.model.DecisionOption
import com.cuya.daily.core.model.LearningActivityType
import com.cuya.daily.core.model.LearningReference
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Safe Room TypeConverters using strict Kotlinx Serialization.
 * Malformed local data degrades safely to empty lists rather than crashing on 3 GB devices.
 */
class CuyaDailyConverters {

    @TypeConverter
    fun fromStringList(value: List<String>): String = sharedJson.encodeToString(value)

    @TypeConverter
    fun toStringList(raw: String): List<String> =
        runCatching { sharedJson.decodeFromString<List<String>>(raw) }.getOrDefault(emptyList())

    @TypeConverter
    fun fromConceptSections(value: List<ConceptSection>): String = sharedJson.encodeToString(value)

    @TypeConverter
    fun toConceptSections(raw: String): List<ConceptSection> =
        runCatching { sharedJson.decodeFromString<List<ConceptSection>>(raw) }.getOrDefault(emptyList())

    @TypeConverter
    fun fromReferences(value: List<LearningReference>): String = sharedJson.encodeToString(value)

    @TypeConverter
    fun toReferences(raw: String): List<LearningReference> =
        runCatching { sharedJson.decodeFromString<List<LearningReference>>(raw) }.getOrDefault(emptyList())

    @TypeConverter
    fun fromDecisionOptions(value: List<DecisionOption>): String = sharedJson.encodeToString(value)

    @TypeConverter
    fun toDecisionOptions(raw: String): List<DecisionOption> =
        runCatching { sharedJson.decodeFromString<List<DecisionOption>>(raw) }.getOrDefault(emptyList())

    @TypeConverter
    fun fromContentOrigin(value: ContentOrigin): String = value.name

    @TypeConverter
    fun toContentOrigin(raw: String): ContentOrigin =
        ContentOrigin.entries.firstOrNull { it.name == raw } ?: ContentOrigin.BUNDLED_OFFLINE

    @TypeConverter
    fun fromActivityType(value: LearningActivityType): String = value.name

    @TypeConverter
    fun toActivityType(raw: String): LearningActivityType =
        LearningActivityType.entries.firstOrNull { it.name == raw }
            ?: LearningActivityType.LESSON_STARTED

    companion object {
        private val sharedJson = Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        }
    }
}
