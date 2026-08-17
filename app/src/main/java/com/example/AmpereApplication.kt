package com.example

import android.app.Application
import com.example.service.BatteryMonitoringService
import com.example.widget.BatteryWidgetUpdateManager

/**
 * Custom Application class that initializes background battery monitoring and widget auto-updates.
 */
class AmpereApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // Initialize persistent background monitoring service, broadcast receivers, and widget updates
        BatteryMonitoringService.startService(this)
        BatteryWidgetUpdateManager.registerDynamicReceiver(this)
        BatteryWidgetUpdateManager.scheduleWidgetUpdates(this)
        BatteryWidgetUpdateManager.startActiveTicker(this)
        BatteryWidgetUpdateManager.updateWidgetNow(this)
    }
}
