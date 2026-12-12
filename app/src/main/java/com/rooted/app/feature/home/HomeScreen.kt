package com.rooted.app.feature.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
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
import com.rooted.app.core.design.ScreenHeader
import com.rooted.app.core.design.rememberReducedMotion
import com.rooted.app.core.design.rootedEnter
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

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
    modifier: Modifier = Modifier,
    onSettingsClick: () -> Unit,
    onNavigateToFaith: () -> Unit,
    onNavigateToFitness: () -> Unit,
    onNavigateToNutrition: () -> Unit,
    onNavigateToJournal: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var today by remember { mutableStateOf(LocalDate.now()) }
    OnResumeEffect {
        today = LocalDate.now()
        viewModel.refresh()
    }

    var showDatePicker by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }

    HomeScreenContent(
        uiState = uiState,
        today = today,
        modifier = modifier,
        onSettingsClick = onSettingsClick,
        onCounterClick = { showDatePicker = true },
        onBeginAgainClick = { showResetDialog = true },
        onNavigateToFaith = onNavigateToFaith,
        onNavigateToFitness = onNavigateToFitness,
        onNavigateToNutrition = onNavigateToNutrition,
        onNavigateToJournal = onNavigateToJournal
    )

    if (showDatePicker) {
        RootedDatePickerDialog(
            initialDate = uiState.startDate,
            today = today,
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
    modifier: Modifier = Modifier,
    onSettingsClick: () -> Unit,
    onCounterClick: () -> Unit,
    onBeginAgainClick: () -> Unit,
    onNavigateToFaith: () -> Unit,
    onNavigateToFitness: () -> Unit,
    onNavigateToNutrition: () -> Unit,
    onNavigateToJournal: () -> Unit
) {
    val reducedMotion = rememberReducedMotion()

    val isFirstOpen = remember {
        val first = HomeSessionState.isFirstOpen
        HomeSessionState.isFirstOpen = false
        first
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
            title = "Welcome back.",
            modifier = Modifier.rootedEnter(0, isFirstOpen),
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

        // Hero block with short gold hairline
        Column(
            modifier = Modifier.rootedEnter(1, isFirstOpen)
        ) {
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(2.dp)
                    .background(RootedTheme.colors.accent)
            )
            Spacer(modifier = Modifier.height(RootedSpacing.lg))
            Text(
                text = "Today's verse will appear here.",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontStyle = FontStyle.Italic
                ),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(RootedSpacing.sm))
            Text(
                text = "Daily reading",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(RootedSpacing.sectionGap))
        Hairline()
        Spacer(modifier = Modifier.height(RootedSpacing.sectionGap))

        // Counter block or empty state
        val days = uiState.days
        val startDate = uiState.startDate
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .rootedEnter(2, isFirstOpen),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (days != null && startDate != null) {
                CounterBlock(
                    days = days,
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

        if (days != null && startDate != null) {
            Spacer(modifier = Modifier.height(RootedSpacing.xl))
            Hairline()
        }

        Spacer(modifier = Modifier.height(RootedSpacing.sectionGap))

        // Today section label
        Text(
            text = "TODAY",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.rootedEnter(3, isFirstOpen)
        )
        Spacer(modifier = Modifier.height(RootedSpacing.sm))

        ContentRow(
            title = "Prayer",
            supporting = "Daily readings, Rosary, and prayers",
            onClick = onNavigateToFaith,
            showChevron = true,
            modifier = Modifier.rootedEnter(4, isFirstOpen)
        )
        ContentRow(
            title = "Movement",
            supporting = "Home workout and physical activity",
            onClick = onNavigateToFitness,
            showChevron = true,
            modifier = Modifier.rootedEnter(5, isFirstOpen)
        )
        ContentRow(
            title = "Meals",
            supporting = "Protein and meal tracking",
            onClick = onNavigateToNutrition,
            showChevron = true,
            modifier = Modifier.rootedEnter(5, isFirstOpen)
        )
        ContentRow(
            title = "Journal",
            supporting = "Private reflections and gratitude",
            onClick = onNavigateToJournal,
            showChevron = true,
            modifier = Modifier.rootedEnter(5, isFirstOpen)
        )
    }
}

@Composable
private fun CounterBlock(
    days: Int,
    startDate: LocalDate,
    reducedMotion: Boolean,
    onClick: () -> Unit,
    onBeginAgainClick: () -> Unit
) {
    val formattedSince = remember(startDate) {
        startDate.format(DateTimeFormatter.ofPattern("d MMM", Locale.getDefault()))
    }

    Column(
        modifier = Modifier
            .semantics(mergeDescendants = true) {}
            .clickable(
                onClickLabel = "Change start date",
                onClick = onClick
            )
            .padding(horizontal = RootedSpacing.xl, vertical = RootedSpacing.sm),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AnimatedContent(
            targetState = days,
            transitionSpec = {
                if (reducedMotion) {
                    EnterTransition.None togetherWith ExitTransition.None
                } else {
                    val slideSpec = tween<IntOffset>(
                        durationMillis = RootedMotion.durationMedium,
                        easing = RootedMotion.standard
                    )
                    val fadeSpec = tween<Float>(
                        durationMillis = RootedMotion.durationMedium,
                        easing = RootedMotion.standard
                    )
                    val forward = targetState >= initialState
                    val enterOffset: (Int) -> Int = { height -> if (forward) height else -height }
                    val exitOffset: (Int) -> Int = { height -> if (forward) -height else height }
                    (slideInVertically(animationSpec = slideSpec, initialOffsetY = enterOffset) +
                        fadeIn(animationSpec = fadeSpec))
                        .togetherWith(
                            slideOutVertically(animationSpec = slideSpec, targetOffsetY = exitOffset) +
                                fadeOut(animationSpec = fadeSpec)
                        )
                }
            },
            label = "days_counter_animation"
        ) { targetDays ->
            Text(
                text = targetDays.toString(),
                style = RootedTheme.type.displayCounter,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Text(
            text = "days",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(RootedSpacing.xs))
        Text(
            text = "Since $formattedSince",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    Spacer(modifier = Modifier.height(RootedSpacing.xs))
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
            Text(
                text = "Reset the counter to today? Every step is a new beginning.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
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

@Preview(name = "Home Empty Light", showBackground = true)
@Composable
fun HomeScreenEmptyPreview() {
    RootedTheme(darkTheme = false) {
        HomeScreenContent(
            uiState = HomeUiState(),
            today = LocalDate.of(2026, 12, 12),
            onSettingsClick = {},
            onCounterClick = {},
            onBeginAgainClick = {},
            onNavigateToFaith = {},
            onNavigateToFitness = {},
            onNavigateToNutrition = {},
            onNavigateToJournal = {}
        )
    }
}

@Preview(name = "Home Counter Light", showBackground = true)
@Composable
fun HomeScreenCounterPreview() {
    RootedTheme(darkTheme = false) {
        HomeScreenContent(
            uiState = HomeUiState(days = 40, startDate = LocalDate.of(2026, 11, 3)),
            today = LocalDate.of(2026, 12, 12),
            onSettingsClick = {},
            onCounterClick = {},
            onBeginAgainClick = {},
            onNavigateToFaith = {},
            onNavigateToFitness = {},
            onNavigateToNutrition = {},
            onNavigateToJournal = {}
        )
    }
}

@Preview(name = "Home Counter Dark", showBackground = true)
@Composable
fun HomeScreenDarkPreview() {
    RootedTheme(darkTheme = true) {
        HomeScreenContent(
            uiState = HomeUiState(days = 40, startDate = LocalDate.of(2026, 11, 3)),
            today = LocalDate.of(2026, 12, 12),
            onSettingsClick = {},
            onCounterClick = {},
            onBeginAgainClick = {},
            onNavigateToFaith = {},
            onNavigateToFitness = {},
            onNavigateToNutrition = {},
            onNavigateToJournal = {}
        )
    }
}
