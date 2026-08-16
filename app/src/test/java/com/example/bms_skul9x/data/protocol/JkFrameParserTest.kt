package com.example.bms_skul9x.data.protocol

import com.example.bms_skul9x.data.protocol.model.JkProtocolVersion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class JkFrameParserTest {

    private fun buildFrameHelper(
        protocolByte: Byte = 0x02,
        offsetShiftOverride: Int = 32,
        cellVoltagesMv: List<Int> = listOf(3300, 3310, 3290, 3305),
        totalVoltageMv: Long = 13205L,
        currentMa: Int = 5000,
        mosTempDeci: Short = 350,
        batteryTemp1Deci: Short = 250,
        batteryTemp2Deci: Short = 245,
        socPercent: Int = 85,
        remainingCapacityMah: Long = 85000L,
        totalCapacityMah: Long = 100000L,
        cycleCount: Long = 42L,
        cycleCapacityMah: Long = 4200000L,
        upTimeSec: Long = 3600L,
        chargeMos: Boolean = true,
        dischargeMos: Boolean = true,
        balancer: Boolean = true,
        errorBitmask: Long = 0L,
        balancingBitmap: Long = 0b0010L // Cell 2 balancing
    ): ByteArray {
        val frame = ByteArray(300)
        // Preamble
        frame[0] = 0x55.toByte()
        frame[1] = 0xAA.toByte()
        frame[2] = 0xEB.toByte()
        frame[3] = 0x90.toByte()
        frame[4] = protocolByte
        frame[5] = 0x01 // Frame counter

        val offset = offsetShiftOverride

        // Cell Voltages (6 + i*2)
        for (i in cellVoltagesMv.indices) {
            val mv = cellVoltagesMv[i]
            frame[6 + i * 2] = (mv and 0xFF).toByte()
            frame[6 + i * 2 + 1] = ((mv shr 8) and 0xFF).toByte()
        }

        // MOS Temp (112 + offset for JK02_32S or 112+offset/134+offset for 24S)
        frame[112 + offset] = (mosTempDeci.toInt() and 0xFF).toByte()
        frame[112 + offset + 1] = ((mosTempDeci.toInt() shr 8) and 0xFF).toByte()

        // Battery Temp 1 & 2 at 130 + offset & 132 + offset
        frame[130 + offset] = (batteryTemp1Deci.toInt() and 0xFF).toByte()
        frame[130 + offset + 1] = ((batteryTemp1Deci.toInt() shr 8) and 0xFF).toByte()

        frame[132 + offset] = (batteryTemp2Deci.toInt() and 0xFF).toByte()
        frame[132 + offset + 1] = ((batteryTemp2Deci.toInt() shr 8) and 0xFF).toByte()

        // Total Voltage (118 + offset, 4 bytes uint32 LE)
        frame[118 + offset] = (totalVoltageMv and 0xFF).toByte()
        frame[118 + offset + 1] = ((totalVoltageMv shr 8) and 0xFF).toByte()
        frame[118 + offset + 2] = ((totalVoltageMv shr 16) and 0xFF).toByte()
        frame[118 + offset + 3] = ((totalVoltageMv shr 24) and 0xFF).toByte()

        // Current (126 + offset, 4 bytes int32 LE)
        frame[126 + offset] = (currentMa and 0xFF).toByte()
        frame[126 + offset + 1] = ((currentMa shr 8) and 0xFF).toByte()
        frame[126 + offset + 2] = ((currentMa shr 16) and 0xFF).toByte()
        frame[126 + offset + 3] = ((currentMa shr 24) and 0xFF).toByte()

        // Error Bitmask (134 + offset, 4 bytes uint32 LE)
        frame[134 + offset] = (errorBitmask and 0xFF).toByte()
        frame[134 + offset + 1] = ((errorBitmask shr 8) and 0xFF).toByte()
        frame[134 + offset + 2] = ((errorBitmask shr 16) and 0xFF).toByte()
        frame[134 + offset + 3] = ((errorBitmask shr 24) and 0xFF).toByte()

        // Balancing Bitmap (138 + offset, 4 bytes uint32 LE)
        frame[138 + offset] = (balancingBitmap and 0xFF).toByte()
        frame[138 + offset + 1] = ((balancingBitmap shr 8) and 0xFF).toByte()
        frame[138 + offset + 2] = ((balancingBitmap shr 16) and 0xFF).toByte()
        frame[138 + offset + 3] = ((balancingBitmap shr 24) and 0xFF).toByte()

        // SoC (141 + offset, 1 byte uint8)
        frame[141 + offset] = socPercent.toByte()

        // Remaining Capacity (142 + offset, 4 bytes uint32 LE)
        frame[142 + offset] = (remainingCapacityMah and 0xFF).toByte()
        frame[142 + offset + 1] = ((remainingCapacityMah shr 8) and 0xFF).toByte()
        frame[142 + offset + 2] = ((remainingCapacityMah shr 16) and 0xFF).toByte()
        frame[142 + offset + 3] = ((remainingCapacityMah shr 24) and 0xFF).toByte()

        // Total Capacity (146 + offset, 4 bytes uint32 LE)
        frame[146 + offset] = (totalCapacityMah and 0xFF).toByte()
        frame[146 + offset + 1] = ((totalCapacityMah shr 8) and 0xFF).toByte()
        frame[146 + offset + 2] = ((totalCapacityMah shr 16) and 0xFF).toByte()
        frame[146 + offset + 3] = ((totalCapacityMah shr 24) and 0xFF).toByte()

        // Cycle Count (150 + offset, 4 bytes uint32 LE)
        frame[150 + offset] = (cycleCount and 0xFF).toByte()
        frame[150 + offset + 1] = ((cycleCount shr 8) and 0xFF).toByte()
        frame[150 + offset + 2] = ((cycleCount shr 16) and 0xFF).toByte()
        frame[150 + offset + 3] = ((cycleCount shr 24) and 0xFF).toByte()

        // Cycle Capacity (154 + offset, 4 bytes uint32 LE)
        frame[154 + offset] = (cycleCapacityMah and 0xFF).toByte()
        frame[154 + offset + 1] = ((cycleCapacityMah shr 8) and 0xFF).toByte()
        frame[154 + offset + 2] = ((cycleCapacityMah shr 16) and 0xFF).toByte()
        frame[154 + offset + 3] = ((cycleCapacityMah shr 24) and 0xFF).toByte()

        // Up Time (162 + offset, 4 bytes uint32 LE)
        frame[162 + offset] = (upTimeSec and 0xFF).toByte()
        frame[162 + offset + 1] = ((upTimeSec shr 8) and 0xFF).toByte()
        frame[162 + offset + 2] = ((upTimeSec shr 16) and 0xFF).toByte()
        frame[162 + offset + 3] = ((upTimeSec shr 24) and 0xFF).toByte()

        // Switch States
        frame[166 + offset] = if (chargeMos) 0x01 else 0x00
        frame[167 + offset] = if (dischargeMos) 0x01 else 0x00
        frame[169 + offset] = if (balancer) 0x01 else 0x00

        // CRC
        frame[299] = JkChecksum.calculate(frame, 0, 299)
        return frame
    }

    @Test
    fun `ignores non-telemetry frame types 0x01 Settings and 0x03 DeviceInfo`() {
        val frameSettings = buildFrameHelper(protocolByte = 0x01)
        val telemetrySettings = JkFrameParser.parse(frameSettings)
        assertNull(telemetrySettings)

        val frameDeviceInfo = buildFrameHelper(protocolByte = 0x03)
        val telemetryDeviceInfo = JkFrameParser.parse(frameDeviceInfo)
        assertNull(telemetryDeviceInfo)
    }

    @Test
    fun `parses Cell Info frame 0x02 successfully`() {
        val frameJk02 = buildFrameHelper(protocolByte = 0x02, offsetShiftOverride = 32)
        val telemetry = JkFrameParser.parse(frameJk02)
        assertNotNull(telemetry)
        assertEquals(85, telemetry!!.stateOfCharge)
        assertEquals(13.205f, telemetry.totalVoltage, 0.001f)
    }

    @Test
    fun `verifies JK02_32S dynamic offset (+32 bytes) produces correct field values`() {
        val frame = buildFrameHelper(
            protocolByte = 0x02,
            offsetShiftOverride = 32,
            cellVoltagesMv = (1..32).map { 3300 + it },
            totalVoltageMv = 106128L, // 106.128 V
            currentMa = 12500,        // 12.500 A
            mosTempDeci = 425,        // 42.5 °C
            batteryTemp1Deci = 280,   // 28.0 °C
            batteryTemp2Deci = 275,   // 27.5 °C
            socPercent = 92,
            remainingCapacityMah = 92000L, // 92.000 Ah
            totalCapacityMah = 100000L,    // 100.000 Ah
            cycleCount = 15L,
            upTimeSec = 7200L
        )

        val telemetry = JkFrameParser.parse(frame)
        assertNotNull(telemetry)
        assertEquals(JkProtocolVersion.JK02_32S, telemetry!!.protocolVersion)
        assertEquals(106.128f, telemetry.totalVoltage, 0.001f)
        assertEquals(12.5f, telemetry.current, 0.001f)
        assertEquals(106.128f * 12.5f, telemetry.power, 0.01f)
        assertEquals(42.5f, telemetry.temperatures.mosTemp, 0.01f)
        assertEquals(28.0f, telemetry.temperatures.batteryTemp1, 0.01f)
        assertEquals(27.5f, telemetry.temperatures.batteryTemp2, 0.01f)
        assertEquals(92, telemetry.stateOfCharge)
        assertEquals(92.0f, telemetry.remainingCapacity, 0.01f)
        assertEquals(100.0f, telemetry.totalCapacity, 0.01f)
        assertEquals(15L, telemetry.cycleCount)
        assertEquals(7200L, telemetry.upTimeSeconds)

        // Verify 32 cells decoded
        assertEquals(32, telemetry.cells.size)
        assertEquals(3.301f, telemetry.cells[0].voltage, 0.001f)
        assertEquals(3.332f, telemetry.cells[31].voltage, 0.001f)
        assertEquals(1, telemetry.minCellIndex)
        assertEquals(32, telemetry.maxCellIndex)
    }

    @Test
    fun `decodes positive charging current and negative discharging current correctly`() {
        // Charging (+20.5A)
        val chargingFrame = buildFrameHelper(currentMa = 20500, totalVoltageMv = 53000L)
        val chargingTelemetry = JkFrameParser.parse(chargingFrame)
        assertNotNull(chargingTelemetry)
        assertEquals(20.5f, chargingTelemetry!!.current, 0.001f)
        assertTrue(chargingTelemetry.power > 0)

        // Discharging (-35.25A)
        val dischargingFrame = buildFrameHelper(currentMa = -35250, totalVoltageMv = 51000L)
        val dischargingTelemetry = JkFrameParser.parse(dischargingFrame)
        assertNotNull(dischargingTelemetry)
        assertEquals(-35.25f, dischargingTelemetry!!.current, 0.001f)
        assertTrue(dischargingTelemetry.power < 0)
    }

    @Test
    fun `parses individual cell balancing flags correctly`() {
        // Cell 2 balancing (0b0010)
        val frame = buildFrameHelper(
            cellVoltagesMv = listOf(3300, 3350, 3290, 3300),
            balancingBitmap = 0b0010L
        )
        val telemetry = JkFrameParser.parse(frame)
        assertNotNull(telemetry)
        assertFalse(telemetry!!.cells[0].isBalancing)
        assertTrue(telemetry.cells[1].isBalancing)
        assertFalse(telemetry.cells[2].isBalancing)
        assertFalse(telemetry.cells[3].isBalancing)
    }

    @Test
    fun `calculates average, delta, min, max voltages and identifies index properly`() {
        val frame = buildFrameHelper(
            cellVoltagesMv = listOf(3300, 3400, 3200, 3350)
        )
        val telemetry = JkFrameParser.parse(frame)
        assertNotNull(telemetry)
        assertEquals(3.200f, telemetry!!.minCellVoltage, 0.001f)
        assertEquals(3.400f, telemetry.maxCellVoltage, 0.001f)
        assertEquals(3, telemetry.minCellIndex) // 1-indexed, cell 3 is 3200
        assertEquals(2, telemetry.maxCellIndex) // 1-indexed, cell 2 is 3400
        assertEquals(0.200f, telemetry.deltaCellVoltage, 0.001f)
        assertEquals(3.3125f, telemetry.averageCellVoltage, 0.001f)

        // Cell isMin/isMax flags
        assertTrue(telemetry.cells[2].isMinCell)
        assertTrue(telemetry.cells[1].isMaxCell)
        assertFalse(telemetry.cells[0].isMinCell)
        assertFalse(telemetry.cells[0].isMaxCell)
    }

    @Test
    fun `decodes all hardware switch states correctly`() {
        val frameAllOn = buildFrameHelper(chargeMos = true, dischargeMos = true, balancer = true)
        val teleAllOn = JkFrameParser.parse(frameAllOn)
        assertNotNull(teleAllOn)
        assertTrue(teleAllOn!!.switchState.chargeMos)
        assertTrue(teleAllOn.switchState.dischargeMos)
        assertTrue(teleAllOn.switchState.balancer)

        val frameAllOff = buildFrameHelper(chargeMos = false, dischargeMos = false, balancer = false)
        val teleAllOff = JkFrameParser.parse(frameAllOff)
        assertNotNull(teleAllOff)
        assertFalse(teleAllOff!!.switchState.chargeMos)
        assertFalse(teleAllOff.switchState.dischargeMos)
        assertFalse(teleAllOff.switchState.balancer)
    }

    @Test
    fun `decodes multiple protection alarm bitmasks accurately`() {
        // Pack Overvoltage (Bit 2) + Discharge Overcurrent (Bit 6)
        val bitmask = (1L shl 2) or (1L shl 6)
        val frame = buildFrameHelper(errorBitmask = bitmask)
        val telemetry = JkFrameParser.parse(frame)

        assertNotNull(telemetry)
        assertTrue(telemetry!!.alarms.packOvervoltage)
        assertTrue(telemetry.alarms.dischargeOvercurrent)
        assertFalse(telemetry.alarms.cellOvervoltage)
        assertFalse(telemetry.alarms.dischargeOvertemp)
        assertTrue(telemetry.alarms.hasAlarm)
        assertEquals(2, telemetry.alarms.activeAlarmList().size)
    }

    @Test
    fun `rejects corrupted frame with bad CRC`() {
        val frame = buildFrameHelper()
        frame[299] = (frame[299].toInt() xor 0xFF).toByte() // Invert checksum

        val telemetry = JkFrameParser.parse(frame)
        assertNull("Corrupt CRC frame must return null", telemetry)
    }

    @Test
    fun `rejects invalid preamble`() {
        val frame = buildFrameHelper()
        frame[0] = 0x00 // Corrupt header

        val telemetry = JkFrameParser.parse(frame)
        assertNull("Frame with invalid preamble must return null", telemetry)
    }

    @Test
    fun `rejects truncated short frames less than 300 bytes`() {
        val frame = ByteArray(150)
        frame[0] = 0x55.toByte()
        frame[1] = 0xAA.toByte()
        frame[2] = 0xEB.toByte()
        frame[3] = 0x90.toByte()

        val telemetry = JkFrameParser.parse(frame)
        assertNull("Short frame must return null", telemetry)
    }
}
