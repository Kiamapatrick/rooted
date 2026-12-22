package com.rooted.app.feature.settings

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rooted.app.core.design.Hairline
import com.rooted.app.core.design.RootedSpacing
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.core.design.ScreenHeader
import com.rooted.app.domain.model.PlanItem
import com.rooted.app.domain.util.NextReminder
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun RemindersScreen(
    viewModel: RemindersViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.setRemindersEnabled(true)
        } else {
            viewModel.onNotificationPermissionDenied()
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refresh()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
                ) {
                    viewModel.clearPermissionDenied()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    RemindersScreenContent(
        uiState = uiState,
        modifier = modifier,
        onToggleReminders = { checked ->
            if (!checked) {
                viewModel.setRemindersEnabled(false)
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                viewModel.setRemindersEnabled(true)
            }
        },
        onOpenNotificationSettings = { openNotificationSettings(context) },
        onTestAlarmClick = { viewModel.scheduleTestAlarm() },
        onOpenBatterySettings = { openBatteryOptimizationSettings(context) }
    )
}

@Composable
fun RemindersScreenContent(
    uiState: RemindersUiState,
    modifier: Modifier = Modifier,
    onToggleReminders: (Boolean) -> Unit = {},
    onOpenNotificationSettings: () -> Unit = {},
    onTestAlarmClick: () -> Unit = {},
    onOpenBatterySettings: () -> Unit = {}
) {
    val dateFormatter = remember {
        DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.getDefault())
    }
    val timeFormatter = remember {
        DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = RootedSpacing.screenHorizontal)
    ) {
        ScreenHeader(
            overline = "SETTINGS",
            title = "Reminders"
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .padding(vertical = RootedSpacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = RootedSpacing.md)
            ) {
                Text(
                    text = "Study alarms and reminders",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Full alarms for core blocks and evening tests; quiet alerts for reviews",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = uiState.remindersEnabled,
                onCheckedChange = onToggleReminders,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                    uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        }

        if (uiState.permissionDenied) {
            Spacer(modifier = Modifier.height(RootedSpacing.sm))
            Text(
                text = "Notifications are blocked. Enable them in system settings to use study reminders.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(RootedSpacing.sm))
            OutlinedButton(
                onClick = onOpenNotificationSettings,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Text(
                    text = "Open notification settings",
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Spacer(modifier = Modifier.height(RootedSpacing.md))
        }

        Hairline()
        Spacer(modifier = Modifier.height(RootedSpacing.lg))

        Text(
            text = "NEXT REMINDER",
            style = RootedTheme.type.label,
            color = RootedTheme.colors.accentText
        )
        Spacer(modifier = Modifier.height(RootedSpacing.sm))

        val next = uiState.nextReminder
        if (next != null) {
            val dateText = next.date.format(dateFormatter)
            val timeText = next.item.start.format(timeFormatter)
            Text(
                text = "$dateText · $timeText",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(RootedSpacing.xs))
            Text(
                text = next.item.title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Text(
                text = "No upcoming reminders in the current plan.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(RootedSpacing.lg))
        Hairline()
        Spacer(modifier = Modifier.height(RootedSpacing.lg))

        Button(
            onClick = onTestAlarmClick,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
        ) {
            Text(
                text = "Test alarm in 1 minute",
                style = MaterialTheme.typography.labelLarge
            )
        }

        uiState.testAlarmMessage?.let { message ->
            Spacer(modifier = Modifier.height(RootedSpacing.sm))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = RootedTheme.colors.accentText
            )
        }

        Spacer(modifier = Modifier.height(RootedSpacing.md))

        OutlinedButton(
            onClick = onOpenBatterySettings,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
        ) {
            Text(
                text = "Battery optimisation settings",
                style = MaterialTheme.typography.labelLarge
            )
        }

        Spacer(modifier = Modifier.height(RootedSpacing.xl))
    }
}

private fun openNotificationSettings(context: Context) {
    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        }
    } else {
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
        }
    }.apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK
    }
    runCatching { context.startActivity(intent) }
}

private fun openBatteryOptimizationSettings(context: Context) {
    val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK
    }
    runCatching { context.startActivity(intent) }
}

@Preview(name = "Light Preview", showBackground = true)
@Composable
private fun RemindersScreenPreviewLight() {
    RootedTheme(darkTheme = false) {
        RemindersScreenContent(
            uiState = RemindersUiState(
                remindersEnabled = true,
                nextReminder = NextReminder(
                    date = LocalDate.of(2026, 12, 23),
                    item = PlanItem(
                        id = "2026-12-23:b1",
                        kind = "study",
                        start = LocalTime.of(5, 30),
                        end = LocalTime.of(7, 30),
                        title = "DAA: M2: Divide and conquer",
                        alarm = "full",
                        required = true,
                        initialDone = false
                    ),
                    triggerAt = LocalDateTime.of(2026, 12, 23, 5, 30)
                )
            )
        )
    }
}

@Preview(name = "Dark Preview", showBackground = true)
@Composable
private fun RemindersScreenPreviewDark() {
    RootedTheme(darkTheme = true) {
        RemindersScreenContent(
            uiState = RemindersUiState(
                remindersEnabled = false,
                permissionDenied = true,
                nextReminder = null
            )
        )
    }
}
