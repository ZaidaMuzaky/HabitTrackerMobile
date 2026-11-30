package com.porto.habittracker.domain.model

data class DailySummary(
    val completionPercentage: Int, // 0..100
    val completedCount: Int,
    val totalHabitsCount: Int,
    val activeBestStreak: Int,
    val allTimeBestStreak: Int,
    val weeklyCompletedTotal: Int
)
