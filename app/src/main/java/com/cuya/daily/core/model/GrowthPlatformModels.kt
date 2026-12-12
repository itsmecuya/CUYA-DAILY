package com.cuya.daily.core.model

import androidx.compose.runtime.Immutable

/**
 * Five Core Experience Pillars defining CUYA DAILY as an Everyday Growth Platform:
 * Learning is the tool; personal growth is the purpose.
 */
enum class GrowthPillar {
    DISCOVER,
    THINK,
    DECIDE,
    DO,
    GROW
}

enum class MissionTargetAction {
    OPEN_DISCOVERY,
    OPEN_THINK_CHALLENGE,
    OPEN_DECISION_LAB,
    OPEN_MICRO_EXPERIMENT,
    OPEN_REFLECTION
}

@Immutable
data class DailyGrowthMission(
    val id: String,
    val pillar: GrowthPillar,
    val linkedLessonId: String,
    val categoryId: String,
    val categoryTitle: String,
    val title: String,
    val purpose: String,
    val estimatedMinutes: Int,
    val ctaLabel: String,
    val targetAction: MissionTargetAction,
    val isCompleted: Boolean = false
)

@Immutable
data class VisualDiscoveryHighlight(
    val id: String,
    val lessonId: String,
    val categoryId: String,
    val categoryTitle: String,
    val badgeLabel: String,
    val headline: String,
    val coreInsight: String,
    val visualCueTitle: String,
    val visualCueMetric: String,
    val interactiveRevealPrompt: String,
    val practicalTakeaway: String
)

@Immutable
data class TopicComparisonSpec(
    val title: String,
    val instinctTitle: String,
    val instinctPoint: String,
    val intentionalTitle: String,
    val intentionalPoint: String
)

@Immutable
data class MicroExperimentSpec(
    val id: String,
    val lessonId: String,
    val categoryId: String,
    val title: String,
    val context: String,
    val actionSteps: List<String>,
    val estimatedMinutes: Int,
    val reflectionPrompt: String
)

enum class ThinkExerciseKind {
    VERIFY_CLAIMS,
    TWO_PERSPECTIVES,
    LOGIC_TRAP,
    FEYNMAN_EXPLAIN
}

@Immutable
data class ThinkExerciseSpec(
    val id: String,
    val lessonId: String,
    val categoryId: String,
    val kind: ThinkExerciseKind,
    val title: String,
    val context: String,
    val prompt: String,
    val promptsOrOptions: List<String>,
    val idealInsight: String,
    val estimatedMinutes: Int
)

@Immutable
data class GrowthActionRecord(
    val actionId: String,
    val pillar: GrowthPillar,
    val lessonId: String,
    val timestampEpochMs: Long,
    val note: String = ""
) {
    fun serialize(): String {
        val safeNote = note.replace("|", " ").replace("\n", " ").take(140)
        return "$actionId|${pillar.name}|$lessonId|$timestampEpochMs|$safeNote"
    }

    companion object {
        fun parseOrNull(raw: String): GrowthActionRecord? {
            val parts = raw.split("|", limit = 5)
            if (parts.size < 4) return null
            val actionId = parts[0].trim()
            val pillar = GrowthPillar.entries.firstOrNull { it.name == parts[1] } ?: return null
            val lessonId = parts[2].trim()
            val ts = parts[3].toLongOrNull() ?: return null
            val note = parts.getOrElse(4) { "" }
            if (actionId.isEmpty() || lessonId.isEmpty() || ts <= 0L) return null
            return GrowthActionRecord(
                actionId = actionId,
                pillar = pillar,
                lessonId = lessonId,
                timestampEpochMs = ts,
                note = note
            )
        }
    }
}

@Immutable
data class HeatmapDayCell(
    val dayOffsetFromToday: Int,
    val activityCount: Int,
    val isToday: Boolean
)
