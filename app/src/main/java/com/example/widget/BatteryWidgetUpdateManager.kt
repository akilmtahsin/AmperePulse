package com.example.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.PowerManager
import android.os.SystemClock
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.appwidget.updateAll
import androidx.glance.state.PreferencesGlanceStateDefinition
import com.example.data.BatteryDataReader
import com.example.data.ServiceState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Utility manager for reactive, continuous, and scheduled widget telemetry updates.
 */
object BatteryWidgetUpdateManager {

    const val ACTION_UPDATE_BATTERY_WIDGET = "com.example.action.UPDATE_BATTERY_WIDGET"
    private const val ALARM_REQUEST_CODE = 4401

    private val managerScope = CoroutineScope(Dispatchers.IO)
    private var tickerJob: Job? = null
    private var isReceiverRegistered = false

    private val dynamicBatteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            context?.let { ctx ->
                if (ServiceState.isMonitoring(ctx)) {
                    updateWidgetNow(ctx)
                    if (intent?.action == Intent.ACTION_SCREEN_ON || intent?.action == Intent.ACTION_USER_PRESENT) {
                        startActiveTicker(ctx)
                    }
                }
            }
        }
    }

    /**
     * Immediately reads the latest battery telemetry and writes it to Glance's DataStore state,
     * triggering instant recomposition and RemoteViews update on the homescreen.
     */
    fun updateWidgetNow(context: Context) {
        val appContext = context.applicationContext
        managerScope.launch {
            try {
                val isMonitoring = ServiceState.isMonitoring(appContext)
                val reader = BatteryDataReader(appContext)
                val info = reader.readBatteryInfo()
                val currentMilliAmps = (info.currentAmperes * 1000f).roundToInt()
                val voltageText = "${String.format(Locale.US, "%.2f", info.voltageVolts)}V"
                val tempText = "${String.format(Locale.US, "%.1f", info.temperatureCelsius)}°C"

                val glanceWidget = BatteryGlanceWidget()
                val glanceManager = GlanceAppWidgetManager(appContext)
                val glanceIds = glanceManager.getGlanceIds(BatteryGlanceWidget::class.java)

                for (glanceId in glanceIds) {
                    updateAppWidgetState(appContext, PreferencesGlanceStateDefinition, glanceId) { prefs ->
                        prefs.toMutablePreferences().apply {
                            this[BatteryGlanceWidget.KEY_IS_MONITORING] = isMonitoring
                            this[BatteryGlanceWidget.KEY_CURRENT_MA] = currentMilliAmps
                            this[BatteryGlanceWidget.KEY_LEVEL] = info.levelPercent
                            this[BatteryGlanceWidget.KEY_VOLTAGE] = voltageText
                            this[BatteryGlanceWidget.KEY_TEMP] = tempText
                            this[BatteryGlanceWidget.KEY_STATUS] = info.status.name
                            this[BatteryGlanceWidget.KEY_LAST_UPDATE] = System.currentTimeMillis()
                        }
                    }
                    glanceWidget.update(appContext, glanceId)
                }

                if (glanceIds.isEmpty()) {
                    glanceWidget.updateAll(appContext)
                }
            } catch (_: Exception) {
                try {
                    BatteryGlanceWidget().updateAll(appContext)
                } catch (_: Exception) {}
            }
        }
    }

    /**
     * Starts an active background ticker loop that updates the widget every 2 seconds
     * while the device screen is interactive and monitoring is active.
     */
    fun startActiveTicker(context: Context) {
        val appContext = context.applicationContext
        if (tickerJob?.isActive == true) return

        tickerJob = managerScope.launch {
            val powerManager = appContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
            while (isActive) {
                if (!ServiceState.isMonitoring(appContext)) {
                    break
                }
                val isScreenOn = powerManager?.isInteractive ?: true
                if (isScreenOn) {
                    updateWidgetNow(appContext)
                }
                delay(2000L)
            }
        }
    }

    fun stopActiveTicker() {
        tickerJob?.cancel()
        tickerJob = null
    }

    /**
     * Schedules repeating alarms so the widget continues updating even during background doze states.
     */
    fun scheduleWidgetUpdates(context: Context) {
        try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val intent = Intent(context, BatteryGlanceWidgetReceiver::class.java).apply {
                action = ACTION_UPDATE_BATTERY_WIDGET
            }

            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            } else {
                PendingIntent.FLAG_UPDATE_CURRENT
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                ALARM_REQUEST_CODE,
                intent,
                flags
            )

            val intervalMs = 60_000L
            val triggerAtMs = SystemClock.elapsedRealtime() + intervalMs

            alarmManager.setInexactRepeating(
                AlarmManager.ELAPSED_REALTIME,
                triggerAtMs,
                intervalMs,
                pendingIntent
            )
        } catch (_: Exception) {
            // Alarm scheduling fallback
        }
    }

    /**
     * Dynamically registers system broadcast receivers for real-time power and hardware events.
     */
    fun registerDynamicReceiver(context: Context) {
        if (isReceiverRegistered) return
        try {
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_BATTERY_CHANGED)
                addAction(Intent.ACTION_POWER_CONNECTED)
                addAction(Intent.ACTION_POWER_DISCONNECTED)
                addAction(Intent.ACTION_SCREEN_ON)
                addAction(Intent.ACTION_USER_PRESENT)
                addAction(Intent.ACTION_TIME_TICK)
            }
            context.applicationContext.registerReceiver(dynamicBatteryReceiver, filter)
            isReceiverRegistered = true
        } catch (_: Exception) {
            // Receiver registration fallback
        }
    }
}
