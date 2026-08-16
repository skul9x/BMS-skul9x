package com.example.bms_skul9x.data.ble

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.util.concurrent.TimeoutException

@OptIn(ExperimentalCoroutinesApi::class)
class GattQueueTest {

    @Test
    fun `execute returns success when completed synchronously or via completeCurrent`() = runTest {
        val queue = GattQueue(defaultTimeoutMs = 1000L)

        val job = async {
            queue.execute<String>("TestOp") {
                true
            }
        }

        testScheduler.advanceTimeBy(50)
        assertThat(queue.isLocked).isTrue()
        assertThat(queue.currentOperationName).isEqualTo("TestOp")

        queue.completeCurrent("SUCCESS_DATA")
        val result = job.await()

        assertThat(result.isSuccess).isTrue()
        assertThat(result.getOrNull()).isEqualTo("SUCCESS_DATA")
        assertThat(queue.isLocked).isFalse()
    }

    @Test
    fun `execute returns failure when action initiation returns false`() = runTest {
        val queue = GattQueue(defaultTimeoutMs = 1000L)

        val result = queue.execute<Unit>("FailingInitiation") {
            false
        }

        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isInstanceOf(IllegalStateException::class.java)
        assertThat(queue.isLocked).isFalse()
    }

    @Test
    fun `execute returns failure when failCurrent is called`() = runTest {
        val queue = GattQueue(defaultTimeoutMs = 1000L)

        val job = async {
            queue.execute<Int>("FailingOp") { true }
        }

        testScheduler.advanceTimeBy(50)
        queue.failCurrent(IllegalArgumentException("GATT read error 133"))
        val result = job.await()

        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isInstanceOf(IllegalArgumentException::class.java)
        assertThat(result.exceptionOrNull()?.message).contains("133")
        assertThat(queue.isLocked).isFalse()
    }

    @Test
    fun `GATT operations execute in strict FIFO order`() = runTest {
        val queue = GattQueue(defaultTimeoutMs = 5000L)
        val executionOrder = mutableListOf<String>()

        val job1 = async {
            queue.execute<String>("Op1") {
                executionOrder.add("Start_Op1")
                true
            }
        }

        val job2 = async {
            queue.execute<String>("Op2") {
                executionOrder.add("Start_Op2")
                true
            }
        }

        val job3 = async {
            queue.execute<String>("Op3") {
                executionOrder.add("Start_Op3")
                true
            }
        }

        testScheduler.advanceTimeBy(50)
        assertThat(executionOrder).containsExactly("Start_Op1")
        queue.completeCurrent("Done_1")
        job1.await()

        testScheduler.advanceTimeBy(50)
        assertThat(executionOrder).containsExactly("Start_Op1", "Start_Op2")
        queue.completeCurrent("Done_2")
        job2.await()

        testScheduler.advanceTimeBy(50)
        assertThat(executionOrder).containsExactly("Start_Op1", "Start_Op2", "Start_Op3")
        queue.completeCurrent("Done_3")
        job3.await()

        assertThat(queue.isLocked).isFalse()
    }

    @Test
    fun `operation times out when callback is dropped and lets next operation proceed`() = runTest {
        val queue = GattQueue(defaultTimeoutMs = 500L)
        val completedOps = mutableListOf<String>()

        val job1 = async {
            val res1 = queue.execute<String>("StalledOp", timeoutMs = 500L) { true }
            if (res1.isFailure && res1.exceptionOrNull() is TimeoutException) {
                completedOps.add("Op1_TimedOut")
            }
        }

        val job2 = async {
            val res2 = queue.execute<String>("NextOp", timeoutMs = 500L) { true }
            if (res2.isSuccess) {
                completedOps.add("Op2_Success")
            }
        }

        // Advance time past first operation's timeout (500ms)
        testScheduler.advanceTimeBy(600L)

        // Op1 should have timed out, and Op2 should now be active
        assertThat(queue.currentOperationName).isEqualTo("NextOp")
        queue.completeCurrent("Op2_Result")

        testScheduler.advanceUntilIdle()
        job1.await()
        job2.await()

        assertThat(completedOps).containsExactly("Op1_TimedOut", "Op2_Success").inOrder()
        assertThat(queue.isLocked).isFalse()
    }

    @Test
    fun `clear cancels currently active operation`() = runTest {
        val queue = GattQueue(defaultTimeoutMs = 5000L)

        val job = async {
            queue.execute<String>("CancelOp") { true }
        }

        testScheduler.advanceTimeBy(50)
        assertThat(queue.isLocked).isTrue()

        queue.clear(CancellationException("Disconnected by user"))
        val result = job.await()

        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isInstanceOf(CancellationException::class.java)
        assertThat(queue.isLocked).isFalse()
    }
}
