package com.rooted.app.reminders

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.rooted.app.MainActivity
import com.rooted.app.R

object ReminderNotifications {
    const val CHANNEL_ALARM = "academics_alarm"
    const val CHANNEL_NORMAL = "academics_normal"

    const val ACTION_STOP_ALARM = "com.rooted.app.action.STOP_ALARM"
    const val EXTRA_NOTIFICATION_ID = "extra_notification_id"

    const val NOTIFICATION_ID_REMINDER = 5101
    const val NOTIFICATION_ID_TEST_ALARM = 5102

    private const val REQUEST_CODE_OPEN_APP = 5201
    private const val REQUEST_CODE_STOP_ALARM = 5202
    private const val ALARM_TIMEOUT_MS = 5 * 60 * 1000L
    private val ALARM_VIBRATION_PATTERN = longArrayOf(0L, 500L, 500L, 500L)

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        val alarmAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val alarmChannel = NotificationChannel(
            CHANNEL_ALARM,
            "Study Alarms",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Alarms for scheduled study blocks and evening tests"
            setSound(alarmSound, alarmAttributes)
            enableVibration(true)
            vibrationPattern = ALARM_VIBRATION_PATTERN
        }

        val normalSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val normalChannel = NotificationChannel(
            CHANNEL_NORMAL,
            "Study Reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Standard reminders for later tests and reviews"
            setSound(normalSound, null)
        }

        manager.createNotificationChannel(alarmChannel)
        manager.createNotificationChannel(normalChannel)
    }

    fun postReminder(
        context: Context,
        notificationId: Int,
        title: String,
        text: String,
        isAlarm: Boolean
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        ensureChannels(context)

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openAppPendingIntent = PendingIntent.getActivity(
            context,
            REQUEST_CODE_OPEN_APP,
            openAppIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val channelId = if (isAlarm) CHANNEL_ALARM else CHANNEL_NORMAL
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_home_outlined)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(openAppPendingIntent)
            .setAutoCancel(true)

        if (isAlarm) {
            val stopIntent = Intent(context, ReminderReceiver::class.java).apply {
                action = ACTION_STOP_ALARM
                putExtra(EXTRA_NOTIFICATION_ID, notificationId)
            }
            val stopPendingIntent = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE_STOP_ALARM + (notificationId % 10),
                stopIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            builder
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setTimeoutAfter(ALARM_TIMEOUT_MS)
                .addAction(0, "Stop", stopPendingIntent)

            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
                val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                @Suppress("DEPRECATION")
                builder.setSound(alarmSound, AudioManager.STREAM_ALARM)
                builder.setVibrate(ALARM_VIBRATION_PATTERN)
            }
        } else {
            builder.setPriority(NotificationCompat.PRIORITY_DEFAULT)
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
                val normalSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                builder.setSound(normalSound)
            }
        }

        val notification = builder.build()
        if (isAlarm) {
            notification.flags = notification.flags or Notification.FLAG_INSISTENT
        }

        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (_: SecurityException) {
            // Permission may have been revoked between check and notify.
        }
    }

    fun cancel(context: Context, notificationId: Int) {
        NotificationManagerCompat.from(context).cancel(notificationId)
    }
}
