package com.rooted.app.core.design

import android.app.Activity
import android.os.Build
import android.view.Window
import android.view.WindowInsetsController
import androidx.annotation.RequiresApi
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView

@Composable
fun RootedTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val rootedColors = if (darkTheme) DarkRootedColors else LightRootedColors
    val rootedTypography = if (darkTheme) DarkRootedTypography else LightRootedTypography

    // Configure edge-to-edge with correct status bar / nav bar colors
    val context = LocalContext.current
    val activity = context as? Activity
    val window = activity?.window
    window?.let { configureWindow(it, darkTheme) }

    CompositionLocalProvider(
        LocalRootedColors provides rootedColors,
        LocalRootedTypography provides rootedTypography,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = RootedShapes,
            content = content
        )
    }
}

private fun configureWindow(window: Window, darkTheme: Boolean) {
    val attrs = window.attributes
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        // LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES = 1
        attrs.layoutInDisplayCutoutMode = 1
    }
    window.attributes = attrs

    window.decorView.systemUiVisibility = 0

    val controller = window.insetsController ?: return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        try {
            val methodStatus = WindowInsetsController::class.java.getMethod("setAppearanceLightStatusBars", Boolean::class.java)
            methodStatus.invoke(controller, !darkTheme)
            val methodNav = WindowInsetsController::class.java.getMethod("setAppearanceLightNavigationBars", Boolean::class.java)
            methodNav.invoke(controller, !darkTheme)
        } catch (e: Exception) {
            // Ignore if methods not available
        }
    }

    window.statusBarColor = 0
    window.navigationBarColor = 0
}

// Accessors for screens: RootedTheme.colors, RootedTheme.type, RootedTheme.spacing
object RootedTheme {
    val colors: RootedColors
        @Composable
        get() = LocalRootedColors.current

    val type: RootedTypography
        @Composable
        get() = LocalRootedTypography.current

    val spacing: RootedSpacing
        @Composable
        get() = RootedSpacing
}