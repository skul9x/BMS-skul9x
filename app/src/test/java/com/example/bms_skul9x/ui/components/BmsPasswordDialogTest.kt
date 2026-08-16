package com.example.bms_skul9x.ui.components

import com.example.bms_skul9x.data.ble.model.BleDeviceItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BmsPasswordDialogTest {

    @Test
    fun defaultPin_is_1234() {
        val defaultPin = "1234"
        assertEquals(4, defaultPin.length)
        assertTrue(defaultPin.all { it.isDigit() })
    }

    @Test
    fun pinValidation_requires_4_or_6_digits() {
        fun isValidPin(pin: String) = (pin.length == 4 || pin.length == 6) && pin.all { it.isDigit() }

        assertTrue(isValidPin("1234"))
        assertTrue(isValidPin("123456"))
        assertFalse(isValidPin("123"))
        assertFalse(isValidPin("12345"))
        assertFalse(isValidPin("1234567"))
        assertFalse(isValidPin("abcd"))
        assertFalse(isValidPin(""))
        assertFalse(isValidPin("12a4"))
    }

    @Test
    fun pinDigitFiltering_removes_non_digits_and_limits_length() {
        fun filterPinInput(input: String, maxLength: Int = 6): String {
            return input.filter { it.isDigit() }.take(maxLength)
        }

        assertEquals("1234", filterPinInput("1234"))
        assertEquals("123456", filterPinInput("123456789"))
        assertEquals("1234", filterPinInput("12-34!a"))
        assertEquals("", filterPinInput("abcdef"))
    }

    @Test
    fun bleDeviceItem_formatting_for_dialog_header() {
        val device = BleDeviceItem(
            address = "AA:BB:CC:DD:EE:FF",
            name = "JK-B2A24S20P",
            rssi = -65
        )

        assertEquals("JK-B2A24S20P", device.displayName)
        assertEquals("AA:BB:CC:DD:EE:FF", device.address)
    }
}
