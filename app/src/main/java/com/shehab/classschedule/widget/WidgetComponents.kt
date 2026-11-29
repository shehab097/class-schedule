package com.shehab.classschedule.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.lazy.LazyColumn as GlanceLazyColumn
import androidx.glance.appwidget.lazy.items as glanceItems
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Column as GlanceColumn
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import com.shehab.classschedule.data.RoutineManager
import com.shehab.classschedule.ui.theme.WidgetTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UpcomingWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Single

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val palette = WidgetTheme.palette(context)
        val nextClass = withContext(Dispatchers.IO) {
            runCatching { RoutineManager.getCurrentOrNextClass(context) }.getOrNull()
        }
        provideContent {
            WidgetTheme(palette) {
                WidgetContainer {
                    if (nextClass != null) {
                        UpcomingWidgetUI(nextClass)
                    } else {
                        EmptyWidgetUI("No more classes today! 🎉")
                    }
                }
            }
        }
    }
}

class DailyScheduleWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Single

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val palette = WidgetTheme.palette(context)
        val classes = withContext(Dispatchers.IO) {
            runCatching { RoutineManager.getTodaysClasses(context) }.getOrDefault(emptyList())
        }
        provideContent {
            WidgetTheme(palette) {
                WidgetContainer {
                    if (classes.isNotEmpty()) {
                        GlanceColumn(modifier = GlanceModifier.fillMaxSize()) {
                            WidgetHeader("Today's Schedule")
                            GlanceLazyColumn(modifier = GlanceModifier.fillMaxWidth()) {
                                glanceItems(classes, itemId = { it.id.toLong() }) { cls ->
                                    DailyItemUI(cls)
                                }
                            }
                        }
                    } else {
                        EmptyWidgetUI("No classes scheduled for today.")
                    }
                }
            }
        }
    }
}

class FullRoutineWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Single

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val palette = WidgetTheme.palette(context)
        val routine = withContext(Dispatchers.IO) {
            runCatching { RoutineManager.sortedRoutine(RoutineManager.loadRoutine(context)) }
                .getOrDefault(emptyList())
        }
        provideContent {
            WidgetTheme(palette) {
                WidgetContainer {
                    if (routine.isNotEmpty()) {
                        GlanceColumn(modifier = GlanceModifier.fillMaxSize()) {
                            WidgetHeader("Weekly Routine")
                            GlanceLazyColumn(modifier = GlanceModifier.fillMaxWidth()) {
                                glanceItems(routine, itemId = { it.id.toLong() }) { cls ->
                                    FullItemUI(cls)
                                }
                            }
                        }
                    } else {
                        EmptyWidgetUI("No routine saved yet.")
                    }
                }
            }
        }
    }
}

class CurrentUpcomingWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Single

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val palette = WidgetTheme.palette(context)
        val pair = withContext(Dispatchers.IO) {
            runCatching { RoutineManager.getCurrentAndNextClasses(context) }.getOrDefault(Pair(null, null))
        }
        provideContent {
            WidgetTheme(palette) {
                WidgetContainer {
                    CurrentUpcomingWidgetUI(pair.first, pair.second)
                }
            }
        }
    }
}
