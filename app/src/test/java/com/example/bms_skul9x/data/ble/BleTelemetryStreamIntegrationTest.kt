package com.example.bms_skul9x.data.ble

import com.example.bms_skul9x.data.ble.model.BleConnectionState
import com.example.bms_skul9x.data.mock.MockJkBmsEngine
import com.example.bms_skul9x.data.protocol.JkChecksum
import com.example.bms_skul9x.data.protocol.JkCommandBuilder
import com.example.bms_skul9x.data.protocol.JkPacketAssembler
import com.example.bms_skul9x.data.repository.BmsRepositoryImpl
import com.example.bms_skul9x.util.BlePermissionHelper
import com.google.common.truth.Truth.assertThat
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BleTelemetryStreamIntegrationTest {

    private val bleScanner = mockk<BleScanner>(relaxed = true)
    private val bleConnectionManager = mockk<BleConnectionManager>(relaxed = true)
    private val mockEngine = mockk<MockJkBmsEngine>(relaxed = true)

    private val testDispatcher = StandardTestDispatcher()
    private val testScope = TestScope(testDispatcher)
    private val repositoryScope = kotlinx.coroutines.CoroutineScope(testDispatcher + kotlinx.coroutines.SupervisorJob())

    private val incomingDataFlow = MutableSharedFlow<ByteArray>(extraBufferCapacity = 64)
    private val connectionStateFlow = MutableStateFlow<BleConnectionState>(BleConnectionState.Disconnected)

    private val sentCommands = mutableListOf<ByteArray>()
    private var simulatedTimeMs: Long = 100000L

    private lateinit var repository: BmsRepositoryImpl

    @Before
    fun setUp() {
        mockkObject(BlePermissionHelper)
        every { BlePermissionHelper.hasBlePermissions(any()) } returns true

        sentCommands.clear()
        simulatedTimeMs = 100000L

        every { bleConnectionManager.incomingDataFlow } returns incomingDataFlow.asSharedFlow()
        every { bleConnectionManager.connectionState } returns connectionStateFlow.asStateFlow()
        io.mockk.coEvery { bleConnectionManager.sendCommand(any()) } coAnswers {
            val cmd = firstArg<ByteArray>()
            sentCommands.add(cmd.copyOf())
            Result.success(Unit)
        }

        repository = BmsRepositoryImpl(
            bleScanner = bleScanner,
            bleConnectionManager = bleConnectionManager,
            packetAssembler = JkPacketAssembler(),
            mockEngine = mockEngine,
            dispatcher = testDispatcher,
            scope = repositoryScope,
            timeProvider = { simulatedTimeMs }
        )
    }

    @After
    fun tearDown() {
        repository.disconnect()
        repositoryScope.cancel()
        unmockkAll()
    }

    private fun buildFrame03(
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
        frame[0] = 0x55.toByte()
        frame[1] = 0xAA.toByte()
        frame[2] = 0xEB.toByte()
        frame[3] = 0x90.toByte()
        frame[4] = 0x03.toByte()
        frame[5] = 0x01.toByte()

        val vendorBytes = vendorId.toByteArray(Charsets.UTF_8)
        for (i in vendorBytes.indices) {
            if (i < 16) frame[6 + i] = vendorBytes[i]
        }

        val hwBytes = hardwareVersion.toByteArray(Charsets.UTF_8)
        for (i in hwBytes.indices) {
            if (i < 8) frame[22 + i] = hwBytes[i]
        }

        val swBytes = softwareVersion.toByteArray(Charsets.UTF_8)
        for (i in swBytes.indices) {
            if (i < 8) frame[30 + i] = swBytes[i]
        }

        frame[38] = (uptimeSeconds and 0xFF).toByte()
        frame[39] = ((uptimeSeconds shr 8) and 0xFF).toByte()
        frame[40] = ((uptimeSeconds shr 16) and 0xFF).toByte()
        frame[41] = ((uptimeSeconds shr 24) and 0xFF).toByte()

        val nameBytes = deviceName.toByteArray(Charsets.UTF_8)
        for (i in nameBytes.indices) {
            if (i < 16) frame[46 + i] = nameBytes[i]
        }

        val passBytes = passcode.toByteArray(Charsets.UTF_8)
        for (i in passBytes.indices) {
            if (i < 16) frame[62 + i] = passBytes[i]
        }

        val mfgBytes = manufacturingDate.toByteArray(Charsets.UTF_8)
        for (i in mfgBytes.indices) {
            if (i < 8) frame[78 + i] = mfgBytes[i]
        }

        val snBytes = serialNumber.toByteArray(Charsets.UTF_8)
        for (i in snBytes.indices) {
            if (i < 16) frame[86 + i] = snBytes[i]
        }

        frame[299] = JkChecksum.calculate(frame, 0, 299)
        return frame
    }

    private fun buildFrame02(
        socPercent: Int = 98,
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

        frame[118 + offset] = (totalVoltageMv and 0xFF).toByte()
        frame[118 + offset + 1] = ((totalVoltageMv shr 8) and 0xFF).toByte()
        frame[118 + offset + 2] = ((totalVoltageMv shr 16) and 0xFF).toByte()
        frame[118 + offset + 3] = ((totalVoltageMv shr 24) and 0xFF).toByte()

        frame[126 + offset] = (currentMa and 0xFF).toByte()
        frame[126 + offset + 1] = ((currentMa shr 8) and 0xFF).toByte()
        frame[126 + offset + 2] = ((currentMa shr 16) and 0xFF).toByte()
        frame[126 + offset + 3] = ((currentMa shr 24) and 0xFF).toByte()

        frame[141 + offset] = socPercent.toByte()

        frame[299] = JkChecksum.calculate(frame, 0, 299)
        return frame
    }

    private fun chunkFrame(frame: ByteArray, chunkSize: Int = 20): List<ByteArray> {
        val chunks = mutableListOf<ByteArray>()
        var offset = 0
        while (offset < frame.size) {
            val length = minOf(chunkSize, frame.size - offset)
            chunks.add(frame.copyOfRange(offset, offset + length))
            offset += length
        }
        return chunks
    }

    @Test
    fun `full lifecycle - ready state, dual startup queries, metadata, continuous telemetry and watchdog recovery`() = runTest(testDispatcher) {
        // Step 1: Simulate connection state transition to Ready
        connectionStateFlow.value = BleConnectionState.Ready
        testScheduler.advanceUntilIdle()

        assertThat(repository.connectionState.value).isEqualTo(BleConnectionState.Ready)

        // Step 2: Verify 0x96 and 0x97 commands are emitted once in sequence
        assertThat(sentCommands).hasSize(2)
        assertThat(sentCommands[0][4]).isEqualTo(JkCommandBuilder.COMMAND_CELL_INFO) // 0x96
        assertThat(sentCommands[1][4]).isEqualTo(JkCommandBuilder.COMMAND_DEVICE_INFO) // 0x97

        // Step 3: Simulate BMS returning Frame 0x03 (Device info)
        val frame03 = buildFrame03(deviceName = "VINFAST VF5")
        for (chunk in chunkFrame(frame03)) {
            incomingDataFlow.emit(chunk)
            testScheduler.advanceTimeBy(10)
        }
        testScheduler.advanceUntilIdle()

        val deviceInfo = repository.deviceInfoFlow.value
        assertThat(deviceInfo).isNotNull()
        assertThat(deviceInfo?.deviceName).isEqualTo("VINFAST VF5")

        // Step 4: Simulate BMS autonomously streaming Frame 0x02
        val frame02 = buildFrame02(socPercent = 98, cellVoltagesMv = listOf(3300, 3305, 3295, 3300))
        for (chunk in chunkFrame(frame02)) {
            incomingDataFlow.emit(chunk)
            testScheduler.advanceTimeBy(10)
        }
        testScheduler.advanceUntilIdle()

        val telemetry = repository.telemetryFlow.value
        assertThat(telemetry).isNotNull()
        assertThat(telemetry?.stateOfCharge).isEqualTo(98)
        assertThat(telemetry?.cells).hasSize(4)
        assertThat(telemetry?.cells?.get(0)?.voltage).isEqualTo(3.3f)

        // Step 5: Advance virtual time by 12 seconds with silence -> watchdog triggers single recovery query
        val commandsBeforeSilence = sentCommands.size
        simulatedTimeMs += 12000L
        testScheduler.advanceTimeBy(12000L)
        testScheduler.advanceUntilIdle()

        // Expect watchdog triggered sendQueryTelemetryCommand() which sends 0x96 and 0x97
        val newCommands = sentCommands.subList(commandsBeforeSilence, sentCommands.size)
        assertThat(newCommands).hasSize(2)
        assertThat(newCommands[0][4]).isEqualTo(JkCommandBuilder.COMMAND_CELL_INFO)
        assertThat(newCommands[1][4]).isEqualTo(JkCommandBuilder.COMMAND_DEVICE_INFO)

        // Cleanup coroutines before test finishes
        repository.disconnect()
        repositoryScope.cancel()
    }
}
