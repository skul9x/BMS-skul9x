package com.example.bms_skul9x.ui.screen.scan

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.BluetoothSearching
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material3.Button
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
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bms_skul9x.data.ble.model.BleDeviceItem
import com.example.bms_skul9x.ui.components.BmsPasswordDialog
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

/**
 * Modern BLE Device Radar Scanner Screen.
 *
 * @param uiState Current immutable UI state from [BmsViewModel].
 * @param onIntent User action dispatcher.
 * @param modifier Layout modifier.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceScanScreen(
    uiState: BmsUiState,
    onIntent: (BmsUiIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .systemBarsPadding(),
        containerColor = DarkSlateBg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Scan BMS Devices",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                        ),
                        color = TextPrimary
                    )
                },
                actions = {
                    if (uiState.devices.isNotEmpty()) {
                        IconButton(onClick = { onIntent(BmsUiIntent.ClearDiscoveredDevices) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Clear List",
                                tint = TextSecondary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkSlateBg
                )
            )
        },
        bottomBar = {
            Surface(
                color = DarkSlateBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Button(
                    onClick = {
                        if (uiState.isScanning) {
                            onIntent(BmsUiIntent.StopScan)
                        } else {
                            onIntent(BmsUiIntent.StartScan())
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (uiState.isScanning) CardSurfaceElevated else CyanAccent,
                        contentColor = if (uiState.isScanning) TextPrimary else DarkSlateBg
                    )
                ) {
                    if (uiState.isScanning) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = CyanAccent,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Stop Scanning",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                            )
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Rescan",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Scan for Devices",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Animated Sonar Radar Ripple Component
            SonarRadarSection(
                isScanning = uiState.isScanning,
                deviceCount = uiState.devices.size,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            )

            // Virtual BMS Simulator / Demo Mode Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(12.dp),
                color = CardSurfaceElevated,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "🎮 Virtual BMS Simulator",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                            ),
                            color = CyanAccent
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Test 16S LiFePO4 live telemetry & balancing without hardware",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.sp,
                                platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                            ),
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = { onIntent(BmsUiIntent.StartDemoMode) },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, CyanAccent),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = CyanAccent
                        )
                    ) {
                        Text(
                            text = "Demo Mode ⚡",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                            )
                        )
                    }
                }
            }

            // User notification/error message banner
            if (uiState.userMessage != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = if (uiState.isError) CoralRed.copy(alpha = 0.15f) else CardSurfaceElevated,
                    border = BorderStroke(1.dp, if (uiState.isError) CoralRed else CardBorder)
                ) {
                    Text(
                        text = uiState.userMessage,
                        style = MaterialTheme.typography.bodySmall.copy(
                            platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                        ),
                        color = if (uiState.isError) CoralRed else TextPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Section Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Discovered Devices (${uiState.devices.size})",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                    ),
                    color = TextPrimary
                )
            }

            // Discovered Devices List
            if (uiState.devices.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (uiState.isScanning) {
                            "Scanning for JK-BMS devices nearby..."
                        } else {
                            "No BMS devices discovered yet.\nTap 'Scan for Devices' to begin."
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(
                            platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                        ),
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = uiState.devices,
                        key = { it.address }
                    ) { deviceItem ->
                        val isThisDeviceConnecting = uiState.isConnecting &&
                                uiState.selectedDevice?.address == deviceItem.address

                        DeviceCardItem(
                            device = deviceItem,
                            isConnecting = isThisDeviceConnecting,
                            onConnectClicked = { onIntent(BmsUiIntent.RequestConnect(deviceItem)) }
                        )
                    }
                }
            }
        }

        // BMS Password / PIN Input Dialog
        if (uiState.showPasswordDialog && uiState.pendingAuthDevice != null) {
            BmsPasswordDialog(
                device = uiState.pendingAuthDevice,
                initialPassword = uiState.savedPasswordForPendingDevice ?: "",
                errorMessage = uiState.passwordError,
                onDismiss = { onIntent(BmsUiIntent.DismissPasswordDialog) },
                onConfirm = { password, remember ->
                    onIntent(BmsUiIntent.SubmitPassword(uiState.pendingAuthDevice, password, remember))
                }
            )
        }
    }
}

/**
 * Animated Sonar Radar Ripple Visualizer with expanding concentric waves.
 */
@Composable
fun SonarRadarSection(
    isScanning: Boolean,
    deviceCount: Int,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "radarTransition")

    val ripple1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ripple1"
    )

    val ripple2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, delayMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ripple2"
    )

    Column(
        modifier = modifier.wrapContentHeight(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(130.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = this.center
                val maxRadius = size.minDimension / 2f

                // Static Base Target Rings
                drawCircle(
                    color = CardBorder,
                    radius = maxRadius * 0.4f,
                    style = Stroke(width = 1.dp.toPx())
                )
                drawCircle(
                    color = CardBorder,
                    radius = maxRadius * 0.75f,
                    style = Stroke(width = 1.dp.toPx())
                )
                drawCircle(
                    color = CardBorder,
                    radius = maxRadius,
                    style = Stroke(width = 1.dp.toPx())
                )

                // Dynamic Animated Sonar Waves
                if (isScanning) {
                    val radius1 = maxRadius * ripple1
                    val alpha1 = (1f - ripple1).coerceIn(0f, 1f)
                    drawCircle(
                        color = CyanAccent.copy(alpha = alpha1 * 0.5f),
                        radius = radius1,
                        style = Stroke(width = 2.dp.toPx())
                    )

                    val radius2 = maxRadius * ripple2
                    val alpha2 = (1f - ripple2).coerceIn(0f, 1f)
                    drawCircle(
                        color = CyanAccent.copy(alpha = alpha2 * 0.5f),
                        radius = radius2,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            }

            // Center Bluetooth Orb
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(if (isScanning) CyanAccent.copy(alpha = 0.2f) else CardSurfaceElevated),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isScanning) Icons.AutoMirrored.Filled.BluetoothSearching else Icons.Default.Bluetooth,
                    contentDescription = "Bluetooth Status",
                    tint = if (isScanning) CyanAccent else TextSecondary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = if (isScanning) "Searching for nearby JK-BMS..." else "Found $deviceCount nearby device(s)",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium,
                platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
            ),
            color = if (isScanning) CyanAccent else TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Discovered Device Card component.
 */
@Composable
fun DeviceCardItem(
    device: BleDeviceItem,
    isConnecting: Boolean,
    onConnectClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val signalText = when {
        device.rssi >= -60 -> "Excellent Signal"
        device.rssi >= -75 -> "Good Signal"
        device.rssi >= -85 -> "Fair Signal"
        else -> "Weak Signal"
    }

    val signalColor = when {
        device.rssi >= -70 -> EmeraldGreen
        device.rssi >= -85 -> AmberWarning
        else -> CoralRed
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .wrapContentHeight()
            ) {
                Text(
                    text = device.displayName,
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

                Text(
                    text = "MAC: ${device.address}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                    ),
                    color = TextSecondary,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.SignalCellularAlt,
                        contentDescription = "RSSI",
                        tint = signalColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${device.rssi} dBm ($signalText)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                        ),
                        color = signalColor,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Button(
                onClick = onConnectClicked,
                enabled = !isConnecting,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldGreen,
                    contentColor = DarkSlateBg
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                if (isConnecting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = DarkSlateBg,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Connecting",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                        )
                    )
                } else {
                    Text(
                        text = "Connect ⚡",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                        )
                    )
                }
            }
        }
    }
}
