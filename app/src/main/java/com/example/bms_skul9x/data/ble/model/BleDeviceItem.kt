package com.example.bms_skul9x.data.ble.model

import android.bluetooth.BluetoothDevice

/**
 * Represents a discovered Bluetooth Low Energy device.
 *
 * @property address MAC address of the BLE peripheral (e.g. "AA:BB:CC:DD:EE:FF")
 * @property name Advertised local name of the device
 * @property rssi Received Signal Strength Indicator (in dBm)
 * @property isJkBms Flag indicating if this device matches JK-BMS advertising signature
 * @property lastSeenTimestamp Epoch timestamp (ms) when device was last seen
 * @property device Underlying Android [BluetoothDevice] reference (if available)
 */
data class BleDeviceItem(
    val address: String,
    val name: String?,
    val rssi: Int,
    val isJkBms: Boolean = true,
    val lastSeenTimestamp: Long = System.currentTimeMillis(),
    val device: BluetoothDevice? = null
) {
    val displayName: String
        get() = name?.takeIf { it.isNotBlank() } ?: "Unknown Device ($address)"
}
