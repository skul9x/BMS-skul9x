# Phase 01: Secure Password Storage & Domain Layer

**Status:** ✅ Completed  
**Dependencies:** None

---

## 1. Objective
Establish a secure, persistent local storage repository and domain use cases for caching and retrieving BMS Bluetooth connection passwords (default: `1234`) and admin/settings authorization passwords (default: `123456`) with dedicated, isolated storage keys per device MAC address.

---

## 2. Requirements

### Functional Requirements
- **Key Storage Isolation:**
  - Connection PIN (4 digits): Stored under key `pwd_conn_${macAddress}` (e.g. `pwd_conn_C8:47:8C:EA:D3:F7`).
  - Admin/Settings PIN (6 digits): Stored under key `pwd_admin_${macAddress}`.
- Provide options to "Remember Password" locally per device MAC address.
- Allow clearing connection PIN, admin PIN, or both when the user chooses "Forget Password" or upon authentication failure.
- Provide domain use cases with clean, testable interfaces.

### Non-Functional Requirements
- Thread-safe access via Kotlin Coroutines and `Dispatchers.IO`.
- Android `EncryptedSharedPreferences` (or fallback `SharedPreferences`) for secure credential persistence.
- Clean separation between storage implementation and domain contracts without Android framework dependencies in domain layer.

---

## 3. Implementation Steps

1. **Create Repository Interface & Password Model:**
   - Define `domain/model/BmsPasswordType.kt`:
     ```kotlin
     enum class BmsPasswordType {
         CONNECTION, // 4-digit Bluetooth pairing PIN (default 1234)
         ADMIN       // 6-digit Settings authorization PIN (default 123456)
     }
     ```
   - Define `domain/repository/BmsPasswordRepository.kt`:
     ```kotlin
     interface BmsPasswordRepository {
         suspend fun getSavedPassword(macAddress: String, type: BmsPasswordType = BmsPasswordType.CONNECTION): String?
         suspend fun savePassword(macAddress: String, password: String, type: BmsPasswordType = BmsPasswordType.CONNECTION, remember: Boolean = true)
         suspend fun clearPassword(macAddress: String, type: BmsPasswordType)
         suspend fun clearAllPasswords(macAddress: String)
         suspend fun isPasswordSaved(macAddress: String, type: BmsPasswordType = BmsPasswordType.CONNECTION): Boolean
     }
     ```

2. **Implement Storage Layer:**
   - Create `BmsPasswordRepositoryImpl` in `data/storage/BmsPasswordRepositoryImpl.kt` using `EncryptedSharedPreferences`:
     - Keys: `pwd_conn_${macAddress}` for `CONNECTION`, `pwd_admin_${macAddress}` for `ADMIN`.

3. **Create Domain Use Cases:**
   - `GetSavedPasswordUseCase(repository)`
   - `SavePasswordUseCase(repository)`
   - `ClearSavedPasswordUseCase(repository)`
   - `ValidatePasswordUseCase()` (supports 4-digit connection PIN and 6-digit admin PIN validation).

---

## 4. Files to Create/Modify

### New Files:
- `app/src/main/java/com/example/bms_skul9x/domain/model/BmsPasswordType.kt`
- `app/src/main/java/com/example/bms_skul9x/domain/repository/BmsPasswordRepository.kt`
- `app/src/main/java/com/example/bms_skul9x/data/storage/BmsPasswordRepositoryImpl.kt`
- `app/src/main/java/com/example/bms_skul9x/domain/usecase/GetSavedPasswordUseCase.kt`
- `app/src/main/java/com/example/bms_skul9x/domain/usecase/SavePasswordUseCase.kt`
- `app/src/main/java/com/example/bms_skul9x/domain/usecase/ClearSavedPasswordUseCase.kt`
- `app/src/main/java/com/example/bms_skul9x/domain/usecase/ValidatePasswordUseCase.kt`

### Test Files to Create:
- `app/src/test/java/com/example/bms_skul9x/data/storage/BmsPasswordRepositoryTest.kt`
- `app/src/test/java/com/example/bms_skul9x/domain/usecase/PasswordUseCasesTest.kt`

---

## 5. Detailed File-Based Test Verification

### Test 1: `BmsPasswordRepositoryTest.kt`
```kotlin
package com.example.bms_skul9x.data.storage

import android.content.Context
import android.content.SharedPreferences
import com.example.bms_skul9x.domain.model.BmsPasswordType
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class BmsPasswordRepositoryTest {
    private val sharedPreferences: SharedPreferences = mockk(relaxed = true)
    private val editor: SharedPreferences.Editor = mockk(relaxed = true)
    private val context: Context = mockk(relaxed = true)
    private lateinit var repository: BmsPasswordRepositoryImpl

    @Before
    fun setup() {
        every { sharedPreferences.edit() } returns editor
        every { editor.putString(any(), any()) } returns editor
        every { editor.remove(any()) } returns editor
        every { editor.apply() } just Runs
        every { context.getSharedPreferences(any(), any()) } returns sharedPreferences
        repository = BmsPasswordRepositoryImpl(context, sharedPreferences)
    }

    @Test
    fun getSavedPassword_uses_distinct_keys_for_conn_and_admin() = runTest {
        val mac = "C8:47:8C:EA:D3:F7"
        every { sharedPreferences.getString("pwd_conn_$mac", null) } returns "1234"
        every { sharedPreferences.getString("pwd_admin_$mac", null) } returns "123456"

        val connPin = repository.getSavedPassword(mac, BmsPasswordType.CONNECTION)
        val adminPin = repository.getSavedPassword(mac, BmsPasswordType.ADMIN)

        assertEquals("1234", connPin)
        assertEquals("123456", adminPin)
    }

    @Test
    fun savePassword_persists_with_correct_key_when_remember_is_true() = runTest {
        val mac = "C8:47:8C:EA:D3:F7"
        repository.savePassword(mac, "5678", BmsPasswordType.CONNECTION, remember = true)
        repository.savePassword(mac, "999999", BmsPasswordType.ADMIN, remember = true)

        verify { editor.putString("pwd_conn_$mac", "5678") }
        verify { editor.putString("pwd_admin_$mac", "999999") }
        verify(exactly = 2) { editor.apply() }
    }

    @Test
    fun clearPassword_removes_specific_entry() = runTest {
        val mac = "C8:47:8C:EA:D3:F7"
        repository.clearPassword(mac, BmsPasswordType.CONNECTION)

        verify { editor.remove("pwd_conn_$mac") }
        verify { editor.apply() }
    }

    @Test
    fun clearAllPasswords_removes_both_entries() = runTest {
        val mac = "C8:47:8C:EA:D3:F7"
        repository.clearAllPasswords(mac)

        verify { editor.remove("pwd_conn_$mac") }
        verify { editor.remove("pwd_admin_$mac") }
        verify(exactly = 2) { editor.apply() }
    }
}
```

### Test 2: `PasswordUseCasesTest.kt`
```kotlin
package com.example.bms_skul9x.domain.usecase

import com.example.bms_skul9x.domain.model.BmsPasswordType
import com.example.bms_skul9x.domain.repository.BmsPasswordRepository
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class PasswordUseCasesTest {
    private val repository: BmsPasswordRepository = mockk(relaxed = true)

    @Test
    fun validatePassword_checks_length_based_on_type() {
        val validator = ValidatePasswordUseCase()
        // Connection PIN: 4 digits
        assertTrue(validator("1234", BmsPasswordType.CONNECTION).isValid)
        assertFalse(validator("123456", BmsPasswordType.CONNECTION).isValid)
        assertFalse(validator("12", BmsPasswordType.CONNECTION).isValid)

        // Admin PIN: 6 digits
        assertTrue(validator("123456", BmsPasswordType.ADMIN).isValid)
        assertFalse(validator("1234", BmsPasswordType.ADMIN).isValid)
    }

    @Test
    fun getSavedPassword_delegates_to_repository() = runTest {
        val useCase = GetSavedPasswordUseCase(repository)
        coEvery { repository.getSavedPassword("AA:BB:CC:DD:EE:FF", BmsPasswordType.CONNECTION) } returns "1234"

        val result = useCase("AA:BB:CC:DD:EE:FF", BmsPasswordType.CONNECTION)
        assertEquals("1234", result)
        coVerify(exactly = 1) { repository.getSavedPassword("AA:BB:CC:DD:EE:FF", BmsPasswordType.CONNECTION) }
    }
}
```

---
**Next Phase:** [`phase-02-protocol-auth-command.md`](./phase-02-protocol-auth-command.md)
