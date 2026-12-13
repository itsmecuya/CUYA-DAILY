package com.example.updates

import com.example.core.contracts.CUYA_CONTRACTS_SCHEMA_VERSION
import com.example.core.contracts.ContractSchemaRegistry
import com.example.core.contracts.FeatureConfigEntry
import com.example.core.contracts.isValidSafeHttpsUrl
import com.example.knowledge.isValidSha256Hex
import com.example.knowledge.sha256Hex
import com.example.model.LessonRecord
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.URL
import java.security.KeyFactory
import java.security.PublicKey
import java.security.Signature
import java.security.spec.X509EncodedKeySpec
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

const val ADAPTIVE_UPDATE_SCHEMA_VERSION = 1
const val MAX_MANIFEST_RESPONSE_BYTES = 1024 * 1024 // 1 MB bounded manifest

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
enum class SignatureAlgorithm {
    ECDSA_P256_SHA256,
}

/**
 * Public-key-only descriptor for publisher signature verification & key rotation.
 * Private signing keys must NEVER be embedded inside the Android application.
 */
@Serializable
data class TrustedPublisherKey(
    val keyId: String,
    val publicKeyBase64: String,
    val algorithm: SignatureAlgorithm = SignatureAlgorithm.ECDSA_P256_SHA256,
    val label: String = "",
    val validFromIso: String = "",
    val revoked: Boolean = false,
)

@Serializable
data class ManifestSignatureEnvelope(
    val keyId: String,
    val algorithm: SignatureAlgorithm = SignatureAlgorithm.ECDSA_P256_SHA256,
    val signatureBase64: String,
)

enum class ManifestSignaturePolicy {
    VERIFY_IF_PRESENT,
    REQUIRE_TRUSTED_SIGNATURE,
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
        return isValidSafeHttpsUrl(clean)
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
    val signature: ManifestSignatureEnvelope? = null,
    val rotatedKeyIds: List<String> = emptyList(),
)

/**
 * Safe declarative JSON pack schema for remote content delivery without APK rebuild.
 * Never holds executable code, DEX, APK, SO, JAR, or scripts.
 */
@Serializable
data class PublishedAdaptivePackBundle(
    val schemaVersion: Int = ADAPTIVE_UPDATE_SCHEMA_VERSION,
    val packId: String,
    val version: Int,
    val lessons: List<LessonRecord> = emptyList(),
    val caseStudies: List<PublishedCaseStudyItem> = emptyList(),
    val configs: List<FeatureConfigEntry> = emptyList(),
)

@Serializable
data class PublishedCaseStudyItem(
    val id: String,
    val domainId: String,
    val titleId: String,
    val titleEn: String,
    val summaryId: String,
    val summaryEn: String,
    val sourceName: String,
    val sourceUrl: String,
    val license: String,
)

@Serializable
data class InstalledPackRecord(
    val packId: String,
    val activeVersion: Int,
    val previousVersion: Int? = null,
    val previousSha256Hex: String? = null,
    val activeSha256Hex: String,
    val sizeBytes: Long,
    val installedAtEpochMs: Long,
    val category: RemotePackCategory = RemotePackCategory.LEARNING_LESSONS,
    val title: String = "",
    val sourceName: String = "",
    val license: String = "",
    val attribution: String = "",
    val language: String = "id",
    val publishedDate: String = "",
    val updatedDate: String = "",
)

data class InstalledPackBundleEntry(
    val record: InstalledPackRecord,
    val bundle: PublishedAdaptivePackBundle,
)

@Serializable
private data class InstalledPackIndex(
    val schemaVersion: Int = CUYA_CONTRACTS_SCHEMA_VERSION,
    val lastVerifiedManifestVersion: Int = 0,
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
    val verifiedSignatureKeyId: String? = null,
    val manifestVersion: Int? = null,
)

data class PendingPackPreview(
    val descriptor: AdaptivePackDescriptor,
    val partialDownloadedBytes: Long = 0L,
    val alreadyInstalledVersion: Int? = null,
    val isDuplicateOrCurrent: Boolean = false,
    val isCompatibleWithApp: Boolean = true,
) {
    val remainingBytes: Long
        get() = (descriptor.sizeBytes - partialDownloadedBytes).coerceAtLeast(0L)
}

data class AdaptiveManifestPreview(
    val status: AdaptiveUpdateStatus,
    val manifestVersion: Int? = null,
    val verifiedSignatureKeyId: String? = null,
    val pendingPacks: List<PendingPackPreview> = emptyList(),
    val alreadyInstalledPackIds: List<String> = emptyList(),
    val incompatiblePackIds: List<String> = emptyList(),
    val compatibleConfigKeys: List<String> = emptyList(),
    val totalDownloadBytes: Long = 0L,
    val totalRemainingBytes: Long = 0L,
    val meteredWarning: Boolean = false,
    val message: String = "",
) {
    val hasActionableDownloads: Boolean
        get() = pendingPacks.any { !it.isDuplicateOrCurrent && it.isCompatibleWithApp }
}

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

class RangeNotSatisfiableException(message: String) : IllegalStateException(message)

/**
 * Bounded, HTTPS-only remote transport for static manifests and content packs
 * (compatible with GitHub Releases/Pages or Cloudflare Pages static assets at Rp0).
 */
class HttpsRemoteManifestTransport(
    private val connectTimeoutMs: Int = 8_000,
    private val readTimeoutMs: Int = 10_000,
    private val maxManifestBytes: Int = MAX_MANIFEST_RESPONSE_BYTES,
    private val maxRedirects: Int = 3,
    private val hostAddressResolver: (String) -> List<InetAddress> = { host ->
        InetAddress.getAllByName(host).toList()
    },
) : RemoteManifestTransport {

    override suspend fun fetchManifest(url: String): Result<String> = withContext(Dispatchers.IO) {
        withTransientRetry {
            val bytes = executeBoundedHttpsGet(
                urlString = url,
                existingOffsetBytes = 0L,
                maxBytes = maxManifestBytes.toLong(),
                acceptHeader = "application/json",
            ).getOrThrow()
            bytes.toString(Charsets.UTF_8)
        }
    }

    override suspend fun downloadChunk(
        url: String,
        existingOffsetBytes: Long,
        maxBytes: Long,
    ): Result<ByteArray> = withContext(Dispatchers.IO) {
        withTransientRetry {
            executeBoundedHttpsGet(
                urlString = url,
                existingOffsetBytes = existingOffsetBytes.coerceAtLeast(0L),
                maxBytes = maxBytes,
                acceptHeader = "application/json, application/octet-stream",
            ).getOrThrow()
        }
    }

    private suspend fun <T> withTransientRetry(
        maxAttempts: Int = 2,
        block: () -> T,
    ): Result<T> {
        var lastError: Throwable? = null
        repeat(maxAttempts) { attempt ->
            try {
                return Result.success(block())
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (io: IOException) {
                lastError = io
                if (attempt + 1 < maxAttempts) {
                    delay(250L * (attempt + 1))
                }
            } catch (t: Throwable) {
                return Result.failure(t)
            }
        }
        return Result.failure(lastError ?: IOException("Remote transport failed"))
    }

    private fun verifyResolvedHostIsPublic(urlString: String) {
        val host = java.net.URI(urlString).host?.trim()?.lowercase()?.trimEnd('.')
            ?: error("Missing host for remote update endpoint.")
        val addresses = hostAddressResolver(host)
        require(addresses.isNotEmpty()) { "Unable to resolve remote host: $host" }
        addresses.forEach { addr ->
            require(!isNonPublicResolvedAddress(addr)) {
                "Resolved non-public address rejected for SSRF protection ($host)."
            }
        }
    }

    private fun executeBoundedHttpsGet(
        urlString: String,
        existingOffsetBytes: Long,
        maxBytes: Long,
        acceptHeader: String,
    ): Result<ByteArray> = runCatching {
        require(maxBytes > 0L) { "maxBytes must be positive" }
        var currentUrl = urlString.trim()
        var hops = 0

        while (true) {
            require(isValidSafeHttpsUrl(currentUrl)) {
                "Only public HTTPS URLs are permitted for remote updates."
            }
            require(!UpdateCapabilityBoundary.isForbiddenExecutableReference(currentUrl)) {
                "Executable payloads are strictly prohibited."
            }
            verifyResolvedHostIsPublic(currentUrl)
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = connectTimeoutMs
                readTimeout = readTimeoutMs
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", "CUYA-DAILY-Android/1.8 (adaptive-content-sync)")
                setRequestProperty("Accept", acceptHeader)
                if (existingOffsetBytes > 0L) {
                    setRequestProperty("Range", "bytes=$existingOffsetBytes-")
                }
            }
            try {
                val code = conn.responseCode
                if (code in 300..399) {
                    val location = conn.getHeaderField("Location")?.trim().orEmpty()
                    require(location.isNotEmpty()) { "Redirect missing Location header." }
                    val resolved = URL(URL(currentUrl), location).toString()
                    require(isValidSafeHttpsUrl(resolved)) {
                        "Unsafe redirect rejected: $resolved"
                    }
                    require(!UpdateCapabilityBoundary.isForbiddenExecutableReference(resolved)) {
                        "Executable redirect target rejected: $resolved"
                    }
                    hops++
                    require(hops <= maxRedirects) { "Too many HTTPS redirects." }
                    currentUrl = resolved
                    continue
                }

                if (code == 416) {
                    throw RangeNotSatisfiableException("HTTP 416 Range Not Satisfiable at offset=$existingOffsetBytes")
                }

                if (code != HttpURLConnection.HTTP_OK && code != HttpURLConnection.HTTP_PARTIAL) {
                    error("HTTP $code from update endpoint")
                }

                val declaredLength = conn.contentLengthLong
                if (declaredLength > maxBytes) {
                    error("Remote payload ($declaredLength bytes) exceeds bound ($maxBytes bytes).")
                }

                val bodyBytes = readBoundedBytes(conn.inputStream, maxBytes.toInt())
                // If server ignored Range header and sent HTTP 200 full body, slice from existingOffsetBytes safely.
                return@runCatching if (existingOffsetBytes > 0L && code == HttpURLConnection.HTTP_OK) {
                    val offset = existingOffsetBytes.toInt().coerceAtMost(bodyBytes.size)
                    bodyBytes.copyOfRange(offset, bodyBytes.size)
                } else {
                    bodyBytes
                }
            } finally {
                conn.disconnect()
            }
        }
        @Suppress("UNREACHABLE_CODE")
        ByteArray(0)
    }

    private fun readBoundedBytes(stream: InputStream, maxBytes: Int): ByteArray {
        val out = ByteArrayOutputStream()
        val buf = ByteArray(8192)
        var total = 0
        stream.use { input ->
            while (true) {
                val remaining = (maxBytes + 1) - total
                val read = input.read(buf, 0, minOf(buf.size, remaining))
                if (read <= 0) break
                total += read
                if (total > maxBytes) {
                    throw IllegalStateException("Remote response exceeded maxBytes=$maxBytes.")
                }
                out.write(buf, 0, read)
            }
        }
        return out.toByteArray()
    }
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

/**
 * Deterministic canonical payload for publisher ECDSA signing & verification.
 * Excludes the `signature` field itself so the signature commits to all manifest data.
 */
fun canonicalManifestSigningPayload(manifest: AdaptiveManifest): ByteArray {
    val unsigned = manifest.copy(signature = null)
    return adaptiveJson.encodeToString(unsigned).toByteArray(Charsets.UTF_8)
}

class TrustedKeyRing(
    keys: List<TrustedPublisherKey> = emptyList(),
) {
    private val keysById = keys.associateBy { it.keyId }

    fun activeKey(keyId: String): TrustedPublisherKey? =
        keysById[keyId]?.takeIf { !it.revoked }

    fun allKeys(): List<TrustedPublisherKey> = keysById.values.toList()

    fun isEmpty(): Boolean = keysById.isEmpty()
}

internal fun isNonPublicResolvedAddress(addr: InetAddress): Boolean {
    if (addr.isAnyLocalAddress ||
        addr.isLoopbackAddress ||
        addr.isLinkLocalAddress ||
        addr.isSiteLocalAddress ||
        addr.isMulticastAddress
    ) {
        return true
    }
    val bytes = addr.address
    if (bytes.size == 4) {
        val a = bytes[0].toInt() and 0xFF
        val b = bytes[1].toInt() and 0xFF
        if (a == 0 || a == 10 || a == 127 || a >= 224) return true
        if (a == 169 && b == 254) return true
        if (a == 172 && b in 16..31) return true
        if (a == 192 && b == 168) return true
        if (a == 100 && b in 64..127) return true
    } else if (bytes.size == 16) {
        val first = bytes[0].toInt() and 0xFF
        val second = bytes[1].toInt() and 0xFF
        // Unique Local IPv6 (fc00::/7) and Link-Local (fe80::/10)
        if ((first and 0xFE) == 0xFC) return true
        if (first == 0xFE && (second and 0xC0) == 0x80) return true
    }
    return false
}

private fun parseUtcIso8601EpochMs(iso: String): Long? = runCatching {
    val clean = iso.trim()
    require(clean.isNotEmpty())
    val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
        isLenient = false
    }
    parser.parse(clean)?.time
}.getOrNull()

object ManifestSignatureVerifier {
    fun verify(
        manifest: AdaptiveManifest,
        keyRing: TrustedKeyRing,
        policy: ManifestSignaturePolicy = ManifestSignaturePolicy.VERIFY_IF_PRESENT,
    ): Result<String?> = runCatching {
        if (policy == ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE) {
            require(!keyRing.isEmpty()) {
                "No trusted publisher public key provisioned in TrustedKeyRing."
            }
        }
        val envelope = manifest.signature
        if (envelope == null) {
            require(policy != ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE) {
                "Signed manifest required, but signature envelope is missing."
            }
            return@runCatching null
        }

        require(envelope.keyId !in manifest.rotatedKeyIds) {
            "Signing keyId=${envelope.keyId} is listed as rotated/retired in manifest."
        }
        val key = keyRing.activeKey(envelope.keyId)
            ?: error("Unknown or revoked publisher keyId: ${envelope.keyId}")

        if (key.validFromIso.isNotBlank()) {
            val validFromMs = parseUtcIso8601EpochMs(key.validFromIso)
                ?: error("Malformed validFromIso on trusted key ${key.keyId}")
            val manifestTimeMs = parseUtcIso8601EpochMs(manifest.generatedAtIso)
                ?: error("Manifest generatedAtIso (UTC ISO-8601) required to validate key ${key.keyId} validity window.")
            require(manifestTimeMs >= validFromMs) {
                "Manifest timestamp (${manifest.generatedAtIso}) predates key ${key.keyId} validity (${key.validFromIso})."
            }
        }

        require(envelope.algorithm == key.algorithm) {
            "Signature algorithm mismatch for key ${envelope.keyId}"
        }
        val keyBytes = decodeBase64Strict(key.publicKeyBase64)
        val sigBytes = decodeBase64Strict(envelope.signatureBase64)
        val publicKey: PublicKey = KeyFactory.getInstance("EC")
            .generatePublic(X509EncodedKeySpec(keyBytes))
        val verifier = Signature.getInstance("SHA256withECDSA").apply {
            initVerify(publicKey)
            update(canonicalManifestSigningPayload(manifest))
        }
        require(verifier.verify(sigBytes)) {
            "Publisher manifest signature verification failed for keyId=${envelope.keyId}"
        }
        envelope.keyId
    }
}

internal fun decodeBase64Strict(raw: String): ByteArray {
    val clean = raw.filterNot { it.isWhitespace() }
    require(clean.isNotEmpty() && clean.length % 4 == 0) {
        "Malformed Base64 input length."
    }
    val out = ByteArrayOutputStream((clean.length / 4) * 3)
    var i = 0
    while (i < clean.length) {
        val c0 = base64CharValue(clean[i])
        val c1 = base64CharValue(clean[i + 1])
        val p2 = clean[i + 2]
        val p3 = clean[i + 3]
        require(c0 >= 0 && c1 >= 0) { "Invalid Base64 character." }
        val isLastBlock = (i + 4 == clean.length)
        if (p2 == '=') {
            require(isLastBlock && p3 == '=') { "Invalid Base64 padding." }
            out.write((c0 shl 2) or (c1 shr 4))
        } else {
            val c2 = base64CharValue(p2)
            require(c2 >= 0) { "Invalid Base64 character." }
            if (p3 == '=') {
                require(isLastBlock) { "Invalid Base64 padding." }
                out.write((c0 shl 2) or (c1 shr 4))
                out.write(((c1 and 0x0F) shl 4) or (c2 shr 2))
            } else {
                val c3 = base64CharValue(p3)
                require(c3 >= 0) { "Invalid Base64 character." }
                out.write((c0 shl 2) or (c1 shr 4))
                out.write(((c1 and 0x0F) shl 4) or (c2 shr 2))
                out.write(((c2 and 0x03) shl 6) or c3)
            }
        }
        i += 4
    }
    return out.toByteArray()
}

private fun base64CharValue(ch: Char): Int = when (ch) {
    in 'A'..'Z' -> ch - 'A'
    in 'a'..'z' -> ch - 'a' + 26
    in '0'..'9' -> ch - '0' + 52
    '+' -> 62
    '/' -> 63
    else -> -1
}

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
            require(isValidSafeHttpsUrl(pack.contentUrl)) {
                "Only public HTTPS contentUrl allowed for ${pack.packId}"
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
 * Validates that a downloaded pack payload is pure declarative JSON matching `PublishedAdaptivePackBundle`
 * and never references non-HTTPS URLs or executable content.
 */
fun parseAndValidatePackBundle(rawJson: String): Result<PublishedAdaptivePackBundle> = runCatching {
    require(rawJson.isNotBlank()) { "Pack payload is empty." }
    val bundle = adaptiveJson.decodeFromString<PublishedAdaptivePackBundle>(rawJson)
    require(ContractSchemaRegistry.isSchemaSupported(bundle.schemaVersion, 1, ADAPTIVE_UPDATE_SCHEMA_VERSION)) {
        "Unsupported pack bundle schemaVersion=${bundle.schemaVersion}"
    }
    require(SAFE_PACK_ID_REGEX.matches(bundle.packId)) { "Unsafe packId=${bundle.packId}" }
    require(bundle.version >= 1) { "Pack version must be >= 1" }
    bundle.lessons.forEach { lesson ->
        require(lesson.id.isNotBlank() && lesson.categoryId.isNotBlank()) {
            "Lesson in pack ${bundle.packId} missing id/categoryId"
        }
        lesson.localizations.values.forEach { loc ->
            loc.references.forEach { ref ->
                val url = ref.url?.trim()
                if (!url.isNullOrEmpty()) {
                    require(isValidSafeHttpsUrl(url)) {
                        "Unsafe reference URL rejected in pack ${bundle.packId}"
                    }
                    require(!UpdateCapabilityBoundary.isForbiddenExecutableReference(url)) {
                        "Executable reference rejected in pack ${bundle.packId}"
                    }
                }
            }
        }
    }
    bundle.caseStudies.forEach { cs ->
        require(isValidSafeHttpsUrl(cs.sourceUrl)) {
            "Case study sourceUrl must be public HTTPS in ${bundle.packId}"
        }
    }
    bundle.configs.forEach { cfg ->
        val check = cfg.validate()
        require(check.isValid) { "Invalid config ${cfg.key} in pack ${bundle.packId}" }
    }
    bundle
}

/**
 * Manages staged downloads (.part resume), verified atomic installs (.tmp -> active + .bak rollback),
 * rollback protection via lastVerifiedManifestVersion, active version index, and strict storage quota enforcement.
 */
class LocalPackStore(
    private val rootDir: File,
    private val quotaPolicy: UpdateStorageQuotaPolicy = UpdateStorageQuotaPolicy(),
) {
    private val lock = Any()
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

    fun installedRecords(): Map<String, InstalledPackRecord> = synchronized(lock) {
        readIndex().records
    }

    fun activeCompatibleConfigs(): List<FeatureConfigEntry> = synchronized(lock) {
        readIndex().activeConfigs
    }

    fun lastVerifiedManifestVersion(): Int = synchronized(lock) {
        readIndex().lastVerifiedManifestVersion
    }

    fun recordVerifiedManifestVersion(manifestVersion: Int) = synchronized(lock) {
        val current = readIndex()
        if (manifestVersion > current.lastVerifiedManifestVersion) {
            writeIndex(current.copy(lastVerifiedManifestVersion = manifestVersion))
        }
    }

    fun totalUsedBytes(): Long = synchronized(lock) {
        val packBytes = packsDir.listFiles()?.sumOf { it.length() } ?: 0L
        val partBytes = partialDir.listFiles()?.sumOf { it.length() } ?: 0L
        packBytes + partBytes
    }

    fun storageBreakdown(): Pair<Long, Long> = synchronized(lock) {
        val packBytes = packsDir.listFiles()?.sumOf { it.length() } ?: 0L
        val partBytes = partialDir.listFiles()?.sumOf { it.length() } ?: 0L
        packBytes to partBytes
    }

    fun partialBytesFor(packId: String, version: Int): Long = synchronized(lock) {
        partialFile(packId, version).takeIf { it.exists() }?.length() ?: 0L
    }

    fun clearPartialPack(packId: String, version: Int) = synchronized(lock) {
        runCatching { partialFile(packId, version).delete() }
        Unit
    }

    fun clearAllPartialPacks(): Int = synchronized(lock) {
        val files = partialDir.listFiles() ?: return@synchronized 0
        var removed = 0
        files.forEach { file ->
            if (runCatching { file.delete() }.getOrDefault(false)) {
                removed++
            }
        }
        removed
    }

    fun appendPartialChunk(packId: String, version: Int, chunk: ByteArray): Result<Long> = synchronized(lock) {
        runCatching {
            ensureDirs()
            val part = partialFile(packId, version)
            val currentSize = if (part.exists()) part.length() else 0L
            require(currentSize + chunk.size <= quotaPolicy.maxSinglePackBytes) {
                "Partial download exceeds maxSinglePackBytes."
            }
            part.appendBytes(chunk)
            part.length()
        }
    }

    fun commitPartialPack(
        descriptor: AdaptivePackDescriptor,
        nowEpochMs: Long = System.currentTimeMillis(),
    ): Result<InstalledPackRecord> = synchronized(lock) {
        runCatching {
            val part = partialFile(descriptor.packId, descriptor.version)
            require(part.exists()) { "Missing partial file for ${descriptor.packId} v${descriptor.version}" }
            require(part.length() <= quotaPolicy.maxSinglePackBytes) {
                "Staged partial file exceeds maxSinglePackBytes."
            }
            val bytes = part.readBytes()
            try {
                installValidatedPack(descriptor, bytes, nowEpochMs).getOrThrow()
            } finally {
                part.delete()
            }
        }
    }

    fun installValidatedPack(
        descriptor: AdaptivePackDescriptor,
        payload: ByteArray,
        nowEpochMs: Long = System.currentTimeMillis(),
    ): Result<InstalledPackRecord> = synchronized(lock) {
        runCatching {
            ensureDirs()
            require(SAFE_PACK_ID_REGEX.matches(descriptor.packId)) { "Unsafe packId" }
            require(isValidSafeHttpsUrl(descriptor.contentUrl)) { "Only public HTTPS contentUrl allowed." }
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
            val bundle = parseAndValidatePackBundle(payload.toString(Charsets.UTF_8)).getOrThrow()
            require(bundle.packId == descriptor.packId && bundle.version == descriptor.version) {
                "Pack bundle identity (${bundle.packId} v${bundle.version}) does not match descriptor (${descriptor.packId} v${descriptor.version})."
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

            val previousActiveSha = existing?.takeIf { it.activeVersion != descriptor.version }?.activeSha256Hex
            val record = InstalledPackRecord(
                packId = descriptor.packId,
                activeVersion = descriptor.version,
                previousVersion = existing?.activeVersion?.takeIf { it != descriptor.version },
                previousSha256Hex = previousActiveSha,
                activeSha256Hex = actualSha,
                sizeBytes = payload.size.toLong(),
                installedAtEpochMs = nowEpochMs.coerceAtLeast(0L),
                category = descriptor.category,
                title = descriptor.title,
                sourceName = descriptor.sourceName,
                license = descriptor.license,
                attribution = descriptor.attribution,
                language = descriptor.language,
                publishedDate = descriptor.publishedDate,
                updatedDate = descriptor.updatedDate,
            )
            writeIndex(currentIndex.copy(records = currentIndex.records + (descriptor.packId to record)))
            record
        }
    }

    fun readActivePackPayload(packId: String): String? = synchronized(lock) {
        readActivePackPayloadLocked(readIndex().records[packId] ?: return null)
    }

    private fun readActivePackPayloadLocked(rec: InstalledPackRecord): String? {
        val file = packFile(rec.packId, rec.activeVersion)
        if (!file.exists()) return null
        val size = file.length()
        if (size <= 0L || size > quotaPolicy.maxSinglePackBytes) return null
        val bytes = runCatching { file.readBytes() }.getOrNull() ?: return null
        if (!sha256Hex(bytes).equals(rec.activeSha256Hex, ignoreCase = true)) {
            return null
        }
        return bytes.toString(Charsets.UTF_8)
    }

    fun readActivePackBundles(): List<PublishedAdaptivePackBundle> =
        readActivePackBundleEntries().map { it.bundle }

    fun readActivePackBundleEntries(): List<InstalledPackBundleEntry> = synchronized(lock) {
        val records = readIndex().records.values
            .sortedWith(compareBy<InstalledPackRecord> { it.installedAtEpochMs }.thenBy { it.packId })
        records.mapNotNull { rec ->
            runCatching {
                val raw = readActivePackPayloadLocked(rec) ?: return@runCatching null
                val bundle = parseAndValidatePackBundle(raw).getOrNull()
                    ?.takeIf { it.packId == rec.packId && it.version == rec.activeVersion }
                    ?: return@runCatching null
                InstalledPackBundleEntry(record = rec, bundle = bundle)
            }.getOrNull()
        }
    }

    fun rollbackPack(packId: String, nowEpochMs: Long = System.currentTimeMillis()): Result<InstalledPackRecord> =
        synchronized(lock) {
            runCatching {
                val index = readIndex()
                val current = index.records[packId] ?: error("Pack $packId is not installed.")
                val prevVersion = current.previousVersion ?: error("No previous version available to roll back $packId.")
                val prevFile = packFile(packId, prevVersion)
                require(prevFile.exists()) { "Previous pack file v$prevVersion missing for $packId." }
                require(prevFile.length() <= quotaPolicy.maxSinglePackBytes) {
                    "Previous pack backup exceeds maxSinglePackBytes."
                }
                val prevBytes = prevFile.readBytes()
                val prevSha = sha256Hex(prevBytes)
                val expectedPrevSha = current.previousSha256Hex
                if (!expectedPrevSha.isNullOrBlank()) {
                    require(prevSha.equals(expectedPrevSha, ignoreCase = true)) {
                        "Previous pack backup checksum verification failed for $packId v$prevVersion."
                    }
                }
                val prevBundle = parseAndValidatePackBundle(prevBytes.toString(Charsets.UTF_8)).getOrThrow()
                require(prevBundle.packId == packId && prevBundle.version == prevVersion) {
                    "Previous pack backup identity mismatch for $packId v$prevVersion."
                }

                val rolledBack = InstalledPackRecord(
                    packId = packId,
                    activeVersion = prevVersion,
                    previousVersion = null,
                    previousSha256Hex = null,
                    activeSha256Hex = prevSha,
                    sizeBytes = prevBytes.size.toLong(),
                    installedAtEpochMs = nowEpochMs.coerceAtLeast(0L),
                    category = current.category,
                    title = current.title,
                    sourceName = current.sourceName,
                    license = current.license,
                    attribution = current.attribution,
                    language = current.language,
                    publishedDate = current.publishedDate,
                    updatedDate = current.updatedDate,
                )
                packFile(packId, current.activeVersion).delete()
                writeIndex(index.copy(records = index.records + (packId to rolledBack)))
                rolledBack
            }
        }

    fun removePack(packId: String): Result<InstalledPackRecord> = synchronized(lock) {
        runCatching {
            val index = readIndex()
            val current = index.records[packId] ?: error("Pack $packId is not installed.")
            runCatching { packFile(packId, current.activeVersion).delete() }
            current.previousVersion?.let { prevVer ->
                runCatching { packFile(packId, prevVer).delete() }
            }
            runCatching { partialFile(packId, current.activeVersion).delete() }
            writeIndex(index.copy(records = index.records - packId))
            current
        }
    }

    fun applyCompatibleConfigs(configs: List<FeatureConfigEntry>, appVersionCode: Int): List<FeatureConfigEntry> =
        synchronized(lock) {
            val validCompatible = configs.filter { it.validate().isValid && it.isCompatibleWithApp(appVersionCode) }
            val index = readIndex()
            writeIndex(index.copy(activeConfigs = validCompatible))
            validCompatible
        }

    fun clearAll() = synchronized(lock) {
        packsDir.deleteRecursively()
        partialDir.deleteRecursively()
        indexFile.delete()
        Unit
    }
}

class AdaptiveUpdateCoordinator(
    private val store: LocalPackStore,
    private val transport: RemoteManifestTransport = HttpsRemoteManifestTransport(),
    private val appVersionCode: Int = 1,
    private val quotaPolicy: UpdateStorageQuotaPolicy = UpdateStorageQuotaPolicy(),
    private val keyRing: TrustedKeyRing = TrustedKeyRing(),
    private val signaturePolicy: ManifestSignaturePolicy = ManifestSignaturePolicy.VERIFY_IF_PRESENT,
) {
    private val syncMutex = Mutex()

    suspend fun inspectManifest(
        endpointConfig: UpdateEndpointConfig,
        isOnline: Boolean,
        isMetered: Boolean,
        policyOverride: UpdateStorageQuotaPolicy = quotaPolicy,
    ): AdaptiveManifestPreview = syncMutex.withLock {
        if (!endpointConfig.isValidConfiguredEndpoint()) {
            return@withLock AdaptiveManifestPreview(
                status = AdaptiveUpdateStatus.ENDPOINT_NOT_CONFIGURED,
                message = "Remote update endpoint is not configured; using bundled offline assets and local cache.",
            )
        }
        if (!isOnline) {
            return@withLock AdaptiveManifestPreview(
                status = AdaptiveUpdateStatus.OFFLINE_FALLBACK,
                message = "Device offline; cannot fetch manifest preview. Offline content remains ready.",
            )
        }
        val rawManifest = transport.fetchManifest(endpointConfig.manifestUrl!!.trim())
            .getOrElse { err ->
                if (err is CancellationException) throw err
                return@withLock AdaptiveManifestPreview(
                    status = AdaptiveUpdateStatus.ERROR,
                    message = "Manifest preview failed safely: ${err.message ?: err.javaClass.simpleName}",
                )
            }

        val manifest = parseAndValidateAdaptiveManifest(rawManifest, policyOverride.maxSinglePackBytes)
            .getOrElse { err ->
                return@withLock AdaptiveManifestPreview(
                    status = AdaptiveUpdateStatus.ERROR,
                    message = "Manifest rejected: ${err.message}",
                )
            }

        val verifiedKeyId = ManifestSignatureVerifier.verify(manifest, keyRing, signaturePolicy)
            .getOrElse { err ->
                return@withLock AdaptiveManifestPreview(
                    status = AdaptiveUpdateStatus.ERROR,
                    message = "Manifest signature rejected: ${err.message}",
                )
            }

        val lastManifestVer = store.lastVerifiedManifestVersion()
        if (manifest.manifestVersion < lastManifestVer) {
            return@withLock AdaptiveManifestPreview(
                status = AdaptiveUpdateStatus.ERROR,
                manifestVersion = manifest.manifestVersion,
                verifiedSignatureKeyId = verifiedKeyId,
                message = "Rollback protection rejected manifest v${manifest.manifestVersion} (< verified v$lastManifestVer).",
            )
        }

        val installed = store.installedRecords()
        val compatibleConfigKeys = manifest.compatibleConfigs
            .filter { it.validate().isValid && it.isCompatibleWithApp(appVersionCode) }
            .map { it.key }
        val previews = mutableListOf<PendingPackPreview>()
        val alreadyInstalled = mutableListOf<String>()
        val incompatible = mutableListOf<String>()
        var totalDownload = 0L
        var totalRemaining = 0L

        manifest.packs.forEach { pack ->
            val current = installed[pack.packId]
            val duplicateOrCurrent = current != null && (
                current.activeVersion > pack.version ||
                    (current.activeVersion == pack.version && current.activeSha256Hex.equals(pack.sha256Hex, ignoreCase = true))
                )
            val compatible = pack.isCompatibleWithApk(appVersionCode)
            var partialBytes = store.partialBytesFor(pack.packId, pack.version)
            if (partialBytes > pack.sizeBytes) {
                store.clearPartialPack(pack.packId, pack.version)
                partialBytes = 0L
            }
            if (duplicateOrCurrent) {
                alreadyInstalled += pack.packId
            }
            if (!compatible) {
                incompatible += pack.packId
            }
            val item = PendingPackPreview(
                descriptor = pack,
                partialDownloadedBytes = partialBytes,
                alreadyInstalledVersion = current?.activeVersion,
                isDuplicateOrCurrent = duplicateOrCurrent,
                isCompatibleWithApp = compatible,
            )
            previews += item
            if (!duplicateOrCurrent && compatible) {
                totalDownload += pack.sizeBytes
                totalRemaining += item.remainingBytes
            }
        }

        val actionableCount = previews.count { !it.isDuplicateOrCurrent && it.isCompatibleWithApp }
        val status = if (actionableCount > 0) AdaptiveUpdateStatus.UPDATE_AVAILABLE else AdaptiveUpdateStatus.UP_TO_DATE
        val meteredWarning = isMetered && !policyOverride.allowOnMeteredNetwork && actionableCount > 0
        val message = when {
            actionableCount > 0 -> "Manifest v${manifest.manifestVersion} verified: $actionableCount pack(s) ready ($totalRemaining B remaining)."
            else -> "Manifest v${manifest.manifestVersion} verified: all compatible packs are already installed."
        }

        AdaptiveManifestPreview(
            status = status,
            manifestVersion = manifest.manifestVersion,
            verifiedSignatureKeyId = verifiedKeyId,
            pendingPacks = previews,
            alreadyInstalledPackIds = alreadyInstalled,
            incompatiblePackIds = incompatible,
            compatibleConfigKeys = compatibleConfigKeys,
            totalDownloadBytes = totalDownload,
            totalRemainingBytes = totalRemaining,
            meteredWarning = meteredWarning,
            message = message,
        )
    }

    suspend fun checkAndSync(
        endpointConfig: UpdateEndpointConfig,
        isOnline: Boolean,
        isMetered: Boolean,
        userTriggeredManually: Boolean = false,
        nowEpochMs: Long = System.currentTimeMillis(),
        policyOverride: UpdateStorageQuotaPolicy = quotaPolicy,
        selectedPackIds: Set<String>? = null,
    ): UpdateCycleReport = syncMutex.withLock {
        if (!endpointConfig.isValidConfiguredEndpoint()) {
            return@withLock UpdateCycleReport(
                status = AdaptiveUpdateStatus.ENDPOINT_NOT_CONFIGURED,
                activeConfigKeys = store.activeCompatibleConfigs().map { it.key },
                message = "Remote update endpoint is not configured; using bundled offline assets and local cache.",
                bytesUsedAfterCycle = store.totalUsedBytes(),
            )
        }
        if (!isOnline) {
            return@withLock UpdateCycleReport(
                status = AdaptiveUpdateStatus.OFFLINE_FALLBACK,
                activeConfigKeys = store.activeCompatibleConfigs().map { it.key },
                message = "Device offline; preserving verified offline learning content and cached packs.",
                bytesUsedAfterCycle = store.totalUsedBytes(),
            )
        }
        if (!userTriggeredManually &&
            policyOverride.frequencyPolicy == UpdateFrequencyPolicy.WIFI_UNMETERED_DAILY &&
            isMetered &&
            !policyOverride.allowOnMeteredNetwork
        ) {
            return@withLock UpdateCycleReport(
                status = AdaptiveUpdateStatus.SKIPPED_METERED_NETWORK,
                activeConfigKeys = store.activeCompatibleConfigs().map { it.key },
                message = "Deferred remote content sync on metered connection per user data policy.",
                bytesUsedAfterCycle = store.totalUsedBytes(),
            )
        }

        val rawManifest = transport.fetchManifest(endpointConfig.manifestUrl!!.trim())
            .getOrElse { err ->
                if (err is CancellationException) throw err
                return@withLock UpdateCycleReport(
                    status = AdaptiveUpdateStatus.ERROR,
                    activeConfigKeys = store.activeCompatibleConfigs().map { it.key },
                    message = "Manifest fetch failed safely: ${err.message ?: err.javaClass.simpleName}",
                    bytesUsedAfterCycle = store.totalUsedBytes(),
                )
            }

        val manifest = parseAndValidateAdaptiveManifest(rawManifest, policyOverride.maxSinglePackBytes)
            .getOrElse { err ->
                return@withLock UpdateCycleReport(
                    status = AdaptiveUpdateStatus.ERROR,
                    activeConfigKeys = store.activeCompatibleConfigs().map { it.key },
                    message = "Manifest rejected: ${err.message}",
                    bytesUsedAfterCycle = store.totalUsedBytes(),
                )
            }

        val verifiedKeyId = ManifestSignatureVerifier.verify(manifest, keyRing, signaturePolicy)
            .getOrElse { err ->
                return@withLock UpdateCycleReport(
                    status = AdaptiveUpdateStatus.ERROR,
                    activeConfigKeys = store.activeCompatibleConfigs().map { it.key },
                    message = "Manifest signature rejected: ${err.message}",
                    bytesUsedAfterCycle = store.totalUsedBytes(),
                )
            }

        val lastManifestVer = store.lastVerifiedManifestVersion()
        if (manifest.manifestVersion < lastManifestVer) {
            return@withLock UpdateCycleReport(
                status = AdaptiveUpdateStatus.ERROR,
                activeConfigKeys = store.activeCompatibleConfigs().map { it.key },
                message = "Rollback protection rejected manifest v${manifest.manifestVersion} (< verified v$lastManifestVer).",
                bytesUsedAfterCycle = store.totalUsedBytes(),
                verifiedSignatureKeyId = verifiedKeyId,
                manifestVersion = manifest.manifestVersion,
            )
        }

        store.recordVerifiedManifestVersion(manifest.manifestVersion)
        val activeConfigs = store.applyCompatibleConfigs(manifest.compatibleConfigs, appVersionCode)
        val installed = store.installedRecords()
        val applied = mutableListOf<String>()
        val skipped = mutableListOf<String>()
        val failedPackErrors = mutableListOf<String>()

        manifest.packs.forEach { pack ->
            if (selectedPackIds != null && pack.packId !in selectedPackIds) {
                skipped += pack.packId
                return@forEach
            }
            val current = installed[pack.packId]
            val alreadyCurrentOrNewer = current != null && (
                current.activeVersion > pack.version ||
                    (current.activeVersion == pack.version && current.activeSha256Hex.equals(pack.sha256Hex, ignoreCase = true))
                )
            if (!pack.isCompatibleWithApk(appVersionCode) || alreadyCurrentOrNewer) {
                skipped += pack.packId
                return@forEach
            }

            var existingOffset = store.partialBytesFor(pack.packId, pack.version)
            if (existingOffset > pack.sizeBytes) {
                store.clearPartialPack(pack.packId, pack.version)
                existingOffset = 0L
            }
            if (existingOffset == pack.sizeBytes) {
                val preStagedCommit = store.commitPartialPack(pack, nowEpochMs)
                if (preStagedCommit.isSuccess) {
                    applied += pack.packId
                } else {
                    failedPackErrors += "${pack.packId}: ${preStagedCommit.exceptionOrNull()?.message ?: "Validation failed"}"
                    skipped += pack.packId
                }
                return@forEach
            }

            var chunkResult = transport.downloadChunk(
                url = pack.contentUrl,
                existingOffsetBytes = existingOffset,
                maxBytes = policyOverride.maxSinglePackBytes,
            )
            if (existingOffset > 0L && chunkResult.exceptionOrNull() is RangeNotSatisfiableException) {
                store.clearPartialPack(pack.packId, pack.version)
                chunkResult = transport.downloadChunk(
                    url = pack.contentUrl,
                    existingOffsetBytes = 0L,
                    maxBytes = policyOverride.maxSinglePackBytes,
                )
            }
            val chunk = chunkResult.getOrElse { err ->
                if (err is CancellationException) throw err
                failedPackErrors += "${pack.packId}: ${err.message ?: err.javaClass.simpleName}"
                skipped += pack.packId
                return@forEach
            }
            val partialLen = store.appendPartialChunk(pack.packId, pack.version, chunk).getOrElse { err ->
                store.clearPartialPack(pack.packId, pack.version)
                failedPackErrors += "${pack.packId}: ${err.message ?: "Partial write failed"}"
                skipped += pack.packId
                return@forEach
            }
            if (partialLen < pack.sizeBytes) {
                return@withLock UpdateCycleReport(
                    status = AdaptiveUpdateStatus.PARTIAL_DOWNLOAD_SAVED,
                    appliedPackIds = applied,
                    skippedPackIds = skipped,
                    activeConfigKeys = activeConfigs.map { it.key },
                    message = "Saved partial download ($partialLen/${pack.sizeBytes} bytes) for resume.",
                    bytesUsedAfterCycle = store.totalUsedBytes(),
                    verifiedSignatureKeyId = verifiedKeyId,
                    manifestVersion = manifest.manifestVersion,
                )
            }
            val committed = store.commitPartialPack(pack, nowEpochMs)
            if (committed.isSuccess) {
                applied += pack.packId
            } else {
                failedPackErrors += "${pack.packId}: ${committed.exceptionOrNull()?.message ?: "Pack validation failed"}"
                skipped += pack.packId
            }
        }

        val cycleStatus = when {
            applied.isNotEmpty() -> AdaptiveUpdateStatus.APPLIED
            failedPackErrors.isNotEmpty() -> AdaptiveUpdateStatus.ERROR
            else -> AdaptiveUpdateStatus.UP_TO_DATE
        }
        val cycleMessage = when {
            applied.isNotEmpty() && failedPackErrors.isEmpty() ->
                "Applied ${applied.size} verified content pack(s)."
            applied.isNotEmpty() ->
                "Applied ${applied.size} pack(s); ${failedPackErrors.size} failed verification."
            failedPackErrors.isNotEmpty() ->
                "Content pack verification failed: ${failedPackErrors.first()}"
            else ->
                "All compatible packs are already up to date."
        }

        UpdateCycleReport(
            status = cycleStatus,
            appliedPackIds = applied,
            skippedPackIds = skipped,
            activeConfigKeys = activeConfigs.map { it.key },
            message = cycleMessage,
            bytesUsedAfterCycle = store.totalUsedBytes(),
            verifiedSignatureKeyId = verifiedKeyId,
            manifestVersion = manifest.manifestVersion,
        )
    }
}
