package com.rooted.app.domain.util

import com.rooted.app.domain.model.AcademicUnit
import com.rooted.app.domain.model.PlanItem
import com.rooted.app.domain.model.Topic
import java.time.LocalDate

data class ProgressCount(
    val done: Int,
    val total: Int
) {
    val percent: Int
        get() = if (total == 0) 0 else (done * 100) / total

    val fraction: Float
        get() = if (total == 0) 0f else (done.toFloat() / total.toFloat()).coerceIn(0f, 1f)

    val percentText: String
        get() = when {
            total <= 0 || done <= 0 -> "0%"
            done >= total -> "100%"
            done * 100 < total -> "<1%"
            else -> "${(done * 100) / total}%"
        }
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

enum class TopicLinkKind {
    Read,
    Recall
}

data class LinkedTopicsResult(
    val kind: TopicLinkKind,
    val topics: List<Topic>
)

object AcademicProgressCalculator {
    fun topicReadId(topicId: String): String = "$topicId:read"
    fun topicRecallId(topicId: String): String = "$topicId:recall"
    fun topicPractisedId(topicId: String): String = "$topicId:practised"

    fun labExplainedId(labId: String): String = "$labId:explained"
    fun labCodeId(labId: String): String = "$labId:code"
    fun labCheckedId(labId: String): String = "$labId:checked"

    fun topicTickId(topicId: String, kind: TopicLinkKind): String = when (kind) {
        TopicLinkKind.Read -> topicReadId(topicId)
        TopicLinkKind.Recall -> topicRecallId(topicId)
    }

    fun unitPrefixFromTitle(title: String): String? {
        val index = title.indexOf(':')
        if (index <= 0) return null
        return title.substring(0, index).trim().takeIf { it.isNotEmpty() }
    }

    fun linkedTopicsForItem(
        item: PlanItem,
        dayDate: LocalDate,
        topics: List<Topic>
    ): LinkedTopicsResult? {
        val kind = when (item.kind) {
            "study" -> TopicLinkKind.Read
            "test" -> TopicLinkKind.Recall
            else -> return null
        }
        val unitKey = unitPrefixFromTitle(item.title) ?: return null
        val matching = topics.filter { it.unit == unitKey && it.firstPass == dayDate }
        if (matching.isEmpty()) return null
        return LinkedTopicsResult(kind = kind, topics = matching)
    }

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
