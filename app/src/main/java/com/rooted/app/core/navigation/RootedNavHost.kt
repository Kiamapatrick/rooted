package com.rooted.app.core.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavHostController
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
fun RootedNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(navController = navController, startDestination = "home", modifier = modifier.fillMaxSize()) {
        composable(route = "home") {
            HomeScreen(
                modifier = Modifier.fillMaxSize(),
                onSettingsClick = { navController.navigate("settings") },
                onNavigateToFaith = { FaithDestination.navigate(navController) },
                onNavigateToFitness = { FitnessDestination.navigate(navController) },
                onNavigateToNutrition = { NutritionDestination.navigate(navController) },
                onNavigateToJournal = { JournalDestination.navigate(navController) }
            )
        }
        composable("faith") {
            FaithScreen(
                modifier = Modifier.fillMaxSize(),
                onBack = { navController.popBackStack() }
            )
        }
        composable("fitness") {
            FitnessScreen(
                modifier = Modifier.fillMaxSize(),
                onBack = { navController.popBackStack() }
            )
        }
        composable("nutrition") {
            NutritionScreen(
                modifier = Modifier.fillMaxSize(),
                onBack = { navController.popBackStack() }
            )
        }
        composable("journal") {
            JournalScreen(
                modifier = Modifier.fillMaxSize(),
                onBack = { navController.popBackStack() }
            )
        }
        composable("settings") {
            SettingsScreen(
                modifier = Modifier.fillMaxSize(),
                onBack = { navController.popBackStack() }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RootedNavHostPreview() {
    RootedTheme {
        RootedNavHost()
    }
}