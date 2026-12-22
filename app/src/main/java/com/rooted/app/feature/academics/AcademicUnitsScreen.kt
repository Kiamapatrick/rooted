package com.rooted.app.feature.academics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rooted.app.core.design.ContentRow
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = RootedSpacing.lg),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ProgressMetric("Read", progress.overallRead)
                ProgressMetric("Recalled", progress.overallRecalled)
                ProgressMetric("Practised", progress.overallPractised)
            }
            Hairline()
            Spacer(modifier = Modifier.height(RootedSpacing.sm))
        }

        items(progress.units, key = { it.unitKey }) { unit ->
            ContentRow(
                title = unit.unitName,
                supporting = "Read ${unit.read.percent}% · Recalled ${unit.recalled.percent}% · Practised ${unit.practised.percent}%",
                showChevron = true,
                onClick = { onUnitClick(unit.unitKey) }
            )
        }

        item {
            Spacer(modifier = Modifier.height(RootedSpacing.xl))
        }
    }
}

@Composable
private fun ProgressMetric(label: String, count: ProgressCount) {
    Column {
        Text(
            text = "${count.percent}%",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "$label (${count.done}/${count.total})",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun sampleProgress(): AcademicProgressSummary = AcademicProgressSummary(
    units = listOf(
        UnitProgress(
            unitKey = "CLD",
            unitName = "Cloud Computing",
            read = ProgressCount(6, 10),
            recalled = ProgressCount(4, 10),
            practised = ProgressCount(2, 10)
        ),
        UnitProgress(
            unitKey = "DAA",
            unitName = "Design & Analysis of Algorithms",
            read = ProgressCount(5, 12),
            recalled = ProgressCount(3, 12),
            practised = ProgressCount(1, 12)
        )
    ),
    overallRead = ProgressCount(11, 22),
    overallRecalled = ProgressCount(7, 22),
    overallPractised = ProgressCount(3, 22)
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
