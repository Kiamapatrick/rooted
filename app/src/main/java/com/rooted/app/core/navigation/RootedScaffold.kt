package com.rooted.app.core.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.rooted.app.core.design.RootedShape
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.core.design.RootedSpacing

@Composable
fun RootedScaffold(
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    content: @Composable (androidx.compose.foundation.layout.PaddingValues) -> Unit
) {
    val navController = rememberNavController()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route ?: ""
    val showBottomBar = RootedDestination.Companion.all.map { it.route }.contains(currentRoute)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = topBar,
        bottomBar = { if (showBottomBar) bottomBar() },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = androidx.compose.material3.ScaffoldDefaults.contentWindowInsets
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = if (showBottomBar) 72.dp else 0.dp),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                content(innerPadding)
            }
        }
    }
}

@Composable
fun RootedScaffoldPreview() {
    com.rooted.app.core.design.RootedTheme {
        val navController = androidx.navigation.compose.rememberNavController()
        androidx.compose.material3.Scaffold(
            topBar = { com.rooted.app.core.navigation.RootedTopBar(title = "Home") },
            bottomBar = { com.rooted.app.core.navigation.RootedBottomNavigation(navController) },
        ) { innerPadding ->
            androidx.compose.material3.Text(
                text = "Content",
                modifier = androidx.compose.ui.Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        }
    }
}