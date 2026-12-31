package com.runcoach.app.presentation.home

import com.runcoach.app.InMemoryUserPreferencesRepository
import com.runcoach.app.InMemoryWorkoutRepository
import com.runcoach.app.MainDispatcherRule
import com.runcoach.app.Today
import com.runcoach.app.domain.model.WorkoutType
import com.runcoach.app.observe
import com.runcoach.app.workout
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {
    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val preferences = InMemoryUserPreferencesRepository()

    private fun viewModel(repository: InMemoryWorkoutRepository, hour: Int = 9) =
        HomeViewModel(repository, preferences) { Today.atTime(hour, 0) }

    @Test
    fun `comeca carregando`() {
        assertEquals(HomeUiState.Loading, viewModel(InMemoryWorkoutRepository()).uiState.value)
    }

    @Test
    fun `sem treinos nao ha plano, e ele surge ao salvar um treino`() = runTest {
        val repository = InMemoryWorkoutRepository()
        val state = backgroundScope.observe(viewModel(repository).uiState)
        assertNull((state.value as HomeUiState.Ready).plan)

        repository.save(workout(1))

        assertEquals(listOf(workout(1)), (state.value as HomeUiState.Ready).plan?.todayWorkouts)
    }

    @Test
    fun `proximo treino ignora hoje, descanso e concluidos`() = runTest {
        val next = workout(4, Today.plusDays(12))
        val repository = InMemoryWorkoutRepository(
            workout(1),
            workout(2, Today.plusDays(1), WorkoutType.REST),
            workout(3, Today.plusDays(2), isCompleted = true),
            next,
        )
        val state = backgroundScope.observe(viewModel(repository).uiState)

        assertEquals(next, (state.value as HomeUiState.Ready).plan?.nextWorkout)
    }

    @Test
    fun `saudacao acompanha o horario`() = runTest {
        val expected = mapOf(
            4 to DayPeriod.EVENING,
            5 to DayPeriod.MORNING,
            12 to DayPeriod.AFTERNOON,
            18 to DayPeriod.EVENING,
        )
        expected.forEach { (hour, period) ->
            val viewModel = viewModel(InMemoryWorkoutRepository(), hour)
            val state = backgroundScope.observe(viewModel.uiState)
            assertEquals(period, (state.value as HomeUiState.Ready).dayPeriod)
        }
    }

    @Test
    fun `nome salvo aparece no estado`() = runTest {
        val viewModel = viewModel(InMemoryWorkoutRepository())
        val state = backgroundScope.observe(viewModel.uiState)

        viewModel.setDisplayName(" Ana ")

        assertEquals("Ana", (state.value as HomeUiState.Ready).displayName)
    }
}
