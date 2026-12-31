package com.runcoach.app.domain.repository

import com.runcoach.app.domain.model.Workout
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface WorkoutRepository {
    /** Treinos entre [start] e [end], ambos inclusivos, em ordem de data. */
    fun observeWorkouts(start: LocalDate, end: LocalDate): Flow<List<Workout>>

    /** Insere ou atualiza o treino e devolve seu identificador. */
    suspend fun save(workout: Workout): Long
}
