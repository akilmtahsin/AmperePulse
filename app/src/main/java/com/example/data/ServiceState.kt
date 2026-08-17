package com.example.data

import android.content.Context
import android.content.SharedPreferences

/**
 * Service State persistence manager to track whether background telemetry
 * and foreground battery monitoring are active or explicitly paused by the user.
 */
object ServiceState {
    private const val PREFS_NAME = "battery_service_state_prefs"
    private const val KEY_IS_MONITORING = "is_monitoring_active"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    /**
     * Updates the persistent monitoring state flag.
     */
    fun setMonitoring(context: Context, isRunning: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_IS_MONITORING, isRunning).apply()
    }

    /**
     * Checks whether battery monitoring is currently enabled.
     * Defaults to true on first installation.
     */
    fun isMonitoring(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_IS_MONITORING, true)
    }
}
