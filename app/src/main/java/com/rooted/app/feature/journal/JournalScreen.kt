package com.rooted.app.feature.journal

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rooted.app.core.design.Hairline
import com.rooted.app.core.design.LiterataFontFamily
import com.rooted.app.core.design.RootedSpacing
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.core.design.ScreenHeader
import com.rooted.app.core.design.rememberReducedMotion
import com.rooted.app.core.design.rootedEnter
import com.rooted.app.domain.model.JournalEntry
import com.rooted.app.domain.model.JournalTag
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun JournalScreen(
    viewModel: JournalListViewModel,
    modifier: Modifier = Modifier,
    onWriteClick: () -> Unit,
    onEntryClick: (Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val dateFormatter = remember { DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.getDefault()) }
    val monthFormatter = remember { DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = RootedSpacing.screenHorizontal)
    ) {
        ScreenHeader(
            overline = "JOURNAL",
            title = "Your thoughts, kept private.",
            modifier = Modifier.rootedEnter(0, true),
            trailing = {
                TextButton(onClick = onWriteClick) {
                    Text(
                        text = "Write",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        )

        TextField(
            value = uiState.searchText,
            onValueChange = { viewModel.setSearchText(it) },
            placeholder = {
                Text(
                    text = "Search thoughts...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            },
            textStyle = MaterialTheme.typography.bodyMedium,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                errorContainerColor = Color.Transparent,
                focusedIndicatorColor = MaterialTheme.colorScheme.outline,
                unfocusedIndicatorColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                cursorColor = MaterialTheme.colorScheme.primary
            ),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .rootedEnter(1, true)
        )

        Spacer(modifier = Modifier.height(RootedSpacing.md))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .rootedEnter(2, true),
            horizontalArrangement = Arrangement.spacedBy(RootedSpacing.lg),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TagFilterChip(
                label = "All",
                isSelected = uiState.selectedTag == null,
                onClick = { viewModel.setSelectedTag(null) }
            )
            JournalTag.entries.forEach { tag ->
                TagFilterChip(
                    label = tag.name.lowercase().replaceFirstChar { it.uppercase() },
                    isSelected = uiState.selectedTag == tag,
                    onClick = { viewModel.setSelectedTag(tag) }
                )
            }
        }

        Spacer(modifier = Modifier.height(RootedSpacing.md))
        Hairline()

        if (uiState.entries.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = RootedSpacing.xxl),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Begin with one line.",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = LiterataFontFamily,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(RootedSpacing.md))
                TextButton(onClick = onWriteClick) {
                    Text(
                        text = "Write your first thought",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        } else {
            val grouped = uiState.entries.groupBy { entry ->
                LocalDate.ofEpochDay(entry.dateEpochDay).format(monthFormatter).uppercase()
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .rootedEnter(3, true)
            ) {
                grouped.forEach { (monthLabel, monthEntries) ->
                    item {
                        Text(
                            text = monthLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = RootedSpacing.md)
                        )
                    }
                    items(monthEntries, key = { it.id }) { entry ->
                        JournalEntryRow(
                            entry = entry,
                            dateFormatter = dateFormatter,
                            onClick = { onEntryClick(entry.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TagFilterChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(vertical = RootedSpacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (isSelected) {
            Spacer(modifier = Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .height(2.dp)
                    .width(16.dp)
                    .background(RootedTheme.colors.accent)
            )
        }
    }
}

@Composable
fun JournalEntryRow(
    entry: JournalEntry,
    dateFormatter: DateTimeFormatter,
    onClick: () -> Unit
) {
    val dateStr = LocalDate.ofEpochDay(entry.dateEpochDay).format(dateFormatter)
    val bodyPreview = entry.body.lines().take(2).joinToString(" ").let {
        if (it.length > 120) it.take(120) + "..." else it
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = RootedSpacing.md)
    ) {
        Text(
            text = dateStr,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(RootedSpacing.xs))
        Text(
            text = bodyPreview,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = LiterataFontFamily
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2
        )
        if (entry.tags.isNotEmpty()) {
            Spacer(modifier = Modifier.height(RootedSpacing.xs))
            Row(
                horizontalArrangement = Arrangement.spacedBy(RootedSpacing.sm)
            ) {
                entry.tags.forEach { tag ->
                    Text(
                        text = "· ${tag.name.lowercase()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(RootedSpacing.md))
        Hairline()
    }
}
