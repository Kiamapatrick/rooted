package com.rooted.app.domain.util

import com.rooted.app.domain.model.AcademicUnit
import com.rooted.app.domain.model.Topic

data class ProgressCount(
    val done: Int,
    val total: Int
) {
    val percent: Int
        get() = if (total == 0) 0 else (done * 100) / total
}

data class UnitProgress(
    val unitKey: String,
    val unitName: String,
    val read: ProgressCount,
    val recalled: ProgressCount,
    val practised: ProgressCount
)

data class AcademicProgressSummary(
    val units: List<UnitProgress>,
    val overallRead: ProgressCount,
    val overallRecalled: ProgressCount,
    val overallPractised: ProgressCount
)

object AcademicProgressCalculator {
    fun topicReadId(topicId: String): String = "$topicId:read"
    fun topicRecallId(topicId: String): String = "$topicId:recall"
    fun topicPractisedId(topicId: String): String = "$topicId:practised"

    fun labExplainedId(labId: String): String = "$labId:explained"
    fun labCodeId(labId: String): String = "$labId:code"
    fun labCheckedId(labId: String): String = "$labId:checked"

    fun calculate(
        units: List<AcademicUnit>,
        topics: List<Topic>,
        checks: Map<String, Boolean>
    ): AcademicProgressSummary {
        val topicsByUnit = topics.groupBy { it.unit }
        val unitProgressList = units.map { unit ->
            val unitTopics = topicsByUnit[unit.key].orEmpty()
            val total = unitTopics.size
            UnitProgress(
                unitKey = unit.key,
                unitName = unit.name,
                read = ProgressCount(
                    done = unitTopics.count { checks[topicReadId(it.id)] == true },
                    total = total
                ),
                recalled = ProgressCount(
                    done = unitTopics.count { checks[topicRecallId(it.id)] == true },
                    total = total
                ),
                practised = ProgressCount(
                    done = unitTopics.count { checks[topicPractisedId(it.id)] == true },
                    total = total
                )
            )
        }

        val totalTopics = topics.size
        return AcademicProgressSummary(
            units = unitProgressList,
            overallRead = ProgressCount(
                done = topics.count { checks[topicReadId(it.id)] == true },
                total = totalTopics
            ),
            overallRecalled = ProgressCount(
                done = topics.count { checks[topicRecallId(it.id)] == true },
                total = totalTopics
            ),
            overallPractised = ProgressCount(
                done = topics.count { checks[topicPractisedId(it.id)] == true },
                total = totalTopics
            )
        )
    }
}
