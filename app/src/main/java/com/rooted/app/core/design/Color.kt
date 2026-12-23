package com.rooted.app.core.design

import androidx.compose.runtime.CompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Light theme colors (from DESIGN.md)
val LightBackground = Color(0xFFF5F1E7)        // warm ivory
val LightSurface = Color(0xFFFBF9F4)
val LightSurfaceRaised = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFE8E5DC)
val LightSurfaceDim = Color(0xFFE3DFD3)
val LightSurfaceBright = Color(0xFFFBF9F4)
val LightSurfaceContainerLowest = Color(0xFFFFFFFF)
val LightSurfaceContainerLow = Color(0xFFFAF7F0)
val LightSurfaceContainer = Color(0xFFF0ECE1)
val LightSurfaceContainerHigh = Color(0xFFEBE7DC)
val LightSurfaceContainerHighest = Color(0xFFE8E5DC)
val LightPrimary = Color(0xFF172E29)           // forest
val LightOnPrimary = Color(0xFFF5F1E7)
val LightPrimaryContainer = Color(0xFFDCE8DF)  // muted sage
val LightOnPrimaryContainer = Color(0xFF172E29)
val LightSecondary = Color(0xFF29453A)         // deep green
val LightOnSecondary = Color(0xFFF5F1E7)
val LightSecondaryContainer = Color(0xFFE3ECE5)
val LightOnSecondaryContainer = Color(0xFF172E29)
val LightTertiary = Color(0xFF6D9879)          // sage
val LightOnTertiary = Color(0xFFF5F1E7)
val LightTertiaryContainer = Color(0xFFDDEBE0)
val LightOnTertiaryContainer = Color(0xFF1F3A2C)
val LightAccent = Color(0xFFD7B982)            // gold
val LightAccentText = Color(0xFF7A5F2E)        // darker gold
val LightTextPrimary = Color(0xFF1A2420)
val LightTextSecondary = Color(0xFF5B6660)
val LightOutline = Color(0xFFD6D1C4)
val LightInverseSurface = Color(0xFF1A2420)
val LightInverseOnSurface = Color(0xFFF5F1E7)
val LightInversePrimary = Color(0xFFA9C9B1)
val LightError = Color(0xFF9C3D2E)
val LightOnError = Color(0xFFFFFFFF)
val LightErrorContainer = Color(0xFFF3DDD6)
val LightOnErrorContainer = Color(0xFF3B1209)

// Dark theme colors (from DESIGN.md, hand-tuned)
val DarkBackground = Color(0xFF0F1513)
val DarkSurface = Color(0xFF151D1A)
val DarkSurfaceRaised = Color(0xFF1C2622)
val DarkSurfaceVariant = Color(0xFF1E2824)
val DarkSurfaceDim = Color(0xFF0F1513)
val DarkSurfaceBright = Color(0xFF26302C)
val DarkSurfaceContainerLowest = Color(0xFF0B100E)
val DarkSurfaceContainerLow = Color(0xFF131A17)
val DarkSurfaceContainer = Color(0xFF172019)
val DarkSurfaceContainerHigh = Color(0xFF1C2622)
val DarkSurfaceContainerHighest = Color(0xFF222D29)
val DarkPrimary = Color(0xFFA9C9B1)            // light sage
val DarkOnPrimary = Color(0xFF0F1513)
val DarkPrimaryContainer = Color(0xFF29453A)
val DarkOnPrimaryContainer = Color(0xFFD5E6D9)
val DarkSecondary = Color(0xFF6D9879)          // sage
val DarkOnSecondary = Color(0xFF0F1513)
val DarkSecondaryContainer = Color(0xFF223830)
val DarkOnSecondaryContainer = Color(0xFFCFE0D4)
val DarkTertiary = Color(0xFF8FB39A)
val DarkOnTertiary = Color(0xFF0F1513)
val DarkTertiaryContainer = Color(0xFF2B4636)
val DarkOnTertiaryContainer = Color(0xFFCDE3D3)
val DarkAccent = Color(0xFFD7B982)             // gold
val DarkAccentText = Color(0xFFD7B982)
val DarkTextPrimary = Color(0xFFECE7DA)
val DarkTextSecondary = Color(0xFFA7ADA4)
val DarkOutline = Color(0xFF2C3833)
val DarkInverseSurface = Color(0xFFECE7DA)
val DarkInverseOnSurface = Color(0xFF1A2420)
val DarkInversePrimary = Color(0xFF29453A)
val DarkError = Color(0xFFE2A193)
val DarkOnError = Color(0xFF3B1209)
val DarkErrorContainer = Color(0xFF5A2418)
val DarkOnErrorContainer = Color(0xFFF3DDD6)

// Light theme color scheme - ALL parameters explicit
val LightColorScheme = androidx.compose.material3.lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightOutline,
    outlineVariant = LightOutline.copy(alpha = 0.5f),
    inverseSurface = LightTextPrimary,
    inverseOnSurface = LightBackground,
    inversePrimary = LightInversePrimary,
    surfaceTint = LightSurface,
    surfaceDim = LightSurfaceDim,
    surfaceBright = LightSurfaceBright,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
    scrim = Color.Black,
)

// Dark theme color scheme - ALL parameters explicit
val DarkColorScheme = androidx.compose.material3.darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkOutline,
    outlineVariant = DarkOutline.copy(alpha = 0.5f),
    inverseSurface = DarkTextPrimary,
    inverseOnSurface = LightTextPrimary,
    inversePrimary = DarkInversePrimary,
    surfaceTint = DarkSurface,
    surfaceDim = DarkSurfaceDim,
    surfaceBright = DarkSurfaceBright,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    scrim = Color.Black,
)

// Extra tokens not in Material 3 ColorScheme
data class RootedColors(
    val accent: Color,
    val accentText: Color,
    val textSecondary: Color,
    val surfaceRaised: Color,
    val nowContainer: Color,
    val nowContent: Color,
    val nowAccent: Color,
    val nowTrack: Color,
    val nowButtonContainer: Color,
    val nowButtonContent: Color,
    val coverageRead: Color,
    val coverageRecalled: Color,
    val coveragePractised: Color,
    val segmentSelected: Color,
    val segmentSelectedContent: Color,
)

val LightRootedColors = RootedColors(
    accent = LightAccent,
    accentText = LightAccentText,
    textSecondary = LightTextSecondary,
    surfaceRaised = LightSurfaceRaised,
    nowContainer = LightPrimary,
    nowContent = LightBackground,
    nowAccent = LightAccent,
    nowTrack = LightSecondary,
    nowButtonContainer = LightBackground,
    nowButtonContent = LightPrimary,
    coverageRead = Color(0xFFA9C9B1),
    coverageRecalled = Color(0xFF6D9879),
    coveragePractised = Color(0xFF172E29),
    segmentSelected = Color(0xFFFFFFFF),
    segmentSelectedContent = Color(0xFF172E29),
)

val DarkRootedColors = RootedColors(
    accent = DarkAccent,
    accentText = DarkAccentText,
    textSecondary = DarkTextSecondary,
    surfaceRaised = DarkSurfaceRaised,
    nowContainer = Color(0xFF243B32),
    nowContent = DarkTextPrimary,
    nowAccent = DarkAccent,
    nowTrack = Color(0xFF172E29),
    nowButtonContainer = DarkTextPrimary,
    nowButtonContent = LightPrimary,
    coverageRead = Color(0xFF4A6B57),
    coverageRecalled = Color(0xFF7CA589),
    coveragePractised = Color(0xFFC5DACB),
    segmentSelected = Color(0xFF29453A),
    segmentSelectedContent = Color(0xFFD5E6D9),
)

val LocalRootedColors = staticCompositionLocalOf { LightRootedColors }