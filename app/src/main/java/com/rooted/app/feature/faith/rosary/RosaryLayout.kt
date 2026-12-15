package com.rooted.app.feature.faith.rosary

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

data class BeadSpot(
    val beadId: BeadId,
    val center: Offset,
    val radius: Float,
    val isLarge: Boolean,
    val isMedal: Boolean = false,
    val isCrucifix: Boolean = false
)

data class RosaryLayoutResult(
    val spots: Map<BeadId, BeadSpot>,
    val stemOrder: List<BeadId>,
    val loopOrder: List<BeadId>,
    val strandPoints: List<Offset>
)

object RosaryLayout {

    val STEM_ORDER_UPWARDS = listOf(
        BeadId.CRUCIFIX,
        BeadId.INTRO_OUR_FATHER,
        BeadId.INTRO_HAIL_MARY_1,
        BeadId.INTRO_HAIL_MARY_2,
        BeadId.INTRO_HAIL_MARY_3,
        BeadId.decadeLargeBead(1),
        BeadId.MEDAL
    )

    val LOOP_ORDER = mutableListOf<BeadId>().apply {
        // Starts at MEDAL, goes leftwards to Decade 1 small beads 1-10
        for (h in 1..10) add(BeadId.decadeSmallBead(1, h))
        add(BeadId.decadeLargeBead(2))
        for (h in 1..10) add(BeadId.decadeSmallBead(2, h))
        add(BeadId.decadeLargeBead(3))
        for (h in 1..10) add(BeadId.decadeSmallBead(3, h))
        add(BeadId.decadeLargeBead(4))
        for (h in 1..10) add(BeadId.decadeSmallBead(4, h))
        add(BeadId.decadeLargeBead(5))
        for (h in 1..10) add(BeadId.decadeSmallBead(5, h))
    }

    fun calculateLayout(
        widthPx: Float,
        heightPx: Float,
        density: Density
    ): RosaryLayoutResult {
        val spots = mutableMapOf<BeadId, BeadSpot>()
        val strandPoints = mutableListOf<Offset>()

        val cx = widthPx / 2f
        val smallRadius = with(density) { 5.0f.dp.toPx() }
        val largeRadius = with(density) { 8.0f.dp.toPx() }
        val medalRadius = with(density) { 7.0f.dp.toPx() }
        val crucifixRadius = with(density) { 11.0f.dp.toPx() }

        // Geometry parameters
        val loopCenterY = heightPx * 0.30f
        val radiusX = (widthPx * 0.44f).coerceAtMost(with(density) { 180.dp.toPx() })
        val radiusY = (heightPx * 0.26f).coerceAtMost(with(density) { 130.dp.toPx() })

        val medalY = loopCenterY + radiusY
        val crucifixY = heightPx - with(density) { 28.dp.toPx() }

        // 1. Stem Positions (going UP from Crucifix to Medal)
        val stemStartY = crucifixY - with(density) { 32.dp.toPx() }
        val stemEndY = medalY + with(density) { 18.dp.toPx() }
        val stemSpan = stemStartY - stemEndY
        val stemStep = stemSpan / 5f

        val crucifixOffset = Offset(cx, crucifixY)
        val introOfOffset = Offset(cx, stemStartY)
        val introHm1Offset = Offset(cx, stemStartY - stemStep * 1f)
        val introHm2Offset = Offset(cx, stemStartY - stemStep * 2f)
        val introHm3Offset = Offset(cx, stemStartY - stemStep * 3f)
        val decade1OfOffset = Offset(cx, stemStartY - stemStep * 4f)
        val medalOffset = Offset(cx, medalY)

        spots[BeadId.CRUCIFIX] = BeadSpot(BeadId.CRUCIFIX, crucifixOffset, crucifixRadius, isLarge = false, isCrucifix = true)
        spots[BeadId.INTRO_OUR_FATHER] = BeadSpot(BeadId.INTRO_OUR_FATHER, introOfOffset, largeRadius, isLarge = true)
        spots[BeadId.INTRO_HAIL_MARY_1] = BeadSpot(BeadId.INTRO_HAIL_MARY_1, introHm1Offset, smallRadius, isLarge = false)
        spots[BeadId.INTRO_HAIL_MARY_2] = BeadSpot(BeadId.INTRO_HAIL_MARY_2, introHm2Offset, smallRadius, isLarge = false)
        spots[BeadId.INTRO_HAIL_MARY_3] = BeadSpot(BeadId.INTRO_HAIL_MARY_3, introHm3Offset, smallRadius, isLarge = false)
        spots[BeadId.decadeLargeBead(1)] = BeadSpot(BeadId.decadeLargeBead(1), decade1OfOffset, largeRadius, isLarge = true)
        spots[BeadId.MEDAL] = BeadSpot(BeadId.MEDAL, medalOffset, medalRadius, isLarge = false, isMedal = true)

        // Strand points for stem
        strandPoints.add(crucifixOffset)
        strandPoints.add(medalOffset)

        // 2. Loop Positions using Equal Arc-Length Sampling (55 items around loop: Medal + 54 beads)
        val loopPoints = sampleEllipseEqualArc(
            cx = cx,
            cy = loopCenterY,
            radiusX = radiusX,
            radiusY = radiusY,
            count = 55,
            startAngle = PI / 2.0
        )

        // Point 0 is at MEDAL position at bottom of loop
        // Points 1..54 correspond to LOOP_ORDER
        LOOP_ORDER.forEachIndexed { index, beadId ->
            val pos = loopPoints[index + 1]
            val isLarge = beadId.type == BeadType.LARGE_BEAD
            spots[beadId] = BeadSpot(
                beadId = beadId,
                center = pos,
                radius = if (isLarge) largeRadius else smallRadius,
                isLarge = isLarge
            )
        }

        return RosaryLayoutResult(
            spots = spots,
            stemOrder = STEM_ORDER_UPWARDS,
            loopOrder = LOOP_ORDER,
            strandPoints = strandPoints
        )
    }

    private fun sampleEllipseEqualArc(
        cx: Float,
        cy: Float,
        radiusX: Float,
        radiusY: Float,
        count: Int,
        startAngle: Double
    ): List<Offset> {
        val steps = 2000
        val dTheta = 2.0 * PI / steps
        val arcLengths = FloatArray(steps + 1)
        var totalArc = 0f
        arcLengths[0] = 0f

        var prevX = cx + radiusX * cos(startAngle).toFloat()
        var prevY = cy + radiusY * sin(startAngle).toFloat()

        for (i in 1..steps) {
            val angle = startAngle + i * dTheta
            val x = cx + radiusX * cos(angle).toFloat()
            val y = cy + radiusY * sin(angle).toFloat()
            val dist = hypot(x - prevX, y - prevY)
            totalArc += dist
            arcLengths[i] = totalArc
            prevX = x
            prevY = y
        }

        val stepArc = totalArc / count
        val points = mutableListOf<Offset>()

        for (k in 0 until count) {
            val targetArc = k * stepArc
            var idx = arcLengths.binarySearch(targetArc)
            if (idx < 0) idx = -idx - 1
            idx = idx.coerceIn(0, steps)
            val angle = startAngle + idx * dTheta
            points.add(Offset(cx + radiusX * cos(angle).toFloat(), cy + radiusY * sin(angle).toFloat()))
        }
        return points
    }
}
