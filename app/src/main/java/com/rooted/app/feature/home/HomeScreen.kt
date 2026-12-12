package com.rooted.app.feature.home

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rooted.app.R
import com.rooted.app.core.design.ContentRow
import com.rooted.app.core.design.LiterataFontFamily
import com.rooted.app.core.design.RootedSpacing
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.core.design.ScreenHeader
import com.rooted.app.core.design.rememberReducedMotion
import com.rooted.app.core.design.rootedEnter
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

object HomeSessionState {
    var isFirstOpen = true
}

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onSettingsClick: () -> Unit,
    onNavigateToFaith: () -> Unit,
    onNavigateToFitness: () -> Unit,
    onNavigateToNutrition: () -> Unit,
    onNavigateToJournal: () -> Unit
) {
    val isFirstOpen = remember {
        val first = HomeSessionState.isFirstOpen
        HomeSessionState.isFirstOpen = false
        first
    }

    val todayText = try {
        LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault())).uppercase()
    } catch (e: Exception) {
        "SATURDAY, 12 DECEMBER"
    }

    val gearInteractionSource = remember { MutableInteractionSource() }
    val gearIsPressed by gearInteractionSource.collectIsPressedAsState()
    val reducedMotion = rememberReducedMotion()
    val gearScale by animateFloatAsState(
        targetValue = if (gearIsPressed && !reducedMotion) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "gear_press_scale"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = RootedSpacing.screenHorizontal)
    ) {
        ScreenHeader(
            overline = todayText,
            title = "Welcome back.",
            modifier = Modifier.rootedEnter(0, isFirstOpen),
            trailing = {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .graphicsLayer(scaleX = gearScale, scaleY = gearScale)
                        .clickable(
                            interactionSource = gearInteractionSource,
                            indication = null,
                            onClick = onSettingsClick
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_settings_outlined),
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )

        // Hero block with short gold hairline
        Column(
            modifier = Modifier.rootedEnter(1, isFirstOpen)
        ) {
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(2.dp)
                    .background(RootedTheme.colors.accent)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Today's verse will appear here.",
                style = androidx.compose.ui.text.TextStyle(
                    fontFamily = LiterataFontFamily,
                    fontStyle = FontStyle.Italic,
                    fontSize = 28.sp,
                    lineHeight = 38.sp
                ),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Daily reading",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Today section label
        Text(
            text = "TODAY",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.rootedEnter(2, isFirstOpen)
        )
        Spacer(modifier = Modifier.height(8.dp))

        ContentRow(
            title = "Prayer",
            supporting = "Daily readings, Rosary, and prayers",
            onClick = onNavigateToFaith,
            showChevron = true,
            modifier = Modifier.rootedEnter(3, isFirstOpen)
        )
        ContentRow(
            title = "Movement",
            supporting = "Home workout and physical activity",
            onClick = onNavigateToFitness,
            showChevron = true,
            modifier = Modifier.rootedEnter(4, isFirstOpen)
        )
        ContentRow(
            title = "Meals",
            supporting = "Protein and meal tracking",
            onClick = onNavigateToNutrition,
            showChevron = true,
            modifier = Modifier.rootedEnter(5, isFirstOpen)
        )
        ContentRow(
            title = "Journal",
            supporting = "Private reflections and gratitude",
            onClick = onNavigateToJournal,
            showChevron = true,
            modifier = Modifier.rootedEnter(5, isFirstOpen)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    RootedTheme {
        HomeScreen(
            onSettingsClick = { },
            onNavigateToFaith = { },
            onNavigateToFitness = { },
            onNavigateToNutrition = { },
            onNavigateToJournal = { }
        )
    }
}