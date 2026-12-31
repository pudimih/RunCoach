package com.runcoach.app.presentation.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.runcoach.app.domain.model.TrainingWeek
import com.runcoach.app.domain.model.Workout
import com.runcoach.app.domain.model.startOfWeek
import com.runcoach.app.domain.model.toTrainingWeek
import com.runcoach.app.domain.model.totalPlannedDuration
import com.runcoach.app.domain.repository.WorkoutRepository
import java.time.LocalDate
import kotlin.time.Duration
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

private const val ChartWeeks = 8
private const val RecentLimit = 5

sealed interface ProgressUiState {
    data object Loading : ProgressUiState

    data object Empty : ProgressUiState

    data class Ready(
        val today: LocalDate,
        val completedCount: Int,
        val totalDuration: Duration,
        /** Da mais antiga para a atual, que é sempre a última. */
        val weeks: List<TrainingWeek>,
        val recentWorkouts: List<Workout>,
    ) : ProgressUiState
}

class ProgressViewModel(
    workoutRepository: WorkoutRepository,
    today: () -> LocalDate = LocalDate::now,
) : ViewModel() {
    val uiState: StateFlow<ProgressUiState> = flow {
        val date = today()
        emitAll(workoutRepository.observeWorkouts().map { it.toProgress(date) })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProgressUiState.Loading)
}

private fun List<Workout>.toProgress(today: LocalDate): ProgressUiState {
    val completed = filter { it.isSession && it.isCompleted }
    if (completed.isEmpty()) return ProgressUiState.Empty

    val currentWeek = today.startOfWeek()
    return ProgressUiState.Ready(
        today = today,
        completedCount = completed.size,
        totalDuration = completed.totalPlannedDuration(),
        weeks = (ChartWeeks - 1 downTo 0).map { weeksAgo ->
            toTrainingWeek(currentWeek.minusWeeks(weeksAgo.toLong()))
        },
        recentWorkouts = completed.takeLast(RecentLimit).reversed(),
    )
}
