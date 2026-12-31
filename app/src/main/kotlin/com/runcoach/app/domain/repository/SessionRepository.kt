package com.runcoach.app.domain.repository

import com.runcoach.app.domain.session.WorkoutSession

interface SessionRepository {
    /** Sessão em andamento ou pausada, se houver. */
    suspend fun findActive(): WorkoutSession?

    /** Grava uma nova sessão e devolve seu identificador, ou nulo se já houver uma ativa. */
    suspend fun create(session: WorkoutSession): Long?

    suspend fun update(session: WorkoutSession)

    /** Grava o fim da sessão e marca o treino como concluído, de forma atômica. */
    suspend fun complete(session: WorkoutSession)
}
