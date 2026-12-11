package com.rooted.app.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController

sealed interface RootedDestination {
    val route: String
    val label: String
    val outlinedIcon: ImageVector
    val filledIcon: ImageVector

    fun navigate(navController: NavController) {
        navController.navigate(route) {
            popUpTo(navController.graph.startDestinationId) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    companion object {
        val all = listOf(HomeDestination, FaithDestination, FitnessDestination, NutritionDestination, JournalDestination)
        val withSettings = listOf(HomeDestination, FaithDestination, FitnessDestination, NutritionDestination, JournalDestination, SettingsDestination)

        fun fromRoute(route: String): RootedDestination? {
            return when (route) {
                "home" -> HomeDestination
                "faith" -> FaithDestination
                "fitness" -> FitnessDestination
                "nutrition" -> NutritionDestination
                "journal" -> JournalDestination
                "settings" -> SettingsDestination
                else -> null
            }
        }
    }
}

object HomeDestination : RootedDestination {
    override val route = "home"
    override val label = "Home"
    override val outlinedIcon = Icons.Outlined.Home
    override val filledIcon = Icons.Filled.Home
}

object FaithDestination : RootedDestination {
    override val route = "faith"
    override val label = "Faith"
    override val outlinedIcon = Icons.Outlined.MenuBook
    override val filledIcon = Icons.Filled.MenuBook
}

object FitnessDestination : RootedDestination {
    override val route = "fitness"
    override val label = "Fitness"
    override val outlinedIcon = Icons.Outlined.FitnessCenter
    override val filledIcon = Icons.Filled.FitnessCenter
}

object NutritionDestination : RootedDestination {
    override val route = "nutrition"
    override val label = "Nutrition"
    override val outlinedIcon = Icons.Outlined.Restaurant
    override val filledIcon = Icons.Filled.Restaurant
}

object JournalDestination : RootedDestination {
    override val route = "journal"
    override val label = "Journal"
    override val outlinedIcon = Icons.Outlined.Edit
    override val filledIcon = Icons.Filled.Edit
}

object SettingsDestination : RootedDestination {
    override val route = "settings"
    override val label = "Settings"
    override val outlinedIcon = Icons.Outlined.Settings
    override val filledIcon = Icons.Filled.Settings
}