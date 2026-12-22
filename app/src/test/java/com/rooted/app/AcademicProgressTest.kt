package com.rooted.app

import com.rooted.app.domain.model.AcademicUnit
import com.rooted.app.domain.model.Topic
import com.rooted.app.domain.util.AcademicProgressCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class AcademicProgressTest {

    private val units = listOf(
        AcademicUnit(key = "CLD", name = "Cloud Computing"),
        AcademicUnit(key = "DAA", name = "Design & Analysis of Algorithms")
    )

    private val topics = listOf(
        Topic(id = "CLD-001", unit = "CLD", section = "M1", topic = "Intro", firstPass = null),
        Topic(id = "CLD-002", unit = "CLD", section = "M1", topic = "Models", firstPass = null),
        Topic(id = "DAA-001", unit = "DAA", section = "M1", topic = "Complexity", firstPass = null),
        Topic(id = "DAA-002", unit = "DAA", section = "M2", topic = "Sorting", firstPass = null)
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

        val cld = summary.units.first { it.unitKey == "CLD" }
        assertEquals(2, cld.read.done)
        assertEquals(100, cld.read.percent)
        assertEquals(1, cld.recalled.done)
        assertEquals(50, cld.recalled.percent)
        assertEquals(0, cld.practised.done)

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

        val cld = summary.units.first { it.unitKey == "CLD" }
        assertEquals(1, cld.read.done)
        assertEquals(0, cld.recalled.done)

        val daa = summary.units.first { it.unitKey == "DAA" }
        assertEquals(0, daa.read.done)
        assertEquals(0, daa.practised.done)

        assertEquals(1, summary.overallRead.done)
        assertEquals(0, summary.overallRecalled.done)
        assertEquals(0, summary.overallPractised.done)
    }
}
