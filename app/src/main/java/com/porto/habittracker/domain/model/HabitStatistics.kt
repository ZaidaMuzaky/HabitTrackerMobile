package com.porto.habittracker.domain.model

data class DailyTrendPoint(
    val dayLabel: String,
    val epochDay: Long,
    val completedCount: Int,
    val completionRatio: Float
)

data class HabitStatistics(
    val totalCompletedAllTime: Int,
    val dailyTrendPoints: List<DailyTrendPoint>,
    val overallCompletionRate: Int, // 0..100
    val streakConsistencyRate: Int, // 0..100
    val bestDayCount: Int
)
