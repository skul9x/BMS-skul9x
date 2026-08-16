package com.example.bms_skul9x.domain.repository

import com.example.bms_skul9x.domain.model.BmsPasswordType

interface BmsPasswordRepository {
    suspend fun getSavedPassword(macAddress: String, type: BmsPasswordType = BmsPasswordType.CONNECTION): String?
    suspend fun savePassword(macAddress: String, password: String, type: BmsPasswordType = BmsPasswordType.CONNECTION, remember: Boolean = true)
    suspend fun clearPassword(macAddress: String, type: BmsPasswordType)
    suspend fun clearAllPasswords(macAddress: String)
    suspend fun isPasswordSaved(macAddress: String, type: BmsPasswordType = BmsPasswordType.CONNECTION): Boolean
}
