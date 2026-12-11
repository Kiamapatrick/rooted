package com.example.rooted.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rooted.core.design.RootedTheme

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onFaithClick: () -> Unit,
    onFitnessClick: () -> Unit,
    onNutritionClick: () -> Unit,
    onJournalClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Home",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = androidx.compose.material3.MaterialTheme.colorScheme.primary
        )

        Text(
            text = "Fall. Rise. Keep growing.",
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = androidx.compose.material3.CardDefaults.cardColors(
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Overview",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "This screen will show your daily overview:\n\u2022 Sobriety progress\n\u2022 Daily scripture reading\n\u2022 Workout reminder\n\u2022 Meal tracking\n\u2022 Prayer reminders",
                    fontSize = 14.sp,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = androidx.compose.material3.CardDefaults.cardColors(
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerHighest
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Features",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onFaithClick,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "Faith \u2014 Catholic prayers, scripture, Rosary", fontSize = 16.sp)
                    }
                    Button(
                        onClick = onFitnessClick,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "Fitness \u2014 Home workouts", fontSize = 16.sp)
                    }
                    Button(
                        onClick = onNutritionClick,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "Nutrition \u2014 Simple meal & protein tracking", fontSize = 16.sp)
                    }
                    Button(
                        onClick = onJournalClick,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "Journal \u2014 Private reflections & gratitude", fontSize = 16.sp)
                    }
                }
            }
        }

        Button(
            onClick = onSettingsClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Settings",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun HomeScreenPreview() {
    RootedTheme {
        HomeScreen(
            onFaithClick = { },
            onFitnessClick = { },
            onNutritionClick = { },
            onJournalClick = { },
            onSettingsClick = { }
        )
    }
}