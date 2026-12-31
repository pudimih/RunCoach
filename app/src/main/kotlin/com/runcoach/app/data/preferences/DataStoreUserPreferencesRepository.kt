package com.runcoach.app.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import com.runcoach.app.domain.model.UserPreferences
import com.runcoach.app.domain.repository.UserPreferencesRepository
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.userPreferencesDataStore by preferencesDataStore(name = "user_preferences")

private val VOICE_GUIDANCE_ENABLED = booleanPreferencesKey("voice_guidance_enabled")

class DataStoreUserPreferencesRepository(context: Context) : UserPreferencesRepository {
    private val dataStore = context.applicationContext.userPreferencesDataStore

    override val preferences: Flow<UserPreferences> = dataStore.data
        // Falha de leitura em disco: segue com os valores padrão em vez de derrubar o app.
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { stored ->
            val defaults = UserPreferences()
            UserPreferences(
                voiceGuidanceEnabled = stored[VOICE_GUIDANCE_ENABLED]
                    ?: defaults.voiceGuidanceEnabled,
            )
        }

    override suspend fun setVoiceGuidanceEnabled(enabled: Boolean) {
        dataStore.edit { it[VOICE_GUIDANCE_ENABLED] = enabled }
    }
}
