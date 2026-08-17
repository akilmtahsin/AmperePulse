package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BatteryDataReader
import com.example.data.ServiceState
import com.example.model.BatteryInfo
import com.example.model.BatteryStatus
import com.example.service.BatteryMonitoringService
import com.example.widget.BatteryWidgetUpdateManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Data point for live current & voltage graphs.
 */
data class BatteryGraphPoint(
    val timestamp: Long,
    val currentAmperes: Float,
    val voltageVolts: Float,
    val temperatureCelsius: Float
)

/**
 * Log entry for battery status change events.
 */
data class BatteryEventLog(
    val id: Long = System.currentTimeMillis(),
    val timeFormatted: String,
    val eventTitle: String,
    val description: String,
    val isPositive: Boolean
)

/**
 * Session statistics since app opened / last reset.
 */
data class BatterySessionStats(
    val minCurrentAmperes: Float = 0f,
    val maxCurrentAmperes: Float = 0f,
    val avgCurrentAmperes: Float = 0f,
    val sampleCount: Int = 0,
    val maxPowerWatts: Float = 0f,
    val minVoltageVolts: Float = 0f,
    val maxVoltageVolts: Float = 0f,
    val peakTemperature: Float = 0f
)

/**
 * ViewModel managing real-time battery observations, history series, and service state.
 */
class BatteryViewModel(application: Application) : AndroidViewModel(application) {

    private val dataReader = BatteryDataReader(application.applicationContext)

    private val _batteryInfo = MutableStateFlow(dataReader.readBatteryInfo())
    val batteryInfo: StateFlow<BatteryInfo> = _batteryInfo.asStateFlow()

    private val _isMonitoring = MutableStateFlow(ServiceState.isMonitoring(application))
    val isMonitoring: StateFlow<Boolean> = _isMonitoring.asStateFlow()

    private val _history = MutableStateFlow<List<BatteryGraphPoint>>(emptyList())
    val history: StateFlow<List<BatteryGraphPoint>> = _history.asStateFlow()

    private val _stats = MutableStateFlow(BatterySessionStats())
    val stats: StateFlow<BatterySessionStats> = _stats.asStateFlow()

    private val _eventLogs = MutableStateFlow<List<BatteryEventLog>>(emptyList())
    val eventLogs: StateFlow<List<BatteryEventLog>> = _eventLogs.asStateFlow()

    // Settings
    private val _useFahrenheit = MutableStateFlow(false)
    val useFahrenheit: StateFlow<Boolean> = _useFahrenheit.asStateFlow()

    private val _refreshIntervalMs = MutableStateFlow(1000L)
    val refreshIntervalMs: StateFlow<Long> = _refreshIntervalMs.asStateFlow()

    private var observerJob: Job? = null
    private var lastStatus: BatteryStatus = BatteryStatus.UNKNOWN
    private var lastWidgetUpdateTime: Long = 0L
    private var lastWidgetLevel: Int = -1
    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    init {
        startObserving()
        refreshNow()
    }

    fun checkServiceState() {
        val active = ServiceState.isMonitoring(getApplication())
        _isMonitoring.value = active
        if (active && observerJob?.isActive != true) {
            startObserving()
        }
    }

    fun startMonitoring() {
        val app = getApplication<Application>()
        ServiceState.setMonitoring(app, true)
        _isMonitoring.value = true
        BatteryMonitoringService.startService(app)
        startObserving()
        refreshNow()
    }

    fun stopMonitoring() {
        val app = getApplication<Application>()
        ServiceState.setMonitoring(app, false)
        _isMonitoring.value = false
        BatteryMonitoringService.stopService(app)
        observerJob?.cancel()
        observerJob = null
    }

    fun setUseFahrenheit(enabled: Boolean) {
        _useFahrenheit.value = enabled
    }

    fun setRefreshInterval(intervalMs: Long) {
        _refreshIntervalMs.value = intervalMs
        startObserving()
    }

    fun refreshNow() {
        viewModelScope.launch(Dispatchers.Default) {
            val latest = dataReader.readBatteryInfo()
            processNewReading(latest)
            BatteryWidgetUpdateManager.updateWidgetNow(getApplication<Application>())
        }
    }

    fun resetSessionStats() {
        val current = _batteryInfo.value
        _stats.value = BatterySessionStats(
            minCurrentAmperes = current.currentAmperes,
            maxCurrentAmperes = current.currentAmperes,
            avgCurrentAmperes = current.currentAmperes,
            sampleCount = 1,
            maxPowerWatts = current.powerWatts,
            minVoltageVolts = current.voltageVolts,
            maxVoltageVolts = current.voltageVolts,
            peakTemperature = current.temperatureCelsius
        )
        _history.value = listOf(
            BatteryGraphPoint(
                timestamp = current.timestamp,
                currentAmperes = current.currentAmperes,
                voltageVolts = current.voltageVolts,
                temperatureCelsius = current.temperatureCelsius
            )
        )
    }

    private fun startObserving() {
        observerJob?.cancel()
        observerJob = viewModelScope.launch(Dispatchers.Default) {
            dataReader.observeBatteryInfo(_refreshIntervalMs.value).collectLatest { info ->
                processNewReading(info)
            }
        }
    }

    private fun processNewReading(info: BatteryInfo) {
        _batteryInfo.value = info

        // Check for state changes to log
        if (lastStatus != BatteryStatus.UNKNOWN && lastStatus != info.status) {
            val isCharging = info.status == BatteryStatus.CHARGING
            val event = BatteryEventLog(
                timeFormatted = timeFormat.format(Date(info.timestamp)),
                eventTitle = if (isCharging) "Started Charging (${info.plugType.displayName})" else "Switched to ${info.status.displayName}",
                description = "Current: ${String.format(Locale.US, "%.2f A", info.currentAmperes)} • ${info.levelPercent}%",
                isPositive = isCharging
            )
            _eventLogs.update { (listOf(event) + it).take(50) }
        }
        lastStatus = info.status

        // Update sparkline history (max 60 points)
        val newPoint = BatteryGraphPoint(
            timestamp = info.timestamp,
            currentAmperes = info.currentAmperes,
            voltageVolts = info.voltageVolts,
            temperatureCelsius = info.temperatureCelsius
        )
        _history.update { currentList ->
            (currentList + newPoint).takeLast(60)
        }

        // Auto-update widget on significant change or at least every 2 seconds
        val now = System.currentTimeMillis()
        val shouldUpdateWidget = (now - lastWidgetUpdateTime >= 2000L) ||
                (lastWidgetLevel != info.levelPercent) ||
                (lastStatus != info.status)
        if (shouldUpdateWidget) {
            lastWidgetUpdateTime = now
            lastWidgetLevel = info.levelPercent
            BatteryWidgetUpdateManager.updateWidgetNow(getApplication<Application>())
        }

        // Update stats
        _stats.update { prev ->
            if (prev.sampleCount == 0) {
                BatterySessionStats(
                    minCurrentAmperes = info.currentAmperes,
                    maxCurrentAmperes = info.currentAmperes,
                    avgCurrentAmperes = info.currentAmperes,
                    sampleCount = 1,
                    maxPowerWatts = info.powerWatts,
                    minVoltageVolts = info.voltageVolts,
                    maxVoltageVolts = info.voltageVolts,
                    peakTemperature = info.temperatureCelsius
                )
            } else {
                val newCount = prev.sampleCount + 1
                val newAvg = ((prev.avgCurrentAmperes * prev.sampleCount) + info.currentAmperes) / newCount
                BatterySessionStats(
                    minCurrentAmperes = minOf(prev.minCurrentAmperes, info.currentAmperes),
                    maxCurrentAmperes = maxOf(prev.maxCurrentAmperes, info.currentAmperes),
                    avgCurrentAmperes = newAvg,
                    sampleCount = newCount,
                    maxPowerWatts = maxOf(prev.maxPowerWatts, info.powerWatts),
                    minVoltageVolts = minOf(prev.minVoltageVolts, info.voltageVolts),
                    maxVoltageVolts = maxOf(prev.maxVoltageVolts, info.voltageVolts),
                    peakTemperature = maxOf(prev.peakTemperature, info.temperatureCelsius)
                )
            }
        }
    }
}
