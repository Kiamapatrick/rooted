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
    val strandPoints: List<Offset>,
    val medalCenter: Offset,
    val crucifixCenter: Offset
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
        val smallRadius = with(density) { 6.0f.dp.toPx() }  // 12dp diameter
        val largeRadius = with(density) { 8.0f.dp.toPx() }  // 16dp diameter
        val medalWidth = with(density) { 26.0f.dp.toPx() }  // 26dp width
        val medalHeight = with(density) { 34.0f.dp.toPx() } // 34dp height
        val crucifixHeight = with(density) { 66.0f.dp.toPx() } // 44dp * 1.5 = 66dp

        // Loop geometry dimensions
        val loopCenterY = heightPx * 0.27f
        val radiusX = (widthPx * 0.43f).coerceAtMost(with(density) { 160.dp.toPx() })
        val radiusY = (radiusX * 0.9f).coerceAtMost(heightPx * 0.30f)

        val medalY = loopCenterY + radiusY + with(density) { 12.dp.toPx() }
        val medalCenter = Offset(cx, medalY)
        val medalBottom = Offset(cx, medalY + medalHeight / 2f)

        val crucifixY = heightPx - with(density) { 26.dp.toPx() }
        val crucifixCenter = Offset(cx, crucifixY)
        val crucifixTop = Offset(cx, crucifixY - crucifixHeight / 2f)

        // Stem positions: five stem beads spaced evenly between crucifix and medal
        val stemStartY = crucifixTop.y - with(density) { 10.dp.toPx() }
        val stemEndY = medalBottom.y + with(density) { 12.dp.toPx() }
        val stemSpan = stemStartY - stemEndY
        val stemStep = stemSpan / 4f

        val introOfOffset = Offset(cx, stemStartY)
        val introHm1Offset = Offset(cx, stemStartY - stemStep * 1f)
        val introHm2Offset = Offset(cx, stemStartY - stemStep * 2f)
        val introHm3Offset = Offset(cx, stemStartY - stemStep * 3f)
        val decade1OfOffset = Offset(cx, stemStartY - stemStep * 4f)

        spots[BeadId.CRUCIFIX] = BeadSpot(BeadId.CRUCIFIX, crucifixCenter, crucifixHeight / 2f, isLarge = false, isCrucifix = true)
        spots[BeadId.INTRO_OUR_FATHER] = BeadSpot(BeadId.INTRO_OUR_FATHER, introOfOffset, largeRadius, isLarge = true)
        spots[BeadId.INTRO_HAIL_MARY_1] = BeadSpot(BeadId.INTRO_HAIL_MARY_1, introHm1Offset, smallRadius, isLarge = false)
        spots[BeadId.INTRO_HAIL_MARY_2] = BeadSpot(BeadId.INTRO_HAIL_MARY_2, introHm2Offset, smallRadius, isLarge = false)
        spots[BeadId.INTRO_HAIL_MARY_3] = BeadSpot(BeadId.INTRO_HAIL_MARY_3, introHm3Offset, smallRadius, isLarge = false)
        spots[BeadId.decadeLargeBead(1)] = BeadSpot(BeadId.decadeLargeBead(1), decade1OfOffset, largeRadius, isLarge = true)
        spots[BeadId.MEDAL] = BeadSpot(BeadId.MEDAL, medalCenter, with(density) { 13.0f.dp.toPx() }, isLarge = false, isMedal = true)

        strandPoints.add(crucifixTop)
        strandPoints.add(medalBottom)

        // Teardrop loop positions
        val loopPoints = sampleTeardropCurve(
            cx = cx,
            loopCenterY = loopCenterY,
            radiusX = radiusX,
            radiusY = radiusY,
            beadOrder = LOOP_ORDER,
            density = density
        )

        LOOP_ORDER.forEachIndexed { index, beadId ->
            val pos = loopPoints[index]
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
            strandPoints = strandPoints,
            medalCenter = medalCenter,
            crucifixCenter = crucifixCenter
        )
    }

    private fun sampleTeardropCurve(
        cx: Float,
        loopCenterY: Float,
        radiusX: Float,
        radiusY: Float,
        beadOrder: List<BeadId>,
        density: Density
    ): List<Offset> {
        val steps = 2000
        val curvePoints = mutableListOf<Offset>()

        val tStart = 0.16
        val tEnd = 2.0 * PI - 0.16
        val tSpan = tEnd - tStart
        val dt = tSpan / steps
        val k = 0.15f

        for (i in 0..steps) {
            val t = tStart + i * dt
            val sinT = sin(t).toFloat()
            val cosT = cos(t).toFloat()

            val teardropFactor = 1.0f - k * cosT
            val x = cx - radiusX * sinT * teardropFactor
            val y = loopCenterY + radiusY * cosT

            curvePoints.add(Offset(x, y))
        }

        val arcLengths = FloatArray(steps + 1)
        var totalArc = 0f
        arcLengths[0] = 0f

        for (i in 1..steps) {
            val p1 = curvePoints[i - 1]
            val p2 = curvePoints[i]
            totalArc += hypot(p2.x - p1.x, p2.y - p1.y)
            arcLengths[i] = totalArc
        }

        val smallGap = with(density) { 13.5f.dp.toPx() }
        val largeGap = with(density) { 18.0f.dp.toPx() }
        val initialMargin = with(density) { 16.0f.dp.toPx() }

        val totalRequiredArc = beadOrder.sumOf { beadId ->
            if (beadId.type == BeadType.LARGE_BEAD) largeGap.toDouble() else smallGap.toDouble()
        }.toFloat() + (initialMargin * 2f)

        val scale = totalArc / totalRequiredArc

        val resultPoints = mutableListOf<Offset>()
        var currentArc = initialMargin * scale

        beadOrder.forEach { beadId ->
            val required = if (beadId.type == BeadType.LARGE_BEAD) largeGap else smallGap
            val targetArc = (currentArc + (required * scale) / 2f).coerceAtMost(totalArc)
            currentArc += required * scale

            var idx = arcLengths.binarySearch(targetArc)
            if (idx < 0) idx = -idx - 1
            idx = idx.coerceIn(0, steps)

            resultPoints.add(curvePoints[idx])
        }

        return resultPoints
    }
}
