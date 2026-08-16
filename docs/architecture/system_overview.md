# System Architecture Overview: JK-BMS Custom Android Application

**Project:** BMS-skul9x  
**Updated:** 2026-08-15  

---

## 1. High-Level Architecture Diagram

```mermaid
graph TD
    subgraph UI_Layer ["Presentation Layer (Jetpack Compose & Material 3)"]
        Scanner["DeviceScanScreen\n(BLE Discovery & Radar)"]
        Dashboard["BmsDashboardScreen\n(SoC, Cells 4S-32S, Current, Temp)"]
        Controls["BmsControls\n(MOS Switches, Balancer Toggle)"]
        VM["BmsViewModel\n(StateFlow<BmsUiState>, MVI Intents)"]
        Scanner --> VM
        Dashboard --> VM
        Controls --> VM
    end

    subgraph Domain_Layer ["Domain Layer (Pure Kotlin)"]
        Repo["BmsRepository Interface"]
        UseCases["Scan / Connect / ObserveTelemetry / ControlSwitch UseCases"]
        VM --> UseCases
        UseCases --> Repo
    end

    subgraph Data_Layer ["Data & Transport Layer"]
        RepoImpl["BmsRepositoryImpl"]
        BleMgr["BleConnectionManager\n(GATT Queue, MTU 188/512, Notify)"]
        Assembler["JkPacketAssembler\n(Header 0x55 0xAA 0xEB 0x90 Reassembly)"]
        Parser["JkFrameParser\n(Voltages, Current, Temp, Alarms)"]
        Simulator["MockJkBmsEngine\n(Offline Virtual BMS Simulator)"]

        Repo --> RepoImpl
        RepoImpl --> BleMgr
        RepoImpl --> Simulator
        BleMgr -->|Raw Byte Chunks| Assembler
        Simulator -->|Mock Chunks| Assembler
        Assembler -->|Complete 300B Frame| Parser
        Parser -->|JkBmsTelemetry| RepoImpl
    end

    subgraph Hardware ["Hardware / Physical BMS"]
        JkBms["JK-BMS Device\n(Service 0xFFE0 / Char 0xFFE1)"]
        BleMgr <==>|BLE RF| JkBms
    end
```

---

## 2. Layer Responsibilities

1. **Presentation Layer (`com.example.bms_skul9x.ui`)**
   - Pure Jetpack Compose with Material 3 Design Tokens.
   - Observes `StateFlow<BmsUiState>` from `BmsViewModel`.
   - Dispatches user actions as `BmsUiIntent`.

2. **Domain Layer (`com.example.bms_skul9x.domain`)**
   - Contains clean abstractions, business rules, and UI state models.
   - Zero Android framework imports for high speed JVM testability.

3. **Data Layer (`com.example.bms_skul9x.data`)**
   - **BLE Engine:** Thread-safe GATT operation queue, lifecycle awareness, MTU negotiation, notification subscription.
   - **Protocol Engine:** CRC modulo-256 calculation, fragmented notification stream reassembler, binary frame decoder for JK02 / JK04.
   - **Virtual BMS Simulator:** Generates authentic dynamic frames for offline development and testing.
