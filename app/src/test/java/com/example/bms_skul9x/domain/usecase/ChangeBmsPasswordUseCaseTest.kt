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
