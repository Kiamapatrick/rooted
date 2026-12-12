package com.rooted.app.domain.util

/**
 * Calculates the number of days since the start date (local date only, no timezones/instants).
 * Counting rule chosen: Day of start = Day 1 (startDate == today gives 1 day).
 * Future start dates return 0.
 */
fun daysSince(startEpochDay: Long, todayEpochDay: Long): Int {
    if (todayEpochDay < startEpochDay) return 0
    return (todayEpochDay - startEpochDay + 1).toInt().coerceAtLeast(0)
}