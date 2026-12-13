package com.example.integrations

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.CalendarContract
import com.example.core.contracts.isValidSafeHttpsUrl
import com.example.knowledge.sha256Hex
import com.example.model.AppLanguage
import com.example.model.LessonSummary
import com.example.model.PrefLimits
import com.example.model.StoredActivityData
import com.example.model.UserPreferences
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.net.URLEncoder
import java.security.MessageDigest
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
    val contentSha256Hex: String? = null,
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

private val canonicalChecksumJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
    prettyPrint = false
}

fun computeBackupEnvelopeChecksum(envelope: CuyaBackupEnvelope): String {
    val canonical = canonicalChecksumJson.encodeToString(envelope.copy(contentSha256Hex = null))
    return sha256Hex(canonical.toByteArray(Charsets.UTF_8))
}

/**
 * Reads UTF-8 text from an untrusted input stream while enforcing an upper byte limit
 * before decoding, protecting low-RAM devices from oversized SAF file selections.
 */
fun readBoundedBackupUtf8(
    inputStream: InputStream,
    maxBytes: Int = MAX_BACKUP_SIZE_BYTES,
): Result<String> = runCatching {
    require(maxBytes > 0) { "Invalid size limit." }
    val buffer = ByteArray(8192)
    val output = ByteArrayOutputStream()
    var total = 0
    while (true) {
        val read = inputStream.read(buffer)
        if (read == -1) break
        total += read
        if (total > maxBytes) {
            throw IllegalArgumentException("Backup file exceeds maximum supported size (5 MB).")
        }
        output.write(buffer, 0, read)
    }
    output.toString(Charsets.UTF_8.name())
}

fun sanitizeBackupEnvelope(envelope: CuyaBackupEnvelope): CuyaBackupEnvelope {
    val safeFontScale = envelope.preferences.readerFontScale
        .takeIf { it.isFinite() }
        ?.coerceIn(PrefLimits.MIN_FONT_SCALE, PrefLimits.MAX_FONT_SCALE)
        ?: 1.0f
    val safeGoal = if (envelope.preferences.dailyGoalMinutes in PrefLimits.SUPPORTED_DAILY_GOALS) {
        envelope.preferences.dailyGoalMinutes
    } else {
        PrefLimits.DEFAULT_DAILY_GOAL_MINUTES
    }
    val safeUpdateMode = envelope.preferences.updateFrequencyMode.trim().takeIf {
        it in setOf("MANUAL_ONLY", "WIFI_UNMETERED_DAILY", "ANY_NETWORK_DAILY")
    } ?: "WIFI_UNMETERED_DAILY"
    val safeEndpoint = envelope.preferences.updateEndpointUrl.trim().take(240).let { url ->
        if (isValidSafeHttpsUrl(url)) url else ""
    }
    val safePrefs = envelope.preferences.copy(
        readerFontScale = safeFontScale,
        learnerName = envelope.preferences.learnerName.trim().take(28),
        dailyGoalMinutes = safeGoal,
        focusCategoryIds = envelope.preferences.focusCategoryIds
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .take(3),
        growthActionLogs = envelope.preferences.growthActionLogs
            .filter { it.actionId.isNotBlank() && it.lessonId.isNotBlank() }
            .distinctBy { it.actionId }
            .take(500)
            .map { log ->
                log.copy(
                    timestampEpochMs = log.timestampEpochMs.coerceAtLeast(0L),
                    note = log.note.trim().take(140),
                )
            },
        consentGrants = envelope.preferences.consentGrants.filterKeys { it.isNotBlank() },
        consentUpdatedAtMs = envelope.preferences.consentUpdatedAtMs
            .filterKeys { it.isNotBlank() }
            .mapValues { (_, ts) -> ts.coerceAtLeast(0L) },
        updateEndpointUrl = safeEndpoint,
        updateFrequencyMode = safeUpdateMode,
        disabledModuleIds = envelope.preferences.disabledModuleIds
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet(),
        accountIdentityModeKey = envelope.preferences.accountIdentityModeKey.takeIf {
            it in setOf("LOCAL_ONLY_NO_ACCOUNT", "GOOGLE_OAUTH_USER_CONTROLLED")
        } ?: "LOCAL_ONLY_NO_ACCOUNT",
        accountDisplayAlias = envelope.preferences.accountDisplayAlias.trim().take(48),
        preferredAiProviderId = envelope.preferences.preferredAiProviderId.takeIf {
            it in setOf("cuya_local_rules", "on_device_slm", "gemini_official", "external_official_provider")
        } ?: "cuya_local_rules",
        externalAiEndpointUrl = envelope.preferences.externalAiEndpointUrl.trim().take(240).let { url ->
            if (isValidSafeHttpsUrl(url)) url else ""
        },
        externalAiModelId = envelope.preferences.externalAiModelId.trim().take(80),
        lastCloudSyncEpochMs = envelope.preferences.lastCloudSyncEpochMs.coerceAtLeast(0L),
        lastSeenAppVersionCode = envelope.preferences.lastSeenAppVersionCode.coerceAtLeast(0),
    )

    val act = envelope.activity
    val safeProgress = act.progress
        .filterKeys { it.isNotBlank() }
        .mapValues { (_, record) ->
            record.copy(
                bestQuizScore = record.bestQuizScore?.coerceAtLeast(0),
                selectedDecisionOptionId = record.selectedDecisionOptionId?.trim()?.takeIf { it.isNotEmpty() },
                decisionDrivers = record.decisionDrivers.map { it.trim() }.filter { it.isNotEmpty() }.distinct(),
                decisionReasoningNote = record.decisionReasoningNote.trim().take(180),
                reflectionNote = record.reflectionNote?.trim()?.takeIf { it.isNotEmpty() }?.take(2000),
                updatedAtEpochMs = record.updatedAtEpochMs.coerceAtLeast(0L),
            )
        }
    val safeBookmarks = act.bookmarks
        .filterKeys { it.isNotBlank() }
        .mapValues { (_, ts) -> ts.coerceAtLeast(0L) }
    val safeHistory = act.history
        .filter { it.lessonId.isNotBlank() }
        .map { item ->
            item.copy(
                createdAtEpochMs = item.createdAtEpochMs.coerceAtLeast(0L),
                summaryLabel = item.summaryLabel.trim().take(120),
            )
        }
        .distinctBy { Triple(it.id, it.lessonId, it.activityType) }
        .take(200)
    val safeReviewStates = act.reviewStates
        .filter { (key, state) -> key.isNotBlank() && state.lessonId.isNotBlank() }
        .mapValues { (key, state) ->
            state.copy(
                lessonId = state.lessonId.ifBlank { key },
                intervalDays = state.intervalDays.coerceAtLeast(0),
                nextReviewDueAtEpochMs = state.nextReviewDueAtEpochMs.coerceAtLeast(0L),
                lastReviewedAtEpochMs = state.lastReviewedAtEpochMs.coerceAtLeast(0L),
                reviewCount = state.reviewCount.coerceAtLeast(0),
                consecutiveSuccessCount = state.consecutiveSuccessCount.coerceAtLeast(0),
                totalSuccessCount = state.totalSuccessCount.coerceAtLeast(0),
                weakReviewCount = state.weakReviewCount.coerceAtLeast(0),
                lastScorePercent = state.lastScorePercent.coerceIn(0, 100),
            )
        }
    val safeReviewHistory = act.reviewHistory
        .filter { it.lessonId.isNotBlank() }
        .map { item ->
            item.copy(
                timestampEpochMs = item.timestampEpochMs.coerceAtLeast(0L),
                scorePercent = item.scorePercent.coerceIn(0, 100),
                conceptRecallNoteLength = item.conceptRecallNoteLength.coerceAtLeast(0),
                assignedIntervalDays = item.assignedIntervalDays.coerceAtLeast(0),
                nextDueAtEpochMs = item.nextDueAtEpochMs.coerceAtLeast(0L),
            )
        }
        .distinctBy { Triple(it.id, it.lessonId, it.timestampEpochMs) }
        .take(200)
    val safeSimulations = act.decisionSimulations
        .filter { (key, sim) -> key.isNotBlank() && sim.scenarioId.isNotBlank() }
        .mapValues { (key, sim) ->
            sim.copy(
                scenarioId = sim.scenarioId.ifBlank { key },
                identifiedProblem = sim.identifiedProblem.trim().take(240),
                selectedPriorities = sim.selectedPriorities.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(3),
                reasoningNote = sim.reasoningNote.trim().take(280),
                reflectionNote = sim.reflectionNote.trim().take(280),
                updatedAtEpochMs = sim.updatedAtEpochMs.coerceAtLeast(0L),
            )
        }
    val safeExperiments = act.actionExperiments
        .filter { (key, exp) -> key.isNotBlank() && exp.experimentId.isNotBlank() }
        .mapValues { (key, exp) ->
            exp.copy(
                experimentId = exp.experimentId.ifBlank { key },
                plannedAtEpochMs = exp.plannedAtEpochMs?.coerceAtLeast(0L),
                startedAtEpochMs = exp.startedAtEpochMs?.coerceAtLeast(0L),
                completedAtEpochMs = exp.completedAtEpochMs?.coerceAtLeast(0L),
                evaluatedAtEpochMs = exp.evaluatedAtEpochMs?.coerceAtLeast(0L),
                abandonedAtEpochMs = exp.abandonedAtEpochMs?.coerceAtLeast(0L),
                actualOutcomeNote = exp.actualOutcomeNote.trim().take(280),
                obstacleNote = exp.obstacleNote.trim().take(280),
                reflectionNote = exp.reflectionNote.trim().take(280),
                abandonedReason = exp.abandonedReason.trim().take(240),
                updatedAtEpochMs = exp.updatedAtEpochMs.coerceAtLeast(0L),
            )
        }
    val safeActionHistory = act.actionHistory
        .filter { it.entityId.isNotBlank() }
        .map { ev ->
            ev.copy(
                summary = ev.summary.trim().take(140),
                timestampEpochMs = ev.timestampEpochMs.coerceAtLeast(0L),
            )
        }
        .distinctBy { Triple(it.id, it.entityId, it.eventType) }
        .take(250)
    val safeSkillRatings = act.skillSelfRatings
        .filterKeys { it.isNotBlank() }
        .mapValues { (_, v) -> v.coerceIn(0, 100) }
    val safeProjects = act.storedProjects
        .filter { (k, p) -> k.isNotBlank() && p.projectId.isNotBlank() }
        .mapValues { (k, p) ->
            p.copy(
                projectId = p.projectId.ifBlank { k },
                goalTitle = p.goalTitle.trim().take(160),
                reflectionNote = p.reflectionNote.trim().take(400),
                createdAtEpochMs = p.createdAtEpochMs.coerceAtLeast(0L),
                updatedAtEpochMs = p.updatedAtEpochMs.coerceAtLeast(0L),
                tasks = p.tasks.take(30).map { t ->
                    t.copy(
                        title = t.title.trim().take(140),
                        obstacleNote = t.obstacleNote.trim().take(200),
                        outcomeNote = t.outcomeNote.trim().take(200),
                        requiresExplicitUserConfirmation = true,
                    )
                },
            )
        }
    val safeGenSims = act.storedSimulations
        .filter { (k, s) -> k.isNotBlank() && s.simulationId.isNotBlank() }
        .mapValues { (k, s) ->
            s.copy(
                simulationId = s.simulationId.ifBlank { k },
                reflectionNote = s.reflectionNote.trim().take(280),
                updatedAtEpochMs = s.updatedAtEpochMs.coerceAtLeast(0L),
            )
        }
    val safeVaultNotes = act.vaultNotes
        .filter { it.id.isNotBlank() && it.title.isNotBlank() }
        .distinctBy { it.id }
        .take(300)
        .map { n ->
            n.copy(
                title = n.title.trim().take(120),
                body = n.body.trim().take(2000),
                tags = n.tags.map { it.trim().take(32) }.filter { it.isNotEmpty() }.distinct().take(8),
                createdAtEpochMs = n.createdAtEpochMs.coerceAtLeast(0L),
                updatedAtEpochMs = n.updatedAtEpochMs.coerceAtLeast(0L),
            )
        }
    val safeCalibrations = act.calibrationEntries
        .filter { it.id.isNotBlank() && it.predictionStatement.isNotBlank() }
        .distinctBy { it.id }
        .take(300)
        .map { c ->
            c.copy(
                title = c.title.trim().take(120),
                predictionStatement = c.predictionStatement.trim().take(280),
                confidencePercent = c.confidencePercent.coerceIn(1, 99),
                reasoning = c.reasoning.trim().take(400),
                assumptions = c.assumptions.trim().take(280),
                expectedOutcome = c.expectedOutcome.trim().take(280),
                actualOutcomeNote = c.actualOutcomeNote.trim().take(280),
                createdAtEpochMs = c.createdAtEpochMs.coerceAtLeast(0L),
                resolvedAtEpochMs = c.resolvedAtEpochMs?.coerceAtLeast(0L),
            )
        }
    val safeGroupSessions = act.groupSessions
        .filter { it.id.isNotBlank() && it.title.isNotBlank() }
        .distinctBy { it.id }
        .take(100)
        .map { g ->
            g.copy(
                title = g.title.trim().take(120),
                promptQuestion = g.promptQuestion.trim().take(240),
                participants = g.participants.map { it.trim().take(32) }.filter { it.isNotEmpty() }.distinct().take(12),
                notesByParticipant = g.notesByParticipant.filterKeys { it.isNotBlank() }.mapValues { it.value.trim().take(400) },
                createdAtEpochMs = g.createdAtEpochMs.coerceAtLeast(0L),
            )
        }
    val safeCreatorDrafts = act.creatorDrafts
        .filter { it.id.isNotBlank() }
        .distinctBy { it.id }
        .take(100)
        .map { d ->
            val safeSourceUrl = d.sourceUrl.trim().take(240).let { url ->
                if (isValidSafeHttpsUrl(url)) url else ""
            }
            d.copy(
                titleId = d.titleId.trim().take(120),
                titleEn = d.titleEn.trim().take(120),
                summaryId = d.summaryId.trim().take(400),
                summaryEn = d.summaryEn.trim().take(400),
                sourceTitle = d.sourceTitle.trim().take(120),
                sourceUrl = safeSourceUrl,
                createdAtEpochMs = d.createdAtEpochMs.coerceAtLeast(0L),
                updatedAtEpochMs = d.updatedAtEpochMs.coerceAtLeast(0L),
            )
        }
    val safeBenchmarks = act.benchmarkSnapshots
        .filter { it.id.isNotBlank() }
        .distinctBy { it.id }
        .take(100)
        .map { b ->
            b.copy(
                recordedAtEpochMs = b.recordedAtEpochMs.coerceAtLeast(0L),
                actionFollowThroughPercent = b.actionFollowThroughPercent.coerceIn(0, 100),
            )
        }
    val safeDomainEvents = act.domainEvents
        .filter { it.eventId.isNotBlank() }
        .distinctBy { it.eventId }
        .take(250)
        .map { e ->
            e.copy(
                summary = e.summary.trim().take(160),
                timestampEpochMs = e.timestampEpochMs.coerceAtLeast(0L),
            )
        }

    return envelope.copy(
        exportedAtEpochMs = envelope.exportedAtEpochMs.coerceAtLeast(0L),
        preferences = safePrefs,
        activity = act.copy(
            progress = safeProgress,
            bookmarks = safeBookmarks,
            history = safeHistory,
            reviewStates = safeReviewStates,
            reviewHistory = safeReviewHistory,
            decisionSimulations = safeSimulations,
            actionExperiments = safeExperiments,
            actionHistory = safeActionHistory,
            skillSelfRatings = safeSkillRatings,
            storedProjects = safeProjects,
            storedSimulations = safeGenSims,
            vaultNotes = safeVaultNotes,
            calibrationEntries = safeCalibrations,
            groupSessions = safeGroupSessions,
            creatorDrafts = safeCreatorDrafts,
            benchmarkSnapshots = safeBenchmarks,
            domainEvents = safeDomainEvents,
        ),
    )
}

fun encodeCuyaBackup(
    preferences: UserPreferences,
    activity: StoredActivityData,
    exportedAtEpochMs: Long = System.currentTimeMillis(),
): String {
    val unsigned = CuyaBackupEnvelope(
        exportedAtEpochMs = exportedAtEpochMs,
        preferences = preferences,
        activity = activity,
    )
    val signed = unsigned.copy(contentSha256Hex = computeBackupEnvelopeChecksum(unsigned))
    return backupJson.encodeToString(signed)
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
        val expectedChecksum = parsed.contentSha256Hex?.trim()?.lowercase()
        if (!expectedChecksum.isNullOrEmpty()) {
            val actualChecksum = computeBackupEnvelopeChecksum(parsed)
            val validDigest = expectedChecksum.length == 64 && MessageDigest.isEqual(
                actualChecksum.toByteArray(Charsets.UTF_8),
                expectedChecksum.toByteArray(Charsets.UTF_8),
            )
            require(validDigest) {
                "Backup integrity verification failed (SHA-256 mismatch)."
            }
        }
        sanitizeBackupEnvelope(parsed)
    }
}

private fun sanitizeSpreadsheetFormula(value: String): String {
    val firstChar = value.firstOrNull()
    val trimmed = value.trimStart()
    val isFormula = firstChar == '\t' ||
        firstChar == '\r' ||
        trimmed.startsWith('=') ||
        trimmed.startsWith('+') ||
        trimmed.startsWith('@') ||
        (trimmed.startsWith('-') && trimmed.length > 1)
    return if (isFormula) "'$value" else value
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
