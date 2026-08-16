# Phase 01: Comprehensive BLE Logging Instrumentation

**Status**: 🟢 Completed / Validated
**Dependencies**: None

## Objective
Implement structured, high-resolution `android.util.Log` calls across `BleConnectionManager.kt` and `GattQueue.kt` to expose real-time GATT operations, raw incoming hex bytes, descriptor writes, and connection lifecycle events for ADB debugging.

## Requirements
### Functional
- [x] Add `TAG = "BleConnectionManager"` and `TAG = "GattQueue"` log identifiers.
- [x] Log GATT state transitions: `CONNECTING`, `CONNECTED`, `DISCONNECTING`, `DISCONNECTED`, `ERROR` with status codes.
- [x] Log MTU request start, negotiated MTU byte size, and fallback timeouts.
- [x] Log Service Discovery completion and discovered JK service/characteristics (0xFFE0 / 0xFFE1).
- [x] Log CCCD (0x2902) descriptor write requests and results.
- [x] Log outgoing command frames with hex-encoded byte representations.
- [x] Log all incoming byte arrays on characteristic 0xFFE1 formatted as hex strings and packet lengths.
- [x] Log authentication outcome evaluation (Success, AuthFailed, TelemetryFallback, Timeout).

### Non-Functional
- [x] Zero runtime overhead when logging is disabled or truncated.
- [x] Safe hex dump utility preventing IndexOutOfBounds exceptions on small/large frames.

## Implementation Steps
1. [x] Create lightweight `HexUtils.toHexString(ByteArray)` utility and extension function in `com.example.bms_skul9x.util`.
2. [x] Integrate `Log.d`, `Log.w`, and `Log.e` in `BleConnectionManager.kt` during:
   - `connectInternal()`
   - `handleConnectionStateChange()`
   - `handleMtuChanged()`
   - `handleServicesDiscovered()`
   - `handleDescriptorWrite()`
   - `handleCharacteristicWrite()`
   - `handleIncomingBytes()`
   - `performConnectionHandshake()`
3. [x] Integrate `Log.d` and `Log.w` in `GattQueue.kt` for queuing, executing, completion, and timeouts.

## Files Created/Modified
- `app/src/main/java/com/example/bms_skul9x/util/HexUtils.kt` - [NEW] Byte array hex formatting utility.
- `app/src/main/java/com/example/bms_skul9x/data/ble/BleConnectionManager.kt` - [MODIFY] Integrated Logcat calls.
- `app/src/main/java/com/example/bms_skul9x/data/ble/GattQueue.kt` - [MODIFY] Integrated queue state Logcat calls.
- `app/src/test/java/com/example/bms_skul9x/util/HexUtilsTest.kt` - [NEW] Pure JUnit test suite for hex formatting.

## Single Test Verification Command
Run only this specific unit test (< 1 second execution):
```bash
./gradlew testDebugUnitTest --tests com.example.bms_skul9x.util.HexUtilsTest
```
- [x] Verified passing (Hex string formatting for empty array, single byte, telemetry preamble `[0x55, 0xAA, 0xEB, 0x90]`, and full 20-byte frames).
