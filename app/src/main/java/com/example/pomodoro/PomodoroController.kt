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
import com.example.widget.ZoneClockWidgetProvider

object PomodoroController {
    private const val ALARM_REQUEST_CODE = 7102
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

    fun resetTotalStudyMinutes(context: Context) {
        val appContext = context.applicationContext
        PomodoroRepository.resetTotalStudyMinutes(appContext)
        ZoneClockWidgetProvider.updateAllWidgets(appContext)
    }

    /**
     * Checks if the active timer has finished; if so, atomically records the completed study minutes,
     * refreshes widgets, posts a completion notification, and plays the musical completion melody.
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
        ZoneClockWidgetProvider.updateAllWidgets(appContext)
        val totalMinutes = PomodoroRepository.readState(appContext).totalStudyMinutes
        postCompletionNotification(appContext, completedMinutes, totalMinutes)
        PomodoroSoundPlayer.playCompletionMelody(appContext, onSoundFinished)
        return true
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

    private fun postCompletionNotification(
        context: Context,
        completedMinutes: Int,
        totalStudyMinutes: Int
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

        val sessionText = PomodoroRepository.formatStudyDurationFa(completedMinutes, usePersianDigits = true)
        val totalText = PomodoroRepository.formatStudyDurationFa(totalStudyMinutes, usePersianDigits = true)

        val notification = NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_tomato)
            .setContentTitle(context.getString(R.string.pomodoro_finished_title))
            .setContentText("جلسه $sessionText به پایان رسید • مجموع مطالعه: $totalText")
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
