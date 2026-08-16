# Phase 04: Domain Layer, Repository & ViewModel State Management

**Status:** ✅ Completed  
**Dependencies:** Phase 02, Phase 03

---

## 1. Objective
Build the clean architecture Domain and Repository layers that bridge BLE transport with protocol decoding, and implement the MVI/MVVM `BmsViewModel` exposing a unified, immutable `BmsUiState` for Compose.

---

## 2. Requirements

### Functional Requirements
- **Repository Interface & Implementation (`BmsRepository`):**
  - Expose `discoveredDevices: StateFlow<List<BleDeviceItem>>`.
  - Expose `connectionState: StateFlow<BleConnectionState>`.
  - Expose `telemetryFlow: StateFlow<JkBmsTelemetry?>`.
  - Functions: `startScan()`, `stopScan()`, `connect(macAddress: String)`, `disconnect()`, `sendQueryTelemetryCommand()`, `toggleChargeMos(enable: Boolean)`, `toggleDischargeMos(enable: Boolean)`, `toggleBalance(enable: Boolean)`.
  - Automatically pipe raw BLE bytes from `BleConnectionManager` through `JkPacketAssembler` and `JkFrameParser` to update `telemetryFlow`.
  - Implement configurable polling timer (e.g. periodically send `0x96` request frame every 1000ms if device requires periodic trigger).
- **ViewModel (`BmsViewModel`):**
  - Maintain single source of truth `uiState: StateFlow<BmsUiState>`.
  - Handle user intents/actions (`OnScanClick`, `OnStopScanClick`, `OnDeviceSelected(device)`, `OnDisconnectClick`, `OnToggleMos(switchType)`, `OnExportDataClick`).
  - Calculate derived metrics: Cell Delta Voltage ($\Delta V = V_{max} - V_{min}$ in mV), Max Cell Index, Min Cell Index, Average Cell Voltage.

### Non-Functional Requirements
- High testability with MockK and Coroutines `TestDispatcher`.
- Strict Unidirectional Data Flow (UDF).

---

## 3. Implementation Steps
1. Create `domain/repository/BmsRepository.kt` interface and `data/repository/BmsRepositoryImpl.kt`.
2. Create `domain/model/BmsUiState.kt` representing the complete UI state.
3. Create `domain/usecase/` for `ScanDevicesUseCase`, `ConnectBmsUseCase`, `ObserveTelemetryUseCase`, `ControlBmsSwitchUseCase`.
4. Create `ui/viewmodel/BmsViewModel.kt` handling UI intents and StateFlow updates.

---

## 4. Files to Create / Modify
- `app/src/main/java/com/example/bms_skul9x/domain/repository/BmsRepository.kt`
- `app/src/main/java/com/example/bms_skul9x/data/repository/BmsRepositoryImpl.kt`
- `app/src/main/java/com/example/bms_skul9x/ui/viewmodel/BmsUiState.kt`
- `app/src/main/java/com/example/bms_skul9x/ui/viewmodel/BmsUiIntent.kt`
- `app/src/main/java/com/example/bms_skul9x/ui/viewmodel/BmsViewModel.kt`

---

## 5. File-Based Test Verification

### Test Files to Create:
- `app/src/test/java/com/example/bms_skul9x/data/repository/BmsRepositoryImplTest.kt`
  - Verify raw BLE packet arrival -> Packet Assembler -> Frame Parser -> telemetryFlow emission.
  - Verify polling timer dispatches request frames at expected intervals.
- `app/src/test/java/com/example/bms_skul9x/ui/viewmodel/BmsViewModelTest.kt`
  - Verify `BmsViewModel` processes `OnDeviceSelected` intent and transitions `uiState` through `Connecting` to `Connected`.
  - Verify cell delta voltage calculation and max/min cell identification in `BmsUiState`.

### Verification Commands:
```bash
./gradlew testDebugUnitTest --tests "com.example.bms_skul9x.ui.viewmodel.*" --tests "com.example.bms_skul9x.data.repository.*"
```

---
Next Phase: [Phase 05: Material 3 Compose Dashboard UI](file:///d:/skul9x/NghienCuu/plans/260815-2220-jk-bms-realtime-app/phase-05-material3-compose-ui-dashboard.md)
