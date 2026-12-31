package com.runcoach.app

import com.runcoach.app.domain.model.StepKind
import com.runcoach.app.domain.model.UserPreferences
import com.runcoach.app.domain.model.Workout
import com.runcoach.app.domain.model.WorkoutStep
import com.runcoach.app.domain.model.WorkoutType
import com.runcoach.app.domain.repository.SessionRepository
import com.runcoach.app.domain.repository.UserPreferencesRepository
import com.runcoach.app.domain.repository.WorkoutRepository
import com.runcoach.app.domain.session.WorkoutSession
import java.time.LocalDate
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/** Quinta-feira; a semana vai de 7 a 13 de janeiro. */
val Today: LocalDate = LocalDate.of(2030, 1, 10)

fun workout(
    id: Long,
    date: LocalDate = Today,
    type: WorkoutType = WorkoutType.RUN,
    minutes: Int = 30,
    isCompleted: Boolean = false,
) = Workout(
    id = id,
    title = "Treino $id",
    scheduledDate = date,
    type = type,
    steps = if (type == WorkoutType.REST) {
        emptyList()
    } else {
        listOf(WorkoutStep(StepKind.RUN, minutes.minutes))
    },
    isCompleted = isCompleted,
)

class InMemoryWorkoutRepository(vararg initial: Workout) : WorkoutRepository {
    private val workouts = MutableStateFlow(initial.toList())

    override fun observeWorkouts(start: LocalDate, end: LocalDate): Flow<List<Workout>> =
        workouts.map { all ->
            all.filter { it.scheduledDate in start..end }.sortedBy { it.scheduledDate }
        }

    override fun observeWorkout(id: Long): Flow<Workout?> =
        workouts.map { all -> all.find { it.id == id } }

    override suspend fun save(workout: Workout): Long {
        workouts.update { all -> all.filterNot { it.id == workout.id } + workout }
        return workout.id
    }
}

class InMemoryUserPreferencesRepository : UserPreferencesRepository {
    override val preferences = MutableStateFlow(UserPreferences())

    override suspend fun setDisplayName(name: String) {
        preferences.update { it.copy(displayName = name.trim().ifEmpty { null }) }
    }

    override suspend fun setVoiceGuidanceEnabled(enabled: Boolean) {
        preferences.update { it.copy(voiceGuidanceEnabled = enabled) }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule : TestWatcher() {
    override fun starting(description: Description) = Dispatchers.setMain(UnconfinedTestDispatcher())

    override fun finished(description: Description) = Dispatchers.resetMain()
}

/** Mantém o estado ativo durante o teste, como a tela faria. */
@OptIn(ExperimentalCoroutinesApi::class)
fun <T> CoroutineScope.observe(state: StateFlow<T>): StateFlow<T> {
    launch(UnconfinedTestDispatcher()) { state.collect {} }
    return state
}

class InMemorySessionRepository(
    private val workouts: WorkoutRepository,
) : SessionRepository {
    var all = emptyList<WorkoutSession>()
        private set

    override suspend fun findActive(): WorkoutSession? = all.find { it.isActive }

    override suspend fun create(session: WorkoutSession): Long? {
        if (findActive() != null) return null
        val id = all.size + 1L
        all = all + session.copy(id = id)
        return id
    }

    override suspend fun update(session: WorkoutSession) {
        all = all.map { if (it.id == session.id) session else it }
    }

    override suspend fun complete(session: WorkoutSession) {
        update(session)
        workouts.observeWorkout(session.workoutId).first()?.let {
            workouts.save(it.copy(isCompleted = true))
        }
    }
}
