package com.porto.habittracker.reminder

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.porto.habittracker.MainActivity
import com.porto.habittracker.domain.model.Habit
import com.porto.habittracker.domain.model.HabitType

object NotificationHelper {

    const val CHANNEL_ID = "habit_reminder_channel"
    const val CHANNEL_NAME = "Habit Reminders"
    const val ACTION_QUICK_COMPLETE = "com.porto.habittracker.ACTION_QUICK_COMPLETE"
    const val ACTION_TRIGGER_REMINDER = "com.porto.habittracker.ACTION_TRIGGER_REMINDER"
    const val EXTRA_HABIT_ID = "extra_habit_id"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Daily notifications to remind you to complete your scheduled habits."
                enableLights(true)
                enableVibration(true)
            }
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showReminderNotification(context: Context, habit: Habit) {
        createNotificationChannel(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                return
            }
        }

        // 1. Content Intent (Open App)
        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            habit.id.toInt(),
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 2. Quick Action Intent (Mark Complete / +1)
        val quickActionIntent = Intent(context, HabitReminderReceiver::class.java).apply {
            action = ACTION_QUICK_COMPLETE
            putExtra(EXTRA_HABIT_ID, habit.id)
        }
        val quickActionPendingIntent = PendingIntent.getBroadcast(
            context,
            habit.id.toInt() + 100_000,
            quickActionIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val actionTitle = if (habit.type == HabitType.CHECKLIST) {
            "Tandai Selesai"
        } else {
            "+1 ${habit.unit.ifEmpty { "Progress" }}"
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(habit.title)
            .setContentText(if (habit.subtitle.isNotEmpty()) habit.subtitle else "Waktunya menyelesaikan target kebiasaanmu hari ini!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .addAction(android.R.drawable.ic_menu_add, actionTitle, quickActionPendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(habit.id.toInt(), notification)
        } catch (e: SecurityException) {
            // Permission revoked
        }
    }

    fun dismissNotification(context: Context, habitId: Long) {
        try {
            NotificationManagerCompat.from(context).cancel(habitId.toInt())
        } catch (e: Exception) {
            // Ignore
        }
    }
}
