package com.runcoach.app.presentation.trainingplan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.runcoach.app.domain.model.TrainingDay
import com.runcoach.app.domain.model.TrainingWeek
import com.runcoach.app.domain.model.startOfWeek
import com.runcoach.app.domain.model.toTrainingWeek
import com.runcoach.app.domain.repository.WorkoutRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

sealed interface TrainingPlanUiState {
    data object Loading : TrainingPlanUiState

    data object Empty : TrainingPlanUiState

    data class Ready(
        val today: LocalDate,
        val week: TrainingWeek,
        val selectedDay: TrainingDay,
    ) : TrainingPlanUiState
}

class TrainingPlanViewModel(
    workoutRepository: WorkoutRepository,
    today: () -> LocalDate = LocalDate::now,
) : ViewModel() {
    private val selectedDate = MutableStateFlow<LocalDate?>(null)

    val uiState: StateFlow<TrainingPlanUiState> = flow {
        val date = today()
        // Para navegar entre semanas, basta tornar este início variável.
        val weekStart = date.startOfWeek()
        emitAll(
            combine(
                workoutRepository.observeWorkouts(start = weekStart),
                selectedDate,
            ) { workouts, selected ->
                if (workouts.isEmpty()) {
                    TrainingPlanUiState.Empty
                } else {
                    val week = workouts.toTrainingWeek(weekStart)
                    // Uma seleção de semana passada deixa de valer quando a semana vira.
                    val day = week.days.find { it.date == selected }
                        ?: week.days.first { it.date == date }
                    TrainingPlanUiState.Ready(date, week, day)
                }
            },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TrainingPlanUiState.Loading)

    fun selectDate(date: LocalDate) {
        selectedDate.value = date
    }
}
