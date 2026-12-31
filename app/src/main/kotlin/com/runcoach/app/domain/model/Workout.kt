package com.runcoach.app.domain.model

import java.time.LocalDate
import kotlin.time.Duration

enum class WorkoutType { RUN, WALK, INTERVAL, REST }

enum class StepKind { WARM_UP, RUN, WALK, COOL_DOWN }

data class WorkoutStep(val kind: StepKind, val duration: Duration)

/** Treino agendado. O resultado da execução entra com a etapa do cronômetro. */
data class Workout(
    val id: Long = 0,
    val title: String,
    val scheduledDate: LocalDate,
    val type: WorkoutType,
    val description: String = "",
    val steps: List<WorkoutStep> = emptyList(),
    val isCompleted: Boolean = false,
) {
    val plannedDuration: Duration
        get() = steps.fold(Duration.ZERO) { total, step -> total + step.duration }

    /** Quantidade de trechos de corrida de um treino intervalado; zero nos demais tipos. */
    val intervalCount: Int
        get() = if (type == WorkoutType.INTERVAL) steps.count { it.kind == StepKind.RUN } else 0

    /** Dias de descanso fazem parte do plano, mas não contam como treino a executar. */
    val isSession: Boolean get() = type != WorkoutType.REST

    val isPending: Boolean get() = isSession && !isCompleted
}
