package com.example.bms_skul9x.data.protocol

import com.example.bms_skul9x.data.protocol.model.AuthResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JkFrameParserAuthTest {

    @Test
    fun parseAuthResponse_returns_AuthSuccess_on_partial_telemetry_chunk() {
        // 20-byte chunk starting with 0x55 0xAA 0xEB 0x90
        val chunk = ByteArray(20)
        chunk[0] = 0x55.toByte()
        chunk[1] = 0xAA.toByte()
        chunk[2] = 0xEB.toByte()
        chunk[3] = 0x90.toByte()
        chunk[4] = 0x02.toByte() // JK02_24S protocol version

        val result = JkFrameParser.parseAuthResponse(chunk)
        assertTrue("Partial telemetry preamble chunk should return AuthSuccess", result is AuthResult.AuthSuccess)
    }

    @Test
    fun parseAuthResponse_returns_AuthSuccess_on_explicit_0x05_success_response() {
        // Explicit 0x05 success response [0xAA, 0x55, 0x90, 0xEB, 0x05, 0x01, 0x00, ...]
        val frame = byteArrayOf(
            0xAA.toByte(), 0x55.toByte(), 0x90.toByte(), 0xEB.toByte(),
            0x05.toByte(), 0x01.toByte(), 0x00.toByte(), 0x00.toByte(),
            0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(),
            0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(),
            0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x9F.toByte()
        )
        val result = JkFrameParser.parseAuthResponse(frame)
        assertTrue("Explicit 0x05 success response should return AuthSuccess", result is AuthResult.AuthSuccess)
    }

    @Test
    fun parseAuthResponse_returns_AuthFailed_on_explicit_0x05_failed_response() {
        // Explicit 0x05 failed response [0xAA, 0x55, 0x90, 0xEB, 0x05, 0x01, 0x02, ...]
        val frame = byteArrayOf(
            0xAA.toByte(), 0x55.toByte(), 0x90.toByte(), 0xEB.toByte(),
            0x05.toByte(), 0x01.toByte(), 0x02.toByte(), 0x00.toByte(),
            0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(),
            0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(),
            0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0xA1.toByte()
        )
        val result = JkFrameParser.parseAuthResponse(frame)
        assertTrue("Explicit 0x05 failed response should return AuthFailed", result is AuthResult.AuthFailed)
        assertEquals("Invalid BMS Password", (result as AuthResult.AuthFailed).reason)
        assertEquals(2, result.code)
    }

    @Test
    fun parseAuthResponse_returns_InvalidFrame_on_short_garbage_bytes() {
        // Short garbage bytes (< 4 bytes) -> AuthResult.InvalidFrame
        val shortGarbage = byteArrayOf(0x01, 0x02, 0x03)
        val result = JkFrameParser.parseAuthResponse(shortGarbage)
        assertTrue("Bytes shorter than 4 should return InvalidFrame", result is AuthResult.InvalidFrame)
    }

    @Test
    fun parseAuthResponse_returns_InvalidFrame_on_invalid_preamble() {
        val badHeader = byteArrayOf(0x11, 0x22, 0x33, 0x44, 0x05, 0x01, 0x00)
        val result = JkFrameParser.parseAuthResponse(badHeader)
        assertTrue("Invalid preamble header should return InvalidFrame", result is AuthResult.InvalidFrame)
    }
}
