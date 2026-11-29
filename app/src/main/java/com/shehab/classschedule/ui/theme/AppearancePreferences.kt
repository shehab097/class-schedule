package com.shehab.classschedule.ui.theme

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import androidx.core.content.edit

/**
 * Persisted appearance choices shared by the Compose UI and the Glance widgets.
 *
 * Widgets run outside the Compose composition, so they read these values directly when
 * they are rendered instead of relying on the in-memory [ThemeController].
 */
object AppearancePreferences {
    private const val PREFS_NAME = "appearance_preferences"
    private const val KEY_THEME_MODE = "theme_mode"
    private const val KEY_DYNAMIC_COLOR = "dynamic_color"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadMode(context: Context): ThemeMode {
        val stored = prefs(context).getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name)
        return ThemeMode.entries.firstOrNull { it.name == stored } ?: ThemeMode.SYSTEM
    }

    fun saveMode(context: Context, mode: ThemeMode) {
        prefs(context).edit { putString(KEY_THEME_MODE, mode.name) }
    }

    fun loadDynamicColor(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false
        return prefs(context).getBoolean(KEY_DYNAMIC_COLOR, false)
    }

    fun saveDynamicColor(context: Context, enabled: Boolean) {
        prefs(context).edit { putBoolean(KEY_DYNAMIC_COLOR, enabled) }
    }

    /** Resolves the light/dark choice for code that cannot use [isDarkTheme] (for example widgets). */
    fun resolveDarkTheme(context: Context): Boolean = when (loadMode(context)) {
        ThemeMode.SYSTEM -> {
            val uiMode = context.resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK
            uiMode == Configuration.UI_MODE_NIGHT_YES
        }

        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
}
