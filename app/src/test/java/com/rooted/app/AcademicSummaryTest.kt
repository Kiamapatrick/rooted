package com.rooted.app

import com.rooted.app.domain.model.PlanItem
import com.rooted.app.domain.util.AcademicSummaryCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime

class AcademicSummaryTest {

    private val block1 = PlanItem(
        id = "b1",
        kind = "study",
        start = LocalTime.of(5, 30),
        end = LocalTime.of(7, 30),
        title = "DAA: M1: Python primer, OOP",
        alarm = "full",
        required = true,
        initialDone = false
    )

    private val block2 = PlanItem(
        id = "b2",
        kind = "study",
        start = LocalTime.of(8, 0),
        end = LocalTime.of(10, 0),
        title = "OR: M1: LPP intro",
        alarm = "full",
        required = true,
        initialDone = false
    )

    private val optionalBlock = PlanItem(
        id = "phone",
        kind = "optional",
        start = LocalTime.of(15, 30),
        end = LocalTime.of(17, 0),
        title = "Phone (optional)",
        alarm = "none",
        required = false,
        initialDone = false
    )

    @Test
    fun testBeforeFirstBlock() {
        val items = listOf(block1, block2, optionalBlock)
        val checks = emptyMap<String, Boolean>()
        val currentTime = LocalTime.of(4, 0)

        val summary = AcademicSummaryCalculator.calculate(items, checks, currentTime)

        assertEquals(0, summary.doneCount)
        assertEquals(2, summary.totalCount)
        assertFalse(summary.allDone)
        assertEquals("Next 05:30: DAA: M1: Python primer, OOP", summary.statusLine)
    }

    @Test
    fun testDuringBlock() {
        val items = listOf(block1, block2, optionalBlock)
        val checks = emptyMap<String, Boolean>()
        val currentTime = LocalTime.of(6, 0)

        val summary = AcademicSummaryCalculator.calculate(items, checks, currentTime)

        assertEquals(0, summary.doneCount)
        assertEquals(2, summary.totalCount)
        assertFalse(summary.allDone)
        assertEquals("Now: DAA: M1: Python primer, OOP", summary.statusLine)
    }

    @Test
    fun testAllDone() {
        val items = listOf(block1, block2, optionalBlock)
        val checks = mapOf("b1" to true, "b2" to true)
        val currentTime = LocalTime.of(12, 0)

        val summary = AcademicSummaryCalculator.calculate(items, checks, currentTime)

        assertEquals(2, summary.doneCount)
        assertEquals(2, summary.totalCount)
        assertTrue(summary.allDone)
        assertEquals("All done today", summary.statusLine)
    }

    @Test
    fun testOnlyOptionalItemsUnticked() {
        val items = listOf(
            block1.copy(initialDone = true),
            block2.copy(initialDone = true),
            optionalBlock
        )
        val checks = emptyMap<String, Boolean>()
        val currentTime = LocalTime.of(16, 0)

        val summary = AcademicSummaryCalculator.calculate(items, checks, currentTime)

        assertEquals(2, summary.doneCount)
        assertEquals(2, summary.totalCount)
        assertTrue(summary.allDone)
        assertEquals("All done today", summary.statusLine)
    }

    @Test
    fun testNoneLeftButSomeUnticked() {
        val items = listOf(block1, block2)
        val checks = emptyMap<String, Boolean>()
        val currentTime = LocalTime.of(21, 0)

        val summary = AcademicSummaryCalculator.calculate(items, checks, currentTime)

        assertEquals(0, summary.doneCount)
        assertEquals(2, summary.totalCount)
        assertFalse(summary.allDone)
        assertEquals("2 still to tick", summary.statusLine)
    }
}
