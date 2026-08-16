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

        val version = JkProtocolVersion.fromByte(protocolByte)
        val offset = version.offsetShift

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
    fun `auto-detects protocol versions JK04, JK02_24S, and JK02_32S`() {
        val frameJk04 = buildFrameHelper(protocolByte = 0x01)
        val telemetryJk04 = JkFrameParser.parse(frameJk04)
        assertNotNull(telemetryJk04)
        assertEquals(JkProtocolVersion.JK04, telemetryJk04!!.protocolVersion)

        val frameJk02_24S = buildFrameHelper(protocolByte = 0x02)
        val telemetryJk02_24S = JkFrameParser.parse(frameJk02_24S)
        assertNotNull(telemetryJk02_24S)
        assertEquals(JkProtocolVersion.JK02_24S, telemetryJk02_24S!!.protocolVersion)

        val frameJk02_32S = buildFrameHelper(protocolByte = 0x03)
        val telemetryJk02_32S = JkFrameParser.parse(frameJk02_32S)
        assertNotNull(telemetryJk02_32S)
        assertEquals(JkProtocolVersion.JK02_32S, telemetryJk02_32S!!.protocolVersion)
    }

    @Test
    fun `verifies JK02_32S dynamic offset (+32 bytes) produces correct field values`() {
        val frame = buildFrameHelper(
            protocolByte = 0x03,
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
    fun `decodes negative sub-zero temperatures using signed 16-bit integers`() {
        // MOS Temp = -15.5 °C (-155), Temp 1 = -5.0 °C (-50), Temp 2 = -12.3 °C (-123)
        val frame = buildFrameHelper(
            mosTempDeci = (-155).toShort(),
            batteryTemp1Deci = (-50).toShort(),
            batteryTemp2Deci = (-123).toShort()
        )

        val telemetry = JkFrameParser.parse(frame)
        assertNotNull(telemetry)
        assertEquals(-15.5f, telemetry!!.temperatures.mosTemp, 0.01f)
        assertEquals(-5.0f, telemetry.temperatures.batteryTemp1, 0.01f)
        assertEquals(-12.3f, telemetry.temperatures.batteryTemp2, 0.01f)
    }

    @Test
    fun `unpacks alarm bitmask correctly into BmsAlarms properties`() {
        // Bit 0: Low Capacity, Bit 1: MOS Overtemp, Bit 5: Charge Overcurrent, Bit 12: Short Circuit
        // (1 shl 0) | (1 shl 1) | (1 shl 5) | (1 shl 12) = 1 + 2 + 32 + 4096 = 4131
        val frame = buildFrameHelper(errorBitmask = 4131L)
        val telemetry = JkFrameParser.parse(frame)
        assertNotNull(telemetry)

        val alarms = telemetry!!.alarms
        assertTrue(alarms.hasAlarm)
        assertTrue(alarms.lowCapacity)
        assertTrue(alarms.mosOvertemp)
        assertTrue(alarms.chargeOvercurrent)
        assertTrue(alarms.shortCircuit)
        assertFalse(alarms.packOvervoltage)
        assertFalse(alarms.packUndervoltage)

        val alarmNames = alarms.activeAlarmList()
        assertTrue(alarmNames.contains("Low Capacity"))
        assertTrue(alarmNames.contains("MOS Overtemperature"))
        assertTrue(alarmNames.contains("Charge Overcurrent"))
        assertTrue(alarmNames.contains("Short Circuit"))
    }

    @Test
    fun `decodes switch states and active cell balancing flags`() {
        val frame = buildFrameHelper(
            chargeMos = true,
            dischargeMos = false,
            balancer = true,
            balancingBitmap = 0b0010L // Cell 2 active balancing
        )

        val telemetry = JkFrameParser.parse(frame)
        assertNotNull(telemetry)
        assertTrue(telemetry!!.switchState.chargeMos)
        assertFalse(telemetry.switchState.dischargeMos)
        assertTrue(telemetry.switchState.balancer)

        assertEquals(4, telemetry.cells.size)
        assertFalse(telemetry.cells[0].isBalancing)
        assertTrue(telemetry.cells[1].isBalancing) // Cell 2
        assertFalse(telemetry.cells[2].isBalancing)
        assertFalse(telemetry.cells[3].isBalancing)
    }

    @Test
    fun `returns null on invalid preamble or short frame`() {
        val shortFrame = ByteArray(250)
        assertNull(JkFrameParser.parse(shortFrame))

        val invalidPreamble = buildFrameHelper()
        invalidPreamble[0] = 0x00
        assertNull(JkFrameParser.parse(invalidPreamble))
    }

    @Test
    fun `golden frame 16S decoding matches expected hardware telemetry values`() {
        // Construct a realistic 16S LFP battery frame
        val cellMv = listOf(
            3325, 3328, 3326, 3330,
            3324, 3327, 3329, 3326,
            3325, 3328, 3331, 3327,
            3324, 3326, 3328, 3330
        )
        val frame = buildFrameHelper(
            protocolByte = 0x02,
            cellVoltagesMv = cellMv,
            totalVoltageMv = 53230L,
            currentMa = 10200,
            socPercent = 88
        )

        val telemetry = JkFrameParser.parse(frame)
        assertNotNull(telemetry)
        assertEquals(16, telemetry!!.cells.size)
        assertEquals(53.230f, telemetry.totalVoltage, 0.001f)
        assertEquals(10.200f, telemetry.current, 0.001f)
        assertEquals(88, telemetry.stateOfCharge)
        assertEquals(3.324f, telemetry.minCellVoltage, 0.001f)
        assertEquals(3.331f, telemetry.maxCellVoltage, 0.001f)
        assertEquals(0.007f, telemetry.deltaCellVoltage, 0.001f)
        assertEquals(11, telemetry.maxCellIndex) // Cell 11 is 3331 mV
    }
}
