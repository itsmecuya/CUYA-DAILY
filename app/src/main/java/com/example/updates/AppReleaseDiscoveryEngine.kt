package com.example.updates

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import com.example.BuildConfig
import com.example.core.contracts.isValidSafeHttpsUrl
import com.example.core.contracts.verifyPublicHttpsHost
import com.example.knowledge.isValidSha256Hex
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.URI
import java.net.URL
import java.security.KeyFactory
import java.security.PublicKey
import java.security.Signature
import java.security.spec.X509EncodedKeySpec

/**
 * Official independent distribution origins and constants for CUYA DAILY.
 * Distribution target: GitHub Releases + Official CUYA Website (Rp0, outside Google Play Store).
 */
object AppDistributionSpecs {
    const val APP_NAME = "CUYA DAILY"
    const val APPLICATION_ID = "com.aistudio.cuyadaily.qxrptk"
    const val OFFICIAL_WEBSITE_DOWNLOAD_URL = "https://itsme-cuya-hub.vercel.app/"
    const val OFFICIAL_GITHUB_REPO_URL = "https://github.com/itsmecuya/CUYA-DAILY"
    const val OFFICIAL_GITHUB_RELEASES_URL = "https://github.com/itsmecuya/CUYA-DAILY/releases"

    const val RELEASE_MANIFEST_SCHEMA_VERSION = 1
    const val MAX_RELEASE_MANIFEST_BYTES = 64 * 1024
    const val DEFAULT_CACHE_TTL_MS = 15L * 60L * 1000L

    private val OFFICIAL_WEB_HOSTS = setOf(
        "itsme-cuya-hub.vercel.app",
        "itsmecuya.vercel.app",
    )

    private val SAFE_SEMVER_REGEX = Regex("^\\d+\\.\\d+\\.\\d+(?:-[a-zA-Z0-9.-]+)?$")
    private val ISO_DATE_REGEX = Regex("^\\d{4}-\\d{2}-\\d{2}(?:T[0-9:.]+Z)?$")
    private val ALLOWED_CHANNELS = setOf("stable", "beta", "rc")

    fun isValidSemver(value: String): Boolean = SAFE_SEMVER_REGEX.matches(value.trim())

    fun isValidReleaseDate(value: String): Boolean = ISO_DATE_REGEX.matches(value.trim())

    fun isValidChannel(value: String): Boolean = value.trim().lowercase() in ALLOWED_CHANNELS

    /**
     * Strict HTTPS-only origin allowlist for release manifest endpoints and official download/notes pages.
     * Prevents pointing update discovery at arbitrary third-party domains or unrelated GitHub repositories.
     */
    fun isTrustedManifestOriginUrl(rawUrl: String): Boolean {
        if (!isValidSafeHttpsUrl(rawUrl)) return false
        val uri = runCatching { URI(rawUrl.trim()) }.getOrNull() ?: return false
        val host = uri.host?.trim()?.lowercase()?.trimEnd('.') ?: return false
        val path = uri.rawPath.orEmpty()
        return when (host) {
            in OFFICIAL_WEB_HOSTS -> true
            "github.com" -> path.equals("/itsmecuya/CUYA-DAILY", ignoreCase = true) ||
                path.startsWith("/itsmecuya/CUYA-DAILY/", ignoreCase = true)
            "raw.githubusercontent.com" -> path.startsWith("/itsmecuya/CUYA-DAILY/", ignoreCase = true)
            "api.github.com" -> path.startsWith("/repos/itsmecuya/CUYA-DAILY/", ignoreCase = true)
            else -> false
        }
    }

    /**
     * Allows GitHub Releases CDN redirects (`objects.githubusercontent.com` and `release-assets.githubusercontent.com`)
     * strictly when redirected from an official owner GitHub Releases URL, never as a direct manifest origin.
     */
    fun isTrustedManifestRedirectUrl(
        sourceUrl: String,
        targetUrl: String,
    ): Boolean {
        if (isTrustedManifestOriginUrl(targetUrl)) return true
        if (!isValidSafeHttpsUrl(sourceUrl) || !isValidSafeHttpsUrl(targetUrl)) return false
        val srcUri = runCatching { URI(sourceUrl.trim()) }.getOrNull() ?: return false
        val dstUri = runCatching { URI(targetUrl.trim()) }.getOrNull() ?: return false
        val srcHost = srcUri.host?.trim()?.lowercase()?.trimEnd('.') ?: return false
        val srcPath = srcUri.rawPath.orEmpty()
        val dstHost = dstUri.host?.trim()?.lowercase()?.trimEnd('.') ?: return false
        val dstPath = dstUri.rawPath.orEmpty()
        val isOwnerGithubReleaseSource = srcHost == "github.com" &&
            srcPath.startsWith("/itsmecuya/CUYA-DAILY/releases/", ignoreCase = true)
        val isGithubReleaseCdnHost = dstHost == "objects.githubusercontent.com" ||
            dstHost == "release-assets.githubusercontent.com"
        return isOwnerGithubReleaseSource && isGithubReleaseCdnHost && dstPath.startsWith("/")
    }

    /**
     * Validates download URLs advertised in manifests (either official website host or official GitHub Releases `.apk`),
     * plus GitHub's signed object CDN ONLY when handling an HTTPS redirect from github.com.
     */
    fun isTrustedApkDownloadUrl(
        rawUrl: String,
        allowGitHubCdnRedirectHost: Boolean = false,
    ): Boolean {
        if (!isValidSafeHttpsUrl(rawUrl)) return false
        val cleanWithoutQuery = rawUrl.substringBefore('?').substringBefore('#').trim().lowercase()
        if (!cleanWithoutQuery.endsWith(".apk")) return false
        val uri = runCatching { URI(rawUrl.trim()) }.getOrNull() ?: return false
        val host = uri.host?.trim()?.lowercase()?.trimEnd('.') ?: return false
        val path = uri.rawPath.orEmpty()
        return when (host) {
            in OFFICIAL_WEB_HOSTS -> true
            "github.com" -> path.startsWith("/itsmecuya/CUYA-DAILY/releases/", ignoreCase = true)
            "objects.githubusercontent.com",
            "release-assets.githubusercontent.com" -> allowGitHubCdnRedirectHost && path.startsWith("/")
            else -> false
        }
    }
}

/**
 * Versioned JSON release manifest contract for GitHub Releases and https://itsme-cuya-hub.vercel.app/.
 * Contains zero executable code; signature must be verified via ECDSA P-256 TrustedKeyRing before trusting.
 */
@Serializable
data class AppReleaseManifest(
    val versionName: String,
    val versionCode: Int,
    val releaseDate: String,
    val minimumSdk: Int,
    val apkDownloadUrl: String,
    val apkSha256: String,
    val releaseNotesUrl: String,
    val mandatoryUpdate: Boolean = false,
    val releaseChannel: String = "stable",
    val manifestSchemaVersion: Int = AppDistributionSpecs.RELEASE_MANIFEST_SCHEMA_VERSION,
    val apkSizeBytes: Long = 0L,
    val officialDownloadPageUrl: String = AppDistributionSpecs.OFFICIAL_WEBSITE_DOWNLOAD_URL,
    val signature: ManifestSignatureEnvelope? = null,
    val rotatedKeyIds: List<String> = emptyList(),
)

private val releaseManifestJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
    isLenient = false
}

fun canonicalAppReleaseSigningPayload(manifest: AppReleaseManifest): ByteArray {
    val unsigned = manifest.copy(signature = null)
    return releaseManifestJson.encodeToString(unsigned).toByteArray(Charsets.UTF_8)
}

object AppReleaseSignatureVerifier {
    fun verify(
        manifest: AppReleaseManifest,
        keyRing: TrustedKeyRing,
        policy: ManifestSignaturePolicy = ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE,
    ): Result<String?> = runCatching {
        if (policy == ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE) {
            require(!keyRing.isEmpty()) {
                "No trusted ECDSA P-256 publisher public key provisioned in TrustedKeyRing."
            }
        }
        val envelope = manifest.signature
        if (envelope == null) {
            require(policy != ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE) {
                "Unsigned app release manifest rejected."
            }
            return@runCatching null
        }
        require(envelope.keyId !in manifest.rotatedKeyIds) {
            "Signing keyId=${envelope.keyId} has been retired in rotatedKeyIds."
        }
        val key = keyRing.activeKey(envelope.keyId)
            ?: error("Unknown or revoked publisher keyId: ${envelope.keyId}")
        require(envelope.algorithm == key.algorithm) {
            "Signature algorithm mismatch for keyId=${envelope.keyId}"
        }
        val keyBytes = decodeBase64Strict(key.publicKeyBase64)
        val sigBytes = decodeBase64Strict(envelope.signatureBase64)
        val publicKey: PublicKey = KeyFactory.getInstance("EC")
            .generatePublic(X509EncodedKeySpec(keyBytes))
        val verifier = Signature.getInstance("SHA256withECDSA").apply {
            initVerify(publicKey)
            update(canonicalAppReleaseSigningPayload(manifest))
        }
        require(verifier.verify(sigBytes)) {
            "App release manifest ECDSA signature verification failed for keyId=${envelope.keyId}"
        }
        envelope.keyId
    }
}

@Serializable
enum class AppReleaseCheckStatus {
    LOCAL_VERSION_ONLY,
    UP_TO_DATE,
    UPDATE_AVAILABLE,
    OFFLINE_CACHED,
    OFFLINE_UNAVAILABLE,
    ANTI_ROLLBACK_REJECTED,
    INCOMPATIBLE_DEVICE_SDK,
    SIGNATURE_OR_ORIGIN_REJECTED,
    ERROR,
}

data class LocalAppVersionInfo(
    val applicationId: String = AppDistributionSpecs.APPLICATION_ID,
    val versionName: String,
    val versionCode: Int,
    val minSdk: Int,
    val deviceSdkInt: Int,
    val hasProductionUploadSigning: Boolean,
    val signingModeLabel: String,
)

interface LocalAppVersionProvider {
    fun currentVersion(): LocalAppVersionInfo
}

class BuildConfigLocalAppVersionProvider : LocalAppVersionProvider {
    override fun currentVersion(): LocalAppVersionInfo = LocalAppVersionInfo(
        applicationId = AppDistributionSpecs.APPLICATION_ID,
        versionName = BuildConfig.VERSION_NAME,
        versionCode = BuildConfig.VERSION_CODE,
        minSdk = 24,
        deviceSdkInt = Build.VERSION.SDK_INT,
        hasProductionUploadSigning = BuildConfig.HAS_PRODUCTION_UPLOAD_SIGNING,
        signingModeLabel = BuildConfig.SIGNING_MODE_LABEL,
    )
}

data class AppVersionUpgradeEvent(
    val previousVersionCode: Int,
    val newVersionCode: Int,
    val newVersionName: String,
)

fun detectInstalledAppUpgrade(
    lastSeenVersionCode: Int,
    currentVersionCode: Int,
    currentVersionName: String,
): AppVersionUpgradeEvent? = if (lastSeenVersionCode in 1 until currentVersionCode) {
    AppVersionUpgradeEvent(
        previousVersionCode = lastSeenVersionCode,
        newVersionCode = currentVersionCode,
        newVersionName = currentVersionName,
    )
} else {
    null
}

data class AppReleaseDiscoveryReport(
    val status: AppReleaseCheckStatus,
    val localVersion: LocalAppVersionInfo,
    val availableManifest: AppReleaseManifest? = null,
    val verifiedKeyId: String? = null,
    val fromCache: Boolean = false,
    val checkedAtEpochMs: Long = 0L,
    val upgradeDetected: AppVersionUpgradeEvent? = null,
    val message: String = "",
)

interface AppReleaseManifestTransport {
    suspend fun fetchReleaseManifest(url: String): Result<String>
}

class HttpsAppReleaseManifestTransport(
    private val connectTimeoutMs: Int = 8_000,
    private val readTimeoutMs: Int = 8_000,
    private val maxManifestBytes: Int = AppDistributionSpecs.MAX_RELEASE_MANIFEST_BYTES,
    private val maxRedirects: Int = 2,
    private val hostAddressResolver: (String) -> List<InetAddress> = { host ->
        InetAddress.getAllByName(host).toList()
    },
) : AppReleaseManifestTransport {

    override suspend fun fetchReleaseManifest(url: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            var currentUrl = url.trim()
            require(AppDistributionSpecs.isTrustedManifestOriginUrl(currentUrl)) {
                "Release manifest origin is not in official CUYA DAILY HTTPS allowlist: $currentUrl"
            }
            var hops = 0
            while (true) {
                verifyPublicHttpsHost(currentUrl, hostAddressResolver)
                val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = connectTimeoutMs
                    readTimeout = readTimeoutMs
                    instanceFollowRedirects = false
                    setRequestProperty("User-Agent", "CUYA-DAILY-Android/1.0 (release-discovery)")
                    setRequestProperty("Accept", "application/json")
                }
                try {
                    val code = conn.responseCode
                    if (code in 300..399) {
                        val location = conn.getHeaderField("Location")?.trim().orEmpty()
                        require(location.isNotEmpty()) { "Redirect missing Location header." }
                        val resolved = URL(URL(currentUrl), location).toString()
                        require(AppDistributionSpecs.isTrustedManifestRedirectUrl(currentUrl, resolved)) {
                            "Untrusted redirect origin rejected: $resolved"
                        }
                        hops++
                        require(hops <= maxRedirects) { "Too many redirects while reading release manifest." }
                        currentUrl = resolved
                        continue
                    }
                    if (code != HttpURLConnection.HTTP_OK) {
                        return@withContext Result.failure(IllegalStateException("HTTP $code from release manifest endpoint."))
                    }
                    val declared = conn.contentLengthLong
                    require(declared <= maxManifestBytes) {
                        "Release manifest ($declared B) exceeds maxManifestBytes=$maxManifestBytes."
                    }
                    val bytes = readBounded(conn.inputStream, maxManifestBytes)
                    return@withContext Result.success(bytes.toString(Charsets.UTF_8))
                } finally {
                    conn.disconnect()
                }
            }
            @Suppress("UNREACHABLE_CODE")
            Result.failure(IllegalStateException("Unreachable"))
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    private fun readBounded(stream: InputStream, maxBytes: Int): ByteArray {
        val out = ByteArrayOutputStream()
        val buf = ByteArray(4096)
        var total = 0
        stream.use { input ->
            while (true) {
                val remaining = (maxBytes + 1) - total
                val read = input.read(buf, 0, minOf(buf.size, remaining))
                if (read <= 0) break
                total += read
                if (total > maxBytes) {
                    throw IllegalStateException("Release manifest exceeds bound of $maxBytes bytes.")
                }
                out.write(buf, 0, read)
            }
        }
        return out.toByteArray()
    }
}

fun parseAndValidateAppReleaseManifest(rawJson: String): Result<AppReleaseManifest> = runCatching {
    require(rawJson.isNotBlank()) { "App release manifest JSON is empty." }
    val manifest = releaseManifestJson.decodeFromString<AppReleaseManifest>(rawJson)
    require(manifest.manifestSchemaVersion == AppDistributionSpecs.RELEASE_MANIFEST_SCHEMA_VERSION) {
        "Unsupported release manifestSchemaVersion=${manifest.manifestSchemaVersion}"
    }
    require(AppDistributionSpecs.isValidSemver(manifest.versionName)) {
        "Invalid versionName=${manifest.versionName}"
    }
    require(manifest.versionCode >= 1) {
        "Invalid versionCode=${manifest.versionCode}"
    }
    require(AppDistributionSpecs.isValidReleaseDate(manifest.releaseDate)) {
        "Invalid releaseDate=${manifest.releaseDate} (expected YYYY-MM-DD)"
    }
    require(manifest.minimumSdk >= 21) {
        "Invalid minimumSdk=${manifest.minimumSdk}"
    }
    require(AppDistributionSpecs.isValidChannel(manifest.releaseChannel)) {
        "Unsupported releaseChannel=${manifest.releaseChannel}"
    }
    require(manifest.apkSizeBytes >= 0L) {
        "apkSizeBytes cannot be negative"
    }
    require(AppDistributionSpecs.isTrustedApkDownloadUrl(manifest.apkDownloadUrl)) {
        "Untrusted or non-APK download URL: ${manifest.apkDownloadUrl}"
    }
    require(isValidSha256Hex(manifest.apkSha256)) {
        "Malformed apkSha256 checksum (expected 64-character hex string)."
    }
    require(AppDistributionSpecs.isTrustedManifestOriginUrl(manifest.releaseNotesUrl)) {
        "Untrusted releaseNotesUrl origin: ${manifest.releaseNotesUrl}"
    }
    require(AppDistributionSpecs.isTrustedManifestOriginUrl(manifest.officialDownloadPageUrl)) {
        "Untrusted officialDownloadPageUrl origin: ${manifest.officialDownloadPageUrl}"
    }
    manifest
}

class AppReleaseDiscoveryCoordinator(
    private val localVersionProvider: LocalAppVersionProvider = BuildConfigLocalAppVersionProvider(),
    private val transport: AppReleaseManifestTransport = HttpsAppReleaseManifestTransport(),
    private val keyRing: TrustedKeyRing = PublisherProvisioning.defaultTrustedKeyRing(),
    private val signaturePolicy: ManifestSignaturePolicy = ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE,
    private val cacheTtlMs: Long = AppDistributionSpecs.DEFAULT_CACHE_TTL_MS,
) {
    private val mutex = Mutex()
    private var cachedManifest: AppReleaseManifest? = null
    private var cachedVerifiedKeyId: String? = null
    private var cachedAtEpochMs: Long = 0L

    fun localOnlyReport(lastSeenVersionCode: Int = 0): AppReleaseDiscoveryReport {
        val local = localVersionProvider.currentVersion()
        val upgrade = detectInstalledAppUpgrade(
            lastSeenVersionCode = lastSeenVersionCode,
            currentVersionCode = local.versionCode,
            currentVersionName = local.versionName,
        )
        return AppReleaseDiscoveryReport(
            status = AppReleaseCheckStatus.LOCAL_VERSION_ONLY,
            localVersion = local,
            upgradeDetected = upgrade,
            message = "Installed CUYA DAILY v${local.versionName} (code ${local.versionCode}) • Signing: ${local.signingModeLabel}.",
        )
    }

    suspend fun checkForAppRelease(
        manifestUrl: String,
        isOnline: Boolean,
        lastSeenVersionCode: Int = 0,
        forceRefresh: Boolean = false,
        nowEpochMs: Long = System.currentTimeMillis(),
    ): AppReleaseDiscoveryReport = mutex.withLock {
        val local = localVersionProvider.currentVersion()
        val upgrade = detectInstalledAppUpgrade(
            lastSeenVersionCode = lastSeenVersionCode,
            currentVersionCode = local.versionCode,
            currentVersionName = local.versionName,
        )
        val cleanUrl = manifestUrl.trim()
        if (cleanUrl.isEmpty()) {
            return@withLock AppReleaseDiscoveryReport(
                status = AppReleaseCheckStatus.LOCAL_VERSION_ONLY,
                localVersion = local,
                checkedAtEpochMs = nowEpochMs,
                upgradeDetected = upgrade,
                message = "Remote APK release manifest URL is not provisioned; running verified local version v${local.versionName} (${local.versionCode}).",
            )
        }
        if (!AppDistributionSpecs.isTrustedManifestOriginUrl(cleanUrl)) {
            return@withLock AppReleaseDiscoveryReport(
                status = AppReleaseCheckStatus.SIGNATURE_OR_ORIGIN_REJECTED,
                localVersion = local,
                checkedAtEpochMs = nowEpochMs,
                upgradeDetected = upgrade,
                message = "Rejected untrusted APK release manifest origin; only official GitHub or itsme-cuya-hub HTTPS origins are allowed.",
            )
        }

        val activeCache = cachedManifest
        val cacheAgeMs = nowEpochMs - cachedAtEpochMs
        if (!forceRefresh && activeCache != null && cacheAgeMs in 0..cacheTtlMs) {
            return@withLock evaluateManifestAgainstLocal(
                manifest = activeCache,
                verifiedKeyId = cachedVerifiedKeyId,
                local = local,
                upgrade = upgrade,
                fromCache = true,
                checkedAtEpochMs = cachedAtEpochMs,
                isOfflineCache = !isOnline,
            )
        }

        if (!isOnline) {
            if (activeCache != null) {
                return@withLock evaluateManifestAgainstLocal(
                    manifest = activeCache,
                    verifiedKeyId = cachedVerifiedKeyId,
                    local = local,
                    upgrade = upgrade,
                    fromCache = true,
                    checkedAtEpochMs = cachedAtEpochMs,
                    isOfflineCache = true,
                )
            }
            return@withLock AppReleaseDiscoveryReport(
                status = AppReleaseCheckStatus.OFFLINE_UNAVAILABLE,
                localVersion = local,
                checkedAtEpochMs = nowEpochMs,
                upgradeDetected = upgrade,
                message = "Offline: cannot check GitHub/website release metadata; local v${local.versionName} remains active.",
            )
        }

        val raw = transport.fetchReleaseManifest(cleanUrl).getOrElse { err ->
            if (err is CancellationException) throw err
            return@withLock AppReleaseDiscoveryReport(
                status = AppReleaseCheckStatus.ERROR,
                localVersion = local,
                checkedAtEpochMs = nowEpochMs,
                upgradeDetected = upgrade,
                message = "Release check failed safely: ${err.message ?: err.javaClass.simpleName}",
            )
        }

        val parsed = parseAndValidateAppReleaseManifest(raw).getOrElse { err ->
            return@withLock AppReleaseDiscoveryReport(
                status = AppReleaseCheckStatus.SIGNATURE_OR_ORIGIN_REJECTED,
                localVersion = local,
                checkedAtEpochMs = nowEpochMs,
                upgradeDetected = upgrade,
                message = "Release manifest validation rejected: ${err.message}",
            )
        }

        val verifiedKeyId = AppReleaseSignatureVerifier.verify(parsed, keyRing, signaturePolicy).getOrElse { err ->
            return@withLock AppReleaseDiscoveryReport(
                status = AppReleaseCheckStatus.SIGNATURE_OR_ORIGIN_REJECTED,
                localVersion = local,
                checkedAtEpochMs = nowEpochMs,
                upgradeDetected = upgrade,
                message = "Release manifest signature rejected: ${err.message}",
            )
        }

        if (parsed.versionCode < local.versionCode) {
            return@withLock AppReleaseDiscoveryReport(
                status = AppReleaseCheckStatus.ANTI_ROLLBACK_REJECTED,
                localVersion = local,
                verifiedKeyId = verifiedKeyId,
                checkedAtEpochMs = nowEpochMs,
                upgradeDetected = upgrade,
                message = "Anti-rollback protection rejected older release code ${parsed.versionCode} (< installed ${local.versionCode}).",
            )
        }

        cachedManifest = parsed
        cachedVerifiedKeyId = verifiedKeyId
        cachedAtEpochMs = nowEpochMs

        evaluateManifestAgainstLocal(
            manifest = parsed,
            verifiedKeyId = verifiedKeyId,
            local = local,
            upgrade = upgrade,
            fromCache = false,
            checkedAtEpochMs = nowEpochMs,
            isOfflineCache = false,
        )
    }

    private fun evaluateManifestAgainstLocal(
        manifest: AppReleaseManifest,
        verifiedKeyId: String?,
        local: LocalAppVersionInfo,
        upgrade: AppVersionUpgradeEvent?,
        fromCache: Boolean,
        checkedAtEpochMs: Long,
        isOfflineCache: Boolean,
    ): AppReleaseDiscoveryReport {
        if (manifest.versionCode < local.versionCode) {
            return AppReleaseDiscoveryReport(
                status = AppReleaseCheckStatus.ANTI_ROLLBACK_REJECTED,
                localVersion = local,
                verifiedKeyId = verifiedKeyId,
                fromCache = fromCache,
                checkedAtEpochMs = checkedAtEpochMs,
                upgradeDetected = upgrade,
                message = "Anti-rollback protection rejected release code ${manifest.versionCode} (< ${local.versionCode}).",
            )
        }
        if (manifest.minimumSdk > local.deviceSdkInt) {
            return AppReleaseDiscoveryReport(
                status = AppReleaseCheckStatus.INCOMPATIBLE_DEVICE_SDK,
                localVersion = local,
                availableManifest = manifest,
                verifiedKeyId = verifiedKeyId,
                fromCache = fromCache,
                checkedAtEpochMs = checkedAtEpochMs,
                upgradeDetected = upgrade,
                message = "Release v${manifest.versionName} requires Android API ${manifest.minimumSdk}+ (device API ${local.deviceSdkInt}).",
            )
        }
        val status = when {
            manifest.versionCode > local.versionCode -> AppReleaseCheckStatus.UPDATE_AVAILABLE
            isOfflineCache -> AppReleaseCheckStatus.OFFLINE_CACHED
            else -> AppReleaseCheckStatus.UP_TO_DATE
        }
        val message = when (status) {
            AppReleaseCheckStatus.UPDATE_AVAILABLE ->
                "Signed update v${manifest.versionName} (${manifest.versionCode}) available from official channel (${manifest.releaseChannel}). Verify SHA-256 before manual install."
            AppReleaseCheckStatus.OFFLINE_CACHED ->
                "Offline cache: installed v${local.versionName} matches latest verified release."
            else ->
                "CUYA DAILY v${local.versionName} (${local.versionCode}) is up to date."
        }
        return AppReleaseDiscoveryReport(
            status = status,
            localVersion = local,
            availableManifest = manifest,
            verifiedKeyId = verifiedKeyId,
            fromCache = fromCache,
            checkedAtEpochMs = checkedAtEpochMs,
            upgradeDetected = upgrade,
            message = message,
        )
    }
}

/**
 * Opens only trusted official HTTPS release/download pages in the device's web browser.
 * Never silently downloads or side-installs APK binaries inside the app.
 */
fun launchTrustedOfficialReleasePage(
    context: Context,
    url: String,
): Boolean {
    val clean = url.trim()
    if (!AppDistributionSpecs.isTrustedManifestOriginUrl(clean)) return false
    return runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(clean)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)
}
