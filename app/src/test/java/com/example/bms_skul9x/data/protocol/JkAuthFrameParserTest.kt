package com.example.bms_skul9x.data.protocol

import com.example.bms_skul9x.data.protocol.model.AuthResult
import org.junit.Assert.*
import org.junit.Test

class JkAuthFrameParserTest {

    @Test
    fun parseAuthResponse_returns_AuthSuccess_on_valid_ack_frame() {
        val ackFrame = byteArrayOf(
            0x55.toByte(), 0xAA.toByte(), 0xEB.toByte(), 0x90.toByte(),
            0x05.toByte(), 0x00.toByte(), 0x00.toByte()
        )
        val result = JkFrameParser.parseAuthResponse(ackFrame)
        assertTrue(result is AuthResult.AuthSuccess)
    }

    @Test
    fun parseAuthResponse_returns_AuthFailed_on_error_response_code() {
        val errorFrame = byteArrayOf(
            0x55.toByte(), 0xAA.toByte(), 0xEB.toByte(), 0x90.toByte(),
            0x05.toByte(), 0x02.toByte(), 0x02.toByte()
        )
        val result = JkFrameParser.parseAuthResponse(errorFrame)
        assertTrue(result is AuthResult.AuthFailed)
        assertEquals("Invalid BMS Password", (result as AuthResult.AuthFailed).reason)
    }

    @Test
    fun parseAuthResponse_returns_AuthSuccess_on_full_telemetry_frame() {
        val telemetryFrame = ByteArray(300)
        telemetryFrame[0] = 0x55.toByte()
        telemetryFrame[1] = 0xAA.toByte()
        telemetryFrame[2] = 0xEB.toByte()
        telemetryFrame[3] = 0x90.toByte()
        telemetryFrame[4] = 0x01.toByte() // JK04

        val result = JkFrameParser.parseAuthResponse(telemetryFrame)
        assertTrue(result is AuthResult.AuthSuccess)
    }

    @Test
    fun parseAuthResponse_returns_InvalidFrame_on_corrupted_short_bytes() {
        val shortBytes = byteArrayOf(0x01, 0x02)
        val result = JkFrameParser.parseAuthResponse(shortBytes)
        assertTrue(result is AuthResult.InvalidFrame)
    }

    @Test
    fun parseAuthResponse_returns_InvalidFrame_on_invalid_preamble() {
        val badPreamble = byteArrayOf(0x12, 0x34, 0x56, 0x78, 0x05, 0x00)
        val result = JkFrameParser.parseAuthResponse(badPreamble)
        assertTrue(result is AuthResult.InvalidFrame)
    }
}
