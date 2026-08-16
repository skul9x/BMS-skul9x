package com.example.bms_skul9x.data.mock

import com.example.bms_skul9x.data.protocol.JkChecksum
import com.example.bms_skul9x.data.protocol.JkCommandBuilder
import com.example.bms_skul9x.data.protocol.model.JkProtocolVersion
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlin.math.sin

/**
 * Built-in Virtual JK-BMS Simulation Engine.
 *
 * Synthesizes authentic 300-byte binary JK02 / JK04 telemetry response frames
 * with dynamic 16S/24S/32S cell voltages, fluctuating charging currents,
 * realistic temperature oscillations, active cell balancing, and switch state transitions.
 *
 * Supports chunking into 20-byte / 128-byte packets to accurately simulate real BLE MTU fragmentation.
 */
class MockJkBmsEngine(
    var protocolVersion: JkProtocolVersion = JkProtocolVersion.JK02_24S,
    var cellCount: Int = 16,
    var baseCellVoltageMv: Int = 3320,
    var baseCurrentMa: Int = 12500,
    var baseMosTempDeci: Short = 345,
    var baseBatteryTemp1Deci: Short = 252,
    var baseBatteryTemp2Deci: Short = 248,
    var stateOfCharge: Int = 85,
    var totalCapacityMah: Long = 100_000L,
    var remainingCapacityMah: Long = 85_000L,
    var cycleCount: Long = 42L,
    var cycleCapacityMah: Long = 4_200_000L,
    var chargeMos: Boolean = true,
    var dischargeMos: Boolean = true,
    var balancer: Boolean = true,
    var errorBitmask: Long = 0L,
    var stateOfHealth: Int = 99,
    var currentPassword: String = "1234",
    var isOpenFirmware: Boolean = false
) {

    companion object {
        const val DEMO_MAC_ADDRESS = "00:11:22:33:44:55"
        const val DEMO_DEVICE_NAME = "JK-B2A24S (Virtual 16S Simulator)"
        const val FRAME_SIZE = 300
        const val DEFAULT_CHUNK_SIZE = 20

        private val PREAMBLE = byteArrayOf(0x55.toByte(), 0xAA.toByte(), 0xEB.toByte(), 0x90.toByte())

        /**
         * Singleton helper for instant frame synthesis.
         */
        val defaultInstance = MockJkBmsEngine()
    }

    private var internalStep = 0

    /**
     * Synthesizes a realistic 300-byte JK-BMS binary response frame.
     *
     * @param step Monotonically increasing tick/counter for time-dependent fluctuations.
     * @return 300-byte frame compliant with JK binary protocol specification.
     */
    fun generateFrame(step: Int = internalStep++): ByteArray {
        val frame = ByteArray(FRAME_SIZE)

        // 1. Preamble (0x55 0xAA 0xEB 0x90)
        frame[0] = PREAMBLE[0]
        frame[1] = PREAMBLE[1]
        frame[2] = PREAMBLE[2]
        frame[3] = PREAMBLE[3]

        // 2. Protocol byte & Frame Counter
        frame[4] = protocolVersion.byteValue
        frame[5] = (step and 0xFF).toByte()

        val offset = protocolVersion.offsetShift
        val maxCells = when (protocolVersion) {
            JkProtocolVersion.JK02_32S -> 32
            else -> 24
        }

        // 3. Dynamic Cell Voltages & Balancing computation
        val effectiveCellCount = cellCount.coerceIn(1, maxCells)
        var totalVoltageMv = 0L
        var maxMv = Int.MIN_VALUE
        var maxCellIndex = 0

        for (i in 0 until effectiveCellCount) {
            // Subtle harmonic oscillation + per-cell delta for realistic variance (3.310V - 3.335V)
            val staticDelta = ((i * 37) % 25) - 12 // -12 to +12 mV
            val dynamicWave = (sin((step + i * 0.5) * 0.3) * 6.0).toInt() // -6 to +6 mV
            val cellVoltageMv = (baseCellVoltageMv + staticDelta + dynamicWave).coerceAtLeast(2500)

            val cellOffset = 6 + (i * 2)
            writeUint16LE(frame, cellOffset, cellVoltageMv)

            // Cell Internal Resistance (~0.8 to 1.2 mOhm)
            val resistanceMOhms = 1 // 1 mOhm -> 0.001 Ohm
            val resistanceOffset = 64 + offset + (i * 2)
            if (resistanceOffset + 1 < FRAME_SIZE) {
                writeUint16LE(frame, resistanceOffset, resistanceMOhms)
            }

            totalVoltageMv += cellVoltageMv

            if (cellVoltageMv > maxMv) {
                maxMv = cellVoltageMv
                maxCellIndex = i + 1
            }
        }

        // Zero out unused cell slots
        for (i in effectiveCellCount until maxCells) {
            val cellOffset = 6 + (i * 2)
            writeUint16LE(frame, cellOffset, 0)
            val resistanceOffset = 64 + offset + (i * 2)
            if (resistanceOffset + 1 < FRAME_SIZE) {
                writeUint16LE(frame, resistanceOffset, 0)
            }
        }

        // Active Balancer Bitmap: balancing the cell with highest voltage if balancer is ON
        val balancingBitmap = if (balancer && maxCellIndex > 0) {
            1L shl (maxCellIndex - 1)
        } else {
            0L
        }
        val balancingCurrentMa = if (balancer && maxCellIndex > 0) 1200 else 0 // 1.2A active balancing current

        // 4. MOS & Battery Temperatures with subtle fluctuations
        val tempWave = (sin(step * 0.1) * 5.0).toInt()
        val mosTemp = (baseMosTempDeci + tempWave).toShort()
        val batteryTemp1 = (baseBatteryTemp1Deci + (tempWave / 2)).toShort()
        val batteryTemp2 = (baseBatteryTemp2Deci + (tempWave / 2)).toShort()

        writeInt16LE(frame, 112 + offset, mosTemp)
        writeInt16LE(frame, 130 + offset, batteryTemp1)
        writeInt16LE(frame, 132 + offset, batteryTemp2)

        // 5. Total Voltage (118 + offset, 4 bytes uint32 LE)
        writeUint32LE(frame, 118 + offset, totalVoltageMv)

        // 6. Current (126 + offset, 4 bytes int32 LE)
        val currentMa = when {
            chargeMos && dischargeMos -> {
                val currentNoise = (sin(step * 0.2) * 300).toInt()
                baseCurrentMa + currentNoise
            }
            !chargeMos && dischargeMos -> -5000 // Discharging 5A
            chargeMos && !dischargeMos -> 8000 // Charging only 8A
            else -> 0 // All MOS off
        }
        writeInt32LE(frame, 126 + offset, currentMa)

        // 7. Error Bitmask & Alarms (134 + offset, 4 bytes uint32 LE)
        writeUint32LE(frame, 134 + offset, errorBitmask)

        // 8. Balancing Bitmap & Balancing Current (138 + offset)
        writeUint32LE(frame, 138 + offset, balancingBitmap)

        // 9. State of Charge (141 + offset, 1 byte uint8)
        frame[141 + offset] = stateOfCharge.coerceIn(0, 100).toByte()

        // 10. Remaining & Total Capacity (142 + offset, 146 + offset)
        writeUint32LE(frame, 142 + offset, remainingCapacityMah)
        writeUint32LE(frame, 146 + offset, totalCapacityMah)

        // 11. Cycle Count & Cycle Capacity (150 + offset, 154 + offset)
        writeUint32LE(frame, 150 + offset, cycleCount)
        writeUint32LE(frame, 154 + offset, cycleCapacityMah)

        // 12. State of Health (158 + offset, 1 byte uint8)
        frame[158 + offset] = stateOfHealth.coerceIn(0, 100).toByte()

        // 13. Up Time (162 + offset, 4 bytes uint32 LE in seconds)
        val upTimeSeconds = 3600L + step.toLong()
        writeUint32LE(frame, 162 + offset, upTimeSeconds)

        // 14. Switch States
        frame[166 + offset] = if (chargeMos) 0x01 else 0x00
        frame[167 + offset] = if (dischargeMos) 0x01 else 0x00
        frame[168 + offset] = 0x00 // Precharge
        frame[169 + offset] = if (balancer) 0x01 else 0x00
        frame[183 + offset] = 0x00 // Heating

        // 15. Checksum (Modulo-256 additive checksum at index 299)
        frame[299] = JkChecksum.calculate(frame, 0, 299)

        return frame
    }

    /**
     * Splits a 300-byte frame into chunks simulating BLE MTU fragmentation (e.g. 20 bytes each).
     *
     * @param frame Full 300-byte frame.
     * @param chunkSize Size of each chunk in bytes (default 20).
     * @return List of byte arrays representing incoming BLE packets.
     */
    fun chunkFrame(frame: ByteArray, chunkSize: Int = DEFAULT_CHUNK_SIZE): List<ByteArray> {
        require(chunkSize > 0) { "Chunk size must be greater than 0" }
        val chunks = mutableListOf<ByteArray>()
        var offset = 0
        while (offset < frame.size) {
            val length = minOf(chunkSize, frame.size - offset)
            val chunk = ByteArray(length)
            System.arraycopy(frame, offset, chunk, 0, length)
            chunks.add(chunk)
            offset += length
        }
        return chunks
    }

    /**
     * Creates a reactive stream emitting chunked BLE packets at the specified polling interval.
     *
     * @param intervalMs Delay between consecutive full frame generations.
     * @param chunkSize Size of each BLE MTU chunk in bytes.
     * @param interChunkDelayMs Small delay between individual chunks of the same frame.
     */
    fun createChunkStream(
        intervalMs: Long = 1000L,
        chunkSize: Int = DEFAULT_CHUNK_SIZE,
        interChunkDelayMs: Long = 2L
    ): Flow<ByteArray> = flow {
        var step = 0
        while (true) {
            val frame = generateFrame(step++)
            val chunks = chunkFrame(frame, chunkSize)
            for (chunk in chunks) {
                emit(chunk)
                if (interChunkDelayMs > 0) {
                    delay(interChunkDelayMs)
                }
            }
            delay(intervalMs)
        }
    }

    private fun writeUint16LE(data: ByteArray, index: Int, value: Int) {
        if (index + 1 >= data.size) return
        data[index] = (value and 0xFF).toByte()
        data[index + 1] = ((value shr 8) and 0xFF).toByte()
    }

    private fun writeInt16LE(data: ByteArray, index: Int, value: Short) {
        writeUint16LE(data, index, value.toInt())
    }

    private fun writeUint32LE(data: ByteArray, index: Int, value: Long) {
        if (index + 3 >= data.size) return
        data[index] = (value and 0xFF).toByte()
        data[index + 1] = ((value shr 8) and 0xFF).toByte()
        data[index + 2] = ((value shr 16) and 0xFF).toByte()
        data[index + 3] = ((value shr 24) and 0xFF).toByte()
    }

    private fun writeInt32LE(data: ByteArray, index: Int, value: Int) {
        writeUint32LE(data, index, value.toLong())
    }

    /**
     * Processes incoming BLE command frames (such as auth 0x05, password modify 0x06,
     * switch toggles, telemetry queries) simulating hardware responses.
     */
    fun processIncomingCommand(frame: ByteArray): Result<Unit> {
        if (frame.size < JkCommandBuilder.FRAME_SIZE) {
            return Result.failure(IllegalArgumentException("Frame too short"))
        }

        // Validate Preamble (0xAA 0x55 0x90 0xEB)
        if (frame[0] != 0xAA.toByte() || frame[1] != 0x55.toByte() ||
            frame[2] != 0x90.toByte() || frame[3] != 0xEB.toByte()
        ) {
            return Result.failure(IllegalArgumentException("Invalid command frame preamble"))
        }

        // Validate Checksum
        val calculatedCrc = JkChecksum.calculate(frame, 0, frame.size - 1)
        if (frame[frame.size - 1] != calculatedCrc) {
            return Result.failure(IllegalArgumentException("Invalid command frame checksum"))
        }

        val cmd = frame[4]
        val len = frame[5].toInt() and 0xFF

        return when (cmd) {
            JkCommandBuilder.COMMAND_AUTH_PASSWORD -> {
                if (isOpenFirmware) {
                    Result.success(Unit)
                } else {
                    val pwdBytes = frame.copyOfRange(6, 6 + len)
                    val incomingPassword = String(pwdBytes, Charsets.US_ASCII)
                    if (incomingPassword == currentPassword) {
                        Result.success(Unit)
                    } else {
                        Result.failure(IllegalArgumentException("Invalid BMS Password"))
                    }
                }
            }
            JkCommandBuilder.COMMAND_MODIFY_PASSWORD -> {
                val payload = frame.copyOfRange(6, 6 + len)
                val fullStr = String(payload, Charsets.US_ASCII)
                if (fullStr.startsWith(currentPassword)) {
                    val newPwd = fullStr.substring(currentPassword.length)
                    if (newPwd.isNotEmpty()) {
                        currentPassword = newPwd
                        Result.success(Unit)
                    } else {
                        Result.failure(IllegalArgumentException("New password cannot be empty"))
                    }
                } else {
                    Result.failure(IllegalArgumentException("Invalid BMS Password"))
                }
            }
            JkCommandBuilder.COMMAND_CHARGE_MOS -> {
                val enable = frame[6].toInt() != 0
                chargeMos = enable
                Result.success(Unit)
            }
            JkCommandBuilder.COMMAND_DISCHARGE_MOS -> {
                val enable = frame[6].toInt() != 0
                dischargeMos = enable
                Result.success(Unit)
            }
            JkCommandBuilder.COMMAND_BALANCER -> {
                val enable = frame[6].toInt() != 0
                balancer = enable
                Result.success(Unit)
            }
            JkCommandBuilder.COMMAND_CELL_INFO, JkCommandBuilder.COMMAND_DEVICE_INFO -> {
                Result.success(Unit)
            }
            else -> {
                Result.success(Unit)
            }
        }
    }
}
