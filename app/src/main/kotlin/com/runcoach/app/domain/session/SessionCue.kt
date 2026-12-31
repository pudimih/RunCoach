package com.runcoach.app.domain.session

import com.runcoach.app.domain.model.WorkoutStep
import kotlin.time.Duration.Companion.seconds

/** Momentos do treino que merecem aviso por voz ou vibração. */
sealed interface SessionCue {
    data class Started(val step: WorkoutStep) : SessionCue

    data class StepStarted(val step: WorkoutStep) : SessionCue

    /** A etapa atual está acabando; [next] é nulo quando ela é a última. */
    data class StepEnding(val next: WorkoutStep?) : SessionCue

    data object Paused : SessionCue

    data object Resumed : SessionCue

    data object Completed : SessionCue

    data object Cancelled : SessionCue
}

val EndingWarning = 10.seconds

/** Etapas mais curtas que isto não têm aviso de encerramento, para não acumular falas. */
private val MinStepForWarning = 30.seconds

/** Acima disto, uma sessão vista pela primeira vez foi recuperada, e não iniciada agora. */
private val FreshSession = 3.seconds

/**
 * Compara dois estados consecutivos e devolve no máximo um aviso. Se o aparelho atrasar e várias
 * etapas passarem de uma vez, só a etapa atual é anunciada.
 */
fun cueBetween(previous: SessionSnapshot?, current: SessionSnapshot?): SessionCue? {
    if (current == null) {
        return if (previous?.session?.isActive == true) SessionCue.Cancelled else null
    }
    val status = current.session.status
    val progress = current.progress
    if (previous == null || previous.session.id != current.session.id) {
        val isFresh = status == SessionStatus.RUNNING && progress.totalElapsed < FreshSession
        return if (isFresh) SessionCue.Started(progress.step) else null
    }

    val previousStatus = previous.session.status
    return when {
        status == SessionStatus.COMPLETED ->
            if (previousStatus != SessionStatus.COMPLETED) SessionCue.Completed else null
        status == SessionStatus.PAUSED ->
            if (previousStatus == SessionStatus.RUNNING) SessionCue.Paused else null
        status != SessionStatus.RUNNING -> null
        previousStatus == SessionStatus.PAUSED -> SessionCue.Resumed
        progress.stepIndex != previous.progress.stepIndex -> SessionCue.StepStarted(progress.step)
        progress.step.duration >= MinStepForWarning &&
            previous.progress.stepRemaining > EndingWarning &&
            progress.stepRemaining <= EndingWarning -> SessionCue.StepEnding(progress.nextStep)
        else -> null
    }
}
