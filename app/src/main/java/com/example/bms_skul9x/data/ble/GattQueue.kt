package com.example.bms_skul9x.data.ble

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeout
import java.util.concurrent.TimeoutException

/**
 * Thread-safe, Mutex-backed queue for serializing asynchronous Android GATT operations
 * (e.g., requestMtu, discoverServices, writeCharacteristic, writeDescriptor).
 *
 * Android's BLE stack cannot process concurrent GATT requests on a single connection.
 * This queue ensures strict FIFO ordering and prevents queue lock-ups by enforcing
 * per-operation timeouts.
 */
class GattQueue(
    private val defaultTimeoutMs: Long = DEFAULT_GATT_TIMEOUT_MS
) {
    private val mutex = Mutex()

    @Volatile
    private var activeDeferred: CompletableDeferred<Any?>? = null

    @Volatile
    private var activeOperationName: String? = null

    val isLocked: Boolean
        get() = mutex.isLocked

    val currentOperationName: String?
        get() = activeOperationName

    /**
     * Executes a GATT operation in a strictly serialized FIFO queue.
     * Suspends until the operation is completed via [completeCurrent] or [failCurrent],
     * or until [timeoutMs] expires.
     *
     * @param name Descriptive name of the operation for logging and errors.
     * @param timeoutMs Maximum duration in milliseconds to wait for the GATT callback.
     * @param action Lambda that initiates the underlying Android GATT call (must return true if successfully initiated).
     * @return [Result.success] with the result payload or [Result.failure] if failed or timed out.
     */
    suspend fun <T> execute(
        name: String = "GattOperation",
        timeoutMs: Long = defaultTimeoutMs,
        action: () -> Boolean
    ): Result<T> = mutex.withLock {
        val deferred = CompletableDeferred<Any?>()
        activeDeferred = deferred
        activeOperationName = name

        try {
            val initiated = action()
            if (!initiated) {
                return@withLock Result.failure(
                    IllegalStateException("GATT operation '$name' failed to initiate (action returned false)")
                )
            }

            val result = withTimeout(timeoutMs) {
                deferred.await()
            }
            @Suppress("UNCHECKED_CAST")
            Result.success(result as T)
        } catch (e: TimeoutCancellationException) {
            Result.failure(TimeoutException("GATT operation '$name' timed out after ${timeoutMs}ms"))
        } catch (e: Throwable) {
            Result.failure(e)
        } finally {
            activeDeferred = null
            activeOperationName = null
        }
    }

    /**
     * Completes the currently executing GATT operation with the provided [result].
     */
    fun completeCurrent(result: Any? = Unit): Boolean {
        return activeDeferred?.complete(result) ?: false
    }

    /**
     * Fails the currently executing GATT operation with the provided [error].
     */
    fun failCurrent(error: Throwable): Boolean {
        return activeDeferred?.completeExceptionally(error) ?: false
    }

    /**
     * Cancels any currently pending GATT operation and resets the queue state.
     */
    fun clear(cause: Throwable = CancellationException("GATT queue cleared")) {
        activeDeferred?.completeExceptionally(cause)
        activeDeferred = null
        activeOperationName = null
    }

    companion object {
        const val DEFAULT_GATT_TIMEOUT_MS = 10_000L
    }
}
