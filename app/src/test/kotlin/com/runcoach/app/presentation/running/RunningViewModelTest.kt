package com.runcoach.app.presentation.running

import com.runcoach.app.InMemoryWorkoutRepository
import com.runcoach.app.MainDispatcherRule
import com.runcoach.app.Today
import com.runcoach.app.domain.model.Workout
import com.runcoach.app.domain.model.WorkoutType
import com.runcoach.app.domain.session.SessionController
import com.runcoach.app.domain.session.SessionSnapshot
import com.runcoach.app.domain.session.SessionStatus
import com.runcoach.app.domain.session.WorkoutSession
import com.runcoach.app.observe
import com.runcoach.app.workout
import kotlin.time.Duration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class RunningViewModelTest {
    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val next = workout(4, Today.plusDays(1))
    private val repository = InMemoryWorkoutRepository(
        workout(1, Today.minusDays(1)),
        workout(2, isCompleted = true),
        workout(3, type = WorkoutType.REST),
        next,
        workout(5, Today.plusDays(2)),
    )

    private val controller = FakeSessionController()

    @Test
    fun `sem selecao usa o proximo treino pendente`() = runTest {
        val state = backgroundScope.observe(RunningViewModel(repository, controller) { Today }.uiState)

        assertEquals(RunningUiState.Ready(Today, next), state.value)
    }

    @Test
    fun `usa o treino selecionado`() = runTest {
        val state = backgroundScope.observe(RunningViewModel(repository, controller, 5) { Today }.uiState)

        assertEquals(5L, (state.value as RunningUiState.Ready).workout.id)
    }

    @Test
    fun `treino inexistente resulta em estado vazio`() = runTest {
        val state = backgroundScope.observe(RunningViewModel(repository, controller, 99) { Today }.uiState)

        assertEquals(RunningUiState.Empty, state.value)
    }

    @Test
    fun `sessao ativa aparece no lugar da preparacao, seja qual for o treino aberto`() = runTest {
        val viewModel = RunningViewModel(repository, controller, 5) { Today }
        val state = backgroundScope.observe(viewModel.uiState)
        viewModel.start()
        assertEquals(5L, controller.startedId)

        controller.snapshot.value = snapshotOf(next)
        assertEquals(RunningUiState.Session(snapshotOf(next)), state.value)

        controller.snapshot.value = null
        assertEquals(5L, (state.value as RunningUiState.Ready).workout.id)
    }

    private fun snapshotOf(workout: Workout): SessionSnapshot {
        val session = WorkoutSession(
            id = 1,
            workoutId = workout.id,
            title = workout.title,
            steps = workout.steps,
            status = SessionStatus.RUNNING,
            elapsedAtAnchor = Duration.ZERO,
            anchorMs = 0,
            bootCount = 1,
        )
        return SessionSnapshot(session, session.progressAt(0))
    }
}

private class FakeSessionController : SessionController {
    override val snapshot = MutableStateFlow<SessionSnapshot?>(null)
    var startedId: Long? = null

    override fun start(workoutId: Long) {
        startedId = workoutId
    }

    override fun pause() = Unit

    override fun resume() = Unit

    override fun cancel() = Unit

    override fun dismissCompleted() = Unit
}
