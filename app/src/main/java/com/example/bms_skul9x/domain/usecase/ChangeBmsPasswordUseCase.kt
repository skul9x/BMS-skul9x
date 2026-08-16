package com.example.bms_skul9x.domain.usecase

import com.example.bms_skul9x.domain.model.BmsPasswordType
import com.example.bms_skul9x.domain.repository.BmsPasswordRepository
import com.example.bms_skul9x.domain.repository.BmsRepository

/**
 * Use case responsible for changing the BMS device password on hardware via protocol frame 0x06
 * and persisting the updated credential locally upon successful confirmation.
 */
class ChangeBmsPasswordUseCase(
    private val bmsRepository: BmsRepository,
    private val passwordRepository: BmsPasswordRepository
) {
    suspend operator fun invoke(
        macAddress: String,
        oldPassword: String,
        newPassword: String,
        type: BmsPasswordType = BmsPasswordType.CONNECTION
    ): Result<Unit> {
        val sendResult = bmsRepository.sendChangePasswordCommand(oldPassword, newPassword)
        if (sendResult.isFailure) {
            return sendResult
        }
        passwordRepository.savePassword(macAddress, newPassword, type, remember = true)
        return Result.success(Unit)
    }
}
