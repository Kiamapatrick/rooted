package com.rooted.app.feature.faith.rosary

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.material3.HorizontalDivider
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
        // Single 56dp Header Row: Back arrow, Mystery Name Dropdown, Restart button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .statusBarsPadding()
                .padding(horizontal = RootedSpacing.sm),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_back),
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                Box {
                    Row(
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.small)
                            .clickable { showMysteryMenu = true }
                            .padding(horizontal = RootedSpacing.xs, vertical = RootedSpacing.xs),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = uiState.selectedType.title,
                            style = MaterialTheme.typography.titleMedium,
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

                        HorizontalDivider(modifier = Modifier.padding(vertical = RootedSpacing.xs))

                        DropdownMenuItem(
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Include Fatima Prayer",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.width(RootedSpacing.sm))
                                    Checkbox(
                                        checked = uiState.includeFatima,
                                        onCheckedChange = null,
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = RootedTheme.colors.accent,
                                            uncheckedColor = MaterialTheme.colorScheme.outline
                                        )
                                    )
                                }
                            },
                            onClick = {
                                onToggleFatima(!uiState.includeFatima)
                            }
                        )
                    }
                }
            }

            IconButton(onClick = onRequestRestart) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_restart),
                    contentDescription = "Restart Rosary",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Main Scrollable Body Area
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = RootedSpacing.screenHorizontal)
        ) {
            // Visual Rosary Canvas (450dp height, draped teardrop geometry)
            RosaryCanvas(
                currentStep = currentStep,
                completedBeadIds = uiState.completedBeadIds,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(RootedSpacing.md))

            // Prayer Title directly on background
            Text(
                text = currentStep.title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(RootedSpacing.sm))

            // Prayer Text directly on background (no box)
            Text(
                text = currentStep.text,
                style = RootedTheme.type.prayer,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Scripture Reference & Fruit of Mystery BELOW prayer text
            val mystery = currentStep.mystery
            if (mystery != null) {
                Spacer(modifier = Modifier.height(RootedSpacing.md))
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (mystery.scriptureRef.isNotBlank()) {
                        Text(
                            text = "Scripture: ${mystery.scriptureRef}",
                            style = RootedTheme.type.scriptureReference,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (mystery.fruit.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Fruit of the Mystery: ${mystery.fruit}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = RootedTheme.colors.accentText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(RootedSpacing.xl))
        }

        // Pinned Bottom Navigation Bar (~72dp height plus bottom insets)
        Hairline()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 72.dp)
                .background(MaterialTheme.colorScheme.background)
                .navigationBarsPadding()
                .padding(horizontal = RootedSpacing.screenHorizontal),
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
fun RosaryScreenStep1Preview() {
    val sampleSet = RosaryMysteries.JOYFUL
    val steps = RosarySequenceBuilder.buildSequence(sampleSet, true)
    val state = RosaryUiState(
        selectedType = MysteryType.JOYFUL,
        mysterySet = sampleSet,
        includeFatima = true,
        steps = steps,
        currentStepIndex = 0 // Step 1: Sign of the Cross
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
fun RosaryScreenStep2Preview() {
    val sampleSet = RosaryMysteries.JOYFUL
    val steps = RosarySequenceBuilder.buildSequence(sampleSet, true)
    val state = RosaryUiState(
        selectedType = MysteryType.JOYFUL,
        mysterySet = sampleSet,
        includeFatima = true,
        steps = steps,
        currentStepIndex = 1 // Step 2: Apostles' Creed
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
fun RosaryScreenStep12Preview() {
    val sampleSet = RosaryMysteries.JOYFUL
    val steps = RosarySequenceBuilder.buildSequence(sampleSet, true)
    val state = RosaryUiState(
        selectedType = MysteryType.JOYFUL,
        mysterySet = sampleSet,
        includeFatima = true,
        steps = steps,
        currentStepIndex = 11 // Step 12: Decade 1, Hail Mary 4 of 10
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
        currentStepIndex = 11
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
