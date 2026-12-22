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
import com.rooted.app.domain.model.AcademicUnit
import com.rooted.app.domain.model.Topic
import com.rooted.app.domain.util.AcademicProgressCalculator

@Composable
fun AcademicUnitScreen(
    unitKey: String,
    viewModel: AcademicPlanViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val unit = uiState.units.firstOrNull { it.key == unitKey }
    val topics = remember(uiState.topics, unitKey) {
        uiState.topics.filter { it.unit == unitKey }
    }

    AcademicUnitScreenContent(
        unit = unit,
        topics = topics,
        checks = uiState.checks,
        onToggle = { id, currentDone -> viewModel.toggle(id, currentDone) },
        modifier = modifier
    )
}

@Composable
fun AcademicUnitScreenContent(
    unit: AcademicUnit?,
    topics: List<Topic>,
    checks: Map<String, Boolean>,
    onToggle: (String, Boolean) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val grouped = remember(topics) {
        topics.groupBy { it.section.ifBlank { "General" } }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = RootedSpacing.screenHorizontal)
    ) {
        item {
            ScreenHeader(
                overline = unit?.key?.uppercase() ?: "UNIT",
                title = unit?.name ?: "Unit"
            )
        }

        if (grouped.isEmpty()) {
            item {
                Text(
                    text = "No topics found for this unit.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = RootedSpacing.lg)
                )
            }
        } else {
            grouped.forEach { (section, sectionTopics) ->
                item(key = "section:$section") {
                    Text(
                        text = section.uppercase(),
                        style = RootedTheme.type.label,
                        color = RootedTheme.colors.accentText,
                        modifier = Modifier.padding(
                            top = RootedSpacing.lg,
                            bottom = RootedSpacing.sm
                        )
                    )
                    Hairline()
                }
                items(sectionTopics, key = { it.id }) { topic ->
                    val readId = AcademicProgressCalculator.topicReadId(topic.id)
                    val recallId = AcademicProgressCalculator.topicRecallId(topic.id)
                    val practisedId = AcademicProgressCalculator.topicPractisedId(topic.id)

                    val readDone = checks[readId] == true
                    val recallDone = checks[recallId] == true
                    val practisedDone = checks[practisedId] == true

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = RootedSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(RootedSpacing.sm)
                    ) {
                        Text(
                            text = topic.topic,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(RootedSpacing.sm)
                        ) {
                            AcademicTogglePill(
                                label = "Read",
                                checked = readDone,
                                onToggle = { onToggle(readId, readDone) },
                                modifier = Modifier.weight(1f)
                            )
                            AcademicTogglePill(
                                label = "Recall",
                                checked = recallDone,
                                onToggle = { onToggle(recallId, recallDone) },
                                modifier = Modifier.weight(1f)
                            )
                            AcademicTogglePill(
                                label = "Practised",
                                checked = practisedDone,
                                onToggle = { onToggle(practisedId, practisedDone) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Hairline()
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(RootedSpacing.xl))
        }
    }
}

private val sampleTopics = listOf(
    Topic("CLD-001", "CLD", "Module 1", "Cloud service models (IaaS, PaaS, SaaS)", null),
    Topic("CLD-002", "CLD", "Module 1", "Deployment models", null),
    Topic("CLD-003", "CLD", "Module 2", "Virtualization fundamentals", null)
)

@Preview(name = "Light Preview", showBackground = true)
@Composable
private fun AcademicUnitScreenPreviewLight() {
    RootedTheme(darkTheme = false) {
        AcademicUnitScreenContent(
            unit = AcademicUnit("CLD", "Cloud Computing"),
            topics = sampleTopics,
            checks = mapOf("CLD-001:read" to true, "CLD-001:recall" to true)
        )
    }
}

@Preview(name = "Dark Preview", showBackground = true)
@Composable
private fun AcademicUnitScreenPreviewDark() {
    RootedTheme(darkTheme = true) {
        AcademicUnitScreenContent(
            unit = AcademicUnit("CLD", "Cloud Computing"),
            topics = sampleTopics,
            checks = mapOf("CLD-001:read" to true)
        )
    }
}
