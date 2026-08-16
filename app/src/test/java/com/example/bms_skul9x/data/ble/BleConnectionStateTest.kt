package com.example.bms_skul9x.data.ble

import com.example.bms_skul9x.data.ble.model.BleConnectionState
import com.example.bms_skul9x.data.ble.model.BleDeviceItem
import com.example.bms_skul9x.data.ble.model.ReconnectStatus
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class BleConnectionStateTest {

    @Test
    fun `BleConnectionState sealed hierarchy types and equality`() {
        val disconnected: BleConnectionState = BleConnectionState.Disconnected
        val connecting: BleConnectionState = BleConnectionState.Connecting
        val connected: BleConnectionState = BleConnectionState.Connected
        val discovering: BleConnectionState = BleConnectionState.DiscoveringServices
        val configuring: BleConnectionState = BleConnectionState.ConfiguringNotifications
        val authenticating: BleConnectionState = BleConnectionState.Authenticating
        val ready: BleConnectionState = BleConnectionState.Ready
        val authFailed = BleConnectionState.AuthFailed("Invalid Password")
        val error = BleConnectionState.Error("GATT Error 133")

        assertThat(disconnected).isEqualTo(BleConnectionState.Disconnected)
        assertThat(connecting).isEqualTo(BleConnectionState.Connecting)
        assertThat(connected).isEqualTo(BleConnectionState.Connected)
        assertThat(discovering).isEqualTo(BleConnectionState.DiscoveringServices)
        assertThat(configuring).isEqualTo(BleConnectionState.ConfiguringNotifications)
        assertThat(authenticating).isEqualTo(BleConnectionState.Authenticating)
        assertThat(ready).isEqualTo(BleConnectionState.Ready)
        assertThat(authFailed.reason).isEqualTo("Invalid Password")
        assertThat(error.message).isEqualTo("GATT Error 133")
    }

    @Test
    fun `ReconnectStatus represents exponential backoff states properly`() {
        val idle: ReconnectStatus = ReconnectStatus.Idle
        val reconnecting = ReconnectStatus.Reconnecting(attempt = 2, maxAttempts = 5, delayMs = 2000L)
        val success: ReconnectStatus = ReconnectStatus.Success
        val failed = ReconnectStatus.Failed("Max retries exceeded")

        assertThat(idle).isEqualTo(ReconnectStatus.Idle)
        assertThat(reconnecting.attempt).isEqualTo(2)
        assertThat(reconnecting.maxAttempts).isEqualTo(5)
        assertThat(reconnecting.delayMs).isEqualTo(2000L)
        assertThat(success).isEqualTo(ReconnectStatus.Success)
        assertThat(failed.reason).isEqualTo("Max retries exceeded")
    }

    @Test
    fun `calculateBackoffDelay produces exponential progression up to 5 attempts`() {
        assertThat(BleConnectionManager.calculateBackoffDelay(1)).isEqualTo(1_000L)
        assertThat(BleConnectionManager.calculateBackoffDelay(2)).isEqualTo(2_000L)
        assertThat(BleConnectionManager.calculateBackoffDelay(3)).isEqualTo(4_000L)
        assertThat(BleConnectionManager.calculateBackoffDelay(4)).isEqualTo(8_000L)
        assertThat(BleConnectionManager.calculateBackoffDelay(5)).isEqualTo(16_000L)
        // Values clamped above 5
        assertThat(BleConnectionManager.calculateBackoffDelay(6)).isEqualTo(16_000L)
    }

    @Test
    fun `BleDeviceItem displayName falls back gracefully when name is null or blank`() {
        val itemWithName = BleDeviceItem(
            address = "AA:BB:CC:DD:EE:FF",
            name = "JK-B2A24S20P",
            rssi = -65
        )
        assertThat(itemWithName.displayName).isEqualTo("JK-B2A24S20P")

        val itemWithNullName = BleDeviceItem(
            address = "11:22:33:44:55:66",
            name = null,
            rssi = -80
        )
        assertThat(itemWithNullName.displayName).isEqualTo("Unknown Device (11:22:33:44:55:66)")

        val itemWithBlankName = BleDeviceItem(
            address = "11:22:33:44:55:66",
            name = "   ",
            rssi = -80
        )
        assertThat(itemWithBlankName.displayName).isEqualTo("Unknown Device (11:22:33:44:55:66)")
    }

    @Test
    fun `GattUuids constants conform to standard JK-BMS specification`() {
        assertThat(GattUuids.JK_SERVICE_UUID.toString()).isEqualTo("0000ffe0-0000-1000-8000-00805f9b34fb")
        assertThat(GattUuids.JK_CHARACTERISTIC_UUID.toString()).isEqualTo("0000ffe1-0000-1000-8000-00805f9b34fb")
        assertThat(GattUuids.CCCD_DESCRIPTOR_UUID.toString()).isEqualTo("00002902-0000-1000-8000-00805f9b34fb")
        assertThat(GattUuids.CCCD_ENABLE_NOTIFICATION).isEqualTo(byteArrayOf(0x01, 0x00))
        assertThat(GattUuids.CCCD_DISABLE_NOTIFICATION).isEqualTo(byteArrayOf(0x00, 0x00))
    }
}
