package com.runcoach.app.presentation.running

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.runcoach.app.domain.model.Workout
import com.runcoach.app.domain.repository.WorkoutRepository
import com.runcoach.app.domain.session.SessionController
import com.runcoach.app.domain.session.SessionSnapshot
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed interface RunningUiState {
    data object Loading : RunningUiState

    data object Empty : RunningUiState

    data class Ready(val today: LocalDate, val workout: Workout) : RunningUiState

    /** Treino em andamento, pausado ou recém-concluído. */
    data class Session(val snapshot: SessionSnapshot) : RunningUiState
}

/**
 * Prepara o treino [workoutId] ou, se for nulo, o próximo pendente a partir de hoje. Só pode haver
 * uma sessão por vez, então, enquanto ela existir, é ela que aparece.
 */
class RunningViewModel(
    workoutRepository: WorkoutRepository,
    private val sessionController: SessionController,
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
            combine(selected, sessionController.snapshot) { workout, snapshot ->
                when {
                    snapshot != null -> RunningUiState.Session(snapshot)
                    workout == null -> RunningUiState.Empty
                    else -> RunningUiState.Ready(date, workout)
                }
            },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RunningUiState.Loading)

    fun start() {
        val ready = uiState.value as? RunningUiState.Ready ?: return
        sessionController.start(ready.workout.id)
    }

    fun pause() = sessionController.pause()

    fun resume() = sessionController.resume()

    fun cancel() = sessionController.cancel()

    fun dismissCompleted() = sessionController.dismissCompleted()
}
