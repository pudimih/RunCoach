package com.runcoach.app.domain.model

import java.time.LocalDate

/** Treino agendado. Intervalos e métricas de execução entram com as respectivas funcionalidades. */
data class Workout(
    val id: Long = 0,
    val title: String,
    val scheduledDate: LocalDate,
    val isCompleted: Boolean = false,
)
