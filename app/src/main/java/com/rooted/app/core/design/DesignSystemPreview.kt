package com.rooted.app.core.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Preview(name = "Design System Light", showBackground = true, showSystemUi = true)
@Composable
fun DesignSystemPreviewLight() {
    DesignSystemPreviewContent(darkTheme = false)
}

@Preview(name = "Design System Dark", showBackground = true, showSystemUi = true)
@Composable
fun DesignSystemPreviewDark() {
    DesignSystemPreviewContent(darkTheme = true)
}

@Composable
fun DesignSystemPreviewContent(darkTheme: Boolean) {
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
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                ColourSection("Light Colours", darkTheme = false)
                ColourSection("Dark Colours", darkTheme = true)
                TypographySection(rootedTypography)
                SpacingSection()
                ShapeSection()
            }
        }
    }
}

@Composable
fun ColourSection(title: String, darkTheme: Boolean) {
    val cs = if (darkTheme) DarkColorScheme else LightColorScheme
    val rc = if (darkTheme) DarkRootedColors else LightRootedColors

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = title, style = MaterialTheme.typography.titleLarge)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ColourSwatch("Background", cs.background)
            ColourSwatch("Surface", cs.surface)
            ColourSwatch("Surface Variant", cs.surfaceVariant)
            ColourSwatch("Surface Raised", rc.surfaceRaised)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ColourSwatch("Primary", cs.primary, cs.onPrimary)
            ColourSwatch("Secondary", cs.secondary, cs.onSecondary)
            ColourSwatch("Tertiary", cs.tertiary, cs.onTertiary)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ColourSwatch("Accent", rc.accent)
            ColourSwatch("Accent Text", rc.accentText)
            ColourSwatch("Outline", cs.outline)
            ColourSwatch("Outline Variant", cs.outlineVariant)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ColourSwatch("Text Primary", cs.onBackground)
            ColourSwatch("Text Secondary", rc.textSecondary)
        }
    }
}

@Composable
fun ColourSwatch(name: String, color: Color, onColor: Color? = null) {
    val textColor = onColor ?: Color.Black
    Card(
        modifier = Modifier
            .fillMaxWidth(0.23f)
            .size(64.dp)
            .background(color)
    ) {
        Text(
            text = name,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        )
    }
}

@Composable
fun TypographySection(rootedTypography: RootedTypography) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Typography", style = MaterialTheme.typography.titleLarge)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TextSample("Display Counter", rootedTypography.displayCounter)
            TextSample("Headline (Page Title)", MaterialTheme.typography.headlineLarge)
            TextSample("Title (Section)", MaterialTheme.typography.titleLarge)
            TextSample("Label (Eyebrow)", rootedTypography.label)
            TextSample("Body", MaterialTheme.typography.bodyLarge)
            TextSample("Body Small", MaterialTheme.typography.bodySmall)
            TextSample("Scripture", rootedTypography.scripture)
            TextSample("Scripture Reference", rootedTypography.scriptureReference)
            TextSample("Prayer", rootedTypography.prayer)
            TextSample("Button", rootedTypography.button)
        }
    }
}

@Composable
fun TextSample(label: String, style: androidx.compose.ui.text.TextStyle) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
            modifier = Modifier.width(140.dp)
        )
        Text(
            text = "The quick brown fox jumps over the lazy dog",
            style = style,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun SpacingSection() {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = "Spacing Scale", style = MaterialTheme.typography.titleLarge)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SpacingBox("xs", RootedSpacing.xs)
            SpacingBox("sm", RootedSpacing.sm)
            SpacingBox("md", RootedSpacing.md)
            SpacingBox("lg", RootedSpacing.lg)
            SpacingBox("xl", RootedSpacing.xl)
            SpacingBox("xxl", RootedSpacing.xxl)
            SpacingBox("xxxl", RootedSpacing.xxxl)
            SpacingBox("xxxxl", RootedSpacing.xxxxl)
        }
    }
}

@Composable
fun SpacingBox(name: String, value: androidx.compose.ui.unit.Dp) {
    Column(
        modifier = Modifier
            .width(60.dp)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 0.dp, bottom = 0.dp)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .height(value)
        )
        Text(text = name, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
        Text(text = value.toString(), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
    }
}

@Composable
fun ShapeSection() {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = "Shapes", style = MaterialTheme.typography.titleLarge)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ShapeBox("Default (4dp)", RootedShape.default)
            ShapeBox("Button (12dp)", RootedShape.button)
            ShapeBox("Card (8dp)", RootedShape.card)
            ShapeBox("Bottom Sheet (24dp top)", RootedShape.bottomSheet)
        }
    }
}

@Composable
fun ShapeBox(name: String, shape: androidx.compose.foundation.shape.CornerBasedShape) {
    Column(
        modifier = Modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, shape)
        )
        Text(text = name, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
    }
}