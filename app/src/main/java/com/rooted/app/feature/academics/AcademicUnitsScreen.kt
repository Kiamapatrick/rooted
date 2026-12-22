package com.rooted.app.feature.academics

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rooted.app.core.design.Hairline
import com.rooted.app.core.design.RootedSpacing
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.domain.util.AcademicProgressSummary
import com.rooted.app.domain.util.ProgressCount
import com.rooted.app.domain.util.UnitProgress

private fun shortUnitName(unitKey: String, fullName: String): String = when (unitKey) {
    "Cloud" -> "Cloud Computing"
    "DAA" -> "Algorithms"
    "Distributed" -> "Distributed Systems"
    "Economics" -> "Economics"
    "Mobile" -> "Mobile Development"
    "Multimedia" -> "Multimedia"
    "OR" -> "Operations Research"
    "SE" -> "Software Engineering"
    else -> fullName.substringBefore(" (").trim().ifEmpty { unitKey }
}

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
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = RootedSpacing.screenHorizontal)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = RootedSpacing.md, bottom = RootedSpacing.md),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Academics",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Coverage",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = progress.overallRead.percentText,
                        style = MaterialTheme.typography.displaySmall,
                        color = RootedTheme.colors.accentText
                    )
                    Text(
                        text = "read overall",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            LayeredCoverageBar(
                read = progress.overallRead,
                recalled = progress.overallRecalled,
                practised = progress.overallPractised,
                height = 14.dp
            )
            Spacer(modifier = Modifier.height(RootedSpacing.md))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = RootedSpacing.lg),
                horizontalArrangement = Arrangement.spacedBy(RootedSpacing.md),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendItem(color = RootedTheme.colors.coverageRead, label = "Read")
                LegendItem(color = RootedTheme.colors.coverageRecalled, label = "Recalled")
                LegendItem(color = RootedTheme.colors.coveragePractised, label = "Practised")
            }
            Hairline()
            Spacer(modifier = Modifier.height(RootedSpacing.sm))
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
                        text = shortUnitName(unit.unitKey, unit.unitName),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = unit.read.percentText,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                LayeredCoverageBar(
                    read = unit.read,
                    recalled = unit.recalled,
                    practised = unit.practised,
                    height = 10.dp
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(RootedSpacing.xl))
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun sampleProgress(): AcademicProgressSummary = AcademicProgressSummary(
    units = listOf(
        UnitProgress("Cloud", "Cloud Computing", ProgressCount(34, 100), ProgressCount(18, 100), ProgressCount(5, 100)),
        UnitProgress("DAA", "Design and Analysis of Algorithms (ICS 2301)", ProgressCount(21, 100), ProgressCount(8, 100), ProgressCount(3, 100)),
        UnitProgress("Distributed", "Distributed Systems (ICS 2306)", ProgressCount(12, 100), ProgressCount(5, 100), ProgressCount(0, 100)),
        UnitProgress("Economics", "General Economics (HRD 2103)", ProgressCount(34, 100), ProgressCount(10, 100), ProgressCount(0, 100)),
        UnitProgress("Mobile", "Mobile App Design and Development (ICS 2300)", ProgressCount(28, 100), ProgressCount(14, 100), ProgressCount(8, 100)),
        UnitProgress("Multimedia", "Multimedia Systems and Applications (BCT 2207)", ProgressCount(9, 100), ProgressCount(0, 100), ProgressCount(0, 100)),
        UnitProgress("OR", "Operations Research for Statistics (STA 2209)", ProgressCount(15, 100), ProgressCount(6, 100), ProgressCount(4, 100)),
        UnitProgress("SE", "Software Engineering 1 (ICS 2302)", ProgressCount(24, 100), ProgressCount(7, 100), ProgressCount(0, 100))
    ),
    overallRead = ProgressCount(177, 800),
    overallRecalled = ProgressCount(68, 800),
    overallPractised = ProgressCount(20, 800)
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
