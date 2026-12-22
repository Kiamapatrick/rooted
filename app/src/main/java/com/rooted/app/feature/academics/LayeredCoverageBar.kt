package com.rooted.app.feature.academics

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rooted.app.core.design.RootedMotion
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.core.design.rememberReducedMotion
import com.rooted.app.domain.util.ProgressCount

private data class BarSegment(
    val fraction: Float,
    val color: Color
)

@Composable
fun LayeredCoverageBar(
    read: ProgressCount,
    recalled: ProgressCount,
    practised: ProgressCount,
    modifier: Modifier = Modifier,
    height: Dp = 10.dp
) {
    val reducedMotion = rememberReducedMotion()
    val readTarget = read.fraction
    val recalledTarget = recalled.fraction
    val practisedTarget = practised.fraction

    val readFrac by animateFloatAsState(
        targetValue = readTarget,
        animationSpec = tween(
            durationMillis = if (reducedMotion) 0 else RootedMotion.durationMedium,
            easing = RootedMotion.standard
        ),
        label = "coverage_read"
    )
    val recalledFrac by animateFloatAsState(
        targetValue = recalledTarget,
        animationSpec = tween(
            durationMillis = if (reducedMotion) 0 else RootedMotion.durationMedium,
            easing = RootedMotion.standard
        ),
        label = "coverage_recalled"
    )
    val practisedFrac by animateFloatAsState(
        targetValue = practisedTarget,
        animationSpec = tween(
            durationMillis = if (reducedMotion) 0 else RootedMotion.durationMedium,
            easing = RootedMotion.standard
        ),
        label = "coverage_practised"
    )

    val segments = listOf(
        BarSegment(readFrac, RootedTheme.colors.coverageRead),
        BarSegment(recalledFrac, RootedTheme.colors.coverageRecalled),
        BarSegment(practisedFrac, RootedTheme.colors.coveragePractised)
    ).sortedByDescending { it.fraction }

    val description = "Read ${read.percentText}, Recalled ${recalled.percentText}, Practised ${practised.percentText}"
    val shape = RoundedCornerShape(height / 2)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .semantics { contentDescription = description }
    ) {
        segments.forEach { segment ->
            if (segment.fraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(segment.fraction.coerceIn(0f, 1f))
                        .clip(shape)
                        .background(segment.color)
                )
            }
        }
    }
}
