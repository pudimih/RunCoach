package com.runcoach.app.presentation.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.lightColorScheme

/** Texto principal é `onSurface`; texto secundário é `onSurfaceVariant`. */
internal val LightColorScheme: ColorScheme = lightColorScheme(
    primary = Palette.Green600,
    onPrimary = Palette.White,
    primaryContainer = Palette.Green100,
    onPrimaryContainer = Palette.Green800,
    inversePrimary = Palette.Green200,
    secondary = Palette.Sage600,
    onSecondary = Palette.White,
    secondaryContainer = Palette.Sage100,
    onSecondaryContainer = Palette.Sage800,
    tertiary = Palette.Green800,
    onTertiary = Palette.White,
    tertiaryContainer = Palette.Gray200,
    onTertiaryContainer = Palette.Graphite,
    error = Palette.Red600,
    onError = Palette.White,
    errorContainer = Palette.Red100,
    onErrorContainer = Palette.Red800,
    background = Palette.OffWhite,
    onBackground = Palette.Graphite,
    surface = Palette.White,
    onSurface = Palette.Graphite,
    surfaceVariant = Palette.Gray100,
    onSurfaceVariant = Palette.Gray600,
    surfaceTint = Palette.Green600,
    inverseSurface = Palette.Graphite,
    inverseOnSurface = Palette.OffWhite,
    outline = Palette.Gray500,
    outlineVariant = Palette.Gray300,
    surfaceBright = Palette.White,
    surfaceDim = Palette.Gray300,
    surfaceContainerLowest = Palette.White,
    surfaceContainerLow = Palette.Gray50,
    surfaceContainer = Palette.Gray100,
    surfaceContainerHigh = Palette.Gray200,
    surfaceContainerHighest = Palette.Gray300,
)
