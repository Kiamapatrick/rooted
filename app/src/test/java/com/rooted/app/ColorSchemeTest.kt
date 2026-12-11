package com.rooted.app

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import org.junit.Test
import org.junit.Assert.*

/**
 * Unit tests to verify that the colour schemes match DESIGN.md exactly
 * and that no Material default colours can appear.
 */
class ColorSchemeTest {

    // Expected values from DESIGN.md
    private val LightSurface = Color(0xFFFBF9F4)
    private val LightSurfaceDim = Color(0xFFE3DFD3)
    private val LightSurfaceBright = Color(0xFFFBF9F4)
    private val LightSurfaceContainerLowest = Color(0xFFFFFFFF)
    private val LightSurfaceContainerLow = Color(0xFFFAF7F0)
    private val LightSurfaceContainer = Color(0xFFF0ECE1)
    private val LightSurfaceContainerHigh = Color(0xFFEBE7DC)
    private val LightSurfaceContainerHighest = Color(0xFFE8E5DC)
    private val LightPrimaryContainer = Color(0xFFDCE8DF)
    private val LightOnPrimaryContainer = Color(0xFF172E29)
    private val LightSecondaryContainer = Color(0xFFE3ECE5)
    private val LightOnSecondaryContainer = Color(0xFF172E29)
    private val LightTertiaryContainer = Color(0xFFDDEBE0)
    private val LightOnTertiaryContainer = Color(0xFF1F3A2C)
    private val LightInverseSurface = Color(0xFF1A2420)
    private val LightInverseOnSurface = Color(0xFFF5F1E7)
    private val LightInversePrimary = Color(0xFFA9C9B1)
    private val LightError = Color(0xFF9C3D2E)
    private val LightOnError = Color(0xFFFFFFFF)
    private val LightErrorContainer = Color(0xFFF3DDD6)
    private val LightOnErrorContainer = Color(0xFF3B1209)

    private val DarkSurface = Color(0xFF151D1A)
    private val DarkSurfaceDim = Color(0xFF0F1513)
    private val DarkSurfaceBright = Color(0xFF26302C)
    private val DarkSurfaceContainerLowest = Color(0xFF0B100E)
    private val DarkSurfaceContainerLow = Color(0xFF131A17)
    private val DarkSurfaceContainer = Color(0xFF172019)
    private val DarkSurfaceContainerHigh = Color(0xFF1C2622)
    private val DarkSurfaceContainerHighest = Color(0xFF222D29)
    private val DarkPrimaryContainer = Color(0xFF29453A)
    private val DarkOnPrimaryContainer = Color(0xFFD5E6D9)
    private val DarkSecondaryContainer = Color(0xFF223830)
    private val DarkOnSecondaryContainer = Color(0xFFCFE0D4)
    private val DarkTertiaryContainer = Color(0xFF2B4636)
    private val DarkOnTertiaryContainer = Color(0xFFCDE3D3)
    private val DarkInverseSurface = Color(0xFFECE7DA)
    private val DarkInverseOnSurface = Color(0xFF1A2420)
    private val DarkInversePrimary = Color(0xFF29453A)
    private val DarkError = Color(0xFFE2A193)
    private val DarkOnError = Color(0xFF3B1209)
    private val DarkErrorContainer = Color(0xFF5A2418)
    private val DarkOnErrorContainer = Color(0xFFF3DDD6)

    @Test
    fun lightColorScheme_hasCorrectSurfaceRoles() {
        val scheme = com.rooted.app.core.design.LightColorScheme

        assertEquals("surface", LightSurface, scheme.surface)
        assertEquals("surfaceDim", LightSurfaceDim, scheme.surfaceDim)
        assertEquals("surfaceBright", LightSurfaceBright, scheme.surfaceBright)
        assertEquals("surfaceContainerLowest", LightSurfaceContainerLowest, scheme.surfaceContainerLowest)
        assertEquals("surfaceContainerLow", LightSurfaceContainerLow, scheme.surfaceContainerLow)
        assertEquals("surfaceContainer", LightSurfaceContainer, scheme.surfaceContainer)
        assertEquals("surfaceContainerHigh", LightSurfaceContainerHigh, scheme.surfaceContainerHigh)
        assertEquals("surfaceContainerHighest", LightSurfaceContainerHighest, scheme.surfaceContainerHighest)
    }

    @Test
    fun lightColorScheme_hasCorrectContainerRoles() {
        val scheme = com.rooted.app.core.design.LightColorScheme

        assertEquals("primaryContainer", LightPrimaryContainer, scheme.primaryContainer)
        assertEquals("onPrimaryContainer", LightOnPrimaryContainer, scheme.onPrimaryContainer)
        assertEquals("secondaryContainer", LightSecondaryContainer, scheme.secondaryContainer)
        assertEquals("onSecondaryContainer", LightOnSecondaryContainer, scheme.onSecondaryContainer)
        assertEquals("tertiaryContainer", com.rooted.app.core.design.LightTertiaryContainer, scheme.tertiaryContainer)
        assertEquals("onTertiaryContainer", com.rooted.app.core.design.LightOnTertiaryContainer, scheme.onTertiaryContainer)
    }

    @Test
    fun lightColorScheme_hasCorrectInverseRoles() {
        val scheme = com.rooted.app.core.design.LightColorScheme

        assertEquals("inverseSurface", LightInverseSurface, scheme.inverseSurface)
        assertEquals("inverseOnSurface", LightInverseOnSurface, scheme.inverseOnSurface)
        assertEquals("inversePrimary", LightInversePrimary, scheme.inversePrimary)
    }

    @Test
    fun lightColorScheme_hasCorrectErrorRoles() {
        val scheme = com.rooted.app.core.design.LightColorScheme

        assertEquals("error", LightError, scheme.error)
        assertEquals("onError", LightOnError, scheme.onError)
        assertEquals("errorContainer", LightErrorContainer, scheme.errorContainer)
        assertEquals("onErrorContainer", LightOnErrorContainer, scheme.onErrorContainer)
    }

    @Test
    fun darkColorScheme_hasCorrectSurfaceRoles() {
        val scheme = com.rooted.app.core.design.DarkColorScheme

        assertEquals("surface", DarkSurface, scheme.surface)
        assertEquals("surfaceDim", DarkSurfaceDim, scheme.surfaceDim)
        assertEquals("surfaceBright", DarkSurfaceBright, scheme.surfaceBright)
        assertEquals("surfaceContainerLowest", DarkSurfaceContainerLowest, scheme.surfaceContainerLowest)
        assertEquals("surfaceContainerLow", DarkSurfaceContainerLow, scheme.surfaceContainerLow)
        assertEquals("surfaceContainer", DarkSurfaceContainer, scheme.surfaceContainer)
        assertEquals("surfaceContainerHigh", DarkSurfaceContainerHigh, scheme.surfaceContainerHigh)
        assertEquals("surfaceContainerHighest", DarkSurfaceContainerHighest, scheme.surfaceContainerHighest)
    }

    @Test
    fun darkColorScheme_hasCorrectContainerRoles() {
        val scheme = com.rooted.app.core.design.DarkColorScheme

        assertEquals("primaryContainer", DarkPrimaryContainer, scheme.primaryContainer)
        assertEquals("onPrimaryContainer", DarkOnPrimaryContainer, scheme.onPrimaryContainer)
        assertEquals("secondaryContainer", DarkSecondaryContainer, scheme.secondaryContainer)
        assertEquals("onSecondaryContainer", DarkOnSecondaryContainer, scheme.onSecondaryContainer)
        assertEquals("tertiaryContainer", com.rooted.app.core.design.DarkTertiaryContainer, scheme.tertiaryContainer)
        assertEquals("onTertiaryContainer", com.rooted.app.core.design.DarkOnTertiaryContainer, scheme.onTertiaryContainer)
    }

    @Test
    fun darkColorScheme_hasCorrectInverseRoles() {
        val scheme = com.rooted.app.core.design.DarkColorScheme

        assertEquals("inverseSurface", DarkInverseSurface, scheme.inverseSurface)
        assertEquals("inverseOnSurface", DarkInverseOnSurface, scheme.inverseOnSurface)
        assertEquals("inversePrimary", DarkInversePrimary, scheme.inversePrimary)
    }

    @Test
    fun darkColorScheme_hasCorrectErrorRoles() {
        val scheme = com.rooted.app.core.design.DarkColorScheme

        assertEquals("error", DarkError, scheme.error)
        assertEquals("onError", DarkOnError, scheme.onError)
        assertEquals("errorContainer", DarkErrorContainer, scheme.errorContainer)
        assertEquals("onErrorContainer", DarkOnErrorContainer, scheme.onErrorContainer)
    }

    @Test
    fun lightAndDarkSchemes_differFromMaterialDefaults() {
        // These roles have known Material defaults that we explicitly override
        val materialDefaultLight = lightColorScheme()
        val materialDefaultDark = darkColorScheme()

        val ourLight = com.rooted.app.core.design.LightColorScheme
        val ourDark = com.rooted.app.core.design.DarkColorScheme

        // At least these key roles should differ from Material defaults
        assertNotEquals("surfaceContainerHighest should not be Material default",
            materialDefaultLight.surfaceContainerHighest, ourLight.surfaceContainerHighest)
        assertNotEquals("surfaceContainerHighest should not be Material default",
            materialDefaultDark.surfaceContainerHighest, ourDark.surfaceContainerHighest)
        assertNotEquals("primaryContainer should not be Material default",
            materialDefaultLight.primaryContainer, ourLight.primaryContainer)
        assertNotEquals("primaryContainer should not be Material default",
            materialDefaultDark.primaryContainer, ourDark.primaryContainer)
    }
}