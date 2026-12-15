package com.rooted.app.feature.faith.rosary

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.core.design.rememberReducedMotion

@Composable
fun RosaryCanvas(
    currentStep: PrayerStep,
    completedBeadIds: Set<BeadId>,
    modifier: Modifier = Modifier,
    reducedMotion: Boolean = rememberReducedMotion()
) {
    val activeBeadId = currentStep.beadId

    val activeScale by animateFloatAsState(
        targetValue = 1.35f,
        animationSpec = if (reducedMotion) snap() else spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "rosary_bead_scale"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "rosary_halo_pulse")
    val haloAlpha by if (reducedMotion) {
        rememberUpdatedState(0.45f)
    } else {
        infiniteTransition.animateFloat(
            initialValue = 0.25f,
            targetValue = 0.70f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1400, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "rosary_halo_alpha"
        )
    }

    val canvasHeight = 360.dp
    val density = LocalDensity.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(canvasHeight)
            .semantics {
                contentDescription = readableBeadDescription(activeBeadId)
            }
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(canvasHeight)) {
            val layoutResult = RosaryLayout.calculateLayout(size.width, size.height, density)

            // Thread color: #29453A at alpha 0.55
            val threadColor = Color(0xFF29453A).copy(alpha = 0.55f)
            val threadStrokeWidth = 1.6.dp.toPx()

            // 1. Stem thread: straight line from medal to crucifix
            val medalSpot = layoutResult.spots[BeadId.MEDAL]
            val crucifixSpot = layoutResult.spots[BeadId.CRUCIFIX]

            if (medalSpot != null && crucifixSpot != null) {
                drawLine(
                    color = threadColor,
                    start = medalSpot.center,
                    end = crucifixSpot.center,
                    strokeWidth = threadStrokeWidth,
                    cap = StrokeCap.Round
                )
            }

            // 2. Main loop thread: smooth curve through medal and loop beads
            val loopCenters = layoutResult.loopOrder.mapNotNull { layoutResult.spots[it]?.center }
            if (medalSpot != null && loopCenters.isNotEmpty()) {
                val points = listOf(medalSpot.center) + loopCenters + listOf(medalSpot.center)
                val loopPath = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    for (i in 0 until points.size - 1) {
                        val p0 = points[i]
                        val p1 = points[i + 1]
                        val midX = (p0.x + p1.x) / 2f
                        val midY = (p0.y + p1.y) / 2f
                        quadraticTo(p0.x, p0.y, midX, midY)
                    }
                    lineTo(points.last().x, points.last().y)
                }
                drawPath(
                    path = loopPath,
                    color = threadColor,
                    style = Stroke(width = threadStrokeWidth, cap = StrokeCap.Round)
                )
            }

            // 3. Draw Hardware & Beads
            layoutResult.spots.values.forEach { spot ->
                val isActive = spot.beadId.key == activeBeadId.key
                val isCompleted = completedBeadIds.contains(spot.beadId)
                val radius = if (isActive) spot.radius * activeScale else spot.radius

                when {
                    spot.isCrucifix -> drawCrucifix(
                        center = spot.center,
                        isActive = isActive,
                        haloAlpha = haloAlpha
                    )

                    spot.isMedal -> drawMedal(
                        center = spot.center,
                        isActive = isActive,
                        haloAlpha = haloAlpha
                    )

                    else -> drawPearlBead(
                        spot = spot,
                        radius = radius,
                        isActive = isActive,
                        isCompleted = isCompleted,
                        haloAlpha = haloAlpha
                    )
                }
            }
        }

        // Inside-The-Loop Content
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 45.dp, start = 32.dp, end = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val mystery = currentStep.mystery
            val line1 = mystery?.title ?: currentStep.title
            val line2 = when {
                currentStep.repetitionTotal > 0 -> "${currentStep.title} · ${currentStep.repetitionIndex} of ${currentStep.repetitionTotal}"
                mystery != null -> currentStep.title
                else -> null
            }

            Text(
                text = line1,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )

            if (!line2.isNullOrBlank()) {
                Text(
                    text = line2,
                    style = RootedTheme.type.scriptureReference,
                    color = RootedTheme.colors.accentText,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

fun readableBeadDescription(beadId: BeadId): String {
    return when (beadId.type) {
        BeadType.CRUCIFIX -> "Crucifix"
        BeadType.MEDAL -> "Central Medal"
        BeadType.LARGE_BEAD -> if (beadId.decadeIndex == 0) "Introductory Our Father Bead" else "Decade ${beadId.decadeIndex}, Our Father Bead"
        BeadType.SMALL_BEAD -> if (beadId.decadeIndex == 0) "Introductory Hail Mary ${beadId.beadIndex} of 3" else "Decade ${beadId.decadeIndex}, Hail Mary ${beadId.beadIndex} of 10"
    }
}

private fun DrawScope.drawPearlBead(
    spot: BeadSpot,
    radius: Float,
    isActive: Boolean,
    isCompleted: Boolean,
    haloAlpha: Float
) {
    val center = spot.center
    val goldColor = Color(0xFFD7B982)

    // Active outer halo
    if (isActive) {
        drawCircle(
            color = goldColor.copy(alpha = haloAlpha),
            radius = radius + 5.5.dp.toPx(),
            center = center,
            style = Stroke(width = 2.5.dp.toPx())
        )
    }

    // Soft shadow
    drawCircle(
        color = Color.Black.copy(alpha = 0.12f),
        radius = radius,
        center = Offset(center.x, center.y + 1.5.dp.toPx())
    )

    // Pearl Radial Gradient Fill
    val gradientCenter = Offset(center.x - radius * 0.30f, center.y - radius * 0.40f)
    val pearlGradient = if (isCompleted) {
        Brush.radialGradient(
            colors = listOf(
                Color(0xFFDCE8DF),
                Color(0xFFA1BEAA),
                Color(0xFF6D9879)
            ),
            center = gradientCenter,
            radius = radius * 1.35f
        )
    } else {
        Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFFFFF),
                Color(0xFFE8E5DC),
                Color(0xFFCFC9B8)
            ),
            center = gradientCenter,
            radius = radius * 1.35f
        )
    }

    drawCircle(
        brush = pearlGradient,
        radius = radius,
        center = center
    )

    // Subtle edge stroke (no hard outline, 0.8dp)
    val strokeColor = when {
        isActive -> goldColor
        isCompleted -> Color(0xFF6D9879)
        else -> Color(0xFFCFC9B8)
    }

    drawCircle(
        color = strokeColor,
        radius = radius,
        center = center,
        style = Stroke(width = if (isActive) 2.5.dp.toPx() else 0.8.dp.toPx())
    )

    // Top-left white highlight
    drawCircle(
        color = Color.White.copy(alpha = 0.85f),
        radius = radius * 0.22f,
        center = Offset(center.x - radius * 0.35f, center.y - radius * 0.35f)
    )

    // Gold band around middle of large beads
    if (spot.isLarge) {
        drawLine(
            color = goldColor,
            start = Offset(center.x - radius * 0.95f, center.y),
            end = Offset(center.x + radius * 0.95f, center.y),
            strokeWidth = 1.2.dp.toPx()
        )
    }
}

private fun DrawScope.drawCrucifix(
    center: Offset,
    isActive: Boolean,
    haloAlpha: Float
) {
    val goldColor = Color(0xFFD7B982)

    if (isActive) {
        drawCircle(
            color = goldColor.copy(alpha = haloAlpha),
            radius = 38.dp.toPx(),
            center = center,
            style = Stroke(width = 2.5.dp.toPx())
        )
    }

    val armV = 33.dp.toPx() // 66dp vertical height (1.5x of 44dp)
    val armH = 22.5f.dp.toPx() // 45dp horizontal width (1.5x of 30dp)
    val crossY = center.y - armV * 0.3f

    val goldGradient = Brush.linearGradient(
        colors = listOf(Color(0xFFE9D5A6), Color(0xFFB8975A)),
        start = Offset(center.x, center.y - armV),
        end = Offset(center.x, center.y + armV)
    )

    val vWidthHalf = 3.5f.dp.toPx() // 7dp vertical beam width
    val vFlareHalf = 5.5f.dp.toPx() // 11dp flared end width
    val hHeightHalf = 3.0f.dp.toPx() // 6dp horizontal beam height
    val hFlareHalf = 5.0f.dp.toPx() // 10dp flared end height
    val flareDepth = 6.0f.dp.toPx()

    // Vertical Beam Path with flared top & bottom
    val verticalBeamPath = Path().apply {
        moveTo(center.x - vFlareHalf, center.y - armV)
        lineTo(center.x + vFlareHalf, center.y - armV)
        lineTo(center.x + vWidthHalf, center.y - armV + flareDepth)
        lineTo(center.x + vWidthHalf, center.y + armV - flareDepth)
        lineTo(center.x + vFlareHalf, center.y + armV)
        lineTo(center.x - vFlareHalf, center.y + armV)
        lineTo(center.x - vWidthHalf, center.y + armV - flareDepth)
        lineTo(center.x - vWidthHalf, center.y - armV + flareDepth)
        close()
    }

    // Horizontal Beam Path with flared left & right
    val horizontalBeamPath = Path().apply {
        moveTo(center.x - armH, crossY - hFlareHalf)
        lineTo(center.x - armH + flareDepth, crossY - hHeightHalf)
        lineTo(center.x + armH - flareDepth, crossY - hHeightHalf)
        lineTo(center.x + armH, crossY - hFlareHalf)
        lineTo(center.x + armH, crossY + hFlareHalf)
        lineTo(center.x + armH - flareDepth, crossY + hHeightHalf)
        lineTo(center.x - armH + flareDepth, crossY + hHeightHalf)
        lineTo(center.x - armH, crossY + hFlareHalf)
        close()
    }

    drawPath(path = verticalBeamPath, brush = goldGradient)
    drawPath(path = horizontalBeamPath, brush = goldGradient)

    // Subtle outline for depth
    drawPath(path = verticalBeamPath, color = Color(0xFF8A6E3B), style = Stroke(width = 1.0.dp.toPx()))
    drawPath(path = horizontalBeamPath, color = Color(0xFF8A6E3B), style = Stroke(width = 1.0.dp.toPx()))
}

private fun DrawScope.drawMedal(
    center: Offset,
    isActive: Boolean,
    haloAlpha: Float
) {
    val goldColor = Color(0xFFD7B982)

    if (isActive) {
        drawCircle(
            color = goldColor.copy(alpha = haloAlpha),
            radius = 24.dp.toPx(),
            center = center,
            style = Stroke(width = 2.5.dp.toPx())
        )
    }

    val medalWidth = 26.dp.toPx()
    val medalHeight = 34.dp.toPx()

    val goldGradient = Brush.linearGradient(
        colors = listOf(Color(0xFFE9D5A6), Color(0xFFB8975A)),
        start = Offset(center.x, center.y - medalHeight / 2f),
        end = Offset(center.x, center.y + medalHeight / 2f)
    )

    // Oval Medal Shield
    drawOval(
        brush = goldGradient,
        topLeft = Offset(center.x - medalWidth / 2f, center.y - medalHeight / 2f),
        size = Size(medalWidth, medalHeight)
    )

    drawOval(
        color = Color(0xFF8A6E3B),
        topLeft = Offset(center.x - medalWidth / 2f, center.y - medalHeight / 2f),
        size = Size(medalWidth, medalHeight),
        style = Stroke(width = 1.5.dp.toPx())
    )

    // Small embossed cross inside in #8A6E3B
    val crossColor = Color(0xFF8A6E3B)
    val crossY = center.y - 1.dp.toPx()
    drawLine(
        color = crossColor,
        start = Offset(center.x, center.y - 9.dp.toPx()),
        end = Offset(center.x, center.y + 9.dp.toPx()),
        strokeWidth = 2.2.dp.toPx()
    )
    drawLine(
        color = crossColor,
        start = Offset(center.x - 6.dp.toPx(), crossY),
        end = Offset(center.x + 6.dp.toPx(), crossY),
        strokeWidth = 2.2.dp.toPx()
    )
}

@Preview(showBackground = true, name = "Canvas Step 1 Light")
@Composable
fun RosaryCanvasStep1LightPreview() {
    val steps = RosarySequenceBuilder.buildSequence(RosaryMysteries.JOYFUL, true)
    RootedTheme(darkTheme = false) {
        RosaryCanvas(
            currentStep = steps[0], // Step 1: Sign of the Cross
            completedBeadIds = emptySet()
        )
    }
}

@Preview(showBackground = true, name = "Canvas Step 1 Dark")
@Composable
fun RosaryCanvasStep1DarkPreview() {
    val steps = RosarySequenceBuilder.buildSequence(RosaryMysteries.JOYFUL, true)
    RootedTheme(darkTheme = true) {
        RosaryCanvas(
            currentStep = steps[0], // Step 1: Sign of the Cross
            completedBeadIds = emptySet()
        )
    }
}

@Preview(showBackground = true, name = "Canvas Step 25 Light")
@Composable
fun RosaryCanvasStep25LightPreview() {
    val steps = RosarySequenceBuilder.buildSequence(RosaryMysteries.JOYFUL, true)
    val completed = steps.take(24).map { it.beadId }.toSet()
    RootedTheme(darkTheme = false) {
        RosaryCanvas(
            currentStep = steps[24], // Step 25
            completedBeadIds = completed
        )
    }
}

@Preview(showBackground = true, name = "Canvas Step 25 Dark")
@Composable
fun RosaryCanvasStep25DarkPreview() {
    val steps = RosarySequenceBuilder.buildSequence(RosaryMysteries.JOYFUL, true)
    val completed = steps.take(24).map { it.beadId }.toSet()
    RootedTheme(darkTheme = true) {
        RosaryCanvas(
            currentStep = steps[24], // Step 25
            completedBeadIds = completed
        )
    }
}
