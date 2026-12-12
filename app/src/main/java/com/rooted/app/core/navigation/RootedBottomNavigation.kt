package com.rooted.app.core.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.rooted.app.core.design.RootedShape
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.core.design.RootedSpacing

@Composable
fun RootedBottomNavigation(
    navController: androidx.navigation.NavController,
    destinations: List<RootedDestination> = RootedDestination.Companion.all
) {
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route ?: ""

    NavigationBar(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            destinations.forEach { dest ->
                val isSelected = currentRoute == dest.route
                val colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    selectedTextColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                )

                NavigationBarItem(
                    selected = isSelected,
                    onClick = { dest.navigate(navController) },
                    icon = {
                        val res = if (isSelected) dest.filledIconRes else dest.outlinedIconRes
                        Icon(
                            painter = painterResource(id = res),
                            contentDescription = dest.label,
                            tint = if (isSelected) colors.selectedIconColor else colors.unselectedIconColor,
                            modifier = Modifier.size(24.dp).align(Alignment.CenterVertically)
                        )
                    },
                    label = {
                        Text(
                            text = dest.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) colors.selectedTextColor else colors.unselectedTextColor,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    alwaysShowLabel = true,
                    colors = colors
                )
            }
        }
    }
}

@Composable
fun RootedBottomNavigationPreview() {
    RootedTheme {
        val navController = androidx.navigation.compose.rememberNavController()
        RootedBottomNavigation(navController)
    }
}