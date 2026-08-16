package com.example.bms_skul9x.ui.viewmodel

import android.bluetooth.BluetoothDevice
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bms_skul9x.data.ble.model.BleConnectionState
import com.example.bms_skul9x.data.ble.model.BleDeviceItem
import com.example.bms_skul9x.data.ble.model.ReconnectStatus
import com.example.bms_skul9x.domain.repository.BmsRepository
import com.example.bms_skul9x.domain.usecase.BmsSwitch
import com.example.bms_skul9x.domain.usecase.ConnectBmsUseCase
import com.example.bms_skul9x.domain.usecase.ControlBmsSwitchUseCase
import com.example.bms_skul9x.domain.usecase.ObserveTelemetryUseCase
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
    private val scanDevicesUseCase: ScanDevicesUseCase = ScanDevicesUseCase(repository),
    private val connectBmsUseCase: ConnectBmsUseCase = ConnectBmsUseCase(repository),
    private val observeTelemetryUseCase: ObserveTelemetryUseCase = ObserveTelemetryUseCase(repository),
    private val controlBmsSwitchUseCase: ControlBmsSwitchUseCase = ControlBmsSwitchUseCase(repository)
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
                        else -> state.userMessage
                    }
                    val isError = connectionState is BleConnectionState.Error || (state.isError && userMessage != null)

                    state.copy(
                        connectionState = connectionState,
                        userMessage = userMessage,
                        isError = isError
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
                _uiState.update { it.copy(selectedDevice = intent.device) }
                scanDevicesUseCase.stopScan()
                if (intent.device.device != null) {
                    connectBmsUseCase.connect(intent.device.device)
                } else {
                    connectBmsUseCase.connect(intent.device.address)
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
            _uiState.update {
                it.copy(
                    userMessage = "$actionName failed: ${result.exceptionOrNull()?.message}",
                    isError = true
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
