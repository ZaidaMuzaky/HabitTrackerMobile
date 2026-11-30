package com.porto.habittracker.domain.model

data class HabitWithProgress(
    val habit: Habit,
    val epochDay: Long,
    val currentValue: Int,
    val isCompleted: Boolean,
    val currentStreak: Int,
    val bestStreak: Int,
    val completionRate30Days: Int // 0..100
) {
    val progressRatio: Float
        get() = if (habit.targetValue > 0) {
            (currentValue.toFloat() / habit.targetValue.toFloat()).coerceAtLeast(0f)
        } else {
            0f
        }
}
