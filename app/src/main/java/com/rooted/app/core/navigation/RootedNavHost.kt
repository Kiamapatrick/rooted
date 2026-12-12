package com.rooted.app.core.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.rooted.app.core.design.RootedMotion
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.core.design.rememberReducedMotion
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
    val reducedMotion = rememberReducedMotion()
    val dur = if (reducedMotion) 0 else RootedMotion.durationMedium
    val easing = RootedMotion.standard
    val density = LocalDensity.current
    val slideUpPx = with(density) { 12.dp.toPx().toInt() }
    val slideInPx = with(density) { 24.dp.toPx().toInt() }

    NavHost(
        navController = navController,
        startDestination = HomeDestination.route,
        modifier = modifier.fillMaxSize(),
        enterTransition = {
            if (targetState.destination.route == SettingsDestination.route) {
                fadeIn(animationSpec = tween(dur, easing = easing)) +
                        slideInHorizontally(animationSpec = tween(dur, easing = easing)) { slideInPx }
            } else {
                fadeIn(animationSpec = tween(dur, easing = easing)) +
                        slideInVertically(animationSpec = tween(dur, easing = easing)) { slideUpPx }
            }
        },
        exitTransition = {
            fadeOut(animationSpec = tween(dur, easing = easing))
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(dur, easing = easing))
        },
        popExitTransition = {
            if (initialState.destination.route == SettingsDestination.route) {
                fadeOut(animationSpec = tween(dur, easing = easing)) +
                        slideOutHorizontally(animationSpec = tween(dur, easing = easing)) { slideInPx }
            } else {
                fadeOut(animationSpec = tween(dur, easing = easing)) +
                        slideOutVertically(animationSpec = tween(dur, easing = easing)) { slideUpPx }
            }
        }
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
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(FitnessDestination.route) {
            FitnessScreen(
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(NutritionDestination.route) {
            NutritionScreen(
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(JournalDestination.route) {
            JournalScreen(
                modifier = Modifier.fillMaxSize()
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