package com.porto.habittracker.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.action.ActionCallback
import com.porto.habittracker.HabitTrackerApplication
import com.porto.habittracker.domain.model.HabitType
import java.time.LocalDate

val HabitIdKey = ActionParameters.Key<Long>("habit_id")
val ActionTypeKey = ActionParameters.Key<String>("action_type") // "toggle_complete" | "increment"

class ToggleHabitWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val habitId = parameters[HabitIdKey] ?: return
        val actionType = parameters[ActionTypeKey] ?: "toggle_complete"
        val app = context.applicationContext as? HabitTrackerApplication ?: return
        val container = app.container

        val todayEpochDay = LocalDate.now().toEpochDay()
        val habit = container.habitRepository.getHabitByIdOnce(habitId) ?: return
        android.util.Log.d("ToggleHabitWidgetAction", "onAction: habitId=$habitId, actionType=$actionType, habit=${habit.title}")

        if (actionType == "increment" && habit.type == HabitType.QUANTITY) {
            container.updateHabitProgressUseCase.incrementQuantity(
                habit = habit,
                step = 1,
                epochDay = todayEpochDay,
                onUpdated = { container.notifyHabitsChanged() }
            )
        } else {
            // "toggle_complete": jika belum tuntas -> set ke targetValue penuh (misal 8/8); jika sudah tuntas -> reset ke 0
            container.updateHabitProgressUseCase.toggleChecklist(
                habit = habit,
                epochDay = todayEpochDay,
                onUpdated = { container.notifyHabitsChanged() }
            )
        }

        WidgetUpdater.updateAllWidgets(context)
    }
}

class CycleSingleHabitWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val app = context.applicationContext as? HabitTrackerApplication ?: return
        val container = app.container

        val appWidgetId = GlanceAppWidgetManager(context).getAppWidgetId(glanceId)
        val activeHabits = container.habitRepository.getActiveHabitsOnce()
        if (activeHabits.isEmpty()) return

        val currentHabitId = container.widgetPreferences.getSelectedHabitId(appWidgetId)
        val currentIndex = activeHabits.indexOfFirst { it.id == currentHabitId }
        val nextIndex = (currentIndex + 1) % activeHabits.size
        val nextHabitId = activeHabits[nextIndex].id

        container.widgetPreferences.setSelectedHabitId(appWidgetId, nextHabitId)
        SingleHabitWidget().update(context, glanceId)
    }
}
