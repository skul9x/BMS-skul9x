package com.example.bms_skul9x.domain.usecase

import com.example.bms_skul9x.data.ble.model.BleDeviceItem
import com.example.bms_skul9x.domain.repository.BmsRepository
import kotlinx.coroutines.flow.StateFlow

/**
 * Use case responsible for scanning, stopping scans, and observing discovered JK-BMS peripherals.
 */
class ScanDevicesUseCase(
    private val repository: BmsRepository
) {
    val discoveredDevices: StateFlow<List<BleDeviceItem>> = repository.discoveredDevices

    val isScanning: StateFlow<Boolean> = repository.isScanning

    fun startScan(timeoutMs: Long = 15_000L): Boolean {
        return repository.startScan(timeoutMs)
    }

    fun stopScan() {
        repository.stopScan()
    }

    fun clearDevices() {
        repository.clearDiscoveredDevices()
    }
}
