package com.example.bms_skul9x.data.mock

import com.example.bms_skul9x.data.protocol.JkChecksum
import com.example.bms_skul9x.data.protocol.JkFrameParser
import com.example.bms_skul9x.data.protocol.JkPacketAssembler
import com.example.bms_skul9x.data.protocol.model.JkProtocolVersion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MockJkBmsEngineTest {

    private val engine = MockJkBmsEngine()

    @Test
    fun `generateFrame creates 300-byte frame with valid preamble and checksum`() {
        val frame = engine.generateFrame(step = 0)
        assertEquals(300, frame.size)

        // Verify Preamble (0x55 0xAA 0xEB 0x90)
        assertEquals(0x55.toByte(), frame[0])
        assertEquals(0xAA.toByte(), frame[1])
        assertEquals(0xEB.toByte(), frame[2])
        assertEquals(0x90.toByte(), frame[3])

        // Verify Checksum
        assertTrue(JkChecksum.validate(frame, 0, 300))
    }

    @Test
    fun `generated frame decodes correctly through JkFrameParser with 16 cells`() {
        val frame = engine.generateFrame(step = 1)
        val telemetry = JkFrameParser.parse(frame)

        assertNotNull(telemetry)
        assertEquals(16, telemetry!!.cells.size)
        assertEquals(85, telemetry.stateOfCharge)
        assertEquals(JkProtocolVersion.JK02_24S, telemetry.protocolVersion)

        // Verify voltage ranges (e.g. 3.300V - 3.340V)
        assertTrue("Min cell voltage should be >= 3.25V", telemetry.minCellVoltage >= 3.25f)
        assertTrue("Max cell voltage should be <= 3.40V", telemetry.maxCellVoltage <= 3.40f)
        assertTrue("Delta cell voltage should be > 0", telemetry.deltaCellVoltage > 0f)

        // Verify total pack voltage is sum of cells
        val expectedSum = telemetry.cells.map { it.voltage }.sum()
        assertEquals(expectedSum, telemetry.totalVoltage, 0.05f)

        // Verify current and power
        assertTrue("Current should be positive during charging", telemetry.current > 0f)
        assertTrue("Power should be positive during charging", telemetry.power > 0f)

        // Verify temperatures
        assertTrue("MOS Temp should be ~34.5°C", telemetry.temperatures.mosTemp in 30f..40f)
        assertTrue("Battery Temp 1 should be ~25.2°C", telemetry.temperatures.batteryTemp1 in 20f..30f)
        assertTrue("Battery Temp 2 should be ~24.8°C", telemetry.temperatures.batteryTemp2 in 20f..30f)

        // Verify switches
        assertTrue(telemetry.switchState.chargeMos)
        assertTrue(telemetry.switchState.dischargeMos)
        assertTrue(telemetry.switchState.balancer)

        // Verify balancing: maximum voltage cell should be actively balancing
        val maxCell = telemetry.cells[telemetry.maxCellIndex - 1]
        assertTrue("Cell with max voltage should be balancing", maxCell.isBalancing)
    }

    @Test
    fun `chunkFrame splits 300-byte frame into 15 chunks of 20 bytes each`() {
        val frame = engine.generateFrame(step = 5)
        val chunks = engine.chunkFrame(frame, chunkSize = 20)

        assertEquals(15, chunks.size)
        for (chunk in chunks) {
            assertEquals(20, chunk.size)
        }

        // Verify all 15 chunks reassemble cleanly via JkPacketAssembler
        val assembler = JkPacketAssembler()
        var assembledFrame: ByteArray? = null
        for (chunk in chunks) {
            assembledFrame = assembler.feed(chunk)
        }

        assertNotNull("PacketAssembler should successfully reassemble the 15 chunks", assembledFrame)
        assertEquals(300, assembledFrame!!.size)
        assertTrue(JkChecksum.validate(assembledFrame, 0, 300))
    }

    @Test
    fun `chunkFrame splits into 128-byte packets and reassembles correctly`() {
        val frame = engine.generateFrame(step = 10)
        val chunks = engine.chunkFrame(frame, chunkSize = 128)

        // 300 bytes = 128 + 128 + 44 -> 3 chunks
        assertEquals(3, chunks.size)
        assertEquals(128, chunks[0].size)
        assertEquals(128, chunks[1].size)
        assertEquals(44, chunks[2].size)

        val assembler = JkPacketAssembler()
        var assembledFrame: ByteArray? = null
        for (chunk in chunks) {
            assembledFrame = assembler.feed(chunk)
        }

        assertNotNull(assembledFrame)
        assertEquals(300, assembledFrame!!.size)
        val telemetry = JkFrameParser.parse(assembledFrame)
        assertNotNull(telemetry)
        assertEquals(16, telemetry!!.cells.size)
    }

    @Test
    fun `supports JK02_32S 32-cell frame generation with +32 bytes offset shift`() {
        val engine32S = MockJkBmsEngine(
            protocolVersion = JkProtocolVersion.JK02_32S,
            cellCount = 32,
            baseCellVoltageMv = 3300
        )

        val frame = engine32S.generateFrame(step = 2)
        val telemetry = JkFrameParser.parse(frame)

        assertNotNull(telemetry)
        assertEquals(JkProtocolVersion.JK02_32S, telemetry!!.protocolVersion)
        assertEquals(32, telemetry.cells.size)
        assertTrue("Total voltage should be ~105V for 32 cells", telemetry.totalVoltage > 100f)
    }

    @Test
    fun `supports switch state modifications reflecting immediately in generated frame`() {
        // Turn off Charge MOS and Balancer
        engine.chargeMos = false
        engine.dischargeMos = true
        engine.balancer = false

        val frame = engine.generateFrame(step = 3)
        val telemetry = JkFrameParser.parse(frame)

        assertNotNull(telemetry)
        assertFalse(telemetry!!.switchState.chargeMos)
        assertTrue(telemetry.switchState.dischargeMos)
        assertFalse(telemetry.switchState.balancer)

        // None of the cells should be marked balancing
        assertTrue(telemetry.cells.none { it.isBalancing })
        // Current should be negative (discharging)
        assertTrue("Discharge current should be negative", telemetry.current < 0f)
    }
}
