package com.shehab.classschedule.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/*
 * Material 3 Expressive brand palette.
 *
 * The light and dark schemes share the same hue family (indigo + teal + raspberry) so the
 * app keeps its identity in both modes, while contrast, container tones and elevation
 * surfaces are tuned separately for each. These raw values are also reused by the Glance
 * widgets, which cannot read a Compose theme.
 */

// ---- Light scheme ----------------------------------------------------------

val LightPrimary = Color(0xFF4B4DDA)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFE1E0FF)
val LightOnPrimaryContainer = Color(0xFF0B0B62)

val LightSecondary = Color(0xFF00696E)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFF9CF0F6)
val LightOnSecondaryContainer = Color(0xFF002023)

val LightTertiary = Color(0xFFB23A63)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFFFD9E2)
val LightOnTertiaryContainer = Color(0xFF3F001D)

val LightError = Color(0xFFBA1A1A)
val LightOnError = Color(0xFFFFFFFF)
val LightErrorContainer = Color(0xFFFFDAD6)
val LightOnErrorContainer = Color(0xFF410002)

val LightBackground = Color(0xFFFCF8FF)
val LightOnBackground = Color(0xFF1B1B21)
val LightSurface = Color(0xFFFCF8FF)
val LightOnSurface = Color(0xFF1B1B21)
val LightSurfaceVariant = Color(0xFFE4E1EC)
val LightOnSurfaceVariant = Color(0xFF46464F)
val LightOutline = Color(0xFF77767F)
val LightOutlineVariant = Color(0xFFC8C5D0)
val LightInverseSurface = Color(0xFF303038)
val LightInverseOnSurface = Color(0xFFF3EFF7)
val LightInversePrimary = Color(0xFFBFC0FF)
val LightSurfaceDim = Color(0xFFDCD8E0)
val LightSurfaceBright = Color(0xFFFCF8FF)
val LightSurfaceContainerLowest = Color(0xFFFFFFFF)
val LightSurfaceContainerLow = Color(0xFFF6F2FA)
val LightSurfaceContainer = Color(0xFFF0ECF4)
val LightSurfaceContainerHigh = Color(0xFFEAE6EE)
val LightSurfaceContainerHighest = Color(0xFFE4E1E9)

// ---- Dark scheme -----------------------------------------------------------

val DarkPrimary = Color(0xFFBFC0FF)
val DarkOnPrimary = Color(0xFF1A1B79)
val DarkPrimaryContainer = Color(0xFF3536A0)
val DarkOnPrimaryContainer = Color(0xFFE1E0FF)

val DarkSecondary = Color(0xFF80D4DA)
val DarkOnSecondary = Color(0xFF00373A)
val DarkSecondaryContainer = Color(0xFF004F53)
val DarkOnSecondaryContainer = Color(0xFF9CF0F6)

val DarkTertiary = Color(0xFFFFB0C8)
val DarkOnTertiary = Color(0xFF65002F)
val DarkTertiaryContainer = Color(0xFF8B1A4A)
val DarkOnTertiaryContainer = Color(0xFFFFD9E2)

val DarkError = Color(0xFFFFB4AB)
val DarkOnError = Color(0xFF690005)
val DarkErrorContainer = Color(0xFF93000A)
val DarkOnErrorContainer = Color(0xFFFFDAD6)

val DarkBackground = Color(0xFF121318)
val DarkOnBackground = Color(0xFFE5E1E9)
val DarkSurface = Color(0xFF121318)
val DarkOnSurface = Color(0xFFE5E1E9)
val DarkSurfaceVariant = Color(0xFF46464F)
val DarkOnSurfaceVariant = Color(0xFFC8C5D0)
val DarkOutline = Color(0xFF918F9A)
val DarkOutlineVariant = Color(0xFF46464F)
val DarkInverseSurface = Color(0xFFE5E1E9)
val DarkInverseOnSurface = Color(0xFF303038)
val DarkInversePrimary = Color(0xFF4B4DDA)
val DarkSurfaceDim = Color(0xFF121318)
val DarkSurfaceBright = Color(0xFF38383F)
val DarkSurfaceContainerLowest = Color(0xFF0D0E13)
val DarkSurfaceContainerLow = Color(0xFF1A1B21)
val DarkSurfaceContainer = Color(0xFF1E1F25)
val DarkSurfaceContainerHigh = Color(0xFF292A30)
val DarkSurfaceContainerHighest = Color(0xFF34343B)

// ---- Color schemes ---------------------------------------------------------

val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    inversePrimary = LightInversePrimary,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceTint = LightPrimary,
    inverseSurface = LightInverseSurface,
    inverseOnSurface = LightInverseOnSurface,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    scrim = Color.Black,
    surfaceBright = LightSurfaceBright,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceDim = LightSurfaceDim
)

val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    inversePrimary = DarkInversePrimary,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceTint = DarkPrimary,
    inverseSurface = DarkInverseSurface,
    inverseOnSurface = DarkInverseOnSurface,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    scrim = Color.Black,
    surfaceBright = DarkSurfaceBright,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceDim = DarkSurfaceDim
)

// ---- Course accents --------------------------------------------------------

/**
 * A small, deterministic palette used to color-code each unique course.
 * Two variants are provided so the accents stay legible on both light and dark surfaces.
 */
val LightCourseAccents = listOf(
    Color(0xFF5B4BE0), // violet
    Color(0xFF00897B), // teal
    Color(0xFFD84315), // deep orange
    Color(0xFF1565C0), // blue
    Color(0xFFAD1457), // pink
    Color(0xFF8C6D00), // amber
    Color(0xFF00838F), // aqua
    Color(0xFFC62828)  // red
)

val DarkCourseAccents = listOf(
    Color(0xFFBFC0FF), // periwinkle
    Color(0xFF80DEEA), // cyan
    Color(0xFFFFB59D), // peach
    Color(0xFF90CAF9), // sky
    Color(0xFFFFB1C7), // rose
    Color(0xFFFFE082), // gold
    Color(0xFF80D4DA), // aqua
    Color(0xFFFFB4AB)  // salmon
)
