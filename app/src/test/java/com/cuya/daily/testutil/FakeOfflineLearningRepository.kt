package com.cuya.daily.testutil

import com.cuya.daily.core.database.entity.UserProgressEntity
import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.model.CategorySummary
import com.cuya.daily.core.model.DailyInsightModel
import com.cuya.daily.core.model.DecisionScenarioModel
import com.cuya.daily.core.model.LearningActivityType
import com.cuya.daily.core.model.LearningHistoryItem
import com.cuya.daily.core.model.LessonDetailModel
import com.cuya.daily.core.model.LessonSummary
import com.cuya.daily.core.model.QuizQuestionModel
import com.cuya.daily.core.repository.OfflineLearningRepository
import com.cuya.daily.core.seed.CoreSeedAssembler
import com.cuya.daily.core.seed.SeedBundle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicLong

class FakeOfflineLearningRepository(
    private val bundle: SeedBundle = CoreSeedAssembler.buildCoreBundle(),
    private val emptyCatalog: Boolean = false
) : OfflineLearningRepository {

    private val progressByLesson = MutableStateFlow<Map<String, UserProgressEntity>>(emptyMap())
    private val bookmarkedLessonIds = MutableStateFlow<Set<String>>(emptySet())
    private val historyItems = MutableStateFlow<List<LearningHistoryEntryInternal>>(emptyList())
    private val nextHistoryId = AtomicLong(1L)
    private val clockTick = AtomicLong(1_765_526_400_000L)

    var readError: Throwable? = null
    var writeError: Throwable? = null

    override fun observeCategorySummaries(language: AppLanguage): Flow<List<CategorySummary>> =
        progressByLesson.map { progress ->
            readError?.let { throw it }
            if (emptyCatalog) return@map emptyList()

            bundle.categories
                .sortedBy { it.sortOrder }
                .mapNotNull { category ->
                    val loc = bundle.categoryLocalizations.firstOrNull {
                        it.categoryId == category.id && it.languageCode == language.code
                    } ?: return@mapNotNull null

                    val catLessons = bundle.lessons.filter { it.categoryId == category.id }
                    val completed = catLessons.count { progress[it.id]?.isCompleted == true }

                    CategorySummary(
                        id = category.id,
                        sortOrder = category.sortOrder,
                        iconKey = category.iconKey,
                        accentHex = category.accentHex,
                        title = loc.title,
                        subtitle = loc.subtitle,
                        totalLessons = catLessons.size,
                        completedLessons = completed
                    )
                }
        }

    override fun observeLessonsByCategory(
        categoryId: String,
        language: AppLanguage
    ): Flow<List<LessonSummary>> =
        combine(progressByLesson, bookmarkedLessonIds) { progress, bookmarks ->
            readError?.let { throw it }
            if (emptyCatalog) return@combine emptyList()
            buildLessonSummaries(language, progress, bookmarks)
                .filter { it.categoryId == categoryId }
        }

    override fun searchLessonsOffline(
        query: String,
        language: AppLanguage
    ): Flow<List<LessonSummary>> =
        combine(progressByLesson, bookmarkedLessonIds) { progress, bookmarks ->
            readError?.let { throw it }
            if (emptyCatalog) return@combine emptyList()
            val trimmed = query.trim()
            val all = buildLessonSummaries(language, progress, bookmarks)
                .sortedWith(compareBy<LessonSummary> { it.isCompleted }.thenBy { lessonOrder(it.id) })
            if (trimmed.isEmpty()) {
                all
            } else {
                all.filter {
                    it.title.contains(trimmed, ignoreCase = true) ||
                        it.summaryIntro.contains(trimmed, ignoreCase = true) ||
                        it.categoryTitle.contains(trimmed, ignoreCase = true)
                }
            }
        }

    override fun observeLessonDetail(
        lessonId: String,
        language: AppLanguage
    ): Flow<LessonDetailModel?> =
        combine(progressByLesson, bookmarkedLessonIds) { progress, bookmarks ->
            readError?.let { throw it }
            if (emptyCatalog) return@combine null
            val meta = bundle.lessons.firstOrNull { it.id == lessonId } ?: return@combine null
            val loc = bundle.lessonLocalizations.firstOrNull {
                it.lessonId == lessonId && it.languageCode == language.code
            } ?: return@combine null
            val quizzes = bundle.quizQuestions
                .filter { it.lessonId == lessonId && it.languageCode == language.code }
                .sortedBy { it.orderIndex }
                .map { q ->
                    QuizQuestionModel(
                        id = q.id,
                        orderIndex = q.orderIndex,
                        questionText = q.questionText,
                        options = q.options,
                        correctOptionIndex = q.correctOptionIndex,
                        explanationText = q.explanationText
                    )
                }
            val scenario = bundle.decisionScenarios.firstOrNull {
                it.lessonId == lessonId && it.languageCode == language.code
            }?.let { d ->
                DecisionScenarioModel(
                    id = d.id,
                    title = d.title,
                    contextPrompt = d.contextPrompt,
                    reflectionQuestion = d.reflectionQuestion,
                    options = d.options
                )
            }
            val userProgress = progress[lessonId]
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
                quizQuestions = quizzes,
                decisionScenario = scenario,
                isCompleted = userProgress?.isCompleted ?: false,
                isBookmarked = lessonId in bookmarks,
                bestQuizScore = userProgress?.bestQuizScore,
                selectedDecisionOptionId = userProgress?.selectedDecisionOptionId,
                reflectionNote = userProgress?.reflectionNote
            )
        }

    override fun observeBookmarkedLessons(language: AppLanguage): Flow<List<LessonSummary>> =
        combine(progressByLesson, bookmarkedLessonIds) { progress, bookmarks ->
            readError?.let { throw it }
            if (emptyCatalog) return@combine emptyList()
            buildLessonSummaries(language, progress, bookmarks)
                .filter { it.id in bookmarks }
        }

    override fun observeRecentHistory(
        language: AppLanguage,
        limit: Int
    ): Flow<List<LearningHistoryItem>> =
        historyItems.map { items ->
            readError?.let { throw it }
            items.sortedByDescending { it.createdAtEpochMs }
                .take(limit.coerceIn(1, 200))
                .map { entry ->
                    val title = bundle.lessonLocalizations.firstOrNull {
                        it.lessonId == entry.lessonId && it.languageCode == language.code
                    }?.title ?: entry.lessonId
                    LearningHistoryItem(
                        id = entry.id,
                        lessonId = entry.lessonId,
                        lessonTitle = title,
                        activityType = entry.activityType,
                        summaryLabel = entry.summaryLabel,
                        scoreValue = entry.scoreValue,
                        createdAtEpochMs = entry.createdAtEpochMs
                    )
                }
        }

    override fun observeCompletedLessonCount(): Flow<Int> =
        progressByLesson.map { map -> map.values.count { it.isCompleted } }

    override fun observeBookmarkCount(): Flow<Int> =
        bookmarkedLessonIds.map { it.size }

    override fun observeActivityTimestamps(): Flow<List<Long>> =
        historyItems.map { items -> items.map { it.createdAtEpochMs }.sortedDescending() }

    override fun observeDailyInsights(language: AppLanguage): Flow<List<DailyInsightModel>> =
        progressByLesson.map {
            if (emptyCatalog) return@map emptyList()
            bundle.lessons
                .sortedBy { it.orderIndex }
                .mapNotNull { lesson ->
                    val loc = bundle.lessonLocalizations.firstOrNull {
                        it.lessonId == lesson.id && it.languageCode == language.code
                    } ?: return@mapNotNull null
                    val catLoc = bundle.categoryLocalizations.firstOrNull {
                        it.categoryId == lesson.categoryId && it.languageCode == language.code
                    } ?: return@mapNotNull null
                    val insight = loc.keyTakeaways.firstOrNull { it.isNotBlank() }
                        ?: loc.conceptSections.firstOrNull()?.body
                        ?: return@mapNotNull null
                    val tip = loc.conceptSections.firstNotNullOfOrNull {
                        it.practicalExample?.takeIf(String::isNotBlank)
                    }
                    DailyInsightModel(
                        lessonId = lesson.id,
                        categoryId = lesson.categoryId,
                        categoryTitle = catLoc.title,
                        lessonTitle = loc.title,
                        insightText = insight,
                        practicalTip = tip
                    )
                }
        }

    override suspend fun toggleBookmark(lessonId: String): Boolean {
        writeError?.let { throw it }
        var nowBookmarked = false
        bookmarkedLessonIds.update { current ->
            if (lessonId in current) {
                nowBookmarked = false
                current - lessonId
            } else {
                nowBookmarked = true
                current + lessonId
            }
        }
        return nowBookmarked
    }

    override suspend fun markLessonCompleted(lessonId: String, summaryLabel: String) {
        writeError?.let { throw it }
        val now = clockTick.incrementAndGet()
        progressByLesson.update { current ->
            val existing = current[lessonId]
            val updated = existing?.copy(
                isCompleted = true,
                studyCount = existing.studyCount + 1,
                lastStudiedAtEpochMs = now
            ) ?: UserProgressEntity(
                lessonId = lessonId,
                isCompleted = true,
                studyCount = 1,
                lastStudiedAtEpochMs = now
            )
            current + (lessonId to updated)
        }
        appendHistory(lessonId, LearningActivityType.LESSON_COMPLETED, summaryLabel, null, now)
    }

    override suspend fun submitQuizResult(
        lessonId: String,
        score: Int,
        totalQuestions: Int,
        summaryLabel: String
    ) {
        writeError?.let { throw it }
        val safeTotal = totalQuestions.coerceAtLeast(0)
        val safeScore = score.coerceIn(0, safeTotal)
        val now = clockTick.incrementAndGet()
        progressByLesson.update { current ->
            val existing = current[lessonId]
            val best = maxOf(existing?.bestQuizScore ?: 0, safeScore)
            val updated = existing?.copy(
                bestQuizScore = best,
                totalQuizQuestions = safeTotal,
                studyCount = existing.studyCount + 1,
                lastStudiedAtEpochMs = now
            ) ?: UserProgressEntity(
                lessonId = lessonId,
                bestQuizScore = best,
                totalQuizQuestions = safeTotal,
                studyCount = 1,
                lastStudiedAtEpochMs = now
            )
            current + (lessonId to updated)
        }
        appendHistory(lessonId, LearningActivityType.QUIZ_COMPLETED, summaryLabel, safeScore, now)
    }

    override suspend fun submitDecisionChoice(
        lessonId: String,
        selectedOptionId: String,
        summaryLabel: String
    ) {
        writeError?.let { throw it }
        val now = clockTick.incrementAndGet()
        progressByLesson.update { current ->
            val existing = current[lessonId]
            val updated = existing?.copy(
                selectedDecisionOptionId = selectedOptionId,
                studyCount = existing.studyCount + 1,
                lastStudiedAtEpochMs = now
            ) ?: UserProgressEntity(
                lessonId = lessonId,
                selectedDecisionOptionId = selectedOptionId,
                studyCount = 1,
                lastStudiedAtEpochMs = now
            )
            current + (lessonId to updated)
        }
        appendHistory(lessonId, LearningActivityType.DECISION_LAB_COMPLETED, summaryLabel, null, now)
    }

    override suspend fun saveReflectionNote(
        lessonId: String,
        note: String,
        summaryLabel: String
    ) {
        writeError?.let { throw it }
        val trimmed = note.trim()
        val now = clockTick.incrementAndGet()
        progressByLesson.update { current ->
            val existing = current[lessonId]
            val updated = existing?.copy(
                reflectionNote = trimmed,
                lastStudiedAtEpochMs = now
            ) ?: UserProgressEntity(
                lessonId = lessonId,
                reflectionNote = trimmed,
                lastStudiedAtEpochMs = now
            )
            current + (lessonId to updated)
        }
        if (trimmed.isNotEmpty()) {
            appendHistory(lessonId, LearningActivityType.REFLECTION_SAVED, summaryLabel, null, now)
        }
    }

    override suspend fun clearAllPrivateData() {
        writeError?.let { throw it }
        historyItems.value = emptyList()
        bookmarkedLessonIds.value = emptySet()
        progressByLesson.value = emptyMap()
    }

    private fun appendHistory(
        lessonId: String,
        type: LearningActivityType,
        summaryLabel: String,
        scoreValue: Int?,
        now: Long
    ) {
        historyItems.update { current ->
            current + LearningHistoryEntryInternal(
                id = nextHistoryId.getAndIncrement(),
                lessonId = lessonId,
                activityType = type,
                summaryLabel = summaryLabel,
                scoreValue = scoreValue,
                createdAtEpochMs = now
            )
        }
    }

    private fun buildLessonSummaries(
        language: AppLanguage,
        progress: Map<String, UserProgressEntity>,
        bookmarks: Set<String>
    ): List<LessonSummary> {
        return bundle.lessons
            .sortedBy { it.orderIndex }
            .mapNotNull { lesson ->
                val loc = bundle.lessonLocalizations.firstOrNull {
                    it.lessonId == lesson.id && it.languageCode == language.code
                } ?: return@mapNotNull null
                val catLoc = bundle.categoryLocalizations.firstOrNull {
                    it.categoryId == lesson.categoryId && it.languageCode == language.code
                } ?: return@mapNotNull null
                val quizCount = bundle.quizQuestions.count {
                    it.lessonId == lesson.id && it.languageCode == language.code
                }
                val userProgress = progress[lesson.id]

                LessonSummary(
                    id = lesson.id,
                    categoryId = lesson.categoryId,
                    categoryTitle = catLoc.title,
                    title = loc.title,
                    summaryIntro = loc.summaryIntro,
                    estimatedMinutes = lesson.estimatedMinutes,
                    isCompleted = userProgress?.isCompleted ?: false,
                    isBookmarked = lesson.id in bookmarks,
                    bestQuizScore = userProgress?.bestQuizScore,
                    totalQuizQuestions = quizCount,
                    isDecisionLabCompleted = userProgress?.selectedDecisionOptionId != null
                )
            }
    }

    private fun lessonOrder(lessonId: String): Int =
        bundle.lessons.firstOrNull { it.id == lessonId }?.orderIndex ?: Int.MAX_VALUE

    private data class LearningHistoryEntryInternal(
        val id: Long,
        val lessonId: String,
        val activityType: LearningActivityType,
        val summaryLabel: String,
        val scoreValue: Int?,
        val createdAtEpochMs: Long
    )
}
