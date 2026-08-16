package com.example.bms_skul9x.domain.usecase

import com.example.bms_skul9x.domain.model.BmsPasswordType
import com.example.bms_skul9x.domain.repository.BmsPasswordRepository

class ClearSavedPasswordUseCase(
    private val repository: BmsPasswordRepository
) {
    suspend operator fun invoke(
        macAddress: String,
        type: BmsPasswordType? = null
    ) {
        if (type != null) {
            repository.clearPassword(macAddress, type)
        } else {
            repository.clearAllPasswords(macAddress)
        }
    }
}
