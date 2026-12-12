package com.rooted.app.feature.fitness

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rooted.app.core.design.ContentRow
import com.rooted.app.core.design.LiterataFontFamily
import com.rooted.app.core.design.RootedSpacing
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.core.design.ScreenHeader

@Composable
fun FitnessScreen(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = RootedSpacing.screenHorizontal)
    ) {
        ScreenHeader(
            overline = "FITNESS",
            title = "Show up. Do the work."
        )

        Box(
            modifier = Modifier
                .width(40.dp)
                .height(2.dp)
                .background(RootedTheme.colors.accent)
        )
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Simple home workouts for strength",
            style = androidx.compose.ui.text.TextStyle(
                fontFamily = LiterataFontFamily,
                fontStyle = FontStyle.Italic,
                fontSize = 18.sp,
                lineHeight = 28.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "COMING SOON",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))

        ContentRow(title = "Rotating workout split (Chest, Arms, Legs)")
        ContentRow(title = "Bodyweight & minimal equipment exercises")
        ContentRow(title = "Timer-based sets with rest periods")
        ContentRow(title = "Progress tracking (reps, sets, difficulty)")
        ContentRow(title = "Exercise demonstrations")
        ContentRow(title = "Weekly schedule view")

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Consistency over intensity. Show up, do the work, move on. No shame for missed days.",
            style = androidx.compose.ui.text.TextStyle(
                fontFamily = LiterataFontFamily,
                fontStyle = FontStyle.Italic,
                fontSize = 16.sp,
                lineHeight = 24.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun FitnessScreenPreview() {
    RootedTheme {
        FitnessScreen()
    }
}