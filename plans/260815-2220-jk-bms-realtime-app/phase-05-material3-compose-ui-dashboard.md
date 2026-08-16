# Phase 05: Modern Material 3 Jetpack Compose UI & Realtime Dashboard

**Status:** ✅ Completed  
**Dependencies:** Phase 04

---

## 1. Objective
Design and implement a responsive, modern Material 3 Jetpack Compose user interface featuring a BLE device scanner screen, a high-tech battery status dashboard, individual cell voltage visualizer with active balancing indicators, and MOS switch controls.

---

## 2. Design Specifications & UI Architecture

### 2.1 Design System & Theme (`ui/theme/`)

The design language follows a high-tech, futuristic dark energy aesthetic tailored for high-precision battery monitoring:

| Token | Hex Value | Role & Usage |
|---|---|---|
| `DarkSlateBg` | `#0D1117` | App background, deep contrast base |
| `CardSurface` | `#161B22` | Elevation 1 rounded cards (16dp rounded corners) |
| `CardBorder` | `#30363D` | Subtle border stroke (1dp) with active state glow |
| `CyanAccent` | `#00E5FF` | Primary brand accent, active balancing badge, radar ripple |
| `EmeraldGreen` | `#00E676` | Connected status, Charging mode, Highest cell voltage (Vmax) |
| `AmberWarning` | `#FFD600` | Warning alerts, Lowest cell voltage (Vmin), Low battery warning |
| `CoralRed` | `#FF5252` | Critical alarms (OVP, UVP, Over-temperature, Short circuit) |
| `TextPrimary` | `#F0F6FC` | High-emphasis readouts (Voltage, Current, Power) |
| `TextSecondary`| `#8B949E` | Labels, units, secondary metrics |

---

### 2.2 Anti-Text-Clipping & Responsive Typography Guidelines

To guarantee that text is never truncated, clipped, or overflowing across various screen sizes (320dp to 840dp+ tablets) and system Accessibility Font Scaling (1.0x to 1.5x):

1. **No Hardcoded Card Heights:**
   - All text-containing cards must use `Modifier.wrapContentHeight()` instead of rigid `Modifier.height(...)`.
   - Use dynamic padding (`Modifier.padding(horizontal = 8.dp, vertical = 6.dp)`) so content expands naturally.

2. **Adaptive Cell Grid (`GridCells.Adaptive`):**
   - Instead of a rigid fixed 4-column grid that clips text on small 320-360dp devices, use:
     ```kotlin
     LazyVerticalGrid(
         columns = GridCells.Adaptive(minSize = 82.dp),
         horizontalArrangement = Arrangement.spacedBy(8.dp),
         verticalArrangement = Arrangement.spacedBy(8.dp)
     )
     ```
   - On narrow screens (<360dp): Automatically displays 3-4 compact columns.
   - On tablets (>600dp): Automatically scales to 6-8 columns without wasted space or text distortion.

3. **Strict Text Overflow & Single-Line Formatting:**
   - Numerical metrics (e.g. `3.328 V`, `53.28 V`, `+15.4 A`) must specify:
     ```kotlin
     Text(
         text = formattedValue,
         maxLines = 1,
         softWrap = false,
         overflow = TextOverflow.Ellipsis,
         style = MaterialTheme.typography.titleMedium.copy(
             platformStyle = PlatformTextStyle(includeFontPadding = false)
         )
     )
     ```
   - Avoid awkward vertical font clipping by disabling unnecessary system font padding with `includeFontPadding = false`.

4. **Equal Weight Row Distribution for Key Metrics:**
   - Hero metrics (Voltage, Current, Power) and Status tiles (MOS Temp, T1, T2, Capacity) must distribute space using `Modifier.weight(1f)` with `TextAlign.Center` to prevent overlapping or word-wrapping numbers.

5. **Safe Insets & Scroll Viewports:**
   - Scaffold must enable `Modifier.systemBarsPadding()` or `WindowInsets.safeDrawing` to avoid notches and navigation bar clipping.
   - Dashboard root container uses `Modifier.verticalScroll(rememberScrollState())` with `contentPadding = PaddingValues(bottom = 32.dp)` so bottom controls and switches are fully visible above system gestures.

---

### 2.3 UI Mockups

#### 1. BMS Realtime Telemetry Dashboard Mockup
![BMS Realtime Telemetry Dashboard Mockup](C:\Users\Admin\.gemini\antigravity-ide\brain\c613277e-8581-40f0-ace1-eeb4c383f952\bms_dashboard_mockup_1786836101643.jpg)

#### 2. BLE Device Radar Scanner Screen Mockup
![BLE Device Radar Scanner Screen Mockup](C:\Users\Admin\.gemini\antigravity-ide\brain\c613277e-8581-40f0-ace1-eeb4c383f952\bms_scan_screen_mockup_1786836349700.jpg)

---

### 2.4 Screen Wireframes & Component Layouts

#### Screen 1: Device Scanner (`DeviceScanScreen.kt`)
```
+---------------------------------------------------+
|  <  Scan BMS Devices                         (⚙)  |
+---------------------------------------------------+
|                                                   |
|             . - ~ ~ ~ - .                         |
|         . '     . - .     ' .                     |
|       /       /   *   \       \   [Animated Sonar |
|      |       |  (BLE)  |       |   Radar Ripple]  |
|       \       \       /       /                   |
|         . '     ' - '     ' .                     |
|             ' - ~ ~ ~ - '                         |
|                                                   |
|        Searching for nearby JK-BMS...             |
+---------------------------------------------------+
| Discovered Devices                                |
| +-----------------------------------------------+ |
| | JK-B2A24S20P_2308             [ Connect ⚡ ]  | |
| | MAC: C8:47:8C:1A:2B:3C        ||||| -58 dBm   | |
| | Tag: 24S 200A                 Good Signal     | |
| +-----------------------------------------------+ |
| +-----------------------------------------------+ |
| | JK-B2A24S20P_2105             [ Connect ⚡ ]  | |
| | MAC: C8:47:8C:1A:2B:3D        ||||  -62 dBm   | |
| | Tag: 24S 200A                 Connecting...   | |
| +-----------------------------------------------+ |
|                                   [ 🔄 Rescan ]   |
+---------------------------------------------------+
```

#### Screen 2: Realtime BMS Dashboard (`BmsDashboardScreen.kt`)
```
+---------------------------------------------------+
| JK-B2A24S20P              (🟢 Connected)      (⚙) |
+---------------------------------------------------+
| +-----------------------------------------------+ |
| |                . - ~ ~ ~ - .                  | |
| |            . '     88%     ' .                | |
| |          /   State of Charge   \              | |
| |                                               | |
| |    Total Voltage      Current        Power    | |
| |       53.28 V        +15.4 A        820.5 W   | |
| |                    ⚡ Charging                 | |
| +-----------------------------------------------+ |
|                                                   |
| Cells (1-16)            Delta: 4 mV   Avg: 3.330V |
| +------------+ +------------+ +------------+ +--+ |
| | C01    Min | | C02        | | C03     ⚖️ | |..| |
| | 3.328 V 🟡 | | 3.330 V 🔵 | | 3.329 V 🔵 | |  | |
| | [===     ] | | [====    ] | | [====    ] | |  | |
| +------------+ +------------+ +------------+ +--+ |
| +------------+ +------------+ +------------+ +--+ |
| | C08    Max | | C09     ⚖️ | | C10     ⚖️ | |..| |
| | 3.332 V 🟢 | | 3.329 V 🔵 | | 3.330 V 🔵 | |  | |
| | [=====   ] | | [====    ] | | [====    ] | |  | |
| +------------+ +------------+ +------------+ +--+ |
|                                                   |
| Temperature & Stats                               |
| +----------+ +----------+ +----------+ +-------+ |
| | MOS Temp | | Sensor T1| | Sensor T2| |Capacity |
| |   28°C   | |   26°C   | |   27°C   | |176/200Ah|
| +----------+ +----------+ +----------+ +-------+ |
|                                                   |
| Control Switches                                  |
| +-------------------+ +-------------------+ +---+ |
| | Charge MOS   [ON] | | Dischg MOS   [ON] | |Bal| |
| +-------------------+ +-------------------+ +---+ |
+---------------------------------------------------+
```

---

## 3. Component Details & Interactive Behavior

1. **`SocGauge.kt` (State of Charge Radial Meter):**
   - Semi-circular radial gauge drawn on Compose Canvas.
   - Smooth animated sweep angle `animateFloatAsState(targetValue = soc / 100f)`.
   - Dynamic gradient coloring (Red when `<20%`, Amber when `20-40%`, Emerald Green when `>40%`).
   - Center displays large bold percentage with auto-centered `State of Charge` sub-label.

2. **`CellVoltagesGrid.kt` (Cell Voltage Visualizer):**
   - Dynamic lazy grid layout supporting 4S, 8S, 16S, 24S, 32S battery packs via `GridCells.Adaptive(minSize = 82.dp)`.
   - Header calculates Delta V (Vmax - Vmin) in millivolts (mV) and average cell voltage (Vavg).
   - Color coding:
     - **Green (`EmeraldGreen`):** Cell with highest voltage (Vmax).
     - **Amber (`AmberWarning`):** Cell with lowest voltage (Vmin).
     - **Cyan Pulse (`CyanAccent`):** Active balancing cells (displaying balance icon `⚖️`).
   - Each card displays cell index (e.g. `C01`), voltage formatted to 3 decimal places (e.g. `3.328 V`), and proportional linear progress bar with zero text clipping.

3. **`SwitchControlTile.kt` (MOS & Balancer Toggle Controls):**
   - Toggles for **Charge MOS**, **Discharge MOS**, and **Active Balancer**.
   - Safety mechanism: Intercepts clicks and opens a Material 3 Confirmation Alert Dialog before sending write command packets (`0xAA 0x55 0x90 0xEB`) via BLE.

4. **`AlarmBanner.kt` (Protection Alert System):**
   - Appears at the top of the dashboard when any alarm flags are active (Overvoltage, Undervoltage, Overtemperature, Low Temperature, Short Circuit, Discharge Overcurrent).
   - Animated blinking Coral Red card with icon and clear textual alarm description with `TextOverflow.Ellipsis`.

---

## 4. Implementation Steps
1. Create `ui/theme/Color.kt`, `ui/theme/Theme.kt`, `ui/theme/Type.kt` with `includeFontPadding = false` for tight zero-clipping bounds.
2. Create reusable components in `ui/components/`: `SocGauge.kt`, `MetricCard.kt`, `CellCard.kt`, `SwitchControlTile.kt`, `AlarmBadge.kt`.
3. Create `ui/screen/scan/DeviceScanScreen.kt` with radar pulse animation and insets padding.
4. Create `ui/screen/dashboard/BmsDashboardScreen.kt`, `CellVoltagesGrid.kt`, and `BmsStatusSection.kt` using `GridCells.Adaptive` and `weight(1f)`.
5. Create `ui/navigation/BmsNavHost.kt` connecting Scanner and Dashboard screens.
6. Connect `MainActivity.kt` to `BmsNavHost` with `BmsViewModel`.

---

## 5. Files to Create / Modify
- `app/src/main/java/com/example/bms_skul9x/ui/theme/Color.kt`
- `app/src/main/java/com/example/bms_skul9x/ui/theme/Theme.kt`
- `app/src/main/java/com/example/bms_skul9x/ui/theme/Type.kt`
- `app/src/main/java/com/example/bms_skul9x/ui/components/SocGauge.kt`
- `app/src/main/java/com/example/bms_skul9x/ui/components/MetricCard.kt`
- `app/src/main/java/com/example/bms_skul9x/ui/components/CellCard.kt`
- `app/src/main/java/com/example/bms_skul9x/ui/components/SwitchControlTile.kt`
- `app/src/main/java/com/example/bms_skul9x/ui/components/AlarmBadge.kt`
- `app/src/main/java/com/example/bms_skul9x/ui/screen/scan/DeviceScanScreen.kt`
- `app/src/main/java/com/example/bms_skul9x/ui/screen/dashboard/BmsDashboardScreen.kt`
- `app/src/main/java/com/example/bms_skul9x/ui/screen/dashboard/CellVoltagesGrid.kt`
- `app/src/main/java/com/example/bms_skul9x/ui/navigation/BmsNavHost.kt`
- `app/src/main/java/com/example/bms_skul9x/MainActivity.kt`

---

## 6. File-Based Test Verification

### Test Files to Create:
- `app/src/test/java/com/example/bms_skul9x/ui/CellDeltaCalculationTest.kt`
  - Verify cell voltage sorting, delta voltage calculation, and max/min tagging logic.
- `app/src/androidTest/java/com/example/bms_skul9x/ui/BmsDashboardUiTest.kt`
  - Render Compose Dashboard with sample 16S telemetry and verify SoC, voltage text nodes, and cell voltage cards exist on screen without clipping on both phone (360dp) and tablet (840dp) configurations.

### Verification Commands:
```bash
./gradlew testDebugUnitTest --tests "com.example.bms_skul9x.ui.*"
```

---
Next Phase: [Phase 06: E2E Integration & Virtual BMS Simulator](file:///d:/skul9x/NghienCuu/plans/260815-2220-jk-bms-realtime-app/phase-06-end-to-end-integration-and-hardware-testing.md)


