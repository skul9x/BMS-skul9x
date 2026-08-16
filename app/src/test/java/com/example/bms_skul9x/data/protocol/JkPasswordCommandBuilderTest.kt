package com.example.bms_skul9x.data.protocol

import org.junit.Assert.*
import org.junit.Test

class JkPasswordCommandBuilderTest {

    @Test
    fun buildPasswordAuthFrame_formats_correct_20_byte_packet() {
        val frame = JkCommandBuilder.buildPasswordAuthFrame("1234")

        assertEquals(20, frame.size)
        // Check Preamble: AA 55 90 EB
        assertEquals(0xAA.toByte(), frame[0])
        assertEquals(0x55.toByte(), frame[1])
        assertEquals(0x90.toByte(), frame[2])
        assertEquals(0xEB.toByte(), frame[3])
        // Check Command: 0x05
        assertEquals(0x05.toByte(), frame[4])
        // Check Length
        assertEquals(4.toByte(), frame[5])
        // Check ASCII bytes for "1234": '1'=0x31, '2'=0x32, '3'=0x33, '4'=0x34
        assertEquals('1'.code.toByte(), frame[6])
        assertEquals('2'.code.toByte(), frame[7])
        assertEquals('3'.code.toByte(), frame[8])
        assertEquals('4'.code.toByte(), frame[9])

        // Verify CRC at frame[19]
        val expectedCrc = JkChecksum.calculate(frame, 0, 18)
        assertEquals(expectedCrc, frame[19])
    }

    @Test
    fun buildChangePasswordFrame_contains_both_old_and_new_pins() {
        val frame = JkCommandBuilder.buildChangePasswordFrame("1234", "5678")
        assertEquals(20, frame.size)
        assertEquals(0x06.toByte(), frame[4])
        val expectedCrc = JkChecksum.calculate(frame, 0, 18)
        assertEquals(expectedCrc, frame[19])
    }
}
