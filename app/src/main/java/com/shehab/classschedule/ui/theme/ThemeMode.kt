package com.shehab.classschedule.ui.theme

import android.content.Context
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import com.shehab.classschedule.data.RoutineManager

/** How the app should resolve its light/dark appearance. */
enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

@Composable
fun ThemeMode.isDarkTheme(): Boolean = when (this) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}

/**
 * Small persistent holder for the user's appearance choices. State is observable so the
 * whole UI (including the currently open appearance dialog) reacts immediately.
 */
@Stable
class ThemeController internal constructor(private val context: Context) {

    var mode by mutableStateOf(AppearancePreferences.loadMode(context))
        private set

    var dynamicColor by mutableStateOf(AppearancePreferences.loadDynamicColor(context))
        private set

    val supportsDynamicColor: Boolean
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    fun updateMode(newMode: ThemeMode) {
        if (mode == newMode) return
        mode = newMode
        AppearancePreferences.saveMode(context, newMode)
        // Widgets read the preference when they render, so refresh them immediately.
        RoutineManager.refreshWidgets(context)
    }

    fun updateDynamicColor(enabled: Boolean) {
        val supported = supportsDynamicColor && enabled
        if (dynamicColor == supported) return
        dynamicColor = supported
        AppearancePreferences.saveDynamicColor(context, supported)
        RoutineManager.refreshWidgets(context)
    }
}

/**
 * Null when the UI is previewed or rendered without an activity (for example in a
 * `@Preview`), so callers can simply hide appearance controls in that case.
 */
val LocalThemeController = staticCompositionLocalOf<ThemeController?> { null }

@Composable
fun rememberThemeController(): ThemeController {
    val appContext = LocalContext.current.applicationContext
    return remember(appContext) { ThemeController(appContext) }
}
