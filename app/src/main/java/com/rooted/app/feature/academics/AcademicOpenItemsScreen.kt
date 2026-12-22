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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rooted.app.core.design.Hairline
import com.rooted.app.core.design.RootedSpacing
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.core.design.ScreenHeader
import com.rooted.app.domain.model.OpenItem

@Composable
fun AcademicOpenItemsScreen(
    viewModel: AcademicPlanViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AcademicOpenItemsScreenContent(
        openItems = uiState.openItems,
        checks = uiState.checks,
        onToggle = { id, currentDone -> viewModel.toggle(id, currentDone) },
        modifier = modifier
    )
}

@Composable
fun AcademicOpenItemsScreenContent(
    openItems: List<OpenItem>,
    checks: Map<String, Boolean>,
    onToggle: (String, Boolean) -> Unit = { _, _ -> },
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
                title = "Open items"
            )
        }

        if (openItems.isEmpty()) {
            item {
                Text(
                    text = "No open items.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = RootedSpacing.lg)
                )
            }
        } else {
            items(openItems, key = { it.id }) { openItem ->
                val done = checks[openItem.id] == true
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clickable(
                            role = Role.Checkbox,
                            onClickLabel = "Toggle ${openItem.item}",
                            onClick = { onToggle(openItem.id, done) }
                        )
                        .padding(vertical = RootedSpacing.md),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(RootedSpacing.xs)
                    ) {
                        Text(
                            text = openItem.item,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (openItem.why.isNotBlank()) {
                            Text(
                                text = openItem.why,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(RootedSpacing.md))

                    Checkbox(
                        checked = done,
                        onCheckedChange = null,
                        colors = CheckboxDefaults.colors(
                            checkedColor = MaterialTheme.colorScheme.primary,
                            checkmarkColor = MaterialTheme.colorScheme.onPrimary,
                            uncheckedColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier.size(24.dp)
                    )
                }
                Hairline()
            }
        }

        item {
            Spacer(modifier = Modifier.height(RootedSpacing.xl))
        }
    }
}

private val sampleOpenItems = listOf(
    OpenItem("open1", "Confirm DAA exam timetable", "Affects final revision order"),
    OpenItem("open2", "Collect missing lab handout", "Needed before practical review")
)

@Preview(name = "Light Preview", showBackground = true)
@Composable
private fun AcademicOpenItemsScreenPreviewLight() {
    RootedTheme(darkTheme = false) {
        AcademicOpenItemsScreenContent(
            openItems = sampleOpenItems,
            checks = mapOf("open1" to true)
        )
    }
}

@Preview(name = "Dark Preview", showBackground = true)
@Composable
private fun AcademicOpenItemsScreenPreviewDark() {
    RootedTheme(darkTheme = true) {
        AcademicOpenItemsScreenContent(
            openItems = sampleOpenItems,
            checks = emptyMap()
        )
    }
}
