package com.runcoach.app.services.session

import android.app.Notification
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.core.app.ServiceCompat
import com.runcoach.app.RunCoachApplication
import com.runcoach.app.domain.session.SessionCue
import com.runcoach.app.domain.session.SessionSnapshot
import com.runcoach.app.domain.session.SessionStatus
import com.runcoach.app.domain.session.cueBetween
import com.runcoach.app.services.TextToSpeechVoiceGuide
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Mantém a sessão viva com o app minimizado ou a tela bloqueada. Não guarda estado do treino:
 * executa o SessionEngine e reflete o que ele publica em notificação, voz e vibração.
 *
 * Tudo aqui roda na thread principal, o que dispensa sincronização dos campos.
 */
class SessionService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val container by lazy { (application as RunCoachApplication).container }
    private val engine by lazy { container.sessionEngine }
    private val notification by lazy { SessionNotification(this) }
    private val voice by lazy { TextToSpeechVoiceGuide(this) }
    private val announcer by lazy { SessionAnnouncer(this, voice, SessionHaptics(this)) }
    private val wakeLock by lazy {
        getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "RunCoach:session")
            .apply { setReferenceCounted(false) }
    }

    private var execution: Job? = null
    private var lastStartId = 0

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        lastStartId = startId
        // O Android exige a notificação poucos segundos após cada startForegroundService.
        val current = engine.snapshot.value
        if (!enterForeground(current?.let(notification::of) ?: notification.preparing())) {
            stopSelf()
            return START_NOT_STICKY
        }

        scope.launch {
            when (intent?.action) {
                ActionStart -> engine.start(intent.getLongExtra(ExtraWorkoutId, 0))
                // Inclui o intent nulo, usado quando o sistema recria o serviço.
                else -> engine.restore()
            }
            if (engine.snapshot.value?.session?.isActive == true) ensureExecuting()
            when (intent?.action) {
                ActionPause -> engine.pause()
                ActionResume -> engine.resume()
                ActionCancel -> engine.cancel()
            }
            if (execution == null) stopSelfResult(startId)
        }
        return START_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        wakeLock.release()
        voice.release()
        super.onDestroy()
    }

    private fun ensureExecuting() {
        if (execution != null) return
        execution = scope.launch {
            val counting = launch { engine.run() }
            var previous: SessionSnapshot? = null
            engine.snapshot.first { current ->
                onSnapshot(previous, current)
                previous = current
                current?.session?.isActive != true
            }
            counting.cancel()
            // A última fala não pode ser cortada pelo fim do serviço.
            withTimeoutOrNull(MaxFarewell) { voice.awaitSilence() }
            execution = null
            // Não tem efeito se outro comando chegou nesse meio-tempo.
            stopSelfResult(lastStartId)
        }
    }

    private suspend fun onSnapshot(previous: SessionSnapshot?, current: SessionSnapshot?) {
        val cue = cueBetween(previous, current)
        if (cue != null) announce(cue)
        if (current == null) return

        val hasChanged = previous?.session?.status != current.session.status ||
            previous.progress.stepIndex != current.progress.stepIndex
        if (hasChanged) {
            enterForeground(notification.of(current))
            updateWakeLock(current)
        }
    }

    private suspend fun announce(cue: SessionCue) {
        val preferences = container.userPreferencesRepository.preferences.first()
        announcer.announce(cue, isVoiceEnabled = preferences.voiceGuidanceEnabled)
    }

    /** Sem isto, a CPU dormiria com a tela apagada e as transições atrasariam. */
    private fun updateWakeLock(snapshot: SessionSnapshot) {
        when (snapshot.session.status) {
            SessionStatus.RUNNING -> {
                val limit = snapshot.progress.totalRemaining + WakeLockMargin
                wakeLock.acquire(limit.inWholeMilliseconds)
            }
            SessionStatus.PAUSED -> wakeLock.release()
            // Mantido até onDestroy, para a fala final sair com a tela bloqueada.
            SessionStatus.COMPLETED, SessionStatus.CANCELLED -> Unit
        }
    }

    private fun enterForeground(content: Notification): Boolean = try {
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH
        } else {
            0
        }
        ServiceCompat.startForeground(this, NotificationId, content, type)
        true
    } catch (error: IllegalStateException) {
        // O sistema pode negar ao recriar o serviço em segundo plano. A sessão está no banco e é
        // recuperada quando o app for aberto.
        Log.w("SessionService", "Primeiro plano negado", error)
        false
    }

    companion object {
        const val ActionStart = "com.runcoach.app.session.START"
        const val ActionPause = "com.runcoach.app.session.PAUSE"
        const val ActionResume = "com.runcoach.app.session.RESUME"
        const val ActionCancel = "com.runcoach.app.session.CANCEL"
        const val ActionRestore = "com.runcoach.app.session.RESTORE"
        const val ExtraWorkoutId = "workout_id"

        private const val NotificationId = 1
        private val MaxFarewell = 10.seconds
        private val WakeLockMargin = 1.minutes

        fun intent(context: Context, action: String): Intent =
            Intent(context, SessionService::class.java).setAction(action)
    }
}
