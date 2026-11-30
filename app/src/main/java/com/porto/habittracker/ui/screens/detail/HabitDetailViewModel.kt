package com.porto.habittracker.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.porto.habittracker.di.AppContainer
import com.porto.habittracker.domain.model.Habit
import com.porto.habittracker.domain.repository.HabitRepository
import com.porto.habittracker.domain.usecase.CalculateStreakUseCase
import com.porto.habittracker.domain.usecase.UpdateHabitProgressUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.LocalDate

data class HabitDetailUiState(
    val habit: Habit? = null,
    val currentValue: Int = 0,
    val isCompleted: Boolean = false,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val completionRate30Days: Int = 0,
    val isLoading: Boolean = true,
    val isDeleted: Boolean = false
)

class HabitDetailViewModel(
    private val habitId: Long,
    private val repository: HabitRepository,
    private val updateProgressUseCase: UpdateHabitProgressUseCase,
    private val calculateStreakUseCase: CalculateStreakUseCase,
    private val cancelReminder: (Long) -> Unit,
    private val notifyHabitsChanged: () -> Unit
) : ViewModel() {

    private val _uiState = MutableStateFlow(HabitDetailUiState())
    val uiState: StateFlow<HabitDetailUiState> = _uiState.asStateFlow()

    private val todayEpochDay = LocalDate.now().toEpochDay()

    init {
        loadHabitData()
    }

    private fun loadHabitData() {
        viewModelScope.launch {
            combine(
                repository.observeHabitById(habitId),
                repository.observeLogsForHabit(habitId)
            ) { habit, logs ->
                if (habit == null) {
                    HabitDetailUiState(isLoading = false, isDeleted = true)
                } else {
                    val logToday = logs.firstOrNull { it.epochDay == todayEpochDay }
                    val currentValue = logToday?.currentValue ?: 0
                    val target = habit.targetValue.coerceAtLeast(1)
                    val isCompleted = currentValue >= target

                    val completedDays = logs.filter { it.currentValue >= target }.map { it.epochDay }.toSet()
                    val streak = calculateStreakUseCase(completedDays, todayEpochDay)

                    val thirtyDaysAgo = todayEpochDay - 29
                    val daysActive = maxOf(1L, todayEpochDay - maxOf(thirtyDaysAgo, habit.createdAtEpochDay) + 1)
                    val completedIn30Days = logs.count {
                        it.currentValue >= target && it.epochDay in thirtyDaysAgo..todayEpochDay
                    }
                    val rate30Days = ((completedIn30Days.toFloat() / daysActive.toFloat()) * 100).toInt().coerceIn(0, 100)

                    HabitDetailUiState(
                        habit = habit,
                        currentValue = currentValue,
                        isCompleted = isCompleted,
                        currentStreak = streak.currentStreak,
                        bestStreak = streak.bestStreak,
                        completionRate30Days = rate30Days,
                        isLoading = false
                    )
                }
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun increment() {
        val habit = _uiState.value.habit ?: return
        viewModelScope.launch {
            updateProgressUseCase.incrementQuantity(
                habit = habit,
                step = 1,
                epochDay = todayEpochDay,
                onUpdated = { notifyHabitsChanged() }
            )
        }
    }

    fun decrement() {
        val habit = _uiState.value.habit ?: return
        viewModelScope.launch {
            updateProgressUseCase.decrementQuantity(
                habit = habit,
                step = 1,
                epochDay = todayEpochDay,
                onUpdated = { notifyHabitsChanged() }
            )
        }
    }

    fun toggleComplete() {
        val habit = _uiState.value.habit ?: return
        viewModelScope.launch {
            if (habit.type == com.porto.habittracker.domain.model.HabitType.CHECKLIST) {
                updateProgressUseCase.toggleChecklist(
                    habit = habit,
                    epochDay = todayEpochDay,
                    onUpdated = { notifyHabitsChanged() }
                )
            } else {
                val nextValue = if (_uiState.value.isCompleted) 0 else habit.targetValue
                updateProgressUseCase.setProgress(
                    habit = habit,
                    newValue = nextValue,
                    epochDay = todayEpochDay,
                    onUpdated = { notifyHabitsChanged() }
                )
            }
        }
    }

    fun deleteHabit(onDeleted: () -> Unit) {
        viewModelScope.launch {
            cancelReminder(habitId)
            repository.deleteHabit(habitId)
            notifyHabitsChanged()
            onDeleted()
        }
    }

    companion object {
        fun provideFactory(
            habitId: Long,
            container: AppContainer
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HabitDetailViewModel(
                    habitId = habitId,
                    repository = container.habitRepository,
                    updateProgressUseCase = container.updateHabitProgressUseCase,
                    calculateStreakUseCase = container.calculateStreakUseCase,
                    cancelReminder = { container.cancelHabitReminder(it) },
                    notifyHabitsChanged = { container.notifyHabitsChanged() }
                ) as T
            }
        }
    }
}
