package com.example.bms_skul9x.data.protocol

/**
 * Builds 20-byte command and query request frames for JK-BMS devices.
 *
 * Frame Format (20 bytes):
 * - Byte 0..3: Start sequence `0xAA 0x55 0x90 0xEB`
 * - Byte 4: Command / Register address (e.g. 0x96 for cell info, 0x97 for device info)
 * - Byte 5: Length of value in bytes
 * - Byte 6..9: Value (32-bit Little-Endian)
 * - Byte 10..18: Zero padding (0x00)
 * - Byte 19: Modulo-256 additive checksum of bytes 0..18
 */
object JkCommandBuilder {

    val START_SEQUENCE = byteArrayOf(0xAA.toByte(), 0x55.toByte(), 0x90.toByte(), 0xEB.toByte())

    const val COMMAND_CELL_INFO: Byte = 0x96.toByte()
    const val COMMAND_DEVICE_INFO: Byte = 0x97.toByte()
    const val COMMAND_LOGBOOK: Byte = 0xA1.toByte()
    const val COMMAND_CHARGE_MOS: Byte = 0x1D.toByte()
    const val COMMAND_DISCHARGE_MOS: Byte = 0x1E.toByte()
    const val COMMAND_BALANCER: Byte = 0x1F.toByte()
    const val COMMAND_AUTH_PASSWORD: Byte = 0x05.toByte()
    const val COMMAND_MODIFY_PASSWORD: Byte = 0x06.toByte()

    const val FRAME_SIZE = 20

    /**
     * Builds a 20-byte command frame.
     *
     * @param address Register address or command code.
     * @param value 32-bit integer or parameter value.
     * @param length Number of parameter bytes encoded in the value.
     * @return 20-byte ByteArray ready to send over BLE characteristic.
     */
    fun buildFrame(address: Byte, value: Long = 0L, length: Byte = 0): ByteArray {
        val frame = ByteArray(FRAME_SIZE)
        // Preamble
        frame[0] = 0xAA.toByte()
        frame[1] = 0x55.toByte()
        frame[2] = 0x90.toByte()
        frame[3] = 0xEB.toByte()
        // Register & Length
        frame[4] = address
        frame[5] = length
        // Value (Little-Endian)
        frame[6] = (value and 0xFF).toByte()
        frame[7] = ((value shr 8) and 0xFF).toByte()
        frame[8] = ((value shr 16) and 0xFF).toByte()
        frame[9] = ((value shr 24) and 0xFF).toByte()
        // Bytes 10..18 are initialized to 0x00
        // CRC at byte 19
        frame[19] = JkChecksum.calculate(frame, 0, FRAME_SIZE - 1)
        return frame
    }

    /**
     * Builds a primary cell info and telemetry request query frame (0x96).
     */
    fun buildCellInfoRequest(): ByteArray {
        return buildFrame(address = COMMAND_CELL_INFO, value = 0L, length = 0)
    }

    /**
     * Builds a device info request query frame (0x97).
     */
    fun buildDeviceInfoRequest(): ByteArray {
        return buildFrame(address = COMMAND_DEVICE_INFO, value = 0L, length = 0)
    }

    /**
     * Builds a command frame to enable or disable the charging MOSFET switch.
     */
    fun buildToggleChargeMos(enabled: Boolean): ByteArray {
        val value = if (enabled) 1L else 0L
        return buildFrame(address = COMMAND_CHARGE_MOS, value = value, length = 1)
    }

    /**
     * Builds a command frame to enable or disable the discharging MOSFET switch.
     */
    fun buildToggleDischargeMos(enabled: Boolean): ByteArray {
        val value = if (enabled) 1L else 0L
        return buildFrame(address = COMMAND_DISCHARGE_MOS, value = value, length = 1)
    }

    /**
     * Builds a command frame to enable or disable active balancing.
     */
    fun buildToggleBalancer(enabled: Boolean): ByteArray {
        val value = if (enabled) 1L else 0L
        return buildFrame(address = COMMAND_BALANCER, value = value, length = 1)
    }

    /**
     * Builds a 20-byte password authentication / verification frame (0x05).
     *
     * @param password Password string (e.g. "1234").
     * @return 20-byte frame with ASCII encoded password and calculated CRC.
     */
    fun buildPasswordAuthFrame(password: String): ByteArray {
        val frame = ByteArray(FRAME_SIZE)
        // Preamble AA 55 90 EB
        frame[0] = 0xAA.toByte()
        frame[1] = 0x55.toByte()
        frame[2] = 0x90.toByte()
        frame[3] = 0xEB.toByte()
        // Command 0x05
        frame[4] = COMMAND_AUTH_PASSWORD
        val pwdBytes = password.toByteArray(Charsets.US_ASCII)
        frame[5] = pwdBytes.size.toByte()
        for (i in pwdBytes.indices) {
            if (6 + i < FRAME_SIZE - 1) {
                frame[6 + i] = pwdBytes[i]
            }
        }
        // Bytes 10..18 zero padded by default
        // CRC at byte 19
        frame[19] = JkChecksum.calculate(frame, 0, FRAME_SIZE - 1)
        return frame
    }

    /**
     * Builds a 20-byte parameter / password modification frame (0x06).
     *
     * @param oldPassword Current password string.
     * @param newPassword New password string.
     * @return 20-byte frame with old and new passwords encoded and calculated CRC.
     */
    fun buildChangePasswordFrame(oldPassword: String, newPassword: String): ByteArray {
        val frame = ByteArray(FRAME_SIZE)
        // Preamble AA 55 90 EB
        frame[0] = 0xAA.toByte()
        frame[1] = 0x55.toByte()
        frame[2] = 0x90.toByte()
        frame[3] = 0xEB.toByte()
        // Command 0x06
        frame[4] = COMMAND_MODIFY_PASSWORD
        val oldBytes = oldPassword.toByteArray(Charsets.US_ASCII)
        val newBytes = newPassword.toByteArray(Charsets.US_ASCII)
        frame[5] = (oldBytes.size + newBytes.size).toByte()
        for (i in oldBytes.indices) {
            if (6 + i < FRAME_SIZE - 1) {
                frame[6 + i] = oldBytes[i]
            }
        }
        val newOffset = 6 + oldBytes.size
        for (i in newBytes.indices) {
            if (newOffset + i < FRAME_SIZE - 1) {
                frame[newOffset + i] = newBytes[i]
            }
        }
        // Bytes up to 18 zero padded
        // CRC at byte 19
        frame[19] = JkChecksum.calculate(frame, 0, FRAME_SIZE - 1)
        return frame
    }
}
