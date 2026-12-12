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
        assertEquals(true, env.activity.progress["di_01"]?.isCompleted)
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
}
