package com.porto.habittracker.data.local.database

import androidx.room.TypeConverter
import com.porto.habittracker.domain.model.HabitType

class Converters {
    @TypeConverter
    fun fromHabitType(type: HabitType?): String? {
        return type?.name
    }

    @TypeConverter
    fun toHabitType(value: String?): HabitType? {
        return value?.let {
            try {
                HabitType.valueOf(it)
            } catch (e: IllegalArgumentException) {
                HabitType.CHECKLIST
            }
        }
    }
}
