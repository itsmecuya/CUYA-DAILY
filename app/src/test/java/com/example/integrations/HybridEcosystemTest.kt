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
        val csv = buildProgressCsvReport(lessons, AppLanguage.EN)
        assertTrue(csv.contains("Lesson ID,Category,Title"))
        assertTrue(csv.contains("\"Digital, AI\""))
        assertTrue(csv.contains("\"Thinking \"\"Clearly\"\"\""))
    }
}
