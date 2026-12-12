package com.rooted.app.feature.nutrition

import com.rooted.app.domain.model.MealSlot
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rooted.app.core.design.ContentRow
import com.rooted.app.core.design.Hairline
import com.rooted.app.core.design.LiterataFontFamily
import com.rooted.app.core.design.RootedMotion
import com.rooted.app.core.design.RootedSpacing
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.core.design.ScreenHeader
import com.rooted.app.core.design.rememberReducedMotion
import com.rooted.app.core.design.rootedEnter

@Composable
fun NutritionScreen(
    viewModel: NutritionViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refresh()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    var showCustomProteinDialog by remember { mutableStateOf(false) }
    val reducedMotion = rememberReducedMotion()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = RootedSpacing.screenHorizontal)
    ) {
        ScreenHeader(
            overline = "NUTRITION",
            title = "Eat simply.",
            modifier = Modifier.rootedEnter(0, true)
        )

        Box(
            modifier = Modifier
                .width(40.dp)
                .height(2.dp)
                .background(RootedTheme.colors.accent)
        )
        Spacer(modifier = Modifier.height(RootedSpacing.lg))

        // Meals section
        Text(
            text = "MEALS",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.rootedEnter(1, true)
        )
        Spacer(modifier = Modifier.height(RootedSpacing.sm))

        MealRow(
            title = "Breakfast",
            count = uiState.breakfast,
            reducedMotion = reducedMotion,
            onTap = { viewModel.tapMeal(MealSlot.BREAKFAST) },
            onLongPress = { viewModel.longPressMeal(MealSlot.BREAKFAST) }
        )
        MealRow(
            title = "Lunch",
            count = uiState.lunch,
            reducedMotion = reducedMotion,
            onTap = { viewModel.tapMeal(MealSlot.LUNCH) },
            onLongPress = { viewModel.longPressMeal(MealSlot.LUNCH) }
        )
        MealRow(
            title = "Dinner",
            count = uiState.dinner,
            reducedMotion = reducedMotion,
            onTap = { viewModel.tapMeal(MealSlot.DINNER) },
            onLongPress = { viewModel.longPressMeal(MealSlot.DINNER) }
        )
        MealRow(
            title = "Snacks",
            count = uiState.snacks,
            reducedMotion = reducedMotion,
            onTap = { viewModel.tapMeal(MealSlot.SNACKS) },
            onLongPress = { viewModel.longPressMeal(MealSlot.SNACKS) }
        )

        Spacer(modifier = Modifier.height(RootedSpacing.sectionGap))
        Hairline()
        Spacer(modifier = Modifier.height(RootedSpacing.sectionGap))

        // Protein section
        Text(
            text = "PROTEIN",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.rootedEnter(2, true)
        )
        Spacer(modifier = Modifier.height(RootedSpacing.sm))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                AnimatedCountText(
                    count = uiState.proteinGrams,
                    reducedMotion = reducedMotion
                )
                Text(
                    text = " of ${uiState.proteinGoalGrams} g",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (uiState.lastProteinDelta > 0) {
                TextButton(onClick = { viewModel.undoLastProtein() }) {
                    Text(
                        text = "Undo (-${uiState.lastProteinDelta}g)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(RootedSpacing.sm))

        val progressFraction = if (uiState.proteinGoalGrams > 0) {
            (uiState.proteinGrams.toFloat() / uiState.proteinGoalGrams.toFloat()).coerceIn(0f, 1f)
        } else 0f
        val goalReached = uiState.proteinGrams >= uiState.proteinGoalGrams
        val progressBarColor = if (goalReached) RootedTheme.colors.accent else MaterialTheme.colorScheme.tertiary

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.small)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progressFraction)
                    .height(4.dp)
                    .background(progressBarColor, shape = MaterialTheme.shapes.small)
            )
        }

        Spacer(modifier = Modifier.height(RootedSpacing.md))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(RootedSpacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProteinQuickButton(text = "+10", onClick = { viewModel.addProtein(10) })
            ProteinQuickButton(text = "+20", onClick = { viewModel.addProtein(20) })
            ProteinQuickButton(text = "+30", onClick = { viewModel.addProtein(30) })
            ProteinQuickButton(text = "Custom", onClick = { showCustomProteinDialog = true })
        }

        Spacer(modifier = Modifier.height(RootedSpacing.sectionGap))
        Hairline()
        Spacer(modifier = Modifier.height(RootedSpacing.sectionGap))

        // Water section
        Text(
            text = "WATER",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.rootedEnter(3, true)
        )
        Spacer(modifier = Modifier.height(RootedSpacing.sm))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    onClickLabel = "Add glass of water",
                    onClick = { viewModel.addWater() }
                )
                .padding(vertical = RootedSpacing.sm),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val goalGlasses = uiState.waterGoalGlasses.coerceAtLeast(1)
                    val totalMarkers = maxOf(goalGlasses, uiState.waterGlasses)
                    for (i in 0 until totalMarkers) {
                        val isFilled = i < uiState.waterGlasses
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .background(
                                    color = if (isFilled) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = CircleShape
                                )
                        )
                    }
                }
                Text(
                    text = "${uiState.waterGlasses} of ${uiState.waterGoalGlasses} glasses",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(
                onClick = { viewModel.removeWater() }
            ) {
                Text(
                    text = "Remove",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(RootedSpacing.sectionGap))
        Hairline()
        Spacer(modifier = Modifier.height(RootedSpacing.sectionGap))

        // This week section
        Text(
            text = "THIS WEEK",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.rootedEnter(4, true)
        )
        Spacer(modifier = Modifier.height(RootedSpacing.sm))

        val mealDaysSupporting = if (uiState.weeklyMealDays > 0) {
            "${uiState.weeklyMealDays} of 7 days with meals logged"
        } else {
            "No meals logged yet — tap above to begin"
        }
        ContentRow(
            title = "Meal consistency",
            supporting = mealDaysSupporting
        )

        val proteinAvgSupporting = if (uiState.weeklyProteinAverage > 0) {
            "${uiState.weeklyProteinAverage} g average per day"
        } else {
            "No protein data yet"
        }
        ContentRow(
            title = "Average protein",
            supporting = proteinAvgSupporting
        )

        val waterAvgSupporting = if (uiState.weeklyWaterAverage > 0) {
            "${uiState.weeklyWaterAverage} glasses average per day"
        } else {
            "No water data yet"
        }
        ContentRow(
            title = "Average water",
            supporting = waterAvgSupporting
        )

        Spacer(modifier = Modifier.height(RootedSpacing.xl))
    }

    if (showCustomProteinDialog) {
        CustomProteinDialog(
            onConfirm = { grams -> viewModel.addProtein(grams) },
            onDismiss = { showCustomProteinDialog = false }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MealRow(
    title: String,
    count: Int,
    reducedMotion: Boolean,
    onTap: () -> Unit,
    onLongPress: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale = if (isPressed && !reducedMotion) 0.97f else 1f

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClickLabel = "Log $title (+1)",
                onLongClickLabel = "Decrease $title (-1)",
                onClick = onTap,
                onLongClick = onLongPress
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = RootedSpacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Tap to add, long press to remove",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            AnimatedCountText(
                count = count,
                reducedMotion = reducedMotion
            )
        }
        Hairline()
    }
}

@Composable
fun AnimatedCountText(
    count: Int,
    reducedMotion: Boolean
) {
    AnimatedContent(
        targetState = count,
        transitionSpec = {
            if (reducedMotion) {
                EnterTransition.None togetherWith ExitTransition.None
            } else {
                val slideSpec = tween<IntOffset>(
                    durationMillis = RootedMotion.durationMedium,
                    easing = RootedMotion.standard
                )
                val fadeSpec = tween<Float>(
                    durationMillis = RootedMotion.durationMedium,
                    easing = RootedMotion.standard
                )
                val forward = targetState >= initialState
                val enterOffset: (Int) -> Int = { height -> if (forward) height else -height }
                val exitOffset: (Int) -> Int = { height -> if (forward) -height else height }
                (slideInVertically(animationSpec = slideSpec, initialOffsetY = enterOffset) +
                    fadeIn(animationSpec = fadeSpec))
                    .togetherWith(
                        slideOutVertically(animationSpec = slideSpec, targetOffsetY = exitOffset) +
                            fadeOut(animationSpec = fadeSpec)
                    )
            }
        },
        label = "animated_count_text"
    ) { targetCount ->
        Text(
            text = targetCount.toString(),
            style = androidx.compose.ui.text.TextStyle(
                fontFamily = LiterataFontFamily,
                fontSize = 28.sp,
                lineHeight = 36.sp
            ),
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun ProteinQuickButton(
    text: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(horizontal = RootedSpacing.md, vertical = RootedSpacing.sm),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun CustomProteinDialog(
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.medium,
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        title = { Text("Add protein (grams)") },
        text = {
            Column {
                Spacer(modifier = Modifier.height(RootedSpacing.sm))
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                text.toIntOrNull()?.let { onConfirm(it) }
                onDismiss()
            }) {
                Text("Add", color = MaterialTheme.colorScheme.primary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}
