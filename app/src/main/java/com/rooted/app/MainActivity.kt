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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rooted.app.core.design.LiterataFontFamily
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.domain.model.ThemeMode
import com.rooted.app.domain.util.LockState

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = applicationContext as RootedApplication
        var themeModeLoaded by mutableStateOf<ThemeMode?>(null)

        splashScreen.setKeepOnScreenCondition {
            themeModeLoaded == null || app.container.appLockState.lockState.value is LockState.Loading
        }

        setContent {
            val themeMode: ThemeMode? by app.container.settingsRepository.themeMode
                .collectAsStateWithLifecycle(initialValue = null)

            val hideInRecents by app.container.settingsRepository.hideInRecents
                .collectAsStateWithLifecycle(initialValue = false)

            val lockState by app.container.appLockState.lockState
                .collectAsStateWithLifecycle()

            DisposableEffect(hideInRecents) {
                if (hideInRecents) {
                    window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
                onDispose {}
            }

            val loadedMode = themeMode
            LaunchedEffect(loadedMode, lockState) {
                if (loadedMode != null && lockState !is LockState.Loading) {
                    themeModeLoaded = loadedMode
                }
            }

            if (loadedMode != null && lockState !is LockState.Loading) {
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
                    LaunchedEffect(lockState) {
                        if (lockState is LockState.Locked && !app.container.appLockState.authInProgress) {
                            showBiometricPrompt(
                                activity = this@MainActivity,
                                onSuccess = {
                                    app.container.appLockState.unlock()
                                },
                                onError = {
                                    app.container.appLockState.authInProgress = false
                                }
                            )
                        }
                    }

                    if (lockState is LockState.Locked) {
                        LockScreen(
                            onUnlockClick = {
                                if (!app.container.appLockState.authInProgress) {
                                    showBiometricPrompt(
                                        activity = this@MainActivity,
                                        onSuccess = {
                                            app.container.appLockState.unlock()
                                        },
                                        onError = {
                                            app.container.appLockState.authInProgress = false
                                        }
                                    )
                                }
                            }
                        )
                    } else if (lockState is LockState.Unlocked) {
                        RootedApp()
                    } else {
                        Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val app = applicationContext as RootedApplication
        if (app.container.appLockState.lockState.value is LockState.Locked && !app.container.appLockState.authInProgress) {
            showBiometricPrompt(
                activity = this,
                onSuccess = {
                    app.container.appLockState.unlock()
                },
                onError = {
                    app.container.appLockState.authInProgress = false
                }
            )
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
        val app = applicationContext as RootedApplication
        if (app.container.appLockState.authInProgress) return
        app.container.appLockState.authInProgress = true

        val executor = ContextCompat.getMainExecutor(activity)
        val biometricPrompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    app.container.appLockState.authInProgress = false
                    onSuccess()
                }
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    app.container.appLockState.authInProgress = false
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
        } catch (exception: Exception) {
            app.container.appLockState.authInProgress = false
            onError()
        }
    }
}

@Composable
fun LockScreen(
    onUnlockClick: () -> Unit
) {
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
