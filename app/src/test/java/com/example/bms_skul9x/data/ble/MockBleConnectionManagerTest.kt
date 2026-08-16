package com.example.bms_skul9x.data.ble

import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothGattService
import android.bluetooth.BluetoothProfile
import android.content.Context
import com.example.bms_skul9x.data.ble.model.BleConnectionState
import com.example.bms_skul9x.data.ble.model.ReconnectStatus
import com.example.bms_skul9x.util.BlePermissionHelper
import com.google.common.truth.Truth.assertThat
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MockBleConnectionManagerTest {

    private val context = mockk<Context>(relaxed = true)
    private val device = mockk<BluetoothDevice>(relaxed = true)
    private val gatt = mockk<BluetoothGatt>(relaxed = true)
    private val service = mockk<BluetoothGattService>(relaxed = true)
    private val characteristic = mockk<BluetoothGattCharacteristic>(relaxed = true)
    private val descriptor = mockk<BluetoothGattDescriptor>(relaxed = true)

    private val testDispatcher = StandardTestDispatcher()
    private val testScope = TestScope(testDispatcher)
    private lateinit var gattQueue: GattQueue
    private lateinit var connectionManager: BleConnectionManager

    @Before
    fun setUp() {
        mockkObject(BlePermissionHelper)
        every { BlePermissionHelper.hasBlePermissions(any()) } returns true

        gattQueue = GattQueue(defaultTimeoutMs = 2000L)
        connectionManager = BleConnectionManager(
            context = context,
            bluetoothAdapter = null,
            dispatcher = testDispatcher,
            scope = testScope,
            gattQueue = gattQueue
        )

        every { device.address } returns "AA:BB:CC:DD:EE:FF"
        every { device.name } returns "JK-BMS-Device"
        every { device.connectGatt(any(), any(), any(), any()) } returns gatt
        every { device.connectGatt(any(), any(), any()) } returns gatt

        every { characteristic.uuid } returns GattUuids.JK_CHARACTERISTIC_UUID
        every { service.uuid } returns GattUuids.JK_SERVICE_UUID
        every { service.getCharacteristic(GattUuids.JK_CHARACTERISTIC_UUID) } returns characteristic
        every { characteristic.getDescriptor(GattUuids.CCCD_DESCRIPTOR_UUID) } returns descriptor
        every { descriptor.uuid } returns GattUuids.CCCD_DESCRIPTOR_UUID

        every { gatt.requestMtu(any()) } returns true
        every { gatt.discoverServices() } returns true
        every { gatt.getService(GattUuids.JK_SERVICE_UUID) } returns service
        every { gatt.setCharacteristicNotification(characteristic, true) } returns true
        @Suppress("DEPRECATION")
        every { gatt.writeDescriptor(any()) } returns true
        @Suppress("DEPRECATION")
        every { gatt.writeCharacteristic(any()) } returns true
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `initial state is Disconnected and ReconnectStatus is Idle`() {
        assertThat(connectionManager.connectionState.value).isEqualTo(BleConnectionState.Disconnected)
        assertThat(connectionManager.reconnectStatus.value).isEqualTo(ReconnectStatus.Idle)
    }

    @Test
    fun `full connection handshake progresses from Connected to Ready`() = testScope.runTest {
        // 1. Simulate onConnectionStateChange CONNECTED
        connectionManager.gattCallback.onConnectionStateChange(
            gatt,
            BluetoothGatt.GATT_SUCCESS,
            BluetoothProfile.STATE_CONNECTED
        )
        testScheduler.advanceTimeBy(50)
        assertThat(connectionManager.connectionState.value).isEqualTo(BleConnectionState.Connected)

        // 2. MTU response
        connectionManager.gattCallback.onMtuChanged(gatt, 512, BluetoothGatt.GATT_SUCCESS)
        testScheduler.advanceTimeBy(50)
        assertThat(connectionManager.connectionState.value).isEqualTo(BleConnectionState.DiscoveringServices)

        // 3. Services Discovered response
        connectionManager.gattCallback.onServicesDiscovered(gatt, BluetoothGatt.GATT_SUCCESS)
        testScheduler.advanceTimeBy(50)
        assertThat(connectionManager.connectionState.value).isEqualTo(BleConnectionState.ConfiguringNotifications)

        // 4. CCCD Descriptor write response
        @Suppress("DEPRECATION")
        every { descriptor.value } returns GattUuids.CCCD_ENABLE_NOTIFICATION
        connectionManager.gattCallback.onDescriptorWrite(gatt, descriptor, BluetoothGatt.GATT_SUCCESS)
        testScheduler.advanceTimeBy(50)
        assertThat(connectionManager.connectionState.value).isEqualTo(BleConnectionState.Authenticating)

        // 5. Characteristic write response for Auth Password Frame
        @Suppress("DEPRECATION")
        every { characteristic.value } returns byteArrayOf()
        connectionManager.gattCallback.onCharacteristicWrite(gatt, characteristic, BluetoothGatt.GATT_SUCCESS)
        testScheduler.advanceTimeBy(50)

        // 6. Auth Success Ack from device
        val authAck = byteArrayOf(0x55.toByte(), 0xAA.toByte(), 0xEB.toByte(), 0x90.toByte(), 0x05, 0x00)
        connectionManager.gattCallback.onCharacteristicChanged(gatt, characteristic, authAck)
        testScheduler.advanceUntilIdle()

        // 7. Final state must be Ready
        assertThat(connectionManager.connectionState.value).isEqualTo(BleConnectionState.Ready)
        assertThat(connectionManager.reconnectStatus.value).isEqualTo(ReconnectStatus.Idle)
    }

    @Test
    fun `incoming byte chunks on 0xFFE1 characteristic are emitted to incomingDataFlow`() = testScope.runTest {
        val receivedChunks = mutableListOf<ByteArray>()
        val collectJob = launch {
            connectionManager.incomingDataFlow.collect { receivedChunks.add(it) }
        }
        testScheduler.advanceTimeBy(10) // wait for subscriber to register

        val testPayload1 = byteArrayOf(0x55.toByte(), 0xAA.toByte(), 0xEB.toByte(), 0x90.toByte(), 0x01)
        val testPayload2 = byteArrayOf(0x02, 0x03, 0x04, 0x05)

        // Simulate incoming characteristic notifications
        connectionManager.gattCallback.onCharacteristicChanged(
            gatt,
            characteristic,
            testPayload1
        )
        testScheduler.advanceTimeBy(10)

        connectionManager.gattCallback.onCharacteristicChanged(
            gatt,
            characteristic,
            testPayload2
        )
        testScheduler.advanceTimeBy(10)

        assertThat(receivedChunks).hasSize(2)
        assertThat(receivedChunks[0]).isEqualTo(testPayload1)
        assertThat(receivedChunks[1]).isEqualTo(testPayload2)

        collectJob.cancel()
    }

    @Test
    fun `notifications from non-JK characteristic UUIDs are filtered out`() = testScope.runTest {
        val nonJkCharacteristic = mockk<BluetoothGattCharacteristic>(relaxed = true)
        every { nonJkCharacteristic.uuid } returns java.util.UUID.randomUUID()

        val receivedChunks = mutableListOf<ByteArray>()
        val collectJob = launch {
            connectionManager.incomingDataFlow.collect { receivedChunks.add(it) }
        }
        testScheduler.advanceTimeBy(10)

        connectionManager.gattCallback.onCharacteristicChanged(
            gatt,
            nonJkCharacteristic,
            byteArrayOf(0x01, 0x02, 0x03)
        )
        testScheduler.advanceTimeBy(50)

        assertThat(receivedChunks).isEmpty()
        collectJob.cancel()
    }

    @Test
    fun `sendCommand fails when not in Ready state`() = testScope.runTest {
        assertThat(connectionManager.connectionState.value).isEqualTo(BleConnectionState.Disconnected)

        val result = connectionManager.sendCommand(byteArrayOf(0x01, 0x02))

        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isInstanceOf(IllegalStateException::class.java)
        assertThat(result.exceptionOrNull()?.message).contains("Ready")
    }

    @Test
    fun `manual disconnect resets connection state and cancels auto-reconnect`() = testScope.runTest {
        connectionManager.connect(device, enableAutoReconnect = true)
        connectionManager.gattCallback.onConnectionStateChange(
            gatt,
            BluetoothGatt.GATT_SUCCESS,
            BluetoothProfile.STATE_CONNECTED
        )

        connectionManager.disconnect()
        testScheduler.advanceUntilIdle()

        assertThat(connectionManager.connectionState.value).isEqualTo(BleConnectionState.Disconnected)
        assertThat(connectionManager.reconnectStatus.value).isEqualTo(ReconnectStatus.Idle)
    }

    @Test
    fun `service discovery failure sets Error connection state`() = testScope.runTest {
        connectionManager.gattCallback.onConnectionStateChange(
            gatt,
            BluetoothGatt.GATT_SUCCESS,
            BluetoothProfile.STATE_CONNECTED
        )
        testScheduler.advanceTimeBy(50)
        connectionManager.gattCallback.onMtuChanged(gatt, 512, BluetoothGatt.GATT_SUCCESS)
        testScheduler.advanceTimeBy(50)

        // Services discovery returns error status 133
        connectionManager.gattCallback.onServicesDiscovered(gatt, 133)
        testScheduler.advanceUntilIdle()

        assertThat(connectionManager.connectionState.value).isInstanceOf(BleConnectionState.Error::class.java)
        val errorState = connectionManager.connectionState.value as BleConnectionState.Error
        assertThat(errorState.message).contains("Service discovery failed")
    }

    @Test
    fun `missing JK-BMS service 0xFFE0 sets Error connection state`() = testScope.runTest {
        every { gatt.getService(GattUuids.JK_SERVICE_UUID) } returns null

        connectionManager.gattCallback.onConnectionStateChange(
            gatt,
            BluetoothGatt.GATT_SUCCESS,
            BluetoothProfile.STATE_CONNECTED
        )
        testScheduler.advanceTimeBy(50)
        connectionManager.gattCallback.onMtuChanged(gatt, 512, BluetoothGatt.GATT_SUCCESS)
        testScheduler.advanceTimeBy(50)
        connectionManager.gattCallback.onServicesDiscovered(gatt, BluetoothGatt.GATT_SUCCESS)
        testScheduler.advanceUntilIdle()

        assertThat(connectionManager.connectionState.value).isInstanceOf(BleConnectionState.Error::class.java)
        val errorState = connectionManager.connectionState.value as BleConnectionState.Error
        assertThat(errorState.message).contains("0xFFE0")
    }
}
