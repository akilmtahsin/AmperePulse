package com.example.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import com.example.service.BatteryMonitoringService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * AppWidget receiver for BatteryGlanceWidget with automatic updates and system event hooks.
 */
class BatteryGlanceWidgetReceiver : GlanceAppWidgetReceiver() {

    override val glanceAppWidget: GlanceAppWidget = BatteryGlanceWidget()

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Ensure persistent background monitoring service, alarm and dynamic listeners are active
                BatteryMonitoringService.startService(context)
                BatteryWidgetUpdateManager.registerDynamicReceiver(context)
                BatteryWidgetUpdateManager.scheduleWidgetUpdates(context)
                BatteryWidgetUpdateManager.startActiveTicker(context)

                // Update the widget content
                BatteryWidgetUpdateManager.updateWidgetNow(context)
            } catch (_: Exception) {
                // Background update safety
            } finally {
                try {
                    pendingResult.finish()
                } catch (_: Exception) {}
            }
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        BatteryMonitoringService.startService(context)
        BatteryWidgetUpdateManager.registerDynamicReceiver(context)
        BatteryWidgetUpdateManager.scheduleWidgetUpdates(context)
        BatteryWidgetUpdateManager.startActiveTicker(context)
        BatteryWidgetUpdateManager.updateWidgetNow(context)
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        BatteryMonitoringService.startService(context)
        BatteryWidgetUpdateManager.registerDynamicReceiver(context)
        BatteryWidgetUpdateManager.scheduleWidgetUpdates(context)
        BatteryWidgetUpdateManager.startActiveTicker(context)
        BatteryWidgetUpdateManager.updateWidgetNow(context)
    }
}
