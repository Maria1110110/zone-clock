package com.example.pomodoro

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.widget.ZoneClockWidgetProvider

/**
 * Handles both Pomodoro timer completion (even when the app is closed) and the silent midnight
 * 24-hour widget reset so the Home Screen Widget automatically resets today's total every new day.
 */
class PomodoroAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_POMODORO_FINISHED -> {
                val pendingResult = goAsync()
                PomodoroController.handleCompletionIfDue(context) {
                    pendingResult.finish()
                }
            }
            ACTION_DAILY_WIDGET_RESET -> {
                ZoneClockWidgetProvider.updateAllWidgets(context)
                PomodoroController.scheduleNextMidnightWidgetRefresh(context)
            }
        }
    }

    companion object {
        const val ACTION_POMODORO_FINISHED = "com.example.pomodoro.ACTION_POMODORO_FINISHED"
        const val ACTION_DAILY_WIDGET_RESET = "com.example.pomodoro.ACTION_DAILY_WIDGET_RESET"
    }
}
