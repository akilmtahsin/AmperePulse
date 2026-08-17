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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.SparklineChart
import com.example.ui.theme.DarkNavyPill
import com.example.ui.theme.ElegantCardBorder
import com.example.ui.theme.ElegantIconBg
import com.example.ui.theme.ElegantSurfaceElevated
import com.example.ui.theme.IceBlueHero
import com.example.ui.theme.IceBlueHeroText
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.BatteryEventLog
import com.example.viewmodel.BatteryGraphPoint
import com.example.viewmodel.BatterySessionStats
import java.util.Locale

@Composable
fun FlowHistoryScreen(
    points: List<BatteryGraphPoint>,
    stats: BatterySessionStats,
    eventLogs: List<BatteryEventLog>,
    onResetStats: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showVoltageChart by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Chart header toggles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TELEMETRY CURVE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !showVoltageChart,
                        onClick = { showVoltageChart = false },
                        label = { Text("Amperes") },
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
                            selected = !showVoltageChart
                        ),
                        modifier = Modifier.testTag("filter_amperes")
                    )
                    FilterChip(
                        selected = showVoltageChart,
                        onClick = { showVoltageChart = true },
                        label = { Text("Voltage") },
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
                            selected = showVoltageChart
                        ),
                        modifier = Modifier.testTag("filter_voltage")
                    )
                }
            }
        }

        item {
            // Real-time Chart
            SparklineChart(
                points = points,
                showVoltage = showVoltageChart,
                height = 200
            )
        }

        item {
            // Session Statistics Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("session_stats_card"),
                shape = RoundedCornerShape(24.dp),
                color = ElegantSurfaceElevated,
                border = androidx.compose.foundation.BorderStroke(
                    width = 1.dp,
                    color = ElegantCardBorder
                )
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SESSION SUMMARY",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp,
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        )
                        OutlinedButton(
                            onClick = onResetStats,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, ElegantCardBorder),
                            modifier = Modifier.testTag("btn_reset_stats")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Reset Stats",
                                tint = IceBlueHero,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(
                                text = "Reset",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = IceBlueHero,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "Peak Inflow", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Text(
                                text = String.format(Locale.US, "+%.2f A", stats.maxCurrentAmperes),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary
                                )
                            )
                        }
                        Column {
                            Text(text = "Peak Drain", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Text(
                                text = String.format(Locale.US, "%.2f A", stats.minCurrentAmperes),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary
                                )
                            )
                        }
                        Column {
                            Text(text = "Avg Flow", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            val sign = if (stats.avgCurrentAmperes > 0f) "+" else ""
                            Text(
                                text = String.format(Locale.US, "%s%.2f A", sign, stats.avgCurrentAmperes),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Peak Voltage: ${String.format(Locale.US, "%.2f V", stats.maxVoltageVolts)}",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 12.sp)
                        )
                        Text(
                            text = "Samples: ${stats.sampleCount}",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 12.sp)
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "LOGGED SYSTEM EVENTS",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    color = TextSecondary,
                    fontSize = 11.sp
                ),
                modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 6.dp)
            )
        }

        if (eventLogs.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = ElegantSurfaceElevated,
                    border = androidx.compose.foundation.BorderStroke(1.dp, ElegantCardBorder)
                ) {
                    Text(
                        text = "No charging status transitions recorded yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(eventLogs, key = { it.id }) { log ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("event_log_item_${log.id}"),
                    shape = RoundedCornerShape(16.dp),
                    color = ElegantSurfaceElevated,
                    border = androidx.compose.foundation.BorderStroke(1.dp, ElegantCardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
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
                                imageVector = Icons.Default.Bolt,
                                contentDescription = null,
                                tint = IceBlueHero,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = log.eventTitle,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Medium,
                                    color = TextPrimary
                                )
                            )
                            Text(
                                text = log.description,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )
                            )
                        }

                        Text(
                            text = log.timeFormatted,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }
        }
    }
}
