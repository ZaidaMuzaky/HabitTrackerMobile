package com.porto.habittracker.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.widgetDataStore: DataStore<Preferences> by preferencesDataStore(name = "widget_preferences")

class WidgetPreferencesDataStore(private val context: Context) {

    fun observeSelectedHabitId(appWidgetId: Int): Flow<Long?> {
        val key = longPreferencesKey("widget_habit_$appWidgetId")
        return context.widgetDataStore.data.map { preferences ->
            preferences[key]
        }
    }

    suspend fun getSelectedHabitId(appWidgetId: Int): Long? {
        val key = longPreferencesKey("widget_habit_$appWidgetId")
        val preferences = context.widgetDataStore.data.first()
        return preferences[key]
    }

    suspend fun setSelectedHabitId(appWidgetId: Int, habitId: Long) {
        val key = longPreferencesKey("widget_habit_$appWidgetId")
        context.widgetDataStore.edit { preferences ->
            preferences[key] = habitId
        }
    }

    suspend fun clearWidgetPreference(appWidgetId: Int) {
        val key = longPreferencesKey("widget_habit_$appWidgetId")
        context.widgetDataStore.edit { preferences ->
            preferences.remove(key)
        }
    }
}
