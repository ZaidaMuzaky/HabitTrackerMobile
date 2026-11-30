package com.porto.habittracker.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.porto.habittracker.data.local.database.dao.HabitDao
import com.porto.habittracker.data.local.database.dao.HabitLogDao
import com.porto.habittracker.data.local.database.entity.HabitEntity
import com.porto.habittracker.data.local.database.entity.HabitLogEntity
import com.porto.habittracker.domain.model.HabitType
import java.time.LocalDate

@Database(
    entities = [HabitEntity::class, HabitLogEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class HabitDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
    abstract fun habitLogDao(): HabitLogDao

    suspend fun seedInitialDataIfEmpty() {
        val habitDao = habitDao()
        val habitLogDao = habitLogDao()

        if (habitDao.getActiveHabitsOnce().isNotEmpty()) {
            return
        }

        val todayEpochDay = LocalDate.now().toEpochDay()
        val createdEpochDay = todayEpochDay - 14

        val habit1 = HabitEntity(
            title = "Morning Hydration",
            subtitle = "Target 8 glasses daily",
            iconName = "water",
            colorHex = "#FF8A3D",
            type = HabitType.QUANTITY,
            targetValue = 8,
            unit = "Glasses",
            reminderEnabled = true,
            reminderHour = 8,
            reminderMinute = 0,
            isArchived = false,
            createdAtEpochDay = createdEpochDay
        )
        val id1 = habitDao.insertHabit(habit1)

        val habit2 = HabitEntity(
            title = "Read 20 Pages",
            subtitle = "Focus & knowledge",
            iconName = "book",
            colorHex = "#38B2AC",
            type = HabitType.QUANTITY,
            targetValue = 20,
            unit = "Pages",
            reminderEnabled = true,
            reminderHour = 20,
            reminderMinute = 0,
            isArchived = false,
            createdAtEpochDay = createdEpochDay
        )
        val id2 = habitDao.insertHabit(habit2)

        val habit3 = HabitEntity(
            title = "Evening Meditation",
            subtitle = "Mindfulness & peace",
            iconName = "meditate",
            colorHex = "#4A90E2",
            type = HabitType.CHECKLIST,
            targetValue = 1,
            unit = "",
            reminderEnabled = true,
            reminderHour = 21,
            reminderMinute = 0,
            isArchived = false,
            createdAtEpochDay = createdEpochDay
        )
        val id3 = habitDao.insertHabit(habit3)

        val habit4 = HabitEntity(
            title = "No Sugar Challenge",
            subtitle = "Healthy living",
            iconName = "flame",
            colorHex = "#FF8A3D",
            type = HabitType.CHECKLIST,
            targetValue = 1,
            unit = "",
            reminderEnabled = false,
            reminderHour = null,
            reminderMinute = null,
            isArchived = false,
            createdAtEpochDay = createdEpochDay
        )
        val id4 = habitDao.insertHabit(habit4)

        // Seed 10 days of history for each habit
        val habit1Values = listOf(8, 8, 8, 6, 8, 8, 8, 7, 8, 6)
        val habit2Values = listOf(20, 20, 15, 20, 20, 20, 20, 20, 20, 20)
        val habit3Values = listOf(1, 1, 1, 1, 0, 1, 1, 1, 1, 1)
        val habit4Values = listOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 0)

        for (i in 0..9) {
            val epochDay = todayEpochDay - 9 + i

            val v1 = habit1Values[i]
            habitLogDao.upsertLog(
                HabitLogEntity(
                    habitId = id1,
                    epochDay = epochDay,
                    currentValue = v1,
                    isCompleted = v1 >= 8
                )
            )

            val v2 = habit2Values[i]
            habitLogDao.upsertLog(
                HabitLogEntity(
                    habitId = id2,
                    epochDay = epochDay,
                    currentValue = v2,
                    isCompleted = v2 >= 20
                )
            )

            val v3 = habit3Values[i]
            habitLogDao.upsertLog(
                HabitLogEntity(
                    habitId = id3,
                    epochDay = epochDay,
                    currentValue = v3,
                    isCompleted = v3 >= 1
                )
            )

            val v4 = habit4Values[i]
            habitLogDao.upsertLog(
                HabitLogEntity(
                    habitId = id4,
                    epochDay = epochDay,
                    currentValue = v4,
                    isCompleted = v4 >= 1
                )
            )
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: HabitDatabase? = null

        fun getInstance(context: Context): HabitDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HabitDatabase::class.java,
                    "habit_tracker.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
