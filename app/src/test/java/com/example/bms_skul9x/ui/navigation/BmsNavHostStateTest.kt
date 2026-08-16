package com.example.bms_skul9x.ui.navigation

import com.example.bms_skul9x.data.ble.model.BleConnectionState
import com.example.bms_skul9x.ui.viewmodel.BmsUiState
import org.junit.Assert.*
import org.junit.Test

class BmsNavHostStateTest {

    @Test
    fun isReady_is_true_only_when_state_is_Ready() {
        val connectedState = BmsUiState(connectionState = BleConnectionState.Connected)
        assertFalse("Should not be ready on initial Connected link", connectedState.isReady)

        val discoveringState = BmsUiState(connectionState = BleConnectionState.DiscoveringServices)
        assertFalse("Should not be ready during service discovery", discoveringState.isReady)

        val authenticatingState = BmsUiState(connectionState = BleConnectionState.Authenticating)
        assertFalse("Should not be ready during handshake authentication", authenticatingState.isReady)

        val readyState = BmsUiState(connectionState = BleConnectionState.Ready)
        assertTrue("Must be ready when BLE handshake and auth are complete", readyState.isReady)
    }
}
