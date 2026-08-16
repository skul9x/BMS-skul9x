# Plan: JK-BMS Custom Realtime Android App (Kotlin + Material 3 + Jetpack Compose)

**Created:** 2026-08-15 22:20 UTC  
**Status:** 🟡 Ready for Review  
**Target:** Native Android Application with Realtime BLE Data Streaming from Jikong (JK) BMS

---

## 1. Overview
Build a high-performance, modern Android application using **Kotlin**, **Jetpack Compose**, and **Material 3** that connects wirelessly via Bluetooth Low Energy (BLE) to Jikong (JK) Battery Management Systems (BMS), receives live telemetry frames (`0x55 0xAA 0xEB 0x90`), parses cell voltages, SoC, currents, temperatures, and status alarms, and displays them on a sleek, responsive dashboard.

---

## 2. Technical Stack & Architecture

- **Language:** Kotlin 2.x (Coroutines + Flow + StateFlow)
- **UI Framework:** Jetpack Compose + Material 3 (Dark/Light battery tech theme)
- **Architecture:** Clean Architecture + MVI/MVVM (Presentation, Domain, Data Layers)
- **BLE Service/Characteristics:**
  - Service UUID: `0000ffe0-0000-1000-8000-00805f9b34fb`
  - Notify/Write Characteristic UUID: `0000ffe1-0000-1000-8000-00805f9b34fb`
  - Descriptor (CCCD): `00002902-0000-1000-8000-00805f9b34fb`
- **Protocol:** JK02 / JK04 BLE Protocol (`AA 55 90 EB` request / `55 AA EB 90` response) with packet reassembly & CRC verification.
- **Testing Strategy:** Strict file-based JUnit 4/5 unit tests with golden sample frames, mock GATT engine, and Compose UI component test suites.

---

## 3. Implementation Phases

| Phase | Title | Focus Area | Status | Verification |
|---|---|---|---|---|
| **01** | [Project Setup & Compose Dependencies](file:///d:/skul9x/NghienCuu/plans/260815-2220-jk-bms-realtime-app/phase-01-project-setup-and-dependencies.md) | Gradle, libs.versions.toml, Kotlin 2.x Compose Plugin, Permissions | ✅ Completed | `./gradlew assembleDebug` + Manifest Permission Tests |
| **02** | [JK-BMS Protocol Engine & Parser](file:///d:/skul9x/NghienCuu/plans/260815-2220-jk-bms-realtime-app/phase-02-protocol-parser-and-data-models.md) | Protocol Version Detection, Dynamic Offset, Packet Reassembly, CRC | ✅ Completed | `JkFrameParserTest.kt`, `JkChecksumTest.kt` |
| **03** | [Reactive BLE Connection Manager](file:///d:/skul9x/NghienCuu/plans/260815-2220-jk-bms-realtime-app/phase-03-ble-engine-and-connection-manager.md) | BLE Scanner, MTU negotiation (Android 14+), GATT Queue, Auto-Reconnect | ⬜ Pending | `BlePacketBufferTest.kt`, `BleConnectionManagerMockTest.kt` |
| **04** | [Domain Layer & State Management](file:///d:/skul9x/NghienCuu/plans/260815-2220-jk-bms-realtime-app/phase-04-domain-and-viewmodel-state-management.md) | Repository, UseCases, StateFlow ViewModel, MVI Intent | ⬜ Pending | `BmsViewModelTest.kt`, `BmsRepositoryTest.kt` |
| **05** | [Material 3 Compose Dashboard UI](file:///d:/skul9x/NghienCuu/plans/260815-2220-jk-bms-realtime-app/phase-05-material3-compose-ui-dashboard.md) | Radar Scan Screen, Realtime Dashboard, Cell Voltage Grid | ⬜ Pending | `ComposeUiComponentTest.kt`, `DashboardScreenPreviewTest.kt` |
| **06** | [E2E Integration & Virtual BMS Simulator](file:///d:/skul9x/NghienCuu/plans/260815-2220-jk-bms-realtime-app/phase-06-end-to-end-integration-and-hardware-testing.md) | Virtual BLE Simulator, Complete telemetry loop test | ⬜ Pending | `EndToEndBmsIntegrationTest.kt` |

---

## 4. Execution Commands
- Start Phase 01: `/code phase-01`
- Review Plan: `/plan`
- Check Status: `/next`
