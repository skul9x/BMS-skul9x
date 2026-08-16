package com.example.bms_skul9x.data.protocol

import java.io.ByteArrayOutputStream

/**
 * Reassembles fragmented BLE notification chunks into complete JK-BMS frames.
 *
 * Incoming packets often arrive split across BLE MTU boundaries (e.g., 20 bytes each).
 * This assembler handles preamble detection (`0x55 0xAA 0xEB 0x90`), dynamic buffer concatenation,
 * CRC verification, and timeout-based stale data eviction.
 *
 * @param timeoutMs Maximum allowed duration (ms) between chunk arrivals before buffer is flushed.
 */
class JkPacketAssembler(
    private val timeoutMs: Long = DEFAULT_TIMEOUT_MS
) {
    companion object {
        const val MIN_RESPONSE_SIZE = 300
        const val MAX_RESPONSE_SIZE = 400 // 384 + 16
        const val FRAME_SIZE = 300
        const val DEFAULT_TIMEOUT_MS = 3000L

        private val PREAMBLE = byteArrayOf(0x55.toByte(), 0xAA.toByte(), 0xEB.toByte(), 0x90.toByte())
    }

    private val lock = Any()
    private val buffer = ByteArrayOutputStream(MAX_RESPONSE_SIZE)
    private var lastChunkTimestamp: Long = 0L

    /**
     * Feeds an incoming BLE raw byte chunk into the assembler buffer.
     *
     * @param chunk The received byte array from BLE notification.
     * @param currentTimeMs Current time in milliseconds (injectable for testing).
     * @return Complete validated frame [ByteArray] if reassembly and CRC check succeed, or null if more chunks are needed.
     */
    fun feed(chunk: ByteArray, currentTimeMs: Long = System.currentTimeMillis()): ByteArray? = synchronized(lock) {
        if (chunk.isEmpty()) return null

        // 1. Timeout Check: Discard stale buffer if timeout exceeded
        if (buffer.size() > 0 && (currentTimeMs - lastChunkTimestamp) > timeoutMs) {
            buffer.reset()
        }
        lastChunkTimestamp = currentTimeMs

        // 2. Preamble Detection: Flush buffer when a new frame preamble starts
        if (isPreamble(chunk)) {
            buffer.reset()
        }

        // 3. Append incoming bytes
        buffer.write(chunk)

        // 4. Overflow Protection
        if (buffer.size() > MAX_RESPONSE_SIZE) {
            buffer.reset()
            return null
        }

        // 5. Complete Frame Check
        if (buffer.size() >= MIN_RESPONSE_SIZE) {
            val fullBytes = buffer.toByteArray()

            // In JK protocol, telemetry frame size is 300 bytes with CRC at byte 299
            if (fullBytes.size >= FRAME_SIZE) {
                val candidateFrame = fullBytes.copyOfRange(0, FRAME_SIZE)
                if (JkChecksum.validate(candidateFrame, 0, FRAME_SIZE)) {
                    buffer.reset()
                    return candidateFrame
                } else {
                    // Invalid CRC - discard corrupt frame
                    buffer.reset()
                    return null
                }
            }
        }

        return null
    }

    /**
     * Checks if current buffer contains a frame header at index 0.
     */
    private fun isPreamble(chunk: ByteArray): Boolean {
        if (chunk.size < 4) return false
        return chunk[0] == PREAMBLE[0] &&
                chunk[1] == PREAMBLE[1] &&
                chunk[2] == PREAMBLE[2] &&
                chunk[3] == PREAMBLE[3]
    }

    /**
     * Manually resets and clears the internal buffer.
     */
    fun reset() = synchronized(lock) {
        buffer.reset()
        lastChunkTimestamp = 0L
    }

    /**
     * Returns current number of buffered bytes.
     */
    val currentBufferSize: Int
        get() = synchronized(lock) { buffer.size() }
}
