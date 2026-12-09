package com.example.pomodoro

import android.content.Context
import android.content.SharedPreferences
import com.example.data.formatDigits
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.util.Locale

data class PomodoroState(
    val durationMinutes: Int = PomodoroRepository.DEFAULT_DURATION_MINUTES,
    val totalStudyMinutes: Int = 0,
    val isRunning: Boolean = false,
    val activeSessionDurationMinutes: Int = PomodoroRepository.DEFAULT_DURATION_MINUTES,
    val startEpochMillis: Long = 0L,
    val endEpochMillis: Long = 0L,
    val lastCompletedEpochMillis: Long = 0L
) {
    fun remainingMillis(nowEpochMillis: Long): Long {
        if (!isRunning) return durationMinutes * 60_000L
        return (endEpochMillis - nowEpochMillis).coerceAtLeast(0L)
    }

    fun progressFraction(nowEpochMillis: Long): Float {
        if (!isRunning) return 0f
        val total = (activeSessionDurationMinutes * 60_000L).coerceAtLeast(1L)
        val remaining = remainingMillis(nowEpochMillis)
        return (1f - (remaining.toFloat() / total.toFloat())).coerceIn(0f, 1f)
    }
}

/**
 * SharedPreferences-backed Pomodoro state store with reactive Flow emission.
 * Synchronously readable/writable from both the Home Screen Widget BroadcastReceiver,
 * background AlarmReceiver, and Jetpack Compose ViewModel so every surface stays in instant sync.
 */
object PomodoroRepository {
    const val MIN_DURATION_MINUTES = 15
    const val MAX_DURATION_MINUTES = 45
    const val DEFAULT_DURATION_MINUTES = 25

    private const val PREFS_NAME = "pomodoro_study_prefs"
    private const val KEY_DURATION_MINUTES = "duration_minutes"
    private const val KEY_TOTAL_STUDY_MINUTES = "total_study_minutes"
    private const val KEY_IS_RUNNING = "is_running"
    private const val KEY_ACTIVE_SESSION_DURATION = "active_session_duration"
    private const val KEY_START_EPOCH = "start_epoch_millis"
    private const val KEY_END_EPOCH = "end_epoch_millis"
    private const val KEY_LAST_COMPLETED_EPOCH = "last_completed_epoch"

    private fun prefs(context: Context): SharedPreferences {
        return context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun readState(context: Context): PomodoroState {
        val sp = prefs(context)
        val duration = sp.getInt(KEY_DURATION_MINUTES, DEFAULT_DURATION_MINUTES)
            .coerceIn(MIN_DURATION_MINUTES, MAX_DURATION_MINUTES)
        return PomodoroState(
            durationMinutes = duration,
            totalStudyMinutes = sp.getInt(KEY_TOTAL_STUDY_MINUTES, 0).coerceAtLeast(0),
            isRunning = sp.getBoolean(KEY_IS_RUNNING, false),
            activeSessionDurationMinutes = sp.getInt(KEY_ACTIVE_SESSION_DURATION, duration)
                .coerceIn(MIN_DURATION_MINUTES, MAX_DURATION_MINUTES),
            startEpochMillis = sp.getLong(KEY_START_EPOCH, 0L),
            endEpochMillis = sp.getLong(KEY_END_EPOCH, 0L),
            lastCompletedEpochMillis = sp.getLong(KEY_LAST_COMPLETED_EPOCH, 0L)
        )
    }

    fun observeState(context: Context): Flow<PomodoroState> = callbackFlow {
        val sp = prefs(context)
        trySend(readState(context))
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            trySend(readState(context))
        }
        sp.registerOnSharedPreferenceChangeListener(listener)
        awaitClose { sp.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    fun setDurationMinutes(context: Context, minutes: Int) {
        val clamped = minutes.coerceIn(MIN_DURATION_MINUTES, MAX_DURATION_MINUTES)
        prefs(context).edit().putInt(KEY_DURATION_MINUTES, clamped).apply()
    }

    fun startSession(context: Context, nowEpochMillis: Long = System.currentTimeMillis()): PomodoroState {
        val current = readState(context)
        val duration = current.durationMinutes.coerceIn(MIN_DURATION_MINUTES, MAX_DURATION_MINUTES)
        val endEpoch = nowEpochMillis + duration * 60_000L
        prefs(context).edit()
            .putBoolean(KEY_IS_RUNNING, true)
            .putInt(KEY_ACTIVE_SESSION_DURATION, duration)
            .putLong(KEY_START_EPOCH, nowEpochMillis)
            .putLong(KEY_END_EPOCH, endEpoch)
            .apply()
        return readState(context)
    }

    fun stopSession(context: Context): PomodoroState {
        prefs(context).edit()
            .putBoolean(KEY_IS_RUNNING, false)
            .putLong(KEY_START_EPOCH, 0L)
            .putLong(KEY_END_EPOCH, 0L)
            .apply()
        return readState(context)
    }

    /**
     * Atomically completes the running session if its end time has passed.
     * Returns the completed session's duration in minutes if newly completed, or null if not due / already handled.
     */
    @Synchronized
    fun completeSessionIfDue(context: Context, nowEpochMillis: Long = System.currentTimeMillis()): Int? {
        val state = readState(context)
        if (!state.isRunning || state.endEpochMillis <= 0L) return null
        if (nowEpochMillis < state.endEpochMillis) return null

        val completedMinutes = state.activeSessionDurationMinutes
        val newTotal = state.totalStudyMinutes + completedMinutes
        prefs(context).edit()
            .putBoolean(KEY_IS_RUNNING, false)
            .putLong(KEY_START_EPOCH, 0L)
            .putLong(KEY_END_EPOCH, 0L)
            .putInt(KEY_TOTAL_STUDY_MINUTES, newTotal)
            .putLong(KEY_LAST_COMPLETED_EPOCH, nowEpochMillis)
            .apply()
        return completedMinutes
    }

    fun resetTotalStudyMinutes(context: Context) {
        prefs(context).edit().putInt(KEY_TOTAL_STUDY_MINUTES, 0).apply()
    }

    /**
     * Formats total study duration naturally in Persian:
     * 0 -> "۰ دقیقه"
     * 50 -> "۵۰ دقیقه"
     * 60 -> "۱ ساعت"
     * 85 -> "۱ ساعت و ۲۵ دقیقه"
     */
    fun formatStudyDurationFa(totalMinutes: Int, usePersianDigits: Boolean = true): String {
        val safe = totalMinutes.coerceAtLeast(0)
        val hours = safe / 60
        val mins = safe % 60
        val raw = when {
            hours == 0 -> "$mins دقیقه"
            mins == 0 -> "$hours ساعت"
            else -> "$hours ساعت و $mins دقیقه"
        }
        return raw.formatDigits(usePersianDigits)
    }

    fun formatCountdown(remainingMillis: Long, usePersianDigits: Boolean): String {
        val totalSeconds = ((remainingMillis + 999L) / 1000L).coerceAtLeast(0L)
        val mins = totalSeconds / 60L
        val secs = totalSeconds % 60L
        val raw = String.format(Locale.US, "%02d:%02d", mins, secs)
        return raw.formatDigits(usePersianDigits)
    }
}
