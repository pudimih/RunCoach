package com.runcoach.app.presentation.running

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.runcoach.app.domain.model.Workout
import com.runcoach.app.domain.repository.WorkoutRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed interface RunningUiState {
    data object Loading : RunningUiState

    data object Empty : RunningUiState

    data class Ready(val today: LocalDate, val workout: Workout) : RunningUiState
}

/** Prepara o treino [workoutId] ou, se for nulo, o próximo pendente a partir de hoje. */
class RunningViewModel(
    workoutRepository: WorkoutRepository,
    workoutId: Long? = null,
    today: () -> LocalDate = LocalDate::now,
) : ViewModel() {
    val uiState: StateFlow<RunningUiState> = flow {
        val date = today()
        val selected = if (workoutId != null) {
            workoutRepository.observeWorkout(workoutId)
        } else {
            workoutRepository.observeWorkouts(start = date)
                .map { workouts -> workouts.firstOrNull { it.isPending } }
        }
        emitAll(
            selected.map { workout ->
                if (workout == null) RunningUiState.Empty else RunningUiState.Ready(date, workout)
            },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RunningUiState.Loading)
}
