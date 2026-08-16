package com.example.bms_skul9x.data.protocol

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class JkPacketAssemblerTest {

    private fun createSample300ByteFrame(protocolByte: Byte = 0x02): ByteArray {
        val frame = ByteArray(300)
        // Preamble
        frame[0] = 0x55.toByte()
        frame[1] = 0xAA.toByte()
        frame[2] = 0xEB.toByte()
        frame[3] = 0x90.toByte()
        frame[4] = protocolByte
        frame[5] = 0x01 // frame counter

        // Cell voltages: 16 cells at 3300 mV (0x0CE4)
        for (i in 0 until 16) {
            frame[6 + i * 2] = 0xE4.toByte()
            frame[6 + i * 2 + 1] = 0x0C.toByte()
        }

        // Total Voltage: 52800 mV (0x0000CE40) at offset 118
        frame[118] = 0x40.toByte()
        frame[119] = 0xCE.toByte()
        frame[120] = 0x00
        frame[121] = 0x00

        // CRC at byte 299
        frame[299] = JkChecksum.calculate(frame, 0, 299)
        return frame
    }

    @Test
    fun `reassemble 15 chunks of 20 bytes into complete frame`() {
        val assembler = JkPacketAssembler(timeoutMs = 3000L)
        val fullFrame = createSample300ByteFrame()

        val chunkSize = 20
        var assembledFrame: ByteArray? = null

        for (i in 0 until 15) {
            val chunk = fullFrame.copyOfRange(i * chunkSize, (i + 1) * chunkSize)
            assembledFrame = assembler.feed(chunk, currentTimeMs = 1000L + (i * 50))
            if (i < 14) {
                assertNull("Chunk $i should not yield a complete frame", assembledFrame)
            }
        }

        assertNotNull("Final chunk should yield complete assembled frame", assembledFrame)
        assertEquals(300, assembledFrame!!.size)
        assertArrayEquals(fullFrame, assembledFrame)
    }

    @Test
    fun `buffer flushes and recovers when new preamble arrives after incomplete chunks`() {
        val assembler = JkPacketAssembler(timeoutMs = 3000L)

        // Feed some garbage partial chunks
        val partialJunk = byteArrayOf(0x01, 0x02, 0x03, 0x04, 0x05)
        assembler.feed(partialJunk, currentTimeMs = 1000L)
        assertEquals(5, assembler.currentBufferSize)

        // New valid frame arrives with preamble
        val validFrame = createSample300ByteFrame()
        val chunk1 = validFrame.copyOfRange(0, 100)
        val chunk2 = validFrame.copyOfRange(100, 200)
        val chunk3 = validFrame.copyOfRange(200, 300)

        assertNull(assembler.feed(chunk1, currentTimeMs = 1100L))
        assertNull(assembler.feed(chunk2, currentTimeMs = 1200L))
        val result = assembler.feed(chunk3, currentTimeMs = 1300L)

        assertNotNull("Should successfully assemble frame despite prior garbage bytes", result)
        assertArrayEquals(validFrame, result)
    }

    @Test
    fun `frame timeout discards stale partial frames`() {
        val assembler = JkPacketAssembler(timeoutMs = 3000L)
        val validFrame = createSample300ByteFrame()

        // Feed first chunk at t=1000ms
        val chunk1 = validFrame.copyOfRange(0, 100)
        assembler.feed(chunk1, currentTimeMs = 1000L)
        assertEquals(100, assembler.currentBufferSize)

        // Feed a non-preamble chunk after 4000ms (timeout is 3000ms)
        val chunk2 = byteArrayOf(0x10, 0x20, 0x30)
        assembler.feed(chunk2, currentTimeMs = 5500L)

        // Buffer was flushed due to timeout, so size should now only be chunk2.size (3 bytes)
        assertEquals(3, assembler.currentBufferSize)
    }

    @Test
    fun `discard frame when CRC check fails`() {
        val assembler = JkPacketAssembler(timeoutMs = 3000L)
        val corruptFrame = createSample300ByteFrame()
        // Corrupt the CRC byte
        corruptFrame[299] = (corruptFrame[299] + 1).toByte()

        val result = assembler.feed(corruptFrame, currentTimeMs = 1000L)
        assertNull("Corrupt frame must be discarded and return null", result)
        assertEquals(0, assembler.currentBufferSize)
    }

    @Test
    fun `overflow protection resets buffer beyond maximum capacity`() {
        val assembler = JkPacketAssembler()
        val largeChunk = ByteArray(450) { 0x01 }
        val result = assembler.feed(largeChunk)
        assertNull(result)
        assertEquals(0, assembler.currentBufferSize)
    }
}
