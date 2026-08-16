package com.example.bms_skul9x.data.repository

import android.bluetooth.BluetoothDevice
import com.example.bms_skul9x.data.ble.BleConnectionManager
import com.example.bms_skul9x.data.ble.BleScanner
import com.example.bms_skul9x.data.ble.model.BleConnectionState
import com.example.bms_skul9x.data.ble.model.BleDeviceItem
import com.example.bms_skul9x.data.ble.model.ReconnectStatus
import com.example.bms_skul9x.data.protocol.JkChecksum
import com.example.bms_skul9x.data.protocol.JkCommandBuilder
import com.example.bms_skul9x.data.protocol.JkPacketAssembler
import com.example.bms_skul9x.data.protocol.model.JkProtocolVersion
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BmsRepositoryImplTest {

    private val bleScanner = mockk<BleScanner>(relaxed = true)
    private val bleConnectionManager = mockk<BleConnectionManager>(relaxed = true)
    private var packetAssembler = JkPacketAssembler()

    private val discoveredDevicesFlow = MutableStateFlow<List<BleDeviceItem>>(emptyList())
    private val isScanningFlow = MutableStateFlow(false)
    private val connectionStateFlow = MutableStateFlow<BleConnectionState>(BleConnectionState.Disconnected)
    private val reconnectStatusFlow = MutableStateFlow<ReconnectStatus>(ReconnectStatus.Idle)
    private val incomingDataFlow = MutableSharedFlow<ByteArray>(extraBufferCapacity = 64)

    @Before
    fun setUp() {
        packetAssembler = JkPacketAssembler()
        every { bleScanner.discoveredDevices } returns discoveredDevicesFlow
        every { bleScanner.isScanning } returns isScanningFlow
        every { bleConnectionManager.connectionState } returns connectionStateFlow
        every { bleConnectionManager.reconnectStatus } returns reconnectStatusFlow
        every { bleConnectionManager.incomingDataFlow } returns incomingDataFlow
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    private fun createValid300ByteFrame(
        protocolByte: Byte = 0x02,
        cellVoltagesMv: List<Int> = listOf(3300, 3310, 3290, 3305),
        totalVoltageMv: Long = 13205L,
        currentMa: Int = 5000,
        mosTempDeci: Short = 350,
        batteryTemp1Deci: Short = 250,
        batteryTemp2Deci: Short = 245,
        socPercent: Int = 85,
        remainingCapacityMah: Long = 85000L,
        totalCapacityMah: Long = 100000L,
        cycleCount: Long = 42L,
        cycleCapacityMah: Long = 4200000L,
        upTimeSec: Long = 3600L,
        chargeMos: Boolean = true,
        dischargeMos: Boolean = true,
        balancer: Boolean = true,
        errorBitmask: Long = 0L,
        balancingBitmap: Long = 0b0010L
    ): ByteArray {
        val frame = ByteArray(300)
        // Preamble
        frame[0] = 0x55.toByte()
        frame[1] = 0xAA.toByte()
        frame[2] = 0xEB.toByte()
        frame[3] = 0x90.toByte()
        frame[4] = protocolByte
        frame[5] = 0x01 // Frame counter

        val version = JkProtocolVersion.fromByte(protocolByte)
        val offset = version.offsetShift

        // Cell Voltages (6 + i*2)
        for (i in cellVoltagesMv.indices) {
            val mv = cellVoltagesMv[i]
            frame[6 + i * 2] = (mv and 0xFF).toByte()
            frame[6 + i * 2 + 1] = ((mv shr 8) and 0xFF).toByte()
        }

        // MOS Temp (112 + offset)
        frame[112 + offset] = (mosTempDeci.toInt() and 0xFF).toByte()
        frame[112 + offset + 1] = ((mosTempDeci.toInt() shr 8) and 0xFF).toByte()

        // Battery Temp 1 & 2 at 130 + offset & 132 + offset
        frame[130 + offset] = (batteryTemp1Deci.toInt() and 0xFF).toByte()
        frame[130 + offset + 1] = ((batteryTemp1Deci.toInt() shr 8) and 0xFF).toByte()

        frame[132 + offset] = (batteryTemp2Deci.toInt() and 0xFF).toByte()
        frame[132 + offset + 1] = ((batteryTemp2Deci.toInt() shr 8) and 0xFF).toByte()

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

        // Error Bitmask (134 + offset, 4 bytes uint32 LE)
        frame[134 + offset] = (errorBitmask and 0xFF).toByte()
        frame[134 + offset + 1] = ((errorBitmask shr 8) and 0xFF).toByte()
        frame[134 + offset + 2] = ((errorBitmask shr 16) and 0xFF).toByte()
        frame[134 + offset + 3] = ((errorBitmask shr 24) and 0xFF).toByte()

        // Balancing Bitmap (138 + offset, 4 bytes uint32 LE)
        frame[138 + offset] = (balancingBitmap and 0xFF).toByte()
        frame[138 + offset + 1] = ((balancingBitmap shr 8) and 0xFF).toByte()
        frame[138 + offset + 2] = ((balancingBitmap shr 16) and 0xFF).toByte()
        frame[138 + offset + 3] = ((balancingBitmap shr 24) and 0xFF).toByte()

        // SoC (141 + offset, 1 byte uint8)
        frame[141 + offset] = socPercent.toByte()

        // Remaining Capacity (142 + offset, 4 bytes uint32 LE)
        frame[142 + offset] = (remainingCapacityMah and 0xFF).toByte()
        frame[142 + offset + 1] = ((remainingCapacityMah shr 8) and 0xFF).toByte()
        frame[142 + offset + 2] = ((remainingCapacityMah shr 16) and 0xFF).toByte()
        frame[142 + offset + 3] = ((remainingCapacityMah shr 24) and 0xFF).toByte()

        // Total Capacity (146 + offset, 4 bytes uint32 LE)
        frame[146 + offset] = (totalCapacityMah and 0xFF).toByte()
        frame[146 + offset + 1] = ((totalCapacityMah shr 8) and 0xFF).toByte()
        frame[146 + offset + 2] = ((totalCapacityMah shr 16) and 0xFF).toByte()
        frame[146 + offset + 3] = ((totalCapacityMah shr 24) and 0xFF).toByte()

        // Cycle Count (150 + offset, 4 bytes uint32 LE)
        frame[150 + offset] = (cycleCount and 0xFF).toByte()
        frame[150 + offset + 1] = ((cycleCount shr 8) and 0xFF).toByte()
        frame[150 + offset + 2] = ((cycleCount shr 16) and 0xFF).toByte()
        frame[150 + offset + 3] = ((cycleCount shr 24) and 0xFF).toByte()

        // Cycle Capacity (154 + offset, 4 bytes uint32 LE)
        frame[154 + offset] = (cycleCapacityMah and 0xFF).toByte()
        frame[154 + offset + 1] = ((cycleCapacityMah shr 8) and 0xFF).toByte()
        frame[154 + offset + 2] = ((cycleCapacityMah shr 16) and 0xFF).toByte()
        frame[154 + offset + 3] = ((cycleCapacityMah shr 24) and 0xFF).toByte()

        // Up Time (162 + offset, 4 bytes uint32 LE)
        frame[162 + offset] = (upTimeSec and 0xFF).toByte()
        frame[162 + offset + 1] = ((upTimeSec shr 8) and 0xFF).toByte()
        frame[162 + offset + 2] = ((upTimeSec shr 16) and 0xFF).toByte()
        frame[162 + offset + 3] = ((upTimeSec shr 24) and 0xFF).toByte()

        // Switch States
        frame[166 + offset] = if (chargeMos) 0x01 else 0x00
        frame[167 + offset] = if (dischargeMos) 0x01 else 0x00
        frame[169 + offset] = if (balancer) 0x01 else 0x00

        // CRC
        frame[299] = JkChecksum.calculate(frame, 0, 299)
        return frame
    }

    @Test
    fun `raw BLE packet arrival through packet assembler decodes telemetry to telemetryFlow`() = runTest {
        val testDispatcher = kotlinx.coroutines.test.UnconfinedTestDispatcher(testScheduler)
        val repository = BmsRepositoryImpl(
            bleScanner = bleScanner,
            bleConnectionManager = bleConnectionManager,
            packetAssembler = packetAssembler,
            dispatcher = testDispatcher,
            scope = backgroundScope,
            defaultPollingIntervalMs = 1000L
        )

        val fullFrame = createValid300ByteFrame()
        val chunk1 = fullFrame.copyOfRange(0, 100)
        val chunk2 = fullFrame.copyOfRange(100, 200)
        val chunk3 = fullFrame.copyOfRange(200, 300)

        // Before emitting chunks, telemetryFlow is null
        assertThat(repository.telemetryFlow.value).isNull()

        // Emit chunks in sequence
        incomingDataFlow.emit(chunk1)
        assertThat(repository.telemetryFlow.value).isNull()

        incomingDataFlow.emit(chunk2)
        assertThat(repository.telemetryFlow.value).isNull()

        incomingDataFlow.emit(chunk3)

        // After all chunks arrive and reassemble, telemetry is emitted
        val telemetry = repository.telemetryFlow.value
        assertThat(telemetry).isNotNull()
        assertThat(telemetry!!.stateOfCharge).isEqualTo(85)
        assertThat(telemetry.totalVoltage).isWithin(0.001f).of(13.205f)
        assertThat(telemetry.current).isWithin(0.001f).of(5.0f)
        assertThat(telemetry.cells).hasSize(4)
        assertThat(telemetry.switchState.chargeMos).isTrue()
    }

    @Test
    fun `polling timer automatically dispatches query command when Ready`() = runTest {
        val testDispatcher = StandardTestDispatcher(testScheduler)
        val repository = BmsRepositoryImpl(
            bleScanner = bleScanner,
            bleConnectionManager = bleConnectionManager,
            packetAssembler = packetAssembler,
            dispatcher = testDispatcher,
            scope = backgroundScope,
            defaultPollingIntervalMs = 1000L
        )
        coEvery { bleConnectionManager.sendCommand(any()) } returns Result.success(Unit)

        // Transition connectionState to Ready
        connectionStateFlow.value = BleConnectionState.Ready
        testScheduler.advanceTimeBy(50) // immediate first query

        coVerify(atLeast = 1) { bleConnectionManager.sendCommand(any()) }

        // Advance by 1000ms -> should trigger another query
        testScheduler.advanceTimeBy(1050)
        coVerify(atLeast = 2) { bleConnectionManager.sendCommand(any()) }

        // Advance by another 1000ms
        testScheduler.advanceTimeBy(1050)
        coVerify(atLeast = 3) { bleConnectionManager.sendCommand(any()) }
    }

    @Test
    fun `polling timer stops when connection drops to Disconnected or Error`() = runTest {
        val testDispatcher = StandardTestDispatcher(testScheduler)
        val repository = BmsRepositoryImpl(
            bleScanner = bleScanner,
            bleConnectionManager = bleConnectionManager,
            packetAssembler = packetAssembler,
            dispatcher = testDispatcher,
            scope = backgroundScope,
            defaultPollingIntervalMs = 1000L
        )
        coEvery { bleConnectionManager.sendCommand(any()) } returns Result.success(Unit)

        connectionStateFlow.value = BleConnectionState.Ready
        testScheduler.advanceTimeBy(50)
        coVerify(atLeast = 1) { bleConnectionManager.sendCommand(any()) }

        // Disconnect
        connectionStateFlow.value = BleConnectionState.Disconnected
        testScheduler.advanceTimeBy(3000)

        // No additional commands should be sent while disconnected
        coVerify(atMost = 2) { bleConnectionManager.sendCommand(any()) }
    }

    @Test
    fun `toggle switches send corresponding command bytes`() = runTest {
        val testDispatcher = StandardTestDispatcher(testScheduler)
        val repository = BmsRepositoryImpl(
            bleScanner = bleScanner,
            bleConnectionManager = bleConnectionManager,
            packetAssembler = packetAssembler,
            dispatcher = testDispatcher,
            scope = backgroundScope,
            defaultPollingIntervalMs = 1000L
        )
        coEvery { bleConnectionManager.sendCommand(any()) } returns Result.success(Unit)

        repository.toggleChargeMos(true)
        testScheduler.advanceUntilIdle()
        val chargeMosExpected = JkCommandBuilder.buildToggleChargeMos(true)
        coVerify { bleConnectionManager.sendCommand(chargeMosExpected) }

        repository.toggleDischargeMos(false)
        testScheduler.advanceUntilIdle()
        val dischargeMosExpected = JkCommandBuilder.buildToggleDischargeMos(false)
        coVerify { bleConnectionManager.sendCommand(dischargeMosExpected) }

        repository.toggleBalance(true)
        testScheduler.advanceUntilIdle()
        val balancerExpected = JkCommandBuilder.buildToggleBalancer(true)
        coVerify { bleConnectionManager.sendCommand(balancerExpected) }
    }

    @Test
    fun `scan and connection methods delegate properly`() = runTest {
        val testDispatcher = StandardTestDispatcher(testScheduler)
        val repository = BmsRepositoryImpl(
            bleScanner = bleScanner,
            bleConnectionManager = bleConnectionManager,
            packetAssembler = packetAssembler,
            dispatcher = testDispatcher,
            scope = backgroundScope,
            defaultPollingIntervalMs = 1000L
        )

        every { bleScanner.startScan(any()) } returns true
        val startResult = repository.startScan(10_000L)
        assertThat(startResult).isTrue()
        verify { bleScanner.startScan(10_000L) }

        repository.stopScan()
        verify { bleScanner.stopScan() }

        repository.clearDiscoveredDevices()
        verify { bleScanner.clearDiscoveredDevices() }

        val mockDevice = mockk<BluetoothDevice>(relaxed = true)
        repository.connect(mockDevice, enableAutoReconnect = true)
        verify { bleConnectionManager.connect(mockDevice, null, true) }

        every { bleConnectionManager.connect("AA:BB:CC:DD:EE:FF", null, true) } returns true
        val connectResult = repository.connect("AA:BB:CC:DD:EE:FF", enableAutoReconnect = true)
        assertThat(connectResult).isTrue()
        verify { bleConnectionManager.connect("AA:BB:CC:DD:EE:FF", null, true) }

        repository.disconnect()
        verify { bleConnectionManager.disconnect() }
    }

    @Test
    fun `stopPolling and startPolling modify polling status`() = runTest {
        val testDispatcher = StandardTestDispatcher(testScheduler)
        val repository = BmsRepositoryImpl(
            bleScanner = bleScanner,
            bleConnectionManager = bleConnectionManager,
            packetAssembler = packetAssembler,
            dispatcher = testDispatcher,
            scope = backgroundScope,
            defaultPollingIntervalMs = 1000L
        )
        coEvery { bleConnectionManager.sendCommand(any()) } returns Result.success(Unit)

        // Set to Ready -> auto-starts polling
        connectionStateFlow.value = BleConnectionState.Ready
        testScheduler.advanceTimeBy(50)
        coVerify(atLeast = 1) { bleConnectionManager.sendCommand(any()) }

        // Stop polling
        repository.stopPolling()
        testScheduler.advanceTimeBy(2000)
        // Command count should remain unchanged (at most 2 from initial ready)
        coVerify(atMost = 2) { bleConnectionManager.sendCommand(any()) }

        // Restart polling with 500ms
        repository.startPolling(500L)
        testScheduler.advanceTimeBy(1100)

        coVerify(atLeast = 3) { bleConnectionManager.sendCommand(any()) }
    }
}
