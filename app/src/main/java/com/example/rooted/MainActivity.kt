package com.example.rooted

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.rooted.core.design.RootedTheme
import com.example.rooted.feature.faith.FaithScreen
import com.example.rooted.feature.fitness.FitnessScreen
import com.example.rooted.feature.home.HomeScreen
import com.example.rooted.feature.journal.JournalScreen
import com.example.rooted.feature.nutrition.NutritionScreen
import com.example.rooted.feature.settings.SettingsScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RootedTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    HomeScreen(
                        modifier = Modifier.padding(innerPadding),
                        onFaithClick = { },
                        onFitnessClick = { },
                        onNutritionClick = { },
                        onJournalClick = { },
                        onSettingsClick = { }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainActivityPreview() {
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