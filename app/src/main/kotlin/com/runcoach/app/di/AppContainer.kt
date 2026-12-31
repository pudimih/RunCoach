package com.runcoach.app.di

import android.content.Context
import com.runcoach.app.data.local.RunCoachDatabase
import com.runcoach.app.data.preferences.DataStoreUserPreferencesRepository
import com.runcoach.app.data.repository.RoomWorkoutRepository
import com.runcoach.app.domain.repository.UserPreferencesRepository
import com.runcoach.app.domain.repository.WorkoutRepository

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
}
