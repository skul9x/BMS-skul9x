package com.example.bms_skul9x.data.protocol

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class JkChecksumTest {

    @Test
    fun `calculate checksum for cell info query frame`() {
        // Query frame for 0x96: AA 55 90 EB 96 00 00 00 00 00 00 00 00 00 00 00 00 00 00 [CRC]
        // Bytes:
        // 0xAA (170) + 0x55 (85) + 0x90 (144) + 0xEB (235) + 0x96 (150) = 784
        // 784 % 256 = 16 = 0x10
        val queryBytes = byteArrayOf(
            0xAA.toByte(), 0x55.toByte(), 0x90.toByte(), 0xEB.toByte(),
            0x96.toByte(), 0x00, 0x00, 0x00, 0x00,
            0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00
        )
        val crc = JkChecksum.calculate(queryBytes)
        assertEquals(0x10.toByte(), crc)
    }

    @Test
    fun `calculate checksum for device info query frame`() {
        // Query frame for 0x97: AA 55 90 EB 97 00 ...
        // 170 + 85 + 144 + 235 + 151 = 785
        // 785 % 256 = 17 = 0x11
        val queryBytes = byteArrayOf(
            0xAA.toByte(), 0x55.toByte(), 0x90.toByte(), 0xEB.toByte(),
            0x97.toByte(), 0x00, 0x00, 0x00, 0x00,
            0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00
        )
        val crc = JkChecksum.calculate(queryBytes)
        assertEquals(0x11.toByte(), crc)
    }

    @Test
    fun `validate correct checksum on full frame`() {
        val frame = ByteArray(20)
        frame[0] = 0xAA.toByte()
        frame[1] = 0x55.toByte()
        frame[2] = 0x90.toByte()
        frame[3] = 0xEB.toByte()
        frame[4] = 0x96.toByte()
        frame[19] = 0x10.toByte()

        assertTrue(JkChecksum.validate(frame))
    }

    @Test
    fun `validate fails on corrupted byte`() {
        val frame = ByteArray(20)
        frame[0] = 0xAA.toByte()
        frame[1] = 0x55.toByte()
        frame[2] = 0x90.toByte()
        frame[3] = 0xEB.toByte()
        frame[4] = 0x96.toByte()
        frame[19] = 0x10.toByte()

        // Corrupt byte 5
        frame[5] = 0x01.toByte()

        assertFalse(JkChecksum.validate(frame))
    }

    @Test
    fun `validate fails on invalid length or offset`() {
        val shortFrame = byteArrayOf(0x01)
        assertFalse(JkChecksum.validate(shortFrame))
        assertFalse(JkChecksum.validate(shortFrame, offset = 0, length = 0))
        assertFalse(JkChecksum.validate(shortFrame, offset = -1, length = 1))
    }
}
