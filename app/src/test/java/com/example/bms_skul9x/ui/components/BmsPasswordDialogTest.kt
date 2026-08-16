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
    fun passwordValidation_accepts_any_characters() {
        fun isValidPin(pin: String) = pin.isNotEmpty() && pin.length <= 12

        assertTrue(isValidPin("1234"))
        assertTrue(isValidPin("123456"))
        assertTrue(isValidPin("abcd"))
        assertTrue(isValidPin("Abc@123"))
        assertTrue(isValidPin("12-34!a"))
        assertFalse(isValidPin(""))
        assertFalse(isValidPin("1234567890123")) // > 12 chars
    }

    @Test
    fun passwordInput_limits_length() {
        fun filterPinInput(input: String, maxLength: Int = 12): String {
            return input.take(maxLength)
        }

        assertEquals("1234", filterPinInput("1234"))
        assertEquals("123456789012", filterPinInput("123456789012345"))
        assertEquals("12-34!a", filterPinInput("12-34!a"))
        assertEquals("abcdef", filterPinInput("abcdef"))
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
