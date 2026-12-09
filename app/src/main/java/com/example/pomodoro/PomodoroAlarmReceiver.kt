package com.example.pomodoro

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Triggered by AlarmManager when a Pomodoro session reaches 00:00, even while the app is closed
 * or the user is on the Android Home Screen. Uses goAsync() so the musical chime completes cleanly.
 */
class PomodoroAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_POMODORO_FINISHED) return
        val pendingResult = goAsync()
        PomodoroController.handleCompletionIfDue(context) {
            pendingResult.finish()
        }
    }

    companion object {
        const val ACTION_POMODORO_FINISHED = "com.example.pomodoro.ACTION_POMODORO_FINISHED"
    }
}
