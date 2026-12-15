package com.rooted.app.feature.faith.rosary

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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

    val canvasHeight = 420.dp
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

            // 1. Stem strand (crucifix to medal)
            val stemPath = Path().apply {
                val stemSpotOffsets = layoutResult.stemOrder.mapNotNull { layoutResult.spots[it]?.center }
                if (stemSpotOffsets.isNotEmpty()) {
                    moveTo(stemSpotOffsets.first().x, stemSpotOffsets.first().y)
                    for (i in 1 until stemSpotOffsets.size) {
                        lineTo(stemSpotOffsets[i].x, stemSpotOffsets[i].y)
                    }
                }
            }
            drawPath(
                path = stemPath,
                color = strandColor,
                style = Stroke(width = 2.2f.dp.toPx(), cap = StrokeCap.Round)
            )

            // 2. Main loop strand
            val medalSpot = layoutResult.spots[BeadId.MEDAL]
            val loopPath = Path().apply {
                if (medalSpot != null) {
                    moveTo(medalSpot.center.x, medalSpot.center.y)
                    layoutResult.loopOrder.forEach { beadId ->
                        layoutResult.spots[beadId]?.let { spot ->
                            lineTo(spot.center.x, spot.center.y)
                        }
                    }
                    lineTo(medalSpot.center.x, medalSpot.center.y)
                }
            }
            drawPath(
                path = loopPath,
                color = strandColor,
                style = Stroke(width = 2.2f.dp.toPx(), cap = StrokeCap.Round)
            )

            // 3. Draw Bead Spots
            layoutResult.spots.values.forEach { spot ->
                val isActive = spot.beadId.key == activeBeadId.key
                val isCompleted = completedBeadIds.contains(spot.beadId)

                val radius = if (isActive) spot.radius * activeScale else spot.radius

                when {
                    spot.isCrucifix -> drawCrucifix(
                        spot.center,
                        isActive,
                        isCompleted,
                        goldAccent,
                        sageCompleted,
                        beadOutlineColor,
                        forestPrimary
                    )

                    spot.isMedal -> drawMedal(
                        spot.center,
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

                        // Active outer halo
                        if (isActive) {
                            drawCircle(
                                color = goldAccent.copy(alpha = 0.6f),
                                radius = radius + 5.5f.dp.toPx(),
                                center = spot.center,
                                style = Stroke(width = 2.5f.dp.toPx())
                            )
                        }

                        // Bead Fill
                        drawCircle(
                            color = fillColor,
                            radius = radius,
                            center = spot.center
                        )

                        // Bead Outline / Border
                        drawCircle(
                            color = strokeColor,
                            radius = radius,
                            center = spot.center,
                            style = Stroke(width = if (isActive) 2.5f.dp.toPx() else 1.8f.dp.toPx())
                        )

                        // Solid gold inner core when active
                        if (isActive) {
                            drawCircle(
                                color = goldAccent,
                                radius = radius * 0.45f,
                                center = spot.center
                            )
                        }
                    }
                }
            }
        }

        // Inside-The-Loop Content (Centered inside the upper loop area)
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 55.dp, start = 32.dp, end = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val mystery = currentStep.mystery
            val mysteryText = if (mystery != null) {
                "Decade ${mystery.number}: ${mystery.title}"
            } else {
                currentStep.subtitle ?: ""
            }

            if (mysteryText.isNotBlank()) {
                Text(
                    text = mysteryText,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
            }

            val countText = when {
                currentStep.repetitionTotal > 0 -> "${currentStep.title} · ${currentStep.repetitionIndex} of ${currentStep.repetitionTotal}"
                else -> currentStep.title
            }

            Text(
                text = countText,
                style = RootedTheme.type.scriptureReference,
                color = RootedTheme.colors.accentText,
                textAlign = TextAlign.Center
            )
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

private fun DrawScope.drawCrucifix(
    center: Offset,
    isActive: Boolean,
    isCompleted: Boolean,
    goldAccent: Color,
    sageCompleted: Color,
    outlineColor: Color,
    primaryColor: Color
) {
    val armV = 22.dp.toPx() // 44dp height
    val armH = 15.dp.toPx() // 30dp width
    val beamWidth = 6.dp.toPx()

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
        radius = 4.dp.toPx(),
        center = Offset(center.x, center.y - armV - 3.dp.toPx()),
        style = Stroke(width = 2.dp.toPx())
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
        color = if (isActive) goldAccent else Color.White.copy(alpha = 0.5f),
        start = Offset(center.x, center.y - armV + 3.dp.toPx()),
        end = Offset(center.x, center.y + armV - 3.dp.toPx()),
        strokeWidth = 1.8f.dp.toPx()
    )

    if (isActive) {
        drawCircle(
            color = goldAccent.copy(alpha = 0.6f),
            radius = 26.dp.toPx(),
            center = center,
            style = Stroke(width = 2.5f.dp.toPx())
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
    val medalWidth = 22.dp.toPx()
    val medalHeight = 28.dp.toPx()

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
        style = Stroke(width = if (isActive) 2.8f.dp.toPx() else 2.0f.dp.toPx())
    )

    // Inner Marian Cross/Monogram etching lines inside medal
    val crossY = center.y - 1.dp.toPx()
    drawLine(
        color = if (isActive) goldAccent else borderColor,
        start = Offset(center.x, center.y - 7.dp.toPx()),
        end = Offset(center.x, center.y + 7.dp.toPx()),
        strokeWidth = 1.8f.dp.toPx()
    )
    drawLine(
        color = if (isActive) goldAccent else borderColor,
        start = Offset(center.x - 5.dp.toPx(), crossY),
        end = Offset(center.x + 5.dp.toPx(), crossY),
        strokeWidth = 1.8f.dp.toPx()
    )

    if (isActive) {
        drawCircle(
            color = goldAccent.copy(alpha = 0.6f),
            radius = 20.dp.toPx(),
            center = center,
            style = Stroke(width = 2.5f.dp.toPx())
        )
    }
}
