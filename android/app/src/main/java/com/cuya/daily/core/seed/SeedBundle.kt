package com.cuya.daily.core.seed

import com.cuya.daily.core.database.entity.CategoryEntity
import com.cuya.daily.core.database.entity.CategoryLocalizationEntity
import com.cuya.daily.core.database.entity.DecisionScenarioEntity
import com.cuya.daily.core.database.entity.LessonEntity
import com.cuya.daily.core.database.entity.LessonLocalizationEntity
import com.cuya.daily.core.database.entity.QuizQuestionEntity
import com.cuya.daily.core.model.LearningCategoryId

data class SeedBundle(
    val packId: String,
    val contentVersion: Int,
    val categories: List<CategoryEntity>,
    val categoryLocalizations: List<CategoryLocalizationEntity>,
    val lessons: List<LessonEntity>,
    val lessonLocalizations: List<LessonLocalizationEntity>,
    val quizQuestions: List<QuizQuestionEntity>,
    val decisionScenarios: List<DecisionScenarioEntity>
)

data class CategoryPackSlice(
    val lessons: List<LessonEntity>,
    val lessonLocalizations: List<LessonLocalizationEntity>,
    val quizQuestions: List<QuizQuestionEntity>,
    val decisionScenarios: List<DecisionScenarioEntity>
)

internal object CoreCategoriesCatalog {

    const val CORE_PACK_ID = "cuya_core_v1"
    const val CORE_CONTENT_VERSION = 1
    const val SEED_UPDATED_EPOCH_MS = 1765526400000L // 2025-12-12T08:00:00Z

    val categories: List<CategoryEntity> = listOf(
        CategoryEntity(
            id = LearningCategoryId.DIGITAL_INTELLIGENCE.slug,
            sortOrder = 1,
            iconKey = "shield_search",
            accentHex = "#0284C7"
        ),
        CategoryEntity(
            id = LearningCategoryId.THINKING_DECISION_MAKING.slug,
            sortOrder = 2,
            iconKey = "psychology",
            accentHex = "#005B96"
        ),
        CategoryEntity(
            id = LearningCategoryId.LIFE_PERSONAL_DEVELOPMENT.slug,
            sortOrder = 3,
            iconKey = "self_improvement",
            accentHex = "#0E7490"
        ),
        CategoryEntity(
            id = LearningCategoryId.MONEY_ENTREPRENEURSHIP.slug,
            sortOrder = 4,
            iconKey = "account_balance_wallet",
            accentHex = "#0369A1"
        ),
        CategoryEntity(
            id = LearningCategoryId.SCIENCE_TECHNOLOGY.slug,
            sortOrder = 5,
            iconKey = "science",
            accentHex = "#1D4ED8"
        ),
        CategoryEntity(
            id = LearningCategoryId.WORLD_CIVICS_ENVIRONMENT.slug,
            sortOrder = 6,
            iconKey = "public",
            accentHex = "#0F766E"
        )
    )

    val categoryLocalizations: List<CategoryLocalizationEntity> = listOf(
        // 1. Digital Intelligence
        CategoryLocalizationEntity(
            categoryId = LearningCategoryId.DIGITAL_INTELLIGENCE.slug,
            languageCode = "id",
            title = "Kecerdasan Digital",
            subtitle = "Verifikasi informasi, privasi data, dan keamanan digital sehari-hari."
        ),
        CategoryLocalizationEntity(
            categoryId = LearningCategoryId.DIGITAL_INTELLIGENCE.slug,
            languageCode = "en",
            title = "Digital Intelligence",
            subtitle = "Information verification, data privacy, and everyday digital security."
        ),
        // 2. Thinking & Decision Making
        CategoryLocalizationEntity(
            categoryId = LearningCategoryId.THINKING_DECISION_MAKING.slug,
            languageCode = "id",
            title = "Berpikir & Pengambilan Keputusan",
            subtitle = "Model mental, penalaran logis, dan kesadaran terhadap bias kognitif."
        ),
        CategoryLocalizationEntity(
            categoryId = LearningCategoryId.THINKING_DECISION_MAKING.slug,
            languageCode = "en",
            title = "Thinking & Decision Making",
            subtitle = "Mental models, structured reasoning, and awareness of cognitive biases."
        ),
        // 3. Life & Personal Development
        CategoryLocalizationEntity(
            categoryId = LearningCategoryId.LIFE_PERSONAL_DEVELOPMENT.slug,
            languageCode = "id",
            title = "Kehidupan & Pengembangan Diri",
            subtitle = "Arsitektur kebiasaan, fokus, dan ketahanan energi mental jangka panjang."
        ),
        CategoryLocalizationEntity(
            categoryId = LearningCategoryId.LIFE_PERSONAL_DEVELOPMENT.slug,
            languageCode = "en",
            title = "Life & Personal Development",
            subtitle = "Habit architecture, deliberate focus, and sustainable mental energy."
        ),
        // 4. Money & Entrepreneurship
        CategoryLocalizationEntity(
            categoryId = LearningCategoryId.MONEY_ENTREPRENEURSHIP.slug,
            languageCode = "id",
            title = "Keuangan & Kewirausahaan",
            subtitle = "Arus kas pribadi, biaya peluang, dan validasi masalah usaha."
        ),
        CategoryLocalizationEntity(
            categoryId = LearningCategoryId.MONEY_ENTREPRENEURSHIP.slug,
            languageCode = "en",
            title = "Money & Entrepreneurship",
            subtitle = "Personal cash flow, opportunity cost, and customer problem validation."
        ),
        // 5. Science & Technology
        CategoryLocalizationEntity(
            categoryId = LearningCategoryId.SCIENCE_TECHNOLOGY.slug,
            languageCode = "id",
            title = "Sains & Teknologi",
            subtitle = "Literasi bukti ilmiah, kausalitas, dan pemahaman realistis tentang AI."
        ),
        CategoryLocalizationEntity(
            categoryId = LearningCategoryId.SCIENCE_TECHNOLOGY.slug,
            languageCode = "en",
            title = "Science & Technology",
            subtitle = "Scientific evidence literacy, causation, and realistic AI understanding."
        ),
        // 6. World, Civics & Environment
        CategoryLocalizationEntity(
            categoryId = LearningCategoryId.WORLD_CIVICS_ENVIRONMENT.slug,
            languageCode = "id",
            title = "Dunia, Kewargaan & Lingkungan",
            subtitle = "Tata kelola sumber daya bersama, kebijakan publik, dan dampak sistemik."
        ),
        CategoryLocalizationEntity(
            categoryId = LearningCategoryId.WORLD_CIVICS_ENVIRONMENT.slug,
            languageCode = "en",
            title = "World, Civics & Environment",
            subtitle = "Shared resource governance, public policy incentives, and systemic effects."
        )
    )
}
