package com.cuya.daily

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cuya.daily.core.model.ThemeMode
import com.cuya.daily.core.ui.theme.CuyaDailyTheme
import com.cuya.daily.ui.CuyaDailyApp
import com.cuya.daily.ui.state.AppShellViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as CuyaDailyApplication).container

        setContent {
            val appShellViewModel: AppShellViewModel = viewModel(
                factory = container.appShellViewModelFactory()
            )
            val shellState by appShellViewModel.uiState.collectAsStateWithLifecycle()
            val prefs = shellState.preferences

            val useDarkTheme = when (prefs.themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            LaunchedEffect(useDarkTheme) {
                val api23DarkScrim = Color.argb(0x80, 0x1B, 0x1B, 0x1B)
                enableEdgeToEdge(
                    statusBarStyle = if (useDarkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, api23DarkScrim)
                    },
                    navigationBarStyle = if (useDarkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, api23DarkScrim)
                    }
                )
            }

            CuyaDailyTheme(
                themeMode = prefs.themeMode,
                language = prefs.language,
                readerFontScale = prefs.readerFontScale
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CuyaDailyApp(
                        container = container,
                        appShellViewModel = appShellViewModel,
                        shellState = shellState,
                        modifier = Modifier.safeDrawingPadding()
                    )
                }
            }
        }
    }
}
