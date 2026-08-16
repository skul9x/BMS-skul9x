package com.example.bms_skul9x.domain.usecase

import android.bluetooth.BluetoothDevice
import com.example.bms_skul9x.data.ble.model.BleConnectionState
import com.example.bms_skul9x.data.ble.model.BleDeviceItem
import com.example.bms_skul9x.data.ble.model.ReconnectStatus
import com.example.bms_skul9x.data.protocol.model.BmsAlarms
import com.example.bms_skul9x.data.protocol.model.BmsSwitchState
import com.example.bms_skul9x.data.protocol.model.JkBmsTelemetry
import com.example.bms_skul9x.data.protocol.model.JkProtocolVersion
import com.example.bms_skul9x.data.protocol.model.TemperatureData
import com.example.bms_skul9x.domain.repository.BmsRepository
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test

class BmsUseCasesTest {

    private val repository = mockk<BmsRepository>(relaxed = true)

    private val discoveredDevicesFlow = MutableStateFlow<List<BleDeviceItem>>(emptyList())
    private val isScanningFlow = MutableStateFlow(false)
    private val connectionStateFlow = MutableStateFlow<BleConnectionState>(BleConnectionState.Disconnected)
    private val reconnectStatusFlow = MutableStateFlow<ReconnectStatus>(ReconnectStatus.Idle)
    private val telemetryFlow = MutableStateFlow<JkBmsTelemetry?>(null)

    @Before
    fun setUp() {
        every { repository.discoveredDevices } returns discoveredDevicesFlow
        every { repository.isScanning } returns isScanningFlow
        every { repository.connectionState } returns connectionStateFlow
        every { repository.reconnectStatus } returns reconnectStatusFlow
        every { repository.telemetryFlow } returns telemetryFlow
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `ScanDevicesUseCase delegates operations correctly`() {
        val useCase = ScanDevicesUseCase(repository)

        every { repository.startScan(12_000L) } returns true
        val started = useCase.startScan(12_000L)
        assertThat(started).isTrue()
        verify { repository.startScan(12_000L) }

        useCase.stopScan()
        verify { repository.stopScan() }

        useCase.clearDevices()
        verify { repository.clearDiscoveredDevices() }

        assertThat(useCase.discoveredDevices.value).isEmpty()
        assertThat(useCase.isScanning.value).isFalse()
    }

    @Test
    fun `ConnectBmsUseCase delegates connection lifecycle methods`() {
        val useCase = ConnectBmsUseCase(repository)

        every { repository.connect("11:22:33:44:55:66", true) } returns true
        val connected = useCase.connect("11:22:33:44:55:66", true)
        assertThat(connected).isTrue()
        verify { repository.connect("11:22:33:44:55:66", true) }

        val mockDevice = mockk<BluetoothDevice>(relaxed = true)
        useCase.connect(mockDevice, false)
        verify { repository.connect(mockDevice, false) }

        useCase.disconnect()
        verify { repository.disconnect() }

        assertThat(useCase.connectionState.value).isEqualTo(BleConnectionState.Disconnected)
        assertThat(useCase.reconnectStatus.value).isEqualTo(ReconnectStatus.Idle)
    }

    @Test
    fun `ObserveTelemetryUseCase exposes telemetry stream and supports refresh`() = runTest {
        val useCase = ObserveTelemetryUseCase(repository)

        val sampleTelemetry = JkBmsTelemetry(
            totalVoltage = 51.2f,
            current = 10.0f,
            power = 512.0f,
            stateOfCharge = 90,
            remainingCapacity = 90.0f,
            totalCapacity = 100.0f,
            cycleCount = 10L,
            cycleCapacity = 900.0f,
            upTimeSeconds = 1000L,
            protocolVersion = JkProtocolVersion.JK02_24S,
            cells = emptyList(),
            temperatures = TemperatureData(25f, 24f, 24f),
            switchState = BmsSwitchState(chargeMos = true, dischargeMos = true, balancer = true),
            alarms = BmsAlarms.fromBitmask(0L)
        )
        telemetryFlow.value = sampleTelemetry

        assertThat(useCase().value).isEqualTo(sampleTelemetry)

        coEvery { repository.sendQueryTelemetryCommand() } returns Result.success(Unit)
        val result = useCase.refresh()
        assertThat(result.isSuccess).isTrue()
        coVerify { repository.sendQueryTelemetryCommand() }
    }

    @Test
    fun `ControlBmsSwitchUseCase controls switches by enum and direct methods`() = runTest {
        val useCase = ControlBmsSwitchUseCase(repository)
        coEvery { repository.toggleChargeMos(any()) } returns Result.success(Unit)
        coEvery { repository.toggleDischargeMos(any()) } returns Result.success(Unit)
        coEvery { repository.toggleBalance(any()) } returns Result.success(Unit)

        useCase.toggleChargeMos(true)
        coVerify { repository.toggleChargeMos(true) }

        useCase.toggleDischargeMos(false)
        coVerify { repository.toggleDischargeMos(false) }

        useCase.toggleBalance(true)
        coVerify { repository.toggleBalance(true) }

        useCase.toggleSwitch(BmsSwitch.CHARGE_MOS, false)
        coVerify { repository.toggleChargeMos(false) }

        useCase.toggleSwitch(BmsSwitch.DISCHARGE_MOS, true)
        coVerify { repository.toggleDischargeMos(true) }

        useCase.toggleSwitch(BmsSwitch.BALANCER, false)
        coVerify { repository.toggleBalance(false) }
    }
}
