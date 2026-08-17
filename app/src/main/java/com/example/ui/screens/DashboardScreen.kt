package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ElectricMeter
import androidx.compose.material.icons.filled.PauseCircleFilled
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.ui.components.MetricCard
import com.example.ui.theme.DarkNavyPill
import com.example.ui.theme.ElegantCardBorder
import com.example.ui.theme.ElegantIconBg
import com.example.ui.theme.ElegantSurfaceElevated
import com.example.ui.theme.IceBlueHero
import com.example.ui.theme.IceBlueHeroText
import com.example.ui.theme.TempWarm
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoltageIce
import java.util.Locale

@Composable
fun DashboardScreen(
    batteryInfo: BatteryInfo,
    isMonitoring: Boolean,
    useFahrenheit: Boolean,
    onToggleMonitoring: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val isCharging = batteryInfo.status == BatteryStatus.CHARGING
    val currentSign = if (batteryInfo.currentAmperes > 0f) "+" else ""
    val currentFormatted = String.format(Locale.US, "%s%.2f", currentSign, batteryInfo.currentAmperes)
    val voltageFormatted = String.format(Locale.US, "%.2f", batteryInfo.voltageVolts)
    val powerFormatted = String.format(Locale.US, "%.2f", batteryInfo.powerWatts)

    val animatedProgress by animateFloatAsState(
        targetValue = (batteryInfo.levelPercent / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "hero_charging_progress"
    )

    val tempValue = if (useFahrenheit) {
        String.format(Locale.US, "%.1f", batteryInfo.temperatureFahrenheit)
    } else {
        String.format(Locale.US, "%.1f", batteryInfo.temperatureCelsius)
    }
    val tempUnit = if (useFahrenheit) "°F" else "°C"

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Paused Monitoring Notice Card
        AnimatedVisibility(
            visible = !isMonitoring,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_monitoring_paused_notice"),
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF261D12),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFF9800).copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PauseCircleFilled,
                            contentDescription = null,
                            tint = Color(0xFFFF9800),
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                text = "Monitoring is Paused",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFFB74D)
                                )
                            )
                            Text(
                                text = "Foreground Service stopped to save battery.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color(0xFFB0B7C3),
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }

                    Button(
                        onClick = onToggleMonitoring,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFF9800),
                            contentColor = Color.Black
                        ),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("btn_resume_monitoring")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Resume", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        // TOP HERO CARD: Elegant Dark Ice Blue Hero Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("hero_current_card"),
            shape = RoundedCornerShape(32.dp),
            color = IceBlueHero,
            tonalElevation = 0.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top row: Flow label + Charging/Discharging status pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "CURRENT FLOW",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp,
                                fontSize = 12.sp,
                                color = IceBlueHeroText.copy(alpha = 0.75f)
                            )
                        )
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Text(
                                text = currentFormatted,
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontWeight = FontWeight.Light,
                                    fontSize = 48.sp,
                                    color = IceBlueHeroText
                                )
                            )
                            Text(
                                text = "A",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 24.sp,
                                    color = IceBlueHeroText.copy(alpha = 0.9f)
                                ),
                                modifier = Modifier.padding(start = 2.dp, bottom = 6.dp)
                            )
                        }
                    }

                    // Status Pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(DarkNavyPill)
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = when (batteryInfo.status) {
                                BatteryStatus.CHARGING -> "CHARGING"
                                BatteryStatus.FULL -> "FULL"
                                BatteryStatus.DISCHARGING -> "DISCHARGING"
                                else -> "IDLE"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                fontSize = 11.sp,
                                color = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Full-width Charging & Battery Level Track
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Color(0xFFB0B9C6))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(5.dp))
                            .background(Color(0xFF004D7D))
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Bottom row: Battery Level details & raw metric info
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isCharging) "⚡ ${batteryInfo.levelPercent}% • ${batteryInfo.speedCategory.label}" else "🔋 ${batteryInfo.levelPercent}% • ${batteryInfo.speedCategory.label}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = IceBlueHeroText,
                            fontSize = 13.sp
                        )
                    )

                    Text(
                        text = "${batteryInfo.rawCurrentMicroAmps / 1000} mA raw",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            color = IceBlueHeroText.copy(alpha = 0.65f),
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }
        }

        // Section: Live Metrics Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricCard(
                title = "Voltage",
                value = voltageFormatted,
                unit = "V",
                subtitle = "Nominal 3.8-4.2V",
                icon = Icons.Default.Bolt,
                accentColor = VoltageIce,
                modifier = Modifier.weight(1f),
                tag = "card_voltage"
            )
            MetricCard(
                title = "Temperature",
                value = tempValue,
                unit = tempUnit,
                subtitle = if (batteryInfo.temperatureCelsius > 40f) "Elevated" else "Normal State",
                icon = Icons.Default.Thermostat,
                accentColor = TempWarm,
                modifier = Modifier.weight(1f),
                tag = "card_temperature"
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricCard(
                title = "Power Rate",
                value = powerFormatted,
                unit = "W",
                subtitle = if (isCharging) "Input delivery" else "Consumption",
                icon = Icons.Default.ElectricMeter,
                accentColor = VoltageIce,
                modifier = Modifier.weight(1f),
                tag = "card_power"
            )
            MetricCard(
                title = "Source",
                value = batteryInfo.plugType.displayName.substringBefore(" "),
                unit = "",
                subtitle = if (isCharging) "Connected" else "On Battery",
                icon = Icons.Default.Power,
                accentColor = VoltageIce,
                modifier = Modifier.weight(1f),
                tag = "card_plug_type"
            )
        }

        // Section: Live Glance Widget Card Preview
        Text(
            text = "HOMESCREEN WIDGET STATUS",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                color = TextSecondary,
                fontSize = 11.sp
            ),
            modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 4.dp)
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("dashboard_widget_preview"),
            shape = RoundedCornerShape(24.dp),
            color = ElegantSurfaceElevated,
            border = androidx.compose.foundation.BorderStroke(
                width = 1.dp,
                color = ElegantCardBorder
            )
        ) {
            if (isMonitoring) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(ElegantIconBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${batteryInfo.levelPercent}%",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = IceBlueHero
                                )
                            )
                            Box(
                                modifier = Modifier
                                    .width(24.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(IceBlueHero.copy(alpha = 0.3f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(batteryInfo.levelPercent / 100f)
                                        .fillMaxHeight()
                                        .background(IceBlueHero)
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isCharging) "Rapid Charging" else "Discharging",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Medium,
                                    color = TextPrimary
                                )
                            )
                            Text(
                                text = "$currentSign${String.format(Locale.US, "%.2fA", batteryInfo.currentAmperes)}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = IceBlueHero
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "${voltageFormatted}V",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            )
                            Text(
                                text = "$tempValue$tempUnit",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            )
                            Text(
                                text = "${powerFormatted}W",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "⏸ Monitoring Paused",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFF9800)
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
                            text = "Paused",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFFFF9800),
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }

        // Action Buttons Row: Stop / Resume Monitoring Control Button
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("card_service_power_control"),
            shape = RoundedCornerShape(20.dp),
            color = ElegantSurfaceElevated,
            border = androidx.compose.foundation.BorderStroke(1.dp, ElegantCardBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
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
                            text = if (isMonitoring) "Save device battery by stopping service" else "Start foreground telemetry service",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextSecondary,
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
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("btn_dashboard_toggle_monitoring")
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
}
