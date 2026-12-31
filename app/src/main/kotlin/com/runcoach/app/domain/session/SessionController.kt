package com.runcoach.app.domain.session

import kotlinx.coroutines.flow.StateFlow

/** Comandos da sessão disponíveis para a interface. */
interface SessionController {
    val snapshot: StateFlow<SessionSnapshot?>

    fun start(workoutId: Long)

    fun pause()

    fun resume()

    fun cancel()

    fun dismissCompleted()
}
