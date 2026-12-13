package com.example.intelligence

import com.example.core.contracts.EpistemicStatus
import com.example.core.contracts.isValidSafeHttpsUrl
import com.example.identity.SecureTokenVault
import com.example.model.AppLanguage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.URL

const val DEFAULT_GEMINI_MODEL = "gemini-2.5-flash"
const val DEFAULT_EXTERNAL_MODEL = "gpt-4o-mini"
const val GEMINI_PROVIDER_ID = "gemini_official"
const val EXTERNAL_PROVIDER_ID = "external_official_provider"

private const val MAX_AI_RESPONSE_BYTES = 512 * 1024
private const val PROMPT_CHAR_BUDGET = 6_400

private val aiJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
}

data class ProviderCredentialSnapshot(
    val token: String,
    val authMethod: ProviderAuthMethod,
    val customEndpointUrl: String? = null,
    val modelId: String? = null,
)

interface ProviderCredentialResolver {
    suspend fun resolve(providerId: String, nowEpochMs: Long = System.currentTimeMillis()): ProviderCredentialSnapshot?
    suspend fun hasUsableCredential(providerId: String, nowEpochMs: Long = System.currentTimeMillis()): Boolean =
        resolve(providerId, nowEpochMs) != null
}

class VaultBackedProviderCredentialResolver(
    private val tokenVault: SecureTokenVault,
    private val externalEndpointSupplier: () -> String = { "" },
    private val externalModelSupplier: () -> String = { "" },
) : ProviderCredentialResolver {

    override suspend fun resolve(
        providerId: String,
        nowEpochMs: Long,
    ): ProviderCredentialSnapshot? {
        val secret = tokenVault.readSecretToken(providerId, nowEpochMs)?.trim()
        if (secret.isNullOrEmpty()) return null
        val meta = tokenVault.getMetadata(providerId)
        val authMethod = when (meta?.authMethodLabel) {
            ProviderAuthMethod.SERVER_MEDIATED_TOKEN.name -> ProviderAuthMethod.SERVER_MEDIATED_TOKEN
            ProviderAuthMethod.OFFICIAL_OAUTH_GRANT.name -> ProviderAuthMethod.OFFICIAL_OAUTH_GRANT
            else -> ProviderAuthMethod.OFFICIAL_USER_API_KEY
        }
        val endpoint = if (providerId == EXTERNAL_PROVIDER_ID) {
            externalEndpointSupplier().trim().takeIf { it.isNotEmpty() }
        } else {
            null
        }
        val model = if (providerId == EXTERNAL_PROVIDER_ID) {
            externalModelSupplier().trim().takeIf { it.isNotEmpty() }
        } else {
            null
        }
        return ProviderCredentialSnapshot(
            token = secret,
            authMethod = authMethod,
            customEndpointUrl = endpoint,
            modelId = model,
        )
    }
}

data class AiHttpResult(
    val statusCode: Int,
    val body: String,
    val retryAfterSeconds: Long? = null,
)

interface AiHttpTransport {
    suspend fun postJson(
        url: String,
        headers: Map<String, String>,
        jsonBody: String,
    ): Result<AiHttpResult>
}

class HttpsAiHttpTransport(
    private val connectTimeoutMs: Int = 10_000,
    private val readTimeoutMs: Int = 20_000,
    private val maxResponseBytes: Int = MAX_AI_RESPONSE_BYTES,
    private val hostAddressResolver: (String) -> List<InetAddress> = { host ->
        InetAddress.getAllByName(host).toList()
    },
) : AiHttpTransport {

    override suspend fun postJson(
        url: String,
        headers: Map<String, String>,
        jsonBody: String,
    ): Result<AiHttpResult> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanUrl = url.trim()
            require(isValidSafeHttpsUrl(cleanUrl)) {
                "Only public HTTPS endpoints are permitted for AI calls."
            }
            val host = java.net.URI(cleanUrl).host?.trim()?.lowercase()?.trimEnd('.')
                ?: error("Missing host for AI provider URL.")
            val addresses = hostAddressResolver(host)
            require(addresses.isNotEmpty()) { "Unable to resolve AI host: $host" }
            addresses.forEach { addr ->
                require(!isPrivateOrLocalIp(addr)) {
                    "Non-public resolved IP rejected for SSRF protection ($host)."
                }
            }

            val conn = (URL(cleanUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = connectTimeoutMs
                readTimeout = readTimeoutMs
                instanceFollowRedirects = false
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "CUYA-DAILY-Android/1.8")
                headers.forEach { (k, v) -> setRequestProperty(k, v) }
            }
            try {
                conn.outputStream.use { out ->
                    out.write(jsonBody.toByteArray(Charsets.UTF_8))
                }
                val status = conn.responseCode
                val retryAfter = conn.getHeaderField("Retry-After")?.trim()?.toLongOrNull()?.coerceIn(1L, 3600L)
                val stream = if (status in 200..299) conn.inputStream else conn.errorStream
                val body = if (stream != null) {
                    val limit = if (status in 200..299) maxResponseBytes else 8192
                    readBoundedUtf8(stream, limit)
                } else {
                    ""
                }
                AiHttpResult(statusCode = status, body = body, retryAfterSeconds = retryAfter)
            } finally {
                conn.disconnect()
            }
        }
    }

    private fun readBoundedUtf8(stream: InputStream, maxBytes: Int): String {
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
                    throw IllegalStateException("AI HTTP payload exceeded maxBytes=$maxBytes.")
                }
                out.write(buf, 0, read)
            }
        }
        return out.toString(Charsets.UTF_8.name())
    }
}

private fun isPrivateOrLocalIp(addr: InetAddress): Boolean {
    if (addr.isAnyLocalAddress ||
        addr.isLoopbackAddress ||
        addr.isLinkLocalAddress ||
        addr.isSiteLocalAddress ||
        addr.isMulticastAddress
    ) {
        return true
    }
    val b = addr.address
    if (b.size == 4) {
        val a0 = b[0].toInt() and 0xFF
        val a1 = b[1].toInt() and 0xFF
        if (a0 == 0 || a0 == 10 || a0 == 127 || a0 >= 224) return true
        if (a0 == 169 && a1 == 254) return true
        if (a0 == 172 && a1 in 16..31) return true
        if (a0 == 192 && a1 == 168) return true
        if (a0 == 100 && a1 in 64..127) return true
    } else if (b.size == 16) {
        val f = b[0].toInt() and 0xFF
        val s = b[1].toInt() and 0xFF
        if ((f and 0xFE) == 0xFC) return true
        if (f == 0xFE && (s and 0xC0) == 0x80) return true
    }
    return false
}

class RateLimitCooldownException(
    val retryAfterSeconds: Long,
    message: String,
) : IllegalStateException(message)

@Serializable
internal data class StructuredAiPayload(
    val headline: String = "",
    val answerText: String = "",
    val recommendedNextAction: String = "",
    val uncertaintyReason: String = "",
    val limitations: String = "",
)

internal fun buildMinimizedPromptPayload(
    request: ReasoningRequest,
): Pair<String, ContextMinimizationReport> {
    val ctx = request.profileContext.sanitized()
    val includeNotes = request.allowPersonalNotesSummary &&
        ctx.approvedPersonalNotesIncluded &&
        ctx.redactedSummaryNote.isNotBlank()

    val included = mutableListOf(
        "taskKind",
        "language",
        "query",
    )
    if (ctx.focusDomainIds.isNotEmpty()) included += "focusDomainIds"
    if (ctx.completedTopicIds.isNotEmpty()) included += "completedTopicCount"
    if (ctx.weakTopicIds.isNotEmpty()) included += "weakTopicIds"
    if (ctx.activeSkillIds.isNotEmpty()) included += "activeSkillIds"
    if (request.knowledgeContext.isNotEmpty()) included += "verifiedReferenceTitles(${request.knowledgeContext.size})"
    if (includeNotes) included += "redactedSummaryNote"

    val excluded = mutableListOf(
        "rawOAuthTokens",
        "accountEmailAndSubjectId",
        "deviceIdentifiers",
    )
    if (!includeNotes) {
        excluded += "personalReflectionsAndVaultNotes"
    }

    val langInstruction = if (request.language == AppLanguage.ID) {
        "Respond concisely in Indonesian (Bahasa Indonesia)."
    } else {
        "Respond concisely in English."
    }

    val rawPrompt = buildString {
        appendLine("You are an educational thinking partner inside CUYA DAILY. Never claim medical, legal, or investment authority. Return valid JSON ONLY with keys: headline, answerText, recommendedNextAction, uncertaintyReason, limitations.")
        appendLine(langInstruction)
        appendLine("Task: ${request.taskKind.name}")
        appendLine("Query: ${request.query.trim().take(500)}")
        appendLine("FocusDomains: ${ctx.focusDomainIds.joinToString(", ").ifBlank { "general" }}")
        appendLine("DailyGoalMinutes: ${ctx.dailyGoalMinutes}; CompletedTopicsCount: ${ctx.completedTopicIds.size}")
        if (ctx.weakTopicIds.isNotEmpty()) {
            appendLine("WeakTopics: ${ctx.weakTopicIds.take(5).joinToString(", ")}")
        }
        if (ctx.activeSkillIds.isNotEmpty()) {
            appendLine("ActiveSkills: ${ctx.activeSkillIds.take(6).joinToString(", ")}")
        }
        if (request.knowledgeContext.isNotEmpty()) {
            appendLine(
                "GroundedSources: " + request.knowledgeContext.take(4).joinToString(" | ") {
                    "${it.title} (${it.sourceName}, ${it.license})"
                },
            )
        }
        if (includeNotes) {
            appendLine("UserApprovedNoteSummary: ${ctx.redactedSummaryNote.take(280)}")
        }
    }

    val truncated = rawPrompt.length > PROMPT_CHAR_BUDGET
    val bounded = rawPrompt.take(PROMPT_CHAR_BUDGET)
    val estimatedTokens = ((bounded.length + 3) / 4).coerceAtLeast(1)
    val report = ContextMinimizationReport(
        includedFields = included,
        excludedFields = excluded,
        approvedNotesIncluded = includeNotes,
        estimatedPromptTokens = estimatedTokens,
        tokenBudgetLimit = 2048,
        truncated = truncated,
    )
    return bounded to report
}

internal fun parseStructuredAiJsonText(rawModelText: String): Result<StructuredAiPayload> = runCatching {
    val cleaned = rawModelText
        .trim()
        .removePrefix("```json")
        .removePrefix("```")
        .removeSuffix("```")
        .trim()
    require(cleaned.isNotEmpty()) { "Empty AI model text." }
    val parsed = aiJson.decodeFromString<StructuredAiPayload>(cleaned)
    require(parsed.headline.isNotBlank() && parsed.answerText.isNotBlank()) {
        "AI output missing required headline or answerText."
    }
    parsed
}

/**
 * Official Google Gemini Developer API adapter (`generativelanguage.googleapis.com`).
 * Requires a separate explicit credential sealed inside [SecureTokenVault];
 * consumer Google Identity sign-in alone never activates this provider.
 */
class GeminiOfficialApiProvider(
    private val credentialResolver: ProviderCredentialResolver,
    private val transport: AiHttpTransport = HttpsAiHttpTransport(),
    private val clockEpochMs: () -> Long = { System.currentTimeMillis() },
    private val baseUrl: String = "https://generativelanguage.googleapis.com/v1beta/models",
) : CuyaIntelligenceProvider {

    override val descriptor: AiProviderDescriptor = IntelligenceProviderCatalog.GEMINI_OFFICIAL_SLOT

    @Volatile
    private var cooldownUntilEpochMs: Long = 0L

    override fun supports(taskKind: IntelligenceTaskKind): Boolean = true

    override suspend fun evaluateAvailability(nowEpochMs: Long): ProviderAvailabilityState {
        return if (credentialResolver.hasUsableCredential(GEMINI_PROVIDER_ID, nowEpochMs)) {
            ProviderAvailabilityState.READY
        } else {
            ProviderAvailabilityState.REQUIRES_SEPARATE_AUTHORIZATION
        }
    }

    override suspend fun reason(request: ReasoningRequest): Result<ReasoningResponse> = runCatching {
        val now = clockEpochMs()
        if (now < cooldownUntilEpochMs) {
            val remainingSec = ((cooldownUntilEpochMs - now) / 1000L).coerceAtLeast(1L)
            throw RateLimitCooldownException(remainingSec, "Gemini rate-limit cooldown active (${remainingSec}s remaining).")
        }

        val cred = credentialResolver.resolve(GEMINI_PROVIDER_ID, now)
            ?: throw IllegalStateException("Gemini API authorization is not stored in the device Keystore vault.")

        val modelId = (request.requestedModelId ?: cred.modelId ?: DEFAULT_GEMINI_MODEL)
            .trim()
            .ifBlank { DEFAULT_GEMINI_MODEL }
            .take(64)
        require(modelId.all { it.isLetterOrDigit() || it == '-' || it == '.' || it == '_' }) {
            "Unsafe model identifier rejected."
        }

        val (promptText, minimizationReport) = buildMinimizedPromptPayload(request)
        val endpoint = "${baseUrl.trimEnd('/')}/$modelId:generateContent"
        val headers = when (cred.authMethod) {
            ProviderAuthMethod.OFFICIAL_OAUTH_GRANT,
            ProviderAuthMethod.SERVER_MEDIATED_TOKEN,
            -> mapOf("Authorization" to "Bearer ${cred.token}")
            else -> mapOf("x-goog-api-key" to cred.token)
        }

        val bodyJson = buildJsonObject {
            put(
                "contents",
                buildJsonArray {
                    add(
                        buildJsonObject {
                            put(
                                "parts",
                                buildJsonArray {
                                    add(buildJsonObject { put("text", promptText) })
                                },
                            )
                        },
                    )
                },
            )
            put(
                "generationConfig",
                buildJsonObject {
                    put("temperature", 0.3)
                    put("maxOutputTokens", 768)
                    put("responseMimeType", "application/json")
                },
            )
        }.toString()

        val httpResult = executeWithRetry(endpoint, headers, bodyJson)
        if (httpResult.statusCode == 429) {
            val waitSec = httpResult.retryAfterSeconds ?: 60L
            cooldownUntilEpochMs = clockEpochMs() + (waitSec * 1000L)
            throw RateLimitCooldownException(waitSec, "HTTP 429 rate limited by Gemini API; cooldown ${waitSec}s.")
        }
        when (httpResult.statusCode) {
            400 -> error("Gemini API rejected request format (HTTP 400). Check selected model ID.")
            401 -> error("Gemini API authentication failed (HTTP 401): renew or verify API key.")
            403 -> error("Gemini API access forbidden (HTTP 403): check key permissions or billing/quota status.")
        }
        require(httpResult.statusCode in 200..299) {
            "Gemini API returned HTTP ${httpResult.statusCode}."
        }

        val modelText = extractGeminiCandidateText(httpResult.body).getOrThrow()
        val structured = parseStructuredAiJsonText(modelText).getOrThrow()
        val isId = request.language == AppLanguage.ID

        ReasoningResponse(
            requestId = request.requestId,
            providerId = GEMINI_PROVIDER_ID,
            providerKind = IntelligenceProviderKind.GEMINI_API,
            isGenerativeAi = true,
            headline = structured.headline.trim().take(160),
            answerText = structured.answerText.trim().take(2400),
            epistemicStatus = EpistemicStatus.AI_SYNTHESIS,
            uncertainty = UncertaintyLevel.HIGH_UNCERTAINTY_EXPLORATORY,
            uncertaintyReason = structured.uncertaintyReason.trim().ifBlank {
                if (isId) "Sintesis AI generatif (Gemini); dapat mengandung ketidakakuratan dan wajib diverifikasi." else "Generative AI synthesis (Gemini); verify claims against primary evidence."
            },
            evidenceUsed = request.knowledgeContext,
            recommendedNextAction = structured.recommendedNextAction.trim().take(280).ifBlank { null },
            limitations = structured.limitations.trim().ifBlank {
                if (isId) "Bukan nasihat medis, hukum, atau keuangan. Dihasilkan via API Gemini dengan konteks minim." else "Educational synthesis only, not medical/legal/financial advice. Generated via Gemini API with minimized context."
            },
            fallbackTriggered = false,
            minimizationReport = minimizationReport,
            modelIdUsed = modelId,
        )
    }

    private suspend fun executeWithRetry(
        url: String,
        headers: Map<String, String>,
        jsonBody: String,
    ): AiHttpResult {
        var lastError: Throwable? = null
        repeat(2) { attempt ->
            val res = transport.postJson(url, headers, jsonBody)
            if (res.isSuccess) {
                val value = res.getOrThrow()
                if (value.statusCode == 503 && attempt == 0) {
                    delay(250L)
                } else {
                    return value
                }
            } else {
                val err = res.exceptionOrNull()!!
                if (err is CancellationException) throw err
                if (err !is IOException || attempt == 1) throw err
                lastError = err
                delay(250L)
            }
        }
        throw lastError ?: IOException("Gemini request failed")
    }

    internal fun extractGeminiCandidateText(rawResponseJson: String): Result<String> = runCatching {
        val root = aiJson.parseToJsonElement(rawResponseJson).jsonObject
        val candidates = root["candidates"] as? JsonArray ?: error("Missing candidates in Gemini response.")
        val firstCandidate = candidates.firstOrNull()?.jsonObject ?: error("Empty Gemini candidates list.")
        val parts = firstCandidate["content"]?.jsonObject?.get("parts")?.jsonArray
            ?: error("Missing content parts in Gemini response.")
        val combined = parts.mapNotNull { el ->
            el.jsonObject["text"]?.jsonPrimitive?.contentOrNull
        }.joinToString("\n").trim()
        require(combined.isNotEmpty()) { "Empty text in Gemini candidate." }
        combined
    }
}

/**
 * Provider-agnostic HTTPS OpenAI-compatible chat/completions adapter
 * for official user/server-mediated API endpoints.
 */
class ExternalOpenAiCompatibleProvider(
    private val credentialResolver: ProviderCredentialResolver,
    private val transport: AiHttpTransport = HttpsAiHttpTransport(),
    private val clockEpochMs: () -> Long = { System.currentTimeMillis() },
) : CuyaIntelligenceProvider {

    override val descriptor: AiProviderDescriptor = IntelligenceProviderCatalog.EXTERNAL_PROVIDER_SLOT

    @Volatile
    private var cooldownUntilEpochMs: Long = 0L

    override fun supports(taskKind: IntelligenceTaskKind): Boolean = true

    override suspend fun evaluateAvailability(nowEpochMs: Long): ProviderAvailabilityState {
        val cred = credentialResolver.resolve(EXTERNAL_PROVIDER_ID, nowEpochMs)
            ?: return ProviderAvailabilityState.REQUIRES_SEPARATE_AUTHORIZATION
        val endpoint = cred.customEndpointUrl?.trim().orEmpty()
        if (endpoint.isEmpty() || !isValidSafeHttpsUrl(endpoint)) {
            return ProviderAvailabilityState.NOT_CONFIGURED
        }
        return ProviderAvailabilityState.READY
    }

    override suspend fun reason(request: ReasoningRequest): Result<ReasoningResponse> = runCatching {
        val now = clockEpochMs()
        if (now < cooldownUntilEpochMs) {
            val remainingSec = ((cooldownUntilEpochMs - now) / 1000L).coerceAtLeast(1L)
            throw RateLimitCooldownException(remainingSec, "External provider cooldown active (${remainingSec}s remaining).")
        }

        val cred = credentialResolver.resolve(EXTERNAL_PROVIDER_ID, now)
            ?: throw IllegalStateException("External provider credential is not stored in Keystore vault.")
        val endpoint = cred.customEndpointUrl?.trim().orEmpty()
        require(isValidSafeHttpsUrl(endpoint)) {
            "External AI endpoint URL is missing or not a valid public HTTPS URL."
        }

        val modelId = (request.requestedModelId ?: cred.modelId ?: DEFAULT_EXTERNAL_MODEL)
            .trim()
            .ifBlank { DEFAULT_EXTERNAL_MODEL }
            .take(80)

        val (promptText, minimizationReport) = buildMinimizedPromptPayload(request)
        val headers = mapOf("Authorization" to "Bearer ${cred.token}")
        val bodyJson = buildJsonObject {
            put("model", modelId)
            put("temperature", 0.3)
            put("max_tokens", 768)
            put("response_format", buildJsonObject { put("type", "json_object") })
            put(
                "messages",
                buildJsonArray {
                    add(
                        buildJsonObject {
                            put("role", "user")
                            put("content", promptText)
                        },
                    )
                },
            )
        }.toString()

        val httpResult = executeWithRetry(endpoint, headers, bodyJson)
        if (httpResult.statusCode == 429) {
            val waitSec = httpResult.retryAfterSeconds ?: 60L
            cooldownUntilEpochMs = clockEpochMs() + (waitSec * 1000L)
            throw RateLimitCooldownException(waitSec, "HTTP 429 rate limited by external provider; cooldown ${waitSec}s.")
        }
        when (httpResult.statusCode) {
            400 -> error("External provider rejected payload format (HTTP 400). Check endpoint/model ID.")
            401 -> error("External provider authentication failed (HTTP 401): renew or verify bearer token.")
            403 -> error("External provider access forbidden (HTTP 403): check token scope or billing status.")
        }
        require(httpResult.statusCode in 200..299) {
            "External provider returned HTTP ${httpResult.statusCode}."
        }

        val rawText = extractChatCompletionText(httpResult.body).getOrThrow()
        val structured = parseStructuredAiJsonText(rawText).getOrThrow()
        val isId = request.language == AppLanguage.ID

        ReasoningResponse(
            requestId = request.requestId,
            providerId = EXTERNAL_PROVIDER_ID,
            providerKind = IntelligenceProviderKind.EXTERNAL_OFFICIAL_PROVIDER,
            isGenerativeAi = true,
            headline = structured.headline.trim().take(160),
            answerText = structured.answerText.trim().take(2400),
            epistemicStatus = EpistemicStatus.AI_SYNTHESIS,
            uncertainty = UncertaintyLevel.HIGH_UNCERTAINTY_EXPLORATORY,
            uncertaintyReason = structured.uncertaintyReason.trim().ifBlank {
                if (isId) "Sintesis AI eksternal; hasil bersifat probabilistik dan perlu verifikasi mandiri." else "External generative AI synthesis; verify claims independently."
            },
            evidenceUsed = request.knowledgeContext,
            recommendedNextAction = structured.recommendedNextAction.trim().take(280).ifBlank { null },
            limitations = structured.limitations.trim().ifBlank {
                if (isId) "Bukan nasihat profesional (medis/hukum/keuangan). Menggunakan konteks minim opt-in." else "Not medical/legal/financial advice. Sent minimized opt-in context only."
            },
            fallbackTriggered = false,
            minimizationReport = minimizationReport,
            modelIdUsed = modelId,
        )
    }

    private suspend fun executeWithRetry(
        url: String,
        headers: Map<String, String>,
        jsonBody: String,
    ): AiHttpResult {
        var lastError: Throwable? = null
        repeat(2) { attempt ->
            val res = transport.postJson(url, headers, jsonBody)
            if (res.isSuccess) {
                val value = res.getOrThrow()
                if (value.statusCode == 503 && attempt == 0) {
                    delay(250L)
                } else {
                    return value
                }
            } else {
                val err = res.exceptionOrNull()!!
                if (err is CancellationException) throw err
                if (err !is IOException || attempt == 1) throw err
                lastError = err
                delay(250L)
            }
        }
        throw lastError ?: IOException("External provider request failed")
    }

    internal fun extractChatCompletionText(rawResponseJson: String): Result<String> = runCatching {
        val root = aiJson.parseToJsonElement(rawResponseJson).jsonObject
        val choices = root["choices"] as? JsonArray ?: error("Missing choices in OpenAI-compatible response.")
        val first = choices.firstOrNull()?.jsonObject ?: error("Empty choices array.")
        val msg = first["message"]?.jsonObject ?: error("Missing message object in choice.")
        val contentEl = msg["content"] ?: error("Missing content field.")
        val text = when (contentEl) {
            is JsonPrimitive -> contentEl.contentOrNull.orEmpty()
            is JsonArray -> contentEl.mapNotNull { item ->
                (item as? JsonObject)?.get("text")?.jsonPrimitive?.contentOrNull
            }.joinToString("\n")
            else -> ""
        }.trim()
        require(text.isNotEmpty()) { "Empty content in external AI completion." }
        text
    }
}
