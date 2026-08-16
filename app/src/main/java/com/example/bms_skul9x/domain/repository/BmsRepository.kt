package com.example.bms_skul9x.domain.repository

import android.bluetooth.BluetoothDevice
import com.example.bms_skul9x.data.ble.model.BleConnectionState
import com.example.bms_skul9x.data.ble.model.BleDeviceItem
import com.example.bms_skul9x.data.ble.model.ReconnectStatus
import com.example.bms_skul9x.data.protocol.model.JkBmsTelemetry
import com.example.bms_skul9x.data.protocol.model.JkDeviceInfo
import kotlinx.coroutines.flow.StateFlow

/**
 * Domain repository abstraction representing the single source of truth for BLE BMS communications,
 * peripheral discovery, connection lifecycle, telemetry decoding stream, and switch controls.
 */
interface BmsRepository {

    /**
     * Real-time list of discovered JK-BMS peripherals.
     */
    val discoveredDevices: StateFlow<List<BleDeviceItem>>

    /**
     * Indicates whether the BLE scanner is actively scanning.
     */
    val isScanning: StateFlow<Boolean>

    /**
     * Finite state machine representing the current BLE connection status.
     */
    val connectionState: StateFlow<BleConnectionState>

    /**
     * Status of the automatic exponential-backoff reconnection engine.
     */
    val reconnectStatus: StateFlow<ReconnectStatus>

    /**
     * Real-time decoded JK-BMS telemetry data stream.
     */
    val telemetryFlow: StateFlow<JkBmsTelemetry?>

    /**
     * Real-time decoded JK-BMS device info / metadata stream.
     */
    val deviceInfoFlow: StateFlow<JkDeviceInfo?>

    /**
     * Starts low-latency BLE scan for nearby JK-BMS devices.
     *
     * @param timeoutMs Timeout duration after which scan automatically stops.
     * @return True if scan successfully started, false otherwise.
     */
    fun startScan(timeoutMs: Long = 15_000L): Boolean

    /**
     * Stops active BLE scanning.
     */
    fun stopScan()

    /**
     * Clears all cached discovered BLE devices.
     */
    fun clearDiscoveredDevices()

    /**
     * Connects to a target BLE peripheral by MAC address.
     *
     * @param macAddress Target MAC address (e.g. "AA:BB:CC:DD:EE:FF").
     * @param enableAutoReconnect If true, automatically attempts reconnection on unexpected link drops.
     * @return True if connection was initiated, false if invalid MAC address or Bluetooth disabled.
     */
    fun connect(macAddress: String, enableAutoReconnect: Boolean = true): Boolean = connect(macAddress, null, enableAutoReconnect)

    /**
     * Connects to a target BLE peripheral by MAC address with an authentication password.
     */
    fun connect(macAddress: String, password: String?, enableAutoReconnect: Boolean = true): Boolean

    /**
     * Connects to a target BLE peripheral by [BluetoothDevice] reference.
     */
    fun connect(device: BluetoothDevice, enableAutoReconnect: Boolean = true) = connect(device, null, enableAutoReconnect)

    /**
     * Connects to a target BLE peripheral by [BluetoothDevice] reference with an authentication password.
     */
    fun connect(device: BluetoothDevice, password: String?, enableAutoReconnect: Boolean = true)

    /**
     * Disconnects from the current BLE peripheral and stops auto-reconnect and polling.
     */
    fun disconnect()

    /**
     * Sends a 0x96 cell info & telemetry request command frame to the BMS.
     */
    suspend fun sendQueryTelemetryCommand(): Result<Unit>

    /**
     * Sends a 0x1D command to enable or disable the charging MOSFET switch.
     */
    suspend fun toggleChargeMos(enable: Boolean): Result<Unit>

    /**
     * Sends a 0x1E command to enable or disable the discharging MOSFET switch.
     */
    suspend fun toggleDischargeMos(enable: Boolean): Result<Unit>

    /**
     * Sends a 0x1F command to enable or disable active cell balancing.
     */
    suspend fun toggleBalance(enable: Boolean): Result<Unit>

    /**
     * Sends a 0x06 command frame to change password on the BMS hardware.
     */
    suspend fun sendChangePasswordCommand(oldPassword: String, newPassword: String): Result<Unit>

    /**
     * Sets the periodic query polling interval in milliseconds.
     */
    fun setPollingInterval(intervalMs: Long)

    /**
     * Starts periodic telemetry query polling.
     */
    fun startPolling(intervalMs: Long = 1000L)

    /**
     * Stops periodic telemetry query polling.
     */
    fun stopPolling()
}
