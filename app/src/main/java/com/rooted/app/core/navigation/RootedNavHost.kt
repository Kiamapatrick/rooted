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
    NavHost(
        navController = navController,
        startDestination = HomeDestination.route,
        modifier = modifier.fillMaxSize()
    ) {
        composable(route = HomeDestination.route) {
            HomeScreen(
                modifier = Modifier.fillMaxSize(),
                onSettingsClick = { SettingsDestination.navigate(navController) },
                onNavigateToFaith = { FaithDestination.navigate(navController) },
                onNavigateToFitness = { FitnessDestination.navigate(navController) },
                onNavigateToNutrition = { NutritionDestination.navigate(navController) },
                onNavigateToJournal = { JournalDestination.navigate(navController) }
            )
        }
        composable(FaithDestination.route) {
            FaithScreen(
                modifier = Modifier.fillMaxSize(),
                onBack = { navController.popBackStack() }
            )
        }
        composable(FitnessDestination.route) {
            FitnessScreen(
                modifier = Modifier.fillMaxSize(),
                onBack = { navController.popBackStack() }
            )
        }
        composable(NutritionDestination.route) {
            NutritionScreen(
                modifier = Modifier.fillMaxSize(),
                onBack = { navController.popBackStack() }
            )
        }
        composable(JournalDestination.route) {
            JournalScreen(
                modifier = Modifier.fillMaxSize(),
                onBack = { navController.popBackStack() }
            )
        }
        composable(SettingsDestination.route) {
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