package com.example.bms_skul9x.data.protocol

import com.example.bms_skul9x.data.protocol.model.JkDeviceInfo
import com.example.bms_skul9x.data.protocol.model.JkProtocolVersion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class JkFrameParserMetadataTest {

    private fun buildFrame03Helper(
        vendorId: String = "JK_B1A8S10P",
        hardwareVersion: String = "15.29",
        softwareVersion: String = "15.30",
        uptimeSeconds: Long = 123456L,
        deviceName: String = "VINFAST VF5",
        passcode: String = "1234",
        manufacturingDate: String = "20240101",
        serialNumber: String = "SN1234567890"
    ): ByteArray {
        val frame = ByteArray(300)
        // Preamble 0x55 0xAA 0xEB 0x90
        frame[0] = 0x55.toByte()
        frame[1] = 0xAA.toByte()
        frame[2] = 0xEB.toByte()
        frame[3] = 0x90.toByte()
        // Frame Type 0x03 (Device Info)
        frame[4] = 0x03.toByte()
        frame[5] = 0x01.toByte()

        // Vendor ID (bytes 6..21, 16 bytes)
        val vendorBytes = vendorId.toByteArray(Charsets.UTF_8)
        for (i in vendorBytes.indices) {
            if (i < 16) frame[6 + i] = vendorBytes[i]
        }

        // Hardware Version (bytes 22..29, 8 bytes)
        val hwBytes = hardwareVersion.toByteArray(Charsets.UTF_8)
        for (i in hwBytes.indices) {
            if (i < 8) frame[22 + i] = hwBytes[i]
        }

        // Software Version (bytes 30..37, 8 bytes)
        val swBytes = softwareVersion.toByteArray(Charsets.UTF_8)
        for (i in swBytes.indices) {
            if (i < 8) frame[30 + i] = swBytes[i]
        }

        // Device Uptime (bytes 38..41, 4 bytes uint32 LE)
        frame[38] = (uptimeSeconds and 0xFF).toByte()
        frame[39] = ((uptimeSeconds shr 8) and 0xFF).toByte()
        frame[40] = ((uptimeSeconds shr 16) and 0xFF).toByte()
        frame[41] = ((uptimeSeconds shr 24) and 0xFF).toByte()

        // Device Name (bytes 46..61, 16 bytes)
        val nameBytes = deviceName.toByteArray(Charsets.UTF_8)
        for (i in nameBytes.indices) {
            if (i < 16) frame[46 + i] = nameBytes[i]
        }

        // Passcode (bytes 62..77, 16 bytes)
        val passBytes = passcode.toByteArray(Charsets.UTF_8)
        for (i in passBytes.indices) {
            if (i < 16) frame[62 + i] = passBytes[i]
        }

        // Manufacturing Date (bytes 78..85, 8 bytes)
        val mfgBytes = manufacturingDate.toByteArray(Charsets.UTF_8)
        for (i in mfgBytes.indices) {
            if (i < 8) frame[78 + i] = mfgBytes[i]
        }

        // Serial Number (bytes 86..101, 16 bytes)
        val snBytes = serialNumber.toByteArray(Charsets.UTF_8)
        for (i in snBytes.indices) {
            if (i < 16) frame[86 + i] = snBytes[i]
        }

        // Modulo-256 additive checksum at index 299
        frame[299] = JkChecksum.calculate(frame, 0, 299)
        return frame
    }

    private fun buildFrame02Helper(
        socPercent: Int = 88,
        totalVoltageMv: Long = 52800L,
        currentMa: Int = -15000,
        cellVoltagesMv: List<Int> = listOf(3300, 3305, 3295, 3300)
    ): ByteArray {
        val frame = ByteArray(300)
        frame[0] = 0x55.toByte()
        frame[1] = 0xAA.toByte()
        frame[2] = 0xEB.toByte()
        frame[3] = 0x90.toByte()
        frame[4] = 0x02.toByte()
        frame[5] = 0x01.toByte()

        val offset = 32

        for (i in cellVoltagesMv.indices) {
            val mv = cellVoltagesMv[i]
            frame[6 + i * 2] = (mv and 0xFF).toByte()
            frame[6 + i * 2 + 1] = ((mv shr 8) and 0xFF).toByte()
        }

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

        // SoC (141 + offset, 1 byte uint8)
        frame[141 + offset] = socPercent.toByte()

        // Checksum
        frame[299] = JkChecksum.calculate(frame, 0, 299)
        return frame
    }

    @Test
    fun `parses Frame 0x03 with real captured metadata fields correctly`() {
        val frame = buildFrame03Helper(
            vendorId = "JK_B1A8S10P",
            hardwareVersion = "15.29",
            softwareVersion = "15.30",
            uptimeSeconds = 36000L,
            deviceName = "VINFAST VF5",
            passcode = "1234",
            manufacturingDate = "20240515",
            serialNumber = "SN-VF5-001"
        )

        val deviceInfo: JkDeviceInfo? = JkFrameParser.parseDeviceInfo(frame)
        assertNotNull(deviceInfo)
        assertEquals("JK_B1A8S10P", deviceInfo!!.vendorId)
        assertEquals("15.29", deviceInfo.hardwareVersion)
        assertEquals("15.30", deviceInfo.softwareVersion)
        assertEquals(36000L, deviceInfo.uptimeSeconds)
        assertEquals("VINFAST VF5", deviceInfo.deviceName)
        assertEquals("1234", deviceInfo.passcode)
        assertEquals("20240515", deviceInfo.manufacturingDate)
        assertEquals("SN-VF5-001", deviceInfo.serialNumber)
    }

    @Test
    fun `parseDeviceInfo handles null-padded or truncated strings without throwing`() {
        val frame = ByteArray(150)
        frame[0] = 0x55.toByte()
        frame[1] = 0xAA.toByte()
        frame[2] = 0xEB.toByte()
        frame[3] = 0x90.toByte()
        frame[4] = 0x03.toByte()

        // Set device name with trailing nulls
        val name = "TEST_DEVICE".toByteArray(Charsets.UTF_8)
        System.arraycopy(name, 0, frame, 46, name.size)

        val deviceInfo = JkFrameParser.parseDeviceInfo(frame, validateCrc = false)
        assertNotNull(deviceInfo)
        assertEquals("TEST_DEVICE", deviceInfo!!.deviceName)
        assertEquals("", deviceInfo.vendorId)
        assertEquals("", deviceInfo.passcode)
    }

    @Test
    fun `parseDeviceInfo rejects non 0x03 frames and corrupted headers`() {
        val frame02 = buildFrame02Helper()
        val res02 = JkFrameParser.parseDeviceInfo(frame02)
        assertNull("Frame 0x02 should not parse as DeviceInfo", res02)

        val badHeaderFrame = buildFrame03Helper()
        badHeaderFrame[0] = 0x00
        assertNull("Frame with bad header should return null", JkFrameParser.parseDeviceInfo(badHeaderFrame))

        val shortFrame = ByteArray(50)
        assertNull("Frame < 102 bytes should return null", JkFrameParser.parseDeviceInfo(shortFrame))
    }

    @Test
    fun `verifies Frame 0x02 continues parsing SOC, Cell Voltages, and Current accurately`() {
        val frame02 = buildFrame02Helper(
            socPercent = 75,
            totalVoltageMv = 52800L,
            currentMa = -10500,
            cellVoltagesMv = listOf(3300, 3310, 3290, 3300)
        )

        val telemetry = JkFrameParser.parse(frame02)
        assertNotNull(telemetry)
        assertEquals(75, telemetry!!.stateOfCharge)
        assertEquals(52.8f, telemetry.totalVoltage, 0.01f)
        assertEquals(-10.5f, telemetry.current, 0.01f)
        assertEquals(4, telemetry.cells.size)
        assertEquals(3.3f, telemetry.cells[0].voltage, 0.01f)

        // Telemetry parser returns null for Frame 0x03
        val frame03 = buildFrame03Helper()
        assertNull(JkFrameParser.parse(frame03))
    }
}
