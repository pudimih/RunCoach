package com.runcoach.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.runcoach.app.data.local.entity.WorkoutEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
    @Query(
        """
        SELECT * FROM workouts
        WHERE scheduled_epoch_day BETWEEN :startEpochDay AND :endEpochDay
        ORDER BY scheduled_epoch_day, id
        """,
    )
    fun observeBetween(startEpochDay: Long, endEpochDay: Long): Flow<List<WorkoutEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrReplace(workout: WorkoutEntity): Long
}
