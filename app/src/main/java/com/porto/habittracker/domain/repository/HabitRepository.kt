package com.porto.habittracker.domain.repository

import com.porto.habittracker.data.local.database.entity.HabitLogEntity
import com.porto.habittracker.domain.model.Habit
import kotlinx.coroutines.flow.Flow

interface HabitRepository {
    fun observeActiveHabits(): Flow<List<Habit>>
    suspend fun getActiveHabitsOnce(): List<Habit>
    fun observeHabitById(id: Long): Flow<Habit?>
    suspend fun getHabitByIdOnce(id: Long): Habit?
    suspend fun saveHabit(habit: Habit): Long
    suspend fun deleteHabit(id: Long)

    fun observeLogsForDay(epochDay: Long): Flow<List<HabitLogEntity>>
    fun observeLogsBetweenDays(startEpochDay: Long, endEpochDay: Long): Flow<List<HabitLogEntity>>
    fun observeAllLogs(): Flow<List<HabitLogEntity>>
    fun observeLogsForHabit(habitId: Long): Flow<List<HabitLogEntity>>
    suspend fun getLogsForHabitOnce(habitId: Long): List<HabitLogEntity>
    suspend fun getLogsForDayOnce(epochDay: Long): List<HabitLogEntity>
    suspend fun getLogForHabitOnDayOnce(habitId: Long, epochDay: Long): HabitLogEntity?
    suspend fun upsertLog(log: HabitLogEntity)

    suspend fun seedInitialDataIfEmpty()
}
