package com.shehab.classschedule.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.shehab.classschedule.data.RoutineManager
import com.shehab.classschedule.model.ClassSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class RoutineUiState(
    val routine: List<ClassSession> = emptyList(),
    val isLoading: Boolean = true
)

/**
 * Reads the routine without blocking composition.
 *
 * The first frame uses the in-memory cache (warmed by [RoutineManager.preload]); the actual
 * file read and JSON parsing always happen on the IO dispatcher.
 */
@Composable
fun rememberRoutineState(): RoutineUiState {
    val context = LocalContext.current.applicationContext
    val version = RoutineManager.version
    val cached = remember { RoutineManager.peekRoutine() }

    return produceState(
        initialValue = RoutineUiState(cached.orEmpty(), isLoading = cached == null),
        context,
        version
    ) {
        val loaded = withContext(Dispatchers.IO) { RoutineManager.loadRoutine(context) }
        value = RoutineUiState(loaded, isLoading = false)
    }.value
}
