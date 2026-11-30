package com.porto.habittracker.ui.screens.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.porto.habittracker.di.AppContainer
import com.porto.habittracker.domain.model.HabitStatistics
import com.porto.habittracker.domain.usecase.GetHabitStatisticsUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

data class StatisticsUiState(
    val statistics: HabitStatistics = HabitStatistics(0, emptyList(), 0, 0, 0),
    val isLoading: Boolean = false
)

class StatisticsViewModel(
    private val getHabitStatisticsUseCase: GetHabitStatisticsUseCase
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<StatisticsUiState> = getHabitStatisticsUseCase().flatMapLatest { stats ->
        MutableStateFlow(StatisticsUiState(statistics = stats, isLoading = false))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StatisticsUiState(isLoading = true)
    )

    companion object {
        fun provideFactory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return StatisticsViewModel(
                        getHabitStatisticsUseCase = container.getHabitStatisticsUseCase
                    ) as T
                }
            }
    }
}
