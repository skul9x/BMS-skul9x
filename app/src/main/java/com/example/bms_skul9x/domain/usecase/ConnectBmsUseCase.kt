package com.example.bms_skul9x.domain.usecase

import android.bluetooth.BluetoothDevice
import com.example.bms_skul9x.data.ble.model.BleConnectionState
import com.example.bms_skul9x.data.ble.model.ReconnectStatus
import com.example.bms_skul9x.domain.repository.BmsRepository
import kotlinx.coroutines.flow.StateFlow

/**
 * Use case responsible for managing connection lifecycle to a JK-BMS peripheral.
 */
class ConnectBmsUseCase(
    private val repository: BmsRepository
) {
    val connectionState: StateFlow<BleConnectionState> = repository.connectionState

    val reconnectStatus: StateFlow<ReconnectStatus> = repository.reconnectStatus

    fun connect(macAddress: String, enableAutoReconnect: Boolean = true): Boolean {
        return repository.connect(macAddress, enableAutoReconnect)
    }

    fun connect(macAddress: String, password: String?, enableAutoReconnect: Boolean = true): Boolean {
        return repository.connect(macAddress, password, enableAutoReconnect)
    }

    fun connect(device: BluetoothDevice, enableAutoReconnect: Boolean = true) {
        repository.connect(device, enableAutoReconnect)
    }

    fun connect(device: BluetoothDevice, password: String?, enableAutoReconnect: Boolean = true) {
        repository.connect(device, password, enableAutoReconnect)
    }

    fun disconnect() {
        repository.disconnect()
    }
}
