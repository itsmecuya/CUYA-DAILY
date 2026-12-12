package com.cuya.daily.core.database

import androidx.room.migration.Migration

/**
 * Explicit Room migration registry.
 * Policy: Never enable fallbackToDestructiveMigration() in production builds
 * so private user progress, bookmarks, and reflections are preserved across updates.
 */
object DatabaseMigrations {
    val ALL: Array<Migration> = emptyArray()
}
