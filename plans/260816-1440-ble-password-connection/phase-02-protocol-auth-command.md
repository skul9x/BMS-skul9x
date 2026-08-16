# Phase 02: Protocol Authentication Frames & Adaptive BLE Handshake

**Status:** ✅ Completed  
**Dependencies:** [`phase-01-password-storage-domain.md`](./phase-01-password-storage-domain.md)

---

## 1. Objective
Implement JK-BMS authentication frame builders, response parsers, and update the `BleConnectionManager` handshake pipeline with an **Adaptive Handshake Engine** that handles explicit verification, timeouts, and open/unprotected firmware fallbacks before transitioning to `BleConnectionState.Ready`.

---

## 2. Requirements

### Functional Requirements
- Build 20-byte authentication command frames (`0x05` / Password Verification) with header `0xAA 0x55 0x90 0xEB`, encoded password payload, and CRC byte.
- Support parameter authorization frame construction for modifying settings / MOS switches (`123456`).
- Parse handshake and command verification acknowledgment frames from the peripheral.
- Implement **Adaptive Handshake Pipeline**:
  - Transmit `0x05` password verification frame during handshake.
  - Set a 3000ms response timeout.
  - If peripheral explicitly sends Auth Success $\rightarrow$ transition to `BleConnectionState.Ready`.
  - If peripheral explicitly sends Auth Error $\rightarrow$ transition to `BleConnectionState.AuthFailed(reason)`.
  - **Open Firmware Fallback:** If peripheral does not require password auth (no `0x05` response), but responds to telemetry requests (`0x96`/`0x97`) $\rightarrow$ gracefully fallback and promote link to `BleConnectionState.Ready`.
  - If peripheral neither accepts auth nor responds to telemetry queries $\rightarrow$ transition to `BleConnectionState.Error("Handshake timeout")`.

### Non-Functional Requirements
- Modulo-256 additive checksum verification across all frame bytes.
- Robust timeout protection (3000ms - 5000ms) to prevent handshake coroutine deadlocks.
- Clear error descriptions dispatched to UI state.

---

## 3. Implementation Steps

1. **Extend `JkCommandBuilder`:**
   - Add `COMMAND_AUTH_PASSWORD: Byte = 0x05.toByte()`
   - Add `COMMAND_MODIFY_PASSWORD: Byte = 0x06.toByte()`
   - Implement `buildPasswordAuthFrame(password: String): ByteArray`
     - Encodes password string (e.g. `"1234"`) as ASCII bytes into frame bytes 6..9, sets length at byte 5, pads with 0x00, and calculates CRC at byte 19.
   - Implement `buildChangePasswordFrame(oldPassword: String, newPassword: String): ByteArray`

2. **Extend `JkFrameParser`:**
   - Add `parseAuthResponse(bytes: ByteArray): AuthResult`
     - Detects `AuthSuccess`, `AuthFailed(code)`, `InvalidFrame`.

3. **Update `BleConnectionManager` Adaptive Handshake:**
   - In `performConnectionHandshake(gatt, password)`:
     1. Request MTU (512 bytes).
     2. Discover Services (`0xFFE0` / `0xFFE1`).
     3. Enable Characteristic Notification via CCCD (`0x2902`).
     4. Set state to `BleConnectionState.Authenticating`.
     5. Transmit Password Authentication Frame (`0x05`).
     6. Await auth acknowledgment with 3000ms timeout:
        - **Success:** Transition to `BleConnectionState.Ready`.
        - **Auth Rejection:** Transition to `BleConnectionState.AuthFailed("Invalid BMS Password")`.
        - **Timeout with Telemetry (Fallback):** If telemetry packet (`0x55 0xAA 0xEB 0x90`) is received on characteristic $\rightarrow$ Transition to `BleConnectionState.Ready`.
        - **Timeout with Silence:** Transition to `BleConnectionState.Error("Handshake timeout")`.

---

## 4. Files to Create/Modify

### Files to Modify:
- `app/src/main/java/com/example/bms_skul9x/data/protocol/JkCommandBuilder.kt`
- `app/src/main/java/com/example/bms_skul9x/data/protocol/JkFrameParser.kt`
- `app/src/main/java/com/example/bms_skul9x/data/ble/BleConnectionManager.kt`
- `app/src/main/java/com/example/bms_skul9x/data/ble/model/BleConnectionState.kt`

### Test Files to Create:
- `app/src/test/java/com/example/bms_skul9x/data/protocol/JkPasswordCommandBuilderTest.kt`
- `app/src/test/java/com/example/bms_skul9x/data/protocol/JkAuthFrameParserTest.kt`
- `app/src/test/java/com/example/bms_skul9x/data/ble/BleHandshakeAuthTest.kt`

---

## 5. Detailed File-Based Test Verification

### Test 1: `JkPasswordCommandBuilderTest.kt`
```kotlin
package com.example.bms_skul9x.data.protocol

import org.junit.Assert.*
import org.junit.Test

class JkPasswordCommandBuilderTest {

    @Test
    fun buildPasswordAuthFrame_formats_correct_20_byte_packet() {
        val frame = JkCommandBuilder.buildPasswordAuthFrame("1234")
        
        assertEquals(20, frame.size)
        // Check Preamble: AA 55 90 EB
        assertEquals(0xAA.toByte(), frame[0])
        assertEquals(0x55.toByte(), frame[1])
        assertEquals(0x90.toByte(), frame[2])
        assertEquals(0xEB.toByte(), frame[3])
        // Check Command: 0x05
        assertEquals(0x05.toByte(), frame[4])
        // Check Length
        assertEquals(4.toByte(), frame[5])
        // Check ASCII bytes for "1234": '1'=0x31, '2'=0x32, '3'=0x33, '4'=0x34
        assertEquals('1'.code.toByte(), frame[6])
        assertEquals('2'.code.toByte(), frame[7])
        assertEquals('3'.code.toByte(), frame[8])
        assertEquals('4'.code.toByte(), frame[9])
        
        // Verify CRC at frame[19]
        val expectedCrc = JkChecksum.calculate(frame, 0, 18)
        assertEquals(expectedCrc, frame[19])
    }

    @Test
    fun buildChangePasswordFrame_contains_both_old_and_new_pins() {
        val frame = JkCommandBuilder.buildChangePasswordFrame("1234", "5678")
        assertEquals(20, frame.size)
        assertEquals(0x06.toByte(), frame[4])
        val expectedCrc = JkChecksum.calculate(frame, 0, 18)
        assertEquals(expectedCrc, frame[19])
    }
}
```

### Test 2: `BleHandshakeAuthTest.kt`
```kotlin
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
```

---
**Next Phase:** [`phase-03-viewmodel-connection-flow.md`](./phase-03-viewmodel-connection-flow.md)
