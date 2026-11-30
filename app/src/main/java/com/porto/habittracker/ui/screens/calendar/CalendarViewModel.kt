package com.porto.habittracker.ui.screens.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.porto.habittracker.di.AppContainer
import com.porto.habittracker.domain.model.Habit
import com.porto.habittracker.domain.model.HabitWithProgress
import com.porto.habittracker.domain.usecase.GetMonthlyHeatmapUseCase
import com.porto.habittracker.domain.usecase.UpdateHabitProgressUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

data class CalendarUiState(
    val currentMonth: YearMonth = YearMonth.now(),
    val selectedDate: LocalDate = LocalDate.now(),
    val dailyRatios: Map<LocalDate, Float> = emptyMap(),
    val habitsOnSelectedDate: List<HabitWithProgress> = emptyList(),
    val isLoading: Boolean = false
)

class CalendarViewModel(
    private val getMonthlyHeatmapUseCase: GetMonthlyHeatmapUseCase,
    private val updateProgressUseCase: UpdateHabitProgressUseCase,
    private val notifyHabitsChanged: () -> Unit
) : ViewModel() {

    private val _currentMonth = MutableStateFlow(YearMonth.now())
    val currentMonth: StateFlow<YearMonth> = _currentMonth.asStateFlow()

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<CalendarUiState> = combine(
        _currentMonth,
        _selectedDate
    ) { month, date ->
        Pair(month, date)
    }.flatMapLatest { (month, date) ->
        getMonthlyHeatmapUseCase(month, date)
    }.flatMapLatest { data ->
        MutableStateFlow(
            CalendarUiState(
                currentMonth = data.yearMonth,
                selectedDate = data.selectedDate,
                dailyRatios = data.dailyCompletionRatios,
                habitsOnSelectedDate = data.habitsOnSelectedDate,
                isLoading = false
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CalendarUiState(isLoading = true)
    )

    fun previousMonth() {
        val newMonth = _currentMonth.value.minusMonths(1)
        _currentMonth.value = newMonth
        _selectedDate.value = newMonth.atDay(1)
    }

    fun nextMonth() {
        val newMonth = _currentMonth.value.plusMonths(1)
        _currentMonth.value = newMonth
        _selectedDate.value = newMonth.atDay(1)
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
        if (YearMonth.from(date) != _currentMonth.value) {
            _currentMonth.value = YearMonth.from(date)
        }
    }

    fun toggleHabit(habit: Habit) {
        viewModelScope.launch {
            updateProgressUseCase.toggleChecklist(
                habit = habit,
                epochDay = _selectedDate.value.toEpochDay(),
                onUpdated = { notifyHabitsChanged() }
            )
        }
    }

    companion object {
        fun provideFactory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return CalendarViewModel(
                        getMonthlyHeatmapUseCase = container.getMonthlyHeatmapUseCase,
                        updateProgressUseCase = container.updateHabitProgressUseCase,
                        notifyHabitsChanged = { container.notifyHabitsChanged() }
                    ) as T
                }
            }
    }
}
