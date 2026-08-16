package com.example.bms_skul9x.data.ble.model

/**
 * Represents the finite lifecycle state of a BLE connection to a JK-BMS peripheral.
 */
sealed interface BleConnectionState {
    /** BLE peripheral is completely disconnected. */
    data object Disconnected : BleConnectionState

    /** Establishing initial physical link to BLE peripheral. */
    data object Connecting : BleConnectionState

    /** Physical link connected; negotiating MTU. */
    data object Connected : BleConnectionState

    /** Discovering GATT services on peripheral. */
    data object DiscoveringServices : BleConnectionState

    /** Subscribing to notifications on characteristic 0xFFE1 (writing CCCD 0x2902). */
    data object ConfiguringNotifications : BleConnectionState

    /** Authenticating connection with BMS peripheral password. */
    data object Authenticating : BleConnectionState

    /** GATT connection is fully established and ready for bidirectional communication. */
    data object Ready : BleConnectionState

    /** Authentication failed (e.g. invalid password). */
    data class AuthFailed(val reason: String) : BleConnectionState

    /** An error occurred during connection or communication. */
    data class Error(val message: String, val cause: Throwable? = null) : BleConnectionState
}

/**
 * Represents the status of the automatic reconnection engine.
 */
sealed interface ReconnectStatus {
    /** No reconnection in progress. */
    data object Idle : ReconnectStatus

    /** Reconnecting attempt [attempt] of [maxAttempts] after [delayMs] delay. */
    data class Reconnecting(
        val attempt: Int,
        val maxAttempts: Int,
        val delayMs: Long
    ) : ReconnectStatus

    /** Auto-reconnect succeeded. */
    data object Success : ReconnectStatus

    /** Reconnection failed permanently (e.g. max retries exceeded or Bluetooth off). */
    data class Failed(val reason: String) : ReconnectStatus
}
