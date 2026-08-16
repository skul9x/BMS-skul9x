package com.example.bms_skul9x.data.protocol

import com.example.bms_skul9x.data.protocol.model.AuthResult
import com.example.bms_skul9x.data.protocol.model.BmsAlarms
import com.example.bms_skul9x.data.protocol.model.BmsSwitchState
import com.example.bms_skul9x.data.protocol.model.CellVoltage
import com.example.bms_skul9x.data.protocol.model.JkBmsTelemetry
import com.example.bms_skul9x.data.protocol.model.JkProtocolVersion
import com.example.bms_skul9x.data.protocol.model.TemperatureData

/**
 * High-performance binary frame parser for Jikong (JK) BMS telemetry responses.
 *
 * Implements protocol version auto-detection (JK04, JK02_24S, JK02_32S) and
 * dynamic offset calculation (+32 bytes for JK02_32S).
 *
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
     * @return Decoded [JkBmsTelemetry] or null if frame is corrupt, invalid, or too short.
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

        // 3. Detect Protocol Version & Calculate Dynamic Offset Shift
        val protocolVersion = JkProtocolVersion.fromByte(frame[4])
        val offset = protocolVersion.offsetShift

        // 4. Decode Cells (Voltage, Resistance, Min/Max/Avg/Delta)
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

            if (voltage > 0.0f) {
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
            .filter { it.voltage > 0.0f }
            .ifEmpty { rawCells }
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

        // 5. Decode Temperatures (MOS, Battery 1, Battery 2)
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

        // 6. Decode Total Voltage & Current & Power
        val totalVoltage = getUint32LE(frame, 118 + offset) * 0.001f
        val current = getInt32LE(frame, 126 + offset) * 0.001f
        val power = totalVoltage * current

        // 7. Decode Capacities & Cycles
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

        // 8. Decode Switch States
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

        // 9. Decode Error Bitmask & Alarms
        val rawErrorBitmask = when (protocolVersion) {
            JkProtocolVersion.JK02_32S -> getUint32LE(frame, 134 + offset)
            else -> {
                val b32 = getUint32LE(frame, 134 + offset)
                if (b32 != 0L) b32 else getUint16LE(frame, 136 + offset).toLong()
            }
        }
        val alarms = BmsAlarms.fromBitmask(rawErrorBitmask)

        // 10. Balancing Current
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

        // 1. Full telemetry frame indicates device is streaming telemetry data (open firmware fallback)
        if (bytes.size >= MIN_FRAME_SIZE &&
            bytes[0] == PREAMBLE[0] && bytes[1] == PREAMBLE[1] &&
            bytes[2] == PREAMBLE[2] && bytes[3] == PREAMBLE[3]
        ) {
            return AuthResult.AuthSuccess
        }

        // 2. Validate header: RX preamble (0x55 0xAA 0xEB 0x90) or TX preamble (0xAA 0x55 0x90 0xEB)
        val isRxPreamble = bytes[0] == PREAMBLE[0] && bytes[1] == PREAMBLE[1] &&
                bytes[2] == PREAMBLE[2] && bytes[3] == PREAMBLE[3]
        val isTxPreamble = bytes[0] == 0xAA.toByte() && bytes[1] == 0x55.toByte() &&
                bytes[2] == 0x90.toByte() && bytes[3] == 0xEB.toByte()

        if (!isRxPreamble && !isTxPreamble) {
            return AuthResult.InvalidFrame
        }

        // 3. Inspect command code at byte 4
        if (bytes.size >= 5) {
            val command = bytes[4]
            if (command == JkCommandBuilder.COMMAND_AUTH_PASSWORD ||
                command == JkCommandBuilder.COMMAND_MODIFY_PASSWORD
            ) {
                // If frame has status code
                if (bytes.size >= 7) {
                    val statusCode = bytes[6].toInt() and 0xFF
                    return if (statusCode == 0 || statusCode == 1) {
                        AuthResult.AuthSuccess
                    } else {
                        AuthResult.AuthFailed(code = statusCode, reason = "Invalid BMS Password")
                    }
                }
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
