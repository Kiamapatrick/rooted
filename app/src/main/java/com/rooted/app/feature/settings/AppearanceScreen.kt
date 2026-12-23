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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rooted.app.core.design.RootedGroupedCard
import com.rooted.app.core.design.RootedLargeTopBar
import com.rooted.app.core.design.RootedSegmentedControl
import com.rooted.app.core.design.RootedSpacing
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.domain.model.ThemeMode

@Composable
fun AppearanceScreen(
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AppearanceScreenContent(
        themeMode = uiState.themeMode,
        onThemeModeSelected = { mode -> viewModel.setThemeMode(mode) },
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppearanceScreenContent(
    themeMode: ThemeMode,
    onThemeModeSelected: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val description = when (themeMode) {
        ThemeMode.System -> "Follows your device display setting."
        ThemeMode.Light -> "Always uses the warm ivory light theme."
        ThemeMode.Dark -> "Always uses the hand-tuned dark theme."
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .nestedScroll(scrollBehavior.nestedScrollConnection)
    ) {
        RootedLargeTopBar(
            title = "Appearance",
            scrollBehavior = scrollBehavior
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = RootedSpacing.screenHorizontal),
            verticalArrangement = Arrangement.spacedBy(RootedSpacing.xl)
        ) {
            RootedGroupedCard(
                header = "Theme",
                footer = description
            ) {
                RootedSegmentedControl(
                    options = ThemeMode.values().toList(),
                    selectedOption = themeMode,
                    onOptionSelected = onThemeModeSelected,
                    labelProvider = { mode ->
                        when (mode) {
                            ThemeMode.System -> "System"
                            ThemeMode.Light -> "Light"
                            ThemeMode.Dark -> "Dark"
                        }
                    },
                    modifier = Modifier.padding(RootedSpacing.lg)
                )
            }

            Spacer(modifier = Modifier.height(RootedSpacing.xl))
        }
    }
}

@Preview(name = "Appearance Light", showBackground = true)
@Composable
fun AppearanceScreenPreview() {
    RootedTheme(darkTheme = false) {
        AppearanceScreenContent(
            themeMode = ThemeMode.System,
            onThemeModeSelected = {}
        )
    }
}

@Preview(name = "Appearance Dark", showBackground = true)
@Composable
fun AppearanceScreenDarkPreview() {
    RootedTheme(darkTheme = true) {
        AppearanceScreenContent(
            themeMode = ThemeMode.Dark,
            onThemeModeSelected = {}
        )
    }
}
