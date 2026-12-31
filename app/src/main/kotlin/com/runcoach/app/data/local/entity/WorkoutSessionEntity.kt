package com.runcoach.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.runcoach.app.domain.model.StepKind
import com.runcoach.app.domain.model.WorkoutStep
import com.runcoach.app.domain.session.SessionStatus
import com.runcoach.app.domain.session.WorkoutSession
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/**
 * Sem chave estrangeira para o treino: o histórico deve sobreviver à edição ou à remoção dele.
 * Pelo mesmo motivo, [steps] é uma cópia das etapas no momento do início ("RUN:90,WALK:60").
 */
@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long,
    @ColumnInfo(name = "workout_id") val workoutId: Long,
    val title: String,
    val steps: String,
    val status: SessionStatus,
    @ColumnInfo(name = "elapsed_ms") val elapsedMs: Long,
    @ColumnInfo(name = "anchor_ms") val anchorMs: Long,
    @ColumnInfo(name = "boot_count") val bootCount: Int,
)

fun WorkoutSessionEntity.toDomain() = WorkoutSession(
    id = id,
    workoutId = workoutId,
    title = title,
    steps = steps.split(',').map { step ->
        val (kind, seconds) = step.split(':')
        WorkoutStep(StepKind.valueOf(kind), seconds.toLong().seconds)
    },
    status = status,
    elapsedAtAnchor = elapsedMs.milliseconds,
    anchorMs = anchorMs,
    bootCount = bootCount,
)

fun WorkoutSession.toEntity() = WorkoutSessionEntity(
    id = id,
    workoutId = workoutId,
    title = title,
    steps = steps.joinToString(",") { "${it.kind.name}:${it.duration.inWholeSeconds}" },
    status = status,
    elapsedMs = elapsedAtAnchor.inWholeMilliseconds,
    anchorMs = anchorMs,
    bootCount = bootCount,
)
