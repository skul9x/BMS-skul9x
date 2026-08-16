package com.example.bms_skul9x.ui.viewmodel

import android.bluetooth.BluetoothDevice
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bms_skul9x.data.ble.model.BleConnectionState
import com.example.bms_skul9x.data.ble.model.BleDeviceItem
import com.example.bms_skul9x.data.ble.model.ReconnectStatus
import com.example.bms_skul9x.domain.model.BmsPasswordType
import com.example.bms_skul9x.domain.repository.BmsPasswordRepository
import com.example.bms_skul9x.domain.repository.BmsRepository
import com.example.bms_skul9x.domain.usecase.ChangeBmsPasswordUseCase
import com.example.bms_skul9x.domain.usecase.ClearSavedPasswordUseCase
import com.example.bms_skul9x.domain.usecase.ConnectBmsUseCase
import com.example.bms_skul9x.domain.usecase.ControlBmsSwitchUseCase
import com.example.bms_skul9x.domain.usecase.GetSavedPasswordUseCase
import com.example.bms_skul9x.domain.usecase.ObserveTelemetryUseCase
import com.example.bms_skul9x.domain.usecase.SavePasswordUseCase
import com.example.bms_skul9x.domain.usecase.ScanDevicesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Main ViewModel managing BMS dashboard and scanner state flows,
 * processing user intents, and calculating derived cell statistics.
 */
class BmsViewModel(
    private val repository: BmsRepository,
    private val passwordRepository: BmsPasswordRepository? = null,
    private val scanDevicesUseCase: ScanDevicesUseCase = ScanDevicesUseCase(repository),
    private val connectBmsUseCase: ConnectBmsUseCase = ConnectBmsUseCase(repository),
    private val observeTelemetryUseCase: ObserveTelemetryUseCase = ObserveTelemetryUseCase(repository),
    private val controlBmsSwitchUseCase: ControlBmsSwitchUseCase = ControlBmsSwitchUseCase(repository),
    private val savePasswordUseCase: SavePasswordUseCase? = passwordRepository?.let { SavePasswordUseCase(it) },
    private val getSavedPasswordUseCase: GetSavedPasswordUseCase? = passwordRepository?.let { GetSavedPasswordUseCase(it) },
    private val clearSavedPasswordUseCase: ClearSavedPasswordUseCase? = passwordRepository?.let { ClearSavedPasswordUseCase(it) },
    private val changeBmsPasswordUseCase: ChangeBmsPasswordUseCase? = passwordRepository?.let { ChangeBmsPasswordUseCase(repository, it) }
) : ViewModel() {

    private val _uiState = MutableStateFlow(BmsUiState())
    val uiState: StateFlow<BmsUiState> = _uiState.asStateFlow()

    init {
        observeRepositoryStreams()
    }

    private fun observeRepositoryStreams() {
        // 1. Observe discovered BLE devices
        viewModelScope.launch {
            scanDevicesUseCase.discoveredDevices.collect { devices ->
                _uiState.update { it.copy(devices = devices) }
            }
        }

        // 2. Observe BLE scanner active state
        viewModelScope.launch {
            scanDevicesUseCase.isScanning.collect { scanning ->
                _uiState.update { it.copy(isScanning = scanning) }
            }
        }

        // 3. Observe BLE connection lifecycle state
        viewModelScope.launch {
            connectBmsUseCase.connectionState.collect { connectionState ->
                _uiState.update { state ->
                    val userMessage = when (connectionState) {
                        is BleConnectionState.Error -> connectionState.message
                        is BleConnectionState.AuthFailed -> connectionState.reason
                        else -> state.userMessage
                    }
                    val isError = connectionState is BleConnectionState.Error ||
                            connectionState is BleConnectionState.AuthFailed ||
                            (state.isError && userMessage != null)

                    val showPasswordDialog = when (connectionState) {
                        is BleConnectionState.AuthFailed -> true
                        is BleConnectionState.Ready -> false
                        else -> state.showPasswordDialog
                    }

                    val pendingAuthDevice = when (connectionState) {
                        is BleConnectionState.AuthFailed -> state.selectedDevice ?: state.pendingAuthDevice
                        is BleConnectionState.Ready -> null
                        else -> state.pendingAuthDevice
                    }

                    val passwordError = when (connectionState) {
                        is BleConnectionState.AuthFailed -> connectionState.reason.ifEmpty { "Incorrect PIN" }
                        is BleConnectionState.Ready -> null
                        else -> state.passwordError
                    }

                    state.copy(
                        connectionState = connectionState,
                        userMessage = userMessage,
                        isError = isError,
                        showPasswordDialog = showPasswordDialog,
                        pendingAuthDevice = pendingAuthDevice,
                        passwordError = passwordError
                    )
                }
            }
        }

        // 4. Observe BLE reconnection status
        viewModelScope.launch {
            connectBmsUseCase.reconnectStatus.collect { reconnectStatus ->
                _uiState.update { state ->
                    val (userMessage, isError) = when (reconnectStatus) {
                        is ReconnectStatus.Reconnecting -> {
                            "Reconnecting attempt ${reconnectStatus.attempt}/${reconnectStatus.maxAttempts}..." to false
                        }
                        is ReconnectStatus.Failed -> {
                            "Auto-reconnect failed: ${reconnectStatus.reason}" to true
                        }
                        is ReconnectStatus.Success -> {
                            "Reconnected successfully" to false
                        }
                        is ReconnectStatus.Idle -> state.userMessage to state.isError
                    }
                    state.copy(
                        reconnectStatus = reconnectStatus,
                        userMessage = userMessage,
                        isError = isError
                    )
                }
            }
        }

        // 5. Observe telemetry stream
        viewModelScope.launch {
            observeTelemetryUseCase().collect { telemetry ->
                _uiState.update { it.copy(telemetry = telemetry) }
            }
        }
    }

    /**
     * Primary entry point for UI user actions and intents.
     */
    fun onIntent(intent: BmsUiIntent) {
        when (intent) {
            is BmsUiIntent.StartScan -> {
                val started = scanDevicesUseCase.startScan(intent.timeoutMs)
                if (!started) {
                    _uiState.update {
                        it.copy(
                            userMessage = "Could not start scan. Ensure Bluetooth and location permissions are enabled.",
                            isError = true
                        )
                    }
                }
            }

            is BmsUiIntent.StopScan -> {
                scanDevicesUseCase.stopScan()
            }

            is BmsUiIntent.ClearDiscoveredDevices -> {
                scanDevicesUseCase.clearDevices()
            }

            is BmsUiIntent.SelectDevice -> {
                if (passwordRepository != null) {
                    onIntent(BmsUiIntent.RequestConnect(intent.device))
                } else {
                    _uiState.update { it.copy(selectedDevice = intent.device) }
                    scanDevicesUseCase.stopScan()
                    if (intent.device.device != null) {
                        connectBmsUseCase.connect(intent.device.device)
                    } else {
                        connectBmsUseCase.connect(intent.device.address)
                    }
                }
            }

            is BmsUiIntent.RequestConnect -> {
                scanDevicesUseCase.stopScan()
                if (passwordRepository != null) {
                    viewModelScope.launch {
                        val savedPassword = passwordRepository.getSavedPassword(
                            intent.device.address,
                            BmsPasswordType.CONNECTION
                        )
                        if (savedPassword != null) {
                            _uiState.update {
                                it.copy(
                                    selectedDevice = intent.device,
                                    showPasswordDialog = false,
                                    pendingAuthDevice = null,
                                    savedPasswordForPendingDevice = savedPassword,
                                    passwordError = null
                                )
                            }
                            if (intent.device.device != null) {
                                connectBmsUseCase.connect(intent.device.device, savedPassword)
                            } else {
                                connectBmsUseCase.connect(intent.device.address, savedPassword)
                            }
                        } else {
                            _uiState.update {
                                it.copy(
                                    showPasswordDialog = true,
                                    pendingAuthDevice = intent.device,
                                    savedPasswordForPendingDevice = null,
                                    passwordError = null
                                )
                            }
                        }
                    }
                } else {
                    _uiState.update { it.copy(selectedDevice = intent.device) }
                    if (intent.device.device != null) {
                        connectBmsUseCase.connect(intent.device.device)
                    } else {
                        connectBmsUseCase.connect(intent.device.address)
                    }
                }
            }

            is BmsUiIntent.SubmitPassword -> {
                scanDevicesUseCase.stopScan()
                viewModelScope.launch {
                    if (intent.remember && passwordRepository != null) {
                        passwordRepository.savePassword(
                            intent.device.address,
                            intent.password,
                            BmsPasswordType.CONNECTION,
                            true
                        )
                    }
                    _uiState.update {
                        it.copy(
                            showPasswordDialog = false,
                            pendingAuthDevice = null,
                            selectedDevice = intent.device,
                            passwordError = null
                        )
                    }
                    if (intent.device.device != null) {
                        connectBmsUseCase.connect(intent.device.device, intent.password)
                    } else {
                        connectBmsUseCase.connect(intent.device.address, intent.password)
                    }
                }
            }

            is BmsUiIntent.DismissPasswordDialog -> {
                _uiState.update {
                    it.copy(
                        showPasswordDialog = false,
                        pendingAuthDevice = null,
                        passwordError = null
                    )
                }
            }

            is BmsUiIntent.ForgetPassword -> {
                viewModelScope.launch {
                    if (intent.type != null) {
                        passwordRepository?.clearPassword(intent.macAddress, intent.type)
                    } else {
                        passwordRepository?.clearAllPasswords(intent.macAddress)
                    }
                    _uiState.update {
                        it.copy(
                            userMessage = "Saved password cleared for ${intent.macAddress}",
                            isError = false
                        )
                    }
                }
            }

            is BmsUiIntent.ForgetDevicePassword -> {
                viewModelScope.launch {
                    if (intent.type != null) {
                        passwordRepository?.clearPassword(intent.macAddress, intent.type)
                    } else {
                        passwordRepository?.clearAllPasswords(intent.macAddress)
                    }
                    _uiState.update {
                        it.copy(
                            userMessage = "Saved password cleared for ${intent.macAddress}",
                            isError = false
                        )
                    }
                }
            }

            is BmsUiIntent.OpenChangePasswordDialog -> {
                _uiState.update {
                    it.copy(
                        showChangePasswordDialog = true,
                        changePasswordType = intent.type,
                        changePasswordError = null
                    )
                }
            }

            is BmsUiIntent.DismissChangePasswordDialog -> {
                _uiState.update {
                    it.copy(
                        showChangePasswordDialog = false,
                        changePasswordError = null,
                        isChangingPassword = false
                    )
                }
            }

            is BmsUiIntent.ShowSecurityDialog -> {
                _uiState.update { it.copy(showSecurityDialog = intent.show) }
            }

            is BmsUiIntent.ChangePassword -> {
                viewModelScope.launch {
                    _uiState.update { it.copy(isChangingPassword = true, changePasswordError = null) }
                    val useCase = changeBmsPasswordUseCase ?: (passwordRepository?.let {
                        ChangeBmsPasswordUseCase(repository, it)
                    } ?: ChangeBmsPasswordUseCase(repository, object : BmsPasswordRepository {
                        override suspend fun getSavedPassword(macAddress: String, type: BmsPasswordType): String? = null
                        override suspend fun savePassword(macAddress: String, password: String, type: BmsPasswordType, remember: Boolean) {}
                        override suspend fun clearPassword(macAddress: String, type: BmsPasswordType) {}
                        override suspend fun clearAllPasswords(macAddress: String) {}
                        override suspend fun isPasswordSaved(macAddress: String, type: BmsPasswordType): Boolean = false
                    }))

                    val result = useCase(intent.macAddress, intent.oldPassword, intent.newPassword, intent.type)
                    if (result.isSuccess) {
                        _uiState.update {
                            it.copy(
                                isChangingPassword = false,
                                showChangePasswordDialog = false,
                                changePasswordError = null,
                                userMessage = "BMS PIN updated successfully",
                                isError = false
                            )
                        }
                    } else {
                        val errorMsg = result.exceptionOrNull()?.message ?: "Failed to modify password on BMS"
                        _uiState.update {
                            it.copy(
                                isChangingPassword = false,
                                changePasswordError = errorMsg,
                                userMessage = "Password change failed: $errorMsg",
                                isError = true
                            )
                        }
                    }
                }
            }

            is BmsUiIntent.ConnectAddress -> {
                _uiState.update {
                    it.copy(
                        selectedDevice = BleDeviceItem(
                            address = intent.macAddress,
                            name = null,
                            rssi = 0
                        )
                    )
                }
                scanDevicesUseCase.stopScan()
                connectBmsUseCase.connect(intent.macAddress)
            }

            is BmsUiIntent.ConnectDevice -> {
                _uiState.update {
                    it.copy(
                        selectedDevice = BleDeviceItem(
                            address = intent.device.address,
                            name = intent.device.name,
                            rssi = 0,
                            device = intent.device
                        )
                    )
                }
                scanDevicesUseCase.stopScan()
                connectBmsUseCase.connect(intent.device)
            }

            is BmsUiIntent.Disconnect -> {
                connectBmsUseCase.disconnect()
            }

            is BmsUiIntent.ToggleChargeMos -> {
                viewModelScope.launch {
                    val result = controlBmsSwitchUseCase.toggleChargeMos(intent.enable)
                    handleCommandResult(result, "Charge MOS toggle")
                }
            }

            is BmsUiIntent.ToggleDischargeMos -> {
                viewModelScope.launch {
                    val result = controlBmsSwitchUseCase.toggleDischargeMos(intent.enable)
                    handleCommandResult(result, "Discharge MOS toggle")
                }
            }

            is BmsUiIntent.ToggleBalance -> {
                viewModelScope.launch {
                    val result = controlBmsSwitchUseCase.toggleBalance(intent.enable)
                    handleCommandResult(result, "Active Balancer toggle")
                }
            }

            is BmsUiIntent.ToggleSwitch -> {
                viewModelScope.launch {
                    val result = controlBmsSwitchUseCase.toggleSwitch(intent.switch, intent.enable)
                    handleCommandResult(result, "${intent.switch.name} toggle")
                }
            }

            is BmsUiIntent.RefreshTelemetry -> {
                viewModelScope.launch {
                    val result = observeTelemetryUseCase.refresh()
                    if (result.isFailure) {
                        _uiState.update {
                            it.copy(
                                userMessage = "Telemetry query failed: ${result.exceptionOrNull()?.message}",
                                isError = true
                            )
                        }
                    }
                }
            }

            is BmsUiIntent.SetPolling -> {
                _uiState.update { it.copy(isPolling = intent.enabled) }
                if (intent.enabled) {
                    repository.startPolling()
                } else {
                    repository.stopPolling()
                }
            }

            is BmsUiIntent.ExportData -> {
                val currentTelemetry = _uiState.value.telemetry
                if (currentTelemetry != null) {
                    _uiState.update {
                        it.copy(
                            userMessage = "Exported telemetry snapshot: SoC ${currentTelemetry.stateOfCharge}%, ${currentTelemetry.totalVoltage}V",
                            isError = false
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            userMessage = "No telemetry data available to export",
                            isError = true
                        )
                    }
                }
            }

            is BmsUiIntent.StartDemoMode -> {
                val demoDevice = BleDeviceItem(
                    address = com.example.bms_skul9x.data.mock.MockJkBmsEngine.DEMO_MAC_ADDRESS,
                    name = com.example.bms_skul9x.data.mock.MockJkBmsEngine.DEMO_DEVICE_NAME,
                    rssi = -42
                )
                _uiState.update { it.copy(selectedDevice = demoDevice, isScanning = false) }
                scanDevicesUseCase.stopScan()
                connectBmsUseCase.connect(com.example.bms_skul9x.data.mock.MockJkBmsEngine.DEMO_MAC_ADDRESS)
            }

            is BmsUiIntent.ClearUserMessage -> {
                _uiState.update { it.copy(userMessage = null, isError = false) }
            }
        }
    }

    private fun handleCommandResult(result: Result<Unit>, actionName: String) {
        if (result.isSuccess) {
            _uiState.update {
                it.copy(userMessage = "$actionName command sent successfully", isError = false)
            }
        } else {
            val err = result.exceptionOrNull()
            val errMsg = err?.message ?: "Command failed"
            val isAuthErr = errMsg.contains("auth", ignoreCase = true) ||
                    errMsg.contains("password", ignoreCase = true) ||
                    errMsg.contains("pin", ignoreCase = true) ||
                    errMsg.contains("permission", ignoreCase = true)
            _uiState.update { state ->
                state.copy(
                    userMessage = "$actionName failed: $errMsg",
                    isError = true,
                    showPasswordDialog = if (isAuthErr) true else state.showPasswordDialog,
                    pendingAuthDevice = if (isAuthErr) (state.selectedDevice ?: state.pendingAuthDevice) else state.pendingAuthDevice,
                    passwordError = if (isAuthErr) "Authorization required: $errMsg" else state.passwordError
                )
            }
        }
    }

    // Convenience API helpers
    fun startScan(timeoutMs: Long = 15_000L) = onIntent(BmsUiIntent.StartScan(timeoutMs))
    fun stopScan() = onIntent(BmsUiIntent.StopScan)
    fun clearDevices() = onIntent(BmsUiIntent.ClearDiscoveredDevices)
    fun connect(device: BleDeviceItem) = onIntent(BmsUiIntent.SelectDevice(device))
    fun connect(macAddress: String) = onIntent(BmsUiIntent.ConnectAddress(macAddress))
    fun disconnect() = onIntent(BmsUiIntent.Disconnect)
    fun toggleChargeMos(enable: Boolean) = onIntent(BmsUiIntent.ToggleChargeMos(enable))
    fun toggleDischargeMos(enable: Boolean) = onIntent(BmsUiIntent.ToggleDischargeMos(enable))
    fun toggleBalance(enable: Boolean) = onIntent(BmsUiIntent.ToggleBalance(enable))
    fun refreshTelemetry() = onIntent(BmsUiIntent.RefreshTelemetry)
    fun clearUserMessage() = onIntent(BmsUiIntent.ClearUserMessage)
}
