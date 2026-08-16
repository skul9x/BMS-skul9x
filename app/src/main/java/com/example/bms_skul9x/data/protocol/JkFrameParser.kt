package com.example.bms_skul9x.data.protocol

import com.example.bms_skul9x.data.protocol.model.AuthResult
import com.example.bms_skul9x.data.protocol.model.BmsAlarms
import com.example.bms_skul9x.data.protocol.model.BmsSwitchState
import com.example.bms_skul9x.data.protocol.model.CellVoltage
import com.example.bms_skul9x.data.protocol.model.JkBmsTelemetry
import com.example.bms_skul9x.data.protocol.model.JkDeviceInfo
import com.example.bms_skul9x.data.protocol.model.JkFrameType
import com.example.bms_skul9x.data.protocol.model.JkProtocolVersion
import com.example.bms_skul9x.data.protocol.model.TemperatureData

/**
 * High-performance binary frame parser for Jikong (JK) BMS telemetry responses.
 *
 * Distinguishes Frame Types:
 * - `0x01`: Settings / threshold parameters (returns null for telemetry)
 * - `0x02`: Cell info / Live real-time telemetry (parsed into [JkBmsTelemetry])
 * - `0x03`: Device info / hardware model metadata (returns null for telemetry)
 *
 * Implements auto-detection for 32S/24S layouts (+32 bytes offset for JK02_32S).
 * Pure Kotlin implementation with zero Android framework dependencies.
 */
object JkFrameParser {

    private val PREAMBLE = byteArrayOf(0x55.toByte(), 0xAA.toByte(), 0xEB.toByte(), 0x90.toByte())
    const val MIN_FRAME_SIZE = 300

    /**
     * Parses a raw JK-BMS binary response frame into a [JkBmsTelemetry] object.
     *
     * @param frame Raw byte array of at least 300 bytes.
     * @param validateCrc If true, performs checksum validation before parsing.
     * @return Decoded [JkBmsTelemetry] if frame is a valid Live Telemetry frame (0x02),
     *         or null if frame is corrupt, invalid, or a non-telemetry frame (0x01 Settings / 0x03 Device Info).
     */
    fun parse(frame: ByteArray, validateCrc: Boolean = true): JkBmsTelemetry? {
        if (frame.size < MIN_FRAME_SIZE) {
            return null
        }

        // 1. Verify preamble (0x55 0xAA 0xEB 0x90)
        if (frame[0] != PREAMBLE[0] || frame[1] != PREAMBLE[1] ||
            frame[2] != PREAMBLE[2] || frame[3] != PREAMBLE[3]
        ) {
            return null
        }

        // 2. Validate CRC if requested
        if (validateCrc) {
            val checkLength = minOf(frame.size, MIN_FRAME_SIZE)
            if (!JkChecksum.validate(frame, 0, checkLength)) {
                return null
            }
        }

        // 3. Inspect Frame Type at byte 4
        val frameType = JkFrameType.fromByte(frame[4])
        // Non-telemetry frames (Settings 0x01 or Device Info 0x03) must not be parsed as live telemetry
        if (frameType == JkFrameType.SETTINGS || frameType == JkFrameType.DEVICE_INFO) {
            return null
        }

        // 4. Detect Protocol Version & Calculate Dynamic Offset Shift
        // In standard JK02 protocol (HW >= 6.0), 32S is standard (+32 bytes offset).
        // For backwards compatibility, detect if frame uses 32S (byte 150 > 0) or 24S (byte 118 > 0).
        val protocolVersion = when {
            frame[4] == 0x03.toByte() -> JkProtocolVersion.JK02_32S
            frame[4] == 0x01.toByte() -> JkProtocolVersion.JK04
            getUint32LE(frame, 150) > 0L -> JkProtocolVersion.JK02_32S
            getUint32LE(frame, 118) > 0L -> JkProtocolVersion.JK02_24S
            else -> JkProtocolVersion.JK02_32S // Default standard
        }
        val offset = protocolVersion.offsetShift

        // 5. Decode Cells (Voltage, Resistance, Min/Max/Avg/Delta)
        val maxCellCount = when (protocolVersion) {
            JkProtocolVersion.JK02_32S -> 32
            JkProtocolVersion.JK02_24S, JkProtocolVersion.JK04 -> 24
        }

        // Balancing bitmap at offset 138 + offset
        val balancingBitmap = getUint32LE(frame, 138 + offset)
        val rawCells = mutableListOf<CellVoltage>()
        var minV = Float.MAX_VALUE
        var maxV = -Float.MAX_VALUE
        var minIndex = 0
        var maxIndex = 0
        var totalCellVoltageSum = 0.0f
        var enabledCellCount = 0

        for (i in 0 until maxCellCount) {
            val cellVoltageOffset = 6 + (i * 2)
            val vMv = getUint16LE(frame, cellVoltageOffset)
            val voltage = vMv * 0.001f

            val resistanceOffset = 64 + offset + (i * 2)
            val rMOhms = if (resistanceOffset + 1 < frame.size) getUint16LE(frame, resistanceOffset) else 0
            val resistance = rMOhms * 0.001f

            val isBalancing = ((balancingBitmap shr i) and 1L) == 1L

            // Valid cell voltage threshold check
            if (voltage in 0.5f..5.5f) {
                enabledCellCount++
                totalCellVoltageSum += voltage
                if (voltage < minV) {
                    minV = voltage
                    minIndex = i + 1
                }
                if (voltage > maxV) {
                    maxV = voltage
                    maxIndex = i + 1
                }
            }

            rawCells.add(
                CellVoltage(
                    cellIndex = i + 1,
                    voltage = voltage,
                    resistance = resistance,
                    isBalancing = isBalancing
                )
            )
        }

        // Filter enabled cells and mark isMinCell / isMaxCell
        val activeCells = rawCells
            .filter { it.voltage in 0.5f..5.5f }
            .ifEmpty { rawCells.filter { it.voltage > 0.0f }.ifEmpty { rawCells } }
            .map { cell ->
                cell.copy(
                    isMinCell = (cell.cellIndex == minIndex),
                    isMaxCell = (cell.cellIndex == maxIndex)
                )
            }

        val avgV = if (enabledCellCount > 0) totalCellVoltageSum / enabledCellCount else 0.0f
        val deltaV = if (enabledCellCount > 0 && maxV >= minV) maxV - minV else 0.0f
        val safeMinV = if (minV != Float.MAX_VALUE) minV else 0.0f
        val safeMaxV = if (maxV != -Float.MAX_VALUE) maxV else 0.0f

        // 6. Decode Temperatures (MOS, Battery 1, Battery 2)
        val mosTemp = when (protocolVersion) {
            JkProtocolVersion.JK02_32S -> getInt16LE(frame, 112 + offset) * 0.1f
            else -> {
                val val112 = getInt16LE(frame, 112 + offset)
                if (val112 != 0.toShort()) val112 * 0.1f else getInt16LE(frame, 134 + offset) * 0.1f
            }
        }

        val temp1 = when {
            getInt16LE(frame, 130 + offset) != 0.toShort() -> getInt16LE(frame, 130 + offset) * 0.1f
            else -> getInt16LE(frame, 114 + offset) * 0.1f
        }

        val temp2 = when {
            getInt16LE(frame, 132 + offset) != 0.toShort() -> getInt16LE(frame, 132 + offset) * 0.1f
            else -> getInt16LE(frame, 116 + offset) * 0.1f
        }

        val temperatures = TemperatureData(
            mosTemp = mosTemp,
            batteryTemp1 = temp1,
            batteryTemp2 = temp2
        )

        // 7. Decode Total Voltage & Current & Power
        val totalVoltage = getUint32LE(frame, 118 + offset) * 0.001f
        val current = getInt32LE(frame, 126 + offset) * 0.001f
        val power = totalVoltage * current

        // 8. Decode Capacities & Cycles
        val remainingCapacity = when {
            getUint32LE(frame, 142 + offset) > 0 -> getUint32LE(frame, 142 + offset) * 0.001f
            else -> getUint32LE(frame, 130 + offset) * 0.001f
        }

        val totalCapacity = when {
            getUint32LE(frame, 146 + offset) > 0 -> getUint32LE(frame, 146 + offset) * 0.001f
            else -> getUint32LE(frame, 134 + offset) * 0.001f
        }

        val soc = getUint8(frame, 141 + offset)
        val cycleCount = getUint32LE(frame, 150 + offset)
        val cycleCapacity = getUint32LE(frame, 154 + offset) * 0.001f
        val soh = getUint8(frame, 158 + offset).let { if (it > 0) it else 100 }
        val upTime = getUint32LE(frame, 162 + offset)

        // 9. Decode Switch States
        val chargeMos = getUint8(frame, 166 + offset) != 0
        val dischargeMos = getUint8(frame, 167 + offset) != 0
        val precharge = getUint8(frame, 168 + offset) != 0
        val balancer = (getUint8(frame, 169 + offset) != 0) || (getUint8(frame, 140 + offset) != 0)
        val heating = getUint8(frame, 183 + offset) != 0

        val switchState = BmsSwitchState(
            chargeMos = chargeMos,
            dischargeMos = dischargeMos,
            balancer = balancer,
            precharging = precharge,
            heating = heating
        )

        // 10. Decode Error Bitmask & Alarms
        val rawErrorBitmask = when (protocolVersion) {
            JkProtocolVersion.JK02_32S -> getUint32LE(frame, 134 + offset)
            else -> {
                val b32 = getUint32LE(frame, 134 + offset)
                if (b32 != 0L) b32 else getUint16LE(frame, 136 + offset).toLong()
            }
        }
        val alarms = BmsAlarms.fromBitmask(rawErrorBitmask)

        // 11. Balancing Current
        val balancingCurrent = getInt16LE(frame, 138 + offset) * 0.001f

        return JkBmsTelemetry(
            totalVoltage = totalVoltage,
            current = current,
            power = power,
            stateOfCharge = soc,
            remainingCapacity = remainingCapacity,
            totalCapacity = totalCapacity,
            cycleCount = cycleCount,
            cycleCapacity = cycleCapacity,
            upTimeSeconds = upTime,
            protocolVersion = protocolVersion,
            cells = activeCells,
            temperatures = temperatures,
            switchState = switchState,
            alarms = alarms,
            deltaCellVoltage = deltaV,
            averageCellVoltage = avgV,
            minCellVoltage = safeMinV,
            maxCellVoltage = safeMaxV,
            minCellIndex = minIndex,
            maxCellIndex = maxIndex,
            stateOfHealth = soh,
            balancingCurrent = balancingCurrent
        )
    }

    /**
     * Parses a Frame 0x03 (Device Info / Metadata) into a [JkDeviceInfo] object.
     *
     * @param frame Raw byte array of at least 300 bytes (or at least containing up to metadata fields).
     * @param validateCrc If true, performs checksum validation before parsing.
     * @return Decoded [JkDeviceInfo] if valid Frame 0x03, null otherwise.
     */
    fun parseDeviceInfo(frame: ByteArray, validateCrc: Boolean = true): JkDeviceInfo? {
        if (frame.size < 102) {
            return null
        }

        // 1. Verify preamble (0x55 0xAA 0xEB 0x90)
        if (frame[0] != PREAMBLE[0] || frame[1] != PREAMBLE[1] ||
            frame[2] != PREAMBLE[2] || frame[3] != PREAMBLE[3]
        ) {
            return null
        }

        // 2. Validate CRC if requested (if full frame is present)
        if (validateCrc && frame.size >= MIN_FRAME_SIZE) {
            val checkLength = minOf(frame.size, MIN_FRAME_SIZE)
            if (!JkChecksum.validate(frame, 0, checkLength)) {
                return null
            }
        }

        // 3. Inspect Frame Type at byte 4 (Must be 0x03 DEVICE_INFO)
        val frameType = JkFrameType.fromByte(frame[4])
        if (frameType != JkFrameType.DEVICE_INFO && frame[4] != 0x03.toByte()) {
            return null
        }

        val vendorId = getString(frame, 6, 16)
        val hardwareVersion = getString(frame, 22, 8)
        val softwareVersion = getString(frame, 30, 8)
        val uptimeSeconds = getUint32LE(frame, 38)
        val deviceName = getString(frame, 46, 16)
        val passcode = getString(frame, 62, 16)
        val manufacturingDate = getString(frame, 78, 8)
        val serialNumber = getString(frame, 86, 16)

        return JkDeviceInfo(
            vendorId = vendorId,
            hardwareVersion = hardwareVersion,
            softwareVersion = softwareVersion,
            uptimeSeconds = uptimeSeconds,
            deviceName = deviceName,
            passcode = passcode,
            manufacturingDate = manufacturingDate,
            serialNumber = serialNumber
        )
    }

    private fun getString(data: ByteArray, offset: Int, length: Int): String {
        if (offset < 0 || offset >= data.size) return ""
        val actualLength = minOf(length, data.size - offset)
        if (actualLength <= 0) return ""

        var end = 0
        while (end < actualLength && data[offset + end] != 0.toByte()) {
            end++
        }
        return String(data, offset, end, Charsets.UTF_8).trim()
    }

    private fun getUint8(data: ByteArray, index: Int): Int {
        if (index < 0 || index >= data.size) return 0
        return data[index].toInt() and 0xFF
    }

    private fun getInt16LE(data: ByteArray, index: Int): Short {
        if (index < 0 || index + 1 >= data.size) return 0
        val b0 = data[index].toInt() and 0xFF
        val b1 = data[index + 1].toInt() and 0xFF
        return ((b1 shl 8) or b0).toShort()
    }

    private fun getUint16LE(data: ByteArray, index: Int): Int {
        if (index < 0 || index + 1 >= data.size) return 0
        val b0 = data[index].toInt() and 0xFF
        val b1 = data[index + 1].toInt() and 0xFF
        return (b1 shl 8) or b0
    }

    private fun getInt32LE(data: ByteArray, index: Int): Int {
        if (index < 0 || index + 3 >= data.size) return 0
        val b0 = data[index].toInt() and 0xFF
        val b1 = data[index + 1].toInt() and 0xFF
        val b2 = data[index + 2].toInt() and 0xFF
        val b3 = data[index + 3].toInt() and 0xFF
        return (b3 shl 24) or (b2 shl 16) or (b1 shl 8) or b0
    }

    private fun getUint32LE(data: ByteArray, index: Int): Long {
        return getInt32LE(data, index).toLong() and 0xFFFFFFFFL
    }

    /**
     * Parses an incoming BLE response frame to determine the result of an authentication
     * or handshake attempt.
     *
     * @param bytes Raw byte array received from characteristic.
     * @return [AuthResult.AuthSuccess], [AuthResult.AuthFailed], or [AuthResult.InvalidFrame].
     */
    fun parseAuthResponse(bytes: ByteArray): AuthResult {
        if (bytes.size < 4) {
            return AuthResult.InvalidFrame
        }

        // 1. Validate header: RX preamble (0x55 0xAA 0xEB 0x90) or TX preamble (0xAA 0x55 0x90 0xEB)
        val isRxPreamble = bytes[0] == PREAMBLE[0] && bytes[1] == PREAMBLE[1] &&
                bytes[2] == PREAMBLE[2] && bytes[3] == PREAMBLE[3]
        val isTxPreamble = bytes[0] == 0xAA.toByte() && bytes[1] == 0x55.toByte() &&
                bytes[2] == 0x90.toByte() && bytes[3] == 0xEB.toByte()

        if (!isRxPreamble && !isTxPreamble) {
            return AuthResult.InvalidFrame
        }

        // 2. RX telemetry preamble (0x55 0xAA 0xEB 0x90)
        if (isRxPreamble) {
            if (bytes.size == 4) {
                return AuthResult.AuthSuccess
            }
            val commandOrVer = bytes[4]
            if (commandOrVer != JkCommandBuilder.COMMAND_AUTH_PASSWORD &&
                commandOrVer != JkCommandBuilder.COMMAND_MODIFY_PASSWORD
            ) {
                return AuthResult.AuthSuccess
            }
        }

        // 3. Inspect command code at byte 4
        if (bytes.size >= 5) {
            val command = bytes[4]
            if (command == JkCommandBuilder.COMMAND_AUTH_PASSWORD ||
                command == JkCommandBuilder.COMMAND_MODIFY_PASSWORD
            ) {
                // If frame has status code at index 6 (length at 5, status at 6)
                if (bytes.size >= 7) {
                    val statusCode = bytes[6].toInt() and 0xFF
                    return if (statusCode == 0 || statusCode == 1) {
                        AuthResult.AuthSuccess
                    } else {
                        AuthResult.AuthFailed(code = statusCode, reason = "Invalid BMS Password")
                    }
                }
                // If frame has status code at index 5 (shorter ack/nack format)
                if (bytes.size >= 6) {
                    val statusCode = bytes[5].toInt() and 0xFF
                    return if (statusCode == 0 || statusCode == 1 || statusCode == 4) {
                        AuthResult.AuthSuccess
                    } else if (statusCode == 2 || statusCode == 0xFF) {
                        AuthResult.AuthFailed(code = statusCode, reason = "Invalid BMS Password")
                    } else {
                        AuthResult.AuthSuccess
                    }
                }
                return AuthResult.AuthSuccess
            } else if (command == 0x01.toByte() || command == 0x02.toByte() || command == 0x03.toByte()) {
                return AuthResult.AuthSuccess
            }
        }

        return AuthResult.AuthSuccess
    }
}
