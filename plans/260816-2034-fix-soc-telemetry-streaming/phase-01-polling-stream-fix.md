# Phase 01: Polling Refactor & Stream Unblocking

**Status**: 🟢 Completed
**Dependencies**: None

## Objective
Eliminate the continuous 1-second query loop in `BmsRepositoryImpl.kt` that spams `0x96` and `0x97` commands to characteristic `0xFFE1`, allowing the JK-BMS firmware to autonomously stream periodic `0x02` Live Telemetry frames.

## Requirements
### Functional
- [x] In `BmsRepositoryImpl.kt`, execute `sendQueryTelemetryCommand()` (queries `0x96` and `0x97`) **once** immediately upon transition to `BleConnectionState.Ready`.
- [x] Change the polling loop from checking `if (lastTelemetry == null) query()` every 1s to an idle watchdog timer (`STREAM_IDLE_TIMEOUT_MS = 10000L`).
- [x] If no BLE data arrives for 10s, issue a single `0x96` query to wake up the stream.
- [x] Update `lastDataReceivedTimestamp` whenever any chunk/frame arrives.

### Non-Functional
- [x] Zero blocking operations on Kotlin coroutine dispatchers.
- [x] Clean cancellation of polling jobs on disconnect or error.

## Implementation Steps
1. Update `BmsRepositoryImpl.kt`:
   - Add `lastFrameArrivalTimestamp: Long` tracker.
   - Refactor `startPollingInternal()`:
     ```kotlin
     pollingJob = scope.launch(dispatcher) {
         // Step 1: Initial query once to request settings and device info
         sendQueryTelemetryCommand()

         // Step 2: Idle watchdog loop
         while (isActive) {
             delay(WATCHDOG_CHECK_INTERVAL_MS) // 2000ms
             val now = System.currentTimeMillis()
             if (now - lastFrameArrivalTimestamp >= STREAM_IDLE_TIMEOUT_MS) {
                 sendQueryTelemetryCommand()
             }
         }
     }
     ```
2. Update timestamp in `processIncomingChunk()`.

## Files Created/Modified
- `app/src/main/java/com/example/bms_skul9x/data/repository/BmsRepositoryImpl.kt` - [MODIFY] Refactor polling logic.
- `app/src/test/java/com/example/bms_skul9x/data/repository/BmsRepositoryPollingTest.kt` - [NEW] Single dedicated test file for Phase 01.

## Single Dedicated Test Verification Command
Run only this single test file (< 1 second execution):
```bash
./gradlew testDebugUnitTest --tests com.example.bms_skul9x.data.repository.BmsRepositoryPollingTest
```
- [x] Verifies `sendQueryTelemetryCommand()` is called once on connect.
- [x] Verifies no duplicate queries sent while incoming telemetry stream is active.
- [x] Verifies watchdog sends keepalive probe only after 10s of complete stream silence.
