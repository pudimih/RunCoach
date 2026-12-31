package com.runcoach.app.presentation.running

import com.runcoach.app.InMemoryWorkoutRepository
import com.runcoach.app.MainDispatcherRule
import com.runcoach.app.Today
import com.runcoach.app.domain.model.WorkoutType
import com.runcoach.app.observe
import com.runcoach.app.workout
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

    @Test
    fun `sem selecao usa o proximo treino pendente`() = runTest {
        val state = backgroundScope.observe(RunningViewModel(repository) { Today }.uiState)

        assertEquals(RunningUiState.Ready(Today, next), state.value)
    }

    @Test
    fun `usa o treino selecionado`() = runTest {
        val state = backgroundScope.observe(RunningViewModel(repository, 5) { Today }.uiState)

        assertEquals(5L, (state.value as RunningUiState.Ready).workout.id)
    }

    @Test
    fun `treino inexistente resulta em estado vazio`() = runTest {
        val state = backgroundScope.observe(RunningViewModel(repository, 99) { Today }.uiState)

        assertEquals(RunningUiState.Empty, state.value)
    }
}
