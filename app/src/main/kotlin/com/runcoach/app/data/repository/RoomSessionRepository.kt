package com.runcoach.app.data.repository

import com.runcoach.app.data.local.dao.WorkoutSessionDao
import com.runcoach.app.data.local.entity.toDomain
import com.runcoach.app.data.local.entity.toEntity
import com.runcoach.app.domain.repository.SessionRepository
import com.runcoach.app.domain.session.WorkoutSession

class RoomSessionRepository(private val dao: WorkoutSessionDao) : SessionRepository {
    override suspend fun findActive(): WorkoutSession? = dao.findActive()?.toDomain()

    override suspend fun create(session: WorkoutSession): Long? =
        dao.insertIfNoneActive(session.toEntity())

    override suspend fun update(session: WorkoutSession) = dao.update(session.toEntity())

    override suspend fun complete(session: WorkoutSession) = dao.complete(session.toEntity())
}
