package com.runcoach.app.domain.model

data class UserPreferences(
    val displayName: String? = null,
    val voiceGuidanceEnabled: Boolean = true,
)
