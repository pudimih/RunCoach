package com.runcoach.app.data

import com.runcoach.app.data.local.entity.toDomain
import com.runcoach.app.data.local.entity.toEntity
import com.runcoach.app.domain.model.StepKind
import com.runcoach.app.domain.model.WorkoutStep
import com.runcoach.app.domain.session.SessionStatus
import com.runcoach.app.domain.session.WorkoutSession
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import org.junit.Assert.assertEquals
import org.junit.Test

class WorkoutSessionEntityTest {
    @Test
    fun `conversao preserva todos os tipos de etapa e os milissegundos`() {
        val session = WorkoutSession(
            id = 3,
            workoutId = 9,
            title = "Teste",
            steps = StepKind.entries.mapIndexed { index, kind -> WorkoutStep(kind, (30 + index).seconds) },
            status = SessionStatus.PAUSED,
            elapsedAtAnchor = 12_345.milliseconds,
            anchorMs = 987_654_321,
            bootCount = 4,
        )

        assertEquals(session, session.toEntity().toDomain())
    }
}
