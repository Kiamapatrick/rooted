package com.rooted.app.feature.academics

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rooted.app.R
import com.rooted.app.core.design.ContentRow
import com.rooted.app.core.design.Hairline
import com.rooted.app.core.design.RootedMotion
import com.rooted.app.core.design.RootedSpacing
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.core.design.rememberReducedMotion
import com.rooted.app.domain.model.AcademicUnit
import com.rooted.app.domain.model.PlanDay
import com.rooted.app.domain.model.PlanItem
import com.rooted.app.domain.util.AcademicProgressCalculator
import com.rooted.app.domain.util.AcademicProgressSummary
import com.rooted.app.domain.util.ProgressCount
import com.rooted.app.domain.util.TopicLinkKind
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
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
        onSelectDate = { date -> viewModel.selectDate(date) },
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
    onSelectDate: (LocalDate) -> Unit = {},
    onItemToggle: (PlanItem, Boolean) -> Unit = { _, _ -> },
    onUnitsClick: () -> Unit = {},
    onLabsClick: () -> Unit = {},
    onOpenItemsClick: () -> Unit = {}
) {
    val dateFormatter = remember {
        DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault())
    }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm") }
    val unitNameByKey = remember(uiState.allUnits) {
        uiState.allUnits.associate { it.key to it.name.substringBefore(" (").trim() }
    }

    val titleText = if (uiState.isToday) {
        "Today"
    } else {
        uiState.selectedDate.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())
    }

    val stripState = rememberLazyListState()
    LaunchedEffect(uiState.allDays.size, uiState.today) {
        val todayIndex = uiState.allDays.indexOfFirst { it.date == uiState.today }
        if (todayIndex >= 0) {
            stripState.scrollToItem((todayIndex - 1).coerceAtLeast(0))
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        // 1. Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = RootedSpacing.screenHorizontal)
                .padding(top = RootedSpacing.md, bottom = RootedSpacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = uiState.selectedDate.format(dateFormatter),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = uiState.daysToExams.toString(),
                    style = MaterialTheme.typography.displaySmall,
                    color = RootedTheme.colors.accentText
                )
                Text(
                    text = if (uiState.daysToExams == 1L) "day to exams" else "days to exams",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 2. Horizontal day strip
        if (uiState.allDays.isNotEmpty()) {
            LazyRow(
                state = stripState,
                contentPadding = PaddingValues(horizontal = RootedSpacing.screenHorizontal),
                horizontalArrangement = Arrangement.spacedBy(RootedSpacing.xs),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = RootedSpacing.lg)
            ) {
                itemsIndexed(uiState.allDays, key = { _, day -> day.date.toEpochDay() }) { _, day ->
                    val isSelected = day.date == uiState.selectedDate
                    val required = day.items.filter { it.required }
                    val allDone = required.isNotEmpty() && required.all {
                        uiState.checks[it.id] ?: it.initialDone
                    }
                    DayStripCell(
                        date = day.date,
                        selected = isSelected,
                        allDone = allDone,
                        onClick = { onSelectDate(day.date) }
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = RootedSpacing.screenHorizontal)
        ) {
            val dayPlan = uiState.dayPlan
            val runningNowItem = if (uiState.isToday && dayPlan != null) {
                dayPlan.items.firstOrNull { item ->
                    !uiState.currentTime.isBefore(item.start) &&
                        uiState.currentTime.isBefore(item.end) &&
                        !(uiState.checks[item.id] ?: item.initialDone)
                }
            } else {
                null
            }

            // 3. Now panel (only for today)
            if (uiState.isToday && dayPlan != null) {
                val required = dayPlan.items.filter { it.required }
                val allRequiredDone = required.isNotEmpty() && required.all {
                    uiState.checks[it.id] ?: it.initialDone
                }
                val nextUpcomingItem = dayPlan.items.firstOrNull { item ->
                    item.required &&
                        uiState.currentTime.isBefore(item.start) &&
                        !(uiState.checks[item.id] ?: item.initialDone)
                }

                when {
                    runningNowItem != null -> {
                        NowHeroPanel(
                            item = runningNowItem,
                            currentTime = uiState.currentTime,
                            unitFullName = fullUnitLabel(runningNowItem, unitNameByKey),
                            timeFormatter = timeFormatter,
                            onMarkDone = { onItemToggle(runningNowItem, false) }
                        )
                        Spacer(modifier = Modifier.height(RootedSpacing.lg))
                    }
                    allRequiredDone -> {
                        HeroStatusPanel(
                            eyebrow = "Today",
                            title = "All done today",
                            subtitle = "Every required block is ticked."
                        )
                        Spacer(modifier = Modifier.height(RootedSpacing.lg))
                    }
                    nextUpcomingItem != null -> {
                        HeroStatusPanel(
                            eyebrow = "Next · ${nextUpcomingItem.start.format(timeFormatter)}",
                            title = fullUnitLabel(nextUpcomingItem, unitNameByKey),
                            subtitle = detailTextForItem(nextUpcomingItem)
                        )
                        Spacer(modifier = Modifier.height(RootedSpacing.lg))
                    }
                }
            }

            // Day's note (hide if empty; phase heading removed)
            if (dayPlan != null && dayPlan.note.isNotBlank()) {
                Text(
                    text = dayPlan.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = RootedSpacing.md)
                )
            }

            // 4. Other items (never repeat the Now item)
            if (dayPlan != null) {
                val listItems = if (runningNowItem != null) {
                    dayPlan.items.filter { it.id != runningNowItem.id }
                } else {
                    dayPlan.items
                }
                listItems.forEach { item ->
                    val done = uiState.checks[item.id] ?: item.initialDone
                    CompactBlockRow(
                        item = item,
                        done = done,
                        timeFormatter = timeFormatter,
                        onToggle = { onItemToggle(item, done) }
                    )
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
            Hairline()

            // 5. Compact coverage row opening Units
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clickable(onClick = onUnitsClick)
                    .padding(vertical = RootedSpacing.md),
                verticalArrangement = Arrangement.spacedBy(RootedSpacing.sm)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Coverage",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(RootedSpacing.xs),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${uiState.progress.overallRead.percentText} read",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Icon(
                            painter = painterResource(id = R.drawable.ic_chevron_right),
                            contentDescription = "Open Units",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                LayeredCoverageBar(
                    read = uiState.progress.overallRead,
                    recalled = uiState.progress.overallRecalled,
                    practised = uiState.progress.overallPractised,
                    height = 8.dp
                )
            }
            Hairline()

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
}

@Composable
private fun DayStripCell(
    date: LocalDate,
    selected: Boolean,
    allDone: Boolean,
    onClick: () -> Unit
) {
    val shortDay = remember(date) {
        date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())
    }
    val containerColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.background
    }
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onBackground
    }

    Column(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 64.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(containerColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = shortDay,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) contentColor else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.titleMedium,
            color = contentColor
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(
                    if (allDone) {
                        RootedTheme.colors.accent
                    } else {
                        containerColor
                    }
                )
        )
    }
}

@Composable
private fun NowHeroPanel(
    item: PlanItem,
    currentTime: LocalTime,
    unitFullName: String,
    timeFormatter: DateTimeFormatter,
    onMarkDone: () -> Unit
) {
    val reducedMotion = rememberReducedMotion()
    val totalMinutes = Duration.between(item.start, item.end).toMinutes().coerceAtLeast(1)
    val elapsedMinutes = Duration.between(item.start, currentTime).toMinutes().coerceIn(0, totalMinutes)
    val remainingMinutes = (totalMinutes - elapsedMinutes).coerceAtLeast(0)
    val targetFraction = elapsedMinutes.toFloat() / totalMinutes.toFloat()

    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(
            durationMillis = if (reducedMotion) 0 else RootedMotion.durationMedium,
            easing = RootedMotion.standard
        ),
        label = "now_elapsed"
    )

    val timeLeftText = if (remainingMinutes >= 60) {
        val h = remainingMinutes / 60
        val m = remainingMinutes % 60
        if (m == 0L) "$h h left" else "$h h $m min left"
    } else {
        "$remainingMinutes min left"
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = RootedTheme.colors.nowContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(RootedSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(RootedSpacing.sm)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Now · until ${item.end.format(timeFormatter)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = RootedTheme.colors.nowAccent
                )
                Text(
                    text = timeLeftText,
                    style = MaterialTheme.typography.labelLarge,
                    color = RootedTheme.colors.nowAccent
                )
            }

            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = unitFullName,
                style = MaterialTheme.typography.headlineSmall,
                color = RootedTheme.colors.nowContent
            )
            Text(
                text = detailTextForItem(item),
                style = MaterialTheme.typography.bodyMedium,
                color = RootedTheme.colors.nowContent.copy(alpha = 0.85f)
            )

            Spacer(modifier = Modifier.height(RootedSpacing.xs))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(RootedTheme.colors.nowTrack)
            ) {
                if (animatedFraction > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(animatedFraction.coerceIn(0f, 1f))
                            .clip(RoundedCornerShape(3.dp))
                            .background(RootedTheme.colors.nowAccent)
                    )
                }
            }

            Spacer(modifier = Modifier.height(RootedSpacing.sm))
            Button(
                onClick = onMarkDone,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RootedTheme.colors.nowButtonContainer,
                    contentColor = RootedTheme.colors.nowButtonContent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Text(
                    text = "Mark done",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun HeroStatusPanel(
    eyebrow: String,
    title: String,
    subtitle: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = RootedTheme.colors.nowContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(RootedSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(RootedSpacing.xs)
        ) {
            Text(
                text = eyebrow,
                style = MaterialTheme.typography.labelLarge,
                color = RootedTheme.colors.nowAccent
            )
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = RootedTheme.colors.nowContent
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = RootedTheme.colors.nowContent.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
private fun CompactBlockRow(
    item: PlanItem,
    done: Boolean,
    timeFormatter: DateTimeFormatter,
    onToggle: () -> Unit
) {
    val reducedMotion = rememberReducedMotion()
    val unitPrefix = remember(item.title) {
        AcademicProgressCalculator.unitPrefixFromTitle(item.title)
    }
    val heading = remember(item, unitPrefix) {
        val base = unitPrefix ?: item.title.substringBefore(":").trim()
        when (item.kind) {
            "test" -> "$base test"
            "review" -> "Recall"
            "optional" -> base
            else -> base
        }
    }
    val shortText = remember(item) { detailTextForItem(item) }

    val circleFill by animateColorAsState(
        targetValue = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background,
        animationSpec = tween(if (reducedMotion) 0 else RootedMotion.durationShort),
        label = "tick_fill"
    )
    val circleBorder by animateColorAsState(
        targetValue = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(if (reducedMotion) 0 else RootedMotion.durationShort),
        label = "tick_border"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clickable(
                role = Role.Checkbox,
                onClickLabel = "Toggle ${item.title}",
                onClick = onToggle
            )
            .padding(vertical = RootedSpacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = item.start.format(timeFormatter),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .width(52.dp)
                .alpha(if (done) 0.6f else 1f)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = RootedSpacing.sm)
                .alpha(if (done) 0.58f else 1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(RootedSpacing.xs),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = heading,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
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
                text = shortText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(circleFill)
                .border(width = 1.5.dp, color = circleBorder, shape = CircleShape)
                .semantics {
                    contentDescription = if (done) "Done" else "Not done"
                },
            contentAlignment = Alignment.Center
        ) {
            if (done) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_check),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

private fun fullUnitLabel(item: PlanItem, unitNameByKey: Map<String, String>): String {
    val prefix = AcademicProgressCalculator.unitPrefixFromTitle(item.title) ?: return item.title
    return unitNameByKey[prefix] ?: prefix
}

private fun detailTextForItem(item: PlanItem): String {
    val index = item.title.indexOf(':')
    return if (index >= 0) {
        item.title.substring(index + 1).trim().ifEmpty { item.title }
    } else {
        item.title
    }
}

private fun previewUiState(): AcademicsUiState {
    val d1 = LocalDate.of(2026, 12, 21)
    val d2 = LocalDate.of(2026, 12, 22)
    val d3 = LocalDate.of(2026, 12, 23)
    val d4 = LocalDate.of(2026, 12, 24)
    val itemsD1 = listOf(
        PlanItem("d1:b1", "study", LocalTime.of(5, 30), LocalTime.of(7, 30), "DAA: M1: Python primer", "full", true, true)
    )
    val itemsD2 = listOf(
        PlanItem("d2:b1", "study", LocalTime.of(5, 30), LocalTime.of(7, 30), "Cloud: Fundamentals and NIST", "full", true, true),
        PlanItem("d2:b2", "study", LocalTime.of(8, 0), LocalTime.of(10, 0), "Economics: Scarcity and PPF", "full", true, true),
        PlanItem("d2:b3", "study", LocalTime.of(10, 30), LocalTime.of(12, 30), "SE: Weeks 1–3: ethics, process models, RUP, agile, XP", "full", true, false),
        PlanItem("d2:t1", "test", LocalTime.of(18, 0), LocalTime.of(19, 15), "Cloud: Closed-book, M1", "full", true, false),
        PlanItem("d2:t2", "test", LocalTime.of(19, 30), LocalTime.of(20, 45), "Economics: Closed-book, T1–3", "notify", true, false),
        PlanItem("d2:r1", "review", LocalTime.of(21, 0), LocalTime.of(21, 30), "SE: Blank-page recall", "notify", true, false)
    )
    return AcademicsUiState(
        today = d2,
        selectedDate = d2,
        currentTime = LocalTime.of(10, 50),
        daysToExams = 27,
        isToday = true,
        allUnits = listOf(
            AcademicUnit("SE", "Software Engineering 1 (ICS 2302)"),
            AcademicUnit("Cloud", "Cloud Computing")
        ),
        allDays = listOf(
            PlanDay(d1, "Coverage", "", itemsD1),
            PlanDay(d2, "Coverage", "", itemsD2),
            PlanDay(d3, "Coverage", "", emptyList()),
            PlanDay(d4, "Coverage", "", emptyList())
        ),
        dayPlan = PlanDay(d2, "Coverage", "", itemsD2),
        progress = AcademicProgressSummary(
            units = emptyList(),
            overallRead = ProgressCount(177, 800),
            overallRecalled = ProgressCount(68, 800),
            overallPractised = ProgressCount(20, 800)
        )
    )
}

@Preview(name = "Today Light", showBackground = true)
@Composable
private fun AcademicsScreenPreviewLight() {
    RootedTheme(darkTheme = false) {
        AcademicsScreenContent(uiState = previewUiState())
    }
}

@Preview(name = "Today Dark", showBackground = true)
@Composable
private fun AcademicsScreenPreviewDark() {
    RootedTheme(darkTheme = true) {
        AcademicsScreenContent(uiState = previewUiState())
    }
}
