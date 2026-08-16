package com.example.bms_skul9x.data.protocol

/**
 * Modulo-256 additive checksum calculator and validator for JK-BMS communication frames.
 *
 * Checksum formula:
 * CRC = (Sum of all payload bytes from index 0 to N-1) & 0xFF
 */
object JkChecksum {

    /**
     * Calculates the modulo-256 additive checksum for the given byte range.
     *
     * @param bytes The source byte array.
     * @param offset Starting index in the byte array.
     * @param length Number of bytes to sum.
     * @return The 8-bit checksum value.
     */
    fun calculate(bytes: ByteArray, offset: Int = 0, length: Int = bytes.size): Byte {
        require(offset >= 0 && length >= 0 && offset + length <= bytes.size) {
            "Invalid offset ($offset) and length ($length) for array of size ${bytes.size}"
        }
        var sum = 0
        val end = offset + length
        for (i in offset until end) {
            sum += (bytes[i].toInt() and 0xFF)
        }
        return (sum and 0xFF).toByte()
    }

    /**
     * Validates whether the frame contains a valid CRC at `offset + length - 1`.
     *
     * @param bytes The source byte array containing the frame.
     * @param offset Starting index of the frame.
     * @param length Total length of the frame including the trailing CRC byte.
     * @return True if computed CRC equals the frame's trailing CRC byte.
     */
    fun validate(bytes: ByteArray, offset: Int = 0, length: Int = bytes.size): Boolean {
        if (length < 2 || offset < 0 || offset + length > bytes.size) {
            return false
        }
        val computedCrc = calculate(bytes, offset, length - 1)
        val expectedCrc = bytes[offset + length - 1]
        return computedCrc == expectedCrc
    }
}
