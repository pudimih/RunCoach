package com.runcoach.app.presentation.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

/**
 * Tema do RunCoach, sempre claro por padrão e sem cores dinâmicas.
 *
 * Para o tema escuro bastará criar outro [ColorScheme] e passá-lo aqui, pois os componentes só
 * dependem dos papéis de cor. As barras do sistema (MainActivity) e a janela inicial (themes.xml)
 * também precisarão acompanhar.
 */
@Composable
fun RunCoachTheme(
    colorScheme: ColorScheme = LightColorScheme,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = colorScheme,
        typography = RunCoachTypography,
        shapes = RunCoachShapes,
        content = content,
    )
}
