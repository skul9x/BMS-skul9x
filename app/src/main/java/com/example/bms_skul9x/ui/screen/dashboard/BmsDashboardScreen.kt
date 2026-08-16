package com.example.bms_skul9x.ui.screen.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.bms_skul9x.data.ble.model.BleConnectionState
import com.example.bms_skul9x.data.ble.model.ReconnectStatus
import com.example.bms_skul9x.ui.components.AlarmBanner
import com.example.bms_skul9x.ui.components.MetricCard
import com.example.bms_skul9x.ui.components.SocGauge
import com.example.bms_skul9x.ui.theme.AmberWarning
import com.example.bms_skul9x.ui.theme.CardBorder
import com.example.bms_skul9x.ui.theme.CardSurface
import com.example.bms_skul9x.ui.theme.CardSurfaceElevated
import com.example.bms_skul9x.ui.theme.CoralRed
import com.example.bms_skul9x.ui.theme.CyanAccent
import com.example.bms_skul9x.ui.theme.DarkSlateBg
import com.example.bms_skul9x.ui.theme.EmeraldGreen
import com.example.bms_skul9x.ui.theme.TextPrimary
import com.example.bms_skul9x.ui.theme.TextSecondary
import com.example.bms_skul9x.ui.viewmodel.BmsUiIntent
import com.example.bms_skul9x.ui.viewmodel.BmsUiState
import java.util.Locale

/**
 * Modern Material 3 Realtime BMS Telemetry Dashboard Screen.
 *
 * @param uiState Immutable state from [BmsViewModel].
 * @param onIntent User action intent dispatcher.
 * @param onNavigateBack Callback to return to Scanner screen.
 * @param modifier Layout modifier.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BmsDashboardScreen(
    uiState: BmsUiState,
    onIntent: (BmsUiIntent) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDisconnectDialog by remember { mutableStateOf(false) }
    val telemetry = uiState.telemetry

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .systemBarsPadding(),
        containerColor = DarkSlateBg,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = uiState.deviceDisplayName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                            ),
                            color = TextPrimary,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        // Connection Status Pill
                        ConnectionStatusBadge(
                            connectionState = uiState.connectionState,
                            reconnectStatus = uiState.reconnectStatus
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Scanner",
                            tint = TextPrimary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { onIntent(BmsUiIntent.RefreshTelemetry) }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh Telemetry",
                            tint = CyanAccent
                        )
                    }

                    IconButton(onClick = { showDisconnectDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.PowerSettingsNew,
                            contentDescription = "Disconnect",
                            tint = if (uiState.isConnected) CoralRed else TextSecondary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkSlateBg
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. User Message / Notification Toast Banner
            if (uiState.userMessage != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(),
                    shape = RoundedCornerShape(12.dp),
                    color = if (uiState.isError) CoralRed.copy(alpha = 0.15f) else CardSurfaceElevated,
                    border = BorderStroke(1.dp, if (uiState.isError) CoralRed else CardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = uiState.userMessage,
                            style = MaterialTheme.typography.bodySmall.copy(
                                platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                            ),
                            color = if (uiState.isError) CoralRed else TextPrimary,
                            modifier = Modifier.weight(1f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        TextButton(
                            onClick = { onIntent(BmsUiIntent.ClearUserMessage) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("OK", color = CyanAccent, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            // 2. Active Protection Alarms Banner
            if (telemetry?.alarms != null) {
                AlarmBanner(alarms = telemetry.alarms)
            }

            // 3. Hero State of Charge & Power Section Card
            HeroSocSection(
                soc = telemetry?.stateOfCharge ?: 0,
                totalVoltage = telemetry?.totalVoltage ?: 0f,
                current = telemetry?.current ?: 0f,
                power = telemetry?.power ?: 0f,
                modifier = Modifier.fillMaxWidth()
            )

            // 4. Individual Cell Voltages Adaptive Grid
            if (telemetry?.cells != null && telemetry.cells.isNotEmpty()) {
                CellVoltagesGrid(
                    cells = telemetry.cells,
                    deltaMv = uiState.deltaCellVoltageMv,
                    avgVoltage = uiState.averageCellVoltage,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 5. Temperature, Capacity, and Hardware MOS Controls
            BmsStatusSection(
                telemetry = telemetry,
                onIntent = onIntent,
                isConnected = uiState.isConnected,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    // Disconnect Confirmation Dialog
    if (showDisconnectDialog) {
        AlertDialog(
            onDismissRequest = { showDisconnectDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Disconnect Alert",
                    tint = CoralRed,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = "Disconnect from BMS?",
                    style = MaterialTheme.typography.titleLarge.copy(
                        platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                    ),
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = "This will close the active Bluetooth Low Energy connection and stop realtime telemetry streaming.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                    ),
                    color = TextSecondary
                )
            },
            confirmButton = {
                OutlinedButton(
                    onClick = {
                        showDisconnectDialog = false
                        onIntent(BmsUiIntent.Disconnect)
                        onNavigateBack()
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralRed),
                    border = BorderStroke(1.dp, CoralRed)
                ) {
                    Text("Disconnect")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDisconnectDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = CardSurfaceElevated,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

/**
 * Hero Card combining the animated SoC radial meter with key metrics (Voltage, Current, Power).
 */
@Composable
fun HeroSocSection(
    soc: Int,
    totalVoltage: Float,
    current: Float,
    power: Float,
    modifier: Modifier = Modifier
) {
    val currentColor = when {
        current > 0.05f -> EmeraldGreen
        current < -0.05f -> AmberWarning
        else -> TextPrimary
    }

    Surface(
        modifier = modifier.wrapContentHeight(),
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Centered Radial Gauge
            SocGauge(
                soc = soc,
                current = current,
                size = 180.dp,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 3-Column Key Metric Row: Total Voltage | Current | Power
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricCard(
                    label = "Total Voltage",
                    value = String.format(Locale.US, "%.2f V", totalVoltage),
                    valueColor = CyanAccent,
                    modifier = Modifier.weight(1f)
                )

                MetricCard(
                    label = "Current",
                    value = String.format(Locale.US, "%+.2f A", current),
                    valueColor = currentColor,
                    modifier = Modifier.weight(1f)
                )

                MetricCard(
                    label = "Power",
                    value = String.format(Locale.US, "%.1f W", power),
                    valueColor = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/**
 * Top bar connection status pill badge.
 */
@Composable
fun ConnectionStatusBadge(
    connectionState: BleConnectionState,
    reconnectStatus: ReconnectStatus,
    modifier: Modifier = Modifier
) {
    val (statusText, statusColor) = when {
        reconnectStatus is ReconnectStatus.Reconnecting -> {
            "Reconnecting ${reconnectStatus.attempt}/${reconnectStatus.maxAttempts}" to AmberWarning
        }
        connectionState is BleConnectionState.Ready -> {
            "🟢 Connected" to EmeraldGreen
        }
        connectionState is BleConnectionState.Connected -> {
            "🟡 Linked (Discovering)" to AmberWarning
        }
        connectionState is BleConnectionState.Connecting ||
                connectionState is BleConnectionState.DiscoveringServices ||
                connectionState is BleConnectionState.ConfiguringNotifications -> {
            "🟡 Connecting..." to AmberWarning
        }
        connectionState is BleConnectionState.Error -> {
            "🔴 Error" to CoralRed
        }
        else -> {
            "⚪ Disconnected" to TextSecondary
        }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(statusColor)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = statusText,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
            ),
            color = statusColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}
