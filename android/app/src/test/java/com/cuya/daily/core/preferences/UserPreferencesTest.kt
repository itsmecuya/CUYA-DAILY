package com.cuya.daily.core.preferences

import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.model.LearningCategoryId
import com.cuya.daily.core.model.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class UserPreferencesTest {

    @Test
    fun defaults_arePrivacyAndOfflineFirst() {
        val prefs = UserPreferences()
        assertEquals(ThemeMode.SYSTEM, prefs.themeMode)
        assertEquals(AppLanguage.INDONESIAN, prefs.language)
        assertEquals(1.0f, prefs.readerFontScale, 0.001f)
        assertFalse(prefs.onlineExplorerEnabled)
        assertFalse(prefs.aiCompanionEnabled)
    }

    @Test
    fun themeMode_fromName_defaultsToSystemOnInvalidInput() {
        assertEquals(ThemeMode.DARK, ThemeMode.fromName("dark"))
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromName("LIGHT"))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromName("invalid"))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromName(null))
    }

    @Test
    fun categorySortOrders_areUniqueOneThroughSix() {
        val sortOrders = LearningCategoryId.entries.map { it.sortOrder }.sorted()
        assertEquals(listOf(1, 2, 3, 4, 5, 6), sortOrders)
    }
}
