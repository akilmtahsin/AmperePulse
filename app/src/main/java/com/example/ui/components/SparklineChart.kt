package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ElegantCardBorder
import com.example.ui.theme.ElegantSurfaceElevated
import com.example.ui.theme.IceBlueHero
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoltageIce
import com.example.viewmodel.BatteryGraphPoint
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

/**
 * Real-time dynamic chart plotting Amperes (Current) and Volts over time in Elegant Dark styling.
 */
@Composable
fun SparklineChart(
    points: List<BatteryGraphPoint>,
    modifier: Modifier = Modifier,
    height: Int = 180,
    showVoltage: Boolean = false
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(ElegantSurfaceElevated)
            .border(1.dp, ElegantCardBorder, RoundedCornerShape(24.dp))
            .padding(16.dp)
            .testTag("sparkline_chart_container")
    ) {
        if (points.isEmpty()) {
            Text(
                text = "Collecting real-time telemetry...",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                modifier = Modifier.align(Alignment.Center)
            )
            return@Box
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val chartHeight = size.height

            val currentValues = points.map { if (showVoltage) it.voltageVolts else it.currentAmperes }

            val minVal = if (showVoltage) {
                (currentValues.minOrNull() ?: 3.5f) - 0.2f
            } else {
                min(currentValues.minOrNull() ?: -1.0f, -0.5f)
            }

            val maxVal = if (showVoltage) {
                (currentValues.maxOrNull() ?: 4.4f) + 0.2f
            } else {
                max(currentValues.maxOrNull() ?: 1.0f, 0.5f)
            }

            val valRange = if (maxVal - minVal == 0f) 1f else maxVal - minVal

            // Zero line
            if (!showVoltage && minVal < 0f && maxVal > 0f) {
                val zeroY = chartHeight - (((0f - minVal) / valRange) * chartHeight)
                drawLine(
                    color = ElegantCardBorder,
                    start = Offset(0f, zeroY),
                    end = Offset(width, zeroY),
                    strokeWidth = 1.5f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                )
            }

            val stepX = if (points.size > 1) width / (points.size - 1) else width
            val strokePath = Path()
            val fillPath = Path()

            val primaryLineColor = IceBlueHero

            points.forEachIndexed { index, pt ->
                val value = if (showVoltage) pt.voltageVolts else pt.currentAmperes
                val x = index * stepX
                val normalizedY = (value - minVal) / valRange
                val y = chartHeight - (normalizedY * chartHeight)

                if (index == 0) {
                    strokePath.moveTo(x, y)
                    fillPath.moveTo(x, chartHeight)
                    fillPath.lineTo(x, y)
                } else {
                    val prevVal = if (showVoltage) points[index - 1].voltageVolts else points[index - 1].currentAmperes
                    val prevX = (index - 1) * stepX
                    val prevNormY = (prevVal - minVal) / valRange
                    val prevY = chartHeight - (prevNormY * chartHeight)

                    val cx = (prevX + x) / 2f
                    strokePath.cubicTo(cx, prevY, cx, y, x, y)
                    fillPath.cubicTo(cx, prevY, cx, y, x, y)
                }

                if (index == points.size - 1) {
                    fillPath.lineTo(x, chartHeight)
                    fillPath.close()

                    // Glow dot at the latest point
                    drawCircle(
                        color = primaryLineColor,
                        radius = 5f,
                        center = Offset(x, y)
                    )
                    drawCircle(
                        color = primaryLineColor.copy(alpha = 0.25f),
                        radius = 10f,
                        center = Offset(x, y)
                    )
                }
            }

            // Draw Area Fill Gradient
            val fillBrush = Brush.verticalGradient(
                colors = listOf(
                    primaryLineColor.copy(alpha = 0.25f),
                    primaryLineColor.copy(alpha = 0.0f)
                ),
                startY = 0f,
                endY = chartHeight
            )
            drawPath(path = fillPath, brush = fillBrush)

            // Draw Stroke Line
            drawPath(
                path = strokePath,
                color = primaryLineColor,
                style = Stroke(width = 3f, cap = StrokeCap.Round)
            )
        }

        // Overlay value label
        val latestVal = if (showVoltage) points.last().voltageVolts else points.last().currentAmperes
        val label = if (showVoltage) {
            String.format(Locale.US, "Voltage: %.3f V", latestVal)
        } else {
            val sign = if (latestVal > 0) "+" else ""
            String.format(Locale.US, "Current: %s%.2f A", sign, latestVal)
        }

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            ),
            color = TextPrimary,
            modifier = Modifier.align(Alignment.TopStart)
        )
    }
}
