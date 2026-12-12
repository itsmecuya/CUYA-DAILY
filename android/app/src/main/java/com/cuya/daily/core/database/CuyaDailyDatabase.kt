package com.cuya.daily.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.cuya.daily.core.database.dao.CatalogDao
import com.cuya.daily.core.database.dao.LearningActivityDao
import com.cuya.daily.core.database.entity.BookmarkEntity
import com.cuya.daily.core.database.entity.CategoryEntity
import com.cuya.daily.core.database.entity.CategoryLocalizationEntity
import com.cuya.daily.core.database.entity.DecisionScenarioEntity
import com.cuya.daily.core.database.entity.LearningHistoryEntity
import com.cuya.daily.core.database.entity.LessonEntity
import com.cuya.daily.core.database.entity.LessonLocalizationEntity
import com.cuya.daily.core.database.entity.QuizQuestionEntity
import com.cuya.daily.core.database.entity.UserProgressEntity

@Database(
    entities = [
        CategoryEntity::class,
        CategoryLocalizationEntity::class,
        LessonEntity::class,
        LessonLocalizationEntity::class,
        QuizQuestionEntity::class,
        DecisionScenarioEntity::class,
        UserProgressEntity::class,
        BookmarkEntity::class,
        LearningHistoryEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(CuyaDailyConverters::class)
abstract class CuyaDailyDatabase : RoomDatabase() {

    abstract fun catalogDao(): CatalogDao
    abstract fun learningActivityDao(): LearningActivityDao

    companion object {
        private const val DATABASE_NAME = "cuya_daily_offline.db"

        @Volatile
        private var instance: CuyaDailyDatabase? = null

        fun getInstance(context: Context): CuyaDailyDatabase =
            instance ?: synchronized(this) {
                instance ?: buildDatabase(context.applicationContext).also { instance = it }
            }

        private fun buildDatabase(appContext: Context): CuyaDailyDatabase =
            Room.databaseBuilder(
                appContext,
                CuyaDailyDatabase::class.java,
                DATABASE_NAME
            )
                .addMigrations(*DatabaseMigrations.ALL)
                .build()
    }
}
