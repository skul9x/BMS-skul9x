package com.example.bms_skul9x.data.storage

import android.content.Context
import android.content.SharedPreferences
import com.example.bms_skul9x.domain.model.BmsPasswordType
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class BmsPasswordRepositoryTest {
    private val sharedPreferences: SharedPreferences = mockk(relaxed = true)
    private val editor: SharedPreferences.Editor = mockk(relaxed = true)
    private val context: Context = mockk(relaxed = true)
    private lateinit var repository: BmsPasswordRepositoryImpl

    @Before
    fun setup() {
        every { sharedPreferences.edit() } returns editor
        every { editor.putString(any(), any()) } returns editor
        every { editor.remove(any()) } returns editor
        every { editor.apply() } just Runs
        every { context.getSharedPreferences(any(), any()) } returns sharedPreferences
        repository = BmsPasswordRepositoryImpl(context, sharedPreferences)
    }

    @Test
    fun getSavedPassword_uses_distinct_keys_for_conn_and_admin() = runTest {
        val mac = "C8:47:8C:EA:D3:F7"
        every { sharedPreferences.getString("pwd_conn_$mac", null) } returns "1234"
        every { sharedPreferences.getString("pwd_admin_$mac", null) } returns "123456"

        val connPin = repository.getSavedPassword(mac, BmsPasswordType.CONNECTION)
        val adminPin = repository.getSavedPassword(mac, BmsPasswordType.ADMIN)

        assertEquals("1234", connPin)
        assertEquals("123456", adminPin)
    }

    @Test
    fun savePassword_persists_with_correct_key_when_remember_is_true() = runTest {
        val mac = "C8:47:8C:EA:D3:F7"
        repository.savePassword(mac, "5678", BmsPasswordType.CONNECTION, remember = true)
        repository.savePassword(mac, "999999", BmsPasswordType.ADMIN, remember = true)

        verify { editor.putString("pwd_conn_$mac", "5678") }
        verify { editor.putString("pwd_admin_$mac", "999999") }
        verify(exactly = 2) { editor.apply() }
    }

    @Test
    fun savePassword_removes_key_when_remember_is_false() = runTest {
        val mac = "C8:47:8C:EA:D3:F7"
        repository.savePassword(mac, "5678", BmsPasswordType.CONNECTION, remember = false)

        verify { editor.remove("pwd_conn_$mac") }
        verify { editor.apply() }
    }

    @Test
    fun isPasswordSaved_returns_true_when_present() = runTest {
        val mac = "C8:47:8C:EA:D3:F7"
        every { sharedPreferences.getString("pwd_conn_$mac", null) } returns "1234"
        every { sharedPreferences.getString("pwd_admin_$mac", null) } returns null

        assertTrue(repository.isPasswordSaved(mac, BmsPasswordType.CONNECTION))
        assertFalse(repository.isPasswordSaved(mac, BmsPasswordType.ADMIN))
    }

    @Test
    fun clearPassword_removes_specific_entry() = runTest {
        val mac = "C8:47:8C:EA:D3:F7"
        repository.clearPassword(mac, BmsPasswordType.CONNECTION)

        verify { editor.remove("pwd_conn_$mac") }
        verify { editor.apply() }
    }

    @Test
    fun clearAllPasswords_removes_both_entries() = runTest {
        val mac = "C8:47:8C:EA:D3:F7"
        repository.clearAllPasswords(mac)

        verify { editor.remove("pwd_conn_$mac") }
        verify { editor.remove("pwd_admin_$mac") }
        verify(exactly = 2) { editor.apply() }
    }
}
