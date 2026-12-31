package com.runcoach.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.runcoach.app.domain.model.StepKind
import com.runcoach.app.domain.model.Workout
import com.runcoach.app.domain.model.WorkoutStep
import com.runcoach.app.domain.model.WorkoutType
import java.time.LocalDate
import kotlin.time.Duration.Companion.seconds

@Entity(tableName = "workouts", indices = [Index("scheduled_epoch_day")])
data class WorkoutEntity(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val title: String,
    @ColumnInfo(name = "scheduled_epoch_day") val scheduledEpochDay: Long,
    @ColumnInfo(name = "is_completed") val isCompleted: Boolean,
    // Os valores padrão atendem à migração da versão 1, que não tinha estas colunas.
    @ColumnInfo(defaultValue = "RUN") val type: WorkoutType,
    @ColumnInfo(defaultValue = "") val description: String,
)

@Entity(
    tableName = "workout_steps",
    primaryKeys = ["workout_id", "position"],
    foreignKeys = [
        ForeignKey(
            entity = WorkoutEntity::class,
            parentColumns = ["id"],
            childColumns = ["workout_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class WorkoutStepEntity(
    @ColumnInfo(name = "workout_id") val workoutId: Long,
    val position: Int,
    val kind: StepKind,
    @ColumnInfo(name = "duration_seconds") val durationSeconds: Long,
)

data class WorkoutWithSteps(
    @Embedded val workout: WorkoutEntity,
    @Relation(parentColumn = "id", entityColumn = "workout_id")
    val steps: List<WorkoutStepEntity>,
)

fun WorkoutWithSteps.toDomain() = Workout(
    id = workout.id,
    title = workout.title,
    scheduledDate = LocalDate.ofEpochDay(workout.scheduledEpochDay),
    type = workout.type,
    description = workout.description,
    // O Room não garante a ordem de uma @Relation.
    steps = steps.sortedBy { it.position }.map { WorkoutStep(it.kind, it.durationSeconds.seconds) },
    isCompleted = workout.isCompleted,
)

fun Workout.toEntity() = WorkoutWithSteps(
    workout = WorkoutEntity(
        id = id,
        title = title,
        scheduledEpochDay = scheduledDate.toEpochDay(),
        isCompleted = isCompleted,
        type = type,
        description = description,
    ),
    steps = steps.mapIndexed { index, step ->
        WorkoutStepEntity(
            workoutId = id,
            position = index,
            kind = step.kind,
            durationSeconds = step.duration.inWholeSeconds,
        )
    },
)
