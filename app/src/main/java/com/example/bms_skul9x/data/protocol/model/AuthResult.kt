package com.example.bms_skul9x.data.protocol.model

/**
 * Result of parsing a JK-BMS authentication / handshake response frame.
 */
sealed interface AuthResult {
    /** Authentication succeeded. */
    data object AuthSuccess : AuthResult

    /** Authentication failed with error code and description. */
    data class AuthFailed(
        val code: Int = 0,
        val reason: String = "Invalid BMS Password"
    ) : AuthResult

    /** Frame was invalid, corrupt, or not an authentication response frame. */
    data object InvalidFrame : AuthResult
}
