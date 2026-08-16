# Phase 02: Handshake & Telemetry Protocol Optimization

**Status**: ✅ Completed
**Dependencies**: Phase 01

## Objective
Eliminate false-positive `Handshake timeout` and GATT write deadlocks by:
1. Aligning characteristic write types to `WRITE_TYPE_NO_RESPONSE` (verified in official JK-BMS APK `BleService.java:132`).
2. Adding a post-CCCD settling guard delay (150ms).
3. Recognizing early telemetry packet preambles even when fragmented (< 300 bytes).
4. Issuing wake-up telemetry query frames (`0x96`) on 1500ms silence.
5. Extending the overall handshake window to 6000ms.

## Requirements
### Functional
- [x] In `writeCharacteristicCompat()`, set `writeType = BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE` if characteristic properties support `PROPERTY_WRITE_NO_RESPONSE` (or default to `WRITE_TYPE_NO_RESPONSE` for JK characteristic 0xFFE1).
- [x] Extend `HANDSHAKE_TIMEOUT_MS` from `3000L` to `6000L` (6000ms).
- [x] Insert a `150ms` coroutine delay (`delay(150L)`) after CCCD notification descriptor write completes before sending the password auth frame.
- [x] In `performConnectionHandshake()`, immediately transition to `BleConnectionState.Ready` if ANY incoming packet starts with telemetry preamble `0x55 0xAA 0xEB 0x90`, regardless of packet length.
- [x] If 1500ms elapses during handshake without any response, send an explicit Cell Info Query frame (`0x96` via `JkCommandBuilder.buildCellInfoRequest()`) to trigger telemetry streaming on passive firmware.
- [x] Refine `JkFrameParser.parseAuthResponse()` to correctly identify:
  - `0x05` ACK / Success response `[0xAA, 0x55, 0x90, 0xEB, 0x05, ...]`
  - `0x05` NACK / Bad Password response
  - Partial telemetry preamble indicators (`0x55 0xAA 0xEB 0x90`) without requiring a full 300-byte buffer.

### Non-Functional
- [x] Preserve backward compatibility with existing JK02_24S, JK02_32S, and JK04 frame parsing.
- [x] Zero blocking operations on the Android Main thread.

## Implementation Steps
1. [x] Update `writeCharacteristicCompat()` in `BleConnectionManager.kt`:
   ```kotlin
   val writeType = if ((characteristic.properties and BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE) != 0) {
       BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE
   } else {
       BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
   }
   ```
2. [x] Update `HANDSHAKE_TIMEOUT_MS = 6000L` and add `TELEMETRY_WAKEUP_DELAY_MS = 1500L` in `BleConnectionManager.kt`.
3. [x] Modify `performConnectionHandshake()`:
   - Add `delay(150L)` after CCCD descriptor write.
   - Launch a delayed background job to emit `buildCellInfoRequest()` at t = 1500ms if connection is still in `Authenticating` state and has not received telemetry.
   - Refactor `incomingDataFlow` collection in handshake to instantly mark `receivedTelemetry = true` and succeed upon matching `0x55 0xAA 0xEB 0x90`.
4. [x] Update `JkFrameParser.parseAuthResponse()` to handle partial frame inputs (4+ bytes) cleanly.

## Files to Create/Modify
- `app/src/main/java/com/example/bms_skul9x/data/protocol/JkFrameParser.kt` - [MODIFY] Refine partial frame auth parsing.
- `app/src/main/java/com/example/bms_skul9x/data/ble/BleConnectionManager.kt` - [MODIFY] Update writeType, handshake sequence, delays, and telemetry detection.
- `app/src/test/java/com/example/bms_skul9x/data/protocol/JkFrameParserAuthTest.kt` - [NEW] Single targeted unit test for auth response parsing.

## Single Test Verification Command
Run only this specific unit test (< 1 second execution):
```bash
./gradlew testDebugUnitTest --tests com.example.bms_skul9x.data.protocol.JkFrameParserAuthTest
```
- [x] Test cases:
  - 20-byte chunk starting with `0x55 0xAA 0xEB 0x90` -> returns `AuthResult.AuthSuccess`.
  - Explicit 0x05 success response `[0xAA, 0x55, 0x90, 0xEB, 0x05, 0x01, 0x00, ...]`.
  - Explicit 0x05 failed response `[0xAA, 0x55, 0x90, 0xEB, 0x05, 0x01, 0x02, ...]`.
  - Short garbage bytes (< 4 bytes) -> `AuthResult.InvalidFrame`.
