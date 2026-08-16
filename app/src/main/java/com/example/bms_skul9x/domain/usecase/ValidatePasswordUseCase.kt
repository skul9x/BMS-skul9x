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
        val requiredLength = when (type) {
            BmsPasswordType.CONNECTION -> 4
            BmsPasswordType.ADMIN -> 6
        }

        if (password.length != requiredLength) {
            return PasswordValidationResult(
                isValid = false,
                errorMessage = "Password must be $requiredLength digits"
            )
        }

        if (!password.all { it.isDigit() }) {
            return PasswordValidationResult(
                isValid = false,
                errorMessage = "Password must contain digits only"
            )
        }

        return PasswordValidationResult(isValid = true)
    }
}
