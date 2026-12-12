package com.rooted.app.core.design

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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