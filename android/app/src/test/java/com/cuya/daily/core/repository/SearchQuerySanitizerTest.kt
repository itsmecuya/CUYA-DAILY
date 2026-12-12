package com.cuya.daily.core.repository

import org.junit.Assert.assertEquals
import org.junit.Test

class SearchQuerySanitizerTest {

    @Test
    fun escapeForLike_escapesSqlWildcardsAndTrimsWhitespace() {
        assertEquals("", SearchQuerySanitizer.escapeForLike("   "))
        assertEquals("100\\%", SearchQuerySanitizer.escapeForLike(" 100% "))
        assertEquals("di\\_01", SearchQuerySanitizer.escapeForLike("di_01"))
        assertEquals("a\\\\b\\%c\\_d", SearchQuerySanitizer.escapeForLike("a\\b%c_d"))
        assertEquals("bias konfirmasi", SearchQuerySanitizer.escapeForLike("  bias konfirmasi "))
    }
}
