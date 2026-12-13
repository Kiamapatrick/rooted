package com.rooted.app.domain.util

import java.time.LocalDate
import java.time.ZoneId

/**
 * Calculates the number of days since the start date (local date only, no timezones/instants).
 * Counting rule chosen: Day of start = Day 1 (startDate == today gives 1 day).
 * Future start dates return 0.
 */
fun daysSince(startEpochDay: Long, todayEpochDay: Long): Int {
    if (todayEpochDay < startEpochDay) return 0
    return (todayEpochDay - startEpochDay + 1).toInt().coerceAtLeast(0)
}

data class Elapsed(val days: Long, val hours: Int, val minutes: Int, val seconds: Int)

fun elapsedSince(startMillis: Long, nowMillis: Long): Elapsed {
    val total = ((nowMillis - startMillis) / 1000).coerceAtLeast(0)
    return Elapsed(
        days = total / 86_400,
        hours = ((total % 86_400) / 3600).toInt(),
        minutes = ((total % 3600) / 60).toInt(),
        seconds = (total % 60).toInt()
    )
}

/** Old rows and hand-picked dates have no time, so they count from local midnight. */
fun startMillisFor(startEpochDay: Long, startedAtMillis: Long): Long =
    if (startedAtMillis > 0L) startedAtMillis
    else LocalDate.ofEpochDay(startEpochDay)
        .atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

fun encouragement(elapsed: Elapsed): String = when {
    elapsed.days == 0L && elapsed.hours == 0 -> "A fresh start. Stay with this hour."
    elapsed.days == 0L -> "One day at a time. Today is the one."
    elapsed.days < 3 -> "You got through the first day. Keep going."
    elapsed.days < 7 -> "Roots are forming."
    elapsed.days < 30 -> "This is what discipline looks like."
    else -> "Look how far you have come."
}