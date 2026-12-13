package com.example.sync

import android.app.Activity
import android.content.Context
import android.content.Intent
import com.example.identity.AccountIdentityMode
import com.example.identity.AccountSessionState
import com.example.identity.ConsentLedger
import com.example.identity.ConsentScope
import com.example.identity.DRIVE_APPDATA_OAUTH_SCOPE
import com.example.identity.DRIVE_APPDATA_VAULT_PROVIDER_ID
import com.example.identity.DriveAuthorizationGatewayResult
import com.example.identity.DriveAuthorizationOutcome
import com.example.identity.DriveTokenHealth
import com.example.identity.GoogleDriveAuthorizationCoordinator
import com.example.identity.GoogleDriveAuthorizationGateway
import com.example.identity.InMemoryTokenVault
import com.example.identity.ProviderAuthStatus
import com.example.identity.StoredTokenMetadata
import com.example.identity.validateDriveRequestedScopes
import com.example.integrations.CUYA_BACKUP_SCHEMA_VERSION
import com.example.integrations.CuyaBackupEnvelope
import com.example.integrations.MAX_BACKUP_SIZE_BYTES
import com.example.integrations.computeBackupEnvelopeChecksum
import com.example.integrations.encodeCuyaBackup
import com.example.model.AppLanguage
import com.example.model.StoredActivityData
import com.example.model.UserPreferences
import com.example.model.UserProgressRecord
import com.example.model.VaultNoteRecord
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class GoogleDriveAppDataTest {

    private val testClientId = "1234567890-cuyaowner.apps.googleusercontent.com"
    private val json = Json { ignoreUnknownKeys = true }

    private fun signedInSession(
        subjectHash: String = "sub_hash_alice_001",
        alias: String = "Alice",
        now: Long = 1_760_000_000_000L,
    ): AccountSessionState = AccountSessionState(
        mode = AccountIdentityMode.GOOGLE_OAUTH_USER_CONTROLLED,
        authStatus = ProviderAuthStatus.CONNECTED_USER_AUTHORIZED,
        subjectIdHash = subjectHash,
        displayAlias = alias,
        emailHint = "al***@example.com",
        expiresAtEpochMs = now + 3_600_000L,
    )

    private fun driveConsentLedger(now: Long = 1_760_000_000_000L): ConsentLedger = ConsentLedger()
        .grant(ConsentScope.GOOGLE_IDENTITY_PROFILE, "Profile", now)
        .grant(ConsentScope.GOOGLE_DRIVE_APPDATA, "Drive appDataFolder", now)

    private class FakeDriveGateway(
        var nextRequestResult: suspend () -> DriveAuthorizationGatewayResult = {
            DriveAuthorizationGatewayResult.Authorized(
                accessToken = "ya29.drive_appdata_test_token",
                grantedScopes = setOf(DRIVE_APPDATA_OAUTH_SCOPE),
            )
        },
        var nextParseResult: () -> DriveAuthorizationGatewayResult = {
            DriveAuthorizationGatewayResult.Authorized(
                accessToken = "ya29.drive_appdata_resolved_token",
                grantedScopes = setOf(DRIVE_APPDATA_OAUTH_SCOPE),
            )
        },
    ) : GoogleDriveAuthorizationGateway {
        val capturedScopes = ArrayList<List<String>>()
        override suspend fun requestAuthorization(
            activityContext: Context?,
            requestedScopes: List<String>,
        ): DriveAuthorizationGatewayResult {
            capturedScopes += requestedScopes
            return nextRequestResult()
        }

        override fun parseResolutionResult(
            activityContext: Context?,
            resultCode: Int,
            data: Intent?,
        ): DriveAuthorizationGatewayResult {
            if (resultCode == Activity.RESULT_CANCELED) return DriveAuthorizationGatewayResult.Cancelled
            return nextParseResult()
        }
    }

    private data class RecordedHttpCall(
        val method: String,
        val url: String,
        val bearerToken: String,
        val contentType: String?,
        val bodyText: String?,
    )

    private class FakeDriveHttpTransport(
        private val handler: (RecordedHttpCall) -> DriveHttpResponse,
    ) : DriveHttpTransport {
        val calls = ArrayList<RecordedHttpCall>()
        override fun execute(
            method: String,
            url: String,
            bearerToken: String,
            contentType: String?,
            bodyBytes: ByteArray?,
            maxResponseBytes: Int,
        ): DriveHttpResponse {
            val call = RecordedHttpCall(
                method = method,
                url = url,
                bearerToken = bearerToken,
                contentType = contentType,
                bodyText = bodyBytes?.toString(Charsets.UTF_8),
            )
            calls += call
            return handler(call)
        }
    }

    private fun buildStack(
        nowClock: () -> Long = { 1_760_000_000_000L },
        isSupported: () -> Boolean = { true },
        gateway: FakeDriveGateway = FakeDriveGateway(),
        transport: DriveHttpTransport,
        clientId: String = testClientId,
    ): Triple<GoogleDriveAuthorizationCoordinator, GoogleDriveAppDataContractAdapter, DriveBackupCoordinator> {
        val vault = InMemoryTokenVault()
        val auth = GoogleDriveAuthorizationCoordinator(
            webClientId = clientId,
            tokenVault = vault,
            gateway = gateway,
            isPlayServicesSupported = isSupported,
            clockEpochMs = nowClock,
        )
        val adapter = GoogleDriveAppDataContractAdapter(
            isDriveAppDataProvisionedInBuild = true,
            transport = transport,
        )
        val coord = DriveBackupCoordinator(
            authCoordinator = auth,
            driveAdapter = adapter,
            isPlayServicesSupported = isSupported,
            clockEpochMs = nowClock,
        )
        return Triple(auth, adapter, coord)
    }

    // 1. Auth success
    @Test
    fun driveAuth_successSealsScopedTokenAndListsExistingBackups() = runBlocking {
        val now = 1_760_000_000_000L
        val session = signedInSession(now = now)
        val gateway = FakeDriveGateway()
        val transport = FakeDriveHttpTransport { call ->
            assertTrue(call.url.contains("spaces=appDataFolder"))
            assertEquals("Bearer ya29.drive_appdata_test_token", "Bearer ${call.bearerToken}")
            DriveHttpResponse(200, """{"files":[]}""")
        }
        val (auth, _, coord) = buildStack(nowClock = { now }, gateway = gateway, transport = transport)

        val outcome = coord.authorizeDrive(
            activityContext = null,
            session = session,
            consentLedger = driveConsentLedger(now),
            isOnline = true,
        )

        assertTrue(outcome is DriveBackupActionOutcome.AuthorizedAndRefreshed)
        assertEquals(DriveBackupStatus.CONNECTED, coord.state.value.status)
        assertEquals(DriveTokenHealth.AUTHORIZED_ACTIVE, auth.inspectTokenHealth(session))
        assertEquals(listOf(listOf(DRIVE_APPDATA_OAUTH_SCOPE)), gateway.capturedScopes)
    }

    // 2. Auth cancel
    @Test
    fun driveAuth_cancelledByUserDoesNotGrantConsentOrSealToken() = runBlocking {
        val now = 1_760_000_000_000L
        val session = signedInSession(now = now)
        val gateway = FakeDriveGateway(nextRequestResult = { DriveAuthorizationGatewayResult.Cancelled })
        val transport = FakeDriveHttpTransport { error("HTTP should not run when cancelled") }
        val (auth, _, coord) = buildStack(nowClock = { now }, gateway = gateway, transport = transport)

        val outcome = coord.authorizeDrive(
            activityContext = null,
            session = session,
            consentLedger = ConsentLedger().grant(ConsentScope.GOOGLE_IDENTITY_PROFILE, "Profile", now),
            isOnline = true,
            allowConsentGrantOnSuccess = true,
        )

        assertTrue(outcome is DriveBackupActionOutcome.NeedsAttention)
        assertEquals(DriveBackupStatus.READY_FOR_AUTHORIZATION, coord.state.value.status)
        assertEquals(DriveTokenHealth.NOT_AUTHORIZED, auth.inspectTokenHealth(session))

        // Also test resolution Activity.RESULT_CANCELED
        val resOutcome = coord.completeAuthorizationResolution(
            activityContext = null,
            session = session,
            consentLedger = ConsentLedger(),
            resultCode = Activity.RESULT_CANCELED,
            data = null,
        )
        assertTrue(resOutcome is DriveBackupActionOutcome.NeedsAttention)
        assertEquals(DriveTokenHealth.NOT_AUTHORIZED, auth.inspectTokenHealth(session))
    }

    // 3. Consent revoked (in-app revocation & HTTP 401/403 revocation)
    @Test
    fun driveAuth_consentRevokedByUserAndHttp401RevokesTokenSafely() = runBlocking {
        val now = 1_760_000_000_000L
        val session = signedInSession(now = now)
        var return401 = false
        val transport = FakeDriveHttpTransport { call ->
            if (return401) {
                DriveHttpResponse(401, """{"error":{"code":401,"message":"Invalid Credentials"}}""")
            } else if (call.method == "GET") {
                DriveHttpResponse(200, """{"files":[]}""")
            } else {
                error("Unexpected call")
            }
        }
        val (auth, _, coord) = buildStack(nowClock = { now }, transport = transport)

        coord.authorizeDrive(null, session, driveConsentLedger(now), isOnline = true)
        assertEquals(DriveTokenHealth.AUTHORIZED_ACTIVE, auth.inspectTokenHealth(session))

        // HTTP 401 must immediately revoke Keystore token and transition to CONSENT_REVOKED
        return401 = true
        val res401 = coord.refreshBackupList(session, driveConsentLedger(now), isOnline = true)
        assertTrue(res401 is DriveBackupActionOutcome.NeedsAttention)
        assertEquals(DriveBackupStatus.CONSENT_REVOKED, coord.state.value.status)
        assertEquals(DriveTokenHealth.REVOKED, auth.inspectTokenHealth(session))

        // Explicit in-app consent revocation also yields CONSENT_REVOKED
        val revokedLedger = driveConsentLedger(now).revoke(ConsentScope.GOOGLE_DRIVE_APPDATA, nowEpochMs = now + 1000L)
        coord.refreshStatus(session, revokedLedger, isOnline = true)
        assertEquals(DriveBackupStatus.CONSENT_REVOKED, coord.state.value.status)
    }

    // 4. Unsupported device
    @Test
    fun driveAuth_unsupportedDeviceReturnsUnsupportedStatusCleanly() = runBlocking {
        val now = 1_760_000_000_000L
        val session = signedInSession(now = now)
        val transport = FakeDriveHttpTransport { error("Should not hit network on unsupported device") }
        val (_, _, coord) = buildStack(
            nowClock = { now },
            isSupported = { false },
            transport = transport,
        )

        val state = coord.refreshStatus(session, driveConsentLedger(now), isOnline = true)
        assertEquals(DriveBackupStatus.UNSUPPORTED, state.status)

        val authAttempt = coord.authorizeDrive(null, session, driveConsentLedger(now), isOnline = true)
        assertTrue(authAttempt is DriveBackupActionOutcome.NeedsAttention)
        assertEquals(DriveBackupStatus.UNSUPPORTED, coord.state.value.status)
        assertTrue(transport.calls.isEmpty())
    }

    // 5. Missing authorization
    @Test
    fun driveBackup_missingAuthorizationBlocksAllCloudActionsCleanly() = runBlocking {
        val now = 1_760_000_000_000L
        val session = signedInSession(now = now)
        val transport = FakeDriveHttpTransport { error("No HTTP calls permitted without token") }
        val (_, adapter, coord) = buildStack(nowClock = { now }, transport = transport)

        val backupRes = coord.backupNow(session, driveConsentLedger(now), true, UserPreferences(), StoredActivityData())
        assertTrue(backupRes is DriveBackupActionOutcome.NeedsAttention)
        assertEquals(DriveBackupStatus.AUTHORIZATION_REQUIRED, coord.state.value.status)

        val restoreRes = coord.prepareRestoreFromCloud(session, driveConsentLedger(now), true)
        assertTrue(restoreRes is DriveBackupActionOutcome.NeedsAttention)
        assertEquals(DriveBackupStatus.AUTHORIZATION_REQUIRED, coord.state.value.status)

        val directRes = adapter.listAppDataBackups("acct1234", authToken = "")
        assertTrue(directRes.isFailure)
        assertEquals(DriveErrorCategory.AUTH_REVOKED_OR_EXPIRED, (directRes.exceptionOrNull() as DriveOperationException).category)
        assertTrue(transport.calls.isEmpty())
    }

    // 6. Backup upload success (create POST + update PATCH + canonical SHA-256 appProperties)
    @Test
    fun driveBackup_uploadSuccessCreatesAndUpdatesWithSha256AppProperties() = runBlocking {
        val now = 1_760_000_000_000L
        val session = signedInSession(now = now)
        var storedRemoteFile: DriveBackupFileMetadata? = null
        var storedRemoteBody = ""
        val transport = FakeDriveHttpTransport { call ->
            when {
                call.method == "GET" && call.url.contains("spaces=appDataFolder") -> {
                    val filesJson = if (storedRemoteFile == null) {
                        "[]"
                    } else {
                        val propsJson = json.encodeToString(
                            kotlinx.serialization.builtins.MapSerializer(
                                kotlinx.serialization.serializer<String>(),
                                kotlinx.serialization.serializer<String>(),
                            ),
                            storedRemoteFile!!.appProperties,
                        )
                        """[{"id":"${storedRemoteFile!!.id}","name":"${storedRemoteFile!!.name}","size":"${storedRemoteFile!!.sizeBytes}","modifiedTime":"2026-12-13T00:00:00Z","appProperties":$propsJson}]"""
                    }
                    DriveHttpResponse(200, """{"files":$filesJson}""")
                }
                call.method == "POST" && call.url.contains("/upload/drive/v3/files") -> {
                    val parts = call.bodyText!!.split("\r\n\r\n")
                    val metaObj = json.parseToJsonElement(parts[1].substringBefore("\r\n--")).jsonObject
                    val payloadPart = parts[2].substringBefore("\r\n--")
                    storedRemoteBody = payloadPart
                    val sha = metaObj["appProperties"]!!.jsonObject["sha256"]!!.jsonPrimitive.content
                    val prefix = metaObj["appProperties"]!!.jsonObject["accountKeyPrefix"]!!.jsonPrimitive.content
                    val name = metaObj["name"]!!.jsonPrimitive.content
                    storedRemoteFile = DriveBackupFileMetadata(
                        id = "drive_file_12345678",
                        name = name,
                        sizeBytes = payloadPart.toByteArray().size.toLong(),
                        modifiedTimeIso = "2026-12-13T00:00:00Z",
                        appProperties = mapOf("sha256" to sha, "accountKeyPrefix" to prefix),
                    )
                    DriveHttpResponse(
                        200,
                        """{"id":"drive_file_12345678","name":"$name","size":"${storedRemoteBody.length}","modifiedTime":"2026-12-13T00:00:00Z","appProperties":{"sha256":"$sha","accountKeyPrefix":"$prefix"}}""",
                    )
                }
                call.method == "PATCH" && call.url.contains("/upload/drive/v3/files/drive_file_12345678") -> {
                    val parts = call.bodyText!!.split("\r\n\r\n")
                    val metaObj = json.parseToJsonElement(parts[1].substringBefore("\r\n--")).jsonObject
                    val payloadPart = parts[2].substringBefore("\r\n--")
                    storedRemoteBody = payloadPart
                    val sha = metaObj["appProperties"]!!.jsonObject["sha256"]!!.jsonPrimitive.content
                    DriveHttpResponse(
                        200,
                        """{"id":"drive_file_12345678","name":"${storedRemoteFile!!.name}","size":"${payloadPart.length}","modifiedTime":"2026-12-13T01:00:00Z","appProperties":{"sha256":"$sha","accountKeyPrefix":"${storedRemoteFile!!.accountKeyPrefix}"}}""",
                    )
                }
                else -> error("Unexpected HTTP call: $call")
            }
        }
        val (_, _, coord) = buildStack(nowClock = { now }, transport = transport)

        coord.authorizeDrive(null, session, driveConsentLedger(now), isOnline = true)

        val prefs = UserPreferences(language = AppLanguage.EN, learnerName = "Alice")
        val act = StoredActivityData(progress = mapOf("di_01" to UserProgressRecord(isCompleted = true, bestQuizScore = 4)))
        val firstUpload = coord.backupNow(session, driveConsentLedger(now), isOnline = true, prefs, act)
        assertTrue(firstUpload is DriveBackupActionOutcome.BackupUploaded)
        val firstReport = (firstUpload as DriveBackupActionOutcome.BackupUploaded).report
        assertFalse(firstReport.isUpdate)
        assertEquals(64, firstReport.contentSha256Hex.length)
        assertEquals(DriveBackupStatus.BACKUP_AVAILABLE, coord.state.value.status)
        assertTrue(coord.state.value.lastIntegrityVerified)
        assertNotNull(coord.state.value.latestBackup)

        // Second upload updates existing file via PATCH instead of duplicating
        val secondUpload = coord.backupNow(session, driveConsentLedger(now), isOnline = true, prefs, act)
        assertTrue(secondUpload is DriveBackupActionOutcome.BackupUploaded)
        assertTrue((secondUpload as DriveBackupActionOutcome.BackupUploaded).report.isUpdate)
    }

    // 7, 8, 21. Download success + Confirm gate + Restore success
    @Test
    fun driveRestore_requiresExplicitConfirmationBeforeOverwritingAndRestoresCleanly() = runBlocking {
        val now = 1_760_000_000_000L
        val session = signedInSession(now = now)
        val cloudPrefs = UserPreferences(language = AppLanguage.EN, learnerName = "CloudAlice", onboardingCompleted = true)
        val cloudAct = StoredActivityData(
            progress = mapOf("di_02" to UserProgressRecord(isCompleted = true, bestQuizScore = 5)),
            vaultNotes = listOf(VaultNoteRecord(id = "vn_cloud", title = "Cloud Note", body = "Verified body")),
        )
        val cloudEnvelopeJson = encodeCuyaBackup(cloudPrefs, cloudAct, exportedAtEpochMs = now)
        val localPrefsInitial = UserPreferences(learnerName = "LocalAlice", onboardingCompleted = true)
        val localActInitial = StoredActivityData(bookmarks = mapOf("local_01" to 123L))

        var localPrefs = localPrefsInitial
        var localAct = localActInitial

        val expectedAcctKey = SyncEngineCoordinator().computeAccountKeyHash(session.subjectIdHash!!)
        val (_, adapter, coord) = buildStack(
            nowClock = { now },
            transport = FakeDriveHttpTransport { call ->
                val acctPrefix = "cuya_sync_acct:${session.subjectIdHash}"
                when {
                    call.method == "GET" && call.url.contains("spaces=appDataFolder") -> {
                        val env = com.example.integrations.decodeAndValidateBackup(cloudEnvelopeJson).getOrThrow()
                        val sha = computeBackupEnvelopeChecksum(env)
                        DriveHttpResponse(
                            200,
                            """{"files":[{"id":"drive_file_cloud99","name":"cuya_daily_backup_${expectedAcctKey.take(16)}.json","size":"${cloudEnvelopeJson.length}","modifiedTime":"2026-12-13T00:00:00Z","appProperties":{"sha256":"$sha","accountKeyPrefix":"${expectedAcctKey.take(16)}"}}]}""",
                        )
                    }
                    call.method == "GET" && call.url.contains("files/drive_file_cloud99?alt=media") -> {
                        DriveHttpResponse(200, cloudEnvelopeJson)
                    }
                    else -> error("Unexpected call: $call ($acctPrefix)")
                }
            },
        )
        assertNotNull(adapter)
        coord.authorizeDrive(null, session, driveConsentLedger(now), isOnline = true)

        // Download & verify first — MUST NOT mutate localPrefs or localAct yet
        val prep = coord.prepareRestoreFromCloud(session, driveConsentLedger(now), isOnline = true)
        assertTrue(prep is DriveBackupActionOutcome.RestorePrepared)
        assertEquals(DriveBackupStatus.RESTORE_REQUIRES_CONFIRMATION, coord.state.value.status)
        assertNotNull(coord.state.value.pendingRestore)
        assertEquals("LocalAlice", localPrefs.learnerName)
        assertTrue(localAct.bookmarks.containsKey("local_01"))

        // Dismiss preserves local data and returns to BACKUP_AVAILABLE
        coord.dismissPendingRestore()
        assertNull(coord.state.value.pendingRestore)
        assertEquals(DriveBackupStatus.BACKUP_AVAILABLE, coord.state.value.status)
        assertEquals("LocalAlice", localPrefs.learnerName)

        // Re-prepare & explicitly confirm restore -> applies verified cloud state
        coord.prepareRestoreFromCloud(session, driveConsentLedger(now), isOnline = true)
        val confirmed = coord.confirmRestorePendingBackup(session) { env ->
            localPrefs = env.preferences
            localAct = env.activity
        }
        assertTrue(confirmed is DriveBackupActionOutcome.RestoreConfirmed)
        assertEquals("CloudAlice", localPrefs.learnerName)
        assertTrue(localAct.progress["di_02"]?.isCompleted == true)
        assertEquals("vn_cloud", localAct.vaultNotes.first().id)
        assertNull(coord.state.value.pendingRestore)
    }

    // 9. Invalid backup rejection
    @Test
    fun driveRestore_rejectsMalformedJsonOrWrongAppNamePreservingLocal() = runBlocking {
        val now = 1_760_000_000_000L
        val session = signedInSession(now = now)
        var payloadToReturn = """{"app":"NOT_CUYA","schemaVersion":1,"exportedAtEpochMs":100}"""
        val transport = FakeDriveHttpTransport { call ->
            when {
                call.url.contains("spaces=appDataFolder") ->
                    DriveHttpResponse(200, """{"files":[{"id":"drive_file_bad_01","name":"cuya_daily_backup_x.json","size":"60","modifiedTime":"2026-12-13T00:00:00Z"}]}""")
                call.url.contains("alt=media") -> DriveHttpResponse(200, payloadToReturn)
                else -> error("Unexpected $call")
            }
        }
        val (_, _, coord) = buildStack(nowClock = { now }, transport = transport)
        coord.authorizeDrive(null, session, driveConsentLedger(now), isOnline = true)

        val target = DriveBackupFileMetadata(id = "drive_file_bad_01", name = "cuya_daily_backup_x.json", sizeBytes = 60)
        val wrongApp = coord.prepareRestoreFromCloud(session, driveConsentLedger(now), true, target)
        assertTrue(wrongApp is DriveBackupActionOutcome.NeedsAttention)
        assertEquals(DriveBackupStatus.ERROR, coord.state.value.status)
        assertNull(coord.state.value.pendingRestore)

        payloadToReturn = "{broken-json"
        val malformed = coord.prepareRestoreFromCloud(session, driveConsentLedger(now), true, target)
        assertTrue(malformed is DriveBackupActionOutcome.NeedsAttention)
        assertEquals(DriveBackupStatus.ERROR, coord.state.value.status)
        assertNull(coord.state.value.pendingRestore)
    }

    // 10. SHA-256 mismatch rejection
    @Test
    fun driveRestore_rejectsSha256BodyAndMetadataTampering() = runBlocking {
        val now = 1_760_000_000_000L
        val session = signedInSession(now = now)
        val encoded = encodeCuyaBackup(UserPreferences(learnerName = "OriginalName"), StoredActivityData(), now)
        val tamperedBody = encoded.replace("OriginalName", "HackedName")

        var serveTamperedBody = true
        val transport = FakeDriveHttpTransport { call ->
            when {
                call.url.contains("spaces=appDataFolder") -> DriveHttpResponse(200, """{"files":[]}""")
                call.url.contains("alt=media") -> DriveHttpResponse(200, if (serveTamperedBody) tamperedBody else encoded)
                else -> error("Unexpected $call")
            }
        }
        val (_, _, coord) = buildStack(nowClock = { now }, transport = transport)
        coord.authorizeDrive(null, session, driveConsentLedger(now), isOnline = true)

        val metaBadBody = DriveBackupFileMetadata(id = "drive_file_sha_1", name = "b.json", sizeBytes = 100)
        val res1 = coord.prepareRestoreFromCloud(session, driveConsentLedger(now), true, metaBadBody)
        assertTrue(res1 is DriveBackupActionOutcome.NeedsAttention)
        assertEquals(DriveBackupStatus.ERROR, coord.state.value.status)
        assertTrue(coord.state.value.statusMessage.contains("integrity", ignoreCase = true) ||
            coord.state.value.statusMessage.contains("checksum", ignoreCase = true))

        // Valid body checksum, but appProperties.sha256 was altered
        serveTamperedBody = false
        val metaBadProp = DriveBackupFileMetadata(
            id = "drive_file_sha_2",
            name = "b.json",
            sizeBytes = 100,
            appProperties = mapOf("sha256" to "f".repeat(64)),
        )
        val res2 = coord.prepareRestoreFromCloud(session, driveConsentLedger(now), true, metaBadProp)
        assertTrue(res2 is DriveBackupActionOutcome.NeedsAttention)
        assertEquals(DriveBackupStatus.ERROR, coord.state.value.status)
        assertTrue(coord.state.value.statusMessage.contains("SHA-256", ignoreCase = true))
    }

    // 11. Schema version mismatch rejection
    @Test
    fun driveRestore_rejectsUnsupportedSchemaVersion() = runBlocking {
        val now = 1_760_000_000_000L
        val session = signedInSession(now = now)
        val transport = FakeDriveHttpTransport { call ->
            when {
                call.url.contains("spaces=appDataFolder") -> DriveHttpResponse(200, """{"files":[]}""")
                call.url.contains("alt=media") -> DriveHttpResponse(200, """{"app":"CUYA DAILY","schemaVersion":99,"exportedAtEpochMs":1000}""")
                else -> error("Unexpected $call")
            }
        }
        val (_, _, coord) = buildStack(nowClock = { now }, transport = transport)
        coord.authorizeDrive(null, session, driveConsentLedger(now), isOnline = true)

        val res = coord.prepareRestoreFromCloud(
            session,
            driveConsentLedger(now),
            true,
            DriveBackupFileMetadata(id = "drive_schema_99", name = "b.json"),
        )
        assertTrue(res is DriveBackupActionOutcome.NeedsAttention)
        assertEquals(DriveBackupStatus.ERROR, coord.state.value.status)
        assertNull(coord.state.value.pendingRestore)
    }

    // 12. Empty backup handling
    @Test
    fun driveBackup_handlesEmptyFileAndEmptyAppDataFolderListCleanly() = runBlocking {
        val now = 1_760_000_000_000L
        val session = signedInSession(now = now)
        val transport = FakeDriveHttpTransport { call ->
            when {
                call.url.contains("spaces=appDataFolder") -> DriveHttpResponse(200, """{"files":[]}""")
                call.url.contains("alt=media") -> DriveHttpResponse(200, "   ")
                else -> error("Unexpected $call")
            }
        }
        val (_, _, coord) = buildStack(nowClock = { now }, transport = transport)
        coord.authorizeDrive(null, session, driveConsentLedger(now), isOnline = true)

        // Restore when no files exist returns clean NeedsAttention(CONNECTED)
        val noFiles = coord.prepareRestoreFromCloud(session, driveConsentLedger(now), true, targetFile = null)
        assertTrue(noFiles is DriveBackupActionOutcome.NeedsAttention)
        assertEquals(DriveBackupStatus.CONNECTED, coord.state.value.status)

        // Restore of an explicit blank remote file fails safely with ERROR
        val blankFile = coord.prepareRestoreFromCloud(
            session,
            driveConsentLedger(now),
            true,
            targetFile = DriveBackupFileMetadata(id = "drive_empty_01", name = "empty.json"),
        )
        assertTrue(blankFile is DriveBackupActionOutcome.NeedsAttention)
        assertEquals(DriveBackupStatus.ERROR, coord.state.value.status)
        assertTrue(coord.state.value.statusMessage.contains("empty", ignoreCase = true))
    }

    // 13. Large backup handling (> 5 MB)
    @Test
    fun driveBackup_rejectsOversizedBackupAboveFiveMegabytes() = runBlocking {
        val now = 1_760_000_000_000L
        val session = signedInSession(now = now)
        val transport = FakeDriveHttpTransport { call ->
            when {
                call.url.contains("spaces=appDataFolder") -> DriveHttpResponse(200, """{"files":[]}""")
                call.url.contains("alt=media") -> DriveHttpResponse(200, "x".repeat(MAX_BACKUP_SIZE_BYTES + 128))
                else -> error("Unexpected $call")
            }
        }
        val (_, _, coord) = buildStack(nowClock = { now }, transport = transport)
        coord.authorizeDrive(null, session, driveConsentLedger(now), isOnline = true)

        // Build > 5 MB local activity via UserProgressRecord map (not capped at 250 by sanitizeBackupEnvelope)
        val hugeProgress = (0 until 3_200).associate { idx ->
            "topic_oversized_$idx" to com.example.model.UserProgressRecord(
                isCompleted = true,
                reflectionNote = "Reflection payload $idx ".repeat(75),
                updatedAtEpochMs = now,
            )
        }
        val uploadTooBig = coord.backupNow(
            session,
            driveConsentLedger(now),
            true,
            UserPreferences(),
            StoredActivityData(progress = hugeProgress),
        )
        assertTrue(uploadTooBig is DriveBackupActionOutcome.NeedsAttention)
        assertEquals(DriveBackupStatus.ERROR, coord.state.value.status)
        assertTrue(coord.state.value.statusMessage.contains("5 MB", ignoreCase = true))

        // Download > 5 MB also fails cleanly
        val downloadTooBig = coord.prepareRestoreFromCloud(
            session,
            driveConsentLedger(now),
            true,
            DriveBackupFileMetadata(id = "drive_huge_file", name = "huge.json"),
        )
        assertTrue(downloadTooBig is DriveBackupActionOutcome.NeedsAttention)
        assertEquals(DriveBackupStatus.ERROR, coord.state.value.status)
    }

    // 14 & 15. Interrupted upload & interrupted download preserve local data
    @Test
    fun driveBackup_interruptedUploadAndDownloadPreserveLocalDataSafely() = runBlocking {
        val now = 1_760_000_000_000L
        val session = signedInSession(now = now)
        var failNetworkIo = false
        val transport = FakeDriveHttpTransport { call ->
            if (failNetworkIo && (call.method == "POST" || call.url.contains("alt=media"))) {
                throw IOException("Socket reset mid-transfer")
            }
            if (call.url.contains("spaces=appDataFolder")) {
                DriveHttpResponse(200, """{"files":[]}""")
            } else {
                error("Unexpected $call")
            }
        }
        val (_, _, coord) = buildStack(nowClock = { now }, transport = transport)
        coord.authorizeDrive(null, session, driveConsentLedger(now), isOnline = true)

        failNetworkIo = true
        val uploadErr = coord.backupNow(session, driveConsentLedger(now), true, UserPreferences(), StoredActivityData())
        assertTrue(uploadErr is DriveBackupActionOutcome.NeedsAttention)
        assertEquals(DriveBackupStatus.ERROR, coord.state.value.status)
        assertTrue(coord.state.value.statusMessage.contains("interrupted", ignoreCase = true))

        val downloadErr = coord.prepareRestoreFromCloud(
            session,
            driveConsentLedger(now),
            true,
            DriveBackupFileMetadata(id = "drive_io_fail", name = "b.json"),
        )
        assertTrue(downloadErr is DriveBackupActionOutcome.NeedsAttention)
        assertEquals(DriveBackupStatus.ERROR, coord.state.value.status)
        assertNull(coord.state.value.pendingRestore)
    }

    // 16. Network unavailable
    @Test
    fun driveBackup_offlineNetworkBlocksRemoteCallsAndTransitionsToOffline() = runBlocking {
        val now = 1_760_000_000_000L
        val session = signedInSession(now = now)
        val transport = FakeDriveHttpTransport { call ->
            if (call.url.contains("spaces=appDataFolder")) DriveHttpResponse(200, """{"files":[]}""")
            else error("Should not hit remote endpoint offline")
        }
        val (_, _, coord) = buildStack(nowClock = { now }, transport = transport)
        coord.authorizeDrive(null, session, driveConsentLedger(now), isOnline = true)
        val callsBeforeOffline = transport.calls.size

        val offlineAuth = coord.authorizeDrive(null, session, driveConsentLedger(now), isOnline = false)
        assertTrue(offlineAuth is DriveBackupActionOutcome.NeedsAttention)
        assertEquals(DriveBackupStatus.OFFLINE, coord.state.value.status)

        val offlineBackup = coord.backupNow(session, driveConsentLedger(now), false, UserPreferences(), StoredActivityData())
        assertTrue(offlineBackup is DriveBackupActionOutcome.NeedsAttention)
        assertEquals(DriveBackupStatus.OFFLINE, coord.state.value.status)

        assertEquals(callsBeforeOffline, transport.calls.size)
    }

    // 17. Rate-limit & quota handling
    @Test
    fun driveBackup_handlesHttp429RateLimitAndQuotaExceededGracefully() = runBlocking {
        val now = 1_760_000_000_000L
        val session = signedInSession(now = now)
        var mode = "OK_LIST"
        val transport = FakeDriveHttpTransport { call ->
            when {
                call.url.contains("spaces=appDataFolder") && mode == "OK_LIST" -> DriveHttpResponse(200, """{"files":[]}""")
                mode == "RATE_429" -> DriveHttpResponse(429, """{"error":{"message":"Rate Limit Exceeded"}}""", retryAfterSeconds = 45L)
                mode == "QUOTA_403" -> DriveHttpResponse(403, """{"error":{"errors":[{"reason":"storageQuotaExceeded"}]}}""")
                else -> error("Unexpected $call")
            }
        }
        val (_, _, coord) = buildStack(nowClock = { now }, transport = transport)
        coord.authorizeDrive(null, session, driveConsentLedger(now), isOnline = true)

        mode = "RATE_429"
        val rateLimited = coord.backupNow(session, driveConsentLedger(now), true, UserPreferences(), StoredActivityData())
        assertTrue(rateLimited is DriveBackupActionOutcome.NeedsAttention)
        assertEquals(DriveBackupStatus.ERROR, coord.state.value.status)
        assertTrue(coord.state.value.statusMessage.contains("45s"))

        mode = "QUOTA_403"
        val quotaExceeded = coord.backupNow(session, driveConsentLedger(now), true, UserPreferences(), StoredActivityData())
        assertTrue(quotaExceeded is DriveBackupActionOutcome.NeedsAttention)
        assertEquals(DriveBackupStatus.ERROR, coord.state.value.status)
        assertTrue(coord.state.value.statusMessage.contains("quota", ignoreCase = true))
    }

    // 18 & 20. Account switching & local data preservation
    @Test
    fun driveBackup_accountSwitchRevokesPreviousTokenAndRejectsCrossAccountRestore() = runBlocking {
        val now = 1_760_000_000_000L
        val alice = signedInSession(subjectHash = "sub_hash_alice_A", alias = "Alice", now = now)
        val bob = signedInSession(subjectHash = "sub_hash_bob_B", alias = "Bob", now = now)

        val aliceEnvelope = encodeCuyaBackup(UserPreferences(learnerName = "Alice"), StoredActivityData(), now)
        val transport = FakeDriveHttpTransport { call ->
            when {
                call.url.contains("spaces=appDataFolder") -> DriveHttpResponse(200, """{"files":[]}""")
                call.url.contains("alt=media") -> DriveHttpResponse(200, aliceEnvelope)
                else -> error("Unexpected $call")
            }
        }
        val (auth, _, coord) = buildStack(nowClock = { now }, transport = transport)

        coord.authorizeDrive(null, alice, driveConsentLedger(now), isOnline = true)
        assertEquals(DriveTokenHealth.AUTHORIZED_ACTIVE, auth.inspectTokenHealth(alice))

        val aliceKey = coord.computeAccountKeyHash(alice.subjectIdHash!!)
        val aliceMeta = DriveBackupFileMetadata(
            id = "drive_alice_file",
            name = "cuya_daily_backup_${aliceKey.take(16)}.json",
            sizeBytes = aliceEnvelope.length.toLong(),
            appProperties = mapOf("accountKeyPrefix" to aliceKey.take(16)),
        )
        coord.prepareRestoreFromCloud(alice, driveConsentLedger(now), true, aliceMeta)
        assertNotNull(coord.state.value.pendingRestore)

        // Switching to Bob MUST revoke Alice's Drive token and wipe Alice's pendingRestore!
        val bobState = coord.refreshStatus(bob, driveConsentLedger(now), isOnline = true)
        assertEquals(DriveBackupStatus.CONSENT_REVOKED, bobState.status)
        assertNull(bobState.pendingRestore)
        assertEquals(DriveTokenHealth.REVOKED, auth.inspectTokenHealth(bob))

        // Authorize Bob, then verify Bob still cannot download Alice's file metadata
        coord.authorizeDrive(null, bob, driveConsentLedger(now), isOnline = true)
        val crossAccountDownload = coord.prepareRestoreFromCloud(bob, driveConsentLedger(now), true, aliceMeta)
        assertTrue(crossAccountDownload is DriveBackupActionOutcome.NeedsAttention)
        assertEquals(DriveBackupStatus.ERROR, coord.state.value.status)
        assertTrue(coord.state.value.statusMessage.contains("different Google account", ignoreCase = true))
    }

    // 19. Duplicate request prevention
    @Test
    fun driveBackup_duplicateConcurrentRequestsAreRejectedCleanly() = runBlocking {
        val now = 1_760_000_000_000L
        val session = signedInSession(now = now)
        val gate = CompletableDeferred<Unit>()
        val gateway = FakeDriveGateway(
            nextRequestResult = {
                gate.await()
                DriveAuthorizationGatewayResult.Authorized(
                    accessToken = "ya29.concurrent_ok",
                    grantedScopes = setOf(DRIVE_APPDATA_OAUTH_SCOPE),
                )
            },
        )
        val transport = FakeDriveHttpTransport { DriveHttpResponse(200, """{"files":[]}""") }
        val (_, _, coord) = buildStack(nowClock = { now }, gateway = gateway, transport = transport)

        val first = async { coord.authorizeDrive(null, session, driveConsentLedger(now), isOnline = true) }
        // Yield once so first enters gateway.await()
        kotlinx.coroutines.yield()
        val second = coord.authorizeDrive(null, session, driveConsentLedger(now), isOnline = true)
        assertEquals(DriveBackupActionOutcome.DuplicateIgnored, second)

        gate.complete(Unit)
        assertTrue(first.await() is DriveBackupActionOutcome.AuthorizedAndRefreshed)
    }

    // 22. drive.appdata-only scope enforcement, pagination, and app-owned delete isolation
    @Test
    fun driveAuth_enforcesDriveAppDataScopeOnlyAndPaginationAndOwnedDelete() = runBlocking {
        assertTrue(validateDriveRequestedScopes(listOf(DRIVE_APPDATA_OAUTH_SCOPE)))
        assertFalse(validateDriveRequestedScopes(emptyList()))
        assertFalse(validateDriveRequestedScopes(listOf("https://www.googleapis.com/auth/drive")))
        assertFalse(validateDriveRequestedScopes(listOf("https://www.googleapis.com/auth/drive.file")))
        assertFalse(validateDriveRequestedScopes(listOf("https://www.googleapis.com/auth/drive.readonly")))
        assertFalse(
            validateDriveRequestedScopes(
                listOf(DRIVE_APPDATA_OAUTH_SCOPE, "https://www.googleapis.com/auth/drive.readonly"),
            ),
        )

        val now = 1_760_000_000_000L
        val session = signedInSession(now = now)
        val gateway = FakeDriveGateway(
            nextRequestResult = {
                DriveAuthorizationGatewayResult.Authorized(
                    accessToken = "ya29.broad_scope_rejected",
                    grantedScopes = setOf("https://www.googleapis.com/auth/drive.file"),
                )
            },
        )
        val deletedIds = ArrayList<String>()
        var pageCallCount = 0
        val accountKey = SyncEngineCoordinator().computeAccountKeyHash(session.subjectIdHash!!)
        val ownedName = "${DRIVE_BACKUP_FILE_PREFIX}${accountKey.take(16)}.json"
        val transport = FakeDriveHttpTransport { call ->
            when {
                call.method == "GET" && call.url.contains("spaces=appDataFolder") -> {
                    pageCallCount++
                    if (!call.url.contains("pageToken=")) {
                        DriveHttpResponse(
                            200,
                            """{"nextPageToken":"page_2_tok","files":[{"id":"foreign_file_999","name":"other_app.json","size":"50"}]}""",
                        )
                    } else {
                        DriveHttpResponse(
                            200,
                            """{"files":[{"id":"owned_backup_1234","name":"$ownedName","size":"512","modifiedTime":"2026-12-13T02:00:00Z"}]}""",
                        )
                    }
                }
                call.method == "DELETE" -> {
                    deletedIds += call.url.substringAfterLast("/")
                    DriveHttpResponse(204, "")
                }
                else -> error("Unexpected $call")
            }
        }
        val (auth, adapter, coord) = buildStack(nowClock = { now }, gateway = gateway, transport = transport)

        // Reject broad/wrong scope returned by gateway
        val rejectedScope = coord.authorizeDrive(null, session, driveConsentLedger(now), isOnline = true)
        assertTrue(rejectedScope is DriveBackupActionOutcome.NeedsAttention)
        assertEquals(DriveTokenHealth.NOT_AUTHORIZED, auth.inspectTokenHealth(session))

        // Switch gateway to exact drive.appdata scope, verify pagination filters only owned file & delete verifies ownership
        gateway.nextRequestResult = {
            DriveAuthorizationGatewayResult.Authorized(
                accessToken = "ya29.appdata_only_ok",
                grantedScopes = setOf(DRIVE_APPDATA_OAUTH_SCOPE),
            )
        }
        val ok = coord.authorizeDrive(null, session, driveConsentLedger(now), isOnline = true)
        assertTrue(ok is DriveBackupActionOutcome.AuthorizedAndRefreshed)
        val listed = (ok as DriveBackupActionOutcome.AuthorizedAndRefreshed).backups
        assertEquals(1, listed.size)
        assertEquals("owned_backup_1234", listed.first().id)
        assertTrue(pageCallCount >= 2)

        // Refuses to delete a foreign file ID even if passed directly
        val foreignDelete = adapter.deleteAppDataBackup("foreign_file_999", accountKey, "ya29.appdata_only_ok")
        assertTrue(foreignDelete.isFailure)
        assertTrue(deletedIds.isEmpty())

        // Deletes verified owned file cleanly
        val ownedDelete = coord.deleteCloudBackup("owned_backup_1234", session, driveConsentLedger(now), isOnline = true)
        assertTrue(ownedDelete is DriveBackupActionOutcome.BackupDeleted)
        assertEquals(listOf("owned_backup_1234"), deletedIds)
        assertEquals(DriveBackupStatus.CONNECTED, coord.state.value.status)

        // Disconnect wipes DRIVE_APPDATA_VAULT_PROVIDER_ID token cleanly
        coord.disconnectDriveOnly(markConsentRevoked = true)
        assertEquals(DriveBackupStatus.CONSENT_REVOKED, coord.state.value.status)
        assertNull(auth.readUsableAccessToken(session))
    }
}
