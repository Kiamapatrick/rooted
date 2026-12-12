package com.rooted.app.core.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.rooted.app.core.design.RootedMotion
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.core.design.rememberReducedMotion

@Composable
fun RootedBottomNavigation(
    navController: NavController,
    destinations: List<RootedDestination> = RootedDestination.all
) {
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route ?: ""
    val reducedMotion = rememberReducedMotion()
    val duration = if (reducedMotion) 0 else RootedMotion.durationShort
    val easing = RootedMotion.standard

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outline)
        )
        NavigationBar(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp
        ) {
            destinations.forEach { dest ->
                val isSelected = currentRoute == dest.route
                val iconColor by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(durationMillis = duration, easing = easing),
                    label = "bottom_nav_icon_color"
                )
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(durationMillis = duration, easing = easing),
                    label = "bottom_nav_text_color"
                )

                val colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = iconColor,
                    unselectedIconColor = iconColor,
                    selectedTextColor = textColor,
                    unselectedTextColor = textColor,
                    indicatorColor = Color.Transparent
                )

                NavigationBarItem(
                    selected = isSelected,
                    onClick = { dest.navigate(navController) },
                    icon = {
                        val res = if (isSelected) dest.filledIconRes else dest.outlinedIconRes
                        Icon(
                            painter = painterResource(id = res),
                            contentDescription = dest.label,
                            tint = iconColor,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = {
                        Text(
                            text = dest.label,
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                            color = textColor,
                            maxLines = 1,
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

@Preview(showBackground = true)
@Composable
fun RootedBottomNavigationPreview() {
    RootedTheme {
        val navController = rememberNavController()
        RootedBottomNavigation(navController)
    }
}