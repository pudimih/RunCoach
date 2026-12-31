package com.runcoach.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.runcoach.app.data.local.entity.WorkoutEntity
import com.runcoach.app.data.local.entity.WorkoutStepEntity
import com.runcoach.app.data.local.entity.WorkoutWithSteps
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
    @Transaction
    @Query(
        """
        SELECT * FROM workouts
        WHERE scheduled_epoch_day BETWEEN :startEpochDay AND :endEpochDay
        ORDER BY scheduled_epoch_day, id
        """,
    )
    fun observeBetween(startEpochDay: Long, endEpochDay: Long): Flow<List<WorkoutWithSteps>>

    @Transaction
    @Query("SELECT * FROM workouts WHERE id = :id")
    fun observeById(id: Long): Flow<WorkoutWithSteps?>

    /** Substituir um treino apaga em cascata as etapas antigas, regravadas em seguida. */
    @Transaction
    suspend fun save(item: WorkoutWithSteps): Long {
        val id = insertOrReplace(item.workout)
        insertSteps(item.steps.map { it.copy(workoutId = id) })
        return id
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrReplace(workout: WorkoutEntity): Long

    @Insert
    suspend fun insertSteps(steps: List<WorkoutStepEntity>)
}
