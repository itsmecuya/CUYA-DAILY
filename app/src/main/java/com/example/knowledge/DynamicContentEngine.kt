package com.example.knowledge

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.security.MessageDigest

const val DYNAMIC_MANIFEST_SCHEMA_VERSION = 1

@Serializable
data class DynamicContentPackItem(
    val id: String,
    val version: Int,
    val language: String,
    val categoryId: String,
    val title: String,
    val sourceName: String,
    val license: String,
    val attribution: String,
    val contentUrl: String,
    val sha256Hex: String,
    val sizeBytes: Long,
    val publishedDate: String = "",
    val updatedDate: String = "",
)

@Serializable
data class DynamicContentManifest(
    val app: String = "CUYA DAILY",
    val schemaVersion: Int = DYNAMIC_MANIFEST_SCHEMA_VERSION,
    val manifestVersion: Int = 1,
    val generatedAt: String = "",
    val packs: List<DynamicContentPackItem> = emptyList(),
)

private val manifestJson = Json {
    ignoreUnknownKeys = true
    isLenient = false
}

fun sha256Hex(bytes: ByteArray): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
    return digest.joinToString("") { "%02x".format(it) }
}

fun isValidSha256Hex(hex: String): Boolean =
    hex.length == 64 && hex.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }

/**
 * Validates a declarative content manifest strictly.
 * Rejects non-HTTPS URLs, missing attribution/license, unsupported schema versions,
 * malformed checksums, and any pack referencing executable extensions (.dex/.apk/.so/.jar/.js).
 */
fun parseAndValidateManifest(rawJson: String): Result<DynamicContentManifest> {
    if (rawJson.isBlank()) {
        return Result.failure(IllegalArgumentException("Manifest JSON is empty."))
    }
    return runCatching {
        val manifest = manifestJson.decodeFromString<DynamicContentManifest>(rawJson)
        require(manifest.app == "CUYA DAILY") { "Invalid manifest app identifier." }
        require(manifest.schemaVersion in 1..DYNAMIC_MANIFEST_SCHEMA_VERSION) {
            "Unsupported manifest schema version: ${manifest.schemaVersion}"
        }
        val forbiddenExtensions = listOf(".dex", ".apk", ".so", ".jar", ".sh", ".js", ".exe")
        manifest.packs.forEach { pack ->
            require(pack.id.isNotBlank()) { "Pack id must not be blank." }
            require(pack.version >= 1) { "Pack version must be >= 1 for ${pack.id}." }
            require(pack.license.isNotBlank()) { "Pack license is required for ${pack.id}." }
            require(pack.attribution.isNotBlank()) { "Pack attribution is required for ${pack.id}." }
            require(pack.sizeBytes in 1..25_000_000L) { "Pack size out of safe bounds for ${pack.id}." }
            require(pack.contentUrl.startsWith("https://", ignoreCase = true)) {
                "Only HTTPS content URLs are permitted for ${pack.id}."
            }
            val lowerUrl = pack.contentUrl.lowercase()
            require(forbiddenExtensions.none { lowerUrl.endsWith(it) }) {
                "Executable content types are strictly prohibited for ${pack.id}."
            }
            require(isValidSha256Hex(pack.sha256Hex)) {
                "Invalid SHA-256 checksum format for ${pack.id}."
            }
        }
        manifest
    }
}

/**
 * Verifies payload bytes against expected SHA-256 before writing atomically.
 * Preserves the last-known-good file if verification or rename fails.
 */
fun verifyAndWritePackAtomically(
    targetFile: File,
    payload: ByteArray,
    expectedSha256Hex: String,
): Result<Unit> = runCatching {
    require(isValidSha256Hex(expectedSha256Hex)) { "Invalid expected checksum format." }
    val actualHash = sha256Hex(payload)
    require(actualHash.equals(expectedSha256Hex, ignoreCase = true)) {
        "Checksum mismatch: expected $expectedSha256Hex, got $actualHash"
    }
    targetFile.parentFile?.mkdirs()
    val tmpFile = File(targetFile.parentFile, "${targetFile.name}.tmp")
    tmpFile.writeBytes(payload)
    if (targetFile.exists()) {
        val backupFile = File(targetFile.parentFile, "${targetFile.name}.bak")
        targetFile.copyTo(backupFile, overwrite = true)
        if (!tmpFile.renameTo(targetFile)) {
            backupFile.copyTo(targetFile, overwrite = true)
            tmpFile.delete()
            error("Atomic rename failed; restored last-known-good pack.")
        }
        backupFile.delete()
    } else if (!tmpFile.renameTo(targetFile)) {
        tmpFile.delete()
        error("Atomic rename failed for new content pack.")
    }
}
