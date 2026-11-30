package com.porto.habittracker.reminder

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.porto.habittracker.HabitTrackerApplication
import com.porto.habittracker.widget.WidgetUpdater
import java.util.concurrent.TimeUnit

class DailyHabitMaintenanceWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? HabitTrackerApplication ?: return Result.failure()
        val container = app.container

        return try {
            val habits = container.habitRepository.getActiveHabitsOnce()
            HabitAlarmScheduler.rescheduleAllActiveReminders(applicationContext, habits)
            WidgetUpdater.updateAllWidgets(applicationContext)
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    companion object {
        private const val WORK_NAME = "daily_habit_maintenance_work"

        fun enqueuePeriodicWork(context: Context) {
            val workRequest = PeriodicWorkRequestBuilder<DailyHabitMaintenanceWorker>(
                repeatInterval = 1,
                repeatIntervalTimeUnit = TimeUnit.HOURS
            ).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )
        }
    }
}
