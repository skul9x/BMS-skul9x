package com.example.bms_skul9x.data.mock

import com.example.bms_skul9x.data.protocol.JkCommandBuilder
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class MockJkPasswordEngineTest {
    private lateinit var mockEngine: MockJkBmsEngine

    @Before
    fun setup() {
        mockEngine = MockJkBmsEngine()
    }

    @Test
    fun mockEngine_accepts_default_password_1234() = runTest {
        val authFrame = JkCommandBuilder.buildPasswordAuthFrame("1234")
        val result = mockEngine.processIncomingCommand(authFrame)

        assertTrue(result.isSuccess)
    }

    @Test
    fun mockEngine_rejects_wrong_password_0000() = runTest {
        val wrongAuthFrame = JkCommandBuilder.buildPasswordAuthFrame("0000")
        val result = mockEngine.processIncomingCommand(wrongAuthFrame)

        assertTrue(result.isFailure)
        assertEquals("Invalid BMS Password", result.exceptionOrNull()?.message)
    }

    @Test
    fun mockEngine_supports_password_modification() = runTest {
        // Change password from 1234 to 5678
        val changeFrame = JkCommandBuilder.buildChangePasswordFrame("1234", "5678")
        val changeResult = mockEngine.processIncomingCommand(changeFrame)
        assertTrue(changeResult.isSuccess)
        assertEquals("5678", mockEngine.currentPassword)

        // Old password now fails
        val oldAuthFrame = JkCommandBuilder.buildPasswordAuthFrame("1234")
        val oldResult = mockEngine.processIncomingCommand(oldAuthFrame)
        assertTrue(oldResult.isFailure)

        // New password succeeds
        val newAuthFrame = JkCommandBuilder.buildPasswordAuthFrame("5678")
        val newResult = mockEngine.processIncomingCommand(newAuthFrame)
        assertTrue(newResult.isSuccess)
    }

    @Test
    fun mockEngine_open_firmware_bypasses_password_auth() = runTest {
        mockEngine.isOpenFirmware = true
        val wrongAuthFrame = JkCommandBuilder.buildPasswordAuthFrame("9999")
        val result = mockEngine.processIncomingCommand(wrongAuthFrame)

        assertTrue(result.isSuccess)
    }
}
