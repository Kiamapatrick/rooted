package com.rooted.app.feature.faith.rosary

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rooted.app.R
import com.rooted.app.core.design.Hairline
import com.rooted.app.core.design.RootedSpacing
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.core.design.ScreenHeader

@Composable
fun RosaryScreen(
    viewModel: RosaryViewModel,
    modifier: Modifier = Modifier,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    RosaryScreenContent(
        uiState = uiState,
        onBack = onBack,
        onSelectMystery = { viewModel.selectMysteryType(it) },
        onToggleFatima = { viewModel.toggleFatima(it) },
        onNextStep = { viewModel.nextStep() },
        onPreviousStep = { viewModel.previousStep() },
        onRequestRestart = { viewModel.setShowRestartDialog(true) },
        onConfirmRestart = { viewModel.restart() },
        onDismissRestart = { viewModel.setShowRestartDialog(false) },
        modifier = modifier
    )
}

@Composable
fun RosaryScreenContent(
    uiState: RosaryUiState,
    onBack: () -> Unit,
    onSelectMystery: (MysteryType) -> Unit,
    onToggleFatima: (Boolean) -> Unit,
    onNextStep: () -> Unit,
    onPreviousStep: () -> Unit,
    onRequestRestart: () -> Unit,
    onConfirmRestart: () -> Unit,
    onDismissRestart: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showMysteryMenu by remember { mutableStateOf(false) }
    val currentStep = uiState.currentStep
    val isLastStep = uiState.currentStepIndex == uiState.steps.lastIndex
    val scrollState = rememberScrollState()

    // Auto-scroll to top when prayer step changes
    LaunchedEffect(uiState.currentStepIndex) {
        scrollState.animateScrollTo(0)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Main Scrollable Area
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = RootedSpacing.screenHorizontal)
        ) {
            // Screen Header
            ScreenHeader(
                overline = "FAITH · ROSARY",
                title = "Guided Rosary",
                leading = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_arrow_back),
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                trailing = {
                    IconButton(onClick = onRequestRestart) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_restart),
                            contentDescription = "Restart Rosary",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )

            // Options Row (Mystery Picker + Fatima Toggle)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), MaterialTheme.shapes.medium)
                    .padding(horizontal = RootedSpacing.md, vertical = RootedSpacing.xs),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    Row(
                        modifier = Modifier
                            .clickable { showMysteryMenu = true }
                            .padding(vertical = RootedSpacing.xs),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = uiState.selectedType.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(RootedSpacing.xs))
                        Icon(
                            painter = painterResource(id = R.drawable.ic_chevron_right),
                            contentDescription = "Change mystery set",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = showMysteryMenu,
                        onDismissRequest = { showMysteryMenu = false }
                    ) {
                        MysteryType.entries.forEach { type ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(
                                            text = type.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (type == uiState.selectedType) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                        Text(
                                            text = type.daysSuggested,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                },
                                onClick = {
                                    onSelectMystery(type)
                                    showMysteryMenu = false
                                }
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable { onToggleFatima(!uiState.includeFatima) }
                        .padding(vertical = RootedSpacing.xs)
                ) {
                    Checkbox(
                        checked = uiState.includeFatima,
                        onCheckedChange = { onToggleFatima(it) },
                        colors = CheckboxDefaults.colors(
                            checkedColor = RootedTheme.colors.accent,
                            uncheckedColor = MaterialTheme.colorScheme.outline
                        )
                    )
                    Text(
                        text = "Fatima Prayer",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(RootedSpacing.xs))

            Text(
                text = "Suggested for ${uiState.selectedType.daysSuggested}",
                style = RootedTheme.type.scriptureReference,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = RootedSpacing.xs)
            )

            Spacer(modifier = Modifier.height(RootedSpacing.sm))

            // Visual Rosary Canvas (Height 420dp to prevent any bead overlap)
            RosaryCanvas(
                activeBeadId = currentStep.beadId,
                completedBeadIds = uiState.completedBeadIds,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(RootedSpacing.sm))
            Hairline()
            Spacer(modifier = Modifier.height(RootedSpacing.sm))

            // Current Step Header & Eyebrow
            if (!currentStep.subtitle.isNullOrBlank()) {
                Text(
                    text = currentStep.subtitle.uppercase(),
                    style = RootedTheme.type.label,
                    color = RootedTheme.colors.accentText
                )
                Spacer(modifier = Modifier.height(2.dp))
            }

            Text(
                text = currentStep.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            // Decade Mystery Info Box
            val mystery = currentStep.mystery
            if (mystery != null && (currentStep.category == StepCategory.DECADE_ANNOUNCE || currentStep.repetitionIndex == 1)) {
                Spacer(modifier = Modifier.height(RootedSpacing.xs))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = RootedSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(32.dp)
                            .background(RootedTheme.colors.accent)
                    )
                    Spacer(modifier = Modifier.width(RootedSpacing.sm))
                    Column {
                        if (mystery.scriptureRef.isNotBlank()) {
                            Text(
                                text = "Scripture: ${mystery.scriptureRef}",
                                style = RootedTheme.type.scriptureReference,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (mystery.fruit.isNotBlank()) {
                            Text(
                                text = "Fruit: ${mystery.fruit}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = RootedTheme.colors.accentText
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(RootedSpacing.sm))

            // Prayer Text Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), MaterialTheme.shapes.medium)
                    .padding(RootedSpacing.lg)
            ) {
                Text(
                    text = currentStep.text,
                    style = RootedTheme.type.prayer,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(RootedSpacing.lg))
        }

        // Pinned Bottom Navigation Controls
        Hairline()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .navigationBarsPadding()
                .padding(horizontal = RootedSpacing.screenHorizontal, vertical = RootedSpacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                enabled = uiState.currentStepIndex > 0,
                onClick = onPreviousStep,
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = "← Previous",
                    style = RootedTheme.type.button,
                    color = if (uiState.currentStepIndex > 0) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                    }
                )
            }

            Text(
                text = "${uiState.currentStepIndex + 1} of ${uiState.steps.size}",
                style = RootedTheme.type.scriptureReference,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                enabled = true,
                onClick = if (isLastStep) onBack else onNextStep,
                shape = MaterialTheme.shapes.small,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = if (isLastStep) "Done" else "Next →",
                    style = RootedTheme.type.button
                )
            }
        }
    }

    // Restart Confirmation Dialog
    if (uiState.showRestartDialog) {
        AlertDialog(
            onDismissRequest = onDismissRestart,
            shape = MaterialTheme.shapes.medium,
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "Restart Rosary?",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = "Your current prayer progress will be reset to the beginning.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(onClick = onConfirmRestart) {
                    Text("Restart", color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissRestart) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun RosaryScreenLightPreview() {
    val sampleSet = RosaryMysteries.JOYFUL
    val steps = RosarySequenceBuilder.buildSequence(sampleSet, true)
    val state = RosaryUiState(
        selectedType = MysteryType.JOYFUL,
        mysterySet = sampleSet,
        includeFatima = true,
        steps = steps,
        currentStepIndex = 12
    )

    RootedTheme(darkTheme = false) {
        RosaryScreenContent(
            uiState = state,
            onBack = {},
            onSelectMystery = {},
            onToggleFatima = {},
            onNextStep = {},
            onPreviousStep = {},
            onRequestRestart = {},
            onConfirmRestart = {},
            onDismissRestart = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun RosaryScreenDarkPreview() {
    val sampleSet = RosaryMysteries.SORROWFUL
    val steps = RosarySequenceBuilder.buildSequence(sampleSet, true)
    val state = RosaryUiState(
        selectedType = MysteryType.SORROWFUL,
        mysterySet = sampleSet,
        includeFatima = true,
        steps = steps,
        currentStepIndex = 0
    )

    RootedTheme(darkTheme = true) {
        RosaryScreenContent(
            uiState = state,
            onBack = {},
            onSelectMystery = {},
            onToggleFatima = {},
            onNextStep = {},
            onPreviousStep = {},
            onRequestRestart = {},
            onConfirmRestart = {},
            onDismissRestart = {}
        )
    }
}
