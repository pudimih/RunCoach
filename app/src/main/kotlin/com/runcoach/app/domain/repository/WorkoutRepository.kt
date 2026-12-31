package com.runcoach.app.domain.repository

import com.runcoach.app.domain.model.Workout
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface WorkoutRepository {
    /** Treinos entre [start] e [end], ambos inclusivos, em ordem de data. */
    fun observeWorkouts(
        start: LocalDate = LocalDate.MIN,
        end: LocalDate = LocalDate.MAX,
    ): Flow<List<Workout>>

    /** Emite `null` quando o treino não existe. */
    fun observeWorkout(id: Long): Flow<Workout?>

    /** Insere ou substitui o treino, com suas etapas, e devolve seu identificador. */
    suspend fun save(workout: Workout): Long
}
