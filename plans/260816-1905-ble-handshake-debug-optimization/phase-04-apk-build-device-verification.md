# Phase 04: APK Build, On-Device Installation & Live Verification

**Status**: ✅ Completed
**Dependencies**: Phase 01, Phase 02, Phase 03

## Objective
Assemble the debug APK containing full Logcat instrumentation and protocol fixes, install it onto the connected physical Android device (`3B658D010BU00000`), and stream filtered Logcat to monitor and verify live BLE connection to the JK-BMS hardware.

## Requirements
### Functional
- [x] Compile debug APK via `./gradlew assembleDebug`.
- [x] Install updated APK to connected device (`3B658D010BU00000`) via ADB:
  ```bash
  adb -s 3B658D010BU00000 install -r app/build/outputs/apk/debug/app-debug.apk
  ```
- [x] Launch application `com.example.bms_skul9x`.
- [x] Monitor real-time Logcat using single filter:
  ```bash
  adb -s 3B658D010BU00000 logcat -s BleConnectionManager:D GattQueue:D
  ```
- [x] Validate GATT handshake progression:
  1. Connected -> MTU negotiation (fallback safely if unsupported)
  2. Discover Services -> 0xFFE0 / 0xFFE1 located
  3. CCCD Notification Enabled (0x2902) + 150ms settling guard
  4. Auth Password Frame (`0x05`) transmitted with `WRITE_TYPE_NO_RESPONSE`
  5. Incoming Telemetry / ACK Hex dump captured in Logcat
  6. Transition to `BleConnectionState.Ready` / Dashboard Screen without timeouts.

## Implementation Steps
1. [x] Run `./gradlew assembleDebug` to produce `app-debug.apk`.
2. [x] Install with `adb -s 3B658D010BU00000 install -r app/build/outputs/apk/debug/app-debug.apk`.
3. [x] Launch main activity `com.example.bms_skul9x/.MainActivity`.
4. [x] Capture live Logcat logs during user device connection.

## Single Verification Command
Run ADB logcat filter:
```bash
adb -s 3B658D010BU00000 logcat -s BleConnectionManager:D GattQueue:D
```
- [x] App launches without crashes.
- [x] Clear Logcat output displays all BLE connection phases with hex dumps.
- [x] Handshake succeeds and device transitions to Realtime Dashboard.
