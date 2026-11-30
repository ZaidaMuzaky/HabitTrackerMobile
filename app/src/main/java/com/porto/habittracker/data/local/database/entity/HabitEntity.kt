package com.porto.habittracker.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.porto.habittracker.domain.model.Habit
import com.porto.habittracker.domain.model.HabitType

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val subtitle: String = "",
    val iconName: String,
    val colorHex: String,
    val type: HabitType,
    val targetValue: Int,
    val unit: String = "",
    val reminderEnabled: Boolean = false,
    val reminderHour: Int? = null,
    val reminderMinute: Int? = null,
    val isArchived: Boolean = false,
    val createdAtEpochDay: Long
) {
    fun toDomain(): Habit = Habit(
        id = id,
        title = title,
        subtitle = subtitle,
        iconName = iconName,
        colorHex = colorHex,
        type = type,
        targetValue = targetValue,
        unit = unit,
        reminderEnabled = reminderEnabled,
        reminderHour = reminderHour,
        reminderMinute = reminderMinute,
        isArchived = isArchived,
        createdAtEpochDay = createdAtEpochDay
    )

    companion object {
        fun fromDomain(domain: Habit): HabitEntity = HabitEntity(
            id = domain.id,
            title = domain.title,
            subtitle = domain.subtitle,
            iconName = domain.iconName,
            colorHex = domain.colorHex,
            type = domain.type,
            targetValue = domain.targetValue,
            unit = domain.unit,
            reminderEnabled = domain.reminderEnabled,
            reminderHour = domain.reminderHour,
            reminderMinute = domain.reminderMinute,
            isArchived = domain.isArchived,
            createdAtEpochDay = domain.createdAtEpochDay
        )
    }
}
