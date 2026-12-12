package com.cuya.daily.core.database

import com.cuya.daily.core.model.ConceptSection
import com.cuya.daily.core.model.ContentOrigin
import com.cuya.daily.core.model.DecisionOption
import com.cuya.daily.core.model.LearningActivityType
import com.cuya.daily.core.model.LearningReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CuyaDailyConvertersTest {

    private val converters = CuyaDailyConverters()

    @Test
    fun conceptSections_roundTrip_preservesAllFields() {
        val sections = listOf(
            ConceptSection(
                heading = "Prinsip Pertama",
                body = "Memisahkan fakta dari asumsi sebelum mengambil keputusan.",
                practicalExample = "Cek sumber primer sebelum membagikan berita."
            )
        )
        val encoded = converters.fromConceptSections(sections)
        val decoded = converters.toConceptSections(encoded)
        assertEquals(sections, decoded)
    }

    @Test
    fun decisionOptions_roundTrip_preservesBiasesAndPerspectives() {
        val options = listOf(
            DecisionOption(
                id = "opt_wait",
                label = "Tunda keputusan 24 jam untuk verifikasi data",
                rationaleAnalysis = "Mengurangi tekanan impulsif jangka pendek.",
                likelyConsequences = "Keputusan lebih terukur, meski butuh waktu tambahan.",
                alternativePerspective = "Dalam situasi darurat waktu, menunda terlalu lama juga berisiko.",
                cognitiveBiases = listOf("Confirmation Bias", "Urgency Effect")
            )
        )
        val encoded = converters.fromDecisionOptions(options)
        val decoded = converters.toDecisionOptions(encoded)
        assertEquals(options, decoded)
    }

    @Test
    fun malformedJson_degradesSafelyToEmptyList() {
        assertTrue(converters.toStringList("{invalid-json").isEmpty())
        assertTrue(converters.toConceptSections("not-a-list").isEmpty())
        assertTrue(converters.toReferences("").isEmpty())
        assertTrue(converters.toDecisionOptions("null").isEmpty())
    }

    @Test
    fun enumConverters_unknownValuesFallbackSafely() {
        assertEquals(ContentOrigin.BUNDLED_OFFLINE, converters.toContentOrigin("UNKNOWN"))
        assertEquals(LearningActivityType.LESSON_STARTED, converters.toActivityType("UNKNOWN"))
    }

    @Test
    fun references_roundTrip_preservesAttributionMetadata() {
        val refs = listOf(
            LearningReference(
                title = "Critical Thinking Fundamentals",
                source = "Open Educational Resources",
                license = "CC BY 4.0",
                url = "https://example.org/oer"
            )
        )
        val encoded = converters.fromReferences(refs)
        val decoded = converters.toReferences(encoded)
        assertEquals(refs, decoded)
    }
}
