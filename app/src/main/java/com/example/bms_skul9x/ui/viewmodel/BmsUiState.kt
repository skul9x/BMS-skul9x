package com.example.bms_skul9x.ui.viewmodel

import com.example.bms_skul9x.data.ble.model.BleConnectionState
import com.example.bms_skul9x.data.ble.model.BleDeviceItem
import com.example.bms_skul9x.data.ble.model.ReconnectStatus
import com.example.bms_skul9x.data.protocol.model.JkBmsTelemetry

/**
 * Immutable single source of truth for the BMS Dashboard and Scanner UI state.
 *
 * @property devices List of nearby discovered BLE peripherals.
 * @property isScanning True when the BLE scanner is actively searching for devices.
 * @property connectionState Lifecycle state of the BLE link to the target BMS.
 * @property reconnectStatus Status of the exponential backoff reconnection engine.
 * @property selectedDevice Currently targeted or connected BLE peripheral item.
 * @property telemetry Most recent decoded telemetry packet received from the BMS.
 * @property isPolling True when background query polling is active.
 * @property userMessage User-facing notification, snackbar, or error banner text.
 * @property isError Indicates if [userMessage] is an error alert.
 */
data class BmsUiState(
    val devices: List<BleDeviceItem> = emptyList(),
    val isScanning: Boolean = false,
    val connectionState: BleConnectionState = BleConnectionState.Disconnected,
    val reconnectStatus: ReconnectStatus = ReconnectStatus.Idle,
    val selectedDevice: BleDeviceItem? = null,
    val telemetry: JkBmsTelemetry? = null,
    val isPolling: Boolean = true,
    val userMessage: String? = null,
    val isError: Boolean = false,
    val showPasswordDialog: Boolean = false,
    val pendingAuthDevice: BleDeviceItem? = null,
    val savedPasswordForPendingDevice: String? = null,
    val passwordError: String? = null,
    val showChangePasswordDialog: Boolean = false,
    val changePasswordType: com.example.bms_skul9x.domain.model.BmsPasswordType = com.example.bms_skul9x.domain.model.BmsPasswordType.CONNECTION,
    val isChangingPassword: Boolean = false,
    val changePasswordError: String? = null,
    val showSecurityDialog: Boolean = false
) {
    /**
     * True if the physical link is established or ready.
     */
    val isConnected: Boolean
        get() = connectionState is BleConnectionState.Connected || connectionState is BleConnectionState.Ready

    /**
     * True if services are discovered and notifications subscribed, ready for full telemetry streaming.
     */
    val isReady: Boolean
        get() = connectionState is BleConnectionState.Ready

    /**
     * True while establishing initial connection, negotiating MTU, discovering services, configuring notifications, or authenticating.
     */
    val isConnecting: Boolean
        get() = connectionState is BleConnectionState.Connecting ||
                connectionState is BleConnectionState.DiscoveringServices ||
                connectionState is BleConnectionState.ConfiguringNotifications ||
                connectionState is BleConnectionState.Authenticating

    /**
     * Cell delta voltage (V_max - V_min) in millivolts (mV).
     */
    val deltaCellVoltageMv: Float
        get() = (telemetry?.deltaCellVoltage ?: 0.0f) * 1000f

    /**
     * Average cell voltage across all active cells in Volts (V).
     */
    val averageCellVoltage: Float
        get() = telemetry?.averageCellVoltage ?: 0.0f

    /**
     * 1-based index of the cell with the lowest measured voltage.
     */
    val minCellIndex: Int
        get() = telemetry?.minCellIndex ?: 0

    /**
     * 1-based index of the cell with the highest measured voltage.
     */
    val maxCellIndex: Int
        get() = telemetry?.maxCellIndex ?: 0

    /**
     * Minimum cell voltage in Volts (V).
     */
    val minCellVoltage: Float
        get() = telemetry?.minCellVoltage ?: 0.0f

    /**
     * Maximum cell voltage in Volts (V).
     */
    val maxCellVoltage: Float
        get() = telemetry?.maxCellVoltage ?: 0.0f

    /**
     * Connected device display name or fallback identifier.
     */
    val deviceDisplayName: String
        get() = selectedDevice?.displayName ?: "JK-BMS"
}
