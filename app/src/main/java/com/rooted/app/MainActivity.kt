package com.rooted.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.domain.model.ThemeMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = applicationContext as RootedApplication
        var themeModeLoaded by mutableStateOf<ThemeMode?>(null)

        lifecycleScope.launch {
            themeModeLoaded = app.container.settingsRepository.themeMode.first()
        }

        splashScreen.setKeepOnScreenCondition {
            themeModeLoaded == null
        }

        setContent {
            val themeMode by app.container.settingsRepository.themeMode.collectAsStateWithLifecycle(initialValue = themeModeLoaded ?: ThemeMode.System)
            themeModeLoaded = themeMode

            val darkTheme = when (themeMode) {
                ThemeMode.System -> isSystemInDarkTheme()
                ThemeMode.Light -> false
                ThemeMode.Dark -> true
            }
            RootedTheme(darkTheme = darkTheme) {
                RootedApp()
            }
        }
    }
}