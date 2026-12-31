package com.runcoach.app.services.session

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.content.ContextCompat
import com.runcoach.app.domain.session.SessionController
import com.runcoach.app.domain.session.SessionEngine
import com.runcoach.app.domain.session.SessionSnapshot
import com.runcoach.app.domain.session.SessionStatus
import kotlinx.coroutines.flow.StateFlow

/** Encaminha os comandos ao serviço, que é quem os aplica ao motor. */
class ServiceSessionController(
    private val context: Context,
    private val engine: SessionEngine,
) : SessionController {
    override val snapshot: StateFlow<SessionSnapshot?> = engine.snapshot

    override fun start(workoutId: Long) = send(
        SessionService.intent(context, SessionService.ActionStart)
            .putExtra(SessionService.ExtraWorkoutId, workoutId),
    )

    override fun pause() = send(SessionService.intent(context, SessionService.ActionPause))

    override fun resume() = send(SessionService.intent(context, SessionService.ActionResume))

    override fun cancel() = send(SessionService.intent(context, SessionService.ActionCancel))

    override fun dismissCompleted() = engine.dismissCompleted()

    /** Ao abrir o app: recupera a sessão salva e religa o serviço se ela estiver em andamento. */
    suspend fun reconnect() {
        engine.restore()
        if (engine.snapshot.value?.session?.status == SessionStatus.RUNNING) {
            send(SessionService.intent(context, SessionService.ActionRestore))
        }
    }

    private fun send(intent: Intent) {
        try {
            ContextCompat.startForegroundService(context, intent)
        } catch (error: IllegalStateException) {
            // Só ocorre se o app sair da tela entre o toque e este ponto; nada foi alterado.
            Log.w("SessionController", "Serviço não iniciado", error)
        }
    }
}
