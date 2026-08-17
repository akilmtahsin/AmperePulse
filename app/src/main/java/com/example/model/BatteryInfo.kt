package com.example.model

/**
 * Represents the charging or operating status of the device battery.
 */
enum class BatteryStatus(val displayName: String) {
    CHARGING("Charging"),
    DISCHARGING("Discharging"),
    FULL("Full (100%)"),
    NOT_CHARGING("Not Charging"),
    UNKNOWN("Unknown")
}

/**
 * Represents the power source plugged into the device.
 */
enum class PlugType(val displayName: String) {
    AC("AC Wall Charger"),
    USB("USB Port"),
    WIRELESS("Wireless Qi"),
    DOCK("Charging Dock"),
    UNPLUGGED("Battery Power (Unplugged)"),
    UNKNOWN("Unknown Source")
}

/**
 * Health condition of the battery reported by the system.
 */
enum class BatteryHealth(val displayName: String, val isGood: Boolean) {
    GOOD("Good Condition", true),
    OVERHEAT("Overheated (High Temp)", false),
    DEAD("Dead / Replace", false),
    OVER_VOLTAGE("Over-Voltage", false),
    UNSPECIFIED_FAILURE("Unspecified Failure", false),
    COLD("Cold (Sub-zero)", false),
    UNKNOWN("Unknown", true)
}

/**
 * Charging speed categorization based on current and calculated power.
 */
enum class ChargeSpeedCategory(val label: String, val colorHex: Long) {
    SUPER_FAST("Super Fast Charging", 0xFF00E676), // > 2.5A or > 18W
    FAST("Fast Charging", 0xFF00E5FF),             // 1.5A - 2.5A
    STANDARD("Standard Charging", 0xFF64B5F6),     // 0.5A - 1.5A
    SLOW("Slow Charging", 0xFFFFB74D),             // < 0.5A
    DISCHARGING("Active Discharging", 0xFFFF5252),
    IDLE("Idle / Fully Charged", 0xFF81C784)
}

/**
 * Comprehensive live snapshot of battery metrics.
 *
 * @param currentAmperes Signed current in Amperes. Positive (+) = charging into battery, Negative (-) = discharging.
 * @param rawCurrentMicroAmps The raw integer value received from BatteryManager.BATTERY_PROPERTY_CURRENT_NOW in µA.
 * @param voltageVolts Battery terminal voltage in Volts (e.g., 4.15 V).
 * @param temperatureCelsius Battery temperature in degrees Celsius (e.g., 28.5 °C).
 * @param temperatureFahrenheit Battery temperature in degrees Fahrenheit.
 * @param levelPercent Battery charge state of charge (0 - 100%).
 * @param status Charging/discharging status enum.
 * @param plugType Active plug type connection enum.
 * @param health Battery health condition enum.
 * @param technology Chemistry description (e.g. "Li-ion", "Li-poly").
 * @param powerWatts Instantaneous power in Watts (|Current| * Voltage).
 * @param speedCategory Descriptive speed level for UI indicators.
 * @param energyMicroWattHours Remaining energy in µWh if supported by device.
 * @param chargeCounterMicroAmpHours Battery charge counter in µAh if supported by device.
 * @param capacityMah Estimated capacity from Android PowerProfile or standard nominal.
 * @param isAccurateCurrent Whether the hardware kernel provides real current sensor readings.
 * @param timestamp Epoch millisecond timestamp of this reading.
 */
data class BatteryInfo(
    val currentAmperes: Float = 0.0f,
    val rawCurrentMicroAmps: Long = 0L,
    val voltageVolts: Float = 0.0f,
    val temperatureCelsius: Float = 0.0f,
    val temperatureFahrenheit: Float = (temperatureCelsius * 1.8f) + 32f,
    val levelPercent: Int = 0,
    val status: BatteryStatus = BatteryStatus.UNKNOWN,
    val plugType: PlugType = PlugType.UNKNOWN,
    val health: BatteryHealth = BatteryHealth.GOOD,
    val technology: String = "Li-ion",
    val powerWatts: Float = (kotlin.math.abs(currentAmperes) * voltageVolts),
    val speedCategory: ChargeSpeedCategory = ChargeSpeedCategory.IDLE,
    val energyMicroWattHours: Long? = null,
    val chargeCounterMicroAmpHours: Long? = null,
    val capacityMah: Double = 4500.0,
    val isAccurateCurrent: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)
