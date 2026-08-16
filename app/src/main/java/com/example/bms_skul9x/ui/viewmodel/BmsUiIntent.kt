package com.example.bms_skul9x.ui.viewmodel

import android.bluetooth.BluetoothDevice
import com.example.bms_skul9x.data.ble.model.BleDeviceItem
import com.example.bms_skul9x.domain.model.BmsPasswordType
import com.example.bms_skul9x.domain.usecase.BmsSwitch

/**
 * User actions / intents dispatched from Compose UI layers to the [BmsViewModel].
 */
sealed interface BmsUiIntent {

    /**
     * Trigger BLE peripheral scanning.
     */
    data class StartScan(val timeoutMs: Long = 15_000L) : BmsUiIntent

    /**
     * Stop active BLE peripheral scanning.
     */
    data object StopScan : BmsUiIntent

    /**
     * Clear all cached scan results.
     */
    data object ClearDiscoveredDevices : BmsUiIntent

    /**
     * Connect to a discovered [BleDeviceItem].
     */
    data class SelectDevice(val device: BleDeviceItem) : BmsUiIntent

    /**
     * Request connection to a discovered [BleDeviceItem] with saved password checking.
     */
    data class RequestConnect(val device: BleDeviceItem) : BmsUiIntent

    /**
     * Submit password for connection authentication.
     */
    data class SubmitPassword(
        val device: BleDeviceItem,
        val password: String,
        val remember: Boolean = true
    ) : BmsUiIntent

    /**
     * Dismiss password dialog and cancel authentication flow.
     */
    data object DismissPasswordDialog : BmsUiIntent

    /**
     * Clear saved passwords for the specified peripheral MAC address.
     */
    data class ForgetPassword(
        val macAddress: String,
        val type: BmsPasswordType? = null
    ) : BmsUiIntent

    /**
     * Clear saved passwords for the specified peripheral MAC address (alias).
     */
    data class ForgetDevicePassword(
        val macAddress: String,
        val type: BmsPasswordType? = null
    ) : BmsUiIntent

    /**
     * Change hardware password on BMS peripheral.
     */
    data class ChangePassword(
        val macAddress: String,
        val oldPassword: String,
        val newPassword: String,
        val type: BmsPasswordType = BmsPasswordType.CONNECTION
    ) : BmsUiIntent

    /**
     * Open change password dialog.
     */
    data class OpenChangePasswordDialog(
        val type: BmsPasswordType = BmsPasswordType.CONNECTION
    ) : BmsUiIntent

    /**
     * Dismiss change password dialog.
     */
    data object DismissChangePasswordDialog : BmsUiIntent

    /**
     * Show or hide security settings sheet / dialog.
     */
    data class ShowSecurityDialog(val show: Boolean) : BmsUiIntent

    /**
     * Connect to a target peripheral by MAC address string.
     */
    data class ConnectAddress(val macAddress: String) : BmsUiIntent

    /**
     * Connect to a target peripheral by [BluetoothDevice] object.
     */
    data class ConnectDevice(val device: BluetoothDevice) : BmsUiIntent

    /**
     * Disconnect from current peripheral.
     */
    data object Disconnect : BmsUiIntent

    /**
     * Toggle Charge MOSFET switch.
     */
    data class ToggleChargeMos(val enable: Boolean) : BmsUiIntent

    /**
     * Toggle Discharge MOSFET switch.
     */
    data class ToggleDischargeMos(val enable: Boolean) : BmsUiIntent

    /**
     * Toggle Active Balancer switch.
     */
    data class ToggleBalance(val enable: Boolean) : BmsUiIntent

    /**
     * Generic switch toggle intent by [BmsSwitch] enum.
     */
    data class ToggleSwitch(val switch: BmsSwitch, val enable: Boolean) : BmsUiIntent

    /**
     * Manually request telemetry frame update.
     */
    data object RefreshTelemetry : BmsUiIntent

    /**
     * Enable or disable automated periodic telemetry polling.
     */
    data class SetPolling(val enabled: Boolean) : BmsUiIntent

    /**
     * Export telemetry logbook / snapshot data.
     */
    data object ExportData : BmsUiIntent

    /**
     * Launch Virtual BMS Simulator Demo Mode (16S LiFePO4 simulation).
     */
    data object StartDemoMode : BmsUiIntent

    /**
     * Dismiss current user alert or error notification.
     */
    data object ClearUserMessage : BmsUiIntent
}
