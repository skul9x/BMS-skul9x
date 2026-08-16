# Phase 03: Handshake Flow Integration Test Suite

**Status**: ✅ Completed
**Dependencies**: Phase 01, Phase 02

## Objective
Author a single dedicated, file-based integration test validating the updated handshake flow, fragmented packet processing, timeout recovery, auto-reconnection backoff, and error reporting.

## Requirements
### Functional
- [x] Test successful password auth handshake with immediate 0x05 ACK.
- [x] Test password auth failure with explicit 0x05 error code.
- [x] Test early telemetry fallback when device sends fragmented 20-byte chunks without 0x05 ACK (`0x55 0xAA 0xEB 0x90`).
- [x] Test wake-up `0x96` query transmission on 1500ms silence.
- [x] Test genuine handshake timeout after full 6000ms duration.
- [x] Test auto-reconnect backoff progression (1s, 2s, 4s, 8s, 16s) up to 5 attempts.

### Non-Functional
- [x] 100% deterministic tests using Kotlin Coroutines `StandardTestDispatcher` and `TestScope`.
- [x] Execution time under 1 second for the single test suite.

## Implementation Steps
1. [x] Create `app/src/test/java/com/example/bms_skul9x/data/ble/BleHandshakeOptimizationTest.kt`:
   - Mock GATT operations (`requestMtu`, `discoverServices`, `writeDescriptor`, `writeCharacteristic`).
   - Simulate fragmented incoming flows.
   - Advance virtual time using `advanceTimeBy()` / `advanceUntilIdle()`.

## Files to Create/Modify
- `app/src/test/java/com/example/bms_skul9x/data/ble/BleHandshakeOptimizationTest.kt` - [NEW] Dedicated single handshake flow test suite.

## Single Test Verification Command
Run only this specific unit test (< 1 second execution):
```bash
./gradlew testDebugUnitTest --tests com.example.bms_skul9x.data.ble.BleHandshakeOptimizationTest
```
- [x] Ensure all handshake test cases pass with 0 failures.
