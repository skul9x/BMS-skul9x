package com.example.bms_skul9x.data.ble

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.BluetoothStatusCodes
import android.content.Context
import android.os.Build
import com.example.bms_skul9x.data.ble.model.BleConnectionState
import com.example.bms_skul9x.data.ble.model.ReconnectStatus
import com.example.bms_skul9x.data.protocol.JkCommandBuilder
import com.example.bms_skul9x.data.protocol.JkFrameParser
import com.example.bms_skul9x.data.protocol.model.AuthResult
import com.example.bms_skul9x.util.BlePermissionHelper
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Robust, lifecycle-aware Bluetooth Low Energy (BLE) connection manager for JK-BMS devices.
 *
 * Responsibilities:
 * 1. Establishing connection with `autoConnect = false` and TRANSPORT_LE.
 * 2. Requesting high MTU (512 bytes) and dynamically handling MTU responses.
 * 3. Discovering JK-BMS 0xFFE0 service and 0xFFE1 characteristic.
 * 4. Subscribing to notifications via CCCD (0x2902) descriptor writes.
 * 5. Serializing all GATT operations with a [GattQueue] to prevent collision errors.
 * 6. Streaming raw incoming byte arrays via [incomingDataFlow].
 * 7. Managing automatic exponential-backoff reconnections on unexpected link drops.
 */
class BleConnectionManager(
    private val context: Context,
    private val bluetoothAdapter: BluetoothAdapter? = (context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val scope: CoroutineScope = CoroutineScope(dispatcher + SupervisorJob()),
    private val gattQueue: GattQueue = GattQueue()
) {
    private val _connectionState = MutableStateFlow<BleConnectionState>(BleConnectionState.Disconnected)
    val connectionState: StateFlow<BleConnectionState> = _connectionState.asStateFlow()

    private val _reconnectStatus = MutableStateFlow<ReconnectStatus>(ReconnectStatus.Idle)
    val reconnectStatus: StateFlow<ReconnectStatus> = _reconnectStatus.asStateFlow()

    private val _incomingDataFlow = MutableSharedFlow<ByteArray>(
        extraBufferCapacity = 128,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val incomingDataFlow: SharedFlow<ByteArray> = _incomingDataFlow.asSharedFlow()

    @Volatile
    private var currentGatt: BluetoothGatt? = null

    @Volatile
    private var jkCharacteristic: BluetoothGattCharacteristic? = null

    @Volatile
    private var targetDevice: BluetoothDevice? = null

    @Volatile
    private var targetPassword: String? = null

    @Volatile
    private var isManualDisconnect = false

    @Volatile
    private var autoReconnectEnabled = true

    private var reconnectJob: Job? = null
    private var setupJob: Job? = null

    /**
     * Internal GATT callback handler exposed for testing and Android BLE event processing.
     */
    internal val gattCallback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            handleConnectionStateChange(gatt, status, newState)
        }

        override fun onMtuChanged(gatt: BluetoothGatt, mtu: Int, status: Int) {
            handleMtuChanged(mtu, status)
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            handleServicesDiscovered(gatt, status)
        }

        override fun onDescriptorWrite(gatt: BluetoothGatt, descriptor: BluetoothGattDescriptor, status: Int) {
            handleDescriptorWrite(descriptor, status)
        }

        override fun onCharacteristicWrite(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic, status: Int) {
            handleCharacteristicWrite(characteristic, status)
        }

        // Android 13+ (API 33+) callback
        override fun onCharacteristicChanged(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            value: ByteArray
        ) {
            handleIncomingBytes(characteristic.uuid.toString(), value)
        }

        // Android 12 and below deprecated callback
        @Deprecated("Deprecated in Java")
        override fun onCharacteristicChanged(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic
        ) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                @Suppress("DEPRECATION")
                val value = characteristic.value ?: return
                handleIncomingBytes(characteristic.uuid.toString(), value)
            }
        }
    }

    /**
     * Connects to a target BLE device by [BluetoothDevice] reference.
     */
    fun connect(device: BluetoothDevice, enableAutoReconnect: Boolean = true) {
        connect(device, password = null, enableAutoReconnect = enableAutoReconnect)
    }

    /**
     * Connects to a target BLE device by [BluetoothDevice] reference with a specified password.
     */
    fun connect(device: BluetoothDevice, password: String?, enableAutoReconnect: Boolean = true) {
        targetDevice = device
        targetPassword = password
        autoReconnectEnabled = enableAutoReconnect
        isManualDisconnect = false
        reconnectJob?.cancel()
        _reconnectStatus.value = ReconnectStatus.Idle

        connectInternal(device)
    }

    /**
     * Connects to a target BLE device by MAC address string (e.g. "AA:BB:CC:DD:EE:FF").
     */
    fun connect(macAddress: String, enableAutoReconnect: Boolean = true): Boolean {
        return connect(macAddress, password = null, enableAutoReconnect = enableAutoReconnect)
    }

    /**
     * Connects to a target BLE device by MAC address string with a specified password.
     */
    fun connect(macAddress: String, password: String?, enableAutoReconnect: Boolean = true): Boolean {
        val adapter = bluetoothAdapter ?: return false
        if (!BluetoothAdapter.checkBluetoothAddress(macAddress)) return false

        val device = try {
            adapter.getRemoteDevice(macAddress)
        } catch (_: Exception) {
            return false
        }
        connect(device, password, enableAutoReconnect)
        return true
    }

    @SuppressLint("MissingPermission")
    private fun connectInternal(device: BluetoothDevice) {
        if (!BlePermissionHelper.hasBlePermissions(context)) {
            _connectionState.value = BleConnectionState.Error("Missing required Bluetooth permissions")
            return
        }

        closeGatt()
        _connectionState.value = BleConnectionState.Connecting

        try {
            currentGatt = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                device.connectGatt(context, false, gattCallback, BluetoothDevice.TRANSPORT_LE)
            } else {
                device.connectGatt(context, false, gattCallback)
            }

            if (currentGatt == null) {
                _connectionState.value = BleConnectionState.Error("Failed to initiate connectGatt (returned null)")
            }
        } catch (e: SecurityException) {
            _connectionState.value = BleConnectionState.Error("SecurityException during connect: ${e.message}", e)
        } catch (e: Exception) {
            _connectionState.value = BleConnectionState.Error("Exception during connect: ${e.message}", e)
        }
    }

    /**
     * Disconnects from current peripheral and cancels any auto-reconnection attempts.
     */
    @SuppressLint("MissingPermission")
    fun disconnect() {
        isManualDisconnect = true
        autoReconnectEnabled = false
        cancelReconnect()
        setupJob?.cancel()
        closeGatt()
        _connectionState.value = BleConnectionState.Disconnected
        _reconnectStatus.value = ReconnectStatus.Idle
    }

    /**
     * Cancels active auto-reconnection loop.
     */
    fun cancelReconnect() {
        reconnectJob?.cancel()
        reconnectJob = null
        if (_reconnectStatus.value is ReconnectStatus.Reconnecting) {
            _reconnectStatus.value = ReconnectStatus.Idle
        }
    }

    /**
     * Sends raw command bytes to JK-BMS 0xFFE1 characteristic.
     * Serialized via [GattQueue] with default timeout.
     */
    suspend fun sendCommand(data: ByteArray): Result<Unit> {
        val state = _connectionState.value
        if (state != BleConnectionState.Ready) {
            return Result.failure(
                IllegalStateException("Cannot send command: BLE is not in Ready state (Current: $state)")
            )
        }

        val gatt = currentGatt ?: return Result.failure(IllegalStateException("BluetoothGatt is null"))
        val char = jkCharacteristic ?: return Result.failure(IllegalStateException("JK Characteristic 0xFFE1 is null"))

        return gattQueue.execute<ByteArray>("WriteCommand") {
            writeCharacteristicCompat(gatt, char, data)
        }.map { Unit }
    }

    @SuppressLint("MissingPermission")
    private fun closeGatt() {
        gattQueue.clear()
        try {
            currentGatt?.disconnect()
            currentGatt?.close()
        } catch (_: Exception) {}
        currentGatt = null
        jkCharacteristic = null
    }

    internal fun handleConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
        if (status == BluetoothGatt.GATT_SUCCESS && newState == BluetoothProfile.STATE_CONNECTED) {
            // FIX #2: Guard against duplicate connected events (Android BLE stack sometimes fires
            // onClientConnectionState(connected=true) twice in rapid succession for the same GATT
            // instance. Without this guard, setupJob gets cancelled and re-launched while the
            // GattQueue is mid-operation, causing a race condition and lost callbacks.)
            if (setupJob?.isActive == true && currentGatt === gatt) {
                return
            }

            currentGatt = gatt
            _connectionState.value = BleConnectionState.Connected
            _reconnectStatus.value = ReconnectStatus.Success

            // Start post-connection handshake sequence
            setupJob?.cancel()
            setupJob = scope.launch {
                performConnectionHandshake(gatt)
            }
        } else if (newState == BluetoothProfile.STATE_DISCONNECTED || status != BluetoothGatt.GATT_SUCCESS) {
            setupJob?.cancel()
            closeGatt()

            if (!isManualDisconnect && autoReconnectEnabled && targetDevice != null) {
                scheduleAutoReconnect()
            } else {
                _connectionState.value = BleConnectionState.Disconnected
                _reconnectStatus.value = ReconnectStatus.Idle
            }
        }
    }

    @SuppressLint("MissingPermission")
    internal suspend fun performConnectionHandshake(gatt: BluetoothGatt, password: String? = targetPassword) {
        // 1. Request high MTU (512 bytes) — with a short fallback timeout.
        // FIX #1: JK-BMS hardware modules (especially older firmware) do NOT always respond to
        // MTU negotiation. The old code used GattQueue's default 10s timeout, causing a 10s
        // deadlock before discoverServices() could run. BMS device supervision timeout is ~5-7s,
        // so it disconnects (status=8) before any useful GATT operation happens.
        // Solution: cap MTU wait at MTU_NEGOTIATE_TIMEOUT_MS (2s). If no callback arrives,
        // we simply proceed — Android L2CAP already negotiated a usable MTU at link layer.
        _connectionState.value = BleConnectionState.Connected
        withTimeoutOrNull(MTU_NEGOTIATE_TIMEOUT_MS) {
            gattQueue.execute<Int>("RequestMtu") {
                gatt.requestMtu(REQUESTED_MTU)
            }
        }
        // Always proceed regardless of MTU negotiation outcome.

        // 2. Discover Services
        _connectionState.value = BleConnectionState.DiscoveringServices
        val discoverResult = gattQueue.execute<Boolean>("DiscoverServices") {
            gatt.discoverServices()
        }

        if (discoverResult.isFailure) {
            _connectionState.value = BleConnectionState.Error(
                "Service discovery failed: ${discoverResult.exceptionOrNull()?.message}"
            )
            return
        }

        // 3. Locate JK Service (0xFFE0) and Characteristic (0xFFE1)
        val service = gatt.getService(GattUuids.JK_SERVICE_UUID)
        val characteristic = service?.getCharacteristic(GattUuids.JK_CHARACTERISTIC_UUID)

        if (service == null || characteristic == null) {
            _connectionState.value = BleConnectionState.Error(
                "JK-BMS service (0xFFE0) or characteristic (0xFFE1) not found"
            )
            return
        }
        jkCharacteristic = characteristic

        // 4. Enable notifications locally
        _connectionState.value = BleConnectionState.ConfiguringNotifications
        val notifySuccess = gatt.setCharacteristicNotification(characteristic, true)
        if (!notifySuccess) {
            _connectionState.value = BleConnectionState.Error("Failed to set local characteristic notification")
            return
        }

        // 5. Write CCCD descriptor (0x2902) to enable peripheral notifications
        val cccdDescriptor = characteristic.getDescriptor(GattUuids.CCCD_DESCRIPTOR_UUID)
        if (cccdDescriptor == null) {
            _connectionState.value = BleConnectionState.Error("CCCD descriptor (0x2902) not found")
            return
        }

        val cccdResult = gattQueue.execute<ByteArray>("WriteCCCD") {
            writeDescriptorCompat(gatt, cccdDescriptor, GattUuids.CCCD_ENABLE_NOTIFICATION)
        }

        if (cccdResult.isFailure) {
            _connectionState.value = BleConnectionState.Error(
                "Failed to write CCCD notification descriptor: ${cccdResult.exceptionOrNull()?.message}"
            )
            return
        }

        // 6. Adaptive Password Authentication Handshake
        _connectionState.value = BleConnectionState.Authenticating
        val authPassword = password ?: DEFAULT_PASSWORD
        val authFrame = JkCommandBuilder.buildPasswordAuthFrame(authPassword)

        // FIX #3: Transmit Password Authentication Frame (0x05) through GattQueue to ensure
        // proper serialization after CCCD write completes. Previously this was called directly
        // (outside the queue), risking the Android BLE stack dropping it silently if the prior
        // CCCD descriptor write hadn't fully settled.
        gattQueue.execute<ByteArray>("WriteAuthPassword") {
            writeCharacteristicCompat(gatt, characteristic, authFrame)
        }

        // Await acknowledgment, error, or telemetry stream with 3000ms timeout
        var authSuccess = false
        var authFailureReason: String? = null
        var receivedTelemetry = false

        withTimeoutOrNull(HANDSHAKE_TIMEOUT_MS) {
            incomingDataFlow.firstOrNull { data ->
                // Check for telemetry stream packet (0x55 0xAA 0xEB 0x90)
                if (data.size >= 4 &&
                    data[0] == 0x55.toByte() && data[1] == 0xAA.toByte() &&
                    data[2] == 0xEB.toByte() && data[3] == 0x90.toByte()
                ) {
                    receivedTelemetry = true
                }

                val result = JkFrameParser.parseAuthResponse(data)
                when (result) {
                    is AuthResult.AuthSuccess -> {
                        authSuccess = true
                        true
                    }
                    is AuthResult.AuthFailed -> {
                        authFailureReason = result.reason
                        true
                    }
                    AuthResult.InvalidFrame -> {
                        if (data.size >= JkFrameParser.MIN_FRAME_SIZE) {
                            receivedTelemetry = true
                            true
                        } else {
                            false
                        }
                    }
                }
            }
        }

        // Handle outcomes
        when {
            authSuccess -> {
                _connectionState.value = BleConnectionState.Ready
                _reconnectStatus.value = ReconnectStatus.Idle
            }
            authFailureReason != null -> {
                _connectionState.value = BleConnectionState.AuthFailed(authFailureReason ?: "Invalid BMS Password")
            }
            receivedTelemetry -> {
                // Open firmware fallback: peripheral streams telemetry directly without 0x05 ack
                _connectionState.value = BleConnectionState.Ready
                _reconnectStatus.value = ReconnectStatus.Idle
            }
            else -> {
                // Handshake timeout / silence
                _connectionState.value = BleConnectionState.Error("Handshake timeout")
            }
        }
    }

    internal fun handleMtuChanged(mtu: Int, status: Int) {
        if (status == BluetoothGatt.GATT_SUCCESS) {
            gattQueue.completeCurrent(mtu)
        } else {
            gattQueue.failCurrent(IllegalStateException("MTU change failed with status $status"))
        }
    }

    internal fun handleServicesDiscovered(gatt: BluetoothGatt, status: Int) {
        if (status == BluetoothGatt.GATT_SUCCESS) {
            gattQueue.completeCurrent(true)
        } else {
            gattQueue.failCurrent(IllegalStateException("Discover services failed with status $status"))
        }
    }

    internal fun handleDescriptorWrite(descriptor: BluetoothGattDescriptor, status: Int) {
        if (status == BluetoothGatt.GATT_SUCCESS) {
            @Suppress("DEPRECATION")
            val value = descriptor.value ?: byteArrayOf()
            gattQueue.completeCurrent(value)
        } else {
            gattQueue.failCurrent(IllegalStateException("Descriptor write failed with status $status"))
        }
    }

    internal fun handleCharacteristicWrite(characteristic: BluetoothGattCharacteristic, status: Int) {
        if (status == BluetoothGatt.GATT_SUCCESS) {
            @Suppress("DEPRECATION")
            val value = characteristic.value ?: byteArrayOf()
            gattQueue.completeCurrent(value)
        } else {
            gattQueue.failCurrent(IllegalStateException("Characteristic write failed with status $status"))
        }
    }

    internal fun handleIncomingBytes(uuid: String, value: ByteArray) {
        if (uuid.equals(GattUuids.JK_CHARACTERISTIC_UUID.toString(), ignoreCase = true)) {
            _incomingDataFlow.tryEmit(value)
        }
    }

    private fun scheduleAutoReconnect() {
        val device = targetDevice ?: return
        reconnectJob?.cancel()
        reconnectJob = scope.launch {
            for (attempt in 1..MAX_RECONNECT_ATTEMPTS) {
                if (isManualDisconnect || !autoReconnectEnabled) break

                val delayMs = calculateBackoffDelay(attempt)
                _reconnectStatus.value = ReconnectStatus.Reconnecting(
                    attempt = attempt,
                    maxAttempts = MAX_RECONNECT_ATTEMPTS,
                    delayMs = delayMs
                )
                _connectionState.value = BleConnectionState.Connecting

                delay(delayMs)

                if (isManualDisconnect || !autoReconnectEnabled) break

                connectInternal(device)

                // Wait up to 10s for connection to become Ready or transition to another state
                val startTime = System.currentTimeMillis()
                while (System.currentTimeMillis() - startTime < 10_000L) {
                    if (_connectionState.value == BleConnectionState.Ready) {
                        _reconnectStatus.value = ReconnectStatus.Idle
                        return@launch
                    }
                    if (_connectionState.value is BleConnectionState.Error ||
                        _connectionState.value == BleConnectionState.Disconnected
                    ) {
                        break
                    }
                    delay(200L)
                }
            }

            if (_connectionState.value != BleConnectionState.Ready) {
                _reconnectStatus.value = ReconnectStatus.Failed("Exceeded max reconnect attempts ($MAX_RECONNECT_ATTEMPTS)")
                _connectionState.value = BleConnectionState.Disconnected
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun writeCharacteristicCompat(
        gatt: BluetoothGatt,
        characteristic: BluetoothGattCharacteristic,
        data: ByteArray,
        writeType: Int = BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
    ): Boolean {
        characteristic.writeType = writeType
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            gatt.writeCharacteristic(characteristic, data, writeType) == BluetoothStatusCodes.SUCCESS
        } else {
            @Suppress("DEPRECATION")
            characteristic.value = data
            @Suppress("DEPRECATION")
            gatt.writeCharacteristic(characteristic)
        }
    }

    @SuppressLint("MissingPermission")
    private fun writeDescriptorCompat(
        gatt: BluetoothGatt,
        descriptor: BluetoothGattDescriptor,
        data: ByteArray
    ): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            gatt.writeDescriptor(descriptor, data) == BluetoothStatusCodes.SUCCESS
        } else {
            @Suppress("DEPRECATION")
            descriptor.value = data
            @Suppress("DEPRECATION")
            gatt.writeDescriptor(descriptor)
        }
    }

    companion object {
        const val REQUESTED_MTU = 512
        const val MAX_RECONNECT_ATTEMPTS = 5
        const val HANDSHAKE_TIMEOUT_MS = 3000L
        const val DEFAULT_PASSWORD = "1234"

        /**
         * Maximum time to wait for MTU negotiation callback before proceeding.
         * JK-BMS hardware may not respond to MTU requests at all; we must not block
         * the rest of the handshake waiting for a callback that will never arrive.
         */
        const val MTU_NEGOTIATE_TIMEOUT_MS = 2000L

        /**
         * Calculates exponential backoff delay: 1s, 2s, 4s, 8s, 16s.
         */
        fun calculateBackoffDelay(attempt: Int): Long {
            val clamped = attempt.coerceIn(1, 5)
            return 1000L * (1L shl (clamped - 1))
        }
    }
}
