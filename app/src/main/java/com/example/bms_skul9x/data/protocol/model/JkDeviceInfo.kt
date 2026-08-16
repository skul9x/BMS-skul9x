package com.example.bms_skul9x.data.protocol.model

/**
 * Metadata and hardware device information extracted from JK-BMS Frame 0x03.
 *
 * @property vendorId Vendor identifier string (bytes 6..21)
 * @property hardwareVersion Hardware version string (bytes 22..29)
 * @property softwareVersion Software / firmware version string (bytes 30..37)
 * @property uptimeSeconds Device uptime in seconds (bytes 38..41)
 * @property deviceName Custom / model device name string (bytes 46..61)
 * @property passcode Bluetooth PIN / passcode string (bytes 62..77)
 * @property manufacturingDate Manufacturing date string (bytes 78..85)
 * @property serialNumber Device serial number string (bytes 86..101)
 */
data class JkDeviceInfo(
    val vendorId: String,
    val hardwareVersion: String,
    val softwareVersion: String,
    val uptimeSeconds: Long,
    val deviceName: String,
    val passcode: String,
    val manufacturingDate: String,
    val serialNumber: String
)
