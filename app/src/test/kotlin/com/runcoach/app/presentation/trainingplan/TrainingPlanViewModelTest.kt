package com.runcoach.app.presentation.trainingplan

import com.runcoach.app.InMemoryWorkoutRepository
import com.runcoach.app.MainDispatcherRule
import com.runcoach.app.Today
import com.runcoach.app.observe
import com.runcoach.app.workout
import java.time.LocalDate
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class TrainingPlanViewModelTest {
    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private fun viewModel(repository: InMemoryWorkoutRepository, today: LocalDate = Today) =
        TrainingPlanViewModel(repository) { today }

    @Test
    fun `sem treinos o plano fica vazio`() = runTest {
        val state = backgroundScope.observe(viewModel(InMemoryWorkoutRepository()).uiState)

        assertEquals(TrainingPlanUiState.Empty, state.value)
    }

    @Test
    fun `comeca em hoje e troca para a data selecionada`() = runTest {
        val friday = workout(1, Today.plusDays(1))
        val viewModel = viewModel(InMemoryWorkoutRepository(friday))
        val state = backgroundScope.observe(viewModel.uiState)
        assertEquals(Today, (state.value as TrainingPlanUiState.Ready).selectedDay.date)

        viewModel.selectDate(friday.scheduledDate)

        assertEquals(
            listOf(friday),
            (state.value as TrainingPlanUiState.Ready).selectedDay.workouts,
        )
    }

    @Test
    fun `selecao fora da semana atual volta para hoje`() = runTest {
        val viewModel = viewModel(InMemoryWorkoutRepository(workout(1)))
        val state = backgroundScope.observe(viewModel.uiState)

        viewModel.selectDate(Today.minusWeeks(1))

        assertEquals(Today, (state.value as TrainingPlanUiState.Ready).selectedDay.date)
    }
}
