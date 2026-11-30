package com.porto.habittracker.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import com.porto.habittracker.HabitTrackerApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SingleHabitWidgetReceiver : GlanceAppWidgetReceiver() {

    override val glanceAppWidget: GlanceAppWidget = SingleHabitWidget()

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        val app = context.applicationContext as? HabitTrackerApplication ?: return
        val preferences = app.container.widgetPreferences

        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        scope.launch {
            appWidgetIds.forEach { widgetId ->
                preferences.clearWidgetPreference(widgetId)
            }
        }
    }
}
