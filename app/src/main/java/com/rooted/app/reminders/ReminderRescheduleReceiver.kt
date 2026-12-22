package com.rooted.app.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.rooted.app.RootedApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != Intent.ACTION_MY_PACKAGE_REPLACED &&
            action != Intent.ACTION_TIME_CHANGED &&
            action != Intent.ACTION_TIMEZONE_CHANGED
        ) {
            return
        }

        val pendingResult = goAsync()
        val appContext = context.applicationContext
        val container = (appContext as RootedApplication).container

        CoroutineScope(Dispatchers.IO).launch {
            try {
                container.reminderScheduler.sync()
            } finally {
                pendingResult.finish()
            }
        }
    }
}
