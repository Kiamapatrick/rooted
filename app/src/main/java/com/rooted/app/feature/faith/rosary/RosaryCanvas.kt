package com.rooted.app.feature.faith.rosary

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.core.design.rememberReducedMotion
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class BeadNode(
    val beadId: BeadId,
    val center: Offset,
    val isLarge: Boolean,
    val isMedal: Boolean = false,
    val isCrucifix: Boolean = false
)

@Composable
fun RosaryCanvas(
    activeBeadId: BeadId,
    completedBeadIds: Set<BeadId>,
    modifier: Modifier = Modifier,
    reducedMotion: Boolean = rememberReducedMotion()
) {
    val goldAccent = RootedTheme.colors.accent
    val sageCompleted = MaterialTheme.colorScheme.tertiary
    val forestPrimary = MaterialTheme.colorScheme.primary
    val deepGreenBorder = MaterialTheme.colorScheme.secondary
    val upcomingFill = MaterialTheme.colorScheme.surface
    val strandColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f)
    val beadOutlineColor = MaterialTheme.colorScheme.secondary

    val activeScale by animateFloatAsState(
        targetValue = 1.35f,
        animationSpec = if (reducedMotion) snap() else spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "rosary_bead_scale"
    )

    val canvasHeight = 230.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(canvasHeight)
            .semantics {
                contentDescription = "Guided Rosary diagram showing bead positions. Current prayer: ${activeBeadId.key}"
            }
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(canvasHeight)) {
            val width = size.width
            val height = size.height

            // Dimensions & Geometry
            val cx = width / 2f
            val loopCenterY = height * 0.35f
            val radiusX = (width * 0.38f).coerceAtMost(160.dp.toPx())
            val radiusY = (height * 0.27f).coerceAtMost(85.dp.toPx())

            val medalY = loopCenterY + radiusY
            val tailLength = (height - medalY - 20.dp.toPx()).coerceAtLeast(65.dp.toPx())
            val crucifixY = medalY + tailLength

            val nodes = mutableListOf<BeadNode>()

            // 1. Crucifix at bottom of tail
            val crucifixOffset = Offset(cx, crucifixY)
            nodes.add(BeadNode(BeadId.CRUCIFIX, crucifixOffset, isLarge = false, isCrucifix = true))

            // 2. Tail intro beads
            val tailStartY = crucifixY - 18.dp.toPx()
            val tailEndY = medalY + 10.dp.toPx()
            val tailStep = (tailStartY - tailEndY) / 5f

            val introHm3 = Offset(cx, tailStartY - tailStep * 1f)
            val introHm2 = Offset(cx, tailStartY - tailStep * 2f)
            val introHm1 = Offset(cx, tailStartY - tailStep * 3f)
            val introOf = Offset(cx, tailStartY - tailStep * 4f)

            nodes.add(BeadNode(BeadId.INTRO_HAIL_MARY_3, introHm3, isLarge = false))
            nodes.add(BeadNode(BeadId.INTRO_HAIL_MARY_2, introHm2, isLarge = false))
            nodes.add(BeadNode(BeadId.INTRO_HAIL_MARY_1, introHm1, isLarge = false))
            nodes.add(BeadNode(BeadId.INTRO_OUR_FATHER, introOf, isLarge = true))

            // 3. Central Medal
            val medalOffset = Offset(cx, medalY)
            nodes.add(BeadNode(BeadId.MEDAL, medalOffset, isLarge = false, isMedal = true))

            // 4. Main Loop Decades (5 decades around the loop)
            val startAngle = PI / 2.0 + 0.24
            val availableAngle = 2.0 * PI - 0.48
            val totalDecades = 5
            val anglePerDecade = availableAngle / totalDecades

            for (d in 1..5) {
                val decadeStartAngle = startAngle + (d - 1) * anglePerDecade

                // Large Our Father bead
                val ofAngle = decadeStartAngle
                val ofPos = Offset(
                    (cx + radiusX * cos(ofAngle)).toFloat(),
                    (loopCenterY + radiusY * sin(ofAngle)).toFloat()
                )
                nodes.add(BeadNode(BeadId.decadeLargeBead(d), ofPos, isLarge = true))

                // 10 Small Hail Mary beads
                val smallBeadArc = anglePerDecade * 0.82
                val smallStepAngle = smallBeadArc / 10.0
                val smallStartAngle = decadeStartAngle + anglePerDecade * 0.12

                for (h in 1..10) {
                    val hmAngle = smallStartAngle + (h - 1) * smallStepAngle
                    val hmPos = Offset(
                        (cx + radiusX * cos(hmAngle)).toFloat(),
                        (loopCenterY + radiusY * sin(hmAngle)).toFloat()
                    )
                    nodes.add(BeadNode(BeadId.decadeSmallBead(d, h), hmPos, isLarge = false))
                }
            }

            // --- DRAWING ---

            // 1. Draw Tail Connecting Strand
            drawLine(
                color = strandColor,
                start = crucifixOffset,
                end = medalOffset,
                strokeWidth = 2.2f.dp.toPx(),
                cap = StrokeCap.Round
            )

            // 2. Draw Main Loop Connecting Strand
            val loopPath = Path().apply {
                val loopNodes = nodes.filter { !it.isCrucifix && !it.isMedal && it.beadId.decadeIndex > 0 }
                if (loopNodes.isNotEmpty()) {
                    moveTo(medalOffset.x, medalOffset.y)
                    loopNodes.forEach { node ->
                        lineTo(node.center.x, node.center.y)
                    }
                    lineTo(medalOffset.x, medalOffset.y)
                }
            }
            drawPath(
                path = loopPath,
                color = strandColor,
                style = Stroke(width = 2.2f.dp.toPx(), cap = StrokeCap.Round)
            )

            // 3. Draw Beads & Components
            nodes.forEach { node ->
                val isActive = node.beadId.key == activeBeadId.key
                val isCompleted = completedBeadIds.contains(node.beadId)

                val baseRadius = if (node.isLarge) 10.0f.dp.toPx() else 6.5f.dp.toPx()
                val radius = if (isActive) baseRadius * activeScale else baseRadius

                when {
                    node.isCrucifix -> drawCrucifix(
                        node.center,
                        isActive,
                        isCompleted,
                        goldAccent,
                        sageCompleted,
                        beadOutlineColor,
                        forestPrimary
                    )

                    node.isMedal -> drawMedal(
                        node.center,
                        isActive,
                        isCompleted,
                        goldAccent,
                        sageCompleted,
                        beadOutlineColor,
                        forestPrimary
                    )

                    else -> {
                        val fillColor = when {
                            isActive -> forestPrimary
                            isCompleted -> sageCompleted
                            else -> upcomingFill
                        }

                        val strokeColor = when {
                            isActive -> goldAccent
                            isCompleted -> deepGreenBorder
                            else -> beadOutlineColor
                        }

                        // Outer halo focus indicator for active bead
                        if (isActive) {
                            drawCircle(
                                color = goldAccent.copy(alpha = 0.6f),
                                radius = radius + 5.5f.dp.toPx(),
                                center = node.center,
                                style = Stroke(width = 2.5f.dp.toPx())
                            )
                        }

                        // Bead Fill
                        drawCircle(
                            color = fillColor,
                            radius = radius,
                            center = node.center
                        )

                        // Bead Outline / Border
                        drawCircle(
                            color = strokeColor,
                            radius = radius,
                            center = node.center,
                            style = Stroke(width = if (isActive) 2.5f.dp.toPx() else 1.8f.dp.toPx())
                        )

                        // Inner core highlight / dot for active and large beads
                        if (isActive) {
                            drawCircle(
                                color = goldAccent,
                                radius = radius * 0.45f,
                                center = node.center
                            )
                        } else if (node.isLarge) {
                            // Large Our Father bead outer accent ring
                            drawCircle(
                                color = strokeColor.copy(alpha = 0.6f),
                                radius = radius + 2.5f.dp.toPx(),
                                center = node.center,
                                style = Stroke(width = 1.2f.dp.toPx())
                            )
                            drawCircle(
                                color = if (isCompleted) Color.White.copy(alpha = 0.8f) else strokeColor,
                                radius = 2.2f.dp.toPx(),
                                center = node.center
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawCrucifix(
    center: Offset,
    isActive: Boolean,
    isCompleted: Boolean,
    goldAccent: Color,
    sageCompleted: Color,
    outlineColor: Color,
    primaryColor: Color
) {
    val armV = 15.dp.toPx()
    val armH = 10.dp.toPx()
    val beamWidth = 5.dp.toPx()

    val fillColor = when {
        isActive -> primaryColor
        isCompleted -> sageCompleted
        else -> outlineColor
    }

    val strokeColor = when {
        isActive -> goldAccent
        isCompleted -> primaryColor
        else -> outlineColor
    }

    // Top loop ring connecting to strand
    drawCircle(
        color = strokeColor,
        radius = 3.5f.dp.toPx(),
        center = Offset(center.x, center.y - armV - 2.5f.dp.toPx()),
        style = Stroke(width = 1.8f.dp.toPx())
    )

    // Vertical Cross Beam
    drawLine(
        color = fillColor,
        start = Offset(center.x, center.y - armV),
        end = Offset(center.x, center.y + armV),
        strokeWidth = beamWidth,
        cap = StrokeCap.Square
    )

    // Horizontal Cross Beam
    drawLine(
        color = fillColor,
        start = Offset(center.x - armH, center.y - armV * 0.3f),
        end = Offset(center.x + armH, center.y - armV * 0.3f),
        strokeWidth = beamWidth,
        cap = StrokeCap.Square
    )

    // Inner cross accent line
    drawLine(
        color = if (isActive) goldAccent else Color.White.copy(alpha = 0.4f),
        start = Offset(center.x, center.y - armV + 2.dp.toPx()),
        end = Offset(center.x, center.y + armV - 2.dp.toPx()),
        strokeWidth = 1.5f.dp.toPx()
    )

    if (isActive) {
        drawCircle(
            color = goldAccent.copy(alpha = 0.6f),
            radius = 19.dp.toPx(),
            center = center,
            style = Stroke(width = 2.2f.dp.toPx())
        )
    }
}

private fun DrawScope.drawMedal(
    center: Offset,
    isActive: Boolean,
    isCompleted: Boolean,
    goldAccent: Color,
    sageCompleted: Color,
    outlineColor: Color,
    primaryColor: Color
) {
    val medalWidth = 15.dp.toPx()
    val medalHeight = 19.dp.toPx()

    val fillColor = when {
        isActive -> primaryColor
        isCompleted -> sageCompleted
        else -> outlineColor.copy(alpha = 0.35f)
    }

    val borderColor = when {
        isActive -> goldAccent
        isCompleted -> primaryColor
        else -> outlineColor
    }

    // Oval Medal Shield
    drawOval(
        color = fillColor,
        topLeft = Offset(center.x - medalWidth / 2f, center.y - medalHeight / 2f),
        size = Size(medalWidth, medalHeight)
    )

    drawOval(
        color = borderColor,
        topLeft = Offset(center.x - medalWidth / 2f, center.y - medalHeight / 2f),
        size = Size(medalWidth, medalHeight),
        style = Stroke(width = if (isActive) 2.5f.dp.toPx() else 1.8f.dp.toPx())
    )

    // Inner Marian Cross/Monogram etching lines inside medal
    val crossY = center.y - 1.dp.toPx()
    drawLine(
        color = if (isActive) goldAccent else borderColor,
        start = Offset(center.x, center.y - 5.5f.dp.toPx()),
        end = Offset(center.x, center.y + 5.5f.dp.toPx()),
        strokeWidth = 1.5f.dp.toPx()
    )
    drawLine(
        color = if (isActive) goldAccent else borderColor,
        start = Offset(center.x - 4.dp.toPx(), crossY),
        end = Offset(center.x + 4.dp.toPx(), crossY),
        strokeWidth = 1.5f.dp.toPx()
    )

    if (isActive) {
        drawCircle(
            color = goldAccent.copy(alpha = 0.6f),
            radius = 16.dp.toPx(),
            center = center,
            style = Stroke(width = 2.2f.dp.toPx())
        )
    }
}
