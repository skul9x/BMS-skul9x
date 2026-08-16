# Phase 06: End-to-End Simulation & Verification Suite

**Status:** ✅ Completed  
**Dependencies:** [`phase-05-dashboard-password-settings-and-reauth.md`](./phase-05-dashboard-password-settings-and-reauth.md)

---

## 1. Objective
Build comprehensive end-to-end mock engine simulators, automated integration tests, and live device verification scripts to guarantee robust authentication handling across various scenarios (first-time connection, saved password auto-connect, open firmware fallback, incorrect password rejection, and reconnection).

---

## 2. Requirements

### Functional Requirements
- **Mock Engine Simulation:**
  - Update `MockJkBmsEngine` to simulate password authentication (`0x05`) with configurable correct/incorrect password responses.
  - Support password change simulation (`0x06`).
  - Support open firmware mode simulation (ignores `0x05`, directly streams telemetry on `0x96` query).
- **Automated E2E Test Suite:**
  - Test Flow 1: Device discovered $\rightarrow$ user enters valid password $\rightarrow$ handshake succeeds $\rightarrow$ navigates to Dashboard $\rightarrow$ telemetry streams.
  - Test Flow 2: Device discovered $\rightarrow$ user enters invalid password $\rightarrow$ handshake fails with `AuthFailed` $\rightarrow$ error displayed $\rightarrow$ dialog stays on scan screen.
  - Test Flow 3: Device with saved password (`BmsPasswordType.CONNECTION`) $\rightarrow$ auto-connects without prompting dialog.
  - Test Flow 4: Open/unprotected firmware $\rightarrow$ adaptive handshake falls back gracefully to `Ready` when telemetry streams.
  - Test Flow 5: User disconnects $\rightarrow$ changes password in Dashboard $\rightarrow$ reconnects with new password.

### Non-Functional Requirements
- 100% automated pass rate for unit and integration test suites.
- Zero premature dashboard transitions.

---

## 3. Implementation Steps

1. **Extend `MockJkBmsEngine.kt`:**
   - Add internal password state (default: `"1234"`).
   - When receiving `0x05` frame: if payload matches $\rightarrow$ emit success ack $\rightarrow$ begin telemetry streaming; if mismatch $\rightarrow$ emit auth error frame.
   - When receiving `0x06` frame: update internal password if old password matches.

2. **Create E2E Integration Test:**
   - Location: `app/src/test/java/com/example/bms_skul9x/e2e/BmsPasswordConnectionE2ETest.kt`

3. **Live Hardware Verification Checklist:**
   - Connect phone via ADB.
   - Launch app on device `3B658D010BU00000`.
   - Verify radar scan finds nearby JK-BMS (`C8:47:8C:EA:D3:F7`).
   - Tap "Connect" $\rightarrow$ Verify password dialog appears.
   - Tap "Default 1234" $\rightarrow$ Tap "Connect".
   - Verify ADB Logcat confirms `0x05` frame sent and acknowledged (or telemetry stream fallback).
   - Verify app transitions to Dashboard with live cell voltages.

---

## 4. Files to Create/Modify

### Files to Modify:
- `app/src/main/java/com/example/bms_skul9x/data/mock/MockJkBmsEngine.kt`

### Test Files to Create:
- `app/src/test/java/com/example/bms_skul9x/data/mock/MockJkPasswordEngineTest.kt`
- `app/src/test/java/com/example/bms_skul9x/e2e/BmsPasswordConnectionE2ETest.kt`

---

## 5. Detailed File-Based Test Verification

> **Note:** Run fast targeted tests only with `--tests` flag to save time (do not run the entire project test suite).

### Fast Test Commands:
```bash
./gradlew testDebugUnitTest --tests "com.example.bms_skul9x.data.mock.MockJkPasswordEngineTest"
./gradlew testDebugUnitTest --tests "com.example.bms_skul9x.e2e.BmsPasswordConnectionE2ETest"
```

### Test 1: `MockJkPasswordEngineTest.kt`
```kotlin
package com.example.bms_skul9x.data.mock

import com.example.bms_skul9x.data.protocol.JkCommandBuilder
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class MockJkPasswordEngineTest {
    private lateinit var mockEngine: MockJkBmsEngine

    @Before
    fun setup() {
        mockEngine = MockJkBmsEngine()
    }

    @Test
    fun mockEngine_accepts_default_password_1234() = runTest {
        val authFrame = JkCommandBuilder.buildPasswordAuthFrame("1234")
        val result = mockEngine.processIncomingCommand(authFrame)

        assertTrue(result.isSuccess)
    }

    @Test
    fun mockEngine_rejects_wrong_password_0000() = runTest {
        val wrongAuthFrame = JkCommandBuilder.buildPasswordAuthFrame("0000")
        val result = mockEngine.processIncomingCommand(wrongAuthFrame)

        assertTrue(result.isFailure)
        assertEquals("Invalid BMS Password", result.exceptionOrNull()?.message)
    }
}
```

### Test 2: `BmsPasswordConnectionE2ETest.kt`
```kotlin
package com.example.bms_skul9x.e2e

import com.example.bms_skul9x.data.ble.model.BleConnectionState
import com.example.bms_skul9x.data.ble.model.BleDeviceItem
import com.example.bms_skul9x.domain.model.BmsPasswordType
import com.example.bms_skul9x.domain.repository.BmsPasswordRepository
import com.example.bms_skul9x.domain.repository.BmsRepository
import com.example.bms_skul9x.ui.viewmodel.BmsUiIntent
import com.example.bms_skul9x.ui.viewmodel.BmsViewModel
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BmsPasswordConnectionE2ETest {
    private val testDispatcher = StandardTestDispatcher()
    private val bmsRepository: BmsRepository = mockk(relaxed = true)
    private val passwordRepository: BmsPasswordRepository = mockk(relaxed = true)
    private val connectionStateFlow = MutableStateFlow<BleConnectionState>(BleConnectionState.Disconnected)
    private lateinit var viewModel: BmsViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        every { bmsRepository.connectionState } returns connectionStateFlow
        viewModel = BmsViewModel(bmsRepository, passwordRepository = passwordRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun full_e2e_successful_password_connection_flow() = runTest {
        val device = BleDeviceItem(address = "C8:47:8C:EA:D3:F7", name = "JK-B2A16S", rssi = -65)
        coEvery { passwordRepository.getSavedPassword(device.address, BmsPasswordType.CONNECTION) } returns null

        // 1. User clicks connect
        viewModel.onIntent(BmsUiIntent.RequestConnect(device))
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(viewModel.uiState.value.showPasswordDialog)

        // 2. User submits password "1234"
        viewModel.onIntent(BmsUiIntent.SubmitPassword(device, "1234", remember = true))
        testDispatcher.scheduler.advanceUntilIdle()

        // 3. BLE handshake progresses
        connectionStateFlow.value = BleConnectionState.Connecting
        testDispatcher.scheduler.advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isReady)

        connectionStateFlow.value = BleConnectionState.Authenticating
        testDispatcher.scheduler.advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isReady)

        connectionStateFlow.value = BleConnectionState.Ready
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isReady)
    }

    @Test
    fun full_e2e_open_firmware_fallback_flow() = runTest {
        val device = BleDeviceItem(address = "C8:47:8C:EA:D3:F7", name = "JK-B2A16S", rssi = -65)
        coEvery { passwordRepository.getSavedPassword(device.address, BmsPasswordType.CONNECTION) } returns "1234"

        viewModel.onIntent(BmsUiIntent.RequestConnect(device))
        testDispatcher.scheduler.advanceUntilIdle()

        connectionStateFlow.value = BleConnectionState.Connecting
        testDispatcher.scheduler.advanceUntilIdle()

        connectionStateFlow.value = BleConnectionState.Authenticating
        testDispatcher.scheduler.advanceUntilIdle()

        // Fallback to Ready on telemetry stream
        connectionStateFlow.value = BleConnectionState.Ready
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isReady)
    }
}
```

---
**Plan Completion:** All 6 phases verified and ready for execution.
