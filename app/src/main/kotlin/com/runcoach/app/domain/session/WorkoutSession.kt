package com.runcoach.app.domain.session

import com.runcoach.app.domain.model.WorkoutStep
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

enum class SessionStatus { RUNNING, PAUSED, COMPLETED, CANCELLED }

/**
 * Execução de um treino. A posição nunca é contada segundo a segundo: ela é calculada a partir do
 * tempo já corrido até [anchorMs] mais o que passou desde então no relógio monotônico.
 *
 * @property elapsedAtAnchor tempo ativo acumulado, sem pausas, no instante [anchorMs].
 * @property anchorMs instante de referência em `SystemClock.elapsedRealtime()`.
 * @property bootCount inicialização do aparelho à qual [anchorMs] pertence.
 */
data class WorkoutSession(
    val id: Long = 0,
    val workoutId: Long,
    val title: String,
    val steps: List<WorkoutStep>,
    val status: SessionStatus,
    val elapsedAtAnchor: Duration,
    val anchorMs: Long,
    val bootCount: Int,
) {
    val isActive: Boolean get() = status == SessionStatus.RUNNING || status == SessionStatus.PAUSED

    val totalDuration: Duration get() = steps.fold(Duration.ZERO) { sum, step -> sum + step.duration }

    fun elapsedAt(nowMs: Long): Duration {
        val sinceAnchor = if (status == SessionStatus.RUNNING) {
            (nowMs - anchorMs).coerceAtLeast(0).milliseconds
        } else {
            Duration.ZERO
        }
        return (elapsedAtAnchor + sinceAnchor).coerceAtMost(totalDuration)
    }

    /** Incorpora o tempo corrido até [nowMs] e passa a contar a partir dele. */
    fun anchoredAt(nowMs: Long, status: SessionStatus = this.status): WorkoutSession =
        copy(elapsedAtAnchor = elapsedAt(nowMs), anchorMs = nowMs, status = status)

    fun progressAt(nowMs: Long): SessionProgress {
        val elapsed = elapsedAt(nowMs)
        var stepStart = Duration.ZERO
        steps.forEachIndexed { index, step ->
            val stepEnd = stepStart + step.duration
            if (elapsed < stepEnd || index == steps.lastIndex) {
                return SessionProgress(
                    stepIndex = index,
                    step = step,
                    nextStep = steps.getOrNull(index + 1),
                    stepElapsed = elapsed - stepStart,
                    totalElapsed = elapsed,
                    totalDuration = totalDuration,
                )
            }
            stepStart = stepEnd
        }
        error("Uma sessão precisa de ao menos uma etapa")
    }
}

data class SessionProgress(
    val stepIndex: Int,
    val step: WorkoutStep,
    val nextStep: WorkoutStep?,
    val stepElapsed: Duration,
    val totalElapsed: Duration,
    val totalDuration: Duration,
) {
    val stepRemaining: Duration get() = step.duration - stepElapsed

    val totalRemaining: Duration get() = totalDuration - totalElapsed

    val stepFraction: Float get() = (stepElapsed / step.duration).toFloat()

    val totalFraction: Float get() = (totalElapsed / totalDuration).toFloat()

    val isFinished: Boolean get() = totalElapsed >= totalDuration
}

data class SessionSnapshot(val session: WorkoutSession, val progress: SessionProgress)
