package com.example.bms_skul9x.data.ble

import android.bluetooth.BluetoothDevice
import android.bluetooth.le.ScanRecord
import android.bluetooth.le.ScanResult
import android.content.Context
import android.os.ParcelUuid
import com.example.bms_skul9x.util.BlePermissionHelper
import com.google.common.truth.Truth.assertThat
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import org.junit.After
import org.junit.Before
import org.junit.Test

class BleScannerTest {

    private val context = mockk<Context>(relaxed = true)

    @Before
    fun setUp() {
        mockkObject(BlePermissionHelper)
        every { BlePermissionHelper.hasBlePermissions(any()) } returns true
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `isJkBmsDevice returns true for JK named devices`() {
        val result = mockk<ScanResult>(relaxed = true)
        every { result.scanRecord } returns null

        assertThat(BleScanner.isJkBmsDevice("JK-B2A24S20P", result)).isTrue()
        assertThat(BleScanner.isJkBmsDevice("jk_smart_bms", result)).isTrue()
        assertThat(BleScanner.isJkBmsDevice("My_BMS_Unit", result)).isTrue()
        assertThat(BleScanner.isJkBmsDevice("OtherPeripheral", result)).isFalse()
        assertThat(BleScanner.isJkBmsDevice(null, result)).isFalse()
    }

    @Test
    fun `isJkBmsDevice returns true for 0xFFE0 service UUID match in scan record`() {
        val result = mockk<ScanResult>(relaxed = true)
        val scanRecord = mockk<ScanRecord>(relaxed = true)
        val parcelUuid = mockk<ParcelUuid>()
        every { parcelUuid.uuid } returns GattUuids.JK_SERVICE_UUID
        every { scanRecord.serviceUuids } returns listOf(parcelUuid)
        every { result.scanRecord } returns scanRecord

        assertThat(BleScanner.isJkBmsDevice(null, result)).isTrue()
        assertThat(BleScanner.isJkBmsDevice("GenericDevice", result)).isTrue()
    }

    @Test
    fun `handleScanResult adds and sorts discovered JK devices by RSSI descending`() {
        val scanner = BleScanner(context = context, bluetoothAdapter = null)

        val device1 = mockk<BluetoothDevice>(relaxed = true)
        every { device1.address } returns "11:22:33:44:55:66"
        every { device1.name } returns "JK-Device-1"

        val result1 = mockk<ScanResult>(relaxed = true)
        every { result1.device } returns device1
        every { result1.rssi } returns -85
        every { result1.scanRecord } returns null

        val device2 = mockk<BluetoothDevice>(relaxed = true)
        every { device2.address } returns "AA:BB:CC:DD:EE:FF"
        every { device2.name } returns "JK-Device-2"

        val result2 = mockk<ScanResult>(relaxed = true)
        every { result2.device } returns device2
        every { result2.rssi } returns -50
        every { result2.scanRecord } returns null

        scanner.handleScanResult(result1)
        scanner.handleScanResult(result2)

        val list = scanner.discoveredDevices.value
        assertThat(list).hasSize(2)
        // Should be sorted by RSSI descending: -50 dBm first, then -85 dBm
        assertThat(list[0].address).isEqualTo("AA:BB:CC:DD:EE:FF")
        assertThat(list[0].rssi).isEqualTo(-50)
        assertThat(list[1].address).isEqualTo("11:22:33:44:55:66")
        assertThat(list[1].rssi).isEqualTo(-85)

        scanner.clearDiscoveredDevices()
        assertThat(scanner.discoveredDevices.value).isEmpty()
    }
}
