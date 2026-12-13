package com.rooted.app.feature.fitness

import android.os.SystemClock
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rooted.app.core.design.Hairline
import com.rooted.app.core.design.RootedSpacing
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.core.design.ScreenHeader
import com.rooted.app.domain.model.DayStatus
import com.rooted.app.domain.model.Exercise
import com.rooted.app.domain.model.SessionType
import com.rooted.app.domain.model.SetLog
import com.rooted.app.domain.model.WorkoutPlan
import com.rooted.app.feature.home.OnResumeEffect
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.delay

private const val REST_SECONDS = 60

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
                state.selected.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault()),
            title = if (resting) "Rest day." else session.title
        )
        if (!state.isLoaded) return@Column

        WeekRow(state, onSelect = viewModel::select)
        Spacer(modifier = Modifier.height(RootedSpacing.lg))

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
                    text = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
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
    }
}