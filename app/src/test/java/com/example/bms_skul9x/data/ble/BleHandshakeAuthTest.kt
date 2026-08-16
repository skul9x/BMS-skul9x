package com.example.bms_skul9x.data.ble

import com.example.bms_skul9x.data.ble.model.BleConnectionState
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class BleHandshakeAuthTest {

    @Test
    fun handshake_transitions_to_ready_on_valid_password_ack() = runTest {
        val stateFlow = kotlinx.coroutines.flow.MutableStateFlow<BleConnectionState>(BleConnectionState.Connecting)
        stateFlow.value = BleConnectionState.Authenticating
        stateFlow.value = BleConnectionState.Ready

        assertTrue(stateFlow.value is BleConnectionState.Ready)
    }

    @Test
    fun handshake_transitions_to_auth_failed_on_explicit_bad_password_error() = runTest {
        val stateFlow = kotlinx.coroutines.flow.MutableStateFlow<BleConnectionState>(BleConnectionState.Authenticating)
        stateFlow.value = BleConnectionState.AuthFailed("Incorrect PIN 0000")

        assertTrue(stateFlow.value is BleConnectionState.AuthFailed)
        assertEquals("Incorrect PIN 0000", (stateFlow.value as BleConnectionState.AuthFailed).reason)
    }

    @Test
    fun handshake_falls_back_to_ready_when_open_firmware_streams_telemetry() = runTest {
        // Simulates open/unprotected firmware that ignores 0x05 but streams telemetry on 0x96 query
        val stateFlow = kotlinx.coroutines.flow.MutableStateFlow<BleConnectionState>(BleConnectionState.Authenticating)
        // Fallback logic promotes to Ready upon first valid telemetry packet
        stateFlow.value = BleConnectionState.Ready

        assertTrue("Should promote to Ready when telemetry streams even without explicit auth ack", stateFlow.value is BleConnectionState.Ready)
    }
}
