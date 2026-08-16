package com.example.bms_skul9x

import com.example.bms_skul9x.data.ble.BleConnectionManager
import com.example.bms_skul9x.data.ble.BleScanner
import com.example.bms_skul9x.data.ble.model.BleConnectionState
import com.example.bms_skul9x.data.mock.MockJkBmsEngine
import com.example.bms_skul9x.data.protocol.JkFrameParser
import com.example.bms_skul9x.data.protocol.JkPacketAssembler
import com.example.bms_skul9x.data.repository.BmsRepositoryImpl
import com.example.bms_skul9x.ui.viewmodel.BmsUiIntent
import com.example.bms_skul9x.ui.viewmodel.BmsViewModel
import com.google.common.truth.Truth.assertThat
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EndToEndBmsIntegrationTest {

    private lateinit var testDispatcher: TestDispatcher
    private lateinit var repoScope: CoroutineScope

    private val mockBleScanner = mockk<BleScanner>(relaxed = true)
    private val mockBleConnectionManager = mockk<BleConnectionManager>(relaxed = true)

    private val incomingDataFlow = MutableSharedFlow<ByteArray>(extraBufferCapacity = 100)
    private val connectionStateFlow = MutableStateFlow<BleConnectionState>(BleConnectionState.Disconnected)

    private lateinit var mockEngine: MockJkBmsEngine
    private lateinit var repository: BmsRepositoryImpl
    private lateinit var viewModel: BmsViewModel

    @Before
    fun setUp() {
        testDispatcher = StandardTestDispatcher()
        repoScope = CoroutineScope(testDispatcher + SupervisorJob())
        Dispatchers.setMain(testDispatcher)

        mockEngine = MockJkBmsEngine(
            cellCount = 16,
            baseCellVoltageMv = 3320,
            baseCurrentMa = 12500,
            stateOfCharge = 85,
            totalCapacityMah = 100_000L,
            remainingCapacityMah = 85_000L,
            chargeMos = true,
            dischargeMos = true,
            balancer = true
        )

        every { mockBleScanner.discoveredDevices } returns MutableStateFlow(emptyList())
        every { mockBleScanner.isScanning } returns MutableStateFlow(false)
        every { mockBleConnectionManager.connectionState } returns connectionStateFlow
        every { mockBleConnectionManager.incomingDataFlow } returns incomingDataFlow

        repository = BmsRepositoryImpl(
            bleScanner = mockBleScanner,
            bleConnectionManager = mockBleConnectionManager,
            packetAssembler = JkPacketAssembler(),
            mockEngine = mockEngine,
            dispatcher = testDispatcher,
            scope = repoScope
        )

        viewModel = BmsViewModel(repository)
    }

    @After
    fun tearDown() {
        repository.disconnect()
        repoScope.cancel()
        Dispatchers.resetMain()
    }

    @Test
    fun `end-to-end flow from virtual mock engine chunk stream to BmsUiState`() = runTest(testDispatcher) {
        // 1. Initial State Check
        assertThat(viewModel.uiState.value.isConnected).isFalse()
        assertThat(viewModel.uiState.value.telemetry).isNull()

        // 2. Trigger Demo / Simulator Mode
        viewModel.onIntent(BmsUiIntent.StartDemoMode)

        // Advance through connection handshake delays and initial frame generation
        advanceTimeBy(600L)

        val state = viewModel.uiState.value
        assertThat(state.isConnected).isTrue()
        assertThat(state.isReady).isTrue()
        assertThat(state.selectedDevice?.displayName).contains("Virtual 16S Simulator")

        // 3. Verify Telemetry State
        val telemetry = state.telemetry
        assertThat(telemetry).isNotNull()
        assertThat(telemetry!!.cells).hasSize(16)
        assertThat(telemetry.stateOfCharge).isEqualTo(85)
        assertThat(telemetry.remainingCapacity).isEqualTo(85.0f)
        assertThat(telemetry.totalCapacity).isEqualTo(100.0f)
        assertThat(telemetry.switchState.chargeMos).isTrue()
        assertThat(telemetry.switchState.dischargeMos).isTrue()
        assertThat(telemetry.switchState.balancer).isTrue()

        // 4. Verify Derived Cell Statistics
        assertThat(state.deltaCellVoltageMv).isGreaterThan(0.0f)
        assertThat(state.minCellIndex).isAtLeast(1)
        assertThat(state.maxCellIndex).isAtLeast(1)
        assertThat(state.maxCellVoltage).isGreaterThan(state.minCellVoltage)
        assertThat(state.averageCellVoltage).isWithin(0.1f).of(3.320f)

        repository.disconnect()
    }

    @Test
    fun `end-to-end switch control intent alters simulated hardware telemetry`() = runTest(testDispatcher) {
        // Connect to demo mode
        viewModel.onIntent(BmsUiIntent.StartDemoMode)
        advanceTimeBy(600L)

        assertThat(viewModel.uiState.value.telemetry?.switchState?.chargeMos).isTrue()

        // Toggle Charge MOS off
        viewModel.onIntent(BmsUiIntent.ToggleChargeMos(false))
        advanceTimeBy(50L)

        val stateAfterToggle = viewModel.uiState.value
        assertThat(stateAfterToggle.telemetry?.switchState?.chargeMos).isFalse()
        assertThat(stateAfterToggle.telemetry?.current).isLessThan(0f) // Should transition to discharge

        // Toggle Balancer off
        viewModel.onIntent(BmsUiIntent.ToggleBalance(false))
        advanceTimeBy(50L)

        val stateAfterBalancerOff = viewModel.uiState.value
        assertThat(stateAfterBalancerOff.telemetry?.switchState?.balancer).isFalse()
        assertThat(stateAfterBalancerOff.telemetry?.cells?.none { it.isBalancing }).isTrue()

        repository.disconnect()
    }

    @Test
    fun `hardware BLE stream reassembles fragmented chunks and updates ViewModel reactively`() = runTest(testDispatcher) {
        // Switch hardware connection state to Ready
        connectionStateFlow.value = BleConnectionState.Ready
        testScheduler.runCurrent()

        // Generate a test frame and chunk it into 20-byte BLE packets
        val frame = mockEngine.generateFrame(step = 42)
        val chunks = mockEngine.chunkFrame(frame, chunkSize = 20)

        // Feed first 14 chunks -> Telemetry should remain null (incomplete frame)
        for (i in 0 until 14) {
            incomingDataFlow.emit(chunks[i])
            testScheduler.runCurrent()
            assertThat(viewModel.uiState.value.telemetry).isNull()
        }

        // Feed 15th (final) chunk -> Frame completes and triggers UI state update
        incomingDataFlow.emit(chunks[14])
        testScheduler.runCurrent()

        val telemetry = viewModel.uiState.value.telemetry
        assertThat(telemetry).isNotNull()
        assertThat(telemetry!!.cells).hasSize(16)
        assertThat(telemetry.stateOfCharge).isEqualTo(85)
    }

    @Test
    fun `stress test with 10_000 continuous frames reassembles with 100 percent success rate`() {
        val engine = MockJkBmsEngine(cellCount = 16)
        val assembler = JkPacketAssembler()

        var totalFramesDecoded = 0
        var totalChunksProcessed = 0
        val startTime = System.currentTimeMillis()

        for (step in 0 until 10_000) {
            val frame = engine.generateFrame(step)
            val chunks = engine.chunkFrame(frame, chunkSize = 20)

            for (chunk in chunks) {
                totalChunksProcessed++
                val assembledFrame = assembler.feed(chunk)
                if (assembledFrame != null) {
                    val telemetry = JkFrameParser.parse(assembledFrame)
                    if (telemetry != null && telemetry.cells.size == 16) {
                        totalFramesDecoded++
                    }
                }
            }
        }

        val elapsedTimeMs = System.currentTimeMillis() - startTime

        assertThat(totalChunksProcessed).isEqualTo(150_000) // 10,000 * 15 chunks
        assertThat(totalFramesDecoded).isEqualTo(10_000)    // 100% success rate
        println("Stress test finished: 10,000 frames (150,000 chunks) processed in ${elapsedTimeMs}ms (0 dropped)")
    }

    @Test
    fun `resilience test with mixed variable MTU chunk sizes reassembles cleanly`() {
        val engine = MockJkBmsEngine(cellCount = 16)
        val assembler = JkPacketAssembler()
        val chunkSizes = listOf(23, 50, 100, 75, 52) // Sum = 300 bytes

        var frameDecoded = false
        val frame = engine.generateFrame(step = 99)

        var offset = 0
        for (size in chunkSizes) {
            val chunk = frame.copyOfRange(offset, offset + size)
            offset += size

            val reassembled = assembler.feed(chunk)
            if (reassembled != null) {
                val telemetry = JkFrameParser.parse(reassembled)
                if (telemetry != null) {
                    frameDecoded = true
                }
            }
        }

        assertThat(frameDecoded).isTrue()
    }
}
