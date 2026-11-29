package com.shehab.classschedule.ui.theme

import android.content.Context
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.glance.color.ColorProvider as dayNightColorProvider
import androidx.glance.unit.ColorProvider

/**
 * Colors used by the home-screen widgets.
 *
 * Each role is a [ColorProvider] so System mode can hand Android both a day and a night
 * value. On Android 12+ Glance puts those variants into the RemoteViews itself, which lets
 * the launcher switch the widget when the system theme changes without a re-render.
 *
 * When the user forces Light or Dark, a fixed palette is used instead so the widget always
 * matches the app's appearance choice.
 */
class WidgetPalette internal constructor(
    val background: ColorProvider,
    val surface: ColorProvider,
    val primary: ColorProvider,
    val secondary: ColorProvider,
    val onSurface: ColorProvider,
    val onSurfaceVariant: ColorProvider
)

object WidgetTheme {

    /**
     * Resolves the widget palette from the same preferences as the Compose theme.
     * Call this once per widget update and pass the result through [LocalWidgetPalette].
     */
    fun palette(context: Context): WidgetPalette {
        val useDynamicColor = AppearancePreferences.loadDynamicColor(context) &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

        val lightScheme = if (useDynamicColor) {
            dynamicLightColorScheme(context)
        } else {
            LightColorScheme
        }
        val darkScheme = if (useDynamicColor) {
            dynamicDarkColorScheme(context)
        } else {
            DarkColorScheme
        }

        return when (AppearancePreferences.loadMode(context)) {
            ThemeMode.SYSTEM -> dualPalette(lightScheme, darkScheme)
            ThemeMode.LIGHT -> fixedPalette(lightScheme)
            ThemeMode.DARK -> fixedPalette(darkScheme)
        }
    }
}

val LocalWidgetPalette = staticCompositionLocalOf { brandPalette() }

@Composable
fun WidgetTheme(palette: WidgetPalette, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalWidgetPalette provides palette, content = content)
}

private fun dualPalette(light: ColorScheme, dark: ColorScheme) = WidgetPalette(
    background = dayNightColorProvider(light.background, dark.background),
    surface = dayNightColorProvider(light.surfaceContainerHigh, dark.surfaceContainerHigh),
    primary = dayNightColorProvider(light.primary, dark.primary),
    secondary = dayNightColorProvider(light.secondary, dark.secondary),
    onSurface = dayNightColorProvider(light.onSurface, dark.onSurface),
    onSurfaceVariant = dayNightColorProvider(light.onSurfaceVariant, dark.onSurfaceVariant)
)

private fun fixedPalette(scheme: ColorScheme) = WidgetPalette(
    background = ColorProvider(scheme.background),
    surface = ColorProvider(scheme.surfaceContainerHigh),
    primary = ColorProvider(scheme.primary),
    secondary = ColorProvider(scheme.secondary),
    onSurface = ColorProvider(scheme.onSurface),
    onSurfaceVariant = ColorProvider(scheme.onSurfaceVariant)
)

private fun brandPalette() = dualPalette(LightColorScheme, DarkColorScheme)
