# Phase 02: Frame Type Parsing & Metadata Ingestion

**Status**: 🟢 Completed
**Dependencies**: Phase 01

## Objective
Enhance `JkFrameParser` and `BmsRepository` to properly parse Frame `0x03` (Device Info / Metadata) and emit it to a dedicated `deviceInfoFlow`, while ensuring Frame `0x02` (Live Telemetry) parses SOC, Voltages, Current, Power, and Temperatures cleanly.

## Requirements
### Functional
- [x] In `JkFrameParser.kt`, implement `parseDeviceInfo(frame: ByteArray): JkDeviceInfo?` to extract:
  - Vendor ID (bytes 6..21)
  - Hardware version (bytes 22..29)
  - Software version (bytes 30..37)
  - Device uptime (bytes 38..41)
  - Device name (bytes 46..61)
  - Passcode (bytes 62..77)
  - Manufacturing date (bytes 78..85)
  - Serial number (bytes 86..101)
- [x] Create `JkDeviceInfo` data model in `com.example.bms_skul9x.data.protocol.model`.
- [x] Expose `deviceInfoFlow: StateFlow<JkDeviceInfo?>` in `BmsRepository` and `BmsRepositoryImpl`.
- [x] In `BmsRepositoryImpl.processIncomingChunk()`, route Frame `0x03` to `parseDeviceInfo()` and update `_deviceInfoFlow`.

### Non-Functional
- [x] Zero null pointer exceptions on null-padded or truncated strings.
- [x] Backward compatibility with all existing parser tests.

## Implementation Steps
1. Create `JkDeviceInfo.kt` in `data/protocol/model/`.
2. Add `parseDeviceInfo()` in `JkFrameParser.kt`.
3. Add `deviceInfoFlow` in `BmsRepository.kt` and update `BmsRepositoryImpl.kt`.

## Files Created/Modified
- `app/src/main/java/com/example/bms_skul9x/data/protocol/model/JkDeviceInfo.kt` - [NEW] Metadata data model.
- `app/src/main/java/com/example/bms_skul9x/data/protocol/JkFrameParser.kt` - [MODIFY] Add metadata parser.
- `app/src/main/java/com/example/bms_skul9x/domain/repository/BmsRepository.kt` - [MODIFY] Expose deviceInfoFlow.
- `app/src/main/java/com/example/bms_skul9x/data/repository/BmsRepositoryImpl.kt` - [MODIFY] Ingest metadata frames.
- `app/src/test/java/com/example/bms_skul9x/data/protocol/JkFrameParserMetadataTest.kt` - [NEW] Single dedicated test file for Phase 02.

## Single Dedicated Test Verification Command
Run only this single test file (< 1 second execution):
```bash
./gradlew testDebugUnitTest --tests com.example.bms_skul9x.data.protocol.JkFrameParserMetadataTest
```
- [x] Verifies parsing of Frame 0x03 with real captured bytes ("VINFAST VF5", "JK_B1A8S10P", "15.29", "1234").
- [x] Verifies Frame 0x02 continues parsing SOC, Cell Voltages, and Current accurately.
