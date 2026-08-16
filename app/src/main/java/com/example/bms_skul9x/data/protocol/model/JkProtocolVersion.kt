package com.example.bms_skul9x.data.protocol.model

/**
 * Protocol version detected from response frame byte 4.
 *
 * Byte 4 values:
 * - 0x01: JK04 (HW <= 3.0, base offsets)
 * - 0x02: JK02_24S (HW 6.0 - 10.x, base offsets)
 * - 0x03: JK02_32S (HW >= 11.0, +32 bytes offset shift)
 */
enum class JkProtocolVersion(
    val byteValue: Byte,
    val offsetShift: Int,
    val description: String
) {
    JK04(
        byteValue = 0x01.toByte(),
        offsetShift = 0,
        description = "JK04 (HW <= 3.0)"
    ),
    JK02_24S(
        byteValue = 0x02.toByte(),
        offsetShift = 0,
        description = "JK02 24S (HW 6.0 - 10.x)"
    ),
    JK02_32S(
        byteValue = 0x03.toByte(),
        offsetShift = 32,
        description = "JK02 32S (HW >= 11.0)"
    );

    companion object {
        fun fromByte(byte: Byte): JkProtocolVersion {
            return when (byte.toInt() and 0xFF) {
                0x01 -> JK04
                0x02 -> JK02_24S
                0x03 -> JK02_32S
                else -> JK02_24S // Default fallback
            }
        }
    }
}
