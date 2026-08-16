package com.example.bms_skul9x.e2e

import com.example.bms_skul9x.data.ble.model.BleConnectionState
import com.example.bms_skul9x.data.ble.model.BleDeviceItem
import com.example.bms_skul9x.domain.model.BmsPasswordType
import com.example.bms_skul9x.domain.repository.BmsPasswordRepository
import com.example.bms_skul9x.domain.repository.BmsRepository
import com.example.bms_skul9x.ui.viewmodel.BmsUiIntent
import com.example.bms_skul9x.ui.viewmodel.BmsViewModel
import com.example.bms_skul9x.data.ble.model.ReconnectStatus
import com.example.bms_skul9x.data.protocol.model.JkBmsTelemetry
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BmsPasswordConnectionE2ETest {
    private val testDispatcher = StandardTestDispatcher()
    private val bmsRepository: BmsRepository = mockk(relaxed = true)
    private val passwordRepository: BmsPasswordRepository = mockk(relaxed = true)
    private val discoveredDevicesFlow = MutableStateFlow<List<BleDeviceItem>>(emptyList())
    private val isScanningFlow = MutableStateFlow(false)
    private val connectionStateFlow = MutableStateFlow<BleConnectionState>(BleConnectionState.Disconnected)
    private val reconnectStatusFlow = MutableStateFlow<ReconnectStatus>(ReconnectStatus.Idle)
    private val telemetryFlow = MutableStateFlow<JkBmsTelemetry?>(null)
    private lateinit var viewModel: BmsViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        every { bmsRepository.discoveredDevices } returns discoveredDevicesFlow
        every { bmsRepository.isScanning } returns isScanningFlow
        every { bmsRepository.connectionState } returns connectionStateFlow
        every { bmsRepository.reconnectStatus } returns reconnectStatusFlow
        every { bmsRepository.telemetryFlow } returns telemetryFlow
        viewModel = BmsViewModel(bmsRepository, passwordRepository = passwordRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun full_e2e_successful_password_connection_flow() = runTest {
        val device = BleDeviceItem(address = "C8:47:8C:EA:D3:F7", name = "JK-B2A16S", rssi = -65)
        coEvery { passwordRepository.getSavedPassword(device.address, BmsPasswordType.CONNECTION) } returns null

        // 1. User clicks connect
        viewModel.onIntent(BmsUiIntent.RequestConnect(device))
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(viewModel.uiState.value.showPasswordDialog)

        // 2. User submits password "1234"
        viewModel.onIntent(BmsUiIntent.SubmitPassword(device, "1234", remember = true))
        testDispatcher.scheduler.advanceUntilIdle()

        // 3. BLE handshake progresses
        connectionStateFlow.value = BleConnectionState.Connecting
        testDispatcher.scheduler.advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isReady)

        connectionStateFlow.value = BleConnectionState.Authenticating
        testDispatcher.scheduler.advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isReady)

        connectionStateFlow.value = BleConnectionState.Ready
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isReady)
    }

    @Test
    fun full_e2e_invalid_password_rejection_flow() = runTest {
        val device = BleDeviceItem(address = "C8:47:8C:EA:D3:F7", name = "JK-B2A16S", rssi = -65)
        coEvery { passwordRepository.getSavedPassword(device.address, BmsPasswordType.CONNECTION) } returns null

        // User connects and enters wrong password
        viewModel.onIntent(BmsUiIntent.RequestConnect(device))
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(viewModel.uiState.value.showPasswordDialog)

        viewModel.onIntent(BmsUiIntent.SubmitPassword(device, "9999", remember = true))
        testDispatcher.scheduler.advanceUntilIdle()

        // Handshake reports AuthFailed
        connectionStateFlow.value = BleConnectionState.AuthFailed("Invalid BMS Password")
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isReady)
        assertTrue(state.isError)
        assertEquals("Invalid BMS Password", state.userMessage)
        assertTrue("Password dialog stays open for re-entry on AuthFailed", state.showPasswordDialog)
    }

    @Test
    fun full_e2e_saved_password_auto_connect_flow() = runTest {
        val device = BleDeviceItem(address = "C8:47:8C:EA:D3:F7", name = "JK-B2A16S", rssi = -65)
        coEvery { passwordRepository.getSavedPassword(device.address, BmsPasswordType.CONNECTION) } returns "1234"

        // User connects -> auto-connect without prompt
        viewModel.onIntent(BmsUiIntent.RequestConnect(device))
        testDispatcher.scheduler.advanceUntilIdle()

        assertFalse("Should not show password dialog when password is saved", viewModel.uiState.value.showPasswordDialog)
        verify { bmsRepository.connect(device.address, "1234", true) }

        connectionStateFlow.value = BleConnectionState.Ready
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isReady)
    }

    @Test
    fun full_e2e_open_firmware_fallback_flow() = runTest {
        val device = BleDeviceItem(address = "C8:47:8C:EA:D3:F7", name = "JK-B2A16S", rssi = -65)
        coEvery { passwordRepository.getSavedPassword(device.address, BmsPasswordType.CONNECTION) } returns "1234"

        viewModel.onIntent(BmsUiIntent.RequestConnect(device))
        testDispatcher.scheduler.advanceUntilIdle()

        connectionStateFlow.value = BleConnectionState.Connecting
        testDispatcher.scheduler.advanceUntilIdle()

        connectionStateFlow.value = BleConnectionState.Authenticating
        testDispatcher.scheduler.advanceUntilIdle()

        // Fallback to Ready on telemetry stream
        connectionStateFlow.value = BleConnectionState.Ready
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isReady)
    }

    @Test
    fun full_e2e_change_password_and_reconnect_flow() = runTest {
        val device = BleDeviceItem(address = "C8:47:8C:EA:D3:F7", name = "JK-B2A16S", rssi = -65)
        coEvery { bmsRepository.sendChangePasswordCommand("1234", "5678") } returns Result.success(Unit)
        coEvery { passwordRepository.savePassword(device.address, "5678", BmsPasswordType.CONNECTION) } returns Unit

        // Device connected and ready
        viewModel.onIntent(BmsUiIntent.SelectDevice(device))
        connectionStateFlow.value = BleConnectionState.Ready
        testDispatcher.scheduler.advanceUntilIdle()

        // Change password in Dashboard
        viewModel.onIntent(BmsUiIntent.ChangePassword(device.address, "1234", "5678"))
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify { bmsRepository.sendChangePasswordCommand("1234", "5678") }
        coVerify { passwordRepository.savePassword(device.address, "5678", BmsPasswordType.CONNECTION) }
    }
}
