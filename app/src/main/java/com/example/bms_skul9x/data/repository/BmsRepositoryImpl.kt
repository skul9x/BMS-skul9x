package com.example.bms_skul9x.data.repository

import android.bluetooth.BluetoothDevice
import com.example.bms_skul9x.data.ble.BleConnectionManager
import com.example.bms_skul9x.data.ble.BleScanner
import com.example.bms_skul9x.data.ble.model.BleConnectionState
import com.example.bms_skul9x.data.ble.model.BleDeviceItem
import com.example.bms_skul9x.data.ble.model.ReconnectStatus
import com.example.bms_skul9x.data.mock.MockJkBmsEngine
import com.example.bms_skul9x.data.protocol.JkCommandBuilder
import com.example.bms_skul9x.data.protocol.JkFrameParser
import com.example.bms_skul9x.data.protocol.JkPacketAssembler
import com.example.bms_skul9x.data.protocol.model.JkBmsTelemetry
import com.example.bms_skul9x.data.protocol.model.JkDeviceInfo
import com.example.bms_skul9x.domain.repository.BmsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Concrete implementation of [BmsRepository] bridging hardware BLE streams,
 * packet reassembly, binary protocol frame parsing, device controls, and
 * built-in virtual simulator engine.
 */
class BmsRepositoryImpl(
    private val bleScanner: BleScanner,
    private val bleConnectionManager: BleConnectionManager,
    private val packetAssembler: JkPacketAssembler = JkPacketAssembler(),
    private val mockEngine: MockJkBmsEngine = MockJkBmsEngine(),
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val scope: CoroutineScope = CoroutineScope(dispatcher + SupervisorJob()),
    private var defaultPollingIntervalMs: Long = DEFAULT_POLLING_INTERVAL_MS,
    private val timeProvider: () -> Long = System::currentTimeMillis
) : BmsRepository {

    override val discoveredDevices: StateFlow<List<BleDeviceItem>> = bleScanner.discoveredDevices

    override val isScanning: StateFlow<Boolean> = bleScanner.isScanning

    private val _connectionState = MutableStateFlow<BleConnectionState>(BleConnectionState.Disconnected)
    override val connectionState: StateFlow<BleConnectionState> = _connectionState.asStateFlow()

    override val reconnectStatus: StateFlow<ReconnectStatus> = bleConnectionManager.reconnectStatus

    private val _telemetryFlow = MutableStateFlow<JkBmsTelemetry?>(null)
    override val telemetryFlow: StateFlow<JkBmsTelemetry?> = _telemetryFlow.asStateFlow()

    private val _deviceInfoFlow = MutableStateFlow<JkDeviceInfo?>(null)
    override val deviceInfoFlow: StateFlow<JkDeviceInfo?> = _deviceInfoFlow.asStateFlow()

    @Volatile
    private var isPollingActive = true

    @Volatile
    private var isDemoMode = false

    @Volatile
    private var lastFrameArrivalTimestamp: Long = 0L

    private var pollingJob: Job? = null
    private var demoJob: Job? = null

    init {
        // 1. Process incoming raw BLE bytes from hardware connection manager
        scope.launch(dispatcher) {
            bleConnectionManager.incomingDataFlow.collect { chunk ->
                if (!isDemoMode) {
                    processIncomingChunk(chunk)
                }
            }
        }

        // 2. React to hardware connection state changes when not in demo mode
        scope.launch(dispatcher) {
            bleConnectionManager.connectionState.collect { state ->
                if (!isDemoMode) {
                    _connectionState.value = state
                    when (state) {
                        is BleConnectionState.Ready -> {
                            packetAssembler.reset()
                            if (isPollingActive) {
                                startPollingInternal()
                            }
                        }
                        is BleConnectionState.Disconnected, is BleConnectionState.Error -> {
                            stopPollingInternal()
                            packetAssembler.reset()
                        }
                        else -> {
                            stopPollingInternal()
                        }
                    }
                }
            }
        }
    }

    private fun processIncomingChunk(chunk: ByteArray) {
        lastFrameArrivalTimestamp = timeProvider()
        val fullFrame = packetAssembler.feed(chunk)
        if (fullFrame != null) {
            val telemetry = JkFrameParser.parse(fullFrame)
            if (telemetry != null) {
                _telemetryFlow.value = telemetry
            }
            val deviceInfo = JkFrameParser.parseDeviceInfo(fullFrame)
            if (deviceInfo != null) {
                _deviceInfoFlow.value = deviceInfo
            }
        }
    }

    override fun startScan(timeoutMs: Long): Boolean {
        return bleScanner.startScan(timeoutMs)
    }

    override fun stopScan() {
        bleScanner.stopScan()
    }

    override fun clearDiscoveredDevices() {
        bleScanner.clearDiscoveredDevices()
    }

    override fun connect(macAddress: String, enableAutoReconnect: Boolean): Boolean {
        return connect(macAddress, null, enableAutoReconnect)
    }

    override fun connect(macAddress: String, password: String?, enableAutoReconnect: Boolean): Boolean {
        if (macAddress == MockJkBmsEngine.DEMO_MAC_ADDRESS) {
            startDemoSimulation()
            return true
        }

        stopDemoSimulation()
        return bleConnectionManager.connect(macAddress, password, enableAutoReconnect)
    }

    override fun connect(device: BluetoothDevice, enableAutoReconnect: Boolean) {
        connect(device, null, enableAutoReconnect)
    }

    override fun connect(device: BluetoothDevice, password: String?, enableAutoReconnect: Boolean) {
        stopDemoSimulation()
        bleConnectionManager.connect(device, password, enableAutoReconnect)
    }

    override fun disconnect() {
        stopPollingInternal()
        stopDemoSimulation()
        packetAssembler.reset()
        bleConnectionManager.disconnect()
        _connectionState.value = BleConnectionState.Disconnected
    }

    override suspend fun sendQueryTelemetryCommand(): Result<Unit> {
        if (isDemoMode) {
            val frame = mockEngine.generateFrame()
            val telemetry = JkFrameParser.parse(frame)
            if (telemetry != null) {
                _telemetryFlow.value = telemetry
            }
            return Result.success(Unit)
        }
        val request96 = JkCommandBuilder.buildCellInfoRequest()
        val result96 = bleConnectionManager.sendCommand(request96)
        val request97 = JkCommandBuilder.buildDeviceInfoRequest()
        bleConnectionManager.sendCommand(request97)
        return result96
    }

    override suspend fun toggleChargeMos(enable: Boolean): Result<Unit> {
        if (isDemoMode) {
            mockEngine.chargeMos = enable
            val frame = mockEngine.generateFrame()
            val telemetry = JkFrameParser.parse(frame)
            if (telemetry != null) {
                _telemetryFlow.value = telemetry
            }
            return Result.success(Unit)
        }
        val commandBytes = JkCommandBuilder.buildToggleChargeMos(enable)
        return bleConnectionManager.sendCommand(commandBytes)
    }

    override suspend fun toggleDischargeMos(enable: Boolean): Result<Unit> {
        if (isDemoMode) {
            mockEngine.dischargeMos = enable
            val frame = mockEngine.generateFrame()
            val telemetry = JkFrameParser.parse(frame)
            if (telemetry != null) {
                _telemetryFlow.value = telemetry
            }
            return Result.success(Unit)
        }
        val commandBytes = JkCommandBuilder.buildToggleDischargeMos(enable)
        return bleConnectionManager.sendCommand(commandBytes)
    }

    override suspend fun toggleBalance(enable: Boolean): Result<Unit> {
        if (isDemoMode) {
            mockEngine.balancer = enable
            val frame = mockEngine.generateFrame()
            val telemetry = JkFrameParser.parse(frame)
            if (telemetry != null) {
                _telemetryFlow.value = telemetry
            }
            return Result.success(Unit)
        }
        val commandBytes = JkCommandBuilder.buildToggleBalancer(enable)
        return bleConnectionManager.sendCommand(commandBytes)
    }

    override suspend fun sendChangePasswordCommand(oldPassword: String, newPassword: String): Result<Unit> {
        if (isDemoMode) {
            return Result.success(Unit)
        }
        val commandBytes = JkCommandBuilder.buildChangePasswordFrame(oldPassword, newPassword)
        return bleConnectionManager.sendCommand(commandBytes)
    }

    override fun setPollingInterval(intervalMs: Long) {
        defaultPollingIntervalMs = intervalMs.coerceAtLeast(MIN_POLLING_INTERVAL_MS)
        if (isPollingActive && connectionState.value == BleConnectionState.Ready) {
            startPollingInternal()
        }
    }

    override fun startPolling(intervalMs: Long) {
        defaultPollingIntervalMs = intervalMs.coerceAtLeast(MIN_POLLING_INTERVAL_MS)
        isPollingActive = true
        if (connectionState.value == BleConnectionState.Ready && !isDemoMode) {
            startPollingInternal()
        }
    }

    override fun stopPolling() {
        isPollingActive = false
        stopPollingInternal()
    }

    private fun startDemoSimulation() {
        isDemoMode = true
        bleConnectionManager.disconnect()
        stopPollingInternal()
        demoJob?.cancel()

        demoJob = scope.launch(dispatcher) {
            _connectionState.value = BleConnectionState.Connecting
            delay(120L)
            _connectionState.value = BleConnectionState.Connected
            delay(120L)
            _connectionState.value = BleConnectionState.DiscoveringServices
            delay(120L)
            _connectionState.value = BleConnectionState.ConfiguringNotifications
            delay(120L)
            _connectionState.value = BleConnectionState.Ready
            packetAssembler.reset()

            // Emit initial frame immediately
            val initialFrame = mockEngine.generateFrame(0)
            val initialChunks = mockEngine.chunkFrame(initialFrame, MockJkBmsEngine.DEFAULT_CHUNK_SIZE)
            for (chunk in initialChunks) {
                processIncomingChunk(chunk)
            }

            var step = 1
            while (isActive && isDemoMode) {
                delay(defaultPollingIntervalMs)
                if (!isActive || !isDemoMode) break
                val frame = mockEngine.generateFrame(step++)
                val chunks = mockEngine.chunkFrame(frame, MockJkBmsEngine.DEFAULT_CHUNK_SIZE)
                for (chunk in chunks) {
                    processIncomingChunk(chunk)
                }
            }
        }
    }

    private fun stopDemoSimulation() {
        if (isDemoMode) {
            demoJob?.cancel()
            demoJob = null
            isDemoMode = false
        }
    }

    private fun startPollingInternal() {
        pollingJob?.cancel()
        lastFrameArrivalTimestamp = timeProvider()
        pollingJob = scope.launch(dispatcher) {
            // Step 1: Initial query once to request settings and device info
            sendQueryTelemetryCommand()

            // Step 2: Idle watchdog loop
            while (isActive) {
                delay(WATCHDOG_CHECK_INTERVAL_MS)
                val now = timeProvider()
                if (now - lastFrameArrivalTimestamp >= STREAM_IDLE_TIMEOUT_MS) {
                    sendQueryTelemetryCommand()
                    lastFrameArrivalTimestamp = now
                }
            }
        }
    }

    private fun stopPollingInternal() {
        pollingJob?.cancel()
        pollingJob = null
    }

    companion object {
        const val DEFAULT_POLLING_INTERVAL_MS = 1000L
        const val MIN_POLLING_INTERVAL_MS = 200L
        const val STREAM_IDLE_TIMEOUT_MS = 10000L
        const val WATCHDOG_CHECK_INTERVAL_MS = 2000L
    }
}
