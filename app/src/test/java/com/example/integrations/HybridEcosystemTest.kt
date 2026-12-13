package com.example.integrations

import com.example.connectivity.ConnectivityStatus
import com.example.connectivity.mapNetworkCapabilities
import com.example.model.AppLanguage
import com.example.model.LessonSummary
import com.example.model.StoredActivityData
import com.example.model.ThemeMode
import com.example.model.UserPreferences
import com.example.model.UserProgressRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HybridEcosystemTest {

    @Test
    fun connectivityMapper_detectsOfflineState() {
        val state = mapNetworkCapabilities(
            hasActiveNetwork = false,
            hasInternetCapability = true,
            isValidated = true,
            isMetered = true,
        )
        assertEquals(ConnectivityStatus.OFFLINE, state.status)
        assertFalse(state.isOnline)
    }

    @Test
    fun connectivityMapper_detectsLimitedWhenUnvalidated() {
        val state = mapNetworkCapabilities(
            hasActiveNetwork = true,
            hasInternetCapability = true,
            isValidated = false,
            isMetered = true,
        )
        assertEquals(ConnectivityStatus.LIMITED, state.status)
        assertFalse(state.isOnline)
        assertTrue(state.isMetered)
    }

    @Test
    fun connectivityMapper_detectsConnectedWhenValidated() {
        val state = mapNetworkCapabilities(
            hasActiveNetwork = true,
            hasInternetCapability = true,
            isValidated = true,
            isMetered = false,
        )
        assertEquals(ConnectivityStatus.CONNECTED, state.status)
        assertTrue(state.isOnline)
        assertFalse(state.isMetered)
    }

    @Test
    fun backupEnvelope_roundTripsPreferencesAndActivity() {
        val prefs = UserPreferences(
            language = AppLanguage.EN,
            themeMode = ThemeMode.DARK,
            dailyGoalMinutes = 15,
            learnerName = "Alex",
            onboardingCompleted = true,
        )
        val activity = StoredActivityData(
            progress = mapOf("l1" to UserProgressRecord(isCompleted = true, bestQuizScore = 3)),
            bookmarks = mapOf("l1" to 123456L),
            reviewStates = mapOf(
                "l1" to com.example.model.TopicReviewState(
                    lessonId = "l1",
                    intervalDays = 4,
                    nextReviewDueAtEpochMs = 999_999L,
                    lastReviewedAtEpochMs = 555_000L,
                    reviewCount = 1,
                    consecutiveSuccessCount = 1,
                    totalSuccessCount = 1,
                    lastScorePercent = 100,
                    lastConfidence = com.example.model.ReviewConfidence.CONFIDENT,
                    lastOutcome = com.example.model.ReviewOutcome.RECALLED_STRONG,
                )
            ),
            reviewHistory = listOf(
                com.example.model.ReviewHistoryRecord(
                    id = 1L,
                    lessonId = "l1",
                    timestampEpochMs = 555_000L,
                    scorePercent = 100,
                    confidence = com.example.model.ReviewConfidence.CONFIDENT,
                    outcome = com.example.model.ReviewOutcome.RECALLED_STRONG,
                    assignedIntervalDays = 4,
                    nextDueAtEpochMs = 999_999L,
                )
            ),
        )
        val encoded = encodeCuyaBackup(prefs, activity, exportedAtEpochMs = 999_000L)
        val decoded = decodeAndValidateBackup(encoded)
        assertTrue(decoded.isSuccess)
        val envelope = decoded.getOrThrow()
        assertEquals("CUYA DAILY", envelope.app)
        assertEquals(CUYA_BACKUP_SCHEMA_VERSION, envelope.schemaVersion)
        assertEquals("Alex", envelope.preferences.learnerName)
        assertEquals(3, envelope.activity.progress["l1"]?.bestQuizScore)
        assertEquals(123456L, envelope.activity.bookmarks["l1"])
        assertEquals(4, envelope.activity.reviewStates["l1"]?.intervalDays)
        assertEquals(1, envelope.activity.reviewHistory.size)
    }

    @Test
    fun backupValidator_acceptsLegacyV1BackupWithoutReviewFields() {
        val legacyBackup = """{"app":"CUYA DAILY","schemaVersion":1,"exportedAtEpochMs":500,"activity":{"progress":{"di_01":{"isCompleted":true,"bestQuizScore":4}}}}"""
        val decoded = decodeAndValidateBackup(legacyBackup)
        assertTrue(decoded.isSuccess)
        val env = decoded.getOrThrow()
        assertTrue(env.activity.reviewStates.isEmpty())
        assertTrue(env.activity.reviewHistory.isEmpty())
        assertTrue(env.activity.decisionSimulations.isEmpty())
        assertTrue(env.activity.actionExperiments.isEmpty())
        assertTrue(env.activity.actionHistory.isEmpty())
        assertEquals(true, env.activity.progress["di_01"]?.isCompleted)
    }

    @Test
    fun backupEnvelope_roundTripsPracticalSimulationsExperimentsAndActionHistory() {
        val activity = StoredActivityData(
            decisionSimulations = mapOf(
                "prac_di_family_health_forward" to com.example.model.DecisionSimulationRecord(
                    scenarioId = "prac_di_family_health_forward",
                    domainId = "digital_intelligence",
                    relatedTopicIds = listOf("di_01"),
                    identifiedProblem = "Check viral claim calmly",
                    selectedPriorities = listOf("evidence", "trust"),
                    riskTolerance = com.example.model.RiskToleranceLevel.CAUTIOUS,
                    selectedOptionId = "opt_a",
                    reasoningNote = "Verify source first",
                    reflectionNote = "Worked cleanly",
                    unresolvedTradeOffsAck = true,
                    updatedAtEpochMs = 1_760_000_000_000L,
                )
            ),
            actionExperiments = mapOf(
                "exp_crit_sift_pause" to com.example.model.ActionExperimentRecord(
                    experimentId = "exp_crit_sift_pause",
                    domainId = "digital_intelligence",
                    relatedLessonIds = listOf("di_01"),
                    category = com.example.model.ExperimentCategory.CRITICAL_THINKING,
                    status = com.example.model.ExperimentLifecycleStatus.EVALUATED,
                    plannedAtEpochMs = 1_760_000_000_000L,
                    startedAtEpochMs = 1_760_000_100_000L,
                    completedAtEpochMs = 1_760_000_200_000L,
                    evaluatedAtEpochMs = 1_760_000_300_000L,
                    actualOutcomeNote = "Paused before replying",
                    evaluationOutcome = com.example.model.ExperimentEvaluationOutcome.HELPFUL_KEEP,
                    updatedAtEpochMs = 1_760_000_300_000L,
                )
            ),
            actionHistory = listOf(
                com.example.model.ActionHistoryEvent(
                    id = 42L,
                    domainId = "digital_intelligence",
                    topicIds = listOf("di_01"),
                    entityId = "exp_crit_sift_pause",
                    eventType = com.example.model.ActionHistoryEventType.EXPERIMENT_EVALUATED,
                    title = "30-Second Pause",
                    summary = "Paused before replying",
                    statusTag = "EVALUATED",
                    timestampEpochMs = 1_760_000_300_000L,
                )
            ),
        )
        val encoded = encodeCuyaBackup(UserPreferences(), activity, exportedAtEpochMs = 1_760_000_500_000L)
        val decoded = decodeAndValidateBackup(encoded)
        assertTrue(decoded.isSuccess)
        val restored = decoded.getOrThrow().activity
        assertEquals("opt_a", restored.decisionSimulations["prac_di_family_health_forward"]?.selectedOptionId)
        assertEquals(
            com.example.model.ExperimentLifecycleStatus.EVALUATED,
            restored.actionExperiments["exp_crit_sift_pause"]?.status,
        )
        assertEquals(1, restored.actionHistory.size)
        assertEquals(42L, restored.actionHistory.first().id)
    }

    @Test
    fun backupValidator_rejectsEmptyMalformedAndWrongSchema() {
        assertTrue(decodeAndValidateBackup("").isFailure)
        assertTrue(decodeAndValidateBackup("{not valid json").isFailure)
        assertTrue(decodeAndValidateBackup("""{"app":"OTHER APP","schemaVersion":1}""").isFailure)
        assertTrue(decodeAndValidateBackup("""{"app":"CUYA DAILY","schemaVersion":99}""").isFailure)
    }

    @Test
    fun csvReport_escapesCommasAndQuotesProperly() {
        val lessons = listOf(
            LessonSummary(
                id = "l1",
                categoryId = "digital_intelligence",
                categoryTitle = "Digital, AI",
                title = "Thinking \"Clearly\"",
                summaryIntro = "",
                estimatedMinutes = 5,
                isCompleted = true,
                isBookmarked = false,
                bestQuizScore = 3,
                totalQuizQuestions = 3,
                isDecisionLabCompleted = true,
            )
        )
        val csv = buildProgressCsvReport(lessons, AppLanguage.EN, exportedAtEpochMs = 1_700_000_000_000L)
        assertTrue(csv.contains("Lesson ID,Category,Title"))
        assertTrue(csv.contains("Exported At (UTC)"))
        assertTrue(csv.contains("\"Digital, AI\""))
        assertTrue(csv.contains("\"Thinking \"\"Clearly\"\"\""))
        assertTrue(csv.contains("2023-11-14T22:13:20Z"))
    }

    @Test
    fun csvReport_neutralizesFormulaInjectionAndHandlesNewlines() {
        val lessons = listOf(
            LessonSummary(
                id = "l2",
                categoryId = "money",
                categoryTitle = "=SUM(A1:A2)",
                title = "Line 1\nLine 2",
                summaryIntro = "",
                estimatedMinutes = 4,
                isCompleted = false,
                isBookmarked = true,
                bestQuizScore = null,
                totalQuizQuestions = 3,
                isDecisionLabCompleted = false,
            )
        )
        val csv = buildProgressCsvReport(lessons, AppLanguage.ID, exportedAtEpochMs = 0L)
        assertTrue(csv.contains("'=SUM(A1:A2)"))
        assertTrue(csv.contains("\"Line 1\nLine 2\""))
    }

    @Test
    fun backupValidator_rejectsNegativeTimestamp() {
        val raw = """{"app":"CUYA DAILY","schemaVersion":1,"exportedAtEpochMs":-5}"""
        assertTrue(decodeAndValidateBackup(raw).isFailure)
    }

    @Test
    fun backupValidator_rejectsOversizedPayload() {
        val oversized = "a".repeat(MAX_BACKUP_SIZE_BYTES + 1)
        assertTrue(decodeAndValidateBackup(oversized).isFailure)
    }

    @Test
    fun calendarEventWindow_clampsDurationAndSetsFutureStart() {
        val now = 1_700_000_000_000L
        val tooShort = computeCalendarEventWindow(durationMinutes = 1, nowEpochMs = now)
        val tooLong = computeCalendarEventWindow(durationMinutes = 500, nowEpochMs = now)

        assertEquals(5, tooShort.durationMinutes)
        assertEquals(5 * 60_000L, tooShort.endEpochMs - tooShort.startEpochMs)
        assertTrue(tooShort.startEpochMs > now)

        assertEquals(120, tooLong.durationMinutes)
        assertEquals(120 * 60_000L, tooLong.endEpochMs - tooLong.startEpochMs)
    }

    @Test
    fun mapsUriBuilders_encodeQueriesAndRejectBlank() {
        assertEquals(null, buildMapsGeoUriString("   "))
        assertEquals(null, buildMapsWebUrl(""))
        assertEquals("geo:0,0?q=public%20library", buildMapsGeoUriString("public library"))
        assertEquals(
            "https://www.google.com/maps/search/?api=1&query=museum%20sains",
            buildMapsWebUrl("museum sains"),
        )
    }

    @Test
    fun readBoundedBackupUtf8_enforcesLimitAndReadsWithinCap() {
        val okBytes = "hello-backup".toByteArray(Charsets.UTF_8)
        val okRes = readBoundedBackupUtf8(okBytes.inputStream(), maxBytes = 64)
        assertTrue(okRes.isSuccess)
        assertEquals("hello-backup", okRes.getOrThrow())

        val tooBig = ByteArray(100) { 'x'.code.toByte() }
        val failRes = readBoundedBackupUtf8(tooBig.inputStream(), maxBytes = 50)
        assertTrue(failRes.isFailure)
    }

    @Test
    fun backupSanitizer_clampsOutOfBoundsPreferencesAndDeduplicatesActivity() {
        val raw = """
            {
              "app": "CUYA DAILY",
              "schemaVersion": 1,
              "exportedAtEpochMs": 1000,
              "preferences": {
                "readerFontScale": 99.0,
                "dailyGoalMinutes": 999,
                "learnerName": "   VeryLongLearnerNameExceedingTwentyEightCharacters   ",
                "focusCategoryIds": ["digital_intelligence", "digital_intelligence", "money_entrepreneurship", "science_technology", "extra"],
                "growthActionLogs": [
                  {"actionId": "exp_1", "pillar": "DO", "lessonId": "di_01", "timestampEpochMs": -50, "note": "first"},
                  {"actionId": "exp_1", "pillar": "DO", "lessonId": "di_01", "timestampEpochMs": 200, "note": "dup"},
                  {"actionId": "", "pillar": "DO", "lessonId": "di_01", "timestampEpochMs": 300, "note": "blank"}
                ]
              },
              "activity": {
                "progress": {
                  "": {"isCompleted": true},
                  "di_01": {"isCompleted": true, "bestQuizScore": -3, "updatedAtEpochMs": -100}
                },
                "bookmarks": {"": 10, "di_01": -5},
                "reviewStates": {
                  "di_01": {"lessonId": "di_01", "intervalDays": -2, "lastScorePercent": 150, "reviewCount": -1}
                }
              }
            }
        """.trimIndent()

        val decoded = decodeAndValidateBackup(raw)
        assertTrue(decoded.isSuccess)
        val env = decoded.getOrThrow()
        assertEquals(com.example.model.PrefLimits.MAX_FONT_SCALE, env.preferences.readerFontScale, 0.001f)
        assertEquals(com.example.model.PrefLimits.DEFAULT_DAILY_GOAL_MINUTES, env.preferences.dailyGoalMinutes)
        assertTrue(env.preferences.learnerName.length <= 28)
        assertEquals(listOf("digital_intelligence", "money_entrepreneurship", "science_technology"), env.preferences.focusCategoryIds)
        assertEquals(1, env.preferences.growthActionLogs.size)
        assertEquals(0L, env.preferences.growthActionLogs.first().timestampEpochMs)

        assertFalse(env.activity.progress.containsKey(""))
        assertEquals(0, env.activity.progress["di_01"]?.bestQuizScore)
        assertEquals(0L, env.activity.progress["di_01"]?.updatedAtEpochMs)
        assertEquals(0L, env.activity.bookmarks["di_01"])
        assertEquals(0, env.activity.reviewStates["di_01"]?.intervalDays)
        assertEquals(100, env.activity.reviewStates["di_01"]?.lastScorePercent)
        assertEquals(0, env.activity.reviewStates["di_01"]?.reviewCount)
    }

    @Test
    fun csvReport_neutralizesMinusAndTabFormulasWhilePreservingDashEmptyScore() {
        val lessons = listOf(
            LessonSummary(
                id = "l3",
                categoryId = "digital_intelligence",
                categoryTitle = "-1+1",
                title = "\tCMD",
                summaryIntro = "",
                estimatedMinutes = 4,
                isCompleted = false,
                isBookmarked = false,
                bestQuizScore = null,
                totalQuizQuestions = 3,
                isDecisionLabCompleted = false,
            )
        )
        val csv = buildProgressCsvReport(lessons, AppLanguage.EN, exportedAtEpochMs = 0L)
        assertTrue(csv.contains("'-1+1"))
        assertTrue(csv.contains("'\tCMD"))
        assertTrue(csv.contains(",-,3,Pending,"))
    }

    @Test
    fun backupEnvelope_roundTripsAndSanitizesWave1ExpansionData() {
        val prefs = UserPreferences(
            language = AppLanguage.EN,
            themeMode = ThemeMode.SYSTEM,
            accessibleCalmMode = true,
            highContrastBoost = true,
            readingGuidedFocus = true,
            consentGrants = mapOf("REMOTE_CONTENT_UPDATES" to true),
            consentUpdatedAtMs = mapOf("REMOTE_CONTENT_UPDATES" to 1_760_000_000_000L),
            updateEndpointUrl = "http://insecure.example.org/manifest.json",
            allowMeteredUpdates = false,
            updateFrequencyMode = "INVALID_MODE",
            disabledModuleIds = setOf("exp_creator"),
        )
        val activity = StoredActivityData(
            skillSelfRatings = mapOf("sk_critical" to 150, "" to 50),
            vaultNotes = listOf(
                com.example.model.VaultNoteRecord(
                    id = "vn_1",
                    title = "Lateral Reading",
                    body = "Check publisher before reading claims.",
                    tags = listOf("verify", "verify"),
                ),
            ),
            calibrationEntries = listOf(
                com.example.model.DecisionCalibrationEntry(
                    id = "cal_1",
                    title = "Deliver release on Friday",
                    predictionStatement = "Unit tests pass cleanly on first run",
                    confidencePercent = 120,
                    outcomeStatus = com.example.model.CalibrationOutcomeStatus.OCCURRED,
                ),
            ),
            creatorDrafts = listOf(
                com.example.model.CreatorPackDraft(
                    id = "cd_1",
                    titleId = "Judul",
                    titleEn = "Title",
                    summaryId = "Ringkas",
                    summaryEn = "Summary",
                    sourceUrl = "http://unsafe-non-https.example.com",
                ),
            ),
        )
        val encoded = encodeCuyaBackup(prefs, activity, exportedAtEpochMs = 1_760_000_100_000L)
        val decoded = decodeAndValidateBackup(encoded).getOrThrow()

        assertTrue(decoded.preferences.accessibleCalmMode)
        assertTrue(decoded.preferences.highContrastBoost)
        assertTrue(decoded.preferences.readingGuidedFocus)
        assertEquals("", decoded.preferences.updateEndpointUrl)
        assertEquals("WIFI_UNMETERED_DAILY", decoded.preferences.updateFrequencyMode)
        assertEquals(setOf("exp_creator"), decoded.preferences.disabledModuleIds)

        assertEquals(100, decoded.activity.skillSelfRatings["sk_critical"])
        assertFalse(decoded.activity.skillSelfRatings.containsKey(""))
        assertEquals(1, decoded.activity.vaultNotes.size)
        assertEquals(listOf("verify"), decoded.activity.vaultNotes.first().tags)
        assertEquals(99, decoded.activity.calibrationEntries.first().confidencePercent)
        assertEquals("", decoded.activity.creatorDrafts.first().sourceUrl)
    }

    @Test
    fun backupSanitizer_stripsLoopbackAndPrivateHttpsUrlsFromEndpointAndCreatorDrafts() {
        val prefs = UserPreferences(
            updateEndpointUrl = "https://127.0.0.1/manifest.json",
        )
        val activity = StoredActivityData(
            creatorDrafts = listOf(
                com.example.model.CreatorPackDraft(
                    id = "cd_ssrf",
                    titleId = "Uji",
                    titleEn = "Test",
                    summaryId = "Ringkasan",
                    summaryEn = "Summary",
                    sourceUrl = "https://169.254.169.254/latest/meta-data/",
                ),
            ),
        )
        val encoded = encodeCuyaBackup(prefs, activity, exportedAtEpochMs = 1_760_000_200_000L)
        val decoded = decodeAndValidateBackup(encoded).getOrThrow()

        assertEquals("", decoded.preferences.updateEndpointUrl)
        assertEquals("", decoded.activity.creatorDrafts.first().sourceUrl)
    }

    @Test
    fun backupSanitizer_roundTripsAndSanitizesV14IdentityAndAiFields() {
        val prefs = UserPreferences(
            accountIdentityModeKey = "UNSAFE_MODE",
            accountDisplayAlias = "   Surya Explorer   ",
            preferredAiProviderId = "unknown_provider",
            externalAiEndpointUrl = "http://insecure-ai.example.com/v1/chat/completions",
            externalAiModelId = "  gpt-4o-mini  ",
            lastCloudSyncEpochMs = -99L,
        )
        val encoded = encodeCuyaBackup(prefs, StoredActivityData(), exportedAtEpochMs = 1_760_000_300_000L)
        val decoded = decodeAndValidateBackup(encoded).getOrThrow()

        assertEquals("LOCAL_ONLY_NO_ACCOUNT", decoded.preferences.accountIdentityModeKey)
        assertEquals("Surya Explorer", decoded.preferences.accountDisplayAlias)
        assertEquals("cuya_local_rules", decoded.preferences.preferredAiProviderId)
        assertEquals("", decoded.preferences.externalAiEndpointUrl)
        assertEquals("gpt-4o-mini", decoded.preferences.externalAiModelId)
        assertEquals(0L, decoded.preferences.lastCloudSyncEpochMs)

        val validExternal = encodeCuyaBackup(
            UserPreferences(
                accountIdentityModeKey = "GOOGLE_OAUTH_USER_CONTROLLED",
                preferredAiProviderId = "gemini_official",
                externalAiEndpointUrl = "https://api.example.org/v1/chat/completions",
                lastCloudSyncEpochMs = 1_760_000_000_000L,
            ),
            StoredActivityData(),
            exportedAtEpochMs = 1_760_000_300_000L,
        )
        val validDecoded = decodeAndValidateBackup(validExternal).getOrThrow()
        assertEquals("GOOGLE_OAUTH_USER_CONTROLLED", validDecoded.preferences.accountIdentityModeKey)
        assertEquals("gemini_official", validDecoded.preferences.preferredAiProviderId)
        assertEquals("https://api.example.org/v1/chat/completions", validDecoded.preferences.externalAiEndpointUrl)
        assertEquals(1_760_000_000_000L, validDecoded.preferences.lastCloudSyncEpochMs)
    }

    @Test
    fun backupEnvelope_emitsSha256ChecksumAndRejectsTamperedPayload() {
        val prefs = UserPreferences(learnerName = "Verified User")
        val activity = StoredActivityData(bookmarks = mapOf("di_01" to 555L))
        val encoded = encodeCuyaBackup(prefs, activity, exportedAtEpochMs = 1_760_000_500_000L)
        val decoded = decodeAndValidateBackup(encoded).getOrThrow()
        assertEquals(64, decoded.contentSha256Hex?.length)

        val tampered = encoded.replace("Verified User", "Tampered User")
        assertTrue(tampered != encoded)
        val rejected = decodeAndValidateBackup(tampered)
        assertTrue(rejected.isFailure)
        assertTrue(rejected.exceptionOrNull()?.message.orEmpty().contains("integrity", ignoreCase = true))
    }

    @Test
    fun serviceDiagnostic_blocksLoopbackDnsResolutionBeforeConnecting() = kotlinx.coroutines.runBlocking {
        val result = com.example.connectivity.runServiceDiagnostic(
            endpoint = "https://public.example.org/health?token=secret",
            hostAddressResolver = {
                listOf(java.net.InetAddress.getByAddress(byteArrayOf(127, 0, 0, 1)))
            },
        )
        assertFalse(result.isReachable)
        assertEquals(null, result.httpStatus)
        assertEquals(com.example.connectivity.ServiceHealthCategory.NETWORK_ERROR, result.category)
    }
}

