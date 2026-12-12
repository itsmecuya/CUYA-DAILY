package com.example.runtime

import com.example.connectivity.ConnectivityState
import com.example.core.architecture.ExpansionModuleDescriptor
import com.example.core.contracts.FeatureConfigEntry
import com.example.identity.ConsentLedger
import com.example.model.StoredActivityData
import com.example.model.UserProgressRecord
import com.example.updates.UpdateFrequencyPolicy
import kotlin.math.max

data class ResourceBudgetPolicy(
    val lowRamDevice: Boolean = true,
    val maxRecommendedCacheBytes: Long = 25L * 1024L * 1024L,
    val maxConcurrentBackgroundTasks: Int = 2,
    val frequencyPolicy: UpdateFrequencyPolicy = UpdateFrequencyPolicy.WIFI_UNMETERED_DAILY,
    val allowMeteredBackgroundSync: Boolean = false,
) {
    fun shouldRunBackgroundSync(
        connectivity: ConnectivityState,
        isBatteryLow: Boolean,
        isPowerSaveMode: Boolean,
    ): Boolean {
        if (!connectivity.isOnline) return false
        if (isBatteryLow || isPowerSaveMode) return false
        if (frequencyPolicy == UpdateFrequencyPolicy.MANUAL_ONLY) return false
        if (frequencyPolicy == UpdateFrequencyPolicy.WIFI_UNMETERED_DAILY &&
            connectivity.isMetered &&
            !allowMeteredBackgroundSync
        ) {
            return false
        }
        return true
    }
}

enum class ConflictResolutionStrategy {
    PREFER_LOCAL,
    PREFER_REMOTE,
    NEWEST_TIMESTAMP_WINS,
    MERGE_PROTECT_COMPLETION,
}

object ConflictResolutionEngine {
    fun resolveProgressRecord(
        local: UserProgressRecord?,
        remote: UserProgressRecord?,
        strategy: ConflictResolutionStrategy = ConflictResolutionStrategy.MERGE_PROTECT_COMPLETION,
    ): UserProgressRecord? {
        if (local == null) return remote
        if (remote == null) return local
        return when (strategy) {
            ConflictResolutionStrategy.PREFER_LOCAL -> local
            ConflictResolutionStrategy.PREFER_REMOTE -> remote
            ConflictResolutionStrategy.NEWEST_TIMESTAMP_WINS ->
                if (local.updatedAtEpochMs >= remote.updatedAtEpochMs) local else remote
            ConflictResolutionStrategy.MERGE_PROTECT_COMPLETION -> {
                val newer = if (local.updatedAtEpochMs >= remote.updatedAtEpochMs) local else remote
                val bestScore = listOfNotNull(local.bestQuizScore, remote.bestQuizScore).maxOrNull()
                UserProgressRecord(
                    isCompleted = local.isCompleted || remote.isCompleted,
                    bestQuizScore = bestScore,
                    selectedDecisionOptionId = newer.selectedDecisionOptionId
                        ?: local.selectedDecisionOptionId
                        ?: remote.selectedDecisionOptionId,
                    decisionDrivers = (local.decisionDrivers + remote.decisionDrivers).distinct(),
                    decisionReasoningNote = newer.decisionReasoningNote.ifBlank {
                        local.decisionReasoningNote.ifBlank { remote.decisionReasoningNote }
                    },
                    reflectionNote = newer.reflectionNote?.takeIf { it.isNotBlank() }
                        ?: local.reflectionNote?.takeIf { it.isNotBlank() }
                        ?: remote.reflectionNote,
                    updatedAtEpochMs = max(local.updatedAtEpochMs, remote.updatedAtEpochMs),
                )
            }
        }
    }

    fun mergeStoredActivity(
        local: StoredActivityData,
        remote: StoredActivityData,
        strategy: ConflictResolutionStrategy = ConflictResolutionStrategy.MERGE_PROTECT_COMPLETION,
    ): StoredActivityData {
        val allLessonIds = local.progress.keys + remote.progress.keys
        val mergedProgress = allLessonIds.mapNotNull { id ->
            resolveProgressRecord(local.progress[id], remote.progress[id], strategy)?.let { id to it }
        }.toMap()

        val mergedBookmarks = (local.bookmarks.keys + remote.bookmarks.keys).associateWith { key ->
            max(local.bookmarks[key] ?: 0L, remote.bookmarks[key] ?: 0L)
        }
        val mergedHistory = (local.history + remote.history)
            .distinctBy { Triple(it.id, it.lessonId, it.activityType) }
            .sortedByDescending { it.createdAtEpochMs }
            .take(200)
        val mergedReviewStates = (local.reviewStates.keys + remote.reviewStates.keys).associateWith { key ->
            val l = local.reviewStates[key]
            val r = remote.reviewStates[key]
            when {
                l == null -> r!!
                r == null -> l
                l.lastReviewedAtEpochMs >= r.lastReviewedAtEpochMs -> l
                else -> r
            }
        }
        val mergedReviewHistory = (local.reviewHistory + remote.reviewHistory)
            .distinctBy { Triple(it.id, it.lessonId, it.timestampEpochMs) }
            .sortedByDescending { it.timestampEpochMs }
            .take(200)
        val mergedSimulations = (local.decisionSimulations.keys + remote.decisionSimulations.keys).associateWith { key ->
            val l = local.decisionSimulations[key]
            val r = remote.decisionSimulations[key]
            when {
                l == null -> r!!
                r == null -> l
                l.updatedAtEpochMs >= r.updatedAtEpochMs -> l
                else -> r
            }
        }
        val mergedExperiments = (local.actionExperiments.keys + remote.actionExperiments.keys).associateWith { key ->
            val l = local.actionExperiments[key]
            val r = remote.actionExperiments[key]
            when {
                l == null -> r!!
                r == null -> l
                l.updatedAtEpochMs >= r.updatedAtEpochMs -> l
                else -> r
            }
        }
        val mergedActionHistory = (local.actionHistory + remote.actionHistory)
            .distinctBy { Triple(it.id, it.entityId, it.eventType) }
            .sortedByDescending { it.timestampEpochMs }
            .take(250)
        val mergedSkillRatings = (local.skillSelfRatings.keys + remote.skillSelfRatings.keys).associateWith { key ->
            max(local.skillSelfRatings[key] ?: 0, remote.skillSelfRatings[key] ?: 0)
        }
        val mergedProjects = (local.storedProjects.keys + remote.storedProjects.keys).associateWith { key ->
            val l = local.storedProjects[key]
            val r = remote.storedProjects[key]
            when {
                l == null -> r!!
                r == null -> l
                l.updatedAtEpochMs >= r.updatedAtEpochMs -> l
                else -> r
            }
        }
        val mergedGenSims = (local.storedSimulations.keys + remote.storedSimulations.keys).associateWith { key ->
            val l = local.storedSimulations[key]
            val r = remote.storedSimulations[key]
            when {
                l == null -> r!!
                r == null -> l
                l.updatedAtEpochMs >= r.updatedAtEpochMs -> l
                else -> r
            }
        }
        val mergedVaultNotes = (local.vaultNotes + remote.vaultNotes)
            .groupBy { it.id }
            .values
            .map { candidates -> candidates.maxBy { it.updatedAtEpochMs } }
            .sortedByDescending { it.updatedAtEpochMs }
            .take(300)
        val mergedCalibrations = (local.calibrationEntries + remote.calibrationEntries)
            .groupBy { it.id }
            .values
            .map { candidates -> candidates.maxBy { it.resolvedAtEpochMs ?: it.createdAtEpochMs } }
            .sortedByDescending { it.createdAtEpochMs }
            .take(300)
        val mergedGroupSessions = (local.groupSessions + remote.groupSessions)
            .distinctBy { it.id }
            .sortedByDescending { it.createdAtEpochMs }
            .take(100)
        val mergedCreatorDrafts = (local.creatorDrafts + remote.creatorDrafts)
            .groupBy { it.id }
            .values
            .map { candidates -> candidates.maxBy { it.updatedAtEpochMs } }
            .sortedByDescending { it.updatedAtEpochMs }
            .take(100)
        val mergedBenchmarks = (local.benchmarkSnapshots + remote.benchmarkSnapshots)
            .distinctBy { it.id }
            .sortedByDescending { it.recordedAtEpochMs }
            .take(100)
        val mergedDomainEvents = (local.domainEvents + remote.domainEvents)
            .distinctBy { it.eventId }
            .sortedByDescending { it.timestampEpochMs }
            .take(250)

        return StoredActivityData(
            progress = mergedProgress,
            bookmarks = mergedBookmarks,
            history = mergedHistory,
            reviewStates = mergedReviewStates,
            reviewHistory = mergedReviewHistory,
            decisionSimulations = mergedSimulations,
            actionExperiments = mergedExperiments,
            actionHistory = mergedActionHistory,
            skillSelfRatings = mergedSkillRatings,
            storedProjects = mergedProjects,
            storedSimulations = mergedGenSims,
            vaultNotes = mergedVaultNotes,
            calibrationEntries = mergedCalibrations,
            groupSessions = mergedGroupSessions,
            creatorDrafts = mergedCreatorDrafts,
            benchmarkSnapshots = mergedBenchmarks,
            domainEvents = mergedDomainEvents,
        )
    }
}

data class LocalPerformanceSample(
    val operationTag: String,
    val durationMs: Long,
    val budgetMs: Long,
    val withinBudget: Boolean,
)

data class LocalPerformanceSummary(
    val sampleCount: Int,
    val maxDurationMs: Long,
    val averageDurationMs: Long,
    val overBudgetCount: Int,
)

/**
 * Strictly local, in-memory latency monitor without PII, device IDs, or network export.
 */
class LocalPerformanceMonitor(
    private val maxSamples: Int = 100,
) {
    private val samples = ArrayDeque<LocalPerformanceSample>()

    @Synchronized
    fun record(operationTag: String, durationMs: Long, budgetMs: Long = 250L) {
        val safeDuration = durationMs.coerceAtLeast(0L)
        if (samples.size >= maxSamples) {
            samples.removeFirst()
        }
        samples.addLast(
            LocalPerformanceSample(
                operationTag = operationTag.trim().ifBlank { "op" },
                durationMs = safeDuration,
                budgetMs = budgetMs.coerceAtLeast(1L),
                withinBudget = safeDuration <= budgetMs,
            ),
        )
    }

    @Synchronized
    fun summary(): LocalPerformanceSummary {
        if (samples.isEmpty()) {
            return LocalPerformanceSummary(0, 0L, 0L, 0)
        }
        val maxDur = samples.maxOf { it.durationMs }
        val avgDur = samples.map { it.durationMs }.average().toLong()
        val breaches = samples.count { !it.withinBudget }
        return LocalPerformanceSummary(
            sampleCount = samples.size,
            maxDurationMs = maxDur,
            averageDurationMs = avgDur,
            overBudgetCount = breaches,
        )
    }
}

data class FeatureGateDecision(
    val moduleId: String,
    val isAvailable: Boolean,
    val explanationId: String,
    val explanationEn: String,
)

object ProgressiveFeatureGate {
    fun evaluate(
        module: ExpansionModuleDescriptor,
        appVersionCode: Int,
        remoteConfigs: List<FeatureConfigEntry>,
        connectivity: ConnectivityState,
        consentLedger: ConsentLedger,
        grantedConsentScope: com.example.identity.ConsentScope? = null,
    ): FeatureGateDecision {
        val configKey = "module.${module.moduleId}.enabled"
        val matchingConfig = remoteConfigs.find { it.key == configKey && it.isCompatibleWithApp(appVersionCode) }
        val explicitlyDisabledByConfig = matchingConfig != null && matchingConfig.rawValue == "false"

        return when {
            appVersionCode < module.minAppVersionCode -> FeatureGateDecision(
                moduleId = module.moduleId,
                isAvailable = false,
                explanationId = "Memerlukan pembaruan APK versi >= ${module.minAppVersionCode}.",
                explanationEn = "Requires APK versionCode >= ${module.minAppVersionCode}.",
            )
            explicitlyDisabledByConfig -> FeatureGateDecision(
                moduleId = module.moduleId,
                isAvailable = false,
                explanationId = "Fitur dinonaktifkan sementara oleh konfigurasi kompatibel.",
                explanationEn = "Feature paused by compatible remote configuration.",
            )
            module.requiresExplicitConsent &&
                (grantedConsentScope == null || !consentLedger.hasActiveConsent(grantedConsentScope)) -> FeatureGateDecision(
                moduleId = module.moduleId,
                isAvailable = false,
                explanationId = "Memerlukan persetujuan eksplisit pengguna terlebih dahulu.",
                explanationEn = "Requires explicit user consent first.",
            )
            module.requiresNetwork && !connectivity.isOnline && !module.offlineFallbackAvailable -> FeatureGateDecision(
                moduleId = module.moduleId,
                isAvailable = false,
                explanationId = "Memerlukan koneksi internet aktif.",
                explanationEn = "Requires an active internet connection.",
            )
            else -> FeatureGateDecision(
                moduleId = module.moduleId,
                isAvailable = true,
                explanationId = "Tersedia dan siap dijalankan secara lokal.",
                explanationEn = "Available and ready for local execution.",
            )
        }
    }
}

interface SchemaMigrationStep<T> {
    val fromVersion: Int
    val toVersion: Int
    fun migrate(data: T): T
}

class SchemaMigrationCoordinator<T>(
    private val steps: List<SchemaMigrationStep<T>>,
) {
    fun migrate(initialData: T, currentVersion: Int, targetVersion: Int): Result<T> = runCatching {
        require(currentVersion <= targetVersion) {
            "Downgrade from v$currentVersion to v$targetVersion is not supported automatically."
        }
        var version = currentVersion
        var data = initialData
        while (version < targetVersion) {
            val nextStep = steps.find { it.fromVersion == version && it.toVersion > version && it.toVersion <= targetVersion }
                ?: error("No migration path from v$version toward v$targetVersion")
            data = nextStep.migrate(data)
            version = nextStep.toVersion
        }
        data
    }
}
