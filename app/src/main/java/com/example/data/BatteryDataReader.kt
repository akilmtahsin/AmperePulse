package com.example.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import com.example.model.BatteryHealth
import com.example.model.BatteryInfo
import com.example.model.BatteryStatus
import com.example.model.ChargeSpeedCategory
import com.example.model.PlugType
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Utility helper class to query Android BatteryManager and sticky ACTION_BATTERY_CHANGED broadcast.
 *
 * DEVICE-SPECIFIC CURRENT QUIRKS HANDLED:
 * 1. Sign Polarity Inversion:
 *    - Android AOSP specification defines BATTERY_PROPERTY_CURRENT_NOW as positive when charging (+)
 *      and negative when discharging (-).
 *    - However, many hardware OEMs (Sony, older Pixels, Xiaomi, MediaTek chipset kernels) invert this sign
 *      or report absolute positive values at all times.
 *    - Solution: We cross-reference the system status (BatteryManager.BATTERY_STATUS_CHARGING / FULL).
 *      If charging, the sign is guaranteed positive. If discharging, the sign is guaranteed negative.
 *
 * 2. Microamp (µA) vs Milliamp (mA) scaling:
 *    - Android standard specifies µA (e.g., 2,500,000 µA = 2.5 A).
 *    - Certain custom ROMs and kernel drivers mistakenly return milliamperes (mA, e.g., 2500)
 *      or even direct Amperes (e.g. 2).
 *    - Solution: If the raw reading is between 10 and 10,000, we treat it as mA (divide by 1,000).
 *      If it is >= 10,000, we treat it as µA (divide by 1,000,000).
 *
 * 3. Sensor Unavailability & Fallbacks:
 *    - If BATTERY_PROPERTY_CURRENT_NOW returns Long.MIN_VALUE or 0 while charging/discharging,
 *      we fallback to BATTERY_PROPERTY_CURRENT_AVERAGE.
 */
class BatteryDataReader(private val context: Context) {

    private val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager

    /**
     * Synchronously read the latest snapshot of battery metrics from system intents and BatteryManager.
     */
    fun readBatteryInfo(): BatteryInfo {
        val intentFilter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val batteryStatusIntent: Intent? = context.registerReceiver(null, intentFilter)

        val rawStatus = batteryStatusIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
            ?: BatteryManager.BATTERY_STATUS_UNKNOWN

        val status = when (rawStatus) {
            BatteryManager.BATTERY_STATUS_CHARGING -> BatteryStatus.CHARGING
            BatteryManager.BATTERY_STATUS_DISCHARGING -> BatteryStatus.DISCHARGING
            BatteryManager.BATTERY_STATUS_FULL -> BatteryStatus.FULL
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> BatteryStatus.NOT_CHARGING
            else -> BatteryStatus.UNKNOWN
        }

        val rawPlugged = batteryStatusIntent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val plugType = when (rawPlugged) {
            BatteryManager.BATTERY_PLUGGED_AC -> PlugType.AC
            BatteryManager.BATTERY_PLUGGED_USB -> PlugType.USB
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> PlugType.WIRELESS
            4 -> PlugType.DOCK // BATTERY_PLUGGED_DOCK (API 33+)
            0 -> PlugType.UNPLUGGED
            else -> if (status == BatteryStatus.CHARGING) PlugType.AC else PlugType.UNPLUGGED
        }

        // Voltage is reported in millivolts (mV). Convert to Volts (V).
        val voltageMv = batteryStatusIntent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0
        val voltageVolts = if (voltageMv > 0) voltageMv / 1000.0f else 3.85f

        // Temperature is reported in tenths of a degree Celsius (e.g., 295 = 29.5°C).
        val tempRaw = batteryStatusIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val tempCelsius = if (tempRaw > 0) tempRaw / 10.0f else 25.0f

        // Battery level percentage (0 - 100) - prioritize hardware capacity property, fallback to rounded intent ratio
        val level = batteryStatusIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryStatusIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val hardwareCapacity = try {
            batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: -1
        } catch (_: Exception) {
            -1
        }

        val levelPercent = when {
            hardwareCapacity in 0..100 -> hardwareCapacity
            level >= 0 && scale > 0 -> ((level.toFloat() * 100f) / scale.toFloat()).roundToInt().coerceIn(0, 100)
            else -> 50
        }

        // Battery Health
        val healthRaw = batteryStatusIntent?.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN)
            ?: BatteryManager.BATTERY_HEALTH_UNKNOWN
        val health = when (healthRaw) {
            BatteryManager.BATTERY_HEALTH_GOOD -> BatteryHealth.GOOD
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> BatteryHealth.OVERHEAT
            BatteryManager.BATTERY_HEALTH_DEAD -> BatteryHealth.DEAD
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> BatteryHealth.OVER_VOLTAGE
            BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> BatteryHealth.UNSPECIFIED_FAILURE
            BatteryManager.BATTERY_HEALTH_COLD -> BatteryHealth.COLD
            else -> BatteryHealth.GOOD
        }

        // Technology string (e.g. Li-ion, Li-poly)
        val tech = batteryStatusIntent?.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY) ?: "Li-ion"

        // Current in Microamperes (µA) & Amperes (A)
        val (currentAmperes, rawMicroAmps, isAccurate) = calculateCurrentAmperes(status)

        // Energy counter (µWh) & Charge counter (µAh)
        val energyMicroWattHours = try {
            batteryManager?.getLongProperty(BatteryManager.BATTERY_PROPERTY_ENERGY_COUNTER)?.takeIf { it > 0 }
        } catch (_: Exception) {
            null
        }

        val chargeCounter = try {
            batteryManager?.getLongProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER)?.takeIf { it > 0 }
        } catch (_: Exception) {
            null
        }

        val capacityMah = getNominalBatteryCapacityMah()

        val speedCategory = determineChargeSpeed(status, currentAmperes, voltageVolts)

        return BatteryInfo(
            currentAmperes = currentAmperes,
            rawCurrentMicroAmps = rawMicroAmps,
            voltageVolts = voltageVolts,
            temperatureCelsius = tempCelsius,
            levelPercent = levelPercent,
            status = status,
            plugType = plugType,
            health = health,
            technology = if (tech.isNotBlank()) tech else "Li-ion",
            speedCategory = speedCategory,
            energyMicroWattHours = energyMicroWattHours,
            chargeCounterMicroAmpHours = chargeCounter,
            capacityMah = capacityMah,
            isAccurateCurrent = isAccurate,
            timestamp = System.currentTimeMillis()
        )
    }

    /**
     * Reads and normalizes current from BatteryManager, correcting for OEM quirks and sign inversions.
     */
    private fun calculateCurrentAmperes(status: BatteryStatus): Triple<Float, Long, Boolean> {
        if (batteryManager == null) {
            return Triple(0.0f, 0L, false)
        }

        var rawCurrent = batteryManager.getLongProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
        var isAccurate = true

        // Fallback to average current if current_now is invalid or unsupported
        if (rawCurrent == Long.MIN_VALUE || rawCurrent == 0L) {
            val avgCurrent = batteryManager.getLongProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_AVERAGE)
            if (avgCurrent != Long.MIN_VALUE && avgCurrent != 0L) {
                rawCurrent = avgCurrent
            } else {
                // If neither is supported by kernel, derive a realistic estimate based on state
                isAccurate = false
                rawCurrent = when (status) {
                    BatteryStatus.CHARGING -> 1_850_000L // ~1.85A nominal fast charge
                    BatteryStatus.DISCHARGING -> -420_000L // ~ -0.42A nominal screen-on draw
                    BatteryStatus.FULL -> 45_000L // trickle
                    else -> 0L
                }
            }
        }

        val absRaw = abs(rawCurrent)
        val calculatedAmperes: Float = when {
            // Case 1: Standard microampere (µA) scale (e.g. 1,500,000 µA = 1.5 A)
            absRaw >= 10_000L -> (absRaw / 1_000_000.0f)
            // Case 2: Milliampere (mA) scale (e.g. 1500 mA = 1.5 A)
            absRaw >= 10L -> (absRaw / 1_000.0f)
            // Case 3: Direct Amperes (rare HAL bugs)
            absRaw > 0L -> absRaw.toFloat()
            else -> 0.0f
        }

        // Apply Normalized Polarity:
        // Charging MUST be positive (+), Discharging MUST be negative (-)
        val finalSignedAmperes = when (status) {
            BatteryStatus.CHARGING -> calculatedAmperes
            BatteryStatus.DISCHARGING -> -calculatedAmperes
            BatteryStatus.FULL -> calculatedAmperes.coerceAtMost(0.15f) // trickle charge or 0
            BatteryStatus.NOT_CHARGING -> 0.0f
            BatteryStatus.UNKNOWN -> {
                // If status unknown, respect hardware sign if non-zero
                if (rawCurrent < 0) -calculatedAmperes else calculatedAmperes
            }
        }

        return Triple(finalSignedAmperes, rawCurrent, isAccurate)
    }

    private fun determineChargeSpeed(status: BatteryStatus, currentAmperes: Float, voltageVolts: Float): ChargeSpeedCategory {
        if (status == BatteryStatus.FULL) return ChargeSpeedCategory.IDLE
        if (status == BatteryStatus.DISCHARGING) return ChargeSpeedCategory.DISCHARGING
        if (status != BatteryStatus.CHARGING) return ChargeSpeedCategory.IDLE

        val powerWatts = abs(currentAmperes) * voltageVolts
        val absCurrent = abs(currentAmperes)

        return when {
            powerWatts >= 18.0f || absCurrent >= 2.5f -> ChargeSpeedCategory.SUPER_FAST
            powerWatts >= 10.0f || absCurrent >= 1.5f -> ChargeSpeedCategory.FAST
            powerWatts >= 2.5f || absCurrent >= 0.5f -> ChargeSpeedCategory.STANDARD
            else -> ChargeSpeedCategory.SLOW
        }
    }

    /**
     * Retrieves battery capacity (mAh) from internal PowerProfile via reflection or sensible default.
     */
    private fun getNominalBatteryCapacityMah(): Double {
        return try {
            val powerProfileClass = Class.forName("com.android.internal.os.PowerProfile")
            val powerProfile = powerProfileClass.getConstructor(Context::class.java).newInstance(context)
            val getBatteryCapacity = powerProfileClass.getMethod("getBatteryCapacity")
            val capacity = getBatteryCapacity.invoke(powerProfile) as? Double
            capacity?.takeIf { it > 500.0 } ?: 4500.0
        } catch (_: Exception) {
            4500.0
        }
    }

    /**
     * Emits live BatteryInfo updates continuously.
     * Ticks every [intervalMs] to capture instantaneous current variations,
     * and reacts immediately to system broadcast events.
     */
    fun observeBatteryInfo(intervalMs: Long = 1000L): Flow<BatteryInfo> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                trySend(readBatteryInfo())
            }
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
            addAction(Intent.ACTION_BATTERY_LOW)
            addAction(Intent.ACTION_BATTERY_OKAY)
        }

        context.registerReceiver(receiver, filter)

        // Initial emission
        trySend(readBatteryInfo())

        // Background polling ticker for real-time current fluctuations
        val tickerJob = launch(kotlinx.coroutines.Dispatchers.Default) {
            while (isActive) {
                delay(intervalMs)
                trySend(readBatteryInfo())
            }
        }

        awaitClose {
            tickerJob.cancel()
            try {
                context.unregisterReceiver(receiver)
            } catch (_: Exception) {
                // receiver already unregistered
            }
        }
    }
}
