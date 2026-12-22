package com.rooted.app.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.rooted.app.RootedApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return

        if (action == ReminderNotifications.ACTION_STOP_ALARM) {
            val notificationId = intent.getIntExtra(
                ReminderNotifications.EXTRA_NOTIFICATION_ID,
                ReminderNotifications.NOTIFICATION_ID_REMINDER
            )
            ReminderNotifications.cancel(context, notificationId)
            return
        }

        val pendingResult = goAsync()
        val appContext = context.applicationContext
        val container = (appContext as RootedApplication).container

        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (action) {
                    ReminderScheduler.ACTION_FIRE_TEST_ALARM -> {
                        ReminderNotifications.postReminder(
                            context = appContext,
                            notificationId = ReminderNotifications.NOTIFICATION_ID_TEST_ALARM,
                            title = "Test study alarm",
                            text = "This is a test alarm from Rooted.",
                            isAlarm = true
                        )
                    }

                    ReminderScheduler.ACTION_FIRE_REMINDER -> {
                        val itemId = intent.getStringExtra(ReminderScheduler.EXTRA_ITEM_ID)
                        val plan = runCatching { container.academicRepository.plan() }.getOrNull()
                        val checks = container.academicRepository.observeChecks().first()

                        if (itemId != null && plan != null) {
                            val item = plan.days
                                .asSequence()
                                .flatMap { it.items.asSequence() }
                                .firstOrNull { it.id == itemId }

                            val isDone = item?.let { checks[it.id] ?: it.initialDone } ?: true
                            if (item != null && !isDone && item.alarm != "none") {
                                val isAlarm = item.alarm == "full"
                                ReminderNotifications.postReminder(
                                    context = appContext,
                                    notificationId = ReminderNotifications.NOTIFICATION_ID_REMINDER,
                                    title = if (isAlarm) "Study alarm" else "Study reminder",
                                    text = item.title,
                                    isAlarm = isAlarm
                                )
                            }
                        }

                        container.reminderScheduler.sync()
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
