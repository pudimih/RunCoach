package com.runcoach.app.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.runcoach.app.R

// Um único arquivo de fonte variável atende a todos os pesos.
@OptIn(ExperimentalTextApi::class)
private fun manrope(weight: FontWeight) = Font(
    resId = R.font.manrope,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

private val Manrope = FontFamily(
    manrope(FontWeight.Normal),
    manrope(FontWeight.Medium),
    manrope(FontWeight.SemiBold),
    manrope(FontWeight.Bold),
)

private fun TextStyle.manrope(weight: FontWeight) = copy(fontFamily = Manrope, fontWeight = weight)

// Algarismos de largura fixa: o número não "dança" quando a métrica ou o cronômetro atualiza.
private fun TextStyle.metric() = manrope(FontWeight.Bold).copy(fontFeatureSettings = "tnum")

/**
 * Papéis: `display*` para métricas, `headline*` para títulos de tela, `title*` para seções e
 * cartões, `body*` para textos e `label*` para botões, chips e rótulos.
 */
internal val RunCoachTypography = with(Typography()) {
    copy(
        displayLarge = displayLarge.metric(),
        displayMedium = displayMedium.metric(),
        displaySmall = displaySmall.metric(),
        headlineLarge = headlineLarge.manrope(FontWeight.Bold),
        headlineMedium = headlineMedium.manrope(FontWeight.Bold),
        headlineSmall = headlineSmall.manrope(FontWeight.Bold),
        titleLarge = titleLarge.manrope(FontWeight.SemiBold),
        titleMedium = titleMedium.manrope(FontWeight.SemiBold),
        titleSmall = titleSmall.manrope(FontWeight.SemiBold),
        bodyLarge = bodyLarge.manrope(FontWeight.Normal),
        bodyMedium = bodyMedium.manrope(FontWeight.Normal),
        bodySmall = bodySmall.manrope(FontWeight.Normal),
        labelLarge = labelLarge.manrope(FontWeight.SemiBold),
        labelMedium = labelMedium.manrope(FontWeight.Medium),
        labelSmall = labelSmall.manrope(FontWeight.Medium),
    )
}
