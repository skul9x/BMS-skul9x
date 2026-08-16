package com.example.bms_skul9x.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.bms_skul9x.ui.theme.AmberWarning
import com.example.bms_skul9x.ui.theme.CoralRed
import com.example.bms_skul9x.ui.theme.EmeraldGreen
import com.example.bms_skul9x.ui.theme.TextPrimary
import com.example.bms_skul9x.ui.theme.TextSecondary
import com.example.bms_skul9x.ui.theme.TrackBackground

/**
 * High-tech radial State of Charge (SoC) gauge with animated sweep progress,
 * dynamic gradient threshold coloring, and zero-font-clipping centered telemetry.
 *
 * @param soc State of charge percentage (0..100).
 * @param current Battery current in Amps (positive = charging, negative = discharging).
 * @param modifier Layout modifier.
 * @param size Outer gauge dimension.
 */
@Composable
fun SocGauge(
    soc: Int,
    current: Float,
    modifier: Modifier = Modifier,
    size: Dp = 190.dp
) {
    val clampedSoc = soc.coerceIn(0, 100)
    val animatedProgress by animateFloatAsState(
        targetValue = clampedSoc / 100f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "socProgress"
    )

    // Dynamic color coding: Red (<20%), Amber (20-40%), Emerald Green (>40%)
    val targetColor = when {
        clampedSoc < 20 -> CoralRed
        clampedSoc <= 40 -> AmberWarning
        else -> EmeraldGreen
    }

    val animatedColor by animateColorAsState(
        targetValue = targetColor,
        animationSpec = tween(durationMillis = 400),
        label = "gaugeColor"
    )

    val currentStatusText = when {
        current > 0.05f -> "⚡ Charging"
        current < -0.05f -> "🔋 Discharging"
        else -> "⚡ Standby"
    }

    val currentStatusColor = when {
        current > 0.05f -> EmeraldGreen
        current < -0.05f -> AmberWarning
        else -> TextSecondary
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 14.dp.toPx()
            val diameter = size.toPx() - strokeWidth
            val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
            val arcSize = Size(diameter, diameter)

            val startAngle = 140f
            val totalSweepAngle = 260f

            // 1. Background Arc Track
            drawArc(
                color = TrackBackground,
                startAngle = startAngle,
                sweepAngle = totalSweepAngle,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // 2. Active Progress Arc
            if (animatedProgress > 0f) {
                val activeSweep = totalSweepAngle * animatedProgress
                drawArc(
                    color = animatedColor,
                    startAngle = startAngle,
                    sweepAngle = activeSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }

        // Center Content
        Column(
            modifier = Modifier.wrapContentHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$clampedSoc%",
                style = MaterialTheme.typography.displayMedium.copy(
                    platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                ),
                color = TextPrimary,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )

            Text(
                text = "State of Charge",
                style = MaterialTheme.typography.bodySmall.copy(
                    platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                ),
                color = TextSecondary,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = currentStatusText,
                style = MaterialTheme.typography.labelSmall.copy(
                    platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                ),
                color = currentStatusColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}
