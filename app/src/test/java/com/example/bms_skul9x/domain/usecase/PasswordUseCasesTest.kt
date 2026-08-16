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
        // Connection PIN: 4 characters (digits, letters, symbols)
        assertTrue(validator("1234", BmsPasswordType.CONNECTION).isValid)
        assertTrue(validator("12ab", BmsPasswordType.CONNECTION).isValid)
        assertTrue(validator("a!#$", BmsPasswordType.CONNECTION).isValid)
        assertFalse(validator("123456", BmsPasswordType.CONNECTION).isValid)
        assertFalse(validator("12", BmsPasswordType.CONNECTION).isValid)
        assertFalse(validator("", BmsPasswordType.CONNECTION).isValid)

        // Admin PIN: 6 characters (digits, letters, symbols)
        assertTrue(validator("123456", BmsPasswordType.ADMIN).isValid)
        assertTrue(validator("12345a", BmsPasswordType.ADMIN).isValid)
        assertTrue(validator("Admin!", BmsPasswordType.ADMIN).isValid)
        assertFalse(validator("1234", BmsPasswordType.ADMIN).isValid)
        assertFalse(validator("1234567", BmsPasswordType.ADMIN).isValid)
        assertFalse(validator("", BmsPasswordType.ADMIN).isValid)
    }

    @Test
    fun getSavedPassword_delegates_to_repository() = runTest {
        val useCase = GetSavedPasswordUseCase(repository)
        coEvery { repository.getSavedPassword("AA:BB:CC:DD:EE:FF", BmsPasswordType.CONNECTION) } returns "1234"

        val result = useCase("AA:BB:CC:DD:EE:FF", BmsPasswordType.CONNECTION)
        assertEquals("1234", result)
        coVerify(exactly = 1) { repository.getSavedPassword("AA:BB:CC:DD:EE:FF", BmsPasswordType.CONNECTION) }
    }

    @Test
    fun savePassword_delegates_to_repository() = runTest {
        val useCase = SavePasswordUseCase(repository)

        useCase("AA:BB:CC:DD:EE:FF", "5678", BmsPasswordType.CONNECTION, remember = true)
        coVerify(exactly = 1) {
            repository.savePassword("AA:BB:CC:DD:EE:FF", "5678", BmsPasswordType.CONNECTION, true)
        }
    }

    @Test
    fun clearSavedPassword_with_type_delegates_to_clearPassword() = runTest {
        val useCase = ClearSavedPasswordUseCase(repository)

        useCase("AA:BB:CC:DD:EE:FF", BmsPasswordType.ADMIN)
        coVerify(exactly = 1) { repository.clearPassword("AA:BB:CC:DD:EE:FF", BmsPasswordType.ADMIN) }
        coVerify(exactly = 0) { repository.clearAllPasswords(any()) }
    }

    @Test
    fun clearSavedPassword_without_type_delegates_to_clearAllPasswords() = runTest {
        val useCase = ClearSavedPasswordUseCase(repository)

        useCase("AA:BB:CC:DD:EE:FF")
        coVerify(exactly = 1) { repository.clearAllPasswords("AA:BB:CC:DD:EE:FF") }
    }
}
