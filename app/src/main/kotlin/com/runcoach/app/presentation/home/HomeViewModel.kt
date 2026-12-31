package com.runcoach.app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.runcoach.app.domain.model.TrainingWeek
import com.runcoach.app.domain.model.Workout
import com.runcoach.app.domain.model.startOfWeek
import com.runcoach.app.domain.model.toTrainingWeek
import com.runcoach.app.domain.repository.UserPreferencesRepository
import com.runcoach.app.domain.repository.WorkoutRepository
import java.time.LocalDate
import java.time.LocalDateTime
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class DayPeriod { MORNING, AFTERNOON, EVENING }

sealed interface HomeUiState {
    data object Loading : HomeUiState

    /** [plan] é nulo quando não há treinos desta semana em diante. */
    data class Ready(
        val today: LocalDate,
        val dayPeriod: DayPeriod,
        val displayName: String?,
        val plan: HomePlan?,
    ) : HomeUiState
}

data class HomePlan(
    val todayWorkouts: List<Workout>,
    val week: TrainingWeek,
    val nextWorkout: Workout?,
)

class HomeViewModel(
    workoutRepository: WorkoutRepository,
    private val preferencesRepository: UserPreferencesRepository,
    now: () -> LocalDateTime = LocalDateTime::now,
) : ViewModel() {
    // A data é lida a cada nova coleta, para acompanhar a virada do dia ao reabrir o app.
    val uiState: StateFlow<HomeUiState> = flow {
        val dateTime = now()
        val today = dateTime.toLocalDate()
        emitAll(
            combine(
                workoutRepository.observeWorkouts(start = today.startOfWeek()),
                preferencesRepository.preferences,
            ) { workouts, preferences ->
                HomeUiState.Ready(
                    today = today,
                    dayPeriod = dayPeriodAt(dateTime.hour),
                    displayName = preferences.displayName,
                    plan = if (workouts.isEmpty()) null else workouts.toHomePlan(today),
                )
            },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState.Loading)

    fun setDisplayName(name: String) {
        viewModelScope.launch { preferencesRepository.setDisplayName(name) }
    }
}

private fun List<Workout>.toHomePlan(today: LocalDate) = HomePlan(
    todayWorkouts = filter { it.scheduledDate == today },
    week = toTrainingWeek(today.startOfWeek()),
    nextWorkout = firstOrNull { it.isPending && it.scheduledDate > today },
)

private fun dayPeriodAt(hour: Int) = when (hour) {
    in 5..11 -> DayPeriod.MORNING
    in 12..17 -> DayPeriod.AFTERNOON
    else -> DayPeriod.EVENING
}
