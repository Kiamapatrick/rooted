package com.rooted.app.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rooted.app.domain.repository.AcademicRepository
import com.rooted.app.domain.repository.SettingsRepository
import com.rooted.app.domain.util.NextReminder
import com.rooted.app.domain.util.ReminderCalculator
import com.rooted.app.reminders.ReminderScheduler
import java.time.LocalDateTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RemindersUiState(
    val remindersEnabled: Boolean = false,
    val nextReminder: NextReminder? = null,
    val permissionDenied: Boolean = false,
    val testAlarmMessage: String? = null
)

class RemindersViewModel(
    private val settingsRepository: SettingsRepository,
    private val academicRepository: AcademicRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    private val refreshTick = MutableStateFlow(0L)
    private val permissionDenied = MutableStateFlow(false)
    private val testAlarmMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<RemindersUiState> = combine(
        settingsRepository.remindersEnabled,
        flow { emit(runCatching { academicRepository.plan() }.getOrNull()) },
        academicRepository.observeChecks(),
        refreshTick,
        permissionDenied
    ) { enabled, plan, checks, _, denied ->
        val next = plan?.let {
            ReminderCalculator.next(it, checks, LocalDateTime.now())
        }
        RemindersUiState(
            remindersEnabled = enabled,
            nextReminder = next,
            permissionDenied = denied
        )
    }.combine(testAlarmMessage) { state, testMsg ->
        state.copy(testAlarmMessage = testMsg)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RemindersUiState()
    )

    fun setRemindersEnabled(enabled: Boolean) {
        if (enabled) {
            permissionDenied.value = false
        }
        viewModelScope.launch {
            settingsRepository.setRemindersEnabled(enabled)
            reminderScheduler.sync()
        }
    }

    fun onNotificationPermissionDenied() {
        permissionDenied.value = true
        viewModelScope.launch {
            settingsRepository.setRemindersEnabled(false)
            reminderScheduler.sync()
        }
    }

    fun clearPermissionDenied() {
        permissionDenied.value = false
    }

    fun scheduleTestAlarm() {
        val scheduled = reminderScheduler.scheduleTestAlarm()
        testAlarmMessage.value = if (scheduled) {
            "Test alarm set for 1 minute from now."
        } else {
            "Unable to schedule exact alarm. Check system alarm permissions."
        }
    }

    fun refresh() {
        refreshTick.value = System.currentTimeMillis()
    }

    companion object {
        fun provideFactory(
            settingsRepository: SettingsRepository,
            academicRepository: AcademicRepository,
            reminderScheduler: ReminderScheduler
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return RemindersViewModel(
                    settingsRepository,
                    academicRepository,
                    reminderScheduler
                ) as T
            }
        }
    }
}
