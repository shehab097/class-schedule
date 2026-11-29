package com.shehab.classschedule.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import com.shehab.classschedule.model.ClassSession
import com.shehab.classschedule.model.DAY_ORDER
import com.shehab.classschedule.widget.UpcomingWidget
import com.shehab.classschedule.widget.DailyScheduleWidget
import com.shehab.classschedule.widget.FullRoutineWidget
import com.shehab.classschedule.widget.CurrentUpcomingWidget
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Calendar
import androidx.work.*
import com.shehab.classschedule.widget.WidgetUpdateWorker
import java.util.concurrent.TimeUnit

/** Safe "HH:mm" -> minutes. Never throws; bad values sort to the end. */
fun timeToMinutes(time: String): Int = try {
    val parts = time.trim().split(":")
    val h = parts[0].trim().toInt()
    val m = parts.getOrElse(1) { "0" }.trim().toInt()
    h * 60 + m
} catch (e: Exception) {
    Int.MAX_VALUE
}

object RoutineManager {
    private const val FILE_NAME = "routine_data.json"

    /** Bumped on every write so Compose screens can recompose off fresh data. */
    var version by mutableIntStateOf(0)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val cacheLock = Any()
    private val loadLock = Any()
    @Volatile private var cachedRoutine: List<ClassSession>? = null
    @Volatile private var cachedRawJson: String? = null
    @Volatile private var cacheVersion: Int = -1

    /** Last loaded routine, or null when it has not been read yet. Never touches disk. */
    fun peekRoutine(): List<ClassSession>? = synchronized(cacheLock) {
        if (cacheVersion == version) cachedRoutine else null
    }

    /** Last loaded JSON, or null when it has not been read yet. Never touches disk. */
    fun peekRawJson(): String? = synchronized(cacheLock) {
        if (cacheVersion == version) cachedRawJson else null
    }

    /** Warms the in-memory cache off the main thread during app startup. */
    fun preload(context: Context) {
        val appContext = context.applicationContext
        scope.launch { runCatching { loadRoutine(appContext) } }
    }

    fun loadRawJson(context: Context): String {
        synchronized(loadLock) {
            peekRawJson()?.let { return it }

            val startVersion = version
            val raw = readRawJson(context)
            synchronized(cacheLock) {
                if (version != startVersion) {
                    cachedRawJson?.let { return it }
                }
                cachedRawJson = raw
                cachedRoutine = parseRoutine(raw)
                cacheVersion = version
            }
            return raw
        }
    }

    fun loadRoutine(context: Context): List<ClassSession> {
        synchronized(loadLock) {
            peekRoutine()?.let { return it }

            val startVersion = version
            val raw = readRawJson(context)
            val parsed = parseRoutine(raw)
            synchronized(cacheLock) {
                if (version != startVersion) {
                    cachedRoutine?.let { return it }
                }
                cachedRawJson = raw
                cachedRoutine = parsed
                cacheVersion = version
            }
            return parsed
        }
    }

    private fun readRawJson(context: Context): String {
        val file = File(context.filesDir, FILE_NAME)
        return try {
            if (file.exists()) {
                file.readText()
            } else {
                val assetJson = context.assets.open("routine.json")
                    .bufferedReader().use { it.readText() }
                file.writeText(assetJson)
                assetJson
            }
        } catch (e: Exception) {
            e.printStackTrace()
            "[]"
        }
    }

    private fun parseRoutine(rawJson: String): List<ClassSession> {
        val classList = mutableListOf<ClassSession>()
        try {
            val jsonArray = JSONArray(rawJson)
            for (i in 0 until jsonArray.length()) {
                try {
                    val obj = jsonArray.optJSONObject(i) ?: continue
                    classList.add(obj.toClassSession(fallbackId = i + 1))
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return classList
    }

    private fun JSONObject.toClassSession(fallbackId: Int) = ClassSession(
        id = optInt("id", fallbackId),
        course = optString("course", ""),
        title = optString("title", "Untitled"),
        teacher = optString("teacher", ""),
        day = optString("day", "Sun"),
        room = optString("room", "-"),
        startTime = optString("startTime", "00:00"),
        endTime = optString("endTime", "00:00"),
        section = optString("section", ""),
        isLab = optBoolean("isLab", false)
    )

    /** Publishes a new routine to Compose immediately, before the disk write finishes. */
    private fun updateCache(routine: List<ClassSession>, rawJson: String) {
        synchronized(cacheLock) {
            cacheVersion = version + 1
            cachedRoutine = routine
            cachedRawJson = rawJson
        }
        version++
    }

    /** Writes data and refreshes widgets off the main thread. */
    private fun persistAsync(context: Context, rawJson: String) {
        val appContext = context.applicationContext
        scope.launch {
            runCatching { File(appContext.filesDir, FILE_NAME).writeText(rawJson) }
                .onFailure { it.printStackTrace() }
        }
        updateWidgets(appContext)
    }

    fun updateWidgets(context: Context) {
        val appContext = context.applicationContext
        scope.launch {
            try {
                updateAllWidgets(appContext)
                scheduleNextUpdate(appContext)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /**
     * Lightweight widget refresh used when only the widget appearance changed. It skips
     * rescheduling the class-transition workers since the routine itself did not change.
     */
    fun refreshWidgets(context: Context) {
        val appContext = context.applicationContext
        scope.launch {
            try {
                updateAllWidgets(appContext)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private suspend fun updateAllWidgets(appContext: Context) {
        UpcomingWidget().updateAll(appContext)
        DailyScheduleWidget().updateAll(appContext)
        FullRoutineWidget().updateAll(appContext)
        CurrentUpcomingWidget().updateAll(appContext)
    }

    fun saveRawJson(context: Context, jsonString: String): Boolean {
        return try {
            val jsonArray = JSONArray(jsonString)
            val parsed = buildList {
                for (i in 0 until jsonArray.length()) {
                    jsonArray.optJSONObject(i)?.let { add(it.toClassSession(i + 1)) }
                }
            }
            updateCache(parsed, jsonString)
            persistAsync(context, jsonString)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun resetToDefault(context: Context): Boolean {
        return try {
            val assetJson = context.assets.open("routine.json")
                .bufferedReader().use { it.readText() }
            updateCache(parseRoutine(assetJson), assetJson)
            persistAsync(context, assetJson)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun saveRoutine(context: Context, routine: List<ClassSession>) {
        try {
            val jsonArray = JSONArray()
            for (cls in routine) {
                jsonArray.put(JSONObject().apply {
                    put("id", cls.id)
                    put("course", cls.course)
                    put("title", cls.title)
                    put("teacher", cls.teacher)
                    put("day", cls.day)
                    put("room", cls.room)
                    put("startTime", cls.startTime)
                    put("endTime", cls.endTime)
                    put("section", cls.section)
                    put("isLab", cls.isLab)
                })
            }
            val rawJson = jsonArray.toString()
            updateCache(routine, rawJson)
            persistAsync(context, rawJson)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun sortedRoutine(routine: List<ClassSession>): List<ClassSession> =
        routine.sortedWith(
            compareBy(
                { DAY_ORDER.indexOf(it.day).let { i -> if (i < 0) Int.MAX_VALUE else i } },
                { timeToMinutes(it.startTime) }
            )
        )

    fun getTodaysClasses(context: Context): List<ClassSession> {
        val today = todayKey()
        return loadRoutine(context)
            .filter { it.day.equals(today, ignoreCase = true) }
            .sortedBy { timeToMinutes(it.startTime) }
    }

    fun getCurrentOrNextClass(context: Context): ClassSession? {
        val todaysClasses = getTodaysClasses(context)
        if (todaysClasses.isEmpty()) return null

        val cal = Calendar.getInstance()
        val nowMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)

        return todaysClasses.firstOrNull { nowMinutes <= timeToMinutes(it.endTime) }
    }

    fun getCurrentAndNextClasses(context: Context): Pair<ClassSession?, ClassSession?> {
        val todaysClasses = getTodaysClasses(context)
        if (todaysClasses.isEmpty()) return Pair(null, null)

        val cal = Calendar.getInstance()
        val nowMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)

        val current = todaysClasses.firstOrNull {
            nowMinutes in timeToMinutes(it.startTime)..timeToMinutes(it.endTime)
        }
        val next = todaysClasses.firstOrNull {
            timeToMinutes(it.startTime) > nowMinutes
        }
        return Pair(current, next)
    }

    private fun todayKey(): String {
        val idx = (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) - 1)
            .coerceIn(0, DAY_ORDER.lastIndex)
        return DAY_ORDER[idx]
    }

    fun scheduleNextUpdate(context: Context) {
        val appContext = context.applicationContext
        val workManager = WorkManager.getInstance(appContext)

        // 1. Periodic safety fallback
        val periodicRequest = PeriodicWorkRequestBuilder<WidgetUpdateWorker>(30, TimeUnit.MINUTES)
            .build()
        workManager.enqueueUniquePeriodicWork(
            "WidgetPeriodicUpdate",
            ExistingPeriodicWorkPolicy.KEEP,
            periodicRequest
        )

        // 2. Precise transition scheduling for today's classes
        val todaysClasses = getTodaysClasses(appContext)
        val now = Calendar.getInstance()
        val nowMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)

        val transitions = todaysClasses.flatMap { listOf(timeToMinutes(it.startTime), timeToMinutes(it.endTime)) }
            .filter { it > nowMinutes }
            .sorted()

        val nextTransitionMinutes = transitions.firstOrNull()

        if (nextTransitionMinutes != null) {
            val targetCal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, nextTransitionMinutes / 60)
                set(Calendar.MINUTE, nextTransitionMinutes % 60)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val delayMs = targetCal.timeInMillis - System.currentTimeMillis()

            if (delayMs > 0) {
                val oneTimeRequest = OneTimeWorkRequestBuilder<WidgetUpdateWorker>()
                    .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                    .build()

                workManager.enqueueUniqueWork(
                    "WidgetTimeTransition",
                    ExistingWorkPolicy.REPLACE,
                    oneTimeRequest
                )
            }
        }
    }
}
