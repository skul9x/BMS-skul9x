package com.example.bms_skul9x.data.ble

import java.util.UUID

/**
 * Standard Bluetooth Low Energy UUIDs used by JiKong (JK) Smart BMS hardware modules.
 */
object GattUuids {

    /**
     * JK-BMS Primary Service UUID: 0xFFE0
     * Standard: 0000ffe0-0000-1000-8000-00805f9b34fb
     */
    val JK_SERVICE_UUID: UUID = UUID.fromString("0000ffe0-0000-1000-8000-00805f9b34fb")

    /**
     * JK-BMS Bidirectional Notify & Write Characteristic UUID: 0xFFE1
     * Standard: 0000ffe1-0000-1000-8000-00805f9b34fb
     */
    val JK_CHARACTERISTIC_UUID: UUID = UUID.fromString("0000ffe1-0000-1000-8000-00805f9b34fb")

    /**
     * Standard Client Characteristic Configuration Descriptor (CCCD) UUID: 0x2902
     * Used to subscribe to / unsubscribe from notifications and indications.
     */
    val CCCD_DESCRIPTOR_UUID: UUID = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")

    /**
     * CCCD byte payload to enable notifications: [0x01, 0x00]
     */
    val CCCD_ENABLE_NOTIFICATION: ByteArray = byteArrayOf(0x01, 0x00)

    /**
     * CCCD byte payload to disable notifications: [0x00, 0x00]
     */
    val CCCD_DISABLE_NOTIFICATION: ByteArray = byteArrayOf(0x00, 0x00)
}
