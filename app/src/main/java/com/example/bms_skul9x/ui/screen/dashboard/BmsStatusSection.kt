package com.example.bms_skul9x.ui.screen.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Loop
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.bms_skul9x.data.protocol.model.JkBmsTelemetry
import com.example.bms_skul9x.ui.components.MetricCard
import com.example.bms_skul9x.ui.components.SwitchControlTile
import com.example.bms_skul9x.ui.theme.AmberWarning
import com.example.bms_skul9x.ui.theme.CyanAccent
import com.example.bms_skul9x.ui.theme.EmeraldGreen
import com.example.bms_skul9x.ui.theme.TextPrimary
import com.example.bms_skul9x.ui.viewmodel.BmsUiIntent
import java.util.Locale

/**
 * Status section presenting temperature telemetry, capacity, cycle stats,
 * and hardware MOS/Balancer control switches.
 *
 * @param telemetry Telemetry data model.
 * @param onIntent User action dispatcher.
 * @param isConnected Connection active state.
 * @param modifier Layout modifier.
 */
@Composable
fun BmsStatusSection(
    telemetry: JkBmsTelemetry?,
    onIntent: (BmsUiIntent) -> Unit,
    isConnected: Boolean,
    modifier: Modifier = Modifier
) {
    val temps = telemetry?.temperatures
    val switches = telemetry?.switchState

    val mosTemp = temps?.mosTemp ?: 0f
    val t1 = temps?.batteryTemp1 ?: 0f
    val t2 = temps?.batteryTemp2 ?: 0f

    val remainingCap = telemetry?.remainingCapacity ?: 0f
    val totalCap = telemetry?.totalCapacity ?: 0f
    val cycles = telemetry?.cycleCount ?: 0L
    val soh = telemetry?.stateOfHealth ?: 100
    val balCurrent = telemetry?.balancingCurrent ?: 0f
    val uptimeSec = telemetry?.upTimeSeconds ?: 0L

    val formattedUptime = formatUptime(uptimeSec)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
    ) {
        // 1. Temperature & Capacity Section Header
        Text(
            text = "Temperature & Capacity",
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
            ),
            color = TextPrimary,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        // Row 1: 4 Equal Weight Metrics
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricCard(
                label = "MOS Temp",
                value = String.format(Locale.US, "%.0f°C", mosTemp),
                valueColor = if (mosTemp > 60f) AmberWarning else TextPrimary,
                icon = Icons.Default.Thermostat,
                modifier = Modifier.weight(1f)
            )

            MetricCard(
                label = "Probe T1",
                value = String.format(Locale.US, "%.0f°C", t1),
                valueColor = if (t1 > 50f) AmberWarning else TextPrimary,
                modifier = Modifier.weight(1f)
            )

            MetricCard(
                label = "Probe T2",
                value = String.format(Locale.US, "%.0f°C", t2),
                valueColor = if (t2 > 50f) AmberWarning else TextPrimary,
                modifier = Modifier.weight(1f)
            )

            MetricCard(
                label = "Capacity",
                value = String.format(Locale.US, "%.0fAh", remainingCap),
                subLabel = String.format(Locale.US, "/%.0fAh", totalCap),
                valueColor = CyanAccent,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Row 2: Secondary Stats (Cycles, SOH, Bal Current, Uptime)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricCard(
                label = "Cycles",
                value = "$cycles",
                icon = Icons.Default.Loop,
                modifier = Modifier.weight(1f)
            )

            MetricCard(
                label = "Health",
                value = "$soh%",
                valueColor = if (soh > 80) EmeraldGreen else AmberWarning,
                modifier = Modifier.weight(1f)
            )

            MetricCard(
                label = "Bal Curr",
                value = String.format(Locale.US, "%.2fA", balCurrent),
                valueColor = if (balCurrent > 0.05f) CyanAccent else TextPrimary,
                icon = Icons.Default.ElectricBolt,
                modifier = Modifier.weight(1f)
            )

            MetricCard(
                label = "Uptime",
                value = formattedUptime,
                icon = Icons.Default.Timer,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2. Hardware Control Switches Section Header
        Text(
            text = "Control Switches",
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
            ),
            color = TextPrimary,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SwitchControlTile(
                title = "Charge MOS",
                isEnabled = switches?.chargeMos ?: false,
                onToggleRequested = { onIntent(BmsUiIntent.ToggleChargeMos(it)) },
                description = "Controls battery charging path",
                enabled = isConnected
            )

            SwitchControlTile(
                title = "Discharge MOS",
                isEnabled = switches?.dischargeMos ?: false,
                onToggleRequested = { onIntent(BmsUiIntent.ToggleDischargeMos(it)) },
                description = "Controls battery discharging load path",
                enabled = isConnected
            )

            SwitchControlTile(
                title = "Active Balancer",
                isEnabled = switches?.balancer ?: false,
                onToggleRequested = { onIntent(BmsUiIntent.ToggleBalance(it)) },
                description = "Controls active inter-cell energy transfer",
                enabled = isConnected
            )
        }
    }
}

private fun formatUptime(seconds: Long): String {
    if (seconds <= 0L) return "0s"
    val days = seconds / 86400
    val hours = (seconds % 86400) / 3600
    val mins = (seconds % 3600) / 60
    return when {
        days > 0 -> "${days}d ${hours}h"
        hours > 0 -> "${hours}h ${mins}m"
        else -> "${mins}m"
    }
}
