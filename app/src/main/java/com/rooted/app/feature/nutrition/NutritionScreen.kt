package com.rooted.app.feature.nutrition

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
fun NutritionScreen(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = RootedSpacing.screenHorizontal)
    ) {
        ScreenHeader(
            overline = "NUTRITION",
            title = "Eat simply."
        )

        Box(
            modifier = Modifier
                .width(40.dp)
                .height(2.dp)
                .background(RootedTheme.colors.accent)
        )
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Simple meal & protein awareness",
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

        ContentRow(title = "Meal counter (Breakfast, Lunch, Dinner, Snacks)")
        ContentRow(title = "Protein goal tracker (simple tally)")
        ContentRow(title = "Water intake reminder")
        ContentRow(title = "No calorie counting")
        ContentRow(title = "No macro breakdowns")
        ContentRow(title = "Weekly summary view")

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Eat real food. Prioritize protein. Stay hydrated. Keep it simple. No obsession, no guilt.",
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
fun NutritionScreenPreview() {
    RootedTheme {
        NutritionScreen()
    }
}