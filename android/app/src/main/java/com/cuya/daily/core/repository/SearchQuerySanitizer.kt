package com.cuya.daily.core.repository

/**
 * Escapes SQLite LIKE special characters ('\', '%', '_') so user search input
 * cannot act as accidental wildcards when passed to ESCAPE '\' queries.
 */
object SearchQuerySanitizer {
    fun escapeForLike(rawQuery: String): String {
        val trimmed = rawQuery.trim()
        if (trimmed.isEmpty()) return ""
        val builder = StringBuilder(trimmed.length)
        for (ch in trimmed) {
            when (ch) {
                '\\', '%', '_' -> {
                    builder.append('\\')
                    builder.append(ch)
                }
                else -> builder.append(ch)
            }
        }
        return builder.toString()
    }
}
