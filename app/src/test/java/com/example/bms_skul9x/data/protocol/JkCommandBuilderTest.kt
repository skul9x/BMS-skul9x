package com.example.bms_skul9x.data.protocol

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JkCommandBuilderTest {

    @Test
    fun `buildCellInfoRequest creates valid 20-byte frame`() {
        val frame = JkCommandBuilder.buildCellInfoRequest()
        assertEquals(20, frame.size)
        // Verify Header AA 55 90 EB
        assertEquals(0xAA.toByte(), frame[0])
        assertEquals(0x55.toByte(), frame[1])
        assertEquals(0x90.toByte(), frame[2])
        assertEquals(0xEB.toByte(), frame[3])
        // Verify Command Address
        assertEquals(0x96.toByte(), frame[4])
        // Verify Length
        assertEquals(0x00.toByte(), frame[5])
        // Verify Checksum
        assertTrue(JkChecksum.validate(frame))
    }

    @Test
    fun `buildDeviceInfoRequest creates valid 20-byte frame`() {
        val frame = JkCommandBuilder.buildDeviceInfoRequest()
        assertEquals(20, frame.size)
        assertEquals(0x97.toByte(), frame[4])
        assertEquals(0x00.toByte(), frame[5])
        assertTrue(JkChecksum.validate(frame))
    }

    @Test
    fun `buildToggleChargeMos produces correct enable and disable frames`() {
        val enableFrame = JkCommandBuilder.buildToggleChargeMos(true)
        assertEquals(0x1D.toByte(), enableFrame[4])
        assertEquals(0x01.toByte(), enableFrame[5])
        assertEquals(0x01.toByte(), enableFrame[6])
        assertTrue(JkChecksum.validate(enableFrame))

        val disableFrame = JkCommandBuilder.buildToggleChargeMos(false)
        assertEquals(0x1D.toByte(), disableFrame[4])
        assertEquals(0x01.toByte(), disableFrame[5])
        assertEquals(0x00.toByte(), disableFrame[6])
        assertTrue(JkChecksum.validate(disableFrame))
    }

    @Test
    fun `buildToggleDischargeMos produces correct enable and disable frames`() {
        val enableFrame = JkCommandBuilder.buildToggleDischargeMos(true)
        assertEquals(0x1E.toByte(), enableFrame[4])
        assertEquals(0x01.toByte(), enableFrame[5])
        assertEquals(0x01.toByte(), enableFrame[6])
        assertTrue(JkChecksum.validate(enableFrame))

        val disableFrame = JkCommandBuilder.buildToggleDischargeMos(false)
        assertEquals(0x1E.toByte(), disableFrame[4])
        assertEquals(0x01.toByte(), disableFrame[5])
        assertEquals(0x00.toByte(), disableFrame[6])
        assertTrue(JkChecksum.validate(disableFrame))
    }

    @Test
    fun `buildToggleBalancer produces correct enable and disable frames`() {
        val enableFrame = JkCommandBuilder.buildToggleBalancer(true)
        assertEquals(0x1F.toByte(), enableFrame[4])
        assertEquals(0x01.toByte(), enableFrame[5])
        assertEquals(0x01.toByte(), enableFrame[6])
        assertTrue(JkChecksum.validate(enableFrame))

        val disableFrame = JkCommandBuilder.buildToggleBalancer(false)
        assertEquals(0x1F.toByte(), disableFrame[4])
        assertEquals(0x01.toByte(), disableFrame[5])
        assertEquals(0x00.toByte(), disableFrame[6])
        assertTrue(JkChecksum.validate(disableFrame))
    }

    @Test
    fun `buildFrame encodes Little-Endian 32-bit values correctly`() {
        // Value: 0x12345678 -> bytes 6..9 should be [0x78, 0x56, 0x34, 0x12]
        val frame = JkCommandBuilder.buildFrame(address = 0x50.toByte(), value = 0x12345678L, length = 4)
        assertEquals(0x78.toByte(), frame[6])
        assertEquals(0x56.toByte(), frame[7])
        assertEquals(0x34.toByte(), frame[8])
        assertEquals(0x12.toByte(), frame[9])
        assertTrue(JkChecksum.validate(frame))
    }
}
