package com.example.rooted.core.design

import androidx.compose.ui.graphics.Color

// Forest green: #172E29
val ForestGreen = Color(0xFF172E29)
// Deep green: #29453A
val DeepGreen = Color(0xFF29453A)
// Sage: #6D9879
val Sage = Color(0xFF6D9879)
// Muted gold: #D7B982
val MutedGold = Color(0xFFD7B982)
// Warm ivory: #F5F1E7
val WarmIvory = Color(0xFFF5F1E7)
// Neutral: #E8E5DC
val Neutral = Color(0xFFE8E5DC)
// White: #FFFFFF
val PureWhite = Color(0xFFFFFFFF)

// Light theme color scheme
val LightColorScheme = androidx.compose.material3.lightColorScheme(
    primary = ForestGreen,
    onPrimary = PureWhite,
    primaryContainer = Sage,
    onPrimaryContainer = ForestGreen,
    secondary = DeepGreen,
    onSecondary = PureWhite,
    secondaryContainer = Sage.copy(alpha = 0.2f),
    onSecondaryContainer = DeepGreen,
    tertiary = MutedGold,
    onTertiary = ForestGreen,
    tertiaryContainer = MutedGold.copy(alpha = 0.2f),
    onTertiaryContainer = ForestGreen,
    background = WarmIvory,
    onBackground = ForestGreen,
    surface = PureWhite,
    onSurface = ForestGreen,
    surfaceVariant = Neutral,
    onSurfaceVariant = DeepGreen,
    outline = Sage.copy(alpha = 0.5f),
    outlineVariant = Sage.copy(alpha = 0.3f),
    inverseSurface = ForestGreen,
    inverseOnSurface = WarmIvory,
    inversePrimary = Sage,
    surfaceTint = ForestGreen,
    scrim = Color.Black,
)

// Dark theme color scheme
val DarkColorScheme = androidx.compose.material3.darkColorScheme(
    primary = Sage,
    onPrimary = ForestGreen,
    primaryContainer = DeepGreen,
    onPrimaryContainer = WarmIvory,
    secondary = Sage.copy(alpha = 0.8f),
    onSecondary = ForestGreen,
    secondaryContainer = DeepGreen,
    onSecondaryContainer = WarmIvory,
    tertiary = MutedGold,
    onTertiary = ForestGreen,
    tertiaryContainer = DeepGreen.copy(alpha = 0.3f),
    onTertiaryContainer = WarmIvory,
    background = ForestGreen,
    onBackground = WarmIvory,
    surface = DeepGreen,
    onSurface = WarmIvory,
    surfaceVariant = DeepGreen.copy(alpha = 0.8f),
    onSurfaceVariant = Sage,
    outline = Sage.copy(alpha = 0.4f),
    outlineVariant = Sage.copy(alpha = 0.2f),
    inverseSurface = WarmIvory,
    inverseOnSurface = ForestGreen,
    inversePrimary = ForestGreen,
    surfaceTint = Sage,
    scrim = Color.Black,
)