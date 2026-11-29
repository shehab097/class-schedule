package com.shehab.classschedule

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import com.shehab.classschedule.ui.screens.EditRoutineScreen
import com.shehab.classschedule.ui.screens.JsonEditorScreen
import com.shehab.classschedule.ui.screens.ScheduleAppUI
import com.shehab.classschedule.ui.screens.ScreenState
import com.shehab.classschedule.ui.screens.TableViewScreen
import com.shehab.classschedule.ui.theme.ClassScheduleTheme
import com.shehab.classschedule.ui.theme.LocalThemeController
import com.shehab.classschedule.ui.theme.isDarkTheme
import com.shehab.classschedule.ui.theme.rememberThemeController
import com.shehab.classschedule.data.RoutineManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        RoutineManager.preload(this)
        RoutineManager.updateWidgets(this)
        setContent {
            val themeController = rememberThemeController()
            val darkTheme = themeController.mode.isDarkTheme()

            // Keep the system bar icons legible when the user overrides the system theme.
            LaunchedEffect(darkTheme) {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }

            CompositionLocalProvider(LocalThemeController provides themeController) {
                ClassScheduleTheme(
                    themeMode = themeController.mode,
                    dynamicColor = themeController.dynamicColor
                ) {
                    var currentScreen by rememberSaveable { mutableStateOf(ScreenState.HOME) }

                    when (currentScreen) {
                        ScreenState.HOME -> ScheduleAppUI(
                            onNavigateToEdit = { currentScreen = ScreenState.EDIT },
                            onNavigateToTableView = { currentScreen = ScreenState.TABLE_VIEW },
                            onNavigateToJsonEditor = { currentScreen = ScreenState.JSON_EDITOR }
                        )
                        ScreenState.EDIT -> EditRoutineScreen { currentScreen = ScreenState.HOME }
                        ScreenState.JSON_EDITOR -> JsonEditorScreen { currentScreen = ScreenState.HOME }
                        ScreenState.TABLE_VIEW -> TableViewScreen { currentScreen = ScreenState.HOME }
                    }
                }
            }
        }
    }
}
