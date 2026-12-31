package com.runcoach.app.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

/** Tema claro único: a identidade do RunCoach não usa modo escuro nem cores dinâmicas. */
@Composable
fun RunCoachTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RunCoachColors,
        typography = RunCoachTypography,
        shapes = RunCoachShapes,
        content = content,
    )
}
