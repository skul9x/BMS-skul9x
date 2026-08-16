# ⚡ JK-BMS Realtime Android App (`BMS-skul9x`)

[![Android](https://img.shields.io/badge/Platform-Android%208.0%2B%20(API%2026%2B)-3DDC84?style=flat-square&logo=android)](https://www.android.com/)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin%202.0.21-7F52FF?style=flat-square&logo=kotlin)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose%20Material%203-4285F4?style=flat-square&logo=jetpackcompose)](https://developer.android.com/jetpack/compose)
[![Architecture](https://img.shields.io/badge/Architecture-Clean%20Architecture%20%2B%20MVI-brightgreen?style=flat-square)](https://developer.android.com/topic/architecture)
[![License](https://img.shields.io/badge/License-MIT-blue?style=flat-square)](LICENSE)

A modern, responsive, high-performance Android application engineered for real-time monitoring, telemetry telemetry decoding, and active switch control of **Jikong (JK) Smart Battery Management Systems (BMS)** over Bluetooth Low Energy (BLE).

---

## 🌟 Key Features

### 🔋 Real-Time Battery Telemetry
- **High-Precision Electrical Readouts:** Live monitoring of Total Pack Voltage (V), Charge/Discharge Current (A), Instantaneous Power (W), and State of Charge (SoC %).
- **Capacity & Longevity Tracking:** Remaining & Total Capacity (Ah), Lifetime Cycle Count, Cumulative Cycle Capacity (Ah), State of Health (SoH %), and BMS Uptime.
- **Multi-Sensor Thermal Monitoring:** Dedicated temperature readouts for Power MOSFETs, Battery Sensor 1, and Battery Sensor 2 with sub-zero (°C) signed support.

### 📊 Individual Cell Voltage Visualizer & Active Balancing
- **Cell Matrix Grid:** Adaptive visualizer supporting 4S up to 32S battery packs (LiFePO4, NMC, LTO).
- **Automated Metric Highlights:**
  - **Highest Cell ($V_{max}$):** Highlighted with vibrant Emerald Green.
  - **Lowest Cell ($V_{min}$):** Highlighted with Amber Warning.
  - **Delta Cell Voltage ($\Delta V$):** Real-time millivolt ($mV$) differential calculation.
  - **Average Voltage ($V_{avg}$):** Pack-wide mean cell potential.
- **Active Balancing Status:** Real-time badge indicators for cells currently undergoing active energy transfer balancing.

### 🎛️ MOSFET Switch & Active Balancer Controls
- **Charge MOS Switch:** Safe toggling of the charging power MOSFET switch (`0x1D`).
- **Discharge MOS Switch:** Safe toggling of the discharging power MOSFET switch (`0x1E`).
- **Active Balancer Switch:** Remote activation/deactivation of the active balancing circuit (`0x1F`).
- **Immediate State Feedback:** Real-time UI updates reflecting switch state acknowledgment.

### 🛡️ Safety Diagnostics & Alarm Center
- **Automated Bitmask Decoder:** Detects and translates 16 hardware alarm flags into clear visual warnings:
  - Pack Overvoltage (OVP) & Undervoltage (UVP)
  - Cell Overvoltage & Cell Undervoltage
  - MOS & Battery High/Low Temperature Protection
  - Charge & Discharge Overcurrent Protection
  - Short Circuit & Hardware Sensor Faults

### 📡 Low-Latency BLE Radar Scanner
- **Radar Visualizer:** Pulse-ripple radar animation displaying nearby JK-BMS peripherals.
- **Signal Quality Metric:** Real-time RSSI signal strength in dBm with color-coded classification.
- **High MTU Support:** Automatic negotiation for high MTU (512 bytes) with dynamic chunk handling.
- **Exponential Backoff Reconnect:** Automatic, resilient auto-reconnect engine (1s, 2s, 4s, 8s, 16s) on unexpected link drops.

### 🎮 Built-in Virtual BMS Simulator (Demo Mode)
- **Instant Hardware-Free Testing:** Explore full dashboard functionality, graphs, alarms, and controls without physical hardware.
- **Realistic Protocol Synthesis:** Generates authentic 300-byte binary JK02/JK04 response frames with dynamic cell variations, current fluctuations, thermal drift, and 20-byte BLE MTU packet chunking.

---

## 🏗️ Architecture & Technology Stack

The codebase is built strictly adhering to **Clean Architecture** principles and **MVI (Model-View-Intent)** state management with unidirectional data flow (UDF).

```
┌────────────────────────────────────────────────────────┐
│                   Presentation Layer                   │
│   Jetpack Compose UI (Material 3) + BmsViewModel       │
└───────────────────────────▲────────────────────────────┘
                            │ (StateFlow / BmsUiIntent)
┌───────────────────────────┴────────────────────────────┐
│                      Domain Layer                      │
│   UseCases (ScanDevices, ConnectBms, ObserveTelemetry) │
│   Repository Abstraction (BmsRepository)               │
└───────────────────────────▲────────────────────────────┘
                            │
┌───────────────────────────┴────────────────────────────┐
│                       Data Layer                       │
│  ├─ BLE Manager & GattQueue (Serialized GATT ops)      │
│  ├─ Protocol Decoder (JkFrameParser, JkChecksum)       │
│  ├─ Packet Assembler (JkPacketAssembler - 300B MTU)    │
│  └─ Mock Engine (MockJkBmsEngine - Virtual Simulator)  │
└────────────────────────────────────────────────────────┘
```

- **UI Framework:** Jetpack Compose (Kotlin 2.0 compiler) with Material 3.
- **Concurrency & Streams:** Kotlin Coroutines, `StateFlow`, and `SharedFlow`.
- **Bluetooth Stack:** Android BLE API (API 26 to API 35) with serialized `GattQueue` to prevent GATT collision errors (`133`).
- **Binary Parser:** Pure Kotlin high-performance binary frame parser with zero Android framework dependencies.
- **Testing:** JUnit 4, Google Truth, MockK, and `kotlinx-coroutines-test`.

---

## 📡 Jikong (JK) Protocol Specifications

The app communicates with JK-BMS hardware over BLE GATT:

| Parameter | Specification |
|---|---|
| **Service UUID** | `0000ffe0-0000-1000-8000-00805f9b34fb` (`0xFFE0`) |
| **Characteristic UUID** | `0000ffe1-0000-1000-8000-00805f9b34fb` (`0xFFE1`) |
| **Properties** | Read, Write Without Response, Notify |
| **Notification Descriptor** | Client Characteristic Configuration Descriptor (`0x2902`) |
| **Frame Preamble** | `0x55 0xAA 0xEB 0x90` |
| **Telemetry Frame Size** | `300 bytes` (CRC at index 299) |
| **Checksum Formula** | Modulo-256 additive checksum: `Sum(bytes[0..298]) & 0xFF` |

### Protocol Version Dynamic Offsets

The parser automatically detects protocol versions from Frame Byte 4:
- **`0x01` (JK04):** Base frame offsets (HW <= 3.0).
- **`0x02` (JK02 24S):** Base frame offsets (HW 6.0 to 10.x, up to 24 cells).
- **`0x03` (JK02 32S):** Dynamic `+32 bytes` offset shift for hardware supporting up to 32 cells (HW >= 11.0).

---

## 📂 Project Structure

```
com.example.bms_skul9x/
├── BmsApplication.kt                   # Application container & DI initialization
├── MainActivity.kt                     # Single Activity host & runtime permissions
├── data/
│   ├── ble/                            # Core Bluetooth Low Energy Engine
│   │   ├── BleConnectionManager.kt     # GATT lifecycle, MTU & auto-reconnect
│   │   ├── BleScanner.kt               # Low-latency BLE peripheral scanner
│   │   ├── GattQueue.kt                # Serialized FIFO queue for GATT operations
│   │   ├── GattUuids.kt                # Service, Characteristic & CCCD UUIDs
│   │   └── model/                      # BleDeviceItem, BleConnectionState, ReconnectStatus
│   ├── mock/
│   │   └── MockJkBmsEngine.kt          # Virtual 300B binary telemetry synthesizer
│   ├── protocol/                       # Pure Kotlin Binary Protocol Engine
│   │   ├── JkChecksum.kt               # Modulo-256 additive checksum calculator
│   │   ├── JkCommandBuilder.kt         # Frame builders for query & switch commands
│   │   ├── JkFrameParser.kt            # High-performance 300-byte frame decoder
│   │   ├── JkPacketAssembler.kt        # BLE MTU chunk reassembler (20B/128B -> 300B)
│   │   └── model/                      # JkBmsTelemetry, CellVoltage, Alarms, SwitchState
│   └── repository/
│       └── BmsRepositoryImpl.kt        # Concrete repository unifying BLE & Mock streams
├── domain/
│   ├── repository/
│   │   └── BmsRepository.kt            # Clean Domain repository interface
│   └── usecase/                        # Single-responsibility use cases
│       ├── ConnectBmsUseCase.kt
│       ├── ControlBmsSwitchUseCase.kt
│       ├── ObserveTelemetryUseCase.kt
│       └── ScanDevicesUseCase.kt
├── ui/
│   ├── components/                     # Reusable design system components
│   ├── navigation/                     # Navigation Host & Screen Routes
│   │   └── BmsNavHost.kt
│   ├── screen/
│   │   ├── dashboard/                  # Realtime Dashboard Screen & Cell Grid
│   │   │   ├── BmsDashboardScreen.kt
│   │   │   ├── BmsStatusSection.kt
│   │   │   └── CellVoltagesGrid.kt
│   │   └── scan/                       # Radar Device Scanner & Demo Mode
│   │       └── DeviceScanScreen.kt
│   ├── theme/                          # Material 3 Color Palette & Typography
│   │   ├── Color.kt
│   │   ├── Theme.kt
│   │   └── Type.kt
│   └── viewmodel/                      # Unidirectional State Management
│       ├── BmsUiIntent.kt              # MVI User Action Intents
│       ├── BmsUiState.kt               # Immutable UI State with derived metrics
│       └── BmsViewModel.kt             # Main StateFlow orchestrator
└── util/
    └── BlePermissionHelper.kt          # Android 12+ runtime permission manager
```

---

## 🚀 Getting Started & Build Instructions

### Prerequisites
- **Android Studio:** Koala / Ladybug or newer
- **JDK:** Version 17+
- **Android SDK:** Compile SDK `35`, Minimum SDK `26` (Android 8.0 Oreo)

### Building from Source

1. **Clone the repository:**
   ```bash
   git clone https://github.com/skul9x/BMS-skul9x.git
   cd BMS-skul9x
   ```

2. **Run the complete unit & integration test suite:**
   ```bash
   ./gradlew testDebugUnitTest
   ```

3. **Build the Debug APK:**
   ```bash
   ./gradlew assembleDebug
   ```
   The compiled APK will be generated at:
   `app/build/outputs/apk/debug/app-debug.apk`

---

## 🧪 Testing & Verification

The project includes an extensive test suite covering:
- **Unit Tests:** Modulo-256 CRC validation, frame parser offset shifts (JK04, JK02_24S, JK02_32S), command byte builders, and cell delta statistics.
- **Packet Assembly Tests:** Chunk fragmentation and reassembly across variable MTU sizes (20B, 128B, mixed).
- **Stress Test:** End-to-end continuous decoding of **10,000 frames (150,000 chunks)** with 100% success rate and zero memory leaks.
- **End-to-End Tests:** Full reactive pipeline verification from mock BLE chunk generation to `BmsUiState` and switch control dispatching.

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

*Engineered with precision for DIY solar, EV, and home energy storage battery systems.*
