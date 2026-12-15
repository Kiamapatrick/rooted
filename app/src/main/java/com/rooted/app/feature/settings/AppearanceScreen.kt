package com.rooted.app.feature.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rooted.app.core.design.ContentRow
import com.rooted.app.core.design.RootedSpacing
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.core.design.ScreenHeader
import com.rooted.app.domain.model.ThemeMode

@Composable
fun AppearanceScreen(
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = RootedSpacing.screenHorizontal)
    ) {
        ScreenHeader(
            overline = "APPEARANCE",
            title = "Appearance"
        )

        ThemeMode.values().forEach { mode ->
            val isSelected = uiState.themeMode == mode
            ContentRow(
                title = when (mode) {
                    ThemeMode.System -> "System"
                    ThemeMode.Light -> "Light"
                    ThemeMode.Dark -> "Dark"
                },
                supporting = when (mode) {
                    ThemeMode.System -> "Follow system theme settings"
                    ThemeMode.Light -> "Always use light theme"
                    ThemeMode.Dark -> "Always use dark theme"
                },
                showChevron = isSelected,
                onClick = { viewModel.setThemeMode(mode) }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AppearanceScreenPreview() {
    RootedTheme {
    }
}