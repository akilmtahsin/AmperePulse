package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DarkNavyPill
import com.example.ui.theme.ElegantCardBorder
import com.example.ui.theme.ElegantIconBg
import com.example.ui.theme.FlowCharging
import com.example.ui.theme.FlowDischarging
import com.example.ui.theme.IceBlueHero

/**
 * Animated circular battery gauge with pulsing flow aura.
 */
@Composable
fun BatteryCanvasGauge(
    levelPercent: Int,
    isCharging: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 160.dp,
    strokeWidth: Dp = 12.dp,
    content: @Composable () -> Unit = {}
) {
    val infiniteTransition = rememberInfiniteTransition(label = "PulseTransition")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseAlpha"
    )

    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Rotation"
    )

    val activeColor = if (isCharging) IceBlueHero else FlowDischarging
    val trackColor = ElegantCardBorder.copy(alpha = 0.4f)

    Box(
        modifier = modifier
            .size(size)
            .testTag("battery_gauge_container"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val diameter = this.size.width - strokePx
            val arcSize = Size(diameter, diameter)
            val topLeft = Offset(strokePx / 2f, strokePx / 2f)

            // Draw Background Track
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Calculate progress sweep angle (0 to 360)
            val sweepAngle = (levelPercent.coerceIn(0, 100) / 100f) * 360f

            // Draw Progress Arc with Gradient
            val gradientBrush = Brush.sweepGradient(
                colors = listOf(
                    activeColor.copy(alpha = 0.7f),
                    activeColor,
                    activeColor.copy(alpha = 0.9f)
                ),
                center = Offset(this.size.width / 2f, this.size.height / 2f)
            )

            drawArc(
                brush = gradientBrush,
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Outer charging glowing ring
            if (isCharging) {
                val glowStroke = strokePx * 0.4f
                val glowDiameter = this.size.width - (strokePx * 0.4f)
                drawArc(
                    color = activeColor.copy(alpha = pulseAlpha * 0.5f),
                    startAngle = rotationAngle,
                    sweepAngle = 120f,
                    useCenter = false,
                    topLeft = Offset(glowStroke / 2f, glowStroke / 2f),
                    size = Size(glowDiameter, glowDiameter),
                    style = Stroke(width = glowStroke, cap = StrokeCap.Round)
                )
            }
        }

        // Inner Composable content (e.g. Percentage & Icon)
        content()
    }
}
