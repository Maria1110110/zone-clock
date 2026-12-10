package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.view.View
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.AppLanguage
import com.example.data.AppStringsProvider
import com.example.data.ClockPreferencesRepository
import com.example.data.TimeZoneCatalog
import com.example.data.TimeZoneEngine
import com.example.pomodoro.PomodoroController
import com.example.pomodoro.PomodoroRepository

/**
 * Android Home Screen Widget displaying:
 * 1) A live ticking clock locked strictly to the user's chosen IANA timezone (TextClock.setTimeZone)
 * 2) An interactive Tomato (Pomodoro) study button that starts/stops the configurable timer right
 *    from the Home Screen, ticks live with Chronometer countdown, and shows cumulative study time.
 */
class ZoneClockWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        // Complete any overdue session before drawing
        PomodoroController.handleCompletionIfDue(context)
        for (appWidgetId in appWidgetIds) {
            updateSingleWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        updateSingleWidget(context, appWidgetManager, appWidgetId)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_TOGGLE_POMODORO -> {
                PomodoroController.toggleTimer(context)
            }
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_DATE_CHANGED,
            ACTION_REFRESH_WIDGET -> {
                updateAllWidgets(context)
            }
        }
    }

    companion object {
        const val ACTION_REFRESH_WIDGET = "com.example.widget.ACTION_REFRESH_WIDGET"
        const val ACTION_TOGGLE_POMODORO = "com.example.widget.ACTION_TOGGLE_POMODORO"
        private const val REQUEST_CODE_TOGGLE_POMODORO = 8201

        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, ZoneClockWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isNotEmpty()) {
                for (id in ids) {
                    updateSingleWidget(context, manager, id)
                }
            }
        }

        fun updateSingleWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val config = ClockPreferencesRepository.readWidgetSnapshot(context)
            val strings = AppStringsProvider.forLanguage(config.language)
            val pomodoro = PomodoroRepository.readState(context)
            val now = System.currentTimeMillis()
            val zoneItem = TimeZoneCatalog.findById(config.zoneId)
            val snapshot = TimeZoneEngine.snapshotForZone(
                zoneId = config.zoneId,
                epochMillis = now,
                is24Hour = config.is24Hour,
                usePersianDigits = config.usePersianDigits,
                language = config.language
            )

            val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
            val minHeightDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 56)
            val minWidthDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 240)
            val useTallLayout = minHeightDp >= 105
            val layoutId = if (useTallLayout) {
                R.layout.widget_zone_clock_tall
            } else {
                R.layout.widget_zone_clock
            }

            val views = RemoteViews(context.packageName, layoutId)

            if (!useTallLayout) {
                val clockSp = when {
                    minWidthDp < 200 -> 22f
                    minWidthDp < 270 -> 26f
                    else -> 30f
                }
                views.setTextViewTextSize(
                    R.id.widget_time_clock,
                    android.util.TypedValue.COMPLEX_UNIT_SP,
                    clockSp
                )
            }

            // City title and UTC offset badge
            views.setTextViewText(R.id.widget_city_name, zoneItem.displayTitle(config.language))
            views.setTextViewText(R.id.widget_utc_offset, snapshot.utcOffsetText)

            // Lock both TextClock views strictly to the user's selected IANA timezone
            views.setString(R.id.widget_time_clock, "setTimeZone", config.zoneId)
            views.setString(R.id.widget_date_clock, "setTimeZone", config.zoneId)

            val clockPattern = if (config.is24Hour) "HH:mm" else "hh:mm a"
            views.setCharSequence(R.id.widget_time_clock, "setFormat12Hour", clockPattern)
            views.setCharSequence(R.id.widget_time_clock, "setFormat24Hour", clockPattern)
            views.setCharSequence(R.id.widget_date_clock, "setFormat12Hour", "EEE, d MMM")
            views.setCharSequence(R.id.widget_date_clock, "setFormat24Hour", "EEE, d MMM")

            val bottomSubtitle = if (config.language == AppLanguage.FA && config.showShamsiDate) {
                snapshot.shamsiDateFa
            } else {
                strings.widgetIndependentBadge
            }
            views.setTextViewText(R.id.widget_shamsi_or_badge, bottomSubtitle)

            // Tomato Pomodoro study panel: displays today's 24-hour cumulative study sum (resets at 00:00)
            val studyStats = PomodoroRepository.computeStudyStats(
                sessions = pomodoro.sessions,
                zoneId = config.zoneId,
                nowEpochMillis = now,
                language = config.language
            )
            val todayStudyText = PomodoroRepository.formatStudyDuration(
                totalMinutes = studyStats.todayMinutes,
                language = config.language,
                usePersianDigits = true
            )
            views.setTextViewText(R.id.widget_pomodoro_total, strings.widgetTodayPrefix(todayStudyText))
            PomodoroController.scheduleNextMidnightWidgetRefresh(context)

            val remainingMs = pomodoro.remainingMillis(now)
            if (pomodoro.isRunning && remainingMs > 0L) {
                views.setInt(
                    R.id.widget_pomodoro_container,
                    "setBackgroundResource",
                    R.drawable.bg_widget_tomato_active
                )
                views.setViewVisibility(R.id.widget_pomodoro_idle_label, View.GONE)
                views.setViewVisibility(R.id.widget_pomodoro_countdown, View.VISIBLE)
                val chronometerBase = SystemClock.elapsedRealtime() + remainingMs
                views.setChronometerCountDown(R.id.widget_pomodoro_countdown, true)
                views.setChronometer(R.id.widget_pomodoro_countdown, chronometerBase, "%s", true)
            } else {
                views.setInt(
                    R.id.widget_pomodoro_container,
                    "setBackgroundResource",
                    R.drawable.bg_widget_tomato_idle
                )
                views.setViewVisibility(R.id.widget_pomodoro_countdown, View.GONE)
                views.setViewVisibility(R.id.widget_pomodoro_idle_label, View.VISIBLE)
                views.setChronometer(R.id.widget_pomodoro_countdown, SystemClock.elapsedRealtime(), "%s", false)
                views.setTextViewText(R.id.widget_pomodoro_idle_label, strings.pomodoroStart)
            }

            // Tapping the clock area opens the main app
            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openAppPendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_clock_area, openAppPendingIntent)

            // Tapping the Tomato icon starts/stops the Pomodoro timer directly from the Home Screen!
            val togglePomodoroIntent = Intent(context, ZoneClockWidgetProvider::class.java).apply {
                action = ACTION_TOGGLE_POMODORO
            }
            val togglePendingIntent = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE_TOGGLE_POMODORO,
                togglePomodoroIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_pomodoro_container, togglePendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        fun requestPinWidget(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
            return try {
                val manager = AppWidgetManager.getInstance(context)
                if (!manager.isRequestPinAppWidgetSupported) return false
                val provider = ComponentName(context, ZoneClockWidgetProvider::class.java)
                manager.requestPinAppWidget(provider, Bundle(), null)
            } catch (_: Exception) {
                false
            }
        }
    }
}
