# Phase 05: Dashboard Password Settings & Modify Password Dialog

**Status:** ✅ Completed  
**Dependencies:** [`phase-04-ui-password-dialog-scan-screen.md`](./phase-04-ui-password-dialog-scan-screen.md)

---

## 1. Objective
Add management capabilities in the `BmsDashboardScreen` allowing users to view device authentication status, forget saved passwords (with separate options for connection PIN and admin PIN), modify device passwords on hardware via protocol frame `0x06`, and prompt for authorization when toggling protected controls.

---

## 2. Requirements

### Functional Requirements
- **Dashboard Password Management Sheet / Dialog:**
  - Add a "Security & Password Settings" tile / action button in the Dashboard TopAppBar or Status section.
  - Option to "Forget Saved Passwords" (Connection PIN / Admin PIN / All).
  - Option to "Change BMS Bluetooth PIN" (4 digits) or "Change Admin PIN" (6 digits) via `0x06` frame.
- **Change Password Command Execution:**
  - Build and send `0x06` frame to change password on the BMS hardware.
  - On success: update saved password in local repository under the corresponding isolated key (`pwd_conn_$mac` or `pwd_admin_$mac`) and display success snackbar.
  - On failure: display error banner with the reason returned by the BMS.
- **Protected Switch Auth Verification:**
  - If a user toggles Charge MOS, Discharge MOS, or Balancer and the BMS rejects with an auth error, display an immediate re-authentication prompt.

### Non-Functional Requirements
- Input validation to ensure old and new passwords are not identical and comply with 4/6-digit restrictions.
- Non-blocking asynchronous command execution via `GattQueue`.

---

## 3. Implementation Steps

1. **Create `ChangePasswordDialog.kt` Component:**
   - Location: `app/src/main/java/com/example/bms_skul9x/ui/components/ChangePasswordDialog.kt`
   - Fields: Password Type selector (Connection / Admin), Old Password, New Password, Confirm New Password.
   - Validation: New PIN must match confirmation, cannot equal old PIN.

2. **Add Domain Use Case:**
   - `ChangeBmsPasswordUseCase(repository, passwordRepository)`
     - Transmits `buildChangePasswordFrame(oldPwd, newPwd)` to BLE.
     - On success, saves `newPwd` to `BmsPasswordRepository` with corresponding `BmsPasswordType`.

3. **Update `BmsDashboardScreen.kt`:**
   - Add "Key / Security" icon button in `TopAppBar`.
   - Add security status tile showing "🔒 Password Verified" with quick options.

---

## 4. Files to Create/Modify

### New Files:
- `app/src/main/java/com/example/bms_skul9x/ui/components/ChangePasswordDialog.kt`
- `app/src/main/java/com/example/bms_skul9x/domain/usecase/ChangeBmsPasswordUseCase.kt`

### Files to Modify:
- `app/src/main/java/com/example/bms_skul9x/ui/screen/dashboard/BmsDashboardScreen.kt`
- `app/src/main/java/com/example/bms_skul9x/ui/viewmodel/BmsViewModel.kt`

### Test Files to Create:
- `app/src/test/java/com/example/bms_skul9x/domain/usecase/ChangeBmsPasswordUseCaseTest.kt`

---

## 5. Detailed File-Based Test Verification

> **Note:** Run fast targeted test only with `--tests` flag to save time (do not run the entire project test suite).

### Test Command:
```bash
./gradlew testDebugUnitTest --tests "com.example.bms_skul9x.domain.usecase.ChangeBmsPasswordUseCaseTest"
```

### Test 1: `ChangeBmsPasswordUseCaseTest.kt`
```kotlin
package com.example.bms_skul9x.domain.usecase

import com.example.bms_skul9x.domain.model.BmsPasswordType
import com.example.bms_skul9x.domain.repository.BmsPasswordRepository
import com.example.bms_skul9x.domain.repository.BmsRepository
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class ChangeBmsPasswordUseCaseTest {
    private val bmsRepository: BmsRepository = mockk(relaxed = true)
    private val passwordRepository: BmsPasswordRepository = mockk(relaxed = true)
    private val useCase = ChangeBmsPasswordUseCase(bmsRepository, passwordRepository)

    @Test
    fun changePassword_updates_storage_on_hardware_success() = runTest {
        val mac = "C8:47:8C:EA:D3:F7"
        coEvery { bmsRepository.sendChangePasswordCommand("1234", "5678") } returns Result.success(Unit)

        val result = useCase(mac, "1234", "5678", BmsPasswordType.CONNECTION)

        assertTrue(result.isSuccess)
        coVerify { passwordRepository.savePassword(mac, "5678", BmsPasswordType.CONNECTION, true) }
    }

    @Test
    fun changePassword_does_not_update_storage_on_hardware_failure() = runTest {
        val mac = "C8:47:8C:EA:D3:F7"
        coEvery { bmsRepository.sendChangePasswordCommand("1234", "5678") } returns Result.failure(Exception("BMS Rejected"))

        val result = useCase(mac, "1234", "5678", BmsPasswordType.CONNECTION)

        assertTrue(result.isFailure)
        coVerify(exactly = 0) { passwordRepository.savePassword(any(), any(), any(), any()) }
    }
}
```

---
**Next Phase:** [`phase-06-end-to-end-integration-and-verification.md`](./phase-06-end-to-end-integration-and-verification.md)
