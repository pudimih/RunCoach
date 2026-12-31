package com.runcoach.app.data

import com.runcoach.app.data.local.entity.toDomain
import com.runcoach.app.data.local.entity.toEntity
import com.runcoach.app.domain.model.StepKind
import com.runcoach.app.domain.model.Workout
import com.runcoach.app.domain.model.WorkoutStep
import com.runcoach.app.domain.model.WorkoutType
import java.time.LocalDate
import kotlin.time.Duration.Companion.seconds
import org.junit.Assert.assertEquals
import org.junit.Test

class WorkoutEntityTest {
    private val workout = Workout(
        id = 7,
        title = "Teste",
        scheduledDate = LocalDate.of(2028, 2, 29),
        type = WorkoutType.INTERVAL,
        description = "Descrição",
        steps = listOf(
            WorkoutStep(StepKind.WARM_UP, 300.seconds),
            WorkoutStep(StepKind.RUN, 90.seconds),
            WorkoutStep(StepKind.WALK, 60.seconds),
        ),
        isCompleted = true,
    )

    @Test
    fun `conversao para entidade e de volta preserva o treino`() {
        assertEquals(workout, workout.toEntity().toDomain())
    }

    @Test
    fun `etapas voltam em ordem mesmo se o banco as devolver embaralhadas`() {
        val entity = workout.toEntity()

        assertEquals(workout, entity.copy(steps = entity.steps.reversed()).toDomain())
    }
}
