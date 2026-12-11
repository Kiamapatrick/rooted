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
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.rooted.app.core.design.RootedSpacing
import com.rooted.app.core.design.RootedTheme

@Composable
fun RootedBottomNavigation(
    navController: androidx.navigation.NavController,
    destinations: List<RootedDestination> = RootedDestination.Companion.all
) {
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route ?: ""

    NavigationBar(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            destinations.forEach { dest ->
                val isSelected = currentRoute == dest.route
                val indicatorColor = animateColorAsState(
                    if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    label = "indicator_${dest.route}"
                )
                val iconColor = animateColorAsState(
                    if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    label = "icon_${dest.route}"
                )
                val labelColor = animateColorAsState(
                    if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    label = "label_${dest.route}"
                )

                NavigationBarItem(
                    selected = isSelected,
                    onClick = { dest.navigate(navController) },
                    icon = {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(
                                    color = indicatorColor.value,
                                    shape = com.rooted.app.core.design.RootedShape.button
                                )
                                .padding(8.dp)
                        ) {
                            Icon(
                                imageVector = if (isSelected) dest.filledIcon else dest.outlinedIcon,
                                contentDescription = dest.label,
                                tint = iconColor.value,
                                modifier = Modifier.size(24.dp).align(Alignment.Center)
                            )
                        }
                    },
                    label = {
                        Text(
                            text = dest.label.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = labelColor.value,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    alwaysShowLabel = true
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