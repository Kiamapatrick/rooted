package com.rooted.app.feature.academics

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
import com.rooted.app.domain.util.AcademicProgressCalculator
import com.rooted.app.domain.util.AcademicProgressSummary
import com.rooted.app.domain.util.ProgressCount
import com.rooted.app.domain.util.TopicLinkKind
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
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
        onItemToggle = { item, currentDone -> viewModel.toggleItem(item, currentDone) },
        onUnitsClick = onUnitsClick,
        onLabsClick = onLabsClick,
        onOpenItemsClick = onOpenItemsClick
    )

    val prompt = uiState.pendingTopicPrompt
    if (prompt != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var selectedIds by remember(prompt) {
            mutableStateOf(prompt.topics.map { it.id }.toSet())
        }

        ModalBottomSheet(
            onDismissRequest = { viewModel.dismissTopicPrompt() },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = RootedSpacing.screenHorizontal)
                    .padding(bottom = RootedSpacing.xl)
            ) {
                val heading = when (prompt.kind) {
                    TopicLinkKind.Read -> "Mark topics as Read?"
                    TopicLinkKind.Recall -> "Mark topics as Recalled?"
                }
                Text(
                    text = heading,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(RootedSpacing.md))

                prompt.topics.forEach { topic ->
                    val checked = topic.id in selectedIds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clickable(role = Role.Checkbox) {
                                selectedIds = if (checked) {
                                    selectedIds - topic.id
                                } else {
                                    selectedIds + topic.id
                                }
                            }
                            .padding(vertical = RootedSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = topic.topic,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(RootedSpacing.md))
                        Checkbox(
                            checked = checked,
                            onCheckedChange = null,
                            colors = CheckboxDefaults.colors(
                                checkedColor = MaterialTheme.colorScheme.primary,
                                checkmarkColor = MaterialTheme.colorScheme.onPrimary,
                                uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Hairline()
                }

                Spacer(modifier = Modifier.height(RootedSpacing.lg))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(RootedSpacing.sm)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.dismissTopicPrompt() },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("Not now", style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = { viewModel.markPendingTopics(selectedIds) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("Mark", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun AcademicsScreenContent(
    uiState: AcademicsUiState,
    modifier: Modifier = Modifier,
    onPreviousDayClick: () -> Unit = {},
    onNextDayClick: () -> Unit = {},
    onTodayClick: () -> Unit = {},
    onItemToggle: (PlanItem, Boolean) -> Unit = { _, _ -> },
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

        // Coverage section (tappable -> Units)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onUnitsClick)
                .padding(bottom = RootedSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(RootedSpacing.sm)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "COVERAGE",
                    style = RootedTheme.type.label,
                    color = RootedTheme.colors.accentText
                )
                Icon(
                    painter = painterResource(id = R.drawable.ic_chevron_right),
                    contentDescription = "Open Units",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
            AcademicProgressBars(
                read = uiState.progress.overallRead,
                recalled = uiState.progress.overallRecalled,
                practised = uiState.progress.overallPractised
            )
        }

        Hairline()
        Spacer(modifier = Modifier.height(RootedSpacing.sm))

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
                    tint = if (uiState.selectedDate > uiState.minDate) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                    },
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
                    tint = if (uiState.selectedDate < uiState.maxDate) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                    },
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

            // Done count above the day list
            val requiredItems = dayPlan.items.filter { it.required }
            val doneRequired = requiredItems.count { uiState.checks[it.id] ?: it.initialDone }
            val doneLabel = if (uiState.isToday) {
                "$doneRequired of ${requiredItems.size} done today"
            } else {
                "$doneRequired of ${requiredItems.size} done"
            }
            Text(
                text = doneLabel,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = RootedSpacing.sm)
            )
            Hairline()

            // Plan items list
            dayPlan.items.forEach { item ->
                val done = uiState.checks[item.id] ?: item.initialDone
                val isNow = uiState.isToday &&
                    !uiState.currentTime.isBefore(item.start) &&
                    uiState.currentTime.isBefore(item.end)
                AcademicItemRow(
                    item = item,
                    done = done,
                    isNow = isNow,
                    timeFormatter = timeFormatter,
                    onToggle = { onItemToggle(item, done) }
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
    isNow: Boolean,
    timeFormatter: DateTimeFormatter,
    onToggle: () -> Unit
) {
    val unitPrefix = remember(item.title) {
        AcademicProgressCalculator.unitPrefixFromTitle(item.title)
    }
    val detailTitle = remember(item.title, unitPrefix) {
        if (unitPrefix != null) {
            item.title.substringAfter(':').trim().ifEmpty { item.title }
        } else {
            item.title
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .defaultMinSize(minHeight = 48.dp)
            .clickable(
                onClickLabel = "Toggle ${item.title}",
                role = Role.Checkbox,
                onClick = onToggle
            )
            .alpha(if (done) 0.58f else 1f)
            .padding(vertical = RootedSpacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isNow) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight()
                    .background(RootedTheme.colors.accent)
            )
            Spacer(modifier = Modifier.width(RootedSpacing.sm))
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(RootedSpacing.sm)
            ) {
                Text(
                    text = "${item.start.format(timeFormatter)} – ${item.end.format(timeFormatter)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (isNow) {
                    Text(
                        text = "NOW",
                        style = RootedTheme.type.label,
                        color = RootedTheme.colors.accentText
                    )
                }
                if (!item.required || item.kind == "optional") {
                    Text(
                        text = "Optional",
                        style = RootedTheme.type.label,
                        color = RootedTheme.colors.accentText
                    )
                }
            }
            if (unitPrefix != null) {
                Text(
                    text = unitPrefix.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = detailTitle,
                style = MaterialTheme.typography.bodyMedium,
                color = if (done) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
        }

        Spacer(modifier = Modifier.width(RootedSpacing.md))

        Checkbox(
            checked = done,
            onCheckedChange = null,
            colors = CheckboxDefaults.colors(
                checkedColor = MaterialTheme.colorScheme.primary,
                checkmarkColor = MaterialTheme.colorScheme.onPrimary,
                uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            modifier = Modifier.size(24.dp)
        )
    }
}

private fun previewUiState(): AcademicsUiState = AcademicsUiState(
    selectedDate = LocalDate.of(2026, 12, 22),
    currentTime = LocalTime.of(8, 30),
    daysToExams = 27,
    isToday = true,
    progress = AcademicProgressSummary(
        units = emptyList(),
        overallRead = ProgressCount(12, 240),
        overallRecalled = ProgressCount(1, 240),
        overallPractised = ProgressCount(0, 240)
    ),
    dayPlan = PlanDay(
        date = LocalDate.of(2026, 12, 22),
        phase = "Content coverage",
        note = "",
        items = listOf(
            PlanItem(
                id = "2026-12-22:b1",
                kind = "study",
                start = LocalTime.of(5, 30),
                end = LocalTime.of(7, 30),
                title = "DAA: M1: Python primer, OOP",
                alarm = "full",
                required = true,
                initialDone = true
            ),
            PlanItem(
                id = "2026-12-22:b2",
                kind = "study",
                start = LocalTime.of(8, 0),
                end = LocalTime.of(10, 0),
                title = "Cloud: M1: Service models and deployment",
                alarm = "full",
                required = true,
                initialDone = false
            ),
            PlanItem(
                id = "2026-12-22:phone",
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

@Preview(name = "Light Preview", showBackground = true)
@Composable
private fun AcademicsScreenPreviewLight() {
    RootedTheme(darkTheme = false) {
        AcademicsScreenContent(uiState = previewUiState())
    }
}

@Preview(name = "Dark Preview", showBackground = true)
@Composable
private fun AcademicsScreenPreviewDark() {
    RootedTheme(darkTheme = true) {
        AcademicsScreenContent(uiState = previewUiState())
    }
}
