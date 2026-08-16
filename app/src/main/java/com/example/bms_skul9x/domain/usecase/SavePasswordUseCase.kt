package com.example.bms_skul9x.domain.usecase

import com.example.bms_skul9x.domain.model.BmsPasswordType
import com.example.bms_skul9x.domain.repository.BmsPasswordRepository

class SavePasswordUseCase(
    private val repository: BmsPasswordRepository
) {
    suspend operator fun invoke(
        macAddress: String,
        password: String,
        type: BmsPasswordType = BmsPasswordType.CONNECTION,
        remember: Boolean = true
    ) {
        repository.savePassword(macAddress, password, type, remember)
    }
}
