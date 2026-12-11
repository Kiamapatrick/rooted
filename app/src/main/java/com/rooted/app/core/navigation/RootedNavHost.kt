package com.rooted.app.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.feature.faith.FaithScreen
import com.rooted.app.feature.fitness.FitnessScreen
import com.rooted.app.feature.home.HomeScreen
import com.rooted.app.feature.journal.JournalScreen
import com.rooted.app.feature.nutrition.NutritionScreen
import com.rooted.app.feature.settings.SettingsScreen

@Composable
fun RootedNavHost() {
    val navController = rememberNavController()
    NavHost(navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                onSettingsClick = { navController.navigate("settings") },
                onNavigateToFaith = { navController.navigate("faith") },
                onNavigateToFitness = { navController.navigate("fitness") },
                onNavigateToNutrition = { navController.navigate("nutrition") },
                onNavigateToJournal = { navController.navigate("journal") }
            )
        }
        composable("faith") {
            FaithScreen(onBack = { navController.popBackStack() })
        }
        composable("fitness") {
            FitnessScreen(onBack = { navController.popBackStack() })
        }
        composable("nutrition") {
            NutritionScreen(onBack = { navController.popBackStack() })
        }
        composable("journal") {
            JournalScreen(onBack = { navController.popBackStack() })
        }
        composable("settings") {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
    }
}

@Composable
fun RootedNavHostPreview() {
    com.rooted.app.core.design.RootedTheme {
        RootedNavHost()
    }
}