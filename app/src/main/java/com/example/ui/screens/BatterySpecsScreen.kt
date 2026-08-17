package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BatteryInfo
import com.example.ui.theme.DarkNavyPill
import com.example.ui.theme.ElegantCardBorder
import com.example.ui.theme.ElegantIconBg
import com.example.ui.theme.ElegantSurfaceElevated
import com.example.ui.theme.IceBlueHero
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

@Composable
fun BatterySpecsScreen(
    batteryInfo: BatteryInfo,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Health & Condition Hero Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("specs_health_card"),
                shape = RoundedCornerShape(28.dp),
                color = ElegantSurfaceElevated,
                border = androidx.compose.foundation.BorderStroke(1.dp, ElegantCardBorder)
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(DarkNavyPill),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Battery Health",
                            tint = IceBlueHero,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "BATTERY HEALTH",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp,
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        )
                        Text(
                            text = batteryInfo.health.displayName,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                        )
                        Text(
                            text = "Chemistry: ${batteryInfo.technology}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextSecondary
                            )
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "HARDWARE & SYSTEM SPECIFICATIONS",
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
                    .testTag("specs_details_card"),
                shape = RoundedCornerShape(24.dp),
                color = ElegantSurfaceElevated,
                border = androidx.compose.foundation.BorderStroke(1.dp, ElegantCardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SpecRow(
                        title = "Power Source",
                        value = batteryInfo.plugType.displayName,
                        icon = Icons.Default.BatteryChargingFull
                    )
                    HorizontalDivider(color = ElegantCardBorder.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 12.dp))
                    SpecRow(
                        title = "Speed Protocol",
                        value = batteryInfo.speedCategory.label,
                        icon = Icons.Default.Speed
                    )
                    HorizontalDivider(color = ElegantCardBorder.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 12.dp))
                    SpecRow(
                        title = "Current Draw (Microamps)",
                        value = "${batteryInfo.rawCurrentMicroAmps} µA",
                        icon = Icons.Default.Memory
                    )
                    HorizontalDivider(color = ElegantCardBorder.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 12.dp))
                    SpecRow(
                        title = "Nominal Voltage",
                        value = "${String.format(Locale.US, "%.3f", batteryInfo.voltageVolts)} V",
                        icon = Icons.Default.Info
                    )
                    HorizontalDivider(color = ElegantCardBorder.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 12.dp))
                    SpecRow(
                        title = "Operating Temperature",
                        value = "${String.format(Locale.US, "%.1f", batteryInfo.temperatureCelsius)} °C / ${String.format(Locale.US, "%.1f", batteryInfo.temperatureFahrenheit)} °F",
                        icon = Icons.Default.BatteryAlert
                    )
                }
            }
        }
    }
}

@Composable
private fun SpecRow(
    title: String,
    value: String,
    icon: ImageVector
) {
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
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(ElegantIconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = IceBlueHero,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Normal,
                    color = TextSecondary
                )
            )
        }

        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )
        )
    }
}
