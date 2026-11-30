package com.porto.habittracker.data.repository

import com.porto.habittracker.data.local.database.HabitDatabase
import com.porto.habittracker.data.local.database.entity.HabitEntity
import com.porto.habittracker.data.local.database.entity.HabitLogEntity
import com.porto.habittracker.domain.model.Habit
import com.porto.habittracker.domain.repository.HabitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HabitRepositoryImpl(
    private val database: HabitDatabase
) : HabitRepository {

    private val habitDao = database.habitDao()
    private val habitLogDao = database.habitLogDao()

    override fun observeActiveHabits(): Flow<List<Habit>> {
        return habitDao.observeActiveHabits().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getActiveHabitsOnce(): List<Habit> {
        return habitDao.getActiveHabitsOnce().map { it.toDomain() }
    }

    override fun observeHabitById(id: Long): Flow<Habit?> {
        return habitDao.observeHabitById(id).map { it?.toDomain() }
    }

    override suspend fun getHabitByIdOnce(id: Long): Habit? {
        return habitDao.getHabitByIdOnce(id)?.toDomain()
    }

    override suspend fun saveHabit(habit: Habit): Long {
        val entity = HabitEntity.fromDomain(habit)
        return if (habit.id == 0L) {
            habitDao.insertHabit(entity)
        } else {
            habitDao.updateHabit(entity)
            habit.id
        }
    }

    override suspend fun deleteHabit(id: Long) {
        habitDao.deleteHabitById(id)
    }

    override fun observeLogsForDay(epochDay: Long): Flow<List<HabitLogEntity>> {
        return habitLogDao.observeLogsForDay(epochDay)
    }

    override fun observeLogsBetweenDays(startEpochDay: Long, endEpochDay: Long): Flow<List<HabitLogEntity>> {
        return habitLogDao.observeLogsBetweenDays(startEpochDay, endEpochDay)
    }

    override fun observeAllLogs(): Flow<List<HabitLogEntity>> {
        return habitLogDao.observeAllLogs()
    }

    override fun observeLogsForHabit(habitId: Long): Flow<List<HabitLogEntity>> {
        return habitLogDao.observeLogsForHabit(habitId)
    }

    override suspend fun getLogsForHabitOnce(habitId: Long): List<HabitLogEntity> {
        return habitLogDao.getLogsForHabitOnce(habitId)
    }

    override suspend fun getLogsForDayOnce(epochDay: Long): List<HabitLogEntity> {
        return habitLogDao.getLogsForDayOnce(epochDay)
    }

    override suspend fun getLogForHabitOnDayOnce(habitId: Long, epochDay: Long): HabitLogEntity? {
        return habitLogDao.getLogForHabitOnDayOnce(habitId, epochDay)
    }

    override suspend fun upsertLog(log: HabitLogEntity) {
        habitLogDao.upsertLog(log)
    }

    override suspend fun seedInitialDataIfEmpty() {
        database.seedInitialDataIfEmpty()
    }
}
