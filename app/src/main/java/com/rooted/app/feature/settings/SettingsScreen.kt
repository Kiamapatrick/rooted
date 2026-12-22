package com.rooted.app.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.tooling.preview.Preview
import com.rooted.app.core.design.RootedGroupedCard
import com.rooted.app.core.design.RootedLargeTopBar
import com.rooted.app.core.design.RootedListRow
import com.rooted.app.core.design.RootedSpacing
import com.rooted.app.core.design.RootedTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    onRemindersClick: () -> Unit = {},
    onAppearanceClick: () -> Unit = {},
    onNutritionGoalsClick: () -> Unit = {},
    onPrivacyClick: () -> Unit = {}
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .nestedScroll(scrollBehavior.nestedScrollConnection)
    ) {
        RootedLargeTopBar(
            title = "Settings",
            scrollBehavior = scrollBehavior
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = RootedSpacing.screenHorizontal),
            verticalArrangement = Arrangement.spacedBy(RootedSpacing.xl)
        ) {
            RootedGroupedCard(header = "Preferences") {
                RootedListRow(
                    title = "Reminders",
                    supporting = "Study alarms and reminders",
                    showChevron = true,
                    onClick = onRemindersClick
                )
                RootedListRow(
                    title = "Appearance",
                    supporting = "Dark mode, light mode, and theme preferences",
                    showChevron = true,
                    onClick = onAppearanceClick
                )
                RootedListRow(
                    title = "Nutrition goals",
                    supporting = "Protein goal and water intake target",
                    showChevron = true,
                    showDivider = false,
                    onClick = onNutritionGoalsClick
                )
            }

            RootedGroupedCard(header = "Security and data") {
                RootedListRow(
                    title = "Privacy",
                    supporting = "App lock, biometric security, and recent apps protection",
                    showChevron = true,
                    onClick = onPrivacyClick
                )
                RootedListRow(
                    title = "Privacy & Data",
                    supporting = "Local-only storage, export, and delete options",
                    showChevron = false,
                    showDivider = false,
                    onClick = null
                )
            }

            RootedGroupedCard(header = "About") {
                RootedListRow(
                    title = "About",
                    supporting = "Rooted v1.0 — Fall. Rise. Keep growing.",
                    showChevron = false,
                    showDivider = false,
                    onClick = null
                )
            }

            Spacer(modifier = Modifier.height(RootedSpacing.xl))
        }
    }
}

@Preview(name = "Settings Light", showBackground = true)
@Composable
fun SettingsScreenPreview() {
    RootedTheme(darkTheme = false) {
        SettingsScreen()
    }
}

@Preview(name = "Settings Dark", showBackground = true)
@Composable
fun SettingsScreenDarkPreview() {
    RootedTheme(darkTheme = true) {
        SettingsScreen()
    }
}
