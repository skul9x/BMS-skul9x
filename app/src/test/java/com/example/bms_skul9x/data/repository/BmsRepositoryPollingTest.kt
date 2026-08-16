package com.example.bms_skul9x.data.repository

import com.example.bms_skul9x.data.ble.BleConnectionManager
import com.example.bms_skul9x.data.ble.BleScanner
import com.example.bms_skul9x.data.ble.model.BleConnectionState
import com.example.bms_skul9x.data.ble.model.BleDeviceItem
import com.example.bms_skul9x.data.ble.model.ReconnectStatus
import com.example.bms_skul9x.data.protocol.JkPacketAssembler
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.unmockkAll
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BmsRepositoryPollingTest {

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
        coEvery { bleConnectionManager.sendCommand(any()) } returns Result.success(Unit)
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `sendQueryTelemetryCommand is called once on Ready connection state`() = runTest {
        val testDispatcher = StandardTestDispatcher(testScheduler)
        val repository = BmsRepositoryImpl(
            bleScanner = bleScanner,
            bleConnectionManager = bleConnectionManager,
            packetAssembler = packetAssembler,
            dispatcher = testDispatcher,
            scope = backgroundScope,
            timeProvider = { testScheduler.currentTime }
        )

        // Initial state is Disconnected -> no commands sent
        coVerify(exactly = 0) { bleConnectionManager.sendCommand(any()) }

        // Transition to Ready -> initial query commands sent (0x96 and 0x97 = 2 commands)
        connectionStateFlow.value = BleConnectionState.Ready
        testScheduler.advanceTimeBy(100)

        coVerify(exactly = 2) { bleConnectionManager.sendCommand(any()) }
    }

    @Test
    fun `no duplicate queries sent while incoming telemetry stream is active`() = runTest {
        val testDispatcher = StandardTestDispatcher(testScheduler)
        val repository = BmsRepositoryImpl(
            bleScanner = bleScanner,
            bleConnectionManager = bleConnectionManager,
            packetAssembler = packetAssembler,
            dispatcher = testDispatcher,
            scope = backgroundScope,
            timeProvider = { testScheduler.currentTime }
        )

        connectionStateFlow.value = BleConnectionState.Ready
        testScheduler.advanceTimeBy(100)
        coVerify(exactly = 2) { bleConnectionManager.sendCommand(any()) }

        val dummyChunk = byteArrayOf(0x55, 0xAA.toByte(), 0xEB.toByte(), 0x90.toByte())

        // Simulate incoming data stream arriving every 2000ms for 14 seconds
        for (i in 1..7) {
            testScheduler.advanceTimeBy(2000)
            incomingDataFlow.emit(dummyChunk)
        }

        // Total time elapsed: ~14.1s. Since data arrived regularly (<10s idle), no watchdog query triggered
        coVerify(exactly = 2) { bleConnectionManager.sendCommand(any()) }
    }

    @Test
    fun `watchdog sends keepalive probe only after 10s of complete stream silence`() = runTest {
        val testDispatcher = StandardTestDispatcher(testScheduler)
        val repository = BmsRepositoryImpl(
            bleScanner = bleScanner,
            bleConnectionManager = bleConnectionManager,
            packetAssembler = packetAssembler,
            dispatcher = testDispatcher,
            scope = backgroundScope,
            timeProvider = { testScheduler.currentTime }
        )

        connectionStateFlow.value = BleConnectionState.Ready
        testScheduler.advanceTimeBy(100)
        coVerify(exactly = 2) { bleConnectionManager.sendCommand(any()) }

        // Advance 9000ms -> under 10000ms idle threshold, no new queries
        testScheduler.advanceTimeBy(9000)
        coVerify(exactly = 2) { bleConnectionManager.sendCommand(any()) }

        // Advance another 2000ms -> total elapsed 11.1s (>10s idle threshold), watchdog should trigger
        testScheduler.advanceTimeBy(2000)
        coVerify(exactly = 4) { bleConnectionManager.sendCommand(any()) }
    }

    @Test
    fun `polling watchdog stops cleanly when disconnected or error occurs`() = runTest {
        val testDispatcher = StandardTestDispatcher(testScheduler)
        val repository = BmsRepositoryImpl(
            bleScanner = bleScanner,
            bleConnectionManager = bleConnectionManager,
            packetAssembler = packetAssembler,
            dispatcher = testDispatcher,
            scope = backgroundScope,
            timeProvider = { testScheduler.currentTime }
        )

        connectionStateFlow.value = BleConnectionState.Ready
        testScheduler.advanceTimeBy(100)
        coVerify(exactly = 2) { bleConnectionManager.sendCommand(any()) }

        // Disconnect
        connectionStateFlow.value = BleConnectionState.Disconnected
        testScheduler.advanceTimeBy(30000)

        // No additional commands sent while disconnected
        coVerify(exactly = 2) { bleConnectionManager.sendCommand(any()) }
    }
}
