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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rooted.app.core.design.Hairline
import com.rooted.app.core.design.RootedSpacing
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.core.design.ScreenHeader
import com.rooted.app.domain.model.Lab
import com.rooted.app.domain.util.AcademicProgressCalculator
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun AcademicLabsScreen(
    viewModel: AcademicPlanViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AcademicLabsScreenContent(
        labs = uiState.labs,
        checks = uiState.checks,
        onToggle = { id, currentDone -> viewModel.toggle(id, currentDone) },
        modifier = modifier
    )
}

@Composable
fun AcademicLabsScreenContent(
    labs: List<Lab>,
    checks: Map<String, Boolean>,
    onToggle: (String, Boolean) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val dateFormatter = remember {
        DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.getDefault())
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = RootedSpacing.screenHorizontal)
    ) {
        item {
            ScreenHeader(
                overline = "ACADEMICS",
                title = "Mobile labs"
            )
        }

        if (labs.isEmpty()) {
            item {
                Text(
                    text = "No labs found in the current plan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = RootedSpacing.lg)
                )
            }
        } else {
            items(labs, key = { it.id }) { lab ->
                val explainedId = AcademicProgressCalculator.labExplainedId(lab.id)
                val codeId = AcademicProgressCalculator.labCodeId(lab.id)
                val checkedId = AcademicProgressCalculator.labCheckedId(lab.id)

                val explainedDone = checks[explainedId] == true
                val codeDone = checks[codeId] == true
                val checkedDone = checks[checkedId] == true

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = RootedSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(RootedSpacing.sm)
                ) {
                    lab.planned?.let { planned ->
                        Text(
                            text = planned.format(dateFormatter).uppercase(),
                            style = RootedTheme.type.label,
                            color = RootedTheme.colors.accentText
                        )
                    }
                    Text(
                        text = lab.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (lab.explain.isNotBlank()) {
                        Column(verticalArrangement = Arrangement.spacedBy(RootedSpacing.xs)) {
                            Text(
                                text = "EXPLAIN",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = lab.explain,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (lab.code.isNotBlank()) {
                        Column(verticalArrangement = Arrangement.spacedBy(RootedSpacing.xs)) {
                            Text(
                                text = "CODE",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = lab.code,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(RootedSpacing.xs))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(RootedSpacing.sm)
                    ) {
                        AcademicTogglePill(
                            label = "Explained",
                            checked = explainedDone,
                            onToggle = { onToggle(explainedId, explainedDone) },
                            modifier = Modifier.weight(1f)
                        )
                        AcademicTogglePill(
                            label = "From memory",
                            checked = codeDone,
                            onToggle = { onToggle(codeId, codeDone) },
                            modifier = Modifier.weight(1.1f)
                        )
                        AcademicTogglePill(
                            label = "Checked",
                            checked = checkedDone,
                            onToggle = { onToggle(checkedId, checkedDone) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Hairline()
            }
        }

        item {
            Spacer(modifier = Modifier.height(RootedSpacing.xl))
        }
    }
}

private val sampleLabs = listOf(
    Lab(
        id = "lab1",
        title = "Activity lifecycle and intents",
        planned = LocalDate.of(2026, 12, 26),
        explain = "Walk through onCreate, onStart, onResume, onPause, onStop, onDestroy.",
        code = "Build a two-screen app passing extras via explicit Intent."
    )
)

@Preview(name = "Light Preview", showBackground = true)
@Composable
private fun AcademicLabsScreenPreviewLight() {
    RootedTheme(darkTheme = false) {
        AcademicLabsScreenContent(
            labs = sampleLabs,
            checks = mapOf("lab1:explained" to true)
        )
    }
}

@Preview(name = "Dark Preview", showBackground = true)
@Composable
private fun AcademicLabsScreenPreviewDark() {
    RootedTheme(darkTheme = true) {
        AcademicLabsScreenContent(
            labs = sampleLabs,
            checks = mapOf("lab1:explained" to true, "lab1:code" to true)
        )
    }
}
