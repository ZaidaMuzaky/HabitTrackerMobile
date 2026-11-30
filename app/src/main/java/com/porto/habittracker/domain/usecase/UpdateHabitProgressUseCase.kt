package com.porto.habittracker.domain.usecase

import com.porto.habittracker.data.local.database.entity.HabitLogEntity
import com.porto.habittracker.domain.model.Habit
import com.porto.habittracker.domain.model.HabitType
import com.porto.habittracker.domain.repository.HabitRepository
import java.time.LocalDate

class UpdateHabitProgressUseCase(
    private val repository: HabitRepository
) {

    suspend fun toggleChecklist(
        habit: Habit,
        epochDay: Long = LocalDate.now().toEpochDay(),
        onUpdated: (() -> Unit)? = null
    ) {
        val currentLog = repository.getLogForHabitOnDayOnce(habit.id, epochDay)
        val target = habit.targetValue.coerceAtLeast(1)
        val isCurrentlyCompleted = (currentLog?.currentValue ?: 0) >= target
        val newValue = if (isCurrentlyCompleted) 0 else target
        val isCompleted = newValue >= target

        val newLog = HabitLogEntity(
            id = currentLog?.id ?: 0L,
            habitId = habit.id,
            epochDay = epochDay,
            currentValue = newValue,
            isCompleted = isCompleted,
            updatedAtMillis = System.currentTimeMillis()
        )
        repository.upsertLog(newLog)
        onUpdated?.invoke()
    }

    suspend fun incrementQuantity(
        habit: Habit,
        step: Int = 1,
        epochDay: Long = LocalDate.now().toEpochDay(),
        onUpdated: (() -> Unit)? = null
    ) {
        val currentLog = repository.getLogForHabitOnDayOnce(habit.id, epochDay)
        val currentValue = currentLog?.currentValue ?: 0
        val maxLimit = maxOf(habit.targetValue * 2, 999)
        val newValue = (currentValue + step).coerceIn(0, maxLimit)
        val isCompleted = newValue >= habit.targetValue

        val newLog = HabitLogEntity(
            id = currentLog?.id ?: 0L,
            habitId = habit.id,
            epochDay = epochDay,
            currentValue = newValue,
            isCompleted = isCompleted,
            updatedAtMillis = System.currentTimeMillis()
        )
        repository.upsertLog(newLog)
        onUpdated?.invoke()
    }

    suspend fun decrementQuantity(
        habit: Habit,
        step: Int = 1,
        epochDay: Long = LocalDate.now().toEpochDay(),
        onUpdated: (() -> Unit)? = null
    ) {
        incrementQuantity(habit, -step, epochDay, onUpdated)
    }

    suspend fun setProgress(
        habit: Habit,
        newValue: Int,
        epochDay: Long = LocalDate.now().toEpochDay(),
        onUpdated: (() -> Unit)? = null
    ) {
        val currentLog = repository.getLogForHabitOnDayOnce(habit.id, epochDay)
        val maxLimit = maxOf(habit.targetValue * 2, 999)
        val clampedValue = newValue.coerceIn(0, maxLimit)
        val isCompleted = clampedValue >= habit.targetValue

        val newLog = HabitLogEntity(
            id = currentLog?.id ?: 0L,
            habitId = habit.id,
            epochDay = epochDay,
            currentValue = clampedValue,
            isCompleted = isCompleted,
            updatedAtMillis = System.currentTimeMillis()
        )
        repository.upsertLog(newLog)
        onUpdated?.invoke()
    }

    suspend fun incrementOrToggle(
        habitId: Long,
        epochDay: Long = LocalDate.now().toEpochDay(),
        onUpdated: (() -> Unit)? = null
    ) {
        val habit = repository.getHabitByIdOnce(habitId) ?: return
        if (habit.type == HabitType.CHECKLIST) {
            toggleChecklist(habit, epochDay, onUpdated)
        } else {
            incrementQuantity(habit, 1, epochDay, onUpdated)
        }
    }
}
