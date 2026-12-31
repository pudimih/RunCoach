package com.runcoach.app.services

/** Instruções por voz durante o treino. */
interface VoiceGuide {
    /**
     * Fala [message] depois das anteriores. Com [interrupt], descarta o que estiver na fila, para
     * que a resposta a um comando não espere avisos que já não valem.
     */
    fun speak(message: String, interrupt: Boolean = false)

    /** Suspende até terminar tudo o que foi pedido. */
    suspend fun awaitSilence()

    fun release()
}
