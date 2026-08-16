package com.example.bms_skul9x.data.ble

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import com.example.bms_skul9x.data.ble.model.BleDeviceItem
import com.example.bms_skul9x.util.BlePermissionHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Lifecycle-aware BLE Scanner responsible for scanning nearby peripherals,
 * filtering for JK-BMS advertising packets (0xFFE0 service UUID or "JK"/"BMS" device names),
 * and streaming real-time discovered device updates.
 */
class BleScanner(
    private val context: Context,
    private val bluetoothAdapter: BluetoothAdapter? = (context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
) {
    private val _discoveredDevices = MutableStateFlow<List<BleDeviceItem>>(emptyList())
    val discoveredDevices: StateFlow<List<BleDeviceItem>> = _discoveredDevices.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val deviceMap = mutableMapOf<String, BleDeviceItem>()
    private var timeoutJob: Job? = null

    internal val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            handleScanResult(result)
        }

        override fun onBatchScanResults(results: List<ScanResult>) {
            results.forEach { handleScanResult(it) }
        }

        override fun onScanFailed(errorCode: Int) {
            _isScanning.value = false
        }
    }

    /**
     * Starts low-latency BLE scanning for JK-BMS devices.
     * Automatically stops scanning after [timeoutMs] to conserve battery.
     *
     * @param timeoutMs Timeout duration in milliseconds (default 15,000ms).
     * @return True if scanning successfully initiated, false otherwise.
     */
    @SuppressLint("MissingPermission")
    fun startScan(timeoutMs: Long = DEFAULT_SCAN_TIMEOUT_MS): Boolean {
        if (_isScanning.value) return true

        try {
            if (!BlePermissionHelper.hasBlePermissions(context)) {
                return false
            }
        } catch (_: Throwable) {
            // Context/Permission check fallback
        }

        val adapter = bluetoothAdapter ?: return false
        if (!adapter.isEnabled) return false

        val scanner = adapter.bluetoothLeScanner ?: return false

        return try {
            val settings = ScanSettings.Builder()
                .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                .build()

            scanner.startScan(null, settings, scanCallback)
            _isScanning.value = true

            timeoutJob?.cancel()
            timeoutJob = scope.launch {
                delay(timeoutMs)
                stopScan()
            }
            true
        } catch (e: SecurityException) {
            _isScanning.value = false
            false
        } catch (e: Throwable) {
            _isScanning.value = false
            false
        }
    }

    /**
     * Manually stops active BLE scanning.
     */
    @SuppressLint("MissingPermission")
    fun stopScan() {
        timeoutJob?.cancel()
        timeoutJob = null

        if (!_isScanning.value) return

        try {
            bluetoothAdapter?.bluetoothLeScanner?.stopScan(scanCallback)
        } catch (_: Throwable) {
            // Ignore potential security/state exceptions during teardown
        }

        _isScanning.value = false
    }

    /**
     * Clears all cached discovered devices.
     */
    fun clearDiscoveredDevices() {
        synchronized(deviceMap) {
            deviceMap.clear()
            _discoveredDevices.value = emptyList()
        }
    }

    @SuppressLint("MissingPermission")
    internal fun handleScanResult(result: ScanResult) {
        val device = try {
            result.device
        } catch (_: Throwable) {
            null
        } ?: return

        val address = try {
            device.address
        } catch (_: Throwable) {
            null
        } ?: return

        val rawName = try {
            device.name
        } catch (_: Throwable) {
            null
        } ?: try {
            result.scanRecord?.deviceName
        } catch (_: Throwable) {
            null
        }

        val isJk = isJkBmsDevice(rawName, result)
        if (!isJk) return

        val item = BleDeviceItem(
            address = address,
            name = rawName,
            rssi = result.rssi,
            isJkBms = true,
            lastSeenTimestamp = System.currentTimeMillis(),
            device = device
        )

        synchronized(deviceMap) {
            deviceMap[address] = item
            _discoveredDevices.value = deviceMap.values.sortedByDescending { it.rssi }
        }
    }

    companion object {
        const val DEFAULT_SCAN_TIMEOUT_MS = 15_000L

        /**
         * Checks if a scan result belongs to a JK-BMS peripheral by examining advertised names
         * or 0xFFE0 service UUID presence in the scan record.
         */
        fun isJkBmsDevice(name: String?, result: ScanResult): Boolean {
            if (name != null) {
                val upper = name.uppercase()
                if (upper.contains("JK") || upper.contains("BMS")) {
                    return true
                }
            }
            try {
                val serviceUuids = result.scanRecord?.serviceUuids
                if (serviceUuids != null) {
                    val targetUuidString = GattUuids.JK_SERVICE_UUID.toString()
                    return serviceUuids.any {
                        try {
                            it.uuid.toString().equals(targetUuidString, ignoreCase = true)
                        } catch (_: Throwable) {
                            it.toString().contains("ffe0", ignoreCase = true)
                        }
                    }
                }
            } catch (_: Throwable) {
                // In case of unmocked platform types
            }
            return false
        }
    }
}
