package com.runcoach.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.runcoach.app.domain.model.Workout
import java.time.LocalDate

@Entity(tableName = "workouts", indices = [Index("scheduled_epoch_day")])
data class WorkoutEntity(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val title: String,
    @ColumnInfo(name = "scheduled_epoch_day") val scheduledEpochDay: Long,
    @ColumnInfo(name = "is_completed") val isCompleted: Boolean,
)

fun WorkoutEntity.toDomain() = Workout(
    id = id,
    title = title,
    scheduledDate = LocalDate.ofEpochDay(scheduledEpochDay),
    isCompleted = isCompleted,
)

fun Workout.toEntity() = WorkoutEntity(
    id = id,
    title = title,
    scheduledEpochDay = scheduledDate.toEpochDay(),
    isCompleted = isCompleted,
)
