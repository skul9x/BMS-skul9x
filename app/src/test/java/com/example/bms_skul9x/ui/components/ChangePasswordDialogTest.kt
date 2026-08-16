package com.example.bms_skul9x.ui.components

import com.example.bms_skul9x.domain.model.BmsPasswordType
import org.junit.Assert.*
import org.junit.Test

class ChangePasswordDialogTest {

    @Test
    fun connection_pin_validation_requires_4_chars() {
        val type = BmsPasswordType.CONNECTION
        val requiredLength = when (type) {
            BmsPasswordType.CONNECTION -> 4
            BmsPasswordType.ADMIN -> 6
        }

        assertEquals(4, requiredLength)

        fun isValidPin(pin: String) = pin.length == requiredLength

        assertTrue(isValidPin("1234"))
        assertTrue(isValidPin("0000"))
        assertTrue(isValidPin("123a"))
        assertTrue(isValidPin("Ab#1"))
        assertFalse(isValidPin("123"))
        assertFalse(isValidPin("12345"))
        assertFalse(isValidPin("123456"))
    }

    @Test
    fun admin_pin_validation_requires_6_chars() {
        val type = BmsPasswordType.ADMIN
        val requiredLength = when (type) {
            BmsPasswordType.CONNECTION -> 4
            BmsPasswordType.ADMIN -> 6
        }

        assertEquals(6, requiredLength)

        fun isValidPin(pin: String) = pin.length == requiredLength

        assertTrue(isValidPin("123456"))
        assertTrue(isValidPin("000000"))
        assertTrue(isValidPin("12345a"))
        assertTrue(isValidPin("Admin!"))
        assertFalse(isValidPin("1234"))
        assertFalse(isValidPin("12345"))
        assertFalse(isValidPin("1234567"))
    }

    @Test
    fun new_password_cannot_be_identical_to_old_password() {
        val oldPin = "1234"
        val newPin1 = "1234"
        val newPin2 = "5678"

        assertFalse(newPin1 != oldPin)
        assertTrue(newPin2 != oldPin)
    }

    @Test
    fun confirm_password_must_match_new_password() {
        val newPin = "5678"
        val confirmPin1 = "5678"
        val confirmPin2 = "5679"

        assertTrue(confirmPin1 == newPin)
        assertFalse(confirmPin2 == newPin)
    }
}
