package com.rooted.app.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onSettingsClick: () -> Unit,
    onNavigateToFaith: () -> Unit,
    onNavigateToFitness: () -> Unit,
    onNavigateToNutrition: () -> Unit,
    onNavigateToJournal: () -> Unit
) {
    val todayText = try {
        LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault())).uppercase()
    } catch (e: Exception) {
        "SATURDAY, 12 DECEMBER"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = RootedSpacing.screenHorizontal)
            .padding(bottom = 96.dp)
    ) {
        ScreenHeader(
            overline = todayText,
            title = "Welcome back.",
            trailing = {
                IconButton(onClick = onSettingsClick) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_settings_outlined),
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        )

        // Hero block with short gold hairline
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

        Spacer(modifier = Modifier.height(32.dp))

        // Today section label
        Text(
            text = "TODAY",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))

        ContentRow(
            title = "Prayer",
            supporting = "Daily readings, Rosary, and prayers",
            onClick = onNavigateToFaith,
            showChevron = true
        )
        ContentRow(
            title = "Movement",
            supporting = "Home workout and physical activity",
            onClick = onNavigateToFitness,
            showChevron = true
        )
        ContentRow(
            title = "Meals",
            supporting = "Protein and meal tracking",
            onClick = onNavigateToNutrition,
            showChevron = true
        )
        ContentRow(
            title = "Journal",
            supporting = "Private reflections and gratitude",
            onClick = onNavigateToJournal,
            showChevron = true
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