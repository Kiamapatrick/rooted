package com.rooted.app.core.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.feature.faith.FaithScreen
import com.rooted.app.feature.fitness.FitnessScreen
import com.rooted.app.feature.home.HomeScreen
import com.rooted.app.feature.journal.JournalScreen
import com.rooted.app.feature.nutrition.NutritionScreen
import com.rooted.app.feature.settings.SettingsScreen
import com.rooted.app.core.navigation.FaithDestination
import com.rooted.app.core.navigation.FitnessDestination
import com.rooted.app.core.navigation.JournalDestination
import com.rooted.app.core.navigation.NutritionDestination

@Composable
fun RootedNavHost(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController()
) {
    // Simple approach: check current route directly in composable
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route ?: ""

    NavHost(navController, startDestination = "home", modifier = modifier.fillMaxSize()) {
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

@Composable
fun RootedNavHostPreview() {
    com.rooted.app.core.design.RootedTheme {
        RootedNavHost()
    }
}