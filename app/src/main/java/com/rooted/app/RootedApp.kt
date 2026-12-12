package com.rooted.app

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.core.navigation.RootedNavHost
import com.rooted.app.core.navigation.RootedScaffold

@Composable
fun RootedApp() {
    RootedScaffold(
        topBar = {},
        bottomBar = {},
        content = { innerPadding ->
            RootedNavHost(modifier = Modifier.padding(innerPadding))
        }
    )
}

@Preview(showBackground = true)
@Composable
fun MainActivityPreview() {
    com.rooted.app.core.design.RootedTheme {
        RootedApp()
    }
}