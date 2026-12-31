package com.runcoach.app.domain.session

import com.runcoach.app.domain.repository.SessionRepository
import com.runcoach.app.domain.repository.WorkoutRepository
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Relógio que não muda com ajustes de hora e continua contando com o aparelho em repouso. */
interface SessionClock {
    fun elapsedRealtimeMs(): Long

    /** Muda a cada reinicialização, quando os instantes anteriores perdem o sentido. */
    fun bootCount(): Int
}

private val CheckpointInterval = 10.seconds

/**
 * Se o app ficou morto por mais tempo que isto, não há como saber se a pessoa seguiu correndo sem
 * orientação. A sessão volta pausada no último ponto salvo.
 */
private val MaxRecoverableGap = 1.minutes

/**
 * Única fonte de verdade da sessão em andamento. Não conhece tela nem serviço: o serviço mantém
 * [run] ativo e a interface apenas observa [snapshot].
 */
class SessionEngine(
    private val workoutRepository: WorkoutRepository,
    private val sessionRepository: SessionRepository,
    private val clock: SessionClock,
) {
    private val mutex = Mutex()
    private val _snapshot = MutableStateFlow<SessionSnapshot?>(null)

    /** Sessão ativa ou recém-concluída; nulo quando não há nenhuma. */
    val snapshot: StateFlow<SessionSnapshot?> = _snapshot.asStateFlow()

    /** Inicia o treino, a menos que já exista uma sessão ativa ou que ele não tenha etapas. */
    suspend fun start(workoutId: Long): Boolean = mutex.withLock {
        restoreIfNeeded()
        if (activeSession() != null) return false
        val workout = workoutRepository.observeWorkout(workoutId).first() ?: return false
        val steps = workout.steps.filter { it.duration > Duration.ZERO }
        if (!workout.isPending || steps.isEmpty()) return false

        val session = WorkoutSession(
            workoutId = workout.id,
            title = workout.title,
            steps = steps,
            status = SessionStatus.RUNNING,
            elapsedAtAnchor = Duration.ZERO,
            anchorMs = clock.elapsedRealtimeMs(),
            bootCount = clock.bootCount(),
        )
        val id = sessionRepository.create(session) ?: return false
        // A contagem parte daqui, e não de antes da gravação no banco.
        publish(session.copy(id = id, anchorMs = clock.elapsedRealtimeMs()))
        true
    }

    suspend fun pause() = mutex.withLock {
        val session = activeSession() ?: return@withLock
        if (session.status != SessionStatus.RUNNING) return@withLock
        val now = clock.elapsedRealtimeMs()
        if (session.progressAt(now).isFinished) {
            complete(session, now)
        } else {
            val paused = session.anchoredAt(now, SessionStatus.PAUSED)
            publish(paused, now)
            sessionRepository.update(paused)
        }
    }

    suspend fun resume() = mutex.withLock {
        restoreIfNeeded()
        val session = activeSession() ?: return@withLock
        if (session.status != SessionStatus.PAUSED) return@withLock
        val now = clock.elapsedRealtimeMs()
        val resumed = session.anchoredAt(now, SessionStatus.RUNNING)
            .copy(bootCount = clock.bootCount())
        publish(resumed, now)
        sessionRepository.update(resumed)
    }

    /** Encerra antes do fim. O treino continua pendente no plano. */
    suspend fun cancel() = mutex.withLock {
        restoreIfNeeded()
        val session = activeSession() ?: return@withLock
        sessionRepository.update(
            session.anchoredAt(clock.elapsedRealtimeMs(), SessionStatus.CANCELLED),
        )
        _snapshot.value = null
    }

    /** Recupera a sessão salva se o processo tiver sido recriado. */
    suspend fun restore() = mutex.withLock { restoreIfNeeded() }

    /** Descarta o resumo de uma sessão já concluída. */
    fun dismissCompleted() {
        _snapshot.update { current -> current?.takeIf { it.session.isActive } }
    }

    /** Mantém a contagem enquanto a corrotina estiver ativa. */
    suspend fun run() {
        snapshot
            .map { it?.session?.status == SessionStatus.RUNNING }
            .distinctUntilChanged()
            .collectLatest { isRunning ->
                while (isRunning) {
                    val wait = tick() ?: break
                    delay(wait)
                }
            }
    }

    /** Atualiza o estado e devolve quanto falta para o próximo segundo cheio da etapa. */
    private suspend fun tick(): Duration? = mutex.withLock {
        val session = activeSession()?.takeIf { it.status == SessionStatus.RUNNING } ?: return null
        val now = clock.elapsedRealtimeMs()
        val progress = session.progressAt(now)
        if (progress.isFinished) {
            complete(session, now)
            return null
        }

        val sinceCheckpoint = (now - session.anchorMs).milliseconds
        val stepChanged = progress.stepIndex != _snapshot.value?.progress?.stepIndex
        if (stepChanged || sinceCheckpoint >= CheckpointInterval) {
            val checkpoint = session.anchoredAt(now)
            publish(checkpoint, now)
            sessionRepository.update(checkpoint)
        } else {
            publish(session, now)
        }

        // Recalculado após a gravação, para que a demora dela não atrase a próxima atualização.
        val remainingMs = session.progressAt(clock.elapsedRealtimeMs()).stepRemaining.inWholeMilliseconds
        val untilNextSecond = remainingMs % 1_000
        (if (untilNextSecond == 0L) 1_000 else untilNextSecond).milliseconds
    }

    private suspend fun complete(session: WorkoutSession, nowMs: Long) {
        val completed = session.anchoredAt(nowMs, SessionStatus.COMPLETED)
        // Gravar antes de publicar: ao ver a conclusão, run() cancela a corrotina que a gravaria.
        sessionRepository.complete(completed)
        publish(completed, nowMs)
    }

    private suspend fun restoreIfNeeded() {
        if (_snapshot.value != null) return
        val saved = sessionRepository.findActive() ?: return
        val now = clock.elapsedRealtimeMs()
        val gap = (now - saved.anchorMs).milliseconds
        val canContinue = saved.status == SessionStatus.PAUSED || (
            saved.bootCount == clock.bootCount() &&
                gap >= Duration.ZERO &&
                gap <= MaxRecoverableGap
            )
        if (canContinue) {
            publish(saved, now)
        } else {
            val paused = saved.copy(status = SessionStatus.PAUSED)
            publish(paused, now)
            sessionRepository.update(paused)
        }
    }

    private fun activeSession(): WorkoutSession? = _snapshot.value?.session?.takeIf { it.isActive }

    private fun publish(session: WorkoutSession, nowMs: Long = clock.elapsedRealtimeMs()) {
        _snapshot.value = SessionSnapshot(session, session.progressAt(nowMs))
    }
}
