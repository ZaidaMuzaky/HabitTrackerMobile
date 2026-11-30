package com.porto.habittracker.domain.usecase

import com.porto.habittracker.domain.model.HabitWithProgress
import com.porto.habittracker.domain.repository.HabitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate
import java.time.YearMonth

data class MonthlyHeatmapData(
    val yearMonth: YearMonth,
    val dailyCompletionRatios: Map<LocalDate, Float>, // 0.0f .. 1.0f
    val selectedDate: LocalDate,
    val habitsOnSelectedDate: List<HabitWithProgress>
)

class GetMonthlyHeatmapUseCase(
    private val repository: HabitRepository,
    private val calculateStreakUseCase: CalculateStreakUseCase = CalculateStreakUseCase()
) {

    operator fun invoke(
        yearMonth: YearMonth,
        selectedDate: LocalDate = LocalDate.now()
    ): Flow<MonthlyHeatmapData> {
        return combine(
            repository.observeActiveHabits(),
            repository.observeAllLogs()
        ) { habits, allLogs ->
            val logsByHabit = allLogs.groupBy { it.habitId }
            val logsByDay = allLogs.groupBy { it.epochDay }

            val daysInMonth = yearMonth.lengthOfMonth()
            val ratioMap = mutableMapOf<LocalDate, Float>()

            for (day in 1..daysInMonth) {
                val date = yearMonth.atDay(day)
                val epochDay = date.toEpochDay()

                val activeHabitsOnDay = habits.filter { it.createdAtEpochDay <= epochDay }
                if (activeHabitsOnDay.isEmpty()) {
                    ratioMap[date] = 0f
                } else {
                    val completedCount = logsByDay[epochDay]?.count { it.isCompleted } ?: 0
                    val ratio = (completedCount.toFloat() / activeHabitsOnDay.size.toFloat()).coerceIn(0f, 1f)
                    ratioMap[date] = ratio
                }
            }

            val selectedEpochDay = selectedDate.toEpochDay()
            val habitsOnSelectedDate = habits.map { habit ->
                val habitLogs = logsByHabit[habit.id].orEmpty()
                val logOnDate = habitLogs.firstOrNull { it.epochDay == selectedEpochDay }
                val currentValue = logOnDate?.currentValue ?: 0
                val isCompleted = logOnDate?.isCompleted ?: (currentValue >= habit.targetValue && habit.targetValue > 0)

                val completedDays = habitLogs.filter { it.isCompleted }.map { it.epochDay }.toSet()
                val streak = calculateStreakUseCase(completedDays, selectedEpochDay)

                val thirtyDaysAgo = selectedEpochDay - 29
                val daysActive = maxOf(1L, selectedEpochDay - maxOf(thirtyDaysAgo, habit.createdAtEpochDay) + 1)
                val completedIn30Days = habitLogs.count {
                    it.isCompleted && it.epochDay in thirtyDaysAgo..selectedEpochDay
                }
                val completionRate30Days = ((completedIn30Days.toFloat() / daysActive.toFloat()) * 100)
                    .toInt()
                    .coerceIn(0, 100)

                HabitWithProgress(
                    habit = habit,
                    epochDay = selectedEpochDay,
                    currentValue = currentValue,
                    isCompleted = isCompleted,
                    currentStreak = streak.currentStreak,
                    bestStreak = streak.bestStreak,
                    completionRate30Days = completionRate30Days
                )
            }

            MonthlyHeatmapData(
                yearMonth = yearMonth,
                dailyCompletionRatios = ratioMap,
                selectedDate = selectedDate,
                habitsOnSelectedDate = habitsOnSelectedDate
            )
        }
    }
}
