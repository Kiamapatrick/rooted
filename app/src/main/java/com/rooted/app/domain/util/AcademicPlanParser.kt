package com.rooted.app.domain.util

import com.rooted.app.domain.model.AcademicPlan
import com.rooted.app.domain.model.AcademicUnit
import com.rooted.app.domain.model.Lab
import com.rooted.app.domain.model.OpenItem
import com.rooted.app.domain.model.PlanDay
import com.rooted.app.domain.model.PlanItem
import com.rooted.app.domain.model.Topic
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalTime

object AcademicPlanParser {
    fun parse(json: String): AcademicPlan {
        val cleanJson = json.trimStart('\uFEFF')
        val root = JSONObject(cleanJson)

        val version = root.getInt("version")
        val examsBegin = LocalDate.parse(root.getString("examsBegin"))

        val unitsArray = root.getJSONArray("units")
        val units = (0 until unitsArray.length()).map { i ->
            val obj = unitsArray.getJSONObject(i)
            AcademicUnit(
                key = obj.getString("key"),
                name = obj.getString("name")
            )
        }

        val daysArray = root.getJSONArray("days")
        val days = (0 until daysArray.length()).map { i ->
            val dayObj = daysArray.getJSONObject(i)
            val itemsArray = dayObj.getJSONArray("items")
            val items = (0 until itemsArray.length()).map { j ->
                val itemObj = itemsArray.getJSONObject(j)
                PlanItem(
                    id = itemObj.getString("id"),
                    kind = itemObj.getString("kind"),
                    start = LocalTime.parse(itemObj.getString("start")),
                    end = LocalTime.parse(itemObj.getString("end")),
                    title = itemObj.getString("title"),
                    alarm = itemObj.getString("alarm"),
                    required = itemObj.getBoolean("required"),
                    initialDone = itemObj.getBoolean("initialDone")
                )
            }
            PlanDay(
                date = LocalDate.parse(dayObj.getString("date")),
                phase = dayObj.optString("phase", ""),
                note = dayObj.optString("note", ""),
                items = items
            )
        }

        val topicsArray = root.getJSONArray("topics")
        val topics = (0 until topicsArray.length()).map { i ->
            val obj = topicsArray.getJSONObject(i)
            val firstPassStr = if (obj.has("firstPass") && !obj.isNull("firstPass")) {
                obj.getString("firstPass")
            } else {
                null
            }
            Topic(
                id = obj.getString("id"),
                unit = obj.getString("unit"),
                section = obj.getString("section"),
                topic = obj.getString("topic"),
                firstPass = firstPassStr?.let { LocalDate.parse(it) }
            )
        }

        val labsArray = root.getJSONArray("labs")
        val labs = (0 until labsArray.length()).map { i ->
            val obj = labsArray.getJSONObject(i)
            val plannedStr = if (obj.has("planned") && !obj.isNull("planned")) {
                obj.getString("planned")
            } else {
                null
            }
            Lab(
                id = obj.getString("id"),
                title = obj.getString("title"),
                planned = plannedStr?.let { LocalDate.parse(it) },
                explain = obj.optString("explain", ""),
                code = obj.optString("code", "")
            )
        }

        val openItemsArray = root.getJSONArray("openItems")
        val openItems = (0 until openItemsArray.length()).map { i ->
            val obj = openItemsArray.getJSONObject(i)
            OpenItem(
                id = obj.getString("id"),
                item = obj.getString("item"),
                why = obj.optString("why", "")
            )
        }

        return AcademicPlan(
            version = version,
            examsBegin = examsBegin,
            units = units,
            days = days,
            topics = topics,
            labs = labs,
            openItems = openItems
        )
    }
}
