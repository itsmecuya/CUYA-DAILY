package com.cuya.daily.core.repository

import com.cuya.daily.core.database.dao.CatalogDao
import com.cuya.daily.core.database.dao.CategorySummaryRow
import com.cuya.daily.core.database.dao.DailyInsightRow
import com.cuya.daily.core.database.dao.LearningActivityDao
import com.cuya.daily.core.database.dao.LearningHistoryRow
import com.cuya.daily.core.database.dao.LessonSummaryRow
import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.model.CategorySummary
import com.cuya.daily.core.model.DailyInsightModel
import com.cuya.daily.core.model.DecisionScenarioModel
import com.cuya.daily.core.model.LearningHistoryItem
import com.cuya.daily.core.model.LessonDetailModel
import com.cuya.daily.core.model.LessonSummary
import com.cuya.daily.core.model.QuizQuestionModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Offline-first learning repository backed by Room as the Single Source of Truth.
 * Zero network, login, or paid service dependencies are permitted in Phase 1.
 */
interface OfflineLearningRepository {
    fun observeCategorySummaries(language: AppLanguage): Flow<List<CategorySummary>>
    fun observeLessonsByCategory(categoryId: String, language: AppLanguage): Flow<List<LessonSummary>>
    fun searchLessonsOffline(query: String, language: AppLanguage): Flow<List<LessonSummary>>
    fun observeLessonDetail(lessonId: String, language: AppLanguage): Flow<LessonDetailModel?>
    fun observeBookmarkedLessons(language: AppLanguage): Flow<List<LessonSummary>>
    fun observeRecentHistory(language: AppLanguage, limit: Int = 50): Flow<List<LearningHistoryItem>>
    fun observeCompletedLessonCount(): Flow<Int>
    fun observeBookmarkCount(): Flow<Int>
    fun observeActivityTimestamps(): Flow<List<Long>> = flowOf(emptyList())
    fun observeDailyInsights(language: AppLanguage): Flow<List<DailyInsightModel>> = flowOf(emptyList())

    suspend fun toggleBookmark(lessonId: String): Boolean
    suspend fun markLessonCompleted(lessonId: String, summaryLabel: String)
    suspend fun submitQuizResult(
        lessonId: String,
        score: Int,
        totalQuestions: Int,
        summaryLabel: String
    )
    suspend fun submitDecisionChoice(
        lessonId: String,
        selectedOptionId: String,
        summaryLabel: String
    )
    suspend fun saveReflectionNote(
        lessonId: String,
        note: String,
        summaryLabel: String
    )
    suspend fun clearAllPrivateData()
}

class RoomOfflineLearningRepository(
    private val catalogDao: CatalogDao,
    private val activityDao: LearningActivityDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val clock: () -> Long = { System.currentTimeMillis() }
) : OfflineLearningRepository {

    override fun observeCategorySummaries(language: AppLanguage): Flow<List<CategorySummary>> =
        catalogDao.observeCategorySummaries(language.code)
            .map { rows -> rows.map(CategorySummaryRow::toDomain) }
            .flowOn(ioDispatcher)

    override fun observeLessonsByCategory(
        categoryId: String,
        language: AppLanguage
    ): Flow<List<LessonSummary>> =
        catalogDao.observeLessonsByCategory(categoryId, language.code)
            .map { rows -> rows.map(LessonSummaryRow::toDomain) }
            .flowOn(ioDispatcher)

    override fun searchLessonsOffline(
        query: String,
        language: AppLanguage
    ): Flow<List<LessonSummary>> {
        val escaped = SearchQuerySanitizer.escapeForLike(query)
        return catalogDao.searchLessonsOffline(escaped, language.code)
            .map { rows -> rows.map(LessonSummaryRow::toDomain) }
            .flowOn(ioDispatcher)
    }

    override fun observeLessonDetail(
        lessonId: String,
        language: AppLanguage
    ): Flow<LessonDetailModel?> {
        val metaFlow = catalogDao.observeLessonMeta(lessonId)
        val localizationFlow = catalogDao.observeLessonLocalization(lessonId, language.code)
        val quizzesFlow = catalogDao.observeQuizQuestions(lessonId, language.code)
        val decisionFlow = catalogDao.observeDecisionScenario(lessonId, language.code)
        val progressFlow = activityDao.observeProgressForLesson(lessonId)
        val bookmarkFlow = activityDao.observeIsBookmarked(lessonId)

        return combine(
            metaFlow,
            localizationFlow,
            quizzesFlow,
            decisionFlow,
            progressFlow,
            bookmarkFlow
        ) { flows ->
            val meta = flows[0] as com.cuya.daily.core.database.entity.LessonEntity?
            val loc = flows[1] as com.cuya.daily.core.database.entity.LessonLocalizationEntity?
            @Suppress("UNCHECKED_CAST")
            val quizzes = flows[2] as List<com.cuya.daily.core.database.entity.QuizQuestionEntity>
            val scenario = flows[3] as com.cuya.daily.core.database.entity.DecisionScenarioEntity?
            val progress = flows[4] as com.cuya.daily.core.database.entity.UserProgressEntity?
            val isBookmarked = flows[5] as Boolean

            if (meta == null || loc == null) {
                null
            } else {
                LessonDetailModel(
                    id = meta.id,
                    categoryId = meta.categoryId,
                    language = language,
                    title = loc.title,
                    summaryIntro = loc.summaryIntro,
                    estimatedMinutes = meta.estimatedMinutes,
                    conceptSections = loc.conceptSections,
                    keyTakeaways = loc.keyTakeaways,
                    references = loc.references,
                    reflectionPrompt = loc.reflectionPrompt,
                    quizQuestions = quizzes.map { q ->
                        QuizQuestionModel(
                            id = q.id,
                            orderIndex = q.orderIndex,
                            questionText = q.questionText,
                            options = q.options,
                            correctOptionIndex = q.correctOptionIndex,
                            explanationText = q.explanationText
                        )
                    },
                    decisionScenario = scenario?.let { d ->
                        DecisionScenarioModel(
                            id = d.id,
                            title = d.title,
                            contextPrompt = d.contextPrompt,
                            reflectionQuestion = d.reflectionQuestion,
                            options = d.options
                        )
                    },
                    isCompleted = progress?.isCompleted ?: false,
                    isBookmarked = isBookmarked,
                    bestQuizScore = progress?.bestQuizScore,
                    selectedDecisionOptionId = progress?.selectedDecisionOptionId,
                    reflectionNote = progress?.reflectionNote
                )
            }
        }.flowOn(ioDispatcher)
    }

    override fun observeBookmarkedLessons(language: AppLanguage): Flow<List<LessonSummary>> =
        activityDao.observeBookmarkedLessons(language.code)
            .map { rows -> rows.map(LessonSummaryRow::toDomain) }
            .flowOn(ioDispatcher)

    override fun observeRecentHistory(
        language: AppLanguage,
        limit: Int
    ): Flow<List<LearningHistoryItem>> =
        activityDao.observeRecentHistory(language.code, limit.coerceIn(1, 200))
            .map { rows -> rows.map(LearningHistoryRow::toDomain) }
            .flowOn(ioDispatcher)

    override fun observeCompletedLessonCount(): Flow<Int> =
        activityDao.observeCompletedLessonCount().flowOn(ioDispatcher)

    override fun observeBookmarkCount(): Flow<Int> =
        activityDao.observeBookmarkCount().flowOn(ioDispatcher)

    override fun observeActivityTimestamps(): Flow<List<Long>> =
        activityDao.observeActivityTimestamps().flowOn(ioDispatcher)

    override fun observeDailyInsights(language: AppLanguage): Flow<List<DailyInsightModel>> =
        catalogDao.observeDailyInsights(language.code)
            .map { rows -> rows.mapNotNull(DailyInsightRow::toDailyInsightOrNull) }
            .flowOn(ioDispatcher)

    override suspend fun toggleBookmark(lessonId: String): Boolean = withContext(ioDispatcher) {
        activityDao.toggleBookmark(lessonId, clock())
    }

    override suspend fun markLessonCompleted(lessonId: String, summaryLabel: String) {
        withContext(ioDispatcher) {
            activityDao.recordLessonCompleted(
                lessonId = lessonId,
                summaryLabel = summaryLabel,
                nowEpochMs = clock()
            )
        }
    }

    override suspend fun submitQuizResult(
        lessonId: String,
        score: Int,
        totalQuestions: Int,
        summaryLabel: String
    ) {
        withContext(ioDispatcher) {
            activityDao.recordQuizResult(
                lessonId = lessonId,
                score = score,
                totalQuestions = totalQuestions,
                summaryLabel = summaryLabel,
                nowEpochMs = clock()
            )
        }
    }

    override suspend fun submitDecisionChoice(
        lessonId: String,
        selectedOptionId: String,
        summaryLabel: String
    ) {
        withContext(ioDispatcher) {
            activityDao.recordDecisionLabSelection(
                lessonId = lessonId,
                selectedOptionId = selectedOptionId,
                summaryLabel = summaryLabel,
                nowEpochMs = clock()
            )
        }
    }

    override suspend fun saveReflectionNote(
        lessonId: String,
        note: String,
        summaryLabel: String
    ) {
        withContext(ioDispatcher) {
            activityDao.saveReflectionNote(
                lessonId = lessonId,
                note = note,
                summaryLabel = summaryLabel,
                nowEpochMs = clock()
            )
        }
    }

    override suspend fun clearAllPrivateData() {
        withContext(ioDispatcher) {
            activityDao.clearAllPrivateUserData()
        }
    }
}

private fun CategorySummaryRow.toDomain(): CategorySummary = CategorySummary(
    id = id,
    sortOrder = sortOrder,
    iconKey = iconKey,
    accentHex = accentHex,
    title = title,
    subtitle = subtitle,
    totalLessons = totalLessons,
    completedLessons = completedLessons
)

private fun LessonSummaryRow.toDomain(): LessonSummary = LessonSummary(
    id = id,
    categoryId = categoryId,
    categoryTitle = categoryTitle,
    title = title,
    summaryIntro = summaryIntro,
    estimatedMinutes = estimatedMinutes,
    isCompleted = isCompleted,
    isBookmarked = isBookmarked,
    bestQuizScore = bestQuizScore,
    totalQuizQuestions = totalQuizQuestions,
    isDecisionLabCompleted = isDecisionLabCompleted
)

private fun LearningHistoryRow.toDomain(): LearningHistoryItem = LearningHistoryItem(
    id = id,
    lessonId = lessonId,
    lessonTitle = lessonTitle,
    activityType = activityType,
    summaryLabel = summaryLabel,
    scoreValue = scoreValue,
    createdAtEpochMs = createdAtEpochMs
)

private fun DailyInsightRow.toDailyInsightOrNull(): DailyInsightModel? {
    val firstTakeaway = keyTakeaways.firstOrNull { it.isNotBlank() }
        ?: conceptSections.firstOrNull()?.body
        ?: return null
    val tip = conceptSections.firstNotNullOfOrNull { it.practicalExample?.takeIf(String::isNotBlank) }
    return DailyInsightModel(
        lessonId = lessonId,
        categoryId = categoryId,
        categoryTitle = categoryTitle,
        lessonTitle = lessonTitle,
        insightText = firstTakeaway,
        practicalTip = tip
    )
}
