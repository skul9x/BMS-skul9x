package com.example.bms_skul9x.ui.viewmodel

import com.example.bms_skul9x.data.ble.model.BleConnectionState
import com.example.bms_skul9x.data.ble.model.BleDeviceItem
import com.example.bms_skul9x.data.ble.model.ReconnectStatus
import com.example.bms_skul9x.data.protocol.model.BmsAlarms
import com.example.bms_skul9x.data.protocol.model.BmsSwitchState
import com.example.bms_skul9x.data.protocol.model.CellVoltage
import com.example.bms_skul9x.data.protocol.model.JkBmsTelemetry
import com.example.bms_skul9x.data.protocol.model.JkProtocolVersion
import com.example.bms_skul9x.data.protocol.model.TemperatureData
import com.example.bms_skul9x.domain.repository.BmsRepository
import com.example.bms_skul9x.domain.usecase.BmsSwitch
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BmsViewModelTest {

    private val repository = mockk<BmsRepository>(relaxed = true)
    private val testDispatcher = StandardTestDispatcher()

    private val discoveredDevicesFlow = MutableStateFlow<List<BleDeviceItem>>(emptyList())
    private val isScanningFlow = MutableStateFlow(false)
    private val connectionStateFlow = MutableStateFlow<BleConnectionState>(BleConnectionState.Disconnected)
    private val reconnectStatusFlow = MutableStateFlow<ReconnectStatus>(ReconnectStatus.Idle)
    private val telemetryFlow = MutableStateFlow<JkBmsTelemetry?>(null)

    private lateinit var viewModel: BmsViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        every { repository.discoveredDevices } returns discoveredDevicesFlow
        every { repository.isScanning } returns isScanningFlow
        every { repository.connectionState } returns connectionStateFlow
        every { repository.reconnectStatus } returns reconnectStatusFlow
        every { repository.telemetryFlow } returns telemetryFlow

        viewModel = BmsViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        io.mockk.unmockkAll()
    }

    @Test
    fun `initial state reflects default repository values`() {
        val state = viewModel.uiState.value
        assertThat(state.devices).isEmpty()
        assertThat(state.isScanning).isFalse()
        assertThat(state.connectionState).isEqualTo(BleConnectionState.Disconnected)
        assertThat(state.reconnectStatus).isEqualTo(ReconnectStatus.Idle)
        assertThat(state.telemetry).isNull()
        assertThat(state.isConnected).isFalse()
        assertThat(state.isReady).isFalse()
        assertThat(state.isConnecting).isFalse()
    }

    @Test
    fun `OnDeviceSelected intent sets selected device and starts connection`() = runTest(testDispatcher) {
        val deviceItem = BleDeviceItem(
            address = "AA:BB:CC:DD:EE:FF",
            name = "JK-B2A24S",
            rssi = -60
        )
        every { repository.connect(deviceItem.address, true) } returns true

        viewModel.onIntent(BmsUiIntent.SelectDevice(deviceItem))
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.selectedDevice).isEqualTo(deviceItem)
        verify { repository.connect(deviceItem.address, true) }

        // Transition through connecting states
        connectionStateFlow.value = BleConnectionState.Connecting
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.isConnecting).isTrue()
        assertThat(viewModel.uiState.value.isConnected).isFalse()

        connectionStateFlow.value = BleConnectionState.Connected
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.isConnected).isTrue()
        assertThat(viewModel.uiState.value.isReady).isFalse()

        connectionStateFlow.value = BleConnectionState.Ready
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.isReady).isTrue()
        assertThat(viewModel.uiState.value.isConnected).isTrue()
    }

    @Test
    fun `cell delta voltage and max min cell metrics are correctly computed in BmsUiState`() = runTest(testDispatcher) {
        val cells = listOf(
            CellVoltage(cellIndex = 1, voltage = 3.300f, resistance = 0.001f, isMinCell = true),
            CellVoltage(cellIndex = 2, voltage = 3.315f, resistance = 0.001f),
            CellVoltage(cellIndex = 3, voltage = 3.320f, resistance = 0.001f),
            CellVoltage(cellIndex = 4, voltage = 3.325f, resistance = 0.001f, isMaxCell = true)
        )

        val telemetry = JkBmsTelemetry(
            totalVoltage = 13.260f,
            current = 15.0f,
            power = 198.9f,
            stateOfCharge = 80,
            remainingCapacity = 80.0f,
            totalCapacity = 100.0f,
            cycleCount = 5L,
            cycleCapacity = 400.0f,
            upTimeSeconds = 3600L,
            protocolVersion = JkProtocolVersion.JK02_24S,
            cells = cells,
            temperatures = TemperatureData(30.0f, 25.0f, 25.0f),
            switchState = BmsSwitchState(chargeMos = true, dischargeMos = true, balancer = false),
            alarms = BmsAlarms.fromBitmask(0L),
            deltaCellVoltage = 0.025f,
            averageCellVoltage = 3.315f,
            minCellVoltage = 3.300f,
            maxCellVoltage = 3.325f,
            minCellIndex = 1,
            maxCellIndex = 4
        )

        telemetryFlow.value = telemetry
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state.telemetry).isEqualTo(telemetry)
        assertThat(state.deltaCellVoltageMv).isEqualTo(25.0f) // 0.025 * 1000 = 25 mV
        assertThat(state.averageCellVoltage).isEqualTo(3.315f)
        assertThat(state.minCellIndex).isEqualTo(1)
        assertThat(state.maxCellIndex).isEqualTo(4)
        assertThat(state.minCellVoltage).isEqualTo(3.300f)
        assertThat(state.maxCellVoltage).isEqualTo(3.325f)
    }

    @Test
    fun `scan intents control scanner and update discovered devices`() = runTest(testDispatcher) {
        every { repository.startScan(any()) } returns true

        viewModel.onIntent(BmsUiIntent.StartScan(10_000L))
        advanceUntilIdle()
        verify { repository.startScan(10_000L) }

        viewModel.onIntent(BmsUiIntent.StopScan)
        advanceUntilIdle()
        verify { repository.stopScan() }

        viewModel.onIntent(BmsUiIntent.ClearDiscoveredDevices)
        advanceUntilIdle()
        verify { repository.clearDiscoveredDevices() }

        val devices = listOf(
            BleDeviceItem(address = "11:22:33:44:55:66", name = "BMS 1", rssi = -50),
            BleDeviceItem(address = "AA:BB:CC:DD:EE:FF", name = "BMS 2", rssi = -70)
        )
        discoveredDevicesFlow.value = devices
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.devices).isEqualTo(devices)
    }

    @Test
    fun `switch control intents invoke repository and update user message`() = runTest(testDispatcher) {
        coEvery { repository.toggleChargeMos(true) } returns Result.success(Unit)
        coEvery { repository.toggleDischargeMos(false) } returns Result.success(Unit)
        coEvery { repository.toggleBalance(true) } returns Result.success(Unit)

        viewModel.onIntent(BmsUiIntent.ToggleChargeMos(true))
        advanceUntilIdle()
        coVerify { repository.toggleChargeMos(true) }
        assertThat(viewModel.uiState.value.userMessage).contains("Charge MOS")
        assertThat(viewModel.uiState.value.isError).isFalse()

        viewModel.onIntent(BmsUiIntent.ToggleDischargeMos(false))
        advanceUntilIdle()
        coVerify { repository.toggleDischargeMos(false) }

        viewModel.onIntent(BmsUiIntent.ToggleBalance(true))
        advanceUntilIdle()
        coVerify { repository.toggleBalance(true) }

        viewModel.onIntent(BmsUiIntent.ToggleSwitch(BmsSwitch.CHARGE_MOS, false))
        advanceUntilIdle()
        coVerify { repository.toggleChargeMos(false) }
    }

    @Test
    fun `disconnect intent triggers repository disconnect`() = runTest(testDispatcher) {
        viewModel.onIntent(BmsUiIntent.Disconnect)
        advanceUntilIdle()
        verify { repository.disconnect() }
    }

    @Test
    fun `export data sets formatted message when telemetry is present`() = runTest(testDispatcher) {
        // Without telemetry
        viewModel.onIntent(BmsUiIntent.ExportData)
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.isError).isTrue()

        // With telemetry
        val telemetry = JkBmsTelemetry(
            totalVoltage = 53.2f,
            current = 10.0f,
            power = 532.0f,
            stateOfCharge = 85,
            remainingCapacity = 85.0f,
            totalCapacity = 100.0f,
            cycleCount = 12L,
            cycleCapacity = 1200.0f,
            upTimeSeconds = 5000L,
            protocolVersion = JkProtocolVersion.JK02_24S,
            cells = emptyList(),
            temperatures = TemperatureData(25f, 24f, 24f),
            switchState = BmsSwitchState(chargeMos = true, dischargeMos = true, balancer = true),
            alarms = BmsAlarms.fromBitmask(0L)
        )
        telemetryFlow.value = telemetry
        advanceUntilIdle()

        viewModel.onIntent(BmsUiIntent.ExportData)
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.userMessage).contains("SoC 85%")
        assertThat(viewModel.uiState.value.isError).isFalse()

        viewModel.onIntent(BmsUiIntent.ClearUserMessage)
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.userMessage).isNull()
    }

    @Test
    fun `error connection state updates userMessage and isError`() = runTest(testDispatcher) {
        connectionStateFlow.value = BleConnectionState.Error("GATT 133 Connection Timeout")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state.isError).isTrue()
        assertThat(state.userMessage).isEqualTo("GATT 133 Connection Timeout")
    }

    @Test
    fun `reconnect status updates userMessage`() = runTest(testDispatcher) {
        reconnectStatusFlow.value = ReconnectStatus.Reconnecting(attempt = 2, maxAttempts = 5, delayMs = 2000L)
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.userMessage).contains("Reconnecting attempt 2/5")

        reconnectStatusFlow.value = ReconnectStatus.Failed("Max attempts reached")
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.isError).isTrue()
        assertThat(viewModel.uiState.value.userMessage).contains("Auto-reconnect failed")
    }
}
