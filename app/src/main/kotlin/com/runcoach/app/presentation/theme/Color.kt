package com.runcoach.app.presentation.theme

import androidx.compose.ui.graphics.Color

/**
 * Paleta bruta do RunCoach. Os componentes não a usam diretamente: leem os papéis de
 * `MaterialTheme.colorScheme`, definidos em ColorScheme.kt.
 *
 * [Green600] e [OffWhite] também existem em res/values/colors.xml, para o ícone e a janela inicial.
 */
internal object Palette {
    val Green800 = Color(0xFF1D5237)
    val Green600 = Color(0xFF2F7651)
    val Green200 = Color(0xFFA9D0B8)
    val Green100 = Color(0xFFE0EFE6)

    val Sage800 = Color(0xFF2C4A3A)
    val Sage600 = Color(0xFF557F68)
    val Sage100 = Color(0xFFE8F1EB)

    val White = Color(0xFFFFFFFF)
    val OffWhite = Color(0xFFFAFAF7)
    val Gray50 = Color(0xFFF6F7F5)
    val Gray100 = Color(0xFFF1F2F0)
    val Gray200 = Color(0xFFE9EBE8)
    val Gray300 = Color(0xFFDFE2DF)
    val Gray500 = Color(0xFF7D8481)
    val Gray600 = Color(0xFF626966)
    val Graphite = Color(0xFF262B29)

    val Red800 = Color(0xFF7A2A25)
    val Red600 = Color(0xFFB5473F)
    val Red100 = Color(0xFFF8E6E3)
}
