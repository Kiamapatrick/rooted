package com.rooted.app

import com.rooted.app.domain.model.AcademicPlan
import com.rooted.app.domain.model.PlanDay
import com.rooted.app.domain.model.PlanItem
import com.rooted.app.domain.util.ReminderCalculator
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ReminderCalculatorTest {

    private val day1 = LocalDate.of(2026, 12, 21)
    private val day2 = LocalDate.of(2026, 12, 22)

    private val d1b1 = PlanItem(
        id = "2026-12-21:b1",
        kind = "study",
        start = LocalTime.of(5, 30),
        end = LocalTime.of(7, 30),
        title = "DAA: M1",
        alarm = "full",
        required = true,
        initialDone = false
    )

    private val d1b2 = PlanItem(
        id = "2026-12-21:b2",
        kind = "study",
        start = LocalTime.of(8, 0),
        end = LocalTime.of(10, 0),
        title = "OR: M1",
        alarm = "full",
        required = true,
        initialDone = false
    )

    private val d1Optional = PlanItem(
        id = "2026-12-21:opt",
        kind = "optional",
        start = LocalTime.of(15, 30),
        end = LocalTime.of(17, 0),
        title = "Phone (optional)",
        alarm = "none",
        required = false,
        initialDone = false
    )

    private val d1Review = PlanItem(
        id = "2026-12-21:rev",
        kind = "review",
        start = LocalTime.of(19, 30),
        end = LocalTime.of(20, 0),
        title = "Evening review",
        alarm = "notify",
        required = true,
        initialDone = false
    )

    private val d2b1 = PlanItem(
        id = "2026-12-22:b1",
        kind = "study",
        start = LocalTime.of(5, 30),
        end = LocalTime.of(7, 30),
        title = "Cloud: M1",
        alarm = "full",
        required = true,
        initialDone = false
    )

    private val plan = AcademicPlan(
        version = 1,
        examsBegin = LocalDate.of(2027, 1, 18),
        units = emptyList(),
        days = listOf(
            PlanDay(
                date = day1,
                phase = "Coverage",
                note = "",
                items = listOf(d1b1, d1b2, d1Optional, d1Review)
            ),
            PlanDay(
                date = day2,
                phase = "Coverage",
                note = "",
                items = listOf(d2b1)
            )
        ),
        topics = emptyList(),
        labs = emptyList(),
        openItems = emptyList()
    )

    @Test
    fun beforeFirstBlockReturnsFirstBlock() {
        val now = LocalDateTime.of(day1, LocalTime.of(4, 45))
        val next = ReminderCalculator.next(plan, emptyMap(), now)

        assertNotNull(next)
        assertEquals(d1b1.id, next!!.item.id)
        assertEquals(LocalDateTime.of(day1, LocalTime.of(5, 30)), next.triggerAt)
    }

    @Test
    fun betweenBlocksReturnsNextUpcomingBlock() {
        val now = LocalDateTime.of(day1, LocalTime.of(6, 0))
        val next = ReminderCalculator.next(plan, emptyMap(), now)

        assertNotNull(next)
        assertEquals(d1b2.id, next!!.item.id)
    }

    @Test
    fun tickedBlockIsSkipped() {
        val now = LocalDateTime.of(day1, LocalTime.of(4, 45))
        val checks = mapOf(d1b1.id to true)
        val next = ReminderCalculator.next(plan, checks, now)

        assertNotNull(next)
        assertEquals(d1b2.id, next!!.item.id)
    }

    @Test
    fun optionalNoneItemsAreSkipped() {
        val now = LocalDateTime.of(day1, LocalTime.of(10, 0))
        val next = ReminderCalculator.next(plan, emptyMap(), now)

        assertNotNull(next)
        assertEquals(d1Review.id, next!!.item.id)
    }

    @Test
    fun rollsToNextDayWhenDayComplete() {
        val now = LocalDateTime.of(day1, LocalTime.of(20, 0))
        val next = ReminderCalculator.next(plan, emptyMap(), now)

        assertNotNull(next)
        assertEquals(d2b1.id, next!!.item.id)
        assertEquals(day2, next.date)
    }

    @Test
    fun returnsNullAfterPlanEnds() {
        val now = LocalDateTime.of(day2, LocalTime.of(6, 0))
        val next = ReminderCalculator.next(plan, emptyMap(), now)

        assertNull(next)
    }
}
