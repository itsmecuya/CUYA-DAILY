package com.example.integrations

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.CalendarContract
import com.example.model.AppLanguage
import com.example.model.LessonSummary
import com.example.model.StoredActivityData
import com.example.model.UserPreferences
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.Calendar

const val CUYA_BACKUP_SCHEMA_VERSION = 1

@Serializable
data class CuyaBackupEnvelope(
    val app: String = "CUYA DAILY",
    val schemaVersion: Int = CUYA_BACKUP_SCHEMA_VERSION,
    val exportedAtEpochMs: Long = 0L,
    val preferences: UserPreferences = UserPreferences(),
    val activity: StoredActivityData = StoredActivityData(),
)

private val backupJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
    prettyPrint = true
}

fun encodeCuyaBackup(
    preferences: UserPreferences,
    activity: StoredActivityData,
    exportedAtEpochMs: Long = System.currentTimeMillis(),
): String {
    val envelope = CuyaBackupEnvelope(
        exportedAtEpochMs = exportedAtEpochMs,
        preferences = preferences,
        activity = activity,
    )
    return backupJson.encodeToString(envelope)
}

fun decodeAndValidateBackup(rawJson: String): Result<CuyaBackupEnvelope> {
    if (rawJson.isBlank()) {
        return Result.failure(IllegalArgumentException("Backup file is empty."))
    }
    return runCatching {
        val parsed = backupJson.decodeFromString<CuyaBackupEnvelope>(rawJson)
        require(parsed.app == "CUYA DAILY") { "Not a valid CUYA DAILY backup file." }
        require(parsed.schemaVersion in 1..CUYA_BACKUP_SCHEMA_VERSION) {
            "Unsupported backup schema version: ${parsed.schemaVersion}"
        }
        parsed
    }
}

private fun csvEscape(value: String): String {
    val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')
    val escaped = value.replace("\"", "\"\"")
    return if (needsQuotes) "\"$escaped\"" else escaped
}

/**
 * Generates an RFC-4180 CSV report ready to import into Google Sheets or Excel.
 * Strictly contains user-visible learning progress, zero hidden tracking fields.
 */
fun buildProgressCsvReport(
    lessons: List<LessonSummary>,
    language: AppLanguage,
): String = buildString {
    val isId = language == AppLanguage.ID
    val header = if (isId) {
        "ID Pelajaran,Kategori,Judul,Menit,Selesai,Tersimpan,Skor Kuis Terbaik,Total Soal,Decision Lab"
    } else {
        "Lesson ID,Category,Title,Minutes,Completed,Bookmarked,Best Quiz Score,Total Questions,Decision Lab"
    }
    appendLine(header)
    lessons.forEach { lesson ->
        val row = listOf(
            lesson.id,
            lesson.categoryTitle,
            lesson.title,
            lesson.estimatedMinutes.toString(),
            if (lesson.isCompleted) (if (isId) "Ya" else "Yes") else (if (isId) "Belum" else "No"),
            if (lesson.isBookmarked) (if (isId) "Ya" else "Yes") else (if (isId) "Tidak" else "No"),
            lesson.bestQuizScore?.toString() ?: "-",
            lesson.totalQuizQuestions.toString(),
            if (lesson.isDecisionLabCompleted) (if (isId) "Selesai" else "Done") else (if (isId) "Belum" else "Pending"),
        ).joinToString(",") { csvEscape(it) }
        appendLine(row)
    }
}

/**
 * Zero-cost, zero-permission Calendar integration via standard ACTION_INSERT intent.
 * Never reads the user's calendar and never creates events without user confirmation.
 */
fun launchCalendarSchedule(
    context: Context,
    title: String,
    description: String,
    durationMinutes: Int,
): Boolean {
    val startCal = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, 1)
        set(Calendar.HOUR_OF_DAY, 8)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val endMs = startCal.timeInMillis + durationMinutes.coerceIn(5, 120) * 60_000L
    val intent = Intent(Intent.ACTION_INSERT).apply {
        data = CalendarContract.Events.CONTENT_URI
        putExtra(CalendarContract.Events.TITLE, title)
        putExtra(CalendarContract.Events.DESCRIPTION, description)
        putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startCal.timeInMillis)
        putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endMs)
    }
    return runCatching { context.startActivity(intent) }.isSuccess
}

/**
 * Zero-cost, zero-permission Gmail / email composer via ACTION_SENDTO (mailto:).
 * Never reads the inbox and never sends mail automatically.
 */
fun launchGmailDraft(
    context: Context,
    subject: String,
    body: String,
): Boolean {
    val intent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("mailto:")
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
    }
    return runCatching {
        context.startActivity(Intent.createChooser(intent, subject))
    }.isSuccess
}

/**
 * Zero-cost, zero-permission Google Maps discovery via geo: URI / ACTION_VIEW.
 * Does NOT require Maps SDK, billing account, API keys, or location permission.
 */
fun launchMapsDiscovery(
    context: Context,
    query: String,
): Boolean {
    val encoded = Uri.encode(query)
    val geoIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$encoded"))
    if (runCatching { context.startActivity(geoIntent) }.isSuccess) {
        return true
    }
    val webIntent = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("https://www.google.com/maps/search/?api=1&query=$encoded"),
    )
    return runCatching { context.startActivity(webIntent) }.isSuccess
}
