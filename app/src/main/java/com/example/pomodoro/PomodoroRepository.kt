package com.example.pomodoro

import android.content.Context
import android.content.SharedPreferences
import com.example.data.AppLanguage
import com.example.data.ShamsiCalendar
import com.example.data.formatDigits
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

data class PomodoroSessionRecord(
    val completedEpochMillis: Long,
    val durationMinutes: Int
)

data class DailyStudyBar(
    val dayLabelFa: String,
    val minutes: Int,
    val isToday: Boolean
)

data class PomodoroStudyStats(
    val todayMinutes: Int = 0,
    val todaySessions: Int = 0,
    val weeklyMinutes: Int = 0,
    val weeklySessions: Int = 0,
    val monthlyMinutes: Int = 0,
    val monthlySessions: Int = 0,
    val last7Days: List<DailyStudyBar> = emptyList()
)

data class PomodoroState(
    val durationMinutes: Int = PomodoroRepository.DEFAULT_DURATION_MINUTES,
    val sessions: List<PomodoroSessionRecord> = emptyList(),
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
 * SharedPreferences-backed Pomodoro state & session history store with reactive Flow emission.
 * Stores every completed Pomodoro with its exact UTC timestamp so:
 *  - Daily total automatically resets every 24 hours at 00:00 in the user's selected timezone
 *  - Weekly (last 7 days) and Monthly (last 30 days) totals are always accurately aggregated
 */
object PomodoroRepository {
    const val MIN_DURATION_MINUTES = 15
    const val MAX_DURATION_MINUTES = 45
    const val DEFAULT_DURATION_MINUTES = 25

    private const val PREFS_NAME = "pomodoro_study_prefs"
    private const val KEY_DURATION_MINUTES = "duration_minutes"
    private const val KEY_TOTAL_STUDY_MINUTES = "total_study_minutes"
    private const val KEY_SESSION_HISTORY = "session_history_v2"
    private const val KEY_IS_RUNNING = "is_running"
    private const val KEY_ACTIVE_SESSION_DURATION = "active_session_duration"
    private const val KEY_START_EPOCH = "start_epoch_millis"
    private const val KEY_END_EPOCH = "end_epoch_millis"
    private const val KEY_LAST_COMPLETED_EPOCH = "last_completed_epoch"

    private const val RETENTION_MILLIS = 180L * 24L * 60L * 60L * 1000L
    private const val ONE_DAY_MILLIS = 24L * 60L * 60L * 1000L

    private fun prefs(context: Context): SharedPreferences {
        return context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun readState(context: Context): PomodoroState {
        val sp = prefs(context)
        val duration = sp.getInt(KEY_DURATION_MINUTES, DEFAULT_DURATION_MINUTES)
            .coerceIn(MIN_DURATION_MINUTES, MAX_DURATION_MINUTES)

        val sessions = readOrMigrateSessions(sp)

        return PomodoroState(
            durationMinutes = duration,
            sessions = sessions,
            isRunning = sp.getBoolean(KEY_IS_RUNNING, false),
            activeSessionDurationMinutes = sp.getInt(KEY_ACTIVE_SESSION_DURATION, duration)
                .coerceIn(MIN_DURATION_MINUTES, MAX_DURATION_MINUTES),
            startEpochMillis = sp.getLong(KEY_START_EPOCH, 0L),
            endEpochMillis = sp.getLong(KEY_END_EPOCH, 0L),
            lastCompletedEpochMillis = sp.getLong(KEY_LAST_COMPLETED_EPOCH, 0L)
        )
    }

    private fun readOrMigrateSessions(sp: SharedPreferences): List<PomodoroSessionRecord> {
        val raw = sp.getString(KEY_SESSION_HISTORY, null)
        if (raw != null) {
            return decodeSessions(raw)
        }
        // Seamless one-time migration from v1 single-counter totalStudyMinutes
        val legacyTotal = sp.getInt(KEY_TOTAL_STUDY_MINUTES, 0)
        if (legacyTotal > 0) {
            val migrated = listOf(PomodoroSessionRecord(System.currentTimeMillis(), legacyTotal))
            sp.edit().putString(KEY_SESSION_HISTORY, encodeSessions(migrated)).apply()
            return migrated
        }
        return emptyList()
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
     * Atomically completes the running session if its end time has passed and appends a
     * timestamped PomodoroSessionRecord to history.
     * Returns the completed session's duration in minutes if newly completed, or null otherwise.
     */
    @Synchronized
    fun completeSessionIfDue(context: Context, nowEpochMillis: Long = System.currentTimeMillis()): Int? {
        val state = readState(context)
        if (!state.isRunning || state.endEpochMillis <= 0L) return null
        if (nowEpochMillis < state.endEpochMillis) return null

        val completedMinutes = state.activeSessionDurationMinutes
        val cutoff = nowEpochMillis - RETENTION_MILLIS
        val updatedSessions = state.sessions
            .filter { it.completedEpochMillis >= cutoff } +
            PomodoroSessionRecord(completedEpochMillis = nowEpochMillis, durationMinutes = completedMinutes)

        prefs(context).edit()
            .putBoolean(KEY_IS_RUNNING, false)
            .putLong(KEY_START_EPOCH, 0L)
            .putLong(KEY_END_EPOCH, 0L)
            .putString(KEY_SESSION_HISTORY, encodeSessions(updatedSessions))
            .putLong(KEY_LAST_COMPLETED_EPOCH, nowEpochMillis)
            .apply()
        return completedMinutes
    }

    /**
     * Clears only today's sessions (in [zoneId]), preserving earlier days for weekly/monthly stats.
     */
    @Synchronized
    fun resetTodayStudy(context: Context, zoneId: String, nowEpochMillis: Long = System.currentTimeMillis()) {
        val startOfToday = startOfDayMillis(zoneId, nowEpochMillis)
        val remaining = readState(context).sessions.filter { it.completedEpochMillis < startOfToday }
        prefs(context).edit()
            .putString(KEY_SESSION_HISTORY, encodeSessions(remaining))
            .apply()
    }

    /**
     * Clears all stored Pomodoro study history (daily, weekly, and monthly).
     */
    @Synchronized
    fun clearAllStudyHistory(context: Context) {
        prefs(context).edit()
            .putInt(KEY_TOTAL_STUDY_MINUTES, 0)
            .putString(KEY_SESSION_HISTORY, "")
            .apply()
    }

    /**
     * Computes Daily (today since 00:00 in [zoneId], auto-resets every 24h),
     * Weekly (last 7 days including today), Monthly (last 30 days including today),
     * and the 7-day breakdown chart.
     */
    fun computeStudyStats(
        sessions: List<PomodoroSessionRecord>,
        zoneId: String,
        nowEpochMillis: Long = System.currentTimeMillis(),
        language: AppLanguage = AppLanguage.FA
    ): PomodoroStudyStats {
        val tz = TimeZone.getTimeZone(zoneId)
        val todayStart = startOfDayMillis(zoneId, nowEpochMillis)
        val weekStart = startOfDayDaysAgoMillis(tz, nowEpochMillis, 6)
        val monthStart = startOfDayDaysAgoMillis(tz, nowEpochMillis, 29)

        var todayMin = 0
        var todayCount = 0
        var weekMin = 0
        var weekCount = 0
        var monthMin = 0
        var monthCount = 0

        for (session in sessions) {
            val ts = session.completedEpochMillis
            if (ts >= monthStart) {
                monthMin += session.durationMinutes
                monthCount++
                if (ts >= weekStart) {
                    weekMin += session.durationMinutes
                    weekCount++
                    if (ts >= todayStart) {
                        todayMin += session.durationMinutes
                        todayCount++
                    }
                }
            }
        }

        // Build 7-day breakdown ordered from 6 days ago -> today
        val bars = ArrayList<DailyStudyBar>(7)
        for (daysAgo in 6 downTo 0) {
            val dayStart = startOfDayDaysAgoMillis(tz, nowEpochMillis, daysAgo)
            val dayEnd = if (daysAgo == 0) Long.MAX_VALUE else startOfDayDaysAgoMillis(tz, nowEpochMillis, daysAgo - 1)
            val cal = Calendar.getInstance(tz, Locale.US).apply { timeInMillis = dayStart }
            val dow = cal.get(Calendar.DAY_OF_WEEK)
            val shortLabel = if (language == AppLanguage.EN) {
                when (dow) {
                    Calendar.SATURDAY -> "Sat"
                    Calendar.SUNDAY -> "Sun"
                    Calendar.MONDAY -> "Mon"
                    Calendar.TUESDAY -> "Tue"
                    Calendar.WEDNESDAY -> "Wed"
                    Calendar.THURSDAY -> "Thu"
                    Calendar.FRIDAY -> "Fri"
                    else -> ""
                }
            } else {
                when (dow) {
                    Calendar.SATURDAY -> "ش"
                    Calendar.SUNDAY -> "ی"
                    Calendar.MONDAY -> "د"
                    Calendar.TUESDAY -> "س"
                    Calendar.WEDNESDAY -> "چ"
                    Calendar.THURSDAY -> "پ"
                    Calendar.FRIDAY -> "ج"
                    else -> ShamsiCalendar.persianWeekday(dow).take(1)
                }
            }
            val dayMins = sessions
                .filter { it.completedEpochMillis in dayStart until dayEnd }
                .sumOf { it.durationMinutes }

            val todayWord = if (language == AppLanguage.EN) "Today" else "امروز"
            bars.add(
                DailyStudyBar(
                    dayLabelFa = if (daysAgo == 0) todayWord else shortLabel,
                    minutes = dayMins,
                    isToday = daysAgo == 0
                )
            )
        }

        return PomodoroStudyStats(
            todayMinutes = todayMin,
            todaySessions = todayCount,
            weeklyMinutes = weekMin,
            weeklySessions = weekCount,
            monthlyMinutes = monthMin,
            monthlySessions = monthCount,
            last7Days = bars
        )
    }

    fun startOfDayMillis(zoneId: String, nowEpochMillis: Long): Long {
        val tz = TimeZone.getTimeZone(zoneId)
        return startOfDayDaysAgoMillis(tz, nowEpochMillis, 0)
    }

    fun nextMidnightMillis(zoneId: String, nowEpochMillis: Long = System.currentTimeMillis()): Long {
        val tz = TimeZone.getTimeZone(zoneId)
        val cal = Calendar.getInstance(tz, Locale.US).apply {
            timeInMillis = nowEpochMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 5)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }

    private fun startOfDayDaysAgoMillis(tz: TimeZone, nowEpochMillis: Long, daysAgo: Int): Long {
        val cal = Calendar.getInstance(tz, Locale.US).apply {
            timeInMillis = nowEpochMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (daysAgo > 0) {
                add(Calendar.DAY_OF_YEAR, -daysAgo)
            }
        }
        return cal.timeInMillis
    }

    private fun encodeSessions(sessions: List<PomodoroSessionRecord>): String {
        return sessions.joinToString(";") { "${it.completedEpochMillis}:${it.durationMinutes}" }
    }

    private fun decodeSessions(raw: String): List<PomodoroSessionRecord> {
        if (raw.isBlank()) return emptyList()
        return raw.split(";").mapNotNull { entry ->
            val parts = entry.split(":")
            if (parts.size != 2) return@mapNotNull null
            val ts = parts[0].toLongOrNull() ?: return@mapNotNull null
            val dur = parts[1].toIntOrNull() ?: return@mapNotNull null
            if (dur <= 0) null else PomodoroSessionRecord(ts, dur)
        }
    }

    /**
     * Formats study duration naturally in Persian or English:
     * FA: "۰ دقیقه", "۵۰ دقیقه", "۱ ساعت و ۲۵ دقیقه"
     * EN: "0 min", "50 min", "1h 25m"
     */
    fun formatStudyDuration(
        totalMinutes: Int,
        language: AppLanguage = AppLanguage.FA,
        usePersianDigits: Boolean = true
    ): String {
        val safe = totalMinutes.coerceAtLeast(0)
        val hours = safe / 60
        val mins = safe % 60
        if (language == AppLanguage.EN) {
            return when {
                hours == 0 -> "$mins min"
                mins == 0 -> "${hours}h"
                else -> "${hours}h ${mins}m"
            }
        }
        val raw = when {
            hours == 0 -> "$mins دقیقه"
            mins == 0 -> "$hours ساعت"
            else -> "$hours ساعت و $mins دقیقه"
        }
        return raw.formatDigits(usePersianDigits)
    }

    fun formatStudyDurationFa(totalMinutes: Int, usePersianDigits: Boolean = true): String {
        return formatStudyDuration(totalMinutes, AppLanguage.FA, usePersianDigits)
    }

    fun formatCountdown(remainingMillis: Long, usePersianDigits: Boolean): String {
        val totalSeconds = ((remainingMillis + 999L) / 1000L).coerceAtLeast(0L)
        val mins = totalSeconds / 60L
        val secs = totalSeconds % 60L
        val raw = String.format(Locale.US, "%02d:%02d", mins, secs)
        return raw.formatDigits(usePersianDigits)
    }
}
