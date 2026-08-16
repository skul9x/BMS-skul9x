package com.example.bms_skul9x.domain.usecase

import com.example.bms_skul9x.domain.model.BmsPasswordType
import com.example.bms_skul9x.domain.repository.BmsPasswordRepository

class GetSavedPasswordUseCase(
    private val repository: BmsPasswordRepository
) {
    suspend operator fun invoke(
        macAddress: String,
        type: BmsPasswordType = BmsPasswordType.CONNECTION
    ): String? {
        return repository.getSavedPassword(macAddress, type)
    }
}
