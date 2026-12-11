package com.rooted.app.core.design

import androidx.compose.runtime.CompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Light theme colors (from DESIGN.md)
val LightBackground = Color(0xFFF5F1E7)        // warm ivory
val LightSurface = Color(0xFFFBF9F4)
val LightSurfaceRaised = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFE8E5DC)
val LightPrimary = Color(0xFF172E29)           // forest
val LightOnPrimary = Color(0xFFF5F1E7)
val LightSecondary = Color(0xFF29453A)         // deep green
val LightOnSecondary = Color(0xFFF5F1E7)
val LightTertiary = Color(0xFF6D9879)          // sage
val LightAccent = Color(0xFFD7B982)            // gold
val LightAccentText = Color(0xFF7A5F2E)        // darker gold
val LightTextPrimary = Color(0xFF1A2420)
val LightTextSecondary = Color(0xFF5B6660)
val LightOutline = Color(0xFFD6D1C4)

// Dark theme colors (from DESIGN.md, hand-tuned)
val DarkBackground = Color(0xFF0F1513)
val DarkSurface = Color(0xFF151D1A)
val DarkSurfaceRaised = Color(0xFF1C2622)
val DarkSurfaceVariant = Color(0xFF1E2824)
val DarkPrimary = Color(0xFFA9C9B1)            // light sage
val DarkOnPrimary = Color(0xFF0F1513)
val DarkSecondary = Color(0xFF6D9879)          // sage
val DarkTertiary = Color(0xFF8FB39A)
val DarkAccent = Color(0xFFD7B982)             // gold
val DarkAccentText = Color(0xFFD7B982)
val DarkTextPrimary = Color(0xFFECE7DA)
val DarkTextSecondary = Color(0xFFA7ADA4)
val DarkOutline = Color(0xFF2C3833)

// Light theme color scheme
val LightColorScheme = androidx.compose.material3.lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightTertiary,
    onPrimaryContainer = LightPrimary,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightTertiary.copy(alpha = 0.2f),
    onSecondaryContainer = LightSecondary,
    tertiary = LightAccent,
    onTertiary = LightPrimary,
    tertiaryContainer = LightAccent.copy(alpha = 0.2f),
    onTertiaryContainer = LightPrimary,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightOutline,
    outlineVariant = LightOutline.copy(alpha = 0.5f),
    inverseSurface = DarkBackground,
    inverseOnSurface = DarkTextPrimary,
    inversePrimary = LightTertiary,
    surfaceTint = LightPrimary,
    scrim = Color.Black,
)

// Dark theme color scheme
val DarkColorScheme = androidx.compose.material3.darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkSecondary,
    onPrimaryContainer = DarkBackground,
    secondary = DarkSecondary,
    onSecondary = DarkOnPrimary,
    secondaryContainer = DarkSecondary.copy(alpha = 0.2f),
    onSecondaryContainer = DarkBackground,
    tertiary = DarkAccent,
    onTertiary = DarkOnPrimary,
    tertiaryContainer = DarkSecondary.copy(alpha = 0.3f),
    onTertiaryContainer = DarkBackground,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkOutline,
    outlineVariant = DarkOutline.copy(alpha = 0.5f),
    inverseSurface = LightBackground,
    inverseOnSurface = LightTextPrimary,
    inversePrimary = DarkPrimary,
    surfaceTint = DarkPrimary,
    scrim = Color.Black,
)

// Extra tokens not in Material 3 ColorScheme
data class RootedColors(
    val accent: Color,
    val accentText: Color,
    val textSecondary: Color,
    val surfaceRaised: Color,
)

val LightRootedColors = RootedColors(
    accent = LightAccent,
    accentText = LightAccentText,
    textSecondary = LightTextSecondary,
    surfaceRaised = LightSurfaceRaised,
)

val DarkRootedColors = RootedColors(
    accent = DarkAccent,
    accentText = DarkAccentText,
    textSecondary = DarkTextSecondary,
    surfaceRaised = DarkSurfaceRaised,
)

val LocalRootedColors = staticCompositionLocalOf { LightRootedColors }