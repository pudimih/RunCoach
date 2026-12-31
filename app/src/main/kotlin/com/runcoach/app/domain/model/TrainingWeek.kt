package com.runcoach.app.domain.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import kotlin.time.Duration

data class TrainingDay(val date: LocalDate, val workouts: List<Workout>) {
    val hasPending: Boolean get() = workouts.any { it.isPending }

    val isCompleted: Boolean get() = !hasPending && workouts.any { it.isSession }
}

/** Sete dias consecutivos, de segunda a domingo, inclusive os que não têm treino. */
data class TrainingWeek(val days: List<TrainingDay>) {
    val start: LocalDate get() = days.first().date

    val sessions: List<Workout> get() = days.flatMap { it.workouts }.filter { it.isSession }

    val completedSessions: List<Workout> get() = sessions.filter { it.isCompleted }

    /** Soma das durações previstas dos treinos concluídos. */
    val completedDuration: Duration get() = completedSessions.totalPlannedDuration()

    val activeDays: Int get() = days.count { day -> day.workouts.any { it.isSession && it.isCompleted } }
}

fun LocalDate.startOfWeek(): LocalDate = with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

fun List<Workout>.toTrainingWeek(start: LocalDate): TrainingWeek {
    val byDate = groupBy { it.scheduledDate }
    return TrainingWeek(
        days = (0L..6L).map { offset ->
            val date = start.plusDays(offset)
            TrainingDay(date, byDate[date].orEmpty())
        },
    )
}

fun List<Workout>.totalPlannedDuration(): Duration =
    fold(Duration.ZERO) { total, workout -> total + workout.plannedDuration }
