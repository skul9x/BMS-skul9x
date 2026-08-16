package com.example.bms_skul9x.ui.viewmodel

import com.example.bms_skul9x.data.ble.model.BleConnectionState
import com.example.bms_skul9x.data.ble.model.BleDeviceItem
import com.example.bms_skul9x.data.ble.model.ReconnectStatus
import com.example.bms_skul9x.data.protocol.model.JkBmsTelemetry
import com.example.bms_skul9x.domain.model.BmsPasswordType
import com.example.bms_skul9x.domain.repository.BmsPasswordRepository
import com.example.bms_skul9x.domain.repository.BmsRepository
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
class BmsViewModelPasswordFlowTest {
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

        viewModel = BmsViewModel(repository = bmsRepository, passwordRepository = passwordRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test
    fun selectDevice_shows_password_dialog_when_no_saved_password() = runTest {
        val device = BleDeviceItem(address = "C8:47:8C:EA:D3:F7", name = "JK-B2A16S", rssi = -60)
        coEvery { passwordRepository.getSavedPassword(device.address, BmsPasswordType.CONNECTION) } returns null

        viewModel.onIntent(BmsUiIntent.RequestConnect(device))
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.showPasswordDialog)
        assertEquals(device, state.pendingAuthDevice)
    }

    @Test
    fun selectDevice_auto_connects_when_saved_password_exists() = runTest {
        val device = BleDeviceItem(address = "C8:47:8C:EA:D3:F7", name = "JK-B2A16S", rssi = -60)
        coEvery { passwordRepository.getSavedPassword(device.address, BmsPasswordType.CONNECTION) } returns "1234"

        viewModel.onIntent(BmsUiIntent.RequestConnect(device))
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.showPasswordDialog)
        coVerify { bmsRepository.connect(device.address, "1234") }
    }

    @Test
    fun submitPassword_saves_and_initiates_connection() = runTest {
        val device = BleDeviceItem(address = "C8:47:8C:EA:D3:F7", name = "JK-B2A16S", rssi = -60)

        viewModel.onIntent(BmsUiIntent.SubmitPassword(device, "1234", remember = true))
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.showPasswordDialog)
        coVerify { passwordRepository.savePassword(device.address, "1234", BmsPasswordType.CONNECTION, true) }
        coVerify { bmsRepository.connect(device.address, "1234") }
    }

    @Test
    fun dismissPasswordDialog_resets_dialog_state() = runTest {
        val device = BleDeviceItem(address = "C8:47:8C:EA:D3:F7", name = "JK-B2A16S", rssi = -60)
        coEvery { passwordRepository.getSavedPassword(device.address, BmsPasswordType.CONNECTION) } returns null

        viewModel.onIntent(BmsUiIntent.RequestConnect(device))
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(viewModel.uiState.value.showPasswordDialog)

        viewModel.onIntent(BmsUiIntent.DismissPasswordDialog)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.showPasswordDialog)
        assertNull(state.pendingAuthDevice)
        assertNull(state.passwordError)
    }

    @Test
    fun forgetPassword_clears_all_passwords() = runTest {
        val macAddress = "C8:47:8C:EA:D3:F7"
        viewModel.onIntent(BmsUiIntent.ForgetPassword(macAddress))
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify { passwordRepository.clearAllPasswords(macAddress) }
    }

    @Test
    fun authFailed_state_surfaces_password_dialog_with_error() = runTest {
        val device = BleDeviceItem(address = "C8:47:8C:EA:D3:F7", name = "JK-B2A16S", rssi = -60)
        viewModel.onIntent(BmsUiIntent.SubmitPassword(device, "0000", remember = false))
        testDispatcher.scheduler.advanceUntilIdle()

        connectionStateFlow.value = BleConnectionState.AuthFailed("Incorrect PIN")
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.showPasswordDialog)
        assertEquals("Incorrect PIN", state.passwordError)
        assertEquals(device, state.pendingAuthDevice)
        assertTrue(state.isError)
    }

    @Test
    fun open_and_dismiss_change_password_dialog() = runTest {
        viewModel.onIntent(BmsUiIntent.OpenChangePasswordDialog(BmsPasswordType.ADMIN))
        testDispatcher.scheduler.advanceUntilIdle()

        var state = viewModel.uiState.value
        assertTrue(state.showChangePasswordDialog)
        assertEquals(BmsPasswordType.ADMIN, state.changePasswordType)

        viewModel.onIntent(BmsUiIntent.DismissChangePasswordDialog)
        testDispatcher.scheduler.advanceUntilIdle()

        state = viewModel.uiState.value
        assertFalse(state.showChangePasswordDialog)
        assertNull(state.changePasswordError)
    }

    @Test
    fun changePassword_success_updates_state_and_storage() = runTest {
        val mac = "C8:47:8C:EA:D3:F7"
        coEvery { bmsRepository.sendChangePasswordCommand("1234", "5678") } returns Result.success(Unit)

        viewModel.onIntent(BmsUiIntent.ChangePassword(mac, "1234", "5678", BmsPasswordType.CONNECTION))
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.showChangePasswordDialog)
        assertFalse(state.isChangingPassword)
        assertNull(state.changePasswordError)
        assertFalse(state.isError)
        coVerify { passwordRepository.savePassword(mac, "5678", BmsPasswordType.CONNECTION, true) }
    }

    @Test
    fun changePassword_failure_updates_state_with_error() = runTest {
        val mac = "C8:47:8C:EA:D3:F7"
        coEvery { bmsRepository.sendChangePasswordCommand("1234", "5678") } returns Result.failure(Exception("BMS Password Error"))

        viewModel.onIntent(BmsUiIntent.ChangePassword(mac, "1234", "5678", BmsPasswordType.CONNECTION))
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isChangingPassword)
        assertEquals("BMS Password Error", state.changePasswordError)
        assertTrue(state.isError)
    }

    @Test
    fun forgetPassword_with_type_clears_specific_type() = runTest {
        val mac = "C8:47:8C:EA:D3:F7"
        viewModel.onIntent(BmsUiIntent.ForgetPassword(mac, BmsPasswordType.ADMIN))
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify { passwordRepository.clearPassword(mac, BmsPasswordType.ADMIN) }
    }

    @Test
    fun switch_command_auth_failure_triggers_reauth_dialog() = runTest {
        val device = BleDeviceItem(address = "C8:47:8C:EA:D3:F7", name = "JK-B2A16S", rssi = -60)
        viewModel.onIntent(BmsUiIntent.SelectDevice(device))
        testDispatcher.scheduler.advanceUntilIdle()

        coEvery { bmsRepository.toggleChargeMos(true) } returns Result.failure(Exception("Password auth failed"))

        viewModel.onIntent(BmsUiIntent.ToggleChargeMos(true))
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.showPasswordDialog)
        assertTrue(state.isError)
        assertNotNull(state.passwordError)
    }
}
