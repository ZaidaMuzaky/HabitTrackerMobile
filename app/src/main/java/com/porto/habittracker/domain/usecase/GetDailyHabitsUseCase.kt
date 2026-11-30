package com.porto.habittracker.domain.usecase

import com.porto.habittracker.data.local.database.entity.HabitLogEntity
import com.porto.habittracker.domain.model.DailySummary
import com.porto.habittracker.domain.model.HabitWithProgress
import com.porto.habittracker.domain.repository.HabitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate

class GetDailyHabitsUseCase(
    private val repository: HabitRepository,
    private val calculateStreakUseCase: CalculateStreakUseCase = CalculateStreakUseCase()
) {

    operator fun invoke(targetEpochDay: Long = LocalDate.now().toEpochDay()): Flow<Pair<DailySummary, List<HabitWithProgress>>> {
        return combine(
            repository.observeActiveHabits(),
            repository.observeAllLogs()
        ) { habits, allLogs ->
            val logsByHabit = allLogs.groupBy { it.habitId }

            // 7-day range for weekly completed total
            val weekStartEpochDay = targetEpochDay - 6
            val weeklyCompletedTotal = allLogs.count {
                it.isCompleted && it.epochDay in weekStartEpochDay..targetEpochDay
            }

            val habitWithProgressList = habits.map { habit ->
                val habitLogs = logsByHabit[habit.id].orEmpty()
                val logToday = habitLogs.firstOrNull { it.epochDay == targetEpochDay }

                val currentValue = logToday?.currentValue ?: 0
                val target = habit.targetValue.coerceAtLeast(1)
                val isCompleted = currentValue >= target

                val completedDays = habitLogs
                    .filter { it.currentValue >= target }
                    .map { it.epochDay }
                    .toSet()

                val streak = calculateStreakUseCase(completedDays, targetEpochDay)

                // 30-day completion rate
                val thirtyDaysAgo = targetEpochDay - 29
                val daysActive = maxOf(1L, targetEpochDay - maxOf(thirtyDaysAgo, habit.createdAtEpochDay) + 1)
                val completedIn30Days = habitLogs.count {
                    it.currentValue >= target && it.epochDay in thirtyDaysAgo..targetEpochDay
                }
                val completionRate30Days = ((completedIn30Days.toFloat() / daysActive.toFloat()) * 100)
                    .toInt()
                    .coerceIn(0, 100)

                HabitWithProgress(
                    habit = habit,
                    epochDay = targetEpochDay,
                    currentValue = currentValue,
                    isCompleted = isCompleted,
                    currentStreak = streak.currentStreak,
                    bestStreak = streak.bestStreak,
                    completionRate30Days = completionRate30Days
                )
            }

            val totalCount = habitWithProgressList.size
            val completedCount = habitWithProgressList.count { it.isCompleted }
            val completionPercentage = if (totalCount > 0) {
                ((completedCount.toFloat() / totalCount.toFloat()) * 100).toInt().coerceIn(0, 100)
            } else {
                0
            }

            val activeBestStreak = habitWithProgressList.maxOfOrNull { it.currentStreak } ?: 0
            val allTimeBestStreak = habitWithProgressList.maxOfOrNull { it.bestStreak } ?: 0

            val summary = DailySummary(
                completionPercentage = completionPercentage,
                completedCount = completedCount,
                totalHabitsCount = totalCount,
                activeBestStreak = activeBestStreak,
                allTimeBestStreak = allTimeBestStreak,
                weeklyCompletedTotal = weeklyCompletedTotal
            )

            Pair(summary, habitWithProgressList)
        }
    }
}
