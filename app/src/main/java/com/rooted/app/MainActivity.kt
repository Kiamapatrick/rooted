package com.rooted.app

import android.graphics.Color
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rooted.app.core.design.LiterataFontFamily
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.domain.model.ThemeMode
import com.rooted.app.domain.util.AppLockState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class MainActivity : FragmentActivity() {
    private val appLockState = AppLockState()
    private var isColdStart = true

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = applicationContext as RootedApplication
        var themeModeLoaded by mutableStateOf<ThemeMode?>(null)

        splashScreen.setKeepOnScreenCondition {
            themeModeLoaded == null
        }

        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStop(owner: LifecycleOwner) {
                val appLockEnabled = runBlocking { app.container.settingsRepository.appLockEnabled.first() }
                appLockState.onEnterBackground(appLockEnabled)
            }

            override fun onStart(owner: LifecycleOwner) {
                val appLockEnabled = runBlocking { app.container.settingsRepository.appLockEnabled.first() }
                val timeout = runBlocking { app.container.settingsRepository.lockTimeout.first() }
                appLockState.onEnterForeground(appLockEnabled, timeout, isColdStart)
                isColdStart = false
            }
        })

        setContent {
            val themeMode: ThemeMode? by app.container.settingsRepository.themeMode
                .collectAsStateWithLifecycle(initialValue = null)

            val hideInRecents by app.container.settingsRepository.hideInRecents
                .collectAsStateWithLifecycle(initialValue = false)

            DisposableEffect(hideInRecents) {
                if (hideInRecents) {
                    window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
                onDispose {}
            }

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
                    var locked by rememberSaveable { mutableStateOf(appLockState.isLocked) }

                    LaunchedEffect(Unit) {
                        val appLockEnabled = app.container.settingsRepository.appLockEnabled.first()
                        if (appLockEnabled) {
                            val biometricManager = BiometricManager.from(this@MainActivity)
                            val canAuth = biometricManager.canAuthenticate(
                                BiometricManager.Authenticators.BIOMETRIC_WEAK or
                                BiometricManager.Authenticators.DEVICE_CREDENTIAL
                            )
                            if (canAuth != BiometricManager.BIOMETRIC_SUCCESS) {
                                app.container.settingsRepository.setAppLockEnabled(false)
                                appLockState.unlock()
                                locked = false
                            } else if (appLockState.isLocked) {
                                showBiometricPrompt(
                                    activity = this@MainActivity,
                                    onSuccess = {
                                        appLockState.unlock()
                                        locked = false
                                    },
                                    onError = {}
                                )
                            }
                        }
                    }

                    if (locked) {
                        LockScreen(
                            onUnlockClick = {
                                showBiometricPrompt(
                                    activity = this@MainActivity,
                                    onSuccess = {
                                        appLockState.unlock()
                                        locked = false
                                    },
                                    onError = {}
                                )
                            }
                        )
                    } else {
                        RootedApp()
                    }
                }
            }
        }
    }

    fun promptBiometricForEnabling(onSuccess: () -> Unit, onError: () -> Unit) {
        val biometricManager = BiometricManager.from(this)
        val canAuth = biometricManager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_WEAK or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL
        )
        if (canAuth != BiometricManager.BIOMETRIC_SUCCESS) {
            onError()
            return
        }

        showBiometricPrompt(
            activity = this,
            onSuccess = onSuccess,
            onError = onError
        )
    }

    private fun showBiometricPrompt(
        activity: FragmentActivity,
        onSuccess: () -> Unit,
        onError: () -> Unit
    ) {
        val executor = ContextCompat.getMainExecutor(activity)
        val biometricPrompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    onSuccess()
                }
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    onError()
                }
                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                }
            }
        )

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock Rooted")
            .setSubtitle("Confirm your identity to continue")
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_WEAK or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
            .build()

        try {
            biometricPrompt.authenticate(promptInfo)
        } catch (e: Exception) {
            onError()
        }
    }
}

@Composable
fun LockScreen(
    onUnlockClick: () -> Unit
) {
    LaunchedEffect(Unit) {
        onUnlockClick()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Rooted",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = LiterataFontFamily,
                    fontStyle = FontStyle.Italic
                ),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(24.dp))
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(2.dp)
                    .background(RootedTheme.colors.accent)
            )
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = "Unlock",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable(onClick = onUnlockClick)
            )
        }
    }
}
