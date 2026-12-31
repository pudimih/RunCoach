package com.runcoach.app.domain

import com.runcoach.app.Today
import com.runcoach.app.domain.model.StepKind
import com.runcoach.app.domain.model.WorkoutStep
import com.runcoach.app.domain.model.WorkoutType
import com.runcoach.app.domain.model.startOfWeek
import com.runcoach.app.domain.model.toTrainingWeek
import com.runcoach.app.workout
import java.time.LocalDate
import kotlin.time.Duration.Companion.minutes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TrainingWeekTest {
    private val monday = LocalDate.of(2030, 1, 7)

    @Test
    fun `semana comeca na segunda`() {
        assertEquals(monday, monday.startOfWeek())
        assertEquals(monday, monday.plusDays(6).startOfWeek())
        assertEquals(monday.plusDays(7), monday.plusDays(7).startOfWeek())
    }

    @Test
    fun `descanso nao conta como treino e ignora dias de fora`() {
        val week = listOf(
            workout(1, monday, minutes = 20, isCompleted = true),
            workout(2, monday.plusDays(1), WorkoutType.REST),
            workout(3, monday.plusDays(2)),
            workout(4, monday.plusDays(7), isCompleted = true),
        ).toTrainingWeek(monday)

        assertEquals(7, week.days.size)
        assertEquals(2, week.sessions.size)
        assertEquals(1, week.activeDays)
        assertEquals(20.minutes, week.completedDuration)
        assertFalse(week.days[1].isCompleted)
    }

    @Test
    fun `dia so fica concluido quando todos os treinos terminam`() {
        val partial = listOf(workout(1, isCompleted = true), workout(2))
        val done = partial.map { it.copy(isCompleted = true) }

        assertFalse(partial.toTrainingWeek(monday).days.first { it.date == Today }.isCompleted)
        assertTrue(done.toTrainingWeek(monday).days.first { it.date == Today }.isCompleted)
    }

    @Test
    fun `intervalos contam apenas corridas de treinos intervalados`() {
        val steps = listOf(
            WorkoutStep(StepKind.WARM_UP, 5.minutes),
            WorkoutStep(StepKind.RUN, 1.minutes),
            WorkoutStep(StepKind.WALK, 2.minutes),
            WorkoutStep(StepKind.RUN, 1.minutes),
        )
        val interval = workout(1, type = WorkoutType.INTERVAL).copy(steps = steps)

        assertEquals(2, interval.intervalCount)
        assertEquals(9.minutes, interval.plannedDuration)
        assertEquals(0, interval.copy(type = WorkoutType.RUN).intervalCount)
    }
}
