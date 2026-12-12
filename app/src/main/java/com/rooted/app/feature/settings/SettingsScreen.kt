package com.rooted.app.feature.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rooted.app.R
import com.rooted.app.core.design.ContentRow
import com.rooted.app.core.design.RootedSpacing
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.core.design.ScreenHeader

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onAppearanceClick: () -> Unit = {},
    onNutritionGoalsClick: () -> Unit = {},
    onPrivacyClick: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = RootedSpacing.screenHorizontal)
    ) {
        ScreenHeader(
            overline = "SETTINGS",
            title = "Settings",
            leading = {
                IconButton(onClick = onBack) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_back),
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        )

        ContentRow(
            title = "Reminders",
            supporting = "Daily prayer, workout, and journal notifications",
            showChevron = true,
            onClick = {}
        )
        ContentRow(
            title = "Appearance",
            supporting = "Dark mode, light mode, and theme preferences",
            showChevron = true,
            onClick = onAppearanceClick
        )
        ContentRow(
            title = "Privacy",
            supporting = "App lock, biometric security, and recent apps protection",
            showChevron = true,
            onClick = onPrivacyClick
        )
        ContentRow(
            title = "Nutrition goals",
            supporting = "Protein goal and water intake target",
            showChevron = true,
            onClick = onNutritionGoalsClick
        )
        ContentRow(
            title = "Privacy & Data",
            supporting = "Local-only storage, export, and delete options",
            showChevron = true,
            onClick = {}
        )
        ContentRow(
            title = "About",
            supporting = "Rooted v1.0 — Fall. Rise. Keep growing.",
            showChevron = true,
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    RootedTheme {
        SettingsScreen(onBack = {})
    }
}
