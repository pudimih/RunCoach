package com.runcoach.app.services

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first

private const val Tag = "VoiceGuide"
private const val RetrySuffix = "-retry"

private val Brazilian: Locale = Locale.forLanguageTag("pt-BR")

/**
 * Voz do sistema. Abaixa a música enquanto fala e devolve o volume em seguida; se o áudio estiver
 * ocupado, como em uma ligação, a fala é descartada.
 */
class TextToSpeechVoiceGuide(context: Context) : VoiceGuide {
    private enum class Engine { STARTING, READY, UNAVAILABLE }

    private val audioManager = context.getSystemService(AudioManager::class.java)
    private val audioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()
    private val focusRequest =
        AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            .setAudioAttributes(audioAttributes)
            .build()

    // Os avisos do TextToSpeech chegam em outra thread; tudo abaixo é protegido por este lock.
    private val lock = Any()
    private var engine = Engine.STARTING
    private var nextId = 0
    private var mainVoice: Voice? = null
    private var fallbackVoice: Voice? = null

    /** Falas ainda não terminadas, por identificador, na ordem em que foram pedidas. */
    private val pending = MutableStateFlow<Map<String, String>>(emptyMap())

    private val tts = TextToSpeech(context.applicationContext, ::onEngineStarted)

    override fun speak(message: String, interrupt: Boolean): Unit = synchronized(lock) {
        if (engine == Engine.UNAVAILABLE) return
        if (interrupt) {
            pending.value = emptyMap()
            if (engine == Engine.READY) tts.stop()
        }
        val id = (nextId++).toString()
        pending.value += id to message
        if (engine == Engine.READY) enqueue(id, message, mainVoice)
    }

    override suspend fun awaitSilence() {
        pending.first { it.isEmpty() }
    }

    override fun release() = synchronized(lock) {
        engine = Engine.UNAVAILABLE
        pending.value = emptyMap()
        audioManager.abandonAudioFocusRequest(focusRequest)
        tts.shutdown()
    }

    private fun onEngineStarted(status: Int): Unit = synchronized(lock) {
        if (engine != Engine.STARTING) return
        if (status != TextToSpeech.SUCCESS) {
            Log.w(Tag, "TextToSpeech indisponível: $status")
            engine = Engine.UNAVAILABLE
            pending.value = emptyMap()
            return
        }
        selectVoices()
        tts.setAudioAttributes(audioAttributes)
        tts.setOnUtteranceProgressListener(progressListener)
        engine = Engine.READY
        pending.value.forEach { (id, message) -> enqueue(id, message, mainVoice) }
    }

    /**
     * Prefere uma voz em português já instalada. As que dependem de internet falham com a tela
     * bloqueada, quando o Android corta a rede, e em trechos sem sinal; para esses casos fica
     * reservada uma voz instalada de outro idioma. Falar com sotaque é melhor do que ficar mudo.
     */
    private fun selectVoices() {
        tts.setLanguage(Brazilian)
        // Alguns serviços de voz devolvem nulo aqui, apesar da assinatura.
        val installed = tts.voices.orEmpty().filter { voice ->
            !voice.isNetworkConnectionRequired &&
                TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED !in voice.features
        }
        val portuguese = installed.filter { it.locale.language == Brazilian.language }.maxWithOrNull(
            compareBy<Voice> { it.locale.country == Brazilian.country }.thenBy { it.quality },
        )
        mainVoice = portuguese ?: tts.voice
        if (portuguese == null) {
            // O espanhol é o que pronuncia o português de forma mais próxima.
            fallbackVoice = installed.maxWithOrNull(
                compareBy<Voice> { it.locale.language == "es" }.thenBy { it.quality },
            )
            Log.w(Tag, "Sem voz em português instalada; reserva: ${fallbackVoice?.name}")
        }
    }

    private fun enqueue(id: String, message: String, voice: Voice?) {
        if (voice != null) tts.voice = voice
        val focus = audioManager.requestAudioFocus(focusRequest)
        val isAccepted = focus == AudioManager.AUDIOFOCUS_REQUEST_GRANTED &&
            tts.speak(message, TextToSpeech.QUEUE_ADD, null, id) == TextToSpeech.SUCCESS
        if (!isAccepted) onFinished(id)
    }

    /** Repete a mensagem uma única vez com a voz reserva. */
    private fun onFailed(id: String): Unit = synchronized(lock) {
        val message = pending.value[id] ?: return
        val fallback = fallbackVoice
        if (fallback == null || id.endsWith(RetrySuffix)) {
            onFinished(id)
        } else {
            val retryId = id + RetrySuffix
            pending.value = pending.value - id + (retryId to message)
            enqueue(retryId, message, fallback)
        }
    }

    private fun onFinished(id: String): Unit = synchronized(lock) {
        if (id !in pending.value) return
        pending.value -= id
        if (pending.value.isEmpty()) audioManager.abandonAudioFocusRequest(focusRequest)
    }

    private val progressListener = object : UtteranceProgressListener() {
        override fun onStart(utteranceId: String) = Unit

        override fun onDone(utteranceId: String) = onFinished(utteranceId)

        @Deprecated("Exigido pela classe base")
        override fun onError(utteranceId: String) = onFailed(utteranceId)

        override fun onError(utteranceId: String, errorCode: Int) = onFailed(utteranceId)

        override fun onStop(utteranceId: String, interrupted: Boolean) = onFinished(utteranceId)
    }
}
