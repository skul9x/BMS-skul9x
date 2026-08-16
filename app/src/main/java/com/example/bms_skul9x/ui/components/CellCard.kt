package com.example.bms_skul9x.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bms_skul9x.data.protocol.model.CellVoltage
import com.example.bms_skul9x.ui.theme.AmberWarning
import com.example.bms_skul9x.ui.theme.CardBorder
import com.example.bms_skul9x.ui.theme.CardSurface
import com.example.bms_skul9x.ui.theme.CardSurfaceElevated
import com.example.bms_skul9x.ui.theme.CyanAccent
import com.example.bms_skul9x.ui.theme.EmeraldGreen
import com.example.bms_skul9x.ui.theme.TextPrimary
import com.example.bms_skul9x.ui.theme.TextSecondary
import com.example.bms_skul9x.ui.theme.TrackBackground
import java.util.Locale

/**
 * Individual battery cell visualization card with active balancing animation,
 * Vmax/Vmin status badges, proportional voltage bar, and zero text clipping.
 *
 * @param cell The cell voltage data model.
 * @param modifier Layout modifier.
 * @param minPackVoltage Optional min voltage across pack for scaling progress bar.
 * @param maxPackVoltage Optional max voltage across pack for scaling progress bar.
 */
@Composable
fun CellCard(
    cell: CellVoltage,
    modifier: Modifier = Modifier,
    minPackVoltage: Float = 2.500f,
    maxPackVoltage: Float = 3.650f
) {
    val infiniteTransition = rememberInfiniteTransition(label = "balancingPulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    // Border and Highlight Color logic
    val (borderColor, badgeText, badgeColor) = when {
        cell.isBalancing -> Triple(
            CyanAccent.copy(alpha = pulseAlpha),
            "⚖️ Bal",
            CyanAccent
        )
        cell.isMaxCell -> Triple(
            EmeraldGreen,
            "Max",
            EmeraldGreen
        )
        cell.isMinCell -> Triple(
            AmberWarning,
            "Min",
            AmberWarning
        )
        else -> Triple(
            CardBorder,
            null,
            TextSecondary
        )
    }

    // Proportional progress bar (voltage in range 2.50V - 3.65V, or dynamic range)
    val effectiveMin = if (maxPackVoltage > minPackVoltage) minPackVoltage - 0.05f else 2.5f
    val effectiveMax = if (maxPackVoltage > minPackVoltage) maxPackVoltage + 0.05f else 3.65f
    val progressFraction = ((cell.voltage - effectiveMin) / (effectiveMax - effectiveMin))
        .coerceIn(0.05f, 1.0f)

    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction,
        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label = "cellProgress"
    )

    val barColor = when {
        cell.isMaxCell -> EmeraldGreen
        cell.isMinCell -> AmberWarning
        cell.isBalancing -> CyanAccent
        else -> CyanAccent.copy(alpha = 0.8f)
    }

    val cellLabel = "C${String.format(Locale.US, "%02d", cell.cellIndex)}"
    val formattedVoltage = String.format(Locale.US, "%.3f V", cell.voltage)

    Surface(
        modifier = modifier.wrapContentHeight(),
        shape = RoundedCornerShape(12.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 7.dp)
        ) {
            // Header: Cell Index (e.g. C01) + Optional Badge (Max / Min / ⚖️)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = cellLabel,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                    ),
                    color = TextSecondary,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )

                if (badgeText != null) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                        ),
                        color = badgeColor,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(3.dp))

            // Primary Readout: Cell Voltage
            Text(
                text = formattedVoltage,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                ),
                color = when {
                    cell.isMaxCell -> EmeraldGreen
                    cell.isMinCell -> AmberWarning
                    else -> TextPrimary
                },
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Start
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Proportional Linear Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(TrackBackground)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(2.dp))
                        .background(barColor)
                )
            }
        }
    }
}
