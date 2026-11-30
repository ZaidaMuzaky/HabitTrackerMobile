package com.porto.habittracker.ui.screens.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.porto.habittracker.di.AppContainer
import com.porto.habittracker.domain.model.Habit
import com.porto.habittracker.domain.model.HabitType
import com.porto.habittracker.domain.repository.HabitRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

data class HabitFormUiState(
    val id: Long = 0L,
    val title: String = "",
    val subtitle: String = "",
    val iconName: String = "water",
    val colorHex: String = "#FF8A3D",
    val type: HabitType = HabitType.CHECKLIST,
    val targetValue: String = "1",
    val unit: String = "",
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 8,
    val reminderMinute: Int = 0,
    val isSaved: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class HabitFormViewModel(
    private val habitId: Long?,
    private val repository: HabitRepository,
    private val scheduleReminder: (Habit) -> Unit,
    private val notifyHabitsChanged: () -> Unit
) : ViewModel() {

    private val _uiState = MutableStateFlow(HabitFormUiState())
    val uiState: StateFlow<HabitFormUiState> = _uiState.asStateFlow()

    init {
        if (habitId != null && habitId > 0) {
            loadExistingHabit(habitId)
        }
    }

    private fun loadExistingHabit(id: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val habit = repository.getHabitByIdOnce(id)
            if (habit != null) {
                _uiState.value = HabitFormUiState(
                    id = habit.id,
                    title = habit.title,
                    subtitle = habit.subtitle,
                    iconName = habit.iconName,
                    colorHex = habit.colorHex,
                    type = habit.type,
                    targetValue = habit.targetValue.toString(),
                    unit = habit.unit,
                    reminderEnabled = habit.reminderEnabled,
                    reminderHour = habit.reminderHour ?: 8,
                    reminderMinute = habit.reminderMinute ?: 0,
                    isLoading = false
                )
            } else {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    fun onTitleChange(newTitle: String) {
        _uiState.value = _uiState.value.copy(title = newTitle, errorMessage = null)
    }

    fun onSubtitleChange(newSubtitle: String) {
        _uiState.value = _uiState.value.copy(subtitle = newSubtitle)
    }

    fun onTypeChange(newType: HabitType) {
        val defaultTarget = if (newType == HabitType.CHECKLIST) "1" else "8"
        val defaultUnit = if (newType == HabitType.CHECKLIST) "" else "Glasses"
        _uiState.value = _uiState.value.copy(type = newType, targetValue = defaultTarget, unit = defaultUnit)
    }

    fun onTargetValueChange(newValue: String) {
        _uiState.value = _uiState.value.copy(targetValue = newValue)
    }

    fun onUnitChange(newUnit: String) {
        _uiState.value = _uiState.value.copy(unit = newUnit)
    }

    fun onIconChange(newIcon: String) {
        _uiState.value = _uiState.value.copy(iconName = newIcon)
    }

    fun onColorChange(newColor: String) {
        _uiState.value = _uiState.value.copy(colorHex = newColor)
    }

    fun onReminderEnabledChange(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(reminderEnabled = enabled)
    }

    fun onReminderTimeChange(hour: Int, minute: Int) {
        _uiState.value = _uiState.value.copy(reminderHour = hour, reminderMinute = minute)
    }

    fun saveHabit(onComplete: () -> Unit) {
        val current = _uiState.value
        if (current.title.isBlank()) {
            _uiState.value = current.copy(errorMessage = "Habit title cannot be empty")
            return
        }

        val targetInt = if (current.type == HabitType.CHECKLIST) {
            1
        } else {
            current.targetValue.toIntOrNull() ?: 1
        }

        viewModelScope.launch {
            val habit = Habit(
                id = current.id,
                title = current.title.trim(),
                subtitle = current.subtitle.trim(),
                iconName = current.iconName,
                colorHex = current.colorHex,
                type = current.type,
                targetValue = maxOf(1, targetInt),
                unit = if (current.type == HabitType.CHECKLIST) "" else current.unit.trim(),
                reminderEnabled = current.reminderEnabled,
                reminderHour = if (current.reminderEnabled) current.reminderHour else null,
                reminderMinute = if (current.reminderEnabled) current.reminderMinute else null,
                isArchived = false,
                createdAtEpochDay = if (current.id == 0L) LocalDate.now().toEpochDay() else {
                    repository.getHabitByIdOnce(current.id)?.createdAtEpochDay ?: LocalDate.now().toEpochDay()
                }
            )

            val savedId = repository.saveHabit(habit)
            val updatedHabit = habit.copy(id = savedId)
            scheduleReminder(updatedHabit)
            notifyHabitsChanged()
            _uiState.value = current.copy(isSaved = true)
            onComplete()
        }
    }

    companion object {
        fun provideFactory(
            habitId: Long?,
            container: AppContainer
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HabitFormViewModel(
                    habitId = habitId,
                    repository = container.habitRepository,
                    scheduleReminder = { container.scheduleHabitReminder(it) },
                    notifyHabitsChanged = { container.notifyHabitsChanged() }
                ) as T
            }
        }
    }
}
