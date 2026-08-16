package com.example.bms_skul9x.data.ble

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothGattService
import android.bluetooth.BluetoothProfile
import android.bluetooth.BluetoothStatusCodes
import android.content.Context
import com.example.bms_skul9x.data.ble.model.BleConnectionState
import com.example.bms_skul9x.data.ble.model.ReconnectStatus
import com.example.bms_skul9x.data.protocol.JkCommandBuilder
import com.example.bms_skul9x.util.BlePermissionHelper
import com.google.common.truth.Truth.assertThat
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BleHandshakeOptimizationTest {

    private val context = mockk<Context>(relaxed = true)
    private val bluetoothAdapter = mockk<BluetoothAdapter>(relaxed = true)
    private val device = mockk<BluetoothDevice>(relaxed = true)
    private val gatt = mockk<BluetoothGatt>(relaxed = true)
    private val service = mockk<BluetoothGattService>(relaxed = true)
    private val characteristic = mockk<BluetoothGattCharacteristic>(relaxed = true)
    private val descriptor = mockk<BluetoothGattDescriptor>(relaxed = true)

    private val writtenFrames = mutableListOf<ByteArray>()
    private var charValue: ByteArray? = null
    private var descValue: ByteArray? = null

    @Before
    fun setUp() {
        mockkObject(BlePermissionHelper)
        every { BlePermissionHelper.hasBlePermissions(any()) } returns true

        writtenFrames.clear()
        charValue = null
        descValue = null

        every { device.address } returns "AA:BB:CC:DD:EE:FF"
        every { device.name } returns "JK-B2A24S20P"
        every { bluetoothAdapter.getRemoteDevice(any<String>()) } returns device

        every { gatt.device } returns device
        every { gatt.services } returns listOf(service)
        every { gatt.getService(GattUuids.JK_SERVICE_UUID) } returns service
        every { service.characteristics } returns listOf(characteristic)
        every { service.getCharacteristic(GattUuids.JK_CHARACTERISTIC_UUID) } returns characteristic
        every { characteristic.uuid } returns GattUuids.JK_CHARACTERISTIC_UUID
        every { characteristic.properties } returns (BluetoothGattCharacteristic.PROPERTY_WRITE or BluetoothGattCharacteristic.PROPERTY_NOTIFY)
        every { characteristic.getDescriptor(GattUuids.CCCD_DESCRIPTOR_UUID) } returns descriptor
        every { descriptor.uuid } returns GattUuids.CCCD_DESCRIPTOR_UUID

        @Suppress("DEPRECATION")
        every { characteristic.value = any() } answers { charValue = firstArg() }
        @Suppress("DEPRECATION")
        every { characteristic.setValue(any<ByteArray>()) } answers { charValue = firstArg(); true }
        @Suppress("DEPRECATION")
        every { characteristic.value } answers { charValue }

        @Suppress("DEPRECATION")
        every { descriptor.value = any() } answers { descValue = firstArg() }
        @Suppress("DEPRECATION")
        every { descriptor.setValue(any<ByteArray>()) } answers { descValue = firstArg(); true }
        @Suppress("DEPRECATION")
        every { descriptor.value } answers { descValue }

        every { gatt.setCharacteristicNotification(characteristic, true) } returns true
        every { device.connectGatt(any(), any(), any(), any()) } returns gatt
        every { device.connectGatt(any(), any(), any()) } returns gatt
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    private fun setupGattMocks(manager: BleConnectionManager) {
        every { gatt.requestMtu(any()) } answers {
            manager.handleMtuChanged(512, BluetoothGatt.GATT_SUCCESS)
            true
        }

        every { gatt.discoverServices() } answers {
            manager.handleServicesDiscovered(gatt, BluetoothGatt.GATT_SUCCESS)
            true
        }

        every { gatt.writeDescriptor(descriptor, any()) } answers {
            val data = secondArg<ByteArray>()
            manager.handleDescriptorWrite(descriptor, BluetoothGatt.GATT_SUCCESS)
            BluetoothStatusCodes.SUCCESS
        }

        @Suppress("DEPRECATION")
        every { gatt.writeDescriptor(descriptor) } answers {
            manager.handleDescriptorWrite(descriptor, BluetoothGatt.GATT_SUCCESS)
            true
        }

        every { gatt.writeCharacteristic(characteristic, any(), any()) } answers {
            val data = secondArg<ByteArray>()
            writtenFrames.add(data.copyOf())
            manager.handleCharacteristicWrite(characteristic, BluetoothGatt.GATT_SUCCESS)
            BluetoothStatusCodes.SUCCESS
        }

        @Suppress("DEPRECATION")
        every { gatt.writeCharacteristic(characteristic) } answers {
            val data = charValue ?: characteristic.value ?: byteArrayOf()
            writtenFrames.add(data.copyOf())
            manager.handleCharacteristicWrite(characteristic, BluetoothGatt.GATT_SUCCESS)
            true
        }
    }

    @Test
    fun `successful password auth handshake transitions to Ready on immediate 0x05 ACK`() = runTest {
        val testDispatcher = StandardTestDispatcher(testScheduler)
        val managerScope = CoroutineScope(testDispatcher + SupervisorJob())
        val manager = BleConnectionManager(
            context = context,
            bluetoothAdapter = bluetoothAdapter,
            dispatcher = testDispatcher,
            scope = managerScope
        )
        setupGattMocks(manager)

        val handshakeJob = launch {
            manager.performConnectionHandshake(gatt, "1234")
        }

        // Advance through MTU, Service Discovery, CCCD write (150ms delay) and Auth frame write
        advanceTimeBy(200L)
        assertThat(manager.connectionState.value).isEqualTo(BleConnectionState.Authenticating)

        // Device responds with 0x05 ACK (Status 0 = Success)
        val authAckFrame = byteArrayOf(
            0x55.toByte(), 0xAA.toByte(), 0xEB.toByte(), 0x90.toByte(),
            0x05.toByte(), 0x01.toByte(), 0x00.toByte()
        )
        manager.handleIncomingBytes(GattUuids.JK_CHARACTERISTIC_UUID.toString(), authAckFrame)

        advanceUntilIdle()
        assertThat(manager.connectionState.value).isEqualTo(BleConnectionState.Ready)
        handshakeJob.cancel()
    }

    @Test
    fun `password auth failure transitions to AuthFailed on explicit 0x05 error code`() = runTest {
        val testDispatcher = StandardTestDispatcher(testScheduler)
        val managerScope = CoroutineScope(testDispatcher + SupervisorJob())
        val manager = BleConnectionManager(
            context = context,
            bluetoothAdapter = bluetoothAdapter,
            dispatcher = testDispatcher,
            scope = managerScope
        )
        setupGattMocks(manager)

        val handshakeJob = launch {
            manager.performConnectionHandshake(gatt, "9999")
        }

        advanceTimeBy(200L)
        assertThat(manager.connectionState.value).isEqualTo(BleConnectionState.Authenticating)

        // Device responds with 0x05 NACK (Status 2 = Invalid Password)
        val authNackFrame = byteArrayOf(
            0x55.toByte(), 0xAA.toByte(), 0xEB.toByte(), 0x90.toByte(),
            0x05.toByte(), 0x01.toByte(), 0x02.toByte()
        )
        manager.handleIncomingBytes(GattUuids.JK_CHARACTERISTIC_UUID.toString(), authNackFrame)

        advanceUntilIdle()
        assertThat(manager.connectionState.value).isInstanceOf(BleConnectionState.AuthFailed::class.java)
        val authFailed = manager.connectionState.value as BleConnectionState.AuthFailed
        assertThat(authFailed.reason).isEqualTo("Invalid BMS Password")
        handshakeJob.cancel()
    }

    @Test
    fun `early telemetry fallback promotes to Ready on fragmented 20-byte chunks without 0x05 ACK`() = runTest {
        val testDispatcher = StandardTestDispatcher(testScheduler)
        val managerScope = CoroutineScope(testDispatcher + SupervisorJob())
        val manager = BleConnectionManager(
            context = context,
            bluetoothAdapter = bluetoothAdapter,
            dispatcher = testDispatcher,
            scope = managerScope
        )
        setupGattMocks(manager)

        val handshakeJob = launch {
            manager.performConnectionHandshake(gatt, "1234")
        }

        advanceTimeBy(200L)
        assertThat(manager.connectionState.value).isEqualTo(BleConnectionState.Authenticating)

        // Device sends 20-byte fragmented chunk with telemetry preamble [0x55 0xAA 0xEB 0x90] and protocol version 0x02
        val chunk1 = byteArrayOf(
            0x55.toByte(), 0xAA.toByte(), 0xEB.toByte(), 0x90.toByte(),
            0x02.toByte()
        ) + ByteArray(15)

        manager.handleIncomingBytes(GattUuids.JK_CHARACTERISTIC_UUID.toString(), chunk1)

        advanceUntilIdle()
        assertThat(manager.connectionState.value).isEqualTo(BleConnectionState.Ready)
        handshakeJob.cancel()
    }

    @Test
    fun `wake-up 0x96 query transmission occurs on 1500ms silence`() = runTest {
        val testDispatcher = StandardTestDispatcher(testScheduler)
        val managerScope = CoroutineScope(testDispatcher + SupervisorJob())
        val manager = BleConnectionManager(
            context = context,
            bluetoothAdapter = bluetoothAdapter,
            dispatcher = testDispatcher,
            scope = managerScope
        )
        setupGattMocks(manager)

        val handshakeJob = launch {
            manager.performConnectionHandshake(gatt, "1234")
        }

        // Advance through initial negotiation and auth write (around t=200ms)
        advanceTimeBy(500L)
        assertThat(manager.connectionState.value).isEqualTo(BleConnectionState.Authenticating)
        assertThat(writtenFrames).hasSize(1)
        assertThat(writtenFrames[0][4]).isEqualTo(JkCommandBuilder.COMMAND_AUTH_PASSWORD)

        // Advance by 1600ms (total t=2100ms > 200ms + 1500ms wakeup delay)
        advanceTimeBy(1600L)
        assertThat(writtenFrames).hasSize(2)
        // Check that the second written frame is the 0x96 query frame
        assertThat(writtenFrames[1][4]).isEqualTo(JkCommandBuilder.COMMAND_CELL_INFO)

        handshakeJob.cancel()
    }

    @Test
    fun `genuine handshake timeout occurs after full 6000ms duration`() = runTest {
        val testDispatcher = StandardTestDispatcher(testScheduler)
        val managerScope = CoroutineScope(testDispatcher + SupervisorJob())
        val manager = BleConnectionManager(
            context = context,
            bluetoothAdapter = bluetoothAdapter,
            dispatcher = testDispatcher,
            scope = managerScope
        )
        setupGattMocks(manager)

        val handshakeJob = launch {
            manager.performConnectionHandshake(gatt, "1234")
        }

        advanceTimeBy(200L)
        assertThat(manager.connectionState.value).isEqualTo(BleConnectionState.Authenticating)

        // Advance past 6000ms without sending any incoming telemetry or ack bytes
        advanceTimeBy(6100L)
        advanceUntilIdle()

        assertThat(manager.connectionState.value).isInstanceOf(BleConnectionState.Error::class.java)
        val errorState = manager.connectionState.value as BleConnectionState.Error
        assertThat(errorState.message).contains("Handshake timeout")
        handshakeJob.cancel()
    }

    @Test
    fun `auto-reconnect backoff progression conforms to 1s 2s 4s 8s 16s up to 5 attempts`() = runTest {
        // 1. Verify exponential backoff calculation helper
        assertThat(BleConnectionManager.calculateBackoffDelay(1)).isEqualTo(1_000L)
        assertThat(BleConnectionManager.calculateBackoffDelay(2)).isEqualTo(2_000L)
        assertThat(BleConnectionManager.calculateBackoffDelay(3)).isEqualTo(4_000L)
        assertThat(BleConnectionManager.calculateBackoffDelay(4)).isEqualTo(8_000L)
        assertThat(BleConnectionManager.calculateBackoffDelay(5)).isEqualTo(16_000L)

        // 2. Verify state progression during auto-reconnection loop
        val testDispatcher = StandardTestDispatcher(testScheduler)
        val managerScope = CoroutineScope(testDispatcher + SupervisorJob())
        val manager = BleConnectionManager(
            context = context,
            bluetoothAdapter = bluetoothAdapter,
            dispatcher = testDispatcher,
            scope = managerScope
        )

        // Connect initially to set targetDevice
        manager.connect(device, password = "1234", enableAutoReconnect = true)
        assertThat(manager.connectionState.value).isEqualTo(BleConnectionState.Connecting)

        // Simulate reconnect failures where connectGatt returns null
        every { device.connectGatt(any(), any(), any(), any()) } returns null
        every { device.connectGatt(any(), any(), any()) } returns null

        // Trigger unexpected disconnect to start auto-reconnection loop
        manager.handleConnectionStateChange(gatt, BluetoothGatt.GATT_FAILURE, BluetoothProfile.STATE_DISCONNECTED)

        // Run current tasks on dispatcher to start the reconnect loop
        testScheduler.runCurrent()

        // Attempt 1: delay 1s
        assertThat(manager.reconnectStatus.value).isEqualTo(
            ReconnectStatus.Reconnecting(attempt = 1, maxAttempts = 5, delayMs = 1000L)
        )

        // Advance 1s: Attempt 1 executes, fails, immediately schedules Attempt 2 (delay 2s)
        advanceTimeBy(1000L)
        testScheduler.runCurrent()
        assertThat(manager.reconnectStatus.value).isEqualTo(
            ReconnectStatus.Reconnecting(attempt = 2, maxAttempts = 5, delayMs = 2000L)
        )

        // Advance 2s: Attempt 2 executes, fails, schedules Attempt 3 (delay 4s)
        advanceTimeBy(2000L)
        testScheduler.runCurrent()
        assertThat(manager.reconnectStatus.value).isEqualTo(
            ReconnectStatus.Reconnecting(attempt = 3, maxAttempts = 5, delayMs = 4000L)
        )

        // Advance 4s: Attempt 3 executes, fails, schedules Attempt 4 (delay 8s)
        advanceTimeBy(4000L)
        testScheduler.runCurrent()
        assertThat(manager.reconnectStatus.value).isEqualTo(
            ReconnectStatus.Reconnecting(attempt = 4, maxAttempts = 5, delayMs = 8000L)
        )

        // Advance 8s: Attempt 4 executes, fails, schedules Attempt 5 (delay 16s)
        advanceTimeBy(8000L)
        testScheduler.runCurrent()
        assertThat(manager.reconnectStatus.value).isEqualTo(
            ReconnectStatus.Reconnecting(attempt = 5, maxAttempts = 5, delayMs = 16000L)
        )

        // Advance 16s: Attempt 5 executes, fails
        advanceTimeBy(16000L)
        advanceUntilIdle()

        // After 5 failed attempts, ReconnectStatus becomes Failed and ConnectionState is Disconnected
        assertThat(manager.reconnectStatus.value).isInstanceOf(ReconnectStatus.Failed::class.java)
        assertThat(manager.connectionState.value).isEqualTo(BleConnectionState.Disconnected)
    }
}
