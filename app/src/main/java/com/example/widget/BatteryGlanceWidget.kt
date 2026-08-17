package com.example.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.MainActivity
import com.example.data.BatteryDataReader
import com.example.data.ServiceState
import com.example.model.BatteryStatus
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Modern Compact Home Screen Glance Widget.
 * - Active State: Displays live ammeter current (mA), status, battery %, voltage, and temp.
 * - Paused State: Displays "Monitoring Paused" with warning accent and tap-to-resume action.
 */
class BatteryGlanceWidget : GlanceAppWidget() {

    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

    companion object {
        val KEY_IS_MONITORING = booleanPreferencesKey("widget_is_monitoring")
        val KEY_CURRENT_MA = intPreferencesKey("widget_current_ma")
        val KEY_LEVEL = intPreferencesKey("widget_level_percent")
        val KEY_VOLTAGE = stringPreferencesKey("widget_voltage")
        val KEY_TEMP = stringPreferencesKey("widget_temp")
        val KEY_STATUS = stringPreferencesKey("widget_status")
        val KEY_LAST_UPDATE = longPreferencesKey("widget_last_update")
    }

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            GlanceTheme {
                val prefs = currentState<Preferences>()
                val isMonitoring = prefs[KEY_IS_MONITORING] ?: ServiceState.isMonitoring(context)

                if (isMonitoring) {
                    ActiveBatteryWidget(context = context, prefs = prefs)
                } else {
                    PausedMonitoringWidget()
                }
            }
        }
    }

    /**
     * Active Monitoring State UI.
     */
    @Composable
    private fun ActiveBatteryWidget(context: Context, prefs: Preferences) {
        val rawCurrentMa = prefs[KEY_CURRENT_MA]
        val rawLevel = prefs[KEY_LEVEL]
        val rawVoltage = prefs[KEY_VOLTAGE]
        val rawTemp = prefs[KEY_TEMP]
        val rawStatus = prefs[KEY_STATUS]

        val currentMilliAmps: Int
        val levelPercent: Int
        val voltageText: String
        val tempText: String
        val statusName: String

        if (rawCurrentMa != null && rawLevel != null) {
            currentMilliAmps = rawCurrentMa
            levelPercent = rawLevel
            voltageText = rawVoltage ?: "4.00V"
            tempText = rawTemp ?: "28.0°C"
            statusName = rawStatus ?: BatteryStatus.DISCHARGING.name
        } else {
            val reader = BatteryDataReader(context)
            val info = reader.readBatteryInfo()
            currentMilliAmps = (info.currentAmperes * 1000f).roundToInt()
            levelPercent = info.levelPercent
            voltageText = "${String.format(Locale.US, "%.2f", info.voltageVolts)}V"
            tempText = "${String.format(Locale.US, "%.1f", info.temperatureCelsius)}°C"
            statusName = info.status.name
        }

        val isCharging = statusName == BatteryStatus.CHARGING.name
        val currentSign = if (currentMilliAmps > 0) "+" else if (currentMilliAmps < 0) "-" else ""
        val currentText = "$currentSign${String.format(Locale.US, "%,d", abs(currentMilliAmps))} mA"

        val statusLabel = when (statusName) {
            BatteryStatus.CHARGING.name -> "CHARGING CURRENT"
            BatteryStatus.FULL.name -> "BATTERY FULL"
            BatteryStatus.DISCHARGING.name -> "DISCHARGING"
            BatteryStatus.NOT_CHARGING.name -> "CONNECTED (IDLE)"
            else -> "CURRENT FLOW"
        }

        val bgDark = Color(0xFF191B1F)
        val pillBg = Color(0xFF2D353E)
        val iceBlue = Color(0xFFD0E4FF)
        val textWhite = Color(0xFFF1F3F9)
        val textSub = Color(0xFF9EA4AF)

        val heroTextColor = if (isCharging) iceBlue else textWhite

        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(bgDark)
                .cornerRadius(20.dp)
                .padding(horizontal = 14.dp, vertical = 8.dp)
                .clickable(actionStartActivity<MainActivity>()),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Primary Hero Attraction: Bold mA current flow
                Column(
                    modifier = GlanceModifier.defaultWeight(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = currentText,
                        style = TextStyle(
                            color = ColorProvider(day = heroTextColor, night = heroTextColor),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = GlanceModifier.height(1.dp))
                    Text(
                        text = statusLabel,
                        style = TextStyle(
                            color = ColorProvider(day = textSub, night = textSub),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }

                Spacer(modifier = GlanceModifier.width(8.dp))

                // Right Side: Battery % Badge & Live Voltage / Temperature
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = GlanceModifier
                            .background(pillBg)
                            .cornerRadius(10.dp)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                            .clickable(actionRunCallback<RefreshWidgetAction>()),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isCharging) "⚡ $levelPercent%" else "🔋 $levelPercent%",
                            style = TextStyle(
                                color = ColorProvider(day = iceBlue, night = iceBlue),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Spacer(modifier = GlanceModifier.height(2.dp))

                    Text(
                        text = "$voltageText  •  $tempText",
                        style = TextStyle(
                            color = ColorProvider(day = textSub, night = textSub),
                            fontSize = 10.sp
                        )
                    )
                }
            }
        }
    }

    /**
     * Paused Monitoring State UI.
     * Displays warning accent and prompts the user to reopen the app to resume.
     */
    @Composable
    private fun PausedMonitoringWidget() {
        val bgDark = Color(0xFF191B1F)
        val warningOrange = Color(0xFFFF9800)
        val textSub = Color(0xFFB0B7C3)
        val buttonBg = Color(0xFF2C2519)

        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(bgDark)
                .cornerRadius(20.dp)
                .padding(horizontal = 14.dp, vertical = 8.dp)
                .clickable(actionStartActivity<MainActivity>()),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Column: Paused Label & Descriptive Subtext
                Column(
                    modifier = GlanceModifier.defaultWeight(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "⏸ Monitoring Paused",
                        style = TextStyle(
                            color = ColorProvider(day = warningOrange, night = warningOrange),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = GlanceModifier.height(2.dp))
                    Text(
                        text = "Tap to open app and resume",
                        style = TextStyle(
                            color = ColorProvider(day = textSub, night = textSub),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Normal
                        )
                    )
                }

                Spacer(modifier = GlanceModifier.width(8.dp))

                // Right: Resume Action Button
                Box(
                    modifier = GlanceModifier
                        .background(buttonBg)
                        .cornerRadius(12.dp)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .clickable(actionStartActivity<MainActivity>()),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Resume",
                        style = TextStyle(
                            color = ColorProvider(day = warningOrange, night = warningOrange),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

/**
 * ActionCallback triggered when tapping on the widget's pill badge to force an immediate refresh.
 */
class RefreshWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        BatteryWidgetUpdateManager.updateWidgetNow(context)
    }
}
