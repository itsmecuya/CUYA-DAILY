package com.example.knowledge

import android.content.Context
import com.example.core.contracts.isValidSafeHttpsUrl
import com.example.model.AppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

enum class OpenKnowledgeSource(val label: String, val licenseNote: String) {
    WIKIPEDIA("Wikipedia", "CC BY-SA 4.0"),
    OPEN_LIBRARY("Open Library", "Metadata only • check book rights"),
    OPENALEX("OpenAlex", "CC0 scholarly metadata"),
}

@Serializable
data class OpenKnowledgeResult(
    val id: String,
    val source: String,
    val title: String,
    val summary: String,
    val attribution: String,
    val license: String,
    val originalUrl: String,
    val year: Int? = null,
    val cachedOffline: Boolean = false,
)

@Serializable
private data class CachedOpenKnowledgeEnvelope(
    val savedAtEpochMs: Long,
    val items: List<OpenKnowledgeResult>,
)

class OpenKnowledgeUnavailableException(message: String) : IllegalStateException(message)

private val okJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
}

private const val MAX_OPEN_KNOWLEDGE_RESPONSE_BYTES = 512 * 1024
private const val CACHE_TTL_MS = 14L * 24 * 60 * 60 * 1000L
private const val MAX_CACHE_FILES = 40
private val HTML_TAG_REGEX = Regex("<[^>]*>")
private val WHITESPACE_REGEX = Regex("\\s+")

internal fun encodeOpenKnowledgeQuery(raw: String): String =
    URLEncoder.encode(raw.trim(), "UTF-8").replace("+", "%20")

internal fun sanitizeOpenKnowledgeUrl(rawUrl: String?, fallbackUrl: String): String {
    val candidate = rawUrl?.trim().orEmpty()
    if (candidate.isEmpty() || candidate.any { it.isWhitespace() || it.isISOControl() }) {
        return fallbackUrl
    }
    val normalized = when {
        candidate.startsWith("https://", ignoreCase = true) ->
            "https://" + candidate.substring(8)
        candidate.startsWith("http://doi.org/", ignoreCase = true) ->
            "https://doi.org/" + candidate.substring("http://doi.org/".length)
        candidate.startsWith("http://dx.doi.org/", ignoreCase = true) ->
            "https://doi.org/" + candidate.substring("http://dx.doi.org/".length)
        candidate.startsWith("http://openalex.org/", ignoreCase = true) ->
            "https://openalex.org/" + candidate.substring("http://openalex.org/".length)
        else -> return fallbackUrl
    }
    return if (isValidSafeHttpsUrl(normalized)) normalized else fallbackUrl
}

internal fun stripHtmlAndNormalize(raw: String): String =
    raw.replace(HTML_TAG_REGEX, " ")
        .replace("&quot;", "\"")
        .replace("&#039;", "'")
        .replace("&#39;", "'")
        .replace("&amp;", "&")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&nbsp;", " ")
        .replace(WHITESPACE_REGEX, " ")
        .trim()

fun deduplicateOpenKnowledgeResults(items: List<OpenKnowledgeResult>): List<OpenKnowledgeResult> {
    if (items.isEmpty()) return emptyList()
    val seenUrls = HashSet<String>()
    val seenTitles = HashSet<String>()
    val deduped = ArrayList<OpenKnowledgeResult>(items.size)
    items.forEach { item ->
        val cleanTitle = item.title.trim()
        if (cleanTitle.isEmpty()) return@forEach
        val urlKey = item.originalUrl.trim().lowercase()
        val titleKey = "${item.source.lowercase()}:${cleanTitle.lowercase()}"
        val isNewUrl = urlKey.isEmpty() || seenUrls.add(urlKey)
        val isNewTitle = seenTitles.add(titleKey)
        if (isNewUrl && isNewTitle) {
            deduped += item.copy(title = cleanTitle)
        }
    }
    return deduped
}

/**
 * Pure JSON parsers kept separate from HttpURLConnection for deterministic JVM unit tests.
 */
fun parseWikipediaSummaryJson(raw: String, lang: AppLanguage): OpenKnowledgeResult? = runCatching {
    val obj = okJson.parseToJsonElement(raw).jsonObject
    val pageType = obj["type"]?.jsonPrimitive?.contentOrNull.orEmpty()
    if (pageType.equals("disambiguation", ignoreCase = true)) {
        return@runCatching null
    }
    val title = stripHtmlAndNormalize(obj["title"]?.jsonPrimitive?.contentOrNull.orEmpty())
    if (title.isEmpty()) return@runCatching null
    val extract = stripHtmlAndNormalize(obj["extract"]?.jsonPrimitive?.contentOrNull.orEmpty())
    val fallbackUrl = "https://${lang.code}.wikipedia.org/wiki/${encodeOpenKnowledgeQuery(title.replace(" ", "_"))}"
    val rawUrl = obj["content_urls"]?.jsonObject
        ?.get("desktop")?.jsonObject
        ?.get("page")?.jsonPrimitive?.contentOrNull
    OpenKnowledgeResult(
        id = "wiki_${title.lowercase().replace(" ", "_")}",
        source = OpenKnowledgeSource.WIKIPEDIA.label,
        title = title,
        summary = extract.take(260),
        attribution = "Wikipedia (${lang.code.uppercase()})",
        license = OpenKnowledgeSource.WIKIPEDIA.licenseNote,
        originalUrl = sanitizeOpenKnowledgeUrl(rawUrl, fallbackUrl),
    )
}.getOrNull()

fun parseWikipediaSearchApiJson(raw: String, lang: AppLanguage): List<OpenKnowledgeResult> = runCatching {
    val obj = okJson.parseToJsonElement(raw).jsonObject
    val searchHits = obj["query"]?.jsonObject?.get("search") as? JsonArray ?: return@runCatching emptyList()
    val parsed = searchHits.take(6).mapNotNull { el ->
        val hit = el as? JsonObject ?: return@mapNotNull null
        val title = stripHtmlAndNormalize(hit["title"]?.jsonPrimitive?.contentOrNull.orEmpty())
        if (title.isEmpty()) return@mapNotNull null
        val pageId = hit["pageid"]?.jsonPrimitive?.intOrNull
        val snippet = stripHtmlAndNormalize(hit["snippet"]?.jsonPrimitive?.contentOrNull.orEmpty())
        val slug = encodeOpenKnowledgeQuery(title.replace(" ", "_"))
        val pageUrl = "https://${lang.code}.wikipedia.org/wiki/$slug"
        OpenKnowledgeResult(
            id = "wiki_${pageId ?: title.lowercase().replace(" ", "_")}",
            source = OpenKnowledgeSource.WIKIPEDIA.label,
            title = title,
            summary = snippet.take(260),
            attribution = "Wikipedia (${lang.code.uppercase()})",
            license = OpenKnowledgeSource.WIKIPEDIA.licenseNote,
            originalUrl = sanitizeOpenKnowledgeUrl(pageUrl, "https://${lang.code}.wikipedia.org"),
        )
    }
    deduplicateOpenKnowledgeResults(parsed).take(4)
}.getOrDefault(emptyList())

fun parseOpenLibrarySearchJson(raw: String): List<OpenKnowledgeResult> = runCatching {
    val obj = okJson.parseToJsonElement(raw).jsonObject
    val docs = obj["docs"] as? JsonArray ?: return@runCatching emptyList()
    val parsed = docs.take(8).mapNotNull { el ->
        val doc = el as? JsonObject ?: return@mapNotNull null
        val title = stripHtmlAndNormalize(doc["title"]?.jsonPrimitive?.contentOrNull.orEmpty())
        if (title.isEmpty()) return@mapNotNull null
        val key = doc["key"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
        val authors = (doc["author_name"] as? JsonArray)
            ?.mapNotNull { it.jsonPrimitive.contentOrNull?.trim()?.takeIf(String::isNotEmpty) }
            ?.take(2)
            ?.joinToString(", ")
            .orEmpty()
        val year = doc["first_publish_year"]?.jsonPrimitive?.intOrNull
        val rawUrl = if (key.startsWith("/")) "https://openlibrary.org$key" else "https://openlibrary.org"
        OpenKnowledgeResult(
            id = "ol_${key.ifBlank { title }}",
            source = OpenKnowledgeSource.OPEN_LIBRARY.label,
            title = title,
            summary = if (authors.isNotBlank()) "Author: $authors" else "Open Library catalog entry",
            attribution = authors.ifBlank { "Open Library / Internet Archive" },
            license = OpenKnowledgeSource.OPEN_LIBRARY.licenseNote,
            originalUrl = sanitizeOpenKnowledgeUrl(rawUrl, "https://openlibrary.org"),
            year = year,
        )
    }
    deduplicateOpenKnowledgeResults(parsed).take(5)
}.getOrDefault(emptyList())

fun parseOpenAlexWorksJson(raw: String): List<OpenKnowledgeResult> = runCatching {
    val obj = okJson.parseToJsonElement(raw).jsonObject
    val results = obj["results"] as? JsonArray ?: return@runCatching emptyList()
    val parsed = results.take(8).mapNotNull { el ->
        val work = el as? JsonObject ?: return@mapNotNull null
        val title = stripHtmlAndNormalize(work["display_name"]?.jsonPrimitive?.contentOrNull.orEmpty())
        if (title.isEmpty()) return@mapNotNull null
        val id = work["id"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
        val year = work["publication_year"]?.jsonPrimitive?.intOrNull
        val doi = work["doi"]?.jsonPrimitive?.contentOrNull?.trim()
        val venue = stripHtmlAndNormalize(
            work["primary_location"]?.jsonObject
                ?.get("source")?.jsonObject
                ?.get("display_name")?.jsonPrimitive?.contentOrNull
                .orEmpty()
        )
        val firstAuthor = (work["authorships"] as? JsonArray)
            ?.firstOrNull()?.jsonObject
            ?.get("author")?.jsonObject
            ?.get("display_name")?.jsonPrimitive?.contentOrNull
            ?.trim()
            .orEmpty()
        val abstractText = reconstructOpenAlexAbstract(work["abstract_inverted_index"] as? JsonObject)
        val attributionText = listOf(firstAuthor, venue).filter { it.isNotBlank() }.joinToString(" • ").ifBlank { "OpenAlex" }
        val summaryText = abstractText.ifBlank {
            buildString {
                if (venue.isNotBlank()) append(venue)
                if (year != null) {
                    if (isNotEmpty()) append(" • ")
                    append(year)
                }
                if (isEmpty()) append("Scholarly work metadata")
            }
        }
        val preferredUrl = sanitizeOpenKnowledgeUrl(
            doi ?: id,
            sanitizeOpenKnowledgeUrl(id, "https://openalex.org"),
        )
        OpenKnowledgeResult(
            id = "oa_${id.ifBlank { title }}",
            source = OpenKnowledgeSource.OPENALEX.label,
            title = title,
            summary = summaryText.take(260),
            attribution = attributionText,
            license = OpenKnowledgeSource.OPENALEX.licenseNote,
            originalUrl = preferredUrl,
            year = year,
        )
    }
    deduplicateOpenKnowledgeResults(parsed).take(5)
}.getOrDefault(emptyList())

private fun reconstructOpenAlexAbstract(inverted: JsonObject?): String {
    if (inverted == null || inverted.isEmpty()) return ""
    val pairs = ArrayList<Pair<Int, String>>()
    inverted.forEach { (word, positionsEl) ->
        val positions = positionsEl as? JsonArray ?: return@forEach
        positions.forEach { posEl ->
            val pos = posEl.jsonPrimitive.intOrNull ?: return@forEach
            if (pos in 0..80) {
                pairs += pos to word
            }
        }
    }
    if (pairs.isEmpty()) return ""
    return stripHtmlAndNormalize(
        pairs.sortedBy { it.first }
            .joinToString(" ") { it.second }
    ).take(220)
}

private data class HttpFetchResponse(
    val statusCode: Int,
    val body: String,
)

/**
 * Zero-cost, zero-key HTTPS open knowledge client with bounded local offline cache.
 * Sends ZERO personal data, ZERO user history, and ONLY the user's explicit search query.
 */
class OpenKnowledgeRepository internal constructor(private val cacheDir: File) {
    constructor(context: Context) : this(File(context.cacheDir, "open_knowledge"))

    init {
        cacheDir.mkdirs()
    }

    private fun cacheFile(key: String): File =
        File(cacheDir, "${sha256Hex(key.toByteArray()).take(20)}.json")

    internal fun readCache(key: String, nowEpochMs: Long = System.currentTimeMillis()): List<OpenKnowledgeResult>? {
        val file = cacheFile(key)
        if (!file.exists()) return null
        val raw = runCatching { file.readText() }.getOrNull() ?: return null
        val envelope = runCatching { okJson.decodeFromString<CachedOpenKnowledgeEnvelope>(raw) }.getOrNull()
        if (envelope != null) {
            if (nowEpochMs - envelope.savedAtEpochMs > CACHE_TTL_MS) {
                runCatching { file.delete() }
                return null
            }
            return deduplicateOpenKnowledgeResults(envelope.items).map { it.copy(cachedOffline = true) }
        }
        // Backward compatibility with un-enveloped list cache written by earlier builds
        return runCatching {
            deduplicateOpenKnowledgeResults(okJson.decodeFromString<List<OpenKnowledgeResult>>(raw))
                .map { it.copy(cachedOffline = true) }
        }.getOrNull()
    }

    internal fun writeCache(
        key: String,
        items: List<OpenKnowledgeResult>,
        nowEpochMs: Long = System.currentTimeMillis(),
    ) {
        val clean = deduplicateOpenKnowledgeResults(items)
        if (clean.isEmpty()) return
        runCatching {
            val file = cacheFile(key)
            val tmp = File(cacheDir, "${file.name}.tmp")
            tmp.writeText(okJson.encodeToString(CachedOpenKnowledgeEnvelope(nowEpochMs, clean)))
            if (!tmp.renameTo(file)) {
                file.writeText(tmp.readText())
                tmp.delete()
            }
            pruneCacheIfNeeded(nowEpochMs)
        }
    }

    fun cacheSizeBytes(): Long = runCatching {
        cacheDir.listFiles()?.filter { it.isFile }?.sumOf { it.length() } ?: 0L
    }.getOrDefault(0L)

    fun clearCache() {
        runCatching {
            cacheDir.listFiles()?.forEach { it.delete() }
        }
    }

    private fun pruneCacheIfNeeded(nowEpochMs: Long) {
        val files = cacheDir.listFiles()?.filter { it.isFile && it.name.endsWith(".json") }.orEmpty()
        files.forEach { file ->
            if (nowEpochMs - file.lastModified() > CACHE_TTL_MS) {
                file.delete()
            }
        }
        val remaining = cacheDir.listFiles()?.filter { it.isFile && it.name.endsWith(".json") }
            ?.sortedBy { it.lastModified() }
            .orEmpty()
        if (remaining.size > MAX_CACHE_FILES) {
            remaining.take(remaining.size - MAX_CACHE_FILES).forEach { it.delete() }
        }
    }

    private fun readBoundedUtf8(stream: InputStream, maxBytes: Int): String {
        val out = ByteArrayOutputStream()
        val buf = ByteArray(8192)
        var total = 0
        stream.use { input ->
            while (total < maxBytes) {
                val read = input.read(buf, 0, minOf(buf.size, maxBytes - total))
                if (read <= 0) break
                out.write(buf, 0, read)
                total += read
            }
        }
        return out.toString(Charsets.UTF_8.name())
    }

    private fun httpGetHttpsStatus(urlString: String): Result<HttpFetchResponse> = runCatching {
        var currentUrl = urlString.trim()
        var hops = 0
        while (true) {
            require(isValidSafeHttpsUrl(currentUrl)) {
                "Only public HTTPS requests are permitted."
            }
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8_000
                readTimeout = 8_000
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", "CUYA-DAILY-Android/1.0 (offline-first educational app)")
                setRequestProperty("Accept", "application/json")
            }
            try {
                val code = conn.responseCode
                if (code in 300..399) {
                    val location = conn.getHeaderField("Location")?.trim().orEmpty()
                    require(location.isNotEmpty()) { "Redirect missing Location header." }
                    val resolved = URL(URL(currentUrl), location).toString()
                    require(isValidSafeHttpsUrl(resolved)) {
                        "Unsafe redirect target rejected: $resolved"
                    }
                    hops++
                    require(hops <= 2) { "Too many HTTPS redirects." }
                    currentUrl = resolved
                    continue
                }
                val body = if (code in 200..299) {
                    readBoundedUtf8(conn.inputStream, MAX_OPEN_KNOWLEDGE_RESPONSE_BYTES)
                } else {
                    ""
                }
                return@runCatching HttpFetchResponse(statusCode = code, body = body)
            } finally {
                conn.disconnect()
            }
        }
        @Suppress("UNREACHABLE_CODE")
        HttpFetchResponse(statusCode = 0, body = "")
    }

    suspend fun search(
        query: String,
        source: OpenKnowledgeSource,
        language: AppLanguage,
        allowNetwork: Boolean,
    ): Result<List<OpenKnowledgeResult>> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return@withContext Result.success(emptyList())
        val cacheKey = "${source.name}_${language.code}_${trimmed.lowercase()}"

        if (!allowNetwork) {
            val cached = readCache(cacheKey)
            return@withContext if (!cached.isNullOrEmpty()) {
                Result.success(cached)
            } else {
                Result.failure(OpenKnowledgeUnavailableException("Offline — no cached result yet."))
            }
        }

        val encoded = encodeOpenKnowledgeQuery(trimmed)
        val liveResult: Result<List<OpenKnowledgeResult>> = when (source) {
            OpenKnowledgeSource.WIKIPEDIA -> fetchWikipediaWithFallback(trimmed, encoded, language)
            OpenKnowledgeSource.OPEN_LIBRARY -> {
                httpGetHttpsStatus("https://openlibrary.org/search.json?q=$encoded&limit=6")
                    .mapCatching { resp ->
                        if (resp.statusCode in 200..299) {
                            parseOpenLibrarySearchJson(resp.body)
                        } else {
                            error("HTTP ${resp.statusCode}")
                        }
                    }
            }
            OpenKnowledgeSource.OPENALEX -> {
                httpGetHttpsStatus("https://api.openalex.org/works?search=$encoded&per-page=6")
                    .mapCatching { resp ->
                        if (resp.statusCode in 200..299) {
                            parseOpenAlexWorksJson(resp.body)
                        } else {
                            error("HTTP ${resp.statusCode}")
                        }
                    }
            }
        }

        liveResult.onSuccess { items ->
            if (items.isNotEmpty()) writeCache(cacheKey, items)
        }.recoverCatching { err ->
            readCache(cacheKey) ?: throw err
        }
    }

    private fun fetchWikipediaWithFallback(
        trimmed: String,
        encodedQuery: String,
        language: AppLanguage,
    ): Result<List<OpenKnowledgeResult>> {
        val slug = encodeOpenKnowledgeQuery(trimmed.replace(" ", "_"))
        val summaryResp = httpGetHttpsStatus("https://${language.code}.wikipedia.org/api/rest_v1/page/summary/$slug")
            .getOrElse { return Result.failure(it) }

        if (summaryResp.statusCode in 200..299) {
            val exact = parseWikipediaSummaryJson(summaryResp.body, language)
            if (exact != null) {
                return Result.success(listOf(exact))
            }
        } else if (summaryResp.statusCode != 404) {
            return Result.failure(IllegalStateException("HTTP ${summaryResp.statusCode}"))
        }

        // Fallback to MediaWiki search API when exact page summary misses (404) or hits a disambiguation page
        val searchUrl = "https://${language.code}.wikipedia.org/w/api.php?action=query&list=search&srsearch=$encodedQuery&srlimit=4&utf8=1&format=json"
        return httpGetHttpsStatus(searchUrl).mapCatching { resp ->
            if (resp.statusCode in 200..299) {
                parseWikipediaSearchApiJson(resp.body, language)
            } else {
                error("HTTP ${resp.statusCode}")
            }
        }
    }
}
