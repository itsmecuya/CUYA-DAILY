package com.cuya.daily.core.model

import kotlinx.serialization.Serializable

/**
 * Supported UI and learning content languages for Phase 1.
 * Kept strict to ISO-639-1 codes so localizations never mix arbitrarily.
 */
@Serializable
enum class AppLanguage(val code: String, val displayName: String) {
    INDONESIAN(code = "id", displayName = "Bahasa Indonesia"),
    ENGLISH(code = "en", displayName = "English");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: INDONESIAN
    }
}

@Serializable
enum class ThemeMode {
    LIGHT,
    DARK,
    SYSTEM;

    companion object {
        fun fromName(value: String?): ThemeMode =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: SYSTEM
    }
}

/**
 * Six initial learning categories defined in Blueprint v0.3.
 */
@Serializable
enum class LearningCategoryId(val slug: String, val sortOrder: Int) {
    DIGITAL_INTELLIGENCE(slug = "digital_intelligence", sortOrder = 1),
    THINKING_DECISION_MAKING(slug = "thinking_decision_making", sortOrder = 2),
    LIFE_PERSONAL_DEVELOPMENT(slug = "life_personal_development", sortOrder = 3),
    MONEY_ENTREPRENEURSHIP(slug = "money_entrepreneurship", sortOrder = 4),
    SCIENCE_TECHNOLOGY(slug = "science_technology", sortOrder = 5),
    WORLD_CIVICS_ENVIRONMENT(slug = "world_civics_environment", sortOrder = 6);

    companion object {
        fun fromSlug(slug: String?): LearningCategoryId? =
            entries.firstOrNull { it.slug.equals(slug, ignoreCase = true) }
    }
}

@Serializable
enum class ContentOrigin {
    BUNDLED_OFFLINE,
    DOWNLOADED_PACK
}

@Serializable
enum class LearningActivityType {
    LESSON_STARTED,
    LESSON_COMPLETED,
    QUIZ_COMPLETED,
    DECISION_LAB_COMPLETED,
    REFLECTION_SAVED
}
