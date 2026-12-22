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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rooted.app.R
import com.rooted.app.core.design.ContentRow
import com.rooted.app.core.design.Hairline
import com.rooted.app.core.design.RootedSpacing
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.core.design.ScreenHeader
import com.rooted.app.domain.model.PlanDay
import com.rooted.app.domain.model.PlanItem
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun AcademicsScreen(
    viewModel: AcademicsViewModel,
    modifier: Modifier = Modifier,
    onUnitsClick: () -> Unit = {},
    onLabsClick: () -> Unit = {},
    onOpenItemsClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refresh()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            viewModel.refresh()
        }
    }

    AcademicsScreenContent(
        uiState = uiState,
        modifier = modifier,
        onPreviousDayClick = { viewModel.selectPreviousDay() },
        onNextDayClick = { viewModel.selectNextDay() },
        onTodayClick = { viewModel.selectToday() },
        onItemToggle = { itemId, currentDone -> viewModel.toggleItem(itemId, currentDone) },
        onUnitsClick = onUnitsClick,
        onLabsClick = onLabsClick,
        onOpenItemsClick = onOpenItemsClick
    )
}

@Composable
fun AcademicsScreenContent(
    uiState: AcademicsUiState,
    modifier: Modifier = Modifier,
    onPreviousDayClick: () -> Unit = {},
    onNextDayClick: () -> Unit = {},
    onTodayClick: () -> Unit = {},
    onItemToggle: (String, Boolean) -> Unit = { _, _ -> },
    onUnitsClick: () -> Unit = {},
    onLabsClick: () -> Unit = {},
    onOpenItemsClick: () -> Unit = {}
) {
    val formattedDate = remember(uiState.selectedDate) {
        uiState.selectedDate.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.getDefault())).uppercase()
    }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = RootedSpacing.screenHorizontal)
    ) {
        ScreenHeader(
            overline = formattedDate,
            title = "Academics",
            trailing = {
                val daysText = if (uiState.daysToExams == 1L) "1 day to exams" else "${uiState.daysToExams} days to exams"
                Text(
                    text = daysText,
                    style = MaterialTheme.typography.labelMedium,
                    color = RootedTheme.colors.accentText
                )
            }
        )

        // Navigation controls for dates (Previous, Today, Next)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = RootedSpacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onPreviousDayClick,
                enabled = uiState.selectedDate > uiState.minDate,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_chevron_right),
                    contentDescription = "Previous day",
                    tint = if (uiState.selectedDate > uiState.minDate) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
                    modifier = Modifier
                        .size(24.dp)
                        .graphicsLayer(scaleX = -1f)
                )
                Spacer(modifier = Modifier.width(RootedSpacing.xs))
                Text("Previous", style = MaterialTheme.typography.bodyMedium)
            }

            TextButton(
                onClick = onTodayClick,
                enabled = !uiState.isToday,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Text(
                    text = "Today",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (!uiState.isToday) RootedTheme.colors.accentText else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            TextButton(
                onClick = onNextDayClick,
                enabled = uiState.selectedDate < uiState.maxDate,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Text("Next", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.width(RootedSpacing.xs))
                Icon(
                    painter = painterResource(id = R.drawable.ic_chevron_right),
                    contentDescription = "Next day",
                    tint = if (uiState.selectedDate < uiState.maxDate) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Hairline()
        Spacer(modifier = Modifier.height(RootedSpacing.md))

        // Day Phase and Note (hide if empty)
        val dayPlan = uiState.dayPlan
        if (dayPlan != null) {
            val hasPhase = dayPlan.phase.isNotBlank()
            val hasNote = dayPlan.note.isNotBlank()

            if (hasPhase || hasNote) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = RootedSpacing.md)
                ) {
                    if (hasPhase) {
                        Text(
                            text = dayPlan.phase.uppercase(),
                            style = RootedTheme.type.label,
                            color = RootedTheme.colors.accentText
                        )
                        Spacer(modifier = Modifier.height(RootedSpacing.xs))
                    }
                    if (hasNote) {
                        Text(
                            text = dayPlan.note,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Hairline()
                Spacer(modifier = Modifier.height(RootedSpacing.md))
            }

            // Plan items list
            dayPlan.items.forEach { item ->
                val done = uiState.checks[item.id] ?: item.initialDone
                AcademicItemRow(
                    item = item,
                    done = done,
                    timeFormatter = timeFormatter,
                    onToggle = { onItemToggle(item.id, done) }
                )
                Hairline()
            }
        } else {
            Text(
                text = "No study blocks scheduled for this date.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = RootedSpacing.lg)
            )
        }

        Spacer(modifier = Modifier.height(RootedSpacing.lg))

        ContentRow(
            title = "Units",
            supporting = "Eight units with read, recall, and practice progress",
            showChevron = true,
            onClick = onUnitsClick
        )
        ContentRow(
            title = "Mobile labs",
            supporting = "Explain, code from memory, and check off each lab",
            showChevron = true,
            onClick = onLabsClick
        )
        ContentRow(
            title = "Open items",
            supporting = "Follow-ups and practical checks to clear",
            showChevron = true,
            onClick = onOpenItemsClick
        )

        Spacer(modifier = Modifier.height(RootedSpacing.xl))
    }
}

@Composable
private fun AcademicItemRow(
    item: PlanItem,
    done: Boolean,
    timeFormatter: DateTimeFormatter,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clickable(
                onClickLabel = "Toggle ${item.title}",
                role = Role.Checkbox,
                onClick = onToggle
            )
            .padding(vertical = RootedSpacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(RootedSpacing.xs)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(RootedSpacing.sm)
            ) {
                Text(
                    text = "${item.start.format(timeFormatter)} - ${item.end.format(timeFormatter)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!item.required || item.kind == "optional") {
                    Text(
                        text = "Optional",
                        style = RootedTheme.type.label,
                        color = RootedTheme.colors.accentText
                    )
                }
            }
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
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
}

@Preview(name = "Light Preview", showBackground = true)
@Composable
private fun AcademicsScreenPreviewLight() {
    RootedTheme(darkTheme = false) {
        AcademicsScreenContent(
            uiState = AcademicsUiState(
                selectedDate = LocalDate.of(2026, 12, 21),
                daysToExams = 28,
                isToday = true,
                dayPlan = PlanDay(
                    date = LocalDate.of(2026, 12, 21),
                    phase = "Content coverage",
                    note = "Day 1 of study plan",
                    items = listOf(
                        PlanItem(
                            id = "2026-12-21:b1",
                            kind = "study",
                            start = LocalTime.of(5, 30),
                            end = LocalTime.of(7, 30),
                            title = "DAA: M1: Python primer, OOP",
                            alarm = "full",
                            required = true,
                            initialDone = true
                        ),
                        PlanItem(
                            id = "2026-12-21:phone",
                            kind = "optional",
                            start = LocalTime.of(15, 30),
                            end = LocalTime.of(17, 0),
                            title = "Phone (optional): flashcards and quick re-read",
                            alarm = "none",
                            required = false,
                            initialDone = false
                        )
                    )
                )
            )
        )
    }
}

@Preview(name = "Dark Preview", showBackground = true)
@Composable
private fun AcademicsScreenPreviewDark() {
    RootedTheme(darkTheme = true) {
        AcademicsScreenContent(
            uiState = AcademicsUiState(
                selectedDate = LocalDate.of(2026, 12, 21),
                daysToExams = 28,
                isToday = true,
                dayPlan = PlanDay(
                    date = LocalDate.of(2026, 12, 21),
                    phase = "Content coverage",
                    note = "Day 1 of study plan",
                    items = listOf(
                        PlanItem(
                            id = "2026-12-21:b1",
                            kind = "study",
                            start = LocalTime.of(5, 30),
                            end = LocalTime.of(7, 30),
                            title = "DAA: M1: Python primer, OOP",
                            alarm = "full",
                            required = true,
                            initialDone = true
                        )
                    )
                )
            )
        )
    }
}
