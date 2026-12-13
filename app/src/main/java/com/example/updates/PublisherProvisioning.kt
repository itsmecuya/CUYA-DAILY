package com.example.updates

import com.example.BuildConfig
import com.example.integrations.ConfigFieldStatus
import com.example.integrations.OwnerIntegrationConfig
import com.example.knowledge.sha256Hex
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.security.KeyFactory
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.PrivateKey
import java.security.Signature
import java.security.spec.ECGenParameterSpec
import java.security.spec.PKCS8EncodedKeySpec

/**
 * Reads non-secret public CDN configuration injected via Gradle properties / environment variables
 * into [BuildConfig]. Rejects placeholders or malformed ECDSA P-256 keys and never embeds private
 * signing keys inside the APK.
 */
object PublisherProvisioning {

    fun defaultTrustedKeyRing(): TrustedKeyRing {
        val keyId = BuildConfig.TRUSTED_PUB_KEY_ID.trim()
        val pubB64 = BuildConfig.TRUSTED_PUB_KEY_B64.trim()
        val validation = OwnerIntegrationConfig.validateTrustedPublisherKey(keyId, pubB64)
        if (validation.status != ConfigFieldStatus.VALID) {
            return TrustedKeyRing()
        }
        return TrustedKeyRing(
            listOf(
                TrustedPublisherKey(
                    keyId = keyId,
                    publicKeyBase64 = pubB64,
                    algorithm = SignatureAlgorithm.ECDSA_P256_SHA256,
                    label = "Owner Provisioned Publisher Key",
                ),
            ),
        )
    }

    fun isPublisherKeyRingConfigured(): Boolean = !defaultTrustedKeyRing().isEmpty()

    fun defaultManifestUrl(): String {
        val clean = BuildConfig.CDN_MANIFEST_URL.trim()
        return clean.takeIf {
            OwnerIntegrationConfig.validateCdnManifestUrl(it).status == ConfigFieldStatus.VALID
        }.orEmpty()
    }

    fun defaultEndpointConfig(): UpdateEndpointConfig {
        val url = defaultManifestUrl()
        return if (url.isNotEmpty()) {
            UpdateEndpointConfig(
                isConfigured = true,
                manifestUrl = url,
                providerLabel = "Static HTTPS CDN (Provisioned)",
            )
        } else {
            UpdateEndpointConfig(isConfigured = false)
        }
    }

    fun defaultAppReleaseManifestUrl(): String {
        val clean = BuildConfig.APP_RELEASE_MANIFEST_URL.trim()
        return clean.takeIf {
            OwnerIntegrationConfig.validateAppReleaseManifestUrl(it).status == ConfigFieldStatus.VALID &&
                AppDistributionSpecs.isTrustedManifestOriginUrl(it)
        }.orEmpty()
    }
}

/**
 * Pure-JVM ECDSA P-256 publisher signing helper for Studio #31 manifest/pack verification
 * and release tooling. Never bundles private keys inside application binaries.
 */
object PublisherSigningHelper {
    private val helperJson = Json {
        prettyPrint = true
        encodeDefaults = true
    }

    fun generateEcdsaP256KeyPair(): KeyPair {
        val gen = KeyPairGenerator.getInstance("EC")
        gen.initialize(ECGenParameterSpec("secp256r1"))
        return gen.generateKeyPair()
    }

    fun exportPublicKeyBase64(keyPair: KeyPair): String =
        encodeBase64Std(keyPair.public.encoded)

    fun parsePrivateKeyPkcs8Base64(pkcs8Base64: String): PrivateKey {
        val decoded = decodeBase64Std(pkcs8Base64)
        return KeyFactory.getInstance("EC").generatePrivate(PKCS8EncodedKeySpec(decoded))
    }

    fun signManifest(
        unsignedManifest: AdaptiveManifest,
        keyId: String,
        privateKey: PrivateKey,
    ): AdaptiveManifest {
        val clean = unsignedManifest.copy(signature = null)
        val payload = canonicalManifestSigningPayload(clean)
        val sigBytes = Signature.getInstance("SHA256withECDSA").run {
            initSign(privateKey)
            update(payload)
            sign()
        }
        return clean.copy(
            signature = ManifestSignatureEnvelope(
                keyId = keyId.trim(),
                algorithm = SignatureAlgorithm.ECDSA_P256_SHA256,
                signatureBase64 = encodeBase64Std(sigBytes),
            ),
        )
    }

    fun signAppReleaseManifest(
        unsignedManifest: AppReleaseManifest,
        keyId: String,
        privateKey: PrivateKey,
    ): AppReleaseManifest {
        val clean = unsignedManifest.copy(signature = null)
        val payload = canonicalAppReleaseSigningPayload(clean)
        val sigBytes = Signature.getInstance("SHA256withECDSA").run {
            initSign(privateKey)
            update(payload)
            sign()
        }
        return clean.copy(
            signature = ManifestSignatureEnvelope(
                keyId = keyId.trim(),
                algorithm = SignatureAlgorithm.ECDSA_P256_SHA256,
                signatureBase64 = encodeBase64Std(sigBytes),
            ),
        )
    }

    fun encodeAppReleaseManifestJson(manifest: AppReleaseManifest): String =
        helperJson.encodeToString(manifest)

    fun encodePackBundleBytes(bundle: PublishedAdaptivePackBundle): ByteArray =
        helperJson.encodeToString(bundle).toByteArray(Charsets.UTF_8)

    fun createPackDescriptor(
        bundle: PublishedAdaptivePackBundle,
        category: RemotePackCategory,
        title: String,
        sourceName: String,
        license: String,
        attribution: String,
        contentUrl: String,
        language: String = "id",
        publishedDate: String = "2026-12-12",
    ): AdaptivePackDescriptor {
        val bytes = encodePackBundleBytes(bundle)
        return AdaptivePackDescriptor(
            packId = bundle.packId,
            category = category,
            version = bundle.version,
            schemaVersion = bundle.schemaVersion,
            language = language,
            title = title,
            sourceName = sourceName,
            license = license,
            attribution = attribution,
            contentUrl = contentUrl,
            sha256Hex = sha256Hex(bytes),
            sizeBytes = bytes.size.toLong(),
            publishedDate = publishedDate,
            updatedDate = publishedDate,
        )
    }

    fun encodeManifestJson(manifest: AdaptiveManifest): String =
        helperJson.encodeToString(manifest)
}

private const val PUB_B64 = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"

private fun encodeBase64Std(bytes: ByteArray): String {
    if (bytes.isEmpty()) return ""
    val sb = StringBuilder(((bytes.size + 2) / 3) * 4)
    var i = 0
    while (i < bytes.size) {
        val b0 = bytes[i].toInt() and 0xFF
        val hasB1 = i + 1 < bytes.size
        val hasB2 = i + 2 < bytes.size
        val b1 = if (hasB1) bytes[i + 1].toInt() and 0xFF else 0
        val b2 = if (hasB2) bytes[i + 2].toInt() and 0xFF else 0
        sb.append(PUB_B64[b0 ushr 2])
        sb.append(PUB_B64[((b0 and 0x03) shl 4) or (b1 ushr 4)])
        sb.append(if (hasB1) PUB_B64[((b1 and 0x0F) shl 2) or (b2 ushr 6)] else '=')
        sb.append(if (hasB2) PUB_B64[b2 and 0x3F] else '=')
        i += 3
    }
    return sb.toString()
}

private fun decodeBase64Std(raw: String): ByteArray {
    val clean = raw.filterNot { it.isWhitespace() }
    require(clean.isNotEmpty() && clean.length % 4 == 0) { "Malformed Base64 input" }
    val out = ByteArrayOutputStream((clean.length / 4) * 3)
    var i = 0
    while (i < clean.length) {
        val c0 = PUB_B64.indexOf(clean[i])
        val c1 = PUB_B64.indexOf(clean[i + 1])
        val p2 = clean[i + 2]
        val p3 = clean[i + 3]
        require(c0 >= 0 && c1 >= 0) { "Invalid Base64 char" }
        if (p2 == '=') {
            require(i + 4 == clean.length && p3 == '=') { "Invalid Base64 padding" }
            out.write((c0 shl 2) or (c1 shr 4))
        } else {
            val c2 = PUB_B64.indexOf(p2)
            require(c2 >= 0) { "Invalid Base64 char" }
            if (p3 == '=') {
                require(i + 4 == clean.length) { "Invalid Base64 padding" }
                out.write((c0 shl 2) or (c1 shr 4))
                out.write(((c1 and 0x0F) shl 4) or (c2 shr 2))
            } else {
                val c3 = PUB_B64.indexOf(p3)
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
