package com.porto.habittracker.widget

import android.content.Context
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

object WidgetUpdater {

    suspend fun updateAllWidgets(context: Context) {
        android.util.Log.d("WidgetUpdater", "updateAllWidgets START")
        try {
            SingleHabitWidget().updateAll(context)
            android.util.Log.d("WidgetUpdater", "SingleHabitWidget updateAll DONE")
        } catch (e: Exception) {
            android.util.Log.e("WidgetUpdater", "SingleHabitWidget updateAll ERROR", e)
        }

        try {
            DailyHabitListWidget().updateAll(context)
            android.util.Log.d("WidgetUpdater", "DailyHabitListWidget updateAll DONE")
        } catch (e: Exception) {
            android.util.Log.e("WidgetUpdater", "DailyHabitListWidget updateAll ERROR", e)
        }
    }

    fun requestImmediateUpdate(context: Context) {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        scope.launch {
            updateAllWidgets(context)
        }
    }
}
