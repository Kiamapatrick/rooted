package com.rooted.app

import com.rooted.app.domain.repository.resolveDayOfYear
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class FaithDateMappingTest {

    @Test
    fun testJan1() {
        val dateLeap = LocalDate.of(2024, 1, 1)
        val dateNonLeap = LocalDate.of(2025, 1, 1)
        assertEquals(1, resolveDayOfYear(dateLeap))
        assertEquals(1, resolveDayOfYear(dateNonLeap))
    }

    @Test
    fun testFeb29LeapYear() {
        val dateLeap = LocalDate.of(2024, 2, 29)
        assertEquals(60, resolveDayOfYear(dateLeap))
    }

    @Test
    fun testDec31() {
        val dateLeap = LocalDate.of(2024, 12, 31)
        val dateNonLeap = LocalDate.of(2025, 12, 31)
        assertEquals(366, resolveDayOfYear(dateLeap))
        assertEquals(365, resolveDayOfYear(dateNonLeap))
    }
}
