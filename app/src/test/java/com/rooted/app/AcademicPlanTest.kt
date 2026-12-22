package com.rooted.app

import com.rooted.app.domain.util.AcademicPlanParser
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class AcademicPlanTest {

    @Test
    fun testParseRealAssetFile() {
        val file = File("src/main/assets/academics/academics_plan.json").let {
            if (it.exists()) it else File("app/src/main/assets/academics/academics_plan.json")
        }
        val json = file.readText()
        val plan = AcademicPlanParser.parse(json)

        // 28 days
        assertEquals(28, plan.days.size)

        // 221 items
        val allItems = plan.days.flatMap { it.items }
        assertEquals(221, allItems.size)

        // 395 topics
        assertEquals(395, plan.topics.size)

        // 10 labs
        assertEquals(10, plan.labs.size)

        // 7 open items
        assertEquals(7, plan.openItems.size)

        // unique ids
        val itemIds = allItems.map { it.id }
        assertEquals(itemIds.size, itemIds.toSet().size)

        val topicIds = plan.topics.map { it.id }
        assertEquals(topicIds.size, topicIds.toSet().size)

        val labIds = plan.labs.map { it.id }
        assertEquals(labIds.size, labIds.toSet().size)

        val openItemIds = plan.openItems.map { it.id }
        assertEquals(openItemIds.size, openItemIds.toSet().size)

        val allIds = itemIds + topicIds + labIds + openItemIds
        assertEquals(allIds.size, allIds.toSet().size)

        // 3 items with initialDone = true
        val initialDoneCount = allItems.count { it.initialDone }
        assertEquals(3, initialDoneCount)
    }
}
