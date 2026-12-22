package com.rooted.app

import com.rooted.app.domain.model.AcademicUnit
import com.rooted.app.domain.model.PlanItem
import com.rooted.app.domain.model.Topic
import com.rooted.app.domain.util.AcademicProgressCalculator
import com.rooted.app.domain.util.ProgressCount
import com.rooted.app.domain.util.TopicLinkKind
import java.time.LocalDate
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class AcademicProgressTest {

    private val day1 = LocalDate.of(2026, 12, 21)
    private val day2 = LocalDate.of(2026, 12, 22)

    private val units = listOf(
        AcademicUnit(key = "Cloud", name = "Cloud Computing"),
        AcademicUnit(key = "DAA", name = "Design & Analysis of Algorithms")
    )

    private val topics = listOf(
        Topic(id = "CLD-001", unit = "Cloud", section = "M1", topic = "Intro", firstPass = day1),
        Topic(id = "CLD-002", unit = "Cloud", section = "M1", topic = "Models", firstPass = day2),
        Topic(id = "DAA-001", unit = "DAA", section = "M1", topic = "Complexity", firstPass = day1),
        Topic(id = "DAA-002", unit = "DAA", section = "M2", topic = "Sorting", firstPass = day2)
    )

    @Test
    fun nothingTickedReturnsZeros() {
        val summary = AcademicProgressCalculator.calculate(units, topics, emptyMap())

        assertEquals(2, summary.units.size)
        assertEquals(0, summary.units[0].read.done)
        assertEquals(2, summary.units[0].read.total)
        assertEquals(0, summary.units[0].recalled.done)
        assertEquals(0, summary.units[0].practised.done)

        assertEquals(0, summary.overallRead.done)
        assertEquals(4, summary.overallRead.total)
        assertEquals(0, summary.overallRecalled.done)
        assertEquals(0, summary.overallPractised.done)
    }

    @Test
    fun partlyTickedCalculatesUnitAndOverallCounts() {
        val checks = mapOf(
            "CLD-001:read" to true,
            "CLD-001:recall" to true,
            "CLD-002:read" to true,
            "DAA-001:read" to true,
            "DAA-001:practised" to true
        )
        val summary = AcademicProgressCalculator.calculate(units, topics, checks)

        val cloud = summary.units.first { it.unitKey == "Cloud" }
        assertEquals(2, cloud.read.done)
        assertEquals(100, cloud.read.percent)
        assertEquals(1, cloud.recalled.done)
        assertEquals(50, cloud.recalled.percent)
        assertEquals(0, cloud.practised.done)

        val daa = summary.units.first { it.unitKey == "DAA" }
        assertEquals(1, daa.read.done)
        assertEquals(0, daa.recalled.done)
        assertEquals(1, daa.practised.done)

        assertEquals(3, summary.overallRead.done)
        assertEquals(75, summary.overallRead.percent)
        assertEquals(1, summary.overallRecalled.done)
        assertEquals(1, summary.overallPractised.done)
    }

    @Test
    fun untickedAgainDropsCount() {
        val checks = mapOf(
            "CLD-001:read" to true,
            "CLD-001:recall" to false,
            "DAA-001:read" to false,
            "DAA-001:practised" to false
        )
        val summary = AcademicProgressCalculator.calculate(units, topics, checks)

        val cloud = summary.units.first { it.unitKey == "Cloud" }
        assertEquals(1, cloud.read.done)
        assertEquals(0, cloud.recalled.done)

        val daa = summary.units.first { it.unitKey == "DAA" }
        assertEquals(0, daa.read.done)
        assertEquals(0, daa.practised.done)

        assertEquals(1, summary.overallRead.done)
        assertEquals(0, summary.overallRecalled.done)
        assertEquals(0, summary.overallPractised.done)
    }

    @Test
    fun percentTextFormatsBoundariesCorrectly() {
        assertEquals("0%", ProgressCount(0, 0).percentText)
        assertEquals("0%", ProgressCount(0, 200).percentText)
        assertEquals("<1%", ProgressCount(1, 200).percentText)
        assertEquals("1%", ProgressCount(1, 100).percentText)
        assertEquals("99%", ProgressCount(199, 200).percentText)
        assertEquals("100%", ProgressCount(200, 200).percentText)
    }

    @Test
    fun linkedTopicsMatchesStudyAndTestByUnitAndDate() {
        val studyItem = PlanItem(
            id = "2026-12-21:b1",
            kind = "study",
            start = LocalTime.of(5, 30),
            end = LocalTime.of(7, 30),
            title = "DAA: M1: Complexity basics",
            alarm = "full",
            required = true,
            initialDone = false
        )
        val testItem = studyItem.copy(
            id = "2026-12-21:t1",
            kind = "test",
            title = "Cloud: closed-book questions"
        )
        val reviewItem = studyItem.copy(
            id = "2026-12-21:rev",
            kind = "review",
            title = "DAA: quick recap"
        )

        val studyLinked = AcademicProgressCalculator.linkedTopicsForItem(studyItem, day1, topics)
        assertNotNull(studyLinked)
        assertEquals(TopicLinkKind.Read, studyLinked!!.kind)
        assertEquals(listOf("DAA-001"), studyLinked.topics.map { it.id })

        val testLinked = AcademicProgressCalculator.linkedTopicsForItem(testItem, day1, topics)
        assertNotNull(testLinked)
        assertEquals(TopicLinkKind.Recall, testLinked!!.kind)
        assertEquals(listOf("CLD-001"), testLinked.topics.map { it.id })

        assertNull(AcademicProgressCalculator.linkedTopicsForItem(reviewItem, day1, topics))
        assertNull(AcademicProgressCalculator.linkedTopicsForItem(studyItem, LocalDate.of(2026, 12, 25), topics))
    }
}
