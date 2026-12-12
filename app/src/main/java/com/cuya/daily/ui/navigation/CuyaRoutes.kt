package com.cuya.daily.ui.navigation

import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.ui.graphics.vector.ImageVector
import com.cuya.daily.core.ui.strings.AppStrings
import com.cuya.daily.feature.lesson.LessonStage

object CuyaRoutes {
    const val HOME = "home"
    const val LEARN = "learn"
    const val CHALLENGE = "challenge"
    const val PROGRESS = "progress"
    const val PROFILE = "profile"

    const val BOOKMARKS = "bookmarks"
    const val SETTINGS = "settings"

    const val ARG_LESSON_ID = "lessonId"
    const val ARG_STAGE = "stage"
    const val LESSON_DETAIL_PATTERN = "lesson/{$ARG_LESSON_ID}?$ARG_STAGE={$ARG_STAGE}"

    fun lessonDetail(
        lessonId: String,
        stage: LessonStage = LessonStage.LEARN
    ): String = "lesson/${Uri.encode(lessonId)}?$ARG_STAGE=${stage.name}"

    val topLevelRoutes: Set<String> = setOf(
        HOME,
        LEARN,
        CHALLENGE,
        PROGRESS,
        PROFILE
    )
}

enum class BottomNavTab(
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME(
        route = CuyaRoutes.HOME,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    LEARN(
        route = CuyaRoutes.LEARN,
        selectedIcon = Icons.Filled.Explore,
        unselectedIcon = Icons.Outlined.Explore
    ),
    CHALLENGE(
        route = CuyaRoutes.CHALLENGE,
        selectedIcon = Icons.Filled.EmojiEvents,
        unselectedIcon = Icons.Outlined.EmojiEvents
    ),
    PROGRESS(
        route = CuyaRoutes.PROGRESS,
        selectedIcon = Icons.AutoMirrored.Filled.TrendingUp,
        unselectedIcon = Icons.AutoMirrored.Outlined.TrendingUp
    ),
    PROFILE(
        route = CuyaRoutes.PROFILE,
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.PersonOutline
    );

    fun label(strings: AppStrings): String = when (this) {
        HOME -> strings.navHome
        LEARN -> strings.navLearn
        CHALLENGE -> strings.navChallenge
        PROGRESS -> strings.navProgress
        PROFILE -> strings.navProfile
    }
}
