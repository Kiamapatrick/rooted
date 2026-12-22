package com.rooted.app.domain.util

import com.rooted.app.domain.model.PlanItem
import java.time.LocalTime
import java.time.format.DateTimeFormatter

data class AcademicSummary(
    val doneCount: Int,
    val totalCount: Int,
    val allDone: Boolean,
    val statusLine: String
)

object AcademicSummaryCalculator {
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    fun calculate(
        todayItems: List<PlanItem>,
        checks: Map<String, Boolean>,
        currentTime: LocalTime
    ): AcademicSummary {
        val requiredItems = todayItems.filter { it.required }
        val totalCount = requiredItems.size
        val doneCount = requiredItems.count { checks[it.id] ?: it.initialDone }
        val untickedRequired = requiredItems.filter { !(checks[it.id] ?: it.initialDone) }

        val allDone = requiredItems.isNotEmpty() && untickedRequired.isEmpty()

        val statusLine = if (untickedRequired.isEmpty()) {
            "All done today"
        } else {
            val notEnded = untickedRequired.filter { currentTime < it.end }
            if (notEnded.isNotEmpty()) {
                val first = notEnded.first()
                if (currentTime >= first.start) {
                    "Now: ${first.title}"
                } else {
                    "Next ${first.start.format(timeFormatter)}: ${first.title}"
                }
            } else {
                val count = untickedRequired.size
                "$count still to tick"
            }
        }

        return AcademicSummary(
            doneCount = doneCount,
            totalCount = totalCount,
            allDone = allDone,
            statusLine = statusLine
        )
    }
}
