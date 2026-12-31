package com.runcoach.app.presentation.theme

import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

private val Green = Color(0xFF1B7A4B)
private val GreenDark = Color(0xFF0B4A2C)
private val GreenSoft = Color(0xFFDDF0E4)

private val OffWhite = Color(0xFFFAFAF7)
private val White = Color(0xFFFFFFFF)
private val Neutral50 = Color(0xFFF5F5F1)
private val Neutral100 = Color(0xFFF0F0EB)
private val Neutral200 = Color(0xFFE8E9E3)
private val Neutral300 = Color(0xFFDDDFD8)
private val Neutral500 = Color(0xFF767B74)
private val Neutral700 = Color(0xFF50554F)
private val Neutral900 = Color(0xFF1A1D1A)

internal val RunCoachColors = lightColorScheme(
    primary = Green,
    onPrimary = White,
    primaryContainer = GreenSoft,
    onPrimaryContainer = GreenDark,
    inversePrimary = Color(0xFF8AD6AA),
    secondary = Neutral700,
    onSecondary = White,
    secondaryContainer = GreenSoft,
    onSecondaryContainer = GreenDark,
    tertiary = GreenDark,
    onTertiary = White,
    tertiaryContainer = Neutral200,
    onTertiaryContainer = Neutral900,
    background = OffWhite,
    onBackground = Neutral900,
    surface = OffWhite,
    onSurface = Neutral900,
    surfaceVariant = Neutral200,
    onSurfaceVariant = Neutral700,
    surfaceTint = Green,
    inverseSurface = Neutral900,
    inverseOnSurface = OffWhite,
    outline = Neutral500,
    outlineVariant = Neutral300,
    surfaceBright = OffWhite,
    surfaceDim = Neutral300,
    surfaceContainerLowest = White,
    surfaceContainerLow = Neutral50,
    surfaceContainer = Neutral100,
    surfaceContainerHigh = Neutral200,
    surfaceContainerHighest = Neutral300,
)
