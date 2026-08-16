# Plan: Fix 0% SOC & Restore JK-BMS Live Telemetry Streaming

**Created**: 2026-08-16 20:34:14
**Last Updated**: 2026-08-16 20:35:00 (Enforced single test file per phase)
**Status**: 🟡 Ready for Review

## Overview
Resolve the 0% SOC and 0.00V dashboard issue where JK-BMS hardware (`VINFAST VF5` / `JK_B1A8S10P`) reports 98% SOC on official app but 0% on custom app due to continuous 1-second query flooding blocking autonomous Frame 0x02 telemetry generation.

## Key Issues & Resolutions

| # | Root Cause | Impact | Fix |
|---|------------|--------|-----|
| 1 | **Query Flooding in `BmsRepositoryImpl`** | `startPollingInternal()` repeatedly sends `0x96` and `0x97` every 1000ms because `lastTelemetry == null`. | Query `0x96` & `0x97` once on initial connection to prime BMS, then let BMS stream Frame `0x02` autonomously. Only re-query on idle timeout (10s). |
| 2 | **Dropped Metadata & Settings Frames** | Frame `0x01` (Settings) and `0x03` (Device Info) are discarded without updating repository state. | Extract device metadata (Name, Model, Software version, Passcode) from Frame `0x03` into `deviceInfoFlow`. |
| 3 | **Telemetry Stream Stall Recovery** | If BLE stream stalls, app needs non-intrusive recovery without spamming. | Add a 10-second watchdog timer that sends a single keepalive probe if no frames are received. |

## Phase Breakdown & Single Dedicated Test per Phase

| Phase | Title | Scope & Objectives | Dedicated Single Test File & Command |
|-------|-------|--------------------|--------------------------------------|
| 01 | Polling & Telemetry Stream Fix | Refactor `BmsRepositoryImpl` polling to send initial query once and allow autonomous Frame 0x02 streaming | `BmsRepositoryPollingTest.kt`<br>`./gradlew testDebugUnitTest --tests com.example.bms_skul9x.data.repository.BmsRepositoryPollingTest` |
| 02 | Frame Parsing & Metadata Storage | Parse Frame 0x03 device metadata and support all JK02/JK04 frame types | `JkFrameParserMetadataTest.kt`<br>`./gradlew testDebugUnitTest --tests com.example.bms_skul9x.data.protocol.JkFrameParserMetadataTest` |
| 03 | Unit & Integration Verification | Comprehensive mock test verifying full connection, single query, telemetry reception, and watchdog | `BleTelemetryStreamIntegrationTest.kt`<br>`./gradlew testDebugUnitTest --tests com.example.bms_skul9x.data.ble.BleTelemetryStreamIntegrationTest` |
| 04 | APK Build & Live Hardware Verification | Build debug APK, install via ADB to `3B658D010BU00000`, verify live 98% SOC and real-time voltages | Live ADB Logcat & MCP Screenshot<br>`adb -s 3B658D010BU00000 logcat -s BleConnectionManager:D GattQueue:D` |

## Verification Strategy
- **Strict 1 Test File per Phase**: Every code phase is validated by exactly one isolated, fast-executing unit test file (< 1s).
- **Physical Device Validation**: Phase 04 runs end-to-end live testing on target Android device (`3B658D010BU00000`).
