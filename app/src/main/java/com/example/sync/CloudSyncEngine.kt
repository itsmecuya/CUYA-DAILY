package com.example.sync

import com.example.core.contracts.CUYA_CONTRACTS_SCHEMA_VERSION
import com.example.core.contracts.verifyPublicHttpsHost
import com.example.identity.AccountIdentityMode
import com.example.identity.AccountSessionState
import com.example.identity.ConsentLedger
import com.example.identity.ConsentScope
import com.example.identity.DRIVE_APPDATA_VAULT_PROVIDER_ID
import com.example.identity.SecureTokenVault
import com.example.integrations.CUYA_BACKUP_SCHEMA_VERSION
import com.example.integrations.CuyaBackupEnvelope
import com.example.integrations.MAX_BACKUP_SIZE_BYTES
import com.example.integrations.computeBackupEnvelopeChecksum
import com.example.integrations.decodeAndValidateBackup
import com.example.integrations.encodeCuyaBackup
import com.example.integrations.sanitizeBackupEnvelope
import com.example.knowledge.sha256Hex
import com.example.model.StoredActivityData
import com.example.model.UserPreferences
import com.example.runtime.ConflictResolutionEngine
import com.example.runtime.ConflictResolutionStrategy
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.URL
import java.security.MessageDigest

const val DRIVE_APPDATA_SCOPE = "https://www.googleapis.com/auth/drive.appdata"
const val DRIVE_BACKUP_FILE_PREFIX = "cuya_daily_backup_"
private const val DRIVE_SNAPSHOT_FILE_PREFIX = "cuya_snapshot_"
private const val MAX_SYNC_PAYLOAD_BYTES = 2 * 1024 * 1024
private const val MAX_PENDING_MUTATIONS = 20
private val DRIVE_FILE_ID_REGEX = Regex("^[a-zA-Z0-9_-]{8,128}$")

private val syncJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

@Serializable
enum class CloudSyncStatus {
    DISABLED_LOCAL_ONLY,
    MISSING_CONSENT,
    OWNER_ACTION_REQUIRED,
    OFFLINE_QUEUED,
    SYNCED,
    ERROR,
}

@Serializable
enum class DriveBackupStatus {
    NOT_CONFIGURED,
    CONFIGURATION_REQUIRED,
    READY_FOR_AUTHORIZATION,
    AUTHORIZATION_REQUIRED,
    CONNECTED,
    BACKUP_AVAILABLE,
    BACKUP_IN_PROGRESS,
    RESTORE_REQUIRES_CONFIRMATION,
    CONSENT_REVOKED,
    OFFLINE,
    UNSUPPORTED,
    ERROR,
}

enum class DriveErrorCategory {
    AUTH_REVOKED_OR_EXPIRED,
    RATE_LIMITED,
    QUOTA_EXCEEDED,
    NOT_FOUND,
    NETWORK_INTERRUPTED,
    MALFORMED_OR_TAMPERED,
    VALIDATION_FAILED,
}

class DriveOperationException(
    val category: DriveErrorCategory,
    val httpStatus: Int? = null,
    val retryAfterSeconds: Long? = null,
    message: String,
    cause: Throwable? = null,
) : Exception(message, cause)

@Serializable
data class DriveBackupFileMetadata(
    val id: String,
    val name: String,
    val sizeBytes: Long = 0L,
    val modifiedTimeIso: String = "",
    val appProperties: Map<String, String> = emptyMap(),
) {
    val contentSha256Hex: String?
        get() = appProperties["sha256"]?.takeIf { it.length == 64 }

    val accountKeyPrefix: String?
        get() = appProperties["accountKeyPrefix"]?.takeIf { it.isNotBlank() }
}

data class DriveBackupUploadReport(
    val fileMetadata: DriveBackupFileMetadata,
    val contentSha256Hex: String,
    val uploadedAtEpochMs: Long,
    val isUpdate: Boolean,
)

data class PendingDriveRestoreBackup(
    val fileMetadata: DriveBackupFileMetadata,
    val verifiedEnvelope: CuyaBackupEnvelope,
    val isIntegrityVerified: Boolean,
    val rawByteSize: Int,
)

data class DriveBackupUiState(
    val status: DriveBackupStatus = DriveBackupStatus.NOT_CONFIGURED,
    val isBusy: Boolean = false,
    val statusMessage: String = "",
    val availableBackups: List<DriveBackupFileMetadata> = emptyList(),
    val latestBackup: DriveBackupFileMetadata? = null,
    val lastSuccessfulBackupAtEpochMs: Long = 0L,
    val lastBackupSizeBytes: Long = 0L,
    val lastIntegrityVerified: Boolean = false,
    val pendingRestore: PendingDriveRestoreBackup? = null,
    val requiresReauthorization: Boolean = false,
)

@Serializable
private data class DriveFileResourceDto(
    val id: String = "",
    val name: String = "",
    val size: String? = null,
    val modifiedTime: String = "",
    val appProperties: Map<String, String> = emptyMap(),
)

@Serializable
private data class DriveFileListResponseDto(
    val nextPageToken: String? = null,
    val files: List<DriveFileResourceDto> = emptyList(),
)

@Serializable
private data class DriveUploadMetadataDto(
    val name: String,
    val parents: List<String>? = null,
    val appProperties: Map<String, String> = emptyMap(),
)

@Serializable
data class CloudSyncSnapshot(
    val schemaVersion: Int = CUYA_CONTRACTS_SCHEMA_VERSION,
    val accountKeyHash: String,
    val revisionEpochMs: Long,
    val deviceLabel: String = "android",
    val preferences: UserPreferences,
    val activity: StoredActivityData,
    val contentSha256Hex: String? = null,
)

fun computeSyncSnapshotChecksum(snapshot: CloudSyncSnapshot): String {
    val canonical = syncJson.encodeToString(snapshot.copy(contentSha256Hex = null))
    return sha256Hex(canonical.toByteArray(Charsets.UTF_8))
}

@Serializable
data class PendingSyncMutation(
    val mutationId: String,
    val accountKeyHash: String,
    val queuedAtEpochMs: Long,
    val summaryLabel: String,
)

data class CloudSyncOperationReport(
    val status: CloudSyncStatus,
    val message: String,
    val accountKeyHash: String? = null,
    val mergedRevisionEpochMs: Long = 0L,
    val pendingMutationsCount: Int = 0,
    val mergedActivity: StoredActivityData? = null,
    val isRp0Guaranteed: Boolean = true,
)

interface CloudSyncAdapter {
    val adapterId: String
    val isConfiguredInBuild: Boolean
    suspend fun pullLatestSnapshot(accountKeyHash: String, authToken: String?): Result<CloudSyncSnapshot?>
    suspend fun pushSnapshot(snapshot: CloudSyncSnapshot, authToken: String?): Result<CloudSyncSnapshot>
}

interface DriveHttpTransport {
    fun execute(
        method: String,
        url: String,
        bearerToken: String,
        contentType: String? = null,
        bodyBytes: ByteArray? = null,
        maxResponseBytes: Int = MAX_BACKUP_SIZE_BYTES,
    ): DriveHttpResponse
}

data class DriveHttpResponse(
    val statusCode: Int,
    val body: String,
    val retryAfterSeconds: Long? = null,
)

class HttpsDriveHttpTransport(
    private val hostAddressResolver: (String) -> List<InetAddress> = {
        InetAddress.getAllByName(it).toList()
    },
) : DriveHttpTransport {

    override fun execute(
        method: String,
        url: String,
        bearerToken: String,
        contentType: String?,
        bodyBytes: ByteArray?,
        maxResponseBytes: Int,
    ): DriveHttpResponse {
        verifyPublicHttpsHost(url, hostAddressResolver)
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 10_000
            readTimeout = 15_000
            instanceFollowRedirects = false
            setRequestProperty("Authorization", "Bearer $bearerToken")
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "CUYA-DAILY-Android/1.9 (drive-appdata)")
            if (contentType != null) {
                setRequestProperty("Content-Type", contentType)
            }
            if (bodyBytes != null) {
                doOutput = true
            }
        }
        return try {
            if (bodyBytes != null) {
                conn.outputStream.use { it.write(bodyBytes) }
            }
            val code = conn.responseCode
            val retryAfter = conn.getHeaderField("Retry-After")?.trim()?.toLongOrNull()
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val bodyText = if (stream != null) readBoundedUtf8(stream, maxResponseBytes) else ""
            DriveHttpResponse(
                statusCode = code,
                body = bodyText,
                retryAfterSeconds = retryAfter,
            )
        } finally {
            conn.disconnect()
        }
    }

    private fun readBoundedUtf8(stream: InputStream, maxBytes: Int): String {
        val out = ByteArrayOutputStream()
        val buf = ByteArray(4096)
        var total = 0
        stream.use { input ->
            while (true) {
                val read = input.read(buf, 0, minOf(buf.size, (maxBytes + 1) - total))
                if (read <= 0) break
                total += read
                if (total > maxBytes) {
                    throw DriveOperationException(
                        category = DriveErrorCategory.VALIDATION_FAILED,
                        message = "Drive payload exceeded maximum allowed $maxBytes bytes.",
                    )
                }
                out.write(buf, 0, read)
            }
        }
        return out.toString(Charsets.UTF_8.name())
    }
}

/**
 * Default Rp0 unconfigured sync adapter: honestly explains that automatic cloud sync
 * is waiting on owner OAuth/backend provisioning while SAF Drive backup works immediately.
 */
class LocalSafNullSyncAdapter : CloudSyncAdapter {
    override val adapterId: String = "local_saf_unconfigured"
    override val isConfiguredInBuild: Boolean = false

    override suspend fun pullLatestSnapshot(accountKeyHash: String, authToken: String?): Result<CloudSyncSnapshot?> =
        Result.failure(IllegalStateException("OWNER_ACTION_REQUIRED: Remote cloud sync adapter is not provisioned."))

    override suspend fun pushSnapshot(snapshot: CloudSyncSnapshot, authToken: String?): Result<CloudSyncSnapshot> =
        Result.failure(IllegalStateException("OWNER_ACTION_REQUIRED: Remote cloud sync adapter is not provisioned."))
}

/**
 * Official Google Drive `appDataFolder` REST v3 adapter (`drive.appdata` scope ONLY).
 * Enforces HTTPS + DNS SSRF validation, no redirects, pagination, SHA-256 integrity checks,
 * bounded payload sizes (5 MB backup / 2 MB sync), and safe rate-limit/auth/interruption handling.
 */
class GoogleDriveAppDataContractAdapter(
    private val isDriveAppDataProvisionedInBuild: Boolean = false,
    private val hostAddressResolver: (String) -> List<InetAddress> = {
        InetAddress.getAllByName(it).toList()
    },
    private val transport: DriveHttpTransport = HttpsDriveHttpTransport(hostAddressResolver),
) : CloudSyncAdapter {
    override val adapterId: String = "google_drive_appdata"
    override val isConfiguredInBuild: Boolean = isDriveAppDataProvisionedInBuild

    private fun backupFileName(accountKeyHash: String): String =
        "${DRIVE_BACKUP_FILE_PREFIX}${accountKeyHash.take(16)}.json"

    private fun snapshotFileName(accountKeyHash: String): String =
        "${DRIVE_SNAPSHOT_FILE_PREFIX}${accountKeyHash.take(16)}.json"

    private fun throwForHttpError(response: DriveHttpResponse, contextLabel: String): Nothing {
        val code = response.statusCode
        val lowerBody = response.body.lowercase()
        when {
            code == 401 -> throw DriveOperationException(
                category = DriveErrorCategory.AUTH_REVOKED_OR_EXPIRED,
                httpStatus = code,
                message = "Google Drive authorization expired or was revoked (HTTP 401). Please re-authorize Drive backup.",
            )
            code == 429 || (code == 403 && (lowerBody.contains("ratelimit") || lowerBody.contains("userratelimitexceeded"))) -> {
                val waitSuffix = response.retryAfterSeconds?.let { " Retry after ${it}s." }.orEmpty()
                throw DriveOperationException(
                    category = DriveErrorCategory.RATE_LIMITED,
                    httpStatus = code,
                    retryAfterSeconds = response.retryAfterSeconds,
                    message = "Google Drive rate limit reached (HTTP $code). Local data is safe.$waitSuffix",
                )
            }
            code == 403 && (lowerBody.contains("storagequotaexceeded") || lowerBody.contains("quotaexceeded")) -> {
                throw DriveOperationException(
                    category = DriveErrorCategory.QUOTA_EXCEEDED,
                    httpStatus = code,
                    message = "Google Drive storage quota exceeded (HTTP 403). Local backups remain unaffected.",
                )
            }
            code == 403 -> throw DriveOperationException(
                category = DriveErrorCategory.AUTH_REVOKED_OR_EXPIRED,
                httpStatus = code,
                message = "Google Drive permission denied or revoked (HTTP 403). Re-authorize drive.appdata access.",
            )
            code == 404 -> throw DriveOperationException(
                category = DriveErrorCategory.NOT_FOUND,
                httpStatus = code,
                message = "Backup file was not found in Google Drive appDataFolder (HTTP 404).",
            )
            else -> throw DriveOperationException(
                category = DriveErrorCategory.NETWORK_INTERRUPTED,
                httpStatus = code,
                message = "$contextLabel failed cleanly (HTTP $code).",
            )
        }
    }

    private fun ensureSuccess(response: DriveHttpResponse, contextLabel: String) {
        if (response.statusCode !in 200..299) {
            throwForHttpError(response, contextLabel)
        }
    }

    private fun requireConfiguredAndToken(authToken: String?): String {
        if (!isConfiguredInBuild) {
            throw IllegalStateException("OWNER_ACTION_REQUIRED: Google Drive appDataFolder sync is not enabled in this build.")
        }
        val token = authToken?.trim().orEmpty()
        if (token.isEmpty()) {
            throw DriveOperationException(
                category = DriveErrorCategory.AUTH_REVOKED_OR_EXPIRED,
                message = "Google OAuth access token with drive.appdata scope is required.",
            )
        }
        return token
    }

    private fun encodeUrlParam(raw: String): String =
        java.net.URLEncoder.encode(raw, Charsets.UTF_8.name())

    private fun findSnapshotFileId(accountKeyHash: String, token: String): String? {
        val targetName = snapshotFileName(accountKeyHash)
        var pageToken: String? = null
        var pages = 0
        while (pages < 5) {
            pages++
            val baseUrl = buildString {
                append("https://www.googleapis.com/drive/v3/files?spaces=appDataFolder")
                append("&q=").append(encodeUrlParam("name='$targetName' and trashed=false"))
                append("&fields=").append(encodeUrlParam("nextPageToken,files(id,name,modifiedTime)"))
                append("&pageSize=20")
                if (!pageToken.isNullOrBlank()) {
                    append("&pageToken=").append(encodeUrlParam(pageToken))
                }
            }
            val res = transport.execute("GET", baseUrl, token, maxResponseBytes = MAX_SYNC_PAYLOAD_BYTES)
            ensureSuccess(res, "Drive appData list")
            val parsed = syncJson.decodeFromString<DriveFileListResponseDto>(res.body)
            val match = parsed.files.firstOrNull { file ->
                file.name == targetName && DRIVE_FILE_ID_REGEX.matches(file.id)
            }
            if (match != null) return match.id
            pageToken = parsed.nextPageToken?.takeIf { it.isNotBlank() } ?: break
        }
        return null
    }

    suspend fun listAppDataBackups(
        accountKeyHash: String,
        authToken: String?,
        maxPages: Int = 5,
    ): Result<List<DriveBackupFileMetadata>> = withContext(Dispatchers.IO) {
        runCatching {
            val token = requireConfiguredAndToken(authToken)
            val expectedBackupName = backupFileName(accountKeyHash)
            val expectedSnapshotName = snapshotFileName(accountKeyHash)
            val collected = ArrayList<DriveBackupFileMetadata>()
            var pageToken: String? = null
            var pages = 0
            while (pages < maxPages.coerceIn(1, 10)) {
                pages++
                val url = buildString {
                    append("https://www.googleapis.com/drive/v3/files?spaces=appDataFolder")
                    append("&fields=").append(
                        encodeUrlParam("nextPageToken,files(id,name,size,modifiedTime,appProperties)"),
                    )
                    append("&orderBy=").append(encodeUrlParam("modifiedTime desc"))
                    append("&pageSize=50")
                    if (!pageToken.isNullOrBlank()) {
                        append("&pageToken=").append(encodeUrlParam(pageToken))
                    }
                }
                val res = try {
                    transport.execute("GET", url, token, maxResponseBytes = MAX_SYNC_PAYLOAD_BYTES)
                } catch (io: IOException) {
                    throw DriveOperationException(
                        category = DriveErrorCategory.NETWORK_INTERRUPTED,
                        message = "Interrupted while listing Google Drive backups.",
                        cause = io,
                    )
                }
                ensureSuccess(res, "Drive appData list")
                val parsed = runCatching {
                    syncJson.decodeFromString<DriveFileListResponseDto>(res.body)
                }.getOrElse { err ->
                    throw DriveOperationException(
                        category = DriveErrorCategory.MALFORMED_OR_TAMPERED,
                        message = "Malformed Drive appDataFolder listing response.",
                        cause = err,
                    )
                }
                parsed.files.forEach { file ->
                    val isOwnedName = file.name == expectedBackupName || file.name == expectedSnapshotName
                    if (isOwnedName && DRIVE_FILE_ID_REGEX.matches(file.id)) {
                        collected += DriveBackupFileMetadata(
                            id = file.id,
                            name = file.name,
                            sizeBytes = file.size?.toLongOrNull()?.coerceAtLeast(0L) ?: 0L,
                            modifiedTimeIso = file.modifiedTime,
                            appProperties = file.appProperties,
                        )
                    }
                }
                pageToken = parsed.nextPageToken?.takeIf { it.isNotBlank() } ?: break
            }
            collected.sortedByDescending { it.modifiedTimeIso }
        }
    }

    suspend fun uploadBackupEnvelope(
        accountKeyHash: String,
        envelope: CuyaBackupEnvelope,
        authToken: String?,
        nowEpochMs: Long = System.currentTimeMillis(),
    ): Result<DriveBackupUploadReport> = withContext(Dispatchers.IO) {
        runCatching {
            val token = requireConfiguredAndToken(authToken)
            val sanitized = sanitizeBackupEnvelope(
                envelope.copy(
                    schemaVersion = CUYA_BACKUP_SCHEMA_VERSION,
                    exportedAtEpochMs = nowEpochMs.coerceAtLeast(0L),
                ),
            )
            val checksum = computeBackupEnvelopeChecksum(sanitized)
            val encodedJson = encodeCuyaBackup(
                preferences = sanitized.preferences,
                activity = sanitized.activity,
                exportedAtEpochMs = sanitized.exportedAtEpochMs,
            )
            val jsonBytes = encodedJson.toByteArray(Charsets.UTF_8)
            if (jsonBytes.size > MAX_BACKUP_SIZE_BYTES) {
                throw DriveOperationException(
                    category = DriveErrorCategory.VALIDATION_FAILED,
                    message = "Backup exceeds maximum 5 MB Drive appDataFolder limit.",
                )
            }

            val existing = listAppDataBackups(accountKeyHash, token)
                .getOrThrow()
                .firstOrNull { it.name == backupFileName(accountKeyHash) }
            val boundary = "cuya_drive_backup_${sanitized.exportedAtEpochMs}"
            val fileName = backupFileName(accountKeyHash)
            val metaDto = DriveUploadMetadataDto(
                name = fileName,
                parents = if (existing == null) listOf("appDataFolder") else null,
                appProperties = mapOf(
                    "app" to "CUYA_DAILY",
                    "schemaVersion" to CUYA_BACKUP_SCHEMA_VERSION.toString(),
                    "sha256" to checksum,
                    "accountKeyPrefix" to accountKeyHash.take(16),
                ),
            )
            val metaJson = syncJson.encodeToString(metaDto)
            val multipart = buildString {
                append("--$boundary\r\n")
                append("Content-Type: application/json; charset=UTF-8\r\n\r\n")
                append(metaJson)
                append("\r\n--$boundary\r\n")
                append("Content-Type: application/json; charset=UTF-8\r\n\r\n")
                append(encodedJson)
                append("\r\n--$boundary--")
            }.toByteArray(Charsets.UTF_8)

            val uploadUrl = if (existing == null) {
                "https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart&fields=id,name,size,modifiedTime,appProperties"
            } else {
                "https://www.googleapis.com/upload/drive/v3/files/${existing.id}?uploadType=multipart&fields=id,name,size,modifiedTime,appProperties"
            }
            val method = if (existing == null) "POST" else "PATCH"
            val res = try {
                transport.execute(
                    method = method,
                    url = uploadUrl,
                    bearerToken = token,
                    contentType = "multipart/related; boundary=$boundary",
                    bodyBytes = multipart,
                    maxResponseBytes = MAX_SYNC_PAYLOAD_BYTES,
                )
            } catch (io: IOException) {
                throw DriveOperationException(
                    category = DriveErrorCategory.NETWORK_INTERRUPTED,
                    message = "Upload interrupted before confirmation. Local data remains intact.",
                    cause = io,
                )
            }
            ensureSuccess(res, "Drive backup upload")

            val parsedDto = runCatching {
                syncJson.decodeFromString<DriveFileResourceDto>(res.body)
            }.getOrNull()
            val resolvedId = parsedDto?.id?.takeIf { DRIVE_FILE_ID_REGEX.matches(it) } ?: existing?.id ?: "uploaded_appdata"
            val metadata = DriveBackupFileMetadata(
                id = resolvedId,
                name = parsedDto?.name?.takeIf { it.isNotBlank() } ?: fileName,
                sizeBytes = parsedDto?.size?.toLongOrNull()?.coerceAtLeast(0L) ?: jsonBytes.size.toLong(),
                modifiedTimeIso = parsedDto?.modifiedTime.orEmpty(),
                appProperties = parsedDto?.appProperties?.ifEmpty { metaDto.appProperties } ?: metaDto.appProperties,
            )
            DriveBackupUploadReport(
                fileMetadata = metadata,
                contentSha256Hex = checksum,
                uploadedAtEpochMs = sanitized.exportedAtEpochMs,
                isUpdate = existing != null,
            )
        }
    }

    suspend fun downloadAndVerifyBackup(
        fileMetadata: DriveBackupFileMetadata,
        expectedAccountKeyHash: String,
        authToken: String?,
    ): Result<PendingDriveRestoreBackup> = withContext(Dispatchers.IO) {
        runCatching {
            val token = requireConfiguredAndToken(authToken)
            if (!DRIVE_FILE_ID_REGEX.matches(fileMetadata.id)) {
                throw DriveOperationException(
                    category = DriveErrorCategory.VALIDATION_FAILED,
                    message = "Rejected malformed Drive backup file identifier.",
                )
            }
            val ownerPrefix = fileMetadata.accountKeyPrefix
            if (!ownerPrefix.isNullOrBlank() && ownerPrefix != expectedAccountKeyHash.take(16)) {
                throw DriveOperationException(
                    category = DriveErrorCategory.VALIDATION_FAILED,
                    message = "Rejected Drive backup belonging to a different Google account.",
                )
            }

            val downloadUrl = "https://www.googleapis.com/drive/v3/files/${fileMetadata.id}?alt=media"
            val res = try {
                transport.execute(
                    method = "GET",
                    url = downloadUrl,
                    bearerToken = token,
                    maxResponseBytes = MAX_BACKUP_SIZE_BYTES,
                )
            } catch (io: IOException) {
                throw DriveOperationException(
                    category = DriveErrorCategory.NETWORK_INTERRUPTED,
                    message = "Backup download was interrupted. Local data was not modified.",
                    cause = io,
                )
            }
            ensureSuccess(res, "Drive backup download")

            val raw = res.body
            if (raw.isBlank()) {
                throw DriveOperationException(
                    category = DriveErrorCategory.MALFORMED_OR_TAMPERED,
                    message = "Downloaded Google Drive backup file is empty.",
                )
            }
            val envelope = decodeAndValidateBackup(raw).getOrElse { err ->
                throw DriveOperationException(
                    category = DriveErrorCategory.MALFORMED_OR_TAMPERED,
                    message = err.message ?: "Downloaded Drive backup failed schema or integrity checks.",
                    cause = err,
                )
            }

            // Cross-check Drive file appProperties sha256 if present alongside envelope sha256
            val expectedPropSha = fileMetadata.contentSha256Hex?.lowercase()
            if (!expectedPropSha.isNullOrBlank()) {
                val computed = computeBackupEnvelopeChecksum(envelope)
                val matches = MessageDigest.isEqual(
                    computed.toByteArray(Charsets.UTF_8),
                    expectedPropSha.toByteArray(Charsets.UTF_8),
                )
                if (!matches) {
                    throw DriveOperationException(
                        category = DriveErrorCategory.MALFORMED_OR_TAMPERED,
                        message = "Drive backup metadata checksum mismatch (SHA-256 verification failed).",
                    )
                }
            }

            PendingDriveRestoreBackup(
                fileMetadata = fileMetadata,
                verifiedEnvelope = envelope,
                isIntegrityVerified = !envelope.contentSha256Hex.isNullOrBlank(),
                rawByteSize = raw.toByteArray(Charsets.UTF_8).size,
            )
        }
    }

    suspend fun deleteAppDataBackup(
        fileId: String,
        accountKeyHash: String,
        authToken: String?,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val token = requireConfiguredAndToken(authToken)
            if (!DRIVE_FILE_ID_REGEX.matches(fileId)) {
                throw DriveOperationException(
                    category = DriveErrorCategory.VALIDATION_FAILED,
                    message = "Rejected invalid Drive file ID for deletion.",
                )
            }
            val ownedFiles = listAppDataBackups(accountKeyHash, token).getOrThrow()
            val owned = ownedFiles.any { it.id == fileId }
            if (!owned) {
                throw DriveOperationException(
                    category = DriveErrorCategory.VALIDATION_FAILED,
                    message = "Refused deletion: target file was not found among this app's appDataFolder backups.",
                )
            }
            val deleteUrl = "https://www.googleapis.com/drive/v3/files/$fileId"
            val res = try {
                transport.execute(
                    method = "DELETE",
                    url = deleteUrl,
                    bearerToken = token,
                    maxResponseBytes = 64 * 1024,
                )
            } catch (io: IOException) {
                throw DriveOperationException(
                    category = DriveErrorCategory.NETWORK_INTERRUPTED,
                    message = "Delete request interrupted before completion.",
                    cause = io,
                )
            }
            ensureSuccess(res, "Drive backup delete")
        }
    }

    override suspend fun pullLatestSnapshot(accountKeyHash: String, authToken: String?): Result<CloudSyncSnapshot?> =
        withContext(Dispatchers.IO) {
            runCatching {
                val token = requireConfiguredAndToken(authToken)
                val fileId = findSnapshotFileId(accountKeyHash, token) ?: return@runCatching null
                val downloadUrl = "https://www.googleapis.com/drive/v3/files/$fileId?alt=media"
                val res = transport.execute("GET", downloadUrl, token, maxResponseBytes = MAX_SYNC_PAYLOAD_BYTES)
                ensureSuccess(res, "Drive appData read")
                syncJson.decodeFromString<CloudSyncSnapshot>(res.body)
            }
        }

    override suspend fun pushSnapshot(snapshot: CloudSyncSnapshot, authToken: String?): Result<CloudSyncSnapshot> =
        withContext(Dispatchers.IO) {
            runCatching {
                val token = requireConfiguredAndToken(authToken)
                val signedSnapshot = snapshot.copy(
                    contentSha256Hex = snapshot.contentSha256Hex ?: computeSyncSnapshotChecksum(snapshot),
                )
                val bodyBytes = syncJson.encodeToString(signedSnapshot).toByteArray(Charsets.UTF_8)
                require(bodyBytes.size <= MAX_SYNC_PAYLOAD_BYTES) {
                    "Snapshot exceeds 2 MB sync safety limit."
                }
                val existingFileId = findSnapshotFileId(signedSnapshot.accountKeyHash, token)
                val boundary = "cuya_sync_${signedSnapshot.revisionEpochMs}"
                val metaDto = DriveUploadMetadataDto(
                    name = snapshotFileName(signedSnapshot.accountKeyHash),
                    parents = if (existingFileId.isNullOrBlank()) listOf("appDataFolder") else null,
                )
                val metaJson = syncJson.encodeToString(metaDto)
                val multipart = buildString {
                    append("--$boundary\r\n")
                    append("Content-Type: application/json; charset=UTF-8\r\n\r\n")
                    append(metaJson)
                    append("\r\n--$boundary\r\n")
                    append("Content-Type: application/json; charset=UTF-8\r\n\r\n")
                    append(bodyBytes.toString(Charsets.UTF_8))
                    append("\r\n--$boundary--")
                }.toByteArray(Charsets.UTF_8)

                val uploadUrl = if (existingFileId.isNullOrBlank()) {
                    "https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart"
                } else {
                    "https://www.googleapis.com/upload/drive/v3/files/$existingFileId?uploadType=multipart"
                }
                val method = if (existingFileId.isNullOrBlank()) "POST" else "PATCH"
                val res = transport.execute(
                    method = method,
                    url = uploadUrl,
                    bearerToken = token,
                    contentType = "multipart/related; boundary=$boundary",
                    bodyBytes = multipart,
                    maxResponseBytes = MAX_SYNC_PAYLOAD_BYTES,
                )
                ensureSuccess(res, "Drive appData upload")
                signedSnapshot
            }
        }
}

/**
 * Coordinates optional multi-device synchronization with strict account isolation,
 * offline mutation queueing, schema validation, and deterministic conflict merge.
 */
class SyncEngineCoordinator(
    private val adapter: CloudSyncAdapter = LocalSafNullSyncAdapter(),
    private val tokenVault: SecureTokenVault? = null,
    private val clockEpochMs: () -> Long = { System.currentTimeMillis() },
) {
    private val syncMutex = Mutex()
    private val pendingMutations = ArrayList<PendingSyncMutation>()

    fun computeAccountKeyHash(subjectIdHash: String): String =
        sha256Hex("cuya_sync_acct:${subjectIdHash.trim()}".toByteArray(Charsets.UTF_8)).take(32)

    fun pendingQueueSnapshot(): List<PendingSyncMutation> = synchronized(pendingMutations) {
        pendingMutations.toList()
    }

    fun queueLocalMutation(
        accountSubjectHash: String?,
        summaryLabel: String,
        nowEpochMs: Long = clockEpochMs(),
    ) {
        val acct = accountSubjectHash?.trim()?.takeIf { it.isNotEmpty() } ?: return
        val keyHash = computeAccountKeyHash(acct)
        synchronized(pendingMutations) {
            if (pendingMutations.size >= MAX_PENDING_MUTATIONS) {
                pendingMutations.removeAt(0)
            }
            pendingMutations += PendingSyncMutation(
                mutationId = "mut_$nowEpochMs",
                accountKeyHash = keyHash,
                queuedAtEpochMs = nowEpochMs,
                summaryLabel = summaryLabel.trim().take(80),
            )
        }
    }

    fun clearPendingMutationsForSubject(accountSubjectHash: String?) {
        val acct = accountSubjectHash?.trim()?.takeIf { it.isNotEmpty() } ?: return
        val keyHash = computeAccountKeyHash(acct)
        synchronized(pendingMutations) {
            pendingMutations.removeAll { it.accountKeyHash == keyHash }
        }
    }

    fun clearAllPendingMutations() {
        synchronized(pendingMutations) {
            pendingMutations.clear()
        }
    }

    suspend fun syncNow(
        session: AccountSessionState,
        consentLedger: ConsentLedger,
        isOnline: Boolean,
        localPreferences: UserPreferences,
        localActivity: StoredActivityData,
        authScopeTokenProviderId: String = DRIVE_APPDATA_VAULT_PROVIDER_ID,
    ): CloudSyncOperationReport = syncMutex.withLock {
        val now = clockEpochMs()
        if (session.mode != AccountIdentityMode.GOOGLE_OAUTH_USER_CONTROLLED || session.subjectIdHash.isNullOrBlank()) {
            return@withLock CloudSyncOperationReport(
                status = CloudSyncStatus.DISABLED_LOCAL_ONLY,
                message = "Local-only mode active; no cloud sync triggered.",
                pendingMutationsCount = pendingQueueSnapshot().size,
            )
        }
        if (!consentLedger.hasActiveConsent(ConsentScope.MULTI_DEVICE_SYNC)) {
            return@withLock CloudSyncOperationReport(
                status = CloudSyncStatus.MISSING_CONSENT,
                message = "Grant MULTI_DEVICE_SYNC consent before synchronizing.",
                pendingMutationsCount = pendingQueueSnapshot().size,
            )
        }

        val accountKey = computeAccountKeyHash(session.subjectIdHash)
        if (!isOnline) {
            queueLocalMutation(session.subjectIdHash, "offline_sync_request", now)
            return@withLock CloudSyncOperationReport(
                status = CloudSyncStatus.OFFLINE_QUEUED,
                message = "Device offline; local changes stay safe and sync request is queued.",
                accountKeyHash = accountKey,
                pendingMutationsCount = pendingQueueSnapshot().count { it.accountKeyHash == accountKey },
            )
        }

        if (!adapter.isConfiguredInBuild) {
            return@withLock CloudSyncOperationReport(
                status = CloudSyncStatus.OWNER_ACTION_REQUIRED,
                message = "OWNER_ACTION_REQUIRED: Cloud sync backend/Drive scope is not provisioned yet. Use SAF JSON Backup at Rp0.",
                accountKeyHash = accountKey,
                pendingMutationsCount = pendingQueueSnapshot().count { it.accountKeyHash == accountKey },
            )
        }

        val token = tokenVault?.readSecretToken(authScopeTokenProviderId, now)
        val pullResult = try {
            adapter.pullLatestSnapshot(accountKey, token)
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (t: Throwable) {
            Result.failure(t)
        }

        if (pullResult.isFailure) {
            val err = pullResult.exceptionOrNull()
            if (err is DriveOperationException && err.category == DriveErrorCategory.AUTH_REVOKED_OR_EXPIRED) {
                tokenVault?.revoke(authScopeTokenProviderId, now)
            }
            return@withLock CloudSyncOperationReport(
                status = CloudSyncStatus.ERROR,
                message = "Cloud pull failed safely: ${err?.message ?: "Unknown error"}",
                accountKeyHash = accountKey,
                pendingMutationsCount = pendingQueueSnapshot().count { it.accountKeyHash == accountKey },
            )
        }

        val remote = pullResult.getOrNull()
        val mergedActivity = if (remote != null) {
            if (remote.accountKeyHash != accountKey) {
                return@withLock CloudSyncOperationReport(
                    status = CloudSyncStatus.ERROR,
                    message = "Account isolation rejected snapshot belonging to a different account key.",
                    accountKeyHash = accountKey,
                )
            }
            if (remote.schemaVersion != CUYA_CONTRACTS_SCHEMA_VERSION) {
                return@withLock CloudSyncOperationReport(
                    status = CloudSyncStatus.ERROR,
                    message = "Unsupported remote sync schemaVersion=${remote.schemaVersion}.",
                    accountKeyHash = accountKey,
                )
            }
            val expectedRemoteSha = remote.contentSha256Hex?.trim()?.lowercase()
            if (!expectedRemoteSha.isNullOrEmpty()) {
                val actualRemoteSha = computeSyncSnapshotChecksum(remote)
                val integrityOk = expectedRemoteSha.length == 64 && MessageDigest.isEqual(
                    actualRemoteSha.toByteArray(Charsets.UTF_8),
                    expectedRemoteSha.toByteArray(Charsets.UTF_8),
                )
                if (!integrityOk) {
                    return@withLock CloudSyncOperationReport(
                        status = CloudSyncStatus.ERROR,
                        message = "Remote snapshot integrity verification failed (SHA-256 mismatch).",
                        accountKeyHash = accountKey,
                    )
                }
            }
            val safeRemote = sanitizeBackupEnvelope(
                CuyaBackupEnvelope(
                    schemaVersion = remote.schemaVersion,
                    preferences = remote.preferences,
                    activity = remote.activity,
                ),
            )
            ConflictResolutionEngine.mergeStoredActivity(
                local = localActivity,
                remote = safeRemote.activity,
                strategy = ConflictResolutionStrategy.MERGE_PROTECT_COMPLETION,
            )
        } else {
            localActivity
        }

        val unsignedOutgoing = CloudSyncSnapshot(
            schemaVersion = CUYA_CONTRACTS_SCHEMA_VERSION,
            accountKeyHash = accountKey,
            revisionEpochMs = now,
            preferences = localPreferences.copy(lastCloudSyncEpochMs = now),
            activity = mergedActivity,
        )
        val outgoing = unsignedOutgoing.copy(
            contentSha256Hex = computeSyncSnapshotChecksum(unsignedOutgoing),
        )

        val pushResult = try {
            adapter.pushSnapshot(outgoing, token)
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (t: Throwable) {
            Result.failure(t)
        }

        if (pushResult.isFailure) {
            val err = pushResult.exceptionOrNull()
            if (err is DriveOperationException && err.category == DriveErrorCategory.AUTH_REVOKED_OR_EXPIRED) {
                tokenVault?.revoke(authScopeTokenProviderId, now)
            }
            return@withLock CloudSyncOperationReport(
                status = CloudSyncStatus.ERROR,
                message = "Cloud push failed safely: ${err?.message ?: "Unknown error"}",
                accountKeyHash = accountKey,
                mergedActivity = mergedActivity,
            )
        }

        synchronized(pendingMutations) {
            pendingMutations.removeAll { it.accountKeyHash == accountKey }
        }

        CloudSyncOperationReport(
            status = CloudSyncStatus.SYNCED,
            message = "Synchronized safely for isolated account ${accountKey.take(10)}…",
            accountKeyHash = accountKey,
            mergedRevisionEpochMs = now,
            pendingMutationsCount = pendingQueueSnapshot().size,
            mergedActivity = mergedActivity,
        )
    }
}
