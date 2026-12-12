package com.cuya.daily

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.cuya.daily.core.database.CuyaDailyDatabase
import com.cuya.daily.core.preferences.UserPreferencesDataStore
import com.cuya.daily.core.preferences.UserPreferencesSource
import com.cuya.daily.core.repository.OfflineLearningRepository
import com.cuya.daily.core.repository.RoomOfflineLearningRepository
import com.cuya.daily.core.seed.OfflineContentSeeder
import com.cuya.daily.feature.bookmarks.BookmarksViewModel
import com.cuya.daily.feature.challenge.ChallengeViewModel
import com.cuya.daily.feature.home.HomeViewModel
import com.cuya.daily.feature.learn.LearnViewModel
import com.cuya.daily.feature.lesson.LessonViewModel
import com.cuya.daily.feature.profile.ProfileAndSettingsViewModel
import com.cuya.daily.feature.progress.ProgressViewModel
import com.cuya.daily.ui.state.AppShellViewModel

/**
 * Lightweight manual dependency container.
 * Uses lazy initialization on applicationContext so 3 GB RAM devices avoid
 * initializing Room or DataStore before they are first requested.
 */
class CuyaDailyAppContainer(context: Context) {

    private val appContext: Context = context.applicationContext

    val database: CuyaDailyDatabase by lazy {
        CuyaDailyDatabase.getInstance(appContext)
    }

    val preferencesDataStore: UserPreferencesDataStore by lazy {
        UserPreferencesDataStore(appContext)
    }

    val preferencesSource: UserPreferencesSource
        get() = preferencesDataStore

    val contentSeeder: OfflineContentSeeder by lazy {
        OfflineContentSeeder(
            catalogDao = database.catalogDao()
        )
    }

    val offlineRepository: OfflineLearningRepository by lazy {
        RoomOfflineLearningRepository(
            catalogDao = database.catalogDao(),
            activityDao = database.learningActivityDao()
        )
    }

    fun appShellViewModelFactory(): ViewModelProvider.Factory = cuyaViewModelFactory {
        AppShellViewModel(
            preferencesSource = preferencesSource,
            contentSeeder = contentSeeder
        )
    }

    fun homeViewModelFactory(): ViewModelProvider.Factory = cuyaViewModelFactory {
        HomeViewModel(
            repository = offlineRepository,
            preferencesSource = preferencesSource
        )
    }

    fun learnViewModelFactory(): ViewModelProvider.Factory = cuyaViewModelFactory {
        LearnViewModel(
            repository = offlineRepository,
            preferencesSource = preferencesSource
        )
    }

    fun lessonViewModelFactory(
        lessonId: String,
        initialStage: com.cuya.daily.feature.lesson.LessonStage =
            com.cuya.daily.feature.lesson.LessonStage.LEARN
    ): ViewModelProvider.Factory = cuyaViewModelFactory {
        LessonViewModel(
            lessonId = lessonId,
            repository = offlineRepository,
            preferencesSource = preferencesSource,
            initialStage = initialStage
        )
    }

    fun challengeViewModelFactory(): ViewModelProvider.Factory = cuyaViewModelFactory {
        ChallengeViewModel(
            repository = offlineRepository,
            preferencesSource = preferencesSource
        )
    }

    fun progressViewModelFactory(): ViewModelProvider.Factory = cuyaViewModelFactory {
        ProgressViewModel(
            repository = offlineRepository,
            preferencesSource = preferencesSource
        )
    }

    fun bookmarksViewModelFactory(): ViewModelProvider.Factory = cuyaViewModelFactory {
        BookmarksViewModel(
            repository = offlineRepository,
            preferencesSource = preferencesSource
        )
    }

    fun profileAndSettingsViewModelFactory(): ViewModelProvider.Factory = cuyaViewModelFactory {
        ProfileAndSettingsViewModel(
            preferencesSource = preferencesSource,
            repository = offlineRepository
        )
    }
}

inline fun <reified VM : ViewModel> cuyaViewModelFactory(
    crossinline create: CreationExtras.() -> VM
): ViewModelProvider.Factory = viewModelFactory {
    initializer {
        create()
    }
}
