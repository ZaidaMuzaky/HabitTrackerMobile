package com.porto.habittracker.domain.usecase

import com.porto.habittracker.domain.model.DailyTrendPoint
import com.porto.habittracker.domain.model.HabitStatistics
import com.porto.habittracker.domain.repository.HabitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

class GetHabitStatisticsUseCase(
    private val repository: HabitRepository
) {

    operator fun invoke(today: LocalDate = LocalDate.now()): Flow<HabitStatistics> {
        return combine(
            repository.observeActiveHabits(),
            repository.observeAllLogs()
        ) { habits, allLogs ->
            val totalCompletedAllTime = allLogs.count { it.isCompleted }
            val logsByDay = allLogs.groupBy { it.epochDay }

            // 7 Days Trend (from today - 6 to today)
            val todayEpochDay = today.toEpochDay()
            val trendPoints = (6 downTo 0).map { dayOffset ->
                val date = today.minusDays(dayOffset.toLong())
                val epochDay = date.toEpochDay()
                val activeHabitsOnDay = habits.count { it.createdAtEpochDay <= epochDay }
                val completedCount = logsByDay[epochDay]?.count { it.isCompleted } ?: 0
                val ratio = if (activeHabitsOnDay > 0) {
                    (completedCount.toFloat() / activeHabitsOnDay.toFloat()).coerceIn(0f, 1f)
                } else {
                    0f
                }
                val dayLabel = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())

                DailyTrendPoint(
                    dayLabel = dayLabel,
                    epochDay = epochDay,
                    completedCount = completedCount,
                    completionRatio = ratio
                )
            }

            val bestDayCount = logsByDay.values.maxOfOrNull { dayLogs ->
                dayLogs.count { it.isCompleted }
            } ?: 0

            // Overall completion rate (30 days window)
            val thirtyDaysAgoEpoch = todayEpochDay - 29
            val logs30Days = allLogs.filter { it.epochDay in thirtyDaysAgoEpoch..todayEpochDay }
            val activeHabitCount = habits.size
            val possibleTargetCount = activeHabitCount * 30
            val overallCompletionRate = if (possibleTargetCount > 0) {
                ((logs30Days.count { it.isCompleted }.toFloat() / possibleTargetCount.toFloat()) * 100)
                    .toInt()
                    .coerceIn(0, 100)
            } else {
                0
            }

            // Consistency rate: ratio of days in the last 30 days that had at least one completed habit
            val daysWithCompletion = (0..29).count { dayOffset ->
                val epoch = todayEpochDay - dayOffset
                logsByDay[epoch]?.any { it.isCompleted } == true
            }
            val streakConsistencyRate = ((daysWithCompletion.toFloat() / 30f) * 100).toInt().coerceIn(0, 100)

            HabitStatistics(
                totalCompletedAllTime = totalCompletedAllTime,
                dailyTrendPoints = trendPoints,
                overallCompletionRate = overallCompletionRate,
                streakConsistencyRate = streakConsistencyRate,
                bestDayCount = bestDayCount
            )
        }
    }
}
