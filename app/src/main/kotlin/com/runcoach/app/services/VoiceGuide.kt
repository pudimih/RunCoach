package com.runcoach.app.services

/** Instruções por voz durante o treino. A implementação virá com a etapa do temporizador. */
interface VoiceGuide {
    fun speak(message: String)

    fun stop()
}
