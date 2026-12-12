package com.cuya.daily.core.ui.strings

import com.cuya.daily.core.model.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExperienceStringsParityTest {

    @Test
    fun indonesianAndEnglishExperienceStrings_areNonBlankAndPreservePlaceholders() {
        val id = experienceStringsForLanguage(AppLanguage.INDONESIAN)
        val en = experienceStringsForLanguage(AppLanguage.ENGLISH)
        val placeholderRegex = Regex("%(?:\\d+\\$)?[ds]")

        val stringFields = ExperienceStrings::class.java.declaredFields
            .filter { it.type == String::class.java }
            .onEach { it.isAccessible = true }

        assertTrue(stringFields.isNotEmpty())

        stringFields.forEach { field ->
            val idValue = field.get(id) as String
            val enValue = field.get(en) as String
            assertTrue("Indonesian experience string '${field.name}' is blank", idValue.isNotBlank())
            assertTrue("English experience string '${field.name}' is blank", enValue.isNotBlank())

            val idPlaceholders = placeholderRegex.findAll(idValue).map { it.value }.toList()
            val enPlaceholders = placeholderRegex.findAll(enValue).map { it.value }.toList()
            assertEquals(
                "Placeholder mismatch for '${field.name}': id=$idPlaceholders en=$enPlaceholders",
                idPlaceholders,
                enPlaceholders
            )
        }
    }

    @Test
    fun greetingByHour_formatsPersonalAndAnonymousGreetingsCleanly() {
        val id = experienceStringsForLanguage(AppLanguage.INDONESIAN)
        val en = experienceStringsForLanguage(AppLanguage.ENGLISH)

        assertEquals("Selamat pagi", id.greetingByHour(8, ""))
        assertEquals("Selamat siang, Surya", id.greetingByHour(13, " Surya "))
        assertEquals("Good evening, Alex", en.greetingByHour(20, "Alex"))
        assertFalse(en.greetingByHour(9, "Alex").contains("%"))
    }
}
