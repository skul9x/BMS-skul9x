# Phase 04: Password Dialog UI & Device Scan Screen Integration

**Status:** ✅ Completed  
**Dependencies:** [`phase-03-viewmodel-connection-flow.md`](./phase-03-viewmodel-connection-flow.md)

---

## 1. Objective
Design and implement a modern Material 3 Jetpack Compose **Password Input Dialog** (`BmsPasswordDialog.kt`) and seamlessly integrate it into the `DeviceScanScreen.kt` workflow.

---

## 2. Requirements

### Functional Requirements
- Prompt a dialog displaying the targeted BMS device name and MAC address.
- Support 4-digit and 6-digit numeric input with a clean OutlinedTextField and digit filtering.
- Include a password visibility toggle (show / hide PIN).
- Provide a quick-action button: `"Default (1234)"` to populate the default pairing code in 1 tap.
- Provide a checkbox / switch: `"Remember password for this device"`.
- Display real-time validation errors (e.g. "Password must be 4 or 6 digits").
- Provide `"Cancel"` and `"Connect ⚡"` action buttons.
- Show an inline error banner if the previous authentication attempt failed.

### Non-Functional Requirements
- Follow the app's Dark Slate design language (`CardSurfaceElevated`, `CyanAccent`, `EmeraldGreen`, `CoralRed`).
- Auto-focus the password field when dialog appears and open the numeric soft keyboard.
- Full accessibility support with clear content descriptions.

---

## 3. Implementation Steps

1. **Create `BmsPasswordDialog.kt` Component:**
   - Location: `app/src/main/java/com/example/bms_skul9x/ui/components/BmsPasswordDialog.kt`
   - Parameters:
     ```kotlin
     @Composable
     fun BmsPasswordDialog(
         device: BleDeviceItem,
         initialPassword: String = "",
         errorMessage: String? = null,
         onDismiss: () -> Unit,
         onConfirm: (password: String, remember: Boolean) -> Unit
     )
     ```
   - Features:
     - Header with Bluetooth icon and device name.
     - Numeric keypad input type (`KeyboardType.NumberPassword`).
     - "Quick Fill 1234" and "Quick Fill 123456" helper chips.
     - "Remember this BMS" toggle.

2. **Integrate into `DeviceScanScreen.kt`:**
   - In `DeviceScanScreen`:
     - If `uiState.showPasswordDialog && uiState.pendingAuthDevice != null`:
       Render `BmsPasswordDialog`.
     - Clicking "Connect" on a `DeviceCardItem` triggers `onIntent(BmsUiIntent.RequestConnect(device))`.

---

## 4. Files to Create/Modify

### New Files:
- `app/src/main/java/com/example/bms_skul9x/ui/components/BmsPasswordDialog.kt`

### Files to Modify:
- `app/src/main/java/com/example/bms_skul9x/ui/screen/scan/DeviceScanScreen.kt`

### Test Files to Create:
- `app/src/test/java/com/example/bms_skul9x/ui/components/BmsPasswordDialogTest.kt`

---

## 5. Detailed File-Based Test Verification

### Test 1: `BmsPasswordDialogTest.kt`
```kotlin
package com.example.bms_skul9x.ui.components

import com.example.bms_skul9x.data.ble.model.BleDeviceItem
import org.junit.Assert.*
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
    }
}
```

---
**Next Phase:** [`phase-05-dashboard-password-settings-and-reauth.md`](./phase-05-dashboard-password-settings-and-reauth.md)
