package com.runcoach.app.presentation.progress

import com.runcoach.app.InMemoryWorkoutRepository
import com.runcoach.app.MainDispatcherRule
import com.runcoach.app.Today
import com.runcoach.app.observe
import com.runcoach.app.workout
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ProgressViewModelTest {
    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    @Test
    fun `treinos apenas planejados nao geram estatisticas`() = runTest {
        val repository = InMemoryWorkoutRepository(workout(1))
        val state = backgroundScope.observe(ProgressViewModel(repository) { Today }.uiState)

        assertEquals(ProgressUiState.Empty, state.value)
    }

    @Test
    fun `totais incluem todo o historico e o grafico so as ultimas oito semanas`() = runTest {
        val repository = InMemoryWorkoutRepository(
            workout(1, Today.minusWeeks(8), minutes = 10, isCompleted = true),
            workout(2, Today.minusWeeks(7), minutes = 20, isCompleted = true),
            workout(3, Today, minutes = 40, isCompleted = true),
            workout(4, Today.plusDays(1), minutes = 80),
        )
        val state = backgroundScope.observe(ProgressViewModel(repository) { Today }.uiState)

        val ready = state.value as ProgressUiState.Ready
        assertEquals(3, ready.completedCount)
        assertEquals(70.minutes, ready.totalDuration)
        assertEquals(8, ready.weeks.size)
        assertEquals(20.minutes, ready.weeks.first().completedDuration)
        assertEquals(40.minutes, ready.weeks.last().completedDuration)
        assertEquals(listOf(3L, 2L, 1L), ready.recentWorkouts.map { it.id })
    }
}
