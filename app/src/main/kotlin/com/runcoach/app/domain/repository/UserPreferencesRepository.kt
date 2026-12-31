package com.runcoach.app.domain.repository

import com.runcoach.app.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    val preferences: Flow<UserPreferences>

    /** Um nome em branco remove o nome salvo. */
    suspend fun setDisplayName(name: String)

    suspend fun setVoiceGuidanceEnabled(enabled: Boolean)
}
