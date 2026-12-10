package com.example.pomodoro

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AppStringsProvider
import com.example.data.ClockPreferencesRepository
import com.example.widget.ZoneClockWidgetProvider

object PomodoroController {
    private const val ALARM_REQUEST_CODE = 7102
    private const val MIDNIGHT_RESET_REQUEST_CODE = 7109
    private const val NOTIFICATION_CHANNEL_ID = "pomodoro_completion_channel"
    private const val NOTIFICATION_ID = 7105

    fun toggleTimer(context: Context) {
        val state = PomodoroRepository.readState(context)
        if (state.isRunning) {
            stopTimer(context)
        } else {
            startTimer(context)
        }
    }

    fun startTimer(context: Context) {
        val appContext = context.applicationContext
        val started = PomodoroRepository.startSession(appContext)
        scheduleAlarm(appContext, started.endEpochMillis)
        scheduleNextMidnightWidgetRefresh(appContext)
        ZoneClockWidgetProvider.updateAllWidgets(appContext)
    }

    fun stopTimer(context: Context) {
        val appContext = context.applicationContext
        cancelAlarm(appContext)
        PomodoroRepository.stopSession(appContext)
        ZoneClockWidgetProvider.updateAllWidgets(appContext)
    }

    fun setDurationMinutes(context: Context, minutes: Int) {
        val appContext = context.applicationContext
        PomodoroRepository.setDurationMinutes(appContext, minutes)
        ZoneClockWidgetProvider.updateAllWidgets(appContext)
    }

    fun resetTodayStudy(context: Context) {
        val appContext = context.applicationContext
        val zoneId = ClockPreferencesRepository.readWidgetSnapshot(appContext).zoneId
        PomodoroRepository.resetTodayStudy(appContext, zoneId)
        ZoneClockWidgetProvider.updateAllWidgets(appContext)
    }

    fun clearAllStudyHistory(context: Context) {
        val appContext = context.applicationContext
        PomodoroRepository.clearAllStudyHistory(appContext)
        ZoneClockWidgetProvider.updateAllWidgets(appContext)
    }

    /**
     * Checks if the active timer has finished; if so, atomically records the completed session,
     * refreshes widgets, schedules midnight reset, posts notification, and plays the musical chime.
     */
    fun handleCompletionIfDue(
        context: Context,
        onSoundFinished: (() -> Unit)? = null
    ): Boolean {
        val appContext = context.applicationContext
        val completedMinutes = PomodoroRepository.completeSessionIfDue(appContext)
        if (completedMinutes == null) {
            onSoundFinished?.invoke()
            return false
        }

        cancelAlarm(appContext)
        scheduleNextMidnightWidgetRefresh(appContext)
        ZoneClockWidgetProvider.updateAllWidgets(appContext)

        val zoneId = ClockPreferencesRepository.readWidgetSnapshot(appContext).zoneId
        val stats = PomodoroRepository.computeStudyStats(
            sessions = PomodoroRepository.readState(appContext).sessions,
            zoneId = zoneId
        )
        postCompletionNotification(appContext, completedMinutes, stats.todayMinutes)
        PomodoroSoundPlayer.playCompletionMelody(appContext, onSoundFinished)
        return true
    }

    /**
     * Schedules a silent wake-up at 00:00:05 in the user's selected timezone so the Home Screen
     * Widget automatically resets today's 24-hour Pomodoro counter to 0 minutes every new day.
     */
    fun scheduleNextMidnightWidgetRefresh(context: Context) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val zoneId = ClockPreferencesRepository.readWidgetSnapshot(appContext).zoneId
        val triggerAt = PomodoroRepository.nextMidnightMillis(zoneId)
        val pendingIntent = buildMidnightResetPendingIntent(appContext)
        try {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC, triggerAt, pendingIntent)
        } catch (_: SecurityException) {
        }
    }

    private fun scheduleAlarm(context: Context, triggerAtMillis: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = buildAlarmPendingIntent(context)
        try {
            val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                alarmManager.canScheduleExactAlarms()
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    private fun cancelAlarm(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        alarmManager.cancel(buildAlarmPendingIntent(context))
    }

    private fun buildAlarmPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, PomodoroAlarmReceiver::class.java).apply {
            action = PomodoroAlarmReceiver.ACTION_POMODORO_FINISHED
        }
        return PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun buildMidnightResetPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, PomodoroAlarmReceiver::class.java).apply {
            action = PomodoroAlarmReceiver.ACTION_DAILY_WIDGET_RESET
        }
        return PendingIntent.getBroadcast(
            context,
            MIDNIGHT_RESET_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun postCompletionNotification(
        context: Context,
        completedMinutes: Int,
        todayStudyMinutes: Int
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                context.getString(R.string.pomodoro_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.pomodoro_channel_desc)
            }
            manager.createNotificationChannel(channel)
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val config = ClockPreferencesRepository.readWidgetSnapshot(context)
        val strings = AppStringsProvider.forLanguage(config.language)
        val sessionText = PomodoroRepository.formatStudyDuration(
            completedMinutes,
            language = config.language,
            usePersianDigits = true
        )
        val todayText = PomodoroRepository.formatStudyDuration(
            todayStudyMinutes,
            language = config.language,
            usePersianDigits = true
        )

        val notification = NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_tomato)
            .setContentTitle(strings.pomodoroFinishedTitle)
            .setContentText(strings.pomodoroFinishedNotification(sessionText, todayText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
        }
    }
}
