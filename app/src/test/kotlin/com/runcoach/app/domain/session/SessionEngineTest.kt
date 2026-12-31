package com.runcoach.app.domain.session

import com.runcoach.app.InMemorySessionRepository
import com.runcoach.app.InMemoryWorkoutRepository
import com.runcoach.app.domain.model.StepKind
import com.runcoach.app.domain.model.WorkoutStep
import com.runcoach.app.domain.model.WorkoutType
import com.runcoach.app.workout
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SessionEngineTest {
    private val steps = listOf(
        WorkoutStep(StepKind.WARM_UP, 60.seconds),
        WorkoutStep(StepKind.RUN, 90.seconds),
        WorkoutStep(StepKind.WALK, 30.seconds),
    )
    private val interval = workout(1, type = WorkoutType.INTERVAL).copy(steps = steps)
    private val workouts = InMemoryWorkoutRepository(interval, workout(2))
    private val sessions = InMemorySessionRepository(workouts)

    /** Segue o tempo virtual do teste; [skew] simula o aparelho dormindo sem executar nada. */
    private inner class TestClock(private val scope: TestScope) : SessionClock {
        var skew = 1_000_000L
        var boot = 1

        override fun elapsedRealtimeMs() = scope.testScheduler.currentTime + skew

        override fun bootCount() = boot
    }

    private fun TestScope.engine(clock: TestClock = TestClock(this)) =
        SessionEngine(workouts, sessions, clock)

    private fun TestScope.execute(engine: SessionEngine) =
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { engine.run() }

    private fun TestScope.advance(duration: kotlin.time.Duration) {
        advanceTimeBy(duration)
        runCurrent()
    }

    private val SessionEngine.progress get() = checkNotNull(snapshot.value).progress
    private val SessionEngine.status get() = snapshot.value?.session?.status

    @Test
    fun `avanca sozinho pelas etapas no instante exato`() = runTest {
        val engine = engine()
        engine.start(1)
        execute(engine)
        assertEquals(StepKind.WARM_UP, engine.progress.step.kind)

        advance(59.seconds)
        assertEquals(0, engine.progress.stepIndex)
        advance(1.seconds)
        assertEquals(StepKind.RUN, engine.progress.step.kind)
        assertEquals(90.seconds, engine.progress.stepRemaining)
        advance(90.seconds)
        assertEquals(StepKind.WALK, engine.progress.step.kind)
        assertNull(engine.progress.nextStep)
    }

    @Test
    fun `conclui no fim, para de contar e marca o treino`() = runTest {
        val engine = engine()
        engine.start(1)
        execute(engine)

        advance(3.minutes)
        assertEquals(SessionStatus.COMPLETED, engine.status)
        assertEquals(3.minutes, engine.progress.totalElapsed)
        assertTrue(workouts.observeWorkout(1).first()!!.isCompleted)
        assertNull(sessions.findActive())

        advance(5.minutes)
        assertEquals(3.minutes, engine.progress.totalElapsed)
        engine.dismissCompleted()
        assertNull(engine.snapshot.value)
    }

    @Test
    fun `tempo restante e exato mesmo com inicio fora do segundo cheio`() = runTest {
        val clock = TestClock(this)
        val engine = engine(clock)
        engine.start(1)
        clock.skew += 12_345
        execute(engine)

        assertEquals(60.seconds - 12_345.milliseconds, engine.progress.stepRemaining)
        assertEquals(3.minutes - 12_345.milliseconds, engine.progress.totalRemaining)
        // A atualização seguinte cai no próximo segundo cheio: 47 s.
        advance(655.milliseconds)
        assertEquals(47.seconds, engine.progress.stepRemaining)
    }

    @Test
    fun `pausa interrompe a contagem e a retomada continua do mesmo ponto`() = runTest {
        val engine = engine()
        engine.start(1)
        execute(engine)
        advance(70.seconds)
        engine.pause()

        advance(1.minutes * 30)
        assertEquals(SessionStatus.PAUSED, engine.status)
        assertEquals(70.seconds, engine.progress.totalElapsed)

        engine.resume()
        assertEquals(80.seconds, engine.progress.stepRemaining)
        advance(80.seconds)
        assertEquals(StepKind.WALK, engine.progress.step.kind)
    }

    @Test
    fun `varias pausas curtas nao acumulam erro`() = runTest {
        val engine = engine()
        engine.start(1)
        execute(engine)
        repeat(40) {
            advance(1_234.milliseconds)
            engine.pause()
            advance(777.milliseconds)
            engine.resume()
        }

        assertEquals(1_234.milliseconds * 40, engine.progress.totalElapsed)
    }

    @Test
    fun `encerrar antes do fim libera a sessao sem concluir o treino`() = runTest {
        val engine = engine()
        engine.start(1)
        execute(engine)
        advance(10.seconds)
        engine.cancel()

        assertNull(engine.snapshot.value)
        assertEquals(SessionStatus.CANCELLED, sessions.all.single().status)
        assertEquals(10.seconds, sessions.all.single().elapsedAtAnchor)
        assertFalse(workouts.observeWorkout(1).first()!!.isCompleted)
        assertTrue(engine.start(1))
    }

    @Test
    fun `nao inicia uma segunda sessao, nem mesmo em outro processo`() = runTest {
        val engine = engine()
        assertTrue(engine.start(1))
        assertFalse(engine.start(1))
        assertFalse(engine.start(2))
        assertFalse(engine().start(2))
        assertEquals(1, sessions.all.size)
    }

    @Test
    fun `nao inicia treino inexistente, concluido ou sem etapas`() = runTest {
        workouts.save(interval.copy(id = 3, isCompleted = true))
        workouts.save(interval.copy(id = 4, steps = emptyList()))
        val engine = engine()

        assertFalse(engine.start(99))
        assertFalse(engine.start(3))
        assertFalse(engine.start(4))
        assertNull(engine.snapshot.value)
    }

    @Test
    fun `depois de um atraso do aparelho vai direto para a etapa correta`() = runTest {
        val clock = TestClock(this)
        val engine = engine(clock)
        engine.start(1)
        execute(engine)
        advance(5.seconds)

        // 150 s sem nenhuma execução: aquecimento e corrida terminaram nesse intervalo.
        clock.skew += 150_000
        advance(1.seconds)

        assertEquals(StepKind.WALK, engine.progress.step.kind)
        assertEquals(156.seconds, engine.progress.totalElapsed)
    }

    @Test
    fun `quem volta a observar recebe o tempo atual`() = runTest {
        val engine = engine()
        engine.start(1)
        execute(engine)
        advance(100.seconds)

        assertEquals(50.seconds, engine.snapshot.first()!!.progress.stepRemaining)
    }

    @Test
    fun `processo recriado em seguida continua contando`() = runTest {
        val clock = TestClock(this)
        val first = engine(clock)
        first.start(1)
        val job = execute(first)
        advance(65.seconds)
        job.cancel()

        advance(20.seconds)
        val second = engine(clock)
        second.restore()

        assertEquals(SessionStatus.RUNNING, second.status)
        assertEquals(85.seconds, second.progress.totalElapsed)
    }

    @Test
    fun `apos longa ausencia volta pausado no ultimo ponto salvo`() = runTest {
        val clock = TestClock(this)
        val first = engine(clock)
        first.start(1)
        val job = execute(first)
        advance(65.seconds)
        job.cancel()

        advance(3.minutes * 60)
        val second = engine(clock)
        second.restore()

        assertEquals(SessionStatus.PAUSED, second.status)
        // Último ponto: a troca de etapa aos 60 s.
        assertEquals(60.seconds, second.progress.totalElapsed)
        assertFalse(workouts.observeWorkout(1).first()!!.isCompleted)
    }

    @Test
    fun `reinicio do aparelho invalida o relogio e volta pausado`() = runTest {
        val clock = TestClock(this)
        val first = engine(clock)
        first.start(1)
        val job = execute(first)
        advance(30.seconds)
        job.cancel()

        clock.boot = 2
        clock.skew = 0
        val second = engine(clock)
        second.restore()
        assertEquals(SessionStatus.PAUSED, second.status)
        assertEquals(30.seconds, second.progress.totalElapsed)

        second.resume()
        execute(second)
        advance(10.seconds)
        assertEquals(40.seconds, second.progress.totalElapsed)
    }

    @Test
    fun `sessao pausada e recuperada pausada`() = runTest {
        val clock = TestClock(this)
        val first = engine(clock)
        first.start(1)
        val job = execute(first)
        advance(42.seconds)
        first.pause()
        job.cancel()

        advance(10.minutes)
        val second = engine(clock)
        second.restore()

        assertEquals(SessionStatus.PAUSED, second.status)
        assertEquals(42.seconds, second.progress.totalElapsed)
    }
}
