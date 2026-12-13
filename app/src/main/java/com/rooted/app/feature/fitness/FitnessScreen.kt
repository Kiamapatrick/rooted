package com.rooted.app.feature.fitness

import android.os.SystemClock
import androidx.compose.animation.core.spring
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.runtime.key
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rooted.app.R
import com.rooted.app.core.design.Hairline
import com.rooted.app.core.design.LiterataFontFamily
import com.rooted.app.core.design.RootedMotion
import com.rooted.app.core.design.RootedSpacing
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.core.design.ScreenHeader
import com.rooted.app.core.design.rememberReducedMotion
import com.rooted.app.core.design.rootedEnter
import com.rooted.app.domain.model.DayReadings
import com.rooted.app.domain.model.DayStatus
import com.rooted.app.domain.model.Exercise
import com.rooted.app.domain.model.Reading
import com.rooted.app.domain.model.ReadingKind
import com.rooted.app.domain.model.ReadingSegment
import com.rooted.app.domain.model.SessionType
import com.rooted.app.domain.model.SetLog
import com.rooted.app.domain.model.VerseOfTheDayText
import com.rooted.app.domain.model.WorkoutDay
import com.rooted.app.domain.model.WorkoutPlan
import com.rooted.app.domain.util.elapsedSince
import com.rooted.app.domain.util.encouragement
import com.rooted.app.feature.faith.displayLabel
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle as JTimeStyle
import java.util.Locale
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

private const val REST_SECONDS = 60

@Composable
private fun SessionTimerBar(
    elapsedMillis: Long,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val seconds = (elapsedMillis / 1000).toInt()
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val secs = seconds % 60
    val timeString = String.format("%02d:%02d:%02d", hours, minutes, secs)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = RootedSpacing.screenHorizontal, vertical = RootedSpacing.md),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = timeString,
            style = MaterialTheme.typography.displaySmall.copy(
                fontFamily = com.rooted.app.core.design.LiterataFontFamily,
                color = MaterialTheme.colorScheme.primary
            )
        )
        Spacer(modifier = Modifier.width(RootedSpacing.lg))
        Button(
            onClick = onStop,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer
            )
        ) {
            Text("Stop Workout")
        }
    }
}

@Composable
fun FitnessScreen(
    viewModel: FitnessViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    OnResumeEffect { viewModel.refresh() }

    val dateKey = state.selected.toString()
    val isToday = state.selected == state.today
    var justOne by rememberSaveable(dateKey) { mutableStateOf(false) }
    var trainAnyway by rememberSaveable(dateKey) { mutableStateOf(false) }

    val resting = !trainAnyway &&
        (state.session == SessionType.REST || state.status == DayStatus.RESTED)
    val session = if (state.session == SessionType.REST) SessionType.CHEST_TRICEPS else state.session

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = RootedSpacing.screenHorizontal)
    ) {
        ScreenHeader(
            overline = if (isToday) "FITNESS - TODAY" else "FITNESS - " +
                state.selected.dayOfWeek.getDisplayName(JTimeStyle.FULL, Locale.getDefault()),
            title = if (resting) "Rest day." else session.title
        )
        if (!state.isLoaded) return@Column

        WeekRow(state, onSelect = viewModel::select)
        Spacer(modifier = Modifier.height(RootedSpacing.lg))

        // Session timer
        if (state.sessionActive) {
            SessionTimerBar(
                elapsedMillis = state.sessionElapsedMillis,
                onStop = viewModel::stopWorkoutSession,
                modifier = Modifier.fillMaxWidth().padding(bottom = RootedSpacing.lg)
            )
        }

        Text(
            text = when {
                state.selected > state.today -> "Coming up. Log it on the day."
                state.status == DayStatus.TRAINED -> "You showed up."
                state.status == DayStatus.RESTED -> "Rest logged. That counts."
                !isToday -> "Nothing logged."
                state.isComeback -> "Rise again. One set is enough to start."
                resting -> "Rest is part of the discipline. Log it."
                else -> "One set is enough to show up."
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(RootedSpacing.lg))

        if (resting) {
            if (isToday) {
                if (state.status == null) {
                    Button(onClick = viewModel::markRest, modifier = Modifier.fillMaxWidth()) {
                        Text("Log rest day")
                    }
                }
                TextButton(onClick = {
                    trainAnyway = true
                    justOne = true
                }) { Text("Train anyway") }
            }
        } else {
            val exercises = WorkoutPlan.exercisesFor(session)
            val visible = if (justOne) exercises.take(1) else exercises
            visible.forEach { exercise ->
                key(dateKey, exercise.id) {
                    ExerciseBlock(
                        exercise = exercise,
                        dateKey = dateKey,
                        done = state.sets.filter { it.exerciseId == exercise.id },
                        editable = isToday,
                        onLog = { index, reps, seconds ->
                            viewModel.logSet(exercise.id, index, reps, seconds, session)
                        },
                        onUndo = { index -> viewModel.undoSet(exercise.id, index) }
                    )
                }
            }
            if (isToday) {
                // Session timer controls
                if (!state.sessionActive) {
                    Button(
                        onClick = viewModel::startWorkoutSession,
                        modifier = Modifier.fillMaxWidth().padding(top = RootedSpacing.md)
                    ) {
                        Text("Start Workout")
                    }
                } else {
                    Button(
                        onClick = viewModel::stopWorkoutSession,
                        modifier = Modifier.fillMaxWidth().padding(top = RootedSpacing.md),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        )
                    ) {
                        Text("Stop Workout")
                    }
                }
                TextButton(onClick = { justOne = !justOne }) {
                    Text(if (justOne) "Show full session" else "Just do one set")
                }
                if (state.status == null) {
                    TextButton(onClick = {
                        viewModel.markRest()
                        trainAnyway = false
                    }) { Text("Make today a rest day") }
                }
            }
        }

        Spacer(modifier = Modifier.height(RootedSpacing.sectionGap))
        Text(
            text = "Days you showed up: ${state.daysShowedUp}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(RootedSpacing.xl))
    }
}

@Composable
private fun ExerciseBlock(
    exercise: Exercise,
    dateKey: String,
    done: List<SetLog>,
    editable: Boolean,
    onLog: (Int, Int, Int) -> Unit,
    onUndo: (Int) -> Unit
) {
    var reps by rememberSaveable(dateKey, exercise.id) { mutableIntStateOf(exercise.minReps) }
    var startedAt by rememberSaveable(dateKey, exercise.id) { mutableLongStateOf(0L) }
    var seconds by rememberSaveable(dateKey, exercise.id) { mutableIntStateOf(0) }
    var restEndsAt by rememberSaveable(dateKey, exercise.id) { mutableLongStateOf(0L) }
    var now by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }

    LaunchedEffect(startedAt, restEndsAt) {
        while (startedAt > 0L || restEndsAt > SystemClock.elapsedRealtime()) {
            now = SystemClock.elapsedRealtime()
            delay(250)
        }
        now = SystemClock.elapsedRealtime()
    }

    val running = startedAt > 0L
    val elapsed = if (running) ((now - startedAt) / 1000).toInt().coerceAtLeast(0) else seconds
    val restLeft = ((restEndsAt - now + 999) / 1000).toInt().coerceIn(0, REST_SECONDS)

    Column(modifier = Modifier.fillMaxWidth().padding(vertical = RootedSpacing.md)) {
        Text(
            text = exercise.name,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "${exercise.sets} x ${exercise.minReps}-${exercise.maxReps}. ${exercise.cue}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        done.forEachIndexed { index, set ->
            val time = if (set.durationSeconds > 0) " in ${set.durationSeconds}s" else ""
            Text(
                text = "Set ${index + 1}: ${set.reps} reps$time",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (editable && restLeft > 0) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Rest ${restLeft}s", style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = { restEndsAt = 0L }) { Text("Skip") }
            }
        }

        if (editable && done.size < exercise.sets) {
            Spacer(modifier = Modifier.height(RootedSpacing.sm))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(RootedSpacing.md)
            ) {
                OutlinedButton(onClick = {
                    if (running) {
                        seconds = ((SystemClock.elapsedRealtime() - startedAt) / 1000).toInt()
                        startedAt = 0L
                    } else {
                        seconds = 0
                        restEndsAt = 0L
                        startedAt = SystemClock.elapsedRealtime()
                    }
                }) { Text(if (running) "Stop" else "Start set") }
                Text(text = "${elapsed}s", style = MaterialTheme.typography.titleLarge)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(RootedSpacing.md)
            ) {
                OutlinedButton(onClick = { if (reps > 1) reps-- }) { Text("-") }
                Text(text = "$reps", style = MaterialTheme.typography.titleLarge)
                OutlinedButton(onClick = { reps++ }) { Text("+") }
                Button(enabled = !running, onClick = {
                    onLog((done.lastOrNull()?.setIndex ?: -1) + 1, reps, seconds)
                    seconds = 0
                    restEndsAt = SystemClock.elapsedRealtime() + REST_SECONDS * 1000L
                }) { Text("Log set ${done.size + 1}") }
            }
        }

        if (editable && done.isNotEmpty()) {
            TextButton(onClick = {
                restEndsAt = 0L
                onUndo(done.last().setIndex)
            }) { Text("Undo last set") }
        }
    }
    Hairline()
}

@Composable
private fun WeekRow(state: FitnessUiState, onSelect: (LocalDate) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        state.week.forEach { (date, status) ->
            val color = if (date == state.selected) {
                RootedTheme.colors.accentText
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
            Column(
                modifier = Modifier
                    .clickable { onSelect(date) }
                    .padding(vertical = RootedSpacing.md, horizontal = RootedSpacing.xs),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = date.dayOfWeek.getDisplayName(JTimeStyle.SHORT, Locale.getDefault()),
                    style = MaterialTheme.typography.labelMedium,
                    color = color
                )
                Text(
                    text = when (status) {
                        DayStatus.TRAINED -> "●"
                        DayStatus.RESTED -> "○"
                        null -> "·"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = color
                )
            }
        }
}}