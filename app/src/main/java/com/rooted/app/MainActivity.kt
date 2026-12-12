package com.rooted.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.domain.model.ThemeMode

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = applicationContext as RootedApplication
        var themeModeLoaded by mutableStateOf<ThemeMode?>(null)

        splashScreen.setKeepOnScreenCondition {
            themeModeLoaded == null
        }

        setContent {
            val themeMode: ThemeMode? by app.container.settingsRepository.themeMode
                .collectAsStateWithLifecycle(initialValue = null)

            val loadedMode = themeMode
            if (loadedMode != null) {
                themeModeLoaded = loadedMode
                val darkTheme = when (loadedMode) {
                    ThemeMode.System -> isSystemInDarkTheme()
                    ThemeMode.Light -> false
                    ThemeMode.Dark -> true
                }

                DisposableEffect(darkTheme) {
                    enableEdgeToEdge(
                        statusBarStyle = if (darkTheme) {
                            SystemBarStyle.dark(Color.TRANSPARENT)
                        } else {
                            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                        },
                        navigationBarStyle = if (darkTheme) {
                            SystemBarStyle.dark(Color.TRANSPARENT)
                        } else {
                            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                        }
                    )
                    onDispose {}
                }

                RootedTheme(darkTheme = darkTheme) {
                    RootedApp()
                }
            }
        }
    }
}