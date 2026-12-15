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
    val crucifixCenter: Offset,
    val loopCenterY: Float,
    val requiredHeightPx: Float
)

object RosaryLayout {

    const val ROSARY_SCALE = 0.9f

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
        val cx = widthPx / 2f

        // Sample unit curve: radiusX = 1.0, radiusY = 1.05, k = 0.15, tStart = 0.16, tEnd = 2*PI - 0.16
        val unitSteps = 2000
        val tStart = 0.16
        val tEnd = 2.0 * PI - 0.16
        val dt = (tEnd - tStart) / unitSteps

        var uArcPx = 0f
        var lastX = 0f
        var lastY = 1.05f * cos(tStart).toFloat()
        for (i in 0..unitSteps) {
            val t = tStart + i * dt
            val sinT = sin(t).toFloat()
            val cosT = cos(t).toFloat()
            val teardropFactor = 1.0f - 0.15f * cosT
            val x = -sinT * teardropFactor
            val y = 1.05f * cosT
            if (i > 0) {
                uArcPx += hypot(x - lastX, y - lastY)
            }
            lastX = x
            lastY = y
        }

        // Unscaled physical dp gaps (before ROSARY_SCALE)
        // 45 small-small gaps (13.5dp), 8 small-large gaps (20.0dp), 2 medal gaps (22.0dp)
        val unscaledTotalArcDp = 811.5f
        val unconstrainedRadiusXpx = with(density) { (unscaledTotalArcDp * ROSARY_SCALE / uArcPx).dp.toPx() }

        // Width check: 2 * radiusX + 2 * largeRadius * 1.35 + 32dp
        val unscaledLargeRadiusPx = with(density) { (8.5f * ROSARY_SCALE).dp.toPx() }
        val requiredWidthPx = 2f * unconstrainedRadiusXpx + 2f * unscaledLargeRadiusPx * 1.35f + with(density) { 32.dp.toPx() }

        val fitFactor = if (widthPx > 0f && requiredWidthPx > widthPx) {
            widthPx / requiredWidthPx
        } else {
            1.0f
        }

        val effectiveScale = ROSARY_SCALE * fitFactor

        // Scaled physical sizes
        val smallRadius = with(density) { (6.5f * effectiveScale).dp.toPx() }
        val largeRadius = with(density) { (8.5f * effectiveScale).dp.toPx() }
        val medalWidth = with(density) { (26.0f * effectiveScale).dp.toPx() }
        val medalHeight = with(density) { (34.0f * effectiveScale).dp.toPx() }
        val crucifixHeight = with(density) { (60.0f * effectiveScale).dp.toPx() }

        val smallSmallDist = with(density) { (13.5f * effectiveScale).dp.toPx() }
        val smallLargeDist = with(density) { (20.0f * effectiveScale).dp.toPx() }
        val medalLoopBeadDist = with(density) { (22.0f * effectiveScale).dp.toPx() }
        val chainGap5 = with(density) { (5.0f * effectiveScale).dp.toPx() }
        val chainGap8 = with(density) { (8.0f * effectiveScale).dp.toPx() }

        // Scaled loop dimensions
        val totalArcDp = unscaledTotalArcDp * effectiveScale
        val totalArcPx = with(density) { totalArcDp.dp.toPx() }
        val radiusX = totalArcPx / uArcPx
        val radiusY = 1.05f * radiusX

        // Top-down vertical layout
        val topPadding = with(density) { (24.0f * fitFactor).dp.toPx() }
        val loopCenterY = topPadding + radiusY
        val medalCenterY = loopCenterY + radiusY + with(density) { (6.0f * effectiveScale).dp.toPx() }
        val medalCenter = Offset(cx, medalCenterY)
        val medalBottomY = medalCenterY + medalHeight / 2f

        // Stem positions going DOWN from medal
        // medal bottom, chain 5dp, decade-1 large bead, chain 5dp, INTRO_HM_3, INTRO_HM_2, INTRO_HM_1 (touching), chain 5dp, INTRO_OF large bead, chain 8dp, crucifix top
        val decade1OfY = medalBottomY + chainGap5 + largeRadius
        val introHm3Y = (decade1OfY + largeRadius) + chainGap5 + smallRadius
        val introHm2Y = introHm3Y + smallSmallDist
        val introHm1Y = introHm2Y + smallSmallDist
        val introOfY = (introHm1Y + smallRadius) + chainGap5 + largeRadius
        val crucifixTopY = (introOfY + largeRadius) + chainGap8
        val crucifixCenterY = crucifixTopY + crucifixHeight / 2f
        val crucifixCenter = Offset(cx, crucifixCenterY)
        val crucifixBottomY = crucifixCenterY + crucifixHeight / 2f

        val bottomPadding = with(density) { (8.0f * fitFactor).dp.toPx() }
        val requiredHeightPx = crucifixBottomY + bottomPadding

        val spots = mutableMapOf<BeadId, BeadSpot>()
        spots[BeadId.CRUCIFIX] = BeadSpot(BeadId.CRUCIFIX, crucifixCenter, crucifixHeight / 2f, isLarge = false, isCrucifix = true)
        spots[BeadId.INTRO_OUR_FATHER] = BeadSpot(BeadId.INTRO_OUR_FATHER, Offset(cx, introOfY), largeRadius, isLarge = true)
        spots[BeadId.INTRO_HAIL_MARY_1] = BeadSpot(BeadId.INTRO_HAIL_MARY_1, Offset(cx, introHm1Y), smallRadius, isLarge = false)
        spots[BeadId.INTRO_HAIL_MARY_2] = BeadSpot(BeadId.INTRO_HAIL_MARY_2, Offset(cx, introHm2Y), smallRadius, isLarge = false)
        spots[BeadId.INTRO_HAIL_MARY_3] = BeadSpot(BeadId.INTRO_HAIL_MARY_3, Offset(cx, introHm3Y), smallRadius, isLarge = false)
        spots[BeadId.decadeLargeBead(1)] = BeadSpot(BeadId.decadeLargeBead(1), Offset(cx, decade1OfY), largeRadius, isLarge = true)
        spots[BeadId.MEDAL] = BeadSpot(BeadId.MEDAL, medalCenter, with(density) { (13.0f * effectiveScale).dp.toPx() }, isLarge = false, isMedal = true)

        // Sample teardrop loop positions at exact cumulative arc distances
        val loopPoints = sampleTeardropCurveExact(
            cx = cx,
            loopCenterY = loopCenterY,
            radiusX = radiusX,
            radiusY = radiusY,
            beadOrder = LOOP_ORDER,
            smallSmallDist = smallSmallDist,
            smallLargeDist = smallLargeDist,
            medalLoopBeadDist = medalLoopBeadDist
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

        val strandPoints = listOf(Offset(cx, crucifixTopY), Offset(cx, medalBottomY))

        return RosaryLayoutResult(
            spots = spots,
            stemOrder = STEM_ORDER_UPWARDS,
            loopOrder = LOOP_ORDER,
            strandPoints = strandPoints,
            medalCenter = medalCenter,
            crucifixCenter = crucifixCenter,
            loopCenterY = loopCenterY,
            requiredHeightPx = requiredHeightPx
        )
    }

    private fun sampleTeardropCurveExact(
        cx: Float,
        loopCenterY: Float,
        radiusX: Float,
        radiusY: Float,
        beadOrder: List<BeadId>,
        smallSmallDist: Float,
        smallLargeDist: Float,
        medalLoopBeadDist: Float
    ): List<Offset> {
        val steps = 2000
        val curvePoints = mutableListOf<Offset>()

        val tStart = 0.16
        val tEnd = 2.0 * PI - 0.16
        val dt = (tEnd - tStart) / steps

        for (i in 0..steps) {
            val t = tStart + i * dt
            val sinT = sin(t).toFloat()
            val cosT = cos(t).toFloat()
            val teardropFactor = 1.0f - 0.15f * cosT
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

        val resultPoints = mutableListOf<Offset>()
        var currentArc = medalLoopBeadDist

        beadOrder.forEachIndexed { index, beadId ->
            if (index > 0) {
                val prevBeadId = beadOrder[index - 1]
                val stepDist = if (beadId.type == BeadType.LARGE_BEAD || prevBeadId.type == BeadType.LARGE_BEAD) {
                    smallLargeDist
                } else {
                    smallSmallDist
                }
                currentArc += stepDist
            }

            var idx = arcLengths.binarySearch(currentArc)
            if (idx < 0) idx = -idx - 1
            idx = idx.coerceIn(0, steps)
            resultPoints.add(curvePoints[idx])
        }

        return resultPoints
    }
}
