package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.BatteryDataReader
import com.example.data.ServiceState
import com.example.model.BatteryInfo
import com.example.model.BatteryStatus
import com.example.widget.BatteryWidgetUpdateManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Persistent Foreground Service that ensures real-time battery monitoring
 * and continuous homescreen widget updates.
 */
class BatteryMonitoringService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.IO)
    private var tickerJob: Job? = null
    private lateinit var dataReader: BatteryDataReader
    private var isReceiverRegistered = false

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (ServiceState.isMonitoring(this@BatteryMonitoringService)) {
                updateTelemetryAndNotification()
                BatteryWidgetUpdateManager.updateWidgetNow(this@BatteryMonitoringService)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        ServiceState.setMonitoring(this, true)
        dataReader = BatteryDataReader(applicationContext)
        createNotificationChannel()

        // Initial notification
        val initialInfo = dataReader.readBatteryInfo()
        val notification = buildNotification(initialInfo)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (Build.VERSION.SDK_INT >= 34) {
                try {
                    startForeground(
                        NOTIFICATION_ID,
                        notification,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                    )
                } catch (_: Exception) {
                    startForeground(NOTIFICATION_ID, notification)
                }
            } else {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MANIFEST
                )
            }
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        registerBatteryReceiver()
        startLiveMonitoringLoop()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP_SERVICE) {
            // Explicitly mark monitoring as stopped/paused
            ServiceState.setMonitoring(this, false)
            tickerJob?.cancel()
            tickerJob = null

            if (isReceiverRegistered) {
                try {
                    unregisterReceiver(batteryReceiver)
                    isReceiverRegistered = false
                } catch (_: Exception) {}
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                stopForeground(STOP_FOREGROUND_REMOVE)
            } else {
                @Suppress("DEPRECATION")
                stopForeground(true)
            }

            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            manager?.cancel(NOTIFICATION_ID)

            // Immediately trigger an asynchronous update for the Jetpack Glance widget
            // so it reflects the "Monitoring Paused" state right away
            BatteryWidgetUpdateManager.stopActiveTicker()
            BatteryWidgetUpdateManager.updateWidgetNow(this)

            stopSelf()
            return START_NOT_STICKY
        }

        // Active monitoring started or refreshed
        ServiceState.setMonitoring(this, true)

        if (intent?.action == ACTION_REFRESH_NOW) {
            updateTelemetryAndNotification()
            BatteryWidgetUpdateManager.updateWidgetNow(this)
        } else {
            updateTelemetryAndNotification()
            BatteryWidgetUpdateManager.updateWidgetNow(this)
            startLiveMonitoringLoop()
        }

        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun registerBatteryReceiver() {
        if (isReceiverRegistered) return
        try {
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_BATTERY_CHANGED)
                addAction(Intent.ACTION_POWER_CONNECTED)
                addAction(Intent.ACTION_POWER_DISCONNECTED)
                addAction(Intent.ACTION_SCREEN_ON)
                addAction(Intent.ACTION_SCREEN_OFF)
                addAction(Intent.ACTION_USER_PRESENT)
            }
            registerReceiver(batteryReceiver, filter)
            isReceiverRegistered = true
        } catch (_: Exception) {
            // Receiver registration safety
        }
    }

    private fun startLiveMonitoringLoop() {
        if (tickerJob?.isActive == true) return

        tickerJob = serviceScope.launch {
            val powerManager = getSystemService(Context.POWER_SERVICE) as? PowerManager
            while (isActive) {
                if (!ServiceState.isMonitoring(this@BatteryMonitoringService)) {
                    break
                }
                val isInteractive = powerManager?.isInteractive ?: true
                if (isInteractive) {
                    updateTelemetryAndNotification()
                    BatteryWidgetUpdateManager.updateWidgetNow(this@BatteryMonitoringService)
                    delay(2000L)
                } else {
                    // Sleep longer during screen-off to conserve device battery
                    delay(15000L)
                }
            }
        }
    }

    private fun updateTelemetryAndNotification() {
        try {
            val info = dataReader.readBatteryInfo()
            val notification = buildNotification(info)
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            manager?.notify(NOTIFICATION_ID, notification)
        } catch (_: Exception) {
            // Telemetry update fallback
        }
    }

    private fun buildNotification(info: BatteryInfo): Notification {
        val isCharging = info.status == BatteryStatus.CHARGING
        val currentMilliAmps = (info.currentAmperes * 1000f).roundToInt()
        val currentSign = if (currentMilliAmps > 0) "+" else if (currentMilliAmps < 0) "-" else ""
        val currentStr = "$currentSign${String.format(Locale.US, "%,d", abs(currentMilliAmps))} mA"

        val statusStr = when (info.status) {
            BatteryStatus.CHARGING -> "⚡ Charging"
            BatteryStatus.FULL -> "🔋 Full"
            BatteryStatus.DISCHARGING -> "🔋 Discharging"
            BatteryStatus.NOT_CHARGING -> "Connected (Idle)"
            else -> "Active"
        }

        val title = "$currentStr • ${info.levelPercent}% ($statusStr)"
        val content = "${String.format(Locale.US, "%.2f", info.voltageVolts)}V • ${String.format(Locale.US, "%.1f", info.temperatureCelsius)}°C • ${String.format(Locale.US, "%.2f", info.powerWatts)}W"

        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingOpenApp = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val refreshIntent = Intent(this, BatteryMonitoringService::class.java).apply {
            action = ACTION_REFRESH_NOW
        }
        val pendingRefresh = PendingIntent.getService(
            this,
            1,
            refreshIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, BatteryMonitoringService::class.java).apply {
            action = ACTION_STOP_SERVICE
        }
        val pendingStop = PendingIntent.getService(
            this,
            2,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_img)
            .setContentTitle(title)
            .setContentText(content)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setContentIntent(pendingOpenApp)
            .addAction(R.drawable.ic_launcher_img, "Refresh", pendingRefresh)
            .addAction(R.drawable.ic_launcher_img, "Stop Monitoring", pendingStop)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Ampere Live Monitor",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Continuous real-time battery current and widget telemetry monitoring"
                setShowBadge(false)
                enableVibration(false)
                enableLights(false)
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            manager?.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        tickerJob?.cancel()
        if (isReceiverRegistered) {
            try {
                unregisterReceiver(batteryReceiver)
                isReceiverRegistered = false
            } catch (_: Exception) {}
        }
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        if (ServiceState.isMonitoring(this)) {
            BatteryWidgetUpdateManager.updateWidgetNow(this)
            BatteryWidgetUpdateManager.scheduleWidgetUpdates(this)
        }
    }

    companion object {
        const val CHANNEL_ID = "ampere_battery_monitor_channel"
        const val NOTIFICATION_ID = 2026
        const val ACTION_REFRESH_NOW = "com.example.action.REFRESH_BATTERY_SERVICE"
        const val ACTION_STOP_SERVICE = "com.example.action.STOP_BATTERY_SERVICE"

        fun startService(context: Context) {
            try {
                ServiceState.setMonitoring(context, true)
                val intent = Intent(context, BatteryMonitoringService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
                BatteryWidgetUpdateManager.updateWidgetNow(context)
            } catch (_: Exception) {
                // Service start fallback
            }
        }

        fun stopService(context: Context) {
            try {
                ServiceState.setMonitoring(context, false)
                val intent = Intent(context, BatteryMonitoringService::class.java).apply {
                    action = ACTION_STOP_SERVICE
                }
                context.startService(intent)
                BatteryWidgetUpdateManager.stopActiveTicker()
                BatteryWidgetUpdateManager.updateWidgetNow(context)
            } catch (_: Exception) {
                // Service stop fallback
            }
        }
    }
}
