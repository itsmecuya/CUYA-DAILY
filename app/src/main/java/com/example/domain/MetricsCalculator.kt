package com.example.domain

import com.example.model.AchievementId
import com.example.model.AchievementMilestone
import com.example.model.AppLanguage
import com.example.model.DailyGrowthMission
import com.example.model.DailyInsightModel
import com.example.model.GrowthActionRecord
import com.example.model.GrowthPillar
import com.example.model.HeatmapDayCell
import com.example.model.LearnerRank
import com.example.model.LearningStreakSummary
import com.example.model.LessonSummary
import com.example.model.MicroExperimentSpec
import com.example.model.MissionTargetAction
import com.example.model.ThinkExerciseSpec
import com.example.model.VisualDiscoveryHighlight
import com.example.model.WeeklyActivityDay
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private const val DAY_MS = 24L * 60L * 60L * 1000L

/**
 * Maps an epoch timestamp to a unique integer index for the user's local calendar date.
 * Adds the local timezone offset before floor-dividing by 24h so consecutive local dates
 * always differ by exactly 1, even across DST transitions or negative epochs.
 */
fun localDayKey(epochMs: Long, timeZone: TimeZone = TimeZone.getDefault()): Int {
    val cal = Calendar.getInstance(timeZone).apply {
        timeInMillis = epochMs
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val offsetMs = cal.timeZone.getOffset(cal.timeInMillis).toLong()
    return Math.floorDiv(cal.timeInMillis + offsetMs, DAY_MS).toInt()
}

data class PillarProgressStat(
    val pillar: GrowthPillar,
    val percent: Int,
    val label: String,
    val completed: Int,
    val total: Int,
)

/**
 * Computes mathematically consistent, deduplicated, bounded (0..100%) progress
 * for all five pillars using comparable units (numerator and denominator share units):
 * - DISCOVER: completed lessons / total lessons
 * - THINK: (unique THINK logs + quiz-attempted lessons) / (total THINK exercises + total lessons)
 * - DECIDE: Decision Lab completed lessons / total lessons
 * - DO: unique DO micro-experiment logs / total micro-experiments
 * - GROW: lessons with saved reflections / total lessons
 */
fun computePillarProgressStats(
    lessons: List<LessonSummary>,
    growthLogs: List<GrowthActionRecord>,
    totalExperiments: Int,
    totalThinkExercises: Int,
    reflectionsCount: Int,
): List<PillarProgressStat> {
    fun pct(done: Int, total: Int): Int {
        if (total <= 0) return 0
        return ((done.coerceAtLeast(0).toFloat() / total) * 100f).roundToInt().coerceIn(0, 100)
    }

    val totalLessons = lessons.size.coerceAtLeast(0)
    val completedLessons = lessons.count { it.isCompleted }
    val quizDone = lessons.count { it.bestQuizScore != null }
    val decisionDone = lessons.count { it.isDecisionLabCompleted }

    val uniqueDoLogs = growthLogs.filter { it.pillar == GrowthPillar.DO }.distinctBy { it.actionId }.size
    val uniqueThinkLogs = growthLogs.filter { it.pillar == GrowthPillar.THINK }.distinctBy { it.actionId }.size

    val thinkDone = uniqueThinkLogs + quizDone
    val thinkTotal = totalThinkExercises.coerceAtLeast(0) + totalLessons
    val safeExperimentsTotal = totalExperiments.coerceAtLeast(0)
    val safeReflections = reflectionsCount.coerceIn(0, max(totalLessons, reflectionsCount))

    return listOf(
        PillarProgressStat(GrowthPillar.DISCOVER, pct(completedLessons, totalLessons), "$completedLessons/$totalLessons", completedLessons, totalLessons),
        PillarProgressStat(GrowthPillar.THINK, pct(thinkDone, thinkTotal), "$thinkDone/$thinkTotal", thinkDone, thinkTotal),
        PillarProgressStat(GrowthPillar.DECIDE, pct(decisionDone, totalLessons), "$decisionDone/$totalLessons", decisionDone, totalLessons),
        PillarProgressStat(GrowthPillar.DO, pct(uniqueDoLogs, safeExperimentsTotal), "$uniqueDoLogs/$safeExperimentsTotal", uniqueDoLogs, safeExperimentsTotal),
        PillarProgressStat(GrowthPillar.GROW, pct(safeReflections, totalLessons), "$safeReflections/$totalLessons", safeReflections, totalLessons),
    )
}

/**
 * Selects real next-step topics to close the CUYA Growth Loop (GROW -> DISCOVER AGAIN).
 * Prioritizes uncompleted topics from DIFFERENT life areas to encourage cross-disciplinary
 * exploration, then falls back to remaining uncompleted topics or other areas.
 */
fun computeNextLoopTopics(
    currentLessonId: String,
    currentCategoryId: String,
    allLessons: List<LessonSummary>,
    limit: Int = 2,
): List<LessonSummary> {
    if (limit <= 0) return emptyList()
    val candidates = allLessons.filter { it.id != currentLessonId }
    if (candidates.isEmpty()) return emptyList()

    val prioritized = candidates.sortedWith(
        compareBy<LessonSummary>(
            { it.isCompleted },
            { it.categoryId == currentCategoryId },
        )
    )
    return prioritized.take(limit)
}

data class RecommendedLesson(
    val lesson: LessonSummary,
    val reason: String,
    val targetStage: com.example.model.LessonStage,
    val isInProgress: Boolean,
)

/**
 * Unified recommendation engine shared by Home and Discover (Learn) screens.
 * Never recommends already-completed lessons as unfinished work.
 * Every recommendation carries a transparent, human-readable reason.
 */
fun pickRecommendedLessons(
    lessons: List<LessonSummary>,
    focusCategoryIds: List<String>,
    language: AppLanguage,
    limit: Int = 2,
    startedLessonIds: Set<String> = emptySet(),
): List<RecommendedLesson> {
    if (lessons.isEmpty() || limit <= 0) return emptyList()
    val isId = language == AppLanguage.ID
    val focusSet = focusCategoryIds.toSet()
    val uncompleted = lessons.filter { !it.isCompleted }
    val allCompleted = uncompleted.isEmpty()
    val pool = if (allCompleted) lessons else uncompleted

    fun isStarted(lesson: LessonSummary): Boolean =
        !lesson.isCompleted && (
            lesson.bestQuizScore != null ||
                lesson.isDecisionLabCompleted ||
                lesson.id in startedLessonIds
            )

    val ranked = pool.sortedWith(
        compareBy<LessonSummary>(
            { if (isStarted(it)) 0 else 1 },
            { if (it.categoryId in focusSet) 0 else 1 },
        )
    )

    return ranked.take(limit).map { lesson ->
        val inProgress = isStarted(lesson)
        val stage = when {
            inProgress && lesson.bestQuizScore == null -> com.example.model.LessonStage.QUIZ
            inProgress && !lesson.isDecisionLabCompleted -> com.example.model.LessonStage.DECISION_LAB
            inProgress && lesson.isDecisionLabCompleted -> com.example.model.LessonStage.REFLECT
            else -> com.example.model.LessonStage.LEARN
        }
        val reason = when {
            allCompleted -> if (isId) "Semua topik selesai — tinjau ulang kapan saja" else "All topics completed — review anytime"
            inProgress -> if (isId) "Sudah dimulai — tinggal dituntaskan" else "Already started — ready to finish"
            lesson.categoryId in focusSet -> if (isId) "Sesuai bidang fokus pilihan Anda" else "Matches your selected focus area"
            else -> if (isId) "Topik baru untuk memperluas perspektif" else "New topic to broaden your perspective"
        }
        RecommendedLesson(
            lesson = lesson,
            reason = reason,
            targetStage = stage,
            isInProgress = inProgress,
        )
    }
}

/**
 * Picks a Decision Lab spotlight lesson, preferring uncompleted labs distinct from the main continue card.
 */
fun pickDecisionLabSpotlight(
    lessons: List<LessonSummary>,
    excludeLessonId: String? = null,
): LessonSummary? {
    if (lessons.isEmpty()) return null
    return lessons.find { !it.isDecisionLabCompleted && it.id != excludeLessonId }
        ?: lessons.find { !it.isDecisionLabCompleted }
        ?: lessons.find { it.id != excludeLessonId }
        ?: lessons.firstOrNull()
}

private fun dayShortName(dayOfWeekCalendar: Int, language: AppLanguage): String {
    val idx = (dayOfWeekCalendar - Calendar.SUNDAY).coerceIn(0, 6)
    return if (language == AppLanguage.ID) {
        listOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab")[idx]
    } else {
        listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")[idx]
    }
}

fun computeStreakSummary(
    activityTimestampsEpochMs: List<Long>,
    language: AppLanguage,
    nowEpochMs: Long = System.currentTimeMillis(),
): LearningStreakSummary {
    val todayKey = localDayKey(nowEpochMs)
    val countsByDay = mutableMapOf<Int, Int>()
    for (ts in activityTimestampsEpochMs) {
        if (ts <= 0L) continue
        val key = localDayKey(ts)
        countsByDay[key] = (countsByDay[key] ?: 0) + 1
    }

    val todayCount = countsByDay[todayKey] ?: 0
    val isActiveToday = todayCount > 0

    var anchorDay = if (isActiveToday) todayKey else todayKey - 1
    var currentStreak = 0
    while ((countsByDay[anchorDay] ?: 0) > 0) {
        currentStreak += 1
        anchorDay -= 1
    }

    val sortedDays = countsByDay.keys.sorted()
    var longestStreak = 0
    var run = 0
    var previousDay: Int? = null
    for (day in sortedDays) {
        run = if (previousDay == null || day == previousDay + 1) run + 1 else 1
        if (run > longestStreak) longestStreak = run
        previousDay = day
    }

    val weeklyDays = mutableListOf<WeeklyActivityDay>()
    for (daysAgo in 6 downTo 0) {
        val targetKey = todayKey - daysAgo
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowEpochMs
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, -daysAgo)
        }
        weeklyDays.add(
            WeeklyActivityDay(
                dayShortLabel = dayShortName(cal.get(Calendar.DAY_OF_WEEK), language),
                dayOfMonthLabel = cal.get(Calendar.DAY_OF_MONTH).toString(),
                activityCount = countsByDay[targetKey] ?: 0,
                isToday = daysAgo == 0,
            )
        )
    }

    return LearningStreakSummary(
        currentStreakDays = currentStreak,
        longestStreakDays = max(longestStreak, currentStreak),
        activeDaysCount = countsByDay.size,
        isActiveToday = isActiveToday,
        todayActivityCount = todayCount,
        weeklyDays = weeklyDays,
    )
}

fun computeAchievements(
    lessons: List<LessonSummary>,
    streakSummary: LearningStreakSummary,
): List<AchievementMilestone> {
    val totalLessons = max(1, lessons.size)
    val completedCount = lessons.count { it.isCompleted }
    val perfectQuizCount = lessons.count { it.totalQuizQuestions > 0 && it.bestQuizScore == it.totalQuizQuestions }
    val decisionLabCount = lessons.count { it.isDecisionLabCompleted }
    val touchedCategories = lessons
        .filter { it.isCompleted || it.bestQuizScore != null || it.isDecisionLabCompleted }
        .map { it.categoryId }
        .toSet()
        .size
    val bestStreak = max(streakSummary.currentStreakDays, streakSummary.longestStreakDays)

    return listOf(
        AchievementMilestone(AchievementId.FIRST_SPARK, min(completedCount, 1), 1, completedCount >= 1),
        AchievementMilestone(AchievementId.QUIZ_SHARPSHOOTER, min(perfectQuizCount, 1), 1, perfectQuizCount >= 1),
        AchievementMilestone(AchievementId.DECISION_EXPLORER, min(decisionLabCount, 3), 3, decisionLabCount >= 3),
        AchievementMilestone(AchievementId.STREAK_RHYTHM, min(bestStreak, 3), 3, bestStreak >= 3),
        AchievementMilestone(AchievementId.CROSS_PILLAR, min(touchedCategories, 3), 3, touchedCategories >= 3),
        AchievementMilestone(AchievementId.CORE_MASTER, min(completedCount, totalLessons), totalLessons, lessons.isNotEmpty() && completedCount >= lessons.size),
    )
}

fun computeRank(completedCount: Int, totalCount: Int): LearnerRank {
    val safeCompleted = max(0, completedCount)
    val safeTotal = max(1, totalCount)
    return when {
        safeCompleted == 0 -> LearnerRank(1, 0, 1)
        safeCompleted < 4 -> LearnerRank(2, safeCompleted, 4)
        safeCompleted < 8 -> LearnerRank(3, safeCompleted, 8)
        safeCompleted < safeTotal -> LearnerRank(4, safeCompleted, safeTotal)
        else -> LearnerRank(5, safeCompleted, safeTotal)
    }
}

fun pickMissionLesson(lessons: List<LessonSummary>): Pair<LessonSummary, Boolean>? {
    if (lessons.isEmpty()) return null
    val inProgress = lessons.find { !it.isCompleted && (it.bestQuizScore != null || it.isDecisionLabCompleted) }
    if (inProgress != null) return inProgress to true
    val nextUnfinished = lessons.find { !it.isCompleted }
    if (nextUnfinished != null) return nextUnfinished to false
    return lessons.first() to false
}

fun computeHeatmapDays(
    activityTimestampsEpochMs: List<Long>,
    daysCount: Int = 28,
    nowEpochMs: Long = System.currentTimeMillis(),
): List<HeatmapDayCell> {
    val safeDays = daysCount.coerceIn(7, 42)
    val todayKey = localDayKey(nowEpochMs)
    val countsByDay = mutableMapOf<Int, Int>()
    for (ts in activityTimestampsEpochMs) {
        if (ts <= 0L) continue
        val key = localDayKey(ts)
        countsByDay[key] = (countsByDay[key] ?: 0) + 1
    }
    return (safeDays - 1 downTo 0).map { daysAgo ->
        val targetKey = todayKey - daysAgo
        HeatmapDayCell(
            dayOffsetFromToday = daysAgo,
            activityCount = countsByDay[targetKey] ?: 0,
            isToday = daysAgo == 0,
        )
    }
}

fun mergeActivityTimestamps(
    historyTimestamps: List<Long>,
    growthRecords: List<GrowthActionRecord>,
): List<Long> = historyTimestamps + growthRecords.map { it.timestampEpochMs }

fun pickDailyVisualDiscovery(
    discoveries: List<VisualDiscoveryHighlight>,
    nowEpochMs: Long = System.currentTimeMillis(),
): VisualDiscoveryHighlight? {
    if (discoveries.isEmpty()) return null
    val idx = max(0, localDayKey(nowEpochMs)) % discoveries.size
    return discoveries[idx]
}

fun pickPrimaryGrowthMission(
    missions: List<DailyGrowthMission>,
    nowEpochMs: Long = System.currentTimeMillis(),
): DailyGrowthMission? {
    if (missions.isEmpty()) return null
    val unfinished = missions.filter { !it.isCompleted }
    val pool = if (unfinished.isNotEmpty()) unfinished else missions
    val dayIdx = max(0, localDayKey(nowEpochMs))
    return pool[dayIdx % pool.size]
}

fun pickDailyInsight(
    insights: List<DailyInsightModel>,
    nowEpochMs: Long = System.currentTimeMillis(),
): DailyInsightModel? {
    if (insights.isEmpty()) return null
    val dayIndex = max(0, localDayKey(nowEpochMs))
    return insights[dayIndex % insights.size]
}

fun buildDailyMissions(
    lessons: List<LessonSummary>,
    experiments: List<MicroExperimentSpec>,
    thinks: List<ThinkExerciseSpec>,
    discoveries: List<VisualDiscoveryHighlight>,
    completedActionIds: Set<String>,
    language: AppLanguage,
    dayIndex: Int,
): List<DailyGrowthMission> {
    if (lessons.isEmpty()) return emptyList()
    val isId = language == AppLanguage.ID
    val byId = lessons.associateBy { it.id }
    val safeDay = max(0, dayIndex)

    val missions = mutableListOf<DailyGrowthMission>()

    if (experiments.isNotEmpty()) {
        val doPick = experiments.find { it.id !in completedActionIds } ?: experiments[safeDay % experiments.size]
        val doLesson = byId[doPick.lessonId] ?: lessons.first()
        missions.add(
            DailyGrowthMission(
                id = doPick.id,
                pillar = GrowthPillar.DO,
                linkedLessonId = doLesson.id,
                categoryId = doLesson.categoryId,
                categoryTitle = doLesson.categoryTitle,
                title = doPick.title,
                purpose = doPick.context,
                estimatedMinutes = doPick.estimatedMinutes,
                ctaLabel = if (isId) "Coba Eksperimen Hari Ini" else "Try Today's Experiment",
                targetAction = MissionTargetAction.OPEN_MICRO_EXPERIMENT,
                isCompleted = doPick.id in completedActionIds,
            )
        )
    }

    if (thinks.isNotEmpty()) {
        val thinkPick = thinks.find { it.id !in completedActionIds } ?: thinks[safeDay % thinks.size]
        val thinkLesson = byId[thinkPick.lessonId] ?: lessons.first()
        missions.add(
            DailyGrowthMission(
                id = thinkPick.id,
                pillar = GrowthPillar.THINK,
                linkedLessonId = thinkLesson.id,
                categoryId = thinkLesson.categoryId,
                categoryTitle = thinkLesson.categoryTitle,
                title = thinkPick.title,
                purpose = thinkPick.context,
                estimatedMinutes = thinkPick.estimatedMinutes,
                ctaLabel = if (isId) "Latih Cara Berpikir" else "Open Think Lab",
                targetAction = MissionTargetAction.OPEN_THINK_CHALLENGE,
                isCompleted = thinkPick.id in completedActionIds,
            )
        )
    }

    val decideLesson = lessons.find { !it.isDecisionLabCompleted } ?: lessons[safeDay % lessons.size]
    missions.add(
        DailyGrowthMission(
            id = "decide_${decideLesson.id}",
            pillar = GrowthPillar.DECIDE,
            linkedLessonId = decideLesson.id,
            categoryId = decideLesson.categoryId,
            categoryTitle = decideLesson.categoryTitle,
            title = decideLesson.title,
            purpose = if (isId) {
                "Hadapi skenario nyata, timbang konsekuensi, dan kenali bias di balik pilihan Anda."
            } else {
                "Explore a real-world dilemma, weigh trade-offs, and spot cognitive biases."
            },
            estimatedMinutes = decideLesson.estimatedMinutes,
            ctaLabel = if (isId) "Masuk Decision Lab" else "Enter Decision Lab",
            targetAction = MissionTargetAction.OPEN_DECISION_LAB,
            isCompleted = decideLesson.isDecisionLabCompleted,
        )
    )

    if (discoveries.isNotEmpty()) {
        val discoverPick = discoveries[safeDay % discoveries.size]
        val discoverLesson = byId[discoverPick.lessonId] ?: lessons.first()
        missions.add(
            DailyGrowthMission(
                id = discoverPick.id,
                pillar = GrowthPillar.DISCOVER,
                linkedLessonId = discoverLesson.id,
                categoryId = discoverLesson.categoryId,
                categoryTitle = discoverLesson.categoryTitle,
                title = discoverPick.headline,
                purpose = discoverPick.coreInsight,
                estimatedMinutes = discoverLesson.estimatedMinutes,
                ctaLabel = if (isId) "Jelajahi Penemuan" else "Explore Discovery",
                targetAction = MissionTargetAction.OPEN_DISCOVERY,
                isCompleted = discoverLesson.isCompleted,
            )
        )
    }

    val growLesson = lessons.find { !it.isCompleted } ?: lessons.first()
    missions.add(
        DailyGrowthMission(
            id = "reflect_${growLesson.id}",
            pillar = GrowthPillar.GROW,
            linkedLessonId = growLesson.id,
            categoryId = growLesson.categoryId,
            categoryTitle = growLesson.categoryTitle,
            title = if (isId) "Refleksi: ${growLesson.title}" else "Reflect: ${growLesson.title}",
            purpose = if (isId) {
                "Ubah pemahaman hari ini menjadi komitmen pribadi yang jelas di catatan lokal Anda."
            } else {
                "Turn today's insight into a concrete personal takeaway stored privately."
            },
            estimatedMinutes = 3,
            ctaLabel = if (isId) "Tulis Refleksi" else "Write Reflection",
            targetAction = MissionTargetAction.OPEN_REFLECTION,
            isCompleted = growLesson.isCompleted,
        )
    )

    return missions
}

enum class InsightDataSufficiency {
    INSUFFICIENT,
    LOW,
    GOOD,
}

data class PeriodComparison(
    val recentActiveDays: Int,
    val previousActiveDays: Int,
) {
    val deltaDays: Int
        get() = recentActiveDays - previousActiveDays
}

data class PersonalInsight(
    val id: String,
    val title: String,
    val detail: String,
    val reason: String,
    val targetCategoryId: String? = null,
    val timeframeLabel: String = "",
    val dataSufficiency: InsightDataSufficiency = InsightDataSufficiency.INSUFFICIENT,
    val actionLabel: String? = null,
    val targetLessonId: String? = null,
)

/**
 * Compares unique active local calendar days in the last 7 days vs the previous 7 days.
 * Deduplicates multiple events on the same day to prevent double-counting.
 */
fun computePeriodComparison(
    activityTimestampsEpochMs: List<Long>,
    nowEpochMs: Long = System.currentTimeMillis(),
): PeriodComparison {
    val todayKey = localDayKey(nowEpochMs)
    val recentDays = mutableSetOf<Int>()
    val previousDays = mutableSetOf<Int>()
    for (ts in activityTimestampsEpochMs) {
        if (ts <= 0L) continue
        val day = localDayKey(ts)
        val daysAgo = todayKey - day
        if (daysAgo in 0..6) {
            recentDays.add(day)
        } else if (daysAgo in 7..13) {
            previousDays.add(day)
        }
    }
    return PeriodComparison(
        recentActiveDays = recentDays.size,
        previousActiveDays = previousDays.size,
    )
}

data class AdventureStep(
    val dayNumber: Int,
    val pillar: GrowthPillar,
    val lessonId: String,
    val categoryId: String,
    val title: String,
    val objective: String,
    val isCompleted: Boolean,
)

data class MindMapNode(
    val categoryId: String,
    val title: String,
    val completedLessons: Int,
    val totalLessons: Int,
    val touchedLessons: Int,
) {
    val masteryRatio: Float
        get() = if (totalLessons > 0) completedLessons.toFloat() / totalLessons else 0f

    val isExplored: Boolean
        get() = touchedLessons > 0 || completedLessons > 0
}

fun computeMindMapNodes(
    categories: List<com.example.model.CategorySummary>,
    lessons: List<LessonSummary>,
): List<MindMapNode> {
    return categories.map { cat ->
        val catLessons = lessons.filter { it.categoryId == cat.id }
        val touched = catLessons.count {
            it.isCompleted || it.isBookmarked || it.bestQuizScore != null || it.isDecisionLabCompleted
        }
        MindMapNode(
            categoryId = cat.id,
            title = cat.title,
            completedLessons = cat.completedLessons,
            totalLessons = cat.totalLessons,
            touchedLessons = touched,
        )
    }
}

fun computePersonalInsights(
    categories: List<com.example.model.CategorySummary>,
    lessons: List<LessonSummary>,
    growthLogs: List<GrowthActionRecord>,
    streakSummary: LearningStreakSummary,
    reflectionsCount: Int,
    language: AppLanguage,
    activityTimestampsEpochMs: List<Long> = emptyList(),
    nowEpochMs: Long = System.currentTimeMillis(),
    dueReviewCount: Int = 0,
    weakReviewCount: Int = 0,
    dueReviewTopicId: String? = null,
    dueReviewTopicTitle: String? = null,
    startedLessonIds: Set<String> = emptySet(),
    practicalActivityCount: Int = 0,
): List<PersonalInsight> {
    val isId = language == AppLanguage.ID
    val insights = mutableListOf<PersonalInsight>()

    val completedLessons = lessons.count { it.isCompleted }
    val decisionDone = lessons.count { it.isDecisionLabCompleted }
    val quizDone = lessons.count { it.bestQuizScore != null }
    val totalEvents = completedLessons + decisionDone + quizDone + growthLogs.size + reflectionsCount + practicalActivityCount.coerceAtLeast(0)
    val hasAnyActivity = totalEvents > 0

    if (!hasAnyActivity) {
        val firstCat = categories.firstOrNull()
        insights.add(
            PersonalInsight(
                id = "start_exploring",
                title = if (isId) "Siap Memulai Penemuan Pertama" else "Ready for Your First Discovery",
                detail = if (isId) {
                    "Belum ada aktivitas lokal yang tercatat. Pilih satu topik singkat (3–5 menit) untuk mulai membangun peta pengetahuan Anda."
                } else {
                    "No local activity is recorded yet. Pick one short topic (3–5 min) to begin building your knowledge map."
                },
                reason = if (isId) "Berdasarkan data lokal: 0 aktivitas tercatat" else "Based on local data: 0 activities recorded",
                targetCategoryId = firstCat?.id,
                timeframeLabel = if (isId) "Semua waktu (data lokal)" else "All time (local data)",
                dataSufficiency = InsightDataSufficiency.INSUFFICIENT,
                actionLabel = if (isId) "Mulai 1 topik singkat" else "Start 1 short topic",
            )
        )
        return insights
    }

    val sufficiency = when {
        streakSummary.activeDaysCount >= 3 || totalEvents >= 5 -> InsightDataSufficiency.GOOD
        else -> InsightDataSufficiency.LOW
    }

    // 0. Adaptive Retention due / reinforcement insight (only when real scheduled/weak evidence exists)
    if (dueReviewCount > 0 || weakReviewCount > 0) {
        val topicLabel = dueReviewTopicTitle.orEmpty()
        val detail = when {
            dueReviewCount > 0 && weakReviewCount > 0 && isId ->
                "$dueReviewCount topik jatuh tempo untuk review dan $weakReviewCount perlu penguatan ulang agar tidak cepat lupa."
            dueReviewCount > 0 && weakReviewCount > 0 ->
                "$dueReviewCount topic(s) are due for spaced recall and $weakReviewCount need reinforcement."
            dueReviewCount > 0 && isId ->
                "$dueReviewCount topik siap diuji ulang lewat latihan mengingat aktif${if (topicLabel.isNotBlank()) " — mulai dari $topicLabel" else ""}."
            dueReviewCount > 0 ->
                "$dueReviewCount topic(s) are ready for active recall review${if (topicLabel.isNotBlank()) " — starting with $topicLabel" else ""}."
            isId ->
                "$weakReviewCount topik menunjukkan hasil cek pemahaman awal/review yang lemah dan siap diperkuat."
            else ->
                "$weakReviewCount topic(s) showed weak recall or initial quiz results and are ready for reinforcement."
        }
        insights.add(
            PersonalInsight(
                id = "retention_due",
                title = if (isId) "Retensi Perlu Dijaga" else "Retention Check Ready",
                detail = detail,
                reason = if (isId) {
                    "Berdasarkan jadwal interval lokal & riwayat cek pemahaman"
                } else {
                    "Based on local review intervals & recall check history"
                },
                timeframeLabel = if (isId) "Jadwal retensi saat ini" else "Current retention schedule",
                dataSufficiency = sufficiency,
                actionLabel = if (isId) "Buka review retensi" else "Open retention review",
                targetLessonId = dueReviewTopicId,
            )
        )
    }

    // 1. Unfinished started activity (quiz, Decision Lab, reflection, or practical action attempted)
    val unfinished = lessons.firstOrNull {
        !it.isCompleted && (
            it.bestQuizScore != null ||
                it.isDecisionLabCompleted ||
                it.id in startedLessonIds
            )
    }
    if (unfinished != null) {
        insights.add(
            PersonalInsight(
                id = "finish_started",
                title = if (isId) "Lanjutkan: ${unfinished.title}" else "Finish Started Topic: ${unfinished.title}",
                detail = if (isId) {
                    "Anda sudah mencoba latihan atau Decision Lab pada topik ini, namun belum menandainya selesai."
                } else {
                    "You already started a check or Decision Lab on this topic, and it is not marked completed yet."
                },
                reason = if (isId) "Status lokal topik: sudah dimulai, belum tuntas" else "Local topic state: started, not completed",
                targetCategoryId = unfinished.categoryId,
                timeframeLabel = if (isId) "Riwayat topik saat ini" else "Current topic history",
                dataSufficiency = InsightDataSufficiency.GOOD,
                actionLabel = if (isId) "Selesaikan topik ini" else "Finish this topic",
                targetLessonId = unfinished.id,
            )
        )
    }

    val categoryActivity = categories.map { cat ->
        val catLessons = lessons.filter { it.categoryId == cat.id }
        val score = catLessons.sumOf {
            (if (it.isCompleted) 3 else 0) +
                (if (it.bestQuizScore != null) 1 else 0) +
                (if (it.isDecisionLabCompleted) 1 else 0) +
                (if (!it.isCompleted && it.id in startedLessonIds) 1 else 0)
        }
        Triple(cat, score, catLessons.count { it.isCompleted })
    }

    // 2. Strongest active area
    val strongest = categoryActivity.filter { it.second > 0 }.maxByOrNull { it.second }
    if (strongest != null) {
        insights.add(
            PersonalInsight(
                id = "strongest_area",
                title = if (isId) "Paling Aktif: ${strongest.first.title}" else "Most Explored: ${strongest.first.title}",
                detail = if (isId) {
                    "Anda telah menyelesaikan ${strongest.third} dari ${strongest.first.totalLessons} topik di bidang ini."
                } else {
                    "You have completed ${strongest.third} of ${strongest.first.totalLessons} topics in this life area."
                },
                reason = if (isId) {
                    "Dihitung dari topik selesai, kuis, dan Decision Lab di perangkat ini"
                } else {
                    "Computed from completed lessons, quizzes, and Decision Labs on this device"
                },
                targetCategoryId = strongest.first.id,
                timeframeLabel = if (isId) "Semua waktu (data lokal)" else "All time (local data)",
                dataSufficiency = sufficiency,
                actionLabel = if (isId) "Jelajahi area ini" else "Explore this area",
            )
        )
    }

    // 3. Unexplored area recommendation
    val unexplored = categoryActivity.firstOrNull { it.second == 0 }
    if (unexplored != null) {
        insights.add(
            PersonalInsight(
                id = "next_area",
                title = if (isId) "Bidang untuk Dijelajahi: ${unexplored.first.title}" else "Worth Exploring Next: ${unexplored.first.title}",
                detail = if (isId) {
                    "Memadukan bidang baru membantu membangun sudut pandang lintas disiplin yang lebih kaya."
                } else {
                    "Exploring a fresh area helps build broader cross-disciplinary perspective."
                },
                reason = if (isId) {
                    "Bidang ini belum memiliki aktivitas tercatat"
                } else {
                    "This life area has no recorded activity yet"
                },
                targetCategoryId = unexplored.first.id,
                timeframeLabel = if (isId) "Semua waktu (data lokal)" else "All time (local data)",
                dataSufficiency = sufficiency,
                actionLabel = if (isId) "Buka area baru" else "Open new area",
            )
        )
    }

    // 4. Period comparison (7 days vs previous 7 days) when timestamps are supplied
    val comparison = computePeriodComparison(activityTimestampsEpochMs, nowEpochMs)
    if (comparison.recentActiveDays > 0 || comparison.previousActiveDays > 0) {
        val trendText = when {
            comparison.deltaDays > 0 && isId -> "Naik ${comparison.deltaDays} hari aktif dibandingkan 7 hari sebelumnya."
            comparison.deltaDays > 0 -> "Up ${comparison.deltaDays} active day(s) compared with the previous 7 days."
            comparison.deltaDays < 0 && isId -> "Lebih tenang (${-comparison.deltaDays} hari lebih sedikit) dari minggu lalu — lanjutkan sesuai ritme Anda."
            comparison.deltaDays < 0 -> "Quieter (${-comparison.deltaDays} fewer active day(s)) than last week — continue at your own pace."
            isId -> "Ritme stabil (${comparison.recentActiveDays} hari aktif pada dua periode 7 hari terakhir)."
            else -> "Steady rhythm (${comparison.recentActiveDays} active day(s) across both 7-day periods)."
        }
        insights.add(
            PersonalInsight(
                id = "period_comparison",
                title = if (isId) "Perbandingan 7 Hari" else "7-Day Rhythm Comparison",
                detail = trendText,
                reason = if (isId) {
                    "${comparison.recentActiveDays} hari aktif (7 hari ini) vs ${comparison.previousActiveDays} hari aktif (7 hari sebelumnya)"
                } else {
                    "${comparison.recentActiveDays} active day(s) (last 7d) vs ${comparison.previousActiveDays} active day(s) (prior 7d)"
                },
                timeframeLabel = if (isId) "14 hari terakhir" else "Last 14 days",
                dataSufficiency = if (comparison.previousActiveDays > 0) InsightDataSufficiency.GOOD else InsightDataSufficiency.LOW,
                actionLabel = if (isId) "Luangkan 3–5 menit hari ini" else "Take 3–5 min today",
            )
        )
    }

    // 5. Healthy rhythm summary
    val consistencyText = if (isId) {
        "Aktif pada ${streakSummary.activeDaysCount} hari. Tidak ada penalti jika Anda beristirahat—lanjutkan saat siap."
    } else {
        "Active on ${streakSummary.activeDaysCount} day(s). No penalty for taking breaks—continue whenever ready."
    }
    insights.add(
        PersonalInsight(
            id = "healthy_rhythm",
            title = if (isId) "Ritme Belajar Sehat" else "Healthy Learning Rhythm",
            detail = consistencyText,
            reason = if (isId) {
                "Berdasarkan ${streakSummary.activeDaysCount} hari aktif lokal & $reflectionsCount refleksi tersimpan"
            } else {
                "Based on ${streakSummary.activeDaysCount} local active day(s) & $reflectionsCount saved reflection(s)"
            },
            timeframeLabel = if (isId) "Semua waktu (data lokal)" else "All time (local data)",
            dataSufficiency = sufficiency,
            actionLabel = if (isId) "Tulis refleksi singkat" else "Write a short reflection",
        )
    )

    return insights.take(3)
}

fun computeSevenDayAdventure(
    lessons: List<LessonSummary>,
    growthLogs: List<GrowthActionRecord>,
    language: AppLanguage,
): List<AdventureStep> {
    if (lessons.isEmpty()) return emptyList()
    val isId = language == AppLanguage.ID
    val pillars = listOf(
        GrowthPillar.DISCOVER,
        GrowthPillar.THINK,
        GrowthPillar.DECIDE,
        GrowthPillar.DO,
        GrowthPillar.GROW,
        GrowthPillar.THINK,
        GrowthPillar.DISCOVER,
    )
    val doDoneLessons = growthLogs.filter { it.pillar == GrowthPillar.DO }.map { it.lessonId }.toSet()
    val thinkDoneLessons = growthLogs.filter { it.pillar == GrowthPillar.THINK }.map { it.lessonId }.toSet()

    return (0 until min(7, lessons.size)).map { idx ->
        val lesson = lessons[idx]
        val pillar = pillars[idx % pillars.size]
        val done = when (pillar) {
            GrowthPillar.DISCOVER -> lesson.isCompleted
            GrowthPillar.THINK -> lesson.bestQuizScore != null || lesson.id in thinkDoneLessons
            GrowthPillar.DECIDE -> lesson.isDecisionLabCompleted
            GrowthPillar.DO -> lesson.id in doDoneLessons
            GrowthPillar.GROW -> lesson.isCompleted
        }
        val objective = when (pillar) {
            GrowthPillar.DISCOVER -> if (isId) "Baca ringkasan & pahami konsep inti" else "Read summary & grasp the core idea"
            GrowthPillar.THINK -> if (isId) "Uji pemahaman lewat kuis singkat" else "Test understanding with a short quiz"
            GrowthPillar.DECIDE -> if (isId) "Simulasikan pilihan di Decision Lab" else "Run the Decision Lab scenario"
            GrowthPillar.DO -> if (isId) "Terapkan satu eksperimen kecil hari ini" else "Try one small experiment today"
            GrowthPillar.GROW -> if (isId) "Tulis refleksi singkat pribadi" else "Write a brief personal reflection"
        }
        AdventureStep(
            dayNumber = idx + 1,
            pillar = pillar,
            lessonId = lesson.id,
            categoryId = lesson.categoryId,
            title = lesson.title,
            objective = objective,
            isCompleted = done,
        )
    }
}

