package com.runcoach.app.data.repository

import com.runcoach.app.data.local.dao.WorkoutDao
import com.runcoach.app.data.local.entity.toDomain
import com.runcoach.app.data.local.entity.toEntity
import com.runcoach.app.domain.model.Workout
import com.runcoach.app.domain.repository.WorkoutRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomWorkoutRepository(private val dao: WorkoutDao) : WorkoutRepository {
    override fun observeWorkouts(start: LocalDate, end: LocalDate): Flow<List<Workout>> =
        dao.observeBetween(start.toEpochDay(), end.toEpochDay())
            .map { entities -> entities.map { it.toDomain() } }

    override fun observeWorkout(id: Long): Flow<Workout?> =
        dao.observeById(id).map { it?.toDomain() }

    override suspend fun save(workout: Workout): Long = dao.save(workout.toEntity())
}
