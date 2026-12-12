package com.cuya.daily.core.database

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.repository.RoomOfflineLearningRepository
import com.cuya.daily.core.seed.OfflineContentSeeder
import com.cuya.daily.core.seed.SeedResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CuyaDailyDatabaseInstrumentedTest {

    private lateinit var database: CuyaDailyDatabase
    private lateinit var seeder: OfflineContentSeeder
    private lateinit var repository: RoomOfflineLearningRepository

    @Before
    fun setup() {
        val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(
            context,
            CuyaDailyDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()

        seeder = OfflineContentSeeder(
            catalogDao = database.catalogDao(),
            ioDispatcher = Dispatchers.Unconfined
        )
        repository = RoomOfflineLearningRepository(
            catalogDao = database.catalogDao(),
            activityDao = database.learningActivityDao(),
            ioDispatcher = Dispatchers.Unconfined
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun seeder_isIdempotentAndPreservesUserProgressAcrossRelaunches() = runBlocking {
        val firstSeed = seeder.ensureCoreContentSeeded()
        assertTrue(firstSeed is SeedResult.Seeded)

        repository.markLessonCompleted("di_01", "Verifikasi Informasi")
        repository.toggleBookmark("di_01")

        val secondSeed = seeder.ensureCoreContentSeeded()
        assertTrue(secondSeed is SeedResult.AlreadyUpToDate)

        val detail = repository.observeLessonDetail("di_01", AppLanguage.INDONESIAN).first()
        assertNotNull(detail)
        assertTrue(detail!!.isCompleted)
        assertTrue(detail.isBookmarked)
    }

    @Test
    fun searchLessonsOffline_escapesWildcardsAndReturnsBilingualData() = runBlocking {
        seeder.ensureCoreContentSeeded()

        val wildcardResults = repository.searchLessonsOffline("%_%", AppLanguage.ENGLISH).first()
        assertTrue(wildcardResults.isEmpty())

        val englishResults = repository.searchLessonsOffline("SIFT", AppLanguage.ENGLISH).first()
        assertEquals(1, englishResults.size)
        assertEquals("di_01", englishResults.first().id)
        assertEquals(4, englishResults.first().totalQuizQuestions)
    }

    @Test
    fun decisionLabAndPrivateWipe_persistAndClearWithoutDeletingCatalog() = runBlocking {
        seeder.ensureCoreContentSeeded()

        repository.toggleBookmark("di_01")
        repository.submitDecisionChoice(
            lessonId = "di_01",
            selectedOptionId = "di_01_opt_verify_first",
            summaryLabel = "di_01: verify"
        )
        repository.submitQuizResult("di_01", score = 3, totalQuestions = 4, summaryLabel = "di_01 (3/4)")

        // Exceed the former 200-row history window in real SQLite Room
        repeat(210) { idx ->
            repository.saveReflectionNote("di_02", "Catatan $idx", "di_02")
        }

        val searchLessons = repository.searchLessonsOffline("", AppLanguage.INDONESIAN).first()
        val di01Search = searchLessons.first { it.id == "di_01" }
        assertTrue(di01Search.isDecisionLabCompleted)
        assertEquals(3, di01Search.bestQuizScore)

        val categoryLessons = repository.observeLessonsByCategory("digital_intelligence", AppLanguage.ENGLISH).first()
        assertTrue(categoryLessons.first { it.id == "di_01" }.isDecisionLabCompleted)

        val bookmarkedLessons = repository.observeBookmarkedLessons(AppLanguage.INDONESIAN).first()
        assertTrue(bookmarkedLessons.first { it.id == "di_01" }.isDecisionLabCompleted)

        repository.clearAllPrivateData()

        val lessonsAfterWipe = repository.searchLessonsOffline("", AppLanguage.INDONESIAN).first()
        assertEquals(12, lessonsAfterWipe.size)
        val wipedDi01 = lessonsAfterWipe.first { it.id == "di_01" }
        assertFalse(wipedDi01.isDecisionLabCompleted)
        assertFalse(wipedDi01.isCompleted)
        assertEquals(0, repository.observeCompletedLessonCount().first())
    }
}
