package com.porto.habittracker.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.porto.habittracker.di.AppContainer
import com.porto.habittracker.domain.model.DailySummary
import com.porto.habittracker.domain.model.Habit
import com.porto.habittracker.domain.model.HabitWithProgress
import com.porto.habittracker.domain.usecase.GetDailyHabitsUseCase
import com.porto.habittracker.domain.usecase.UpdateHabitProgressUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class HomeUiState(
    val selectedEpochDay: Long = LocalDate.now().toEpochDay(),
    val summary: DailySummary = DailySummary(0, 0, 0, 0, 0, 0),
    val habits: List<HabitWithProgress> = emptyList(),
    val isLoading: Boolean = false
)

class HomeViewModel(
    private val getDailyHabitsUseCase: GetDailyHabitsUseCase,
    private val updateHabitProgressUseCase: UpdateHabitProgressUseCase,
    private val notifyHabitsChanged: () -> Unit
) : ViewModel() {

    private val _selectedEpochDay = MutableStateFlow(LocalDate.now().toEpochDay())
    val selectedEpochDay: StateFlow<Long> = _selectedEpochDay.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<HomeUiState> = _selectedEpochDay.flatMapLatest { epochDay ->
        getDailyHabitsUseCase(epochDay)
    }.flatMapLatest { (summary, habits) ->
        MutableStateFlow(
            HomeUiState(
                selectedEpochDay = _selectedEpochDay.value,
                summary = summary,
                habits = habits,
                isLoading = false
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState(isLoading = true)
    )

    fun selectDate(epochDay: Long) {
        _selectedEpochDay.value = epochDay
    }

    fun toggleHabit(habit: Habit) {
        viewModelScope.launch {
            updateHabitProgressUseCase.toggleChecklist(
                habit = habit,
                epochDay = _selectedEpochDay.value,
                onUpdated = { notifyHabitsChanged() }
            )
        }
    }

    fun incrementHabit(habit: Habit) {
        viewModelScope.launch {
            updateHabitProgressUseCase.incrementQuantity(
                habit = habit,
                step = 1,
                epochDay = _selectedEpochDay.value,
                onUpdated = { notifyHabitsChanged() }
            )
        }
    }

    companion object {
        fun provideFactory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HomeViewModel(
                        getDailyHabitsUseCase = container.getDailyHabitsUseCase,
                        updateHabitProgressUseCase = container.updateHabitProgressUseCase,
                        notifyHabitsChanged = { container.notifyHabitsChanged() }
                    ) as T
                }
            }
    }
}
