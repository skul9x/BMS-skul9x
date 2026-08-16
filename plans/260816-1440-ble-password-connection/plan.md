# Master Plan: JK-BMS Bluetooth Password Authentication & Connection

**Created:** 2026-08-16  
**Status:** 🟡 Planned / Ready for Review  
**Target Module:** `app/src/main/java/com/example/bms_skul9x`

---

## 1. Overview & Architecture

Analysis of the official JK-BMS application (`Sources/jk-bms-src`) and the JK02/JK04 BLE protocols reveals two password concepts:
1. **Bluetooth Connection / Device Password (`1234` default):** Used when initiating communication with the BMS peripheral, stored per MAC address so users don't have to re-enter it each time.
2. **Settings & Control Authorization Password (`123456` default):** Used to authorize parameter changes and protected switch toggles.

### Key Goals
- Provide a sleek Material 3 **Password Input Dialog** before establishing a connection or during BLE handshake.
- Support "Remember Password" locally with **separate key storage** for Bluetooth Connection PIN (`pwd_conn_${mac}`) vs Settings/Admin PIN (`pwd_admin_${mac}`) using Android Encrypted SharedPreferences.
- Fix premature navigation bug where `BmsNavHost` jumps to the Dashboard before BLE service discovery and authentication are complete.
- Extend `JkCommandBuilder` and `BleConnectionManager` to support password authentication frames (`0x05` / `0x06`).
- Implement **Adaptive BLE Handshake**: 3000-5000ms timeout protection with graceful fallback to `Ready` on open/unprotected firmware once telemetry responses stream (`0x96`/`0x97`).
- Add change/update password dialog and re-authentication handling in the Dashboard.

---

## 2. Technical Stack
- **UI:** Jetpack Compose (Material 3 Dark Slate Design System)
- **Architecture:** MVVM + Clean Architecture (Domain Use Cases, Repository Pattern)
- **State Management:** Kotlin Coroutines `StateFlow` / `SharedFlow` with `BmsUiState` & `BmsUiIntent`
- **Storage:** Encrypted Preferences / Android SharedPreferences for MAC-to-Password mapping
- **Testing:** File-based Unit Tests (`JUnit 4`, `Kotlinx-Coroutines-Test`, `MockK` / `Robolectric`)

---

## 3. Phase Breakdown & Tracking

| Phase | File | Title | Status | Tests Target |
|:-----:|:-----|:------|:------:|:-------------|
| **01** | [`phase-01-password-storage-domain.md`](./phase-01-password-storage-domain.md) | Secure Password Storage & Domain Layer | ✅ Completed | `BmsPasswordRepositoryTest.kt`, `PasswordUseCasesTest.kt` |
| **02** | [`phase-02-protocol-auth-command.md`](./phase-02-protocol-auth-command.md) | Protocol Authentication Frames & BLE Handshake | ✅ Completed | `JkPasswordCommandBuilderTest.kt`, `BleHandshakeAuthTest.kt` |
| **03** | [`phase-03-viewmodel-connection-flow.md`](./phase-03-viewmodel-connection-flow.md) | ViewModel Connection Lifecycle & Navigation Fix | ⬜ Pending | `BmsViewModelPasswordFlowTest.kt`, `BmsNavHostStateTest.kt` |
| **04** | [`phase-04-ui-password-dialog-scan-screen.md`](./phase-04-ui-password-dialog-scan-screen.md) | Password Dialog UI & Device Scan Screen Integration | ⬜ Pending | `BmsPasswordDialogTest.kt`, `DeviceScanScreenPasswordTest.kt` |
| **05** | [`phase-05-dashboard-password-settings-and-reauth.md`](./phase-05-dashboard-password-settings-and-reauth.md) | Dashboard Password Settings & Modify Password Dialog | ⬜ Pending | `ChangePasswordUseCaseTest.kt`, `DashboardPasswordDialogTest.kt` |
| **06** | [`phase-06-end-to-end-integration-and-verification.md`](./phase-06-end-to-end-integration-and-verification.md) | End-to-End Simulation & Verification Suite | ⬜ Pending | `MockJkPasswordEngineTest.kt`, `BmsPasswordConnectionE2ETest.kt` |

---

## 4. Execution Workflow
1. Execute phases sequentially (`phase-01` $\rightarrow$ `phase-06`).
2. Each phase must pass all associated file-based unit tests before advancing.
3. Verify live BLE connectivity on physical test device (`3B658D010BU00000`) via ADB Logcat.
