package com.rooted.app

import com.rooted.app.domain.util.daysSince
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class SobrietyCalculatorTest {

    @Test
    fun sameDay_isDayOne() {
        val date = LocalDate.of(2026, 6, 15).toEpochDay()
        assertEquals(1, daysSince(date, date))
    }

    @Test
    fun normalCount_threeDaysLater() {
        val start = LocalDate.of(2026, 6, 15).toEpochDay()
        val today = LocalDate.of(2026, 6, 18).toEpochDay()
        assertEquals(4, daysSince(start, today)) // Day 1, 2, 3, 4
    }

    @Test
    fun futureDate_returnsZero() {
        val start = LocalDate.of(2026, 6, 20).toEpochDay()
        val today = LocalDate.of(2026, 6, 15).toEpochDay()
        assertEquals(0, daysSince(start, today))
    }

    @Test
    fun monthYearBoundary_crossesDec31ToJan1() {
        val start = LocalDate.of(2025, 12, 31).toEpochDay()
        val today = LocalDate.of(2026, 1, 2).toEpochDay()
        assertEquals(3, daysSince(start, today)) // Dec 31 (1), Jan 1 (2), Jan 2 (3)
    }

    @Test
    fun leapDay_feb29Included() {
        val start = LocalDate.of(2024, 2, 28).toEpochDay() // 2024 is leap year
        val today = LocalDate.of(2024, 3, 1).toEpochDay()
        assertEquals(3, daysSince(start, today)) // Feb 28 (1), Feb 29 (2), Mar 1 (3)
    }

    @Test
    fun reset_setsToToday() {
        val today = LocalDate.of(2026, 6, 15).toEpochDay()
        assertEquals(1, daysSince(today, today))
    }
}