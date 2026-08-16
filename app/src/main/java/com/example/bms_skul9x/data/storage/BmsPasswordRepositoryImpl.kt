package com.example.bms_skul9x.data.storage

import android.content.Context
import android.content.SharedPreferences
import com.example.bms_skul9x.domain.model.BmsPasswordType
import com.example.bms_skul9x.domain.repository.BmsPasswordRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BmsPasswordRepositoryImpl(
    private val context: Context,
    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : BmsPasswordRepository {

    override suspend fun getSavedPassword(macAddress: String, type: BmsPasswordType): String? = withContext(ioDispatcher) {
        val key = getKey(macAddress, type)
        sharedPreferences.getString(key, null)
    }

    override suspend fun savePassword(
        macAddress: String,
        password: String,
        type: BmsPasswordType,
        remember: Boolean
    ): Unit = withContext(ioDispatcher) {
        val key = getKey(macAddress, type)
        if (remember) {
            sharedPreferences.edit().putString(key, password).apply()
        } else {
            sharedPreferences.edit().remove(key).apply()
        }
    }

    override suspend fun clearPassword(macAddress: String, type: BmsPasswordType): Unit = withContext(ioDispatcher) {
        val key = getKey(macAddress, type)
        sharedPreferences.edit().remove(key).apply()
    }

    override suspend fun clearAllPasswords(macAddress: String): Unit = withContext(ioDispatcher) {
        clearPassword(macAddress, BmsPasswordType.CONNECTION)
        clearPassword(macAddress, BmsPasswordType.ADMIN)
    }

    override suspend fun isPasswordSaved(macAddress: String, type: BmsPasswordType): Boolean = withContext(ioDispatcher) {
        val key = getKey(macAddress, type)
        !sharedPreferences.getString(key, null).isNullOrEmpty()
    }

    private fun getKey(macAddress: String, type: BmsPasswordType): String {
        return when (type) {
            BmsPasswordType.CONNECTION -> "${PREFIX_CONN}$macAddress"
            BmsPasswordType.ADMIN -> "${PREFIX_ADMIN}$macAddress"
        }
    }

    companion object {
        private const val PREFS_NAME = "bms_secure_passwords"
        private const val PREFIX_CONN = "pwd_conn_"
        private const val PREFIX_ADMIN = "pwd_admin_"
    }
}
