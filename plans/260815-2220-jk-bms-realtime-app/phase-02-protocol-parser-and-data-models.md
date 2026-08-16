# Phase 02: JK-BMS Protocol Engine, Packet Assembler & Parser

**Status:** ✅ Completed  
**Dependencies:** Phase 01  
**Reference:** [syssi/esphome-jk-bms](https://github.com/syssi/esphome-jk-bms) — canonical protocol implementation

---

## 1. Objective
Implement pure Kotlin data models, CRC checksum calculation, multi-packet BLE reassembler, request frame builder, **protocol version detection**, and response telemetry parser for Jikong (JK) BMS protocol (JK02 / JK04).

---

## 2. Protocol Version Detection (CRITICAL)

The JK-BMS response frame byte **4** encodes the protocol version:

| Byte 4 Value | Protocol Version | Hardware Version | Cell Data Offset Shift |
|---|---|---|---|
| `0x01` | **JK04** | HW ≤ 3.0 | Base offsets (legacy) |
| `0x02` | **JK02_24S** | HW 6.0 – 10.x | Base offsets |
| `0x03` | **JK02_32S** | HW ≥ 11.0 | **+32 bytes** to all field offsets |

> **⚠️ IMPORTANT:** For `JK02_32S` (the most common modern version), ALL data field offsets in the response frame are shifted by **+32 bytes** compared to `JK02_24S`. The parser MUST detect the frame version and apply the correct offset dynamically.

---

## 3. Requirements

### Functional Requirements
- **Data Models:**
  - `JkProtocolVersion`: Enum with `JK04`, `JK02_24S`, `JK02_32S` — detected from frame byte 4.
  - `JkBmsTelemetry`: Total Voltage (V), Current (A, positive=charging, negative=discharging), Power (W), State of Charge (%), Remaining Capacity (Ah), Total Capacity (Ah), Cycle Count, Cycle Capacity (Ah), Up Time (s), Protocol Version.
  - `CellVoltage`: Cell index (1..32), Voltage in V (float), isBalancing flag, isMinCell, isMaxCell.
  - `TemperatureData`: MosTemp (°C), BatteryTemp1 (°C), BatteryTemp2 (°C).
  - `BmsSwitchState`: Charge MOS (On/Off), Discharge MOS (On/Off), Balancer Switch (On/Off).
  - `BmsAlarms`: 32-bit error bitmask covering Low Capacity, Cell Overvoltage, Cell Undervoltage, Pack Overvoltage, Pack Undervoltage, Charge Overtemp, Discharge Overtemp, Charge Overcurrent, Discharge Overcurrent, Short Circuit, Cell Imbalance, MOS Overtemp.
- **Protocol Packet Assembler:**
  - Detect frame header `0x55 0xAA 0xEB 0x90` (4 bytes).
  - Handle BLE MTU packet chunk fragmentation (default 20-byte, or 128+ byte after MTU negotiation) and concatenate until full frame is collected.
  - Min response size: **300 bytes**, max response size: **400 bytes** (384 + 16).
  - Discard incomplete or corrupt frames after timeout (e.g. 3 seconds with no new chunk).
- **CRC & Validation:**
  - Implement modulo-256 additive checksum: `sum(bytes[0..N-1]) & 0xFF == bytes[N]`.
- **Command Frame Generator:**
  - Build 20-byte query frame: Header `0xAA 0x55 0x90 0xEB`, Command byte, zero padding, CRC.
  - `0x96` = COMMAND_CELL_INFO (primary telemetry request).
  - `0x97` = COMMAND_DEVICE_INFO (device model/firmware info).
  - Build MOS / Balancer toggle command frames.
- **Frame Decoder (version-aware):**
  - **Step 1:** Read byte 4 → determine `JkProtocolVersion`.
  - **Step 2:** Calculate `offset = (version == JK02_32S) ? 32 : 0`.
  - **Step 3:** Decode fields using dynamic offset:

  | Field | Base Offset | Bytes | Encoding | Scale |
  |---|---|---|---|---|
  | Cell Voltages (1..N) | 6 | 2 per cell | uint16 LE | × 0.001V |
  | MOS Temperature | 112 + offset | 2 | int16 LE | × 0.1°C |
  | Battery Temp 1 | 114 + offset | 2 | int16 LE | × 0.1°C |
  | Battery Temp 2 | 116 + offset | 2 | int16 LE | × 0.1°C |
  | Total Voltage | 118 + offset | 4 | uint32 LE | × 0.001V |
  | Current | 126 + offset | 4 | int32 LE | × 0.001A |
  | Remaining Capacity | 130 + offset | 4 | uint32 LE | × 0.001Ah |
  | Total Capacity | 134 + offset | 4 | uint32 LE | × 0.001Ah |
  | Errors Bitmask | 134 + offset | 4 | uint32 LE | Bitfield |
  | Balancing bitmap | 138 + offset | 4 | uint32 LE | Bit per cell |
  | SoC (%) | 141 + offset | 1 | uint8 | Direct % |
  | Cycle Count | 150 + offset | 4 | uint32 LE | Direct |

  > **Note:** Exact offsets may vary by firmware sub-version. Always cross-reference with esphome-jk-bms decode functions and validate against golden frames captured from real hardware.

### Non-Functional Requirements
- 100% pure Kotlin with zero Android framework dependencies in the protocol module (enables fast, hermetic JVM unit testing).
- All multi-byte values decoded as **Little-Endian**.
- High throughput and zero memory leaks during continuous 10Hz packet parsing.
- Support all three protocol versions with a single parser entry point.

---

## 4. Implementation Steps
1. Create `data/protocol/model/JkProtocolVersion.kt` enum.
2. Create `data/protocol/model/` with `JkBmsTelemetry.kt`, `CellVoltage.kt`, `BmsAlarms.kt`, `BmsSwitchState.kt`, `TemperatureData.kt`.
3. Create `data/protocol/JkChecksum.kt` with CRC validation logic.
4. Create `data/protocol/JkPacketAssembler.kt` with stateful buffer for streaming chunks (with frame timeout).
5. Create `data/protocol/JkCommandBuilder.kt` to generate 20-byte control and query frames.
6. Create `data/protocol/JkFrameParser.kt` to decode raw frames with **automatic protocol version detection and dynamic offset calculation**.

---

## 5. Files to Create / Modify
- `app/src/main/java/com/example/bms_skul9x/data/protocol/model/JkProtocolVersion.kt` — **[NEW]**
- `app/src/main/java/com/example/bms_skul9x/data/protocol/model/JkBmsTelemetry.kt`
- `app/src/main/java/com/example/bms_skul9x/data/protocol/model/CellVoltage.kt`
- `app/src/main/java/com/example/bms_skul9x/data/protocol/model/TemperatureData.kt` — **[NEW]**
- `app/src/main/java/com/example/bms_skul9x/data/protocol/model/BmsAlarms.kt`
- `app/src/main/java/com/example/bms_skul9x/data/protocol/model/BmsSwitchState.kt`
- `app/src/main/java/com/example/bms_skul9x/data/protocol/JkChecksum.kt`
- `app/src/main/java/com/example/bms_skul9x/data/protocol/JkPacketAssembler.kt`
- `app/src/main/java/com/example/bms_skul9x/data/protocol/JkCommandBuilder.kt`
- `app/src/main/java/com/example/bms_skul9x/data/protocol/JkFrameParser.kt`

---

## 6. File-Based Test Verification

### Test Files to Create:
- `app/src/test/java/com/example/bms_skul9x/data/protocol/JkChecksumTest.kt`
  - Verify CRC generation and validation on known standard JK command and response frames.
- `app/src/test/java/com/example/bms_skul9x/data/protocol/JkPacketAssemblerTest.kt`
  - Verify multi-chunk fragmentation handling (splitting a 300-byte frame into 15 chunks of 20 bytes and testing reassembly).
  - Verify buffer recovery when corrupted headers or partial frames arrive.
  - Verify frame timeout discards stale partial frames.
- `app/src/test/java/com/example/bms_skul9x/data/protocol/JkFrameParserTest.kt`
  - **Verify protocol version auto-detection from byte 4 (0x01, 0x02, 0x03).**
  - **Verify JK02_32S dynamic offset (+32) produces correct field extraction.**
  - Verify exact decoding of golden 16S / 24S / 8S JK-BMS frame payloads.
  - Verify negative current decoding (discharge) and positive current decoding (charge).
  - Verify temperature calculations below 0°C (signed int16 handling) and alarm bit unpacking.
- `app/src/test/java/com/example/bms_skul9x/data/protocol/JkCommandBuilderTest.kt`
  - Verify 20-byte status query frame structure (0x96 and 0x97) and CRC byte.

### Verification Commands:
```bash
./gradlew testDebugUnitTest --tests "com.example.bms_skul9x.data.protocol.*"
```

---
Next Phase: [Phase 03: Reactive BLE Connection Manager](file:///d:/skul9x/NghienCuu/plans/260815-2220-jk-bms-realtime-app/phase-03-ble-engine-and-connection-manager.md)
