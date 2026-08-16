# Phase 03: Reactive BLE Engine & Connection Manager

**Status:** ✅ Completed  
**Dependencies:** Phase 01, Phase 02

---

## 1. Objective
Implement a robust, lifecycle-aware Bluetooth Low Energy (BLE) engine for Android that scans for nearby JK-BMS devices, negotiates MTU, subscribes to notifications, serializes GATT write commands in a thread-safe queue, and streams raw incoming byte chunks into Kotlin Coroutine Flows.

---

## 2. Requirements

### Functional Requirements
- **BLE Scanner (`BleScanner`):**
  - Scan for devices advertising Service UUID `0000ffe0-0000-1000-8000-00805f9b34fb` or device names containing "JK" / "BMS".
  - Emit real-time `Flow<List<BleDeviceItem>>` with MAC address, device name, and signal strength (RSSI).
  - Automatically stop scanning on timeout (e.g. 15s) or on manual user stop to conserve battery.
- **BLE Connection Manager (`BleConnectionManager`):**
  - Connect to target `BluetoothDevice` with `autoConnect = false`.
  - Request high MTU (512 bytes) on connection establishment (`requestMtu`).
    > **Android 14+ (API 34):** The stack automatically requests MTU 517 on the first `requestMtu()` call and ignores subsequent requests on the same connection. Code must handle the `onMtuChanged` callback dynamically rather than hardcoding the expected value.
  - Discover GATT services and locate `0xFFE0` service with `0xFFE1` characteristic.
  - Enable characteristic notifications on `0xFFE1` and write Client Characteristic Configuration Descriptor (CCCD `0x2902` → `BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE` = `[0x01, 0x00]`).
  - Implement a Mutex/Channel-backed **GATT Operation Queue** to prevent concurrent GATT operation collisions.
    - Every queued operation MUST have a **timeout** (e.g. 10s). If no GATT callback arrives, dequeue and report error to prevent queue stalls.
  - Expose connection state via `StateFlow<BleConnectionState>` (`Disconnected`, `Connecting`, `Connected`, `DiscoveringServices`, `Ready`, `Error(String)`).
  - Stream raw incoming data via `SharedFlow<ByteArray>`.
  - **Auto-Reconnect Strategy:**
    - On unexpected disconnect (`GATT_CONN_TERMINATE_PEER_USER`, `GATT_CONN_TIMEOUT`, status 133, etc.):
      1. Close existing `BluetoothGatt` immediately (prevents GATT table leak).
      2. Wait with **exponential backoff**: 1s → 2s → 4s → 8s → 16s (max 5 retries).
      3. Re-connect, re-negotiate MTU, re-discover services.
      4. **Re-enable CCCD notifications** (subscriptions are cleared on disconnect).
    - Expose `StateFlow<ReconnectStatus>` for UI feedback.
    - User can cancel auto-reconnect at any time.

### Non-Functional Requirements
- Thread safety across all GATT callbacks using Coroutine Dispatchers (IO/Default).
- Proper cleanup in `disconnect()` / `close()` to avoid Android GATT table leaks (133 status errors).
- Consider using established BLE wrapper libraries as alternative: [BLESSED](https://github.com/weliem/blessed-android-coroutines) (Kotlin Coroutines native) or [Kable](https://github.com/JuulLabs/kable) (KMM-compatible).

---

## 3. Implementation Steps
1. Create `data/ble/model/` with `BleDeviceItem.kt` and `BleConnectionState.kt`.
2. Create `data/ble/GattUuids.kt` with standard JK-BMS service, characteristic, and descriptor UUIDs.
3. Create `data/ble/GattQueue.kt` for serializing async GATT commands (read, write, requestMtu, descriptor write).
4. Create `data/ble/BleScanner.kt` wrapping `BluetoothLeScanner` with Coroutine Channel / StateFlow.
5. Create `data/ble/BleConnectionManager.kt` wrapping `BluetoothGatt` and `BluetoothGattCallback`.

---

## 4. Files to Create / Modify
- `app/src/main/java/com/example/bms_skul9x/data/ble/model/BleDeviceItem.kt`
- `app/src/main/java/com/example/bms_skul9x/data/ble/model/BleConnectionState.kt`
- `app/src/main/java/com/example/bms_skul9x/data/ble/GattUuids.kt`
- `app/src/main/java/com/example/bms_skul9x/data/ble/GattQueue.kt`
- `app/src/main/java/com/example/bms_skul9x/data/ble/BleScanner.kt`
- `app/src/main/java/com/example/bms_skul9x/data/ble/BleConnectionManager.kt`

---

## 5. File-Based Test Verification

### Test Files to Create:
- `app/src/test/java/com/example/bms_skul9x/data/ble/GattQueueTest.kt`
  - Verify FIFO execution order of GATT requests.
  - Verify timeout handling when a GATT callback is dropped.
- `app/src/test/java/com/example/bms_skul9x/data/ble/BleConnectionStateTest.kt`
  - Verify state transitions from Disconnected -> Connecting -> Connected -> Ready.
- `app/src/test/java/com/example/bms_skul9x/data/ble/MockBleConnectionManagerTest.kt`
  - Mock GATT callbacks and verify byte flow emission and CCCD notification setup.

### Verification Commands:
```bash
./gradlew testDebugUnitTest --tests "com.example.bms_skul9x.data.ble.*"
```

---
Next Phase: [Phase 04: Domain Layer & State Management](file:///d:/skul9x/NghienCuu/plans/260815-2220-jk-bms-realtime-app/phase-04-domain-and-viewmodel-state-management.md)
