package com.rooted.app.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.rooted.app.core.design.RootedSpacing
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.core.navigation.RootedTopBar

@Composable
fun HomeScreen(
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
    onSettingsClick: () -> Unit,
    onNavigateToFaith: () -> Unit,
    onNavigateToFitness: () -> Unit,
    onNavigateToNutrition: () -> Unit,
    onNavigateToJournal: () -> Unit
) {
    val spacing = RootedSpacing
    val type = RootedTheme.type

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(spacing.screenHorizontal),
        verticalArrangement = Arrangement.spacedBy(spacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Home",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "Fall. Rise. Keep growing.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = androidx.compose.material3.CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(spacing.xl),
                verticalArrangement = Arrangement.spacedBy(spacing.md)
            ) {
                Text(
                    text = "Overview",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "This screen will show your daily overview:\n\u2022 Sobriety progress\n\u2022 Daily scripture reading\n\u2022 Workout reminder\n\u2022 Meal tracking\n\u2022 Prayer reminders",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = androidx.compose.material3.CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
            )
        ) {
            Column(
                modifier = Modifier.padding(spacing.xl),
                verticalArrangement = Arrangement.spacedBy(spacing.md)
            ) {
                Text(
                    text = "Features",
                    style = MaterialTheme.typography.titleLarge
                )
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    Button(
                        onClick = onNavigateToFaith,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "Faith \u2014 Catholic prayers, scripture, Rosary", style = type.button)
                    }
                    Button(
                        onClick = onNavigateToFitness,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "Fitness \u2014 Home workouts", style = type.button)
                    }
                    Button(
                        onClick = onNavigateToNutrition,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "Nutrition \u2014 Simple meal & protein tracking", style = type.button)
                    }
                    Button(
                        onClick = onNavigateToJournal,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "Journal \u2014 Private reflections & gratitude", style = type.button)
                    }
                }
            }
        }
    }
}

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