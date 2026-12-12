package com.example.runtime

import com.example.connectivity.ConnectivityState
import com.example.connectivity.ConnectivityStatus
import com.example.core.architecture.CuyaModuleLayer
import com.example.core.architecture.ExpansionModuleDescriptor
import com.example.core.contracts.CompatibleConfigValueType
import com.example.core.contracts.FeatureConfigEntry
import com.example.identity.ConsentLedger
import com.example.identity.ConsentScope
import com.example.model.StoredActivityData
import com.example.model.UserProgressRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdaptiveRuntimeTest {

    @Test
    fun resourceBudgetPolicy_respectsOfflineMeteredAndBatteryConstraints() {
        val policy = ResourceBudgetPolicy(lowRamDevice = true, allowMeteredBackgroundSync = false)
        val wifi = ConnectivityState(status = ConnectivityStatus.CONNECTED, isMetered = false)
        val cellular = ConnectivityState(status = ConnectivityStatus.CONNECTED, isMetered = true)
        val offline = ConnectivityState(status = ConnectivityStatus.OFFLINE, isMetered = false)

        assertTrue(policy.shouldRunBackgroundSync(wifi, isBatteryLow = false, isPowerSaveMode = false))
        assertFalse(policy.shouldRunBackgroundSync(wifi, isBatteryLow = true, isPowerSaveMode = false))
        assertFalse(policy.shouldRunBackgroundSync(cellular, isBatteryLow = false, isPowerSaveMode = false))
        assertFalse(policy.shouldRunBackgroundSync(offline, isBatteryLow = false, isPowerSaveMode = false))
    }

    @Test
    fun conflictResolutionEngine_protectsCompletionScoresAndReflections() {
        val local = StoredActivityData(
            progress = mapOf(
                "di_01" to UserProgressRecord(
                    isCompleted = true,
                    bestQuizScore = 3,
                    reflectionNote = "Check source first",
                    updatedAtEpochMs = 1000L,
                ),
            ),
            bookmarks = mapOf("di_01" to 1000L),
        )
        val remote = StoredActivityData(
            progress = mapOf(
                "di_01" to UserProgressRecord(
                    isCompleted = false,
                    bestQuizScore = 2,
                    reflectionNote = null,
                    updatedAtEpochMs = 2000L,
                ),
                "lp_04" to UserProgressRecord(
                    isCompleted = true,
                    bestQuizScore = 3,
                    updatedAtEpochMs = 2500L,
                ),
            ),
            bookmarks = mapOf("lp_04" to 2500L),
        )

        val merged = ConflictResolutionEngine.mergeStoredActivity(local, remote)
        val di01 = merged.progress["di_01"]!!
        assertTrue(di01.isCompleted)
        assertEquals(3, di01.bestQuizScore)
        assertEquals("Check source first", di01.reflectionNote)
        assertEquals(2000L, di01.updatedAtEpochMs)
        assertTrue(merged.progress["lp_04"]!!.isCompleted)
        assertEquals(2, merged.bookmarks.size)
    }

    @Test
    fun localPerfMonitor_featureGate_and_schemaMigrationWorkDeterministically() {
        val monitor = LocalPerformanceMonitor(maxSamples = 5)
        monitor.record("catalog_preload", 45L, budgetMs = 250L)
        monitor.record("graph_build", 300L, budgetMs = 250L)
        val stats = monitor.summary()
        assertEquals(2, stats.sampleCount)
        assertEquals(300L, stats.maxDurationMs)
        assertEquals(1, stats.overBudgetCount)

        val module = ExpansionModuleDescriptor(
            moduleId = "research_lab",
            titleId = "Lab Riset",
            titleEn = "Research Lab",
            ownerLayer = CuyaModuleLayer.OPTIONAL_EXPANSION,
            minAppVersionCode = 1,
            requiresNetwork = true,
            requiresExplicitConsent = true,
            offlineFallbackAvailable = false,
        )
        val disabled = ProgressiveFeatureGate.evaluate(
            module = module,
            appVersionCode = 1,
            remoteConfigs = listOf(
                FeatureConfigEntry(key = "module.research_lab.enabled", valueType = CompatibleConfigValueType.BOOLEAN, rawValue = "false"),
            ),
            connectivity = ConnectivityState(ConnectivityStatus.CONNECTED),
            consentLedger = ConsentLedger().grant(ConsentScope.OPEN_KNOWLEDGE_NETWORK, "Opt in", 100L),
            grantedConsentScope = ConsentScope.OPEN_KNOWLEDGE_NETWORK,
        )
        assertFalse(disabled.isAvailable)

        val migrator = SchemaMigrationCoordinator(
            listOf(
                object : SchemaMigrationStep<Int> {
                    override val fromVersion = 1
                    override val toVersion = 2
                    override fun migrate(data: Int) = data + 10
                },
            ),
        )
        assertEquals(15, migrator.migrate(5, currentVersion = 1, targetVersion = 2).getOrThrow())
        assertTrue(migrator.migrate(5, currentVersion = 2, targetVersion = 1).isFailure)
    }
}
