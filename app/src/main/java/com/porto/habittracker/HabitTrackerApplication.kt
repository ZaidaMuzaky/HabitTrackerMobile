package com.porto.habittracker

import android.app.Application
import com.porto.habittracker.di.AppContainer
import com.porto.habittracker.reminder.DailyHabitMaintenanceWorker
import com.porto.habittracker.reminder.HabitAlarmScheduler
import com.porto.habittracker.reminder.NotificationHelper
import com.porto.habittracker.widget.WidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class HabitTrackerApplication : Application() {

    lateinit var container: AppContainer
        private set

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)

        // Initialize Notification Channel
        NotificationHelper.createNotificationChannel(this)

        // Bind reactive widget update callback
        container.onHabitsChangedCallback = {
            WidgetUpdater.requestImmediateUpdate(this)
        }

        // Background initialization
        applicationScope.launch {
            container.database.seedInitialDataIfEmpty()
            val activeHabits = container.habitRepository.getActiveHabitsOnce()
            HabitAlarmScheduler.rescheduleAllActiveReminders(this@HabitTrackerApplication, activeHabits)
            WidgetUpdater.updateAllWidgets(this@HabitTrackerApplication)
        }

        // Schedule periodic maintenance
        DailyHabitMaintenanceWorker.enqueuePeriodicWork(this)
    }
}
