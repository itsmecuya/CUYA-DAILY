package com.example.knowledge

import android.content.Context
import android.net.Uri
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
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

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

private val okJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
}

/**
 * Pure JSON parsers kept separate from HttpURLConnection for deterministic JVM unit tests.
 */
fun parseWikipediaSummaryJson(raw: String, lang: AppLanguage): OpenKnowledgeResult? = runCatching {
    val obj = okJson.parseToJsonElement(raw).jsonObject
    val title = obj["title"]?.jsonPrimitive?.contentOrNull ?: return@runCatching null
    val extract = obj["extract"]?.jsonPrimitive?.contentOrNull.orEmpty()
    val url = obj["content_urls"]?.jsonObject
        ?.get("desktop")?.jsonObject
        ?.get("page")?.jsonPrimitive?.contentOrNull
        ?: "https://${lang.code}.wikipedia.org"
    OpenKnowledgeResult(
        id = "wiki_${title.lowercase().replace(" ", "_")}",
        source = OpenKnowledgeSource.WIKIPEDIA.label,
        title = title,
        summary = extract.take(260),
        attribution = "Wikipedia (${lang.code.uppercase()})",
        license = OpenKnowledgeSource.WIKIPEDIA.licenseNote,
        originalUrl = url,
    )
}.getOrNull()

fun parseOpenLibrarySearchJson(raw: String): List<OpenKnowledgeResult> = runCatching {
    val obj = okJson.parseToJsonElement(raw).jsonObject
    val docs = obj["docs"] as? JsonArray ?: return@runCatching emptyList()
    docs.take(5).mapNotNull { el ->
        val doc = el as? JsonObject ?: return@mapNotNull null
        val title = doc["title"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
        val key = doc["key"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val authors = (doc["author_name"] as? JsonArray)
            ?.mapNotNull { it.jsonPrimitive.contentOrNull }
            ?.take(2)
            ?.joinToString(", ")
            .orEmpty()
        val year = doc["first_publish_year"]?.jsonPrimitive?.intOrNull
        OpenKnowledgeResult(
            id = "ol_${key.ifBlank { title }}",
            source = OpenKnowledgeSource.OPEN_LIBRARY.label,
            title = title,
            summary = if (authors.isNotBlank()) "Author: $authors" else "Open Library catalog entry",
            attribution = authors.ifBlank { "Open Library / Internet Archive" },
            license = OpenKnowledgeSource.OPEN_LIBRARY.licenseNote,
            originalUrl = if (key.isNotBlank()) "https://openlibrary.org$key" else "https://openlibrary.org",
            year = year,
        )
    }
}.getOrDefault(emptyList())

fun parseOpenAlexWorksJson(raw: String): List<OpenKnowledgeResult> = runCatching {
    val obj = okJson.parseToJsonElement(raw).jsonObject
    val results = obj["results"] as? JsonArray ?: return@runCatching emptyList()
    results.take(5).mapNotNull { el ->
        val work = el as? JsonObject ?: return@mapNotNull null
        val title = work["display_name"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
        val id = work["id"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val year = work["publication_year"]?.jsonPrimitive?.intOrNull
        val doi = work["doi"]?.jsonPrimitive?.contentOrNull
        val venue = work["primary_location"]?.jsonObject
            ?.get("source")?.jsonObject
            ?.get("display_name")?.jsonPrimitive?.contentOrNull
            .orEmpty()
        OpenKnowledgeResult(
            id = "oa_${id.ifBlank { title }}",
            source = OpenKnowledgeSource.OPENALEX.label,
            title = title,
            summary = buildString {
                if (venue.isNotBlank()) append(venue)
                if (year != null) {
                    if (isNotEmpty()) append(" • ")
                    append(year)
                }
                if (isEmpty()) append("Scholarly work metadata")
            },
            attribution = venue.ifBlank { "OpenAlex" },
            license = OpenKnowledgeSource.OPENALEX.licenseNote,
            originalUrl = doi ?: id.ifBlank { "https://openalex.org" },
            year = year,
        )
    }
}.getOrDefault(emptyList())

/**
 * Zero-cost, zero-key HTTPS open knowledge client with local offline cache.
 * Sends ZERO personal data, ZERO user history, and ONLY the user's explicit search query.
 */
class OpenKnowledgeRepository(private val context: Context) {
    private val cacheDir: File = File(context.cacheDir, "open_knowledge").apply { mkdirs() }

    private fun cacheFile(key: String): File =
        File(cacheDir, "${sha256Hex(key.toByteArray()).take(20)}.json")

    private fun readCache(key: String): List<OpenKnowledgeResult>? {
        val file = cacheFile(key)
        if (!file.exists()) return null
        return runCatching {
            okJson.decodeFromString<List<OpenKnowledgeResult>>(file.readText())
                .map { it.copy(cachedOffline = true) }
        }.getOrNull()
    }

    private fun writeCache(key: String, items: List<OpenKnowledgeResult>) {
        runCatching {
            cacheFile(key).writeText(okJson.encodeToString(items))
        }
    }

    private fun httpGetHttps(urlString: String): Result<String> = runCatching {
        require(urlString.startsWith("https://")) { "Only HTTPS requests are permitted." }
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8_000
            readTimeout = 8_000
            setRequestProperty("User-Agent", "CUYA-DAILY-Android/1.0 (offline-first educational app)")
            setRequestProperty("Accept", "application/json")
        }
        try {
            val code = conn.responseCode
            if (code in 200..299) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else {
                error("HTTP $code")
            }
        } finally {
            conn.disconnect()
        }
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
                Result.failure(IllegalStateException("Offline — no cached result yet."))
            }
        }

        val encoded = Uri.encode(trimmed)
        val liveResult: Result<List<OpenKnowledgeResult>> = when (source) {
            OpenKnowledgeSource.WIKIPEDIA -> {
                val slug = Uri.encode(trimmed.replace(" ", "_"))
                httpGetHttps("https://${language.code}.wikipedia.org/api/rest_v1/page/summary/$slug")
                    .map { raw -> listOfNotNull(parseWikipediaSummaryJson(raw, language)) }
            }
            OpenKnowledgeSource.OPEN_LIBRARY -> {
                httpGetHttps("https://openlibrary.org/search.json?q=$encoded&limit=5")
                    .map { raw -> parseOpenLibrarySearchJson(raw) }
            }
            OpenKnowledgeSource.OPENALEX -> {
                httpGetHttps("https://api.openalex.org/works?search=$encoded&per-page=5")
                    .map { raw -> parseOpenAlexWorksJson(raw) }
            }
        }

        liveResult.onSuccess { items ->
            if (items.isNotEmpty()) writeCache(cacheKey, items)
        }.recoverCatching { err ->
            readCache(cacheKey) ?: throw err
        }
    }
}
