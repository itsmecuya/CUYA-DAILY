package com.example.visuals

import com.example.expansion.ExpansionLabId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VisualAssetArchitectureTest {

    @Test
    fun assetCacheIndex_deduplicatesByAssetIdAndPreservesBundledEntries() {
        val index = VisualAssetCacheIndex(maxEntries = 10)
        assertEquals(2, index.registerAll(DeveloperIdentitySpec.BUILT_IN_ASSETS))
        // Duplicate same version & hash should return false
        assertFalse(index.register(DeveloperIdentitySpec.BUILT_IN_ASSETS.first()))

        val remoteAsset = VisualAssetEntry(
            assetId = "remote_diag_01",
            title = "Remote Diagram",
            contentType = VisualContentType.CONCEPT_DIAGRAM,
            kind = VisualAssetKind.REMOTE_JSON_DIAGRAM_SPEC,
            version = 1,
            sizeBytes = 2048L,
        )
        assertTrue(index.register(remoteAsset))
        assertEquals(3, index.allEntries().size)

        // Upgrading version replaces cleanly
        assertTrue(index.register(remoteAsset.copy(version = 2, sizeBytes = 3072L)))
        assertEquals(2, index.find("remote_diag_01")?.version)

        index.clearNonBundled()
        assertEquals(2, index.allEntries().size)
        assertNotNull(index.find(DeveloperIdentitySpec.LOGO_RESOURCE_NAME))
        assertNotNull(index.find(DeveloperIdentitySpec.QRIS_RESOURCE_NAME))
    }

    @Test
    fun archetypeForCategory_coversAllSixDomainsAndFallback() {
        assertEquals(VisualDiagramArchetype.SHIELD_SIGNAL, archetypeForCategory("digital_intelligence"))
        assertEquals(VisualDiagramArchetype.DECISION_TREE, archetypeForCategory("thinking_decision_making"))
        assertEquals(VisualDiagramArchetype.COMPASS_LOOP, archetypeForCategory("life_personal_development"))
        assertEquals(VisualDiagramArchetype.CASHFLOW_CURVE, archetypeForCategory("money_entrepreneurship"))
        assertEquals(VisualDiagramArchetype.ORBIT_HYPOTHESIS, archetypeForCategory("science_technology"))
        assertEquals(VisualDiagramArchetype.ECOSYSTEM_NODES, archetypeForCategory("world_civics_environment"))
        assertEquals(VisualDiagramArchetype.COMPASS_LOOP, archetypeForCategory("unknown_future_category"))
    }

    @Test
    fun resolveDiagramNodesForLesson_boundsLengthAndFallsBackSafely() {
        val customNodes = resolveDiagramNodesForLesson(
            categoryId = "digital_intelligence",
            sectionHeadings = listOf(
                "Short Heading",
                "Extremely Long Heading That Should Truncate Cleanly",
                "Node Three",
                "Node Four",
                "Ignored Fifth Node",
            ),
            isIndonesian = false,
        )
        assertEquals(4, customNodes.size)
        assertTrue(customNodes[1].endsWith("…"))
        assertTrue(customNodes[1].length <= 24)

        val fallbackId = resolveDiagramNodesForLesson(
            categoryId = "money_entrepreneurship",
            sectionHeadings = listOf("OnlyOne"),
            isIndonesian = true,
        )
        assertEquals(listOf("Arus Masuk", "Buffer", "Nilai Jangka Panjang"), fallbackId)

        val fallbackEn = resolveDiagramNodesForLesson(
            categoryId = "science_technology",
            sectionHeadings = emptyList(),
            isIndonesian = false,
        )
        assertEquals(listOf("Hypothesis", "Evidence", "Update"), fallbackEn)
    }

    @Test
    fun extractConciseEssence_andFormatCompactBytes_behaveDeterministically() {
        val shortText = "Always verify two independent sources first."
        assertEquals(shortText, extractConciseEssence(shortText, maxChars = 148))

        val multiSentence = "Verify claims using primary evidence before sharing online. Never treat urgent emotional framing as proof of accuracy or source reliability."
        val essence = extractConciseEssence(multiSentence, maxChars = 90)
        assertEquals("Verify claims using primary evidence before sharing online.", essence)

        assertEquals("0 B", formatCompactBytes(-5L))
        assertEquals("512 B", formatCompactBytes(512L))
        assertEquals("2.0 KB", formatCompactBytes(2048L))
        assertEquals("1.50 MB", formatCompactBytes(1_572_864L))
    }

    @Test
    fun allThirtyEightStudios_maintainBaselineCountAndMapCleanlyToDomainArchetypes() {
        assertEquals(38, ExpansionLabId.entries.size)
        assertTrue(ExpansionLabId.entries.all { lab ->
            archetypeForCategory(lab.domainId) in VisualDiagramArchetype.entries &&
                lab.numberLabel.isNotBlank()
        })
    }
}
