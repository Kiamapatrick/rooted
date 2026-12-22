package com.rooted.app.domain.util

import com.rooted.app.domain.model.AcademicPlan
import com.rooted.app.domain.model.PlanItem
import java.time.LocalDate
import java.time.LocalDateTime

data class NextReminder(
    val date: LocalDate,
    val item: PlanItem,
    val triggerAt: LocalDateTime
)

object ReminderCalculator {
    fun next(
        plan: AcademicPlan,
        checks: Map<String, Boolean>,
        now: LocalDateTime
    ): NextReminder? {
        val today = now.toLocalDate()
        return plan.days
            .asSequence()
            .filter { !it.date.isBefore(today) }
            .flatMap { day ->
                day.items.asSequence().map { item ->
                    NextReminder(
                        date = day.date,
                        item = item,
                        triggerAt = LocalDateTime.of(day.date, item.start)
                    )
                }
            }
            .filter { candidate ->
                candidate.triggerAt.isAfter(now) &&
                    candidate.item.alarm != "none" &&
                    !(checks[candidate.item.id] ?: candidate.item.initialDone)
            }
            .minByOrNull { it.triggerAt }
    }
}
