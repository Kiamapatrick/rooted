package com.rooted.app.feature.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rooted.app.R
import com.rooted.app.core.design.ContentRow
import com.rooted.app.core.design.FigtreeFontFamily
import com.rooted.app.core.design.Hairline
import com.rooted.app.core.design.LiterataFontFamily
import com.rooted.app.core.design.RootedMotion
import com.rooted.app.core.design.RootedSpacing
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.core.design.ScreenHeader
import com.rooted.app.core.design.rememberReducedMotion
import com.rooted.app.core.design.rootedEnter
import com.rooted.app.domain.model.DayReadings
import com.rooted.app.domain.model.Reading
import com.rooted.app.domain.model.ReadingKind
import com.rooted.app.domain.model.ReadingSegment
import com.rooted.app.domain.model.VerseOfTheDayText
import com.rooted.app.domain.util.elapsedSince
import com.rooted.app.domain.util.encouragement
import com.rooted.app.feature.faith.displayLabel
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object HomeSessionState {
    var isFirstOpen = true
}

@Composable
fun OnResumeEffect(onResumed: () -> Unit) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                onResumed()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
}

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    todayViewModel: HomeTodayViewModel,
    modifier: Modifier = Modifier,
    onSettingsClick: () -> Unit,
    onNavigateToFaith: () -> Unit,
    onNavigateToFitness: () -> Unit,
    onNavigateToNutrition: () -> Unit,
    onNavigateToJournal: () -> Unit,
    onNavigateToReadings: (LocalDate) -> Unit = {},
    onNavigateToReader: (Long, Int, Int, Int) -> Unit,
    onNavigateToAcademics: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val todayState by todayViewModel.state.collectAsStateWithLifecycle()
    OnResumeEffect {
        viewModel.refresh()
        todayViewModel.refresh()
    }
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(30_000L)
            viewModel.refresh()
            todayViewModel.refresh()
        }
    }

    var showDatePicker by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }

    HomeScreenContent(
        uiState = uiState,
        today = uiState.today,
        todayState = todayState,
        modifier = modifier,
        onSettingsClick = onSettingsClick,
        onCounterClick = { showDatePicker = true },
        onBeginAgainClick = { showResetDialog = true },
        onNavigateToFaith = onNavigateToFaith,
        onNavigateToFitness = onNavigateToFitness,
        onNavigateToNutrition = onNavigateToNutrition,
        onNavigateToJournal = onNavigateToJournal,
        onNavigateToReadings = onNavigateToReadings,
        onNavigateToReader = onNavigateToReader,
        onNavigateToAcademics = onNavigateToAcademics
    )

    if (showDatePicker) {
        RootedDatePickerDialog(
            initialDate = uiState.startDate,
            today = uiState.today,
            onDateSelected = { date -> viewModel.setStartDate(date) },
            onDismiss = { showDatePicker = false }
        )
    }

    if (showResetDialog) {
        BeginAgainDialog(
            onConfirm = { viewModel.resetToday() },
            onDismiss = { showResetDialog = false }
        )
    }
}

@Composable
fun HomeScreenContent(
    uiState: HomeUiState,
    today: LocalDate,
    todayState: HomeTodayState = HomeTodayState(),
    modifier: Modifier = Modifier,
    onSettingsClick: () -> Unit,
    onCounterClick: () -> Unit,
    onBeginAgainClick: () -> Unit,
    onNavigateToFaith: () -> Unit,
    onNavigateToFitness: () -> Unit,
    onNavigateToNutrition: () -> Unit,
    onNavigateToJournal: () -> Unit,
    onNavigateToReadings: (LocalDate) -> Unit,
    onNavigateToReader: (Long, Int, Int, Int) -> Unit,
    onNavigateToAcademics: () -> Unit = {}
) {
    val reducedMotion = rememberReducedMotion()

    var hour by remember { mutableStateOf(LocalTime.now().hour) }
    LaunchedEffect(Unit) {
        while (true) {
            hour = LocalTime.now().hour
            delay(30_000)
        }
    }

    val todayText = remember(today) {
        today.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault())).uppercase()
    }

    val gearInteractionSource = remember { MutableInteractionSource() }
    val gearIsPressed by gearInteractionSource.collectIsPressedAsState()
    val gearScale by animateFloatAsState(
        targetValue = if (gearIsPressed && !reducedMotion) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "gear_press_scale"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = RootedSpacing.screenHorizontal)
    ) {
        ScreenHeader(
            overline = todayText,
            title = greeting(hour),
            modifier = Modifier.rootedEnter(0, true),
            trailing = {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .graphicsLayer(scaleX = gearScale, scaleY = gearScale)
                        .clickable(
                            interactionSource = gearInteractionSource,
                            indication = null,
                            onClickLabel = "Open settings",
                            onClick = onSettingsClick
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_settings_outlined),
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )

        // 1. Day counter block (moved to the top)
        val startMillis = uiState.startMillis
        val startDate = uiState.startDate
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .rootedEnter(1, true),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (startMillis != null && startDate != null) {
                CounterBlock(
                    startMillis = startMillis,
                    startDate = startDate,
                    reducedMotion = reducedMotion,
                    onClick = onCounterClick,
                    onBeginAgainClick = onBeginAgainClick
                )
            } else {
                ContentRow(
                    title = "Choose a start date",
                    supporting = "Tap to set a starting date",
                    onClick = onCounterClick,
                    showChevron = true
                )
            }
        }

        if (startMillis != null && startDate != null) {
            Spacer(modifier = Modifier.height(RootedSpacing.xl))
            Hairline()
        }

        Spacer(modifier = Modifier.height(RootedSpacing.sectionGap))

        // 2. Today's readings block
        TodaysReadingsBlock(
            dayReadings = uiState.dayReadings,
            onClick = { onNavigateToReadings(today) },
            modifier = Modifier.rootedEnter(2, true)
        )

        Spacer(modifier = Modifier.height(RootedSpacing.sectionGap))
        Hairline()
        Spacer(modifier = Modifier.height(RootedSpacing.sectionGap))

        // 3. Compact verse of the day
        CompactVerseOfTheDayBlock(
            vod = uiState.verseOfTheDay,
            onClick = { verse ->
                onNavigateToReader(verse.bookId, verse.chapter, verse.verseStart, verse.verseEnd)
            },
            modifier = Modifier.rootedEnter(3, true)
        )

        Spacer(modifier = Modifier.height(RootedSpacing.sectionGap))
        Hairline()
        Spacer(modifier = Modifier.height(RootedSpacing.sectionGap))

        // 4. Today cards
        val academicSummary = todayState.academicSummary
        val hasAcademics = academicSummary != null
        val otherDoneCount = listOf(
            todayState.workoutStatus != null,
            todayState.breakfast + todayState.lunch + todayState.dinner > 0,
            todayState.wroteToday
        ).count { it }
        val totalDone = if (hasAcademics) {
            otherDoneCount + if (academicSummary.allDone) 1 else 0
        } else {
            otherDoneCount
        }
        val totalCards = if (hasAcademics) 4 else 3

        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = RootedSpacing.md),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "TODAY",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "$totalDone of $totalCards done",
                style = MaterialTheme.typography.labelMedium,
                color = RootedTheme.colors.accentText
            )
        }

        var cardIndex = 4
        if (academicSummary != null) {
            TodayCard(
                title = "Academics",
                supporting = "${academicSummary.doneCount} of ${academicSummary.totalCount} · ${academicSummary.statusLine}",
                onClick = onNavigateToAcademics,
                modifier = Modifier.rootedEnter(cardIndex++, true),
                done = academicSummary.allDone
            )
        }
        TodayCard(
            title = "Prayer",
            supporting = rosaryLine(todayState.today.dayOfWeek),
            onClick = onNavigateToFaith,
            modifier = Modifier.rootedEnter(cardIndex++, true)
        )
        TodayCard(
            title = "Fitness",
            supporting = fitnessLine(todayState.today.dayOfWeek, todayState.workoutStatus),
            onClick = onNavigateToFitness,
            modifier = Modifier.rootedEnter(cardIndex++, true),
            done = todayState.workoutStatus != null
        )
        TodayCard(
            title = "Meals",
            supporting = mealLine(hour, todayState.breakfast, todayState.lunch, todayState.dinner),
            onClick = onNavigateToNutrition,
            modifier = Modifier.rootedEnter(cardIndex++, true),
            done = todayState.breakfast + todayState.lunch + todayState.dinner > 0
        )
        TodayCard(
            title = "Journal",
            supporting = journalLine(hour, todayState.wroteToday),
            onClick = onNavigateToJournal,
            modifier = Modifier.rootedEnter(cardIndex++, true),
            done = todayState.wroteToday
        )

        Spacer(modifier = Modifier.height(RootedSpacing.xl))
    }
}

@Composable
private fun TodaysReadingsBlock(
    dayReadings: DayReadings?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clickable(
                onClickLabel = "Open today's readings",
                onClick = onClick
            )
            .semantics(mergeDescendants = true) {}
    ) {
        Text(
            text = "TODAY'S READINGS",
            style = RootedTheme.type.label,
            color = RootedTheme.colors.accentText
        )
        Spacer(modifier = Modifier.height(RootedSpacing.sm))

        if (dayReadings != null && dayReadings.readings.isNotEmpty()) {
            Text(
                text = dayReadings.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(RootedSpacing.md))

            ReadingTimeline(readings = dayReadings.readings)

            Spacer(modifier = Modifier.height(RootedSpacing.md))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Read today's scriptures",
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.5.sp),
                    color = RootedTheme.colors.accentText
                )
                Spacer(modifier = Modifier.width(RootedSpacing.xs))
                Icon(
                    painter = painterResource(id = R.drawable.ic_chevron_right),
                    contentDescription = null,
                    tint = RootedTheme.colors.accentText,
                    modifier = Modifier.size(16.dp)
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Readings for today are not in the app yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(RootedSpacing.sm))
                Icon(
                    painter = painterResource(id = R.drawable.ic_chevron_right),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun ReadingTimeline(
    readings: List<Reading>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        readings.forEachIndexed { index, reading ->
            ReadingTimelineItem(
                reading = reading,
                isFirst = index == 0,
                isLast = index == readings.lastIndex
            )
        }
    }
}

@Composable
private fun ReadingTimelineItem(
    reading: Reading,
    isFirst: Boolean,
    isLast: Boolean,
    modifier: Modifier = Modifier
) {
    val isGospel = reading.kind == ReadingKind.GOSPEL
    val lineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
    val standardMarkerColor = MaterialTheme.colorScheme.tertiary
    val gospelMarkerColor = RootedTheme.colors.accent
    val gospelInnerColor = MaterialTheme.colorScheme.primary

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .padding(bottom = if (!isLast) RootedSpacing.md else 0.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .width(20.dp)
                .fillMaxHeight()
        ) {
            Canvas(
                modifier = Modifier.fillMaxSize()
            ) {
                val centerX = size.width / 2f
                val dotY = 8.dp.toPx()

                val radius = if (isGospel) 5.dp.toPx() else 3.5.dp.toPx()
                val gap = 3.dp.toPx()

                // Connecting line segment from top of item to above marker
                if (!isFirst) {
                    val lineEnd = (dotY - radius - gap).coerceAtLeast(0f)
                    if (lineEnd > 0f) {
                        drawLine(
                            color = lineColor,
                            start = Offset(centerX, 0f),
                            end = Offset(centerX, lineEnd),
                            strokeWidth = 1.5.dp.toPx()
                        )
                    }
                }

                // Connecting line segment from below marker to bottom of item
                if (!isLast) {
                    val lineStart = dotY + radius + gap
                    if (lineStart < size.height) {
                        drawLine(
                            color = lineColor,
                            start = Offset(centerX, lineStart),
                            end = Offset(centerX, size.height),
                            strokeWidth = 1.5.dp.toPx()
                        )
                    }
                }

                // Visual marker dot (line runs between markers, not through them)
                if (isGospel) {
                    drawCircle(
                        color = gospelMarkerColor,
                        radius = radius,
                        center = Offset(centerX, dotY)
                    )
                    drawCircle(
                        color = gospelInnerColor,
                        radius = 2.5.dp.toPx(),
                        center = Offset(centerX, dotY)
                    )
                } else {
                    drawCircle(
                        color = standardMarkerColor,
                        radius = radius,
                        center = Offset(centerX, dotY)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(RootedSpacing.xs))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = reading.kind.displayLabel().uppercase(Locale.getDefault()),
                style = MaterialTheme.typography.labelSmall,
                color = if (isGospel) RootedTheme.colors.accentText else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = reading.displayReference,
                style = if (isGospel) {
                    MaterialTheme.typography.titleMedium.copy(
                        fontFamily = LiterataFontFamily,
                        fontWeight = FontWeight.Medium
                    )
                } else {
                    MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = FigtreeFontFamily,
                        fontWeight = FontWeight.Medium
                    )
                },
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun CompactVerseOfTheDayBlock(
    vod: VerseOfTheDayText?,
    onClick: (VerseOfTheDayText) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (vod != null) {
                    Modifier.clickable(
                        onClickLabel = "Read ${vod.bookName} ${vod.chapter}:${vod.verseStart} in Bible reader",
                        onClick = { onClick(vod) }
                    )
                } else {
                    Modifier
                }
            )
    ) {
        if (vod != null) {
            Text(
                text = vod.text,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = LiterataFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontStyle = FontStyle.Italic,
                    lineHeight = 30.sp
                ),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 8,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(RootedSpacing.sm))
            val refStr = "${vod.bookName} ${vod.chapter}:${vod.verseStart}${if (vod.verseStart != vod.verseEnd) "-${vod.verseEnd}" else ""} - World English Bible"
            Text(
                text = refStr,
                style = RootedTheme.type.scriptureReference,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Text(
                text = "Today's verse will appear here.",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = LiterataFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontStyle = FontStyle.Italic,
                    lineHeight = 30.sp
                ),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 8,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(RootedSpacing.sm))
            Text(
                text = "Daily scripture",
                style = RootedTheme.type.scriptureReference,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CounterBlock(
    startMillis: Long,
    startDate: LocalDate,
    reducedMotion: Boolean,
    onClick: () -> Unit,
    onBeginAgainClick: () -> Unit
) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(startMillis) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }
    val elapsed = elapsedSince(startMillis, now)
    val progress by animateFloatAsState(
        targetValue = (elapsed.hours * 3600 + elapsed.minutes * 60 + elapsed.seconds) / 86_400f,
        animationSpec = if (reducedMotion) snap() else tween(durationMillis = 900),
        label = "day_ring"
    )
    val trackColor = MaterialTheme.colorScheme.outline
    val ringColor = RootedTheme.colors.accent
    val formattedSince = remember(startDate) {
        startDate.format(DateTimeFormatter.ofPattern("d MMM", Locale.getDefault()))
    }

    val sweep = remember { Animatable(if (reducedMotion) 1f else 0f) }
    LaunchedEffect(Unit) { sweep.animateTo(1f, tween(durationMillis = 900)) }

    val totalHours = elapsed.days * 24 + elapsed.hours
    val pulse = remember { Animatable(0f) }
    var lastHour by remember(startMillis) { mutableLongStateOf(totalHours) }
    LaunchedEffect(startMillis, totalHours) {
        val completedHour = totalHours > lastHour
        lastHour = totalHours
        if (completedHour && !reducedMotion) {
            pulse.snapTo(0f)
            pulse.animateTo(1f, tween(durationMillis = 1600))
            pulse.snapTo(0f)
        }
    }

    Box(
        modifier = Modifier
            .size(200.dp)
            .clickable(onClickLabel = "Change start date", onClick = onClick)
            .semantics(mergeDescendants = true) {},
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val stroke = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
            drawArc(trackColor, -90f, 360f, false, style = stroke)
            drawArc(ringColor, -90f, 360f * progress * sweep.value, false, style = stroke)
            val p = pulse.value
            if (p > 0f) {
                drawCircle(
                    color = ringColor.copy(alpha = 0.7f * (1f - p)),
                    radius = size.minDimension / 2f * (1f + 0.15f * p),
                    style = stroke
                )
            }
        }
        Column(
            modifier = Modifier.graphicsLayer {
                val bump = 1f + 0.12f * kotlin.math.sin(pulse.value * PI).toFloat()
                scaleX = bump
                scaleY = bump
            },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = elapsed.days.toString(),
                style = RootedTheme.type.displayCounter,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = if (elapsed.days == 1L) "day" else "days",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${elapsed.hours} hrs ${elapsed.minutes} min ${elapsed.seconds} s",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
    Spacer(modifier = Modifier.height(RootedSpacing.md))
    Text(
        text = encouragement(elapsed),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary
    )
    Spacer(modifier = Modifier.height(RootedSpacing.sm))
    Text(
        text = "Since $formattedSince",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Box(
        modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .clickable(
                onClickLabel = "Begin again",
                onClick = onBeginAgainClick
            )
            .padding(horizontal = RootedSpacing.lg),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Begin again",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TodayCard(
    title: String,
    supporting: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    done: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val reducedMotion = rememberReducedMotion()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reducedMotion) 0.97f else 1f,
        label = "today_card_scale"
    )
    val shape = MaterialTheme.shapes.medium

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = RootedSpacing.md)
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(RootedSpacing.lg),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(36.dp)
                .background(RootedTheme.colors.accent)
        )
        Spacer(modifier = Modifier.width(RootedSpacing.lg))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Text(
                text = supporting,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (done) {
            Text(
                text = "✓",
                style = MaterialTheme.typography.titleLarge,
                color = RootedTheme.colors.accentText
            )
            Spacer(modifier = Modifier.width(RootedSpacing.sm))
        }
        Icon(
            painter = painterResource(id = R.drawable.ic_chevron_right),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
fun RootedDatePickerDialog(
    initialDate: LocalDate?,
    today: LocalDate = LocalDate.now(),
    onDateSelected: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    val todayEpochDay = today.toEpochDay()
    val initialMillis = (initialDate ?: today)
        .atStartOfDay(ZoneOffset.UTC)
        .toInstant()
        .toEpochMilli()

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialMillis,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                val date = Instant.ofEpochMilli(utcTimeMillis)
                    .atZone(ZoneOffset.UTC)
                    .toLocalDate()
                return date.toEpochDay() <= todayEpochDay
            }

            override fun isSelectableYear(year: Int): Boolean {
                return year <= today.year
            }
        }
    )

    val pickerColors = DatePickerDefaults.colors(
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        headlineContentColor = MaterialTheme.colorScheme.primary,
        weekdayContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        subheadContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        navigationContentColor = MaterialTheme.colorScheme.onSurface,
        yearContentColor = MaterialTheme.colorScheme.onSurface,
        currentYearContentColor = MaterialTheme.colorScheme.primary,
        selectedYearContentColor = MaterialTheme.colorScheme.onPrimary,
        selectedYearContainerColor = MaterialTheme.colorScheme.primary,
        dayContentColor = MaterialTheme.colorScheme.onSurface,
        disabledDayContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
        selectedDayContentColor = MaterialTheme.colorScheme.onPrimary,
        selectedDayContainerColor = MaterialTheme.colorScheme.primary,
        todayContentColor = MaterialTheme.colorScheme.primary,
        todayDateBorderColor = MaterialTheme.colorScheme.primary,
        dividerColor = MaterialTheme.colorScheme.outline
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.medium,
        colors = pickerColors,
        confirmButton = {
            TextButton(
                enabled = datePickerState.selectedDateMillis != null,
                onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val localDate = Instant.ofEpochMilli(millis)
                            .atZone(ZoneOffset.UTC)
                            .toLocalDate()
                        onDateSelected(localDate)
                    }
                    onDismiss()
                }
            ) {
                Text("Confirm", color = MaterialTheme.colorScheme.primary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    ) {
        DatePicker(
            state = datePickerState,
            colors = pickerColors
        )
    }
}

@Composable
fun BeginAgainDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.medium,
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        title = {
            Text(
                text = "Begin again?",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column {
                Text(
                    text = "For a righteous man falls seven times and rises up again, " +
                        "but the wicked are overthrown by calamity.",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = LiterataFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Normal,
                        lineHeight = 30.sp
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(RootedSpacing.sm))
                Text(
                    text = "Proverbs 24:16 - World English Bible",
                    style = RootedTheme.type.scriptureReference,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(RootedSpacing.lg))
                Text(
                    text = "Rise. Your counter starts again from today.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm()
                    onDismiss()
                }
            ) {
                Text("Begin again", color = MaterialTheme.colorScheme.primary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

private fun previewHomeUiState(): HomeUiState {
    val today = LocalDate.of(2026, 12, 12)
    return HomeUiState(
        days = 42,
        startDate = today.minusDays(41),
        startMillis = System.currentTimeMillis() - 42L * 86_400_000L,
        today = today,
        mealsSummary = "2 meals logged",
        dayReadings = DayReadings(
            date = today,
            title = "Feast of Our Lady of Guadalupe",
            season = "ADVENT",
            readings = listOf(
                Reading(ReadingKind.FIRST_READING, "Zechariah 2:14-17", emptyList(), false),
                Reading(ReadingKind.PSALM, "Judith 13:18bcde, 19", listOf(ReadingSegment("JDT", 13, 18, 13, 19)), true),
                Reading(ReadingKind.GOSPEL, "Luke 1:26-38", listOf(ReadingSegment("LUK", 1, 26, 1, 38)), true)
            ),
            hasAlternates = false
        ),
        verseOfTheDay = VerseOfTheDayText(
            bookName = "Psalms",
            bookCode = "PSA",
            chapter = 23,
            verseStart = 1,
            verseEnd = 3,
            text = "Yahweh is my shepherd; I shall lack nothing. He makes me lie down in green pastures. He leads me beside still waters.",
            bookId = 19L
        )
    )
}

@Preview(showBackground = true)
@Composable
fun HomeScreenLightPreview() {
    RootedTheme(darkTheme = false) {
        HomeScreenContent(
            uiState = previewHomeUiState(),
            today = LocalDate.of(2026, 12, 12),
            onSettingsClick = {},
            onCounterClick = {},
            onBeginAgainClick = {},
            onNavigateToFaith = {},
            onNavigateToFitness = {},
            onNavigateToNutrition = {},
            onNavigateToJournal = {},
            onNavigateToReadings = {},
            onNavigateToReader = { _, _, _, _ -> }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenDarkPreview() {
    RootedTheme(darkTheme = true) {
        HomeScreenContent(
            uiState = previewHomeUiState(),
            today = LocalDate.of(2026, 12, 12),
            onSettingsClick = {},
            onCounterClick = {},
            onBeginAgainClick = {},
            onNavigateToFaith = {},
            onNavigateToFitness = {},
            onNavigateToNutrition = {},
            onNavigateToJournal = {},
            onNavigateToReadings = {},
            onNavigateToReader = { _, _, _, _ -> }
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F1E7)
@Composable
fun TodaysReadingsBlockLightPreview() {
    RootedTheme(darkTheme = false) {
        Box(modifier = Modifier.padding(16.dp)) {
            TodaysReadingsBlock(
                dayReadings = previewHomeUiState().dayReadings,
                onClick = {}
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1513)
@Composable
fun TodaysReadingsBlockDarkPreview() {
    RootedTheme(darkTheme = true) {
        Box(modifier = Modifier.padding(16.dp)) {
            TodaysReadingsBlock(
                dayReadings = previewHomeUiState().dayReadings,
                onClick = {}
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F1E7)
@Composable
fun TodaysReadingsBlockFourReadingsPreview() {
    val fourReadings = DayReadings(
        date = LocalDate.of(2026, 12, 13),
        title = "Third Sunday of Advent",
        season = "ADVENT",
        readings = listOf(
            Reading(ReadingKind.FIRST_READING, "Isaiah 35:1-6a, 10", emptyList(), false),
            Reading(ReadingKind.PSALM, "Psalm 146:6-7, 8-9, 9-10", emptyList(), true),
            Reading(ReadingKind.SECOND_READING, "James 5:7-10", emptyList(), false),
            Reading(ReadingKind.GOSPEL, "Matthew 11:2-11", emptyList(), true)
        ),
        hasAlternates = false
    )
    RootedTheme(darkTheme = false) {
        Box(modifier = Modifier.padding(16.dp)) {
            TodaysReadingsBlock(
                dayReadings = fourReadings,
                onClick = {}
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F1E7)
@Composable
fun TodaysReadingsBlockEmptyPreview() {
    RootedTheme(darkTheme = false) {
        Box(modifier = Modifier.padding(16.dp)) {
            TodaysReadingsBlock(
                dayReadings = null,
                onClick = {}
            )
        }
    }
}
