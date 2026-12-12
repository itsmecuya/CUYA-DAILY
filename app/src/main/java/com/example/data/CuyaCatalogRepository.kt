package com.example.data

import android.content.Context
import com.example.model.AppLanguage
import com.example.model.CategoryMeta
import com.example.model.GrowthCatalogBundle
import com.example.model.LessonRecord
import com.example.model.MicroExperimentSpec
import com.example.model.ThinkExerciseSpec
import com.example.model.TopicComparisonSpec
import com.example.model.VisualDiscoveryHighlight
import kotlinx.serialization.json.Json

class CuyaCatalogRepository(context: Context) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    val categories: List<CategoryMeta> by lazy {
        runCatching {
            val raw = context.assets.open("lessons/categories.json").bufferedReader().use { it.readText() }
            json.decodeFromString<List<CategoryMeta>>(raw)
        }.getOrDefault(emptyList())
    }

    val lessons: List<LessonRecord> by lazy {
        runCatching {
            val raw = context.assets.open("lessons/lessons.json").bufferedReader().use { it.readText() }
            json.decodeFromString<List<LessonRecord>>(raw)
        }.getOrDefault(emptyList())
    }

    val growthCatalog: GrowthCatalogBundle by lazy {
        runCatching {
            val raw = context.assets.open("lessons/growth_catalog.json").bufferedReader().use { it.readText() }
            json.decodeFromString<GrowthCatalogBundle>(raw)
        }.getOrDefault(GrowthCatalogBundle())
    }

    private val categoriesById: Map<String, CategoryMeta> by lazy {
        categories.associateBy { it.id }
    }

    private val lessonsById: Map<String, LessonRecord> by lazy {
        lessons.associateBy { it.id }
    }

    fun preloadAll() {
        categoriesById
        lessonsById
        growthCatalog
    }

    fun getCategoryMeta(categoryId: String): CategoryMeta? =
        categoriesById[categoryId]

    fun getLessonRecord(lessonId: String): LessonRecord? =
        lessonsById[lessonId]

    fun comparisonForLesson(lessonId: String, language: AppLanguage): TopicComparisonSpec? =
        growthCatalog.comparisons[language.code]?.get(lessonId)

    fun microExperiments(language: AppLanguage): List<MicroExperimentSpec> =
        growthCatalog.microExperiments[language.code].orEmpty()

    fun microExperimentForLesson(lessonId: String, language: AppLanguage): MicroExperimentSpec? =
        microExperiments(language).find { it.lessonId == lessonId }

    fun thinkExercises(language: AppLanguage): List<ThinkExerciseSpec> =
        growthCatalog.thinkExercises[language.code].orEmpty()

    fun thinkExerciseForLesson(lessonId: String, language: AppLanguage): ThinkExerciseSpec? =
        thinkExercises(language).find { it.lessonId == lessonId }

    fun visualDiscoveries(language: AppLanguage): List<VisualDiscoveryHighlight> =
        growthCatalog.visualDiscoveries[language.code].orEmpty()

    fun visualDiscoveryForLesson(lessonId: String, language: AppLanguage): VisualDiscoveryHighlight? =
        visualDiscoveries(language).find { it.lessonId == lessonId }
}
