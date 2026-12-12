package com.cuya.daily.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LearningEnumsTest {

    @Test
    fun appLanguage_fromCode_defaultsToIndonesianSafely() {
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode("en"))
        assertEquals(AppLanguage.INDONESIAN, AppLanguage.fromCode("id"))
        assertEquals(AppLanguage.INDONESIAN, AppLanguage.fromCode("fr"))
        assertEquals(AppLanguage.INDONESIAN, AppLanguage.fromCode(null))
    }

    @Test
    fun learningCategoryId_coversAllSixInitialCategories() {
        assertEquals(6, LearningCategoryId.entries.size)
        assertEquals(
            LearningCategoryId.THINKING_DECISION_MAKING,
            LearningCategoryId.fromSlug("thinking_decision_making")
        )
        assertNull(LearningCategoryId.fromSlug("non_existent"))
    }
}
