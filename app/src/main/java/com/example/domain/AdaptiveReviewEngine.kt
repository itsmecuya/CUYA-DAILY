package com.example.domain

import com.example.model.AppLanguage
import com.example.model.DecisionOption
import com.example.model.GrowthActionRecord
import com.example.model.GrowthCatalogBundle
import com.example.model.LessonRecord
import com.example.model.LessonSummary
import com.example.model.MasteryStage
import com.example.model.ReviewConfidence
import com.example.model.ReviewHistoryRecord
import com.example.model.ReviewOutcome
import com.example.model.StoredActivityData
import com.example.model.TopicReviewState
import com.example.model.UserProgressRecord
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

const val MAX_REVIEW_INTERVAL_DAYS = 30
const val REVIEW_PASS_THRESHOLD_PERCENT = 60
const val STRONG_PASS_THRESHOLD_PERCENT = 80

enum class TopicReviewStatus {
    NO_EVIDENCE,
    STARTED_UNFINISHED,
    DUE_BASELINE,
    DUE_NOW,
    WEAK_REINFORCEMENT,
    SCHEDULED_UPCOMING,
}

enum class RetentionTrendDirection {
    INSUFFICIENT_DATA,
    IMPROVING,
    STEADY,
    DECLINING,
}

data class TopicReviewAssessment(
    val lesson: LessonSummary,
    val status: TopicReviewStatus,
    val masteryStage: MasteryStage,
    val dueAtEpochMs: Long?,
    val overdueDays: Int,
    val daysUntilDue: Int?,
    val reviewCount: Int,
    val consecutiveSuccessCount: Int,
    val totalSuccessCount: Int,
    val lastReviewedAtEpochMs: Long?,
    val lastScorePercent: Int?,
    val lastConfidence: ReviewConfidence?,
    val lastOutcome: ReviewOutcome?,
    val intervalDays: Int,
    val needsReinforcement: Boolean,
    val isDueForReview: Boolean,
    val isCrossFocusMatch: Boolean,
)

data class RetentionAnalyticsSummary(
    val totalTopics: Int,
    val completedCount: Int,
    val inProgressCount: Int,
    val retainedOnlyCount: Int,
    val masteredCount: Int,
    val eligibleForReviewCount: Int,
    val reviewedTopicsCount: Int,
    val dueReviewsCount: Int,
    val weakTopicsCount: Int,
    val totalReviewAttempts: Int,
    val passedReviewAttempts: Int,
    val reviewSuccessRatePercent: Int?,
    val recentAverageScorePercent: Int?,
    val priorAverageScorePercent: Int?,
    val trendDeltaPercent: Int?,
    val trendDirection: RetentionTrendDirection,
    val nextScheduledDays: Int?,
    val assessments: List<TopicReviewAssessment>,
    val prioritizedQueue: List<TopicReviewAssessment>,
    val weakTopics: List<TopicReviewAssessment>,
)

sealed interface HomeReviewSpotlightState {
    data object NoEvidenceYet : HomeReviewSpotlightState
    data class DueReady(
        val topItem: TopicReviewAssessment,
        val totalDueCount: Int,
        val totalWeakCount: Int,
    ) : HomeReviewSpotlightState
    data class CoveredByCurrentFocus(
        val lessonTitle: String,
        val isDue: Boolean,
        val totalDueCount: Int,
    ) : HomeReviewSpotlightState
    data class AllCaughtUp(
        val nextDueDays: Int?,
        val scheduledCount: Int,
        val unfinishedCount: Int,
    ) : HomeReviewSpotlightState
}

data class MisconceptionOptionItem(
    val id: String,
    val text: String,
)

data class ReviewMisconceptionCheckSpec(
    val prompt: String,
    val options: List<MisconceptionOptionItem>,
    val correctIndex: Int,
    val rationale: String,
    val misconceptionNote: String,
)

data class ReviewScenarioOptionSpec(
    val id: String,
    val label: String,
    val feedback: String,
    val tradeOffNote: String? = null,
)

data class ReviewScenarioTransferSpec(
    val title: String,
    val context: String,
    val prompt: String,
    val options: List<ReviewScenarioOptionSpec>,
    val idealInsight: String,
    val isOpenEndedFallback: Boolean,
)

data class AdaptiveReviewSessionSpec(
    val lessonId: String,
    val categoryId: String,
    val categoryTitle: String,
    val lessonTitle: String,
    val retrievalPrompt: String,
    val objectiveCue: String,
    val keyTakeaways: List<String>,
    val whyItMatters: String,
    val priorReflectionNote: String?,
    val misconceptionCheck: ReviewMisconceptionCheckSpec,
    val scenarioTransfer: ReviewScenarioTransferSpec,
)

/**
 * Adds whole calendar days in the user's [timeZone], avoiding millisecond drift across DST transitions.
 */
fun addLocalCalendarDays(
    anchorEpochMs: Long,
    days: Int,
    timeZone: TimeZone = TimeZone.getDefault(),
): Long {
    val cal = Calendar.getInstance(timeZone).apply {
        timeInMillis = anchorEpochMs
        add(Calendar.DAY_OF_YEAR, days)
    }
    return cal.timeInMillis
}

/**
 * Deterministic score breakdown across the 3 active recall components of a Review Session:
 * - Objective Misconception Check: 45% (prevents passing while holding a core misconception)
 * - Active Retrieval Recall confirmation: 35%
 * - Situational Transfer / Application: 20%
 */
fun computeReviewScorePercent(
    recallConfirmed: Boolean,
    misconceptionPassed: Boolean,
    scenarioPassed: Boolean,
): Int {
    val retrievalPoints = if (recallConfirmed) 35 else 0
    val misconceptionPoints = if (misconceptionPassed) 45 else 0
    val scenarioPoints = if (scenarioPassed) 20 else 0
    return (retrievalPoints + misconceptionPoints + scenarioPoints).coerceIn(0, 100)
}

/**
 * Transparent Cuya Adaptive Interval Rules (not SM-2/FSRS):
 * - Weak / incorrect (< 60%): review again in 1 day, reset consecutive success streak.
 * - Passed (>= 60%) + UNSURE: 2 days on initial or early pass (gently bounded <= 7d if already longer).
 * - Passed (>= 60%) + STEADY: 3 days initial, gradually expanding (~1.6x, +2..30d cap).
 * - Passed (>= 80%) + CONFIDENT: 4 days initial, expanding (~1.75x, +3..30d cap).
 * - Overconfident partial (< 80% + CONFIDENT): cautious 2 days initial or mild expansion up to 10d.
 */
fun computeNextReviewSchedule(
    lessonId: String,
    previousState: TopicReviewState?,
    scorePercent: Int,
    confidence: ReviewConfidence,
    nowEpochMs: Long,
    timeZone: TimeZone = TimeZone.getDefault(),
): TopicReviewState {
    val safeScore = scorePercent.coerceIn(0, 100)
    val prevInterval = previousState?.intervalDays?.coerceAtLeast(0) ?: 0
    val prevConsecutive = previousState?.consecutiveSuccessCount?.coerceAtLeast(0) ?: 0
    val prevReviewCount = previousState?.reviewCount?.coerceAtLeast(0) ?: 0
    val prevSuccessCount = previousState?.totalSuccessCount?.coerceAtLeast(0) ?: 0
    val prevWeakCount = previousState?.weakReviewCount?.coerceAtLeast(0) ?: 0

    val outcome: ReviewOutcome
    val nextIntervalDays: Int
    val nextConsecutive: Int
    val nextSuccessCount: Int
    val nextWeakCount: Int

    if (safeScore < REVIEW_PASS_THRESHOLD_PERCENT) {
        outcome = ReviewOutcome.NEEDS_REINFORCEMENT
        nextIntervalDays = 1
        nextConsecutive = 0
        nextSuccessCount = prevSuccessCount
        nextWeakCount = prevWeakCount + 1
    } else {
        nextSuccessCount = prevSuccessCount + 1
        nextConsecutive = prevConsecutive + 1
        nextWeakCount = prevWeakCount

        when (confidence) {
            ReviewConfidence.UNSURE -> {
                outcome = ReviewOutcome.RECALLED_HESITANT
                nextIntervalDays = if (prevInterval <= 2 || prevConsecutive == 0) {
                    2
                } else {
                    (prevInterval * 0.75f).roundToInt().coerceIn(2, 7)
                }
            }

            ReviewConfidence.STEADY -> {
                outcome = if (safeScore >= STRONG_PASS_THRESHOLD_PERCENT) {
                    ReviewOutcome.RECALLED_STRONG
                } else {
                    ReviewOutcome.RECALLED_HESITANT
                }
                nextIntervalDays = if (prevInterval <= 0 || prevConsecutive == 0) {
                    3
                } else {
                    (prevInterval * 1.6f).roundToInt().coerceIn(prevInterval + 2, MAX_REVIEW_INTERVAL_DAYS)
                }
            }

            ReviewConfidence.CONFIDENT -> {
                if (safeScore < STRONG_PASS_THRESHOLD_PERCENT) {
                    outcome = ReviewOutcome.RECALLED_HESITANT
                    nextIntervalDays = if (prevInterval <= 0 || prevConsecutive == 0) {
                        2
                    } else {
                        (prevInterval * 1.25f).roundToInt().coerceIn(2, 10)
                    }
                } else {
                    outcome = ReviewOutcome.RECALLED_STRONG
                    nextIntervalDays = if (prevInterval <= 0 || prevConsecutive == 0) {
                        4
                    } else {
                        (prevInterval * 1.75f).roundToInt().coerceIn(prevInterval + 3, MAX_REVIEW_INTERVAL_DAYS)
                    }
                }
            }
        }
    }

    val nextDueAt = addLocalCalendarDays(nowEpochMs, nextIntervalDays, timeZone)
    return TopicReviewState(
        lessonId = lessonId,
        intervalDays = nextIntervalDays,
        nextReviewDueAtEpochMs = nextDueAt,
        lastReviewedAtEpochMs = nowEpochMs,
        reviewCount = prevReviewCount + 1,
        consecutiveSuccessCount = nextConsecutive,
        totalSuccessCount = nextSuccessCount,
        weakReviewCount = nextWeakCount,
        lastScorePercent = safeScore,
        lastConfidence = confidence,
        lastOutcome = outcome,
    )
}

/**
 * Strictly separates single-session Completion from Retention and multi-session Mastery:
 * - NOT_STARTED: no activity evidence.
 * - LEARNING: started or completed once, but lacks delayed successful recall.
 * - RETAINED: passed at least 1 delayed/active review session without lapsing.
 * - MASTERED: completed full lesson + >=2 consecutive successful reviews + >=80% strong last recall + applied/reflective evidence.
 */
fun assessTopicMastery(
    lesson: LessonSummary,
    progress: UserProgressRecord?,
    reviewState: TopicReviewState?,
    hasGrowthAction: Boolean,
): MasteryStage {
    val hasReflection = !progress?.reflectionNote.isNullOrBlank()
    val hasEvidence = lesson.isCompleted ||
        lesson.bestQuizScore != null ||
        lesson.isDecisionLabCompleted ||
        hasReflection ||
        hasGrowthAction ||
        (reviewState?.reviewCount ?: 0) > 0

    if (!hasEvidence) return MasteryStage.NOT_STARTED

    val r = reviewState
    val isMastered = lesson.isCompleted &&
        r != null &&
        r.reviewCount >= 2 &&
        r.consecutiveSuccessCount >= 2 &&
        r.totalSuccessCount >= 2 &&
        r.lastScorePercent >= STRONG_PASS_THRESHOLD_PERCENT &&
        r.lastOutcome == ReviewOutcome.RECALLED_STRONG &&
        r.intervalDays >= 4 &&
        (hasReflection || hasGrowthAction || lesson.isDecisionLabCompleted)

    if (isMastered) return MasteryStage.MASTERED

    val isRetained = r != null &&
        r.reviewCount >= 1 &&
        r.totalSuccessCount >= 1 &&
        r.lastOutcome != ReviewOutcome.NEEDS_REINFORCEMENT &&
        r.lastScorePercent >= REVIEW_PASS_THRESHOLD_PERCENT

    if (isRetained) return MasteryStage.RETAINED

    return MasteryStage.LEARNING
}

private fun initialBaselineIntervalDays(lesson: LessonSummary): Int {
    val quizPct = if (lesson.bestQuizScore != null && lesson.totalQuizQuestions > 0) {
        ((lesson.bestQuizScore.toFloat() / lesson.totalQuizQuestions) * 100f).roundToInt()
    } else null

    return when {
        quizPct != null && quizPct < 70 -> 1
        quizPct != null && quizPct == 100 && lesson.isCompleted && lesson.isDecisionLabCompleted -> 4
        lesson.isCompleted -> 3
        else -> 2
    }
}

fun evaluateTopicReviewStatus(
    lesson: LessonSummary,
    progress: UserProgressRecord?,
    reviewState: TopicReviewState?,
    growthLogsForLesson: List<GrowthActionRecord>,
    focusCategoryIds: List<String>,
    nowEpochMs: Long,
    timeZone: TimeZone = TimeZone.getDefault(),
): TopicReviewAssessment {
    val hasGrowth = growthLogsForLesson.isNotEmpty()
    val hasReflection = !progress?.reflectionNote.isNullOrBlank()
    val isFocus = lesson.categoryId in focusCategoryIds
    val mastery = assessTopicMastery(lesson, progress, reviewState, hasGrowth)

    val quizPercent = if (lesson.bestQuizScore != null && lesson.totalQuizQuestions > 0) {
        ((lesson.bestQuizScore.toFloat() / lesson.totalQuizQuestions) * 100f).roundToInt()
    } else null
    val weakInitialQuiz = quizPercent != null && quizPercent < 70

    val hasAnyActivity = lesson.isCompleted ||
        lesson.bestQuizScore != null ||
        lesson.isDecisionLabCompleted ||
        hasReflection ||
        hasGrowth ||
        (reviewState != null && reviewState.reviewCount > 0)

    if (!hasAnyActivity) {
        return TopicReviewAssessment(
            lesson = lesson,
            status = TopicReviewStatus.NO_EVIDENCE,
            masteryStage = MasteryStage.NOT_STARTED,
            dueAtEpochMs = null,
            overdueDays = 0,
            daysUntilDue = null,
            reviewCount = 0,
            consecutiveSuccessCount = 0,
            totalSuccessCount = 0,
            lastReviewedAtEpochMs = null,
            lastScorePercent = null,
            lastConfidence = null,
            lastOutcome = null,
            intervalDays = 0,
            needsReinforcement = false,
            isDueForReview = false,
            isCrossFocusMatch = isFocus,
        )
    }

    val todayKey = localDayKey(nowEpochMs, timeZone)

    // Case A: Learner has prior review history in TopicReviewState
    if (reviewState != null && reviewState.reviewCount > 0) {
        val dueMs = reviewState.nextReviewDueAtEpochMs
        val dueDay = if (dueMs > 0L) localDayKey(dueMs, timeZone) else todayKey
        val dayDiff = todayKey - dueDay // >= 0 means due today or overdue
        val isDue = dueMs <= 0L || dayDiff >= 0
        val isWeak = reviewState.lastOutcome == ReviewOutcome.NEEDS_REINFORCEMENT ||
            reviewState.lastScorePercent < REVIEW_PASS_THRESHOLD_PERCENT

        val status = when {
            isDue -> TopicReviewStatus.DUE_NOW
            isWeak -> TopicReviewStatus.WEAK_REINFORCEMENT
            else -> TopicReviewStatus.SCHEDULED_UPCOMING
        }
        return TopicReviewAssessment(
            lesson = lesson,
            status = status,
            masteryStage = mastery,
            dueAtEpochMs = dueMs.takeIf { it > 0L },
            overdueDays = max(0, dayDiff),
            daysUntilDue = if (dayDiff < 0) -dayDiff else 0,
            reviewCount = reviewState.reviewCount,
            consecutiveSuccessCount = reviewState.consecutiveSuccessCount,
            totalSuccessCount = reviewState.totalSuccessCount,
            lastReviewedAtEpochMs = reviewState.lastReviewedAtEpochMs.takeIf { it > 0L },
            lastScorePercent = reviewState.lastScorePercent,
            lastConfidence = reviewState.lastConfidence,
            lastOutcome = reviewState.lastOutcome,
            intervalDays = reviewState.intervalDays,
            needsReinforcement = isWeak,
            isDueForReview = isDue,
            isCrossFocusMatch = isFocus,
        )
    }

    // Case B: Started (quiz or decision lab) but lesson not completed and no review sessions yet
    val isStartedOnly = !lesson.isCompleted &&
        (lesson.bestQuizScore != null || lesson.isDecisionLabCompleted || hasReflection || hasGrowth)
    if (isStartedOnly) {
        return TopicReviewAssessment(
            lesson = lesson,
            status = if (weakInitialQuiz) TopicReviewStatus.WEAK_REINFORCEMENT else TopicReviewStatus.STARTED_UNFINISHED,
            masteryStage = mastery,
            dueAtEpochMs = null,
            overdueDays = 0,
            daysUntilDue = null,
            reviewCount = 0,
            consecutiveSuccessCount = 0,
            totalSuccessCount = 0,
            lastReviewedAtEpochMs = null,
            lastScorePercent = quizPercent,
            lastConfidence = null,
            lastOutcome = null,
            intervalDays = 0,
            needsReinforcement = weakInitialQuiz,
            isDueForReview = false,
            isCrossFocusMatch = isFocus,
        )
    }

    // Case C: Completed lesson without prior review sessions yet (including legacy UserProgressRecord)
    val anchorMs = progress?.updatedAtEpochMs ?: 0L
    val baselineInterval = initialBaselineIntervalDays(lesson)

    if (anchorMs <= 0L) {
        // Legacy completed record with missing timestamp: never invent a fake overdue number.
        return TopicReviewAssessment(
            lesson = lesson,
            status = TopicReviewStatus.DUE_BASELINE,
            masteryStage = mastery,
            dueAtEpochMs = null,
            overdueDays = 0,
            daysUntilDue = 0,
            reviewCount = 0,
            consecutiveSuccessCount = 0,
            totalSuccessCount = 0,
            lastReviewedAtEpochMs = null,
            lastScorePercent = quizPercent,
            lastConfidence = null,
            lastOutcome = null,
            intervalDays = baselineInterval,
            needsReinforcement = weakInitialQuiz,
            isDueForReview = true,
            isCrossFocusMatch = isFocus,
        )
    }

    val baselineDueMs = addLocalCalendarDays(anchorMs, baselineInterval, timeZone)
    val baselineDueKey = localDayKey(baselineDueMs, timeZone)
    val dayDiff = todayKey - baselineDueKey
    val isDue = dayDiff >= 0

    val status = when {
        isDue -> TopicReviewStatus.DUE_NOW
        weakInitialQuiz -> TopicReviewStatus.WEAK_REINFORCEMENT
        else -> TopicReviewStatus.SCHEDULED_UPCOMING
    }

    return TopicReviewAssessment(
        lesson = lesson,
        status = status,
        masteryStage = mastery,
        dueAtEpochMs = baselineDueMs,
        overdueDays = max(0, dayDiff),
        daysUntilDue = if (dayDiff < 0) -dayDiff else 0,
        reviewCount = 0,
        consecutiveSuccessCount = 0,
        totalSuccessCount = 0,
        lastReviewedAtEpochMs = null,
        lastScorePercent = quizPercent,
        lastConfidence = null,
        lastOutcome = null,
        intervalDays = baselineInterval,
        needsReinforcement = weakInitialQuiz,
        isDueForReview = isDue,
        isCrossFocusMatch = isFocus,
    )
}

/**
 * Deterministic review queue prioritization:
 * 1. Topics currently due for review (weakest & most overdue first, then focus category)
 * 2. Topics needing reinforcement (weak review or low initial quiz even before interval expires)
 * 3. Topics started but not yet finished
 * 4. Scheduled upcoming topics (closest due date first, focus category tie-break)
 * Strictly deduplicates by lessonId and never includes NO_EVIDENCE topics.
 */
fun prioritizeReviewQueue(
    assessments: List<TopicReviewAssessment>,
): List<TopicReviewAssessment> {
    fun tier(status: TopicReviewStatus): Int = when (status) {
        TopicReviewStatus.DUE_NOW, TopicReviewStatus.DUE_BASELINE -> 0
        TopicReviewStatus.WEAK_REINFORCEMENT -> 1
        TopicReviewStatus.STARTED_UNFINISHED -> 2
        TopicReviewStatus.SCHEDULED_UPCOMING -> 3
        TopicReviewStatus.NO_EVIDENCE -> 4
    }

    return assessments
        .asSequence()
        .filter { it.status != TopicReviewStatus.NO_EVIDENCE }
        .distinctBy { it.lesson.id }
        .sortedWith(
            compareBy<TopicReviewAssessment>(
                { tier(it.status) },
                { if (it.needsReinforcement) 0 else 1 },
                { -it.overdueDays },
                { it.lastScorePercent ?: 100 },
                { if (it.isCrossFocusMatch) 0 else 1 },
                { it.daysUntilDue ?: Int.MAX_VALUE },
                { it.lesson.id },
            )
        )
        .toList()
}

fun computeRetentionAnalytics(
    lessons: List<LessonSummary>,
    activity: StoredActivityData,
    growthLogs: List<GrowthActionRecord>,
    focusCategoryIds: List<String>,
    nowEpochMs: Long = System.currentTimeMillis(),
    timeZone: TimeZone = TimeZone.getDefault(),
): RetentionAnalyticsSummary {
    val logsByLesson = growthLogs.groupBy { it.lessonId }
    val assessments = lessons.map { lesson ->
        evaluateTopicReviewStatus(
            lesson = lesson,
            progress = activity.progress[lesson.id],
            reviewState = activity.reviewStates[lesson.id],
            growthLogsForLesson = logsByLesson[lesson.id].orEmpty(),
            focusCategoryIds = focusCategoryIds,
            nowEpochMs = nowEpochMs,
            timeZone = timeZone,
        )
    }

    val queue = prioritizeReviewQueue(assessments)
    val completedCount = lessons.count { it.isCompleted }
    val inProgressCount = lessons.count { !it.isCompleted && (it.bestQuizScore != null || it.isDecisionLabCompleted) }
    val masteredCount = assessments.count { it.masteryStage == MasteryStage.MASTERED }
    val retainedOnlyCount = assessments.count { it.masteryStage == MasteryStage.RETAINED }
    val eligibleCount = assessments.count { it.status != TopicReviewStatus.NO_EVIDENCE }
    val reviewedCount = assessments.count { it.reviewCount >= 1 }
    val dueCount = assessments.count { it.isDueForReview }
    val weakTopics = queue.filter { it.needsReinforcement }

    val sortedHistory = activity.reviewHistory.sortedBy { it.timestampEpochMs }
    val totalAttempts: Int
    val passedAttempts: Int
    if (sortedHistory.isNotEmpty()) {
        totalAttempts = sortedHistory.size
        passedAttempts = sortedHistory.count { it.scorePercent >= REVIEW_PASS_THRESHOLD_PERCENT }
    } else {
        // Fallback if reviewHistory was trimmed/empty while reviewStates survived
        totalAttempts = activity.reviewStates.values.sumOf { it.reviewCount.coerceAtLeast(0) }
        passedAttempts = activity.reviewStates.values.sumOf { it.totalSuccessCount.coerceAtLeast(0) }
            .coerceAtMost(totalAttempts)
    }

    val successRate = if (totalAttempts > 0) {
        ((passedAttempts.toFloat() / totalAttempts) * 100f).roundToInt().coerceIn(0, 100)
    } else null

    var recentAvg: Int? = null
    var priorAvg: Int? = null
    var trendDelta: Int? = null
    val trendDirection = if (sortedHistory.size >= 4) {
        val mid = sortedHistory.size / 2
        val priorSlice = sortedHistory.subList(0, mid)
        val recentSlice = sortedHistory.subList(mid, sortedHistory.size)
        val pAvg = priorSlice.map { it.scorePercent }.average().roundToInt()
        val rAvg = recentSlice.map { it.scorePercent }.average().roundToInt()
        val delta = rAvg - pAvg
        priorAvg = pAvg
        recentAvg = rAvg
        trendDelta = delta
        when {
            delta >= 5 -> RetentionTrendDirection.IMPROVING
            delta <= -5 -> RetentionTrendDirection.DECLINING
            else -> RetentionTrendDirection.STEADY
        }
    } else {
        RetentionTrendDirection.INSUFFICIENT_DATA
    }

    val nextScheduledDays = assessments
        .filter { it.status == TopicReviewStatus.SCHEDULED_UPCOMING }
        .mapNotNull { it.daysUntilDue }
        .filter { it > 0 }
        .minOrNull()

    return RetentionAnalyticsSummary(
        totalTopics = lessons.size,
        completedCount = completedCount,
        inProgressCount = inProgressCount,
        retainedOnlyCount = retainedOnlyCount,
        masteredCount = masteredCount,
        eligibleForReviewCount = eligibleCount,
        reviewedTopicsCount = reviewedCount,
        dueReviewsCount = dueCount,
        weakTopicsCount = weakTopics.size,
        totalReviewAttempts = totalAttempts,
        passedReviewAttempts = passedAttempts,
        reviewSuccessRatePercent = successRate,
        recentAverageScorePercent = recentAvg,
        priorAverageScorePercent = priorAvg,
        trendDeltaPercent = trendDelta,
        trendDirection = trendDirection,
        nextScheduledDays = nextScheduledDays,
        assessments = assessments,
        prioritizedQueue = queue,
        weakTopics = weakTopics,
    )
}

/**
 * Selects the Home Review card content while guaranteeing zero duplication with
 * Primary Focus and Secondary Next Step cards.
 */
fun selectHomeReviewSpotlight(
    analytics: RetentionAnalyticsSummary,
    excludeLessonIds: Set<String>,
): HomeReviewSpotlightState {
    if (analytics.eligibleForReviewCount == 0) {
        return HomeReviewSpotlightState.NoEvidenceYet
    }

    val actionablePool = analytics.prioritizedQueue.filter {
        it.isDueForReview || it.status == TopicReviewStatus.WEAK_REINFORCEMENT
    }
    val distinctCandidate = actionablePool.firstOrNull { it.lesson.id !in excludeLessonIds }
    if (distinctCandidate != null) {
        return HomeReviewSpotlightState.DueReady(
            topItem = distinctCandidate,
            totalDueCount = analytics.dueReviewsCount,
            totalWeakCount = analytics.weakTopicsCount,
        )
    }

    val coveredItem = actionablePool.firstOrNull { it.lesson.id in excludeLessonIds }
    if (coveredItem != null) {
        return HomeReviewSpotlightState.CoveredByCurrentFocus(
            lessonTitle = coveredItem.lesson.title,
            isDue = coveredItem.isDueForReview,
            totalDueCount = analytics.dueReviewsCount,
        )
    }

    return HomeReviewSpotlightState.AllCaughtUp(
        nextDueDays = analytics.nextScheduledDays,
        scheduledCount = analytics.assessments.count { it.status == TopicReviewStatus.SCHEDULED_UPCOMING },
        unfinishedCount = analytics.inProgressCount,
    )
}

/**
 * Builds a multi-step active retention session reusing verified lesson + growth catalog content,
 * distinct from passively re-reading the lesson or repeating the exact old quiz.
 */
fun buildReviewSessionSpec(
    lesson: LessonRecord,
    categoryTitle: String,
    growthCatalog: GrowthCatalogBundle,
    language: AppLanguage,
    priorReviewCount: Int = 0,
    userReflectionNote: String? = null,
): AdaptiveReviewSessionSpec? {
    val langCode = language.code
    val loc = lesson.localizations[langCode] ?: lesson.localizations["id"] ?: return null
    val isId = language == AppLanguage.ID

    val comparison = growthCatalog.comparisons[langCode]?.get(lesson.id)
        ?: growthCatalog.comparisons["id"]?.get(lesson.id)
    val thinkExercise = growthCatalog.thinkExercises[langCode]?.firstOrNull { it.lessonId == lesson.id }
        ?: growthCatalog.thinkExercises["id"]?.firstOrNull { it.lessonId == lesson.id }
    val decisionScenario = lesson.decisionScenario[langCode] ?: lesson.decisionScenario["id"]

    // Step 1: Retrieval Practice & Concept Recall
    val objectiveCue = loc.learningObjective.ifBlank { loc.summaryIntro }
    val retrievalPrompt = if (isId) {
        "Tanpa melihat ringkasan materi, jelaskan dengan bahasa Anda sendiri prinsip inti dari “${loc.title}” dan kapan prinsip ini dipakai."
    } else {
        "Without looking back at the lesson notes, recall in your own words the core principle of “${loc.title}” and when to apply it."
    }

    // Step 2: Misconception Discrimination Check
    val accurateStatement = comparison?.intentionalPoint?.takeIf { it.isNotBlank() }
        ?: loc.keyTakeaways.firstOrNull()?.takeIf { it.isNotBlank() }
        ?: objectiveCue

    val misconceptionStatement = loc.commonMisconception.takeIf { it.isNotBlank() }
        ?: if (isId) {
            "Cukup mengandalkan intuisi sesaat tanpa mengevaluasi bukti atau konsekuensi jangka panjang."
        } else {
            "Relying strictly on quick first impressions without checking primary evidence or downstream trade-offs."
        }

    val instinctStatement = comparison?.instinctPoint?.takeIf {
        it.isNotBlank() && it.trim() != misconceptionStatement.trim() && it.trim() != accurateStatement.trim()
    } ?: lesson.quizQuestions[langCode]?.firstOrNull()?.let { q ->
        q.options.indices.firstOrNull { idx -> idx != q.correctOptionIndex }?.let { q.options[it] }
    } ?: if (isId) {
        "Menganggap topik ini hanya teori abstrak yang tidak perlu diuji dalam kebiasaan harian."
    } else {
        "Treating this concept as pure theory that does not need testing in daily decisions."
    }

    val rawTriplet = listOf(
        MisconceptionOptionItem("accurate", accurateStatement),
        MisconceptionOptionItem("misconception", misconceptionStatement),
        MisconceptionOptionItem("instinct", instinctStatement),
    )
    // Deterministic rotation by lesson ID + attempt number so accurate option never sits fixed at index 0
    val rotationSeed = abs(lesson.id.hashCode()) + priorReviewCount
    val shift = rotationSeed % rawTriplet.size
    val rotatedOptions = rawTriplet.indices.map { idx ->
        rawTriplet[(idx + shift) % rawTriplet.size]
    }
    val correctIdx = rotatedOptions.indexOfFirst { it.id == "accurate" }.coerceAtLeast(0)

    val misconceptionPrompt = if (isId) {
        "Manakah pernyataan yang mencerminkan pemahaman akurat — bukan miskonsepsi atau reaksi impulsif?"
    } else {
        "Which statement reflects an accurate understanding — rather than a common misconception or reactive shortcut?"
    }
    val rationaleText = buildString {
        append(accurateStatement)
        val firstTakeaway = loc.keyTakeaways.firstOrNull()
        if (!firstTakeaway.isNullOrBlank() && firstTakeaway != accurateStatement) {
            append(" — ")
            append(firstTakeaway)
        }
    }

    // Step 3: Scenario Application / Transfer
    val scenarioSpec: ReviewScenarioTransferSpec = when {
        thinkExercise != null -> {
            val mappedOptions = thinkExercise.promptsOrOptions.mapIndexed { idx, optText ->
                ReviewScenarioOptionSpec(
                    id = "${thinkExercise.id}_$idx",
                    label = optText,
                    feedback = thinkExercise.idealInsight,
                )
            }
            ReviewScenarioTransferSpec(
                title = thinkExercise.title,
                context = thinkExercise.context,
                prompt = thinkExercise.prompt,
                options = mappedOptions,
                idealInsight = thinkExercise.idealInsight,
                isOpenEndedFallback = mappedOptions.isEmpty(),
            )
        }

        decisionScenario != null -> {
            val mappedOptions = decisionScenario.options.map { opt: DecisionOption ->
                ReviewScenarioOptionSpec(
                    id = opt.id,
                    label = opt.label,
                    feedback = opt.rationaleAnalysis,
                    tradeOffNote = opt.alternativePerspective,
                )
            }
            ReviewScenarioTransferSpec(
                title = decisionScenario.title,
                context = decisionScenario.contextPrompt,
                prompt = decisionScenario.reflectionQuestion,
                options = mappedOptions,
                idealInsight = loc.keyTakeaways.lastOrNull() ?: loc.whyItMatters,
                isOpenEndedFallback = mappedOptions.isEmpty(),
            )
        }

        else -> {
            val practical = loc.conceptSections.firstOrNull { !it.practicalExample.isNullOrBlank() }?.practicalExample
            ReviewScenarioTransferSpec(
                title = if (isId) "Penerapan Situasi Nyata" else "Real-World Transfer",
                context = practical ?: loc.whyItMatters,
                prompt = if (isId) {
                    "Tuliskan satu langkah konkret bagaimana Anda menerapkan konsep ini minggu ini."
                } else {
                    "Write one concrete way you would apply this principle in a decision this week."
                },
                options = emptyList(),
                idealInsight = loc.keyTakeaways.joinToString(" • "),
                isOpenEndedFallback = true,
            )
        }
    }

    return AdaptiveReviewSessionSpec(
        lessonId = lesson.id,
        categoryId = lesson.categoryId,
        categoryTitle = categoryTitle,
        lessonTitle = loc.title,
        retrievalPrompt = retrievalPrompt,
        objectiveCue = objectiveCue,
        keyTakeaways = loc.keyTakeaways,
        whyItMatters = loc.whyItMatters,
        priorReflectionNote = userReflectionNote?.takeIf { it.isNotBlank() },
        misconceptionCheck = ReviewMisconceptionCheckSpec(
            prompt = misconceptionPrompt,
            options = rotatedOptions,
            correctIndex = correctIdx,
            rationale = rationaleText,
            misconceptionNote = loc.commonMisconception,
        ),
        scenarioTransfer = scenarioSpec,
    )
}
