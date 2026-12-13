package com.example.integrations

import com.example.BuildConfig
import com.example.core.contracts.isValidSafeHttpsUrl
import java.io.ByteArrayOutputStream
import java.security.KeyFactory
import java.security.interfaces.ECPublicKey
import java.security.spec.X509EncodedKeySpec

enum class ConfigFieldStatus {
    UNCONFIGURED,
    VALID,
    INVALID_OR_PLACEHOLDER,
}

data class ConfigFieldValidation(
    val status: ConfigFieldStatus,
    val sanitizedPreview: String = "",
    val reason: String = "",
)

data class OwnerBuildIntegrationAudit(
    val googleWebClientId: ConfigFieldValidation,
    val cdnManifestUrl: ConfigFieldValidation,
    val trustedPublisherKey: ConfigFieldValidation,
    val hasProductionUploadSigning: Boolean,
    val appReleaseManifestUrl: ConfigFieldValidation = ConfigFieldValidation(
        status = ConfigFieldStatus.UNCONFIGURED,
        reason = "OWNER_ACTION_REQUIRED: CUYA_APP_RELEASE_MANIFEST_URL is not provisioned.",
    ),
)

/**
 * Pure-JVM fail-closed validators for owner build-time integration properties.
 * Rejects empty, malformed, insecure, or template placeholder values so unprovisioned
 * builds never misreport external integrations as valid or connected.
 */
object OwnerIntegrationConfig {
    private val safeKeyIdRegex = Regex("^[a-zA-Z0-9._-]{3,64}$")
    private val googleWebClientSuffix = ".apps.googleusercontent.com"

    private val placeholderTokens = listOf(
        "your_",
        "your-",
        "placeholder",
        "changeme",
        "replace_with",
        "replace-with",
        "insert_",
        "put_your_",
        "dummy",
        "sample_key",
        "example_client",
        "todo",
        "<",
        ">",
    )

    fun isPlaceholderValue(raw: String): Boolean {
        val clean = raw.trim()
        if (clean.isEmpty()) return false
        val lower = clean.lowercase()
        if (placeholderTokens.any { lower.contains(it) }) return true
        if (lower.startsWith("xxxx") || lower.endsWith("xxxx")) return true
        if (lower == "null" || lower == "undefined" || lower == "none") return true
        return false
    }

    fun validateGoogleWebClientId(raw: String): ConfigFieldValidation {
        val clean = raw.trim()
        if (clean.isEmpty()) {
            return ConfigFieldValidation(
                status = ConfigFieldStatus.UNCONFIGURED,
                reason = "OWNER_ACTION_REQUIRED: CUYA_GOOGLE_WEB_CLIENT_ID is not provisioned.",
            )
        }
        if (clean.any { it.isWhitespace() || it.isISOControl() } ||
            isPlaceholderValue(clean) ||
            clean.length <= googleWebClientSuffix.length + 4 ||
            !clean.endsWith(googleWebClientSuffix, ignoreCase = false)
        ) {
            return ConfigFieldValidation(
                status = ConfigFieldStatus.INVALID_OR_PLACEHOLDER,
                sanitizedPreview = maskPreview(clean),
                reason = "Invalid or placeholder CUYA_GOOGLE_WEB_CLIENT_ID (expected official *.apps.googleusercontent.com ID).",
            )
        }
        val prefix = clean.removeSuffix(googleWebClientSuffix)
        if (prefix.isBlank() || prefix.startsWith(".") || prefix.contains('/')) {
            return ConfigFieldValidation(
                status = ConfigFieldStatus.INVALID_OR_PLACEHOLDER,
                sanitizedPreview = maskPreview(clean),
                reason = "Malformed Google Web Client ID prefix.",
            )
        }
        return ConfigFieldValidation(
            status = ConfigFieldStatus.VALID,
            sanitizedPreview = maskPreview(clean),
            reason = "Valid OAuth Web Client ID provisioned in build config.",
        )
    }

    fun validateCdnManifestUrl(raw: String): ConfigFieldValidation {
        val clean = raw.trim()
        if (clean.isEmpty()) {
            return ConfigFieldValidation(
                status = ConfigFieldStatus.UNCONFIGURED,
                reason = "OWNER_ACTION_REQUIRED: CUYA_CDN_MANIFEST_URL is not provisioned.",
            )
        }
        if (isPlaceholderValue(clean) || !isValidSafeHttpsUrl(clean)) {
            return ConfigFieldValidation(
                status = ConfigFieldStatus.INVALID_OR_PLACEHOLDER,
                sanitizedPreview = clean.take(48),
                reason = "Invalid or placeholder CDN manifest URL (must be a valid public HTTPS endpoint).",
            )
        }
        return ConfigFieldValidation(
            status = ConfigFieldStatus.VALID,
            sanitizedPreview = clean.take(64),
            reason = "Valid static HTTPS CDN manifest endpoint provisioned.",
        )
    }

    fun validateAppReleaseManifestUrl(raw: String): ConfigFieldValidation {
        val clean = raw.trim()
        if (clean.isEmpty()) {
            return ConfigFieldValidation(
                status = ConfigFieldStatus.UNCONFIGURED,
                reason = "OWNER_ACTION_REQUIRED: CUYA_APP_RELEASE_MANIFEST_URL is not provisioned (local version mode active).",
            )
        }
        if (isPlaceholderValue(clean) || !isValidSafeHttpsUrl(clean)) {
            return ConfigFieldValidation(
                status = ConfigFieldStatus.INVALID_OR_PLACEHOLDER,
                sanitizedPreview = clean.take(48),
                reason = "Invalid or placeholder CUYA_APP_RELEASE_MANIFEST_URL (must be public HTTPS on official origin).",
            )
        }
        return ConfigFieldValidation(
            status = ConfigFieldStatus.VALID,
            sanitizedPreview = clean.take(64),
            reason = "Valid static HTTPS APK release manifest URL provisioned.",
        )
    }

    fun validateTrustedPublisherKey(
        keyId: String,
        publicKeyBase64: String,
    ): ConfigFieldValidation {
        val cleanId = keyId.trim()
        val cleanB64 = publicKeyBase64.trim()
        if (cleanId.isEmpty() && cleanB64.isEmpty()) {
            return ConfigFieldValidation(
                status = ConfigFieldStatus.UNCONFIGURED,
                reason = "OWNER_ACTION_REQUIRED: Trusted ECDSA P-256 publisher public key is not provisioned.",
            )
        }
        if (cleanId.isEmpty() || cleanB64.isEmpty()) {
            return ConfigFieldValidation(
                status = ConfigFieldStatus.INVALID_OR_PLACEHOLDER,
                reason = "Incomplete trusted publisher key pair (both CUYA_TRUSTED_PUB_KEY_ID and CUYA_TRUSTED_PUB_KEY_B64 are required).",
            )
        }
        if (isPlaceholderValue(cleanId) || isPlaceholderValue(cleanB64) || !safeKeyIdRegex.matches(cleanId)) {
            return ConfigFieldValidation(
                status = ConfigFieldStatus.INVALID_OR_PLACEHOLDER,
                sanitizedPreview = cleanId.take(24),
                reason = "Invalid or placeholder publisher key ID / Base64 input.",
            )
        }
        val parsed = runCatching { parseEcdsaPublicKeyBase64(cleanB64) }.getOrNull()
        if (parsed == null) {
            return ConfigFieldValidation(
                status = ConfigFieldStatus.INVALID_OR_PLACEHOLDER,
                sanitizedPreview = cleanId.take(24),
                reason = "Malformed X.509 SPKI ECDSA public key Base64 payload.",
            )
        }
        val fieldSizeBits = parsed.params?.curve?.field?.fieldSize ?: 0
        if (fieldSizeBits != 256) {
            return ConfigFieldValidation(
                status = ConfigFieldStatus.INVALID_OR_PLACEHOLDER,
                sanitizedPreview = cleanId.take(24),
                reason = "Unsupported EC curve size ($fieldSizeBits-bit); ECDSA P-256 (256-bit) required.",
            )
        }
        return ConfigFieldValidation(
            status = ConfigFieldStatus.VALID,
            sanitizedPreview = cleanId,
            reason = "Valid X.509 ECDSA P-256 public key provisioned for keyId=$cleanId.",
        )
    }

    fun audit(
        googleWebClientId: String,
        cdnManifestUrl: String,
        trustedPubKeyId: String,
        trustedPubKeyB64: String,
        hasProductionUploadSigning: Boolean,
        appReleaseManifestUrl: String = "",
    ): OwnerBuildIntegrationAudit = OwnerBuildIntegrationAudit(
        googleWebClientId = validateGoogleWebClientId(googleWebClientId),
        cdnManifestUrl = validateCdnManifestUrl(cdnManifestUrl),
        trustedPublisherKey = validateTrustedPublisherKey(trustedPubKeyId, trustedPubKeyB64),
        hasProductionUploadSigning = hasProductionUploadSigning,
        appReleaseManifestUrl = validateAppReleaseManifestUrl(appReleaseManifestUrl),
    )

    fun auditFromBuildConfig(): OwnerBuildIntegrationAudit = audit(
        googleWebClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID,
        cdnManifestUrl = BuildConfig.CDN_MANIFEST_URL,
        trustedPubKeyId = BuildConfig.TRUSTED_PUB_KEY_ID,
        trustedPubKeyB64 = BuildConfig.TRUSTED_PUB_KEY_B64,
        hasProductionUploadSigning = BuildConfig.HAS_PRODUCTION_UPLOAD_SIGNING,
        appReleaseManifestUrl = BuildConfig.APP_RELEASE_MANIFEST_URL,
    )

    private fun maskPreview(raw: String): String =
        if (raw.length > 16) "${raw.take(10)}…${raw.takeLast(6)}" else raw

    private fun parseEcdsaPublicKeyBase64(base64: String): ECPublicKey {
        val der = decodeBase64StdLocal(base64)
        require(der.size >= 40) { "DER key too short" }
        val pub = KeyFactory.getInstance("EC").generatePublic(X509EncodedKeySpec(der))
        return pub as? ECPublicKey ?: error("Public key is not an EC key")
    }
}

private const val CFG_B64 = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"

private fun decodeBase64StdLocal(raw: String): ByteArray {
    val clean = raw.filterNot { it.isWhitespace() }
    require(clean.isNotEmpty() && clean.length % 4 == 0) { "Malformed Base64 input" }
    val out = ByteArrayOutputStream((clean.length / 4) * 3)
    var i = 0
    while (i < clean.length) {
        val c0 = CFG_B64.indexOf(clean[i])
        val c1 = CFG_B64.indexOf(clean[i + 1])
        val p2 = clean[i + 2]
        val p3 = clean[i + 3]
        require(c0 >= 0 && c1 >= 0) { "Invalid Base64 char" }
        if (p2 == '=') {
            require(i + 4 == clean.length && p3 == '=') { "Invalid Base64 padding" }
            out.write((c0 shl 2) or (c1 shr 4))
        } else {
            val c2 = CFG_B64.indexOf(p2)
            require(c2 >= 0) { "Invalid Base64 char" }
            if (p3 == '=') {
                require(i + 4 == clean.length) { "Invalid Base64 padding" }
                out.write((c0 shl 2) or (c1 shr 4))
                out.write(((c1 and 0x0F) shl 4) or (c2 shr 2))
            } else {
                val c3 = CFG_B64.indexOf(p3)
                require(c3 >= 0) { "Invalid Base64 char" }
                out.write((c0 shl 2) or (c1 shr 4))
                out.write(((c1 and 0x0F) shl 4) or (c2 shr 2))
                out.write(((c2 and 0x03) shl 6) or c3)
            }
        }
        i += 4
    }
    return out.toByteArray()
}
