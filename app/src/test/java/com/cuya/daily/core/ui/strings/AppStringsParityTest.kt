package com.cuya.daily.core.ui.strings

import com.cuya.daily.core.model.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppStringsParityTest {

    @Test
    fun indonesianAndEnglishStrings_areNonBlankAndPreserveFormatPlaceholders() {
        val id = stringsForLanguage(AppLanguage.INDONESIAN)
        val en = stringsForLanguage(AppLanguage.ENGLISH)
        val placeholderRegex = Regex("%(?:\\d+\\$)?[ds]")

        val stringFields = AppStrings::class.java.declaredFields
            .filter { it.type == String::class.java }
            .onEach { it.isAccessible = true }

        assertEquals(172, stringFields.size)

        stringFields.forEach { field ->
            val idValue = field.get(id) as String
            val enValue = field.get(en) as String
            assertTrue("Indonesian string '${field.name}' is blank", idValue.isNotBlank())
            assertTrue("English string '${field.name}' is blank", enValue.isNotBlank())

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
    fun formatHelpers_substituteAllPlaceholdersCleanlyInBothLanguages() {
        listOf(AppLanguage.INDONESIAN, AppLanguage.ENGLISH).forEach { language ->
            val strings = stringsForLanguage(language)
            val formattedOutputs = listOf(
                strings.formatMinutes(4),
                strings.formatQuizScore(3, 4),
                strings.formatQuizAnswered(2, 4),
                strings.formatQuizCount(3),
                strings.formatProgressSummary(5, 12),
                strings.formatBookmarksCount(2),
                strings.formatLessonsCount(12),
                strings.formatChallengeSummary(3, 2, 12),
                strings.formatUndoRemoved("SIFT"),
                strings.formatFontScale(1.40f)
            )
            formattedOutputs.forEach { output ->
                assertTrue("Formatted output should not be blank", output.isNotBlank())
                assertFalse("Unreplaced %d found in '$output'", output.contains("%d"))
                assertFalse("Unreplaced %s found in '$output'", output.contains("%s"))
                assertFalse("Unreplaced %1\$d found in '$output'", output.contains("%1\$d"))
            }
            assertTrue(strings.formatFontScale(1.40f).contains("140%"))
        }
    }
}
