package com.runcoach.app.domain.repository

import com.runcoach.app.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    val preferences: Flow<UserPreferences>

    suspend fun setVoiceGuidanceEnabled(enabled: Boolean)
}
