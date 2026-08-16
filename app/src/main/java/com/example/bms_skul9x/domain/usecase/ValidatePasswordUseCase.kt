package com.example.bms_skul9x.domain.usecase

import com.example.bms_skul9x.domain.model.BmsPasswordType

data class PasswordValidationResult(
    val isValid: Boolean,
    val errorMessage: String? = null
)

class ValidatePasswordUseCase {
    operator fun invoke(
        password: String,
        type: BmsPasswordType = BmsPasswordType.CONNECTION
    ): PasswordValidationResult {
        if (password.isBlank()) {
            return PasswordValidationResult(
                isValid = false,
                errorMessage = "Password cannot be empty"
            )
        }

        val requiredLength = when (type) {
            BmsPasswordType.CONNECTION -> 4
            BmsPasswordType.ADMIN -> 6
        }

        if (password.length != requiredLength) {
            return PasswordValidationResult(
                isValid = false,
                errorMessage = "Password must be $requiredLength characters"
            )
        }

        return PasswordValidationResult(isValid = true)
    }
}
