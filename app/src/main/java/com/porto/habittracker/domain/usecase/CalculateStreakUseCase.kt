package com.porto.habittracker.domain.usecase

data class StreakResult(
    val currentStreak: Int,
    val bestStreak: Int
)

class CalculateStreakUseCase {

    operator fun invoke(completedEpochDays: Set<Long>, todayEpochDay: Long): StreakResult {
        val validDays = completedEpochDays.filter { it <= todayEpochDay }
        if (validDays.isEmpty()) {
            return StreakResult(currentStreak = 0, bestStreak = 0)
        }

        // 1. Calculate Current Streak (with Grace Period for today)
        var currentStreak = 0
        val startDay = when {
            todayEpochDay in validDays -> todayEpochDay
            (todayEpochDay - 1L) in validDays -> todayEpochDay - 1L
            else -> null
        }

        if (startDay != null) {
            var checkDay = startDay
            while (checkDay in validDays) {
                currentStreak++
                checkDay -= 1L
            }
        }

        // 2. Calculate Best Streak across historical valid days
        val sortedDays = validDays.distinct().sorted()
        var maxStreak = if (sortedDays.isNotEmpty()) 1 else 0
        var currentRun = 1

        for (i in 1 until sortedDays.size) {
            if (sortedDays[i] == sortedDays[i - 1] + 1L) {
                currentRun++
                if (currentRun > maxStreak) {
                    maxStreak = currentRun
                }
            } else if (sortedDays[i] > sortedDays[i - 1] + 1L) {
                currentRun = 1
            }
        }

        val bestStreak = maxOf(maxStreak, currentStreak)
        return StreakResult(currentStreak = currentStreak, bestStreak = bestStreak)
    }
}
