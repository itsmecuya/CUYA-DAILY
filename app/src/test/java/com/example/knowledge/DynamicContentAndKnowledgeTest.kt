package com.example.knowledge

import com.example.connectivity.ConnectivityStatus
import com.example.connectivity.NetworkTransport
import com.example.connectivity.mapNetworkCapabilities
import com.example.model.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class DynamicContentAndKnowledgeTest {

    @Test
    fun connectivityMapper_reportsCaptivePortalAsLimited() {
        val state = mapNetworkCapabilities(
            hasActiveNetwork = true,
            hasInternetCapability = true,
            isValidated = true,
            isMetered = false,
            transport = NetworkTransport.WIFI,
            isCaptivePortal = true,
            sdkInt = 35,
        )
        assertEquals(ConnectivityStatus.LIMITED, state.status)
        assertFalse(state.isOnline)
        assertTrue(state.diagnostics.isCaptivePortal)
        assertEquals(NetworkTransport.WIFI, state.diagnostics.transport)
    }

    @Test
    fun connectivityMapper_reportsVpnAndCellularDiagnostics() {
        val state = mapNetworkCapabilities(
            hasActiveNetwork = true,
            hasInternetCapability = true,
            isValidated = true,
            isMetered = true,
            transport = NetworkTransport.CELLULAR,
            sdkInt = 34,
        )
        assertEquals(ConnectivityStatus.CONNECTED, state.status)
        assertTrue(state.isOnline)
        assertTrue(state.diagnostics.isMetered)
        assertEquals(NetworkTransport.CELLULAR, state.diagnostics.transport)
    }

    @Test
    fun manifestValidator_acceptsValidHttpsDeclarativePack() {
        val hash = sha256Hex("hello".toByteArray())
        val raw = """
            {
              "app": "CUYA DAILY",
              "schemaVersion": 1,
              "manifestVersion": 2,
              "packs": [
                {
                  "id": "science_pack_1",
                  "version": 1,
                  "language": "id",
                  "categoryId": "science_technology",
                  "title": "Sains Harian",
                  "sourceName": "Wikipedia",
                  "license": "CC BY-SA 4.0",
                  "attribution": "Wikipedia contributors",
                  "contentUrl": "https://example.org/packs/science_pack_1.json",
                  "sha256Hex": "$hash",
                  "sizeBytes": 4096
                }
              ]
            }
        """.trimIndent()
        val parsed = parseAndValidateManifest(raw)
        assertTrue(parsed.isSuccess)
        assertEquals(1, parsed.getOrThrow().packs.size)
    }

    @Test
    fun manifestValidator_rejectsHttpExecutableAndBadChecksum() {
        val goodHash = sha256Hex("ok".toByteArray())
        val httpRaw = """{"app":"CUYA DAILY","schemaVersion":1,"packs":[{"id":"p1","version":1,"language":"en","categoryId":"c","title":"T","sourceName":"S","license":"CC0","attribution":"A","contentUrl":"http://insecure.org/a.json","sha256Hex":"$goodHash","sizeBytes":10}]}"""
        val dexRaw = """{"app":"CUYA DAILY","schemaVersion":1,"packs":[{"id":"p1","version":1,"language":"en","categoryId":"c","title":"T","sourceName":"S","license":"CC0","attribution":"A","contentUrl":"https://ok.org/evil.dex","sha256Hex":"$goodHash","sizeBytes":10}]}"""
        val badHashRaw = """{"app":"CUYA DAILY","schemaVersion":1,"packs":[{"id":"p1","version":1,"language":"en","categoryId":"c","title":"T","sourceName":"S","license":"CC0","attribution":"A","contentUrl":"https://ok.org/a.json","sha256Hex":"1234","sizeBytes":10}]}"""
        assertTrue(parseAndValidateManifest(httpRaw).isFailure)
        assertTrue(parseAndValidateManifest(dexRaw).isFailure)
        assertTrue(parseAndValidateManifest(badHashRaw).isFailure)
    }

    @Test
    fun verifyAndWritePackAtomically_preservesExistingFileOnChecksumMismatch() {
        val dir = Files.createTempDirectory("cuya_pack_test").toFile()
        try {
            val target = File(dir, "pack.json")
            val goodPayload = """{"ok":true}""".toByteArray()
            val goodHash = sha256Hex(goodPayload)
            assertTrue(verifyAndWritePackAtomically(target, goodPayload, goodHash).isSuccess)
            assertEquals("""{"ok":true}""", target.readText())

            // Corrupted payload must fail and preserve last-known-good file
            val badPayload = """{"corrupt":true}""".toByteArray()
            assertTrue(verifyAndWritePackAtomically(target, badPayload, goodHash).isFailure)
            assertEquals("""{"ok":true}""", target.readText())
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun wikipediaSummaryParser_extractsTitleExtractAndAttribution() {
        val raw = """
            {
              "title": "Fotosintesis",
              "extract": "Proses tumbuhan mengubah cahaya menjadi energi kimia.",
              "content_urls": { "desktop": { "page": "https://id.wikipedia.org/wiki/Fotosintesis" } }
            }
        """.trimIndent()
        val parsed = parseWikipediaSummaryJson(raw, AppLanguage.ID)
        assertNotNull(parsed)
        assertEquals("Fotosintesis", parsed?.title)
        assertEquals("Wikipedia", parsed?.source)
        assertTrue(parsed?.license?.contains("CC BY-SA") == true)
    }

    @Test
    fun openLibraryParser_extractsBookMetadata() {
        val raw = """{"docs":[{"key":"/works/OL123W","title":"Thinking, Fast and Slow","author_name":["Daniel Kahneman"],"first_publish_year":2011}]}"""
        val items = parseOpenLibrarySearchJson(raw)
        assertEquals(1, items.size)
        assertEquals("Thinking, Fast and Slow", items.first().title)
        assertEquals(2011, items.first().year)
    }

    @Test
    fun openAlexParser_extractsScholarlyWork() {
        val raw = """{"results":[{"id":"https://openalex.org/W1","display_name":"Cognitive Bias","publication_year":2020,"doi":"https://doi.org/10.1/x","primary_location":{"source":{"display_name":"Nature"}}}]}"""
        val items = parseOpenAlexWorksJson(raw)
        assertEquals(1, items.size)
        assertEquals("Cognitive Bias", items.first().title)
        assertEquals("Nature", items.first().attribution)
    }
}
