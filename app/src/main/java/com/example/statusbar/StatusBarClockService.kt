package com.example.statusbar

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.IconCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AppLanguage
import com.example.data.AppStringsProvider
import com.example.data.ClockPreferencesRepository
import com.example.data.TimeZoneEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Foreground Service keeping the user's selected timezone clock pinned permanently in the
 * Android top status bar via a dynamically rendered live Bitmap smallIcon, updated on every
 * system minute tick (ACTION_TIME_TICK) completely independent of the device's system timezone.
 */
class StatusBarClockService : Service() {

    private var isTickRegistered = false
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val timeTickReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_TIME_TICK,
                Intent.ACTION_TIME_CHANGED,
                Intent.ACTION_TIMEZONE_CHANGED,
                Intent.ACTION_DATE_CHANGED,
                Intent.ACTION_SCREEN_ON -> {
                    updateForegroundNotification()
                }
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ensureChannel()
        registerMinuteTicker()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            val repo = ClockPreferencesRepository(applicationContext)
            serviceScope.launch {
                repo.setShowStatusBarClock(false)
            }
            stopForegroundCompat()
            stopSelf()
            return START_NOT_STICKY
        }

        val notification = buildClockNotification()
        try {
            val fgsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            } else {
                0
            }
            ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, fgsType)
        } catch (_: Exception) {
            stopSelf()
            return START_NOT_STICKY
        }

        return START_STICKY
    }

    override fun onDestroy() {
        unregisterMinuteTicker()
        super.onDestroy()
    }

    private fun registerMinuteTicker() {
        if (isTickRegistered) return
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
            addAction(Intent.ACTION_DATE_CHANGED)
            addAction(Intent.ACTION_SCREEN_ON)
        }
        ContextCompat.registerReceiver(
            this,
            timeTickReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        isTickRegistered = true
    }

    private fun unregisterMinuteTicker() {
        if (!isTickRegistered) return
        try {
            unregisterReceiver(timeTickReceiver)
        } catch (_: IllegalArgumentException) {
        }
        isTickRegistered = false
    }

    private fun updateForegroundNotification() {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        manager.notify(NOTIFICATION_ID, buildClockNotification())
    }

    private fun buildClockNotification(): Notification {
        val config = ClockPreferencesRepository.readWidgetSnapshot(applicationContext)
        val strings = AppStringsProvider.forLanguage(config.language)
        val now = System.currentTimeMillis()
        val snapshot = TimeZoneEngine.snapshotForZone(
            zoneId = config.zoneId,
            epochMillis = now,
            is24Hour = config.is24Hour,
            usePersianDigits = config.usePersianDigits,
            language = config.language
        )

        val displayHour = if (config.is24Hour) snapshot.hour24 else snapshot.hour12
        val iconBitmap = StatusBarClockIconRenderer.renderTimeBitmap(displayHour, snapshot.minute)
        val smallIconCompat = IconCompat.createWithBitmap(iconBitmap)

        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPendingIntent = PendingIntent.getActivity(
            this,
            REQUEST_OPEN_APP,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, StatusBarClockService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            REQUEST_STOP_SERVICE,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val timeSuffix = if (config.is24Hour) "" else " ${snapshot.amPmLabel}"
        val title = "${snapshot.item.displayTitle(config.language)}  •  ${snapshot.timeText}$timeSuffix"
        val datePart = if (config.language == AppLanguage.FA && config.showShamsiDate) {
            snapshot.shamsiDateFa
        } else {
            snapshot.gregorianDateText
        }
        val contentText = "$datePart  (${snapshot.utcOffsetText})"

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(smallIconCompat)
            .setContentTitle(title)
            .setContentText(contentText)
            .setSubText(strings.independentBadge)
            .setOngoing(true)
            .setSilent(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(openPendingIntent)
            .addAction(
                0,
                strings.statusBarClockTurnOff,
                stopPendingIntent
            )
            .build()
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.status_bar_clock_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.status_bar_clock_channel_desc)
                setShowBadge(false)
                enableLights(false)
                enableVibration(false)
                setSound(null, null)
            }
            manager.createNotificationChannel(channel)
        }
    }

    private fun stopForegroundCompat() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
    }

    companion object {
        private const val CHANNEL_ID = "status_bar_live_clock_channel"
        private const val NOTIFICATION_ID = 9401
        private const val REQUEST_OPEN_APP = 9402
        private const val REQUEST_STOP_SERVICE = 9403

        const val ACTION_START_OR_UPDATE = "com.example.statusbar.ACTION_START_OR_UPDATE"
        const val ACTION_STOP = "com.example.statusbar.ACTION_STOP"

        fun hasNotificationPermission(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
            return ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        }

        fun startOrUpdate(context: Context): Boolean {
            if (!hasNotificationPermission(context)) return false
            val appContext = context.applicationContext
            val intent = Intent(appContext, StatusBarClockService::class.java).apply {
                action = ACTION_START_OR_UPDATE
            }
            return try {
                ContextCompat.startForegroundService(appContext, intent)
                true
            } catch (_: Exception) {
                false
            }
        }

        fun refreshIfEnabled(context: Context) {
            val enabled = ClockPreferencesRepository.isStatusBarClockEnabled(context)
            if (enabled) {
                startOrUpdate(context)
            }
        }

        fun stop(context: Context) {
            val appContext = context.applicationContext
            val intent = Intent(appContext, StatusBarClockService::class.java)
            try {
                appContext.stopService(intent)
            } catch (_: Exception) {
            }
        }
    }
}
