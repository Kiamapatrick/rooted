package com.rooted.app.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.rooted.app.MainActivity
import com.rooted.app.domain.repository.AcademicRepository
import com.rooted.app.domain.repository.SettingsRepository
import com.rooted.app.domain.util.NextReminder
import com.rooted.app.domain.util.ReminderCalculator
import java.time.LocalDateTime
import java.time.ZoneId
import kotlinx.coroutines.flow.first

class ReminderScheduler(
    private val context: Context,
    private val academicRepository: AcademicRepository,
    private val settingsRepository: SettingsRepository
) {
    private val alarmManager: AlarmManager?
        get() = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager

    suspend fun sync() {
        val manager = alarmManager ?: return
        cancelPendingReminder(manager)

        val enabled = settingsRepository.remindersEnabled.first()
        if (!enabled) return

        val next = computeNextReminder() ?: return
        if (!canScheduleExact(manager)) return

        val triggerAtMillis = next.triggerAt
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        val broadcastIntent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_FIRE_REMINDER
            putExtra(EXTRA_ITEM_ID, next.item.id)
            putExtra(EXTRA_ITEM_TITLE, next.item.title)
            putExtra(EXTRA_ITEM_ALARM, next.item.alarm)
        }
        val operation = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_REMINDER,
            broadcastIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        scheduleAlarmClock(manager, triggerAtMillis, operation)
    }

    fun scheduleTestAlarm(): Boolean {
        val manager = alarmManager ?: return false
        if (!canScheduleExact(manager)) return false

        val triggerAtMillis = System.currentTimeMillis() + 60_000L
        val broadcastIntent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_FIRE_TEST_ALARM
            putExtra(EXTRA_ITEM_TITLE, "Test study alarm")
            putExtra(EXTRA_ITEM_ALARM, "full")
        }
        val operation = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_TEST_ALARM,
            broadcastIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return scheduleAlarmClock(manager, triggerAtMillis, operation)
    }

    suspend fun computeNextReminder(now: LocalDateTime = LocalDateTime.now()): NextReminder? {
        val plan = runCatching { academicRepository.plan() }.getOrNull() ?: return null
        val checks = academicRepository.observeChecks().first()
        return ReminderCalculator.next(plan, checks, now)
    }

    private fun cancelPendingReminder(manager: AlarmManager) {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_FIRE_REMINDER
        }
        val pending = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_REMINDER,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        manager.cancel(pending)
    }

    private fun canScheduleExact(manager: AlarmManager): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            manager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    private fun scheduleAlarmClock(
        manager: AlarmManager,
        triggerAtMillis: Long,
        operation: PendingIntent
    ): Boolean {
        val showIntent = PendingIntent.getActivity(
            context,
            REQUEST_CODE_SHOW_APP,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return try {
            val info = AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent)
            manager.setAlarmClock(info, operation)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    companion object {
        const val ACTION_FIRE_REMINDER = "com.rooted.app.action.FIRE_REMINDER"
        const val ACTION_FIRE_TEST_ALARM = "com.rooted.app.action.FIRE_TEST_ALARM"

        const val EXTRA_ITEM_ID = "extra_item_id"
        const val EXTRA_ITEM_TITLE = "extra_item_title"
        const val EXTRA_ITEM_ALARM = "extra_item_alarm"

        private const val REQUEST_CODE_REMINDER = 4101
        private const val REQUEST_CODE_TEST_ALARM = 4102
        private const val REQUEST_CODE_SHOW_APP = 4103
    }
}
