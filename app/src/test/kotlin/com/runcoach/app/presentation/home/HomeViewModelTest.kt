package com.runcoach.app.presentation.home

import com.runcoach.app.domain.model.Workout
import com.runcoach.app.domain.repository.WorkoutRepository
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val today = LocalDate.of(2030, 1, 10)
    private val repository = InMemoryWorkoutRepository()

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `comeca carregando`() {
        assertEquals(HomeUiState.Loading, HomeViewModel(repository) { today }.uiState.value)
    }

    @Test
    fun `mostra somente os treinos de hoje e reage a novos treinos`() = runTest {
        val viewModel = HomeViewModel(repository) { today }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        assertEquals(HomeUiState.Ready(emptyList()), viewModel.uiState.value)

        val todayWorkout = Workout(id = 1, title = "Hoje", scheduledDate = today)
        repository.save(todayWorkout)
        repository.save(Workout(id = 2, title = "Amanhã", scheduledDate = today.plusDays(1)))

        assertEquals(HomeUiState.Ready(listOf(todayWorkout)), viewModel.uiState.value)
    }
}

private class InMemoryWorkoutRepository : WorkoutRepository {
    private val workouts = MutableStateFlow(emptyList<Workout>())

    override fun observeWorkouts(start: LocalDate, end: LocalDate): Flow<List<Workout>> =
        workouts.map { all -> all.filter { it.scheduledDate in start..end } }

    override suspend fun save(workout: Workout): Long {
        workouts.value += workout
        return workout.id
    }
}
