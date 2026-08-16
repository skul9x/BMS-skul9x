package com.example.bms_skul9x.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class HexUtilsTest {

    @Test
    fun `toHexString returns empty string for empty or null array`() {
        val emptyBytes = byteArrayOf()
        val nullBytes: ByteArray? = null

        assertThat(HexUtils.toHexString(emptyBytes)).isEmpty()
        assertThat(HexUtils.toHexString(nullBytes)).isEmpty()
        assertThat(emptyBytes.toHexString()).isEmpty()
        assertThat(nullBytes.toHexString()).isEmpty()
    }

    @Test
    fun `toHexString formats single byte correctly`() {
        val singleByte = byteArrayOf(0x55.toByte())

        assertThat(HexUtils.toHexString(singleByte)).isEqualTo("55")
        assertThat(singleByte.toHexString()).isEqualTo("55")
        assertThat(HexUtils.toHexString(singleByte, uppercase = false)).isEqualTo("55")

        val singleZeroByte = byteArrayOf(0x00.toByte())
        assertThat(HexUtils.toHexString(singleZeroByte)).isEqualTo("00")

        val singleLowNibble = byteArrayOf(0x0A.toByte())
        assertThat(HexUtils.toHexString(singleLowNibble)).isEqualTo("0A")
        assertThat(HexUtils.toHexString(singleLowNibble, uppercase = false)).isEqualTo("0a")
    }

    @Test
    fun `toHexString formats telemetry preamble 55 AA EB 90 correctly`() {
        val preamble = byteArrayOf(
            0x55.toByte(),
            0xAA.toByte(),
            0xEB.toByte(),
            0x90.toByte()
        )

        assertThat(HexUtils.toHexString(preamble)).isEqualTo("55 AA EB 90")
        assertThat(preamble.toHexString()).isEqualTo("55 AA EB 90")
        assertThat(HexUtils.toHexString(preamble, separator = "")).isEqualTo("55AAEB90")
        assertThat(HexUtils.toHexString(preamble, separator = ":")).isEqualTo("55:AA:EB:90")
        assertThat(HexUtils.toHexString(preamble, uppercase = false)).isEqualTo("55 aa eb 90")
    }

    @Test
    fun `toHexString formats full 20-byte command frames safely`() {
        val commandFrame = byteArrayOf(
            0xAA.toByte(), 0x55.toByte(), 0x90.toByte(), 0xEB.toByte(),
            0x96.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(),
            0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(),
            0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(),
            0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x96.toByte()
        )

        assertThat(commandFrame.size).isEqualTo(20)
        val hexString = HexUtils.toHexString(commandFrame)
        assertThat(hexString).isEqualTo("AA 55 90 EB 96 00 00 00 00 00 00 00 00 00 00 00 00 00 00 96")
        assertThat(commandFrame.toHexString()).isEqualTo("AA 55 90 EB 96 00 00 00 00 00 00 00 00 00 00 00 00 00 00 96")
    }
}
