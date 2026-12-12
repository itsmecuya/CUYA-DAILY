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
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

const val CUYA_BACKUP_SCHEMA_VERSION = 1
const val MAX_BACKUP_SIZE_BYTES = 5 * 1024 * 1024

@Serializable
data class CuyaBackupEnvelope(
    val app: String = "CUYA DAILY",
    val schemaVersion: Int = CUYA_BACKUP_SCHEMA_VERSION,
    val exportedAtEpochMs: Long = 0L,
    val preferences: UserPreferences = UserPreferences(),
    val activity: StoredActivityData = StoredActivityData(),
)

data class CalendarEventWindow(
    val startEpochMs: Long,
    val endEpochMs: Long,
    val durationMinutes: Int,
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
    if (rawJson.toByteArray(Charsets.UTF_8).size > MAX_BACKUP_SIZE_BYTES) {
        return Result.failure(IllegalArgumentException("Backup file exceeds maximum supported size (5 MB)."))
    }
    return runCatching {
        val parsed = backupJson.decodeFromString<CuyaBackupEnvelope>(rawJson)
        require(parsed.app == "CUYA DAILY") { "Not a valid CUYA DAILY backup file." }
        require(parsed.schemaVersion in 1..CUYA_BACKUP_SCHEMA_VERSION) {
            "Unsupported backup schema version: ${parsed.schemaVersion}"
        }
        require(parsed.exportedAtEpochMs >= 0L) {
            "Invalid backup timestamp."
        }
        require(parsed.preferences.readerFontScale.isFinite()) {
            "Invalid reader font scale in backup."
        }
        parsed
    }
}

private fun sanitizeSpreadsheetFormula(value: String): String {
    val trimmed = value.trimStart()
    return if (trimmed.startsWith('=') || trimmed.startsWith('+') || trimmed.startsWith('@')) {
        "'$value"
    } else {
        value
    }
}

private fun csvEscape(value: String): String {
    val safe = sanitizeSpreadsheetFormula(value)
    val needsQuotes = safe.contains(',') || safe.contains('"') || safe.contains('\n') || safe.contains('\r')
    val escaped = safe.replace("\"", "\"\"")
    return if (needsQuotes) "\"$escaped\"" else escaped
}

private fun formatUtcIsoTimestamp(epochMs: Long): String {
    val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return fmt.format(Date(epochMs.coerceAtLeast(0L)))
}

/**
 * Generates an RFC-4180 UTF-8 CSV report ready for manual import into Google Sheets or Excel.
 * Does NOT upload data anywhere. Strictly contains user-visible learning progress.
 */
fun buildProgressCsvReport(
    lessons: List<LessonSummary>,
    language: AppLanguage,
    exportedAtEpochMs: Long = System.currentTimeMillis(),
): String = buildString {
    val isId = language == AppLanguage.ID
    val exportedIso = formatUtcIsoTimestamp(exportedAtEpochMs)
    val header = if (isId) {
        "ID Pelajaran,Kategori,Judul,Menit,Selesai,Tersimpan,Skor Kuis Terbaik,Total Soal,Decision Lab,Tanggal Ekspor (UTC)"
    } else {
        "Lesson ID,Category,Title,Minutes,Completed,Bookmarked,Best Quiz Score,Total Questions,Decision Lab,Exported At (UTC)"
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
            exportedIso,
        ).joinToString(",") { csvEscape(it) }
        appendLine(row)
    }
}

/**
 * Computes a deterministic calendar event window starting tomorrow at 08:00 local time.
 */
fun computeCalendarEventWindow(
    durationMinutes: Int,
    nowEpochMs: Long = System.currentTimeMillis(),
    timeZone: TimeZone = TimeZone.getDefault(),
): CalendarEventWindow {
    val safeMinutes = durationMinutes.coerceIn(5, 120)
    val startCal = Calendar.getInstance(timeZone).apply {
        timeInMillis = nowEpochMs
        add(Calendar.DAY_OF_YEAR, 1)
        set(Calendar.HOUR_OF_DAY, 8)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val startMs = startCal.timeInMillis
    return CalendarEventWindow(
        startEpochMs = startMs,
        endEpochMs = startMs + safeMinutes * 60_000L,
        durationMinutes = safeMinutes,
    )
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
    window: CalendarEventWindow = computeCalendarEventWindow(durationMinutes),
): Boolean {
    if (title.isBlank()) return false
    val intent = Intent(Intent.ACTION_INSERT).apply {
        data = CalendarContract.Events.CONTENT_URI
        putExtra(CalendarContract.Events.TITLE, title)
        putExtra(CalendarContract.Events.DESCRIPTION, description)
        putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, window.startEpochMs)
        putExtra(CalendarContract.EXTRA_EVENT_END_TIME, window.endEpochMs)
    }
    return runCatching { context.startActivity(intent) }.isSuccess
}

/**
 * Zero-cost, zero-permission Gmail / compatible email composer via ACTION_SENDTO (mailto:).
 * Never reads the inbox, never collects credentials, and never sends mail automatically.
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

private fun encodeQueryComponent(query: String): String =
    URLEncoder.encode(query.trim(), Charsets.UTF_8.name()).replace("+", "%20")

fun buildMapsGeoUriString(query: String): String? {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return null
    return "geo:0,0?q=${encodeQueryComponent(trimmed)}"
}

fun buildMapsWebUrl(query: String): String? {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return null
    return "https://www.google.com/maps/search/?api=1&query=${encodeQueryComponent(trimmed)}"
}

/**
 * Zero-cost, zero-permission Google Maps discovery via geo: URI with HTTPS web fallback.
 * Does NOT require Maps SDK, billing account, API keys, or location permission.
 */
fun launchMapsDiscovery(
    context: Context,
    query: String,
): Boolean {
    val geoStr = buildMapsGeoUriString(query) ?: return false
    val geoIntent = Intent(Intent.ACTION_VIEW, Uri.parse(geoStr))
    if (runCatching { context.startActivity(geoIntent) }.isSuccess) {
        return true
    }
    val webStr = buildMapsWebUrl(query) ?: return false
    val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(webStr))
    return runCatching { context.startActivity(webIntent) }.isSuccess
}
