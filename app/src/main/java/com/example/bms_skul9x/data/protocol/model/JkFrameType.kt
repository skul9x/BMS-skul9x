package com.example.bms_skul9x.data.protocol.model

/**
 * Record / Frame types in JK-BMS binary communication (identified by byte 4).
 *
 * - `0x01`: Settings / Configuration threshold frame (300 bytes)
 * - `0x02`: Cell info / Live telemetry frame (300 bytes)
 * - `0x03`: Device info frame (300 bytes: model name, device name, passcode)
 */
enum class JkFrameType(val byteValue: Byte) {
    SETTINGS(0x01.toByte()),
    CELL_INFO(0x02.toByte()),
    DEVICE_INFO(0x03.toByte()),
    UNKNOWN(0xFF.toByte());

    companion object {
        fun fromByte(byte: Byte): JkFrameType {
            return when (byte.toInt() and 0xFF) {
                0x01 -> SETTINGS
                0x02 -> CELL_INFO
                0x03 -> DEVICE_INFO
                else -> UNKNOWN
            }
        }
    }
}
