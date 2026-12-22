package com.rooted.app.feature.academics

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rooted.app.R
import com.rooted.app.core.design.Hairline
import com.rooted.app.core.design.RootedSpacing
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.core.design.ScreenHeader
import com.rooted.app.domain.util.AcademicProgressSummary
import com.rooted.app.domain.util.ProgressCount
import com.rooted.app.domain.util.UnitProgress

@Composable
fun AcademicUnitsScreen(
    viewModel: AcademicPlanViewModel,
    onUnitClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AcademicUnitsScreenContent(
        progress = uiState.progress,
        onUnitClick = onUnitClick,
        modifier = modifier
    )
}

@Composable
fun AcademicUnitsScreenContent(
    progress: AcademicProgressSummary,
    onUnitClick: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = RootedSpacing.screenHorizontal)
    ) {
        item {
            ScreenHeader(
                overline = "ACADEMICS",
                title = "Units"
            )
        }

        item {
            Text(
                text = "OVERALL",
                style = RootedTheme.type.label,
                color = RootedTheme.colors.accentText
            )
            Spacer(modifier = Modifier.height(RootedSpacing.sm))
            AcademicProgressBars(
                read = progress.overallRead,
                recalled = progress.overallRecalled,
                practised = progress.overallPractised
            )
            Spacer(modifier = Modifier.height(RootedSpacing.lg))
            Hairline()
        }

        items(progress.units, key = { it.unitKey }) { unit ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clickable { onUnitClick(unit.unitKey) }
                    .padding(vertical = RootedSpacing.md),
                verticalArrangement = Arrangement.spacedBy(RootedSpacing.sm)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = unit.unitName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        painter = painterResource(id = R.drawable.ic_chevron_right),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                AcademicProgressBars(
                    read = unit.read,
                    recalled = unit.recalled,
                    practised = unit.practised
                )
            }
            Hairline()
        }

        item {
            Spacer(modifier = Modifier.height(RootedSpacing.xl))
        }
    }
}

private fun sampleProgress(): AcademicProgressSummary = AcademicProgressSummary(
    units = listOf(
        UnitProgress(
            unitKey = "Cloud",
            unitName = "Cloud Computing",
            read = ProgressCount(1, 200),
            recalled = ProgressCount(0, 200),
            practised = ProgressCount(0, 200)
        ),
        UnitProgress(
            unitKey = "DAA",
            unitName = "Design and Analysis of Algorithms (ICS 2301)",
            read = ProgressCount(5, 12),
            recalled = ProgressCount(3, 12),
            practised = ProgressCount(12, 12)
        )
    ),
    overallRead = ProgressCount(6, 212),
    overallRecalled = ProgressCount(3, 212),
    overallPractised = ProgressCount(12, 212)
)

@Preview(name = "Light Preview", showBackground = true)
@Composable
private fun AcademicUnitsScreenPreviewLight() {
    RootedTheme(darkTheme = false) {
        AcademicUnitsScreenContent(progress = sampleProgress())
    }
}

@Preview(name = "Dark Preview", showBackground = true)
@Composable
private fun AcademicUnitsScreenPreviewDark() {
    RootedTheme(darkTheme = true) {
        AcademicUnitsScreenContent(progress = sampleProgress())
    }
}
