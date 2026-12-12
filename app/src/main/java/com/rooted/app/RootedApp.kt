package com.rooted.app

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.core.navigation.RootedBottomNavigation
import com.rooted.app.core.navigation.RootedNavHost
import com.rooted.app.core.navigation.RootedScaffold

@Composable
fun RootedApp() {
    val navController = rememberNavController()
    RootedScaffold(
        navController = navController,
        topBar = {},
        bottomBar = {
            RootedBottomNavigation(navController = navController)
        },
        content = { innerPadding ->
            RootedNavHost(
                navController = navController,
                modifier = Modifier.padding(innerPadding)
            )
        }
    )
}

@Preview(showBackground = true)
@Composable
fun MainActivityPreview() {
    RootedTheme {
        RootedApp()
    }
}