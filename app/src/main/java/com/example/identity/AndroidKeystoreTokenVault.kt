package com.example.identity

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private const val ANDROID_KEYSTORE_PROVIDER = "AndroidKeyStore"
private const val AES_GCM_TRANSFORMATION = "AES/GCM/NoPadding"
private const val GCM_TAG_BITS = 128
private const val KEY_SECRET_PREFIX = "sec_"
private const val KEY_META_PREFIX = "meta_"

private val vaultJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

@Serializable
private data class EncryptedVaultBlob(
    val ivBase64: String,
    val cipherBase64: String,
)

/**
 * Abstraction for symmetric AEAD encryption backing [PersistentVaultStorage],
 * allowing Android Keystore on-device and pure-JVM verification in unit tests.
 */
interface VaultCipherEngine {
    fun encrypt(plaintextUtf8: ByteArray): EncryptedPayload
    fun decrypt(iv: ByteArray, ciphertext: ByteArray): ByteArray
}

data class EncryptedPayload(
    val iv: ByteArray,
    val ciphertext: ByteArray,
)

class AndroidKeystoreCipherEngine(
    private val keystoreAlias: String = CUYA_KEYSTORE_ALIAS,
) : VaultCipherEngine {

    private fun getOrCreateKey(): SecretKey {
        val ks = KeyStore.getInstance(ANDROID_KEYSTORE_PROVIDER).apply { load(null) }
        val existing = ks.getKey(keystoreAlias, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE_PROVIDER)
        val spec = KeyGenParameterSpec.Builder(
            keystoreAlias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setRandomizedEncryptionRequired(true)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    override fun encrypt(plaintextUtf8: ByteArray): EncryptedPayload {
        val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val encrypted = cipher.doFinal(plaintextUtf8)
        return EncryptedPayload(iv = cipher.iv, ciphertext = encrypted)
    }

    override fun decrypt(iv: ByteArray, ciphertext: ByteArray): ByteArray {
        val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(GCM_TAG_BITS, iv))
        return cipher.doFinal(ciphertext)
    }
}

interface KeyValueVaultStore {
    fun putString(key: String, value: String)
    fun getString(key: String): String?
    fun remove(key: String)
    fun allKeys(): Set<String>
    fun clear()
}

class SharedPreferencesVaultStore(
    private val prefs: SharedPreferences,
) : KeyValueVaultStore {
    override fun putString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    override fun getString(key: String): String? = prefs.getString(key, null)

    override fun remove(key: String) {
        prefs.edit().remove(key).apply()
    }

    override fun allKeys(): Set<String> = prefs.all.keys.toSet()

    override fun clear() {
        prefs.edit().clear().apply()
    }
}

/**
 * Hardware/Keystore-backed [SecureTokenVault] storing encrypted credentials inside
 * `cuya_daily_oauth_vault_v1.xml`, excluded from Android Auto Backup & Device Transfer.
 */
class AndroidKeystoreTokenVault(
    private val storage: KeyValueVaultStore,
    private val cipherEngine: VaultCipherEngine,
    override val keystoreAlias: String = CUYA_KEYSTORE_ALIAS,
) : SecureTokenVault {

    constructor(
        context: Context,
        keystoreAlias: String = CUYA_KEYSTORE_ALIAS,
    ) : this(
        storage = SharedPreferencesVaultStore(
            context.applicationContext.getSharedPreferences(keystoreAlias, Context.MODE_PRIVATE),
        ),
        cipherEngine = AndroidKeystoreCipherEngine(keystoreAlias),
        keystoreAlias = keystoreAlias,
    )

    private val mutex = Mutex()

    override suspend fun saveToken(
        providerId: String,
        secretToken: String,
        metadata: StoredTokenMetadata,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        mutex.withLock {
            runCatching {
                val safeId = normalizeProviderKey(providerId)
                require(secretToken.isNotBlank()) { "secretToken must not be blank" }
                val encrypted = cipherEngine.encrypt(secretToken.toByteArray(Charsets.UTF_8))
                val blob = EncryptedVaultBlob(
                    ivBase64 = encodeBase64Standard(encrypted.iv),
                    cipherBase64 = encodeBase64Standard(encrypted.ciphertext),
                )
                val sanitizedMeta = metadata.copy(providerId = safeId, revoked = false)
                storage.putString("$KEY_SECRET_PREFIX$safeId", vaultJson.encodeToString(blob))
                storage.putString("$KEY_META_PREFIX$safeId", vaultJson.encodeToString(sanitizedMeta))
            }
        }
    }

    override suspend fun getMetadata(providerId: String): StoredTokenMetadata? = withContext(Dispatchers.IO) {
        mutex.withLock {
            val safeId = runCatching { normalizeProviderKey(providerId) }.getOrNull() ?: return@withLock null
            val raw = storage.getString("$KEY_META_PREFIX$safeId") ?: return@withLock null
            runCatching { vaultJson.decodeFromString<StoredTokenMetadata>(raw) }.getOrNull()
        }
    }

    override suspend fun readSecretToken(providerId: String, nowEpochMs: Long): String? = withContext(Dispatchers.IO) {
        mutex.withLock {
            val safeId = runCatching { normalizeProviderKey(providerId) }.getOrNull() ?: return@withLock null
            val metaRaw = storage.getString("$KEY_META_PREFIX$safeId") ?: return@withLock null
            val meta = runCatching { vaultJson.decodeFromString<StoredTokenMetadata>(metaRaw) }.getOrNull()
                ?: return@withLock null
            if (!meta.isUsableAt(nowEpochMs)) {
                return@withLock null
            }
            val blobRaw = storage.getString("$KEY_SECRET_PREFIX$safeId") ?: return@withLock null
            runCatching {
                val blob = vaultJson.decodeFromString<EncryptedVaultBlob>(blobRaw)
                val iv = decodeBase64Flexible(blob.ivBase64)
                val cipherBytes = decodeBase64Flexible(blob.cipherBase64)
                val plain = cipherEngine.decrypt(iv, cipherBytes).toString(Charsets.UTF_8)
                plain.takeIf { it.isNotBlank() }
            }.getOrNull()
        }
    }

    override suspend fun revoke(providerId: String, nowEpochMs: Long): Result<Unit> = withContext(Dispatchers.IO) {
        mutex.withLock {
            runCatching {
                val safeId = normalizeProviderKey(providerId)
                storage.remove("$KEY_SECRET_PREFIX$safeId")
                val metaRaw = storage.getString("$KEY_META_PREFIX$safeId")
                if (metaRaw != null) {
                    val existing = runCatching { vaultJson.decodeFromString<StoredTokenMetadata>(metaRaw) }.getOrNull()
                    if (existing != null) {
                        val updated = existing.copy(revoked = true, expiresAtEpochMs = nowEpochMs)
                        storage.putString("$KEY_META_PREFIX$safeId", vaultJson.encodeToString(updated))
                    } else {
                        storage.remove("$KEY_META_PREFIX$safeId")
                    }
                }
            }
        }
    }

    override suspend fun clearAll(): Result<Unit> = withContext(Dispatchers.IO) {
        mutex.withLock {
            runCatching {
                storage.clear()
            }
        }
    }

    private fun normalizeProviderKey(raw: String): String {
        val clean = raw.trim()
        require(clean.isNotEmpty() && clean.length <= 64) { "Invalid providerId" }
        require(clean.all { it.isLetterOrDigit() || it == '_' || it == '-' || it == '.' }) {
            "Unsafe characters in providerId"
        }
        return clean
    }
}

private const val B64_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"

internal fun encodeBase64Standard(bytes: ByteArray): String {
    if (bytes.isEmpty()) return ""
    val out = StringBuilder(((bytes.size + 2) / 3) * 4)
    var i = 0
    while (i < bytes.size) {
        val b0 = bytes[i].toInt() and 0xFF
        val hasB1 = i + 1 < bytes.size
        val hasB2 = i + 2 < bytes.size
        val b1 = if (hasB1) bytes[i + 1].toInt() and 0xFF else 0
        val b2 = if (hasB2) bytes[i + 2].toInt() and 0xFF else 0
        out.append(B64_ALPHABET[b0 ushr 2])
        out.append(B64_ALPHABET[((b0 and 0x03) shl 4) or (b1 ushr 4)])
        out.append(if (hasB1) B64_ALPHABET[((b1 and 0x0F) shl 2) or (b2 ushr 6)] else '=')
        out.append(if (hasB2) B64_ALPHABET[b2 and 0x3F] else '=')
        i += 3
    }
    return out.toString()
}

internal fun encodeBase64UrlNoPad(bytes: ByteArray): String =
    encodeBase64Standard(bytes)
        .replace('+', '-')
        .replace('/', '_')
        .trimEnd('=')

internal fun decodeBase64Flexible(raw: String): ByteArray {
    val normalized = raw.filterNot { it.isWhitespace() }
        .replace('-', '+')
        .replace('_', '/')
    require(normalized.isNotEmpty()) { "Empty Base64 payload" }
    val padded = when (normalized.length % 4) {
        0 -> normalized
        2 -> "$normalized=="
        3 -> "$normalized="
        else -> throw IllegalArgumentException("Invalid Base64 length")
    }
    val out = ByteArrayOutputStream((padded.length / 4) * 3)
    var i = 0
    while (i < padded.length) {
        val c0 = b64Index(padded[i])
        val c1 = b64Index(padded[i + 1])
        val p2 = padded[i + 2]
        val p3 = padded[i + 3]
        require(c0 >= 0 && c1 >= 0) { "Invalid Base64 char" }
        if (p2 == '=') {
            require(i + 4 == padded.length && p3 == '=') { "Invalid Base64 padding" }
            out.write((c0 shl 2) or (c1 shr 4))
        } else {
            val c2 = b64Index(p2)
            require(c2 >= 0) { "Invalid Base64 char" }
            if (p3 == '=') {
                require(i + 4 == padded.length) { "Invalid Base64 padding" }
                out.write((c0 shl 2) or (c1 shr 4))
                out.write(((c1 and 0x0F) shl 4) or (c2 shr 2))
            } else {
                val c3 = b64Index(p3)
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

private fun b64Index(ch: Char): Int = when (ch) {
    in 'A'..'Z' -> ch - 'A'
    in 'a'..'z' -> ch - 'a' + 26
    in '0'..'9' -> ch - '0' + 52
    '+' -> 62
    '/' -> 63
    else -> -1
}
