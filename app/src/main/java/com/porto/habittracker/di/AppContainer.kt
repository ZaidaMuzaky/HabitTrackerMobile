package com.porto.habittracker.di

import android.content.Context
import com.porto.habittracker.data.local.database.HabitDatabase
import com.porto.habittracker.data.local.preferences.ThemePreferences
import com.porto.habittracker.data.local.preferences.WidgetPreferencesDataStore
import com.porto.habittracker.data.repository.HabitRepositoryImpl
import com.porto.habittracker.domain.model.Habit
import com.porto.habittracker.domain.repository.HabitRepository
import com.porto.habittracker.domain.usecase.CalculateStreakUseCase
import com.porto.habittracker.domain.usecase.GetDailyHabitsUseCase
import com.porto.habittracker.domain.usecase.GetHabitStatisticsUseCase
import com.porto.habittracker.domain.usecase.GetMonthlyHeatmapUseCase
import com.porto.habittracker.domain.usecase.UpdateHabitProgressUseCase
import com.porto.habittracker.reminder.HabitAlarmScheduler

class AppContainer(private val context: Context) {

    val database: HabitDatabase by lazy {
        HabitDatabase.getInstance(context)
    }

    val widgetPreferences: WidgetPreferencesDataStore by lazy {
        WidgetPreferencesDataStore(context)
    }

    val themePreferences: ThemePreferences by lazy {
        ThemePreferences(context)
    }

    val habitRepository: HabitRepository by lazy {
        HabitRepositoryImpl(database)
    }

    val calculateStreakUseCase: CalculateStreakUseCase by lazy {
        CalculateStreakUseCase()
    }

    val getDailyHabitsUseCase: GetDailyHabitsUseCase by lazy {
        GetDailyHabitsUseCase(habitRepository, calculateStreakUseCase)
    }

    val getMonthlyHeatmapUseCase: GetMonthlyHeatmapUseCase by lazy {
        GetMonthlyHeatmapUseCase(habitRepository, calculateStreakUseCase)
    }

    val getHabitStatisticsUseCase: GetHabitStatisticsUseCase by lazy {
        GetHabitStatisticsUseCase(habitRepository)
    }

    val updateHabitProgressUseCase: UpdateHabitProgressUseCase by lazy {
        UpdateHabitProgressUseCase(habitRepository)
    }

    var onHabitsChangedCallback: (() -> Unit)? = null

    fun notifyHabitsChanged() {
        onHabitsChangedCallback?.invoke()
    }

    fun scheduleHabitReminder(habit: Habit) {
        HabitAlarmScheduler.scheduleHabitReminder(context, habit)
    }

    fun cancelHabitReminder(habitId: Long) {
        HabitAlarmScheduler.cancelHabitReminder(context, habitId)
    }
}
