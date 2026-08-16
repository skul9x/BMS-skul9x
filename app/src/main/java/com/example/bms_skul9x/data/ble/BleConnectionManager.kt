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
import android.util.Log
import com.example.bms_skul9x.data.ble.model.BleConnectionState
import com.example.bms_skul9x.data.ble.model.ReconnectStatus
import com.example.bms_skul9x.data.protocol.JkCommandBuilder
import com.example.bms_skul9x.data.protocol.JkFrameParser
import com.example.bms_skul9x.data.protocol.model.AuthResult
import com.example.bms_skul9x.util.BlePermissionHelper
import com.example.bms_skul9x.util.toHexString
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
        Log.d(TAG, "connect: device=${device.address}, autoReconnect=$enableAutoReconnect")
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
        Log.d(TAG, "connect by MAC: $macAddress, autoReconnect=$enableAutoReconnect")
        val adapter = bluetoothAdapter ?: run {
            Log.e(TAG, "connect: BluetoothAdapter is null")
            return false
        }
        if (!BluetoothAdapter.checkBluetoothAddress(macAddress)) {
            Log.e(TAG, "connect: Invalid MAC address format: $macAddress")
            return false
        }

        val device = try {
            adapter.getRemoteDevice(macAddress)
        } catch (e: Exception) {
            Log.e(TAG, "connect: getRemoteDevice failed for MAC $macAddress: ${e.message}", e)
            return false
        }
        connect(device, password, enableAutoReconnect)
        return true
    }

    @SuppressLint("MissingPermission")
    private fun connectInternal(device: BluetoothDevice) {
        Log.d(TAG, "connectInternal: Initiating connection to ${device.address} (${device.name ?: "Unknown"})")
        if (!BlePermissionHelper.hasBlePermissions(context)) {
            Log.e(TAG, "connectInternal: Missing required Bluetooth permissions")
            _connectionState.value = BleConnectionState.Error("Missing required Bluetooth permissions")
            return
        }

        closeGatt()
        Log.d(TAG, "GATT State Transition: CONNECTING")
        _connectionState.value = BleConnectionState.Connecting

        try {
            currentGatt = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                device.connectGatt(context, false, gattCallback, BluetoothDevice.TRANSPORT_LE)
            } else {
                device.connectGatt(context, false, gattCallback)
            }

            if (currentGatt == null) {
                Log.e(TAG, "connectInternal: connectGatt returned null")
                _connectionState.value = BleConnectionState.Error("Failed to initiate connectGatt (returned null)")
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "connectInternal: SecurityException during connect: ${e.message}", e)
            _connectionState.value = BleConnectionState.Error("SecurityException during connect: ${e.message}", e)
        } catch (e: Exception) {
            Log.e(TAG, "connectInternal: Exception during connect: ${e.message}", e)
            _connectionState.value = BleConnectionState.Error("Exception during connect: ${e.message}", e)
        }
    }

    /**
     * Disconnects from current peripheral and cancels any auto-reconnection attempts.
     */
    @SuppressLint("MissingPermission")
    fun disconnect() {
        Log.d(TAG, "disconnect: Initiating manual disconnect")
        isManualDisconnect = true
        autoReconnectEnabled = false
        cancelReconnect()
        setupJob?.cancel()
        closeGatt()
        Log.d(TAG, "GATT State Transition: DISCONNECTED (Manual)")
        _connectionState.value = BleConnectionState.Disconnected
        _reconnectStatus.value = ReconnectStatus.Idle
    }

    /**
     * Cancels active auto-reconnection loop.
     */
    fun cancelReconnect() {
        Log.d(TAG, "cancelReconnect: Cancelling auto-reconnection loop")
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
            Log.w(TAG, "sendCommand: Rejected - BLE is not in Ready state (Current: $state)")
            return Result.failure(
                IllegalStateException("Cannot send command: BLE is not in Ready state (Current: $state)")
            )
        }

        val gatt = currentGatt ?: run {
            Log.e(TAG, "sendCommand: currentGatt is null")
            return Result.failure(IllegalStateException("BluetoothGatt is null"))
        }
        val char = jkCharacteristic ?: run {
            Log.e(TAG, "sendCommand: JK Characteristic 0xFFE1 is null")
            return Result.failure(IllegalStateException("JK Characteristic 0xFFE1 is null"))
        }

        Log.d(TAG, "sendCommand: Transmitting ${data.size} bytes [${data.toHexString()}] to characteristic ${char.uuid}")
        return gattQueue.execute<ByteArray>("WriteCommand") {
            writeCharacteristicCompat(gatt, char, data)
        }.map { Unit }
    }

    @SuppressLint("MissingPermission")
    private fun closeGatt() {
        Log.d(TAG, "closeGatt: Closing GATT and clearing queue")
        gattQueue.clear()
        try {
            currentGatt?.disconnect()
            currentGatt?.close()
        } catch (e: Exception) {
            Log.w(TAG, "closeGatt: Error during gatt disconnect/close: ${e.message}")
        }
        currentGatt = null
        jkCharacteristic = null
    }

    internal fun handleConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
        val stateStr = when (newState) {
            BluetoothProfile.STATE_CONNECTED -> "CONNECTED"
            BluetoothProfile.STATE_CONNECTING -> "CONNECTING"
            BluetoothProfile.STATE_DISCONNECTING -> "DISCONNECTING"
            BluetoothProfile.STATE_DISCONNECTED -> "DISCONNECTED"
            else -> "UNKNOWN($newState)"
        }
        Log.d(TAG, "handleConnectionStateChange: device=${gatt.device.address}, status=$status, newState=$stateStr")

        if (status == BluetoothGatt.GATT_SUCCESS && newState == BluetoothProfile.STATE_CONNECTED) {
            // FIX #2: Guard against duplicate connected events (Android BLE stack sometimes fires
            // onClientConnectionState(connected=true) twice in rapid succession for the same GATT
            // instance. Without this guard, setupJob gets cancelled and re-launched while the
            // GattQueue is mid-operation, causing a race condition and lost callbacks.)
            if (setupJob?.isActive == true && currentGatt === gatt) {
                Log.d(TAG, "handleConnectionStateChange: Duplicate connected event ignored (setupJob active)")
                return
            }

            Log.d(TAG, "GATT State Transition: CONNECTED (status=$status)")
            currentGatt = gatt
            _connectionState.value = BleConnectionState.Connected
            _reconnectStatus.value = ReconnectStatus.Success

            // Start post-connection handshake sequence
            setupJob?.cancel()
            setupJob = scope.launch {
                performConnectionHandshake(gatt)
            }
        } else if (newState == BluetoothProfile.STATE_DISCONNECTED || status != BluetoothGatt.GATT_SUCCESS) {
            Log.w(TAG, "GATT State Transition: DISCONNECTED/ERROR (status=$status, newState=$stateStr)")
            setupJob?.cancel()
            closeGatt()

            if (!isManualDisconnect && autoReconnectEnabled && targetDevice != null) {
                Log.d(TAG, "handleConnectionStateChange: Unexpected disconnect, scheduling auto-reconnect")
                scheduleAutoReconnect()
            } else {
                Log.d(TAG, "GATT State Transition: DISCONNECTED (autoReconnectDisabled or manual)")
                _connectionState.value = BleConnectionState.Disconnected
                _reconnectStatus.value = ReconnectStatus.Idle
            }
        }
    }

    @SuppressLint("MissingPermission")
    internal suspend fun performConnectionHandshake(gatt: BluetoothGatt, password: String? = targetPassword) {
        Log.d(TAG, "performConnectionHandshake: Starting handshake sequence for device ${gatt.device.address}")

        // 1. Request high MTU (512 bytes) — with a short fallback timeout.
        // FIX #1: JK-BMS hardware modules (especially older firmware) do NOT always respond to
        // MTU negotiation. The old code used GattQueue's default 10s timeout, causing a 10s
        // deadlock before discoverServices() could run. BMS device supervision timeout is ~5-7s,
        // so it disconnects (status=8) before any useful GATT operation happens.
        // Solution: cap MTU wait at MTU_NEGOTIATE_TIMEOUT_MS (2s). If no callback arrives,
        // we simply proceed — Android L2CAP already negotiated a usable MTU at link layer.
        _connectionState.value = BleConnectionState.Connected
        Log.d(TAG, "performConnectionHandshake: Requesting MTU $REQUESTED_MTU (timeout: ${MTU_NEGOTIATE_TIMEOUT_MS}ms)")
        val mtuResult = withTimeoutOrNull(MTU_NEGOTIATE_TIMEOUT_MS) {
            gattQueue.execute<Int>("RequestMtu") {
                gatt.requestMtu(REQUESTED_MTU)
            }
        }
        if (mtuResult == null) {
            Log.w(TAG, "performConnectionHandshake: MTU negotiation timed out after ${MTU_NEGOTIATE_TIMEOUT_MS}ms; falling back to default MTU")
        } else {
            Log.d(TAG, "performConnectionHandshake: MTU negotiation outcome: $mtuResult")
        }
        // Always proceed regardless of MTU negotiation outcome.

        // 2. Discover Services
        Log.d(TAG, "GATT State Transition: DISCOVERING_SERVICES")
        _connectionState.value = BleConnectionState.DiscoveringServices
        val discoverResult = gattQueue.execute<Boolean>("DiscoverServices") {
            gatt.discoverServices()
        }

        if (discoverResult.isFailure) {
            val errorMsg = "Service discovery failed: ${discoverResult.exceptionOrNull()?.message}"
            Log.e(TAG, "performConnectionHandshake: $errorMsg")
            _connectionState.value = BleConnectionState.Error(errorMsg)
            return
        }
        Log.d(TAG, "performConnectionHandshake: Service discovery completed successfully")

        // 3. Locate JK Service (0xFFE0) and Characteristic (0xFFE1)
        Log.d(TAG, "performConnectionHandshake: Locating JK service (${GattUuids.JK_SERVICE_UUID}) and characteristics")
        gatt.services.forEach { s ->
            Log.d(TAG, "Discovered GATT Service: ${s.uuid}")
            s.characteristics.forEach { c ->
                Log.d(TAG, "  Characteristic: ${c.uuid} (instanceId=${c.instanceId}), props=${c.properties}, descriptors=${c.descriptors.map { it.uuid }}")
            }
        }

        val service = gatt.getService(GattUuids.JK_SERVICE_UUID)
        val jkCharacteristics = service?.characteristics?.filter { it.uuid == GattUuids.JK_CHARACTERISTIC_UUID } ?: emptyList()

        if (service == null || jkCharacteristics.isEmpty()) {
            val errorMsg = "JK-BMS service (0xFFE0) or characteristic (0xFFE1) not found"
            Log.e(TAG, "performConnectionHandshake: $errorMsg (serviceFound=${service != null}, charCount=${jkCharacteristics.size})")
            _connectionState.value = BleConnectionState.Error(errorMsg)
            return
        }

        // Select write characteristic (properties with WRITE or WRITE_NO_RESPONSE)
        val writeChar = jkCharacteristics.firstOrNull { 
            (it.properties and (BluetoothGattCharacteristic.PROPERTY_WRITE or BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE)) != 0 
        } ?: jkCharacteristics.first()
        jkCharacteristic = writeChar
        Log.d(TAG, "performConnectionHandshake: Selected write characteristic (instanceId=${writeChar.instanceId}, props=${writeChar.properties})")

        // 4. Enable notifications locally on all notify characteristics
        Log.d(TAG, "GATT State Transition: CONFIGURING_NOTIFICATIONS")
        _connectionState.value = BleConnectionState.ConfiguringNotifications

        for (char in jkCharacteristics) {
            val hasNotify = (char.properties and (BluetoothGattCharacteristic.PROPERTY_NOTIFY or BluetoothGattCharacteristic.PROPERTY_INDICATE)) != 0
            if (hasNotify) {
                val notifySuccess = gatt.setCharacteristicNotification(char, true)
                Log.d(TAG, "performConnectionHandshake: Local characteristic notification for instanceId=${char.instanceId} success=$notifySuccess")

                // 5. Write CCCD descriptor (0x2902) to enable peripheral notifications
                val cccdDescriptor = char.getDescriptor(GattUuids.CCCD_DESCRIPTOR_UUID)
                if (cccdDescriptor != null) {
                    Log.d(TAG, "performConnectionHandshake: Writing CCCD descriptor (0x2902) for instanceId=${char.instanceId} [${GattUuids.CCCD_ENABLE_NOTIFICATION.toHexString()}]")
                    val cccdResult = gattQueue.execute<ByteArray>("WriteCCCD_${char.instanceId}") {
                        writeDescriptorCompat(gatt, cccdDescriptor, GattUuids.CCCD_ENABLE_NOTIFICATION)
                    }
                    Log.d(TAG, "performConnectionHandshake: CCCD descriptor write result: isSuccess=${cccdResult.isSuccess}")
                }
            }
        }

        // Post-CCCD settling guard delay (150ms)
        delay(POST_CCCD_DELAY_MS)

        // 6. Adaptive Password Authentication Handshake
        Log.d(TAG, "GATT State Transition: AUTHENTICATING")
        _connectionState.value = BleConnectionState.Authenticating
        val authPassword = password ?: DEFAULT_PASSWORD
        val authFrame = JkCommandBuilder.buildPasswordAuthFrame(authPassword)

        Log.d(TAG, "performConnectionHandshake: Writing password auth frame (length=${authFrame.size}) [${authFrame.toHexString()}]")
        // Transmit Password Authentication Frame (0x05) through GattQueue to ensure
        // proper serialization after CCCD write completes.
        val authWriteResult = gattQueue.execute<ByteArray>("WriteAuthPassword") {
            writeCharacteristicCompat(gatt, writeChar, authFrame)
        }
        Log.d(TAG, "performConnectionHandshake: Password auth frame write result: isSuccess=${authWriteResult.isSuccess}")

        // Await acknowledgment, error, or telemetry stream with 6000ms timeout
        var authSuccess = false
        var authFailureReason: String? = null
        var receivedTelemetry = false

        // Launch delayed background job to emit cell info request query (0x96) at t = 1500ms
        // if connection is still in Authenticating state and has not received telemetry
        val wakeupJob = scope.launch {
            delay(TELEMETRY_WAKEUP_DELAY_MS)
            if (_connectionState.value == BleConnectionState.Authenticating && !receivedTelemetry && !authSuccess) {
                Log.d(TAG, "performConnectionHandshake: ${TELEMETRY_WAKEUP_DELAY_MS}ms silence detected, sending cell info (0x96) and device info (0x97) wakeup frames")
                val queryFrame = JkCommandBuilder.buildCellInfoRequest()
                gattQueue.execute<ByteArray>("WakeupCellInfoQuery") {
                    writeCharacteristicCompat(gatt, writeChar, queryFrame)
                }
                val infoFrame = JkCommandBuilder.buildDeviceInfoRequest()
                gattQueue.execute<ByteArray>("WakeupDeviceInfoQuery") {
                    writeCharacteristicCompat(gatt, writeChar, infoFrame)
                }
            }
        }

        try {
            Log.d(TAG, "performConnectionHandshake: Awaiting auth response or telemetry stream (timeout: ${HANDSHAKE_TIMEOUT_MS}ms)")
            withTimeoutOrNull(HANDSHAKE_TIMEOUT_MS) {
                incomingDataFlow.firstOrNull { data ->
                    // 1. Immediately recognize any telemetry preamble (0x55 0xAA 0xEB 0x90) regardless of packet length
                    if (data.size >= 4 &&
                        data[0] == 0x55.toByte() && data[1] == 0xAA.toByte() &&
                        data[2] == 0xEB.toByte() && data[3] == 0x90.toByte()
                    ) {
                        // Check if it's an explicit auth response (byte 4 = 0x05 or 0x06)
                        if (data.size >= 5 && (data[4] == JkCommandBuilder.COMMAND_AUTH_PASSWORD || data[4] == JkCommandBuilder.COMMAND_MODIFY_PASSWORD)) {
                            val result = JkFrameParser.parseAuthResponse(data)
                            Log.d(TAG, "performConnectionHandshake: Parsed frame auth result on RX preamble: $result")
                            when (result) {
                                is AuthResult.AuthSuccess -> {
                                    authSuccess = true
                                    true
                                }
                                is AuthResult.AuthFailed -> {
                                    authFailureReason = result.reason
                                    true
                                }
                                AuthResult.InvalidFrame -> false
                            }
                        } else {
                            Log.d(TAG, "performConnectionHandshake: Detected telemetry preamble [55 AA EB 90], length=${data.size}. Immediate Ready transition.")
                            receivedTelemetry = true
                            true
                        }
                    } else {
                        val result = JkFrameParser.parseAuthResponse(data)
                        Log.d(TAG, "performConnectionHandshake: Parsed frame auth result: $result")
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
                                false
                            }
                        }
                    }
                }
            }
        } finally {
            wakeupJob.cancel()
        }

        // Handle outcomes
        when {
            authSuccess || receivedTelemetry -> {
                Log.d(TAG, "Authentication outcome: Success (authSuccess=$authSuccess, receivedTelemetry=$receivedTelemetry). Transitioning to Ready.")
                _connectionState.value = BleConnectionState.Ready
                _reconnectStatus.value = ReconnectStatus.Idle
            }
            authFailureReason != null -> {
                val reason = authFailureReason ?: "Invalid BMS Password"
                Log.w(TAG, "Authentication outcome: AuthFailed ($reason)")
                _connectionState.value = BleConnectionState.AuthFailed(reason)
            }
            else -> {
                // Handshake timeout / silence
                Log.w(TAG, "Authentication outcome: Timeout / Silence after ${HANDSHAKE_TIMEOUT_MS}ms")
                _connectionState.value = BleConnectionState.Error("Handshake timeout")
            }
        }
    }

    internal fun handleMtuChanged(mtu: Int, status: Int) {
        Log.d(TAG, "handleMtuChanged: negotiated MTU = $mtu, status = $status")
        if (status == BluetoothGatt.GATT_SUCCESS) {
            gattQueue.completeCurrent(mtu)
        } else {
            Log.w(TAG, "handleMtuChanged: MTU change failed with status $status")
            gattQueue.failCurrent(IllegalStateException("MTU change failed with status $status"))
        }
    }

    internal fun handleServicesDiscovered(gatt: BluetoothGatt, status: Int) {
        Log.d(TAG, "handleServicesDiscovered: status=$status, total services=${gatt.services.size}")
        if (status == BluetoothGatt.GATT_SUCCESS) {
            for (svc in gatt.services) {
                Log.d(TAG, "Discovered Service: ${svc.uuid}")
                for (ch in svc.characteristics) {
                    Log.d(TAG, "  Discovered Characteristic: ${ch.uuid} (properties=0x${Integer.toHexString(ch.properties)})")
                }
            }
            gattQueue.completeCurrent(true)
        } else {
            Log.w(TAG, "handleServicesDiscovered: Service discovery failed with status $status")
            gattQueue.failCurrent(IllegalStateException("Discover services failed with status $status"))
        }
    }

    internal fun handleDescriptorWrite(descriptor: BluetoothGattDescriptor, status: Int) {
        @Suppress("DEPRECATION")
        val value = descriptor.value ?: byteArrayOf()
        Log.d(TAG, "handleDescriptorWrite: descriptor=${descriptor.uuid}, status=$status, value=[${value.toHexString()}]")
        if (status == BluetoothGatt.GATT_SUCCESS) {
            gattQueue.completeCurrent(value)
        } else {
            Log.w(TAG, "handleDescriptorWrite: Descriptor write failed with status $status")
            gattQueue.failCurrent(IllegalStateException("Descriptor write failed with status $status"))
        }
    }

    internal fun handleCharacteristicWrite(characteristic: BluetoothGattCharacteristic, status: Int) {
        @Suppress("DEPRECATION")
        val value = characteristic.value ?: byteArrayOf()
        Log.d(TAG, "handleCharacteristicWrite: characteristic=${characteristic.uuid}, status=$status, value=[${value.toHexString()}]")
        if (status == BluetoothGatt.GATT_SUCCESS) {
            gattQueue.completeCurrent(value)
        } else {
            Log.w(TAG, "handleCharacteristicWrite: Characteristic write failed with status $status")
            gattQueue.failCurrent(IllegalStateException("Characteristic write failed with status $status"))
        }
    }

    internal fun handleIncomingBytes(uuid: String, value: ByteArray) {
        Log.d(TAG, "handleIncomingBytes: characteristic=$uuid, length=${value.size}, hex=[${value.toHexString()}]")
        if (uuid.equals(GattUuids.JK_CHARACTERISTIC_UUID.toString(), ignoreCase = true)) {
            _incomingDataFlow.tryEmit(value)
        }
    }

    private fun scheduleAutoReconnect() {
        val device = targetDevice ?: return
        Log.d(TAG, "scheduleAutoReconnect: Scheduling reconnection attempts for device ${device.address}")
        reconnectJob?.cancel()
        reconnectJob = scope.launch {
            for (attempt in 1..MAX_RECONNECT_ATTEMPTS) {
                if (isManualDisconnect || !autoReconnectEnabled) break

                val delayMs = calculateBackoffDelay(attempt)
                Log.d(TAG, "scheduleAutoReconnect: Attempt $attempt/$MAX_RECONNECT_ATTEMPTS in ${delayMs}ms")
                _reconnectStatus.value = ReconnectStatus.Reconnecting(
                    attempt = attempt,
                    maxAttempts = MAX_RECONNECT_ATTEMPTS,
                    delayMs = delayMs
                )
                _connectionState.value = BleConnectionState.Connecting

                delay(delayMs)

                if (isManualDisconnect || !autoReconnectEnabled) break

                Log.d(TAG, "scheduleAutoReconnect: Executing reconnect attempt $attempt")
                connectInternal(device)

                // Wait up to 10s for connection to become Ready or transition to another state
                var waitedMs = 0L
                while (waitedMs < 10_000L) {
                    if (_connectionState.value == BleConnectionState.Ready) {
                        Log.d(TAG, "scheduleAutoReconnect: Connection established and Ready on attempt $attempt")
                        _reconnectStatus.value = ReconnectStatus.Idle
                        return@launch
                    }
                    if (_connectionState.value is BleConnectionState.Error ||
                        _connectionState.value == BleConnectionState.Disconnected
                    ) {
                        Log.w(TAG, "scheduleAutoReconnect: Attempt $attempt resulted in error or disconnected state")
                        break
                    }
                    delay(200L)
                    waitedMs += 200L
                }
            }

            if (_connectionState.value != BleConnectionState.Ready) {
                Log.e(TAG, "scheduleAutoReconnect: Exceeded max reconnect attempts ($MAX_RECONNECT_ATTEMPTS)")
                _reconnectStatus.value = ReconnectStatus.Failed("Exceeded max reconnect attempts ($MAX_RECONNECT_ATTEMPTS)")
                _connectionState.value = BleConnectionState.Disconnected
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun writeCharacteristicCompat(
        gatt: BluetoothGatt,
        characteristic: BluetoothGattCharacteristic,
        data: ByteArray
    ): Boolean {
        val writeType = if ((characteristic.properties and BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE) != 0) {
            BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE
        } else {
            BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
        }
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
        private const val TAG = "BleConnectionManager"
        const val REQUESTED_MTU = 512
        const val MAX_RECONNECT_ATTEMPTS = 5
        const val HANDSHAKE_TIMEOUT_MS = 6000L
        const val TELEMETRY_WAKEUP_DELAY_MS = 1500L
        const val POST_CCCD_DELAY_MS = 150L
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
