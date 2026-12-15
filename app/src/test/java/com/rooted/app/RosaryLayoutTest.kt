package com.rooted.app

import androidx.compose.ui.unit.Density
import com.rooted.app.feature.faith.rosary.BeadId
import com.rooted.app.feature.faith.rosary.RosaryLayout
import kotlin.math.hypot
import org.junit.Assert.assertTrue
import org.junit.Test

class RosaryLayoutTest {

    @Test
    fun testRosaryLayout_spacingAndConstraints() {
        val density = Density(2.75f, 1.0f)
        val widthPx = 392f * 2.75f
        val heightPx = 872f * 2.75f
        val layout = RosaryLayout.calculateLayout(widthPx, heightPx, density)

        val smallRadius = layout.spots[BeadId.decadeSmallBead(1, 1)]!!.radius
        val D = 2f * smallRadius

        // (a) within each decade, neighbouring small beads have centre distance of about 1.04 * D (+-5%)
        val expectedSmallSmallDist = 1.04f * D
        for (d in 1..5) {
            for (h in 1..9) {
                val bead1 = layout.spots[BeadId.decadeSmallBead(d, h)]!!
                val bead2 = layout.spots[BeadId.decadeSmallBead(d, h + 1)]!!
                val dist = hypot(bead2.center.x - bead1.center.x, bead2.center.y - bead1.center.y)
                val ratio = dist / expectedSmallSmallDist
                assertTrue(
                    "Decade $d small bead $h to ${h+1} dist ($dist) should be ~1.04*D ($expectedSmallSmallDist), ratio=$ratio",
                    ratio in 0.95f..1.05f
                )
            }
        }

        // (b) centre distance from last small bead of a decade to next large bead is at least rSmall + rLarge + 1.3 * D
        for (d in 1..4) {
            val lastSmall = layout.spots[BeadId.decadeSmallBead(d, 10)]!!
            val nextLarge = layout.spots[BeadId.decadeLargeBead(d + 1)]!!
            val rSmall = lastSmall.radius
            val rLarge = nextLarge.radius
            val dist = hypot(nextLarge.center.x - lastSmall.center.x, nextLarge.center.y - lastSmall.center.y)
            val minRequired = rSmall + rLarge + 1.3f * D
            assertTrue(
                "Decade $d last small to large bead dist ($dist) must be >= $minRequired",
                dist >= minRequired - 0.01f
            )
        }

        // (c) no two ADJACENT elements overlap (distance >= sum of radii)
        val stemSpots = layout.stemOrder.map { layout.spots[it]!! }
        for (i in 0 until stemSpots.size - 1) {
            val a = stemSpots[i]
            val b = stemSpots[i + 1]
            val dist = hypot(b.center.x - a.center.x, b.center.y - a.center.y)
            val minReq = a.radius + b.radius
            assertTrue(
                "Stem adjacent pair ${a.beadId.key} & ${b.beadId.key} dist ($dist) must be >= $minReq",
                dist >= minReq - 0.01f
            )
        }

        val medalSpot = layout.spots[BeadId.MEDAL]!!
        val loopSpots = layout.loopOrder.map { layout.spots[it]!! }
        val fullLoop = listOf(medalSpot) + loopSpots + listOf(medalSpot)
        for (i in 0 until fullLoop.size - 1) {
            val a = fullLoop[i]
            val b = fullLoop[i + 1]
            val dist = hypot(b.center.x - a.center.x, b.center.y - a.center.y)
            val minReq = a.radius + b.radius
            assertTrue(
                "Loop adjacent pair ${a.beadId.key} & ${b.beadId.key} dist ($dist) must be >= $minReq",
                dist >= minReq - 0.01f
            )
        }

        // (d) every bead lies inside the canvas with at least 20dp margin on all sides
        val marginPx = 20f * 2.75f
        val canvasWidthPx = widthPx
        val canvasHeightPx = layout.requiredHeightPx
        layout.spots.values.forEach { spot ->
            val left = spot.center.x - spot.radius
            val right = spot.center.x + spot.radius
            val top = spot.center.y - spot.radius
            val bottom = spot.center.y + spot.radius

            assertTrue("Spot ${spot.beadId.key} left ($left) >= margin ($marginPx)", left >= marginPx - 0.01f)
            assertTrue("Spot ${spot.beadId.key} right ($right) <= width-margin (${canvasWidthPx - marginPx})", right <= canvasWidthPx - marginPx + 0.01f)
            assertTrue("Spot ${spot.beadId.key} top ($top) >= margin ($marginPx)", top >= marginPx - 0.01f)
            assertTrue("Spot ${spot.beadId.key} bottom ($bottom) <= height-margin (${canvasHeightPx - marginPx})", bottom <= canvasHeightPx - marginPx + 0.01f)
        }
    }
}
