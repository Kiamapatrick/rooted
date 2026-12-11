package com.rooted.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.core.navigation.RootedBottomNavigation
import com.rooted.app.core.navigation.RootedDestination
import com.rooted.app.feature.faith.FaithScreen
import com.rooted.app.feature.fitness.FitnessScreen
import com.rooted.app.feature.home.HomeScreen
import com.rooted.app.feature.journal.JournalScreen
import com.rooted.app.feature.nutrition.NutritionScreen
import com.rooted.app.feature.settings.SettingsScreen
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RootedTheme {
                RootedApp()
            }
        }
    }
}

@Composable
fun RootedApp() {
    val navController = rememberNavController()
    val showBottomBar = remember { mutableStateOf(true) }

    Scaffold(
        modifier = androidx.compose.ui.Modifier.fillMaxSize(),
        topBar = { },
        bottomBar = {
            if (showBottomBar.value) {
                RootedBottomNavigation(navController)
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        NavHost(navController, startDestination = "home") {
            composable("home") {
                HomeScreen(
                    modifier = androidx.compose.ui.Modifier.padding(innerPadding),
                    onSettingsClick = { navController.navigate("settings") },
                    onNavigateToFaith = { navController.navigate("faith") },
                    onNavigateToFitness = { navController.navigate("fitness") },
                    onNavigateToNutrition = { navController.navigate("nutrition") },
                    onNavigateToJournal = { navController.navigate("journal") }
                )
            }
            composable("faith") {
                FaithScreen(
                    modifier = androidx.compose.ui.Modifier.padding(innerPadding),
                    onBack = { navController.popBackStack() }
                )
            }
            composable("fitness") {
                FitnessScreen(
                    modifier = androidx.compose.ui.Modifier.padding(innerPadding),
                    onBack = { navController.popBackStack() }
                )
            }
            composable("nutrition") {
                NutritionScreen(
                    modifier = androidx.compose.ui.Modifier.padding(innerPadding),
                    onBack = { navController.popBackStack() }
                )
            }
            composable("journal") {
                JournalScreen(
                    modifier = androidx.compose.ui.Modifier.padding(innerPadding),
                    onBack = { navController.popBackStack() }
                )
            }
            composable("settings") {
                showBottomBar.value = false
                SettingsScreen(
                    modifier = androidx.compose.ui.Modifier.padding(innerPadding),
                    onBack = {
                        showBottomBar.value = true
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainActivityPreview() {
    com.rooted.app.core.design.RootedTheme {
        RootedApp()
    }
}