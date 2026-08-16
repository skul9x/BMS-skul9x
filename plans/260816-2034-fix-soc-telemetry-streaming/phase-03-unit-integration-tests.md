# Phase 03: Telemetry Stream Integration Tests

**Status**: 🟢 Completed
**Dependencies**: Phase 01, Phase 02

## Objective
Author a comprehensive mock-based integration test verifying the complete connection lifecycle: BLE GATT connection, single dual-query startup (`0x96` & `0x97`), metadata ingestion (`0x03`), autonomous continuous telemetry frame reception (`0x02`), and watchdog recovery.

## Requirements
### Functional
- [x] Simulate device connection and transition to `BleConnectionState.Ready`.
- [x] Verify `0x96` and `0x97` commands are emitted once in sequence.
- [x] Simulate BMS returning Frame `0x03` (Device info) -> verify `deviceInfoFlow` emits "VINFAST VF5".
- [x] Simulate BMS autonomously streaming Frame `0x02` -> verify `telemetryFlow` emits SOC 98% and cell voltages.
- [x] Advance coroutine virtual time by 12 seconds with no frames -> verify watchdog triggers single recovery query.

### Non-Functional
- [x] Fast execution (< 1s) using `StandardTestDispatcher` and `runTest`.

## Implementation Steps
1. Create `BleTelemetryStreamIntegrationTest.kt` in `app/src/test/java/com/example/bms_skul9x/data/ble/`.
2. Mock `BleConnectionManager` and simulate raw packet arrival stream.

## Files Created/Modified
- `app/src/test/java/com/example/bms_skul9x/data/ble/BleTelemetryStreamIntegrationTest.kt` - [NEW] Single dedicated integration test suite.

## Single Dedicated Test Verification Command
Run only this single test file (< 1 second execution):
```bash
./gradlew testDebugUnitTest --tests com.example.bms_skul9x.data.ble.BleTelemetryStreamIntegrationTest
```
- [x] All test cases pass with 0 failures.
