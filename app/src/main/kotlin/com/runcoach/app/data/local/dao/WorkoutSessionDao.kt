package com.runcoach.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.runcoach.app.data.local.entity.WorkoutSessionEntity

@Dao
interface WorkoutSessionDao {
    @Query("SELECT * FROM workout_sessions WHERE status IN ('RUNNING', 'PAUSED') LIMIT 1")
    suspend fun findActive(): WorkoutSessionEntity?

    @Transaction
    suspend fun insertIfNoneActive(session: WorkoutSessionEntity): Long? =
        if (findActive() == null) insert(session) else null

    @Transaction
    suspend fun complete(session: WorkoutSessionEntity) {
        update(session)
        markWorkoutCompleted(session.workoutId)
    }

    @Insert
    suspend fun insert(session: WorkoutSessionEntity): Long

    @Update
    suspend fun update(session: WorkoutSessionEntity)

    @Query("UPDATE workouts SET is_completed = 1 WHERE id = :workoutId")
    suspend fun markWorkoutCompleted(workoutId: Long)
}
