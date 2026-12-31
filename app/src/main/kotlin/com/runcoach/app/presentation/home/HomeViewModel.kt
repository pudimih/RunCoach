package com.runcoach.app.presentation.home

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

sealed interface HomeUiState {
    data object Loading : HomeUiState

    data class Ready(val todayWorkouts: List<Workout>) : HomeUiState
}

class HomeViewModel(
    workoutRepository: WorkoutRepository,
    today: () -> LocalDate = LocalDate::now,
) : ViewModel() {
    // A data é lida a cada nova coleta, para acompanhar a virada do dia ao reabrir o app.
    val uiState: StateFlow<HomeUiState> = flow {
        val date = today()
        emitAll(workoutRepository.observeWorkouts(date, date))
    }
        .map { HomeUiState.Ready(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState.Loading)
}
