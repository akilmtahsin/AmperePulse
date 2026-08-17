package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AvTimer
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BatteryInfo
import com.example.model.BatteryStatus
import com.example.ui.theme.DarkNavyPill
import com.example.ui.theme.ElegantCardBorder
import com.example.ui.theme.ElegantIconBg
import com.example.ui.theme.ElegantSurfaceElevated
import com.example.ui.theme.IceBlueHero
import com.example.ui.theme.IceBlueHeroText
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun WidgetSettingsScreen(
    batteryInfo: BatteryInfo,
    isMonitoring: Boolean,
    onToggleMonitoring: () -> Unit,
    useFahrenheit: Boolean,
    onUseFahrenheitChange: (Boolean) -> Unit,
    refreshIntervalMs: Long,
    onRefreshIntervalChange: (Long) -> Unit,
    onSyncWidget: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCharging = batteryInfo.status == BatteryStatus.CHARGING
    val currentSign = if (batteryInfo.currentAmperes > 0f) "+" else ""

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "HOME SCREEN WIDGET PREVIEW",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    color = TextSecondary,
                    fontSize = 11.sp
                ),
                modifier = Modifier.padding(start = 4.dp, end = 4.dp)
            )
        }

        item {
            val currentMilliAmps = (batteryInfo.currentAmperes * 1000f).roundToInt()
            val currentSign = if (currentMilliAmps > 0) "+" else if (currentMilliAmps < 0) "-" else ""
            val currentText = "$currentSign${String.format(Locale.US, "%,d", abs(currentMilliAmps))} mA"

            val statusLabel = when (batteryInfo.status) {
                BatteryStatus.CHARGING -> "CHARGING CURRENT"
                BatteryStatus.FULL -> "BATTERY FULL"
                BatteryStatus.DISCHARGING -> "DISCHARGING"
                BatteryStatus.NOT_CHARGING -> "CONNECTED (IDLE)"
                else -> "CURRENT FLOW"
            }

            // Widget Live Preview Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_widget_preview"),
                shape = RoundedCornerShape(24.dp),
                color = ElegantSurfaceElevated,
                border = androidx.compose.foundation.BorderStroke(1.dp, ElegantCardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    if (isMonitoring) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFF1F2023))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Text(
                                    text = currentText,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCharging) IceBlueHero else TextPrimary,
                                        fontSize = 20.sp
                                    )
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = statusLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = TextSecondary,
                                        fontSize = 9.sp,
                                        letterSpacing = 0.5.sp
                                    )
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.End
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(DarkNavyPill)
                                        .padding(horizontal = 8.dp, vertical = 3.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isCharging) "⚡ ${batteryInfo.levelPercent}%" else "🔋 ${batteryInfo.levelPercent}%",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = IceBlueHero,
                                            fontSize = 12.sp
                                        )
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                val temp = if (useFahrenheit) {
                                    "${String.format(Locale.US, "%.1f", batteryInfo.temperatureFahrenheit)}°F"
                                } else {
                                    "${String.format(Locale.US, "%.1f", batteryInfo.temperatureCelsius)}°C"
                                }
                                Text(
                                    text = "${String.format(Locale.US, "%.2f", batteryInfo.voltageVolts)}V  •  $temp",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = TextSecondary,
                                        fontSize = 10.sp
                                    )
                                )
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFF1F2023))
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "⏸ Monitoring Paused",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFF9800),
                                        fontSize = 15.sp
                                    )
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Tap to open app and resume",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = Color(0xFFB0B7C3),
                                        fontSize = 11.sp
                                    )
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF2C2519))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "Resume",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color(0xFFFF9800),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = onSyncWidget,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = IceBlueHero,
                            contentColor = IceBlueHeroText
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_sync_widget")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("Broadcast Widget Update", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        item {
            Text(
                text = "SERVICE & POWER CONTROLS",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    color = TextSecondary,
                    fontSize = 11.sp
                ),
                modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 4.dp)
            )
        }

        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_service_control_card"),
                shape = RoundedCornerShape(24.dp),
                color = ElegantSurfaceElevated,
                border = androidx.compose.foundation.BorderStroke(1.dp, ElegantCardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isMonitoring) Color(0xFF332020) else Color(0xFF1E3324)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isMonitoring) Icons.Default.PowerSettingsNew else Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = if (isMonitoring) Color(0xFFFF6B6B) else Color(0xFF81C784),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = if (isMonitoring) "Stop App / Pause Monitoring" else "Resume Background Service",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Medium,
                                    color = TextPrimary
                                )
                            )
                            Text(
                                text = if (isMonitoring) "Foreground Service is active" else "Foreground Service is paused",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = if (isMonitoring) Color(0xFF81C784) else Color(0xFFFFB74D),
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }

                    Button(
                        onClick = onToggleMonitoring,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isMonitoring) Color(0xFF422222) else Color(0xFF1B3D2B),
                            contentColor = if (isMonitoring) Color(0xFFFF6B6B) else Color(0xFF81C784)
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("btn_settings_toggle_monitoring")
                    ) {
                        Text(
                            text = if (isMonitoring) "Stop" else "Start",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "APP CONFIGURATION",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    color = TextSecondary,
                    fontSize = 11.sp
                ),
                modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 4.dp)
            )
        }

        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_prefs_card"),
                shape = RoundedCornerShape(24.dp),
                color = ElegantSurfaceElevated,
                border = androidx.compose.foundation.BorderStroke(1.dp, ElegantCardBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    // Temperature unit toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(ElegantIconBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Thermostat,
                                    contentDescription = null,
                                    tint = IceBlueHero,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Fahrenheit Unit",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Medium,
                                        color = TextPrimary
                                    )
                                )
                                Text(
                                    text = if (useFahrenheit) "Displaying in °F" else "Displaying in °C",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextSecondary
                                    )
                                )
                            }
                        }

                        Switch(
                            checked = useFahrenheit,
                            onCheckedChange = onUseFahrenheitChange,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = IceBlueHeroText,
                                checkedTrackColor = IceBlueHero,
                                uncheckedThumbColor = TextSecondary,
                                uncheckedTrackColor = ElegantIconBg
                            ),
                            modifier = Modifier.testTag("switch_temperature_unit")
                        )
                    }

                    HorizontalDivider(
                        color = ElegantCardBorder.copy(alpha = 0.5f),
                        modifier = Modifier.padding(vertical = 14.dp)
                    )

                    // Polling Frequency
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(ElegantIconBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AvTimer,
                                    contentDescription = null,
                                    tint = IceBlueHero,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Telemetry Sampling Rate",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Medium,
                                        color = TextPrimary
                                    )
                                )
                                Text(
                                    text = "High frequency for real-time ammeter precision",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextSecondary
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(500L to "0.5s", 1000L to "1.0s", 2000L to "2.0s").forEach { (interval, label) ->
                                val selected = refreshIntervalMs == interval
                                FilterChip(
                                    selected = selected,
                                    onClick = { onRefreshIntervalChange(interval) },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ElegantIconBg,
                                        selectedLabelColor = IceBlueHero,
                                        containerColor = Color.Transparent,
                                        labelColor = TextSecondary
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        borderColor = ElegantCardBorder,
                                        selectedBorderColor = IceBlueHero,
                                        enabled = true,
                                        selected = selected
                                    ),
                                    modifier = Modifier.testTag("filter_rate_${label}")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
