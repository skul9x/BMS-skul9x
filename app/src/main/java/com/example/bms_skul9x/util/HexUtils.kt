package com.example.bms_skul9x.util

/**
 * Utility functions and extensions for converting byte arrays to hex-encoded strings
 * for logging and debugging BLE data frames.
 */
object HexUtils {

    /**
     * Converts a [ByteArray] to a formatted hexadecimal string.
     *
     * @param bytes The byte array to convert.
     * @param separator The delimiter between hex byte pairs (default: " ").
     * @param uppercase Whether to use uppercase hex letters (default: true).
     * @return Hex-encoded string representation, or empty string if input is empty.
     */
    @JvmStatic
    @JvmOverloads
    fun toHexString(
        bytes: ByteArray?,
        separator: String = " ",
        uppercase: Boolean = true
    ): String {
        if (bytes == null || bytes.isEmpty()) return ""
        val format = if (uppercase) "%02X" else "%02x"
        return bytes.joinToString(separator = separator) { byte ->
            String.format(format, byte.toInt() and 0xFF)
        }
    }
}

/**
 * Extension function on [ByteArray] to convert to a hex string.
 */
fun ByteArray?.toHexString(separator: String = " ", uppercase: Boolean = true): String {
    return HexUtils.toHexString(this, separator, uppercase)
}
