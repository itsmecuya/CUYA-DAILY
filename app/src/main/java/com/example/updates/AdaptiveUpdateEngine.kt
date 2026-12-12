package com.example.updates

import com.example.core.contracts.CUYA_CONTRACTS_SCHEMA_VERSION
import com.example.core.contracts.ContractSchemaRegistry
import com.example.core.contracts.FeatureConfigEntry
import com.example.knowledge.isValidSha256Hex
import com.example.knowledge.sha256Hex
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

const val ADAPTIVE_UPDATE_SCHEMA_VERSION = 1

@Serializable
enum class RemotePackCategory {
    LEARNING_LESSONS,
    KNOWLEDGE_RECORDS,
    REFERENCES_PROVENANCE,
    CASE_STUDIES,
    EXERCISES,
    SIMULATIONS,
    EXPERIMENT_DEFINITIONS,
    RECOMMENDATION_RULES,
    COMPATIBLE_FEATURE_CONFIG,
    LOCALIZATION_BUNDLE,
}

enum class EvolutionDeliveryKind {
    DATA_CONTENT_NO_APK,
    COMPATIBLE_CONFIG_NO_APK,
    NATIVE_SYSTEM_REQUIRES_APK,
}

@Serializable
enum class UpdateFrequencyPolicy {
    MANUAL_ONLY,
    WIFI_UNMETERED_DAILY,
    ANY_NETWORK_DAILY,
}

@Serializable
enum class AdaptiveUpdateStatus {
    IDLE,
    ENDPOINT_NOT_CONFIGURED,
    OFFLINE_FALLBACK,
    SKIPPED_METERED_NETWORK,
    UP_TO_DATE,
    UPDATE_AVAILABLE,
    PARTIAL_DOWNLOAD_SAVED,
    APPLIED,
    ROLLED_BACK,
    ERROR,
}

@Serializable
data class UpdateEndpointConfig(
    val isConfigured: Boolean = false,
    val manifestUrl: String? = null,
    val providerLabel: String = "Unconfigured (Rp0 static HTTPS manifest required)",
) {
    fun isValidConfiguredEndpoint(): Boolean {
        if (!isConfigured) return false
        val clean = manifestUrl?.trim().orEmpty()
        return clean.startsWith("https://", ignoreCase = true) && clean.length > 8
    }
}

@Serializable
data class UpdateStorageQuotaPolicy(
    val maxTotalCacheBytes: Long = 25L * 1024L * 1024L,
    val maxSinglePackBytes: Long = 5L * 1024L * 1024L,
    val frequencyPolicy: UpdateFrequencyPolicy = UpdateFrequencyPolicy.WIFI_UNMETERED_DAILY,
    val allowOnMeteredNetwork: Boolean = false,
) {
    init {
        require(maxTotalCacheBytes >= 1024L) { "maxTotalCacheBytes too small" }
        require(maxSinglePackBytes in 1024L..maxTotalCacheBytes) { "maxSinglePackBytes out of bounds" }
    }
}

@Serializable
data class AdaptivePackDescriptor(
    val packId: String,
    val category: RemotePackCategory,
    val version: Int,
    val schemaVersion: Int = ADAPTIVE_UPDATE_SCHEMA_VERSION,
    val minAppVersionCode: Int = 1,
    val maxAppVersionCode: Int? = null,
    val language: String = "id",
    val title: String,
    val sourceName: String,
    val license: String,
    val attribution: String,
    val contentUrl: String,
    val sha256Hex: String,
    val sizeBytes: Long,
    val publishedDate: String = "",
    val updatedDate: String = "",
) {
    fun isCompatibleWithApk(appVersionCode: Int): Boolean =
        appVersionCode >= minAppVersionCode &&
            (maxAppVersionCode == null || appVersionCode <= maxAppVersionCode) &&
            ContractSchemaRegistry.isSchemaSupported(schemaVersion, 1, ADAPTIVE_UPDATE_SCHEMA_VERSION)
}

@Serializable
data class AdaptiveManifest(
    val app: String = "CUYA DAILY",
    val schemaVersion: Int = ADAPTIVE_UPDATE_SCHEMA_VERSION,
    val manifestVersion: Int = 1,
    val generatedAtIso: String = "",
    val packs: List<AdaptivePackDescriptor> = emptyList(),
    val compatibleConfigs: List<FeatureConfigEntry> = emptyList(),
)

@Serializable
data class InstalledPackRecord(
    val packId: String,
    val activeVersion: Int,
    val previousVersion: Int? = null,
    val activeSha256Hex: String,
    val sizeBytes: Long,
    val installedAtEpochMs: Long,
)

@Serializable
private data class InstalledPackIndex(
    val schemaVersion: Int = CUYA_CONTRACTS_SCHEMA_VERSION,
    val records: Map<String, InstalledPackRecord> = emptyMap(),
    val activeConfigs: List<FeatureConfigEntry> = emptyList(),
)

data class UpdateCycleReport(
    val status: AdaptiveUpdateStatus,
    val appliedPackIds: List<String> = emptyList(),
    val skippedPackIds: List<String> = emptyList(),
    val activeConfigKeys: List<String> = emptyList(),
    val message: String,
    val bytesUsedAfterCycle: Long = 0L,
)

interface RemoteManifestTransport {
    suspend fun fetchManifest(url: String): Result<String>
    suspend fun downloadChunk(
        url: String,
        existingOffsetBytes: Long,
        maxBytes: Long,
    ): Result<ByteArray>
}

class UnconfiguredRemoteManifestTransport : RemoteManifestTransport {
    override suspend fun fetchManifest(url: String): Result<String> =
        Result.failure(IllegalStateException("Remote update endpoint is not configured."))

    override suspend fun downloadChunk(
        url: String,
        existingOffsetBytes: Long,
        maxBytes: Long,
    ): Result<ByteArray> =
        Result.failure(IllegalStateException("Remote update endpoint is not configured."))
}

object UpdateCapabilityBoundary {
    private val NATIVE_CODE_EXTENSIONS = setOf(
        ".dex", ".apk", ".so", ".jar", ".sh", ".js", ".exe", ".bat", ".cmd", ".ps1", ".vbs",
    )

    fun isForbiddenExecutableReference(urlOrName: String): Boolean {
        val clean = urlOrName.substringBefore('?').substringBefore('#').trim().lowercase()
        return NATIVE_CODE_EXTENSIONS.any { clean.endsWith(it) }
    }

    fun classifyChange(changeKey: String): EvolutionDeliveryKind {
        val lower = changeKey.trim().lowercase()
        return when {
            lower.endsWith(".dex") ||
                lower.endsWith(".apk") ||
                lower.endsWith(".so") ||
                lower.contains("permission") ||
                lower.contains("gradle") ||
                lower.contains("native_screen") ||
                lower.contains("sdk_upgrade") -> EvolutionDeliveryKind.NATIVE_SYSTEM_REQUIRES_APK

            lower.contains("config") ||
                lower.contains("flag") ||
                lower.contains("threshold") -> EvolutionDeliveryKind.COMPATIBLE_CONFIG_NO_APK

            else -> EvolutionDeliveryKind.DATA_CONTENT_NO_APK
        }
    }
}

private val adaptiveJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
    isLenient = false
}

private val SAFE_PACK_ID_REGEX = Regex("^[a-zA-Z0-9._-]{2,80}$")

fun parseAndValidateAdaptiveManifest(
    rawJson: String,
    maxSinglePackBytes: Long = 25L * 1024L * 1024L,
): Result<AdaptiveManifest> {
    if (rawJson.isBlank()) {
        return Result.failure(IllegalArgumentException("Adaptive manifest JSON is empty."))
    }
    return runCatching {
        val manifest = adaptiveJson.decodeFromString<AdaptiveManifest>(rawJson)
        require(manifest.app == "CUYA DAILY") { "Invalid manifest app identifier." }
        require(ContractSchemaRegistry.isSchemaSupported(manifest.schemaVersion, 1, ADAPTIVE_UPDATE_SCHEMA_VERSION)) {
            "Unsupported adaptive manifest schemaVersion=${manifest.schemaVersion}"
        }
        require(manifest.manifestVersion >= 1) { "manifestVersion must be >= 1" }
        val seenPackIds = HashSet<String>()
        manifest.packs.forEach { pack ->
            require(SAFE_PACK_ID_REGEX.matches(pack.packId)) {
                "Unsafe or malformed packId: ${pack.packId}"
            }
            require(seenPackIds.add(pack.packId)) { "Duplicate packId in manifest: ${pack.packId}" }
            require(pack.version >= 1) { "Invalid version for ${pack.packId}" }
            require(pack.title.isNotBlank()) { "Title required for ${pack.packId}" }
            require(pack.sourceName.isNotBlank()) { "Source name required for ${pack.packId}" }
            require(pack.license.isNotBlank()) { "License required for ${pack.packId}" }
            require(pack.attribution.isNotBlank()) { "Attribution required for ${pack.packId}" }
            require(pack.sizeBytes in 1..maxSinglePackBytes) {
                "Pack ${pack.packId} size ${pack.sizeBytes} exceeds maxSinglePackBytes=$maxSinglePackBytes"
            }
            require(pack.contentUrl.startsWith("https://", ignoreCase = true)) {
                "Only HTTPS contentUrl allowed for ${pack.packId}"
            }
            require(!UpdateCapabilityBoundary.isForbiddenExecutableReference(pack.contentUrl)) {
                "Executable payloads are strictly prohibited: ${pack.contentUrl}"
            }
            require(isValidSha256Hex(pack.sha256Hex)) {
                "Malformed SHA-256 checksum for ${pack.packId}"
            }
        }
        manifest.compatibleConfigs.forEach { cfg ->
            val validation = cfg.validate()
            require(validation.isValid) {
                "Invalid feature config ${cfg.key}: ${validation.issues.joinToString("; ")}"
            }
        }
        manifest
    }
}

/**
 * Manages staged downloads (.part resume), verified atomic installs (.tmp -> active + .bak rollback),
 * active version index, and strict storage quota enforcement on local app files.
 */
class LocalPackStore(
    private val rootDir: File,
    private val quotaPolicy: UpdateStorageQuotaPolicy = UpdateStorageQuotaPolicy(),
) {
    private val packsDir = File(rootDir, "packs")
    private val partialDir = File(rootDir, "partial")
    private val indexFile = File(rootDir, "installed_packs_index.json")

    private fun ensureDirs() {
        packsDir.mkdirs()
        partialDir.mkdirs()
    }

    private fun packFile(packId: String, version: Int): File {
        require(SAFE_PACK_ID_REGEX.matches(packId)) { "Unsafe packId: $packId" }
        return File(packsDir, "${packId}_v$version.json")
    }

    private fun partialFile(packId: String, version: Int): File {
        require(SAFE_PACK_ID_REGEX.matches(packId)) { "Unsafe packId: $packId" }
        return File(partialDir, "${packId}_v$version.part")
    }

    private fun readIndex(): InstalledPackIndex = runCatching {
        if (!indexFile.exists()) return@runCatching InstalledPackIndex()
        adaptiveJson.decodeFromString<InstalledPackIndex>(indexFile.readText())
    }.getOrDefault(InstalledPackIndex())

    private fun writeIndex(index: InstalledPackIndex) {
        rootDir.mkdirs()
        val tmp = File(rootDir, "${indexFile.name}.tmp")
        tmp.writeText(adaptiveJson.encodeToString(index))
        if (!tmp.renameTo(indexFile)) {
            indexFile.writeText(tmp.readText())
            tmp.delete()
        }
    }

    fun installedRecords(): Map<String, InstalledPackRecord> = readIndex().records

    fun activeCompatibleConfigs(): List<FeatureConfigEntry> = readIndex().activeConfigs

    fun totalUsedBytes(): Long {
        val packBytes = packsDir.listFiles()?.sumOf { it.length() } ?: 0L
        val partBytes = partialDir.listFiles()?.sumOf { it.length() } ?: 0L
        return packBytes + partBytes
    }

    fun partialBytesFor(packId: String, version: Int): Long =
        partialFile(packId, version).takeIf { it.exists() }?.length() ?: 0L

    fun appendPartialChunk(packId: String, version: Int, chunk: ByteArray): Result<Long> = runCatching {
        ensureDirs()
        val part = partialFile(packId, version)
        val currentSize = if (part.exists()) part.length() else 0L
        require(currentSize + chunk.size <= quotaPolicy.maxSinglePackBytes) {
            "Partial download exceeds maxSinglePackBytes."
        }
        part.appendBytes(chunk)
        part.length()
    }

    fun commitPartialPack(
        descriptor: AdaptivePackDescriptor,
        nowEpochMs: Long = System.currentTimeMillis(),
    ): Result<InstalledPackRecord> = runCatching {
        val part = partialFile(descriptor.packId, descriptor.version)
        require(part.exists()) { "Missing partial file for ${descriptor.packId} v${descriptor.version}" }
        val bytes = part.readBytes()
        val res = installValidatedPack(descriptor, bytes, nowEpochMs).getOrThrow()
        part.delete()
        res
    }

    fun installValidatedPack(
        descriptor: AdaptivePackDescriptor,
        payload: ByteArray,
        nowEpochMs: Long = System.currentTimeMillis(),
    ): Result<InstalledPackRecord> = runCatching {
        ensureDirs()
        require(SAFE_PACK_ID_REGEX.matches(descriptor.packId)) { "Unsafe packId" }
        require(!UpdateCapabilityBoundary.isForbiddenExecutableReference(descriptor.contentUrl)) {
            "Executable payloads prohibited."
        }
        require(payload.size.toLong() <= quotaPolicy.maxSinglePackBytes) {
            "Pack exceeds user storage limit."
        }
        val actualSha = sha256Hex(payload)
        require(actualSha.equals(descriptor.sha256Hex, ignoreCase = true)) {
            "Checksum mismatch for ${descriptor.packId}"
        }

        val currentIndex = readIndex()
        val existing = currentIndex.records[descriptor.packId]
        val existingBytes = existing?.let { packFile(it.packId, it.activeVersion).length() } ?: 0L
        require(totalUsedBytes() - existingBytes + payload.size <= quotaPolicy.maxTotalCacheBytes) {
            "Total adaptive pack cache quota exceeded (${quotaPolicy.maxTotalCacheBytes} bytes)."
        }

        val target = packFile(descriptor.packId, descriptor.version)
        val tmp = File(packsDir, "${target.name}.tmp")
        tmp.writeBytes(payload)
        if (target.exists()) target.delete()
        if (!tmp.renameTo(target)) {
            target.writeBytes(payload)
            tmp.delete()
        }

        val record = InstalledPackRecord(
            packId = descriptor.packId,
            activeVersion = descriptor.version,
            previousVersion = existing?.activeVersion?.takeIf { it != descriptor.version },
            activeSha256Hex = actualSha,
            sizeBytes = payload.size.toLong(),
            installedAtEpochMs = nowEpochMs.coerceAtLeast(0L),
        )
        writeIndex(currentIndex.copy(records = currentIndex.records + (descriptor.packId to record)))
        record
    }

    fun readActivePackPayload(packId: String): String? {
        val rec = readIndex().records[packId] ?: return null
        val file = packFile(rec.packId, rec.activeVersion)
        if (!file.exists()) return null
        val bytes = file.readBytes()
        if (!sha256Hex(bytes).equals(rec.activeSha256Hex, ignoreCase = true)) {
            return null
        }
        return bytes.toString(Charsets.UTF_8)
    }

    fun rollbackPack(packId: String, nowEpochMs: Long = System.currentTimeMillis()): Result<InstalledPackRecord> =
        runCatching {
            val index = readIndex()
            val current = index.records[packId] ?: error("Pack $packId is not installed.")
            val prevVersion = current.previousVersion ?: error("No previous version available to roll back $packId.")
            val prevFile = packFile(packId, prevVersion)
            require(prevFile.exists()) { "Previous pack file v$prevVersion missing for $packId." }
            val prevBytes = prevFile.readBytes()
            val prevSha = sha256Hex(prevBytes)

            val rolledBack = InstalledPackRecord(
                packId = packId,
                activeVersion = prevVersion,
                previousVersion = null,
                activeSha256Hex = prevSha,
                sizeBytes = prevBytes.size.toLong(),
                installedAtEpochMs = nowEpochMs.coerceAtLeast(0L),
            )
            packFile(packId, current.activeVersion).delete()
            writeIndex(index.copy(records = index.records + (packId to rolledBack)))
            rolledBack
        }

    fun applyCompatibleConfigs(configs: List<FeatureConfigEntry>, appVersionCode: Int): List<FeatureConfigEntry> {
        val validCompatible = configs.filter { it.validate().isValid && it.isCompatibleWithApp(appVersionCode) }
        val index = readIndex()
        writeIndex(index.copy(activeConfigs = validCompatible))
        return validCompatible
    }

    fun clearAll() {
        packsDir.deleteRecursively()
        partialDir.deleteRecursively()
        indexFile.delete()
    }
}

class AdaptiveUpdateCoordinator(
    private val store: LocalPackStore,
    private val transport: RemoteManifestTransport = UnconfiguredRemoteManifestTransport(),
    private val appVersionCode: Int = 1,
    private val quotaPolicy: UpdateStorageQuotaPolicy = UpdateStorageQuotaPolicy(),
) {
    suspend fun checkAndSync(
        endpointConfig: UpdateEndpointConfig,
        isOnline: Boolean,
        isMetered: Boolean,
        userTriggeredManually: Boolean = false,
        nowEpochMs: Long = System.currentTimeMillis(),
    ): UpdateCycleReport {
        if (!endpointConfig.isValidConfiguredEndpoint()) {
            return UpdateCycleReport(
                status = AdaptiveUpdateStatus.ENDPOINT_NOT_CONFIGURED,
                activeConfigKeys = store.activeCompatibleConfigs().map { it.key },
                message = "Remote update endpoint is not configured; using bundled offline assets and local cache.",
                bytesUsedAfterCycle = store.totalUsedBytes(),
            )
        }
        if (!isOnline) {
            return UpdateCycleReport(
                status = AdaptiveUpdateStatus.OFFLINE_FALLBACK,
                activeConfigKeys = store.activeCompatibleConfigs().map { it.key },
                message = "Device offline; preserving verified offline learning content and cached packs.",
                bytesUsedAfterCycle = store.totalUsedBytes(),
            )
        }
        if (!userTriggeredManually &&
            quotaPolicy.frequencyPolicy == UpdateFrequencyPolicy.WIFI_UNMETERED_DAILY &&
            isMetered &&
            !quotaPolicy.allowOnMeteredNetwork
        ) {
            return UpdateCycleReport(
                status = AdaptiveUpdateStatus.SKIPPED_METERED_NETWORK,
                activeConfigKeys = store.activeCompatibleConfigs().map { it.key },
                message = "Deferred remote content sync on metered connection per user data policy.",
                bytesUsedAfterCycle = store.totalUsedBytes(),
            )
        }

        val rawManifest = transport.fetchManifest(endpointConfig.manifestUrl!!.trim())
            .getOrElse { err ->
                return UpdateCycleReport(
                    status = AdaptiveUpdateStatus.ERROR,
                    activeConfigKeys = store.activeCompatibleConfigs().map { it.key },
                    message = "Manifest fetch failed safely: ${err.message ?: err.javaClass.simpleName}",
                    bytesUsedAfterCycle = store.totalUsedBytes(),
                )
            }

        val manifest = parseAndValidateAdaptiveManifest(rawManifest, quotaPolicy.maxSinglePackBytes)
            .getOrElse { err ->
                return UpdateCycleReport(
                    status = AdaptiveUpdateStatus.ERROR,
                    activeConfigKeys = store.activeCompatibleConfigs().map { it.key },
                    message = "Manifest rejected: ${err.message}",
                    bytesUsedAfterCycle = store.totalUsedBytes(),
                )
            }

        val activeConfigs = store.applyCompatibleConfigs(manifest.compatibleConfigs, appVersionCode)
        val installed = store.installedRecords()
        val applied = mutableListOf<String>()
        val skipped = mutableListOf<String>()

        manifest.packs.forEach { pack ->
            val current = installed[pack.packId]
            val alreadyCurrent = current != null &&
                current.activeVersion >= pack.version &&
                current.activeSha256Hex.equals(pack.sha256Hex, ignoreCase = true)
            if (!pack.isCompatibleWithApk(appVersionCode) || alreadyCurrent) {
                skipped += pack.packId
                return@forEach
            }

            val existingOffset = store.partialBytesFor(pack.packId, pack.version)
            val chunk = transport.downloadChunk(
                url = pack.contentUrl,
                existingOffsetBytes = existingOffset,
                maxBytes = quotaPolicy.maxSinglePackBytes,
            ).getOrElse {
                skipped += pack.packId
                return@forEach
            }
            val partialLen = store.appendPartialChunk(pack.packId, pack.version, chunk).getOrElse {
                skipped += pack.packId
                return@forEach
            }
            if (partialLen < pack.sizeBytes) {
                return UpdateCycleReport(
                    status = AdaptiveUpdateStatus.PARTIAL_DOWNLOAD_SAVED,
                    appliedPackIds = applied,
                    skippedPackIds = skipped,
                    activeConfigKeys = activeConfigs.map { it.key },
                    message = "Saved partial download ($partialLen/${pack.sizeBytes} bytes) for resume.",
                    bytesUsedAfterCycle = store.totalUsedBytes(),
                )
            }
            val committed = store.commitPartialPack(pack, nowEpochMs)
            if (committed.isSuccess) {
                applied += pack.packId
            } else {
                skipped += pack.packId
            }
        }

        return UpdateCycleReport(
            status = if (applied.isEmpty()) AdaptiveUpdateStatus.UP_TO_DATE else AdaptiveUpdateStatus.APPLIED,
            appliedPackIds = applied,
            skippedPackIds = skipped,
            activeConfigKeys = activeConfigs.map { it.key },
            message = if (applied.isEmpty()) {
                "All compatible packs are already up to date."
            } else {
                "Applied ${applied.size} verified content pack(s)."
            },
            bytesUsedAfterCycle = store.totalUsedBytes(),
        )
    }
}
