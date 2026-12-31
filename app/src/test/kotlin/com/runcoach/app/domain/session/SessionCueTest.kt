package com.runcoach.app.domain.session

import com.runcoach.app.domain.model.StepKind
import com.runcoach.app.domain.model.WorkoutStep
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SessionCueTest {
    private val run = WorkoutStep(StepKind.RUN, 60.seconds)
    private val sprint = WorkoutStep(StepKind.RUN, 20.seconds)
    private val walk = WorkoutStep(StepKind.WALK, 30.seconds)

    private fun at(
        elapsed: Duration,
        status: SessionStatus = SessionStatus.RUNNING,
    ): SessionSnapshot {
        val session = WorkoutSession(
            id = 1,
            workoutId = 1,
            title = "Teste",
            steps = listOf(run, sprint, walk),
            status = status,
            elapsedAtAnchor = elapsed,
            anchorMs = 0,
            bootCount = 1,
        )
        return SessionSnapshot(session, session.progressAt(0))
    }

    @Test
    fun `sequencia completa gera um aviso por momento, sem repeticao`() {
        val states = (0..109).map { at(it.seconds) } + at(110.seconds, SessionStatus.COMPLETED)
        val cues = (listOf(null) + states).zipWithNext { a, b -> cueBetween(a, b) }.filterNotNull()

        assertEquals(
            listOf(
                SessionCue.Started(run),
                SessionCue.StepEnding(sprint),
                // A etapa de 20 s é curta demais para um aviso de encerramento.
                SessionCue.StepStarted(sprint),
                SessionCue.StepStarted(walk),
                SessionCue.StepEnding(null),
                SessionCue.Completed,
            ),
            cues,
        )
    }

    @Test
    fun `atraso que pula etapas anuncia so a atual`() {
        assertEquals(SessionCue.StepStarted(walk), cueBetween(at(5.seconds), at(85.seconds)))
    }

    @Test
    fun `pausa, retomada e encerramento`() {
        val running = at(5.seconds)
        val paused = at(5.seconds, SessionStatus.PAUSED)

        assertEquals(SessionCue.Paused, cueBetween(running, paused))
        assertEquals(SessionCue.Resumed, cueBetween(paused, running))
        assertEquals(SessionCue.Cancelled, cueBetween(paused, null))
    }

    @Test
    fun `sessao recuperada nao anuncia inicio e descartar o resumo e silencioso`() {
        assertNull(cueBetween(null, at(40.seconds)))
        assertNull(cueBetween(null, at(0.seconds, SessionStatus.PAUSED)))
        assertNull(cueBetween(at(110.seconds, SessionStatus.COMPLETED), null))
    }
}
