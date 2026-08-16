# Plan: BLE Handshake Debugging & Protocol Robustness Optimization

**Created**: 2026-08-16 19:05:00
**Last Updated**: 2026-08-16 19:43:00 (Single-test execution per phase)
**Status**: 🟡 Ready for Execution

## Overview
Resolve `Handshake timeout` and connection stability issues with JK-BMS devices by:
1. Adding comprehensive Android Logcat instrumentation for GATT queues, raw hex streams, and state transitions.
2. Aligning GATT write operations with the official JK-BMS specification (`WRITE_TYPE_NO_RESPONSE`).
3. Inserting a 150ms settling guard delay after CCCD descriptor write.
4. Supporting early preamble recognition (`0x55 0xAA 0xEB 0x90`) on fragmented incoming telemetry chunks (< 300 bytes).
5. Actively issuing a `0x96` Cell Info Request frame if the device is silent at t = 1500ms.
6. Extending the handshake timeout window to 6000ms.
7. Verifying each phase with a single dedicated, lightweight unit test file (< 1s execution) before physical device verification.

## Key Issues Identified & Solutions

| # | Issue Identified | Root Cause | Proposed Solution |
|---|------------------|------------|-------------------|
| 1 | **Zero Logcat Visibility** | `BleConnectionManager` lacked `android.util.Log` output. | Implemented `HexUtils` & detailed Logcat tags (`BleConnectionManager`, `GattQueue`). |
| 2 | **GATT Write Response Deadlock** | App used `WRITE_TYPE_DEFAULT` (with response). JK-BMS firmware only supports `WRITE_TYPE_NO_RESPONSE` (verified in official `BleService.java:132`). | Configure `writeType = WRITE_TYPE_NO_RESPONSE` for characteristic writes. |
| 3 | **CCCD Settling Race Condition** | Password frame sent immediately after CCCD write before UART module settled. | Add `150ms` coroutine delay after CCCD write (matching official `delay(50)` in `Bluetooth.java`). |
| 4 | **Fragmented Telemetry Chunk Rejection** | `parseAuthResponse()` expected >= 300 bytes and returned `InvalidFrame` for 20-byte chunks. | Treat any incoming chunk starting with `0x55 0xAA 0xEB 0x90` as active telemetry -> transition to `Ready`. |
| 5 | **Passive Firmware Silence** | Passive JK-BMS hardware does not stream telemetry until queried with `0x96`. | Issue active `buildCellInfoRequest()` (`0x96`) at t = 1500ms if no response received. |
| 6 | **Handshake Timeout Window** | 3000ms is too tight for MTU + Discovery + CCCD + Auth sequence. | Extend `HANDSHAKE_TIMEOUT_MS` to 6000ms. |

## Phase Breakdown & Single-Test Verification

| Phase | Title | Scope & Objectives | Single Dedicated Test Command |
|-------|-------|--------------------|-------------------------------|
| 01 | Comprehensive BLE Logging | Structured Logcat (`android.util.Log`) with `BleConnectionManager` and `GattQueue` tags for GATT queues, writes, notifications, and hex dumps | `./gradlew testDebugUnitTest --tests com.example.bms_skul9x.util.HexUtilsTest` |
| 02 | Handshake & Protocol Optimization | Configure `WRITE_TYPE_NO_RESPONSE`, add 150ms CCCD settling delay, support preamble-only fallback (`0x55 0xAA 0xEB 0x90`), send `0x96` wakeup frame, extend timeout to 6000ms | `./gradlew testDebugUnitTest --tests com.example.bms_skul9x.data.protocol.JkFrameParserAuthTest` |
| 03 | Handshake Flow Integration Test | Author `BleHandshakeOptimizationTest.kt` (ACK `0x05`, Telemetry chunk fallback, wakeup `0x96`, timeout 6000ms) | `./gradlew testDebugUnitTest --tests com.example.bms_skul9x.data.ble.BleHandshakeOptimizationTest` |
| 04 | Build & Device Verification | Assemble debug APK, install via ADB to connected device (`3B658D010BU00000`), stream real-time filtered logcat | Live Logcat: `adb logcat -s BleConnectionManager:D GattQueue:D` |

## Verification Strategy
- **Per-Phase File-based Test**: Run only the targeted single test for that phase (`< 1s`).
- **Device Logcat Validation**: `adb logcat -s BleConnectionManager:D GattQueue:D` during live BLE connection attempts.
