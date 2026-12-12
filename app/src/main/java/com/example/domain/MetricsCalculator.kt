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
import kotlin.math.max
import kotlin.math.min

private const val DAY_MS = 24L * 60L * 60L * 1000L

fun localDayKey(epochMs: Long): Int {
    val cal = Calendar.getInstance().apply {
        timeInMillis = epochMs
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return (cal.timeInMillis / DAY_MS).toInt()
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

data class PersonalInsight(
    val id: String,
    val title: String,
    val detail: String,
    val reason: String,
    val targetCategoryId: String? = null,
)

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
): List<PersonalInsight> {
    val isId = language == AppLanguage.ID
    val insights = mutableListOf<PersonalInsight>()

    val completedLessons = lessons.count { it.isCompleted }
    val decisionDone = lessons.count { it.isDecisionLabCompleted }
    val quizDone = lessons.count { it.bestQuizScore != null }
    val hasAnyActivity = completedLessons > 0 || decisionDone > 0 || quizDone > 0 || growthLogs.isNotEmpty() || reflectionsCount > 0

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
            )
        )
        return insights
    }

    val categoryActivity = categories.map { cat ->
        val catLessons = lessons.filter { it.categoryId == cat.id }
        val score = catLessons.sumOf {
            (if (it.isCompleted) 3 else 0) + (if (it.bestQuizScore != null) 1 else 0) + (if (it.isDecisionLabCompleted) 1 else 0)
        }
        Triple(cat, score, catLessons.count { it.isCompleted })
    }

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
                    "Dihitung dari jumlah topik selesai, kuis, dan Decision Lab di perangkat ini"
                } else {
                    "Computed from completed lessons, quizzes, and Decision Labs on this device"
                },
                targetCategoryId = strongest.first.id,
            )
        )
    }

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
            )
        )
    }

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
            GrowthPillar.DO -> lesson.id in doDoneLessons || lesson.isCompleted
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

