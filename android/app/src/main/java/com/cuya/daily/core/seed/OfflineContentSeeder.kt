package com.cuya.daily.core.seed

import com.cuya.daily.core.database.dao.CatalogDao
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Idempotent bundled-content seeder.
 * Safe across repeated app launches and concurrent callers:
 * - Protected by a process-wide Mutex.
 * - Uses Room @Upsert inside a single transaction so existing user_progress,
 *   bookmarks, and learning_history are never deleted by CASCADE.
 */
class OfflineContentSeeder(
    private val catalogDao: CatalogDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val bundleProvider: () -> SeedBundle = { CoreSeedAssembler.buildCoreBundle() }
) {
    private val seedMutex = Mutex()

    suspend fun ensureCoreContentSeeded(): SeedResult = withContext(ioDispatcher) {
        seedMutex.withLock {
            val bundle = bundleProvider()
            val expectedLessonCount = bundle.lessons.size
            val existingCount = catalogDao.countLessonsInPack(bundle.packId)
            val existingMinVersion = if (existingCount > 0) {
                catalogDao.getMinContentVersionInPack(bundle.packId)
            } else {
                0
            }

            if (existingCount >= expectedLessonCount && existingMinVersion >= bundle.contentVersion) {
                return@withLock SeedResult.AlreadyUpToDate(
                    lessonCount = existingCount,
                    contentVersion = existingMinVersion
                )
            }

            val violations = SeedIntegrityValidator.validate(bundle)
            require(violations.isEmpty()) {
                "Invalid bundled seed content: ${violations.joinToString("; ")}"
            }

            catalogDao.replaceCoreContentBundle(
                categories = bundle.categories,
                categoryLocalizations = bundle.categoryLocalizations,
                lessons = bundle.lessons,
                lessonLocalizations = bundle.lessonLocalizations,
                quizQuestions = bundle.quizQuestions,
                decisionScenarios = bundle.decisionScenarios
            )

            SeedResult.Seeded(
                lessonCount = expectedLessonCount,
                contentVersion = bundle.contentVersion
            )
        }
    }
}

sealed interface SeedResult {
    data class Seeded(val lessonCount: Int, val contentVersion: Int) : SeedResult
    data class AlreadyUpToDate(val lessonCount: Int, val contentVersion: Int) : SeedResult
}
