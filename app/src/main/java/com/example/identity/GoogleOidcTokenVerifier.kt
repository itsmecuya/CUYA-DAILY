package com.example.identity

import com.example.core.contracts.verifyPublicHttpsHost
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import java.io.ByteArrayOutputStream
import java.math.BigInteger
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.URL
import java.security.KeyFactory
import java.security.MessageDigest
import java.security.Signature
import java.security.interfaces.RSAPublicKey
import java.security.spec.RSAPublicKeySpec

const val GOOGLE_OIDC_JWKS_URL = "https://www.googleapis.com/oauth2/v3/certs"
private const val MAX_ID_TOKEN_CHARS = 16_384
private const val MAX_JWKS_BYTES = 256 * 1024
private const val CLOCK_SKEW_TOLERANCE_MS = 30_000L
private const val FUTURE_IAT_TOLERANCE_MS = 300_000L
private const val DEFAULT_JWKS_TTL_MS = 3_600_000L
private const val MIN_JWKS_TTL_MS = 60_000L
private const val MAX_JWKS_TTL_MS = 86_400_000L
private const val FORCE_REFRESH_COOLDOWN_MS = 10_000L

private val GOOGLE_TRUSTED_ISSUERS = setOf(
    "accounts.google.com",
    "https://accounts.google.com",
)

private val oidcJson = Json {
    ignoreUnknownKeys = true
}

class GoogleIdTokenVerificationException(
    message: String,
    cause: Throwable? = null,
) : SecurityException(message, cause)

interface GoogleJwkProvider {
    suspend fun getPublicKey(kid: String, forceRefresh: Boolean = false): RSAPublicKey?
}

class InMemoryGoogleJwkProvider(
    private val keyLoader: (kid: String, forceRefresh: Boolean) -> RSAPublicKey?,
) : GoogleJwkProvider {
    constructor(keysByKid: Map<String, RSAPublicKey>) : this({ kid, _ -> keysByKid[kid] })

    override suspend fun getPublicKey(kid: String, forceRefresh: Boolean): RSAPublicKey? =
        keyLoader(kid, forceRefresh)
}

/**
 * Fetches, caches, and parses Google's official OIDC RSA JWK Set (`RS256` verification keys)
 * with pre-socket SSRF DNS validation, disabled redirects, and bounded response reading.
 */
class HttpsGoogleJwkProvider(
    private val jwksUrl: String = GOOGLE_OIDC_JWKS_URL,
    private val timeoutMs: Int = 6_000,
    private val clockEpochMs: () -> Long = { System.currentTimeMillis() },
    private val hostAddressResolver: (String) -> List<InetAddress> = {
        InetAddress.getAllByName(it).toList()
    },
    private val jwksFetcher: (url: String) -> JwksFetchResponse = { url ->
        fetchPublicHttpsJwks(url, timeoutMs, hostAddressResolver)
    },
) : GoogleJwkProvider {
    data class JwksFetchResponse(
        val body: String,
        val cacheMaxAgeSeconds: Long? = null,
    )

    private val mutex = Mutex()
    private var cachedKeys: Map<String, RSAPublicKey> = emptyMap()
    private var cacheExpiresAtEpochMs: Long = 0L
    private var lastFetchAtEpochMs: Long = 0L

    override suspend fun getPublicKey(kid: String, forceRefresh: Boolean): RSAPublicKey? {
        val cleanKid = kid.trim()
        if (cleanKid.isEmpty()) return null

        return mutex.withLock {
            val now = clockEpochMs()
            val cacheFresh = cachedKeys.isNotEmpty() && now < cacheExpiresAtEpochMs
            val cachedMatch = if (!forceRefresh && cacheFresh) cachedKeys[cleanKid] else null
            if (cachedMatch != null) return@withLock cachedMatch

            val withinCooldown = lastFetchAtEpochMs > 0L && (now - lastFetchAtEpochMs) < FORCE_REFRESH_COOLDOWN_MS
            if (forceRefresh && withinCooldown) {
                return@withLock cachedKeys[cleanKid]
            }
            if (!forceRefresh && cacheFresh) {
                // Unknown kid while cache is still fresh -> allow one cooldown-guarded fetch below
                if (withinCooldown) return@withLock null
            }

            val fetched = withContext(Dispatchers.IO) {
                runCatching { jwksFetcher(jwksUrl) }
            }.getOrElse { err ->
                if (err is CancellationException) throw err
                return@withLock null
            }
            val parsedKeys = runCatching { parseGoogleJwksJson(fetched.body) }.getOrNull() ?: emptyMap()
            if (parsedKeys.isNotEmpty()) {
                val ttlMs = (fetched.cacheMaxAgeSeconds?.times(1000L) ?: DEFAULT_JWKS_TTL_MS)
                    .coerceIn(MIN_JWKS_TTL_MS, MAX_JWKS_TTL_MS)
                cachedKeys = parsedKeys
                cacheExpiresAtEpochMs = now + ttlMs
                lastFetchAtEpochMs = now
            }
            cachedKeys[cleanKid]
        }
    }
}

internal fun fetchPublicHttpsJwks(
    jwksUrl: String,
    timeoutMs: Int,
    hostAddressResolver: (String) -> List<InetAddress>,
): HttpsGoogleJwkProvider.JwksFetchResponse {
    verifyPublicHttpsHost(jwksUrl, hostAddressResolver)
    val conn = (URL(jwksUrl).openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        instanceFollowRedirects = false
        connectTimeout = timeoutMs
        readTimeout = timeoutMs
        setRequestProperty("User-Agent", "CUYA-DAILY-Android/1.8 (OIDC JWKS check)")
        setRequestProperty("Accept", "application/json")
    }
    return try {
        val code = conn.responseCode
        if (code !in 200..299) {
            throw GoogleIdTokenVerificationException("Google JWKS endpoint returned HTTP $code.")
        }
        val body = conn.inputStream.use { input ->
            val buf = ByteArray(4096)
            val out = ByteArrayOutputStream()
            var total = 0
            while (true) {
                val n = input.read(buf)
                if (n == -1) break
                total += n
                if (total > MAX_JWKS_BYTES) {
                    throw GoogleIdTokenVerificationException("Google JWKS response exceeded 256 KB limit.")
                }
                out.write(buf, 0, n)
            }
            out.toString(Charsets.UTF_8.name())
        }
        val maxAge = parseCacheControlMaxAgeSeconds(conn.getHeaderField("Cache-Control"))
        HttpsGoogleJwkProvider.JwksFetchResponse(body = body, cacheMaxAgeSeconds = maxAge)
    } finally {
        conn.disconnect()
    }
}

internal fun parseCacheControlMaxAgeSeconds(headerValue: String?): Long? {
    if (headerValue.isNullOrBlank()) return null
    val regex = Regex("""(?:^|,|\s)max-age=(\d+)""", RegexOption.IGNORE_CASE)
    return regex.find(headerValue)?.groupValues?.getOrNull(1)?.toLongOrNull()
}

internal fun parseGoogleJwksJson(rawJson: String): Map<String, RSAPublicKey> {
    val root = oidcJson.parseToJsonElement(rawJson).jsonObject
    val keysArray = root["keys"]?.jsonArray ?: return emptyMap()
    val factory = KeyFactory.getInstance("RSA")
    val out = LinkedHashMap<String, RSAPublicKey>()
    for (entry in keysArray) {
        val obj = runCatching { entry.jsonObject }.getOrNull() ?: continue
        val kty = obj["kty"]?.jsonPrimitive?.contentOrNull
        val use = obj["use"]?.jsonPrimitive?.contentOrNull
        val alg = obj["alg"]?.jsonPrimitive?.contentOrNull
        val kid = obj["kid"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
        val nB64 = obj["n"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
        val eB64 = obj["e"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
        if (kty != "RSA" || kid.isEmpty() || nB64.isEmpty() || eB64.isEmpty()) continue
        if (use != null && use != "sig") continue
        if (alg != null && alg != "RS256") continue
        val pubKey = runCatching {
            val modulus = BigInteger(1, decodeBase64Flexible(nB64))
            val exponent = BigInteger(1, decodeBase64Flexible(eB64))
            factory.generatePublic(RSAPublicKeySpec(modulus, exponent)) as RSAPublicKey
        }.getOrNull() ?: continue
        out[kid] = pubKey
    }
    return out
}

internal data class ParsedJwtHeader(
    val algorithm: String = "",
    val keyId: String = "",
    val type: String = "",
)

internal data class ParsedJwtClaims(
    val subject: String = "",
    val name: String = "",
    val email: String? = null,
    val emailVerified: Boolean? = null,
    val expiresAtEpochMs: Long? = null,
    val issuedAtEpochMs: Long? = null,
    val notBeforeEpochMs: Long? = null,
    val issuer: String? = null,
    val audiences: List<String> = emptyList(),
    val authorizedParty: String? = null,
    val nonce: String? = null,
) {
    val audience: String?
        get() = audiences.firstOrNull()
}

internal fun parseJwtHeaderSafely(idToken: String): ParsedJwtHeader {
    val parts = idToken.split('.')
    if (parts.size != 3 || parts[0].isBlank()) return ParsedJwtHeader()
    return runCatching {
        val headerJson = decodeBase64Flexible(parts[0]).toString(Charsets.UTF_8)
        val obj = oidcJson.parseToJsonElement(headerJson).jsonObject
        ParsedJwtHeader(
            algorithm = obj["alg"]?.jsonPrimitive?.contentOrNull.orEmpty(),
            keyId = obj["kid"]?.jsonPrimitive?.contentOrNull.orEmpty(),
            type = obj["typ"]?.jsonPrimitive?.contentOrNull.orEmpty(),
        )
    }.getOrDefault(ParsedJwtHeader())
}

internal fun parseJwtClaimsSafely(idToken: String): ParsedJwtClaims {
    val parts = idToken.split('.')
    if (parts.size != 3 || parts[1].isBlank()) return ParsedJwtClaims()
    return runCatching {
        val payloadJson = decodeBase64Flexible(parts[1]).toString(Charsets.UTF_8)
        val obj = oidcJson.parseToJsonElement(payloadJson).jsonObject
        val sub = obj["sub"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val name = obj["name"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val email = obj["email"]?.jsonPrimitive?.contentOrNull
        val emailVerified = obj["email_verified"]?.jsonPrimitive?.booleanOrNull
        val expSeconds = obj["exp"]?.jsonPrimitive?.longOrNull
        val iatSeconds = obj["iat"]?.jsonPrimitive?.longOrNull
        val nbfSeconds = obj["nbf"]?.jsonPrimitive?.longOrNull
        val iss = obj["iss"]?.jsonPrimitive?.contentOrNull
        val nonce = obj["nonce"]?.jsonPrimitive?.contentOrNull
        val azp = obj["azp"]?.jsonPrimitive?.contentOrNull
        val audList = when (val audElement = obj["aud"]) {
            is JsonPrimitive -> listOfNotNull(audElement.contentOrNull?.takeIf { it.isNotBlank() })
            is JsonArray -> audElement.mapNotNull { el ->
                (el as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() }
            }
            else -> emptyList()
        }
        ParsedJwtClaims(
            subject = sub,
            name = name,
            email = email,
            emailVerified = emailVerified,
            expiresAtEpochMs = expSeconds?.let { it * 1000L },
            issuedAtEpochMs = iatSeconds?.let { it * 1000L },
            notBeforeEpochMs = nbfSeconds?.let { it * 1000L },
            issuer = iss,
            audiences = audList,
            authorizedParty = azp,
            nonce = nonce,
        )
    }.getOrDefault(ParsedJwtClaims())
}

/**
 * Fail-closed validation for Google OIDC ID token claims:
 * - requires structural 3-part JWS format within bounded size,
 * - requires `sub`, `iss`, `aud` (when `expectedWebClientId` provided), `nonce` (when `expectedNonce` provided), and `exp`,
 * - validates multi-audience `azp` requirement per OpenID Connect Core 1.0,
 * - enforces expiry and `iat` / `nbf` temporal sanity bounds.
 */
internal fun validateGoogleIdTokenClaims(
    idToken: String,
    expectedNonce: String? = null,
    expectedWebClientId: String? = null,
    nowEpochMs: Long = System.currentTimeMillis(),
): Result<ParsedJwtClaims> = runCatching {
    if (idToken.length > MAX_ID_TOKEN_CHARS) {
        throw GoogleIdTokenVerificationException("Google ID token exceeds maximum supported length.")
    }
    val parts = idToken.split('.')
    if (parts.size != 3 || parts.any { it.isBlank() }) {
        throw GoogleIdTokenVerificationException("Malformed Google OIDC ID token structure.")
    }
    val claims = parseJwtClaimsSafely(idToken)
    if (claims.subject.isBlank() || claims.subject.length > 255) {
        throw GoogleIdTokenVerificationException("Google ID token missing valid subject claim.")
    }

    val issuer = claims.issuer?.trim().orEmpty()
    if (issuer !in GOOGLE_TRUSTED_ISSUERS) {
        throw GoogleIdTokenVerificationException("Untrusted or missing Google ID token issuer.")
    }

    val clientId = expectedWebClientId?.trim().orEmpty()
    if (clientId.isNotEmpty()) {
        if (claims.audiences.isEmpty() || clientId !in claims.audiences) {
            throw GoogleIdTokenVerificationException("Google ID token audience missing or mismatch.")
        }
        if (claims.audiences.size > 1 && claims.authorizedParty.isNullOrBlank()) {
            throw GoogleIdTokenVerificationException("Multi-audience Google ID token missing authorized party (azp).")
        }
    }

    if (!expectedNonce.isNullOrBlank()) {
        val tokenNonce = claims.nonce.orEmpty()
        val matches = tokenNonce.isNotEmpty() && MessageDigest.isEqual(
            tokenNonce.toByteArray(Charsets.UTF_8),
            expectedNonce.toByteArray(Charsets.UTF_8),
        )
        if (!matches) {
            throw GoogleIdTokenVerificationException("Google ID token nonce verification failed.")
        }
    }

    val expMs = claims.expiresAtEpochMs
        ?: throw GoogleIdTokenVerificationException("Google ID token missing expiry (exp) claim.")
    if (expMs <= 0L || expMs <= nowEpochMs - CLOCK_SKEW_TOLERANCE_MS) {
        throw GoogleIdTokenVerificationException("Google ID token is expired.")
    }
    val nbfMs = claims.notBeforeEpochMs
    if (nbfMs != null && nbfMs > nowEpochMs + CLOCK_SKEW_TOLERANCE_MS) {
        throw GoogleIdTokenVerificationException("Google ID token is not valid yet (nbf).")
    }
    val iatMs = claims.issuedAtEpochMs
    if (iatMs != null && (iatMs > nowEpochMs + FUTURE_IAT_TOLERANCE_MS || iatMs > expMs)) {
        throw GoogleIdTokenVerificationException("Google ID token has invalid issued-at (iat) timestamp.")
    }

    claims
}

/**
 * Full fail-closed verification of a Google OIDC ID Token combining:
 * 1) JWT header check (`alg == "RS256"`, non-blank `kid`),
 * 2) Cryptographic `SHA256withRSA` signature verification against Google JWKS (`forceRefresh` on key rotation),
 * 3) Strict OIDC claim validation (`iss`, `aud`/`azp`, constant-time `nonce`, `exp`, `iat`/`nbf`, `sub`).
 */
internal suspend fun verifyGoogleIdToken(
    idToken: String,
    expectedNonce: String,
    expectedWebClientId: String,
    jwkProvider: GoogleJwkProvider,
    nowEpochMs: Long = System.currentTimeMillis(),
): Result<ParsedJwtClaims> = runCatching {
    val parts = idToken.split('.')
    if (parts.size != 3 || parts.any { it.isBlank() }) {
        throw GoogleIdTokenVerificationException("Malformed Google OIDC ID token structure.")
    }
    val header = parseJwtHeaderSafely(idToken)
    if (header.algorithm != "RS256") {
        throw GoogleIdTokenVerificationException("Unsupported or insecure Google ID token algorithm: ${header.algorithm.ifBlank { "missing" }}.")
    }
    if (header.keyId.isBlank()) {
        throw GoogleIdTokenVerificationException("Google ID token header missing key identifier (kid).")
    }

    val publicKey = jwkProvider.getPublicKey(header.keyId, forceRefresh = false)
        ?: jwkProvider.getPublicKey(header.keyId, forceRefresh = true)
        ?: throw GoogleIdTokenVerificationException("No matching Google JWKS public key available for kid=${header.keyId}.")

    val signedBytes = "${parts[0]}.${parts[1]}".toByteArray(Charsets.US_ASCII)
    val signatureBytes = runCatching { decodeBase64Flexible(parts[2]) }.getOrElse { err ->
        throw GoogleIdTokenVerificationException("Malformed Google ID token signature encoding.", err)
    }
    val signatureValid = runCatching {
        val sig = Signature.getInstance("SHA256withRSA")
        sig.initVerify(publicKey)
        sig.update(signedBytes)
        sig.verify(signatureBytes)
    }.getOrDefault(false)
    if (!signatureValid) {
        throw GoogleIdTokenVerificationException("Google ID token cryptographic RS256 signature verification failed.")
    }

    validateGoogleIdTokenClaims(
        idToken = idToken,
        expectedNonce = expectedNonce,
        expectedWebClientId = expectedWebClientId,
        nowEpochMs = nowEpochMs,
    ).getOrThrow()
}
