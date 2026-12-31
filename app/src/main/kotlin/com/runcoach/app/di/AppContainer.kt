package com.runcoach.app.di

import android.content.Context
import com.runcoach.app.data.local.RunCoachDatabase
import com.runcoach.app.data.preferences.DataStoreUserPreferencesRepository
import com.runcoach.app.data.repository.RoomSessionRepository
import com.runcoach.app.data.repository.RoomWorkoutRepository
import com.runcoach.app.domain.repository.UserPreferencesRepository
import com.runcoach.app.domain.repository.WorkoutRepository
import com.runcoach.app.domain.session.SessionEngine
import com.runcoach.app.services.session.ServiceSessionController
import com.runcoach.app.services.session.SystemSessionClock

/**
 * Injeção de dependências manual: suficiente para um único módulo e evita um framework de DI.
 * As dependências são criadas apenas no primeiro uso.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    private val database by lazy { RunCoachDatabase.create(appContext) }

    val workoutRepository: WorkoutRepository by lazy {
        RoomWorkoutRepository(database.workoutDao())
    }

    val userPreferencesRepository: UserPreferencesRepository by lazy {
        DataStoreUserPreferencesRepository(appContext)
    }

    /** Único no processo: o serviço e a interface precisam ver a mesma sessão. */
    val sessionEngine: SessionEngine by lazy {
        SessionEngine(
            workoutRepository = workoutRepository,
            sessionRepository = RoomSessionRepository(database.workoutSessionDao()),
            clock = SystemSessionClock(appContext),
        )
    }

    val sessionController: ServiceSessionController by lazy {
        ServiceSessionController(appContext, sessionEngine)
    }
}
