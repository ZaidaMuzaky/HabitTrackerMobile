package com.porto.habittracker.domain.model

data class Habit(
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
)
