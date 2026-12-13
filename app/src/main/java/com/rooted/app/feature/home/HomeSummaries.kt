package com.rooted.app.feature.home

import com.rooted.app.domain.model.DayStatus
import com.rooted.app.domain.model.SessionType
import com.rooted.app.domain.model.WorkoutPlan
import java.time.DayOfWeek

fun rosaryLine(day: DayOfWeek): String {
    val mysteries = when (day) {
        DayOfWeek.MONDAY, DayOfWeek.SATURDAY -> "Joyful"
        DayOfWeek.TUESDAY, DayOfWeek.FRIDAY -> "Sorrowful"
        DayOfWeek.WEDNESDAY, DayOfWeek.SUNDAY -> "Glorious"
        DayOfWeek.THURSDAY -> "Luminous"
    }
    return "Today's Rosary: the $mysteries Mysteries"
}

fun mealLine(hour: Int, breakfast: Int, lunch: Int, dinner: Int): String = when {
    hour < 4 -> "A new day is starting."
    hour < 11 -> if (breakfast == 0) "Breakfast time. Don't skip it." else "Breakfast logged. Good start."
    hour < 12 -> if (breakfast == 0) "No breakfast logged, and lunch is near." else "Lunch is coming up."
    hour < 15 -> when {
        lunch > 0 -> "Lunch logged."
        breakfast == 0 -> "No breakfast logged. Make time for lunch."
        else -> "Time for lunch."
    }
    hour < 18 -> when {
        breakfast == 0 && lunch == 0 -> "No breakfast or lunch logged yet."
        breakfast == 0 -> "No breakfast logged today."
        lunch == 0 -> "Lunch isn't logged yet."
        else -> "Supper comes next."
    }
    else -> when {
        dinner > 0 -> "Supper logged."
        breakfast == 0 && lunch == 0 -> "Nothing logged today. Supper still counts."
        else -> "Time for supper."
    }
}

fun fitnessLine(day: DayOfWeek, status: DayStatus?): String {
    val session = WorkoutPlan.sessionFor(day)
    return when {
        status == DayStatus.TRAINED -> "You showed up today."
        status == DayStatus.RESTED -> "Rest logged. That counts."
        session == SessionType.REST -> "Rest day. Log it to keep going."
        else -> "Today: ${session.title}. One set is enough."
    }
}

fun journalLine(hour: Int, wroteToday: Boolean): String = when {
    wroteToday -> "You wrote today."
    hour < 12 -> "What do you want from today?"
    hour < 18 -> "Nothing written yet today."
    else -> "How did today go?"
}

fun greeting(hour: Int): String = when (hour) {
    in 4..11 -> "Good morning."
    in 12..16 -> "Good afternoon."
    else -> "Good evening."
}