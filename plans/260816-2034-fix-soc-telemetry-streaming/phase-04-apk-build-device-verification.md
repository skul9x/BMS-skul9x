# Phase 04: APK Build, Installation & Real Hardware Verification

**Status**: 🟡 Ready for Execution
**Dependencies**: Phase 01, Phase 02, Phase 03

## Objective
Assemble debug APK with the polling fix and metadata parser, install onto device `3B658D010BU00000`, launch the app, and verify that the JK-BMS hardware (`VINFAST VF5`) streams Frame 0x02 and the dashboard displays live 98% SOC and real-time voltages.

## Requirements
### Functional
- [ ] Build debug APK: `./gradlew assembleDebug`.
- [ ] Install on target device:
  ```bash
  adb -s 3B658D010BU00000 install -r app/build/outputs/apk/debug/app-debug.apk
  ```
- [ ] Launch `com.example.bms_skul9x`.
- [ ] Connect to `VINFAST VF5` and monitor Logcat:
  ```bash
  adb -s 3B658D010BU00000 logcat -s BleConnectionManager:D GattQueue:D
  ```
- [ ] Take screenshot via ADB MCP tool to visually confirm SOC 98%, active voltage, and cell metrics on Dashboard.

## Verification Checklist
- [ ] Logcat shows single `0x96` and `0x97` write on connect.
- [ ] Frame `0x02` (hex starts with `55 AA EB 90 02`) is logged periodically.
- [ ] Dashboard displays live SOC (e.g. 98%), total pack voltage, and cell bars.
