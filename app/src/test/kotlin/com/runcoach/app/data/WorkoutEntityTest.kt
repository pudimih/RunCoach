package com.runcoach.app.data

import com.runcoach.app.data.local.entity.toDomain
import com.runcoach.app.data.local.entity.toEntity
import com.runcoach.app.domain.model.Workout
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class WorkoutEntityTest {
    @Test
    fun `conversao para entidade e de volta preserva o treino`() {
        val workout = Workout(
            id = 7,
            title = "Teste",
            scheduledDate = LocalDate.of(2028, 2, 29),
            isCompleted = true,
        )

        assertEquals(workout, workout.toEntity().toDomain())
    }
}
