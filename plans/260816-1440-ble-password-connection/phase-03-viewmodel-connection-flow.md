# Phase 03: ViewModel Connection Lifecycle & Navigation Fix

**Status:** ✅ Completed  
**Dependencies:** [`phase-02-protocol-auth-command.md`](./phase-02-protocol-auth-command.md)

---

## 1. Objective
Refactor `BmsViewModel`, `BmsUiState`, and `BmsNavHost` to integrate password state management with isolated key retrieval, handle password dialog intents, and resolve the premature navigation bug so that the app only transitions to the Dashboard screen when the BLE connection is verified and `Ready`.

---

## 2. Requirements

### Functional Requirements
- **Fix Premature Navigation Bug:**
  - Update `BmsNavHost` and `BmsUiState.isReady` so navigation to the Dashboard occurs *only* when `connectionState is BleConnectionState.Ready`.
  - Prevent premature navigation when the state is merely `Connected` (initial L2CAP link) or `DiscoveringServices`.
- **Password Request Flow:**
  - When the user selects a device from the scan list:
    - Check if a connection PIN is saved for this device MAC (`BmsPasswordType.CONNECTION`).
    - If saved $\rightarrow$ initiate connection automatically with saved connection PIN.
    - If not saved $\rightarrow$ set `showPasswordDialog = true` with target `BleDeviceItem`.
- **Handle User Intents:**
  - `BmsUiIntent.SubmitPassword(device, password, remember)`: Save connection PIN if requested and initiate connection.
  - `BmsUiIntent.DismissPasswordDialog`: Reset dialog state and cancel connection prompt.
  - `BmsUiIntent.ForgetDevicePassword(macAddress)`: Clear saved passwords for device.
- **Adaptive Re-prompt on Auth Failure:**
  - If `connectionState` transitions to `BleConnectionState.AuthFailed`:
    - Automatically surface the password dialog with `passwordError = "Incorrect PIN"`, allowing immediate retry.

### Non-Functional Requirements
- Unidirectional Data Flow (UDF) compliance.
- All state changes emitted via immutable `BmsUiState`.

---

## 3. Implementation Steps

1. **Update `BleConnectionState` Model:**
   ```kotlin
   sealed class BleConnectionState {
       data object Disconnected : BleConnectionState()
       data object Connecting : BleConnectionState()
       data object Connected : BleConnectionState()
       data object DiscoveringServices : BleConnectionState()
       data object ConfiguringNotifications : BleConnectionState()
       data object Authenticating : BleConnectionState()
       data object Ready : BleConnectionState()
       data class AuthFailed(val reason: String) : BleConnectionState()
       data class Error(val message: String, val cause: Throwable? = null) : BleConnectionState()
   }
   ```

2. **Update `BmsUiState`:**
   - Add fields:
     - `showPasswordDialog: Boolean = false`
     - `pendingAuthDevice: BleDeviceItem? = null`
     - `savedPasswordForPendingDevice: String? = null`
     - `passwordError: String? = null`

3. **Update `BmsUiIntent`:**
   - Add:
     - `data class RequestConnect(val device: BleDeviceItem) : BmsUiIntent`
     - `data class SubmitPassword(val device: BleDeviceItem, val password: String, val remember: Boolean) : BmsUiIntent`
     - `data object DismissPasswordDialog : BmsUiIntent`
     - `data class ForgetPassword(val macAddress: String) : BmsUiIntent`

4. **Update `BmsNavHost.kt` Navigation Trigger:**
   ```kotlin
   // Navigate only when fully authenticated / adaptive handshake is Ready
   LaunchedEffect(uiState.isReady) {
       if (uiState.isReady) {
           val currentRoute = navController.currentBackStackEntry?.destination?.route
           if (currentRoute != BmsScreen.Dashboard.route) {
               navController.navigate(BmsScreen.Dashboard.route) { launchSingleTop = true }
           }
       }
   }
   ```

---

## 4. Files to Create/Modify

### Files to Modify:
- `app/src/main/java/com/example/bms_skul9x/data/ble/model/BleConnectionState.kt`
- `app/src/main/java/com/example/bms_skul9x/ui/viewmodel/BmsUiState.kt`
- `app/src/main/java/com/example/bms_skul9x/ui/viewmodel/BmsUiIntent.kt`
- `app/src/main/java/com/example/bms_skul9x/ui/viewmodel/BmsViewModel.kt`
- `app/src/main/java/com/example/bms_skul9x/ui/navigation/BmsNavHost.kt`

### Test Files to Create:
- `app/src/test/java/com/example/bms_skul9x/ui/viewmodel/BmsViewModelPasswordFlowTest.kt`
- `app/src/test/java/com/example/bms_skul9x/ui/navigation/BmsNavHostStateTest.kt`

---

## 5. Detailed File-Based Test Verification

### Test 1: `BmsViewModelPasswordFlowTest.kt`
```kotlin
package com.example.bms_skul9x.ui.viewmodel

import com.example.bms_skul9x.data.ble.model.BleConnectionState
import com.example.bms_skul9x.data.ble.model.BleDeviceItem
import com.example.bms_skul9x.domain.model.BmsPasswordType
import com.example.bms_skul9x.domain.repository.BmsPasswordRepository
import com.example.bms_skul9x.domain.repository.BmsRepository
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BmsViewModelPasswordFlowTest {
    private val testDispatcher = StandardTestDispatcher()
    private val bmsRepository: BmsRepository = mockk(relaxed = true)
    private val passwordRepository: BmsPasswordRepository = mockk(relaxed = true)
    private lateinit var viewModel: BmsViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = BmsViewModel(repository = bmsRepository, passwordRepository = passwordRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun selectDevice_shows_password_dialog_when_no_saved_password() = runTest {
        val device = BleDeviceItem(address = "C8:47:8C:EA:D3:F7", name = "JK-B2A16S", rssi = -60)
        coEvery { passwordRepository.getSavedPassword(device.address, BmsPasswordType.CONNECTION) } returns null

        viewModel.onIntent(BmsUiIntent.RequestConnect(device))
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.showPasswordDialog)
        assertEquals(device, state.pendingAuthDevice)
    }

    @Test
    fun selectDevice_auto_connects_when_saved_password_exists() = runTest {
        val device = BleDeviceItem(address = "C8:47:8C:EA:D3:F7", name = "JK-B2A16S", rssi = -60)
        coEvery { passwordRepository.getSavedPassword(device.address, BmsPasswordType.CONNECTION) } returns "1234"

        viewModel.onIntent(BmsUiIntent.RequestConnect(device))
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.showPasswordDialog)
        coVerify { bmsRepository.connect(device.address, "1234") }
    }

    @Test
    fun submitPassword_saves_and_initiates_connection() = runTest {
        val device = BleDeviceItem(address = "C8:47:8C:EA:D3:F7", name = "JK-B2A16S", rssi = -60)

        viewModel.onIntent(BmsUiIntent.SubmitPassword(device, "1234", remember = true))
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.showPasswordDialog)
        coVerify { passwordRepository.savePassword(device.address, "1234", BmsPasswordType.CONNECTION, true) }
        coVerify { bmsRepository.connect(device.address, "1234") }
    }
}
```

### Test 2: `BmsNavHostStateTest.kt`
```kotlin
package com.example.bms_skul9x.ui.navigation

import com.example.bms_skul9x.data.ble.model.BleConnectionState
import com.example.bms_skul9x.ui.viewmodel.BmsUiState
import org.junit.Assert.*
import org.junit.Test

class BmsNavHostStateTest {

    @Test
    fun isReady_is_true_only_when_state_is_Ready() {
        val connectedState = BmsUiState(connectionState = BleConnectionState.Connected)
        assertFalse("Should not be ready on initial Connected link", connectedState.isReady)

        val discoveringState = BmsUiState(connectionState = BleConnectionState.DiscoveringServices)
        assertFalse("Should not be ready during service discovery", discoveringState.isReady)

        val authenticatingState = BmsUiState(connectionState = BleConnectionState.Authenticating)
        assertFalse("Should not be ready during handshake authentication", authenticatingState.isReady)

        val readyState = BmsUiState(connectionState = BleConnectionState.Ready)
        assertTrue("Must be ready when BLE handshake and auth are complete", readyState.isReady)
    }
}
```

---
**Next Phase:** [`phase-04-ui-password-dialog-scan-screen.md`](./phase-04-ui-password-dialog-scan-screen.md)
