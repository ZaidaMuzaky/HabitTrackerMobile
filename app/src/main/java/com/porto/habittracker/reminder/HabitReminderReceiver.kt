package com.porto.habittracker.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.porto.habittracker.HabitTrackerApplication
import com.porto.habittracker.widget.WidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.LocalDate

class HabitReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val habitId = intent.getLongExtra(NotificationHelper.EXTRA_HABIT_ID, -1L)
        if (habitId <= 0L) return

        val app = context.applicationContext as? HabitTrackerApplication ?: return
        val container = app.container

        val pendingResult = goAsync()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        scope.launch {
            try {
                val todayEpochDay = LocalDate.now().toEpochDay()
                when (action) {
                    NotificationHelper.ACTION_TRIGGER_REMINDER -> {
                        val habit = container.habitRepository.getHabitByIdOnce(habitId)
                        if (habit != null && habit.reminderEnabled) {
                            val logToday = container.habitRepository.getLogForHabitOnDayOnce(habitId, todayEpochDay)
                            val isAlreadyCompleted = logToday?.isCompleted == true

                            if (!isAlreadyCompleted) {
                                NotificationHelper.showReminderNotification(context, habit)
                            }
                            // Reschedule for next occurrence
                            HabitAlarmScheduler.scheduleHabitReminder(context, habit)
                        }
                    }

                    NotificationHelper.ACTION_QUICK_COMPLETE -> {
                        container.updateHabitProgressUseCase.incrementOrToggle(
                            habitId = habitId,
                            epochDay = todayEpochDay,
                            onUpdated = { container.notifyHabitsChanged() }
                        )
                        NotificationHelper.dismissNotification(context, habitId)
                        WidgetUpdater.updateAllWidgets(context)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
