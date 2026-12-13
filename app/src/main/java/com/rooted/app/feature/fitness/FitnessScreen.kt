package com.rooted.app.feature.fitness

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rooted.app.core.design.Hairline
import com.rooted.app.core.design.RootedSpacing
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.core.design.ScreenHeader
import com.rooted.app.domain.model.DayStatus
import com.rooted.app.domain.model.Exercise
import com.rooted.app.domain.model.SessionType
import com.rooted.app.domain.model.WorkoutPlan
import com.rooted.app.feature.home.OnResumeEffect
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun FitnessScreen(
    viewModel: FitnessViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    OnResumeEffect { viewModel.refresh() }

    FitnessContent(
        state = state,
        modifier = modifier,
        onLogSet = viewModel::logSet,
        onRest = viewModel::markRest
    )
}

@Composable
private fun FitnessContent(
    state: FitnessUiState,
    modifier: Modifier = Modifier,
    onLogSet: (String, Int, Int, SessionType) -> Unit,
    onRest: () -> Unit
) {
    val dateKey = state.today.toString()
    var justOne by rememberSaveable(dateKey) { mutableStateOf(false) }
    var trainAnyway by rememberSaveable(dateKey) { mutableStateOf(false) }

    val resting = !trainAnyway &&
        (state.session == SessionType.REST || state.todayStatus == DayStatus.RESTED)
    val session = if (state.session == SessionType.REST) SessionType.CHEST_TRICEPS else state.session

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = RootedSpacing.screenHorizontal)
    ) {
        ScreenHeader(
            overline = "FITNESS",
            title = if (resting) "Rest today." else session.title
        )
        if (!state.isLoaded) return@Column

        Text(
            text = when {
                state.todayStatus == DayStatus.TRAINED -> "You showed up."
                state.todayStatus == DayStatus.RESTED -> "Rest logged. That counts."
                state.isComeback -> "Rise again. One set is enough to start."
                resting -> "Rest is part of the discipline. Log it."
                else -> "One set is enough to show up."
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(RootedSpacing.xl))

        if (resting) {
            if (state.todayStatus == null) {
                Button(onClick = onRest, modifier = Modifier.fillMaxWidth()) {
                    Text("Log rest day")
                }
            }
            TextButton(onClick = {
                trainAnyway = true
                justOne = true
            }) { Text("Train anyway") }
        } else {
            val exercises = WorkoutPlan.exercisesFor(session)
            val visible = if (justOne) exercises.take(1) else exercises
            visible.forEach { exercise ->
                ExerciseBlock(
                    exercise = exercise,
                    dateKey = dateKey,
                    done = state.sets.filter { it.exerciseId == exercise.id }.map { it.reps },
                    onLog = { index, reps -> onLogSet(exercise.id, index, reps, session) }
                )
            }
            TextButton(onClick = { justOne = !justOne }) {
                Text(if (justOne) "Show full session" else "Just do one set")
            }
            if (state.todayStatus == null) {
                TextButton(onClick = {
                    onRest()
                    trainAnyway = false
                }) { Text("Make today a rest day") }
            }
        }

        Spacer(modifier = Modifier.height(RootedSpacing.sectionGap))
        Hairline()
        Spacer(modifier = Modifier.height(RootedSpacing.lg))
        WeekRow(state.week)
        Spacer(modifier = Modifier.height(RootedSpacing.lg))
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
    done: List<Int>,
    onLog: (Int, Int) -> Unit
) {
    var reps by rememberSaveable(dateKey, exercise.id) { mutableIntStateOf(exercise.minReps) }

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
        if (done.isNotEmpty()) {
            Text(
                text = "Done: ${done.joinToString(", ")}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        if (done.size < exercise.sets) {
            Spacer(modifier = Modifier.height(RootedSpacing.sm))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(RootedSpacing.md)
            ) {
                OutlinedButton(onClick = { if (reps > 1) reps-- }) { Text("-") }
                Text(text = "$reps", style = MaterialTheme.typography.titleLarge)
                OutlinedButton(onClick = { reps++ }) { Text("+") }
                Button(onClick = { onLog(done.size, reps) }) {
                    Text("Log set ${done.size + 1}")
                }
            }
        }
    }
    Hairline()
}

@Composable
private fun WeekRow(week: List<Pair<LocalDate, DayStatus?>>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        week.forEach { (date, status) ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = when (status) {
                        DayStatus.TRAINED -> "●"
                        DayStatus.RESTED -> "○"
                        null -> "·"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FitnessContentPreview() {
    RootedTheme {
        FitnessContent(
            state = FitnessUiState(
                today = LocalDate.of(2026, 12, 14),
                isLoaded = true,
                session = SessionType.CHEST_TRICEPS
            ),
            onLogSet = { _, _, _, _ -> },
            onRest = {}
        )
    }
}