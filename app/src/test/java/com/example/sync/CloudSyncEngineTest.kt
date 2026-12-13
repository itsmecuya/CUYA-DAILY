package com.example.sync

import com.example.identity.AccountIdentityMode
import com.example.identity.AccountSessionState
import com.example.identity.ConsentLedger
import com.example.identity.ConsentScope
import com.example.identity.ProviderAuthStatus
import com.example.model.StoredActivityData
import com.example.model.UserPreferences
import com.example.model.UserProgressRecord
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CloudSyncEngineTest {

    @Test
    fun syncEngine_blocksLocalOnlyMissingConsentAndQueuesOffline() = runBlocking {
        val coord = SyncEngineCoordinator(adapter = LocalSafNullSyncAdapter(), clockEpochMs = { 1_760_000_000_000L })

        val localOnly = coord.syncNow(
            session = AccountSessionState(mode = AccountIdentityMode.LOCAL_ONLY_NO_ACCOUNT),
            consentLedger = ConsentLedger(),
            isOnline = true,
            localPreferences = UserPreferences(),
            localActivity = StoredActivityData(),
        )
        assertEquals(CloudSyncStatus.DISABLED_LOCAL_ONLY, localOnly.status)

        val signedSession = AccountSessionState(
            mode = AccountIdentityMode.GOOGLE_OAUTH_USER_CONTROLLED,
            authStatus = ProviderAuthStatus.CONNECTED_USER_AUTHORIZED,
            subjectIdHash = "subject_hash_alice",
        )
        val noConsent = coord.syncNow(
            session = signedSession,
            consentLedger = ConsentLedger(),
            isOnline = true,
            localPreferences = UserPreferences(),
            localActivity = StoredActivityData(),
        )
        assertEquals(CloudSyncStatus.MISSING_CONSENT, noConsent.status)

        val consentLedger = ConsentLedger().grant(
            scope = ConsentScope.MULTI_DEVICE_SYNC,
            purposeSummary = "User opt-in sync",
            nowEpochMs = 1_760_000_000_000L,
        )
        val offline = coord.syncNow(
            session = signedSession,
            consentLedger = consentLedger,
            isOnline = false,
            localPreferences = UserPreferences(),
            localActivity = StoredActivityData(),
        )
        assertEquals(CloudSyncStatus.OFFLINE_QUEUED, offline.status)
        assertEquals(1, offline.pendingMutationsCount)

        val unconfigured = coord.syncNow(
            session = signedSession,
            consentLedger = consentLedger,
            isOnline = true,
            localPreferences = UserPreferences(),
            localActivity = StoredActivityData(),
        )
        assertEquals(CloudSyncStatus.OWNER_ACTION_REQUIRED, unconfigured.status)
    }

    @Test
    fun syncEngine_enforcesAccountIsolationAndMergesActivityWithoutLosingCompletions() = runBlocking {
        val remoteSnapshots = LinkedHashMap<String, CloudSyncSnapshot>()
        val inMemoryAdapter = object : CloudSyncAdapter {
            override val adapterId: String = "in_memory_test"
            override val isConfiguredInBuild: Boolean = true
            override suspend fun pullLatestSnapshot(accountKeyHash: String, authToken: String?): Result<CloudSyncSnapshot?> =
                Result.success(remoteSnapshots[accountKeyHash])

            override suspend fun pushSnapshot(snapshot: CloudSyncSnapshot, authToken: String?): Result<CloudSyncSnapshot> {
                remoteSnapshots[snapshot.accountKeyHash] = snapshot
                return Result.success(snapshot)
            }
        }

        val coord = SyncEngineCoordinator(adapter = inMemoryAdapter, clockEpochMs = { 1_760_000_050_000L })
        val consent = ConsentLedger().grant(
            scope = ConsentScope.MULTI_DEVICE_SYNC,
            purposeSummary = "Opt-in sync",
            nowEpochMs = 1_760_000_000_000L,
        )
        val aliceSession = AccountSessionState(
            mode = AccountIdentityMode.GOOGLE_OAUTH_USER_CONTROLLED,
            authStatus = ProviderAuthStatus.CONNECTED_USER_AUTHORIZED,
            subjectIdHash = "alice_sub_01",
        )
        val bobSession = AccountSessionState(
            mode = AccountIdentityMode.GOOGLE_OAUTH_USER_CONTROLLED,
            authStatus = ProviderAuthStatus.CONNECTED_USER_AUTHORIZED,
            subjectIdHash = "bob_sub_02",
        )
        val aliceKey = coord.computeAccountKeyHash("alice_sub_01")
        val bobKey = coord.computeAccountKeyHash("bob_sub_02")

        // Seed remote snapshot for Alice with lesson l2 completed
        remoteSnapshots[aliceKey] = CloudSyncSnapshot(
            accountKeyHash = aliceKey,
            revisionEpochMs = 1_760_000_010_000L,
            preferences = UserPreferences(),
            activity = StoredActivityData(
                progress = mapOf("l2" to UserProgressRecord(isCompleted = true, bestQuizScore = 4)),
            ),
        )

        // Local Alice has l1 completed; merge must keep BOTH l1 and l2 completed
        val synced = coord.syncNow(
            session = aliceSession,
            consentLedger = consent,
            isOnline = true,
            localPreferences = UserPreferences(),
            localActivity = StoredActivityData(
                progress = mapOf("l1" to UserProgressRecord(isCompleted = true, bestQuizScore = 3)),
            ),
        )
        assertEquals(CloudSyncStatus.SYNCED, synced.status)
        assertTrue(synced.mergedActivity?.progress?.get("l1")?.isCompleted == true)
        assertTrue(synced.mergedActivity?.progress?.get("l2")?.isCompleted == true)
        assertTrue(remoteSnapshots[aliceKey]?.activity?.progress?.get("l1")?.isCompleted == true)

        // Simulate cross-account snapshot leak from backend for Bob -> Coordinator rejects isolation mismatch
        remoteSnapshots[bobKey] = remoteSnapshots[aliceKey]!!
        val isolationFailure = coord.syncNow(
            session = bobSession,
            consentLedger = consent,
            isOnline = true,
            localPreferences = UserPreferences(),
            localActivity = StoredActivityData(),
        )
        assertEquals(CloudSyncStatus.ERROR, isolationFailure.status)
        assertTrue(isolationFailure.message.contains("isolation", ignoreCase = true))
    }

    @Test
    fun syncEngine_clearsPendingMutationsPerAccountOnDisconnectOrSwitch() {
        val coord = SyncEngineCoordinator(adapter = LocalSafNullSyncAdapter(), clockEpochMs = { 1_760_000_000_000L })
        coord.queueLocalMutation("alice_sub", "edit_1", 100L)
        coord.queueLocalMutation("bob_sub", "edit_2", 200L)
        assertEquals(2, coord.pendingQueueSnapshot().size)

        coord.clearPendingMutationsForSubject("alice_sub")
        assertEquals(1, coord.pendingQueueSnapshot().size)
        assertEquals(coord.computeAccountKeyHash("bob_sub"), coord.pendingQueueSnapshot().first().accountKeyHash)

        coord.clearAllPendingMutations()
        assertTrue(coord.pendingQueueSnapshot().isEmpty())
    }
}
