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

        // Base unscaled physical sizes in dp (D = 2 * smallRadius = 13.0dp)
        val baseSmallRadiusDp = 6.5f
        val baseLargeRadiusDp = 8.5f
        val baseD = 2f * baseSmallRadiusDp // 13.0dp

        val baseBeadTouchGap = 0.04f * baseD // 0.52dp
        val baseChainOurFather = 1.4f * baseD // 18.2dp
        val baseChainMedal = 1.4f * baseD // 18.2dp
        val baseStemChain = 1.4f * baseD // 18.2dp
        val baseCrucifixChain = 2.2f * baseD // 28.6dp

        val baseMedalWidthDp = 26.0f
        val baseMedalHeightDp = 34.0f
        val baseCrucifixHeightDp = 60.0f

        // Center-to-center distances (unscaled dp)
        val baseSmallSmallDist = 2f * baseSmallRadiusDp + baseBeadTouchGap // 13.52dp (1.04 * D)
        val baseSmallLargeDist = baseSmallRadiusDp + baseLargeRadiusDp + baseChainOurFather // 33.2dp
        val baseMedalLoopBeadDist = (baseMedalHeightDp / 2f) + baseSmallRadiusDp + baseChainMedal // 41.7dp

        // Calculate unscaled total loop arc length L_dp
        // 45 small-small gaps, 8 small-large gaps, 2 medal gaps
        var unscaledTotalArcDp = 2f * baseMedalLoopBeadDist
        LOOP_ORDER.forEachIndexed { index, beadId ->
            if (index > 0) {
                val prevBeadId = LOOP_ORDER[index - 1]
                val gap = if (beadId.type == BeadType.LARGE_BEAD || prevBeadId.type == BeadType.LARGE_BEAD) {
                    baseSmallLargeDist
                } else {
                    baseSmallSmallDist
                }
                unscaledTotalArcDp += gap
            }
        }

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

        val unconstrainedRadiusXpx = with(density) { (unscaledTotalArcDp / uArcPx).dp.toPx() }

        // Width & Height check for uniform fit factor
        val activeOverflowPx = with(density) { (baseLargeRadiusDp * 1.35f + 5.5f).dp.toPx() }
        val neededWidthPx = 2f * unconstrainedRadiusXpx + 2f * activeOverflowPx + with(density) { 40.dp.toPx() }

        // Estimate unconstrained height
        val unconstrainedRadiusYpx = 1.05f * unconstrainedRadiusXpx
        val unconstrainedTopPaddingPx = with(density) { 32.dp.toPx() }
        val unconstrainedLoopCenterY = unconstrainedTopPaddingPx + unconstrainedRadiusYpx
        val unconstrainedMedalCenterY = unconstrainedLoopCenterY + unconstrainedRadiusYpx + with(density) { 6.dp.toPx() }
        val unconstrainedMedalBottomY = unconstrainedMedalCenterY + with(density) { (baseMedalHeightDp / 2f).dp.toPx() }

        val unconstrainedDecade1OfY = unconstrainedMedalBottomY + with(density) { (baseStemChain + baseLargeRadiusDp).dp.toPx() }
        val unconstrainedIntroHm3Y = unconstrainedDecade1OfY + with(density) { (baseLargeRadiusDp + baseStemChain + baseSmallRadiusDp).dp.toPx() }
        val unconstrainedIntroHm2Y = unconstrainedIntroHm3Y + with(density) { baseSmallSmallDist.dp.toPx() }
        val unconstrainedIntroHm1Y = unconstrainedIntroHm2Y + with(density) { baseSmallSmallDist.dp.toPx() }
        val unconstrainedIntroOfY = unconstrainedIntroHm1Y + with(density) { (baseSmallRadiusDp + baseStemChain + baseLargeRadiusDp).dp.toPx() }
        val unconstrainedCrucifixTopY = unconstrainedIntroOfY + with(density) { (baseLargeRadiusDp + baseCrucifixChain).dp.toPx() }
        val unconstrainedCrucifixBottomY = unconstrainedCrucifixTopY + with(density) { baseCrucifixHeightDp.dp.toPx() }
        val unconstrainedNeededHeightPx = unconstrainedCrucifixBottomY + with(density) { 20.dp.toPx() }

        val fitWidth = if (widthPx > 0f && neededWidthPx > widthPx) widthPx / neededWidthPx else 1.0f

        val fitHeight = if (heightPx > 0f) {
            val targetMaxHeightPx = heightPx * 0.56f
            if (unconstrainedNeededHeightPx > targetMaxHeightPx) targetMaxHeightPx / unconstrainedNeededHeightPx else 1.0f
        } else {
            1.0f
        }

        val fit = minOf(1.0f, fitWidth, fitHeight)

        // Apply fit factor uniformly to all dimensions
        val smallRadius = with(density) { (baseSmallRadiusDp * fit).dp.toPx() }
        val largeRadius = with(density) { (baseLargeRadiusDp * fit).dp.toPx() }
        val D = 2f * smallRadius

        val beadTouchGap = 0.04f * D
        val chainOurFather = 1.4f * D
        val chainMedal = 1.4f * D
        val stemChain = 1.4f * D
        val crucifixChain = 2.2f * D

        val medalWidth = with(density) { (baseMedalWidthDp * fit).dp.toPx() }
        val medalHeight = with(density) { (baseMedalHeightDp * fit).dp.toPx() }
        val crucifixHeight = with(density) { (baseCrucifixHeightDp * fit).dp.toPx() }

        val smallSmallDist = 2f * smallRadius + beadTouchGap
        val smallLargeDist = smallRadius + largeRadius + chainOurFather
        val medalLoopBeadDist = (medalHeight / 2f) + smallRadius + chainMedal

        // Loop dimensions derived from arc
        val totalArcDp = unscaledTotalArcDp * fit
        val totalArcPx = with(density) { totalArcDp.dp.toPx() }
        val radiusX = totalArcPx / uArcPx
        val radiusY = 1.05f * radiusX

        // Top-down vertical layout: topPadding >= 20dp margin + smallRadius
        val topPadding = with(density) { 20.0f.dp.toPx() } + smallRadius + with(density) { (4.0f * fit).dp.toPx() }
        val loopCenterY = topPadding + radiusY
        val medalCenterY = loopCenterY + radiusY + with(density) { (6.0f * fit).dp.toPx() }
        val medalCenter = Offset(cx, medalCenterY)
        val medalBottomY = medalCenterY + medalHeight / 2f

        // Stem positions going DOWN from medal
        val decade1OfY = medalBottomY + stemChain + largeRadius
        val introHm3Y = decade1OfY + largeRadius + stemChain + smallRadius
        val introHm2Y = introHm3Y + smallSmallDist
        val introHm1Y = introHm2Y + smallSmallDist
        val introOfY = introHm1Y + smallRadius + stemChain + largeRadius
        val crucifixTopY = introOfY + largeRadius + crucifixChain
        val crucifixCenterY = crucifixTopY + crucifixHeight / 2f
        val crucifixCenter = Offset(cx, crucifixCenterY)
        val crucifixBottomY = crucifixCenterY + crucifixHeight / 2f

        val bottomPadding = with(density) { 20.0f.dp.toPx() }
        val requiredHeightPx = crucifixBottomY + bottomPadding

        val spots = mutableMapOf<BeadId, BeadSpot>()
        spots[BeadId.CRUCIFIX] = BeadSpot(BeadId.CRUCIFIX, crucifixCenter, crucifixHeight / 2f, isLarge = false, isCrucifix = true)
        spots[BeadId.INTRO_OUR_FATHER] = BeadSpot(BeadId.INTRO_OUR_FATHER, Offset(cx, introOfY), largeRadius, isLarge = true)
        spots[BeadId.INTRO_HAIL_MARY_1] = BeadSpot(BeadId.INTRO_HAIL_MARY_1, Offset(cx, introHm1Y), smallRadius, isLarge = false)
        spots[BeadId.INTRO_HAIL_MARY_2] = BeadSpot(BeadId.INTRO_HAIL_MARY_2, Offset(cx, introHm2Y), smallRadius, isLarge = false)
        spots[BeadId.INTRO_HAIL_MARY_3] = BeadSpot(BeadId.INTRO_HAIL_MARY_3, Offset(cx, introHm3Y), smallRadius, isLarge = false)
        spots[BeadId.decadeLargeBead(1)] = BeadSpot(BeadId.decadeLargeBead(1), Offset(cx, decade1OfY), largeRadius, isLarge = true)
        spots[BeadId.MEDAL] = BeadSpot(BeadId.MEDAL, medalCenter, medalHeight / 2f, isLarge = false, isMedal = true)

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
